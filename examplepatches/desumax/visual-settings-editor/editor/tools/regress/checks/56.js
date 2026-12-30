// Regression checks, part 56 (the leftovers of the bug hunt of Dec 29). Run them with tools/regress/regress.js.
"use strict";
const { open, ok, sleep } = require("../harness.js");
const REPORT = "Dec 29 (Max, on the bug hunt's leftovers): \"Fix these too\"";
// run on the App view with a touch screen, in the design named
const check = (name, run, { theme = "yt", w = 360, h = 632 } = {}) => ({ name: "dec29-" + name, report: REPORT, async run() {
  const { p, ctx, errors } = await open("app/index.html", { viewport: { width: w, height: h }, touch: true });
  try { await p.evaluate(t => { setTheme(t); applyTheme(); setPicker(false); }, theme); await sleep(500); await run(p, ctx); ok(!errors.length, errors.join("; ")); } finally { await ctx.close(); }
} });

module.exports = [
  // Only the rows in view could be reached: a button could not be dragged to the player's bottom row in one go.
  check("an-order-list-scrolls-while-a-row-is-held-at-its-edge", async p => {
    await p.evaluate(async () => { orderDialog("morphe_player_buttons_layout"); await __rt.wait(900); });
    const see = () => p.evaluate(() => { const l = $("ordList"), r = l.getBoundingClientRect(), d = l.querySelector(".drag"), q = d?.getBoundingClientRect(); return { top: l.scrollTop, end: l.scrollHeight - l.clientHeight, box: [r.top, r.bottom], row: q && (q.top + q.bottom) / 2, at: [...l.children].indexOf(d) }; });
    const grip = n => p.evaluate(n => { const l = $("ordList").getBoundingClientRect(), r = [...document.querySelectorAll("#ordList .ordh")].map(e => e.getBoundingClientRect()).filter(r => r.top >= l.top - 1 && r.bottom <= l.bottom + 1).at(n); return [r.x + r.width / 2, r.y + r.height / 2]; }, n);
    const s0 = await see(); ok(s0.end > 300, "setup: the list does not scroll: " + JSON.stringify(s0));
    // a row only taken hold of at the edge scrolls nothing
    const [x1, y1] = await grip(-1); await p.mouse.move(x1, y1); await p.mouse.down(); await sleep(400); const held = await see(); await p.mouse.up(); await sleep(250);
    ok(held.top === 0, "a row held where it was scrolled the list to " + held.top);
    const [x, y] = await grip(0), down = s0.box[1] - 6; await p.mouse.move(x, y); await p.mouse.down(); await p.mouse.move(x, (y + down) / 2, { steps: 4 }); await p.mouse.move(x, down, { steps: 4 });
    await sleep(700); const mid = await see(); await sleep(4000); const low = await see();
    ok(mid.top > 60 && Math.abs(mid.row - down) < 16, "held at the lower edge: " + JSON.stringify(mid));
    ok(Math.abs(low.top - s0.end) <= 1 && low.at > 20, "at the list's end: " + JSON.stringify([s0, low]));
    const up = s0.box[0] + 6; await p.mouse.move(x, up, { steps: 6 }); await sleep(4500); const top = await see(); await p.mouse.up(); await sleep(400);
    ok(top.top === 0 && top.at === 0, "held at the upper edge: " + JSON.stringify(top));
    const rest = await see(); await sleep(300); ok((await see()).top === rest.top, "the list still scrolls after the row was let go");
  }),
  // The code's box kept the width of its 20 letters.
  ...["yt", "glass", "m3"].map(theme => check("the-colour-picker-fits-the-smallest-phone-" + theme, async p => {
    const r = await p.evaluate(async () => { const out = {}, past = () => { const b = $("dlgBox"), right = b.getBoundingClientRect().right - parseFloat(getComputedStyle(b).paddingRight); return [...b.querySelectorAll(".cpk, .cpk *")].filter(e => !e.matches(".cpknob") && e.getBoundingClientRect().right > right + .5).map(e => e.className); };
      for (const k of Object.keys(PREF).filter(isColor)) { colorPop(k); await __rt.wait(350); const bad = past(); if (bad.length) out[k] = bad; closeDialog(); await __rt.wait(250); }
      themeDialog(); await __rt.wait(700); const bad = past(); if (bad.length) out.theme = bad; return out; });
    ok(!Object.keys(r).length, "past the pop-up's edge: " + JSON.stringify(r));
  }, { theme, w: 320, h: 568 })),
  // Its small YouTube always had the bell and the search icon, and Home, Shorts, Create, Subscriptions and You.
  check("theme-colors-shows-the-buttons-as-they-are-set", async p => {
    const r = await p.evaluate(async () => {
      const name = e => Object.keys(P).find(n => P[n] === e.querySelector("path").getAttribute("d")), read = async () => { themeDialog(); await __rt.wait(600); const out = [".thtop", ".thnav"].map(s => [...document.querySelectorAll(`#thView ${s} .thi`)].map(name).join()); closeDialog(); await __rt.wait(400); return out; };
      const out = [await read()];
      setPref("morphe_hide_toolbar_search_button", true); setPref("morphe_show_toolbar_settings_button", true); setPref("morphe_swap_create_with_notifications_button", true); setPref("morphe_hide_shorts_button", true);
      setPref("morphe_navigation_buttons_order", "FElibrary,FEwhat_to_watch"); out.push(await read()); return out; });
    ok(JSON.stringify(r) === JSON.stringify([["bell,search", "home,shorts,plus,subs,you"], ["plus,gear", "you,home,bell,subs"]]), JSON.stringify(r));
  }),
  // The whole list was fitted in the fold's first frame, 100 to 180 ms of it on a slow phone. (A toggle's width is put wrong
  // as the fold runs: whoever fits the list puts it right.)
  ...[["morphe_live_chat_translate", "sub-settings"], ["morphe_replay_video_button", "a-card"]].map(([k, what]) => check("the-list-is-fitted-after-the-fold-of-" + what, async p => {
    const r = await p.evaluate(async k => {
      goToSetting(k); await __rt.wait(900); const sw = () => document.querySelector(`#list [data-sw="${k}"]`); if (!state[k]) { sw().click(); await __rt.wait(2500); }
      let open = document.querySelectorAll("#list .kids.open").length, shut = 0; // (sub-settings fold as their .kids loses .open)
      const next = () => new Promise(requestAnimationFrame), folds = () => { if (!shut && document.querySelectorAll("#list .kids.open").length < open) shut = performance.now(); return shut && performance.now() < shut + KID_TURN_MS - 40 || [...document.querySelectorAll("#list .going")].some(e => e._sizeA?.playState === "running"); };
      sw().click(); const t0 = performance.now(); while (!folds() && performance.now() - t0 < 3000) await next();
      if (!folds()) return { never: true };
      const t = [...document.querySelectorAll("#list .row:not(.dis) > .side > .lt7")].find(e => e.offsetWidth && e.style.getPropertyValue("--lt-half")), was = t.style.getPropertyValue("--lt-half"), now = () => t.style.getPropertyValue("--lt-half");
      t.style.setProperty("--lt-half", "77px"); await __rt.wait(0); const during = []; for (let i = 0; i < 4; i++) { await next(); await __rt.wait(0); if (folds()) during.push(now()); }
      await __rt.wait(1800); return { was, during, after: t.isConnected ? now() : was }; }, k);
    ok(!r.never && r.during.length, "setup: no fold seen: " + JSON.stringify(r));
    ok(r.during.every(v => v === "77px"), "the list was fitted while it folded: " + JSON.stringify(r));
    ok(r.after === r.was, "the list was not fitted after the fold: " + JSON.stringify(r));
  })),
  // Before any keyboard was seen a pop-up counted on 40 % of the page: a taller one turned its buttons from one under the other to side by side as it came.
  check("a-tall-first-keyboard-moves-no-buttons", async p => {
    const pick = extras => ({ title: "Known languages", message: "Pick languages you know", searchHint: "Search", noMatches: "None", choices: [..."ABCDEFGHIJKLMNOPQR"].map(t => ({ value: t, label: "Lang " + t })), picked: ["A"], extras: [..."XYZ"].slice(0, extras).map(t => ({ label: "Extra " + t, checked: true })) });
    const bad = [];
    for (const n of [0, 1, 2, "iex"]) {
      await p.evaluate(() => { kbKnown = 0; });
      await p.evaluate(([n, m]) => { if (n === "iex") importExportDialog(); else choicesDialog(m, () => {}); }, [n, pick(+n || 0)]); await sleep(300); await p.evaluate(() => document.activeElement.blur()); await sleep(900);
      const wide = () => p.evaluate(() => [...dlgBox.querySelectorAll(".acts button")].map(e => Math.round(e.getBoundingClientRect().width)).join()), was = await wide();
      await p.evaluate(() => dlgBox.querySelector("#chQ, #iexText").focus()); await sleep(60); await p.evaluate(() => morpheKeyboard(340)); await sleep(400); await p.setViewportSize({ width: 360, height: 292 }); await sleep(400); const now = await wide();
      if (was !== now) bad.push(`${n}: ${was} -> ${now}`);
      await p.evaluate(() => { document.activeElement.blur(); closeDialog(); }); await p.setViewportSize({ width: 360, height: 632 }); await sleep(700);
    }
    ok(!bad.length, "the buttons changed as the keyboard came: " + bad.join("; "));
  }),
];
