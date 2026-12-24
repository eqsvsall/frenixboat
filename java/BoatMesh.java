package com.frenix.boat;
import java.util.*;
import static java.lang.Math.*;

/**
 * Perahu speedboat prosedural (tanpa file model). Murni Java, tanpa Android, supaya bisa diuji di desktop.
 * Format vertex: posisi(3) normal(3) warna(3) bahan(2) = 11 float. bahan = (metal, kekasaran).
 * Sumbu perahu: -z = haluan, +z = buritan, +x = kanan, y = atas, y=0 permukaan air.
 */
final class BoatMesh {
 static final class Part {
  final float[] v;final int[] idx;
  Part(float[] v,int[] idx){this.v=v;this.idx=idx;}
 }
 static final float PI=(float)Math.PI;
 static final int NAVY=0x0d2b45,CYAN=0x19c7b8,WHITE=0xf4f7f6,GRAY=0x8c969c,DARK=0x1a1f24,STEEL=0xc9d1d6,SAND=0xd8cfbd,ORANGE=0xff6a1a,SKIN=0xd9a37b;

 // ------------------------------------------------------------------ dimensi per varian
 static float length(boolean twin){return twin?7.4f:6.2f;}
 static float beam(boolean twin){return twin?2.7f:2.25f;}
 static float engineX(boolean twin,int e){return twin?(e==0?-.80f:.80f):0f;}
 static float sternZ(boolean twin){return length(twin)*.5f;}
 /** posisi poros putar mesin (relatif asal perahu) */
 static final float PIVOT_Y=.34f,PIVOT_DZ=.26f,PROP_DY=-.74f,PROP_DZ=.52f;
 static float propZ(boolean twin){return sternZ(twin)+PIVOT_DZ+PROP_DZ;}
 static float propY(){return PIVOT_Y+PROP_DY;}
 static float helmX(boolean twin){return twin?.66f:.56f;}
 static float dz(boolean twin){return zCockpit1(twin)+.95f;}
 static float wheelZ(boolean twin){return -.22f+dz(twin);}
 static float wheelY(){return .86f;}

 // ------------------------------------------------------------------ builder
 static final class B {
  float[] v=new float[1<<14];int n;
  int[] idx=new int[1<<14];int ni,count;
  float[] m=ident();final ArrayList<float[]> stack=new ArrayList<>();
  float cr=1,cg=1,cb=1,metal=0,rough=.5f;
  static float[] ident(){return new float[]{1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1};}
  static float[] mul(float[] a,float[] b){
   float[] r=new float[16];
   for(int c=0;c<4;c++)for(int rr=0;rr<4;rr++){float s=0;for(int k=0;k<4;k++)s+=a[k*4+rr]*b[c*4+k];r[c*4+rr]=s;}
   return r;
  }
  void col(int rgb){cr=((rgb>>16)&255)/255f;cg=((rgb>>8)&255)/255f;cb=(rgb&255)/255f;}
  void mat(float metal,float rough){this.metal=metal;this.rough=rough;}
  void style(int rgb,float metal,float rough){col(rgb);mat(metal,rough);}
  void push(){stack.add(m.clone());}
  void pop(){m=stack.remove(stack.size()-1);}
  void tr(float x,float y,float z){float[] t=ident();t[12]=x;t[13]=y;t[14]=z;m=mul(m,t);}
  void sc(float x,float y,float z){float[] t=ident();t[0]=x;t[5]=y;t[10]=z;m=mul(m,t);}
  void rot(float deg,float x,float y,float z){
   float l=(float)sqrt(x*x+y*y+z*z);x/=l;y/=l;z/=l;
   float a=(float)toRadians(deg),c=(float)cos(a),s=(float)sin(a),k=1-c;
   float[] t=ident();
   t[0]=c+x*x*k;t[1]=y*x*k+z*s;t[2]=z*x*k-y*s;
   t[4]=x*y*k-z*s;t[5]=c+y*y*k;t[6]=z*y*k+x*s;
   t[8]=x*z*k+y*s;t[9]=y*z*k-x*s;t[10]=c+z*z*k;
   m=mul(m,t);
  }
  int vert(float x,float y,float z,float nx,float ny,float nz,float r,float g,float b,float me,float ro){
   float px=m[0]*x+m[4]*y+m[8]*z+m[12],py=m[1]*x+m[5]*y+m[9]*z+m[13],pz=m[2]*x+m[6]*y+m[10]*z+m[14];
   float a=m[0],bb=m[4],c=m[8],d=m[1],e=m[5],f=m[9],gg=m[2],h=m[6],i=m[10];
   float k00=e*i-f*h,k01=-(d*i-f*gg),k02=d*h-e*gg,k10=-(bb*i-c*h),k11=a*i-c*gg,k12=-(a*h-bb*gg),k20=bb*f-c*e,k21=-(a*f-c*d),k22=a*e-bb*d;
   float det=a*k00+bb*k01+c*k02,sg=det<0?-1:1;
   float qx=(k00*nx+k10*ny+k20*nz)*sg,qy=(k01*nx+k11*ny+k21*nz)*sg,qz=(k02*nx+k12*ny+k22*nz)*sg;
   float l=(float)sqrt(qx*qx+qy*qy+qz*qz);if(l<1e-8f){qx=0;qy=1;qz=0;l=1;}
   if(n+11>v.length)v=Arrays.copyOf(v,v.length*2);
   v[n++]=px;v[n++]=py;v[n++]=pz;v[n++]=qx/l;v[n++]=qy/l;v[n++]=qz/l;v[n++]=r;v[n++]=g;v[n++]=b;v[n++]=me;v[n++]=ro;
   return count++;
  }
  int vert(float x,float y,float z,float nx,float ny,float nz){return vert(x,y,z,nx,ny,nz,cr,cg,cb,metal,rough);}
  void tri(int a,int b,int c){
   if(ni+3>idx.length)idx=Arrays.copyOf(idx,idx.length*2);
   idx[ni++]=a;idx[ni++]=b;idx[ni++]=c;
  }
  void quad(int a,int b,int c,int d){tri(a,b,c);tri(c,b,d);}
  Part part(){return new Part(Arrays.copyOf(v,n),Arrays.copyOf(idx,ni));}

