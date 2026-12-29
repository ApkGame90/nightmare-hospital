#version 300 es
precision highp float;

in vec3 vWorldPos;
in vec3 vNormal;
in vec2 vTexCoord;

uniform sampler2D uAlbedoMap;
uniform sampler2D uNormalMap;
uniform vec4 uBaseColor;
uniform vec2 uUvScale;
uniform int uUseAlbedoMap;
uniform int uUseNormalMap;
uniform float uMetallic;
uniform float uRoughness;
uniform float uEmissive;

// Camera & atmospheric fog
uniform vec3 uCameraPos;
uniform vec3 uFogColor;
uniform float uFogDensity;
uniform float uAmbientStrength;
uniform int uQualityLevel; // 0 = LOW, 1 = MEDIUM, 2 = HIGH

// Flashlight spotlight
uniform int uFlashlightOn;
uniform vec3 uFlashlightPos;
uniform vec3 uFlashlightDir;
uniform float uFlashlightPower;

// Point lights (up to 8 dynamic/hospital lights)
uniform int uNumLights;
uniform vec3 uLightPos[8];
uniform vec3 uLightColor[8];
uniform float uLightRadius[8];

out vec4 fragColor;

vec3 perturbNormal(vec3 N, vec3 pos, vec2 uv) {
    vec3 tangentNormal = texture(uNormalMap, uv).xyz * 2.0 - 1.0;
    vec3 Q1 = dFdx(pos);
    vec3 Q2 = dFdy(pos);
    vec2 st1 = dFdx(uv);
    vec2 st2 = dFdy(uv);
    vec3 T = normalize(Q1 * st2.t - Q2 * st1.t + vec3(1e-6));
    vec3 B = normalize(cross(N, T));
    mat3 TBN = mat3(T, B, N);
    return normalize(TBN * tangentNormal);
}

void main() {
    vec2 uv = vTexCoord * uUvScale;
    vec4 texColor = uUseAlbedoMap == 1 ? texture(uAlbedoMap, uv) : vec4(1.0);
    vec3 albedo = texColor.rgb * uBaseColor.rgb;
    float alpha = texColor.a * uBaseColor.a;
    if (alpha < 0.05) discard;

    vec3 N = normalize(vNormal);
    if (uUseNormalMap == 1 && uQualityLevel >= 1) {
        N = perturbNormal(N, vWorldPos, uv);
    }
    vec3 V = normalize(uCameraPos - vWorldPos);

    // Base ambient (cool sickly hospital dimness)
    vec3 totalLight = albedo * vec3(0.75, 0.85, 0.82) * uAmbientStrength;

    // Emissive contribution (monitors, exit signs, beacons)
    totalLight += albedo * uEmissive;

    // Flashlight cone illumination
    if (uFlashlightOn == 1 && uFlashlightPower > 0.01) {
        vec3 Lvec = uFlashlightPos - vWorldPos;
        float dist = length(Lvec);
        vec3 L = Lvec / max(dist, 0.001);
        float theta = dot(normalize(-L), normalize(uFlashlightDir));
        float innerCut = cos(radians(13.0));
        float outerCut = cos(radians(28.0));
        float spot = clamp((theta - outerCut) / (innerCut - outerCut), 0.0, 1.0);
        float atten = 1.0 / (1.0 + 0.09 * dist + 0.025 * dist * dist);
        float diff = max(dot(N, L), 0.0);
        vec3 H = normalize(L + V);
        float specPow = mix(64.0, 8.0, uRoughness);
        float spec = (uQualityLevel >= 1 ? pow(max(dot(N, H), 0.0), specPow) : 0.0) * mix(0.25, 0.9, uMetallic);
        vec3 beamColor = vec3(1.0, 0.95, 0.82) * uFlashlightPower * spot * atten;
        totalLight += (albedo * diff + vec3(spec)) * beamColor * 2.4;
    }

    // Dynamic hospital point lights
    int maxL = uQualityLevel == 0 ? min(uNumLights, 3) : (uQualityLevel == 1 ? min(uNumLights, 6) : uNumLights);
    for (int i = 0; i < 8; i++) {
        if (i >= maxL) break;
        vec3 Lvec = uLightPos[i] - vWorldPos;
        float dist = length(Lvec);
        float rad = max(uLightRadius[i], 0.5);
        if (dist > rad) continue;
        vec3 L = Lvec / max(dist, 0.001);
        float atten = clamp(1.0 - dist / rad, 0.0, 1.0);
        atten = atten * atten;
        float diff = max(dot(N, L), 0.0);
        float spec = 0.0;
        if (uQualityLevel >= 2) {
            vec3 H = normalize(L + V);
            spec = pow(max(dot(N, H), 0.0), mix(48.0, 8.0, uRoughness)) * (0.2 + uMetallic * 0.6);
        }
        totalLight += (albedo * diff + vec3(spec)) * uLightColor[i] * atten * 1.45;
    }

    // Subtle rim shadow darkening for horror contrast
    float ndv = max(dot(N, V), 0.0);
    float fresnel = uQualityLevel >= 2 ? pow(1.0 - ndv, 3.0) * 0.14 : 0.0;
    totalLight += albedo * fresnel * vec3(0.4, 0.5, 0.52);

    // Exponential atmospheric fog
    float viewDist = length(uCameraPos - vWorldPos);
    float fogFactor = exp(-pow(viewDist * uFogDensity, 1.8));
    fogFactor = clamp(fogFactor, 0.0, 1.0);
    vec3 color = mix(uFogColor, totalLight, fogFactor);

    // Filmic-ish tone curve
    color = color / (color + vec3(0.85));
    color = pow(clamp(color, 0.0, 1.0), vec3(1.0 / 1.95));

    fragColor = vec4(color, alpha);
}
