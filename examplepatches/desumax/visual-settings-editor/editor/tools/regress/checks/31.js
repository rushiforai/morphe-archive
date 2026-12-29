"use strict";
const { open, ok } = require("../harness.js");
const REPORT = "Dec 26 (Max, the speed of 0.1.49): the first scroll of a freshly opened Feed was late at almost every frame, and an Original / Morphe or a switch tapped while its cards were still being drawn drew all of them in the tap";
// the App view, a phone. __hold() waits until Feed, just opened, stands drawn more than a page past the screen with most
// of its cards still waiting, and stops the drawing there; __go() lets it go on. So nothing below depends on how fast the PC is
const phone = () => open("app/index.html", { viewport: { width: 395, height: 860 }, touch: true, init: () => {
  window.__waits = () => document.querySelectorAll("#list .growwait").length;
  window.__left = () => { const s = $("scroller"); return s.scrollHeight - s.clientHeight - s.scrollTop; };
  window.__frame = () => new Promise(requestAnimationFrame);
  let step = null;
  window.__hold = async pages => { while (!(section === "feed" && nav.is("screen") && growDrip && __left() > $("scroller").clientHeight * pages)) await __frame(); step = growDripStep; growDripStep = () => {}; await __frame(); await __frame(); return __waits(); };
  window.__go = () => { growDripStep = step; if (growDrip) growDrip.raf = requestAnimationFrame(growDripStep); };
  window.__done = async () => { for (let i = 0; i < 600 && __waits(); i++) await __frame(); return __waits(); };
  window.__touch = (type, el, y) => { const t = new Touch({ identifier: 1, target: el, clientX: 200, clientY: y }), up = type === "touchend"; el.dispatchEvent(new TouchEvent(type, { touches: up ? [] : [t], changedTouches: [t], bubbles: true, cancelable: true })); };
  // every card, its place, size and colours, and the same of its control
  window.__look = () => { const at = $("list").getBoundingClientRect().top; return [...document.querySelectorAll("#list [data-row], #list [data-row] .lt7, #list .band")].map(e => { const r = e.getBoundingClientRect(), c = getComputedStyle(e);
    return [e.closest("[data-row]")?.dataset.row || e.dataset.h, e.className, r.left, r.top - at, r.width, r.height].map(v => typeof v === "number" ? Math.round(v * 10) / 10 : v).join(" ") + ` ${c.color} ${c.backgroundColor} ${c.opacity}`; }); };
} });
const DESIGNS = ["glass", "m3", "yt"];
const feed = async (p, design) => {
  await p.evaluate(d => { uiPick(d); applyTheme(); renderAll(); setPicker(true, null); }, design); await p.waitForFunction(() => nav.is("menu"));
  await p.evaluate(() => { window.__was = null; }); await p.locator("#pickGrid [data-group=g_feed]").tap();
};