  /** kisi vertex P[i][j]={x,y,z}; normal halus; warna/bahan per segmen j */
  void grid(float[][][] P,boolean wrapJ,int[] segCol,float[] segMetal,float[] segRough){
   int I=P.length,J=P[0].length;
   float[][][] N=new float[I][J][3];
   for(int i=0;i<I;i++)for(int j=0;j<J;j++){
    float[] a=P[min(I-1,i+1)][j],b=P[max(0,i-1)][j];
    float[] c=wrapJ?P[i][(j+1)%J]:P[i][min(J-1,j+1)],d=wrapJ?P[i][(j+J-1)%J]:P[i][max(0,j-1)];
    float ux=a[0]-b[0],uy=a[1]-b[1],uz=a[2]-b[2],wx=c[0]-d[0],wy=c[1]-d[1],wz=c[2]-d[2];
    float nx=uy*wz-uz*wy,ny=uz*wx-ux*wz,nz=ux*wy-uy*wx;
    float l=(float)sqrt(nx*nx+ny*ny+nz*nz);
    if(l<1e-9f){N[i][j][1]=1;}else{N[i][j][0]=nx/l;N[i][j][1]=ny/l;N[i][j][2]=nz/l;}
   }
   // normal titik degenerat (ujung haluan) ikut tetangga
   for(int i=0;i<I;i++)for(int j=0;j<J;j++)if(N[i][j][0]==0&&N[i][j][1]==1&&N[i][j][2]==0&&I>1){
    int o=i==0?1:i-1;N[i][j]=N[o][j].clone();
   }
   int segs=wrapJ?J:J-1;
   for(int i=0;i<I-1;i++)for(int j=0;j<segs;j++){
    int j2=(j+1)%J;
    int s=min(j,segCol.length-1);
    float cr=((segCol[s]>>16)&255)/255f,cg=((segCol[s]>>8)&255)/255f,cb=(segCol[s]&255)/255f;
    float me=segMetal==null?0:segMetal[min(s,segMetal.length-1)],ro=segRough==null?.4f:segRough[min(s,segRough.length-1)];
    int a=vert(P[i][j][0],P[i][j][1],P[i][j][2],N[i][j][0],N[i][j][1],N[i][j][2],cr,cg,cb,me,ro);
    int b=vert(P[i+1][j][0],P[i+1][j][1],P[i+1][j][2],N[i+1][j][0],N[i+1][j][1],N[i+1][j][2],cr,cg,cb,me,ro);
    int c=vert(P[i][j2][0],P[i][j2][1],P[i][j2][2],N[i][j2][0],N[i][j2][1],N[i][j2][2],cr,cg,cb,me,ro);
    int d=vert(P[i+1][j2][0],P[i+1][j2][1],P[i+1][j2][2],N[i+1][j2][0],N[i+1][j2][1],N[i+1][j2][2],cr,cg,cb,me,ro);
    quad(a,b,c,d);
   }
  }
  void grid(float[][][] P,boolean wrapJ){
   int segs=wrapJ?P[0].length:P[0].length-1;
   int[] c=new int[segs];float[] me=new float[segs],ro=new float[segs];
   int rgb=((int)(cr*255)<<16)|((int)(cg*255)<<8)|(int)(cb*255);
   Arrays.fill(c,rgb);Arrays.fill(me,metal);Arrays.fill(ro,rough);
   grid(P,wrapJ,c,me,ro);
  }

