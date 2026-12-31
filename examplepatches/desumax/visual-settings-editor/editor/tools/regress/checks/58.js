// Regression checks, part 58 (the page loaded ahead, Dec 29). Run them with tools/regress/regress.js.
"use strict";
const h = require("../harness.js"), { fakeApp, ok, sleep, fs, path } = h;
const REPORT = "Dec 29 (Max): the editor opens sooner. Its page is loaded while YouTube's settings are open, and runs only once Morphe's row is tapped (EarlyPage.java).";
const JAVA = path.join(h.VE, "..", "extensions/visualeditor/src/main/java/app/morphe/extension/youtube/visualeditor");
const java = f => fs.readFileSync(path.join(JAVA, f + ".java"), "utf8");

module.exports = [{
  name: "dec29-a-page-loaded-ahead-runs-nothing-until-it-is-taken",
  report: REPORT,
  async run() {
    const src = java("EarlyPage"), text = n => JSON.parse(new RegExp(`${n} = ("(?:[^"\\\\]|\\\\.)*")`).exec(src)[1]), start = /START = """([^]*?)"""/.exec(src)[1];
    const fa = fakeApp({ values: { morphe_hide_general_ads: false }, meta: { morphe_hide_general_ads: { type: "boolean" } } });
    const ctx = await h.browser.newContext({ viewport: { width: 360, height: 800 }, hasTouch: true, isMobile: true });
    try {
      const p = await ctx.newPage(), errors = [], files = []; let held = 0;
      p.on("pageerror", e => errors.push(e.message)); p.on("requestfinished", r => files.push(r.url()));
      await h.routeFonts(p);
      await p.route("**/app/index.html", async r => {
        const res = await r.fetch(), html = await res.text(), out = html.replace(new RegExp(text("ENTRY")), text("HELD"));
        held = (html.match(new RegExp(text("ENTRY"), "g")) || []).length; await r.fulfill({ response: res, body: out });
      });
      await p.addInitScript(`(() => {
        window.__e = { state: 0, ready: 0, loads: 0 };
        localStorage.setItem("morphe-visual-editor-v1-tutorial", "1");
        (${fa.init})(${JSON.stringify(fa.initArg)});
        const d = Object.getOwnPropertyDescriptor(window, "MorpheApp"), add = window.addEventListener;
        window.addEventListener = function (type, f, o) { return add.call(this, type, type === "load" ? function (e) { __e.loads++; return f.call(this, e); } : f, o); };
        Object.defineProperty(window, "MorpheApp", { configurable: true, get: d.get, set: o => {
          d.set(o); const state = o.state;
          o.state = () => { __e.state++; const s = JSON.parse(state()); s.values.morphe_hide_general_ads = !!window.__now; return JSON.stringify(s); };
          o.ready = () => { __e.ready++; morpheEnter(); };
        } });
      })()`);
      await p.goto(h.BASE + "app/index.html"); await sleep(2500);
      ok(held === 1, "the page's entry is not the one tag EarlyPage.java looks for: " + held);
      const before = await p.evaluate(() => ({ ...__e, runs: typeof goToSetting, cards: document.querySelectorAll("#picker [data-ui]").length }));
      ok(!before.state && !before.ready && before.runs === "undefined" && !before.cards, "it ran while it waited: " + JSON.stringify(before));
      const had = new Set(files);
      ok([...had].filter(u => /\.js$/.test(u)).length > 0 && [...had].some(u => /app-post\.js$/.test(u)), "its scripts were not fetched while it waited: " + had.size);
      // what changed while it waited is what it shows
      await p.evaluate(s => { window.__now = true; __e.loads = 0; (0, eval)(s); }, start); await sleep(2500);
      // (glassclass.js is not in the page's list of files: tools/esm reads that list as the load order)
      const late = files.filter(u => /\.js$/.test(u) && !had.has(u) && !/glassclass/.test(u)); ok(!late.length, "fetched only once it was taken: " + late.join());
      const e = await p.evaluate(() => ({ ...__e, value: state.morphe_hide_general_ads, cards: document.querySelectorAll("#picker [data-ui]").length }));
      ok(e.state && e.ready === 1 && e.value === true && e.cards, "it did not start, or with old values: " + JSON.stringify(e));
      ok(e.loads, "nobody told its scripts that the page has loaded (list-menu.js fits the menu then)");
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
  },
}, {
  name: "dec29-a-page-loaded-ahead-has-the-whole-app",
  report: REPORT + " (its MorpheApp is there before the editor is, and hands every call on: a method added to one only would be missing in the page)",
  async run() {
    const methods = (src, from) => [...src.slice(src.search(from)).matchAll(/@JavascriptInterface\s+public (.+?)(?: throws [\w.]+)? \{/g)].map(m => m[1].replace(/\s+/g, " ")).sort();
    const app = methods(java("WebEditorDialog"), /final class Bridge \{/), early = methods(java("EarlyPage"), /final class Bridge \{/);
    ok(app.length > 20 && app.join("\n") === early.join("\n"), "only in one of them: " + [...app.filter(m => !early.includes(m)), ...early.filter(m => !app.includes(m))].join("; "));
  },
}, {
  name: "dec30-a-page-loaded-ahead-is-made-only-to-be-used",
  report: REPORT + " (with a language chosen in Morphe the page was loaded and thrown away at every tap on the row, and one more was loaded under Take me; seen on the emulator, which is what shows it: this reads the conditions)",
  async run() {
    const src = java("EarlyPage"), body = from => src.slice(src.indexOf(from)).split(/\n    \}\r?\n/)[0];
    const take = body("static EarlyPage take(Activity activity) {"), make = body("private static void makeOnceResting(Activity over) {");
    ok(take.split("return null").length === 2 && !/drop\(\)/.test(take), "take turns down a page that waits: " + take);
    ok(/if \(waiting != null \|\| WebEditorDialog\.open > 0 /.test(make), "a page is made while an editor is open: " + make);
    ok(/getDisplayId\(\) != Display\.DEFAULT_DISPLAY\) return;/.test(make), "a page is made for the phone's own display while YouTube is on another: it would be drawn at the wrong size: " + make);
  },
}];
