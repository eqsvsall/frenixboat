package com.frenix.boat;
import static java.lang.Math.*;
class Game {
 static float s(float a){return (float)sin(a);}
 static float c(float a){return (float)cos(a);}
 static float limit(float v,float a,float b){return min(b,max(a,v));}
 static float smooth(float a,float b,float v){float t=limit((v-a)/(b-a),0,1);return t*t*(3-2*t);}
 static float wave(float x,float z,float t){return .04f*s(1.4f*x+.79f*z+t*1.3f)+.044f*s(-.691f*x+1.045f*z-t*1.35f);}

 /** kecepatan maksimum (m/s): satu mesin 14 (50 km/j), dua mesin 25 (90 km/j) */
 static float top(boolean twin){return twin?25f:14f;}
 /** tenaga relatif tiap mesin pada dua mesin: mesin 1 penuh, mesin 2 sedikit di bawahnya */
 static final float[] POWER={1f,.88f};
 static final float STEER_LOCK=(float)(PI*3);

 volatile float x,z,angle,speed,time,thrust,steer,tilt=.32f,orbit=.22f,zoom=10.4f,wheel;
 volatile boolean lite,tour,reset,twin;
 volatile int day,rain,controls,cam;volatile boolean fishing;
 static final int SHIPS=8;
 /** kapal pesiar berlayar melingkar di laut: {x,z,sudut} */
 static float[] ship(int i,float t){float r=40+12*(i%3),a=t*5/r+i*2.1f;return new float[]{(i%3-1)*150+r*c(a),-860-85*i+r*s(a),a};}
 void bump(float[] p){float dx=x-p[0],dz=z-p[1],d=(float)sqrt(dx*dx+dz*dz);if(d<15&&d>.1f){x=p[0]+dx/d*15;z=p[1]+dz/d*15;speed*=.5f;}}
 volatile String name="Pelaut",message="";volatile long until;
 float yawRate,roll,pitch,bob,wind,trip,splash,bolt,planing,gasNow;
 /** putaran tiap mesin 0..1 dan sudut baling-baling (rad) */
 final float[] rpm=new float[2],prop=new float[2];
 float[] land,rocks;
 final float[] spring=new float[3],vel=new float[3];
 final Spray fx=new Spray();
 // sudut kemudi mesin tempel (rad), mengikuti setir
 float engineYaw;

 static final float[] OUT_SINGLE={0,-3.1f,.62f,-2.3f,-.62f,-2.3f,.98f,-1.0f,-.98f,-1.0f,1.1f,.4f,-1.1f,.4f,1.08f,1.9f,-1.08f,1.9f,1.04f,3.15f,-1.04f,3.15f,0,3.7f};
 static final float[] OUT_TWIN={0,-3.7f,.72f,-2.8f,-.72f,-2.8f,1.12f,-1.3f,-1.12f,-1.3f,1.32f,.4f,-1.32f,.4f,1.3f,2.2f,-1.3f,2.2f,1.25f,3.7f,-1.25f,3.7f,.8f,4.3f,-.8f,4.3f};
 float[] outline(){return twin?OUT_TWIN:OUT_SINGLE;}
 float top(){return top(twin)*1.35f;}boolean on=true;long startAt;
 void say(String text){message=text;until=System.currentTimeMillis()+3100;}
 void camera(int n){cam=n%6;if(cam==5){orbit=tilt=0;tour=false;say("Kamera kemudi kabin: geser untuk menoleh");return;}orbit=new float[]{.22f,1.38f,.03f,.21f,2.25f}[cam];tilt=new float[]{.32f,.14f,1.19f,-.19f,.19f}[cam];zoom=new float[]{10.4f,8.4f,13,8.4f,5.8f}[cam];tour=false;}
 static float rand(int i,int j,int salt){int k=i*747796405^j*(int)2891336453L^salt;k=(k^(k>>>16))*0x7feb352d;k=(k^(k>>>15))*0x846ca68b;return ((k^(k>>>16))&0xffffffffL)/4294967296f;}
 static int tile(float x){return (int)floor((x+32)/64);}
 static boolean home(int i,int j){return abs(i)<=2&&j>=-3&&j<=1;}

