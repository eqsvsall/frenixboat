layout(location=0) in vec2 corner;
layout(location=1) in vec4 pos;
layout(location=2) in float alpha;
uniform mat4 VP;
uniform vec3 camRight,camUp;
out vec2 q;
out float a;
out vec3 wp;
void main(){
 q=corner;a=alpha;
 wp=pos.xyz+(camRight*corner.x+camUp*corner.y)*pos.w;
 gl_Position=VP*vec4(wp,1.);
}
