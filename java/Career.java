package com.frenix.boat;
import android.content.SharedPreferences;
/** akun lokal, hadiah harian, dan misi */
final class Career{
 final Lake app;final Game g;final SharedPreferences s;
 int coins,xp,rod,engine,mission;long claimed,last;boolean loaded;float wait;
 static final String[] NAMES={"Jalan-jalan","Antar penumpang","Mancing"};
 Career(Lake a){app=a;g=a.g;s=a.pref;coins=s.getInt("coins",0);xp=s.getInt("xp",0);rod=s.getInt("rod",0);engine=s.getInt("engine",0);claimed=s.getLong("claimed",0);g.boost=1+.04f*engine;}
 void save(){s.edit().putInt("coins",coins).putInt("xp",xp).putInt("rod",rod).putInt("engine",engine).putLong("claimed",claimed).apply();}
 int level(){return 1+xp/200;}
 long today(){long t=System.currentTimeMillis();return (t+java.util.TimeZone.getDefault().getOffset(t))/86400000L;}
 void daily(){
  if(claimed==today()){g.say("Hadiah hari ini sudah diambil");return;}
  claimed=today();
  if(claimed%2==0||engine>=5){rod++;g.say("Dapat pancing level "+rod);}else{engine++;g.boost=1+.04f*engine;g.say("Upgrade mesin level "+engine);}
  save();
 }
 void pay(int n){coins+=n;xp+=n;save();}
 float tx(){return loaded?-90:16;} float tz(){return loaded?-170:0;}
 String tick(){
  long now=System.currentTimeMillis();float dt=last==0?0:Math.min(.1f,(now-last)/1000f);last=now;
  boolean still=Math.abs(g.speed)<1.5f;
  if(mission==1){
   float d=(float)Math.hypot(g.x-tx(),g.z-tz());
   if(d<10&&still){if(loaded){pay(100);g.say("Penumpang sampai, +100 koin");}else g.say("Penumpang naik, antar ke tujuan");loaded=!loaded;}
   float turn=(float)Math.toDegrees(Math.atan2(tx()-g.x,g.z-tz())-g.angle);turn=((turn%360)+540)%360-180;
   return (loaded?"Antar penumpang":"Jemput di pelabuhan")+": "+Math.round(d)+" m, "+(Math.abs(turn)<15?"lurus":turn<0?"belok kiri":"belok kanan");
  }
  if(mission==2){
   wait=still?wait+dt:0;
   if(wait>8){wait=0;int fish=15+(int)(Math.random()*20)+10*rod;pay(fish);g.say("Dapat ikan, +"+fish+" koin");}
   return still?"Menunggu ikan... "+(int)(8-wait)+" dtk":"Berhenti dulu buat mancing";
  }
  return null;
 }
}
