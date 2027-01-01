// Regression checks, part 57 (the first opening shows the menu's kept picture, Dec 29). Run them with tools/regress/regress.js.
"use strict";
const h = require("../harness.js"), { open, fakeApp, ok, sleep, fs, path } = h;
const REPORT = "Dec 29 (Max): the editor's first opening in native code. Until its page was loaded an empty screen stood there.";
// The app's side as MenuPicture.java has it: state() says that the picture is up, menuLook() takes a new one or drops it.
const check = (name, picture, atReady, run) => ({ name: "dec29-" + name, report: REPORT, async run() {
  const fa = fakeApp({ values: { morphe_hide_general_ads: true }, meta: { morphe_hide_general_ads: { type: "boolean" } } });
  const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 800 }, touch: true, init: `(() => {
    window.__e = { looks: [], settles: 0, closes: 0, grew: 0 };
    document.addEventListener("transitionrun", e => { if (e.target.id === "picker" && e.propertyName === "transform") __e.grew++; }, true);
    (${fa.init})(${JSON.stringify(fa.initArg)});
    const d = Object.getOwnPropertyDescriptor(window, "MorpheApp");
    Object.defineProperty(window, "MorpheApp", { configurable: true, get: d.get, set: o => {
      d.set(o); const state = o.state.bind(o);
      Object.assign(o, { state: () => JSON.stringify({ ...JSON.parse(state()), picture: ${picture} }), menuLook: l => __e.looks.push(l), entered: () => __e.settles++, close: () => __e.closes++,
        ready: () => { try { (${atReady})(__e, $("app")); } catch (x) { __e.error = String(x); } } });
    } });
  })()` });
  try { await run(p); const e = await p.evaluate(() => __e.error); ok(!errors.length && !e, [e, ...errors].join("; ")); } finally { await ctx.close(); }
} });
const looks = p => p.evaluate(() => __e.looks);
// (a real tap: the page looks at the menu again after a touch)
const other = async p => { const [x, y, ui] = await p.evaluate(() => { const b = document.querySelector('#picker [data-ui][aria-checked="false"]'); b.scrollIntoView({ block: "nearest" }); const r = b.getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2, b.dataset.ui]; }); await p.touchscreen.tap(x, y); return ui; };
const until = async (p, n) => { for (let i = 0; i < 60 && (await looks(p)).length < n; i++) await sleep(150); return looks(p); };

const JAVA = path.join(h.VE, "..", "extensions/visualeditor/src/main/java/app/morphe/extension/youtube/visualeditor");
const javaCheck = (name, report, run) => ({ name: "dec30-" + name, report, async run() { run(f => fs.readFileSync(path.join(JAVA, f + ".java"), "utf8")); } });

