#version 150

uniform sampler2D DiffuseSampler;
in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec4 source = texture(DiffuseSampler, texCoord);
    float luminance = dot(source.rgb, vec3(0.299, 0.587, 0.114));

    // High-contrast monochrome with deep blacks, pale whites and a red cast.
    float contrast = smoothstep(0.16, 0.78, luminance);
    float redDetail = source.r - max(source.g, source.b);
    float redMask = smoothstep(0.04, 0.30, redDetail);

    vec3 palette = mix(vec3(0.015, 0.008, 0.012), vec3(0.92, 0.90, 0.88), contrast);
    palette = mix(palette, vec3(0.78, 0.015, 0.025), max(redMask, 0.24));
    fragColor = vec4(palette, source.a);
}