  // ---- primitif (di ruang lokal, lalu ditransformasi) ----
  void box(float cx,float cy,float cz,float sx,float sy,float sz){
   float[] c={cx,cy,cz},h={sx*.5f,sy*.5f,sz*.5f};float r=Math.min(.07f,.6f*Math.min(h[0],Math.min(h[1],h[2])));
   for(int k=0;k<3;k++)for(int sg=-1;sg<=1;sg+=2){
    int i1=(k+1)%3,i2=(k+2)%3;int[][] id=new int[6][6];
    for(int u=0;u<6;u++)for(int w=0;w<6;w++){
     float[] q=new float[3],in=new float[3],nn=new float[3];q[k]=sg*h[k];q[i1]=edge(u,h[i1],r);q[i2]=edge(w,h[i2],r);
     float len=0;for(int e=0;e<3;e++){in[e]=Math.max(r-h[e],Math.min(h[e]-r,q[e]));nn[e]=q[e]-in[e];len+=nn[e]*nn[e];}
     len=(float)Math.sqrt(len);for(int e=0;e<3;e++)nn[e]/=len;
     id[u][w]=vert(c[0]+in[0]+nn[0]*r,c[1]+in[1]+nn[1]*r,c[2]+in[2]+nn[2]*r,nn[0],nn[1],nn[2]);
    }
    for(int u=0;u<5;u++)for(int w=0;w<5;w++){tri(id[u][w],id[u+1][w],id[u+1][w+1]);tri(id[u][w],id[u+1][w+1],id[u][w+1]);}
   }
  }
  float edge(int i,float h,float r){float[] e={-h,-h+.35f*r,-h+r,h-r,h-.35f*r,h};return e[i];}
  /** silinder sepanjang sumbu Y dari y=0..h, radius r0 (bawah) r1 (atas) */
  void cyl(float r0,float r1,float h,int seg,boolean caps){
   float slope=(r0-r1)/h;
   int[] lo=new int[seg+1],hi=new int[seg+1];
   for(int i=0;i<=seg;i++){
    float a=2*PI*i/seg,c=(float)cos(a),s=(float)sin(a);
    float nl=(float)sqrt(1+slope*slope);
    lo[i]=vert(c*r0,0,s*r0,c/nl,slope/nl,s/nl);hi[i]=vert(c*r1,h,s*r1,c/nl,slope/nl,s/nl);
   }
   for(int i=0;i<seg;i++)quad(lo[i],hi[i],lo[i+1],hi[i+1]);
   if(caps){
    int cb=vert(0,0,0,0,-1,0),ct=vert(0,h,0,0,1,0);
    int[] a=new int[seg+1],b=new int[seg+1];
    for(int i=0;i<=seg;i++){float an=2*PI*i/seg;a[i]=vert((float)cos(an)*r0,0,(float)sin(an)*r0,0,-1,0);b[i]=vert((float)cos(an)*r1,h,(float)sin(an)*r1,0,1,0);}
    for(int i=0;i<seg;i++){tri(cb,a[i],a[i+1]);tri(ct,b[i],b[i+1]);}
   }
  }
  /** batang dari titik a ke b */
  void rod(float ax,float ay,float az,float bx,float by,float bz,float r,int seg){
   seg=Math.max(seg,6);
   float dx=bx-ax,dy=by-ay,dz=bz-az,len=(float)sqrt(dx*dx+dy*dy+dz*dz);
   if(len<1e-5f)return;
   push();tr(ax,ay,az);
   float cx=dz,cz=-dx; // sumbu rotasi = Y x d
   float sl=(float)sqrt(cx*cx+cz*cz);
   if(sl>1e-6f)rot((float)toDegrees(acos(max(-1,min(1,dy/len)))),cx,0,cz);
   else if(dy<0)rot(180,1,0,0);
   cyl(r,r,len,seg,true);pop();
  }
  void sphere(float cx,float cy,float cz,float rx,float ry,float rz,int seg){
   seg=Math.max(seg,14);int rings=seg/2;float[][][] P=new float[rings+1][seg+1][3];
   push();tr(cx,cy,cz);sc(rx,ry,rz);
   int[] ids=new int[(rings+1)*(seg+1)];
   for(int i=0;i<=rings;i++)for(int j=0;j<=seg;j++){
    float p=PI*i/rings,a=2*PI*j/seg;
    float x=(float)(sin(p)*cos(a)),y=(float)cos(p),z=(float)(sin(p)*sin(a));
    ids[i*(seg+1)+j]=vert(x,y,z,x,y,z);
   }
   for(int i=0;i<rings;i++)for(int j=0;j<seg;j++){
    int a=ids[i*(seg+1)+j],b=ids[(i+1)*(seg+1)+j],c=ids[i*(seg+1)+j+1],d=ids[(i+1)*(seg+1)+j+1];
    quad(a,b,c,d);
   }
   pop();
  }
  /** torus di bidang XY (sumbu Z) */
  void torus(float R,float r,int ring,int tube){
   int[][] id=new int[ring+1][tube+1];
   for(int i=0;i<=ring;i++)for(int j=0;j<=tube;j++){
    float a=2*PI*i/ring,b=2*PI*j/tube;
    float cx=(float)cos(a),cy=(float)sin(a);
    float nx=cx*(float)cos(b),ny=cy*(float)cos(b),nz=(float)sin(b);
    id[i][j]=vert((R+r*(float)cos(b))*cx,(R+r*(float)cos(b))*cy,r*(float)sin(b),nx,ny,nz);
   }
   for(int i=0;i<ring;i++)for(int j=0;j<tube;j++)quad(id[i][j],id[i+1][j],id[i][j+1],id[i+1][j+1]);
  }
  /** lathe: profil {radius,y}, penampang elips rx*rz */
  void lathe(float[][] prof,float ex,float ez,int seg){
   float[][][] P=new float[prof.length][seg+1][3];
   for(int i=0;i<prof.length;i++)for(int j=0;j<=seg;j++){
    float a=2*PI*j/seg;P[i][j]=new float[]{(float)cos(a)*prof[i][0]*ex,prof[i][1],(float)sin(a)*prof[i][0]*ez};
   }
   push();gridT(P,true);pop();
  }
  /** grid dengan titik ditransformasi oleh m */
  void gridT(float[][][] P,boolean wrap){
   float[] keep=m;
   float[][][] Q=new float[P.length][P[0].length][3];
   for(int i=0;i<P.length;i++)for(int j=0;j<P[0].length;j++){
    float x=P[i][j][0],y=P[i][j][1],z=P[i][j][2];
    Q[i][j]=new float[]{keep[0]*x+keep[4]*y+keep[8]*z+keep[12],keep[1]*x+keep[5]*y+keep[9]*z+keep[13],keep[2]*x+keep[6]*y+keep[10]*z+keep[14]};
   }
   m=ident();grid(Q,wrap);m=keep;
  }
  /** prisma ekstrusi sepanjang X dari poligon (z,y) */
  void extrudeX(float[] zy,float x0,float x1){
   int k=zy.length/2;
   for(int i=0;i<k;i++){
    int j=(i+1)%k;
    float z0=zy[i*2],y0=zy[i*2+1],z1=zy[j*2],y1=zy[j*2+1];
    float ny=-(z1-z0),nz=(y1-y0);float l=(float)sqrt(ny*ny+nz*nz);if(l<1e-6f)continue;ny/=l;nz/=l;
    // normal keluar tergantung orientasi; shader dua sisi jadi aman
    int a=vert(x0,y0,z0,0,nz,ny),b=vert(x1,y0,z0,0,nz,ny),c=vert(x0,y1,z1,0,nz,ny),d=vert(x1,y1,z1,0,nz,ny);
    quad(a,b,c,d);
   }
   for(int s=0;s<2;s++){
    float x=s==0?x0:x1,nx=s==0?-1:1;
    int[] id=new int[k];for(int i=0;i<k;i++)id[i]=vert(x,zy[i*2+1],zy[i*2],nx,0,0);
    for(int i=1;i<k-1;i++)tri(id[0],id[i],id[i+1]);
   }
  }
 }

