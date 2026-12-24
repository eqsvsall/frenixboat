package com.frenix.boat;
import android.graphics.*;
import android.view.*;
import android.os.SystemClock;
import com.frenix.audio.LakeMusic;
import java.util.*;
import static java.lang.Math.*;
import static com.frenix.boat.Game.*;

final class Hud extends View {
 final Game g;final Lake app;
 final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 final Path path=new Path();final RectF rect=new RectF();
 final Typeface bold=Typeface.create("sans-serif-medium",Typeface.NORMAL);
 final Typeface black=Typeface.create("sans-serif",Typeface.BOLD);
 static final int WHITE=0xfff7fbf6,MINT=0xff83e8cd,GOLD=0xffffd491,FADE=0xd0cbdedb,INK=0xff0c2426,DARK=0xb50b2021;
 final String[] compass={"U","TL","T","TG","S","BD","B","BL"},tabs={"Danau","Perahu","Kontrol","Teman","Tentang"};
 final String[] days={"Siang","Sore","Malam"},rains={"Cerah","Hujan","Hujan + petir"},modes={"Tombol","Joystick","Setir"};
 int tab=-1,camId=-1,padId=-1;boolean hidden=false;
 float lever;boolean lobby=true;int leverId=-1;float w,h,k,fx,fy,px,py,lastAng,splashFade=1;Canvas canvas;
 final long born=SystemClock.uptimeMillis();
 final int[] button=new int[32];
 Hud(Lake a){super(a);app=a;g=a.g;setFocusable(true);setWillNotDraw(false);}
 void style(int color,float stroke){p.setShader(null);p.setColor(color);p.setStyle(stroke==0?Paint.Style.FILL:Paint.Style.STROKE);p.setStrokeWidth(stroke);p.setStrokeCap(Paint.Cap.ROUND);}
 void text(String s,float x,float y,float size,int col,boolean center){
  style(col,0);p.setTextAlign(center?Paint.Align.CENTER:Paint.Align.LEFT);p.setTypeface(size>=17?black:bold);p.setTextSize(size);canvas.drawText(s,x,y+size*.345f,p);
 }
 void disk(float x,float y,float r,int col){style(col,0);canvas.drawCircle(x,y,r,p);}
 void ring(float x,float y,float r,int col,float d){style(col,d);canvas.drawCircle(x,y,r,p);}
 void line(float x,float y,float x2,float y2,int col,float d){style(col,d);canvas.drawLine(x,y,x2,y2,p);}
 void pill(float x,float y,float width,float height,int col,float r){
  rect.set(x-width*.5f,y-height*.5f,x+width*.5f,y+height*.5f);style(col,0);canvas.drawRoundRect(rect,r,r,p);
 }
 void rim(float x,float y,float wd,float ht,float r){
  rect.set(x-wd*.5f,y-ht*.5f,x+wd*.5f,y+ht*.5f);style(0xffffffff,.8f);
  p.setShader(new LinearGradient(rect.left,rect.top,rect.right,rect.bottom,new int[]{0x90ffffff,0x14ffffff,0x14ffffff,0x60ffffff},new float[]{0,.3f,.7f,1},Shader.TileMode.CLAMP));
  canvas.drawRoundRect(rect,r,r,p);p.setShader(null);
 }
 void card(float x,float y,float wd,float ht,int col,float r){pill(x,y,wd,ht,col,r);rim(x,y,wd,ht,r);}
 final String[] menu={"Nama","Dua mesin","Sesi Wi-Fi","Gabung teman","Pengaturan"};
 void lobbyScreen(float mid){
  canvas.drawColor(0x55000000);float top=h*.5f-140;
  text("Frenix Boat",mid,top,30,0xffffffff,true);
  card(mid,top+170,370,240,0xd91c1c1e,22);
  String[] v={g.name,"",app.net.socket==null?"Buat":"Keluar","Masukkan IP",""};
  for(int i=0;i<5;i++){float y=top+74+48*i;if(i>0)line(mid-167,y-24,mid+185,y-24,0xff48484a,.6f);
   text(menu[i],mid-167,y,14,0xffffffff,false);
   if(i==1)toggle(mid+146,y,g.twin);else text(v[i].length()>0?v[i]:"\u203a",mid+125,y,13,0xff98989f,true);}
  card(mid,top+322,370,42,0xff0a84ff,21);text("Mulai berlayar",mid,top+322,15,0xffffffff,true);
  text(app.net.socket==null?"Main sendiri, atau buat sesi dulu":app.net.status+"  \u00b7  "+app.net.people.size()+" teman",mid,top+358,11,0xffd1d1d6,true);
 }
 void lobbyTap(float x,float y){
  float u=x-w*.5f,top=h*.5f-140;if(abs(u)>185)return;
  if(abs(y-top-322)<24){lobby=false;g.on=false;g.say("Ketuk kunci buat nyalain mesin");g.camera(0);return;}
  int i=round((y-top-74)/48);if(i<0||i>4||abs(y-top-74-48*i)>24)return;
  if(i==0)app.edit(false);else if(i==1){g.twin=!g.twin;app.save();}
  else if(i==2){if(app.net.socket!=null)app.net.stop();else app.net.open("");}
  else if(i==3)app.edit(true);else tab=0;
 }
 void leverDraw(){
  float x=w-54,y=h-92;card(x,y,58,150,0xb01c1c1e,29);
  line(x,y-52,x,y+52,0xff636366,4);line(x-12,y,x+12,y,0xff98989f,1);
  card(x,y-lever*52,44,26,lever==0?0xffd1d1d6:0xff0a84ff,13);
  text("Maju",x,y-84,10,WHITE,true);text("Mundur",x,y+84,10,WHITE,true);
 }
 void pull(float y){lever=limit((h-92-y)/52,-1,1);if(abs(lever)<.14f)lever=0;g.thrust=lever;g.tour=false;}
 Bitmap logo;
 int fishState;long fishAt;
 void fishDraw(float mid){
  g.fishing=fishState>0;
  if(abs(g.speed)>1.5f){fishState=0;g.fishing=false;return;}
  int bag=app.pref.getInt("bag",0);
  if(bag>0&&Math.hypot(g.x-19,g.z)<10){int coins=app.pref.getInt("coins",0)+bag*25;app.pref.edit().putInt("bag",0).putInt("coins",coins).apply();g.say("Ikan terjual +"+bag*25+" koin (total "+coins+")");}
  if(bag>0)text("Ikan di ember: "+bag+" (jual di dermaga)",mid,h-70,11,0xffffffff,true);
  long now=System.currentTimeMillis();
  if(fishState==1&&now>=fishAt){fishState=2;fishAt=now+1800;}
  else if(fishState==2&&now>fishAt){fishState=0;g.say("Yah, ikannya lepas");}
  if(fishState>0){float bob=h-112+(float)Math.sin(now*(fishState==2?.03:.004))*(fishState==2?9:4);
   line(mid,h-175,mid,bob,0xccffffff,1);disk(mid,bob,8,0xffe0362f);disk(mid,bob-4,4,0xffffffff);}
  card(mid+125,h-40,62,42,g.on?0xff30d158:0xffb3261e,21);
  disk(mid+112,h-40,7,0xffffffff);line(mid+116,h-40,mid+142,h-40,0xffffffff,4);line(mid+136,h-40,mid+136,h-32,0xffffffff,3);
  card(mid,h-40,170,42,fishState==2?0xffd99a1c:0xc01c1c1e,21);
  text(fishState==0?"Mancing":fishState==1?"Menunggu ikan...":"TARIK!",mid,h-40,14,0xffffffff,true);
 }
 boolean fishTap(float x,float y){
  if(abs(x-w*.5f-125)<34&&abs(y-h+40)<24){g.on=!g.on;g.startAt=System.currentTimeMillis();g.say(g.on?"Mesin dinyalakan":"Mesin dimatikan");return true;}
  if(abs(g.speed)>1.5f||abs(x-w*.5f)>85||abs(y-h+40)>22)return false;
  if(fishState==0){fishState=1;fishAt=System.currentTimeMillis()+3000+(long)(Math.random()*5000);}
  else if(fishState==1)fishState=0;
  else{fishState=0;int n=app.pref.getInt("fish",0)+1;app.pref.edit().putInt("fish",n).putInt("bag",app.pref.getInt("bag",0)+1).apply();
   String[] kind={"Nila","Gurame","Patin","Toman"};
   g.say("Dapat "+kind[(int)(Math.random()*4)]+" "+(3+(int)(Math.random()*40))/10f+" kg (total "+n+" ikan)");}
  return true;
 }
 void icon(float x,float y,int which){
  disk(x,y,18,DARK);ring(x,y,18,0x40ffffff,.7f);
  if(which==0){
   for(int i=-1;i<=1;i++){
    float cy=y+i*5;line(x-7,cy,x+7,cy,WHITE,1.2f);disk(x+(i==0?-3:3),cy,2,WHITE);
   }
  }else if(which==1){
   line(x-4,y-6,x-4,y+4,WHITE,1.5f);line(x-4,y-6,x+6,y-8,WHITE,2);line(x+6,y-8,x+6,y+2,WHITE,1.5f);
   disk(x-6,y+5,3,WHITE);disk(x+4,y+3,3,WHITE);
   if(LakeMusic.state()==1)disk(x+11,y-11,3,MINT);
  }else if(which==2){
   for(int a:new int[]{-1,1})for(int b:new int[]{-1,1}){
    line(x+7*a,y+7*b,x+3*a,y+7*b,WHITE,1.6f);line(x+7*a,y+7*b,x+7*a,y+3*b,WHITE,1.6f);
   }
  }else{
   style(WHITE,1.5f);canvas.drawRoundRect(x-8,y-5,x+8,y+6,2,2,p);ring(x,y,3,WHITE,1.2f);line(x-3,y-7,x+3,y-7,WHITE,1.5f);
  }
 }
 void gauge(float x,float y){
  style(0,0);p.setShader(new RadialGradient(x,y,50,0xbb001818,0x16001214,Shader.TileMode.CLAMP));canvas.drawCircle(x,y,50,p);
  rect.set(x-44,y-44,x+44,y+44);style(0x77ffffff,.8f);canvas.drawArc(rect,145,250,false,p);
  float ratio=min(1,abs(g.speed)/g.top());
  for(int i=0;i<=40;i++){
   float a=(145+i*6.25f)*.01745329f,r=i%5==0?34:37;
   line(x+c(a)*r,y+s(a)*r,x+c(a)*40,y+s(a)*40,ratio>=i/40f?(i>30?0xffff8a5c:GOLD):0x94ffffff,1);
  }
  float a=(145+250*ratio)*.01745329f;
  disk(x+c(a)*44,y+s(a)*44,2.6f,GOLD);
  text(""+round(abs(g.speed)*3.6f),x,y-2,26,WHITE,true);text("K M  /  J",x,y+20,7.6f,WHITE,true);
 }
 void engineBars(float x,float y){
  int n=g.twin?2:1;
  for(int e=0;e<n;e++){
   float yy=y+e*17;
   pill(x,yy,112,14,DARK,7);
   text(g.twin?"M"+(e+1):"MESIN",x-48,yy,8,FADE,false);
   float fill=limit(g.rpm[e],0,1)*58;
   pill(x-16+fill*.5f+ (n==1?4:0),yy,max(2,fill),6,g.rpm[e]>.85f?0xffff8a5c:MINT,3);
  }
 }
 void splash(float alpha){
  int a=(int)(alpha*255);
  style(0,0);p.setShader(new LinearGradient(0,0,0,h,new int[]{0xff04202b,0xff07343d,0xff0b4a4b},null,Shader.TileMode.CLAMP));p.setAlpha(a);canvas.drawRect(0,0,w,h,p);p.setShader(null);
  float cx=w*.5f,cy=h*.5f-50;
  if(logo==null)try{logo=BitmapFactory.decodeStream(app.getAssets().open("logo.png"));}catch(java.io.IOException ignored){}
  if(logo!=null){style(0xffffffff,0);p.setAlpha(a);rect.set(cx-130,cy-47,cx+130,cy+47);canvas.drawBitmap(logo,null,rect,p);}
  text("Frenix Boat",cx,cy+86,30,(a<<24)|0xf7fbf6,true);
  text("by eqsvsall",cx,cy+118,14,(a<<24)|0x83e8cd,true);
  long t=SystemClock.uptimeMillis()-born;
  for(int i=0;i<3;i++)disk(cx-12+i*12,h-34,2.6f+(((t/260)%3)==i?1.8f:0),(a<<24)|0x83e8cd);
  text("v"+app.version(),cx,h-16,9,((a*7/10)<<24)|0xcbdedb,true);
 }
 @Override protected void onDraw(Canvas c){
  super.onDraw(c);postInvalidateDelayed(33);
  k=min(getHeight()/400f,getWidth()/790f);if(k<=0)return;
  w=getWidth()/k;h=getHeight()/k;
  canvas=c;c.save();c.scale(k,k);
  boolean ready=app.ready&&SystemClock.uptimeMillis()-born>2600;
  if(ready&&splashFade>0)splashFade=max(0,splashFade-.07f);
  if(splashFade>0){splash(splashFade);c.restore();return;}
  if(hidden){c.restore();return;}
  if(g.controls==2&&padId<0&&abs(g.wheel)>0){g.wheel=abs(g.wheel)<.03f?0:g.wheel*.82f;px=limit(g.wheel/(2*(float)PI),-1,1);g.steer=px;}
  style(0,0);p.setShader(new LinearGradient(0,0,0,95,0xa504151b,0,Shader.TileMode.CLAMP));c.drawRect(0,0,w,95,p);
  p.setShader(new LinearGradient(0,h,0,h-116,0x89021019,0,Shader.TileMode.CLAMP));c.drawRect(0,h-116,w,h,p);
  float mid=w*.5f;
  if(tab>=0){panel(mid,h*.5f);c.restore();return;}
  if(lobby){lobbyScreen(mid);c.restore();return;}
  line(25,37,35,24,WHITE,1.9f);line(35,24,49,37,WHITE,1.9f);line(27,38,47,38,WHITE,1.5f);line(30,34,40,34,WHITE,1);disk(45,24,3,GOLD);
  text("F R E N I X   B O A T",59,31,13,WHITE,false);
  int bearing=(round(g.angle*57.29578f)%360+360)%360;
  for(int i=0;i<72;i++){
   int d=(i*5-bearing+540)%360-180;if(abs(d)>62)continue;
   float xx=mid+d*2.26f;
   line(xx,16,xx,i%3==0?23:19,FADE,1);
   if(i%3==0)text(i%9==0?compass[i/9]:""+i*5,xx,32,i%9==0?11:9,WHITE,true);
  }
  path.reset();path.moveTo(mid-4,47);path.lineTo(mid,39);path.lineTo(mid+4,47);path.close();style(GOLD,0);c.drawPath(path,p);
  icon(w-126,31,1);icon(w-80,31,0);icon(w-34,31,2);
  int row=0;
  for(Lan.Peer other:app.net.people.values()){
   float rel=(float)toDegrees(atan2(other.x-g.x,g.z-other.z)-g.angle);
   rel=rel-360*(float)floor((rel+180)/360);
   float xx=mid+limit(rel,-70,70)*2.2f,yy=61+row++*19;
   pill(xx,yy,118,18,DARK,9);text((rel<0?"L ":"R ")+abs(round(rel))+"°    "+round(other.dist)+" m",xx,yy,10,MINT,true);
   if(other.dist<=30&&other.py>0){
    xx=other.px/k;yy=other.py/k;pill(xx,yy,190,23,DARK,11);
    text(other.name+"  #"+other.id+"   "+round(other.dist)+" m",xx,yy,11,WHITE,true);
   }
  }
  fishDraw(mid);
  gauge(71,h-67);
  int mode=g.controls;
  if(mode==0){key(149,h-54,"Kiri",1);key(218,h-54,"Kanan",2);}
  else{
   float x=198,y=h-76;
   disk(x,y,54,0x710d2728);ring(x,y,54,0x99fffffe,1);
   if(mode==1){disk(x+px*35,y+py*35,19,0xd9f9fff8);disk(x+px*35,y+py*35,13,0xc72a7868);}
   else{
    ring(x,y,44,0xc9deeee4,5);
    for(int i=0;i<3;i++){float t=g.wheel+1.57f+i*2.094f;line(x,y,x+42*c(t),y+42*s(t),FADE,4);}
    disk(x,y,14,INK);disk(x+44*s(g.wheel),y-44*c(g.wheel),4.5f,GOLD);
    text(round(toDegrees(g.wheel))+"°",x,y,8,WHITE,true);
   }
  }
  if(mode!=1)leverDraw();
  float base=w-(mode==1?21:97);
  icon(base-158,h-45,3);card(base-65,h-45,126,39,WHITE,21);
  text(g.tour?"Akhiri tur":"Tur sinematik",base-65,h-45,12,INK,true);
  card(base-65,h-96,126,39,g.twin?MINT:DARK,21);
  text(g.twin?"Dua mesin":"Satu mesin",base-65,h-96,12,g.twin?INK:WHITE,true);
  engineBars(71,h-142);
  if(System.currentTimeMillis()<g.until){
   pill(mid,96,min(w-64,365),34,DARK,17);text(g.message.length()>49?g.message.substring(0,49):g.message,mid,96,12,WHITE,true);
  }
  c.restore();
 }
 void key(float x,float y,String s,int id){
  boolean down=false;for(int i:button)if(i==id)down=true;
  pill(x,y,64,44,down?MINT:DARK,18);text(s,x,y,11,down?INK:WHITE,true);
 }
 String value(int i){
  if(tab==0)return i==0?days[g.day]:i==1?rains[g.rain]:g.lite?"Ringan":"Penuh";
  if(tab==1)return i==0?g.twin?"Dua mesin":"Satu mesin":i==1?"Pilih lagu":new String[]{"Putar","Jeda","Lanjutkan","Memuat"}[LakeMusic.state()];
  if(tab==2)return i==0?modes[g.controls]:i==1?"Ganti kamera":"Kembali ke teluk";
  if(tab==3)return i==0?g.name:i==1?app.net.socket==null?"Buat sesi":"Keluar sesi":"Masukkan IP host";
  return i==0?app.version():i==1?Lake.DEVELOPER:app.update.label();
 }
 final String[][] labels={{"Waktu","Cuaca","Grafis penuh"},{"Dua mesin","Musik lokal","Pemutar"},{"Jenis kontrol","Sudut pandang","Lokasi"},{"Nama","Wi-Fi / hotspot","Gabung sesi"},{"Versi","Developed by","Pembaruan"}};
 void panel(float x,float y){
  canvas.drawColor(0x99000000);card(x,y,574,334,0xf51c1c1e,28);
  text("Pengaturan",x-260,y-134,21,0xffffffff,false);
  pill(x+237,y-134,62,28,0xff3a3a3c,14);text("Selesai",x+237,y-134,12,0xff0a84ff,true);
  pill(x,y-83,540,36,0xff2c2c2e,11);
  for(int i=0;i<5;i++){float tx=x+(i-2)*108;if(i==tab)pill(tx,y-83,104,30,0xff636366,9);text(tabs[i],tx,y-83,12.5f,0xffffffff,true);}
  card(x,y+27,540,162,0xff2c2c2e,16);
  for(int i=0;i<3;i++){
   float ty=y-27+54*i;if(i>0)line(x-250,ty-27,x+270,ty-27,0xff48484a,.6f);
   text(labels[tab][i],x-250,ty,14,0xffffffff,false);
   if(tab==0&&i==2)toggle(x+226,ty,!g.lite);
   else if(tab==1&&i==0)toggle(x+226,ty,g.twin);
   else{String v=value(i);p.setTypeface(bold);p.setTextSize(13.5f);
    text(v,x+238-p.measureText(v),ty,13.5f,0xff98989f,false);
    line(x+248,ty-5,x+253,ty,0xff636366,2);line(x+253,ty,x+248,ty+5,0xff636366,2);}
  }
  String note=tab==3?"#"+app.net.id+"  "+app.net.status:tab==2?new String[]{"Tahan tombol untuk berlayar","Geser tuas untuk arah dan kecepatan","Putar roda kemudi, tahan gas"}[g.controls]:tab==1?"Satu mesin sekitar 50 km/j, dua mesin sekitar 90 km/j":tab==4?"github.com/"+Lake.REPO:"Ketuk baris untuk mengganti pilihan";
  text(note,x-250,y+128,11,0xff8e8e93,false);
 }
 void toggle(float x,float y,boolean on){pill(x,y,50,30,on?0xff30d158:0xff48484a,15);disk(x+(on?10:-10),y,13,0xffffffff);}
 void action(int row){
  if(tab==0){if(row==0)g.day=(g.day+1)%3;else if(row==1)g.rain=(g.rain+1)%3;else g.lite=!g.lite;}
  else if(tab==1){
   if(row==0){g.twin=!g.twin;g.say(g.twin?"Perahu dua mesin: lebih cepat dan bertenaga":"Perahu satu mesin");}
   else{app.music(row==1);if(row==1)tab=-1;}
  }else if(tab==2){
   if(row==0){g.controls=(g.controls+1)%3;g.wheel=0;px=0;g.steer=0;}
   else{tab=-1;if(row==1)g.camera(g.cam+1);else g.reset=true;}
  }else if(tab==3){
   if(row==0)app.edit(false);else if(row==1){if(app.net.socket!=null)app.net.stop();else app.net.open("");}else app.edit(true);
  }else if(row==2)app.update.tap(app);
  app.save();
 }
 void clear(){Arrays.fill(button,0);camId=padId=leverId=-1;lever=0;g.thrust=g.steer=px=py=0;g.wheel=0;}
 void down(int id,float x,float y){
  if(splashFade>0)return;
  if(hidden){hidden=false;return;}
  if(tab>=0){
   float u=x-w*.5f,v=y-h*.5f;
   if(abs(u)>287||abs(v)>167||v< -106&&u>168){tab=-1;return;}
   if(abs(v+83)<23&&abs(u)<270){tab=(int)((u+270)/108);return;}
   int r=round((v+27)/54);if(abs(u)<270&&r>=0&&r<=2&&abs(v+27-54*r)<27)action(r);return;
  }
  if(lobby){lobbyTap(x,y);return;}
  if(fishTap(x,y))return;
  if(y<59&&x>w-150){
   clear();if(x>w-57)hidden=true;else if(x>w-103)tab=0;else app.music(false);return;
  }
  int mode=g.controls;
  if(mode>0&&hypot(x-198,y-h+76)<69){padId=id;g.tour=false;lastAng=(float)atan2(y-h+76,x-198);pad(x,y);return;}
  if(mode==0&&y>h-83&&x>115&&x<252){button[id]=x<184?1:2;g.tour=false;return;}
  if(mode!=1&&x>w-90&&y>h-170){leverId=id;pull(y);return;}
  float base=w-(mode==1?21:97);
  if(x>base-132&&x<base&&y>h-118&&y<h-21){
   if(y<h-71){g.tour=false;g.twin=!g.twin;g.say(g.twin?"Perahu dua mesin":"Perahu satu mesin");app.save();}
   else{if(g.tour)g.camera(0);else{g.camera(0);g.trip=0;g.tour=true;}}return;
  }
  if(hypot(x-base+158,y-h+45)<26){g.camera(g.cam+1);return;}
  camId=id;fx=x;fy=y;g.tour=false;
 }
 void pad(float x,float y){
  if(g.controls==2){
   float ang=(float)atan2(y-h+76,x-198),d=ang-lastAng;
   while(d>PI)d-=2*PI;while(d<-PI)d+=2*PI;
   lastAng=ang;g.wheel=limit(g.wheel+d,-STEER_LOCK,STEER_LOCK);
   px=limit(g.wheel/(2*(float)PI),-1,1);py=0;return;
  }
  px=(x-198)/47;py=g.controls==1?(y-h+76)/47:0;float d=max(1,(float)hypot(px,py));px/=d;py/=d;if(abs(py)<.12f)py=0;}
 @Override public boolean onTouchEvent(MotionEvent e){
  if(k==0)return true;
  int action=e.getActionMasked(),i=e.getActionIndex(),id=e.getPointerId(i);
  if(action==MotionEvent.ACTION_CANCEL){clear();return true;}
  if(action==0||action==5)down(id,e.getX(i)/k,e.getY(i)/k);
  if(action==1||action==6){button[id]=0;if(id==camId)camId=-1;if(id==leverId)leverId=-1;if(id==padId){padId=-1;if(g.controls!=2)px=py=0;}}
  if(action==2)for(int j=0;j<e.getPointerCount();j++){
   int pointer=e.getPointerId(j);float x=e.getX(j)/k,y=e.getY(j)/k;
   if(pointer==padId)pad(x,y);
   if(pointer==leverId)pull(y);
   if(pointer==camId){g.orbit-=(x-fx)*.006f;g.tilt=limit(g.tilt-(y-fy)*.005f,-.31f,1.4f);fx=x;fy=y;}
  }
  float gas=g.controls==1?-py:lever,turn=px;for(int n:button){if(n==1)turn--;if(n==2)turn++;if(n==3)gas++;if(n==4)gas--;}
  g.thrust=limit(gas,-1,1);g.steer=limit(turn,-1,1);invalidate();return true;
 }
}
