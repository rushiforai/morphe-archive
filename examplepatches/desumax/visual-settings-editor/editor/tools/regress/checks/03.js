"use strict";
// Regression checks, part 3 (in the order they were written; reports from Nov 26 to Nov 30).
// See ../regress.js for how they run and ../README.md for how to add one.
const h = require("../harness.js");
const { routeFonts, fs, path, VE, sleep, open, ok } = h;

module.exports = [
  {
    name: "menu-card-grows-from-its-own-edges",
    report: "Nov 26 evening: the top two cards began their pop-in at the top edge of the main menu instead of the card's own top edge",
    async run() {
      for (const grouped of [true, false]) {
        const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
        if (!grouped) { await p.evaluate(() => { grouped = false; renderBar(); }); await sleep(600); }
        const n = await p.evaluate(() => document.querySelectorAll("#pickGrid .pick").length), bad = [];
        for (let i = 0; i < n; i += grouped ? 1 : 3) {
          if (!(await p.evaluate(() => pickerOpen))) { await p.evaluate(() => setPicker(true)); await sleep(800); }
          const c = await p.evaluate(i => { const e = document.querySelectorAll("#pickGrid .pick")[i]; e.scrollIntoView({ block: "nearest" }); const r = e.getBoundingClientRect();
            return { x: r.x + r.width / 2, y: r.y + r.height / 2, r: [r.left, r.top, r.right, r.bottom], name: (e.dataset.group || e.dataset.sec) }; }, i);
          if (c.r[1] < 60 || c.r[3] > 900) continue; // (scrolled under the bar: not tappable as it is)
          await p.touchscreen.tap(c.x, c.y); await sleep(20);
          // the growth's first frame (it waits there for the new screen to be drawn)
          const g = await p.evaluate(() => { const ed = document.querySelector(".editor"), a = ed.getAnimations().find(x => x === ed._grow); if (!a) return null;
            // (the card's shape: the screen's own box, cut by its content's clip, #scroller, which moves with the growth's
            // twin animations a._clip and a._inner; the window is where the two meet, less any clip-path on either)
            const tw = [a, a._clip, a._inner].filter(Boolean); tw.forEach(x => { x.pause(); x.currentTime = 0; });
            const inset = (el, b) => { const k = b.height / el.offsetHeight || 1, cs = getComputedStyle(el).clipPath;
              const v = ((/inset\(([^)]*?)(?: round|\))/.exec(cs) || [])[1] || "0").trim().split(/\s+/).map(parseFloat), q = [v[0], v[1] ?? v[0], v[2] ?? v[0], v[3] ?? v[1] ?? v[0]];
              return [b.left + q[3] * k, b.top + q[0] * k, b.right - q[1] * k, b.bottom - q[2] * k]; };
            const e1 = inset(ed, ed.getBoundingClientRect()), e2 = inset($("scroller"), $("scroller").getBoundingClientRect());
            tw.forEach(x => x.play()); return [Math.max(e1[0], e2[0]), Math.max(e1[1], e2[1]), Math.min(e1[2], e2[2]), Math.min(e1[3], e2[3])]; });
          await sleep(900);
          if (!g) { bad.push(`${c.name}: no growth`); continue; }
          const off = Math.max(...g.map((v, j) => Math.abs(v - c.r[j])));
          if (off > 3) bad.push(`${c.name}: starts ${Math.round(off)}px off the card (top ${Math.round(g[1])} vs ${Math.round(c.r[1])}, bottom ${Math.round(g[3])} vs ${Math.round(c.r[3])})`);
        }
        await ctx.close();
        ok(!bad.length, (grouped ? "grouped menu: " : "plain menu: ") + bad.join("; "));
      }
    },
  },
  {
    name: "drag-and-drop-settles-in-a-corner",
    report: "Nov 28: Drag and drop's animation doesn't actually snap to a corner, as the description says",
    async run() {
      const { p, ctx } = await open("index.html");
      await p.evaluate(() => { setPicker(false); goToSetting("morphe_miniplayer_disable_drag_and_drop"); }); await sleep(2900);
      const r = await p.evaluate(() => [...document.querySelectorAll("#canvas .dev:not(.pt7)")].map(d => { const m = d.querySelector(".mp2"); if (!m) return null; const k = d.getBoundingClientRect().width / d.clientWidth, a = d.getBoundingClientRect(), b = m.getBoundingClientRect();
        return { l: (b.left - a.left) / k - d.clientLeft, t: (b.top - a.top) / k - d.clientTop, r: (a.right - b.right) / k - d.clientLeft, b: (a.bottom - b.bottom) / k - d.clientTop }; }));
      ok(r.length === 2 && r.every(Boolean), `setup: expected two phones with a miniplayer, got ${JSON.stringify(r)}`);
      const corner = q => Math.min(q.l, q.r) <= 12 && Math.min(q.t, q.b) <= 12, home = q => q.r <= 12 && q.b <= 40;
      ok(r.some(q => corner(q) && !home(q)), `no phone shows the miniplayer let go in a corner of the screen: ${r.map(q => `left ${Math.round(q.l)} top ${Math.round(q.t)}`).join(" / ")}`);
      ok(r.some(home), "the phone with drag and drop off should keep the miniplayer in its corner");
      await ctx.close();
    },
  },
  {
    name: "prevents-descriptions-read-as-allows",
    report: "Nov 28: remove the \"Off\" tag from Drag and drop and Horizontal drag gesture",
    async run() {
      const { p, ctx } = await open("index.html");
      const r = await p.evaluate(() => { design = "clean"; return ["morphe_miniplayer_disable_drag_and_drop", "morphe_miniplayer_disable_horizontal_drag", "morphe_disable_notification_media_seekbar"].map(k => [k, summaryFor(k)]); });
      // (Dec 4, review 1 of the clean design words: Max approved words for these three that name what On keeps, in
      // place of "Allows ..."; the guard stays: no Off tag, no "Prevents" under the On of the toggle)
      for (const [k, t] of r) ok(!/^Off:/.test(t) && !/^prevents\b/i.test(t) && /^(Allows |Dragging |Closing )/.test(t), `${k}: the description reads "${t}"`);
      await ctx.close();
    },
  },
  {
    name: "morphe-design-uses-manager-colours",
    report: "Nov 28: the Morphe design's colours should match exactly what Morphe Manager uses",
    async run() {
      for (const page of ["app/index.html", "index.html"]) {
        const { p, ctx } = await open(page);
        await p.evaluate(() => { uiPick("m3"); setPicker(false); quickSection("miniplayer"); }); await sleep(1200);
        const c = await p.evaluate(() => { const g = (sel, pr) => { const e = document.querySelector(sel); return e ? getComputedStyle(e)[pr] : "none"; };
          return { bar: g(".appbar", "backgroundColor"), card: g("#list .group > .row", "backgroundColor"), edge: g("#list .group > .row", "boxShadow"), title: g("#list .row .ttl", "color"), sum: g("#list .row .sum", "color"), primary: getComputedStyle($("phone")).getPropertyValue("--m-primary").trim() }; });
        // (Dec 1: Max picked "All designs follow YouTube": the page takes the theme's colour, Pure black by default,
        // and Manager's cards are drawn from it with a little of the accent, as Manager's cardFill is)
        const want = { bar: "rgb(0, 0, 0)", card: "rgb(36, 38, 42)", title: "rgb(227, 226, 230)", sum: "rgb(195, 198, 207)" };
        for (const [k, v] of Object.entries(want)) ok(c[k] === v, `${page}: ${k} is ${c[k]}, Manager draws ${v}`);
        ok(/rgb\(89, 92, 96\)/.test(c.edge), `${page}: cards have no Manager edge (${c.edge})`);
        ok(/^#a4c9ff$/i.test(c.primary), `${page}: primary is ${c.primary}`);
        await ctx.close();
      }
    },
  },
  {
    name: "designs-follow-youtube-light-and-dark",
    report: "Dec 1: the redesign does not follow my YouTube accent colours: my YouTube looks stock (light), but the redesign is dark/black (Max picked: all designs follow YouTube)",
    async run() {
      const lum = c => { const m = /(\d+), (\d+), (\d+)/.exec(c); return m ? (0.2126 * m[1] + 0.7152 * m[2] + 0.0722 * m[3]) / 255 : -1; };
      const look = f => f.evaluate(async () => {
        const out = {}, wait = ms => new Promise(r => setTimeout(r, ms)), g = (sel, pr) => { const e = document.querySelector(sel); return e ? getComputedStyle(e)[pr] : "none"; };
        setPicker(false); quickSection("miniplayer"); await wait(900);
        for (const t of ["yt", "m3", "glass"]) {
          uiPick(t); await wait(500);
          const ph = $("phone"), cs = getComputedStyle(ph);
          out[t] = { lite: ph.classList.contains("lite"), bg: getComputedStyle($("stick")).getPropertyValue("--m-bg").trim(), ytbg: getComputedStyle($("stick")).getPropertyValue("--yt-bg").trim(), title: g("#list .row .ttl", "color"), icon: g("#btnSearch .ico, #btnSearch svg", "fill"), primary: cs.getPropertyValue("--m-primary").trim() };
        }
        setPref("morphe_theme_color_light", "MATERIAL_YOU_PRIMARY"); setPref("morphe_theme_color_dark", "MATERIAL_YOU_PRIMARY"); commit(); await wait(300);
        out.you = getComputedStyle($("phone")).getPropertyValue("--m-primary").trim();
        return out;
      });
      // the web preview and the App view with YouTube light (Device, on a computer set to light; or chosen)
      for (const [page, opts] of [["index.html", { light: true }], ["appview.html", { light: true }]]) {
        const { p, f, ctx } = await open(page, opts); const r = await look(f);
        for (const t of ["yt", "m3", "glass"]) {
          const x = r[t];
          ok(x.lite, `${page} ${t}: YouTube is light but the editor has no light look`);
          if (t !== "glass") ok(x.bg === "#ffffff", `${page} ${t}: the page takes the Light theme colour (White), not ${x.bg}`);
          ok(lum(x.title) < .3, `${page} ${t}: setting titles are not dark on the light page (${x.title})`);
          ok(lum(x.icon) < .3, `${page} ${t}: the top bar's icons are not dark (${x.icon})`);
          ok(x.ytbg === "#000000", `${page} ${t}: the YouTube pictures keep YouTube's dark colour (${x.ytbg})`);
        }
        ok(r.you && r.you !== r.yt.primary && r.you !== r.glass.primary, `${page}: a Material You theme does not colour the accent (${r.you})`);
        await ctx.close();
      }
      // dark stays dark, and the app's own answer wins over the device's (WebEditorDialog state().ytDark)
      { const { f, ctx } = await open("index.html"); const r = await look(f);
        for (const t of ["yt", "m3", "glass"]) ok(!r[t].lite && lum(r[t].title) > .6, `index.html ${t}: YouTube dark, yet the editor is light (${r[t].title})`);
        await ctx.close(); }
      { const ctx = await h.browser.newContext({ viewport: { width: 412, height: 896 }, colorScheme: "dark" }); const p = await ctx.newPage();
        await routeFonts(p);
        await p.addInitScript(() => { localStorage.setItem("morphe-visual-editor-v1-tutorial", "1");
          // the App view's MorpheApp stand-in answers as the app does when YouTube is light (state().ytDark false)
          let app; Object.defineProperty(window, "MorpheApp", { configurable: true, get: () => app, set: v => { const st = v.state; v.state = () => JSON.stringify({ ...JSON.parse(st()), ytDark: false }); app = v; } }); });
        await p.goto(h.BASE + "app/index.html"); await sleep(2000);
        const lite = await p.evaluate(() => $("phone").classList.contains("lite"));
        ok(lite, "app: YouTube said light (ytDark false) on a dark phone, but the editor stayed dark");
        await ctx.close(); }
    },
  },
  {
    name: "outlines-follow-the-parts-shape",
    report: "Nov 28: Action bar: the green outline doesn't curve to the element, rounded elements get a rounded-square outline; for all UI elements",
    async run() {
      const { p, ctx } = await open();
      // the ring's corner radius against the shape it surrounds: half the height for a pill or a round button
      const ring = k => p.evaluate(async k => {
        setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 900));
        const e = document.querySelector(`#stage [data-k="${k}"]`); if (!e) return null;
        const fit = e.classList.contains("fit"), st = getComputedStyle(e, fit ? "::before" : null), r = e.getBoundingClientRect();
        const h = fit ? r.height - parseFloat(e.style.getPropertyValue("--ft")) - parseFloat(e.style.getPropertyValue("--fb")) : r.height;
        const w = fit ? r.width - parseFloat(e.style.getPropertyValue("--fl")) - parseFloat(e.style.getPropertyValue("--fr")) : r.width;
        return { rad: parseFloat(st.borderTopLeftRadius), half: Math.min(w, h) / 2, glow: getComputedStyle(e, "::after").borderTopLeftRadius };
      }, k);
      const want = { morphe_hide_channel_bar: "the channel pill", morphe_hide_channel_profile_subscribe_button: "the Subscribe pill", morphe_hide_like_dislike_button: "the Like and Dislike pill", morphe_hide_cast_button: "the round Cast button", morphe_hide_autoplay_button: "the Autoplay switch" };
      const bad = [];
      for (const [k, what] of Object.entries(want)) {
        const r = await ring(k);
        if (!r) { bad.push(`${k}: not in the preview`); continue; }
        if (r.rad < r.half * .85) bad.push(`${what} (${k}): ring corners ${r.rad}px on a ${(r.half * 2).toFixed(0)}px tall shape`);
      }
      ok(!bad.length, "the outline doesn't follow the part's shape:\n       " + bad.join("\n       "));
      await ctx.close();
    },
  },
  {
    name: "hidden-parent-locks-what-it-contains",
    report: "Nov 28: Action bar > Subscribe button does not work when Channel and Subscribe button is hidden; Join button appears as if it were in the Action bar; Channel bar being hidden just hides the profile picture",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); goToSetting("morphe_hide_channel_profile_subscribe_button"); await new Promise(r => setTimeout(r, 700));
        const out = {};
        setPref("morphe_hide_channel_profile_button", true); commit();
        out.subLocked = !parentsOk("morphe_hide_channel_profile_subscribe_button");
        setPref("morphe_hide_channel_profile_button", false); setPref("morphe_hide_channel_bar", true); commit();
        out.profLocked = !parentsOk("morphe_hide_channel_profile_button");
        // Hide channel bar removes the whole channel element: avatar, name and Subscribe
        const sub = document.querySelector('#stage [data-k="morphe_hide_channel_profile_subscribe_button"]');
        out.subShown = !!(sub && sub.getClientRects().length);
        setPref("morphe_hide_channel_bar", false); setPref("morphe_hide_join_membership_button", false); commit();
        const join = document.querySelector('#stage [data-k="morphe_hide_join_membership_button"]');
        out.joinInChannel = !!(join && join.closest('[data-k="morphe_hide_channel_profile_button"]') && join.closest('[data-k="morphe_hide_channel_profile_subscribe_button"]'));
        return out;
      });
      ok(r.subLocked, "Subscribe button is not locked while Channel and Subscribe button is hidden");
      ok(r.profLocked, "Channel and Subscribe button is not locked while Channel bar is hidden");
      ok(!r.subShown, "Hide channel bar left the Subscribe button (and name) in the preview");
      ok(r.joinInChannel, "the Join button is not part of the channel element next to Subscribe");
      await ctx.close();
    },
  },
  {
    name: "feed-like-badge-fits-its-thumbnail",
    report: "Nov 28: Feed thumbnail like position: black pill 10% smaller, elements centred in it, a larger YouTube window so the pill's place reads clearly",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); goToSetting("morphe_ryd_feed_counts_position"); await new Promise(r => setTimeout(r, 1600));
        const b = document.querySelector("#canvas .fb7"); if (!b) return null;
        // measured at rest: the badge's pop-in and its change flash (pulses that scale it) over first
        for (let i = 0; i < 40 && b.getAnimations().some(a => a.playState === "running"); i++) await new Promise(r => setTimeout(r, 50));
        const th = b.closest(".th7"), dev = b.closest(".dev"), q = b.getBoundingClientRect(), t = th.getBoundingClientRect(), d = dev.getBoundingClientRect();
        const dur = [...th.querySelectorAll(":scope > span")].find(s => /12:04/.test(s.textContent)).getBoundingClientRect();
        const row = b.firstElementChild.getBoundingClientRect(), k = d.width / dev.offsetWidth;
        return { fs: parseFloat(getComputedStyle(b).fontSize), ratio: t.width / t.height, full: (t.width / k) / dev.clientWidth, over: q.right - dur.left, side: Math.abs((row.left - q.left) - (q.right - row.right)) / k };
      });
      ok(r, "no like badge drawn");
      ok(r.fs <= 4.55, `the badge text is ${r.fs}px (10% smaller than 5px is 4.5px)`);
      ok(r.ratio > 1.7 && r.full > .99, `the thumbnail is ${r.ratio.toFixed(2)}:1 and ${(r.full * 100).toFixed(0)}% of the screen wide`);
      ok(r.over < 0, `the badge runs ${r.over.toFixed(1)}px into the duration badge`);
      ok(r.side < .6, `the badge's contents are ${r.side.toFixed(1)}px off its middle`);
      await ctx.close();
    },
  },
  {
    name: "story-hands-sized-per-story",
    report: "Nov 28: Rolling number animations: finger icon 20% smaller; Open system share sheet: finger icon 10% smaller",
    async run() {
      const { p, ctx } = await open();
      const size = k => p.evaluate(async k => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 700)); const d = document.querySelector("#canvas .dev"); return d ? [parseFloat(d.style.getPropertyValue("--fz7")), ...DEV_SIZE[d.classList.contains("land") ? "land" : "port"]] : null; }, k);
      for (const [k, f] of [["morphe_disable_rolling_number_animations", .8], ["morphe_open_system_share_sheet", .9]]) {
        const s = await size(k); ok(s, `${k}: no phone`);
        const base = Math.min(40, Math.min(s[1], s[2]) * .3);
        ok(Math.abs(s[0] - base * f) < .2, `${k}: hand ${s[0]}px, want ${(base * f).toFixed(1)}px (${f * 100}% of ${base.toFixed(1)}px)`);
      }
      await ctx.close();
    },
  },
  {
    name: "discretion-dialog-tap-lands-on-its-button",
    report: "Nov 28: Remove viewer discretion dialog: the area to press is faded, and the finger spawns at the wrong part instead of pressing I understand",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        stopScenario(); setPicker(false); goToSetting("morphe_remove_viewer_discretion_dialog");
        const t0 = performance.now(); let hit = null;
        while (performance.now() - t0 < 4000 && !hit) {
          await new Promise(r => requestAnimationFrame(r));
          const f = document.querySelector("#canvas .dev #scFinger.tap");
          if (f) { const dev = f.closest(".dev"), b = dev.querySelector(".ok7").getBoundingClientRect(), q = f.getBoundingClientRect(), d = dev.getBoundingClientRect(), k = d.width / dev.offsetWidth, band = devBand(dev);
            hit = { inside: q.left >= b.left - 1 && q.left <= b.right + 1 && q.top >= b.top - 1 && q.top <= b.bottom + 1, below: (b.bottom - d.top) / k - band[1] }; }
        }
        return hit;
      });
      ok(r, "the hand never tapped");
      ok(r.inside, "the hand tapped outside the I understand button");
      ok(r.below <= 0, `the I understand button reaches ${r.below.toFixed(0)}px into the faded cut`);
      await ctx.close();
    },
  },
  {
    name: "comparisons-keep-their-place-as-the-preview-resizes",
    report: "Nov 28: Remove viewer discretion dialog: on the second loop the preview moves up when it should stay put; may happen everywhere, bug pass",
    async run() {
      const { p, ctx } = await open();
      await p.evaluate(() => { setPicker(false); quickSection("watch"); }); await new Promise(r => setTimeout(r, 400));
      const keys = await p.evaluate(() => Object.keys(SCN).filter(k => PREF[k]));
      const bad = [];
      for (const k of keys) {
        const r = await p.evaluate(async k => {
          stopScenario(); pairMemo = null; playScenario(k); await new Promise(r => setTimeout(r, 120));
          const top = () => { const d = document.querySelector("#canvas .scbox"); return d ? d.getBoundingClientRect().top : null; };
          if (scTurns) return null; // a story that turns a phone stays in the middle (its turn sweeps past both ends) and is laid out again mid-story anyway
          const c = $("canvas"), a = top();
          // the preview area still opening (or closing) while a round is on screen: the canvas grows
          c.style.bottom = "-60px"; await new Promise(r => requestAnimationFrame(() => requestAnimationFrame(r)));
          const b = top(); c.style.bottom = ""; return a === null ? null : b - a;
        }, k);
        if (r !== null && Math.abs(r) > 1) bad.push(`${k}: moved ${r.toFixed(0)}px`);
      }
      await p.evaluate(() => stopScenario());
      ok(keys.length > 100, `setup: only ${keys.length} comparisons found`);
      ok(!bad.length, `${bad.length} comparison(s) move when the preview's height changes:\n       ` + bad.slice(0, 12).join("\n       "));
      await ctx.close();
    },
  },
  {
    name: "wheel-flashes-only-on-first-press",
    report: "Nov 28: at the end of the wheel animation the UI element flashes green every time; for sliders the flash must happen only on the first press or a press on the setting's card, not after every adjustment",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        // (Caption size until Morphe 2.6 moved it into its Customize captions dialog: Player overlay opacity, a wheel with a part)
        const k = "morphe_player_overlay_opacity", wait = ms => new Promise(r => setTimeout(r, ms));
        setPicker(false); goToSetting(k); await wait(1800);
        let n = 0; const mo = new MutationObserver(ms => ms.forEach(m => { if (m.target.classList && m.target.classList.contains("flash") && !(m.oldValue || "").includes("flash")) n++; }));
        mo.observe(document.getElementById("app"), { subtree: true, attributes: true, attributeFilter: ["class"], attributeOldValue: true });
        const wh = () => document.querySelector(`#list .wheel[data-wheel="${k}"]`);
        const press = el => { const b = el.getBoundingClientRect(), o = { bubbles: true, pointerId: 7, clientX: b.left + b.width / 2, clientY: b.top + b.height / 2, button: 0, isPrimary: true, pointerType: "touch" }; el.dispatchEvent(new PointerEvent("pointerdown", o)); el.dispatchEvent(new PointerEvent("pointercancel", o)); };
        const out = {};
        // a turn that comes to rest, then a second press on the same wheel
        wheelGlide(wh(), Number(wh().dataset.pos) + 2); await wait(1200);
        press(wh()); await wait(700);
        out.adjust = n;
        // pressing the wheel of a setting that is not selected yet: its first press flashes
        setPicker(false); goToSetting("morphe_hide_captions_button"); await wait(1800); n = 0;
        setPicker(false); quickSection("player"); await wait(600);
        const w2 = wh(); if (w2) { w2.scrollIntoView({ block: "center" }); await wait(300); press(w2); await wait(900); }
        out.first = w2 ? n : -1; mo.disconnect();
        return out;
      });
      ok(r.adjust === 0, `the preview flashed ${r.adjust} time(s) after the wheel came to rest or was pressed again`);
      ok(r.first !== -1, "setup: the wheel was not in the list");
      ok(r.first > 0, "the first press on the wheel did not flash its part");
      await ctx.close();
    },
  },
  {
    name: "wheel-fills-its-card-height",
    report: "Nov 28 (14:15): revert the 20% shorter wheels; a wheel runs the full height of its card again",
    async run() {
      const { p, ctx } = await open();
      const m = k => p.evaluate(async k => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 700)); const w = document.querySelector(`#list .wheel[data-wheel="${k}"]`); if (!w) return null; return [w.getBoundingClientRect().height, w.parentElement.getBoundingClientRect().height]; }, k);
      for (const k of ["morphe_player_overlay_opacity", "morphe_enhanced_ambient_mode_dim_duration"]) { // (Caption size left Morphe's list in 2.6)
        const r = await m(k); ok(r, `setup: ${k} wheel not found`);
        ok(Math.abs(r[0] - r[1]) < 1.5, `${k}: the wheel is ${r[0].toFixed(0)}px in a ${r[1].toFixed(0)}px control (it should fill it)`);
      }
      await ctx.close();
    },
  },
  {
    name: "wheel-fling-overshoots-a-little",
    report: "Nov 28: make the wheel overshoot slightly more than it does from flings",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const k = "morphe_enhanced_ambient_mode_blur", wait = ms => new Promise(r => setTimeout(r, ms));
        setPicker(false); goToSetting(k); await wait(900);
        const el = document.querySelector(`#list .wheel[data-wheel="${k}"]`); if (!el) return null;
        if (el.classList.contains("off")) { el.classList.remove("off"); }
        const b = el.getBoundingClientRect(), x = b.left + b.width / 2; let y = b.top + b.height / 2;
        const ev = (t, y) => el.dispatchEvent(new PointerEvent(t, { bubbles: true, pointerId: 9, clientX: x, clientY: y, button: 0, isPrimary: true, pointerType: "touch" }));
        ev("pointerdown", y); for (let i = 0; i < 6; i++) { await new Promise(r => requestAnimationFrame(r)); y -= 14; ev("pointermove", y); } ev("pointerup", y);
        const p0 = Number(el.dataset.pos), seen = []; const t0 = performance.now();
        while (performance.now() - t0 < 1400) { await new Promise(r => requestAnimationFrame(r)); seen.push(Number(el.dataset.pos)); }
        const to = seen[seen.length - 1], dir = Math.sign(to - p0) || 1;
        return { over: Math.max(...seen.map(v => (v - to) * dir)), moved: Math.abs(to - p0) };
      });
      ok(r, "setup: wheel not found");
      ok(r.moved >= 1, `setup: the fling moved the wheel only ${r.moved.toFixed(2)} values`);
      ok(r.over > .1, `the fling overshot by only ${r.over.toFixed(2)} of a value`);
      ok(r.over < .5, `the fling overshot by ${r.over.toFixed(2)}: it would tick on to the next value`);
      await ctx.close();
    },
  },
  {
    name: "light-strength-is-the-lights-opacity",
    report: "Nov 28: Light strength doesn't appear to do anything (AmbientLightController: the light's paint alpha is the strength)",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); goToSetting("morphe_enhanced_ambient_mode_strength"); await new Promise(r => setTimeout(r, 600));
        const at = v => { setPrefs({ morphe_enhanced_ambient_mode: true, morphe_enhanced_ambient_mode_strength: v }); const d = document.createElement("div"); d.innerHTML = SCENES.ambient(); const l = d.querySelector('[data-k="morphe_enhanced_ambient_mode"] > div'); return l ? Number(l.style.opacity) : null; };
        return [at(10), at(100)];
      });
      ok(r[0] != null, "setup: light layer not found");
      ok(Math.abs(r[0] - .1) < .01 && Math.abs(r[1] - 1) < .01, `the light's opacity is ${r[0]} at 10% and ${r[1]} at 100% (Morphe: 0.1 and 1)`);
      await ctx.close();
    },
  },
  {
    name: "player-overlay-opacity-dims-the-video-not-the-buttons",
    report: "Nov 28 correctness pass: Player overlay opacity is the dark scrim (CustomPlayerOverlayOpacityPatch), Control buttons background opacity the round backgrounds behind the buttons (HidePlayerOverlayButtonsPatch)",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); goToSetting("morphe_player_overlay_opacity"); await new Promise(r => setTimeout(r, 600));
        const alpha = c => { const m = /rgba?\(([^)]+)\)/.exec(c || ""); if (!m) return 0; const a = m[1].split(",").map(Number); return a.length > 3 ? a[3] : 1; };
        const at = v => { setPrefs(v); renderStage(); const st = document.getElementById("stage"), ctrls = st.querySelector(".ctrls"), btn = st.querySelector('.ctrls [data-k="morphe_hide_cast_button"] .pbtn'), scrim = st.querySelector(".pscrim");
          return { ctrls: ctrls ? Number(getComputedStyle(ctrls).opacity) : null, btn: btn ? alpha(getComputedStyle(btn).backgroundColor) : null, scrim: scrim ? alpha(getComputedStyle(scrim).backgroundColor) : null }; };
        return { clear: at({ morphe_player_overlay_opacity: 0, morphe_player_control_buttons_background_opacity: 90, morphe_hide_player_control_buttons_background: false }),
          full: at({ morphe_player_overlay_opacity: 100, morphe_player_control_buttons_background_opacity: 90 }),
          hidden: at({ morphe_hide_player_control_buttons_background: true }) };
      });
      ok(r.clear.ctrls === 1, `the buttons fade to ${r.clear.ctrls} at overlay opacity 0 (Morphe keeps them, only the scrim goes)`);
      ok(r.clear.scrim != null && r.clear.scrim < .01 && r.full.scrim > .3, `the scrim is ${r.clear.scrim} at 0% and ${r.full.scrim} at 100%`);
      ok(r.clear.btn != null && Math.abs(r.clear.btn - .9) < .02, `a control button's round background is ${r.clear.btn} at 90% (Morphe: 0.9)`);
      ok(r.hidden.btn != null && r.hidden.btn < .01, `with the backgrounds hidden a button still has ${r.hidden.btn}`);
      await ctx.close();
    },
  },
  {
    name: "sliders-move-over-morphes-range",
    report: "Nov 28 correctness pass: the wheels and previews used guessed ranges (caption size up to 300%, Morphe stops at 150%); SeekBarConfig ranges and clampToRange are the truth",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), out = {};
        for (const k of ["morphe_player_overlay_opacity", "morphe_enhanced_ambient_mode_strength", "morphe_niconico_comments_font_size", "morphe_swipe_speed_zone_height"]) {
          setPicker(false); goToSetting(k); await wait(500);
          const w = document.querySelector(`#list .wheel[data-wheel="${k}"]`); out[k] = w ? [+w.dataset.min, +w.dataset.max, +w.dataset.step] : null;
        }
        return out;
      });
      const want = { morphe_player_overlay_opacity: [0, 100, 1], morphe_enhanced_ambient_mode_strength: [10, 100, 5], morphe_niconico_comments_font_size: [12, 40, 1], morphe_swipe_speed_zone_height: [5, 75, 1] };
      for (const k in want) ok(r[k] && r[k].join() === want[k].join(), `${k} wheel runs ${r[k]} (Morphe: ${want[k]})`);
      await ctx.close();
    },
  },
  {
    name: "material-you-themes-colour-new-content-indicators",
    report: "Nov 28 correctness pass: Material You (Pure black) looked the same as Pure black; Morphe colours the new content dot and the notification count from the Material You palette (ThemeColorPatch.getIndicatorColor)",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); goToSetting("morphe_theme_color_dark"); await new Promise(r => setTimeout(r, 600));
        const at = v => { setPrefs({ morphe_theme_color_dark: v }); const d = document.createElement("div"); d.innerHTML = SCENES.look(); const n = d.querySelector(".ncount7"); const d2 = document.createElement("div"); d2.innerHTML = SCENES.nav(); const dot = d2.querySelector('[data-k="morphe_hide_navigation_new_content_dot"] > span');
          return [n ? n.style.background : null, dot ? dot.style.background : null]; };
        return { black: at("PURE_BLACK"), you: at("MATERIAL_YOU_PURE_BLACK") };
      });
      ok(r.black[0] && r.you[0], "setup: no notification count on the bell");
      ok(r.black[0] !== r.you[0], `the count is ${r.you[0]} with Material You (Pure black), the same as Pure black`);
      ok(r.black[1] && r.black[1] !== r.you[1], `the Subscriptions dot is ${r.you[1]} with Material You (Pure black) and ${r.black[1]} with Pure black`);
      await ctx.close();
    },
  },
  {
    name: "story-pills-stay-off-dialogs-and-sheets",
    report: "Nov 28 (14:35): Remove viewer discretion dialog, the black pill overlaps the dialog in the animation; the same rule for every story that opens a dialog or a sheet",
    async run() {
      const { p, ctx } = await open();
      const keys = await p.evaluate(() => Object.keys(SCN).filter(k => inVersion(k) && /sheet7\(|dlg7/.test(String(SCN[k]))));
      ok(keys.includes("morphe_remove_viewer_discretion_dialog"), "setup: the discretion story was not found");
      const bad = [];
      for (const k of keys) {
        const r = await p.evaluate(async k => {
          setPicker(false); goToSetting(k); const out = new Set(), t0 = performance.now();
          const box = e => e.getBoundingClientRect(), op = e => { let o = 1; for (let x = e; x && !x.classList.contains("dev"); x = x.parentElement) o *= parseFloat(getComputedStyle(x).opacity); return o; };
          while (performance.now() - t0 < 3600) {
            await new Promise(r => setTimeout(r, 60));
            for (const dev of document.querySelectorAll("#canvas .dev")) {
              const panels = [...dev.querySelectorAll(".dlg7, .sh7")].filter(e => op(e) > .6).map(box);
              for (const t of dev.querySelectorAll(".toastin")) {
                if (op(t) < .6 || t.getAnimations().some(a => a.playState === "running")) continue;
                const a = box(t);
                for (const b of panels) { const w = Math.min(a.right, b.right) - Math.max(a.left, b.left), h = Math.min(a.bottom, b.bottom) - Math.max(a.top, b.top); if (w > 2 && h > 2) out.add(`"${t.textContent.trim()}" on a ${b.height > 0 ? "panel" : ""} by ${Math.round(h)}px`); }
              }
            }
          }
          return [...out];
        }, k);
        if (r.length) bad.push(`${k.slice(7)}: ${r.join(", ")}`);
      }
      ok(!bad.length, `pills drawn over a dialog or sheet: ${bad.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "discretion-pills-sit-under-the-dialog",
    report: "Nov 28 (14:55, 15:05): Remove viewer discretion dialog, move the pills on both sides to the bottom part (the first fix moved them above the dialog), then even lower",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); goToSetting("morphe_remove_viewer_discretion_dialog"); await new Promise(r => setTimeout(r, 1500));
        return [...document.querySelectorAll("#canvas .dev:not(.pt7)")].map(d => { const t = d.querySelector(".t7"), g = d.querySelector(".dlg7"), k = d.getBoundingClientRect().height / d.offsetHeight, b = d.getBoundingClientRect();
          return { k, pill: t && t.getBoundingClientRect().top, pillB: t && t.getBoundingClientRect().bottom, dlg: g && g.getBoundingClientRect().bottom, bandB: b.top + (d.clientTop + devBand(d)[1]) * k }; });
      });
      ok(r.length === 2 && r.every(x => x.pill != null), "setup: two phones with a pill");
      for (const x of r) ok(x.pill >= x.dlg + 1 && x.pillB <= x.bandB + .5 && x.bandB - x.pillB < 12, `a pill sits at ${Math.round(x.pill)}-${Math.round(x.pillB)}px; it belongs under the dialog (${Math.round(x.dlg)}px) at the bottom of the shown phone (${Math.round(x.bandB)}px)`);
      for (const x of r) ok((x.pill - x.dlg) / x.k >= 18, `a pill is only ${((x.pill - x.dlg) / x.k).toFixed(0)} phone px under the dialog (it belongs well below it, 18 or more)`);
      ok(Math.abs(r[0].pillB - r[1].pillB) < 1, `the two pills end at ${Math.round(r[0].pillB)}px and ${Math.round(r[1].pillB)}px (the same height on both phones)`);
      await ctx.close();
    },
  },
  {
    name: "toggle-glides-land-without-a-jump",
    report: "Nov 28: at the end of the toggles' colour glide the round colour turned into the resting pill abruptly, like a dropped frame (every toggle style and design)",
    async run() {
      // Each kind of toggle in each UI design: near its end the glide plays at a tenth of its speed (DevTools'
      // animation speed) and is filmed; from 60 ms before the end to 200 ms after it no frame may change much
      // from the one before. The old end swapped the merged, rounder colour for the resting pill in one go.
      // (Glass's toggles, pills and Original / Morphe move by the liquid glass since Dec 2: liquid-glass-lands-on-the-part)
      const CASES = [["lt7", "yt"], ["sw", "m3"], ["sw", "glass"], ["opt", "m3"], ["seg", "yt"]];
      const LIMIT = 8, bad = [];
      for (const [k, th] of CASES) {
        const { p, ctx } = await open();
        await p.evaluate(([th, k]) => {
          theme = th; applyTheme(); if (k === "sw") design = "toggles"; setPicker(false); renderAll();
          goToSetting(k === "opt" ? "morphe_shorts_player_type" : "morphe_hide_share_button");
          document.head.insertAdjacentHTML("beforeend", "<style>#stick{visibility:hidden!important}</style>"); // the list under the preview
        }, [th, k]);
        await sleep(1000);
        const cdp = await ctx.newCDPSession(p); await cdp.send("Animation.enable");
        const err = await p.evaluate(k => {
          const row = document.querySelector('[data-row="morphe_hide_share_button"]'); let el;
          if (k === "lt7") { const x = row.querySelector(".lt7"), sp = [...x.querySelectorAll(":scope > span")]; el = x.dataset.at === "l" ? sp[sp.length - 1] : sp[0]; }
          else if (k === "sw") el = row.querySelector(".sw");
          else if (k === "opt") { const g = [...document.querySelectorAll("#list .ctl.optgrid")].find(e => e.offsetParent); el = g && g.querySelector('.opt:not([aria-pressed="true"])'); }
          else el = document.querySelector('.appbar .seg button[aria-pressed="false"]');
          if (!el) return "no " + k;
          el.dispatchEvent(new PointerEvent("pointerdown", { bubbles: true, isPrimary: true, pointerType: "mouse" })); el.click();
          // (a glass switch moves its own thumb since Dec 1, swelling past the track: no glide copy, so its own motion is filmed)
          const swn = k === "sw" && [el, ...document.querySelectorAll(".sw")].find(e => e._swAnim);
          if (swn) { const r = swn.getBoundingClientRect(); window.__gl = { a: swn._swAnim, clip: [r.left - 14, r.top - 14, r.width + 28, r.height + 28] }; window.__gl.dur = swn._swAnim.effect.getTiming().duration; return ""; }
          const box = document.querySelector(".gliding > .glayer")?.parentElement; if (!box || !box._glide) return "no glide for " + k;
          const r = box.getBoundingClientRect(); window.__gl = { a: box._glide.anims[0], clip: [r.left - 4, r.top - 4, r.width + 8, r.height + 8] };
          window.__gl.dur = window.__gl.a.effect.getTiming().duration; return "";
        }, k);
        if (err) { bad.push(`${k}/${th}: setup: ${err}`); await ctx.close(); continue; }
        const now = () => p.evaluate(() => /finished|idle/.test(window.__gl.a.playState) ? null : window.__gl.a.currentTime);
        const [dur, c] = await p.evaluate(() => [window.__gl.dur, window.__gl.clip]);
        for (let i = 0; i < 300; i++) { const t = await now(); if (t === null || t >= dur - 150) break; await sleep(5); }
        await cdp.send("Animation.setPlaybackRate", { playbackRate: .1 });
        const shots = [], times = []; let endAt = 0;
        for (let i = 0; i < 400; i++) {
          const t = await now(); shots.push((await p.screenshot({ clip: { x: c[0], y: c[1], width: c[2], height: c[3] } })).toString("base64")); times.push(t);
          if (t === null && !endAt) endAt = Date.now();
          if (endAt && Date.now() - endAt > 2000) break; // 200 ms of glide time after the end
        }
        const diffs = await p.evaluate(async list => {
          const imgs = await Promise.all(list.map(u => new Promise(r => { const i = new Image(); i.onload = () => r(i); i.src = "data:image/png;base64," + u; })));
          const cv = document.createElement("canvas"); cv.width = imgs[0].width; cv.height = imgs[0].height; const cx = cv.getContext("2d", { willReadFrequently: true });
          const px = imgs.map(i => { cx.clearRect(0, 0, cv.width, cv.height); cx.drawImage(i, 0, 0); return cx.getImageData(0, 0, cv.width, cv.height).data; });
          return px.slice(1).map((q, i) => { const a = px[i]; let n = 0; for (let j = 0; j < a.length; j += 4) if (Math.max(Math.abs(a[j] - q[j]), Math.abs(a[j + 1] - q[j + 1]), Math.abs(a[j + 2] - q[j + 2])) > 24) n++; return n; });
        }, shots);
        const late = diffs.map((d, i) => [d, times[i], i]).filter(([, t]) => t === null || t >= dur - 60);
        ok(late.length > 4 && times.includes(null), `${k}/${th}: setup: the glide's end was not filmed (${shots.length} frames)`);
        const worst = late.reduce((m, x) => x[0] > m[0] ? x : m, [0, 0]);
        if (worst[0] > LIMIT) bad.push(`${k}/${th}: ${worst[0]} pixels changed in one frame at ${worst[1] === null ? "the end" : Math.round(worst[1]) + " of " + Math.round(dur) + " ms"}`);
        // (on GitHub, where pictures can't be fetched, the two frames go into the log as PNG data)
        if (worst[0] > LIMIT && process.env.GITHUB_ACTIONS) console.log(`FRAMES ${k}/${th} ${shots[worst[2]]} ${shots[worst[2] + 1]}`);
        await ctx.close();
      }
      ok(!bad.length, "a glide ends with a jump: " + bad.join("; "));
    },
  },
  {
    name: "two-way-toggle-label-turns-with-the-glide",
    report: "Nov 28: on a two-way toggle (Hide | Show) the new label only changed colour after the colour glide had ended",
    async run() {
      const { p, ctx } = await open();
      await p.evaluate(() => { setPicker(false); goToSetting("morphe_hide_share_button"); }); await sleep(900);
      const lbl = () => p.evaluate(() => { const x = document.querySelector('[data-row="morphe_hide_share_button"] .lt7'); const sp = [...x.querySelectorAll(":scope > span:not(.glayer)")]; return { at: x.dataset.at, gliding: x.classList.contains("gliding"), c: sp.map(e => getComputedStyle(e).color) }; });
      const before = await lbl();
      // tap the other side: its label takes the picked colour while the colour still travels (.3 s)
      await p.evaluate(() => { const x = document.querySelector('[data-row="morphe_hide_share_button"] .lt7'), sp = [...x.querySelectorAll(":scope > span")]; (x.dataset.at === "l" ? sp[sp.length - 1] : sp[0]).click(); });
      await sleep(420);
      const mid = await lbl();
      await sleep(1200);
      const fin = await lbl();
      ok(fin.at !== before.at, `setup: the toggle did not change (${before.at} -> ${fin.at})`);
      ok(mid.gliding, "setup: the glide was already over when the label was read");
      const i = fin.at === "l" ? 0 : 1;
      ok(mid.c[i] === fin.c[i], `the picked label is ${mid.c[i]} during the glide and ${fin.c[i]} only after it`);
      await ctx.close();
    },
  },
  {
    name: "sub-settings-pill-never-blinks",
    report: "Nov 28: hiding/unhiding the locked settings dropdown flashes while the parent is Off (fixed earlier only for a parent that is On)",
    async run() {
      const { p, ctx } = await open();
      // the pill of a parent, watched every frame through a tap on it: it must stay, and never be fainter than both
      // of its resting looks (swapped out and faded in from nothing, it blinked)
      const watch = (k, on) => p.evaluate(async ([k, on]) => {
        setPicker(false); peekPar = null; collapsed.clear(); setPref(k, on); commit(); quickSection(sectionOf(k)); await new Promise(r => setTimeout(r, 800));
        document.querySelector(`#list [data-row="${k}"]`).scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 400));
        const pill = () => document.querySelector(`#list [data-row="${k}"] .ttl .kidbtn`), out = [];
        for (const step of ["show", "hide"]) {
          const b = pill(); if (!b) return { err: "no sub-settings pill on " + k };
          const kind = b.matches("[data-kidpeek]") ? "lock" : b.matches("[data-kidtoggle]") ? "count" : "other", from = +getComputedStyle(b).opacity;
          let low = 9, gone = 0; const t0 = performance.now(); b.click();
          await new Promise(res => { const f = () => { const x = pill(); if (!x) gone++; else low = Math.min(low, +getComputedStyle(x).opacity); if (performance.now() - t0 < 700) requestAnimationFrame(f); else res(); }; requestAnimationFrame(f); });
          out.push({ step, kind, from, to: +getComputedStyle(pill()).opacity, low, gone });
        }
        return { out };
      }, [k, on]);
      for (const [k, on, kind] of [["morphe_live_chat_translate", false, "lock"], ["morphe_live_chat_translate", true, "count"], ["morphe_enhanced_ambient_mode", false, "lock"]]) {
        const r = await watch(k, on); ok(!r.err, "setup: " + r.err);
        for (const s of r.out) {
          ok(s.kind === kind, `setup: ${k} ${on ? "On" : "Off"} shows a ${s.kind} pill, expected a ${kind} pill`);
          ok(!s.gone, `${k} ${on ? "On" : "Off"}, ${s.step}: the pill was missing for ${s.gone} frames`);
          ok(s.low >= Math.min(s.from, s.to) - .03, `${k} ${on ? "On" : "Off"}, ${s.step}: the pill dropped to ${s.low.toFixed(2)} between ${s.from} and ${s.to} (a blink)`);
        }
      }
      await ctx.close();
    },
  },
  {
    name: "ambient-fullscreen-lights-only-the-bars",
    report: "Nov 28: inspect code and animation for Ambient mode in fullscreen (the glow was drawn all around a small video; Morphe only blackens the fullscreen player's background, seen in the bars beside the video)",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); quickSection("ambient"); await new Promise(r => setTimeout(r, 500)); select("morphe_disable_fullscreen_ambient_mode", "list"); await new Promise(r => setTimeout(r, 1400));
        return [...document.querySelectorAll("#canvas .dev:not(.pt7)")].map(dev => {
          const d = dev.getBoundingClientRect(), v = dev.querySelector(".fsv7")?.getBoundingClientRect(), g = dev.querySelector(".am7");
          return v && g ? { land: dev.classList.contains("land"), top: (v.top - d.top) / d.height, bottom: (d.bottom - v.bottom) / d.height, left: (v.left - d.left) / d.width, right: (d.right - v.right) / d.width, glow: +getComputedStyle(g).opacity, words: dev.querySelectorAll(".toastin").length } : null;
        });
      });
      ok(r.length === 2 && r.every(Boolean), "setup: the story did not draw two fullscreen phones with a video and a light");
      for (const d of r) {
        ok(d.land, "the phone is not in fullscreen (landscape)");
        ok(d.top < .06 && d.bottom < .06, `the video does not fill the screen's height (gaps ${d.top.toFixed(2)} / ${d.bottom.toFixed(2)}): fullscreen has no light above or below it`);
        ok(d.left > .04 && d.right > .04 && d.left < .2 && d.right < .2, `the bars beside the video are ${d.left.toFixed(2)} / ${d.right.toFixed(2)} of the screen`);
        ok(!d.words, "a sentence is drawn on the phone (no sentences in redrawn animations)");
      }
      const glow = r.map(d => d.glow).sort();
      ok(glow[0] < .05 && glow[1] > .4, `one phone should have black bars and the other lit bars, the lights are ${glow.join(" and ")}`);
      await ctx.close();
    },
  },
  {
    name: "light-smoothing-and-dim-duration-play-live-over-a-film",
    report: "Nov 28: Light smoothing and Dim duration need a good animation that changes live, with a sample video on repeat",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        setPicker(false); setPref("morphe_enhanced_ambient_mode", true); commit(); quickSection("ambient"); await wait(500);
        const devs = () => [...document.querySelectorAll("#canvas .dev:not(.pt7)")], rgb = s => (s.match(/rgb\((\d+), ?(\d+), ?(\d+)\)/) || []).slice(1).map(Number);
        const gap = dev => { const a = rgb(dev.querySelector(".apl7 > div").style.background), b = rgb(dev.querySelector(".aml7").style.backgroundImage); return a.length && b.length ? Math.max(...a.map((x, i) => Math.abs(x - b[i]))) : -1; };
        // Light smoothing: the film cuts on, the light of the 0 s phone is on it, the other one trails
        const SM = "morphe_enhanced_ambient_mode_smoothing"; select(SM, "list"); await wait(900);
        if (!SCN[SM] || devs().length !== 2) return { err: "Light smoothing has no comparison of its own" };
        const shots = new Set(), gaps = [[], []], labels = [...document.querySelectorAll("#canvas .dl7 > span")].map(e => e.textContent.trim());
        for (let i = 0; i < 40; i++) { devs().forEach((d, n) => { shots.add(d.querySelector(".apl7 > div").style.background); gaps[n].push(gap(d)); }); await wait(100); }
        // live: the slider goes to 0 and the trailing phone's light closes in on its film, the film carrying on
        const film0 = devs()[1].querySelector(".apl7 > div").style.background;
        const src = document.querySelector(`#list input.wsrc[data-set="${SM}"]`); src.value = "1"; src.dispatchEvent(new Event("input", { bubbles: true })); await wait(450);
        const liveLabel = [...document.querySelectorAll("#canvas .dl7 > span")].map(e => e.textContent.trim()), liveGap = gap(devs()[1]);
        // Dim duration: the page is scrolled, the light dims on both, comes back early with 0 s and late with 3 s
        const DD = "morphe_enhanced_ambient_mode_dim_duration"; setPref(SM, 0); commit(); select(DD, "list"); await wait(600);
        if (!SCN[DD] || devs().length !== 2) return { err: "Dim duration has no comparison of its own" };
        const dl = [...document.querySelectorAll("#canvas .dl7 > span")].map(e => e.textContent.trim()), op = [[], []], moved = new Set(), dshots = new Set(), finger = new Set();
        for (let i = 0; i < 62; i++) { devs().forEach((d, n) => { op[n].push(+getComputedStyle(d.querySelector(".aml7")).opacity); if (!n) { moved.add(Math.round(new DOMMatrix(getComputedStyle(d.querySelector(".acn7")).transform).m42)); dshots.add(d.querySelector(".apl7 > div").style.background); finger.add(getComputedStyle(d.querySelector(".finger")).opacity > .5); } }); await wait(100); }
        return { shots: shots.size, gaps, labels, film0, liveLabel, liveGap, dl, op, moved: moved.size, dshots: dshots.size, finger: finger.size };
      });
      ok(!r.err, r.err);
      ok(r.shots >= 3, `the sample film showed ${r.shots} shots in 4 s, it does not play on repeat`);
      // (Morphe 2.6: Light smoothing's default is 2, shown as 0.2 s; the left phone is the default)
      ok(r.labels[0] === "0.2 s" && r.labels[1] === "1.5 s", `the phones are labelled ${r.labels.join(" | ")}, expected 0.2 s | 1.5 s (Morphe shows the stored 15 as 1.5 s)`);
      // (with 0.2 s the light settles on each shot well inside the 1.5 s between cuts, far ahead of the 1.5 s phone)
      { const med = a => [...a].sort((x, y) => x - y)[a.length >> 1]; ok(Math.min(...r.gaps[0]) <= 2 && med(r.gaps[0]) * 3 < med(r.gaps[1]), `with 0.2 s the light does not follow its film closely: gaps ${JSON.stringify(r.gaps[0])} against ${JSON.stringify(r.gaps[1])}`); }
      ok(Math.max(...r.gaps[1]) > 40 && Math.min(...r.gaps[1]) < Math.max(...r.gaps[1]) - 20, `with 1.5 s the light does not trail the film and close in (gaps ${Math.min(...r.gaps[1])} to ${Math.max(...r.gaps[1])})`);
      ok(r.liveLabel[1] === "0.1 s", `moving the slider did not redraw the comparison (label ${r.liveLabel[1]})`);
      ok(r.dl.join("|") === "3 s|0 s", `Dim duration's phones are labelled ${r.dl.join(" | ")}, expected 3 s | 0 s`);
      ok(r.moved >= 5 && r.finger === 2, "Dim duration: the page is not scrolled by a finger");
      ok(r.dshots >= 3, "Dim duration: the sample film does not play on repeat");
      const low = r.op.map(o => Math.min(...o)), hi = r.op.map(o => Math.max(...o)), dimmed = r.op.map(o => o.filter(x => x < .3).length);
      ok(low.every(x => x < .3) && hi.every(x => x > .7), `Dim duration: the light should dim to a quarter and come back on both phones (lowest ${low.join(" / ")}, highest ${hi.join(" / ")})`);
      ok(dimmed[0] > dimmed[1] + 15, `Dim duration: with 3 s the light stayed dim for ${dimmed[0] / 10} s, with 0 s for ${dimmed[1] / 10} s: the wait is not shown`);
      await ctx.close();
    },
  },
  {
    name: "comments-stories-fit-and-point",
    report: "Nov 28: Copy comments' finger icon is offset; Search comments' search box is cut off; Comments section in Home feed refined from Morphe's code",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), go = async (k, ms) => { quickSection(sectionOf(k)); await wait(500); select(k, "list"); await wait(ms); };
        setPicker(false);
        await go("morphe_copy_comments", 800);
        const hold = [...document.querySelectorAll("#canvas .dev:not(.pt7)")].map(dev => { const f = dev.querySelector(".finger").getBoundingClientRect(), c = dev.querySelector(".cm7").getBoundingClientRect(); return { in: (f.top - c.top) / c.height, x: (f.left - c.left) / c.width, held: dev.querySelector(".finger").classList.contains("hold") }; });
        // every dialog a story draws inside a phone stays inside it, with all it holds
        const dialogs = {};
        for (const [k, ms] of [["morphe_comment_search", 1300], ["morphe_copy_select_text", 1300], ["morphe_remove_viewer_discretion_dialog", 300]]) {
          await go(k, ms);
          const out = []; document.querySelectorAll("#canvas .dev").forEach(dev => dev.querySelectorAll(".dlg7").forEach(d => { const b = dev.getBoundingClientRect(), q = d.getBoundingClientRect(); const far = Math.max(q.right, ...[...d.querySelectorAll("*")].map(e => e.getBoundingClientRect().right)); out.push({ over: far - (b.right - dev.clientLeft * b.width / dev.offsetWidth), left: q.left - b.left }); }));
          dialogs[k] = out;
        }
        await go("morphe_hide_comments_section_in_home_feed", 300);
        const home = [...document.querySelectorAll("#canvas .dev:not(.pt7)")].map(dev => { const t = dev.querySelector(".tgt7"); return { teaser: !!t?.querySelector(".hfc7"), count: /Comments\s*1\.2K/.test(t?.textContent || ""), dots: t?.querySelectorAll("i").length || 0, video: !!t?.previousElementSibling?.querySelector(".th7"), sit: document.querySelector("#canvas .sit")?.textContent.trim() || "" }; });
        await wait(1500);
        const after = [...document.querySelectorAll("#canvas .dev:not(.pt7)")].map(dev => ({ gone: dev.querySelector(".tgt7").getBoundingClientRect().height < 2, videos: [...dev.querySelectorAll(".th7")].filter(e => e.getBoundingClientRect().height > 5).length }));
        return { hold, dialogs, home, after };
      });
      ok(r.hold.length === 2, "setup: Copy comments did not draw two phones");
      for (const h of r.hold) ok(h.held && h.in > .25 && h.in < .75 && h.x > .1 && h.x < .9, `Copy comments: the finger holds ${(h.in * 100).toFixed(0)}% down the comment (${(h.x * 100).toFixed(0)}% across), not its middle`);
      for (const [k, ds] of Object.entries(r.dialogs)) { ok(ds.length, `setup: ${k} drew no dialog`); for (const d of ds) ok(d.over <= .5 && d.left >= 0, `${k}: the dialog runs ${d.over.toFixed(1)}px out of the phone's right side`); }
      ok(r.home.length === 2 && r.home.every(h => h.teaser && h.count && h.dots >= 2 && h.video), `Comments section in Home feed is not drawn as the teaser attached to a video's card: ${JSON.stringify(r.home)}`);
      ok(r.home.every(h => !h.sit), "Comments section in Home feed still has a blue line");
      ok(r.after.filter(a => a.gone).length === 1 && r.after.every(a => a.videos === 2), `only the teaser should go on the Hide phone, both videos stay: ${JSON.stringify(r.after)}`);
      await ctx.close();
    },
  },
  {
    name: "morphe-questions-and-dialogs-in-the-editors-design",
    report: "Nov 28: \"Videos hidden, all time\" opened a plain white box that doesn't follow the redesign; do a pass for similar boxes (Morphe's confirmations before a change, its rows' own simple dialogs). Dec 2 (Max, round 13): settings like \"App icon\" which bring a warning on any toggles choice ... only trigger the warning window if the user a) leaves the card/changes tab or b) taps on another setting card. This avoids the spam while the user is deciding on the toggle.",
    async run() {
      // 1. a setting Morphe asks about before it leaves its default: asked in the editor's dialog, web and App view
      for (const page of ["index.html", "app/index.html"]) {
        const { p, ctx, errors } = await open(page, { touch: page !== "index.html" });
        const r = await p.evaluate(async () => {
          const wait = ms => new Promise(r => setTimeout(r, ms)), K = "morphe_spoof_video_streams", F = "morphe_change_form_factor";
          const calls = []; let native = 0; window.confirm = () => { native++; return true; }; window.alert = () => { native++; };
          if (window.MorpheApp) { Object.assign(window.MorpheApp, { set: (k, v) => calls.push(["set", k, v]), setConfirmed: (k, v) => calls.push(["setConfirmed", k, v]) }); LIVE.values[K] = true; LIVE.values[F] = defaults[F]; }
          setPicker(false); if (state[K] !== true) return { err: "setup: Spoof video streams is not on by default" };
          goToSetting(K); await wait(1200);
          const sw = () => document.querySelector(`#list [data-row="${K}"] [data-sw], #list [data-row="${K}"] .lt7`), on = () => sw()?.getAttribute("aria-checked");
          const open = () => $("dlg").classList.contains("open") && $("dlgBox").dataset.confirm === K, out = { was: on() };
          // the question waits until the card is left (Max, Dec 2, App icon): a tap draws the choice at once, sends nothing
          const leaveCard = async () => { select("morphe_change_form_factor", "list"); await wait(500); };
          toggle(K); await wait(500);
          out.askedAtTap = open(); out.drawnBeforeLeaving = on(); out.sentBeforeLeaving = calls.length;
          await leaveCard();
          out.asked = open(); out.text = $("dlgBox").textContent; out.design = $("dlgBox").querySelectorAll(".dbtn.primary[data-dlg-ok], .dbtn.tonal[data-dlg-cancel]").length; out.sentWhileAsking = calls.length;
          $("dlgBox").querySelector("[data-dlg-cancel]").click(); await wait(500);
          out.afterCancel = [state[K], on(), $("dlg").classList.contains("open"), calls.length];
          toggle(K); await wait(300); await leaveCard(); $("dlg").click(); await wait(500); // left by a tap beside it
          out.afterLeave = [state[K], on(), $("dlg").classList.contains("open")];
          toggle(K); await wait(300); toggle(K); await wait(300); await leaveCard(); // decided back on the default: nothing to ask
          out.backAndForth = [state[K], $("dlg").classList.contains("open")];
          toggle(K); await wait(300); await leaveCard(); $("dlgBox").querySelector("[data-dlg-ok]").click(); await wait(700);
          out.afterOk = [state[K], on(), $("dlg").classList.contains("open")]; out.calls = calls.slice();
          toggle(K); await wait(300); await leaveCard(); out.backToDefault = [state[K], $("dlg").classList.contains("open")]; // to its default: Morphe does not ask
          // a list setting: its option pills ask too, once, about the choice the card is left on
          goToSetting(F); await wait(1200);
          const pills = [...document.querySelectorAll(`#list [data-row="${F}"] button.opt[data-set]`)].filter(b => b.getAttribute("aria-pressed") !== "true");
          if (pills.length > 1) { pills[0].click(); await wait(400); out.pillAskedAtTap = $("dlg").classList.contains("open"); document.querySelectorAll(`#list [data-row="${F}"] button.opt[data-set]`)[[...document.querySelectorAll(`#list [data-row="${F}"] button.opt[data-set]`)].indexOf(document.querySelector(`#list [data-row="${F}"] button.opt[data-val="${pills[1].dataset.val}"]`))].click(); await wait(400);
            select(K, "list"); await wait(500); out.pillAsked = $("dlg").classList.contains("open") && $("dlgBox").dataset.confirm === F; out.list = $("dlgBox").querySelectorAll(".dbody li").length; $("dlgBox").querySelector("[data-dlg-cancel]").click(); await wait(400); out.pillBack = sameVal(state[F], defaults[F]); }
          out.native = native; return out;
        });
        ok(!r.err, r.err); const at = page === "index.html" ? "web" : "App view";
        ok(!r.askedAtTap && r.drawnBeforeLeaving !== r.was && r.sentBeforeLeaving === 0, `${at}: the question came at the tap, or the choice was not drawn or was sent before the card was left (${r.askedAtTap}, ${r.drawnBeforeLeaving}, ${r.sentBeforeLeaving})`);
        ok(r.asked && r.design === 2, `${at}: leaving the card after turning Spoof video streams off did not ask in the editor's dialog (OK and Cancel in its buttons)`);
        ok(/may cause playback issues/.test(r.text) && /proceed/i.test(r.text), `${at}: the dialog does not carry Morphe's question and text: "${r.text.slice(0, 80)}"`);
        ok(r.sentWhileAsking === 0, `${at}: the change was sent before it was confirmed`);
        ok(r.afterCancel[0] === true && r.afterCancel[1] === r.was && !r.afterCancel[2] && r.afterCancel[3] === 0, `${at}: Cancel did not put the setting back (${JSON.stringify(r.afterCancel)})`);
        ok(r.afterLeave[0] === true && !r.afterLeave[2], `${at}: leaving the dialog did not put the setting back (${JSON.stringify(r.afterLeave)})`);
        ok(r.backAndForth[0] === true && !r.backAndForth[1], `${at}: a card left on its default still asked (${JSON.stringify(r.backAndForth)})`);
        ok(r.afterOk[0] === false && r.afterOk[1] !== r.was && !r.afterOk[2], `${at}: OK did not make the change (${JSON.stringify(r.afterOk)})`);
        if (page !== "index.html") ok(r.calls.length === 1 && r.calls[0][0] === "setConfirmed", `App view: the confirmed change should be saved once, without the app asking again: ${JSON.stringify(r.calls)}`);
        ok(r.backToDefault[0] === true && !r.backToDefault[1], `${at}: going back to the default asked, Morphe does not`);
        ok(!r.pillAskedAtTap && r.pillAsked && r.list >= 3 && r.pillBack, `${at}: Change form factor's options asked at the tap, did not ask with Morphe's list of changes on leaving, or Cancel kept the choice (${r.pillAskedAtTap}, ${r.pillAsked}, ${r.list}, ${r.pillBack})`);
        ok(!r.native, `${at}: a browser dialog was used`);
        ok(!errors.length, `${at}: page errors: ${errors.join("; ")}`);
        await ctx.close();
      }
      // 2. a simple dialog of Morphe's own, handed over by the app: drawn as the editor's dialog, answered through the app
      const { p, ctx, errors } = await open("app/index.html", { touch: true });
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), calls = [];
        Object.assign(window.MorpheApp, { dialogButton: (id, i, typed) => calls.push(["button", id, i, typed]), dialogCancel: id => calls.push(["cancel", id]) });
        const out = {};
        out.handled = morpheNativeDialog({ id: 7, title: "Reset the count of videos hidden?", texts: [], inputs: [], buttons: [{ label: "Cancel", primary: false }, { label: "OK", primary: true }] }); await wait(500);
        const box = $("dlgBox"), btns = () => [...box.querySelectorAll(".acts .dbtn")].map(b => [b.textContent, b.classList.contains("primary")]);
        out.open = $("dlg").classList.contains("open"); out.title = box.querySelector("h2")?.textContent; out.btns = btns(); out.bg = getComputedStyle(box).backgroundColor; out.radius = parseFloat(getComputedStyle(box).borderRadius);
        box.querySelector(".dbtn.primary").click(); await wait(400);
        out.afterOk = [$("dlg").classList.contains("open"), calls.slice()]; calls.length = 0;
        // one with a text to type, left by a tap beside it; then one Morphe closes itself
        morpheNativeDialog({ id: 8, title: "Change API URL", texts: ["The address to use"], inputs: [{ value: "https://a", hint: "URL", multi: false, number: false }], buttons: [{ label: "Reset", primary: false }, { label: "Cancel", primary: false }, { label: "OK", primary: true }] }); await wait(450);
        const inp = box.querySelector("input.ndin"); out.input = inp && inp.value; if (inp) inp.value = "https://b"; out.msg = box.querySelector(".dbody p")?.textContent; out.btns3 = btns();
        [...box.querySelectorAll(".dbtn")].find(b => b.textContent === "Reset").click(); await wait(400); out.typed = calls.slice(); calls.length = 0;
        morpheNativeDialog({ id: 9, title: "A", texts: ["b"], inputs: [], buttons: [{ label: "OK", primary: true }] }); await wait(400); $("dlg").click(); await wait(400); out.left = [$("dlg").classList.contains("open"), calls.slice()]; calls.length = 0;
        morpheNativeDialog({ id: 10, title: "A", texts: ["b"], inputs: [], buttons: [{ label: "OK", primary: true }] }); await wait(400); morpheNativeDialogClosed(10); await wait(400); out.closed = [$("dlg").classList.contains("open"), calls.length];
        out.bad = morpheNativeDialog({ id: 11, title: "x", buttons: [] });
        return out;
      });
      ok(r.handled === true && r.open && r.title === "Reset the count of videos hidden?", "a dialog handed over by the app is not shown as the editor's dialog");
      ok(r.btns.length === 2 && r.btns[0][0] === "OK" && r.btns[0][1] && !r.btns[1][1], `its buttons are not the editor's (main action first): ${JSON.stringify(r.btns)}`);
      ok(r.radius >= 12 && !/255, 255, 255/.test(r.bg), `it is a plain white box (${r.bg}, radius ${r.radius})`);
      ok(!r.afterOk[0] && JSON.stringify(r.afterOk[1]) === JSON.stringify([["button", 7, 1, "[]"]]), `OK should close it and press Morphe's own button 1: ${JSON.stringify(r.afterOk)}`);
      ok(r.input === "https://a" && r.msg === "The address to use" && r.btns3.length === 3, "a dialog with a field does not show its text, value and three buttons");
      ok(JSON.stringify(r.typed) === JSON.stringify([["button", 8, 0, '["https://b"]']]), `the typed text is not passed on with the button: ${JSON.stringify(r.typed)}`);
      ok(!r.left[0] && JSON.stringify(r.left[1]) === JSON.stringify([["cancel", 9]]), `leaving the dialog should cancel Morphe's: ${JSON.stringify(r.left)}`);
      ok(!r.closed[0] && r.closed[1] === 0, "a dialog Morphe closed itself stays open in the editor, or is cancelled a second time");
      ok(r.bad === false, "a dialog without buttons must be left to Morphe");
      ok(!errors.length, `page errors: ${errors.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "card-opens-with-its-growth-right-after-back",
    // 50 real-time cases spend about 100 s in deliberate waits alone. Allow the
    // suite to finish on busy hosts. The per-gesture deadlines below still apply.
    limit: 180000,
    report: "Nov 28: App > Miscellaneous, Back, then Browsing quickly: the main menu flashed over the new screen, or the opening animation was skipped",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const cdp = await ctx.newCDPSession(p), bad = [];
      await p.evaluate(() => { lastTab.g_app = "misc"; if (!pickerOpen) setPicker(true); }); await sleep(800);
      // where each card rests on the still menu page: a quick tap aims there, wherever the menu is on its way in
      const rest = await p.evaluate(() => Object.fromEntries(["g_browse", "g_app"].map(g => { const r = document.querySelector(`#pickGrid [data-group="${g}"]`).getBoundingClientRect(); return [g, [r.left, r.top, r.right, r.bottom]]; })));
      const mid = g => [(rest[g][0] + rest[g][2]) / 2, (rest[g][1] + rest[g][3]) / 2];
      const cases = [];
      for (const back of ["swipe", "arrow", "key"]) for (const wait of [0, 60, 150, 300]) for (const to of ["g_browse", "g_app"]) cases.push({ back, wait, to });
      // the finger goes down while the Back motion is still finishing and lifts after it (what Max's quick taps do)
      cases.push({ back: "swipe", wait: 120, to: "g_browse", hold: 250 }, { back: "swipe", wait: 120, to: "g_app", hold: 250 }, { back: "arrow", wait: 40, to: "g_browse", hold: 250 });
      // Max's phone, test 19 (recorded with the trace): the finger is down for a few frames, all of them within
      // the Back slide. The slide was ended at the press, and the plain menu, with its own top bar, was drawn
      // until the finger lifted: one frame of the main menu between the sliding screen and the growing one.
      cases.push({ back: "swipe", wait: 20, to: "g_browse", hold: 60, direct: true }, { back: "swipe", wait: 20, to: "g_app", hold: 60, direct: true }, { back: "swipe", wait: 60, to: "g_browse", hold: 45, direct: true });
      // The phone's Back key (the system sends a gesture start and Back at once: the screen slides away from
      // its place, 300 ms). Recorded: the screen was a quarter of the way off at the tap and gone in one step.
      cases.push({ back: "system", wait: 20, to: "g_browse", hold: 60, direct: true }, { back: "system", wait: 50, to: "g_app", hold: 60, direct: true }, { back: "system", wait: 150, to: "g_browse", hold: 60, direct: true },
        { back: "system", wait: 60, to: "g_browse", hold: 260, direct: true }); // a slow tap: the slide is over while the finger is still down
      // Second phone run: the click came 30 to 45 ms after the press, before the hurried slide had shown: the
      // old screen was 40% away (Back key) or 70% (swipe) and gone in one step.
      cases.push({ back: "system", wait: 20, to: "g_browse", hold: 30, direct: true }, { back: "system", wait: 20, to: "g_app", hold: 35, direct: true }, { back: "swipe", wait: 20, to: "g_browse", hold: 30, direct: true }, { back: "swipe", wait: 50, to: "g_app", hold: 40, direct: true }, { back: "system", wait: 0, to: "g_browse", direct: true });
      // Fourth phone run: a slow frame (46 to 75 ms) as the hurried slide began; the slide started late, its
      // clock ran out first, and the last 4 to 9% of the old screen went in one step (2 of 6 Back key runs).
      cases.push({ back: "system", wait: 20, to: "g_browse", hold: 30, direct: true, stall: 70 }, { back: "system", wait: 50, to: "g_app", hold: 35, direct: true, stall: 60 }, { back: "swipe", wait: 20, to: "g_browse", hold: 30, direct: true, stall: 60 });
      // Fifth phone run: the key's Back arrived 104 ms after its start (two slow frames); the tap fell between
      // the two and was a plain tap on the old screen: the card never opened (1 of 13 Back key runs).
      cases.push({ back: "late", gap: 110, wait: 20, to: "g_browse", hold: 25, direct: true }, { back: "late", gap: 110, wait: 40, to: "g_app", hold: 30, direct: true }, { back: "late", gap: 60, wait: 10, to: "g_browse", hold: 120, direct: true });
      // Back while the screen is still growing out of its card, then the next card at once
      cases.push({ back: "arrow", wait: 80, to: "g_browse", early: 90 }, { back: "swipe", wait: 80, to: "g_browse", early: 90 }, { back: "key", wait: 0, to: "g_app", early: 150 });
      // a mouse (the App view in a browser): the press and the release can land on different parts of a moving menu
      cases.push({ back: "arrow", wait: 60, to: "g_browse", mouse: true }, { back: "key", wait: 0, to: "g_browse", mouse: true });
      for (const c of cases) {
        const tag = (c.stall ? `a ${c.stall} ms slow frame as the slide hurries, ` : "") + `${c.back === "late" ? "Back key whose Back comes " + c.gap + " ms after its start" : c.back + " back"}, ${c.to === "g_app" ? "same" : "other"} card after ${c.wait} ms${c.hold ? ", finger down " + c.hold + " ms" : ""}${c.early ? ", Back " + c.early + " ms into the growth" : ""}${c.mouse ? ", mouse" : ""}`;
        if (await p.evaluate(() => document.documentElement.classList.contains("menupage"))) { await p.touchscreen.tap(...mid("g_app")); await sleep(c.early || 900); }
        else if (await p.evaluate(() => section !== "misc")) { await p.evaluate(() => { setPicker(true); }); await sleep(700); await p.touchscreen.tap(...mid("g_app")); await sleep(c.early || 900); }
        await p.evaluate(() => {
          const ed = document.querySelector(".editor"), pk = $("picker"), root = document.documentElement, out = window.__nav = { fr: [], tap: -1, first: null, gone: null, bar: null, x: 0 }, t0 = performance.now();
          const f = () => {
            if (window.__nav !== out || performance.now() - t0 > 2500) return;
            const es = getComputedStyle(ed), m = /matrix\(([\d.]+)/.exec(es.transform);
            if (root.classList.contains("peekback")) { const q = /matrix\(([^)]+)\)/.exec(es.transform); out.x = q ? Math.abs(+q[1].split(",")[4]) / ed.offsetWidth : 0; } // how far the old screen has slid
            if (!out.first && ed._grow && out.tap >= 0) { out.gone = out.x; out.bar = +getComputedStyle($("secPill")).opacity; out.kept = !!window.__card && window.__card.isConnected; }
            if (!out.first && ed._grow && out.tap >= 0) { // the growth's first frame: it waits there, as the card
              // (the window: the screen's box where it meets its content's clip, #scroller, less any clip-path on either)
              const win = el => { const b = el.getBoundingClientRect(), k = b.height / el.offsetHeight || 1, v = ((/inset\(([^)]*?)(?: round|\))/.exec(getComputedStyle(el).clipPath) || [])[1] || "0").trim().split(/\s+/).map(parseFloat), q = [v[0], v[1] ?? v[0], v[2] ?? v[0], v[3] ?? v[1] ?? v[0]];
                return [b.left + q[3] * k, b.top + q[0] * k, b.right - q[1] * k, b.bottom - q[2] * k]; };
              const e1 = win(ed), e2 = win($("scroller"));
              out.first = [Math.max(e1[0], e2[0]), Math.max(e1[1], e2[1]), Math.min(e1[2], e2[2]), Math.min(e1[3], e2[3])];
            }
            out.fr.push({ x: root.classList.contains("peekback") ? out.x : root.classList.contains("menupage") ? 1 : 0, grow: root.classList.contains("cardgrow"), page: root.classList.contains("menupage"), menu: root.classList.contains("menupage") || root.classList.contains("peekback"), op: +es.opacity, sc: m ? +m[1] : 1, pk: +getComputedStyle(pk).opacity });
            requestAnimationFrame(f);
          };
          requestAnimationFrame(f);
        });
        if (c.back === "arrow") { const b = await p.evaluate(() => { const r = $("btnBack").getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }); if (c.mouse) await p.mouse.click(b[0], b[1]); else await p.touchscreen.tap(b[0], b[1]); }
        else if (c.back === "key") await p.evaluate(() => morpheBack());
        else if (c.back === "system") await p.evaluate(() => { morpheBackStart(2, 0); morpheBack(); });
        else if (c.back === "late") await p.evaluate(g => { morpheBackStart(2, 0); setTimeout(() => morpheBack(), g); }, c.gap);
        else { await p.evaluate(() => morpheBackStart(0, 0)); for (let i = 1; i <= 6; i++) { await p.evaluate(i => morpheBackProgress(i / 12, i * 30), i); await sleep(16); } await p.evaluate(() => morpheBack()); }
        await sleep(c.wait);
        const xy = mid(c.to);
        await p.evaluate(g => { __trace.clear(); window.__nav.tap = window.__nav.fr.length; window.__card = document.querySelector(`#pickGrid [data-group="${g}"]`); }, c.to);
        // the slow frame comes right after the hurried slide is set off, before its first frame (wherever else
        // it fell, it hid the growth's first frames from this check's own watching, now and then)
        if (c.stall) await p.evaluate(ms => { const real = __trace.mark; __trace.mark = (k, t) => { real(k, t); if (k === "peek" && /^slides away/.test(t)) { __trace.mark = real; Promise.resolve().then(() => { const t0 = performance.now(); while (performance.now() - t0 < ms); }); } }; }, c.stall);
        if (c.hold) { await cdp.send("Input.dispatchTouchEvent", { type: "touchStart", touchPoints: [{ x: xy[0], y: xy[1] }] }); await sleep(c.hold); await cdp.send("Input.dispatchTouchEvent", { type: "touchEnd", touchPoints: [] }); }
        else if (c.mouse) await p.mouse.click(xy[0], xy[1]);
        else await p.touchscreen.tap(xy[0], xy[1]);
        await sleep(1100);
        const r = await p.evaluate(() => ({ ...window.__nav, trace: __trace.dump(), menu: document.documentElement.classList.contains("menupage"), group: groupOf(section).id }));
        if (r.menu) { bad.push(`${tag}: the tap was lost, the menu is still the page`); continue; }
        if (r.group !== c.to) { bad.push(`${tag}: opened ${r.group}, not the card under the finger`); continue; }
        const fr = r.fr.slice(r.tap);
        if (!fr.some(x => x.grow && x.op > .05 && x.sc < .7)) bad.push(`${tag}: the opening animation was skipped`);
        else if (!r.first || Math.max(...r.first.map((v, j) => Math.abs(v - rest[c.to][j]))) > 4) bad.push(`${tag}: the screen grew from ${r.first ? Math.round(Math.max(...r.first.map((v, j) => Math.abs(v - rest[c.to][j])))) + "px beside" : "somewhere other than"} its card`);
        if (r.kept === false) bad.push(`${tag}: the menu was built again on the tap that left it`);
        if (r.bar > .2) bad.push(`${tag}: the top bar's new buttons stood at full strength (${r.bar.toFixed(2)}) while the screen was still unseen`);
        if (c.stall && r.gone < .97) bad.push(`${tag}: the old screen was only ${Math.round(r.gone * 100)}% away when it was cut`);
        else if (c.direct && r.gone < .85) bad.push(`${tag}: the old screen was only ${Math.round(r.gone * 100)}% away when it was cut`);
        // the wait for the old screen is no longer than the way it still has to go (the phone: with the full
        // time whatever was left, the menu stood still for 5 to 8 frames before the card grew)
        if (c.direct) {
          const at = k => { const l = r.trace.split("\n").find(l => l.split("\t")[1] === k[0] && l.split("\t")[2].startsWith(k[1])); return l ? parseFloat(l) : NaN; };
          const took = at(["nav", "the menu takes over"]) - at(["press", ""]), left = 1 - ((r.fr[Math.max(0, r.tap - 1)] || {}).x ?? 0), most = Math.max(Math.max(40, 90 * left) + 45, (c.hold || 0) + 60) + (c.stall || 0) + (c.gap || 0); // (or when the finger lifts, if that is later)
          if (took > most) bad.push(`${tag}: the old screen had ${Math.round(left * 100)}% of its way to go at the tap, and the menu took over only ${Math.round(took)} ms after the press (at most ${Math.round(most)})`);
        }
        if (c.direct && fr.some(x => x.page)) bad.push(`${tag}: the plain menu page was drawn for ${fr.filter(x => x.page).length} frame(s) between the sliding screen and the growing one`);
        const flash = fr.find(x => !x.grow && !x.menu && x.pk > .02);
        if (flash) bad.push(`${tag}: the main menu showed over the new screen (opacity ${flash.pk.toFixed(2)})`);
      }
      await ctx.close();
      ok(!bad.length, bad.join("; "));
    },
  },
  {
    name: "menu-glass-is-complete-before-a-card-opens-after-a-back-swipe",
    report: "Nov 28 (phone recordings): after a Back swipe and a quick tap on a card, the menu's UI design toggle was drawn without its words and thumb for one frame of the growth",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { uiPick("glass"); }); await sleep(1200);
      await p.evaluate(() => { if ($("phone").dataset.gt !== "2") { glassForced = 2; glassTierApply(); } lastTab.g_app = "misc"; design = "clean"; renderBar(); renderList(); if (!pickerOpen) setPicker(true); }); await sleep(900);
      ok(await p.evaluate(() => $("phone").dataset.gt === "2" && /lens/.test(document.querySelector("#picker .uirow .seg3-th").style.backdropFilter)), "Full glass could not be switched on for this check (the toggle's thumb wears no lens on the open menu)");
      const xy = g => p.evaluate(g => { const r = document.querySelector(`#pickGrid [data-group="${g}"]`).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, g);
      const app = await xy("g_app"), browse = await xy("g_browse");
      // from either edge: under the swipe the menu starts 30% to the side, so a thumb near that edge was
      // off the screen when the glass was dealt (the recordings swiped from the right, UI design on Glass)
      for (const [wait, edge] of [[1500, 1], [300, 1], [1500, 0], [300, 0]]) { // the menu drawn again while hidden (900 ms after its card was tapped), and not yet
        await p.touchscreen.tap(...app); await sleep(wait);
        await p.evaluate(() => {
          const out = window.__lens = { fr: [], tap: -1 }, t0 = performance.now(), root = document.documentElement;
          const f = () => { if (window.__lens !== out || performance.now() - t0 > 2200) return;
            const segs = [...document.querySelectorAll("#picker .seg3")];
            out.fr.push({ scr: [...document.querySelectorAll("#scroller .lt7, #scroller .ctl .opt")].map(e => e.style.backdropFilter || e.style.getPropertyValue("--lens7") ? 1 : 0).join(""), lens: segs.map(s => s.querySelector(".seg3-th").style.backdropFilter).join(" | "), th: segs.every(s => s.classList.contains("th")), peek: root.classList.contains("peekback"), grow: root.classList.contains("cardgrow") }); requestAnimationFrame(f); };
          requestAnimationFrame(f);
        });
        const worn = await p.evaluate(() => [...document.querySelectorAll("#scroller .lt7, #scroller .ctl .opt")].map(e => e.style.backdropFilter || e.style.getPropertyValue("--lens7") ? 1 : 0).join(""));
        // toggles bend only while they move since Nov 29 (17:11): at rest only option pills wear a lens, so 3 of them
        ok(wait < 1000 || (worn.match(/1/g) || []).length >= 3, `swipe from the ${edge ? "right" : "left"}, card opened ${wait} ms before: the screen under the swipe has only ${(worn.match(/1/g) || []).length} glass thumbs (${worn}), too few to meet the limit together with the menu's`);
        await p.evaluate(e => morpheBackStart(e, e ? innerWidth : 0), edge); for (let i = 1; i <= 8; i++) { await p.evaluate(([e, i]) => morpheBackProgress(i / 12, e ? innerWidth - i * 30 : i * 30), [edge, i]); await sleep(30); }
        await p.evaluate(() => morpheBack()); await sleep(50);
        await p.evaluate(() => { window.__lens.tap = window.__lens.fr.length; });
        await p.touchscreen.tap(...browse); await sleep(900);
        const r = await p.evaluate(() => ({ ...window.__lens, group: groupOf(section).id }));
        const tag = `swipe from the ${edge ? "right" : "left"}, card opened ${wait} ms before`, swipe = r.fr.slice(0, r.tap).filter(x => x.peek), grow = r.fr.slice(r.tap).filter(x => x.grow);
        ok(r.group === "g_browse", `${tag}: the tap opened ${r.group}`);
        ok(swipe.length > 4 && grow.length > 4, `${tag}: the swipe (${swipe.length} frames) or the growth (${grow.length}) was not seen`);
        const bare = x => !x.th || x.lens.split(" | ").some(v => !/lens/.test(v)), late = swipe.filter(bare).length;
        ok(!late, `${tag}: under the swipe a three-way toggle of the menu had no ${swipe.some(x => !x.th) ? "thumb" : "lens on its thumb"} for ${late} of ${swipe.length} frames (it arrives when a card is tapped, in the growth's first frames)`);
        // the screen's own glass is not dealt again as the swipe starts (the phone: the chips of its bottom card blank for a frame or two)
        const lost = wait < 1000 ? -1 : swipe.findIndex(x => x.scr !== worn); // (a screen opened a moment ago still gets its first glass)
        ok(lost < 0, `${tag}: the screen's glass thumbs changed in frame ${lost + 1} of the swipe (${worn} to ${lost >= 0 ? swipe[lost].scr : ""}): its chips blank for a frame`);
        const last = swipe[swipe.length - 1], turn = grow.findIndex(x => x.lens !== last.lens || x.th !== last.th);
        ok(turn < 0, `${tag}: the toggles' glass changed in frame ${turn + 1} of the growth ("${last.lens}" to "${turn >= 0 ? grow[turn].lens : ""}")`);
        await p.evaluate(() => { setPicker(true); }); await sleep(900);
      }
      await ctx.close();
    },
  },
  {
    name: "colour-settings-picked-in-the-editor-with-the-preview-live",
    report: "Nov 29: Translated text color opened the phone's plain white colour box, and the preview vanished so the colour could not be followed",
    async run() {
      const bad = [];
      for (const page of ["index.html", "appview.html"]) {
        const { p, f, ctx, errors } = await open(page, { touch: true });
        const keys = await f.evaluate(() => Object.keys(PREF).filter(k => PREF[k].type === "string" && /color/.test(k) && /^#[0-9a-f]{6}([0-9a-f]{2})?$/i.test(String(PREF[k].default))));
        ok(keys.length >= 11, `setup: only ${keys.length} colour settings found`);
        // Morphe offers a theme's custom colour only while that theme is on Custom (ThemeColorCustomAvailability)
        if (page === "index.html" && await f.evaluate(() => V("morphe_theme_color_dark") !== "CUSTOM" && parentsOk("morphe_theme_color_dark_custom"))) bad.push("Dark theme custom colour can be picked while the theme is not on Custom (it changes nothing there)");
        for (const k of page === "index.html" ? keys : ["morphe_live_chat_translate_color", "morphe_custom_snackbar_stroke_color"]) {
          // its parents on (and the theme on its custom colour), so the row can be used
          await f.evaluate(k => {
            setPicker(false);
            const on = x => { for (const q of PREF[x].parents || []) { on(q.key); setPref(q.key, q.mode !== "not"); } };
            on(k);
            // an availability rule (S("x") === "Y"): its first choice
            const m = /S\("(\w+)"\) === "(\w+)"/.exec(PREF[k].availability || "");
            if (!parentsOk(k) && m) setPref(m[1], m[2]);
            commit(); goToSetting(k);
          }, k);
          await sleep(1200);
          const tag = `${page.replace(".html", "")}: ${k.replace("morphe_", "")}`;
          const pill = await f.evaluate(k => { const r = document.querySelector(`[data-row="${k}"]`); if (!r) return { none: "no row" }; const b = r.querySelector("[data-color]"); if (!b) return { none: r.querySelector("input[type=color]") ? "the phone's own colour box (input type=color)" : "no colour control" }; if (b.disabled) return { none: "its control is disabled" };
            // the row just under the preview (which stays on top of the list as it scrolls)
            const sc = $("scroller"), S = $("stick").getBoundingClientRect(), R = b.getBoundingClientRect(); sc.scrollTop += R.top - (S.bottom + 60); return {}; }, k);
          if (pill.none) { bad.push(`${tag}: ${pill.none}`); continue; }
          await sleep(400);
          const box = await f.evaluate(k => { const r = document.querySelector(`[data-row="${k}"] [data-color]`).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, k);
          const off = page === "appview.html" ? await p.evaluate(() => { const r = document.querySelector("iframe").getBoundingClientRect(); return [r.x, r.y]; }) : [0, 0];
          await p.touchscreen.tap(off[0] + box[0], off[1] + box[1]); await sleep(500);
          const d = await f.evaluate(() => {
            const dlg = $("dlg"), b = $("dlgBox"), sv = b.querySelector(".cpsv"), S = $("stick").getBoundingClientRect(), B = b.getBoundingClientRect(), L = $("list").getBoundingClientRect();
            const side = L.left >= S.right - 1, dark = parseFloat(getComputedStyle(dlg, "::before").top) || 0;
            return { open: dlg.classList.contains("open"), sv: !!sv, under: side ? B.left >= S.right - 1 : B.top >= S.bottom - 1, undimmed: side ? (parseFloat(getComputedStyle(dlg, "::before").left) || 0) >= S.right - dlg.getBoundingClientRect().left - 2 : dark >= S.bottom - dlg.getBoundingClientRect().top - 2, svr: sv && (r => [r.x + r.width * .8, r.y + r.height * .25])(sv.getBoundingClientRect()), stage: S.height };
          });
          if (!d.open || !d.sv) { bad.push(`${tag}: the editor's colour picker did not open (${await f.evaluate(([x, y]) => { const e = document.elementFromPoint(x, y); return e ? e.outerHTML.slice(0, 120) : "nothing"; }, box)})`); continue; }
          if (!d.under) bad.push(`${tag}: the picker covers the preview`);
          if (!d.undimmed) bad.push(`${tag}: the preview is dimmed under the picker`);
          // a drag on the colour square: the preview draws the colour while the finger is still down
          const sx = off[0] + d.svr[0], sy = off[1] + d.svr[1];
          const cdp = await ctx.newCDPSession(p);
          await cdp.send("Input.dispatchTouchEvent", { type: "touchStart", touchPoints: [{ x: sx - 30, y: sy + 20 }] }); await sleep(60);
          for (let i = 1; i <= 5; i++) { await cdp.send("Input.dispatchTouchEvent", { type: "touchMove", touchPoints: [{ x: sx - 30 + i * 6, y: sy + 20 - i * 4 }] }); await sleep(40); }
          await sleep(450); // a background eases to its colour (.3 s)
          const live = await f.evaluate(k => {
            const v = String(V(k)), m = /^#([0-9a-f]{2})?([0-9a-f]{6})$/i.exec(v), n = parseInt(m[2], 16), rgb = `${n >> 16}, ${(n >> 8) & 255}, ${n & 255}`;
            const seen = [...document.querySelectorAll("#stage *, #canvas *")].some(e => { const r = e.getBoundingClientRect(); if (r.width < 1 || r.height < 1) return false; const c = getComputedStyle(e); return [c.color, c.backgroundColor, c.borderTopColor, c.fill, c.stroke, c.backgroundImage, c.boxShadow].some(x => x && x.includes(rgb)); });
            const pill = getComputedStyle(document.querySelector(`[data-row="${k}"] [data-color]`)).backgroundImage.includes(rgb);
            return { v, seen, pill, alpha: m[1] || "" };
          }, k);
          await cdp.send("Input.dispatchTouchEvent", { type: "touchEnd", touchPoints: [] }); await sleep(100);
          if (!live.seen) bad.push(`${tag}: the preview does not show the colour while it is picked (${live.v})`);
          if (!live.pill) bad.push(`${tag}: the row's pill does not follow the colour`);
          if (live.alpha === "00") bad.push(`${tag}: the picked colour stays fully see-through (${live.v})`);
          // Cancel puts it back
          const before = await f.evaluate(k => { const b = document.querySelector("#dlgBox .cpsw").style.getPropertyValue("--c"); $("dBack").click(); return b; }, k);
          await sleep(400);
          const after = await f.evaluate(k => [String(V(k)), $("dlg").classList.contains("open")], k);
          if (after[1]) bad.push(`${tag}: Cancel did not close the picker`);
          if (await f.evaluate(([k, b]) => colCss(V(k)) !== b, [k, before])) bad.push(`${tag}: Cancel did not put the colour back (${after[0]})`);
          await cdp.detach();
        }
        ok(!errors.length, `${page}: page errors: ${errors.slice(0, 3).join(" | ")}`);
        await ctx.close();
      }
      ok(!bad.length, bad.join("\n"));
    },
  },
  {
    name: "menu-filters-are-toggles-of-the-real-menu-items",
    report: "Nov 29: Library / You bottom menu filter and Feed flyout menu filter still had a box to type names in",
    async run() {
      const { p, ctx, errors } = await open();
      const r = await p.evaluate(async () => {
        const out = {};
        for (const [k, sw] of [["morphe_hide_account_menu_filter_strings", "morphe_hide_account_menu"], ["morphe_hide_feed_flyout_menu_filter_strings", "morphe_hide_feed_flyout_menu"]]) {
          setPicker(false); setPref(sw, true); setPref(k, ""); commit(); goToSetting(k); await new Promise(r => setTimeout(r, 1200));
          const row = document.querySelector(`[data-row="${k}"]`);
          const names = [...row.querySelectorAll(".lchn")].map(e => e.textContent.trim());
          const box = !!row.querySelector("input.lin");
          // hide one item with its toggle: the value holds its name and the menu drawn in the preview loses it
          const t = [...row.querySelectorAll("[data-lch]")].find(b => b.dataset.lch === (k.includes("account") ? "Time watched" : "Share"));
          t && t.click(); await new Promise(r => setTimeout(r, 1500));
          const shown = [...document.querySelectorAll("#stage .dev div, #canvas .dev div")].filter(e => e.getBoundingClientRect().height > 2 && !e.closest(".gone7") && e.children.length <= 2).map(e => e.textContent.trim());
          out[k] = { names, box, value: String(V(k)), title: row.querySelector(".ttl")?.textContent.trim(), stillDrawn: shown.includes(k.includes("account") ? "Time watched" : "Share") };
        }
        return out;
      });
      const bad = [];
      for (const [k, x] of Object.entries(r)) {
        const want = k.includes("account") ? ["Your videos", "Time watched", "Get YouTube Premium"] : ["Save to Watch later", "Share", "Not interested", "Report"];
        if (x.box) bad.push(`${k}: still has a box to type in`);
        if (!want.every(n => x.names.includes(n))) bad.push(`${k}: toggles ${JSON.stringify(x.names)} miss some of ${want.join(", ")}`);
        if (!/Time watched|Share/.test(x.value)) bad.push(`${k}: the toggle did not write the name (${JSON.stringify(x.value)})`);
        if (x.stillDrawn) bad.push(`${k}: the hidden item is still drawn in the preview`);
        if (/filter/i.test(x.title || "")) bad.push(`${k}: titled "${x.title}" like the switch above it`);
      }
      ok(!errors.length, errors.join(" | "));
      ok(!bad.length, bad.join("\n"));
      await ctx.close();
    },
  },
  {
    name: "feed-home-grouped-without-raw-or-repeated-titles",
    report: "Nov 29: Feed > Home seemed to repeat items and was grouped poorly",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); goToSetting("morphe_hide_youtube_doodles"); await new Promise(r => setTimeout(r, 1500));
        const heads = [...document.querySelectorAll("#list .subhead")].map(e => e.textContent.trim());
        const rows = [...document.querySelectorAll("#list [data-row]")].filter(r => !r.closest(".kids:not(.open)"));
        const titles = rows.map(r => { const sh = r.closest(".shared")?.querySelector(".shead")?.textContent.trim() || r.querySelector(".over")?.textContent.trim() || ""; return [sh, r.querySelector(".ttl")?.textContent.replace(/\d+$/, "").trim()]; });
        const raw = titles.filter(([, t]) => /^(hide|show|disable|enable) [a-z_ ]+$/.test(t || "") && t === t.toLowerCase());
        const seen = new Map(), dup = [];
        for (const [sh, t] of titles) { const key = sh + "|" + t; if (seen.has(key)) dup.push(key); seen.set(key, 1); }
        return { heads, raw, dup };
      });
      ok(r.heads.length >= 8, `Feed > Home has only ${r.heads.length} headings: ${r.heads.join(", ")}`);
      ok(!r.raw.length, `rows titled with a raw setting name: ${r.raw.map(x => x[1]).join(", ")}`);
      ok(!r.dup.length, `titles repeated in the same group: ${r.dup.join(", ")}`);
      await ctx.close();
    },
  },
  {
    name: "editor-text-larger-controls-same-size",
    report: "Nov 29: text of the redesign 10% larger, controls not larger; live previews keep their sizes",
    async run() {
      const bad = [];
      for (const th of ["clean", "glass", "yt"]) {
        const { p, ctx } = await open();
        const r = await p.evaluate(async th => {
          if (th !== "clean") { theme = th; applyTheme(); }
          setPicker(false); goToSetting("morphe_hide_cast_button"); await new Promise(r => setTimeout(r, 1500));
          const app = $("app"), m = () => {
            const t = document.querySelector("#list .row .ttl"), tg = document.querySelector("#list .lt7, #list .sw"), tab = document.querySelector("#tabs .tab7"), st = document.querySelector("#stage [style*='font-size']");
            return { t: parseFloat(getComputedStyle(t).fontSize), tg: tg.getBoundingClientRect().width, tgh: tg.getBoundingClientRect().height, tab: tab.getBoundingClientRect().height, st: st ? parseFloat(getComputedStyle(st).fontSize) : 0 };
          };
          const now = m(); app.style.setProperty("--tx", "1"); await new Promise(r => requestAnimationFrame(() => requestAnimationFrame(r))); const base = m(); app.style.removeProperty("--tx");
          return { now, base };
        }, th);
        const { now, base } = r;
        if (Math.abs(now.t / base.t - 1.1) > .02) bad.push(`${th}: a card title is ${now.t}px, ${base.t}px at the old size (not 10% larger)`);
        if (Math.abs(now.tg - base.tg) > 1.5 || Math.abs(now.tgh - base.tgh) > .5) bad.push(`${th}: a toggle changed size with the text (${base.tg.toFixed(1)} to ${now.tg.toFixed(1)}px wide)`);
        if (Math.abs(now.tab - base.tab) > .5) bad.push(`${th}: the tabs got taller`);
        if (now.st !== base.st) bad.push(`${th}: text in the live preview changed size (${base.st} to ${now.st}px)`);
        await ctx.close();
      }
      ok(!bad.length, bad.join("\n"));
    },
  },
  {
    name: "colour-picker-buttons-one-size",
    report: "Nov 29: Translated text color: OK, Cancel and Default were not the same size",
    async run() {
      const bad = [];
      for (const th of ["clean", "glass", "yt"]) {
        const { p, ctx } = await open();
        const r = await p.evaluate(async th => {
          if (th !== "clean") { theme = th; applyTheme(); }
          setPicker(false); setPref("morphe_live_chat_translate", true); setPref("morphe_live_chat_translate_use_color", true); commit(); goToSetting("morphe_live_chat_translate_color"); await new Promise(r => setTimeout(r, 1200));
          colorPop("morphe_live_chat_translate_color"); await new Promise(r => setTimeout(r, 600));
          return [...document.querySelectorAll("#dlgBox .acts .dbtn")].map(b => { const q = b.getBoundingClientRect(), cs = getComputedStyle(b); return [b.textContent.trim(), Math.round(q.width), Math.round(q.height), cs.backgroundColor]; });
        }, th);
        if (r.length !== 3) { bad.push(`${th}: ${r.length} buttons`); continue; }
        const [w, h] = [r.map(x => x[1]), r.map(x => x[2])];
        if (Math.max(...w) - Math.min(...w) > 2 || Math.max(...h) - Math.min(...h) > 1) bad.push(`${th}: ${r.map(x => `${x[0]} ${x[1]}x${x[2]}`).join(", ")}`);
        if (th !== "yt" && new Set(r.slice(1).map(x => x[3])).size > 1) bad.push(`${th}: Cancel and Default look different (${r.map(x => x[3]).join(" / ")})`);
        await ctx.close();
      }
      ok(!bad.length, bad.join("\n"));
    },
  },
  {
    name: "snackbar-both-themes-and-locks-say-what-unlocks",
    report: "Nov 29: the light snackbar colour and the locked theme custom colours were confusing next to the other options",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); setPref("morphe_custom_snackbar_theme", true); setPref("morphe_custom_snackbar_color_dark", "#123456"); setPref("morphe_custom_snackbar_color_light", "#FFD6E0"); commit();
        goToSetting("morphe_custom_snackbar_corner_radius"); await new Promise(r => setTimeout(r, 1500));
        const bgs = [...document.querySelectorAll('#stage [data-k="morphe_hide_snackbar"] > div, #stage [data-k="morphe_hide_snackbar"]')].map(e => getComputedStyle(e).backgroundColor);
        setPref("morphe_theme_color_dark", "PURE_BLACK"); commit(); goToSetting("morphe_theme_color_dark_custom"); await new Promise(r => setTimeout(r, 1500));
        const need = document.querySelector('[data-row="morphe_theme_color_dark_custom"] .need3')?.textContent.trim() || "";
        return { bgs, need };
      });
      ok(r.bgs.some(b => b.includes("18, 52, 86")) && r.bgs.some(b => b.includes("255, 214, 224")), `the snackbar preview does not show both theme colours at once: ${r.bgs.join(" | ")}`);
      ok(/Custom/.test(r.need), `the locked custom dark colour does not say it needs Custom: "${r.need}"`);
      await ctx.close();
    },
  },
  {
    name: "menu-filter-items-drawn-where-they-sit",
    report: "Nov 29 (14:01): the menu filter toggles had no animation of the item leaving, and no picture of where each item sits; their cards carried a wordy line",
    async run() {
      const { p, ctx, errors } = await open();
      const r = await p.evaluate(async () => {
        const out = {};
        for (const [k, sw] of [["morphe_hide_account_menu_filter_strings", "morphe_hide_account_menu"], ["morphe_hide_feed_flyout_menu_filter_strings", "morphe_hide_feed_flyout_menu"]]) {
          setPicker(false); setPref(sw, true); setPref(k, ""); commit(); goToSetting(k); await new Promise(r => setTimeout(r, 1200));
          const row = () => document.querySelector(`[data-row="${k}"]`);
          const sum = row().querySelector(".sum")?.textContent.trim() || "";
          const miss = [];
          for (const name of LIST_NAMES[k]) {
            const t = [...row().querySelectorAll("[data-lch]")].find(b => b.dataset.lch === name); if (!t) { miss.push(name + " (no toggle)"); continue; }
            t.click(); await new Promise(r => setTimeout(r, 450));
            const m = [...document.querySelectorAll("#canvas .dev .tgt7")].filter(e => e.classList.contains("mark7") || e.classList.contains("gone7"));
            const hit = m.find(e => (e.dataset.it || "").toLowerCase().includes(name.toLowerCase()) && !e.classList.contains("instant7"));
            const dev = document.querySelector("#canvas .dev"), d = dev && dev.getBoundingClientRect(), h = hit && hit.getBoundingClientRect();
            if (!hit) miss.push(name + " (not marked)"); else if (h.height > 2 && (h.bottom > d.bottom + 1 || h.top < d.top - 1)) miss.push(name + " (outside the phone)");
            [...row().querySelectorAll("[data-lch]")].find(b => b.dataset.lch === name)?.click(); await new Promise(r => setTimeout(r, 250));
          }
          out[k] = { sum, miss };
        }
        return out;
      });
      const bad = [];
      for (const [k, x] of Object.entries(r)) {
        if (/exactly this name|contains the name/.test(x.sum)) bad.push(`${k}: still says "${x.sum}"`);
        if (x.miss.length) bad.push(`${k}: ${x.miss.join(", ")}`);
      }
      ok(!errors.length, errors.join(" | "));
      ok(!bad.length, bad.join("\n"));
      await ctx.close();
    },
  },
  {
    name: "queue-pages-load-three-without-sentences",
    report: "Nov 29 (14:01): Load queue pages on scroll had white sentences and only 2 videos came in",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); goToSetting("morphe_native_queue_fetch_on_scroll"); await new Promise(r => setTimeout(r, 400));
        select("morphe_native_queue_fetch_on_scroll", "list"); await new Promise(r => setTimeout(r, 2600));
        const feet = [...document.querySelectorAll("#canvas .sf7, #canvas .foot")].map(e => e.textContent.trim()).filter(Boolean);
        const sides = [...document.querySelectorAll("#canvas .dl7")].map(c => [...c.querySelectorAll(".q7 > div")].filter(d => /Up next/.test(d.textContent)).length);
        return { feet, sides };
      });
      ok(!r.feet.length, `sentences under the phones: ${r.feet.join(" | ")}`);
      ok(r.sides.includes(3) && r.sides.includes(0), `new videos per side: ${JSON.stringify(r.sides)} (want 0 Off, 3 On)`);
      await ctx.close();
    },
  },
  {
    name: "glass-lens-bends-only-while-moving",
    report: "Nov 29 (14:01, 15:14, 17:11), Nov 30: Glass words never warped; then jagged edges, doubled words, unchanged tabs and a wheel bent at rest; then the lens also touched tabs the glide never reached. Dec 2: the liquid glass press (HushFeed) replaces the motion lens: three passes in Full glass, one in Light, none in Flat",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), out = {};
        const passes = c => { const id = (getComputedStyle(c).filter.match(/#([^"')]+)/) || [])[1], f = id && document.getElementById(id); return f ? f.querySelectorAll("feDisplacementMap").length : 0; };
        const scaleOf = c => { const id = (getComputedStyle(c).filter.match(/#([^"')]+)/) || [])[1], f = id && document.getElementById(id); return f ? Math.max(...[...f.querySelectorAll("feDisplacementMap")].map(d => +d.getAttribute("scale"))) : -1; };
        const gx = sp => { const g = document.createRange(); g.selectNodeContents(sp); const q = g.getBoundingClientRect(); return q.left + q.width / 2; }; // (the middle: the words under the glass grow toward it)
        // the map is drawn at the screen's own pixels at least (Skia samples it nearest-neighbour: a CSS-pixel map stretched to the phone showed stair steps)
        out.mapPx = lqBendMap(60, 30, 15).cv.width / 60; out.dpr = window.devicePixelRatio || 1;
        for (const tier of [1, 2, 0]) {
          theme = "glass"; applyTheme(); glassForced = tier; glassTierApply(); design = "clean"; setPicker(false); renderAll(); await wait(800);
          goToSetting("morphe_mute_video_button"); await wait(1500);
          let t = document.querySelector('[data-row="morphe_mute_video_button"] .lt7'); t.scrollIntoView({ block: "center" }); await wait(700);
          t = document.querySelector('[data-row="morphe_mute_video_button"] .lt7');
          const o = out[tier] = { restCopy: !!document.querySelector(".lenscopy"), restLensing: !!document.querySelector(".lensing") };
          t.click(); let peak = 0, seen = 0, doubled = 0, drift = 0, glass = 0, np = 0;
          for (let i = 0; i < 16; i++) {
            await wait(30); if (document.querySelector(".lqbub")) glass++;
            const c = document.querySelector(".lenscopy"); if (!c) continue; seen++;
            peak = Math.max(peak, scaleOf(c)); np = Math.max(np, passes(c));
            const tg = c.previousElementSibling; // the toggle itself: each word is hidden while the copy shows it, never both
            const ws = [...tg.children].filter(e => e.tagName === "SPAN"), cw = [...c.children].filter(e => e.tagName === "SPAN");
            if (!tg.classList.contains("lensing") || ws.some((e, k) => cw[k] && getComputedStyle(cw[k]).visibility !== "hidden" && e.textContent.trim() && getComputedStyle(e).webkitTextFillColor !== "rgba(0, 0, 0, 0)")) doubled++;
            ws.forEach((sp, k) => { if (cw[k]) drift = Math.max(drift, Math.abs(gx(sp) - gx(cw[k]))); });
          }
          Object.assign(o, { seen, peak, doubled, drift, glass, np });
          await wait(1500); o.afterCopy = !!document.querySelector(".lenscopy"); o.afterLensing = !!document.querySelector(".lensing"); o.afterGlass = !!document.querySelector(".lqbub");
        }
        // a tab row scrolled to the side (Full glass): the copy shows the same tabs in the same places, and the tabs the
        // glass never reaches keep their own words
        glassForced = 2; glassTierApply(); await wait(300);
        const row = [...document.querySelectorAll(".tabs7")].find(e => e.offsetWidth && !e.classList.contains("lenscopy"));
        if (row) {
          row.scrollIntoView({ block: "center" }); await wait(500); const ts = [...row.querySelectorAll(".tab7")], cur = ts.findIndex(e => e.getAttribute("aria-selected") === "true");
          const nx = (cur + 1) % ts.length, far = ts.map((e, i) => i).filter(i => i !== cur && i !== nx && Math.abs(i - cur) > 1 && Math.abs(i - nx) > 1).map(i => ts[i].dataset.tab || ts[i].textContent);
          ts[nx].click(); let tabOff = 0, tabSeen = 0, tabPeak = 0, farHit = 0;
          for (let i = 0; i < 14; i++) { await wait(35); const c = document.querySelector(".tabs7.lenscopy"); if (!c) continue; tabSeen++; tabPeak = Math.max(tabPeak, scaleOf(c)); const o = c.previousElementSibling; o.querySelectorAll(":scope > .tab7").forEach(e => { const tx = e.querySelector(".tx") || e; if (far.includes(e.dataset.tab || e.textContent) && getComputedStyle(tx).webkitTextFillColor === "rgba(0, 0, 0, 0)") farHit++; }); const A = o.querySelectorAll(".tab7"), B = c.querySelectorAll(".tab7"); const mx = e => { const q = e.getBoundingClientRect(); return q.left + q.width / 2; }; A.forEach((e, k) => { if (B[k]) tabOff = Math.max(tabOff, Math.abs(mx(e) - mx(B[k]))); }); }
          Object.assign(out, { tabSeen, tabOff, tabPeak, farHit, farN: far.length });
        }
        // the wheel keeps the motion lens: crisp at rest, bent only while it turns
        glassForced = 1; glassTierApply(); await wait(300);
        const w = [...document.querySelectorAll("#list .wheel")].find(e => e.offsetWidth && !e.classList.contains("off"));
        if (w) {
          w.scrollIntoView({ block: "center" }); await wait(700); out.wRest = w.classList.contains("wbend") || getComputedStyle(w.querySelector(".wmag")).visibility !== "hidden"; // (the bent copy rests laid out but unseen, so its lens has its size: round 14)
          let pos = +w.dataset.pos || 0, bent = 0;
          for (let i = 0; i < 12; i++) { pos += .25; wheelPaint(w, pos); await new Promise(r => requestAnimationFrame(r)); await wait(16); if (w.classList.contains("wbend")) bent++; }
          out.wBent = bent; await wait(900); out.wAfter = w.classList.contains("wbend");
        }
        return out;
      });
      ok(r.mapPx >= r.dpr - .01, `the bend map is drawn at ${r.mapPx} px per CSS px on a ${r.dpr}x screen`);
      for (const [tier, want] of [[2, 3], [1, 1]]) {
        const o = r[tier];
        ok(!o.restCopy && !o.restLensing, `level ${tier}: a lens copy is on screen at rest`);
        ok(o.seen >= 4 && o.peak > 1, `level ${tier}: the toggle's words did not bend under the glass (${o.seen} samples, peak ${o.peak})`);
        ok(o.np === want, `level ${tier}: the words bend in ${o.np} passes (want ${want}: Full splits red, green and blue, Light bends once)`);
        ok(o.doubled === 0, `level ${tier}: the toggle's own words showed under the bent copy (${o.doubled} samples)`);
        ok(o.drift < 1, `level ${tier}: the copy's words sat ${o.drift.toFixed(1)} px off the toggle's words`);
        ok(!o.afterCopy && !o.afterLensing && !o.afterGlass, `level ${tier}: the glass stayed after the toggle settled`);
      }
      ok(r[0].glass > 3 && r[0].seen === 0, `Flat glass: the glass should swell with no copy of the words (${r[0].glass} glass samples, ${r[0].seen} copies)`);
      ok(!r[0].afterGlass, "Flat glass: the glass stayed after the toggle settled");
      if (r.tabSeen !== undefined) { ok(r.tabSeen >= 3 && r.tabPeak > 1, `the tabs did not bend under the glass (${r.tabSeen} samples, peak ${r.tabPeak})`); ok(r.tabOff < 1, `the tab copy sat ${r.tabOff.toFixed(1)} px off the tabs`); ok(r.farN > 0, "setup: no tab away from the glass"); ok(!r.farHit, `tabs the glass never reached went through the copy (${r.farHit} samples)`); }
      if (r.wRest !== undefined) { ok(!r.wRest, "the wheel is bent at rest"); ok(r.wBent >= 4, `the wheel did not bend while turning (${r.wBent} frames)`); ok(!r.wAfter, "the wheel stayed bent after it stopped"); }
      await ctx.close();
    },
  },
  {
    name: "locks-name-the-setting-they-need",
    report: "Nov 29 (14:01): the snackbar colours were locked while Custom snackbar was off, with only \"Parent setting must be On\"",
    async run() {
      const { p, ctx } = await open();
      const t = await p.evaluate(async () => { setPicker(false); setPref("morphe_custom_snackbar_theme", false); commit(); goToSetting("morphe_custom_snackbar_color_dark"); await new Promise(r => setTimeout(r, 1500)); return document.querySelector('[data-row="morphe_custom_snackbar_color_dark"]')?.textContent || ""; });
      ok(/Custom snackbar/.test(t) && !/Parent setting must be/.test(t), `the lock does not name Custom snackbar: ${t.slice(0, 200)}`);
      await ctx.close();
    },
  },
  {
    name: "stories-drawn-where-morphe-acts-nov29",
    report: "Nov 29 (14:01): another story was on the wrong screen (Help & feedback); a pass against Morphe's code found about 20 more",
    async run() {
      const { p, ctx, errors } = await open();
      const r = await p.evaluate(async () => {
        const html = async (k, ms = 1600) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms)); return document.querySelector("#canvas")?.innerHTML || ""; };
        const out = {};
        out.album = /Artist ·/.test(await html("morphe_hide_album_cards")) && !/midnight tapes<\/div>/.test(await html("morphe_hide_album_cards", 200));
        out.youMay = /You may like/.test(await html("morphe_hide_you_may_like_section"));
        out.history = /Recent searches/.test(await html("morphe_settings_search_history"));
        out.series = /Series/.test(await html("morphe_series_tracker"));
        out.notif = /New Short from/.test(await html("morphe_hide_shorts_notifications"));
        out.desc = /Description/.test(await html("morphe_hide_shorts_video_description"));
        out.loop = /Loop \d of/.test(await html("morphe_loop_count", 3200)) === false;
        out.vot = !/voice-over|Привет/.test(await html("morphe_vot_enabled"));
        out.chapters = (await html("morphe_disable_chapter_skip_double_tap", 300), document.querySelectorAll("#canvas .dl7")[0]?.querySelectorAll(".finger, [class*=finger]").length >= 2);
        setPref("morphe_speed_tap_and_hold", 0); commit(); const sp = await html("morphe_speed_tap_and_hold", 1200); out.speed0 = !/0x ▸▸/.test(sp);
        out.mini = /Lo-fi beats/.test(await html("morphe_miniplayer_swipe_up_expand", 300));
        return out;
      });
      const bad = Object.entries(r).filter(([, v]) => !v).map(([k]) => k);
      ok(!errors.length, errors.join(" | "));
      ok(!bad.length, `stories still drawn the old way: ${bad.join(", ")}`);
      await ctx.close();
    },
  },
  {
    name: "stories-fixed-nov29-pm",
    report: "Nov 29 (15:14): faded half phones hid the shown parts, chapter skip fingers on one side, haptic pill over the level bar, the two navigation animations looked the same, an empty grey page under the opened player, an invented 'Live Short skipped' toast",
    async run() {
      const { p, ctx, errors } = await open();
      const r = await p.evaluate(async () => {
        const go = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms)); return [...document.querySelectorAll("#canvas .dl7 .dev")]; };
        const out = {};
        // half phones: the fade is short, and the three stories Max named draw a whole phone
        out.fade = CROP_FADE <= 12;
        // and the parts they show sit clear of the fade (a whole phone, or above the fade of a half one)
        const clear = d => { if (!d.classList.contains("crop7")) return true; const b = d.getBoundingClientRect(), k = b.height / d.offsetHeight, H = d.clientHeight, cut = +d.dataset.cut || CROP_CUT, top = d.classList.contains("ctop7"), edge = top ? b.top + (H - cut - CROP_FADE) * k : b.top + (cut + CROP_FADE) * k; return [...d.querySelectorAll(".tgt7:not(.gone7), .new7, .pd7, .show7")].every(e => { const r = e.getBoundingClientRect(); return r.height < 2 || (top ? r.bottom <= edge + 2 : r.top >= edge - 2); }); };
        for (const k of ["morphe_post_image_download", "morphe_shorts_autoplay_background", "morphe_hide_album_cards", "morphe_hide_shorts_notifications"]) out[k] = (await go(k, 1600)).every(clear);
        // chapter skip: one finger on each side
        { const d = (await go("morphe_disable_chapter_skip_double_tap", 500))[0], b = d.getBoundingClientRect(); const xs = [...d.querySelectorAll(".finger")].map(f => (f.getBoundingClientRect().left + f.getBoundingClientRect().width / 2 - b.left) / b.width); out.fingers = xs.length >= 2 && Math.min(...xs) < .35 && Math.max(...xs) > .65; }
        // haptic: the buzz pill and the level bar never overlap
        { const d = (await go("morphe_swipe_haptic_feedback", 1700))[1]; const v = d.querySelector(".vib7"), l = d.querySelector(".lvl7"); const a = v && v.getBoundingClientRect(), c = l && l.getBoundingClientRect(); out.haptic = !!a && !!c && (a.right <= c.left || c.right <= a.left || a.bottom <= c.top || c.bottom <= a.top); }
        // navigation animations: Off swaps the page at once, On eases it in
        // (Dec 9: the story visits Home, Shorts, Subscriptions and Home; its pages are .pg, the Shorts page second)
        { const ds = await go("morphe_navigation_bar_animations", 0); await new Promise(r => setTimeout(r, 1)); let offMid = 0, offShown = 0, on = 0; for (let i = 0; i < 80; i++) { await new Promise(r => setTimeout(r, 25)); const o = ds.map(d => +getComputedStyle(d.querySelectorAll(".pg")[1] || d).opacity); if (o[0] > .05 && o[0] < .95) offMid++; if (o[0] > .99) offShown++; if (o[1] > .05 && o[1] < .95) on++; } out.nav = !offMid && offShown > 0 && on > 0; }
        // swipe up: a watch page under the opened player
        { const ds = await go("morphe_miniplayer_swipe_up_expand", 2600); const w = ds[1] && ds[1].querySelector(".wp7"); out.watch = !!w && +getComputedStyle(w).opacity > .9 && /Subscribe/.test(w.textContent); }
        // live Shorts: no toast
        { const ds = await go("morphe_hide_shorts_live_streams", 2400); out.live = !/skipped/i.test(ds.map(d => d.textContent).join(" ")); }
        return out;
      });
      const bad = Object.entries(r).filter(([, v]) => !v).map(([k]) => k);
      ok(!errors.length, errors.join(" | "));
      ok(!bad.length, `still drawn the old way: ${bad.join(", ")}`);
      await ctx.close();
    },
  },
  {
    name: "swipe-zone-preview-flashes-dimming",
    report: "Nov 29 (15:14, then 17:11): Press for Swipe zone preview flashed in a loop and its fade out was never complete; then: flash faster, and dim rather than fade out completely",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); goToSetting("morphe_swipe_zone_preview"); await new Promise(r => setTimeout(r, 300)); select("morphe_swipe_zone_preview", "list");
        const o = []; for (let i = 0; i < 70; i++) { await new Promise(r => setTimeout(r, 50)); const zs = [...document.querySelectorAll("#stage .zones")]; o.push(zs.length ? Math.max(...zs.map(z => +getComputedStyle(z).opacity)) : 0); }
        return o;
      });
      const low = Math.min(...r.slice(4)), mids = r.filter(v => v > .45 && v < .9).length;
      let peaks = 0; for (let i = 1; i < r.length; i++) if (r[i] > .95 && r[i - 1] <= .95) peaks++;
      ok(low > .2, `the zones fade out completely between flashes (down to ${low.toFixed(2)})`);
      ok(low < .5, `the zones do not dim between flashes (lowest ${low.toFixed(2)})`);
      ok(peaks >= 4, `the zones flash only ${peaks} times in 3.5 s`);
      ok(mids >= 4, `the zones snap instead of easing (${mids} mid samples)`);
      await ctx.close();
    },
  },
  {
    name: "stories-fixed-nov29-eve",
    report: "Nov 29 (17:11), Nov 30: Double-tap chapter skip lost its two taps, Auto hide skip button hid at once (then stayed 4.5 s, Max wants 1 s and the loop), Skip live Shorts moved on as slowly as a finger, Autoplay in background was incomplete, Push notifications ran off the phone",
    async run() {
      const { p, ctx, errors } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        const play = async k => { setPicker(false); goToSetting(k); await wait(300); select(k, "list"); };
        const out = {};
        // two fingers, each tapping twice (a tap restarts the finger's "tap" class)
        await play("morphe_disable_chapter_skip_double_tap");
        const taps = new Map(), obs = new MutationObserver(ms => ms.forEach(m => { const e = m.target; if (e.classList.contains("finger") && e.classList.contains("tap") && !(m.oldValue || "").includes("tap")) taps.set(e, (taps.get(e) || 0) + 1); }));
        obs.observe(document.querySelector("#canvas"), { subtree: true, attributes: true, attributeFilter: ["class"], attributeOldValue: true });
        await wait(1600); obs.disconnect(); out.taps = [...taps.values()].filter(n => n >= 2).length;
        // the skip button stays up a while on the On phone before it fades (frame timeline)
        await play("morphe_sb_auto_hide_skip_button");
        const t0 = performance.now(); let gone = null, offGone = false;
        for (let i = 0; i < 50 && gone == null; i++) { await wait(150); const sk = [...document.querySelectorAll("#canvas .sk")]; if (sk.length === 2) { if (+getComputedStyle(sk[1]).opacity < .5) gone = performance.now() - t0; if (+getComputedStyle(sk[0]).opacity < .5) offGone = true; } }
        let back = null; for (let i = 0; i < 30 && gone != null && back == null; i++) { await wait(100); const sk = [...document.querySelectorAll("#canvas .sk")]; if (sk.length === 2 && +getComputedStyle(sk[1]).opacity > .9) back = performance.now() - t0; }
        out.skipShown = gone; out.offGone = offGone; out.skipBack = back;
        // Hide live streams (2.5.0-dev.8 took live streams out of the Shorts sequence): the swipe brings the live Short
        // Off and a regular one On
        await play("morphe_hide_shorts_live_streams"); await wait(1800);
        // read by each phone's label (a Hide setting puts Hide first in the clean design)
        out.liveShorts = [...document.querySelectorAll("#canvas .dev:not(.pt7)")].map(d => [d.closest(".dl7")?.querySelector(":scope > span")?.textContent.trim(), /LIVE/.test([...d.querySelectorAll(".sv7")].pop()?.textContent || "")]);
        // Autoplay in background: On shows the next Shorts' names, Off keeps the same one and shows the loop mark
        await play("morphe_shorts_autoplay_background"); let names = new Set(), loop = false;
        for (let i = 0; i < 45; i++) { await wait(130); const ps = document.querySelectorAll("#canvas .pip7"); if (ps.length === 2) { ps[1].querySelectorAll(".pv8 b").forEach(b => names.add(b.parentElement.textContent)); if (ps[0].querySelector(".lp7")) loop = true; if (ps[0].querySelectorAll(".pv8").length !== 1) loop = "two"; } }
        out.apNames = names.size; out.apLoop = loop;
        // Push notifications: the cards stay inside the phone
        await play("morphe_hide_shorts_notifications"); await wait(1300);
        const d = document.querySelector("#canvas .dev"), R = d.getBoundingClientRect();
        out.notifOver = Math.max(...[...d.querySelectorAll("b")].map(b => b.parentElement.parentElement.getBoundingClientRect().right - R.right));
        return out;
      });
      ok(r.taps >= 2, `the chapter skip's fingers did not both tap twice (${r.taps} of 2)`);
      ok(r.skipShown != null && r.skipShown > 800 && r.skipShown < 1700, `the On phone's Skip button hid after ${r.skipShown == null ? "never" : Math.round(r.skipShown) + " ms"} (Max, Nov 30: it stays 1 s, then the loop begins)`);
      ok(r.skipBack != null && r.skipBack - r.skipShown < 2000, `the Skip button's next round came ${r.skipBack == null ? "never" : Math.round(r.skipBack - r.skipShown) + " ms"} after it hid`);
      ok(!r.offGone, "the Off phone's Skip button hid");
      ok(r.liveShorts.length === 2 && r.liveShorts.every(([l, live]) => live === /^(Off|Show)$/.test(l)), `Hide live streams: the live Short should come in Off only: ${JSON.stringify(r.liveShorts)}`);
      ok(r.apNames >= 3, `Autoplay in background On did not move through the next Shorts (${r.apNames} names)`);
      ok(r.apLoop === true, `Autoplay in background Off did not loop the same Short under a loop mark (${r.apLoop})`);
      ok(r.notifOver <= 1, `the push notification cards run ${r.notifOver.toFixed(0)} px past the phone`);
      ok(!errors.length, `page errors: ${errors.join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "no-code-after-line-comments",
    report: "Nov 29 (17:11): Double-tap chapter skip's taps were written after a // comment on the same line and never ran",
    async run() {
      const fs = require("fs"), path = require("path"), dir = path.join(VE, "web", "js"), bad = [];
      for (const f of fs.readdirSync(dir, { recursive: true }).filter(f => f.endsWith(".js"))) fs.readFileSync(path.join(dir, f), "utf8").split("\n").forEach((l, i) => {
        const c = l.search(/(^|[\s;)}])\/\/ /); if (c < 0) return; const tail = l.slice(c);
        // a step or call written after the comment: "at(350, () => {", "fingerTo(f, ...);"
        if (/\b(at|later|dT|setTimeout|fingerTo|tapF)\(\d*[^)]*\)\s*=>|\);\s*(at|later|dT|fingerTo|tapF)\(/.test(tail) && /=> \{[^}]*\}\);/.test(tail)) bad.push(`${f}:${i + 1}`);
      });
      ok(!bad.length, `code after a // comment never runs: ${bad.join(", ")}`);
    },
  },
  {
    name: "every-story-keeps-its-parts-clear-of-the-fade",
    limit: 900000, // (plays every story: minutes, not a hang)
    report: "Nov 29 (17:11), Nov 30: Push notifications sat in a half phone's faded end; Max asked for a check that covers every story made later, and Skip live Shorts was cropped though its swipe runs top to bottom",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), bad = new Set(), swiped = [];
        setPicker(false); quickSection("feed"); await wait(300);
        // every story drawn as a half phone (all of them come from CROP7), so one added later is checked
        // without being listed here
        for (const k of Object.keys(SCN).filter(k => PREF[k] && CROP7[k])) {
          stopScenario(); pairMemo = null; playScenario(k);
          for (const t of [450, 1100, 1900]) {
            await wait(t === 450 ? 450 : t === 1100 ? 650 : 800);
            for (const d of document.querySelectorAll("#canvas .dev.crop7.port")) {
              if (d.querySelector(".sv7") && !swiped.includes(k)) swiped.push(k); // a whole Short swiping: never a half phone
              const b = d.getBoundingClientRect(), kk = b.height / (d.offsetHeight || 1), H = d.clientHeight, cut = +d.dataset.cut || CROP_CUT, top = d.classList.contains("ctop7");
              const edge = top ? b.top + (H - cut - CROP_FADE + d.clientTop) * kk : b.top + (cut + CROP_FADE + d.clientTop) * kk;
              for (const e of d.querySelectorAll(".tgt7:not(.gone7), .new7, .pd7, .show7")) {
                const q = e.getBoundingClientRect(); if (q.height < 2 || q.width < 2 || getComputedStyle(e).visibility === "hidden") continue;
                const over = top ? q.bottom - Math.max(edge, q.top) : Math.min(edge, q.bottom) - q.top;
                if (over > 2) bad.add(`${k} (${over.toFixed(0)} px)`);
              }
            }
          }
        }
        stopScenario(); return { bad: [...bad], swiped };
      });
      ok(!r.bad.length, `a shown part reaches into a half phone's faded end: ${r.bad.join(", ")}`);
      ok(!r.swiped.length, `a story that swipes whole Shorts is drawn as a half phone: ${r.swiped.join(", ")}`);
      await ctx.close();
    },
  },
  {
    name: "sole-list-reset-sits-under-the-toggle",
    report: "Nov 30: Comments carousel filter's Reset took a row of its own in the drop-down; Max wants it under the Off / On toggle, sliding in with the drop-down while the toggle rises, on every such card",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), out = { cards: [] };
        setPicker(false);
        for (const par of ["morphe_hide_comments_carousel", "morphe_hide_feed_flyout_menu", "morphe_hide_account_menu"].filter(k => PREF[k])) {
          setPref(par, true); commit(); goToSetting(par); await wait(1300);
          const q = s => document.querySelector(`[data-row="${par}"] ${s}`), kids = () => document.querySelector(`[data-kids-of="${par}"]`);
          if (q(".kidbtn") && q(".kidbtn").getAttribute("aria-expanded") !== "true") { q(".kidbtn").click(); await wait(600); }
          // (a sub-options pill moved above the toggle, .tpill: the toggle keeps its place under it, Dec 4 card-title fit)
          const c = { par, under: !!q(".side > .sreset .lreset"), ownRow: !!kids()?.querySelector(".lreset, .ttlrow"), pillUp: !!q(".ttl.tpill") };
          const t0 = q(".lt7").getBoundingClientRect().top; c.open = Math.round(q(".sreset").getBoundingClientRect().height);
          q(".kidbtn").click(); const mid = []; for (let i = 0; i < 5; i++) { await wait(45); mid.push([q(".sreset").getBoundingClientRect().height, kids().getBoundingClientRect().height]); }
          await wait(400); c.closed = Math.round(q(".sreset").getBoundingClientRect().height); c.rise = Math.round(q(".lt7").getBoundingClientRect().top - t0);
          c.together = mid.filter(([a, b]) => a > 1 && a < c.open - 1 && b > 1).length; // both part way at the same moments: one clock
          q(".kidbtn").click(); await wait(600); setPref(par, false); commit(); await wait(800);
          const sr = q(".sreset"); c.off = sr ? Math.round(sr.getBoundingClientRect().height) : 0;
          out.cards.push(c);
        }
        return out;
      });
      ok(r.cards.length >= 3, `setup: ${r.cards.length} cards`);
      for (const c of r.cards) {
        ok(c.under && !c.ownRow, `${c.par}: Reset is not under the toggle (${c.under}) or still has its own row (${c.ownRow})`);
        ok(c.open > 20 && c.closed < 2, `${c.par}: Reset does not open and close with the drop-down (${c.open} / ${c.closed} px)`);
        if (c.pillUp) ok(Math.abs(c.rise) < 1, `${c.par}: under the sub-options pill the toggle should keep its place (${c.rise} px)`);
        else ok(c.rise > 4 && c.rise < 24, `${c.par}: the toggle did not rise to centre the pair (${c.rise} px)`);
        ok(c.together >= 2, `${c.par}: Reset and the drop-down do not move together (${c.together} shared frames)`);
        ok(c.off < 2, `${c.par}: Reset shows with the switch off (${c.off} px)`);
      }
      await ctx.close();
    },
  },
];
