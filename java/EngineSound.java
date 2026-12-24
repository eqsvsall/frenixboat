package com.frenix.boat;
import android.media.*;
/** suara mesin disintesis: nada dari putaran, ditambah desis air */
final class EngineSound extends Thread{
 final Game g;volatile boolean run=true;
 EngineSound(Game g){super("Frenix-Engine");this.g=g;}
 @Override public void run(){
  int sr=22050,min=AudioTrack.getMinBufferSize(sr,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT);
  AudioTrack t=new AudioTrack(AudioManager.STREAM_MUSIC,sr,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT,Math.max(min,4096),AudioTrack.MODE_STREAM);
  t.play();short[] out=new short[512];double a=0,b=0;float rev=0,water=0,low=0;java.util.Random r=new java.util.Random();
  while(run){
   float target=Math.max(g.rpm[0],g.rpm[1]),speed=Math.min(1,Math.abs(g.speed)/25f);
   for(int i=0;i<out.length;i++){
    rev+=(target-rev)*.002f;double f=32+115*rev;
    a=(a+f/sr)%1;b=(b+f*(g.twin?1.012:.5)/sr)%1;
    double motor=Math.sin(a*2*Math.PI)+.5*Math.sin(a*4*Math.PI)+.3*Math.sin(a*8*Math.PI)+.45*Math.sin(b*2*Math.PI);
    float n=r.nextFloat()*2-1;low+=(n-low)*.12f;water+=(speed-water)*.001f;
    double v=motor*(.07+.12*rev)*(.82+.18*Math.sin(a*Math.PI))+low*(.04+.4*water);
    long since=System.currentTimeMillis()-g.startAt;
    if(!g.on)v=low*.4*water;
    else if(since<1100){a=(a+0)%1;double crank=Math.max(0,Math.sin(since*.001*9*2*Math.PI));v=(n*.12+Math.sin(since*.001*95*2*Math.PI)*.2)*crank;}
    out[i]=(short)(Math.max(-1,Math.min(1,v))*26000);
   }
   t.write(out,0,out.length);
  }
  t.release();
 }
}