module.exports = [{
  name: "dec26-a-list-still-being-drawn-draws-nothing-while-it-moves-with-a-page-left-below",
  report: REPORT,
  async run() {
    const { p, ctx, errors } = await phone(), out = {};
    try {
      for (const d of DESIGNS) {
        await feed(p, d);
        out[d] = await p.evaluate(async () => {
          const r = { had: await __hold(1.4) }, sc = $("scroller"), el = document.querySelector("#list [data-row]"), page = sc.clientHeight; __go();
          // slowly, a page and more still below
          __touch("touchstart", el, 700); r.touch = __waits();
          for (let i = 0; i < 25; i++) { sc.scrollTop += 4; await __frame(); }
          r.moved = __waits(); r.left = __left() > page;
          // then as fast as a finger throws it (7000 px/s, 117 px a frame): the end of what is drawn is never met
          r.met = 0; r.least = 1e9; for (let i = 0; i < 40; i++) { sc.scrollTop += 117; await __frame(); if (__waits()) { r.least = Math.min(r.least, __left()); if (__left() < 2) r.met++; } }
          __touch("touchend", el, 100);
          r.waited = __waits(); r.after = await __done(); r.queue = !!growDrip || !!growHeld; return r;
        });
      }
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    if (process.env.SHOW) console.log(JSON.stringify(out));
    for (const [d, r] of Object.entries(out)) {
      ok(r.had > 60 && r.left, `setup, ${d}: ${JSON.stringify(r)}`);
      ok(r.touch === r.had && r.moved === r.had, `${d}: ${r.had - r.moved} cards were drawn while the list moved with more than a page below`);
      ok(!r.met, `${d}: the list met the end of what is drawn in ${r.met} frames`);
      ok(!r.after && !r.queue, `${d}: ${r.after} cards were never drawn once it rested`);
    }
  },
}, {
  name: "dec26-a-tap-on-a-list-still-being-drawn-leaves-the-rest-waiting",
  report: REPORT,
  async run() {
    const { p, ctx, errors } = await phone(), bad = [], K = "morphe_hide_latest_videos_button";
    try {
      for (const d of DESIGNS) for (const what of ["Original / Morphe", "a switch"]) {
        await feed(p, d); const had = await p.evaluate(() => __hold(1.2));
        const sw = `#list [data-row="${K}"] > .side [data-sw]`, was = await p.evaluate(k => [state[k], mode], K);
        await p.evaluate(() => { window.__focus = null; document.addEventListener("focusin", () => { window.__focus = __waits(); }, { once: true }); });
        // (a real finger: the focus it gives the switch reaches the list too)
        if (what === "a switch") await p.locator(sw).tap(); else await p.evaluate(() => setMode("orig"));
        const r = await p.evaluate(async k => { const o = { now: [state[k], mode], waits: __waits(), focus: window.__focus, room: __left() >= $("scroller").clientHeight }; __go(); o.after = await __done(); await __rt.wait(1200); o.look = __look(); return o; }, K);
        // the same values on a list drawn whole
        const whole = await p.evaluate(async () => { $("list").__cards = false; document.activeElement?.blur(); renderList(); await __rt.wait(1200); return __look(); });
        const off = r.look.map((x, i) => x === whole[i] ? "" : `${x} / ${whole[i]}`).filter(Boolean);
        if (!(had > 60) || JSON.stringify(was) === JSON.stringify(r.now)) bad.push(`setup, ${d}, ${what}: ${had} waiting, ${was} to ${r.now}`);
        if (what === "a switch" && r.focus !== had) bad.push(`${d}, ${what}: the finger's focus drew ${had - r.focus} cards`);
        if (r.waits !== had) bad.push(`${d}, ${what}: the tap drew ${had - r.waits} of ${had} waiting cards`);
        if (!r.room) bad.push(`${d}, ${what}: less than a page stands drawn below`);
        if (r.after) bad.push(`${d}, ${what}: ${r.after} cards never came`);
        if (off.length || r.look.length !== whole.length) bad.push(`${d}, ${what}: ${off.length} cards differ from a list drawn whole: ${off.slice(0, 2)}`);
        await p.evaluate(() => { setMode("mod"); }); await p.waitForTimeout(700);
      }
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    ok(!bad.length, bad.join(" | "));
  },
}, {
  // (what the two above must not lose. 0.1.49 drew the rest in the tap, so there it finds nothing waiting to begin with)
  name: "dec26-what-needs-the-whole-list-still-finds-it-after-a-tap-left-it-waiting",
  report: REPORT + " (left waiting by a tap, the rest must be there for a key, a screen reader, a jump to a card, a fold)",
  async run() {
    const { p, ctx, errors } = await phone(), out = {};
    const ways = {
      "the Tab key": () => document.body.dispatchEvent(new KeyboardEvent("keydown", { key: "Tab", bubbles: true })) && 0,
      "a focus without a finger": () => document.querySelector("#list [data-sw]").focus(),
      "a section's name": () => document.querySelector("#list .band").click(),
      "a card's sub-settings pill": () => [...document.querySelectorAll("#list .kidbtn:not(.bandbtn)")].find(e => e.offsetWidth).click(),
      "a finger on the preview": () => __touch("touchstart", $("stage"), 150),
      "a redraw with a waiting card selected": () => { setSelected([...document.querySelectorAll("#list .growwait[data-row]:not(.gone)")].at(-1).dataset.row); renderList(); },
      "a list that grew shorter than the screen": async () => { const cards = [...document.querySelectorAll("#list [data-row]")].filter(e => e.offsetHeight).slice(2); cards.forEach(e => { e.style.display = "none"; }); __go(); await __frame(); await __frame(); },
      "a jump to the last card": async () => { const k = [...document.querySelectorAll("#list .growwait[data-row]:not(.gone, .dis)")].at(-1).dataset.row; goToSetting(k); await __rt.wait(1500); const r = document.querySelector(`#list [data-row="${k}"]`).getBoundingClientRect(), s = $("scroller").getBoundingClientRect(); window.__seen = r.height > 0 && r.top >= s.top - 1 && r.bottom <= s.bottom + 1; },
    };
    try {
      for (const [name, act] of Object.entries(ways)) {
        await feed(p, "glass"); await p.evaluate(() => { window.__seen = true; return __hold(1.2); });
        out[name] = await p.evaluate(async src => { renderList(); const o = { tapped: __waits() }; await eval(`(${src})`)(); o.waits = __waits(); o.seen = window.__seen; __go(); o.after = await __done(); return o; }, act.toString());
        await p.evaluate(() => { document.activeElement?.blur(); keptFolds.bands = []; folded.clear(); setSelected(null); $("list").__cards = false; renderList(); }); await p.waitForTimeout(500);
      }
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    if (process.env.SHOW) console.log(JSON.stringify(out));
    for (const [name, r] of Object.entries(out)) ok(!r.waits && !r.after && r.seen, `${name}: ${JSON.stringify(r)}`);
  },
}];
