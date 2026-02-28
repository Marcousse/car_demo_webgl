#version 300 es 
precision highp float;

out vec4 fragmentColor;
in vec4 texCoord;
in vec4 worldNormal;
in vec4 worldTangent;
in vec4 worldPosition;

uniform struct{
  mat4 viewProjMatrix;
  vec3 position;
} camera;

uniform struct {
  vec4 position;
  vec3 powerDensity;
  vec3 ambient;
} lights[8];

uniform struct{
  vec3 kd;
  vec3 ks;
  float shininess;
  sampler2D colorTexture;
} material;

vec3 shade(vec3 powerDensity,vec3 normal,vec3 lightDir,vec3 viewDir, vec3 texColor) {
  float cosa = clamp( dot(lightDir, normal), 0.0, 1.0);
  return
    powerDensity * cosa * texColor + powerDensity * pow(clamp(dot(reflect(-viewDir, normal), lightDir), 0.0, 1.0), material.shininess) * material.ks;
}

void main(void) {
  vec3 texColor = texture(material.colorTexture, texCoord.xy/texCoord.w).xyz;
  vec3 normal = normalize(worldNormal.xyz);  
  vec3 bitangent = cross(normal, worldTangent.xyz);
  vec3 tangent = cross(bitangent, normal);

  vec3 x = worldPosition.xyz / worldPosition.w;
  vec3 viewDir = normalize(camera.position - x);

  vec3 radianceToEye = vec3(0.0,0.0,0.0);
  for(int i=0; i<1; i++){
    radianceToEye += lights[i].ambient * texColor;
    vec3 lightDiff = lights[i].position.xyz - x * lights[i].position.w;
    float lightDistSquared = dot(lightDiff, lightDiff);
    vec3 lightDir = lightDiff / sqrt(lightDistSquared);
    vec3 powerDensity = lights[i].powerDensity / lightDistSquared;

    radianceToEye += shade(powerDensity,normal,lightDir,viewDir,texColor);
  }

  fragmentColor = vec4(radianceToEye, 1);

}
