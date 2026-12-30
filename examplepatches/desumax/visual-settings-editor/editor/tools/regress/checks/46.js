// Regression checks, part 46 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
// Bug hunt, Dec 29: the app's Java side, Customize captions and the changes that wait for a restart.
"use strict";
const { open, ok, fs, path, fakeApp } = require("../harness.js");
const JAVA = path.join(__dirname, "../../../../extensions/visualeditor/src/main/java/app/morphe/extension/youtube/visualeditor");
const java = f => fs.readFileSync(path.join(JAVA, f), "utf8").replace(/\r/g, "");
// the body of a Java method, from its name to the brace that closes it
const method = (src, head) => { const i = src.indexOf(head); ok(i >= 0, "setup: no " + head); let n = 0, j = src.indexOf("{", i); do { n += src[j] === "{" ? 1 : src[j] === "}" ? -1 : 0; j++; } while (n); return src.slice(i, j); };
const PHONE = { viewport: { width: 360, height: 632 }, touch: true, dpr: 1 };
const check = (name, report, page, opts, run) => ({ name: "dec29-hunt-" + name, report: "Bug hunt, Dec 29: " + report, async run() {
  if (!page) return run();
  const { p, ctx, errors } = await open(page, { ...PHONE, ...opts });
  try { await run(p); ok(!errors.length, errors.join("; ")); } finally { await ctx.close(); }
} });
// The page in the app, on a phone with every setting of the catalogue: its values, and what else the app says (extra).
const inApp = (extra = {}, own = {}) => {
  const cat = JSON.parse(fs.readFileSync(path.join(__dirname, "../../../web/catalogue.json"), "utf8")), values = {}, meta = {};
  for (const x of cat.preferences) if (!x.removedIn) { if (!x.type) meta[x.key] = { type: "action", title: x.title || "" }; else if (x.default != null) { values[x.key] = x.default; meta[x.key] = { type: x.type, default: x.default, ...(x.entries ? { entries: x.entries } : {}) }; } }
  for (const s of Object.values(cat.captionEditor.settings)) values[s.key] = s.default;
  const f = fakeApp({ values: { ...values, ...own }, meta, version: "21.40.166" });
  return { latest: true, init: new Function("a", `(${f.init})(a); const g = Object.getOwnPropertyDescriptor(window, "MorpheApp"); let v;
    Object.defineProperty(window, "MorpheApp", { configurable: true, get: g.get, set: o => { g.set(o); const s = JSON.parse(o.state()); Object.assign(s, a.extra); o.state = () => JSON.stringify(s); window.sent = {}; o.set = (k, j) => { sent[k] = JSON.parse(j); }; o.setBulk = o.set; o.setBulkAll = j => Object.assign(sent, JSON.parse(j)); } });`), initArg: { ...f.initArg, extra } };
};
const captions = async (p, style) => { await p.evaluate(st => { if (st) loadPrefs(st); setPicker(false); captionDialog(); }, style || null); await p.waitForTimeout(700); };
const tap = async (p, sel, wait = 450) => { const b = p.locator(sel).first(); await b.scrollIntoViewIfNeeded(); await b.tap(); await p.waitForTimeout(wait); };
// what the dialog shows now
const seen = p => p.evaluate(() => { const on = q => [...document.querySelectorAll("#dlgBox " + q)].filter(e => e.offsetHeight > 0);
  return { profile: on(".capprof").length, tabs: on(".captabs").length, reset: on("#capReset").length, toggles: on("[data-captg]").map(e => e.dataset.captg), sliders: on("[data-caprange]").map(e => e.dataset.caprange), text: $("capCtl").innerText }; });
const ALL = ["use_android_style", "automatic_width", "automatic_position", "override_publisher_styles"];
const same = (a, b, what) => ok(JSON.stringify(a) === JSON.stringify(b), `${what}: ${JSON.stringify(a)}, not ${JSON.stringify(b)}`);

