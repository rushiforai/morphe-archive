"use strict";
// Regression checks, part 4 (in the order they were written; reports from Nov 29 to Dec 1).
// See ../regress.js for how they run and ../README.md for how to add one.
const h = require("../harness.js");
const { path, sleep, open, ok } = h;

module.exports = [
  {
    name: "twin-rows-name-their-bar",
    report: "Nov 29 (15:14): Navigation showed Create, Notifications, Search and Settings button twice with the same titles (navigation bar and toolbar)",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); goToSetting("morphe_hide_toolbar_create_button"); await new Promise(r => setTimeout(r, 1500));
        // (rows in a row with the same caption share one heading over them: shareCards, .shared)
        const txt = k => { const row = document.querySelector(`[data-row="${k}"]`); return row ? (row.closest(".card, .unit, .shared") || row).textContent : ""; };
        return { bar: txt("morphe_hide_create_button"), tool: txt("morphe_hide_toolbar_create_button") };
      });
      ok(/Navigation bar/.test(r.bar), `the navigation bar's Create button row does not say so: ${r.bar.slice(0, 120)}`);
      ok(/Toolbar/.test(r.tool), `the toolbar's Create button row does not say so: ${r.tool.slice(0, 120)}`);
      await ctx.close();
    },
  },
  {
    name: "gesture-hint-not-stuck",
    report: "Nov 25 (12:49): the 'Pull up for precise seeking' pill stayed on screen in Slide to seek, Precise seeking gesture and others",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const vis = () => { const h = document.querySelector('#stage [data-k="morphe_hide_player_gesture_hints"]'); return !!h && getComputedStyle(h).visibility !== "hidden" && h.getBoundingClientRect().height > 0; };
        setPicker(false); quickSection("seekbar"); await new Promise(r => setTimeout(r, 500));
        const out = { rest: vis() };
        for (const k of ["morphe_slide_to_seek", "morphe_disable_precise_seeking_gesture", "morphe_tap_to_seek"]) { select(k, "list"); await new Promise(r => setTimeout(r, 600)); out[k] = vis(); }
        select("morphe_hide_player_gesture_hints", "list"); await new Promise(r => setTimeout(r, 600)); out.own = vis();
        return out;
      });
      const stuck = Object.entries(r).filter(([k, v]) => k !== "own" && v).map(([k]) => k);
      ok(!stuck.length, `the gesture hint pill shows in: ${stuck.join(", ")}`);
      ok(r.own, "the gesture hint pill does not show for its own setting");
      await ctx.close();
    },
  },
  {
    name: "demo-finger-follows-scrolled-page",
    report: "Nov 25 (14:58): Video action bar layout, started from another setting, spawned the finger at the very top of the screen, almost clipped, and it did not come back after the first round",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        setPicker(false); quickSection("watch"); await wait(500);
        select("morphe_hide_player_related_videos", "list"); await wait(1500); // scrolls the watch page down
        select("morphe_video_action_bar_layout", "list");
        const bad = [], seen = []; let shown = 0;
        for (let i = 0; i < 70; i++) {
          await wait(50);
          const f = document.querySelector("#stage .finger.show svg"), row = document.querySelector("#stage .abrow"); if (!f || !row) continue;
          const fr = f.getBoundingClientRect(), rr = row.getBoundingClientRect(), tip = fr.top + fr.height * .3125; shown++;
          seen.push(Math.round(tip - rr.top));
          if (tip < rr.top - 12 || tip > rr.bottom + 12) bad.push(Math.round(tip - rr.top));
        }
        return { bad, shown, seen: seen.slice(0, 40) };
      });
      ok(r.shown > 5, `the finger hardly shows (${r.shown} samples)`);
      ok(!r.bad.length, `the finger is off the action bar row by ${r.bad.slice(0, 5).join(", ")} px; ${r.seen.join(" ")}`);
      await ctx.close();
    },
  },
  {
    name: "feed-like-badge-stacked-fits",
    report: "Nov 25 (14:58): Feed thumbnail like position, the right side black pill: its bottom border is too large (the like bar had no width, and the badge covered the duration)",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), out = {};
        setPicker(false); setPref("morphe_ryd_enabled", true);
        for (const v of ["MIDDLE_RIGHT", "TOP_LEFT"]) {
          setPref("morphe_ryd_feed_counts_position", v); goToSetting("morphe_ryd_feed_counts_position"); await wait(1800);
          const b = [...document.querySelectorAll("#canvas .fb7")].pop(); if (!b) { out[v] = "no badge"; continue; }
          const bar = b.querySelector("i"), br = b.getBoundingClientRect(), th = b.parentElement;
          const others = [...th.querySelectorAll(":scope > span")].map(e => e.getBoundingClientRect());
          const hit = others.some(o => Math.min(o.right, br.right) - Math.max(o.left, br.left) > 1 && Math.min(o.bottom, br.bottom) - Math.max(o.top, br.top) > 1);
          out[v] = { bar: bar ? Math.round(bar.getBoundingClientRect().width / br.width * 100) : -1, hit, dbg: JSON.stringify([br, ...others].map(o => [o.left, o.top, o.right, o.bottom].map(Math.round))) };
        }
        return out;
      });
      for (const [v, x] of Object.entries(r)) {
        ok(typeof x === "object", `${v}: ${x}`);
        ok(x.bar > 60, `${v}: the like bar is ${x.bar}% of the badge's width`);
        ok(!x.hit, `${v}: the badge covers another thumbnail badge ${x.dbg}`);
      }
      await ctx.close();
    },
  },
  {
    name: "long-title-slide-shows-the-end",
    report: "Nov 25 (14:58): Course progress, the scrolling animation for a title that is too long is broken universally (it stopped with the last letters still under the fade)",
    async run() {
      const { p, ctx } = await open("index.html", { viewport: { width: 360, height: 896 } });
      const r = await p.evaluate(async () => {
        // (Course progress at first; since Dec 9 a box with a third of its names cut goes one to a line, so the check takes
        // the first name still cut in two columns, on a narrow phone)
        const wait = ms => new Promise(r => setTimeout(r, ms)); let k = null, row = null;
        setPicker(false);
        // (the clean design's short names may all fit: then the classic design's, which keep "Hide ... button")
        for (const d of ["clean", "classic"]) { if (row) break; setDesign(d);
          for (const sec of ["player", "shorts", "comments", "fullscreen", "description", "seekbar", "channel", "nav", "flyout"]) {
            quickSection(sec); renderAll(); await wait(700);
            const t = [...document.querySelectorAll("#list .kin.duo2:not(.one) > [data-row] .ttl")].find(t => t.scrollWidth > t.clientWidth + 8);
            if (t) { row = t.closest("[data-row]"); k = row.dataset.row; break; }
          } }
        if (!row) return "no pair cell with a cut name";
        row.scrollIntoView({ block: "center" }); await wait(300);
        const t0 = row.querySelector(".ttl"), over = t0.scrollWidth - t0.clientWidth;
        row.dispatchEvent(new PointerEvent("pointerdown", { bubbles: true }));
        let min = 0, ran = false;
        for (let i = 0; i < 70; i++) { await wait(40); const t = document.querySelector(`#list .kin.duo2 > [data-row="${k}"] .ttl`); if (!t) continue; if (t.classList.contains("mq")) ran = true; min = Math.min(min, parseFloat(getComputedStyle(t).textIndent) || 0); (window.tr7 ||= []).push(Math.round(parseFloat(getComputedStyle(t).textIndent)) + (t.classList.contains("mq") ? "m" : "") + t.getAnimations().length); }
        return { over, min, ran, tr: (window.tr7 || []).join(" ") };
      });
      ok(typeof r === "object", String(r));
      ok(r.over > 1, `the title fits (${r.over}px over), nothing to slide`);
      ok(r.ran, "the press didn't start the slide");
      ok(-r.min >= r.over + 10, `the slide went ${-r.min}px for ${r.over}px of overflow, so the end stayed under the 10px fade ${r.tr}`);
      await ctx.close();
    },
  },
  {
    name: "info-cards-section-holds-its-parts",
    report: "Nov 25 (14:58): are the sub settings under Info cards section correct? (Morphe's sub-settings sit inside YouTube's infocards section, but the preview drew them outside it, so hiding the section left them all showing)",
    async run() {
      const { p, ctx } = await open();
      const k = "morphe_hide_info_cards_section";
      await p.evaluate(async k => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 900)); }, k);
      await p.click(`#list [data-sw="${k}"]`); await sleep(1500);
      const left = await p.evaluate(() => ["featured_videos_section", "featured_playlists_section", "featured_channels_section", "featured_links_section", "channel_links_section", "subscribe_button"]
        .filter(x => [...document.querySelectorAll(`[data-k="morphe_hide_${x}"]`)].some(e => !e.closest("#list") && e.getBoundingClientRect().height > 1)));
      ok(!left.length, `Info cards section hidden, but these still show: ${left.join(", ")}`);
      await ctx.close();
    },
  },
  {
    name: "wheel-turn-stays-light",
    report: "Nov 25 (14:58): in web view, the Quick actions top margin wheel is very laggy (every value redrew the covered preview and measured the comparison from scratch)",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), k = "morphe_quick_actions_top_margin";
        setPicker(false); goToSetting(k); await wait(1500);
        const src = document.querySelector(`#list [data-wheel="${k}"]`)?.parentElement.querySelector(".wsrc"); if (!src) return "no wheel";
        if (!$("canvas").classList.contains("show")) return "no comparison";
        const r0 = renderCount; let probes = 0;
        const mo = new MutationObserver(rs => rs.forEach(x => x.addedNodes.forEach(n => { if (n.classList && n.classList.contains("probe7")) probes++; })));
        mo.observe($("canvas"), { childList: true, subtree: true });
        for (let i = 1; i <= 10; i++) { src.value = String(i); src.dispatchEvent(new Event("input", { bubbles: true })); await new Promise(r => requestAnimationFrame(() => setTimeout(r, 0))); }
        mo.disconnect();
        return { renders: renderCount - r0, probes };
      });
      ok(typeof r === "object", String(r));
      ok(r.renders === 0, `the covered preview was redrawn ${r.renders} times for 10 values`);
      ok(r.probes <= 16, `the comparison was measured from scratch ${r.probes / 4} times for 10 values`);
      await ctx.close();
    },
  },
  {
    name: "theme-backgrounds-as-morphe",
    report: "Nov 25 (14:58): the look must react to Dark theme background, Custom dark background and Light theme background as the Morphe code expects; Light theme background did nothing",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), out = {};
        const look = async (sel, prefs) => { for (const [k, v] of Object.entries(prefs)) setPref(k, v); commit(); goToSetting(sel); await wait(900); const e = document.querySelector("#stage .look7"); return e ? getComputedStyle(e).backgroundColor : "none"; };
        const ed = () => getComputedStyle($("stick")).getPropertyValue("--m-bg").trim();
        setPicker(false);
        out.light = await look("morphe_theme_color_light", { morphe_theme_color_light: "LIGHT_GREEN" });
        out.custom = await look("morphe_theme_color_dark_custom", { morphe_theme_color_dark: "CUSTOM", morphe_theme_color_dark_custom: "#80123456" });
        out.customEd = ed();
        out.bad = await look("morphe_theme_color_dark_custom", { morphe_theme_color_dark_custom: "not a colour" });
        out.named = await look("morphe_theme_color_dark_custom", { morphe_theme_color_dark_custom: "Navy" });
        out.dark = await look("morphe_theme_color_dark", { morphe_theme_color_dark: "DARK_RED" });
        for (const t of ["m3", "glass"]) { theme = t; applyTheme(); out["ed_" + t] = ed(); }
        return out;
      });
      ok(r.light === "rgb(204, 255, 204)", `Light theme background Light green: the App look preview shows ${r.light}`);
      ok(r.custom === "rgb(18, 52, 86)", `Custom dark background #80123456 (made opaque, as Morphe does): ${r.custom}`);
      ok(r.customEd === "#123456", `the editor's background with a custom dark theme: ${r.customEd}`);
      ok(r.bad === "rgb(15, 15, 15)", `a custom colour that isn't one falls back to #0F0F0F: ${r.bad}`);
      ok(r.named === "rgb(0, 0, 128)", `a colour name (Navy), as Android reads it: ${r.named}`);
      ok(r.dark === "rgb(41, 0, 0)", `Dark theme background Dark red: ${r.dark}`);
      // (Dec 1: every design follows the theme again, Morphe included: Max picked "All designs follow YouTube")
      ok(r.ed_glass === "#290000", `the Glass design follows the dark theme: ${r.ed_glass}`);
      ok(r.ed_m3 === "#290000", `the Morphe design follows the dark theme: ${r.ed_m3}`);
      await ctx.close();
    },
  },
  {
    name: "startup-animation-plays",
    report: "Nov 25 (14:58): Startup animation doesn't do anything: fix and animate it, based on the Morphe code",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), k = "morphe_splash_screen_style", out = { def: defaults[k] };
        setPicker(false);
        for (const v of ["FPS_60_ONE_SECOND", "MORPHE_MONOCHROME", "DISABLED"]) {
          setPref(k, v); commit(); goToSetting(k); await wait(2600);
          const sides = [...document.querySelectorAll("#canvas .dl7")];
          out[v] = sides.map(c => { const s = c.querySelector(".spl7"); return !s ? "none" : s.querySelector(".ytl7") ? "yt" : s.querySelector("span > .mark7") ? "icon" : s.querySelector(".mark7") ? (s.querySelector(".pl7").getAttribute("fill") === "#1e5aa8" ? "morphe" : "morphe-mono") : s.innerHTML.trim() ? "icon" : "empty"; }).join("|");
        }
        return out;
      });
      // Morphe 2.6 (ThemePatch getDefaultStyle): Morphe Glow 1 where YouTube has Rive (21.30+), else Morphe Color
      ok(r.def === "RIVE_GLOW_MORPHE", `Morphe's own default here is Morphe Glow 1, the editor starts on ${r.def}`);
      ok(r.FPS_60_ONE_SECOND === "morphe|yt", `Color: ${r.FPS_60_ONE_SECOND}`);
      ok(r.MORPHE_MONOCHROME === "morphe|morphe-mono", `Morphe Monochrome: ${r.MORPHE_MONOCHROME}`);
      ok(r.DISABLED === "morphe|icon", `Disabled: ${r.DISABLED}`);
      await ctx.close();
    },
  },
  {
    name: "font-picker-takes-fonts",
    report: "Nov 25 (16:32): Custom font file says Choose image and only lets you pick images",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), k = "morphe_custom_font_file";
        setPicker(false); setPref("morphe_custom_font_type", "CUSTOM"); commit(); goToSetting(k); await wait(900);
        const l = document.querySelector(`#list label.filepick:has([data-file="${k}"])`), inp = l && l.querySelector("input");
        const t = document.querySelector(`#list label.filepick:has([data-file="morphe_custom_seekbar_thumb_file"]) input`);
        return l ? { text: l.textContent.trim(), accept: inp.accept, thumb: t ? t.accept : "image/*" } : "no picker";
      });
      ok(typeof r === "object", String(r));
      ok(/font/i.test(r.text) && !/image/i.test(r.text), `the font picker reads "${r.text}"`);
      ok(/\.ttf/.test(r.accept) && /\.otf/.test(r.accept) && !/image/.test(r.accept), `the font picker takes "${r.accept}"`);
      ok(r.thumb === "image/*", `the seekbar thumb picker takes "${r.thumb}"`);
      const f = p.locator('#list input[data-file="morphe_custom_font_file"]');
      await f.setInputFiles({ name: "photo.png", mimeType: "image/png", buffer: Buffer.from([137, 80, 78, 71]) }); await sleep(300);
      const v1 = await p.evaluate(() => state.morphe_custom_font_file);
      ok(!v1, `a picture was taken as the font (${v1})`);
      await f.setInputFiles({ name: "Inter.ttf", mimeType: "font/ttf", buffer: Buffer.from([0, 1, 0, 0]) }); await sleep(300);
      ok(await p.evaluate(() => state.morphe_custom_font_file) === "Inter.ttf", "a .ttf font was not taken");
      await ctx.close();
    },
  },
  {
    name: "back-twice-leaves-once",
    report: "Dec 1 (tools/fuzz, phase 7): Back twice in quick succession on the menu started a second shrink of the editor over the first and told the app to close twice",
    async run() {
      const { f, ctx, errors } = await open("appview.html", { touch: true });
      const r = await f.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        let closes = 0; const close = MorpheApp.close; MorpheApp.close = () => { closes++; };
        const before = document.documentElement.classList.contains("menupage");
        window.morpheBack(); await wait(40); window.morpheBack(); await wait(20);
        const running = document.getElementById("app").getAnimations().filter(a => a.playState === "running" && a.effect.getKeyframes().some(k => k.transform)).length; // (a leave is one move and its fade, Dec 5)
        await wait(400); MorpheApp.close = close;
        return { before, running, closes };
      });
      ok(r.before, "setup: the App view did not start on the menu page");
      ok(r.running <= 1, `the editor shrinks ${r.running} times at once`);
      ok(r.closes === 1, `the app was told to close ${r.closes} times`);
      ok(!errors.length, `page errors: ${errors.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "tap-during-spring-back",
    report: "Dec 1 (phase 8, found while writing the navigation's table, app/nav.js): a Back swipe on a screen was cancelled and the Back arrow tapped while the screen sprang back: the menu was believed to be the page but the spring's end closed it, so the screen showed under the menu page's top bar",
    async run() {
      const { p, f, ctx, errors } = await open("appview.html", { touch: true });
      const box = await (await f.frameElement()).boundingBox();
      const at = async sel => { const xy = await f.evaluate(s => { const r = document.querySelector(s).getBoundingClientRect(); return [r.left + r.width / 2, r.top + r.height / 2]; }, sel); return [box.x + xy[0], box.y + xy[1]]; };
      await p.touchscreen.tap(...await at("#picker .pick")); await sleep(900);
      const opened = await f.evaluate(() => !document.documentElement.classList.contains("menupage"));
      // a Back swipe a fifth of the way, cancelled, then the arrow while the screen springs back
      await f.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        window.morpheBackStart(0, 2);
        for (let i = 1; i <= 6; i++) { await wait(16); window.morpheBackProgress(i / 30, 2 + i * 14); }
        window.morpheBackCancel(); await wait(40);
      });
      await p.touchscreen.tap(...await at("#btnBack")); await sleep(1200);
      const r = await f.evaluate(() => {
        const c = document.documentElement.classList, pk = document.getElementById("picker");
        const mid = document.elementFromPoint(innerWidth / 2, innerHeight * .55);
        return { menupage: c.contains("menupage"), open: pk.classList.contains("open"), drawn: !!(mid && pk.contains(mid)), peek: c.contains("peekback") };
      });
      ok(opened, "setup: the card's screen did not open");
      ok(!r.peek, "the Back swipe's look is still on the page");
      ok(r.menupage === r.open && r.menupage === r.drawn, `the page believes the ${r.menupage ? "menu" : "screen"} is shown, but the menu is ${r.open ? "open" : "closed"} and the centre shows ${r.drawn ? "the menu" : "the screen"}`);
      ok(!errors.length, `page errors: ${errors.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "second-finger-during-back-swipe",
    report: "Dec 1 (phase 8, found while writing the navigation's table, app/nav.js): while a Back swipe held a screen, a tap on the Back arrow (a second finger) made the menu the page under the finger: the screen vanished mid-swipe once the menu's growth ended",
    async run() {
      const { p, f, ctx, errors } = await open("appview.html", { touch: true });
      const box = await (await f.frameElement()).boundingBox();
      const at = async sel => { const xy = await f.evaluate(s => { const r = document.querySelector(s).getBoundingClientRect(); return [r.left + r.width / 2, r.top + r.height / 2]; }, sel); return [box.x + xy[0], box.y + xy[1]]; };
      await p.touchscreen.tap(...await at("#picker .pick")); await sleep(900);
      const opened = await f.evaluate(() => !document.documentElement.classList.contains("menupage"));
      // the swipe holds the screen a quarter of the way while another finger taps the arrow
      await f.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        window.morpheBackStart(0, 2);
        for (let i = 1; i <= 6; i++) { await wait(16); window.morpheBackProgress(i / 24, 2 + i * 17); }
      });
      await p.touchscreen.tap(...await at("#btnBack")); await sleep(700);
      const held = await f.evaluate(() => getComputedStyle(document.querySelector(".editor")).visibility);
      await f.evaluate(() => window.morpheBack()); await sleep(1000);
      const r = await f.evaluate(() => {
        const c = document.documentElement.classList, pk = document.getElementById("picker");
        const mid = document.elementFromPoint(innerWidth / 2, innerHeight * .55);
        return { menupage: c.contains("menupage"), drawn: !!(mid && pk.contains(mid)), peek: c.contains("peekback") };
      });
      ok(opened, "setup: the card's screen did not open");
      ok(held === "visible", `the screen under the held swipe is ${held}`);
      ok(r.menupage && r.drawn && !r.peek, `after the swipe went through: menu page ${r.menupage}, menu drawn ${r.drawn}, swipe look ${r.peek}`);
      ok(!errors.length, `page errors: ${errors.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "a-track-run-ends-everything-it-started",
    report: "Dec 1 (phase 9): a story's or a demo's run is a lifetime: its timers, frames, listeners and cleanups all end when the track stops or starts again, so no late callback of the old run reaches the next one",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        const fired = [], life = clock.life("regress");
        clock.after("regress", 30, () => fired.push("after"));
        clock.every("regress", 20, () => fired.push("every"));
        life.frame(() => fired.push("frame"));
        life.timeout(() => fired.push("timeout"), 30);
        const tgt = new EventTarget(); life.listen(tgt, "x", () => fired.push("listener"));
        let undone = 0; life.defer(() => { undone++; });
        clock.stop("regress");
        tgt.dispatchEvent(new Event("x"));
        await wait(120);
        const fresh = []; clock.after("regress", 10, () => fresh.push("new run")); await wait(60);
        // a motion slot: a new motion replaces the old one and starts where it is
        const el = document.createElement("div"); document.body.appendChild(el);
        const a = motion.play(el, "fade", [{ opacity: 0 }, { opacity: 1 }], 400); a.currentTime = 200;
        const b = motion.play(el, "fade", [{ opacity: 0 }, { opacity: 1 }], 400);
        const start = +b.effect.getKeyframes()[0].opacity, aState = a.playState, running = el.getAnimations().length;
        const done = await Promise.race([motion.done(el, "fade").then(x => x), wait(800).then(() => "timeout")]);
        el.remove();
        return { fired, undone, over: life.over, fresh, start, aState, running, done };
      });
      ok(!r.fired.length, `callbacks of a stopped run still ran: ${r.fired.join(", ")}`);
      ok(r.undone === 1 && r.over, "the stopped run's cleanups did not run once");
      ok(r.fresh.length === 1, "the track's next run did not run its timer");
      ok(r.aState === "idle" && r.running === 1, `the replaced motion still runs (${r.aState}, ${r.running} on the element)`);
      ok(Math.abs(r.start - .5) < .1, `the new motion starts at ${r.start}, not where the old one was (0.5)`);
      ok(r.done === true, `motion.done gave ${r.done}`);
      ok(!errors.length, `page errors: ${errors.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "modern-js-swaps-match-the-old-code",
    report: "Dec 1 (phase 10): each ES2023-2025 helper that replaced hand-written code gives exactly what the old code gave, in the same order, on the whole catalogue",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(() => {
        const bad = [], same = (what, a, b) => { if (JSON.stringify(a) !== JSON.stringify(b)) bad.push(what); };
        // tabsOf (core.js): toSorted for [...base].sort, with each group's own order and with it reversed
        for (const g of GROUPS) {
          const keep = tabOrder[g.id];
          for (const o of [keep, g.tabs.map(([t]) => t).reverse(), g.tabs.map(([t]) => t).slice(1)]) {
            if (o) tabOrder[g.id] = o; else delete tabOrder[g.id];
            const base = g.tabs.filter(([t]) => SECTIONS.some(s => s.id === t)), pos = id => { const i = o ? o.indexOf(id) : -1; return i < 0 ? 1e3 + base.findIndex(([t]) => t === id) : i; };
            same("tabsOf " + g.id, tabsOf(g), o ? [...base].sort((a, b) => pos(a[0]) - pos(b[0])) : base);
          }
          if (keep) tabOrder[g.id] = keep; else delete tabOrder[g.id];
        }
        // the unplaced settings' groups (list.js): Object.groupBy for the hand-written loop, on every setting
        const keys = Object.keys(PREF), name = k => (PREF[k].screenTitle || "Unplaced") + (PREF[k].subScreenTitle ? " › " + PREF[k].subScreenTitle : "");
        const old = {}; for (const k of keys) (old[name(k)] = old[name(k)] || []).push(k);
        const now = Object.groupBy(keys, name);
        same("groupBy keys", Object.keys(now), Object.keys(old)); same("groupBy groups", Object.values(now), Object.values(old));
        // the installed version's layout (app-pre.js): toSorted for slice().sort
        const cmpV = (a, b) => { const x = String(a).split(".").map(Number), y = String(b).split(".").map(Number); for (let i = 0; i < Math.max(x.length, y.length); i++) { const d = (x[i] || 0) - (y[i] || 0); if (d) return d; } return 0; };
        const vs = (CAT && CAT.youtubeVersions) || [];
        same("toSorted versions", vs.toSorted((a, b) => cmpV(b.version, a.version)), vs.slice().sort((a, b) => cmpV(b.version, a.version)));
        // the glass lenses (layout.js): Set difference and an iterator's map, on the page's elements
        const els = [...document.querySelectorAll("*")].slice(0, 400), a = new Set(els.filter((e, i) => i % 3)), b = new Set(els.filter((e, i) => i % 5));
        const oldDiff = []; a.forEach(e => { if (!b.has(e)) oldDiff.push(e); });
        same("Set difference", [...a.difference(b)].map(e => els.indexOf(e)), oldDiff.map(e => els.indexOf(e)));
        same("iterator map", [...new Set(a.values().map(e => e.tagName))], [...new Set([...a].map(e => e.tagName))]);
        return { bad, groups: GROUPS.length, keys: keys.length, versions: vs.length };
      });
      ok(r.keys > 100 && r.groups > 1, `setup: ${r.keys} settings, ${r.groups} groups`);
      ok(!r.bad.length, `the new code differs from the old: ${r.bad.join(", ")}`);
      ok(!errors.length, `page errors: ${errors.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "screen-bar-fades-in-once",
    report: "Dec 1 (tools/fuzz, phase 7): a card's screen opened and the menu was closed again right after (as a tab tap does): the top bar's parts faded in a second time, dropping back to nothing halfway",
    async run() {
      const { p, f, ctx, errors } = await open("appview.html", { touch: true });
      const xy = await f.evaluate(() => { const c = document.querySelector("#picker .pick"); const r = c.getBoundingClientRect(); return [r.left + r.width / 2, r.top + r.height / 2]; });
      const box = await (await f.frameElement()).boundingBox();
      await p.touchscreen.tap(box.x + xy[0], box.y + xy[1]); await sleep(60);
      const r = await f.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        const page = document.documentElement.classList.contains("menupage");
        const parts = [...document.querySelectorAll(".appbar .secpill, .appbar #btnReset, .appbar .seg")].filter(x => x.offsetWidth);
        const n0 = parts.map(x => x.getAnimations().length);
        setPicker(false); await wait(16);
        const n1 = parts.map(x => x.getAnimations().filter(a => a.playState === "running").length);
        return { page, n0, n1 };
      });
      ok(!r.page, "setup: the card's screen did not open");
      ok(r.n1.every(n => n <= 1), `the top bar's parts fade in more than once at a time (${r.n1.join(", ")})`);
      ok(!errors.length, `page errors: ${errors.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "ghost-leaves-with-one-fade",
    report: "Dec 1 (tools/fuzz, PC phase 7 check): a hidden part shown as a ghost for the selected row, and another row tapped right after: the ghost's fade-in kept running beside its fade-out, two motions of its opacity at once",
    async run() {
      const { p, ctx, errors } = await open();
      await p.evaluate(() => setPicker(false)); await sleep(900);
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        // a part hidden on the first screen; one is hidden for the check when Morphe's defaults hide none
        // (2.5.0-dev.8 made Hide Autoplay button Off by default)
        if (!document.querySelector("#stage .c.off[data-k]")) { const c = [...document.querySelectorAll("#stage .c[data-k]")].find(e => A[e.dataset.k]?.kind === "vis" && PREF[e.dataset.k]?.type === "boolean" && e.offsetWidth); if (c) { setPref(c.dataset.k, true); renderAll(); await wait(900); } }
        const el = document.querySelector("#stage .c.off[data-k]"); if (!el) return null;
        const k = el.dataset.k, op = a => { try { return a.effect.getKeyframes().some(f => "opacity" in f); } catch (e) { return false; } };
        ghost(k); await wait(40);
        const on = el.classList.contains("ghost");
        unghost(k); await wait(20);
        return { k, on, n: el.getAnimations().filter(a => a.playState === "running" && !(a instanceof CSSTransition) && op(a)).length };
      });
      ok(r, "setup: no hidden part on the first screen");
      ok(r.on, `setup: ${r.k} did not become a ghost`);
      ok(r.n <= 1, `${r.k}: ${r.n} motions of its opacity run at once while the ghost leaves`);
      ok(!errors.length, `page errors: ${errors.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "text-swap-runs-once-at-a-time",
    report: "Dec 1 (tools/fuzz, PC phase 7 check): the section label changed twice in quick succession (a group opened, Back, another card): its first fade-in ran on under the second, two motions of the same text at once",
    async run() {
      const { p, ctx, errors } = await open();
      const n = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        const el = $("secLabel"), was = el.textContent;
        el.textContent = was + " A"; textSwap(el, was); await wait(60);
        el.textContent = was + " B"; textSwap(el, was + " A"); await wait(16);
        return el.getAnimations().filter(a => a.playState === "running").length;
      });
      ok(n <= 1, `the section label runs ${n} fade-ins at once`);
      ok(!errors.length, `page errors: ${errors.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "switches-design-has-a-glass-look",
    report: "Dec 1 (Max, 0.1.23): the Switches settings design doesn't have a glass version (Morphe's switch, with its cross and tick icons, sat on the clear glass track); round 3: the glass effect was too weak to see",
    async run() {
      for (const page of ["index.html", "app/index.html"]) {
        const { p, ctx, errors } = await open(page);
        await p.evaluate(() => { localStorage.setItem(LS_STATE, JSON.stringify({ lv: 2, theme: "glass", design: "toggles" })); });
        await p.reload(); await sleep(1500);
        await p.evaluate(() => { setPicker(false); goToSetting("morphe_mute_video_button"); }); await sleep(900);
        // one switch on and one off, then each thumb's look
        const r = await p.evaluate(async () => {
          const wait = ms => new Promise(r => setTimeout(r, ms));
          const sws = () => [...document.querySelectorAll("#list .sw")];
          const off = sws().find(x => x.getAttribute("aria-checked") === "false" && x.getBoundingClientRect().top > $("scroller").getBoundingClientRect().top); // (one in view: those off the screen do not glide, Dec 24)
          // round 3 (Max, Dec 1: "effect insufficient, you can't see any effect happening"): the thumb travels as a lens
          // that swells past the track and settles back
          let swell = 1, moved = 0; const x0 = off && parseFloat(getComputedStyle(off, "::after").left);
          const cur = () => document.querySelector(`#list .sw[data-sw="${off.dataset.sw}"]`) || off; // (the list may be drawn again)
          if (off) { off.click(); const t0 = performance.now(); while (performance.now() - t0 < 700) { const a = getComputedStyle(cur(), "::after"), m = a.transform && a.transform !== "none" ? new DOMMatrixReadOnly(a.transform) : null; if (m) { swell = Math.max(swell, Math.hypot(m.a, m.b)); moved = Math.max(moved, Math.abs(m.e)); } await new Promise(r => requestAnimationFrame(r)); } }
          window.__swGlide = { swell, moved, x0, x1: off && parseFloat(getComputedStyle(cur(), "::after").left) };
          await wait(300);
          return sws().map(x => { const a = getComputedStyle(x, "::after"); return { on: x.getAttribute("aria-checked"), img: a.backgroundImage, w: parseFloat(a.width), h: parseFloat(a.height), rim: a.boxShadow }; });
        });
        ok(r.length > 2, `${page}: setup: no switches drawn in the Switches design (${r.length})`);
        ok(r.some(x => x.on === "true") && r.some(x => x.on === "false"), `${page}: setup: no switch on and off`);
        const g = await p.evaluate(() => window.__swGlide);
        ok(g.swell > 1.3, `${page}: the glass thumb did not swell into a lens as it moved: ${JSON.stringify(g)}`);
        ok(g.moved > 8, `${page}: the glass thumb did not travel itself: ${JSON.stringify(g)}`);
        for (const x of r) {
          ok(!/svg/.test(x.img), `${page}: a glass switch (${x.on === "true" ? "on" : "off"}) still shows Morphe's icon`);
          ok(/gradient/.test(x.img) && x.w > x.h && /inset/.test(x.rim), `${page}: a switch (${x.on === "true" ? "on" : "off"}) has no glass thumb: ${JSON.stringify(x)}`);
        }
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "menu-design-toggles-move-only-the-one-tapped",
    report: "Dec 4 (Max): in main menu, when switching \"settings\" or \"ui\" design in glass mode, both pills jump around/react when only one is interacted with",
    async run() {
      for (const page of ["index.html", "app/index.html"]) {
        const { p, ctx, errors } = await open(page);
        await p.evaluate(() => { localStorage.setItem(LS_STATE, JSON.stringify({ lv: 2, theme: "glass", design: "clean", grouped: true })); });
        await p.reload(); await sleep(1500);
        await p.evaluate(() => setPicker(true)); await sleep(900);
        for (const [tap, other] of [["design", "ui"], ["ui", "design"]]) {
          const xy = await p.evaluate(tap => {
            const b = [...document.querySelectorAll(`#pickGrid .seg3[data-seg="${tap}"] button`)].find(x => x.getAttribute("aria-checked") !== "true" && !x.getAttribute("aria-disabled") && x.dataset.ui !== "glass");
            b.scrollIntoView({ block: "center" }); const r = b.getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2];
          }, tap);
          await sleep(300);
          // watch the other toggle while the tapped one moves
          await p.evaluate(other => { window.__other = { glass: 0, glide: 0 }; const t0 = performance.now(); const tick = () => {
            const seg = document.querySelector(`#pickGrid .seg3[data-seg="${other}"]`);
            if (seg) { if ([...(window.liquidSessions || [])].some(s => s.box === seg)) window.__other.glass++; if (seg._glide || seg.querySelector(".glayer")) window.__other.glide++; }
            if (performance.now() - t0 < 1200) requestAnimationFrame(tick); }; requestAnimationFrame(tick); }, other);
          await p.mouse.move(xy[0], xy[1]); await p.mouse.down(); await sleep(60); await p.mouse.up(); await sleep(1300);
          await p.evaluate(() => { if ($("dlg").classList.contains("open")) closeDialog(); }); await sleep(500);
          const o = await p.evaluate(() => window.__other);
          ok(!o.glass && !o.glide, `${page}: tapping ${tap === "ui" ? "UI design" : "Settings design"} moved ${other === "ui" ? "UI design" : "Settings design"} too (${JSON.stringify(o)})`);
          if (tap === "ui") break; // (the editor left Glass)
        }
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "group-screens-toggle-taps-both-ways-on-one-line",
    report: "Dec 4 (Max): the \"group screens into tabs\" toggle is broken. I have to swipe to disable but not to enable. also, reduce the text size of this sentence dynamically so it always takes 1 line instead of 2",
    async run() {
      for (const page of ["index.html", "app/index.html"]) for (const theme of ["glass", "m3"]) for (const [w, h] of [[412, 896], [360, 740]]) {
        const { p, ctx, errors } = await open(page, { touch: true, viewport: { width: w, height: h } });
        await p.evaluate(t => { localStorage.setItem(LS_STATE, JSON.stringify({ lv: 2, theme: t, grouped: true })); localStorage.setItem(LS + "-tut-groups", "1"); }, theme);
        await p.reload(); await sleep(1500);
        await p.evaluate(() => setPicker(true)); await sleep(900);
        const lines = await p.evaluate(() => { const t = document.querySelector("#pickGrid [data-group-toggle] .tt"), rg = document.createRange(); rg.selectNodeContents(t.firstChild); return rg.getClientRects().length; });
        ok(lines === 1, `${page} ${theme} ${w}px: Group screens into tabs takes ${lines} lines`);
        const seen = [];
        for (let i = 0; i < 4; i++) {
          const xy = await p.evaluate(i => { const t = document.querySelector("#pickGrid [data-group-toggle] .lt7"); t.scrollIntoView({ block: "center" }); const r = t.getBoundingClientRect(); return [r.x + r.width * [.5, .25, .75, .5][i], r.y + r.height / 2]; }, i);
          await sleep(300);
          const before = await p.evaluate(() => grouped);
          await p.touchscreen.tap(xy[0], xy[1]); await sleep(1100);
          seen.push(`${before}->${await p.evaluate(() => grouped)}`);
        }
        ok(seen.every(x => x.split("->")[0] !== x.split("->")[1]), `${page} ${theme} ${w}px: a tap did not switch Group screens into tabs every time: ${seen.join(", ")}`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "menu-cards-follow-the-finger-when-held-and-keep-their-place",
    report: "Dec 4 (Max): press and hold on the card of the main menu (grouped or not) does not work properly/is broken. they snap unpredictably, don't follow finger correctly, stutter, etc. should be nice and smooth",
    async run() {
      for (const page of ["index.html", "app/index.html"]) for (const theme of ["glass", "m3"]) for (const grouped of [true, false]) {
        const { p, ctx, errors } = await open(page, { touch: true });
        await p.evaluate(([t, g]) => { localStorage.setItem(LS_STATE, JSON.stringify({ lv: 2, theme: t, grouped: g })); }, [theme, grouped]);
        await p.reload(); await sleep(1500);
        await p.evaluate(() => setPicker(true)); await sleep(1000);
        const cdp = await ctx.newCDPSession(p);
        const touch = (type, x, y) => cdp.send("Input.dispatchTouchEvent", { type, touchPoints: type === "touchEnd" ? [] : [{ x, y, id: 1 }] });
        const ids = () => p.evaluate(() => [...document.querySelectorAll("#pickGrid .pg.pvis .pick")].map(c => c.dataset.group || c.dataset.sec));
        const before = await ids(), tag = `${page} ${theme} ${grouped ? "groups" : "screens"}`;
        const [x0, y0, x1, y1] = await p.evaluate(() => { const cs = [...document.querySelectorAll("#pickGrid .pg.pvis .pick")]; const a = cs[0].getBoundingClientRect(), c = cs[3].getBoundingClientRect(); return [a.x + a.width / 2, a.y + a.height / 2, c.x + c.width / 2, c.y + c.height / 2]; });
        await touch("touchStart", x0, y0); await sleep(650);
        let worst = 0; const N = 24;
        for (let i = 1; i <= N; i++) {
          const x = x0 + (x1 - x0) * i / N, y = y0 + (y1 - y0) * i / N; await touch("touchMove", x, y); await sleep(34);
          const c = await p.evaluate(() => { const l = document.querySelector("#pickGrid .pick.lifted"); if (!l) return null; const r = l.getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; });
          ok(c, `${tag}: the card let go of the finger at step ${i}`);
          worst = Math.max(worst, Math.hypot(c[0] - x, c[1] - y));
        }
        ok(worst < 3, `${tag}: the held card was up to ${worst.toFixed(1)} px off the finger`);
        // let go: it settles into its slot without a jump back
        await p.evaluate(() => { const c = document.querySelector("#pickGrid .pick.lifted"); window.__settle = []; const t0 = performance.now(); const f = () => { const r = c.getBoundingClientRect(); window.__settle.push(Math.hypot(r.x, r.y)); if (performance.now() - t0 < 600) requestAnimationFrame(f); }; requestAnimationFrame(f); });
        await touch("touchEnd"); await sleep(800);
        const st = await p.evaluate(() => window.__settle), D = st.map((v, i) => i ? Math.abs(v - st[i - 1]) : 0);
        ok(Math.max(...D) < 40, `${tag}: the card jumped as it settled (${Math.max(...D).toFixed(0)} px in one frame)`);
        const after = await ids();
        ok(after[0] !== before[0], `${tag}: the card did not move to its new place: ${after.join(",")}`);
        await p.reload(); await sleep(1500); await p.evaluate(() => setPicker(true)); await sleep(1000);
        const kept = await ids();
        ok(JSON.stringify(kept) === JSON.stringify(after), `${tag}: the new order was not kept: ${kept.join(",")} vs ${after.join(",")}`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "editor-text-cannot-be-selected",
    report: "Dec 4 (Max): main menu allows text to be selectable by long press, this then a) breaks selection of things and b) when text is selected and you open a card, the selection handles show through in front of the card. c) it doesn't clear until you leave the redesign menu. text selection is to be forbidden",
    async run() {
      for (const page of ["index.html", "app/index.html"]) for (const grouped of [true, false]) {
        const { p, ctx, errors } = await open(page);
        await p.evaluate(g => { localStorage.setItem(LS_STATE, JSON.stringify({ lv: 2, theme: "glass", grouped: g })); }, grouped);
        await p.reload(); await sleep(1500);
        await p.evaluate(() => setPicker(true)); await sleep(1000);
        // a double click selects a word wherever selecting is allowed (a long press does the same on a phone)
        const spots = await p.evaluate(() => [...document.querySelectorAll("#pickGrid .gc-t, #pickGrid .pt, #pickGrid .themerow .tt, #pickGrid .gc-tabs > span")].filter(e => e.offsetWidth).slice(0, 4).map(e => { const r = document.createRange(); r.selectNodeContents(e.firstChild || e); const q = r.getClientRects()[0] || e.getBoundingClientRect(); return [q.x + Math.min(12, q.width / 2), q.y + q.height / 2, e.textContent.trim().slice(0, 20)]; }));
        ok(spots.length, `${page}: setup: no menu text found`);
        for (const [x, y, t] of spots) {
          await p.evaluate(() => getSelection().removeAllRanges());
          await p.mouse.dblclick(x, y); await sleep(150);
          const sel = await p.evaluate(() => getSelection().toString());
          ok(!sel.trim(), `${page} ${grouped ? "groups" : "screens"}: "${t}" in the main menu could be selected ("${sel}")`);
          await p.evaluate(() => { if (!pickerOpen) setPicker(true); }); await sleep(700);
        }
        // the settings list and its cards: nothing selectable either (fields excepted)
        const free = await p.evaluate(async () => { setPicker(false); await new Promise(r => setTimeout(r, 900));
          return [...document.querySelectorAll("#phone *")].filter(e => e.offsetWidth && [...e.childNodes].some(n => n.nodeType === 3 && n.textContent.trim()) && !e.closest("input, textarea, #json") && getComputedStyle(e).userSelect !== "none").slice(0, 5).map(e => e.className || e.tagName); });
        ok(!free.length, `${page}: text that can still be selected: ${free.join(", ")}`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "two-list-designs-morphe-is-the-switches-one",
    report: "Dec 4 (Max): list design \"morphe\" is to be scrapped/removed along with it's code. \"Switches\" is changed to \"Morphe\" in just name/title. Make sure the toggle in main menu does not change it's lenght, for symmetry",
    async run() {
      for (const page of ["index.html", "app/index.html"]) for (const theme of ["glass", "yt"]) {
        const { p, ctx, errors } = await open(page);
        await p.evaluate(() => ext.booted); // (a page still starting on a slow machine saves over the state below)
        await p.evaluate(t => { localStorage.setItem(LS_STATE, JSON.stringify({ lv: 2, theme: t, design: "classic", grouped: true })); }, theme);
        await p.reload(); await p.evaluate(() => ext.booted); await sleep(1500); // (until the page has started its design is the default, Clean: read too early on a slow machine)
        await p.evaluate(() => setPicker(true)); await sleep(900);
        const r = await p.evaluate(() => {
          const de = document.querySelector('#pickGrid .seg3[data-seg="design"]'), ui = document.querySelector('#pickGrid .seg3[data-seg="ui"]');
          const bs = [...de.querySelectorAll("button")];
          // the length the toggle had with its three choices, laid out the same way
          const ghost = de.cloneNode(true); ghost.style.cssText = "position:absolute;visibility:hidden;width:auto"; ghost.innerHTML = ["Morphe", "Switches", "Clean"].map(t => `<button>${t}</button>`).join(""); de.after(ghost); const three = ghost.offsetWidth; ghost.remove();
          return { design, names: bs.map(b => b.textContent.trim()), ids: bs.map(b => b.dataset.design), w: de.offsetWidth, uiw: ui.offsetWidth, three, halves: bs.map(b => b.offsetWidth), chips: document.querySelectorAll("#list .state").length };
        });
        ok(r.design === "toggles", `${page} ${theme}: a saved press-and-hold design did not open as the switch design (${r.design})`);
        ok(JSON.stringify(r.names) === '["Morphe","Clean"]' && JSON.stringify(r.ids) === '["toggles","clean"]', `${page} ${theme}: Settings design offers ${r.names} (${r.ids})`);
        ok(Math.abs(r.w - r.uiw) <= 1 && Math.abs(r.w - r.three) <= 1, `${page} ${theme}: Settings design is ${r.w} px long, UI design ${r.uiw}, with three choices it was ${r.three}`);
        ok(Math.abs(r.halves[0] - r.halves[1]) <= 1, `${page} ${theme}: the two choices aren't even halves (${r.halves})`);
        ok(!r.chips, `${page} ${theme}: ${r.chips} Shown / Hidden chips are still drawn`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "glass-unlock-is-glass-not-grey",
    report: "Dec 1 (Max, 0.1.23): in Glass, the unlocking animation should have the glass effect instead of grey (Submitter name under Add report entry to video menu)",
    async run() {
      for (const page of ["index.html", "app/index.html"]) {
        const { p, ctx, errors } = await open(page);
        await p.evaluate(() => { localStorage.setItem(LS_STATE, JSON.stringify({ lv: 2, theme: "glass", design: "clean" })); });
        await p.reload(); await sleep(1500);
        await p.evaluate(() => { setPicker(false); goToSetting("morphe_aislist_submit_username"); }); await sleep(900);
        const r = await p.evaluate(() => {
          const lk = document.querySelector('[data-row="morphe_aislist_submit_username"] .lk7');
          if (!lk) return null;
          const s = getComputedStyle(lk.classList.contains("go") ? lk.querySelector(".lkh") : lk);
          return { img: s.backgroundImage, rim: s.boxShadow, bg: s.backgroundColor };
        });
        ok(r, `${page}: setup: Submitter name has no lock while its parent is off`);
        ok(/gradient/.test(r.img) && /inset/.test(r.rim), `${page}: the glass lock is still a flat grey cover: ${JSON.stringify(r)}`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "card-side-gaps-and-sub-setting-indent-halved",
    report: "Dec 1 (Max, 0.1.23): for all list settings, reduce the left and right settings pill borders by half; sub-settings' shift to the right from the parent setting reduced by half",
    async run() {
      for (const theme of ["glass", "m3"]) {
        const { p, ctx, errors } = await open("app/index.html");
        await p.evaluate(t => { localStorage.setItem(LS_STATE, JSON.stringify({ lv: 2, theme: t, design: "clean" })); }, theme);
        await p.reload(); await sleep(1500);
        await p.evaluate(() => { setPicker(false); goToSetting("morphe_aislist_submit_username"); }); await sleep(900);
        const r = await p.evaluate(() => {
          const g = document.querySelector("#list .group"), kid = document.querySelector('.kids [data-row="morphe_aislist_submit_username"]') || document.querySelector(".kids .row");
          const lr = document.getElementById("list").getBoundingClientRect(), gr = g.getBoundingClientRect();
          return { left: gr.left - lr.left, right: lr.right - gr.right, pad: kid ? parseFloat(getComputedStyle(kid).paddingLeft) : null };
        });
        ok(r.left <= 7 && r.right <= 7, `${theme}: cards still sit ${r.left}/${r.right}px from the list's sides (want about half of 10-12)`);
        ok(r.pad !== null && r.pad <= 26, `${theme}: a sub-setting is still indented ${r.pad}px (was 34, want half the shift)`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "a-setting-spawns-under-the-setting-that-unlocks-it",
    report: "Dec 1 (Max, 0.1.23): DeepL API key should spawn under Translation provider, the setting it depends on (it sat under Translate live chat)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); goToSetting("morphe_live_chat_translate_provider"); }); await sleep(900);
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        setPref("morphe_live_chat_translate", true); setPref("morphe_live_chat_translate_provider", "DEEPL"); renderList(); await wait(700);
        const rows = [...document.querySelectorAll("#list [data-row]")].map(x => x.dataset.row);
        return { up: DIRECT_PARENT.morphe_live_chat_translate_deepl_api_key, after: rows[rows.indexOf("morphe_live_chat_translate_deepl_api_key") - 1] };
      });
      ok(r.up === "morphe_live_chat_translate_provider", `DeepL API key hangs under ${r.up}, not Translation provider`);
      ok(r.after === "morphe_live_chat_translate_provider", `DeepL API key is drawn after ${r.after}, not right under Translation provider`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "search-shows-the-designs-own-titles",
    report: "Dec 1 (Max, 0.1.23): searching \"compact banners\" showed \"Hide compact banners\"; the Clean design should show its own titles and descriptions, Morphe's titles only in the Switches and Morphe designs",
    async run() {
      for (const [design, want] of [["clean", "Compact banners"], ["toggles", "Hide compact banners"], ["classic", "Hide compact banners"]]) {
        const { p, ctx, errors } = await open("app/index.html");
        await p.evaluate(d => { localStorage.setItem(LS_STATE, JSON.stringify({ lv: 2, theme: "glass", design: d })); }, design);
        await p.reload(); await sleep(1500);
        const r = await p.evaluate(async () => {
          const wait = ms => new Promise(r => setTimeout(r, ms));
          setSearch(true); await wait(200); const q = document.getElementById("q"); q.value = "compact banners"; q.dispatchEvent(new Event("input")); await wait(300);
          const hit = document.querySelector('#list [data-res="morphe_hide_compact_banner"]');
          return hit ? { t: hit.querySelector(".ttl").textContent.trim(), s: hit.querySelector(".sum")?.textContent || "", row: summaryFor("morphe_hide_compact_banner") } : null;
        });
        ok(r, `${design}: setup: no result for Compact banners`);
        ok(r.t === want, `${design}: the result reads "${r.t}", not "${want}"`);
        ok(r.s === r.row, `${design}: the result's description differs from its row's: ${JSON.stringify(r)}`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "dropdown-popup-grows-from-its-pill",
    report: "Dec 1 (Max, 0.1.23): the Post translation language popup spawns from the bottom of the screen instead of from the dropdown pill",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { touch: true });
      const k = "morphe_post_translate_language", sel = `#list [data-row="${k}"] [data-selbtn]`;
      await p.evaluate(k => { setPicker(false); setPref("morphe_post_translate", true); goToSetting(k); }, k); await sleep(1200);
      // the pill low on the screen, where the popup's first frame showed most
      await p.evaluate(s => { const b = document.querySelector(s); b.scrollIntoView({ block: "center" }); const sc = document.getElementById("scroller"); sc.scrollTop -= 780 - b.getBoundingClientRect().top; }, sel); await sleep(500);
      const bb = await p.locator(sel).boundingBox();
      await p.touchscreen.tap(bb.x + bb.width / 2, bb.y + bb.height / 2);
      const r = await p.evaluate(() => {
        const box = document.getElementById("dlgBox"), a = box.getAnimations()[0]; if (!a) return null;
        a.pause(); a.currentTime = 0; const q = box.getBoundingClientRect(); return { cy: q.top + q.height / 2, h: q.height };
      });
      ok(r, "setup: the popup has no opening motion");
      const pc = bb.y + bb.height / 2;
      ok(Math.abs(r.cy - pc) < 20, `the popup starts ${Math.round(r.cy - pc)}px from the pill's middle`);
      ok(r.h <= bb.height * 3.5, `the popup starts ${Math.round(r.h)}px tall around a ${Math.round(bb.height)}px pill (reads as rising from the bottom)`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "keyword-filter-works-and-is-animated",
    report: "Dec 1 (Max, 0.1.23): the Keyword filter section in Home has no animations; Comments by keywords and its setting appear broken (Keywords to hide hung under Comments by keywords alone); Match whole words showed its description's HTML and had no toggle",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); goToSetting("morphe_hide_keyword_content_home"); }); await sleep(900);
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        const K = "morphe_hide_keyword_content_", ks = ["home", "subscriptions", "search", "comments", "phrases", "about_whole_words"].map(x => K + x);
        const stories = ks.filter(k => !SCN[k]);
        // (the App view unlocks when Morphe answers, after the switch's glide, as on the phone)
        setPref(K + "home", true); setPref(K + "comments", false); renderList(); await wait(1000);
        const kw = document.querySelector(`[data-row="${K}phrases"]`);
        const ww = () => document.querySelector(`[data-row="${K}about_whole_words"]`);
        const sum = ww().querySelector(".sum").innerHTML;
        setPref(K + "phrases", "cats\nai"); renderList(); await wait(300);
        ww().querySelector("[data-sw]").click(); await wait(500);
        const quoted = V(K + "phrases"), on = ww().querySelector("[data-sw]").getAttribute("aria-checked");
        return { stories, nested: DIRECT_PARENT[K + "phrases"] || null, kwLocked: kw ? kw.classList.contains("dis") : "missing", sum, quoted, on };
      });
      ok(!r.stories.length, `no story for ${r.stories.join(", ")}`);
      ok(!r.nested, `Keywords to hide still hangs under ${r.nested}`);
      ok(r.kwLocked === false, `Keywords to hide stays locked with Home videos by keywords on (${r.kwLocked})`);
      ok(!/&lt;|<br/.test(r.sum) && /<b>/.test(r.sum), `Match whole words' description is drawn wrong: ${r.sum.slice(0, 120)}`);
      ok(r.quoted === '"cats"\n"ai"' && r.on === "true", `Match whole words' toggle did not put the keywords in quotes: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "flying-comment-and-chat-stories-as-asked-dec1",
    report: "Dec 1 (Max, 0.1.23): Translation style had no animation, it only flashed the preview; Comments that would overlap was animated wrong (dropped comments flew as ghosts); Max comment length and the three portrait sliders restarted at every step instead of changing live; Max refresh rate stuttered the preview though nothing can be shown",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); setPref("morphe_niconico_comments", true); setPref("morphe_live_chat_translate", true); goToSetting("morphe_niconico_comments_hide_crowded"); }); await sleep(900);
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), out = {};
        out.style = !!SCN.morphe_live_chat_translate_style;
        // overlap: On draws only one comment a lane, Off draws more comments than lanes
        let k = "morphe_niconico_comments_hide_crowded"; select(k); playScenario(k); await wait(1300);
        const sides = [...document.querySelectorAll("#canvas .dl7")].map(c => ({ on: c.querySelector("span").textContent, n: c.querySelectorAll(".nc7").length, faint: [...c.querySelectorAll(".nc7")].filter(e => /opacity/.test(e.style.cssText)).length }));
        out.crowd = sides;
        // a slider step: the comments keep flying from where they are
        for (k of ["morphe_niconico_comments_max_length", "morphe_niconico_comments_portrait_font_size", "morphe_niconico_comments_portrait_travel_duration", "morphe_niconico_comments_portrait_display_area"]) {
          select(k); playScenario(k); await wait(1100);
          const t = () => [...document.querySelectorAll("#canvas .nc7")].map(e => e.getAnimations()[0]?.currentTime || 0);
          const a = Math.max(...t()); const was = V(k); setPref(k, was + (k.includes("area") ? -20 : 2)); liveScenario(k, was); await wait(60);
          out[k] = { before: Math.round(a), after: Math.round(Math.max(...t())) };
        }
        // Max refresh rate: its wheel steps redraw no preview
        k = "morphe_niconico_comments_max_refresh_rate"; stopScenario(); select(k); await wait(300);
        const st = document.getElementById("stage"); let muts = 0; const mo = new MutationObserver(m => { muts += m.length; }); mo.observe(st, { childList: true, subtree: true });
        const src = document.querySelector(`[data-row="${k}"] .wsrc`) || document.querySelector(`[data-set="${k}"]`);
        if (src) { src.dataset.before = JSON.stringify(V(k)); src.value = 60; src.dispatchEvent(new Event("input", { bubbles: true })); src.value = 90; src.dispatchEvent(new Event("input", { bubbles: true })); }
        await wait(200); mo.disconnect(); out.refresh = { src: !!src, muts };
        return out;
      });
      ok(r.style, "Translation style has no story");
      const on = r.crowd.find(s => s.on === "Hide"), off = r.crowd.find(s => s.on === "Show");
      ok(on && off, `setup: overlap sides ${JSON.stringify(r.crowd)}`);
      ok(off.n > on.n && on.faint === 0, `Comments that would overlap: dropped comments still drawn or none overlap: ${JSON.stringify(r.crowd)}`);
      for (const k of Object.keys(r).filter(x => x.startsWith("morphe_"))) ok(r[k].after >= r[k].before, `${k}: the comments started over at a slider step (${r[k].before} -> ${r[k].after} ms into their flight)`);
      ok(r.refresh.src && r.refresh.muts === 0, `Max refresh rate's wheel redrew the preview (${JSON.stringify(r.refresh)})`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "live-avatar-story-presses-the-avatar",
    report: "Dec 1 (Max, 0.1.23): Open channel from live avatar: the animation is not pressing the avatar",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); goToSetting("morphe_open_channel_of_live_avatar"); }); await sleep(900);
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), k = "morphe_open_channel_of_live_avatar";
        select(k); playScenario(k); await wait(560);
        return [...document.querySelectorAll("#canvas .dl7")].map(c => {
          const f = c.querySelector(".finger, #scFinger"), av = c.querySelector(".th7")?.nextElementSibling?.firstElementChild;
          if (!f || !av) return null; const a = f.getBoundingClientRect(), b = av.getBoundingClientRect();
          return { dx: Math.round(a.left + a.width / 2 - (b.left + b.width / 2)), dy: Math.round(a.top + a.height / 2 - (b.top + b.height / 2)), w: b.width };
        });
      });
      ok(r.length === 2 && r.every(Boolean), `setup: no finger or avatar in the story: ${JSON.stringify(r)}`);
      for (const s of r) ok(Math.abs(s.dx) <= s.w && Math.abs(s.dy) <= s.w, `the finger presses ${s.dx}, ${s.dy} px off the avatar's middle`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "feed-playback-and-queue-swap-stories",
    report: "Dec 1 (Max, 0.1.23): Playback in feeds sat in \"Tapping a video\" though tapping opens the video, and its animation was confusing; Swap thumbnail queue actions had no animation",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); setPref("morphe_native_queue_thumbnail_button", true); goToSetting("morphe_playback_in_feeds"); }); await sleep(900);
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        const head = [...document.querySelectorAll("#list .subhead")].find(h => { let n = h.nextElementSibling; while (n && !n.classList.contains("subhead")) { if (n.querySelector?.('[data-row="morphe_playback_in_feeds"]') || n.dataset?.row === "morphe_playback_in_feeds") return true; n = n.nextElementSibling; } return false; });
        let k = "morphe_playback_in_feeds"; setPref(k, 1); select(k); playScenario(k, 2); await wait(1600);
        const moved = [...document.querySelectorAll("#canvas .fd7")].map(e => e.style.transform);
        k = "morphe_native_queue_thumbnail_swap_actions"; select(k); playScenario(k); await wait(1000);
        // (round 5, Max: "check morphe code": Morphe's snackbar says "Added to queue" for both actions, so the queue under
        // the feed shows what each one did)
        const q = () => [...document.querySelectorAll("#canvas .dl7")].map(c => [...c.querySelectorAll(".ql7 .qr7")].map(e => e.textContent.replace("▶", "").trim().split(" ")[0]).join(","));
        const toasts = q();
        // (round 4, Max: "the animation is incomplete as it has 2 actions": the hold follows the tap)
        await wait(3200 * scStretch - 1000);
        const held = q();
        return { group: head?.textContent || null, moved, toasts, held };
      });
      ok(r.group && !/Tapping/.test(r.group), `Playback in feeds is under "${r.group}"`);
      ok(r.moved.length === 2 && r.moved.every(t => /translateY\(-/.test(t)), `Playback in feeds: the feed is not scrolled in its story: ${JSON.stringify(r.moved)}`);
      ok(r.toasts.length === 2 && r.toasts[0] && r.toasts[1] && r.toasts[0] !== r.toasts[1], `Swap thumbnail queue actions: a tap does the same on both sides: ${JSON.stringify(r.toasts)}`);
      ok(r.held.length === 2 && r.held.every((t, i) => t && t !== r.toasts[i]) && r.held[0] !== r.held[1], `Swap thumbnail queue actions: the hold is not shown after the tap: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "home-screen-previews-share-one-home-screen",
    report: "Dec 1 (Max, 0.1.23): Background play showed \"Home screen\" on a plain box; the home screen of Autoplay in background is to be used in every home screen preview",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); goToSetting("morphe_shorts_disable_background_playback"); }); await sleep(900);
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), out = {};
        for (const k of ["morphe_shorts_autoplay_background", "morphe_shorts_disable_background_playback", "morphe_splash_screen_style"]) {
          select(k); playScenario(k); await wait(1500);
          const devs = [...document.querySelectorAll("#canvas .dev:not(.pt7)")];
          out[k] = devs.map(d => ({ widget: /Mon, Nov 30/.test(d.textContent), plain: /Home screen/.test(d.textContent) }));
        }
        return out;
      });
      for (const [k, devs] of Object.entries(r)) {
        ok(devs.length > 0, `${k}: setup: no phone drawn`);
        for (const d of devs) ok(d.widget && !d.plain, `${k}: a phone without the shared home screen: ${JSON.stringify(d)}`);
      }
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "channel-whitelist-takes-a-link-and-fullscreen-ad-outline",
    report: "Dec 1 (Max, 0.1.23): Channel ad whitelist (Ads) had no way to add to the whitelist; Fullscreen ads' red outline needed improving (it ran round the text in the ad's middle)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); goToSetting("morphe_ads_channel_whitelist"); }); await sleep(900);
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), k = "morphe_ads_channel_whitelist";
        const field = !!document.querySelector(`[data-row="${k}"] input.lin`);
        const e1 = listAdd(k, "https://www.youtube.com/channel/UCabcdefghijklmnopqrstuv?si=x"); await wait(400);
        const e2 = listAdd(k, "hello"); await wait(200);
        const v = V(k);
        const f = "morphe_hide_fullscreen_ads"; select(f); playScenario(f); await wait(450);
        const marked = [...document.querySelectorAll("#canvas .mark7")].map(e => { const d = e.closest(".dev").getBoundingClientRect(), r = e.getBoundingClientRect(), own = getComputedStyle(e).outlineStyle; return { cover: r.width / d.width, own }; });
        return { field, e1, e2, v, marked };
      });
      ok(r.field, "Channel ad whitelist has no field to add a channel");
      ok(r.e1 === null && r.v === '[{"id":"UCabcdefghijklmnopqrstuv","name":""}]', `a pasted channel link was not added as Morphe stores it: ${JSON.stringify(r)}`);
      ok(typeof r.e2 === "string", "a text without a channel ID was added");
      ok(r.marked.length > 0 && r.marked.every(m => m.cover > .85 && m.own === "dashed"), `Fullscreen ads: the red outline is not round the whole ad: ${JSON.stringify(r.marked)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "menu-bar-keeps-search-on-screen-with-large-text",
    report: "Dec 1 (Max, phone): on the main menu the search button was pushed off the screen to the right (Reset order and Disable redesign too wide with the phone's text); Disable redesign is now just Disable",
    async run() {
      for (const page of ["app/index.html", "index.html"]) {
        const { p, ctx, errors } = await open(page, { viewport: { width: 360, height: 780 } });
        const r = await p.evaluate(async () => {
          const wait = ms => new Promise(r => setTimeout(r, ms));
          setPicker(true); await wait(800);
          document.documentElement.style.setProperty("--tx", "1.5"); await wait(300); // the phone's larger text
          const s = document.getElementById("btnSearch").getBoundingClientRect(), bar = document.querySelector(".appbar").getBoundingClientRect();
          return { right: Math.round(s.right), w: Math.round(s.width), edge: Math.round(Math.min(innerWidth, bar.right)), off: document.querySelector("#barOff .ofl")?.textContent };
        });
        ok(r.off === "Disable", `${page}: the menu bar's button reads "${r.off}"`);
        ok(r.right <= r.edge && r.w >= 36, `${page}: search is pushed off the bar with large text (right ${r.right} of ${r.edge}, ${r.w}px wide)`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "top-bar-parts-take-turns-on-back",
    report: "Dec 1 (Max, 0.1.23): top bar animation is broken when leaving a card back to main menu (the emulator, recorded: Disable redesign faded in over the half-faded screen pill, Reset order over Original / Morphe, three labels stacked for 5 frames)",
    async run() {
      for (const mode of ["swipe", "key", "arrow"]) {
        const { p, ctx, errors } = await open("app/index.html", { touch: true });
        const gid = await p.evaluate(() => groupOf("player").id);
        await p.locator(`#pickGrid [data-group="${gid}"]`).tap(); await sleep(1200);
        const r = await p.evaluate(async mode => {
          const wait = ms => new Promise(r => setTimeout(r, ms));
          const op = s => { const e = document.querySelector(s); return e && e.offsetWidth && getComputedStyle(e).display !== "none" ? +getComputedStyle(e).opacity : 0; };
          const olds = [".appbar .secpill", "#btnReset", ".appbar .seg"], fresh = ["#barOrd", "#barOff"];
          const both = []; let frames = 0, run = true;
          const loop = () => { if (!run) return; frames++; const o = Math.max(...olds.map(op)), n = Math.max(...fresh.map(op)); if (o > .04 && n > .04) both.push(`${o.toFixed(2)}/${n.toFixed(2)}`); requestAnimationFrame(loop); }; loop();
          if (mode === "swipe") { morpheBackStart(0, 4); for (let x = 20; x < 260; x += 30) { morpheBackProgress(0, x); await wait(16); } morpheBack(); }
          else if (mode === "key") { morpheBackStart(2, 0); await wait(30); morpheBack(); }
          else document.querySelector("#btnBack").click();
          await wait(900); run = false;
          return { both, frames, menu: document.documentElement.classList.contains("menupage") };
        }, mode);
        ok(r.menu, `${mode}: setup: Back did not end on the menu`);
        ok(r.frames > 20, `${mode}: setup: only ${r.frames} frames sampled`);
        ok(!r.both.length, `${mode}: the screen's top bar parts and the menu's were drawn together in ${r.both.length} frames (old/new opacity: ${r.both.slice(0, 4).join(", ")})`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "card-open-does-no-glass-or-menu-work-while-it-grows",
    report: "Dec 3 (Max): card opens still hitch, most of all in and out of App on its Snackbar tab, more after other cards were opened in between (headless, CPU / 4: the glass was dealt in the middle of the growth, 20 to 60 ms, and the unseen menu was drawn whole again after every open, 55 to 70 ms plus 26 ms fitting it, often as Back began)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { uiPick("glass"); setGlassForce(2); lastTab.g_app = "snackbar"; }); await sleep(900);
      const bad = [];
      for (const g of ["g_app", "g_feed", "g_player", "g_app", "g_watch", "g_app"]) {
        if (!(await p.evaluate(() => pickerOpen))) { await p.evaluate(() => setPicker(true)); await sleep(1300); }
        await p.evaluate(() => {
          const ed = document.querySelector(".editor"), real = liquidSync, grid = $("pickGrid"); window.__w = { mid: 0, menu: 0 };
          window.liquidSync = (...a) => { const gr = ed._grow; if (gr && gr.playState === "running") window.__w.mid++; return real(...a); }; window.__real = real;
          window.__mo = new MutationObserver(l => { if (l.some(m => m.type === "childList")) window.__w.menu++; }); window.__mo.observe(grid, { childList: true });
        });
        await p.locator(`#pickGrid [data-group="${g}"]`).tap(); await sleep(2600); // the growth, then the quiet time the menu used to be drawn in
        const w = await p.evaluate(() => { window.liquidSync = window.__real; window.__mo.disconnect(); return window.__w; });
        if (w.mid) bad.push(`${g}: the glass was dealt ${w.mid} times while the screen grew`);
        if (w.menu) bad.push(`${g}: the unseen menu was drawn again after the open (only its current card changed)`);
        await p.evaluate(() => morpheBack()); await sleep(1300);
      }
      ok(!bad.length, bad.join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "growing-screen-shows-no-round-corners-at-the-page-edges",
    report: "Dec 3 (Max): the top two corners of the live preview flash twice or so, right next to where the window is rounded at the top (the emulator, recorded: the soft spring takes the growing screen past the page and back, so its round corners came into view twice at the top bar, and after the menu was put away they showed the black page under it; squared corners, no flash)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { uiPick("glass"); lastTab.g_app = "snackbar"; }); await sleep(900);
      const bad = [];
      for (const g of ["g_app", "g_feed", "g_player", "g_app"]) {
        if (!(await p.evaluate(() => pickerOpen))) { await p.evaluate(() => setPicker(true)); await sleep(1300); }
        await p.evaluate(() => {
          const ed = document.querySelector(".editor"), w = window.__cw = { full: 0, grown: 0, seen: 0 }; let b0 = null;
          const f = () => { const a = ed._grow; if (a) { w.seen++; if (!b0) b0 = { w: ed.offsetWidth }; const r = ed.getBoundingClientRect(), round = parseFloat(getComputedStyle(ed).borderTopLeftRadius) > 0;
            if (round && r.width >= b0.w - 1) w.full++; if (round && document.documentElement.classList.contains("grown")) w.grown++; }
            if (a || !w.seen) requestAnimationFrame(f); };
          requestAnimationFrame(f);
        });
        await p.locator(`#pickGrid [data-group="${g}"]`).tap(); await sleep(1300);
        const w = await p.evaluate(() => window.__cw);
        if (!w.seen) bad.push(`${g}: no growth seen`);
        if (w.full) bad.push(`${g}: the screen kept its round corners for ${w.full} frames at the page's full width`);
        if (w.grown) bad.push(`${g}: the screen kept its round corners for ${w.grown} frames after the menu behind it was put away`);
        await p.evaluate(() => morpheBack()); await sleep(1300);
      }
      ok(!bad.length, bad.join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "card-growth-scales-evenly-and-stretches-nothing",
    report: "Dec 3 (Max): card opens still hitch, most of all App on its Snackbar tab after other cards; the emulator: the long frames were GPU work, and the same App screen made 2.5 times more GPU images on a later open (headless: the content stretched back by up to twice its size, #scroller scaleY, made the WebView draw it again at new sizes all through the growth, about twice the raster work)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { uiPick("glass"); lastTab.g_app = "snackbar"; }); await sleep(900);
      const bad = [];
      for (const g of ["g_app", "g_feed", "g_player"]) {
        if (!(await p.evaluate(() => pickerOpen))) { await p.evaluate(() => setPicker(true)); await sleep(1300); }
        await p.locator(`#pickGrid [data-group="${g}"]`).tap(); await sleep(60);
        const r = await p.evaluate(() => {
          const ed = document.querySelector(".editor"), a = ed._grow; if (!a) return null;
          const out = [];
          for (const x of document.getAnimations()) { const t = x.effect?.target; if (!t || !(t === ed || ed.contains(t))) continue; if (x.playState !== "running" && x.playState !== "paused") continue;
            for (const k of x.effect.getKeyframes()) { const tf = String(k.transform || "");
              // a scale on one axis, or two different scales, stretches what it moves
              for (const m of tf.matchAll(/scale([XYZ]?)\(([^)]*)\)/g)) { const v = m[2].split(",").map(parseFloat);
                if (m[1] && Math.abs(v[0] - 1) > .001 || v.length > 1 && Math.abs(v[0] - v[1]) > .001) out.push(`${t.id || t.className}: ${m[0]}`); } } }
          return out;
        });
        if (!r) bad.push(`${g}: no growth`); else if (r.length) bad.push(`${g}: the growth stretches ${[...new Set(r)].slice(0, 2).join(", ")}`);
        await sleep(1000); await p.evaluate(() => morpheBack()); await sleep(1300);
      }
      ok(!bad.length, bad.join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "card-open-draws-its-screen-once-while-it-grows",
    report: "Dec 3 (Max): \"229 drawings per open sounds extreme ... animation/smoothness has priority, other things can load immediately after it ends\" (headless: a new screen's open sub-options unfolded from nothing while the card grew, the list changing height at every frame, Watch page 1900 to 3600 px, and the list below the first screen was drawn too)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { uiPick("glass"); lastTab.g_app = "snackbar"; }); await sleep(900);
      const bad = [];
      for (const g of ["g_app", "g_watch", "g_player", "g_feed"]) {
        if (!(await p.evaluate(() => pickerOpen))) { await p.evaluate(() => setPicker(true)); await sleep(1300); }
        await p.evaluate(() => {
          const ed = document.querySelector(".editor"), w = window.__dw = { hs: new Set(), moving: new Set(), shownBelow: 0, frames: 0, later: 0 }; let seen = false;
          const f = () => { const a = ed._grow; if (a && a.playState === "running") { seen = true; w.frames++; w.hs.add($("content").offsetHeight);
              for (const x of document.getAnimations()) { const t = x.effect?.target; if (t && $("list").contains(t) && x.playState === "running") w.moving.add((t.className || t.tagName) + ":" + (x.transitionProperty || x.animationName || "animation")); }
              const lim = $("scroller").clientHeight, ct = $("content");
              for (const el of $("list").querySelectorAll(":scope > *, :scope > .group > *")) { const pos = layoutPos(el, ct); if (pos && el.offsetHeight && pos.y >= lim && getComputedStyle(el).visibility !== "hidden") w.shownBelow++; } }
            if (!seen || a) requestAnimationFrame(f); else w.later = document.querySelectorAll("#list .growlater").length; };
          requestAnimationFrame(f);
        });
        await p.locator(`#pickGrid [data-group="${g}"]`).tap(); await sleep(1300);
        const w = await p.evaluate(() => ({ ...window.__dw, hs: [...window.__dw.hs], moving: [...window.__dw.moving] }));
        if (!w.frames) { bad.push(`${g}: no growth seen`); }
        else {
          if (w.hs.length > 1) bad.push(`${g}: the screen changed height ${w.hs.length - 1} times while it grew (${Math.min(...w.hs)} to ${Math.max(...w.hs)} px)`);
          if (w.moving.length) bad.push(`${g}: parts of the list moved while it grew: ${w.moving.slice(0, 3).join(", ")}`);
          if (w.shownBelow) bad.push(`${g}: parts of the list below the screen were drawn while it grew (${w.shownBelow} part-frames)`);
          if (w.later) bad.push(`${g}: ${w.later} parts of the list stayed hidden after the growth`);
        }
        await p.evaluate(() => morpheBack()); await sleep(1300);
      }
      ok(!bad.length, bad.join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "card-tap-lays-out-only-the-first-page-of-its-screen",
    report: "Dec 3 (Max): \"I don't understand why there are dropped frames at all. you see it even at low-end normal speed\" (the tap drew and laid out the whole new screen, several times, before the growth's first frame: Feed about 1 s of script and layout at a quarter of the speed, whatever the opening level)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { uiPick("glass"); lastTab.g_app = "snackbar"; }); await sleep(900);
      const bad = [];
      const fits = () => p.evaluate(() => { const L = $("list"); return [...L.querySelectorAll(".ctl.optgrid, .ctl.lst")].map(x => x.style.gridTemplateColumns + "|" + x.className).join(";") + "#" + L.querySelectorAll(".sum.long").length + "#" + L.querySelectorAll(".ovf").length + "#" + L.querySelectorAll(".one").length; });
      // a new screen each time (Feed, Player, App), then the screen shown last again (it is not drawn again)
      for (const g of ["g_feed", "g_player", "g_app", "g_feed", "g_feed"]) {
        if (!(await p.evaluate(() => pickerOpen))) { await p.evaluate(() => setPicker(true)); await sleep(1300); }
        await p.evaluate(() => { window.__lo = null; const f = () => { const a = document.querySelector(".editor")._grow; if (!a) return requestAnimationFrame(f);
          const lim = $("scroller").clientHeight, ct = $("content"); let below = 0, parts = 0;
          for (const el of $("list").querySelectorAll(":scope > *, :scope > .group > *")) { if (!el.getClientRects().length) continue; parts++; const pos = layoutPos(el, ct); if (pos && pos.y >= lim + 1) below++; }
          window.__lo = { below, parts }; }; requestAnimationFrame(f); });
        await p.locator(`#pickGrid [data-group="${g}"]`).tap(); await sleep(1400);
        const r = await p.evaluate(() => window.__lo), left = await p.evaluate(() => $("list").querySelectorAll(".growwait").length);
        if (!r) bad.push(`${g}: no growth seen`);
        else if (r.below) bad.push(`${g}: ${r.below} of ${r.parts} laid-out list parts started below the first page while the card grew`);
        if (left) bad.push(`${g}: ${left} list parts still waited after the growth`);
        // the parts drawn after the growth are fitted as if drawn at once
        const was = await fits(); await p.evaluate(() => { fitOpts($("list")); fitSums($("list")); fitLines($("list")); }); const now = await fits();
        if (was !== now) bad.push(`${g}: the parts drawn after the growth were not fitted like the rest`);
        await p.evaluate(() => morpheBack()); await sleep(1300);
      }
      ok(!bad.length, bad.join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "card-opening-follows-the-glass-level",
    report: "Dec 3 (Max): cheaper card openings on lower-end devices, tied to the automatic glass level (he chose all levels: Light rests the glass lenses while the card grows, Flat a shorter growth without overshoot, a low-end device a short fade)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const want = { 2: ["full", 380], 1: ["light", 380], 0: ["flat", 260], w: ["low", 200] }, bad = [];
      for (const f of [2, 1, 0, "w"]) {
        await p.evaluate(f => { uiPick("glass"); setGlassForce(f); }, f); await sleep(1200);
        if (!(await p.evaluate(() => pickerOpen))) { await p.evaluate(() => setPicker(true)); await sleep(1300); }
        await p.locator(`#pickGrid [data-group="g_player"]`).tap(); await sleep(150);
        const r = await p.evaluate(() => { const a = document.querySelector(".editor")._grow; if (!a) return null;
          const lens = [...document.querySelectorAll(".editor *, .appbar *")].filter(e => { const c = getComputedStyle(e); return c.backdropFilter && c.backdropFilter !== "none"; }).length;
          return { lvl: $("app").dataset.grow, D: a.effect.getComputedTiming().duration, lens, first: String(a.effect.getKeyframes()[0].transform) }; });
        await sleep(1300);
        const after = await p.evaluate(() => ({ lvl: $("app").dataset.grow || "", lens: [...document.querySelectorAll(".editor *, .appbar *")].filter(e => { const c = getComputedStyle(e); return c.backdropFilter && c.backdropFilter !== "none"; }).length }));
        const [lv, D] = want[f];
        if (!r) { bad.push(`level ${f}: no opening motion`); }
        else {
          if (r.lvl !== lv || Math.abs(r.D - D) > 1) bad.push(`level ${f}: opened as ${r.lvl} in ${r.D} ms (want ${lv}, ${D} ms)`);
          if (lv === "light" && r.lens) bad.push(`Light: ${r.lens} glass lenses bent the moving screen while it grew`);
          if (lv === "light" && !after.lens) bad.push("Light: the glass lenses did not come back after the growth");
          if (lv === "low" && /translate\(/.test(r.first)) bad.push(`low-end: the screen still grew out of its card (${r.first})`);
        }
        if (after.lvl) bad.push(`level ${f}: the opening's level mark stayed after it ended`);
        await p.evaluate(() => morpheBack()); await sleep(1300);
      }
      ok(!bad.length, bad.join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "card-growth-moves-only-transform-and-opacity",
    report: "Dec 1 (Max, 0.1.23): opening most of the cards in the main menu appears sluggish, frame times not smooth or drops (the emulator, measured: the growth's rounded clip-path was drawn again at every frame, 33 to 50 ms frames; without it nearly 60 fps)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const bad = [];
      for (const sec of ["player", "watch", "feed"]) {
        if (!(await p.evaluate(() => pickerOpen))) { await p.evaluate(() => setPicker(true)); await sleep(800); }
        const gid = await p.evaluate(s => groupOf(s).id, sec);
        await p.locator(`#pickGrid [data-group="${gid}"]`).tap(); await sleep(120);
        const r = await p.evaluate(() => {
          const ed = document.querySelector(".editor"), a = ed._grow; if (!a) return null;
          // the growth's motions (on the screen and on its content, #scroller): only what the GPU moves by itself
          // (transform, opacity) and the round corners on the moving screen; no clip that changes shape
          const props = new Set(), sc = $("scroller");
          for (const x of document.getAnimations()) { const t = x.effect?.target; if (t !== ed && t !== sc) continue; if (x.playState !== "running" && x.playState !== "paused") continue;
            for (const k of x.effect.getKeyframes()) for (const q of Object.keys(k)) if (!["offset", "computedOffset", "easing", "composite"].includes(q)) props.add(q); }
          return { props: [...props], clip: getComputedStyle($("scroller")).clipPath + " " + getComputedStyle(ed).clipPath };
        });
        if (!r) { bad.push(`${sec}: no growth`); continue; }
        const extra = r.props.filter(x => !["transform", "opacity", "borderRadius"].includes(x));
        if (extra.length) bad.push(`${sec}: the growth also animates ${extra.join(", ")}`);
        if (/inset|path|polygon|circle|ellipse/.test(r.clip)) bad.push(`${sec}: a clip-path is drawn while the screen grows (${r.clip})`);
        await sleep(900);
      }
      ok(!bad.length, bad.join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "typing-lifts-the-card-over-the-preview-and-enter-puts-the-keyboard-away",
    report: "Dec 1 (Max): when typing in text boxes the keyboard covers the box; move the whole pill to the top, over the live preview, under the top bar, animated (e.g. Custom filter's Filter). After Enter the cursor returned and the keyboard opened again; typing must take a new press. Add report entry to video menu opened the keyboard on Submitter name",
    async run() {
      // (a text setting's box such as Submitter name opens a dialog since Dec 1 round 3: text-settings-open-a-dialog-...)
      const cases = [["morphe_custom_filter_strings", "[data-lin=morphe_custom_filter_strings]", "morphe_custom_filter"]];
      for (const [k, sel, par] of cases) {
        const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
        await p.evaluate(([k, par]) => { setPref(par, true); renderAll(); setPicker(false); goToSetting(k); }, [k, par]); await sleep(1500);
        const xy = await p.evaluate(s => { const e = document.querySelector(s); e.scrollIntoView({ block: "end" }); $("scroller").scrollTop += 120; const r = e.getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, sel); await sleep(400);
        const xy2 = await p.evaluate(s => { const r = document.querySelector(s).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, sel);
        await p.touchscreen.tap(xy2[0], xy2[1]); await sleep(1500); // (no keyboard here: the card waits for one, then goes under the top bar)
        const up = await p.evaluate(s => { const e = document.querySelector(s), card = e.closest(".group > *") || e.closest(".row"), cr = card.getBoundingClientRect(), bar = document.querySelector(".appbar").getBoundingClientRect(), st = $("stick").getBoundingClientRect();
          const hit = document.elementFromPoint(e.getBoundingClientRect().x + 10, e.getBoundingClientRect().y + 5);
          return { focus: document.activeElement === e, top: cr.top - bar.bottom, overPreview: e.getBoundingClientRect().top < st.bottom, onTop: hit === e || e.contains(hit) }; }, sel);
        ok(up.focus, `${k}: setup: the tap did not give the box the keyboard`);
        ok(up.top > 0 && up.top < 24, `${k}: the card did not move up under the top bar while typing (${Math.round(up.top)} px below it)`);
        ok(up.overPreview && up.onTop, `${k}: the box is not drawn over the preview while typing: ${JSON.stringify(up)}`);
        await p.keyboard.type("abc"); await p.keyboard.press("Enter"); await sleep(1000);
        const after = await p.evaluate(([s, k]) => ({ active: document.activeElement && document.activeElement.matches("#list input"), lifted: !!document.querySelector("#list .typing7"), val: String(state[k]) }), [sel, k]);
        ok(!after.active, `${k}: after Enter the box still has the keyboard`);
        ok(!after.lifted, `${k}: after Enter the card did not go back to its place`);
        ok(/abc/.test(after.val), `${k}: the typed text was not kept (${after.val})`);
        // a box given the keyboard without a press on it (a box that appeared under the finger, a hold) does not keep it
        const stray = await p.evaluate(async s => { document.querySelector("#list .row .ttl")?.dispatchEvent(new PointerEvent("pointerdown", { bubbles: true })); const e = document.querySelector(s); e.focus(); await new Promise(r => setTimeout(r, 100)); return document.activeElement === e; }, sel);
        ok(!stray, `${k}: a box took the keyboard without a press on it`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "dearrow-time-adjustment-step-story-moves-by-the-step",
    report: "Dec 1 (Max): \"Time adjustment step\" in DeArrow, animation possible?",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); setPref("morphe_dearrow_vote_time_step", 250); renderAll(); goToSetting("morphe_dearrow_vote_time_step"); }); await sleep(3500);
      // (Dec 1, round 4, Max: "is the animation introduced in accordance with morphe code?": Morphe's New thumbnail
      // dialog, DeArrowVoteDialog: -1 s, -step, +step, +1 s, labelled in seconds, the time in its question)
      const r = await p.evaluate(() => ({ kind: A.morphe_dearrow_vote_time_step && A.morphe_dearrow_vote_time_step.kind, times: [...document.querySelectorAll("#stage .tq7, #canvas .tq7")].map(e => e.textContent), btns: [...document.querySelectorAll("#canvas .dev:not(.pt7)")].map(d => [...d.querySelectorAll(".ta7")].map(e => e.textContent)).find(b => b.includes("+0.25 s")) || [] }));
      ok(r.kind === "scenario", `Time adjustment step has no story: ${JSON.stringify(r)}`);
      ok(JSON.stringify(r.btns) === JSON.stringify(["-1 s", "-0.25 s", "+0.25 s", "+1 s"]), `the buttons are not Morphe's (-1 s, -step, +step, +1 s): ${JSON.stringify(r)}`);
      ok(r.times.some(t => t.includes("1:30.25")), `two taps on + and one on - did not move the frame by one step of 250 ms: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
];
