// Regression checks, part 60 (the light and the small press under a tap, Dec 30). Run them with tools/regress/regress.js.
"use strict";
const { open, ok, sleep } = require("../harness.js");
const REPORT = "Dec 30 (Max): \"A tap should create a soft lighting sheen effect on most tapeable elements, it should start from the finger tap and extend to the whole UI element\", \"slightly warp the element\", \"not be disruptive\", \"work seamlessly with other animations\"; then: \"I like the bloom. for the main menu cards make it 20% more intense\"";
// The App view with a touch screen. at(where, sel, inside): opens the menu or a screen, brings the first such part into view and gives its middle left;
// see(): the light on the page now; every(): what was seen on each frame since watch()
const check = (name, run, { design = "glass", motion = null } = {}) => ({ name: "dec30-taplight-" + name, report: REPORT, async run() {
  const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 800 }, touch: true, dpr: 2 });
  try {
    if (motion) await p.emulateMedia({ reducedMotion: motion });
    await p.evaluate(async d => { setGlassForce(2); setTheme(d); setDesign("clean"); setGrouped(true); applyTheme(); renderAll(); setPicker(true); await __rt.wait(900); }, design);
    const at = (where, sel) => p.evaluate(async ([where, sel]) => {
      if (where !== "menu") { setPicker(false); switchSection(where); await __rt.wait(900); }
      const e = window.part = [...document.querySelectorAll(sel)].find(e => e.getBoundingClientRect().width && !e.closest(".trial7")); let r = e.getBoundingClientRect();
      if (e.closest("#list")) { $("scroller").scrollTop += r.top - 480; await __rt.wait(500); r = e.getBoundingClientRect(); } return { x: r.left + r.width * .4, y: r.top + r.height * .5 };
    }, [where, sel]);
    const see = () => p.evaluate(() => { const e = document.querySelector(".bloom"), h = e?.parentElement, i = e?.firstChild; return { lit: !!e, part: !!h && h === part, around: !!h && h.contains(part), opacity: i ? +getComputedStyle(i).opacity : 0, ink: i ? +i.style.background.match(/[\d.]+(?=\))/)[0] : 0,
      scale: part.isConnected ? +getComputedStyle(part).scale || 1 : 0, left: document.querySelectorAll(".bloom, .bloomed, .bloomsink").length, size: [part.offsetWidth, part.offsetHeight, part.offsetTop, part.offsetLeft].join() }; });
    const c = await ctx.newCDPSession(p), touch = (type, x, y) => c.send("Input.dispatchTouchEvent", { type, touchPoints: /End|Cancel/.test(type) ? [] : [{ x, y }] });
    await run({ p, at, see, touch }); ok(!errors.length, errors.join("; "));
  } finally { await ctx.close(); }
} });
// where, the part, is the light on the card around it (in Glass, elsewhere), does the part itself get smaller (in Glass, elsewhere)
const PARTS = { "menu card": ["menu", "#pickGrid .pick", 0, 0, 1, 1], "group row": ["menu", "#pickGrid .themetog", 0, 0, 0, 1], "setting": ["player", "#list .group > .row", 0, 0, 1, 1], "pill": ["playback", "#list .row .opt", 1, 1, 0, 1],
  "drop-down": ["captions", "#list .selbtn", 1, 0, 0, 1], "action": ["look", "#list .actpill", 0, 0, 1, 1], "take me there": ["feed", "#list .goto", 0, 0, 1, 1], "tab": ["player", "#tabs .tab7", 0, 0, 0, 0] };

