package com.frenix.boat;
/** Partikel cipratan air: tetesan (kind 0) dan buih/kabut (kind 1). Murni Java, tanpa Android. */
final class Spray {
 static final int N=1400;
 final float[] px=new float[N],py=new float[N],pz=new float[N],vx=new float[N],vy=new float[N],vz=new float[N];
 final float[] age=new float[N],life=new float[N],size=new float[N],grow=new float[N],alpha=new float[N];
 final int[] kind=new int[N];
 int head=0,live=0;
 final boolean[] on=new boolean[N];
 void spawn(float x,float y,float z,float vx,float vy,float vz,float size,float grow,float life,float alpha,int kind){
  int i=head;head=(head+1)%N;
  px[i]=x;py[i]=y;pz[i]=z;this.vx[i]=vx;this.vy[i]=vy;this.vz[i]=vz;
  age[i]=0;this.life[i]=life;this.size[i]=size;this.grow[i]=grow;this.alpha[i]=alpha;this.kind[i]=kind;on[i]=true;
 }
 void update(float dt,float wind){
  int n=0;
  for(int i=0;i<N;i++){
   if(!on[i])continue;
   age[i]+=dt;
   if(age[i]>=life[i]){on[i]=false;continue;}
   if(kind[i]==0){
    vy[i]-=9.8f*dt;
    float drag=1-.55f*dt;vx[i]*=drag;vz[i]*=drag;
    px[i]+=vx[i]*dt;py[i]+=vy[i]*dt;pz[i]+=vz[i]*dt;
    if(py[i]<.03f&&vy[i]<0){
     // jatuh ke air: berubah jadi buih kecil
     kind[i]=1;py[i]=.035f;vx[i]*=.12f;vz[i]*=.12f;vy[i]=0;age[i]=0;life[i]=.55f+.3f*(i%7)/7f;size[i]*=1.5f;grow[i]=.5f;alpha[i]*=.45f;
    }
   }else{
    float drag=1-1.4f*dt;vx[i]*=drag;vz[i]*=drag;
    vy[i]+=(.04f-py[i])*2.2f*dt;vy[i]*=1-2*dt;
    px[i]+=vx[i]*dt;py[i]+=vy[i]*dt;pz[i]+=vz[i]*dt;
    if(py[i]<.03f){py[i]=.03f;if(vy[i]<0)vy[i]=0;}
   }
   n++;
  }
  live=n;
 }
 /** isi array instance: x,y,z,ukuran,alpha per partikel. Mengembalikan jumlah. */
 int fill(float[] out){
  int k=0;
  for(int i=0;i<N;i++){
   if(!on[i])continue;
   float t=age[i]/life[i];
   float fade=(float)Math.pow(1-t,1.3);
   float grown=size[i]+grow[i]*age[i];
   float a=alpha[i]*fade*Math.min(1f,age[i]*14f+.2f);
   out[k++]=px[i];out[k++]=py[i];out[k++]=pz[i];out[k++]=grown;out[k++]=a;
  }
  return k/5;
 }
}