 // ------------------------------------------------------------------ profil lambung
 static float sm(float a,float b,float t){t=max(0,min(1,(t-a)/(b-a)));return t*t*(3-2*t);}
 static float lerp(float a,float b,float t){return a+(b-a)*t;}
 static float halfSheer(float t,float B){
  float u=min(1f,t/.50f);float f=(float)pow(sin(u*PI/2),.62);
  if(t>.55f)f*=1-.05f*((t-.55f)/.45f);
  return B*.5f*f;
 }
 static float sheerY(float t){return .66f+.22f*(float)pow(1-t,2.4)-.03f*(float)sin(t*PI);}
 static float keelY(float t){return lerp(.46f,-.34f,sm(0,.30f,t));}
 static float chineW(float t,float B){return halfSheer(t,B)*(.80f+.16f*sm(.3f,.8f,t));}
 static float deadrise(float t){return lerp(.78f,.30f,sm(0,.75f,t));}
 /** titik penampang di stasiun t: dari sisi kiri sheer, turun ke lunas, naik ke kanan sheer */
 static float[][] section(float t,float z,float B){
  float wS=halfSheer(t,B),wC=chineW(t,B),yK=keelY(t),yC=max(yK,lerp(.40f,-.02f,sm(0,.6f,t))),yS=sheerY(t);
  float[] us={0,.14f,.60f,.72f,1f};
  ArrayList<float[]> half=new ArrayList<>();
  // dari lunas ke chine
  half.add(new float[]{0,yK,z});
  half.add(new float[]{wC*.52f,lerp(yK,yC,.46f)-.01f,z});
  half.add(new float[]{wC,yC,z});
  for(int i=1;i<us.length;i++){float u=us[i];half.add(new float[]{lerp(wC,wS,(float)pow(u,.9)),lerp(yC,yS,u),z});}
  int h=half.size();float[][] out=new float[h*2-1][];
  for(int i=0;i<h;i++){
   out[h-1+i]=half.get(i);
   float[] p=half.get(i);out[h-1-i]=new float[]{-p[0],p[1],p[2]};
  }
  return out;
 }
 static void hull(B b,boolean twin){
  float L=length(twin),B2=beam(twin);int NS=56;
  float[][][] P=null;
  for(int k=0;k<NS;k++){
   float t=(float)k/(NS-1);t=(float)pow(t,1.0);float z=-L*.5f+t*L;
   float[][] s=section(t,z,B2);
   if(P==null)P=new float[NS][s.length][];
   P[k]=s;
  }
  // warna per segmen: urutan dari kiri sheer ke kanan sheer (simetris)
  int J=P[0].length,segs=J-1;int[] sc=new int[segs];float[] me=new float[segs],ro=new float[segs];
  int h=(J+1)/2;
  int[] hc={WHITE,WHITE,WHITE,WHITE,0xd40f1e,0xd40f1e};
  float[] hr={.55f,.55f,.2f,.1f,.1f,.1f};
  for(int s=0;s<segs;s++){
   int sIdx=s<h-1?(h-2-s):(s-(h-1));
   sc[s]=hc[sIdx];ro[s]=hr[sIdx];me[s]=0;
  }
  b.grid(P,false,sc,me,ro);
  for(int k=0;k<NS-1;k++){float[][] p=P[k],q=P[k+1];for(int side=0;side<2;side++){
   int top=side==0?0:J-1,chine=side==0?h-1-2:h-1+2;float o=side==0?-1:1;
   if(k>NS*.62&&k<NS*.9){int in=side==0?1:J-2;b.style(0x101114,0,.2f);b.rod(p[in][0]+o*.012f,p[in][1],p[in][2],q[in][0]+o*.012f,q[in][1],q[in][2],.015f+.05f*(k-NS*.62f)/(NS*.28f),6);}
   b.style(STEEL,1,.2f);b.rod(p[top][0]+o*.015f,p[top][1],p[top][2],q[top][0]+o*.015f,q[top][1],q[top][2],.035f,8);
   b.style(STEEL,1,.15f);b.rod(p[chine][0]+o*.01f,p[chine][1],p[chine][2],q[chine][0]+o*.01f,q[chine][1],q[chine][2],.022f,6);
  }}
  b.style(0x101114,0,.2f);
  for(int side=0;side<2;side++)for(int k=(int)(NS*.7f);k<NS*.86f;k++){int top=side==0?1:J-2,in=side==0?2:J-3;float o=side==0?-.016f:.016f;
   float u=(k-NS*.7f)/(NS*.16f),v=u+1f/(NS*.16f);float[] p=P[k][top],q=P[k][in],r=P[k+1][top],t=P[k+1][in];
   b.rod(lerp(q[0],p[0],u)+o,lerp(q[1],p[1],u),p[2],lerp(t[0],r[0],v)+o,lerp(t[1],r[1],v),r[2],.012f+.028f*u,6);}
  // transom: pita horizontal antara titik kiri dan kanan yang setinggi
  float z=L*.5f;float[][] sec=P[NS-1];
  int half=sec.length/2,last=sec.length-1;
  for(int j=0;j<half;j++){
   int col=sc[j];
   float cr=((col>>16)&255)/255f,cg=((col>>8)&255)/255f,cb=(col&255)/255f,rr=ro[j];
   int a=b.vert(sec[j][0],sec[j][1],z,0,0,1,cr,cg,cb,0,rr);
   int bb=b.vert(sec[last-j][0],sec[last-j][1],z,0,0,1,cr,cg,cb,0,rr);
   if(j<half-1){
    int c=b.vert(sec[j+1][0],sec[j+1][1],z,0,0,1,cr,cg,cb,0,rr);
    int d=b.vert(sec[last-j-1][0],sec[last-j-1][1],z,0,0,1,cr,cg,cb,0,rr);
    b.quad(a,bb,c,d);
   }else{
    int k=b.vert(sec[half][0],sec[half][1],z,0,0,1,cr,cg,cb,0,rr);
    b.tri(a,bb,k);
   }
  }
 }

 // ------------------------------------------------------------------ geladak, kokpit
 static float tOf(float z,boolean twin){return (z+length(twin)*.5f)/length(twin);}
 static float zCockpit1(boolean twin){return twin?-.75f:-.35f;}
 static float zCockpit2(boolean twin){return twin?2.85f:2.05f;}
 static float floorY(){return .16f;}
 static void deck(B b,boolean twin,float z0,float z1,int stations,int color,float rough){
  deck(b,twin,z0,z1,stations,color,rough,-1,1);}
 static void deck(B b,boolean twin,float z0,float z1,int stations,int color,float rough,float lo,float hi){
  float L=length(twin),B2=beam(twin);
  float t0=tOf(z0,twin),t1=tOf(z1,twin);
  int NJ=9;
  float[][][] P=new float[stations][NJ][];
  for(int k=0;k<stations;k++){
   float t=lerp(t0,t1,(float)k/(stations-1));float z=-L*.5f+t*L;
   float wS=halfSheer(t,B2)*.992f,yS=sheerY(t)+.004f;
   for(int j=0;j<NJ;j++){
    float u=lerp(lo,hi,(float)j/(NJ-1));
    float x=u*wS;float y=yS+.075f*(1-u*u)*sm(0,.15f,t)*(1-.4f*sm(.8f,1f,t));
    P[k][j]=new float[]{x,y,z};
   }
  }
  b.col(color);b.mat(0,rough);b.grid(P,false);
 }
 static void cockpit(B b,boolean twin){
  float L=length(twin),B2=beam(twin);
  float z0=zCockpit1(twin),z1=zCockpit2(twin);float t0=tOf(z0,twin),t1=tOf(z1,twin);
  int NS=14;int NJ=8;float fy=floorY();
  float[][][] P=new float[NS][NJ][];
  for(int k=0;k<NS;k++){
   float t=lerp(t0,t1,(float)k/(NS-1));float z=-L*.5f+t*L;
   float wS=halfSheer(t,B2),yS=sheerY(t)+.004f;
   float[] xs={-wS*.992f,-(wS-.07f),-(wS-.085f),-(wS-.13f),(wS-.13f),(wS-.085f),(wS-.07f),wS*.992f};
   float[] ys={yS,yS,lerp(fy,yS,.55f),fy,fy,lerp(fy,yS,.55f),yS,yS};
   for(int j=0;j<NJ;j++)P[k][j]=new float[]{xs[j],ys[j],z};
  }
  int[] c={WHITE,0xb9c4cc,0xb9c4cc,0x39454c,0xb9c4cc,0xb9c4cc,WHITE};
  float[] ro={.1f,.6f,.6f,.85f,.6f,.6f,.1f};
  b.grid(P,false,c,null,ro);
 }

