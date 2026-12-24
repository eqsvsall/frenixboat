
 out vec3 wp,vn,tone;
 out vec2 tex;
 uniform float clockT,wind;
 void main(){
  tex=uv;
  vec3 p=position;
  vec3 n=normal;
  #ifdef USE_INSTANCING
   p=(instanceMatrix*vec4(p,1.)).xyz;
   mat3 im=mat3(instanceMatrix);
   n=im*(normal/vec3(dot(im[0],im[0]),dot(im[1],im[1]),dot(im[2],im[2])));
   tone=instanceColor;
  #else
   tone=color;
  #endif
  #ifdef TREE
   tex=(vec2(mod(floor(tone.b),4.),floor(tone.b*.25))+.006+tex*.988)/vec2(4.,2.);
   tone.b=tone.g;
   vec2 toCam=normalize(cameraPosition.xz-instanceMatrix[3].xz);
   p.xz=instanceMatrix[3].xz+vec2(toCam.y,-toCam.x)*position.x*length(instanceMatrix[0].xyz);
   float gust=.6+.4*sin(clockT*.37+p.x*.05+p.z*.07);
   p.x+=uv.y*uv.y*wind*gust*(.13*sin(clockT*1.45+p.z+p.x*.4)+.03*sin(clockT*5.3+p.y*3.+p.x*2.));
  #endif
  #ifdef LEAF
   p.x+=.056*uv.y*wind*sin(2.3*clockT+p.z+p.y);
  #endif
  #ifdef REED
   p.x+=.09*uv.y*wind*sin(1.9*clockT+p.x+p.z*.8);
  #endif
  wp=(modelMatrix*vec4(p,1.)).xyz;vn=n;
  #ifdef PEAK
   float north=(1.-smoothstep(70.,125.,abs(wp.x)))*smoothstep(50.,100.,-wp.z);
   float side=(1.-smoothstep(55.,100.,abs(wp.z+70.)))*smoothstep(80.,125.,abs(wp.x));
   wp.y=mix(wp.y,-8.,max(north,side));
  #endif
  gl_Position=VP*vec4(wp,1.);
 }