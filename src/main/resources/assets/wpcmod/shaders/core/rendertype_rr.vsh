#version 150
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:dynamictransforms.glsl>
#include <minecraft:projection.glsl>

#ifdef VULKAN
#define ATTR_LOCATION(n) layout(location = n)
#else
#define ATTR_LOCATION(n)
#endif

ATTR_LOCATION(0) in vec3 Position;
ATTR_LOCATION(1) in vec2 UV0;
ATTR_LOCATION(2) in vec2 UV1;
ATTR_LOCATION(3) in vec4 Roundness;
ATTR_LOCATION(4) in vec4 Color;

layout(location = 0) out vec2 texCoord0;
layout(location = 1) out vec2 widthHeight;
layout(location = 2) out vec4 roundness;
layout(location = 3) out vec4 vertexColor;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);

    texCoord0 = UV0;
    widthHeight = UV1; // hacky shit
    roundness = Roundness; // even more hacky shit
    vertexColor = Color;
}