module.exports = [
  // (Java only from here to the page: nothing on a PC runs it)
  check("only-an-import-leaves-morphes-own-state-alone", "after Import / Export was opened once, turning Auto-export off (or signing out of Discord) in the same visit was undone", null, {}, () => {
    const a = method(java("WebEditorDialog.java"), "public void action(String key)");
    ok(/^\s*importRan = key != null && key\.contains\("import_export"\);/m.test(a), "a row that runs after Import / Export still counts as the import");
    ok(a.indexOf("afterAction()") >= 0 && a.indexOf("afterAction()") < a.indexOf("importRan ="), "what the import changed is not settled before the next row runs");
  }),
  check("a-row-morphe-took-out-is-not-in-the-editor", "on a mounted install the editor showed App icon, App name and Notification icon, which Morphe removes there because they do nothing", null, {}, () => {
    const m = method(java("LiveSettings.java"), "static JSONObject meta()"), reads = m.split("\n").filter(l => /tree\.node\(/.test(l));
    ok(reads.length, "setup: no line reads morphe_prefs.xml"); const bad = reads.filter(l => !/rows\.isEmpty\(\)/.test(l)); ok(!bad.length, "read from the xml although Morphe's list is there: " + bad.map(s => s.trim()).join(" | "));
  }),
  check("every-value-the-page-counts-is-one-the-app-hands-over", "Reset > Everything left Mark episodes watched and the translation menu's favourites and switches as they were", "index.html", {}, async p => {
    const src = java("WebEditorDialog.java"), re = new RegExp("^(?:" + [...src.slice(src.indexOf("CAPTION_EDITOR_KEY = ")).split(";")[0].matchAll(/"([^"]*)"/g)].map(m => m[1]).join("") + ")$");
    const keys = await p.evaluate(() => [...rowless().keys()]); ok(keys.length > 20 && re.test("morphe_caption_scale"), "setup: " + keys.length + " values without a row");
    const bad = keys.filter(k => !re.test(k) && !k.startsWith("morphe_theme_color_") && !src.includes(`"${k}"`)); ok(!bad.length, "the app never hands over " + bad.join(", "));
  }),
  check("all-settings-of-niconico-and-ghost-mode-opens-that-screen", "with the redesign on, \"All settings\" of the Niconico comments and Ghost mode menus ended on the editor's main menu", null, {}, async () => {
    const bad = [];
    for (const screen of ["morphe_niconico_comments_screen", "morphe_ghost_play_screen", "morphe_no_such_screen", undefined]) {
      const { p, ctx, errors } = await open("app/index.html", { ...PHONE, ...inApp({ screen }) });
      try {
        await p.waitForTimeout(1500);
        const r = await p.evaluate(s => { const mid = document.elementFromPoint(180, 420), row = mid && mid.closest("[data-row]"), top = $("scroller").getBoundingClientRect().top;
          return { menu: !$("picker").hidden && !$("picker").inert && $("picker").getClientRects().length > 0 && $("picker").contains(mid), rows: [...document.querySelectorAll("#list [data-row]")].filter(e => { const b = e.getBoundingClientRect(); return b.height && b.bottom > top && b.top < innerHeight; }).map(e => PREF[e.dataset.row] && PREF[e.dataset.row].subScreen) }; }, screen);
        const known = /niconico|ghost/.test(screen || "");
        if (known ? r.menu || !r.rows.includes(screen) : !r.menu) bad.push(`${screen}: ${JSON.stringify(r)}`);
        ok(!errors.length, errors.join("; "));
      } finally { await ctx.close(); }
    }
    ok(!bad.length, bad.join(" | "));
    const entry = java("VisualEditorEntry.java"), first = method(entry, "public static void onSettingsInitializing"); ok(/takeRequestedScreen\(/.test(first) && /"morphe_settings_screen_key"/.test(entry) && /put\("screen", screen\)/.test(java("WebEditorDialog.java")), "the app does not hand the screen over");
    const dialog = java("WebEditorDialog.java"); ok(/if \(!revealed\) VisualEditorEntry\.openInList\(screen\)/.test(method(dialog, "private void fail()")) && /openInList\(screen\);\s*\}$/.test(method(entry, "static void show(")), "an editor that cannot open leaves the screen asked for closed in Morphe's list too");
  }),
  check("reset-changes-puts-back-only-what-it-lists", "\"Reset changes\" also undid caption sizes and fonts it never listed, and the page kept showing them", "app/index.html", inApp({}, { morphe_caption_scale: 140 }), async p => {
    const r = await p.evaluate(() => { const was = state.morphe_caption_scale; morpheSetValues({ morphe_caption_scale: "100", morphe_theme_color_dark_custom: "\"#112233\"" }); return new Promise(d => setTimeout(() => d([was, state.morphe_caption_scale, state.morphe_theme_color_dark_custom]), 600)); });
    same(r, [140, 100, "#112233"], "values Morphe put back");
    const src = java("PendingChanges.java"), w = method(src, "private static boolean waits("); ok(/CAPTION_EDITOR_KEY/.test(w) && /morphe_use_android_caption_style/.test(w), "caption sizes and styles, which apply at once, are noted as waiting for a restart");
    ok(/CAPTIONS_AT_ONCE/.test(w) && /"onAppearanceChanged"/.test(method(src, "private static boolean captionsAtOnce(")), "on an older Morphe, which applies the caption size only after a restart, it is not noted");
    ok(!/\.rebootApp/.test(src.replace(w, "")), "a change is noted without asking whether it waits");
  }),
  check("customize-captions-has-the-android-style-and-publisher-switches", "\"Use Android caption style\" and \"Override publisher styles\" were nowhere in the editor; with Android style on nothing in the dialog did anything", "index.html", {}, async p => {
    await captions(p); same((await seen(p)).toggles, ALL, "switches in Customize captions");
    await tap(p, '[data-captg="override_publisher_styles"]');
    ok(await p.evaluate(() => $("capReset").disabled), "the publisher switch, which Reset leaves alone, opened Reset");
    await tap(p, '[data-captg="use_android_style"]', 700);
    const on = await seen(p); same([on.profile, on.tabs, on.reset, on.toggles, on.sliders], [0, 0, 0, ["use_android_style"], []], "shown with Android's style on");
    ok(/device.s caption style/.test(on.text), "it does not say whose style is used: " + on.text);
    await tap(p, "#capOk", 700);
    const saved = await p.evaluate(() => [state.morphe_use_android_caption_style, state.morphe_override_publisher_caption_styles, pendingRestart().includes("morphe_use_android_caption_style"), pendingRestart().includes("morphe_override_publisher_caption_styles")]);
    same(saved, [true, true, true, false], "saved, and waiting for a restart");
    await captions(p); same((await seen(p)).toggles, ["use_android_style"], "opened again"); await tap(p, '[data-captg="use_android_style"]', 700);
    const off = await seen(p); same([off.profile, off.tabs, off.reset, off.toggles], [1, 1, 1, ALL], "shown once it is off again");
  }),
  check("customize-captions-shows-only-what-works-here", "Customize captions offered fonts, colours, width and position on a YouTube or Android where Morphe offers only the size", null, {}, async () => {
    const bad = [], look = async (what, page, opts, before, want) => { const { p, ctx, errors } = await open(page, { ...PHONE, ...opts });
      try { if (before) await p.evaluate(before); await captions(p); const s = await seen(p), got = [s.profile, s.tabs, s.toggles, s.sliders];
        if (JSON.stringify(got) !== JSON.stringify(want)) bad.push(`${what}: ${JSON.stringify(got)}, not ${JSON.stringify(want)}`); if (errors.length) bad.push(what + ": " + errors.join("; ")); } finally { await ctx.close(); } };
    const all = [1, 1, ALL, ["size", "width", "pos"]], size = [0, 0, [], ["size"]];
    await look("web, YouTube 21.10", "index.html", {}, () => setYtVersion("21.10.480"), size);
    await look("app, Android 9", "app/index.html", inApp({ captions: { full: false } }), null, size);
    await look("app, no caption styles", "app/index.html", inApp({ captions: { full: true, styling: false } }), null, [1, 0, ["automatic_width", "automatic_position"], ["size", "width", "pos"]]);
    await look("app that does not say", "app/index.html", inApp(), null, all);
    ok(!bad.length, bad.join(" | "));
    ok(/put\("captions", captionFacts\(\)\)/.test(java("WebEditorDialog.java")), "the app does not say what works");
  }),
  check("an-imported-caption-font-can-go-back-to-default", "with an imported caption font, Default looked picked and a tap on it did nothing", "index.html", {}, async p => {
    await captions(p, { morphe_caption_style_profile: "1,4,-1,-1,-1,-1,-1,-1,-1,-1" }); await tap(p, '[data-capseg="tab"] [data-capv="1"]');
    same(await p.evaluate(() => [...document.querySelectorAll('.captile[aria-checked="true"]')].map(e => e.innerText)), [], "fonts shown as picked");
    await tap(p, '.captile[data-capo="-1"]'); same(await p.evaluate(() => document.querySelector('.captile[data-capo="-1"]').getAttribute("aria-checked")), "true", "Default after a tap");
    await tap(p, "#capOk", 700); same(await p.evaluate(() => state.morphe_caption_style_profile), "", "the saved style");
  }),
  check("reset-of-captions-forgets-the-old-position", "after Reset in Customize captions, Automatic position off brought the old position back", "index.html", {}, async p => {
    await captions(p, { morphe_caption_position: 35, morphe_caption_style_profile: "1,-1,-1,4,-1,-1,-1,-1,-1,-1" });
    const at = (f, i) => p.evaluate(([f, i]) => i == null ? capNum(f) : capDecode(capRaw(f))[i], [f, i]), auto = '[data-captg="automatic_position"]', opacity = '[data-captg="default_opacity"]', tab = v => tap(p, `[data-capseg="tab"] [data-capv="${v}"]`);
    await tap(p, auto); await tap(p, auto); same(await at("CAPTION_POSITION"), 35, "setup: off, on and off keeps the position");
    await tap(p, auto); await tab(1); await tap(p, opacity); await tap(p, opacity); same(await at("CAPTION_STYLE", 2), 4, "setup: the same for the opacity"); await tap(p, opacity);
    // (the size, so there is something to reset)
    await tab(0); await p.evaluate(() => { const s = document.querySelector("[data-caprange=size]"); s.value = 120; s.dispatchEvent(new Event("input", { bubbles: true })); });
    await tap(p, "#capReset"); await tap(p, '[data-capreset="profile"]', 600); await tap(p, auto); same(await at("CAPTION_POSITION"), 100, "position after Reset");
    await tab(1); await tap(p, opacity); same(await at("CAPTION_STYLE", 2), 10, "opacity after Reset");
  }),
  check("caption-changes-are-saved-when-the-app-is-left", "\"Changes save automatically\", but Customize captions saved only once it was closed", null, {}, async () => {
    const bad = [];
    for (const [how, away] of [["the window loses the focus", () => window.dispatchEvent(new Event("blur"))], ["the page is hidden", () => { Object.defineProperty(document, "hidden", { configurable: true, get: () => true }); document.dispatchEvent(new Event("visibilitychange")); }]]) {
      const { p, ctx, errors } = await open("app/index.html", { ...PHONE, ...inApp() });
      try {
        await captions(p); await tap(p, '[data-capseg="tab"] [data-capv="1"]'); await tap(p, '.captile[data-capo="1"]'); await p.evaluate(away); await p.waitForTimeout(300);
        const k = "morphe_caption_style_profile", serif = "1,1,-1,-1,-1,-1,-1,-1,-1,-1", first = await p.evaluate(k => [sent[k], !!$("capView")], k);
        if (JSON.stringify(first) !== JSON.stringify([serif, true])) bad.push(`${how}: ${JSON.stringify(first)}`);
        await tap(p, '.captile[data-capo="2"]'); await tap(p, "#capOk", 700); const then = await p.evaluate(k => sent[k], k); if (then !== serif.replace("1,1", "1,2")) bad.push(`${how}, changed again and closed: ${then}`);
        if (errors.length) bad.push(errors.join("; "));
      } finally { await ctx.close(); }
    }
    ok(!bad.length, bad.join(" | "));
  }),
  check("ok-of-customize-captions-is-whole-on-a-small-phone", "with the Android style row, OK and Reset of Customize captions were cut off at 320 x 568", "app/index.html", { viewport: { width: 320, height: 568 } }, async p => {
    const bad = [];
    for (const d of ["yt", "m3", "glass"]) {
      await p.evaluate(d => { setTheme(d); applyTheme(); }, d); await p.waitForTimeout(400); await captions(p);
      const r = await p.evaluate(() => ({ spill: $("dlgBox").scrollHeight - $("dlgBox").clientHeight, view: $("capView").offsetHeight, ctl: document.querySelector("#dlgBox .capscroll").clientHeight }));
      if (r.spill > 0 || r.view < 100 || r.ctl < 80) bad.push(d + " " + JSON.stringify(r));
      await p.evaluate(() => closeDialog()); await p.waitForTimeout(600);
    }
    ok(!bad.length, bad.join(" | "));
  }),
];