 // ------------------------------------------------------------------ perabot
 static void seat(B b,float x,float z,float w,boolean back,int color){
  b.push();b.tr(x,0,z);
  b.style(0x2a3138,0,.5f);b.box(0,.26f,0,w*.7f,.20f,.38f);
  b.style(color,0,.65f);b.sphere(0,.43f,0,w*.54f,.10f,.28f,20);
  b.style(0xd40f1e,0,.45f);for(int g=-1;g<=1;g+=2)b.sphere(g*w*.45f,.47f,0,.05f,.07f,.25f,10);
  if(back){
   b.push();b.tr(0,.60f,.28f);b.rot(10,1,0,0);
   b.style(color,0,.65f);b.sphere(0,.24f,0,w*.52f,.32f,.10f,20);
   b.style(0xd40f1e,0,.45f);for(int g=-1;g<=1;g+=2)b.sphere(g*w*.43f,.22f,-.04f,.055f,.27f,.08f,10);
   b.style(color,0,.65f);b.sphere(0,.60f,0,w*.3f,.12f,.08f,14);
   b.pop();
  }
  b.pop();
 }
 static void helm(B b,boolean twin){
  float hx=helmX(twin),wS=halfSheer(.45f,beam(twin))-.09f;
  float z0=zCockpit1(twin);
  // konsol penuh lebar
  b.style(WHITE,0,.18f);
  b.extrudeX(new float[]{z0,floorY(),z0,.78f,z0+.12f,.88f,z0+.46f,.80f,z0+.58f,.62f,z0+.58f,floorY()},-wS*.83f,wS*.83f);
  // panel instrumen
  b.style(0x15191d,0,.35f);b.push();b.tr(0,.0f,0);
  b.box(0,.74f,z0+.585f,wS*1.7f,.22f,.012f);
  b.pop();
  // jam analog (speedometer & tachometer)
  for(int i=0;i<3;i++){
   float gx=hx+(i-1)*.20f;
   b.push();b.tr(gx,.745f,z0+.60f);b.rot(90,1,0,0);
   b.style(0x2a3136,.6f,.3f);b.cyl(.085f,.085f,.015f,20,true);
   b.tr(0,.012f,0);b.style(0x0a0d10,0,.5f);b.cyl(.07f,.07f,.006f,20,true);
   b.tr(0,.008f,0);b.style(CYAN,0,.3f);b.cyl(.012f,.012f,.004f,10,true);
   b.pop();
  }
  // layar kecil di tengah
  b.style(0x06222c,0,.1f);b.box(-.30f,.74f,z0+.595f,.26f,.15f,.01f);
  b.style(CYAN,0,.3f);b.box(-.30f,.74f,z0+.6f,.2f,.008f,.003f);
  // tuas gas dan tombol
  b.style(STEEL,1,.25f);b.box(hx+.52f,.58f,z0+.80f,.16f,.05f,.30f);

  // lampu navigasi: merah kiri, hijau kanan
  b.style(0xff2a2a,0,.1f);b.sphere(-wS+.05f,.92f,z0+.2f,.04f,.04f,.04f,10);
  b.style(0x22ff66,0,.1f);b.sphere(wS-.05f,.92f,z0+.2f,.04f,.04f,.04f,10);
  b.style(0x15191d,0,.4f);b.box(hx+.29f,.76f,z0+.63f,.11f,.10f,.14f);
  b.style(STEEL,1,.15f);b.sphere(hx-.27f,.78f,z0+.59f,.035f,.035f,.02f,16);b.box(hx-.27f,.78f,z0+.625f,.012f,.045f,.05f);
  // detail: tempat gelas, speaker, tambatan tali, antena, tangga buritan
  for(int g=-1;g<=1;g+=2){
   b.style(STEEL,1,.15f);b.push();b.tr(g*.16f,.90f,z0+.42f);b.torus(.042f,.008f,24,8);b.pop();
   b.style(0x0d0f12,0,.4f);b.sphere(g*wS*.82f,.66f,z0+.9f,.025f,.085f,.085f,20);
   float L=length(twin),B2=beam(twin);for(float z:new float[]{-L*.36f,L*.42f}){float t=tOf(z,twin),x=g*halfSheer(t,B2)*.9f,y=sheerY(t)+.1f;
    b.style(STEEL,1,.12f);b.rod(x,y,z-.09f,x,y,z+.09f,.016f,10);b.rod(x,y-.06f,z-.035f,x,y,z-.035f,.012f,8);b.rod(x,y-.06f,z+.035f,x,y,z+.035f,.012f,8);}
   b.style(STEEL,1,.18f);b.rod(g*.14f,.55f,L*.5f+.07f,g*.14f,-.12f,L*.5f+.12f,.018f,10);
  }
  for(int k=0;k<3;k++)b.rod(-.14f,.04f+k*.17f,length(twin)*.5f+.1f,.14f,.04f+k*.17f,length(twin)*.5f+.1f,.015f,8);
  b.rod(-wS*.8f,.9f,z0+.5f,-wS*.86f,2.0f,z0+.8f,.007f,8);
  // kompas kubah dan dasbor anti-silau
  b.style(0x15191d,0,.7f);b.box(0,.884f,z0+.22f,wS*1.8f,.012f,.2f);
  b.style(0x0a0d10,.4f,.08f);b.sphere(hx,.91f,z0+.24f,.06f,.045f,.06f,14);
  // kaca depan: bingkai
  b.style(STEEL,1,.14f);
  for(int i=0;i<21;i++){float[][] q=shield(i,z0,wS);
   if(i%5==0)b.rod(q[0][0],q[0][1],q[0][2],q[1][0],q[1][1],q[1][2],.02f,8);
   if(i<20){float[][] r=shield(i+1,z0,wS);for(int e=0;e<2;e++)b.rod(q[e][0],q[e][1],q[e][2],r[e][0],r[e][1],r[e][2],.022f,8);}}
 }
 /** {bawah, atas} kaca ke-i dari 0..20 */
 static float[][] shield(int i,float z0,float wS){
  float wy=.88f,w=wS-.02f;
  if(i<4||i>16){int k=i<4?4-i:i-16;float x=(i<4?-w:w),f=k/4f,z=z0+.12f+.26f+f*.75f;
   return new float[][]{{x,wy,z0+.12f+f*.85f},{x,wy+.42f-.30f*f,z}};}
  float u=(i-10)/6f,h=.50f-.06f*u*u*u*u,bow=.22f*(1-u*u);
  return new float[][]{{u*w,wy,z0+.12f-bow},{u*w,wy+h,z0+.38f-bow*.8f}};
 }
 static BoatMesh.Part glass(boolean twin){
  B b=new B();
  float z0=zCockpit1(twin),wS=halfSheer(.45f,beam(twin))-.09f;
  float[][][] P=new float[2][21][];
  for(int i=0;i<21;i++){float[][] q=shield(i,z0,wS);P[0][i]=q[0];P[1][i]=q[1];}
  b.style(0x6f9fb4,0,.03f);b.grid(P,false);
  return b.part();
 }
 static void wheelPart(B b){
  b.style(0x15191d,0,.4f);b.torus(.19f,.017f,36,8);
  b.style(STEEL,1,.25f);
  for(int i=0;i<3;i++){b.push();b.rot(i*120+90,0,0,1);b.box(0,.095f,0,.026f,.19f,.02f);b.pop();}
  b.push();b.rot(90,1,0,0);b.style(0x2a3136,.8f,.3f);b.cyl(.045f,.05f,.04f,14,true);b.pop();
  b.style(CYAN,0,.3f);b.box(0,.19f,0,.04f,.03f,.04f);
 }
 static void driver(B b,boolean twin){
  float hx=helmX(twin);
  b.push();b.tr(hx,0,dz(twin));
  // kaki
  b.style(0x2f4a63,0,.8f);for(int g=-1;g<=1;g+=2)b.sphere(g*.11f,.58f,-.05f,.068f,.068f,.068f,12);
  b.rod(-.11f,.57f,.40f,-.11f,.58f,-.05f,.065f,10);b.rod(.11f,.57f,.40f,.11f,.58f,-.05f,.065f,10);
  b.rod(-.11f,.58f,-.05f,-.11f,.24f,-.10f,.055f,10);b.rod(.11f,.58f,-.05f,.11f,.24f,-.10f,.055f,10);
  b.style(0xf2f2f2,0,.7f);b.box(-.11f,.17f,-.13f,.10f,.06f,.22f);b.box(.11f,.17f,-.13f,.10f,.06f,.22f);
  // pinggul, badan, bahu, leher
  b.style(0x2f4a63,0,.8f);b.sphere(0,.60f,.40f,.17f,.10f,.14f,16);
  b.style(0xf2f2f2,0,.8f);b.sphere(0,.82f,.40f,.155f,.25f,.115f,20);b.sphere(0,1.02f,.39f,.215f,.10f,.115f,20);
  b.style(ORANGE,0,.7f);for(int g=-1;g<=1;g+=2){b.sphere(g*.085f,.90f,.33f,.085f,.18f,.075f,16);b.sphere(g*.085f,.90f,.46f,.085f,.19f,.07f,16);}
  b.style(0x15191d,0,.5f);b.box(0,.82f,.255f,.26f,.025f,.012f);
  b.style(SKIN,0,.55f);b.rod(0,1.08f,.39f,0,1.19f,.385f,.045f,12);
  // kepala, rambut, telinga, hidung, kacamata, topi
  b.sphere(0,1.27f,.38f,.090f,.112f,.098f,22);b.sphere(0,1.26f,.278f,.018f,.026f,.022f,10);
  for(int g=-1;g<=1;g+=2)b.sphere(g*.092f,1.27f,.39f,.016f,.028f,.02f,8);
  b.style(0x1b120c,0,.8f);b.sphere(0,1.295f,.415f,.098f,.095f,.085f,18);
  b.style(0x0b0d10,.5f,.08f);b.box(0,1.29f,.285f,.15f,.032f,.016f);
  b.style(NAVY,0,.6f);b.sphere(0,1.355f,.385f,.102f,.055f,.108f,18);b.box(0,1.345f,.275f,.14f,.014f,.09f);
  // lengan ke setir
  b.style(ORANGE,0,.75f);
  b.rod(-.20f,1.06f,.40f,-.17f,.90f,.10f,.05f,10);b.rod(.20f,1.06f,.40f,.17f,.90f,.10f,.05f,10);
  b.style(0x2c2f33,0,.7f);b.rod(-.17f,.90f,.10f,-.17f,.88f,-.14f,.044f,10);b.rod(.17f,.90f,.10f,.17f,.88f,-.14f,.044f,10);
  b.style(SKIN,0,.6f);b.sphere(-.17f,.88f,-.16f,.045f,.045f,.045f,8);b.sphere(.17f,.88f,-.16f,.045f,.045f,.045f,8);
  b.pop();
 }
 static void rails(B b,boolean twin){
  float L=length(twin),B2=beam(twin);
  b.style(STEEL,1,.18f);
  float z0=zCockpit1(twin);float t1=tOf(z0,twin);
  for(int side=-1;side<=1;side+=2){
   float[][] pts=new float[12][];
   for(int i=0;i<12;i++){
    float t=lerp(.12f,t1,(float)i/11);float z=-L*.5f+t*L;
    pts[i]=new float[]{side*(halfSheer(t,B2)*.985f-.02f),sheerY(t)+.30f,z};
   }
   for(int i=0;i<11;i++)b.rod(pts[i][0],pts[i][1],pts[i][2],pts[i+1][0],pts[i+1][1],pts[i+1][2],.014f,6);
   for(int i=0;i<12;i+=3)b.rod(pts[i][0],pts[i][1]-.30f,pts[i][2],pts[i][0],pts[i][1],pts[i][2],.014f,6);
   // pegangan buritan
  }
  // pengait haluan dan lampu navigasi
  float zb=-L*.5f+.55f;
  b.style(STEEL,1,.2f);b.box(0,sheerY(tOf(zb,twin))+.1f,zb,.16f,.025f,.07f);
  b.style(0xff2d2d,0,.3f);b.sphere(-halfSheer(.12f,B2)+.05f,sheerY(.12f)+.07f,-L*.5f+.9f,.03f,.03f,.03f,8);
  b.style(0x2dff6a,0,.3f);b.sphere(halfSheer(.12f,B2)-.05f,sheerY(.12f)+.07f,-L*.5f+.9f,.03f,.03f,.03f,8);
 }
 static void interior(B b,boolean twin){
  float hx=helmX(twin);float z0=zCockpit1(twin),z1=zCockpit2(twin);
  float wS=halfSheer(.5f,beam(twin))-.1f;
  // kursi pengemudi dan penumpang depan
  seat(b,hx,.40f+dz(twin),.5f,true,0xdfe6ea);
  seat(b,-hx,.40f+dz(twin),.5f,true,0xdfe6ea);
  // bangku belakang
  float zb=z1-.45f;
  b.style(0x2a3138,0,.5f);b.box(0,.26f,zb,wS*2,.20f,.55f);
  b.style(0xdfe6ea,0,.65f);b.box(0,.43f,zb,wS*2-.06f,.14f,.56f);
  b.push();b.tr(0,.65f,zb+.30f);b.rot(8,1,0,0);b.box(0,0,0,wS*2-.06f,.40f,.13f);b.pop();
  b.style(CYAN,0,.5f);b.box(0,.43f,zb-.275f,wS*2-.06f,.018f,.012f);
  // lantai dek: garis pinstripe
  b.style(0x2c353b,0,.9f);b.box(0,floorY()+.004f,(z0+z1)*.5f,wS*1.2f,.006f,(z1-z0)-.4f);
  // bantalan jemur di dek belakang
  b.style(0xdfe6ea,0,.7f);
  float zr=z1+(sternZ(twin)-z1)*.5f;
  b.box(0,sheerY(tOf(zr,twin))+.095f,zr,halfSheer(.9f,beam(twin))*1.7f,.09f,(sternZ(twin)-z1)-.2f);
 }
 static void transom(B b,boolean twin){
  float zs=sternZ(twin),B2=beam(twin);
  // plat pijakan renang + braket mesin
  b.style(0x5b6268,0,.9f);b.box(0,.03f,zs+.19f,B2*.86f,.05f,.30f);
  b.style(CYAN,0,.4f);b.box(0,.06f,zs+.345f,B2*.86f,.012f,.012f);
  b.style(0x2c3338,.8f,.4f);
  for(int e=0;e<(twin?2:1);e++){
   float ex=engineX(twin,e);
   b.box(ex,.42f,zs+.07f,.46f,.62f,.12f);
   b.style(STEEL,1,.25f);b.box(ex-.18f,.72f,zs+.07f,.05f,.06f,.14f);b.box(ex+.18f,.72f,zs+.07f,.05f,.06f,.14f);
   b.style(0x2c3338,.8f,.4f);
  }
 }

