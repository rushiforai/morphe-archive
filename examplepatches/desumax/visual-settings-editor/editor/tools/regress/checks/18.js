// Dec 20. Interrupt entry at exact points in the Android handshake, before any real-time waits.
"use strict";
const { open, fakeApp, ok } = require("../harness.js");

const entry = (name, report, atReady, check, reduced = false) => ({
  name: "dec20-entry-" + name, report,
  async run() {
    const fa = fakeApp({ values: { morphe_hide_general_ads: true }, meta: { morphe_hide_general_ads: { type: "boolean" } } });
    const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 395, height: 860 }, touch: true, init: `(() => {
      window.__entry = { closes: 0, settles: 0 };
      if (${reduced}) { const mm = matchMedia.bind(window); window.matchMedia = q => /prefers-reduced-motion/.test(q) ? mm("all") : mm(q); }
      (${fa.init})(${JSON.stringify(fa.initArg)});
      const d = Object.getOwnPropertyDescriptor(window, "MorpheApp");
      Object.defineProperty(window, "MorpheApp", { configurable: true, get: d.get, set: o => {
        d.set(o); o.close = () => __entry.closes++; o.entered = () => __entry.settles++;
        o.ready = () => { try { (${atReady})(__entry, $("app")); } catch (e) { __entry.error = String(e); } };
      } });
    })()` });
    try {
      const r = await p.evaluate(() => ({ ...__entry, opacity: +getComputedStyle($("app")).opacity, state: nav.state }));
      ok(!errors.length && !r.error && check(r), JSON.stringify([r, errors]));
    } finally { await ctx.close(); }
  }
});

module.exports = [
  entry("early-back", "Back before reveal must stay invisible and ignore late entry, even after close.", (r, phone) => {
    morpheBack();
    r.from = +phone.getAnimations().find(a => "opacity" in a.effect.getKeyframes()[0]).effect.getKeyframes()[0].opacity;
  }, r => r.from < .02 && r.closes === 1 && // (.01: drawn ahead under a cover, app-post.js AWAY)
     r.settles === 0 && r.opacity === 0),
  entry("swipe", "A Back gesture during growth must track the finger from its current position.", (r, phone) => {
    morpheEnter();
    const grow = phone.getAnimations().find(a => "transform" in a.effect.getKeyframes()[0]);
    grow.pause(); grow.currentTime = 100;
    const pose = () => new DOMMatrixReadOnly(getComputedStyle(phone).transform);
    r.before = pose().a;
    morpheBackStart(0, 0); r.start = pose().a;
    morpheBackProgress(0, innerWidth / 2); r.x = pose().e;
    morpheBackCancel();
  }, r => r.before < 1 && Math.abs(r.start - r.before) < .001 && r.x > 8 && !r.closes && r.opacity === 1 && r.state === "menu"),
  entry("no-hidden-render", "Backing out during growth must not draw the hidden preview during exit.", r => {
    morpheEnter();
    ext.drawBehind = () => { r.changed = true; };
    morpheBack();
  }, r => !r.changed && r.closes === 1),
  entry("first-search", "Search during entry must skip the queued drawing of the previous preview.", r => {
    morpheEnter();
    r.draws = 0;
    const draw = ext.drawBehind;
    if (!draw) throw Error("no initial screen pending");
    ext.drawBehind = () => { r.draws++; draw(); };
    setSearch(true);
    r.search = $("list").dataset.view;
    setSearch(false);
    r.restored = $("list").dataset.view === section && !ext.drawBehind;
  }, r => r.search === "search" && r.restored && r.draws === 0),
  entry("idle-render", "Prepare the hidden preview once after growth, when the browser has time.", r => {
    r.draws = 0;
    const idle = window.requestIdleCallback.bind(window);
    window.requestIdleCallback = (fn, opts) => idle(d => {
      r.idle = true; try { fn(d); } finally { r.idle = false; }
    }, opts);
    ext.drawBehind = () => { r.draws++; r.whenIdle = r.idle; r.afterSettle = r.settles; ext.drawBehind = null; };
    morpheEnter();
  }, r => r.draws === 1 && r.whenIdle && r.afterSettle === 1 && r.settles === 1),
  entry("reduced", "Reduced motion must settle the native window immediately on reveal, once.", r => {
    morpheEnter(); morpheEnter(); r.now = r.settles;
  }, r => r.now === 1 && r.settles === 1 && r.opacity === 1, true)
];
