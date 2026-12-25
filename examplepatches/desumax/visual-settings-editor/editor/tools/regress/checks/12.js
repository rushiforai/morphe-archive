// Regression checks, part 12 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
"use strict";
const { open, ok } = require("../harness.js");
const WEB = { viewport: { width: 1600, height: 980 } }, APP = { viewport: { width: 395, height: 860 }, touch: true };
const on = (name, report, page, opts, run) => ({ name: "dec12-engine-" + name, report: "Dec 12 (animation engine plan): " + report, async run() {
  const { p, ctx, errors } = await open(page, opts);
  try { await run(p); ok(!errors.length, errors.join("; ")); } finally { await ctx.close(); }
} });

module.exports = [
  { name: "dec24-change-foreground-color-ends-on-the-home-page", report: "Dec 12 (engine plan), decided Dec 24 (Max): Change foreground color opened the You page with a tap hidden in the phone's faded bottom; end on the Home page.", async run() {
    const { p, ctx, errors } = await open("index.html", WEB);
    try {
      const r = await p.evaluate(async () => {
        const k = "morphe_theme_color_change_foreground"; setPicker(false); goToSetting(k); await __rt.wait(900); select(k, "list"); await __rt.wait(3500);
        const devs = [...document.querySelectorAll("#canvas .dl7 .dev")];
        return { you: document.querySelectorAll("#canvas .yu7").length, fingers: document.querySelectorAll("#canvas .dev .finger.show").length, ink: devs.map(d => getComputedStyle(d.querySelector(".pg7")).color) };
      });
      ok(!r.you && !r.fingers, `the story leaves the Home page or shows a hand: ${JSON.stringify(r)}`);
      ok(r.ink.length === 2 && r.ink[0] !== r.ink[1], `Off and On write the Home page in the same colour: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
  } },
  on("a-late-font-measures-the-phones-again", "fonts that arrived late left the pair at the size measured with the old font.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => {
      const k = "morphe_hide_handle", gen = () => document.querySelector("#canvas .scbox .duo7.gen");
      const font = px => { let s = document.getElementById("rtfont"); if (!s) { s = document.createElement("style"); s.id = "rtfont"; document.head.append(s); } s.textContent = `.dl7 > span { letter-spacing: ${px}px !important; }`; document.fonts.dispatchEvent(new Event("loadingdone")); };
      const width = () => measurePair(gen()).rowWH[0], out = [];
      setPicker(false); await __rt.wait(300); select(k, "list"); liveScenario(k, true); await __rt.wait(1200);
      out.push(width()); font(8); out.push(width()); // while the preview shows
      stopScenario(); await __rt.wait(600); font(16); // and while none does
      liveScenario(k, true); await __rt.wait(1200); out.push(width()); return out; });
    ok(r[1] > r[0] + 5 && r[2] > r[1] + 5, `each wider font measures wider: ${r}`);
  }),
  on("pills-are-matched-once-per-change", "a pill changing ten times in a row was measured thirty times.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => {
      const k = "morphe_hide_handle"; setPicker(false); await __rt.wait(300); select(k, "list"); liveScenario(k, true); await __rt.wait(1500);
      let n = 0; const real = pillsMatch; pillsMatch = g => { n++; return real(g); };
      const g = document.querySelector("#canvas .duo7.gen"), m = document.createElement("div"); m.className = "t7u"; m.textContent = "Nothing happens"; g.querySelector(".side").append(m); await __rt.wait(900);
      n = 0; for (let i = 0; i < 10; i++) { m.firstChild.nodeValue = "Nothing happens " + i; await Promise.resolve(); }
      const now = n; await __rt.wait(900); return [now, n, m.isConnected]; });
    ok(r[2], "the pill was still there");
    ok(r[0] >= 10, `each change is matched at once: ${r}`); ok(r[1] <= r[0] + 2, `and at most a frame and a resting match follow: ${r}`);
  }),
  on("a-message-makes-no-room-for-a-closing-list", "with the engine's pills on, Community captions' message went up over the subtitles it had just switched on.", "app/index.html", { ...APP, viewport: { width: 360, height: 740 } }, async p => {
    const r = await p.evaluate(async () => {
      ENGINE.pills = true; const k = "morphe_community_captions"; setPicker(false); await __rt.wait(300); select(k, "list"); liveScenario(k, false);
      for (let i = 0; i < 120; i++) { await __rt.wait(100); const m = [...document.querySelectorAll("#canvas .dev .toastin")].find(e => /Community subtitles/.test(e.textContent)); if (!m) continue; await __rt.wait(350);
        const a = m.getBoundingClientRect(), l = m.closest(".dev").querySelector(".ncl7").getBoundingClientRect(); return [Math.round(a.top), Math.round(l.bottom)]; } });
    ok(r && r[0] > r[1], `the message sits under the subtitles: ${r}`);
  }),
  on("a-held-finger-stays-on-the-phone", "Slowest speed and Fastest speed dragged the held finger off the phone's edge.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { setPicker(false); await __rt.wait(300); const out = [];
      for (const [k, v] of [["morphe_hold_gesture_speed_min", 1], ["morphe_hold_gesture_speed_max", 8]]) { select(k, "list"); liveScenario(k, v); let off = -99, held = 0;
        for (let i = 0; i < 40; i++) { await __rt.wait(60); const f = document.querySelector("#canvas .dev .finger.hold"); if (!f) continue; held++; const a = f.getBoundingClientRect(), d = f.closest(".dev").getBoundingClientRect(); off = Math.max(off, d.left - a.left, a.left - d.right); }
        out.push([held, Math.round(off)]); } return out; });
    for (const [held, off] of r) ok(held > 5 && off <= 0, `the fingertip stays on the phone (held frames, distance past the edge): ${JSON.stringify(r)}`);
  }),
  on("the-copy-menu-fades-away", "Select text's Copy menu vanished in one step when Copy was tapped.", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { setPicker(false); await __rt.wait(300); const k = "morphe_copy_select_text"; select(k, "list"); liveScenario(k, false); let low = 1, seen = 0, copied = false;
      for (let i = 0; i < 400 && !copied; i++) { await __rt.wait(16); const m = document.querySelector("#canvas .dev .bar7"); if (m) { seen++; } copied = [...document.querySelectorAll("#canvas .t7, #canvas .toastin")].some(e => /copied/.test(e.textContent)); }
      const m = document.querySelector("#canvas .dev .bar7"); if (m) { low = +getComputedStyle(m).opacity; await __rt.wait(700); return [seen, true, low, +getComputedStyle(m).opacity]; } return [seen, false]; });
    ok(r[0] > 3 && r[1] && r[3] < .05, `it is still there as the text is copied, then fades out: ${r}`);
  }),
  on("approved-pills-sit-under-the-phone", "Select text's and Copy message button's messages lay over the dialog and over a message (approved Dec 12).", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { setPicker(false); await __rt.wait(300); const out = {};
      for (const [k, t] of [["morphe_copy_select_text", "copied"], ["morphe_live_chat_translate_copy_button", "Copied"], ["morphe_community_captions", "subtitles set"]]) { select(k, "list"); liveScenario(k, false); let m = null;
        for (let i = 0; i < 500 && !m; i++) { await __rt.wait(16); m = [...document.querySelectorAll("#canvas .side > .t7u, #canvas .dev .toastin")].find(e => e.textContent.includes(t) && getComputedStyle(e).visibility !== "hidden"); }
        await __rt.wait(400); const dev = m && m.closest(".side").querySelector(".dev"), d = dev && dev.getBoundingClientRect(), cut = dev && dev.matches(".ctop7") ? (+dev.dataset.cut || 0) * d.height / dev.offsetHeight : 0;
        out[k.slice(7)] = m ? [m.matches(".side > .t7u"), m.getBoundingClientRect().top >= d.bottom - cut - 2] : null; }
      return [ENGINE.framing, ENGINE.pills, out]; });
    ok(!r[0] && !r[1] && String(r[2].copy_select_text) === "true,true" && String(r[2].live_chat_translate_copy_button) === "true,true" && String(r[2].community_captions) === "false,false", `under the phone for the two approved, the rest as it was: ${JSON.stringify(r)}`);
  }),
];
