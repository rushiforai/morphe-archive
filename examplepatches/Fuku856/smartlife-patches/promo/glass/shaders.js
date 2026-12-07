/*
 * WebGL2 port of the Liquid Glass optics in
 * extensions/smartlife/src/main/java/app/smartlife/extension/glass/GlassShaders.java,
 * which is adapted from nich87-patches (https://github.com/Nich87/nich87-patches), GPLv3.
 *
 * Conventions: every pass works in top-left pixel coordinates (px), like AGSL.
 * Textures are stored with row 0 at the bottom (WebGL), so samplers flip y.
 * Colors are premultiplied, like Android's RenderNodes.
 */
'use strict';
(() => {

const GLSL_HEAD = `#version 300 es
precision highp float;
precision highp int;
out vec4 fragColor;
uniform vec2 uOut;
vec2 fragPx() { return vec2(gl_FragCoord.x, uOut.y - gl_FragCoord.y); }
vec4 texAt(sampler2D s, vec2 p, vec2 size) {
    return textureLod(s, vec2(p.x, size.y - p.y) / size, 0.0);
}
`;

const VS = `#version 300 es
in vec2 aPos;
uniform vec4 uRect;
uniform vec2 uTarget;
out vec2 vUv;
void main() {
    vec2 pos = uRect.xy + aPos * uRect.zw;
    gl_Position = vec4(pos.x / uTarget.x * 2.0 - 1.0, 1.0 - pos.y / uTarget.y * 2.0, 0.0, 1.0);
    vUv = vec2(aPos.x, 1.0 - aPos.y);
}
`;

// Draws a texture into a rectangle, multiplied by uAlpha.
const BLIT = `#version 300 es
precision highp float;
in vec2 vUv;
out vec4 fragColor;
uniform sampler2D uTex;
uniform float uAlpha;
void main() { fragColor = texture(uTex, vUv) * uAlpha; }
`;

// Samples the (tall, scrollable) content page. uOrigin is the content position of px (0,0).
const CONTENT = GLSL_HEAD + `
uniform sampler2D uContent;
uniform vec2 uContentSize;
uniform vec2 uOrigin;
uniform vec4 uBackground;
void main() {
    vec2 p = fragPx() + uOrigin;
    if (p.x < 0.0 || p.y < 0.0 || p.x > uContentSize.x || p.y > uContentSize.y) {
        fragColor = uBackground;
        return;
    }
    vec4 c = texAt(uContent, p, uContentSize);
    fragColor = c + uBackground * (1.0 - c.a);
}
`;

const DOWNSAMPLE = GLSL_HEAD + `
uniform sampler2D scene;
uniform vec2 sceneSize;
vec4 ev(vec2 p) { return texAt(scene, p, sceneSize); }
void main() {
    // One output texel per 4x4 cell; AGSL evaluates the cell at its center and the atlas keeps it.
    vec2 p = floor(fragPx()) * 4.0 + 2.0;
    fragColor = (ev(p + vec2(-1, -1)) + ev(p + vec2(1, -1)) + ev(p + vec2(-1, 1)) + ev(p + vec2(1, 1))) * 0.25;
}
`;

const MIP = GLSL_HEAD + `
uniform sampler2D scene;
uniform vec2 sceneSize;
vec4 ev(vec2 p) { return texAt(scene, p, sceneSize); }
void main() {
    // Output texel j is the 2x2 cell of the previous level evaluated at 2j + 1.
    vec2 p = floor(fragPx()) * 2.0 + 1.0;
    const float a = 1.9600850343704224;
    const float b = 3.9206759929656982;
    vec4 center = ev(p);
    vec4 axial = ev(p + vec2(-a, 0)) + ev(p + vec2(a, 0)) + ev(p + vec2(0, -a)) + ev(p + vec2(0, a));
    vec4 diagonal = ev(p + vec2(-a, -a)) + ev(p + vec2(a, -a)) + ev(p + vec2(-a, a)) + ev(p + vec2(a, a));
    vec4 outer = ev(p + vec2(-b, 0)) + ev(p + vec2(b, 0)) + ev(p + vec2(0, -b)) + ev(p + vec2(0, b));
    fragColor = center * 0.10549700260162354 + axial * 0.090185999870300293
              + diagonal * 0.077097997069358826 + outer * 0.056340999901294708;
}
`;

const SHAPE = `
vec3 field(vec2 p, vec2 halfSize, float radius, float ovalization) {
    const float k = 1.5286649465560913;
    float r = max(abs(radius), 0.00001);
    float R = r * k;
    vec2 c = clamp(2.8915570351735034 - 1.4457785175867517 * (2.0 * halfSize) / R, 0.0, 1.0);
    float insetAmt = mix(R, r, max(c.x, c.y));
    vec2 ap = abs(p);
    vec2 fromInset = ap - halfSize + insetAmt;
    float inside = min(max(fromInset.x, fromInset.y), 0.0);

    vec2 v = max((ap - halfSize + R) / R, 0.0);
    float L = length(v);
    float vmax = max(v.x, v.y);
    float t = vmax == 0.0 ? 0.0 : clamp(min(v.x, v.y) / vmax, 0.0, 1.0);
    float P = (((-0.926054 * t + 3.1560099124908447) * t - 3.64122) * t + 1.26803) * t + 0.268531;
    float rounded = L + 1.0 - 1.0 / (1.0 - t * t * min(L, 1.0) * P);
    float circular = 0.6541655659675598 * length(max(k * v - 0.5286649465560913, 0.0))
                   + 0.3458344340324402;
    float sgn = v.y > v.x ? 1.0 : -1.0;
    float cornerDist = mix(mix(rounded, circular, c.x), mix(rounded, circular, c.y),
                           clamp(0.5 - sgn + sgn * t, 0.0, 1.0));
    float dist = R * (cornerDist - 1.0) + inside;

    vec2 ext = max(fromInset, 0.0);
    vec2 normal = fromInset.x > fromInset.y ? vec2(1, 0) : vec2(0, 1);
    if (dot(ext, ext) > 0.0) normal = normalize(ext);
    normal *= mix(vec2(-1), vec2(1), step(vec2(0), p));
    if (ovalization > 0.0) {
        vec2 oval = p * vec2(1.0, halfSize.x / max(halfSize.y, 0.00001));
        oval /= max(length(oval), 0.00001);
        normal = normalize(mix(normal, oval, ovalization));
    }
    return vec3(dist, normal);
}

vec3 capsuleField(vec2 p, vec2 halfSize, float ovalization) {
    return field(p, halfSize, min(halfSize.x, halfSize.y), ovalization);
}

float glassOffset(float amount, float height, float depth) {
    float t = clamp(depth / max(height, 0.00001), 0.0, 1.0);
    return amount - amount * sqrt(t * (2.0 - t));
}

float lodForRadius(float radius) {
    return log2(radius < 2.0 ? 1.0 + 0.5 * radius : radius);
}

float luminance(vec3 rgb) {
    return dot(rgb, vec3(0.2126, 0.7152, 0.0722));
}

float sdfGaussian(float z) {
    float s = clamp(z * 0.25 + 0.5, 0.0, 1.0) * 4.0 - 2.0;
    float s2 = s * s;
    return clamp(0.5 + s * (((0.002954483 * s2 - 0.034454346) * s2
            + 0.16821289) * s2 - 0.56054688), 0.0, 1.0);
}

vec3 applyFaceYcc(vec3 rgb, float whitePt, float blackPt, float sat, float fillAlpha, float fillVal) {
    float y = luminance(rgb);
    vec3 treated = sat * (rgb - y) + (whitePt - blackPt) * y + blackPt;
    return treated * (1.0 - fillAlpha) + vec3(fillVal * fillAlpha);
}

float keyFillLobe(float depthPx, vec2 normal, vec2 dir, float heightPx,
                  float threshold, float rolloff, float curvature) {
    float t = clamp(depthPx / max(heightPx, 0.0001), 0.0, 1.0);
    float profile = mix(t < 1.0 ? 1.0 : 0.0, 1.0 - t, curvature);
    float edge = clamp(0.5 + depthPx, 0.0, 1.0) * clamp(0.5 + (heightPx - depthPx), 0.0, 1.0);
    float angular = clamp((dot(dir, normal) - threshold) / max(1.0 - threshold, 0.0001), 0.0, 1.0);
    float k = profile * edge * angular;
    return k / max(1.0 + (1.0 - k) * rolloff, 0.0001);
}
`;

const REGULAR = GLSL_HEAD + SHAPE + `
uniform sampler2D uL0;
uniform sampler2D uL1;
uniform sampler2D uL2;
uniform sampler2D uL3;
uniform sampler2D uL4;
uniform sampler2D uL5;
uniform vec2 levelSize[6];
uniform float lastLevel;
uniform vec2 captureSize;
uniform vec2 extent;
uniform float cornerRadius;
uniform vec2 center;
uniform vec2 light;
uniform float density;
uniform float dark;
uniform float interaction;
uniform float parallax;

vec4 levelAt(vec2 p, int i) {
    vec2 size = levelSize[i];
    vec2 texel = clamp(p * size / captureSize, vec2(0.5), size - 0.5);
    vec2 uv = vec2(texel.x, size.y - texel.y) / size;
    if (i == 0) return textureLod(uL0, uv, 0.0);
    if (i == 1) return textureLod(uL1, uv, 0.0);
    if (i == 2) return textureLod(uL2, uv, 0.0);
    if (i == 3) return textureLod(uL3, uv, 0.0);
    if (i == 4) return textureLod(uL4, uv, 0.0);
    return textureLod(uL5, uv, 0.0);
}

vec4 backdrop4(vec2 p, float lod) {
    float level = clamp(lod, 0.0, lastLevel);
    int lower = int(floor(level));
    if (level == float(lower)) return levelAt(p, lower);
    return mix(levelAt(p, lower), levelAt(p, lower + 1), fract(level));
}

vec3 unpremulRgb(vec4 s) {
    return s.rgb / max(s.a, 0.0001);
}

vec4 faceSample4(vec2 p, float lod) {
    float shift = lod;
    return (backdrop4(p + vec2(-shift, -shift), lod) + backdrop4(p + vec2(shift, -shift), lod)
          + backdrop4(p + vec2(-shift, shift), lod) + backdrop4(p + vec2(shift, shift), lod)) * 0.25;
}

float blurLod(float a0, float size, float radius) {
    float span = -1.0 - (-0.5 * size);
    float x = span == 0.0 ? 0.0 : clamp((a0 + 0.5 * size) / span, 0.0, 1.0);
    return lodForRadius(radius * (1.0 - 0.5 * x));
}

void main() {
    vec2 px = fragPx();
    vec2 p = px - center;
    if (abs(p.x) > extent.x * 0.5 + 48.0 * density
            || abs(p.y) > extent.y * 0.5 + 56.0 * density) { fragColor = vec4(0); return; }
    float minHalf = max(min(extent.x, extent.y) * 0.5, 0.00001);
    float oval = 0.5 * clamp(cornerRadius / minHalf, 0.0, 1.0);
    vec3 shape = field(p, extent * 0.5, cornerRadius, oval);
    float d = shape.x / density;
    vec2 sampleAt = px - vec2(parallax, 0.0);
    float coverage = clamp(0.5 - shape.x, 0.0, 1.0);
    float size = min(extent.x, extent.y) / density;
    float t = clamp((size - 48.0) / 112.0, 0.0, 1.0);

    float shadowOpacity = 0.0;
    float shadowAlpha = 0.0;
    vec3 shadowColor = vec3(0);
    float outShAlpha = 0.0;
    vec3 outShRgb = vec3(0);
    if (coverage < 1.0) {
        float shadowD = field(p - vec2(0.0, 8.0) * density, extent * 0.5, cornerRadius, oval).x / density;
        float sh = sdfGaussian(shadowD / 24.0);
        shadowOpacity = sh * mix(mix(0.5, 0.4, dark), 0.25, t);
        shadowAlpha = shadowOpacity * mix(mix(0.12, 0.0, dark), 1.0, t);
        if (t > 0.0 && shadowOpacity > 0.0001) {
            float shAmt = glassOffset(min(0.625 * size, 75.0), 0.4 * size, -d);
            vec3 srgb = unpremulRgb(backdrop4(sampleAt + shape.yz * (shAmt * density), lodForRadius(8.0 * density)));
            vec3 shLight = applyFaceYcc(srgb, 1.0, 0.0, 1.8, 0.12, 0.0);
            vec3 shDark = applyFaceYcc(srgb, 0.5, 0.0, 1.0, 0.0, 0.0);
            shadowColor = t * mix(shLight, shDark, dark);
        }
        float floatSh = sdfGaussian(shadowD / 30.0);
        float floatAlpha = floatSh * 0.10 * (1.0 - dark);
        outShAlpha = shadowAlpha + floatAlpha * (1.0 - shadowAlpha);
        outShRgb = shadowColor * shadowOpacity;
    }
    if (coverage == 0.0) {
        fragColor = vec4(clamp(outShRgb, 0.0, 1.0), clamp(outShAlpha, 0.0, 1.0));
        return;
    }

    float innerAmt = glassOffset(max(-0.8 * size, -60.0), clamp(0.25 * size, 0.0, 20.0), -d);
    float radius = (1.5 + 4.5 * t) * density * 0.4;
    vec4 sample4 = faceSample4(sampleAt + shape.yz * (innerAmt * density), blurLod(d + innerAmt, size, radius));

    float edge = clamp((d + 1.0) * density, 0.0, 1.0) * 0.3;
    if (edge > 0.0) {
        float outerAmt = glassOffset(0.2 * size, 0.125 * size, -d);
        vec4 lip4 = backdrop4(sampleAt + shape.yz * (outerAmt * density), blurLod(d + outerAmt, size, radius));
        sample4 = mix(sample4, lip4, edge);
    }
    vec3 rgb = unpremulRgb(sample4);

    vec3 lightFace = applyFaceYcc(rgb, 1.03, 0.5, 1.0, 0.4, 1.0);
    vec3 darkFace = applyFaceYcc(rgb, 0.6, 0.2, 1.0, 0.4, 0.0);
    vec3 face = mix(lightFace, darkFace, dark);

    if (t > 0.0) {
        float bleed = glassOffset(0.35 * size, 0.35 * size, -d);
        float bleedRadius = min(0.7 * size, 160.0) * 0.5 * density * 0.4;
        vec3 brgb = unpremulRgb(backdrop4(sampleAt + shape.yz * (bleed * density), lodForRadius(bleedRadius)));
        vec3 ambientLight = applyFaceYcc(brgb, 1.0, 0.9, 1.2, 0.0, 0.0);
        vec3 ambientDark = applyFaceYcc(brgb, 0.5, 0.0, 1.0, 0.0, 0.0);
        vec3 ambient = mix(ambientLight, ambientDark, dark);
        float luma = clamp(luminance(face), 0.0, 1.0);
        float k = mix(luma, 1.0 - luma, dark);
        float w = k * k * clamp(1.0 - d, 0.0, 1.0);
        face = mix(face, ambient, w * w * t * mix(0.5, 0.8, dark));
    }

    float depthPx = -shape.x;
    vec2 kDir = normalize(light);
    float topRim = keyFillLobe(depthPx, shape.yz, kDir, 1.35 * density, 0.30, 0.8, 0.82);
    float counterRim = 0.32 * keyFillLobe(depthPx, shape.yz, -kDir, 1.25 * density, 0.42, 0.9, 0.85);
    vec3 rimTint = clamp(face * 1.15 + vec3(0.34), 0.0, 1.0);
    face = mix(face, rimTint, clamp((topRim + counterRim) * mix(0.14, 0.34, dark), 0.0, 0.36));
    face = clamp(face + interaction * mix(-0.035, 0.07, dark), 0.0, 1.0);
    fragColor = vec4(clamp(face * coverage + outShRgb * (1.0 - coverage), 0.0, 1.0),
                     clamp(coverage + outShAlpha * (1.0 - coverage), 0.0, 1.0));
}
`;

const LENS = GLSL_HEAD + SHAPE + `
uniform sampler2D scene;
uniform vec2 extent;
uniform vec2 center;
uniform float density;
uniform float lift;
uniform float dark;

vec4 ev(vec2 p) { return texAt(scene, p, uOut); }

vec3 below(vec2 p) {
    vec3 shape = capsuleField(p - center, extent * 0.5, 0.5);
    float coverage = clamp(0.5 - shape.x, 0.0, 1.0);
    float depth = -shape.x / density;
    float radius = min(extent.x, extent.y) * 0.5 / density;
    float taper = smoothstep(0.0, min(6.0, radius * 0.25), radius - depth);
    float sideDamp = mix(0.45, 1.0, shape.z * shape.z);
    float amount = glassOffset(8.0, 36.0, depth) * density * lift * taper * sideDamp;
    return mix(ev(p).rgb, ev(p + amount * shape.yz).rgb, coverage);
}

vec3 lensBg(vec2 p) {
    vec3 shape = capsuleField(p - center, extent * 0.5, 0.5);
    float depth = -shape.x / density;
    float shift = glassOffset(-18.0, 7.56, depth) * density;
    vec3 t = below(p + shift * shape.yz);
    return mix(0.95 * t + 0.04, 0.96 * t + 0.015, dark);
}

void main() {
    vec2 px = fragPx();
    vec3 shape = capsuleField(px - center, extent * 0.5, 0.5);
    float coverage = clamp(0.5 - shape.x, 0.0, 1.0);
    if (coverage == 0.0) { fragColor = vec4(0); return; }
    float d = shape.x / density;
    vec3 bg = lensBg(px);

    float edgeW = clamp((d + 7.2) / 7.2, 0.0, 1.0) * lift;
    vec3 face = bg;
    if (edgeW > 0.001) {
        vec2 n = shape.yz;
        const float c = 0.9659258;
        const float s = -0.2588190;
        vec2 rot = vec2(n.x * c - n.y * s, n.x * s + n.y * c);
        vec2 stepVec = vec2(rot.y, rot.x) * (-1.0 * density);
        float r = 0.0;
        float g = 0.0;
        float b = 0.0;
        for (int i = 0; i < 3; i++) {
            float t = 1.0 - float(i) / 3.0;
            vec3 smp = lensBg(px + t * stepVec);
            r += t * smp.r;
            g += (1.0 - t) * smp.g;
        }
        for (int i = 0; i < 4; i++) {
            float t = float(i) / 3.0;
            vec3 smp = lensBg(px - t * stepVec);
            g += (1.0 - t) * smp.g;
            b += t * smp.b;
        }
        vec3 fg = vec3(r * 0.5, g / 3.0, b * 0.5);
        face = mix(bg, fg, edgeW);
    }

    float topGlow = keyFillLobe(-shape.x, shape.yz, vec2(0.0, -1.0), 2.6 * density, 0.52, 1.2, 0.85);
    float botGlow = 0.55 * keyFillLobe(-shape.x, shape.yz, vec2(0.0, 1.0), 2.4 * density, 0.56, 1.2, 0.85);
    vec3 rimTint = clamp(face * 1.12 + vec3(0.26), 0.0, 1.0);
    face = clamp(mix(face, rimTint, clamp((topGlow + botGlow) * mix(0.14, 0.22, dark), 0.0, 0.26)), 0.0, 1.0);
    fragColor = vec4(face * coverage, coverage);
}
`;

const LENS_CONTENT = GLSL_HEAD + SHAPE + `
uniform sampler2D scene;
uniform vec2 extent;
uniform vec2 center;
uniform float density;
uniform float lift;

void main() {
    vec2 px = fragPx();
    vec3 shape = capsuleField(px - center, extent * 0.5, 0.5);
    float coverage = clamp(0.5 - shape.x, 0.0, 1.0);
    if (coverage == 0.0) { fragColor = vec4(0); return; }
    float shift = glassOffset(-17.5, 11.2, -shape.x / density) * density;
    vec4 warped = texAt(scene, px + shift * shape.yz * coverage, uOut);
    vec4 ink = mix(texAt(scene, px, uOut), warped, min(4.0 * lift, 1.0));
    fragColor = ink * coverage;
}
`;

window.GlassShaders = { VS, BLIT, CONTENT, DOWNSAMPLE, MIP, REGULAR, LENS, LENS_CONTENT };
})();
