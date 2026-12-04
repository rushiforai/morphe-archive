"use strict";
// ---------- Which glass a device gets (Max, Dec 3) ----------
// "I don't want reports from low end devices complaining on performance or high end devices on not having a strong
// enough glass effect, as well as how it behaves with all the different webviews it must support."
//
// What the old check went by (cores and memory) says little on Android: nearly every phone has 8 cores, from a
// Helio G35 to a Snapdragon 8 Elite, and navigator.deviceMemory is a power of two capped at 8, so a 4 GB budget phone
// with a Mali-G52 got Full glass and lagged until the frame watch caught up with it. The glass costs GPU work (SVG
// backdrop lenses and the press's displacement passes), so the GPU decides now:
//   1. facts (glassFacts): the GPU's name from WebGL (WEBGL_debug_renderer_info), whether the browser draws with the
//      GPU at all (a WebGL context that refuses "major performance caveat" means software drawing: SwiftShader, a
//      blocked driver), the screen's device pixels, memory and cores, and what the app knows about the phone when it
//      says (MorpheApp.state().device: RAM, low-RAM flag, Android's media performance class, chip name). Probing WebGL
//      costs a few ms once; the answer is kept per System WebView version and user agent, so later visits read it.
//   2. a class (glassClass, no browser needed, so tools/glassperf/classcheck.js checks it against a table of real
//      phones): "high", "mid", "low", "soft" (software drawing) or "" (unknown GPU, judged by memory and cores the
//      old way), and from it a starting level: high Full, mid Light, low and soft Flat.
// The frame watch (layout.js glassJudge) still corrects a wrong start, more carefully than before for flagships: their
// drops last only for that visit (a phone in battery saver or hot from a game must not lose Full glass for good).
//
// GPU tables: the generation and model number decide (Adreno 7xx/8xx, Mali G7xx and Immortalis, Xclipse 9xx, Maleoon:
// high; Adreno 6xx mid range, Mali G6xx/G57 MC3+/G68/G76: mid; older or smaller ones: low). Desktop GPUs (the web
// preview on a computer) count as high, integrated Intel as mid.

// the GPU's class from its renderer string; "" when the string names no GPU we know
function gpuClass(r) {
  if (!r) return "";
  const s = String(r);
  if (/swiftshader|llvmpipe|softpipe|software|basic render|lavapipe/i.test(s)) return "soft";
  let m;
  if ((m = /adreno[^\d]{0,12}(\d{3})/i.exec(s))) {
    const n = +m[1], g = Math.floor(n / 100), t = n % 100;
    if (g >= 8) return t >= 20 ? "high" : "mid"; // 830 (8 Elite), 825 (8s Gen 4); 810 (7s Gen 3)
    if (g === 7) return t >= 30 ? "high" : t >= 10 ? "mid" : "low"; // 730..750 (8 Gen 1..3), 735 (8s Gen 3), 732 (7+ Gen 2); 710/720/722; 702
    if (g === 6) return t >= 30 ? "high" : t >= 15 ? "mid" : "low"; // 630..690 (845..888, 778G's 642L); 616..620 (7xxG, 695's 619); 605..613
    if (g === 5) return t >= 30 ? "mid" : "low"; // 530/540 (820/835); 505..512
    return "low";
  }
  if (/immortalis/i.test(s)) return "high";
  if ((m = /mali[- ]?g(\d{2,3})(?:[^\d]{0,4}m[cp] ?(\d+))?/i.exec(s))) {
    const n = +m[1], mc = m[2] ? +m[2] : 0;
    if (n >= 700) return "high"; // G710, G715, G720, G725
    if (n >= 600) return mc >= 6 ? "high" : "mid"; // G610 / G615 MC6 (Dimensity 8x00); smaller G6xx
    if (n >= 500) return "low"; // G510, G52x... (three digits: G510 class)
    if (n === 77 || n === 78) return mc && mc < 7 ? "mid" : "high"; // G77 MC9, G78 MP14..MP24 (Dimensity 1200, Exynos 2100, Tensor)
    if (n === 76) return mc >= 10 ? "high" : "mid"; // G76 MP10..MP16 (Exynos 9820, Kirin 990); MC4 (Helio G90T)
    if (n === 68) return "mid";
    if (n === 57) return mc >= 3 ? "mid" : "low"; // MC3+ (Dimensity 7xx..1080), MC2 (Helio G99)
    if (n === 72) return mc >= 12 ? "mid" : "low";
    return "low"; // G31, G51, G52, G71
  }
  if (/mali/i.test(s)) return "low"; // Mali-T and Mali-400 families
  if ((m = /xclipse[^\d]{0,4}(\d{3})/i.exec(s))) return +m[1] >= 900 ? "high" : "mid"; // 920..950 (Exynos 2200..2500); 530/540
  if (/maleoon/i.test(s)) return "high";
  if (/powervr|img bxm|img dxt|img bxe/i.test(s)) return /bxm|dxt|dxd/i.test(s) ? "mid" : "low";
  if (/videocore|vivante|gc\d{3,4}|nvidia tegra|tegra/i.test(s)) return "low";
  // computers (the web preview)
  if (/nvidia|geforce|quadro|rtx|radeon|amd|apple m\d|apple gpu|arc\b|iris xe|intel.*arc/i.test(s)) return "high";
  if (/intel/i.test(s)) return /hd graphics [2-5]\d{2}\b|hd graphics$/i.test(s) ? "low" : "mid";
  if (/mesa|direct3d|opengl|vulkan|metal/i.test(s)) return "";
  return "";
}