 // ------------------------------------------------------------------ danau diperluas
 /** daerah tengah danau yang dikosongkan dari pulau bawaan: x -92..94, z -205..70 */
 static float clear(float x,float z){
  float dx=max(0,max(-132-x,x-134)),dz=max(0,max(-216-z,z-86));
  float lake=1-smooth(0,26,(float)sqrt(dx*dx+dz*dz));
  float mx=max(0,abs(x)-18),mz=max(0,max(-240-z,z+180));
  float sx=max(0,max(100-abs(x),abs(x)-172)),sz=max(0,abs(z+70)-18);
  lake=max(lake,1-smooth(0,14,(float)sqrt(sx*sx+sz*sz)));
  return max(lake,1-smooth(0,14,(float)sqrt(mx*mx+mz*mz)));
 }
 /** turunkan medan di daerah kosong ke dasar danau. a = array vertex (stride 11) */
 static void carve(float[] a){
  for(int k=0;k+10<a.length;k+=11){
   float w=clear(a[k],a[k+2]);
   if(w<=0)continue;
   float floor=-4.2f-1.3f*(.5f+.5f*s(a[k]*.07f)*c(a[k+2]*.05f));
   a[k+1]=a[k+1]+(min(a[k+1],floor)-a[k+1])*w;
   a[k+3]*=1-w;a[k+4]=a[k+4]*(1-w)+w;a[k+5]*=1-w;
  }
 }
 /** tengah alur sungai: dari tepi utara danau (z=-224) sampai muara (z=-800) */
 static float riverX(float z){return 38*s((z+224)*.017f);}
 static float island(float x,float z){
  {
   float d=999,ax=abs(x);
   if(z<-223&&z>-800)d=abs(x-riverX(z));
   if(ax>=159&&ax<800)d=min(d,abs(z+70-34*s((ax-160)*.017f)));
   if(d<140){
    float e=d-18,y=e<0?max(-3.5f,e*.35f):min(5f,e*.2f)+.25f*s(x*.31f)*c(z*.23f);
    return y+(-6-y)*smooth(110,140,d);
   }
  }
  int i=tile(x),j=tile(z);
  // pulau liar dibuat jarang supaya perairan terbuka luas
  if(rand(i,j,9)<(z<=-800?.8f:.6f))return -6+.2f*s(x*.3f)*c(z*.2f);
  float u=x-64*i-(rand(i,j,3)-.5f)*9,v=z-64*j-(rand(i,j,4)-.5f)*9;
  float a=u/(8+rand(i,j,1)*11),b=v/(8+rand(i,j,2)*11);
  return limit((1-a*a-b*b-.14f*s(u*.45f)*c(v*.23f))*(3.2f+6*rand(i,j,6))+.22f*s(u+v*1.4f)+.07f*c(v*3),-6,11);
 }
 float height(float x,float z){
  if(!home(tile(x),tile(z)))return island(x,z);
  if(land==null)return -3;
  int lo=0,hi=148;
  while(hi-lo>1){int mid=(lo+hi)/2;if(land[mid*11]<x)lo=mid;else hi=mid;}
  int i=lo;lo=0;hi=163;
  while(hi-lo>1){int mid=(lo+hi)/2;if(land[mid*1639+2]<z)lo=mid;else hi=mid;}
  int k=i*11+lo*1639;
  float a=(x-land[k])/(land[k+11]-land[k]),b=(z-land[k+2])/(land[k+1641]-land[k+2]);
  float p=land[k+1],q=land[k+12],r=land[k+1640],t=land[k+1651];
  return a+b<1?p+(q-p)*a+(r-p)*b:t+(q-t)*(1-b)+(r-t)*(1-a);
 }
 float contact(float a,float b,float f){
  float h=-10,si=s(f),co=c(f);
  float[] outline=outline();
  for(int k=0;k<outline.length;k+=2){
   float u=a+outline[k]*co-outline[k+1]*si,v=b+outline[k]*si+outline[k+1]*co;
   h=max(h,height(u,v));
  }
  if(rocks!=null)for(int i=0;i<rocks.length;i+=3){
   float dx=rocks[i]-a,dz=rocks[i+1]-b,r=rocks[i+2];
   if(abs(dx)>r+3||abs(dz)>r+3)continue;
   float forward=dx*si-dz*co,side=dx*co+dz*si;
   float end=forward-limit(forward,-2.2f,2.2f);
   h=max(h,r*.91f+.64f-(float)sqrt(side*side+end*end));
  }
  return h;
 }
 void move(float dt){
  time+=dt;wind=rain==0?.93f:rain==1?1.27f:1.58f;
  if(reset){x=z=speed=angle=yawRate=0;reset=false;camera(0);}
  float top=top();
  float gas=on?thrust:0;
  if(tour){trip+=dt;orbit=.22f+1.44f*s(trip*.34f);tilt=.28f-.49f*(float)exp(-pow(trip-5,2));gas=trip>7&&trip<19?.7f:0;if(trip>23)camera(0);}
  gasNow=gas;
  speed+=(gas*(gas<0?top*.25f:top)-speed)*(1-(float)exp(-dt*(gas==0?.6f:twin?1.35f:1.05f)));
  yawRate+=(steer-yawRate)*(1-(float)exp(-5*dt));
  float ratio=abs(speed)/top;
  float turn=.54f+min(.5f,abs(speed)*.07f)-.2f*smooth(.55f,1f,ratio);
  float next=angle+yawRate*dt*turn*(speed<-.1?-1:1);
  if(next!=angle){float h=contact(x,z,next);if(h<-.024f||h<=contact(x,z,angle))angle=next;}
  if(abs(speed)>.001){
   float dx=s(angle)*speed*dt,dz=-c(angle)*speed*dt;
   float h=contact(x+dx,z+dz,angle);
   if(h<-.024f||h<contact(x,z,angle)){x+=dx;z+=dz;}
   else{float start=0,end=1;for(int i=0;i<6;i++){float f=(start+end)*.5f;if(contact(x+dx*f,z+dz*f,angle)<-.024f)start=f;else end=f;}x+=dx*start;z+=dz*start;speed=0;}
  }
  // mesin: putaran 0..1 per mesin (mesin 2 sedikit lebih rendah), baling-baling berputar
  int n=twin?2:1;
  for(int e=0;e<2;e++){
   float target=e<n?.1f+.9f*abs(gas)*(twin?POWER[e]:1f):0;
   rpm[e]+=(target-rpm[e])*(1-(float)exp(-dt*3.2f));
   float dir=gas<-.05f?-1:1;
   prop[e]=(prop[e]+dir*(5f+44f*rpm[e])*dt)%(2*(float)PI);
  }
  // setir terlihat, kemudi mesin mengikuti
  if(controls!=2)wheel+=(steer*PI*1.5f-wheel)*(1-(float)exp(-dt*9));
  engineYaw+=(limit(wheel/STEER_LOCK*2,-1,1)*.48f-engineYaw)*(1-(float)exp(-dt*10));
  // lambung meluncur: haluan naik di tengah transisi, lalu mendatar
  planing=smooth(.1f,.5f,ratio);
  float trim=.095f*smooth(.08f,.42f,ratio)*(1-.55f*smooth(.42f,1f,ratio));
  float a=s(angle),b=-c(angle),v=abs(speed)*.093f;
  float rise=.15f*planing;
  spring(0,.053f+rise+wave(x,z,time)*wind*(1+1.5f*min(1,rain))*(1-.5f*planing)+v*.02f,dt);
  spring(1,(wave(x+a*1.7f,z+b*1.7f,time)-wave(x-a*1.7f,z-b*1.7f,time))*wind*(1+1.5f*min(1,rain))/3.4f*(1-.6f*planing)+trim,dt);
  spring(2,(wave(x-.8f*b,z+.8f*a,time)-wave(x+.8f*b,z-.8f*a,time))*wind*(1+1.5f*min(1,rain))/1.6f-yawRate*abs(speed)*.0105f,dt);
  bob=spring[0];pitch=spring[1];roll=spring[2];splash=max(0,splash-dt*.65f);
  bolt=rain==2?max(0,1-(time%14)*6):0;
  emit(dt);
  fx.update(dt,wind);
 }
 // ------------------------------------------------------------------ cipratan air dari mesin
 float accProp,accMist,accBow,accBubble;
 final java.util.Random rnd=new java.util.Random(11);
 float rr(){return rnd.nextFloat();}
 void emit(float dt){
  float top=top();float sp=abs(speed),ratio=sp/top;
  float fx_=s(angle),fz_=-c(angle),rx=c(angle),rz=s(angle);
  int n=twin?2:1;
  boolean back=gasNow>=-.05f;
  for(int e=0;e<n;e++){
   float lx=BoatMesh.engineX(twin,e),lz=BoatMesh.propZ(twin);
   float px=x+rx*lx-fx_*lz,pz=z+rz*lx-fz_*lz;
   float power=rpm[e];
   float p2=power*power;
   // tetesan: ekor ayam jago di belakang baling-baling
   accProp+=(6+170*p2*(.55f+.45f*min(1,ratio*1.6f)))*(back?1:.18f)*dt;
   while(accProp>=1){
    accProp-=1;
    float push=back?-(2.2f+7.5f*power):.4f;
    float side=(rr()-.5f)*3.6f*(.4f+power);
    float vx=fx_*(sp*.6f+push)+rx*side,vz=fz_*(sp*.6f+push)+rz*side;
    float vy=back?2.2f+6.5f*power*rr()+rr()*1.8f:.4f+.8f*rr();
    fx.spawn(px+(rr()-.5f)*.25f,.04f,pz+(rr()-.5f)*.25f,vx,vy,vz,.055f+.09f*rr(),.4f,.62f+.3f*rr(),.85f,0);
   }
   // kabut dan buih putih
   accMist+=(4+60*p2)*(back?1:.2f)*dt;
   while(accMist>=1){
    accMist-=1;
    float push=back?-(1+3.5f*power):.2f;
    fx.spawn(px+(rr()-.5f)*.5f,.05f,pz+(rr()-.5f)*.5f,fx_*(sp*.75f+push)+rx*(rr()-.5f)*1.6f,.4f+rr()*1.1f,fz_*(sp*.75f+push)+rz*(rr()-.5f)*1.6f,.28f+.18f*rr(),1.1f,1.1f+.7f*rr(),.5f,1);
   }
  }
  // semprotan haluan saat cepat
  if(ratio>.12f){
   float L=BoatMesh.length(twin);
   accBow+=(ratio*ratio*150)*dt;
   while(accBow>=1){
    accBow-=1;
    float sg=rr()<.5f?-1:1;
    float lx=sg*(.55f+.1f*rr()),lz=-L*.5f+.9f+rr()*.6f;
    float px=x+rx*lx+fx_*(-lz),pz=z+rz*lx+fz_*(-lz);
    float out=(2.2f+4.5f*ratio)*(.6f+.8f*rr());
    fx.spawn(px,.05f,pz,rx*sg*out+fx_*sp*.55f,1.6f+3.8f*ratio*rr(),rz*sg*out+fz_*sp*.55f,.06f+.07f*rr(),.22f,.5f+.3f*rr(),.8f,0);
   }
  }
 }
 void spring(int i,float value,float dt){for(int j=0;j<4;j++){vel[i]+=((value-spring[i])*75-vel[i]*12)*dt*.25f;spring[i]+=vel[i]*dt*.25f;}}
}
