# Frenix Boat — by eqsvsall

Game perahu speedboat native Android (Java + OpenGL ES 3.0). Danau luas, shader air realistis, cipratan dari mesin, mode **satu mesin** (~50 km/j) dan **dua mesin** (~90 km/j), baling-baling berputar, setir putar 360°, dan multiplayer LAN (Wi-Fi/hotspot, UDP 17837).

## Install & update
Ambil APK terbaru di tab **Releases** repo ini. Update cukup install di atas versi lama (tanpa uninstall) karena APK selalu ditandatangani kunci yang sama dari GitHub Secrets. Di game: Pengaturan > Tentang > Pembaruan untuk cek versi baru.

## Setup sekali (bisa dari HP)
Repo > Settings > Secrets and variables > Actions > New repository secret. Isi 4 secret:

| Nama | Isi |
|---|---|
| ANDROID_KEYSTORE_BASE64 | keystore dalam base64 (satu baris) |
| ANDROID_KEYSTORE_PASS | password keystore |
| ANDROID_KEY_ALIAS | alias kunci (frenix) |
| ANDROID_KEY_PASS | password kunci |

Tanpa keempatnya build sengaja gagal supaya APK tidak pernah memakai kunci acak. Simpan kunci yang sama selamanya.

## Rilis
Setiap push ke `main` (atau Actions > Build Frenix Boat > Run workflow) menjalankan tes, membangun APK, dan membuat Release `v<VERSION>.<nomor run>`. Ubah angka di file `VERSION` untuk naik versi mayor/minor.

## Build lokal
`bash build.sh` (JDK 17, Android SDK 35, build-tools 35.0.0). Tes: `javac -d /tmp/t java/Game.java java/Spray.java java/BoatMesh.java java/Lan.java tests/Smoke.java && java -ea -cp /tmp/t com.frenix.boat.Smoke`.
