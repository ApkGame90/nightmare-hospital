#version 300 es
precision mediump float;

layout(location = 0) in vec3 aPosition;
uniform mat4 uView;
uniform mat4 uProjection;
uniform float uPointSize;

void main() {
    gl_Position = uProjection * uView * vec4(aPosition, 1.0);
    gl_PointSize = uPointSize / max(gl_Position.w, 1.0);
}
