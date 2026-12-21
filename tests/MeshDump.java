package com.frenix.boat;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
/** Alat dev: tulis mesh perahu ke berkas biner untuk pratinjau desktop. Bukan bagian aplikasi. */
class MeshDump{
 static void put(DataOutputStream o,String name,BoatMesh.Part p)throws IOException{
  byte[] nm=name.getBytes("UTF-8");o.write(ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(nm.length).array());o.write(nm);
  ByteBuffer b=ByteBuffer.allocate(4+p.v.length*4+4+p.idx.length*4).order(ByteOrder.LITTLE_ENDIAN);
  b.putInt(p.v.length);for(float f:p.v)b.putFloat(f);b.putInt(p.idx.length);for(int i:p.idx)b.putInt(i);
  o.write(b.array());
 }
 public static void main(String[] a)throws Exception{
  try(DataOutputStream o=new DataOutputStream(new FileOutputStream(a[0]))){
   put(o,"HULL1",BoatMesh.buildHull(false));put(o,"HULL2",BoatMesh.buildHull(true));
   put(o,"GLASS1",BoatMesh.buildGlass(false));put(o,"GLASS2",BoatMesh.buildGlass(true));
   put(o,"DRIVER1",BoatMesh.buildDriver(false));put(o,"DRIVER2",BoatMesh.buildDriver(true));
   put(o,"WHEEL",BoatMesh.buildWheel());put(o,"OUTBOARD",BoatMesh.outboard());put(o,"PROP",BoatMesh.propeller());
  }
  for(boolean t:new boolean[]{false,true}){BoatMesh.Part h=BoatMesh.buildHull(t);System.out.println((t?"twin":"single")+" verts "+h.v.length/11+" tris "+h.idx.length/3);}
  System.out.println("prop verts "+BoatMesh.propeller().v.length/11+" outboard "+BoatMesh.outboard().v.length/11);
 }
}
