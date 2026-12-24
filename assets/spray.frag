in vec2 q;
in float a;
in vec3 wp;
void main(){
 float r2=dot(q,q);
 if(r2>1.)discard;
 float soft=1.-r2;
 float n=noise2(wp.xz*5.+wp.y*3.+clockT*.2);
 float body=soft*soft*soft*(.6+.9*n);
 float lit=.58+.42*smoothstep(.0,.7,.5+.5*dot(normalize(vec3(q,.6)),vec3(sun.xz,sun.y)));
 vec3 c=vec3(.93,.97,.98)*lit+vec3(.12,.09,.05)*pow(max(dot(normalize(wp-cameraPosition),sun),0.),8.);
 c=air(c,wp);
 frag=vec4(c,clamp(a*body*1.35,0.,.92));
}