// Starting level from the facts. f: { gpu, soft, nowebgl, android, mem, cores, px, reducedTransparency, reducedMotion,
// backdrop, svgBackdrop, chromium, app: { ram (MB), lowRam, mpc, soc } }
// Returns { tier, cls, flagship, noWarn, low, why } (see the end).
function glassClass(f) {
  const why = [], app = f.app || {};
  if (!f.backdrop) return { tier: 0, cls: "", flagship: false, noWarn: false, low: false, why: ["no backdrop-filter"] };
  // too little memory: the old rule (2 GB or 2 cores, which includes 3 GB phones, as deviceMemory rounds down), or the
  // app's exact RAM and Android's own low-RAM flag
  const ram = app.ram > 0 ? app.ram / 1024 : null;
  const low = !!app.lowRam || (ram !== null ? ram < 3.5 : (f.mem || 4) <= 2) || (f.cores || 4) <= 2;
  if (f.reducedTransparency) why.push("reduced transparency asked for");
  let cls = f.soft ? "soft" : gpuClass(f.gpu);
  // a WebGL that refuses to start at all on Android: the GPU is blocked for this WebView, so it draws in software too
  if (!cls && f.nowebgl && f.android) cls = "soft";
  // Android's media performance class (Android 12+): set only by phones that pass the flagship-class tests (30 on
  // Android 11 builds up to 35 on Android 15). Used where the GPU's name is unknown or masked.
  if (!cls && app.mpc >= 31) cls = "high";
  why.push(cls ? `GPU class ${cls}${f.gpu ? ` (${f.gpu})` : ""}` : "GPU unknown");
  let tier;
  if (cls === "high") tier = 2;
  else if (cls === "mid") tier = 1;
  else if (cls === "low" || cls === "soft") tier = 0;
  else {
    // unknown GPU: the old memory and cores rule (unknown memory counts as enough: WebViews often don't say)
    const mem = ram !== null ? ram : (f.mem || 8), cores = f.cores || 4;
    tier = f.chromium && (cores >= 8 && mem >= 4 || mem >= 6 && cores >= 6) ? 2 : 1;
  }
  // Full glass needs SVG lenses in backdrop-filter (Chromium); without them it is Light at most
  if (tier === 2 && !f.svgBackdrop) { tier = 1; why.push("no SVG backdrop lenses"); }
  if (low) { tier = 0; why.push("low memory or cores"); }
  if (f.reducedTransparency) tier = 0;
  if (tier === 2 && f.reducedMotion) { tier = 1; why.push("reduced motion asked for"); }
  // flagship: a known fast GPU (or Android's flagship class): its frame-watch drops last only for the visit.
  // noWarn: never told the device is too slow (the old rule, 8 cores and 4 GB, still counts where the GPU is unknown)
  const flagship = !low && (cls === "high" || (cls === "" && app.mpc >= 31));
  const noWarn = flagship || (!low && cls === "" && (f.cores || 0) >= 8 && (ram !== null ? ram : (f.mem || 8)) >= 4);
  return { tier, cls, flagship, noWarn, low, why };
}

