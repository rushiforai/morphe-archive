"use strict";
// ---------- Morphe's liquid glass, for the web ----------
// Ported from Morphe Patches (GPLv3, see the NOTICE file; Copyright 2026 Morphe):
//   https://github.com/MorpheApp/morphe-patches/pull/6768
//   extensions/youtube/.../patches/liquidglass/LiquidGlassEngine.java (LIQUID_GLASS_AGSL, its sliding lens: lensMode)
// Changed for the editor, Dec 27, 2026: AGSL to GLSL ES 3; the glass has no picture of the page behind it (a web page
// can't be read back), so it bends a picture of the control's words alone and is see-through everywhere else, over the
// control's own fill; no tint, shadow or touch glow (the page draws those); the pull toward the middle is even and set by
// the caller; the rim's red and blue split is the editor's own.
// Two users: the glass of a pressed control (liquid.js) runs the shader (glassGL); the surfaces, the wheel and the
// unlock doors bend live page parts, which only an SVG filter can, through maps drawn with the same optics (glassBend).
import "./press.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";

// How far the glass bends at edge (0: the flat middle, 1: the rim), as a share of the bend at the rim: Snell's law through
// a curved bevel of crown glass (the shader's domeZ .. edgeRefract)
function glassBendAt(edge) {
  const slope = edge / Math.max(Math.sqrt(Math.max(0, 1 - edge * edge)), .24), sinI = Math.min(.96, slope / Math.sqrt(1 + slope * slope)), cosI = Math.sqrt(Math.max(.001, 1 - sinI * sinI));
  const sinT = sinI / 1.52, cosT = Math.sqrt(Math.max(.01, 1 - sinT * sinT));
  return edge * edge * (.35 + .65 * edge) * Math.min(2.35, Math.max(0, (sinI * cosT - cosI * sinT) / Math.max(cosI * cosT + sinI * sinT, .28)));
}
const RIM_BEND = glassBendAt(1), glassBend = edge => glassBendAt(edge) / RIM_BEND;

