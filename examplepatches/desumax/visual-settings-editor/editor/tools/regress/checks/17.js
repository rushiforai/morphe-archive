// Animation engine regressions. Run with tools/regress/regress.js --only dec20-engine.
"use strict";
const { open, ok } = require("../harness.js");

module.exports = [
  {
    name: "dec20-engine-pill-remeasure",
    report: "Dec 20: repeated layout in a stationary preview while a comparison message is visible.",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 395, height: 860 }, touch: true });
      try {
        const result = await p.evaluate(async () => {
          await __rt.show("morphe_live_chat_translate_copy_button");
          // (the comparison is drawn once more a frame or two after it is selected: on a fast machine the pill was put on phones about to go)
          const frame = () => new Promise(r => requestAnimationFrame(r));
          let dev = null; for (let same = 0; same < 10;) { await frame(); const d = $("canvas").querySelector(".dev.pu7"); same = d && d === dev ? same + 1 : 0; dev = d; }
          clock.stop("steps"); clock.stop("scenario");
          const pill = document.createElement("div");
          pill.className = "toastin"; pill.textContent = "Copied"; dev.appendChild(pill);
          await __rt.wait(600);
          const orig = pillProbe;
          let probes = 0; window.pillProbe = (...args) => { probes++; return orig(...args); };
          try {
            for (let i = 0; i < 20; i++) await frame();
            const idle = probes;
            pill.firstChild.data = "Copied again";
            await frame(); await frame();
            const copy = pill._under, text = copy.textContent, changed = probes > idle;
            pill.remove(); await frame(); await frame();
            return { idle, text, changed, removed: !copy.isConnected };
          } finally { window.pillProbe = orig; }
        });
        ok(!result.idle && result.changed && result.text === "Copied again" && result.removed, JSON.stringify(result));
        ok(!errors.length, errors.join("; "));
      } finally { await ctx.close(); }
    }
  },
  {
    name: "dec20-engine-caption-clock",
    report: "Dec 20: frame drops in preview animations and interrupted comparisons.",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 395, height: 860 }, touch: true });
      try {
        const result = await p.evaluate(() => {
          const gen = document.createElement("div"), cap = document.createElement("div");
          cap.textContent = "Caption"; gen.appendChild(cap); document.body.appendChild(gen);
          const start = { x: 0, y: 0, w: 50, fs: "8px", lh: "10px" }, end = { ...start, x: 10 };
          // Drive the glide one frame at a time. Switching back to the usual duration must
          // not stretch an already running short turn or start a second animation loop.
          const queued = [], raf = window.requestAnimationFrame;
          window.requestAnimationFrame = cb => queued.push(cb);
          try {
            setPairMs(400); glideCap(gen, cap, start, end); setPairMs(MOVE_MS);
            const now = performance.now(), first = queued.length;
            queued.splice(0).forEach(cb => cb(now + 200));
            const middle = queued.length;
            cap.textContent = "New caption";
            queued.splice(0).forEach(cb => cb(now + 410));
            return { first, middle, pending: queued.length, visible: !cap.style.opacity && !cap._gliding };
          } finally { window.requestAnimationFrame = raf; gen.remove(); setPairMs(MOVE_MS); }
        });
        ok(result.first === 1 && result.middle === 1 && !result.pending && result.visible, JSON.stringify(result));
        ok(!errors.length, errors.join("; "));
      } finally { await ctx.close(); }
    }
  },
  {
    name: "dec20-engine-turn",
    report: "Dec 20: preview hitches during a phone turn and when leaving a comparison.",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 395, height: 860 }, touch: true });
      try {
        const result = await p.evaluate(async () => {
          await __rt.show("morphe_niconico_comments_separate_portrait");
          await __rt.wait(350);
          const gen = $("canvas").querySelector(".duo7.gen"), dev = gen.querySelector(".dev.land");
          const before = measurePair(gen);
          turn(dev, "port", null, 400);
          const during = measurePair(gen);
          gen._measured = null; PAIR_MEMO.clear();
          const fresh = measurePair(gen);
          stopScenario();
          return { before, during, fresh, normal: pairMs === MOVE_MS };
        });
        ok(result.normal && JSON.stringify(result.during) === JSON.stringify(result.fresh), JSON.stringify(result));
        ok(!errors.length, errors.join("; "));
      } finally { await ctx.close(); }
    }
  }
];
