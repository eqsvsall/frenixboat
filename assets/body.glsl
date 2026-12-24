in vec3 wp,vn,tone;
in vec2 mt;
vec3 skyEnv(vec3 r){
 vec3 c=mix(haze(r),vec3(.235,.505,.745),1.-exp(-max(r.y,0.)*3.9));
 float s=max(0.,dot(r,sun));
 c+=vec3(.47,.37,.21)*pow(s,60.)+vec3(.69,.64,.47)*pow(s,400.);
 return mix(c,vec3(.06,.26,.25),smoothstep(0.,-.3,r.y));
}
float ggx(float nh,float a){float a2=a*a;float d=nh*nh*(a2-1.)+1.;return a2/(3.14159*d*d+1e-4);}
void main(){
 if(pass==1.&&wp.y<0.)discard;
 vec3 v=normalize(cameraPosition-wp);
 vec3 n=normalize(vn);if(dot(v,n)<0.)n=-n;
 vec3 c;
 #if defined(HULL) || defined(GLASS)
 float metal=mt.x,rough=clamp(mt.y,.05,1.);
 float key=shade(wp);
 float nl=max(0.,dot(n,sun));
 vec3 hv=normalize(sun+v);
 float nh=max(0.,dot(n,hv)),vh=max(0.,dot(v,hv)),nv=max(dot(n,v),.001);
 vec3 f0=mix(vec3(.04),tone,metal);
 vec3 fs=f0+(1.-f0)*pow(1.-vh,5.);
 float a=rough*rough;
 vec3 spec=min(fs*ggx(nh,a)*nl/(4.*max(nv*nl,.12)),vec3(5.))*key*vec3(1.,.9,.78);
 vec3 amb=vec3(.52,.60,.70)*(.58+.42*n.y);
 vec3 diff=tone*(1.-metal)*(amb*.92+key*vec3(1.06,.89,.68)*nl);
 vec3 r=reflect(-v,n);
 vec3 env=skyEnv(r);
 vec3 fe=f0+(max(vec3(1.-rough),f0)-f0)*pow(1.-nv,5.);
 c=diff+spec+env*fe*(1.-.5*rough)*(.5+.5*key);
 c+=vec3(.25,.3,.34)*pow(1.-nv,3.)*(.4+.6*n.y)*(1.-metal)*.35;
 c+=env*(.04+.5*pow(1.-nv,5.))*(1.-metal)*(1.-smoothstep(.15,.45,rough));
 c+=vec3(1.,.93,.8)*pow(max(dot(reflect(-v,n),normalize(sun)),0.),160.)*(1.-smoothstep(.15,.45,rough))*(1.-step(1.5,day));
 #ifdef GLASS
 frag=vec4(c,clamp(.2+.55*pow(1.-nv,3.),0.,.8));
 return;
 #endif
 #else
 float key=shade(wp);
 float gloss=pow(max(0.,dot(n,normalize(sun+v))),34.);
 c=tone*(vec3(.56,.643,.745)*(.71+.29*n.y)+key*vec3(.94,.79,.61)*max(0.,dot(n,sun)));
 c+=gloss*vec3(1.,.9,.8)*.59*key*smoothstep(.3,1.,length(tone));
 c+=vec3(.3,.29,.26)*pow(1.-max(dot(v,n),0.),4.)*(.57+.43*n.y);
 #endif
 if(wp.y<0.) c*=vec3(.45,.61,.58);
 frag=vec4(c,1.);
}
