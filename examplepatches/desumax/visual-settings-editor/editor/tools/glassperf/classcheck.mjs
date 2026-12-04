#!/usr/bin/env node
// classcheck: which glass level real phones start at (web/js/glassclass.js), checked against what each can keep up
// with. Exits 1 on a wrong start. Run: node tools/glassperf/classcheck.mjs   (no browser needed)
//
// The renderer strings are what each phone's WebView reports through WEBGL_debug_renderer_info; memory is what
// navigator.deviceMemory says (a power of two: 3 GB reads 2, 6 GB reads 4, 12 GB reads 8), cores what
// hardwareConcurrency says (8 on nearly every phone, which is why cores no longer decide).
import { glassClass, gpuClass } from "../../web/js/glassclass.js";

const base = { backdrop: true, svgBackdrop: true, chromium: true, android: true, reducedTransparency: false, reducedMotion: false, px: 1080 * 2400, app: null };
// [name, facts, expected tier, expected flagship]
const PHONES = [
  // flagships: Full, never warned, their drops last a visit
  ["Realme GT 8 Pro (Snapdragon 8 Elite Gen 5)", { gpu: "Adreno (TM) 840", mem: 8, cores: 8, px: 1440 * 3168 }, 2, true],
  ["Galaxy S25 (Snapdragon 8 Elite)", { gpu: "Adreno (TM) 830", mem: 8, cores: 8 }, 2, true],
  ["Galaxy S25, WebView on ANGLE", { gpu: "ANGLE (Qualcomm, Adreno (TM) 830, OpenGL ES 3.2)", mem: 8, cores: 8 }, 2, true],
  ["Pixel 8 (Tensor G3)", { gpu: "Mali-G715", mem: 8, cores: 9 }, 2, true],
  ["Pixel 6 (Tensor)", { gpu: "Mali-G78", mem: 8, cores: 8 }, 2, true],
  ["Galaxy S24 (Exynos 2400)", { gpu: "Samsung Xclipse 940", mem: 8, cores: 10 }, 2, true],
  ["Dimensity 9300", { gpu: "Mali-G720-Immortalis MC12", mem: 8, cores: 8 }, 2, true],
  ["Snapdragon 8 Gen 2", { gpu: "Adreno (TM) 740", mem: 8, cores: 8 }, 2, true],
  ["Snapdragon 888", { gpu: "Adreno (TM) 660", mem: 8, cores: 8 }, 2, true],
  ["Snapdragon 778G", { gpu: "Adreno (TM) 642L", mem: 4, cores: 8 }, 2, true],
  ["Dimensity 8200 (G610 MC6)", { gpu: "Mali-G610 MC6", mem: 8, cores: 8 }, 2, true],
  ["Kirin 9000S", { gpu: "Maleoon 910", mem: 8, cores: 8 }, 2, true],
  // mid range: Light
  ["Snapdragon 7 Gen 1", { gpu: "Adreno (TM) 662", mem: 8, cores: 8 }, 2, true],
  ["Snapdragon 7s Gen 2", { gpu: "Adreno (TM) 710", mem: 8, cores: 8 }, 1, false],
  ["Snapdragon 695", { gpu: "Adreno (TM) 619", mem: 4, cores: 8 }, 1, false],
  ["Snapdragon 732G", { gpu: "Adreno (TM) 618", mem: 4, cores: 8 }, 1, false],
  ["Dimensity 1080 (G68 MC4)", { gpu: "Mali-G68 MC4", mem: 8, cores: 8 }, 1, false],
  ["Dimensity 7050 (G68 MC4)", { gpu: "Mali-G68 MC4", mem: 4, cores: 8 }, 1, false],
  ["Dimensity 720 (G57 MC3)", { gpu: "Mali-G57 MC3", mem: 4, cores: 8 }, 1, false],
  ["Exynos 1380 (G68 MP5)", { gpu: "Mali-G68 MP5", mem: 4, cores: 8 }, 1, false],
  ["Exynos 1580 (Xclipse 540)", { gpu: "Samsung Xclipse 540", mem: 8, cores: 8 }, 1, false],
  ["Helio G90T (G76 MC4)", { gpu: "Mali-G76 MC4", mem: 4, cores: 8 }, 1, false],
  // low end: Flat (the old check gave most of these Full: 8 cores and 4 GB)
  ["Galaxy A14 4G (Helio G80, G52 MC2)", { gpu: "Mali-G52 MC2", mem: 4, cores: 8 }, 0, false],
  ["Redmi Note 13 4G (Snapdragon 685, Adreno 610)", { gpu: "Adreno (TM) 610", mem: 4, cores: 8 }, 0, false],
  ["Helio G99 (G57 MC2)", { gpu: "Mali-G57 MC2", mem: 4, cores: 8 }, 0, false],
  ["Snapdragon 4 Gen 2 (Adreno 613)", { gpu: "Adreno (TM) 613", mem: 4, cores: 8 }, 0, false],
  ["Unisoc T606 (G57 MP1)", { gpu: "Mali-G57", mem: 4, cores: 8 }, 0, false],
  ["Helio G35 (PowerVR GE8320)", { gpu: "PowerVR Rogue GE8320", mem: 2, cores: 8 }, 0, false],
  ["Snapdragon 450 (Adreno 506)", { gpu: "Adreno (TM) 506", mem: 2, cores: 8 }, 0, false],
  ["Exynos 850 (G52)", { gpu: "Mali-G52", mem: 4, cores: 8 }, 0, false],
  // software drawing or a blocked GPU: Flat whatever the phone
  ["any phone, GPU blocked (SwiftShader)", { gpu: "Google SwiftShader", mem: 8, cores: 8 }, 0, false],
  ["any phone, WebGL refused the fast path", { gpu: "Adreno (TM) 740", soft: true, mem: 8, cores: 8 }, 0, false],
  ["Android, no WebGL at all", { gpu: "", nowebgl: true, mem: 8, cores: 8 }, 0, false],
  // little memory: Flat (and warned, as before)
  ["flagship GPU, 3 GB (reads 2)", { gpu: "Adreno (TM) 740", mem: 2, cores: 8 }, 0, false],
  ["app says 3 GB exactly", { gpu: "Adreno (TM) 660", mem: 4, cores: 8, app: { ram: 2900 } }, 0, false],
  ["app says low-RAM device", { gpu: "Adreno (TM) 660", mem: 4, cores: 8, app: { lowRam: true, ram: 6000 } }, 0, false],
  // GPU unknown (masked renderer): the app's flagship class, else the old cores and memory rule
  ["masked GPU, flagship class 34", { gpu: "", mem: 8, cores: 8, app: { mpc: 34, ram: 12000 } }, 2, true],
  ["masked GPU, 8 cores 8 GB", { gpu: "", mem: 8, cores: 8 }, 2, false],
  ["masked GPU, 8 cores 4 GB", { gpu: "", mem: 4, cores: 8 }, 2, false],
  ["masked GPU, 6 cores 4 GB", { gpu: "", mem: 4, cores: 6 }, 1, false],
  // what the person asked for wins
  ["flagship, reduced transparency", { gpu: "Adreno (TM) 830", mem: 8, cores: 8, reducedTransparency: true }, 0, true],
  ["flagship, reduced motion", { gpu: "Adreno (TM) 830", mem: 8, cores: 8, reducedMotion: true }, 1, true],
  // computers (the web preview)
  ["PC, GeForce", { android: false, gpu: "ANGLE (NVIDIA, NVIDIA GeForce RTX 4070 (0x00002786) Direct3D11 vs_5_0 ps_5_0, D3D11)", mem: 8, cores: 16 }, 2, true],
  ["laptop, Intel UHD", { android: false, gpu: "ANGLE (Intel, Intel(R) UHD Graphics 620 (0x00005917) Direct3D11 vs_5_0 ps_5_0, D3D11)", mem: 8, cores: 8 }, 1, false],
  ["Mac, Apple M2", { android: false, gpu: "ANGLE (Apple, ANGLE Metal Renderer: Apple M2, Unspecified Version)", mem: 8, cores: 8 }, 2, true],
  ["Firefox or Safari (no SVG backdrop lenses)", { android: false, chromium: false, svgBackdrop: false, gpu: "Apple M1", mem: 8, cores: 8 }, 1, true],
  ["browser without backdrop-filter", { backdrop: false, gpu: "Adreno (TM) 830", mem: 8, cores: 8 }, 0, false],
];
let bad = 0;
for (const [name, f, tier, flag] of PHONES) {
  const r = glassClass({ ...base, ...f });
  const ok = r.tier === tier && r.flagship === flag;
  if (!ok) bad++;
  console.log(`${ok ? "ok  " : "FAIL"} ${["Flat ", "Light", "Full "][r.tier]} ${r.flagship ? "flagship" : "        "} ${name}${ok ? "" : `  (expected ${["Flat", "Light", "Full"][tier]}${flag ? ", flagship" : ""}; ${r.why.join("; ")})`}`);
}
// every GPU family named at least once maps to a class
for (const s of ["Adreno (TM) 740", "Mali-G52 MC2", "PowerVR Rogue GE8320", "Samsung Xclipse 940", "Maleoon 910", "Google SwiftShader"]) if (!gpuClass(s)) { bad++; console.log("FAIL no class for " + s); }
console.log(bad ? `${bad} wrong` : `all ${PHONES.length} devices start at the expected level`);
process.exit(bad ? 1 : 0);
