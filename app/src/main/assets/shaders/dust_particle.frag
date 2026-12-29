#version 300 es
precision mediump float;

uniform vec4 uColor;
out vec4 fragColor;

void main() {
    vec2 c = gl_PointCoord - vec2(0.5);
    float d = dot(c, c);
    if (d > 0.25) discard;
    float alpha = (1.0 - d * 4.0) * uColor.a;
    fragColor = vec4(uColor.rgb, alpha);
}
