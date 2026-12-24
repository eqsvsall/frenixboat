package com.frenix.boat;
import java.nio.*;
import java.nio.file.*;
class Smoke{
 public static void main(String[] args)throws Exception{
  Game g=new Game(),other=new Game();
  ByteBuffer buf=ByteBuffer.wrap(Files.readAllBytes(Paths.get("assets/lake.bin"))).order(ByteOrder.LITTLE_ENDIAN);
  int n=buf.getInt();for(int i=0;i<n;i++){
   int f=buf.getInt();if(i==1){g.land=new float[f];buf.asFloatBuffer().get(g.land);Game.carve(g.land);}
   buf.position(buf.position()+4*f);int count=buf.getInt();buf.position(buf.position()+4*count);
  }
  n=buf.getInt();for(int i=0;i<n;i++){
   for(int j=0;j<2;j++){int len=buf.getInt();buf.position(buf.position()+len);}
   buf.getInt();int instances=buf.getInt();buf.position(buf.position()+instances*76);
  }
  g.rocks=new float[buf.getInt()*3];buf.asFloatBuffer().get(g.rocks);
  for(int i=0;i+2<g.rocks.length;i+=3)if(Game.clear(g.rocks[i],g.rocks[i+1])>.12f)g.rocks[i+2]=-100;
  other.land=g.land;other.rocks=g.rocks;
  System.out.println("origin clearance "+g.contact(0,0,0)+" rocks "+g.rocks.length/3);
  for(int heading=0;heading<360;heading+=10){
   g.angle=(float)Math.toRadians(heading);g.speed=g.x=g.z=0;g.thrust=1;
   for(int i=0;i<300;i++){
    g.move(1f/30);assert g.contact(g.x,g.z,g.angle)<0;assert Float.isFinite(g.x+g.z+g.roll+g.pitch);
   }
   assert Math.hypot(g.x,g.z)>1;
   float startX=g.x,startZ=g.z;
   g.thrust=-1;for(int j=0;j<32;j++)g.move(.03f);
   if(g.speed<0)assert Math.hypot(g.x-startX,g.z-startZ)>.02;
  }
  System.out.println("36 headings OK");
  float[] top=new float[2];
  for(int t=0;t<2;t++){
   g.twin=t==1;g.angle=0;g.x=g.z=0;g.speed=0;g.thrust=1;
   for(int i=0;i<900;i++){g.move(1f/30);assert g.contact(g.x,g.z,g.angle)<0:"hit "+t+" at "+g.x+","+g.z;if(g.z<-190)g.z=0;}
   top[t]=g.speed;System.out.println((t==1?"twin ":"single ")+"speed "+top[t]);
  }
  assert top[1]>top[0]*1.6f&&top[1]>20&&top[0]<=19.01f;
  g.twin=true;g.speed=0;g.thrust=0;
  Lan server=new Lan(g,111111),player=new Lan(other,222222);
  try{
   server.open("");Thread.sleep(400);player.open("127.0.0.1");Thread.sleep(650);
   System.out.println(server.status+" "+player.status+" peers "+server.people.size()+"/"+player.people.size());
   assert server.people.containsKey(222222)&&player.people.get(111111).twin;
  }finally{server.stop();player.stop();}
 }
}
