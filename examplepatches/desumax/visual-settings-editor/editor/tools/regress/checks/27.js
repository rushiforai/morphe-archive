"use strict";
const { open, ok } = require("../harness.js");
const phone = async (then, o = {}) => {
  const r = await open("app/index.html", { viewport: { width: 395, height: 860 }, touch: true, ...o });
  await r.p.evaluate(() => { setTheme("glass"); setGlassForce(2); setDesign("clean"); applyTheme(); renderAll(); setPicker(true, null); });
  if (then) await r.p.evaluate(then);
  return r;
};

module.exports = [{
  name: "dec24-a-quick-tap-on-a-glass-control-plays-the-full-glass",
  report: "Dec 24 (Max): \"regression on the glass toggles, they no longer look the same in terms of glass pop animation and transitions\" (0.1.42 to 0.1.45: a tap under 100 ms only slid the thumb)",
  async run() {
    const bad = [], { p, ctx, errors } = await phone(() => { setPicker(false); quickSection("fullscreen"); });
    try {
      await p.waitForTimeout(900);
      const cdp = await ctx.newCDPSession(p);
      // (the tab last: its screen's preview has another height, and the tabs take no tap while it grows there)
      for (const [what, sel] of [["toggle", "#list .lt7[data-sw]"], ["section arrow", "#list .bandbtn"], ["tab", '#tabs [data-tab="flyout"]']]) {
        const at = await p.evaluate(sel => {
          const e = window.pressed = [...document.querySelectorAll(sel)].find(e => e.offsetWidth && !e.closest(".dis, .off")); if (!e) return null;
          e.scrollIntoView({ block: "center" }); const r = e.getBoundingClientRect(); return [r.left + r.width * (e.dataset.at === "r" ? .27 : .73), r.top + r.height / 2];
        }, sel);
        ok(at, `setup: no ${what}`); await p.waitForTimeout(500);
        await p.evaluate(() => { window.seen = { swell: 0, bent: 0, last: 0 }; addEventListener("pointerup", () => { const t0 = performance.now(); (function f() {
          const s = [...liquidSessions].find(s => s.box.contains(pressed) || s.box.dataset.sw && s.box.dataset.sw === pressed.dataset.sw), t = performance.now() - t0;
          if (s) { seen.swell = Math.max(seen.swell, s.p); seen.last = t; if (s.gl && s.gl.cv.style.visibility !== "hidden") seen.bent++; }
          if (t < 1500) requestAnimationFrame(f); })(); }, { once: true, capture: true }); });
        const touchPoints = [{ x: at[0], y: at[1] }];
        await cdp.send("Input.dispatchTouchEvent", { type: "touchStart", touchPoints }); await p.waitForTimeout(40);
        await cdp.send("Input.dispatchTouchEvent", { type: "touchEnd", touchPoints: [] }); await p.waitForTimeout(1600);
        const r = await p.evaluate(() => seen);
        if (r.swell < .8) bad.push(`${what}: the glass swelled to ${r.swell.toFixed(2)} of its press`);
        if (!r.bent) bad.push(`${what}: its words were never seen through the glass`);
        if (r.last < 400) bad.push(`${what}: the glass was over after ${Math.round(r.last)} ms`);
      }
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    ok(!bad.length, bad.join(" | "));
  },
}, {
  name: "dec24-first-openings-are-rehearsed-unseen-while-the-page-rests",
  report: "Dec 24 (Max): \"Nicotino comments on first cold open still stutters ... Things work normally after the first load but not on first load\" (the graphics side built its drawing programs in the middle of the first motion)",
  async run() {
    const { p, ctx, errors } = await phone(() => morpheEnter(), { rehearse: true }); let cut, r;
    try {
      // a finger takes the copy away at once, and what it cut short is shown again at the next rest
      await p.waitForFunction(() => trial && trial.did.includes("tabs"), null, { timeout: 15000 });
      cut = await p.evaluate(() => { const was = [...trial.did], box = trial.box; $("app").dispatchEvent(new PointerEvent("pointerdown", { bubbles: true, isPrimary: true, pointerId: 5 }));
        return { left: box.isConnected || liquidSessions.size > 0, kept: was.filter(x => rehearsed.has(x)) }; });
      r = await p.evaluate(async () => {
        const seen = { glass: 0, doors: 0, bad: new Set(), ids: 0 }, all = ["fonts", "tabs", "off", "pills", "area", "heading", "pop", "back"], shown = () => [...rehearsed].filter(x => !all.includes(x) && !x.startsWith("pop-")).length;
        for (const t0 = performance.now(); performance.now() - t0 < 45000 && (all.some(x => !rehearsed.has(x)) || shown() < 4);) {
          if (trial) {
            const b = trial.box, cs = getComputedStyle(b);
            if (+cs.opacity > .01 || cs.pointerEvents !== "none" || !b.inert) seen.bad.add("the copy can be seen or touched");
            if (b.querySelector("[data-row], [data-sw], [data-k]")) seen.bad.add("the copy has settings a look-up finds");
            if ($("list").closest(".trial7") || $("stage").closest(".trial7")) seen.bad.add("the copy stands before the page's own parts");
            if (glassWatch) seen.bad.add("the glass level is judged by its frames");
            if ([...liquidSessions].some(s => b.contains(s.box) && s.p > .5)) seen.glass++;
            if (b.querySelector(".lk7.go .lkh")) seen.doors++;
          }
          await new Promise(requestAnimationFrame);
        }
        const kinds = ["Script=Han", "Script=Hiragana", "Script=Katakana", "Script=Hangul", "Script=Arabic", "Script=Devanagari", "Extended_Pictographic"], drawn = [...DANMAKU, ...DANMAKU_MORE.map(x => JSON.stringify(x))].join();
        for (const k of kinds) { const x = RegExp(`\\p{${k}}`, "u"); if (x.test(drawn) && !SCRIPTS.some(s => x.test(s))) seen.bad.add(`the font of the comments' ${k} loads at the first tap`); }
        return { ...seen, bad: [...seen.bad], missing: all.filter(x => !rehearsed.has(x)), screens: shown() };
      });
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    ok(!cut.left, "a finger does not take the copy away"); ok(!cut.kept.length, `cut short, but counted as shown: ${cut.kept}`);
    ok(!r.missing.length && r.screens >= 4, `never shown: ${r.missing} (${r.screens} screens)`);
    ok(r.glass && r.doors, `the copy showed no ${r.glass ? "unlock doors" : "glass"}`);
    ok(!r.bad.length, r.bad.join(" | "));
  },
}, {
  name: "dec30-the-first-pop-up-of-each-kind-builds-no-glass-while-it-opens",
  report: "Dec 30 (Max): \"customize captions stutters or loses performance at first open but not subsequent opens. Might be global\" (only a dummy pop-up was rehearsed: the real one made its glass, its fonts and its pill picture in the middle of its motion)",
  async run() {
    const { p, ctx, errors } = await phone(() => morpheEnter(), { rehearse: true }); let r;
    try {
      await p.waitForFunction(() => !trial && (typeof popIds === "function" ? popIds().every(x => rehearsed.has(x)) : rehearsed.has("pop") && rehearsed.has("back")), null, { timeout: 45000 });
      r = await p.evaluate(async () => {
        rehearseNext = () => false; rehearseStop(); const out = {}, real = HTMLCanvasElement.prototype.toDataURL, wait = ms => new Promise(r => setTimeout(r, ms)); let n = 0;
        HTMLCanvasElement.prototype.toDataURL = function (...a) { n++; return real.apply(this, a); };
        for (const [what, go] of [["captions", () => captionDialog()], ["theme", () => themeDialog()], ["color", () => colorPop(Object.keys(PREF).find(isColor))], ["order", () => orderDialog([...ORDER_KEYS].find(k => PREF[k]))]]) {
          n = 0; go(); await wait(600); if (!$("dlg").classList.contains("open")) out[what] = "did not open"; else if (n) out[what] = n; closeDialog(); await wait(500);
        }
        return out;
      });
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    ok(!Object.keys(r).length, "glass pictures built while it opened: " + JSON.stringify(r));
  },
}, {
  name: "dec30-a-pop-up-wears-one-glass-from-its-opening-to-its-end",
  report: "Dec 30 (Max): Customize captions stuttered at its first opening: its parts unfold while it opens, and it was given a new glass for each height on the way, and another as it closed",
  async run() {
    const { p, ctx, errors } = await phone(() => morpheEnter()); let r;
    try {
      await p.waitForTimeout(600);
      r = await p.evaluate(async () => {
        const seen = new Set(), wait = ms => new Promise(r => setTimeout(r, ms)), set = lensMaps.set, w = () => $("dlgBox").offsetWidth;
        lensMaps.set = function (k, v) { const [a, b] = k.split(","); if (+a === w()) seen.add(b); return set.call(this, k, v); };
        captionDialog(); await wait(900); const h = $("dlgBox").offsetHeight, open = [...seen], worn = $("dlgBox").style.backdropFilter; closeDialog(); await wait(700);
        return { h, open, all: [...seen], worn, left: $("dlgBox").style.backdropFilter };
      });
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    ok(r.all.length === 1 && +r.open[0] === r.h && /url/.test(r.worn), "heights its glass was made for: " + JSON.stringify(r)); ok(!r.left, "the closed pop-up keeps its glass");
  },
}, {
  name: "dec30-a-rehearsed-pop-up-leaves-the-page-as-it-was",
  report: "Dec 30: the real pop-ups are opened on a copy out of sight (rehearse.js, rehearsePop); nothing of them may be seen, touched, saved or left behind",
  async run() {
    const { p, ctx, errors } = await phone(() => morpheEnter()); let bad;
    try {
      await p.waitForTimeout(600);
      bad = await p.evaluate(async () => {
        const bad = [], wait = ms => new Promise(r => setTimeout(r, ms)), dlg = $("dlg"), box = $("dlgBox");
        const see = () => ({ dialog: dlg.outerHTML, pinned: String(box._capTop), settings: JSON.stringify(state), changed: [...changedPrefs].join(), focus: document.activeElement === document.body, typed: String(typedDown), asked: String(dlgOnClose), copies: document.querySelectorAll(".trial7").length });
        for (const id of popIds()) {
          const was = see(), done = rehearsePop(id); await wait(150); const t = trial;
          if (!t || !t.box.querySelector("#dlgBox")?.textContent.trim()) bad.push(id + " shows nothing");
          else { if (+getComputedStyle(t.box).opacity > .01 || !t.box.inert) bad.push(id + " can be seen or touched"); if ($("dlg") !== dlg || $("dlgBox") !== box) bad.push(id + " stands before the real pop-up"); if (t.box.querySelector("[data-row], [data-sw], [data-k]")) bad.push(id + " has settings a look-up finds"); }
          await done; await wait(500); const now = see(); for (const k in was) if (was[k] !== now[k]) bad.push(`${id} changed: ${k} ${String(was[k]).slice(0, 80)} -> ${String(now[k]).slice(0, 80)}`);
        }
        // a finger takes it away at once, and it is shown again at the next rest; an open pop-up is left alone
        const id = popIds()[0]; rehearsed.delete(id); rehearsePop(id); await wait(100); $("app").dispatchEvent(new PointerEvent("pointerdown", { bubbles: true, isPrimary: true, pointerId: 5 }));
        if (document.querySelector(".trial7") || rehearsed.has(id)) bad.push("a finger does not take it away"); await wait(400); if (document.querySelector(".trial7")) bad.push("it came back under the finger");
        themeDialog(); await wait(400); const open = dlg.outerHTML; rehearsePop(id); await wait(100); if (document.querySelector(".trial7") || dlg.outerHTML !== open) bad.push("rehearsed over an open pop-up");
        return bad;
      });
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    ok(!bad.length, bad.join(" | "));
  },
}, {
  name: "dec25-speed-work-leaves-the-motions-as-they-were",
  report: "Dec 25 (Max): \"I don't want the look changed, only optimized.\" (found by filming 0.1.41 beside 0.1.45: speed work had taken the spring from an opening card, hurried Back faster under a tap, taken the shade off a tapped button and made a selected card's tint blink)",
  async run() {
    const bad = [], { p, ctx, errors } = await phone();
    try {
      await p.waitForTimeout(400);
      const r = await p.evaluate(async () => {
        const frame = () => new Promise(requestAnimationFrame), wait = ms => new Promise(r => setTimeout(r, ms)), ed = document.querySelector(".editor"), out = {};
        document.querySelector(`#pickGrid [data-group="${groupOf("fullscreen").id}"]`).click(); await frame();
        const grow = ed.getAnimations().find(a => !a.transitionProperty && !a.animationName);
        out.spring = grow && Math.max(...grow.effect.getTiming().easing.match(/[\d.]+(?=[,)\s])/g).map(Number).filter(n => n < 2));
        await wait(900);
        // the selected card keeps its tint while a tap on its own toggle draws it anew
        const sw = [...document.querySelectorAll("#list .lt7[data-sw]")].find(e => e.offsetWidth && !e.closest(".dis, .off")), key = sw.dataset.sw, card = () => document.querySelector(`#list [data-sw="${key}"]`).closest(".row");
        select(key); await wait(500);
        out.selected = card().classList.contains("sel"); out.tint = 1; card().querySelector(`[data-sw="${key}"]`).click();
        for (const t0 = performance.now(); performance.now() - t0 < 500; await frame()) out.tint = Math.min(out.tint, +getComputedStyle(card()).getPropertyValue("--sel"));
        // a tap during the slide of a Back: the rest of the way at the pace it had
        morpheBackStart(2, 0); morpheBack(); for (let i = 0; i < 40 && !new DOMMatrix(getComputedStyle(ed).transform).m41; i++) await frame();
        ed.dispatchEvent(new PointerEvent("pointerdown", { bubbles: true, isPrimary: true, pointerId: 5 }));
        const was = ed.style.transition; for (let i = 0; i < 6 && ed.style.transition === was; i++) await frame();
        out.left = 1 - Math.abs(new DOMMatrix(getComputedStyle(ed).transform).m41) / innerWidth; out.hurry = parseFloat(ed.style.transition.match(/transform ([\d.]+m?s)/)[1]) * (/transform [\d.]+ms/.test(ed.style.transition) ? 1 : 1000);
        ed.dispatchEvent(new PointerEvent("pointerup", { bubbles: true, isPrimary: true, pointerId: 5 }));
        // (a touch screen has no "hover: hover", and a tapped part is hovered there until the next tap)
        const media = rules => [...rules].flatMap(x => /hover/.test(x.conditionText || "") ? [x.cssText.slice(0, 80)] : x.cssRules && !x.selectorText ? media(x.cssRules) : []);
        out.media = [...document.styleSheets].flatMap(s => media(s.cssRules));
        return out;
      });
      if (!(r.spring > 1.01 && r.spring < 1.05)) bad.push(`an opening card goes to ${r.spring} of its size (1.027 with the soft spring)`);
      if (!r.selected || r.tint < .99) bad.push(`the selected card's tint goes down to ${r.tint} at a tap on its toggle`);
      if (!(r.left > .5) || Math.abs(r.hurry / r.left - 90) > 12) bad.push(`a tap during Back: ${r.hurry} ms for the last ${Math.round(r.left * 100)}% of the way (90 ms for all of it)`);
      if (r.media.length) bad.push(`shades a tapped part does not get on a phone: ${r.media.join(", ")}`);
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    ok(!bad.length, bad.join(" | "));
  },
}];