module.exports = [
  check("the-page-stands-where-its-picture-stood", true, (e, phone) => {
    const s = getComputedStyle(phone); e.opacity = s.opacity; e.transform = s.transform;
    e.running = document.getAnimations().filter(a => a.playState === "running" && a instanceof CSSTransition).map(a => (a.effect.target.id || a.effect.target.className) + " " + a.transitionProperty);
    e.menu = getComputedStyle($("picker")).transform;
    const draw = ext.drawBehind; ext.drawBehind = () => { e.early = !e.settles; ext.drawBehind = null; draw && draw(); e.drawn = true; };
    // (the app shows the page some frames later: the screen behind the menu waits until then)
    setTimeout(() => { morpheEnter(); e.moving = phone.getAnimations().length; }, 500);
  }, async p => {
    await sleep(1500); const e = await p.evaluate(() => __e);
    ok(e.opacity === "1" && e.transform === "none", "before it is shown: " + JSON.stringify([e.opacity, e.transform]));
    // (Dec 30, Max: "it hitches up the entire screen then down": the menu was drawn at 95% of its size first, and Android showed
    // that drawing until the sharp one was there. So its growth must not even start)
    ok(!e.grew, "the menu grew from 95%");
    ok(!e.running.length && ["none", "matrix(1, 0, 0, 1, 0, 0)"].includes(e.menu), "still moving as the app shows it: " + JSON.stringify([e.menu, e.running]));
    ok(e.moving === 0 && e.settles === 1, "it moved in: " + JSON.stringify(e)); ok(e.drawn && !e.early, "the screen behind was drawn first: " + JSON.stringify(e));
  }),
  check("without-a-picture-the-page-grows-in", false, (e, phone) => { const cover = phone.previousElementSibling, look = getComputedStyle(cover); e.opacity = getComputedStyle(phone).opacity; e.cover = [look.position, look.opacity, look.backgroundColor === getComputedStyle(document.body).backgroundColor || look.backgroundColor]; morpheEnter(); e.left = () => cover.isConnected; e.moving = phone.getAnimations().length; }, async p => {
    await sleep(900); const e = await p.evaluate(() => ({ ...__e, left: __e.left(), now: getComputedStyle($("app")).opacity }));
    // (at opacity 0 the browser draws nothing ahead, and every card was drawn for the first time during the growth)
    ok(+e.opacity > 0 && +e.opacity < .02 && e.moving > 0 && e.now === "1" && e.settles === 1, JSON.stringify(e));
    ok(e.cover[0] === "fixed" && e.cover[1] === "1" && !e.left, "the wallpaper does not come in with the page: " + JSON.stringify([e.cover, e.left]));
  }),
  // (a slow phone shows the window more than 600 ms after the page is ready)
  check("a-slow-app-still-sees-the-page-grow-in", false, () => {}, async p => {
    await sleep(2500); const a = await p.evaluate(() => [getComputedStyle($("app")).opacity, __e.settles, __e.looks.length]);
    ok(+a[0] < .02 && !a[1] && !a[2], "it came in before the app showed it: " + JSON.stringify(a));
    await p.evaluate(() => morpheEnter()); ok((await until(p, 1)).length === 1, "the resting menu does not tell its look");
  }),
  check("the-menus-picture-follows-its-looks", false, () => morpheEnter(), async p => {
    const a = await until(p, 1); ok(a.length === 1 && a[0], "a resting menu tells its look once: " + a.length);
    const name = await other(p);
    const b = await until(p, 2); ok(b.length === 2 && b[1] && b[1] !== b[0], `after the design ${name}: ${b.length} looks`);
    // left before it rested again: the kept picture is of another menu
    await other(p); await sleep(60);
    await p.evaluate(() => $("btnBack").click()); await sleep(900);
    const c = await p.evaluate(() => __e); ok(c.closes === 1 && c.looks.at(-1) === "", "left with another look: " + JSON.stringify([c.closes, c.looks.length, c.looks.at(-1).slice(0, 80)]));
  }),
  // (Dec 31, Max, in light mode: "in some instances it feels like the image is not saved". A screen opened and left put the
  // page's classes back in another order, "ytlite" among them; that read as another menu, and leaving it deleted the picture)
  check("a-screen-opened-and-left-keeps-the-picture", "true, ytDark: false", () => setTimeout(() => morpheEnter(), 300), async p => {
    const [first] = await until(p, 1), order = () => p.evaluate(() => document.documentElement.className), was = await order();
    ok(/ytlite/.test(was), "not a light page: " + was);
    const [x, y] = await p.evaluate(() => { const r = document.querySelector("#picker .pick, #picker [data-group], #picker button").getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; });
    await p.touchscreen.tap(x, y); await sleep(1500); ok(!/menupage/.test(await order()), "no screen opened");
    await p.evaluate(() => morpheBack()); await sleep(1500);
    ok(await order() !== was, "the classes are in the same order: this check sees nothing");
    await p.evaluate(() => $("btnBack").click()); await sleep(900);
    const e = await p.evaluate(() => __e); ok(e.closes === 1 && e.looks.every(l => l === first), "the same menu reads as another: " + JSON.stringify(e.looks.map(l => l.slice(0, 90))));
  }),
  check("the-look-is-told-once-the-last-screen-is-put-away", false, () => { document.documentElement.classList.add("peekreset"); morpheEnter(); }, async p => {
    await sleep(1800); ok(!(await looks(p)).length, "told while the page still puts a screen away");
    await p.evaluate(() => document.documentElement.classList.remove("peekreset"));
    const [a] = await until(p, 1); ok(a && !/peekreset/.test(a), "the look: " + String(a).slice(0, 90));
  }),
  // (Dec 30, Max on 0.1.57: "it sometimes happens anyway": a phone kept busy, by an accessibility service say, gives the page no idle moment)
  check("a-busy-phone-still-tells-the-menus-look", false, () => {
    window.requestIdleCallback = (f, o) => o?.timeout ? setTimeout(() => f({ didTimeout: true, timeRemaining: () => 0 }), o.timeout) : 0; morpheEnter();
  }, async p => { ok((await until(p, 1)).length === 1, "without an idle moment the look is never told, so no picture is kept"); }),
  // What only the app's own code decides, read from its source: filmed on the emulator on Dec 30 (STATUS.md)
  javaCheck("the-bars-room-stands-still-while-it-opens", "Dec 30 (Max, 0.1.57): \"The jump up and down when opening the redesign settings still happens\"", java => {
    const d = java("WebEditorDialog");
    ok(/Rect bars = barsHeld != null \? barsHeld : bars\(insets\)/.test(d) && /barsHeld = keptBars\(activity\)/.test(d), "a bar that takes room for a moment moves the whole menu");
    ok(/barsHeld == null && [^]{0,200}getCurrentWindowMetrics\(\)[^]{0,320}barsHeld = bars\(now\)/.test(d), "nothing holds the room at the first visit");
    ok(/postDelayed\(this::letBarsGo, BARS_HOLD_MS\)/.test(d) && /void letBarsGo\(\) \{[^}]*barsHeld = null;\s*root\.requestApplyInsets\(\)/.test(d), "the room never follows Android again");
    ok(/keyboardMoving = true;\s*barsHeld = null/.test(d), "a keyboard during the opening gets no room");
    ok(/keptBars\(/.test(java("EarlyPage")), "the page loaded ahead is laid out at another height");
  }),
  javaCheck("a-hidden-status-bar-stays-hidden", "Dec 30 (Max, 0.1.58): \"the stutter is not fixed\" (his Hide status bar is on)", java => {
    const d = java("WebEditorDialog");
    ok(/getMethod\("hideStatusBar", android\.app\.Dialog\.class\)\.invoke\(null, this\)/.test(d) && /\n        hideStatusBar\(\);/.test(d), "the status bar comes back as the editor opens");
    ok(/if \(w == null \|\| !statusBarHidden\(\)\) return;[^]{0,400}addFlags\(WindowManager\.LayoutParams\.FLAG_FULLSCREEN\)/.test(d), "the status bar flashes until the editor's first layout");
    ok(/if \(statusBarHidden\(\)\) now = [^;]*statusBars\(\), android\.graphics\.Insets\.NONE/.test(d), "the first visit keeps room for a bar that is not there");
    ok(/statusBarHidden\(\) \? "_nobar"/.test(java("MenuPicture")), "the room and the picture of a menu with the bar are used without it");
  }),
  javaCheck("the-menus-picture-has-the-menus-own-height", "Dec 30 (Max, 0.1.58): the picture stood 17 px higher than the menu that took its place, at every opening on his phone", java => {
    const d = java("WebEditorDialog");
    ok(/lookTold \+ "\|" \+ room/.test(d) && /String room = [^;]*getPaddingTop\(\)/.test(d), "a picture made with another room around the page is kept for good");
    ok((d.match(/MenuPicture\.take\(/g) || []).length === 1, "a picture is taken without its room");
    ok(/held\.equals\(bars\(now\)\)\) return;\s*MenuPicture\.drop\(activity\);/.test(d), "a first guess of the room that was wrong leaves its picture behind");
    ok(/static void drop\([^}]*deleteAll\(folder\(activity\), screen\(activity\), null\)/.test(java("MenuPicture")), "a first visit in dark throws the light picture away");
  }),
  javaCheck("the-menus-picture-is-there-each-time", "Dec 30 (Max, 0.1.57): \"The loading delay on first open until UI shows up is mostly fixed but...it sometimes happens anyway\"", java => {
    const m = java("MenuPicture");
    ok(/else if \(!read\.isDone\(\)\)[^]*?read\.get\(\)[^]*?setBackground\(new BitmapDrawable/.test(m), "a picture read late is thrown away");
    ok(/getNoBackupFilesDir/.test(m), "Android empties the cache when room is short");
    ok(/deleteAll\(folder, only, file\)/.test(m) && /design\(look\)\.equals\(design\(was\)\) \? screen : null/.test(m), "dark throws the light picture away, and light the dark one");
    ok(m.indexOf("half.renameTo(file)") < m.indexOf("deleteAll(folder, only, file)"), "for a moment there is no picture at all");
    ok(/if \(mine\.equals\(asked\)\) return;/.test(m), "a short visit throws away the picture the one before it is still writing");
  }),
];
