out vec3 wp,vn,tone;
out vec2 mt;
void main(){
 tone=color;mt=uv;
 wp=(modelMatrix*vec4(position,1.)).xyz;
 vn=transpose(inverse(mat3(modelMatrix)))*normal;
 gl_Position=VP*vec4(wp,1.);
}