const GLASS_VERTEX = "#version 300 es\nvoid main() { gl_Position = vec4(vec2(gl_VertexID & 1, gl_VertexID >> 1) * 4. - 1., 0., 1.); }";
const GLASS_FRAGMENT = `#version 300 es
precision highp float;
uniform sampler2D content; // the words, premultiplied
uniform vec2 nodeSize;     // the canvas, in pixels
uniform vec3 page;         // where the canvas starts in the words' picture, and the picture's pixels per screen pixel
uniform vec2 origin, size; // the glass in the canvas
uniform float radius, shift, band, disp, gloss, isDark, rimScale, saturation, density, lensPull, spread;
uniform vec3 split;        // the rim's red and blue: how far apart, how strong each
out vec4 o;

float sdPill(vec2 p, vec2 halfSize, float r) {
  vec2 q = abs(p) - halfSize + vec2(r);
  return length(max(q, vec2(0.))) + min(max(q.x, q.y), 0.) - r;
}
vec2 pillNormal(vec2 p, vec2 halfSize, float r) {
  vec2 g = vec2(sdPill(p + vec2(1., 0.), halfSize, r) - sdPill(p - vec2(1., 0.), halfSize, r),
                sdPill(p + vec2(0., 1.), halfSize, r) - sdPill(p - vec2(0., 1.), halfSize, r));
  float len = length(g);
  return len > 1e-4 ? g / len : vec2(0., -1.);
}
// Snell's law: the sideways deviation of a ray through thick glass
float snellBend(float sinI, float cosI, float ior) {
  float sinT = sinI / max(ior, 1.01);
  float cosT = sqrt(max(.01, 1. - sinT * sinT));
  return clamp((sinI * cosT - cosI * sinT) / max(cosI * cosT + sinI * sinT, .28), 0., 2.35);
}
vec4 words(vec2 c) {
  vec2 px = (c + page.xy) * page.z, all = vec2(textureSize(content, 0));
  if (any(lessThan(px, vec2(0.))) || any(greaterThan(px, all))) return vec4(0.);
  return texture(content, px / all);
}
void light(vec3 c, float a) { o = o * (1. - a) + vec4(c, 1.) * a; }

void main() {
  vec2 coord = vec2(gl_FragCoord.x, nodeSize.y - gl_FragCoord.y);
  vec4 plain = words(coord);
  vec2 halfSize = size * .5, p = coord - origin - halfSize;
  float d = sdPill(p, halfSize, radius);
  if (d > .85 * density) { o = plain; return; }
  float cov = 1. - smoothstep(-.85 * density, .75 * density, d);
  vec2 n = pillNormal(p, halfSize, radius);

  float edgeFactor = 1. - clamp(-d / max(band, 1.), 0., 1.);
  float domeZ = sqrt(max(0., 1. - edgeFactor * edgeFactor));
  float slope = edgeFactor / max(domeZ, .24);
  float sinI = clamp(slope * inversesqrt(1. + slope * slope), 0., .96);
  float cosI = sqrt(max(.001, 1. - sinI * sinI));
  float omc = 1. - cosI, omc2 = omc * omc;
  float fresnel = .04 + .96 * omc2 * omc2 * omc;
  float bevelW = edgeFactor * edgeFactor * (.35 + .65 * edgeFactor);
  vec2 baseUv = coord - p * lensPull;
  float opticalThick = shift * 1.48 * bevelW;
  float iorBase = 1.52, iorSpread = clamp(disp / max(shift, 1.) * .48, 0., .14);
  float edgeRefract = opticalThick * snellBend(sinI, cosI, iorBase);
  // Full glass: five looks through the glass, blue bent more than red. Light glass (disp 0) and the flat middle: one
  float edgeB = edgeRefract, edgeR = edgeRefract;
  if (iorSpread > 0.) {
    edgeB = opticalThick * snellBend(sinI, cosI, iorBase + iorSpread);
    edgeR = opticalThick * snellBend(sinI, cosI, max(1.04, iorBase - iorSpread));
  }
  // (the editor's own: along the straight sides of a wide glass the bend stops short of where it would read the words
  // backwards, as they stood mirrored along its top and bottom edge; there it only stretches them, more and more toward
  // the edge. The round ends and round buttons keep the whole bend)
  float most = abs(p.y) * (1. - lensPull) * .45 * abs(p.y) / halfSize.y, tall = abs(n.y) * edgeRefract;
  vec2 way = n; if (size.x > size.y * 1.15 && tall > most) way.y *= mix(most / tall, 1., smoothstep(.1, .8, abs(n.x)));
  // (the editor's own: words grown toward the glass's ends split too, blue further out than red, none in the middle)
  float ux = p.x / halfSize.x; vec2 far = vec2(ux * abs(ux) * spread, 0.);
  if ((edgeB - edgeR) * .5 + abs(far.x) > .04) {
    vec4 cB = words(baseUv - way * edgeB - far), cC = words(baseUv - way * (edgeRefract + edgeB) * .5 - far * .5), cG = words(baseUv - way * edgeRefract);
    vec4 cO = words(baseUv - way * (edgeRefract + edgeR) * .5 + far * .5), cR = words(baseUv - way * edgeR + far);
    o.r = cR.r * .60 + cO.r * .40;
    o.g = cG.g * .56 + cO.g * .22 + cC.g * .22;
    o.b = cB.b * .60 + cC.b * .40;
    o.a = (cR.a * .60 + cO.a * .40 + cG.a * .56 + cO.a * .22 + cC.a * .22 + cB.a * .60 + cC.a * .40) / 3.;
    o.rgb = clamp(mix(vec3(dot(o.rgb, vec3(.2126, .7152, .0722))), o.rgb, min(saturation, 1.32)), 0., 1.);
  } else o = words(baseUv - way * edgeRefract);

  float relY = clamp((coord.y - origin.y) / max(size.y, 1.), 0., 1.);
  float softTopDome = 1. - smoothstep(0., .36, relY);
  light(vec3(1.), clamp(softTopDome * softTopDome * mix(.22, .13, isDark) * gloss, 0., .30));
  float botT = smoothstep(.70, 1., relY);
  o.rgb += mix(vec3(1., .99, .98), vec3(.92, .94, .98), isDark) * botT * botT * mix(.17, .095, isDark) * gloss;

  float topDir = clamp(dot(n, vec2(-.28, -.96)) * .5 + .5, 0., 1.);
  float botDir = clamp(dot(n, vec2(.28, .96)), 0., 1.);
  float endDir = abs(n.x);
  float edgeLine = 1. - smoothstep(0., .95 * density, abs(d + .55 * density));
  light(vec3(.08, .10, .14), edgeLine * mix(.09, 0., isDark) * rimScale * min(1., gloss));
  float specMask = 1. - smoothstep(.4 * density, 1.7 * density, abs(d + 1.1 * density));
  float topArc = clamp(dot(n, vec2(-.34, -.94)), 0., 1.);
  float botArc = clamp(dot(n, vec2(.32, .95)), 0., 1.);
  float specInt = (.12 + .64 * topArc * topArc + .44 * botArc * botArc + .16 * endDir * endDir + fresnel * .55) * mix(.80, .56, isDark) * gloss * rimScale;
  light(vec3(1.), clamp(specMask * specInt, 0., .78));
  float caustic = botArc * botArc * fresnel * mix(.28, .18, isDark) * gloss * rimScale;
  float innerGlass = (1. - smoothstep(0., 4.2 * density, -d)) * (.10 + .34 * topDir + .24 * botDir + fresnel * .45);
  light(vec3(.98, .99, 1.), clamp(innerGlass * mix(.18, .12, isDark) * gloss * rimScale + caustic, 0., .28));

  // the rim's colours: red up and left, blue down and right, added as light
  if (split.x > 0.) {
    o.rgb += vec3(1., .16, .16) * split.y * smoothstep(-.5, .5, sdPill(p - vec2(split.x), halfSize, radius));
    o.rgb += vec3(.16, .47, 1.) * split.z * smoothstep(-.5, .5, sdPill(p + vec2(split.x), halfSize, radius));
  }
  o = mix(plain, clamp(o, 0., 1.), cov);
}`;

