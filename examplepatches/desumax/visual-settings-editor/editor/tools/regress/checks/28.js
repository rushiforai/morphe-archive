"use strict";
const h = require("../harness.js"), { open, ok } = h;
const phone = async (o = {}) => {
  const r = await open("app/index.html", { viewport: { width: 395, height: 860 }, touch: true, ...o });
  await r.p.evaluate(() => { setTheme("glass"); setGlassForce(2); setDesign("clean"); applyTheme(); renderAll(); setPicker(true, null); });
  return r;
};

module.exports = [{
  name: "dec25-screens-are-made-ready-on-a-fast-display-too",
  report: "Dec 25 (Max): \"eliminate avoidable rendering stalls\" (found by measuring at 120 and 240 Hz: a transition left on the covered screen kept the menu asking for frames, no idle moment reached 10 ms, and no screen was ever drawn ahead; nor was any while a hidden part was selected)",
  async run() {
    // (this browser draws 60 frames a second. On a display of 120 an idle moment is no longer than one frame, 8 ms, as long as anything asks for frames)
    const { p, ctx, errors } = await phone({ init: () => {
      window.leftovers = () => document.querySelector(".editor").getAnimations({ subtree: true }).filter(a => a instanceof CSSTransition && a.playState === "finished").length;
      const idle = window.requestIdleCallback.bind(window);
      window.requestIdleCallback = (f, o) => idle(d => f({ didTimeout: d.didTimeout, timeRemaining: () => Math.min(leftovers() ? 8 : 50, d.timeRemaining()) }), o);
    } });
    let r;
    try {
      const wait = ms => p.waitForTimeout(ms), nudge = () => p.evaluate(() => { readyClear(); $("app").dispatchEvent(new Event("scroll")); }), count = () => p.evaluate(() => ready.size);
      // (up to 9 s: a preview still playing is waited for)
      const drawn = async () => { for (let i = 0; i < 30 && await count() < 3; i++) await wait(300); return count(); };
      await wait(1500);
      const left = await p.evaluate(async () => { const e = $("tabs"); e.style.transition = "opacity 60ms"; getComputedStyle(e).opacity; e.style.opacity = ".9"; getComputedStyle(e).opacity; await new Promise(r => setTimeout(r, 300)); return leftovers(); });
      await nudge(); const menu = await drawn(); r = { left, still: await p.evaluate(() => leftovers()), menu };
      // a hidden part is selected on the screen behind the menu
      await p.evaluate(async () => { setPicker(false); quickSection("player"); await new Promise(r => setTimeout(r, 500)); document.querySelector(`#list .lt7[data-sw="morphe_hide_collapse_button"]`).click(); await new Promise(r => setTimeout(r, 900)); ghost(selected); });
      r.ghosts = await p.evaluate(() => { setPicker(true, null); return [...ghosts].join(); }); await wait(700); await nudge(); r.ghost = await drawn(); r.kept = await p.evaluate(() => [...ghosts].join());
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    ok(r.left, "the check left no transition on the covered screen"); ok(r.ghosts, "the check selected no hidden part");
    ok(!r.still, `${r.still} transitions still keep the menu drawing`); ok(r.menu > 2, `${r.menu} screens drawn ahead on a 120 Hz display`);
    ok(r.ghost > 2, `${r.ghost} screens drawn ahead with a hidden part selected`); ok(r.kept === r.ghosts, `the parts shown faintly were ${r.ghosts}, now ${r.kept}`);
  },
}, {
  name: "dec25-nothing-is-made-ready-beside-a-playing-preview-on-a-fast-display",
  report: "Dec 25 (review of the fix above): with a setting selected on a 120 Hz display, whole screens were drawn ahead between the frames of its playing preview; before the fix nothing was",
  async run() {
    // (a display of 120: frames half as far apart, idle moments of 8 ms at most)
    const { p, ctx, errors } = await phone({ rehearse: true, init: () => {
      const idle = window.requestIdleCallback.bind(window), raf = window.requestAnimationFrame.bind(window);
      window.requestIdleCallback = (f, o) => idle(d => f({ didTimeout: d.didTimeout, timeRemaining: () => Math.min(8, d.timeRemaining()) }), o);
      window.requestAnimationFrame = f => raf(t => f(t / 2));
    } });
    let r;
    try {
      r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), drawn = async () => { rehearseStop(); readyClear(); $("app").dispatchEvent(new Event("scroll")); for (let i = 0; i < 25; i++) { await wait(150); if (ready.size || trial) return true; } return false; };
        setPicker(false); quickSection("seekbar"); await wait(900); const plain = await drawn();
        select("morphe_seekbar_thumbnail_preview"); const sel = selected; if (!sel) return { plain };
        return { plain, sel, beside: await drawn() };
      });
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    ok(r.plain, "nothing was drawn ahead with no setting selected"); ok(r.sel, "the check selected no setting");
    ok(!r.beside, "screens are made ready beside a selected setting");
  },
}, {
  name: "dec25-a-change-leaves-no-listener-behind",
  report: "Dec 25 (Max): \"no unbounded memory growth\" (found by counting: the card held in place after a change listened for a wheel until one came, and a phone never sends one: 100 changes left 100 listeners)",
  async run() {
    const { p, ctx, errors } = await phone({ init: () => {
      window.heard = 0; const add = EventTarget.prototype.addEventListener;
      EventTarget.prototype.addEventListener = function (t, f, o) { return add.call(this, t, t === "wheel" && this.id === "scroller" ? function (e) { heard++; return f.call(this, e); } : f, o); };
    } });
    let r;
    try {
      r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), turn = () => { heard = 0; $("scroller").dispatchEvent(new WheelEvent("wheel", { deltaY: 1 })); return heard; };
        setPicker(false); quickSection("look"); await wait(600); const before = turn(), at = renderCount;
        for (let i = 0; i < 4; i++) { document.querySelector('#list .opt[data-set="morphe_searchbar_type"][aria-pressed=false]').click(); await wait(80); }
        const drawn = renderCount - at; await wait(1500); return { before, drawn, after: turn() };
      });
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    ok(r.drawn >= 4, `only ${r.drawn} changes were made`); ok(r.after === r.before, `${r.after - r.before} listeners stayed behind after 4 changes`);
  },
}, {
  name: "dec25-original-morphe-styles-only-what-shows-it",
  report: "Dec 25 (Max): \"Continue on optimizing the Morphe to original work\" (the page's colour was handed down from the phone, so all 1,800 parts of Feed were styled again; and every redrawn toggle got its width after the list had been laid out)",
  async run() {
    const { p, ctx, errors } = await phone(), n = [];
    try {
      const cdp = await ctx.newCDPSession(p);
      await p.evaluate(() => { setPicker(false); quickSection("feed"); }); await p.waitForTimeout(1500); await p.evaluate(() => growRelease()); await p.waitForTimeout(900);
      for (const to of ["orig", "mod", "DARK_RED", "PURE_BLACK"]) { // (the switch, then the background itself: the switch leaves that alone since the check at the end of this file)
        const ev = [], on = e => ev.push(...e.value); cdp.on("Tracing.dataCollected", on);
        await cdp.send("Tracing.start", { transferMode: "ReportEvents", traceConfig: { includedCategories: ["devtools.timeline"] } });
        const r = await p.evaluate(m => {
          const set = CSSStyleDeclaration.prototype.setProperty, bg = appBg(); let late = 0;
          CSSStyleDeclaration.prototype.setProperty = function (k, ...a) { if (k === "--lt-half") late += [...document.querySelectorAll("#list .lt7")].some(t => t.style === this); return set.call(this, k, ...a); };
          const own = m !== "orig" && m !== "mod";
          try { if (own) { setPref("morphe_theme_color_dark", m); commit(); } else setMode(m); } finally { CSSStyleDeclaration.prototype.setProperty = set; }
          return { late, turned: own ? appBg() !== bg : mode === m, all: document.querySelectorAll("#phone *").length };
        }, to);
        const done = new Promise(y => cdp.once("Tracing.tracingComplete", y)); await cdp.send("Tracing.end"); await done; cdp.off("Tracing.dataCollected", on);
        n.push({ ...r, styled: Math.max(...ev.filter(e => e.name === "UpdateLayoutTree").map(e => e.args.elementCount || 0)) });
        await p.waitForTimeout(900);
      }
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    if (process.env.SHOW) console.log(JSON.stringify(n));
    for (const r of n) { ok(r.turned, "setup: the switch or the colour did not change"); ok(r.styled < r.all / 3, `${r.styled} of ${r.all} parts styled in one go`); ok(r.late === 0, `${r.late} toggles got their width after they were drawn`); }
  },
}, {
  name: "dec25-every-box-that-paints-the-page-has-its-colour",
  report: "Dec 25: the page's colour is written on the boxes that paint it (pageRules, layout.js), no longer handed down to every part: one left out would keep the design's own colour",
  async run() {
    for (const light of [false, true]) {
      const { p, ctx, errors } = await open("app/index.html", { light, viewport: { width: 395, height: 860 }, touch: true }); let bad;
      try {
        bad = await p.evaluate(async () => {
          const out = [], wait = ms => new Promise(r => setTimeout(r, ms)), rules = [], OWN = { "--m-bg": 0, "--yt-bg": 0, "--g-bg": 1, "--page": 1 };
          const walk = l => { for (const r of l) { if (r.style && r.selectorText) for (const v in OWN) if (r.style.cssText.includes(`var(${v}`)) rules.push([v, r.selectorText.replace(/::[\w-]+/g, "")]); if (r.cssRules && r.cssRules.length) walk(r.cssRules); } };
          [...document.styleSheets].forEach(s => walk(s.cssRules)); if (rules.length < 12) out.push(`setup: ${rules.length} rules found`);
          setPref(ytDark() ? "morphe_theme_color_dark" : "morphe_theme_color_light", ytDark() ? "DARK_RED" : "LIGHT_GREEN"); setPicker(false);
          for (const t of ["yt", "m3", "glass"]) { setTheme(t); applyTheme();
            for (const m of ["orig", "mod"]) for (const sec of ["feed", "seekbar", "look"]) { setMode(m); quickSection(sec); await wait(250); const bg = appBg();
              for (const [v, sel] of rules) for (const e of document.querySelectorAll(sel)) { if (!e.closest("#phone")) continue; const c = getComputedStyle(e), page = c.getPropertyValue("--page").trim();
                if (OWN[v] ? !page : !page && c.getPropertyValue(v).trim() !== bg) out.push(`${t} ${m} ${sec}: ${e.className || e.id} (${v})`); }
              for (const e of [document.documentElement, document.body, ...(t === "glass" && !ytDark() ? [] : [$("phone")])]) { e.style.color = bg; const c = getComputedStyle(e); if (c.backgroundColor !== c.color) out.push(`${t} ${m}: ${e.id || e.tagName} is ${c.backgroundColor}, not ${bg}`); e.style.color = ""; } } }
          return [...new Set(out)];
        });
        ok(!errors.length, errors.join("; "));
      } finally { await ctx.close(); }
      ok(!bad.length, `${light ? "light" : "dark"}: ${bad.slice(0, 5).join("; ")} (${bad.length})`);
    }
  },
}, {
  name: "dec25-every-navigation-setting-shows-in-the-preview",
  report: "Dec 25 (Max): \"make a pass regarding how live preview behaves regarding the navigation adjustment, permutation of different settings\" (a glass bar whose width changed came to rest off centre, half off the screen; Narrow navigation buttons with every button shown ran off both ends; Downloads, History, Series and Hide account picture drew nothing, and Search sat before Watch later; the Miniplayer and Shorts bars kept one size and stayed with Hide navigation bar on, and Shorts had no glass bar)",
  async run() {
    const { p, ctx, errors } = await phone(); let r;
    try {
      r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), out = {}, G = { navigation_bar_glass: true };
        const all = ["search", "watch_later", "settings", "downloads", "history"].map(x => `show_${x}_button`), ALL = Object.fromEntries(all.map(k => [k, true]));
        let was = [];
        const set = async o => { was.forEach(k => setPref(k, defaults[k])); was = Object.keys(o).map(k => "morphe_" + k); for (const k in o) setPref("morphe_" + k, o[k]); commit(); await wait(800); };
        const S = () => $("stage").getBoundingClientRect(), bar = () => document.querySelector("#stage .navbar");
        const tabs = () => [...bar().children].filter(e => !e.classList.contains("off") && e.getClientRects().length);
        const off = () => { const s = S(), b = bar().getBoundingClientRect(); return Math.round(Math.abs(b.left + b.width / 2 - s.left - s.width / 2)); };
        const cut = () => { const s = S(); return tabs().filter(e => { const q = e.getBoundingClientRect(); return q.left < s.left - 1 || q.right > s.right + 1; }).length; };
        setPicker(false); quickSection("nav"); await wait(900);
        out.off = {}; for (const [n, o] of Object.entries({ on: {}, w60: { navigation_bar_glass_width: 60 }, back: {}, one: { hide_shorts_button: true, hide_create_button: true, hide_subscriptions_button: true, hide_you_button: true }, more: ALL, swap: { swap_create_with_notifications_button: true } })) { await set({ ...G, ...o }); out.off[n] = [off(), cut()]; }
        await set({ narrow_navigation_buttons: true, ...ALL }); out.narrow = cut(); out.words = tabs().map(e => e.textContent.trim()).join();
        await set({ narrow_navigation_buttons: true }); out.short = [...document.querySelectorAll("#stage .navbar .ntab span span")].filter(e => e.scrollWidth > e.clientWidth + 1).map(e => e.textContent);
        await set({ series_tracker: true, series_tracker_show_navigation_button: true }); out.series = tabs().map(e => e.textContent.trim()).join();
        const you = () => bar().querySelector('[data-k="morphe_hide_you_button"]'); out.you = [];
        for (const o of [{}, { hide_account_picture: true }, { hide_account_picture_as_library: true }]) { await set(o); out.you.push([you().querySelectorAll("svg").length, you().textContent.trim()].join()); }
        // the still bars of the other two tabs
        const still = async (tab, o) => { await set(o); quickSection(tab); await wait(700); const s = S(), e = document.querySelector('#stage [data-part~="morphe_hide_home_button"]'); if (!e) return null;
          const q = e.getBoundingClientRect(), k = s.width / $("stage").offsetWidth; return [Math.round(q.width / k), Math.round(q.height / k), Math.round((s.bottom - q.bottom) / k), Math.round(Math.abs(q.left + q.width / 2 - s.left - s.width / 2) / k)]; };
        for (const tab of ["miniplayer", "shorts"]) { out[tab] = [await still(tab, {}), await still(tab, G), await still(tab, { ...G, navigation_bar_glass_height: 150, navigation_bar_glass_bottom_margin: 48, navigation_bar_glass_width: 60 }), await still(tab, { hide_navigation_bar: true })];
          if (tab === "shorts") { await set({ ...G, navigation_bar_glass_height: 150, navigation_bar_glass_bottom_margin: 48 }); quickSection("shorts"); await wait(700); out.top = Math.round(document.querySelector('#stage [data-k="morphe_hide_shorts_action_button_labels"]').getBoundingClientRect().top - S().top); } }
        await set({}); return out;
      });
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    if (process.env.SHOW) console.log(JSON.stringify(r));
    for (const [n, [off, cut]] of Object.entries(r.off)) ok(off <= 2 && !cut, `glass bar (${n}): ${off} px off centre, ${cut} buttons off the screen`);
    ok(!r.narrow, `narrow buttons, all shown: ${r.narrow} off the screen`); ok(!r.short.length, `narrow buttons: cut to "${r.short}"`);
    ok(/Subscriptions,Watch later,Downloads,History,Search,Settings,You$/.test(r.words), `Morphe's buttons in Morphe's order: ${r.words}`); ok(/Subscriptions,Series,You$/.test(r.series), `Series button: ${r.series}`);
    ok(r.you.join("|") === "0,You|1,You|1,Library", `account picture, plain icon, Library: ${r.you.join("|")}`);
    for (const t of ["miniplayer", "shorts"]) { const [plain, glass, big, none] = r[t]; ok(plain && plain[1] >= 52 && plain[2] <= 1, `${t}, plain: ${plain}`); ok(glass && Math.abs(glass[1] - 52) <= 1 && Math.abs(glass[2] - 10) <= 1, `${t}, glass: ${glass}`);
      ok(big && Math.abs(big[1] - 78) <= 1 && Math.abs(big[2] - 58) <= 1 && big[0] < glass[0] * .7 && big[3] <= 2, `${t}, glass at 150 %, 60 % wide, 48 dp up: ${big}`); ok(!none, `${t}: a bar with Hide navigation bar on: ${none}`); }
    ok(r.top >= 30, `Shorts: the buttons run into the top bar (${r.top} px from the top)`);
  },
}, {
  name: "dec25-the-phones-glass-bar-width-and-spacing-reach-the-preview",
  report: "Dec 25 (Max): \"make a pass regarding how live preview behaves regarding the navigation adjustment\" (Glass navigation bar size is one row for three settings; the page dropped the two without a row, and drew 100 % wide and 48 apart whatever the phone had; LiveSettings.IN_POPUP sends them as cards of their own)",
  async run() {
    const W = "morphe_navigation_bar_glass_width", B = "morphe_navigation_bar_glass_button_spacing", H = "morphe_navigation_bar_glass_height";
    const meta = { morphe_navigation_bar_glass: { type: "boolean", default: false }, [H]: { type: "integer", default: 100 }, [W]: { type: "integer", default: 100 }, [B]: { type: "integer", default: 48 }, morphe_hide_home_button: { type: "boolean", default: false } };
    const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 395, height: 860 }, touch: true, ...h.fakeApp({ values: { morphe_navigation_bar_glass: true, [H]: 100, [W]: 60, [B]: 10 }, meta }) }); let r;
    try {
      r = await p.evaluate(async ([W, B]) => { setPicker(false); quickSection("nav"); await new Promise(r => setTimeout(r, 1200)); const b = document.querySelector("#stage .navbar"); return [V(W), V(B), Math.round(b.offsetWidth / $("stage").offsetWidth * 100)]; }, [W, B]);
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    ok(r[0] === 60 && r[1] === 10, `the phone has 60 % and 10, the page ${r[0]} and ${r[1]}`); ok(r[2] < 65, `the bar is ${r[2]} % of the screen`);
  },
}, {
  name: "dec25-original-morphe-changes-only-the-live-preview",
  report: "Dec 25 (Max, 0.1.47): \"Why are things outside the live preview changing when Original vs Morphe are toggles... unintended bug. Must only be inside the live preview\" (the cards showed YouTube's own values, the page took YouTube's background, Reset went grey; removing a list's entry in Original started from the default list)",
  async run() {
    const bad = []; let turned = 0, seen = 0;
    await Promise.all([false, true].map(async light => {
      const { p, ctx, errors } = await open("app/index.html", { light, viewport: { width: 395, height: 860 }, touch: true });
      try {
        const r = await p.evaluate(async light => {
          const wait = ms => new Promise(r => setTimeout(r, ms)), out = [], KW = "morphe_hide_keyword_content_phrases"; let turned = 0, seen = 0;
          setPref(light ? "morphe_theme_color_light" : "morphe_theme_color_dark", light ? "LIGHT_GREEN" : "DARK_RED"); setPref(KW, "one\ntwo"); setPicker(false);
          const look = () => {
            const o = { reset: $("btnReset").disabled, page: getComputedStyle(document.body).backgroundColor, "the list's place": Math.round($("list").getBoundingClientRect().top + $("scroller").scrollTop) };
            for (const e of document.querySelectorAll("#phone, .status, .appbar, .editor, #scroller, #stick, #tabs, #tabs .tab7")) { const c = getComputedStyle(e); o[(e.id || e.className) + (e.textContent.length < 40 ? e.textContent : "")] = [c.backgroundColor, c.getPropertyValue("--page"), c.getPropertyValue("--m-bg"), c.getPropertyValue("--m-c"), c.getPropertyValue("--m-primary")].join(); }
            document.querySelectorAll("#list .row").forEach(e => { o[e.dataset.row] = e.outerHTML.replace(/ style="[^"]*"/g, "").replace(/ class="[^"]*"/g, c => c.replace(/ (gliding|still|flash)\b/g, "")); });
            document.querySelectorAll("#list .swd").forEach((e, i) => { o["swatch " + i] = e.style.cssText; });
            return o;
          };
          for (const [t, d] of [["glass", "clean"], ["yt", "toggles"], ["m3", "clean"]]) {
            setTheme(t); setDesign(d); applyTheme();
            for (const s of t === "glass" ? SECTIONS.map(x => x.id) : ["feed", "shorts", "seekbar", "look"]) {
              setMode("mod"); quickSection(s); growRelease(); await wait(700); // (the tab's glass and the cards have come to rest)
              const was = look(), pic = $("stage").innerHTML; setMode("orig"); const now = look();
              seen += Object.keys(was).length; if ($("stage").innerHTML !== pic) turned++;
              for (const k of new Set([...Object.keys(was), ...Object.keys(now)])) if (was[k] !== now[k]) out.push(`${t} ${d} ${s}: ${k}`);
            }
          }
          setMode("orig"); listRemove0(KW, 0); if (state[KW] !== "two") out.push(`removing "one" in Original left ${JSON.stringify(state[KW])}`);
          return { out, turned, seen };
        }, light);
        ok(!errors.length, errors.join("; ")); bad.push(...r.out.map(x => (light ? "light " : "dark ") + x)); turned += r.turned; seen += r.seen;
      } finally { await ctx.close(); }
    }));
    if (process.env.SHOW) console.log(turned, seen, bad.length, "\n" + bad.join("\n"));
    ok(turned > 25 && seen > 1500, `setup: ${turned} previews changed, ${seen} parts looked at`);
    ok(!bad.length, `${bad.length} parts outside the preview changed: ${bad.slice(0, 8).join("; ")}`);
  },
}, {
  name: "dec25-tutorial-shows-the-editor-as-it-is",
  report: "Dec 25, Max: see if the tutorial is up to date. In the app it opened the menu from the screen's icon (the back arrow opens it), called Settings design \"List design\", showed the comments on the Ambient mode tab and typed a search over the bar's icons",
  async run() {
    for (const page of ["app/index.html", "index.html"]) {
      const { p, ctx, errors } = await open(page, { viewport: { width: 360, height: 632 }, touch: true }); let r;
      try {
        r = await p.evaluate(async () => {
          const wait = ms => new Promise(y => setTimeout(y, ms)), txt = e => e.textContent.trim(), out = {};
          const until = async f => { for (let i = 0; i < 160 && !f(); i++) await wait(50); return !!f(); };
          setPicker(true); await wait(400);
          const menu = [...document.querySelectorAll("#pickGrid .themerow .tt")].map(e => e.firstChild.textContent.trim());
          setPicker(false); setSearch(true); await wait(300); const hint = txt(document.querySelector("#list .shint")).replace(/\.$/, ""); setSearch(false); await wait(300);
          // the finger goes where the menu opens from
          const over = (a, b) => { const x = a.getBoundingClientRect(), y = b.getBoundingClientRect(); return x.left < y.right && x.right > y.left; };
          runTutorial(); const at = []; const mv = fingerShow;
          fingerShow = (f, x, y, ms) => { at.push(x + $("tut").getBoundingClientRect().left); return mv(f, x, y, ms); };
          out.menu = [...document.querySelectorAll("#tPick .tprow")].every((e, i) => e.firstChild.textContent.trim() === menu[i]) && document.querySelectorAll("#tPick .tprow").length === menu.length;
          out.fits = await until(() => $("tPick").classList.contains("show")) && $("tGrow").getBoundingClientRect().bottom <= $("tPick").getBoundingClientRect().bottom;
          const b = (INAPP ? $("tBack") : $("tPill")).getBoundingClientRect(); out.opens = at.length > 0 && at[0] > b.left && at[0] < b.right;
          out.tab = await until(() => $("tStage").dataset.view === "comments") && txt(document.querySelector("#tTabs .on")) === "Comments";
          const c = document.querySelector("#tTabs .on").getBoundingClientRect(), tb = $("tTabs").getBoundingClientRect(); out.tabSeen = c.right <= tb.right + 1;
          fingerShow = mv;
          document.querySelectorAll("#tut .steps button")[tutPages().indexOf("tools")].click(); out.hint = txt($("tHint")) === hint;
          out.search = await until(() => $("tQt").textContent.length > 3) && (await wait(300), [...$("tBar").children].every(e => e === $("tQ") || !over(e, $("tQ")) || +getComputedStyle(e).opacity < .05 || !txt(e) && !e.firstChild));
          const card = () => $("tlSw").dataset.at || $("tlSw").getAttribute("aria-checked"); await until(() => $("tMenu").classList.contains("show")); const was = card();
          out.card = await until(() => $("tStage").classList.contains("stock")) && (await wait(400), card() === was);
          return out;
        });
        ok(!errors.length, errors.join("; "));
      } finally { await ctx.close(); }
      const bad = Object.keys(r).filter(k => !r[k]); ok(!bad.length, `${page}: ${bad.join(", ")}`);
    }
  },
}, {
  name: "dec25-tutorial-reads-in-light-theme",
  report: "Dec 25, Max: see if the tutorial is up to date. While YouTube is in its light theme, Original and Morphe drew dark text on the tutorial's dark cover, and Glass white tab names on white",
  async run() {
    for (const theme of ["yt", "m3", "glass"]) {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 632 }, touch: true, light: true }); let r;
      try {
        r = await p.evaluate(async theme => {
          const wait = ms => new Promise(y => setTimeout(y, ms)), bad = new Set();
          setTheme(theme); if (theme === "glass") setGlassForce(2); setDesign("clean"); applyTheme(); renderAll(); setPicker(true, null); runTutorial(); await wait(700);
          if (!$("phone").classList.contains("lite")) return ["the editor is not in its light look"];
          const cv = document.createElement("canvas").getContext("2d", { willReadFrequently: true });
          const px = cs => { cv.fillStyle = "#fff"; cv.fillRect(0, 0, 1, 1); for (const c of cs) { cv.fillStyle = c; cv.fillRect(0, 0, 1, 1); } return [...cv.getImageData(0, 0, 1, 1).data].slice(0, 3); };
          const lum = c => { const [a, b, d] = c.map(v => (v /= 255) <= .04045 ? v / 12.92 : ((v + .055) / 1.055) ** 2.4); return .2126 * a + .7152 * b + .0722 * d; };
          // the plain words on the cover, its cards, the menu, the reset box and the tabs (a picked choice sits on its own moving thumb)
          const words = [...document.querySelectorAll("#tut :is(h2, .tsub, .tcap, .tcap small, .tl-t, .tprow, .tpg span, .tsrow, .tdlg b, .tdlg p, .tch span, .tch small, #tTabs span, .tq)")];
          for (const e of words) {
            const bgs = []; for (let n = e; n && n.id !== "phone"; n = n.parentElement) { if (n.classList.contains("tstage")) break; bgs.unshift(getComputedStyle(n).backgroundColor); }
            const bg = px(bgs), a = lum(bg), b = lum(px([`rgb(${bg})`, getComputedStyle(e).color])), k = (Math.max(a, b) + .05) / (Math.min(a, b) + .05);
            if (k < 3) bad.add(`${e.className || e.id || e.tagName} "${e.textContent.trim().slice(0, 16)}" ${k.toFixed(1)}`);
          }
          return [...bad];
        }, theme);
        ok(!errors.length, errors.join("; "));
      } finally { await ctx.close(); }
      ok(!r.length, `${theme}: hard to read: ${r.slice(0, 6).join(", ")}`);
    }
  },
}, {
  name: "dec25-tutorial-explains-the-new-tab",
  report: "Dec 25, Max: \"Not covered: the New tab ...\" \"The new tab is important.\" The tutorial had no page about it",
  async run() {
    for (const grouped of [true, false]) {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 632 }, touch: true, init: g => localStorage.setItem("morphe-visual-editor-v1-app", JSON.stringify({ lv: 2, theme: "glass", design: "clean", grouped: g })), initArg: grouped }); let r;
      try {
        r = await p.evaluate(async g => {
          const wait = ms => new Promise(y => setTimeout(y, ms)), out = {}, until = async f => { for (let i = 0; i < 160 && !f(); i++) await wait(50); return !!f(); };
          out.setup = grouped === g && newKeys().length > 0;
          const tabs = GROUPS.find(x => x.id === "g_app").tabs.map(([, n]) => n), at = tutPages().indexOf("new"); out.page = at >= 0; if (at < 0) return out;
          runTutorial(); document.querySelectorAll("#tut .steps button")[at].click();
          out.list = await until(() => document.querySelector(".tdemo.newlist")); await wait(500);
          const h = e => e.getBoundingClientRect().height, list = $("tNew");
          out.noPreview = h($("tStage")) < 1 && h($("tlist")) < 1; // as in the real tab: no picture until a setting is pressed
          out.whole = list.scrollHeight <= Math.ceil(h(list)) && list.querySelectorAll(".tag.new").length > 1;
          const top = list.getBoundingClientRect().top - $("tBar").getBoundingClientRect().bottom; out.noGap = g || top < 16;
          const shownTabs = [...document.querySelectorAll("#tTabs span")].filter(e => e.style.display !== "none").map(e => e.textContent);
          out.tab = !g || shownTabs.join() === tabs.join() && document.querySelector("#tTabs .on").textContent === "New" && tabs.at(-1) === "New";
          document.querySelectorAll("#tut .steps button")[tutPages().indexOf("tools")].click(); await until(() => document.querySelector(".tdemo.searching")); await wait(500); out.search = h(list) < 1 && h($("tRes")) > 20;
          return out;
        }, grouped);
        ok(!errors.length, errors.join("; "));
      } finally { await ctx.close(); }
      const bad = Object.keys(r).filter(k => !r[k]); ok(!bad.length, `${grouped ? "grouped" : "ungrouped"}: ${bad.join(", ")}`);
    }
  },
}, {
  name: "dec25-liquid-glass-is-cards-of-ours-not-morphes-pop-up",
  report: "Dec 25 (Max): \"Focus on the pop up conflict with our own design, I think we should bypass the official one and use our love previews, while adapting to the changes the official patches made\" (Morphe 2.8's Liquid glass row opened Morphe's own pop-up over the redesign)",
  async run() {
    const L = "morphe_liquid_glass", b = { type: "boolean", default: true }, G = "morphe_navigation_bar_glass";
    const parts = ["_navigation_bar", "_detached_search", "_hold_drag_tabs", "_miniplayer", "_menus", "_badges", "_player_buttons"];
    const popup = { [L + "_settings"]: { type: "action", available: true, title: "Liquid glass", summary: "Customize" }, [L]: { type: "boolean", default: false, title: "Flüssiges Glas" }, [L + "_tint_opacity"]: { type: "integer", default: 20 }, ...Object.fromEntries(parts.map(x => [L + x, b])) };
    const base = { [G]: { type: "boolean", default: false }, morphe_miniplayer_glass: b, morphe_miniplayer_type: { type: "string", default: "DEFAULT" }, morphe_hide_home_button: { type: "boolean", default: false } };
    const look = async (meta, values) => {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 632 }, touch: true, ...h.fakeApp({ values, meta }) });
      try {
        const r = await p.evaluate(async ([L, all]) => { setPicker(false); quickSection("nav"); await new Promise(r => setTimeout(r, 900));
          return { row: !!PREF[L + "_settings"], title: PREF[L]?.title, has: all.filter(x => PREF[L + x]), cards: all.filter(x => document.querySelector(`#list [data-row="${L + x}"]`)), under: all.filter(x => PREF[L + x] && PARENT_OF[L + x]), tint: PREF[L + "_tint_opacity"]?.range,
            locked: !!document.querySelector(`#list [data-row="${L}_miniplayer"].dis`), text: $("list").textContent.includes("Customize") }; }, [L, ["", "_tint_opacity", ...parts]]);
        ok(!errors.length, errors.join("; ")); return r;
      } finally { await ctx.close(); }
    };
    // a build with the glass navigation bar and miniplayer, without the glass menus, badges and player buttons
    const on = await look({ ...base, ...popup }, { [G]: true, [L]: true, morphe_miniplayer_glass: false });
    const want = ["", "_tint_opacity", "_navigation_bar", "_detached_search", "_hold_drag_tabs", "_miniplayer"].join();
    ok(!on.row && !on.text, "Morphe's own pop-up is still offered"); ok(on.has.join() === want && on.cards.join() === want, `the settings here: ${on.has}; their cards: ${on.cards}`);
    ok(on.under.length === 5, `in the Liquid glass card's group: ${on.under}`); ok(on.title === "Flüssiges Glas", `the phone's own words are not used: ${on.title}`);
    ok(on.tint && on.tint.max === 60, `Tint's range: ${JSON.stringify(on.tint)}`); ok(on.locked, "Miniplayer is not locked with Glass miniplayer off");
    const off = await look(base, { [G]: true }); // a Morphe without Liquid glass
    ok(!off.has.length && !off.row, `without Liquid glass in the build: ${off.has}`);
  },
}, {
  name: "dec25-the-live-preview-follows-liquid-glass-and-the-moved-you-button",
  report: "Dec 25 (Max): \"use our love previews, while adapting to the changes the official patches made\" (Morphe 2.8: Liquid glass, its Tint and Detached search button, and Move You button to toolbar changed nothing in the preview)",
  async run() {
    const { p, ctx, errors } = await open("index.html", { viewport: { width: 360, height: 632 } }); let r;
    try {
      r = await p.evaluate(async () => {
        setPicker(false); const wait = ms => new Promise(r => setTimeout(r, ms)), st = $("stage"), K = "morphe_", out = {};
        const put = async (sec, o) => { for (const k in o) setPref(K + k, o[k]); commit(); quickSection(sec); await wait(700); };
        const box = e => { const s = st.getBoundingClientRect(), b = e.getBoundingClientRect(), z = s.width / st.offsetWidth; return [(b.left - s.left) / z, (s.right - b.right) / z, b.width / z, b.height / z].map(Math.round); };
        const bg = e => e && getComputedStyle(e).backgroundColor + getComputedStyle(e).backgroundImage /* (Liquid glass paints its tint, shine and edge as one picture, stage-glass.js) */, nav = () => { const b = st.querySelector(".navbar"), o = st.querySelector('[data-k="morphe_liquid_glass_detached_search"]:not(.off) .lgorb'); return { bg: bg(b), bar: box(b), orb: o && box(o) }; };
        await put("nav", { navigation_bar_glass: true }); out.plain = nav();
        await put("nav", { liquid_glass: true }); out.liquid = nav();
        await put("nav", { liquid_glass_tint_opacity: 60 }); out.tint = nav();
        setMode("orig"); await wait(400); out.orig = !!st.querySelector(".lgorb"); setMode("mod"); await wait(400);
        await put("nav", { liquid_glass_detached_search: false }); await wait(700); out.alone = nav();
        await put("nav", { liquid_glass_detached_search: true, liquid_glass_navigation_bar: false }); out.partOff = nav();
        const you = () => { const e = st.querySelector('[data-k="morphe_hide_you_button"]'); return e && !!e.closest(".fitrow"); };
        out.you = [you()]; await put("nav", { move_you_button_to_toolbar: true }); out.you.push(you(), st.querySelectorAll('[data-k="morphe_hide_you_button"]').length);
        await put("miniplayer", { miniplayer_type: "MINIMAL_BAR", miniplayer_glass: true, liquid_glass_navigation_bar: true }); out.mini = [bg(st.querySelector(".mini")), box(st.querySelector(".lgorb"))];
        await put("miniplayer", { liquid_glass_miniplayer: false }); out.mini.push(bg(st.querySelector(".mini")));
        await put("shorts", {}); out.shorts = !!st.querySelector(".lgorb");
        await put("feed", { feed_glass_badges: true }); await wait(2000); out.badge = [bg(st.querySelector(".dur"))]; await put("feed", { liquid_glass_badges: false }); out.badge.push(bg(st.querySelector(".dur")));
        return out;
      });
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
    ok(!r.plain.orb && r.liquid.orb, "no search button beside the liquid bar"); const { bar, orb } = r.liquid;
    ok(Math.abs(bar[0] - 12) <= 3 && Math.abs(orb[1] - 12) <= 3 && orb[2] === orb[3] && Math.abs(orb[3] - bar[3]) <= 1, `bar ${bar}, search button ${orb}`);
    ok(r.plain.bg !== r.liquid.bg && r.liquid.bg !== r.tint.bg, `glass ${r.plain.bg.slice(0, 60)}, liquid ${r.liquid.bg.length}, tint 60 ${r.tint.bg.length}`); ok(!r.orig, "Original shows the search button");
    ok(!r.alone.orb && Math.abs(r.alone.bar[2] - r.plain.bar[2]) <= 1, `without the search button the bar is ${r.alone.bar[2]} px wide, was ${r.plain.bar[2]}`); ok(!r.partOff.orb && r.partOff.bg === r.plain.bg, `Navigation bar off: ${JSON.stringify(r.partOff)}`);
    ok(r.you.join() === "false,true,1", `You in the toolbar: ${r.you}`); ok(r.mini[0] !== r.mini[2] && Math.abs(r.mini[1][1] - 12) <= 3, `miniplayer: ${JSON.stringify(r.mini)}`);
    ok(!r.shorts, "a search button beside the bar over a Short"); ok(r.badge[0] !== r.badge[1], `badges: ${r.badge}`);
  },
}];