 // ------------------------------------------------------------------ mesin tempel & baling-baling
 /** asal = poros putar; geser ke engineX + pivot dilakukan oleh Scene */
 static Part outboard(){
  B b=new B();
  // kap mesin tinggi membulat, pita hitam, garis perak, lubang udara
  b.style(WHITE,0,.08f);
  b.lathe(new float[][]{{.0f,.70f},{.45f,.695f},{.74f,.67f},{.91f,.62f},{.99f,.54f},{1f,.40f},{1f,.26f},{.95f,.16f},{.84f,.11f},{.66f,.07f}},.23f,.34f,48);
  b.style(0x101114,0,.35f);b.lathe(new float[][]{{1.0f,.305f},{1.025f,.295f},{1.025f,.275f},{1.0f,.265f}},.23f,.34f,48);
  b.style(0xaeb6bd,.85f,.2f);for(int g=-1;g<=1;g+=2){b.box(g*.232f,.47f,.02f,.006f,.03f,.34f);b.box(g*.232f,.43f,.08f,.006f,.012f,.24f);}
  b.style(0x101114,0,.5f);b.sphere(0,.645f,.17f,.11f,.05f,.085f,20);
  for(int g=-1;g<=1;g+=2)b.sphere(g*.205f,.19f,.05f,.02f,.025f,.08f,12);
  b.style(0xc9ced2,.6f,.3f);b.box(0,-.02f,-.24f,.24f,.20f,.10f);b.rod(-.15f,.06f,-.22f,.15f,.06f,-.22f,.035f,12);
  // leher dan poros
  b.style(0x9aa4aa,.7f,.35f);
  b.lathe(new float[][]{{.62f,.10f},{.58f,.02f},{.52f,-.35f},{.50f,-.58f}},.15f,.27f,20);
  // kaki pelat anti-kavitasi dan badan torpedo
  b.style(WHITE,.1f,.15f);
  b.style(WHITE,.1f,.15f);b.sphere(0,PROP_DY,.06f,.12f,.12f,.44f,18);
  b.style(0x9aa4aa,.8f,.3f);b.box(0,PROP_DY+.10f,.02f,.42f,.018f,.62f);
  b.style(NAVY,.2f,.3f);b.box(0,PROP_DY-.17f,.16f,.025f,.17f,.40f);
  b.style(STEEL,.9f,.3f);b.sphere(0,PROP_DY,PROP_DZ-.04f,.05f,.05f,.05f,10);
  return b.part();
 }
 static Part propeller(){
  B b=new B();
  b.style(0xb9c0c4,1,.22f);b.push();b.rot(90,1,0,0);b.cyl(.052f,.042f,.14f,14,true);b.pop();
  for(int k=0;k<3;k++){
   b.push();b.rot(k*120,0,0,1);
   int R=8;float[][][] P=new float[R][2][];
   for(int i=0;i<R;i++){
    float r=.045f+(.23f-.045f)*i/(R-1);
    float chord=.075f*(float)sin(PI*(.18f+.82f*i/(R-1)))+.012f;
    float tw=(float)toRadians(55-30*i/(R-1));
    // arah chord memutar di sekitar sumbu radial (sumbu Y lokal): sepanjang z dengan geser x
    float dx=(float)sin(tw)*chord*.5f,dz=(float)cos(tw)*chord*.5f;
    P[i][0]=new float[]{-dx,r,-dz+.04f};P[i][1]=new float[]{dx,r,dz+.04f};
   }
   b.grid(P,false);
   b.pop();
  }
  return b.part();
 }