// ---- the canvases ----
// One canvas with its own WebGL context per glass on screen (nearly always one; two when a second control is pressed
// while the first one's glass still lands), kept and used again: a context and its program take a while to make.
const glassFree = [];
function glassMake() {
  const cv = document.createElement("canvas"); cv.className = "lqgl"; cv.setAttribute("aria-hidden", "true"); cv.width = cv.height = 1;
  const gl = cv.getContext("webgl2", { alpha: true, antialias: false, depth: false, stencil: false }); if (!gl) return null;
  const P = gl.createProgram();
  for (const [t, src] of [[gl.VERTEX_SHADER, GLASS_VERTEX], [gl.FRAGMENT_SHADER, GLASS_FRAGMENT]]) { const s = gl.createShader(t); gl.shaderSource(s, src); gl.compileShader(s); gl.attachShader(P, s); }
  gl.linkProgram(P); gl.useProgram(P); gl.bindTexture(gl.TEXTURE_2D, gl.createTexture());
  for (const k of [gl.TEXTURE_MIN_FILTER, gl.TEXTURE_MAG_FILTER]) gl.texParameteri(gl.TEXTURE_2D, k, gl.LINEAR);
  for (const k of [gl.TEXTURE_WRAP_S, gl.TEXTURE_WRAP_T]) gl.texParameteri(gl.TEXTURE_2D, k, gl.CLAMP_TO_EDGE);
  gl.pixelStorei(gl.UNPACK_PREMULTIPLY_ALPHA_WEBGL, true);
  const at = {}, pic = document.createElement("canvas"), G = { cv, pic, ink: pic.getContext("2d"), lost: false,
    ok() { if (G.checked) return true; if (!gl.getProgramParameter(P, gl.LINK_STATUS)) { if (!gl.isContextLost()) console.error("glass: " + gl.getProgramInfoLog(P)); return false; } return G.checked = true; },
    // sizes only grow while a glass is on (each change makes the browser a new buffer), in steps of 32
    fit(w, h) { if (w > cv.width || h > cv.height) { cv.width = Math.max(cv.width, w); cv.height = Math.max(cv.height, h); gl.viewport(0, 0, cv.width, cv.height); } },
    // the words' picture has changed
    words() { gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA, gl.RGBA, gl.UNSIGNED_BYTE, pic); },
    draw(u) { u.nodeSize = [cv.width, cv.height]; for (const n in u) { const v = [].concat(u[n]); gl["uniform" + v.length + "f"](n in at ? at[n] : at[n] = gl.getUniformLocation(P, n), ...v); } gl.drawArrays(gl.TRIANGLES, 0, 3); },
    // back on the shelf for the next press
    release() { cv.remove(); cv.width = cv.height = pic.width = pic.height = 1; if (!G.lost && glassFree.length < 2) glassFree.push(G); else gl.getExtension("WEBGL_lose_context")?.loseContext(); } };
  gl.drawArrays(gl.TRIANGLES, 0, 3); // (the graphics side builds the program now, on its own; asking how it went would hold the page up, so that waits for the first press: ok)
  cv.addEventListener("webglcontextlost", () => { G.lost = true; const i = glassFree.indexOf(G); if (i >= 0) glassFree.splice(i, 1); });
  return G;
}
let glassNone = false; // no WebGL 2 here: pressed controls play the Flat glass
function glassGL() { if (glassNone) return null; const G = glassFree.pop() || glassMake(); if (!G?.ok()) { glassNone = !G || !G.cv.getContext("webgl2").isContextLost(); return null; } return G; }
// made while the page is idle, so the first press finds it ready
function glassWarm() { if (!glassFree.length && !glassNone) { const G = glassMake(); if (G) glassFree.push(G); else glassNone = true; } }

// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { glassBend, glassGL, glassWarm };
expose({ glassBendAt: () => glassBendAt, RIM_BEND: () => RIM_BEND, glassBend: () => glassBend,
  GLASS_VERTEX: () => GLASS_VERTEX, GLASS_FRAGMENT: () => GLASS_FRAGMENT, glassFree: () => glassFree,
  glassMake: () => glassMake, glassNone: () => glassNone, glassGL: () => glassGL, glassWarm: () => glassWarm },
  { glassBendAt: v => (glassBendAt = v), glassMake: v => (glassMake = v), glassNone: v => (glassNone = v),
  glassGL: v => (glassGL = v), glassWarm: v => (glassWarm = v) });
