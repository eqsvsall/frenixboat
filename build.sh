#!/usr/bin/env bash
set -euo pipefail
sdk=${ANDROID_HOME:-../sdk}
a="$sdk/build-tools/35.0.0"
jar="$sdk/platforms/android-35/android.jar"
if [[ ! -d "$a" ]];then a="$sdk/android-15";jar="$sdk/android-35/android.jar";fi
out=$(mktemp -d)
mkdir -p "$out/classes" dist
if command -v javac >/dev/null;then
 javac -source 8 -target 8 -encoding UTF-8 -bootclasspath "$jar:$a/core-lambda-stubs.jar" -d "$out/classes" java/*.java
else
 java -jar "$sdk/ecj.jar" -8 -encoding UTF-8 -proc:none -warn:none -bootclasspath "$jar:$a/core-lambda-stubs.jar" -d "$out/classes" java/*.java
fi
"$a/d8" --lib "$jar" --min-api 26 --output "$out" "$out"/classes/com/frenix/*/*.class
"$a/aapt" package -f -S res -M AndroidManifest.xml -I "$jar" -A assets -F "$out/game.apk"
zip -qj "$out/game.apk" "$out/classes.dex"
"$a/zipalign" -f 4 "$out/game.apk" "$out/ready.apk"
ver=$(sed -n 's/.*android:versionName="\([^"]*\)".*/\1/p' AndroidManifest.xml | head -1)
apk="dist/FrenixBoat-v$ver.apk"
key="$out/frenix.keystore"
trap 'rm -f "$key"' EXIT
# Kunci tetap dari GitHub Secrets supaya update bisa menimpa APK lama tanpa uninstall.
ks64="${ANDROID_KEYSTORE_BASE64:-${RANU_KEYSTORE_B64:-}}"
export KS_PASS="${ANDROID_KEYSTORE_PASS:-${RANU_PASSWORD:-}}"
export KS_ALIAS="${ANDROID_KEY_ALIAS:-${RANU_ALIAS:-}}"
export KEY_PASS="${ANDROID_KEY_PASS:-${RANU_KEY_PASSWORD:-$KS_PASS}}"
if [[ -n "$ks64" && -n "$KS_PASS" && -n "$KS_ALIAS" ]]; then
 printf '%s' "$ks64" | tr -d '[:space:]' | base64 -d > "$key"
elif [[ -n "${ALLOW_TEST_KEY:-}" ]]; then
 export KS_PASS=$(openssl rand -hex 24) KS_ALIAS=frenix
 export KEY_PASS=$KS_PASS
 keytool -genkeypair -keystore "$key" -storepass:env KS_PASS -alias frenix -keyalg RSA -keysize 3072 -validity 10000 -dname 'CN=Frenix Boat Test'
else
 echo "ERROR: secrets kunci belum diisi (ANDROID_KEYSTORE_BASE64, ANDROID_KEYSTORE_PASS, ANDROID_KEY_ALIAS, ANDROID_KEY_PASS)" >&2;exit 1
fi
"$a/apksigner" sign --ks "$key" --ks-key-alias "$KS_ALIAS" --ks-pass env:KS_PASS --key-pass env:KEY_PASS --out "$apk" "$out/ready.apk"
"$a/apksigner" verify --verbose "$apk"
"$a/zipalign" -c 4 "$apk"
(cd dist && sha256sum "$(basename "$apk")" >SHA256SUMS)
export APK="$apk"
python3 - <<'PY'
import os
from zipfile import ZipFile
with ZipFile(os.environ['APK']) as apk:
    assert not apk.testzip()
    names=apk.namelist()
    assert not any(n.lower().endswith(('.html','.htm','.js','.wasm','.pck','.gd','.so')) for n in names)
    assert {'classes.dex','assets/lake.bin','assets/flight.bin','assets/water.glsl','assets/spray.vert','assets/spray.frag','assets/body.glsl'} <= set(names)
    dex=apk.read('classes.dex')
    for bad in [b'android/webkit/', b'org/godotengine/', b'WebView']:
        assert bad not in dex
    for required in [b'android/opengl/GLES30',b'android/media/MediaPlayer',b'com/frenix/boat/Lake']:
        assert required in dex
    print('Native APK content check OK')
PY