module.exports = [
  // each part Max named, held: the light is on it, it is a little smaller, nothing else moves; and all of it is gone afterwards
  ...["glass", "m3", "yt"].flatMap(d => Object.entries(PARTS).map(([n, [where, sel, upGlass, up, sinkGlass, sink]]) => check(`${n.replace(/ /g, "-")}-${d}`, async ({ at, see, touch }) => {
    const glass = d === "glass", { x, y } = await at(where, sel), rest = await see(); ok(!rest.lit && rest.left === 0, "lit before the tap");
    await touch("touchStart", x, y); await sleep(350); const s = await see(); await touch("touchCancel"); await sleep(700); const e = await see();
    if (n === "tab" && glass) return ok(!s.lit, "the tabs have a glass of their own in this design"); // (their own light: slider-like glass, stage-glass.js)
    ok(s.lit && s.opacity > .9 && ((glass ? upGlass : up) ? s.around && !s.part : s.part), "no light on it: " + JSON.stringify(s));
    ok((glass ? sinkGlass : sink) ? s.scale < .998 && s.scale > .94 : s.scale === 1, "its size: " + s.scale); ok(s.size === rest.size, "the light moved it: " + rest.size + " to " + s.size);
    ok(!e.lit && e.left === 0 && e.scale === 1, "left behind: " + JSON.stringify(e));
  }, { design: d }))),
  // 20% stronger on the menu cards than on a setting; the two other designs at 60%
  check("menu-cards-stronger-others-toned-down", async ({ p }) => {
    const ink = await p.evaluate(() => { const of = sel => { const e = document.querySelector(sel), s = BLOOM_KINDS.find(k => e.matches(k.sel)).light; return ["glass", "m3", "yt"].map(t => { setTheme(t); return +bloomLight(0, 0, 9, 9, s, false).firstChild.style.background.match(/[\d.]+(?=\))/)[0]; }); }; const card = of("#pickGrid .pick"); setPicker(false); switchSection("player"); return { card, row: of("#list .group > .row") }; });
    ok(Math.abs(ink.card[0] / ink.row[0] - 1.2) < .02, "menu cards: " + JSON.stringify(ink)); ok([1, 2].every(i => Math.abs(ink.card[i] / ink.card[0] - .6) < .02), "the other designs: " + JSON.stringify(ink));
  }),
  check("a-scroll-does-not-light", async ({ p, at, touch }) => {
    const { x, y } = await at("player", "#list .group > .row"); await p.evaluate(() => { window.most = 0; const f = () => { most = Math.max(most, document.querySelectorAll(".bloom").length); requestAnimationFrame(f); }; f(); });
    await touch("touchStart", x, y); for (let i = 1; i < 12; i++) { await touch("touchMove", x, y - i * 12); await sleep(8); } await sleep(150); await touch("touchEnd"); await sleep(200); ok(await p.evaluate(() => most) === 0, "a scroll lit the card under the finger");
  }),
  // a tap that draws its card anew: the light goes on in the new one and still ends
  check("goes-on-in-a-redrawn-card", async ({ p, at, touch }) => {
    const { x, y } = await at("playback", "#list .row .opt"); await touch("touchStart", x, y); await sleep(120); await touch("touchEnd");
    const s = await p.evaluate(async () => { const id = part.closest(".row").dataset.row, old = document.querySelector(`#list [data-row="${CSS.escape(id)}"]`), was = document.querySelector(".bloom"), n = old.cloneNode(true); n.querySelector(".bloom")?.remove(); n.classList.remove("bloomed"); old.replaceWith(n);
      await __rt.wait(40); const on = !!was && was.isConnected && document.querySelector(".bloom") === was && was.closest(".row").dataset.row === id && was.closest(".row") !== old; await __rt.wait(1100); return { on, left: document.querySelectorAll(".bloom, .bloomed, .bloomsink").length }; });
    ok(s.on, "the light went out with the old card"); ok(!s.left, "left behind: " + s.left);
  }),
  // a menu card's screen grows from the card's true place and takes the light on
  check("goes-on-in-the-screen-a-card-opens", async ({ p, at, touch }) => {
    const { x, y } = await at("menu", "#pickGrid .pick"); await p.evaluate(() => { window.inScreen = 0; const f = () => { if (document.querySelector("#scroller > .bloom")) inScreen++; requestAnimationFrame(f); }; f(); });
    await touch("touchStart", x, y); await sleep(90); await touch("touchEnd"); await sleep(1600);
    const s = await p.evaluate(() => ({ n: inScreen, open: !pickerOpen, left: document.querySelectorAll(".bloom, .bloomed, .bloomsink").length })); ok(s.open && s.n > 3 && !s.left, JSON.stringify(s));
  }),
  check("nothing-with-reduced-motion", async ({ at, see, touch }) => {
    const { x, y } = await at("menu", "#pickGrid .pick"); await touch("touchStart", x, y); await sleep(300); const s = await see(); await touch("touchCancel"); ok(!s.lit && s.scale === 1, JSON.stringify(s));
  }, { motion: "reduce" }),
];
