package com.frenix.boat;
import android.content.Intent;
import android.net.Uri;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.*;

/** Cek rilis terbaru di GitHub Releases. Pembaruan dipasang di atas versi lama (kunci tanda tangan sama), tidak perlu hapus aplikasi. */
final class UpdateChecker {
 static final int IDLE=0,CHECKING=1,CURRENT=2,AVAILABLE=3,FAILED=4;
 volatile int state=IDLE;
 volatile String latest="",url="";
 final String current,api;
 UpdateChecker(String current,String repo){this.current=current;api="https://api.github.com/repos/"+repo+"/releases/latest";}
 /** "v1.0.12" -> {1,0,12} */
 static int[] parse(String v){
  String[] parts=v.replaceAll("[^0-9.]","").split("\\.");
  int[] out=new int[Math.max(3,parts.length)];
  for(int i=0;i<parts.length;i++)try{out[i]=Integer.parseInt(parts[i]);}catch(NumberFormatException ignored){}
  return out;
 }
 static boolean newer(String latest,String current){
  int[] a=parse(latest),b=parse(current);
  for(int i=0;i<Math.max(a.length,b.length);i++){
   int x=i<a.length?a[i]:0,y=i<b.length?b[i]:0;
   if(x!=y)return x>y;
  }
  return false;
 }
 void check(){
  if(state==CHECKING)return;
  state=CHECKING;
  new Thread(()->{
   HttpURLConnection c=null;
   try{
    c=(HttpURLConnection)new URL(api).openConnection();
    c.setRequestProperty("Accept","application/vnd.github+json");c.setRequestProperty("User-Agent","FrenixBoat");
    c.setConnectTimeout(9000);c.setReadTimeout(9000);
    if(c.getResponseCode()!=200)throw new IOException("HTTP "+c.getResponseCode());
    ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] page=new byte[8192];int n;
    try(InputStream in=c.getInputStream()){while((n=in.read(page))!=-1)out.write(page,0,n);}
    JSONObject o=new JSONObject(out.toString("UTF-8"));
    String tag=o.getString("tag_name");
    String link=o.optString("html_url","");
    JSONArray assets=o.optJSONArray("assets");
    if(assets!=null)for(int i=0;i<assets.length();i++){
     JSONObject a=assets.getJSONObject(i);
     if(a.optString("name").endsWith(".apk")){link=a.getString("browser_download_url");break;}
    }
    latest=tag;url=link;
    state=newer(tag,current)?AVAILABLE:CURRENT;
   }catch(Exception e){state=FAILED;}
   finally{if(c!=null)c.disconnect();}
  },"Frenix-Update").start();
 }
 String label(){
  switch(state){
   case CHECKING:return "Memeriksa...";
   case CURRENT:return "Sudah terbaru";
   case AVAILABLE:return "Unduh "+latest;
   case FAILED:return "Gagal, ketuk ulang";
   default:return "Cek pembaruan";
  }
 }
 /** ketuk tombol: cek, atau buka unduhan kalau ada versi baru */
 void tap(Lake app){
  if(state==AVAILABLE&&!url.isEmpty()){
   try{app.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){app.g.say("Tidak bisa membuka tautan");}
   app.g.say("Buka berkas APK yang diunduh untuk memasang pembaruan");
  }else check();
 }
}