 // ------------------------------------------------------------------ keseluruhan
 static void bowWell(B b,boolean twin,float za,float zb){
  float L=length(twin),B2=beam(twin),fy=.45f;int N=10;
  float[][][] F=new float[N][2][],A=new float[N][2][],C=new float[N][2][],E=new float[2][2][];
  for(int k=0;k<N;k++){float z=lerp(za,zb,k/(N-1f)),t=tOf(z,twin),x=halfSheer(t,B2)*.992f*.58f,y=sheerY(t)+.06f;
   F[k]=new float[][]{{-x,fy,z},{x,fy,z}};A[k]=new float[][]{{-x,y,z},{-x,fy,z}};C[k]=new float[][]{{x,fy,z},{x,y,z}};
   if(k==0)E[0]=new float[][]{{-x,y,z},{x,y,z}};if(k==0)E[1]=F[0];}
  b.col(0xc9ccd0);b.mat(0,.6f);b.grid(F,false);
  b.col(WHITE);b.mat(0,.15f);b.grid(A,false);b.grid(C,false);b.grid(E,false);
  b.style(WHITE,0,.14f);for(int k=1;k<N;k++)for(int g=0;g<2;g++){float[] p=g==0?A[k-1][0]:C[k-1][1],q=g==0?A[k][0]:C[k][1];b.rod(p[0],p[1],p[2],q[0],q[1],q[2],.065f,10);}
  // jok haluan: dudukan dan sandaran putih, garis merah
  for(int k=1;k<N;k++){float z=(F[k][0][2]+F[k-1][0][2])*.5f,x=min(F[k][1][0],F[k-1][1][0]),d=(zb-za)/(N-1);
   for(int g=-1;g<=1;g+=2){b.style(0xeef0f2,0,.55f);b.box(g*(x-.17f),.56f,z,.3f,.16f,d*1.02f);b.box(g*(x-.05f),.74f,z,.09f,.26f,d*1.02f);
    b.style(0xd40f1e,0,.4f);b.box(g*(x-.1f),.74f,z,.015f,.06f,d*1.02f);}}
 }
 static Part buildHull(boolean twin){
  B b=new B();
  hull(b,twin);
  float za=zCockpit1(twin)-1.7f,zb=zCockpit1(twin)-.08f;
  deck(b,twin,-length(twin)*.5f+.001f,za,14,WHITE,.12f);
  deck(b,twin,za,zb,14,WHITE,.12f,-1,-.58f);deck(b,twin,za,zb,14,WHITE,.12f,.58f,1);
  deck(b,twin,zb,zCockpit1(twin),2,WHITE,.12f);
  bowWell(b,twin,za,zb);
  deck(b,twin,zCockpit2(twin),sternZ(twin)-.001f,8,WHITE,.12f);
  cockpit(b,twin);
  helm(b,twin);
  interior(b,twin);
  rails(b,twin);
  transom(b,twin);
  return b.part();
 }
 static Part buildDriver(boolean twin){B b=new B();driver(b,twin);return b.part();}
 static Part lever(){B b=new B();b.style(STEEL,1,.2f);b.cyl(.014f,.014f,.22f,8,true);b.style(0xd40f1e,0,.3f);b.sphere(0,.23f,0,.04f,.04f,.04f,12);return b.part();}
 /** pemancing berdiri menghadap kanan kapal, memegang joran */
 static Part fisher(){B b=new B();
  b.style(0x2f4a63,0,.8f);for(int g=-1;g<=1;g+=2){b.rod(0,.04f,g*.1f,0,.6f,g*.08f,.075f,12);b.style(0x2a2016,0,.7f);b.sphere(.04f,.05f,g*.1f,.12f,.055f,.07f,12);b.style(0x2f4a63,0,.8f);}
  b.style(0xf2f2f2,0,.8f);b.sphere(0,.88f,0,.13f,.3f,.17f,18);b.style(ORANGE,0,.7f);b.sphere(0,.94f,0,.15f,.21f,.19f,18);
  b.style(SKIN,0,.55f);b.sphere(0,1.33f,0,.095f,.115f,.095f,20);b.style(NAVY,0,.6f);b.sphere(0,1.42f,0,.11f,.055f,.11f,16);
  for(int g=-1;g<=1;g+=2){b.style(ORANGE,0,.7f);b.rod(0,1.08f,g*.17f,.18f,.9f,g*.1f,.05f,10);b.style(SKIN,0,.55f);b.rod(.18f,.9f,g*.1f,.36f,.98f,g*.02f,.038f,10);}
  b.style(0x3a2a18,0,.5f);b.rod(.25f,.93f,0,1.7f,1.85f,0,.016f,8);b.style(0xe8eef2,0,.3f);b.rod(1.7f,1.85f,0,2.6f,-.6f,0,.004f,5);
  b.style(0xd40f1e,0,.4f);b.sphere(2.6f,-.6f,0,.07f,.07f,.07f,10);return b.part();}
 static Part dock(){B b=new B();
  b.style(0x8a6a48,0,.85f);for(int i=0;i<34;i++)b.box(21,.34f,-9+i*.55f,3.4f,.12f,.48f);
  for(int z=-9;z<=9;z+=3)for(int g=-1;g<=1;g+=2){b.style(0x4a3626,0,.9f);b.rod(21+g*1.6f,-1.5f,z,21+g*1.6f,.75f,z,.14f,10);}
  for(int z=-9;z<=9;z+=9){b.style(STEEL,1,.3f);b.rod(22.6f,.3f,z,22.6f,2.3f,z,.05f,8);b.style(0xffe9a0,0,.1f);b.sphere(22.6f,2.4f,z,.16f,.16f,.16f,12);}
  return b.part();}
 static Part buildWheel(){B b=new B();wheelPart(b);return b.part();}
 static Part buildGlass(boolean twin){return glass(twin);}
}