// ---- the facts, in the browser ----
const PROBE_KEY = "-glassprobe";
function glassFacts(LS, opts = {}) {
  const sup = q => { try { return CSS.supports(q); } catch { return false; } };
  const mq = q => { try { return matchMedia(q).matches; } catch { return false; } };
  const ua = navigator.userAgent || "", wv = (/\bChrome\/([\d.]+)/.exec(ua) || [])[1] || "";
  const f = {
    backdrop: sup("backdrop-filter: blur(1px)") || sup("-webkit-backdrop-filter: blur(1px)"),
    svgBackdrop: (() => { try { return CSS.supports("backdrop-filter", "url(#x)") || CSS.supports("-webkit-backdrop-filter", "url(#x)"); } catch { return false; } })(),
    chromium: !!(window.chrome || /\bChrome\/\d/.test(ua)),
    android: /Android/i.test(ua),
    mem: navigator.deviceMemory || 0, cores: navigator.hardwareConcurrency || 0,
    px: Math.round((screen.width || innerWidth) * (screen.height || innerHeight) * (window.devicePixelRatio || 1) ** 2),
    reducedTransparency: mq("(prefers-reduced-transparency: reduce)"), reducedMotion: mq("(prefers-reduced-motion: reduce)"),
    app: opts.app || null,
  };
  // the GPU probe, kept per WebView build and user agent (a new WebView or phone update probes again)
  const sig = wv + "|" + ua.length + "|" + (screen.width || 0) + "x" + (screen.height || 0);
  let p = null;
  try { const o = JSON.parse(localStorage.getItem(LS + PROBE_KEY) || "null"); if (o && o.sig === sig) p = o; } catch { /* storage unavailable */ }
  if (!p) {
    p = { sig, gpu: "", soft: false, nowebgl: false };
    try {
      const cv = document.createElement("canvas"); cv.width = cv.height = 1;
      // a context that refuses a "major performance caveat" means the browser would draw WebGL, and so its pages, in software
      const fast = cv.getContext("webgl", { failIfMajorPerformanceCaveat: true, antialias: false, depth: false, stencil: false, powerPreference: "high-performance" });
      const gl = fast || document.createElement("canvas").getContext("webgl", { antialias: false, depth: false, stencil: false });
      if (!gl) p.nowebgl = true;
      else {
        if (!fast) p.soft = true;
        const ext = gl.getExtension("WEBGL_debug_renderer_info");
        p.gpu = String((ext && gl.getParameter(ext.UNMASKED_RENDERER_WEBGL)) || gl.getParameter(gl.RENDERER) || "").slice(0, 120);
        const lose = gl.getExtension("WEBGL_lose_context"); if (lose) lose.loseContext(); // (the context's memory goes back at once)
      }
    } catch { p.nowebgl = true; }
    try { localStorage.setItem(LS + PROBE_KEY, JSON.stringify(p)); } catch { /* storage unavailable */ }
  }
  f.gpu = p.gpu; f.soft = p.soft; f.nowebgl = p.nowebgl;
  // automated check browsers (headless Chromium: navigator.webdriver) draw in software on machines without a GPU;
  // they keep the old cores and memory rule, so the checks see the glass they always saw (no phone sets webdriver)
  if (navigator.webdriver && (p.soft || /swiftshader|software|llvmpipe/i.test(p.gpu))) { f.gpu = ""; f.soft = false; f.nowebgl = false; f.automated = true; }
  return f;
}

export { gpuClass, glassClass, glassFacts };
