"use strict";
// Regression checks, part 7 (in the order they were written; reports from Dec 2 to Dec 2).
// See ../regress.js for how they run and ../README.md for how to add one.
const h = require("../harness.js");
const { routeFonts, fs, path, VE, sleep, open, ok } = h;

module.exports = [
  {
    name: "series-nav-button-off-shows-a-red-x-in-its-place",
    report: "Dec 2 (Max, round 14): \"Series in navigation bar\" hide should just show a red X mark where it would be, not opening something else.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_series_tracker_show_navigation_button"; setPref("morphe_series_tracker", true); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 700)); stopScenario(); select(k, "list");
        await new Promise(r => setTimeout(r, 2200));
        const out = [...document.querySelectorAll("#canvas .dev")].map(d => { const x = d.querySelector(".x7"), slot = d.querySelector(".sn7"); let at = false;
          if (x && slot) { const a = x.getBoundingClientRect(), b = slot.getBoundingClientRect(); at = Math.abs((a.left + a.right) / 2 - (b.left + b.right) / 2) < 3; }
          const pg = d.querySelector(".pg2"); return { x: !!x, at, opened: !!pg && +getComputedStyle(pg).opacity > .5 }; });
        stopScenario(); return { out, vals: duoValues(k).map(v => v[0]) };
      });
      const off = r.vals.findIndex(v => v === false), on = 1 - off;
      ok(r.out[off].x && r.out[off].at && !r.out[off].opened, `Off should mark the Series button's place with a red X and open nothing: ${JSON.stringify(r)}`);
      ok(!r.out[on].x && r.out[on].opened, `On should open the Series page: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "a-setting-morphe-names-after-one-of-its-any-parents-sits-under-it",
    report: "Dec 2 (Max, round 14): \"Use on any external display\" depends on \"Automotive layout on car displays\", so why is it not under it as a child setting. ... patch it so something similar doesn't happen in the future with new settings.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(() => {
        // every setting with several "any" parents whose key extends one of theirs hangs under that one
        const named = Object.keys(PREF).filter(k => { const a = (PREF[k].parents || []).filter(x => x.mode === "any").map(x => x.key); return a.length > 1 && a.some(x => k.startsWith(x + "_")); });
        const wrong = named.filter(k => !k.startsWith(DIRECT_PARENT[k] + "_")).map(k => k + " under " + DIRECT_PARENT[k]);
        const car = "morphe_change_form_factor_car_display_any";
        setPref("morphe_change_form_factor_car_display", false); setPref("morphe_change_form_factor_car_display_hide_navigation_bar", false);
        const need = shortNeed(car);
        setPref("morphe_change_form_factor_car_display_hide_navigation_bar", true); const ok2 = parentsOk(car) && kidVisible(car);
        setPref("morphe_change_form_factor_car_display_hide_navigation_bar", false);
        return { named, wrong, parent: DIRECT_PARENT[car], need, ok2, keywords: DIRECT_PARENT.morphe_hide_keyword_content_phrases || null };
      });
      ok(r.named.length >= 2 && !r.wrong.length, `settings Morphe names after a parent are not under it: ${JSON.stringify(r)}`);
      ok(r.parent === "morphe_change_form_factor_car_display", `Use on any external display is not under Automotive layout on car displays: ${JSON.stringify(r)}`);
      ok(/Automotive layout/.test(r.need) && /Auto-hide navigation bar/.test(r.need) && / or /.test(r.need), `its lock should name both settings that unlock it: ${r.need}`);
      ok(r.ok2, `the other parent alone should still unlock it, and it should show: ${JSON.stringify(r)}`);
      ok(r.keywords === null, `Keywords to hide (several equal parents) should still hang under none of them: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "glass-miniplayer-lock-names-both-minimal-bars-and-its-popup-offers-them",
    report: "Dec 2 (Max, round 14): \"Glass miniplayer\" clearly depends also on \"minimal 2\" or \"minimal\" being selected. a) the yellow text says only \"minimal 2\" is needed. b) the pop up window should show the \"minimal\" or \"minimal 2\" options, on top of the \"glass navigation bar\". c) ... in the pop up window, there's no spacing between \"glass navigation bar\" pill and \"done\" pill.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_miniplayer_glass"; setPref("morphe_miniplayer_type", "MODERN_4"); setPref("morphe_navigation_bar_glass", false); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1200)); stopScenario();
        const need = shortNeed(k), g = document.querySelector(`[data-row="${k}"] [data-goto]`); if (!g) return { need, none: true };
        g.click(); await new Promise(r => setTimeout(r, 900));
        const box = $("dlgBox"), rows = [...box.querySelectorAll(".dlglist [data-row]")].map(e => e.dataset.row), list = box.querySelector(".dlglist"), acts = box.querySelector(".acts"), done = box.querySelector("#dDone");
        const gap = Math.round(done.getBoundingClientRect().top - list.getBoundingClientRect().bottom), minis = [...box.querySelectorAll('[data-set="morphe_miniplayer_type"]')].map(e => e.textContent.trim());
        closeDialog(); return { need, rows, gap, minis };
      });
      ok(/“Minimal”/.test(r.need) && /“Minimal 2”/.test(r.need), `the lock should name Minimal and Minimal 2: ${r.need}`);
      ok(r.rows && r.rows[0] === "morphe_miniplayer_type" && r.rows.includes("morphe_navigation_bar_glass"), `the popup should offer Miniplayer type first, then the glass navigation bar: ${JSON.stringify(r)}`);
      ok(r.minis.includes("Minimal") && r.minis.includes("Minimal 2"), `the popup should show Minimal and Minimal 2: ${JSON.stringify(r)}`);
      ok(r.gap >= 10, `Done should not touch the settings above it: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "any-external-display-story-is-a-monitor-plugged-into-the-phone",
    report: "Dec 2 (Max, round 14): \"Use on any external display\" this animation is not right.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_change_form_factor_car_display_any"; setPref("morphe_change_form_factor_car_display", true); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 700)); stopScenario(); select(k, "list");
        await new Promise(r => setTimeout(r, 1400));
        const out = [...document.querySelectorAll("#canvas .dev")].map(d => ({ monitor: !!d.querySelector(".scr7"), phone: !!d.querySelector(".mph7"), lit: +getComputedStyle(d.querySelector(".cs7")).opacity, auto: !!d.querySelector(".scr7 .cpg7 b") && /Home/.test(d.querySelector(".scr7 .cpg7").textContent.slice(0, 8)) }));
        stopScenario(); return { out, vals: duoValues(k).map(v => v[0]) };
      });
      const off = r.vals.findIndex(v => v === false), on = 1 - off;
      ok(r.out.every(x => x.monitor && x.phone && x.lit > .9), `both sides should be a monitor on a cable from the phone, lit: ${JSON.stringify(r)}`);
      ok(r.out[on].auto && !r.out[off].auto, `On should give the monitor the automotive layout, Off the phone layout: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "a-player-only-phone-keeps-its-cut-when-a-wheel-redraws-it",
    report: "Dec 2 (Max, round 14): Comment font size in portrait, Travel duration, Display area: in portrait they still shift their fade a bit when scrolling the wheel. (PC emulator: each redraw showed the phones whole, then the cut slid back over 0.5 s.)",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const out = {};
        for (const k of ["morphe_niconico_comments_portrait_font_size", "morphe_niconico_comments_portrait_display_area"]) {
          ["morphe_niconico_comments", "morphe_niconico_comments_portrait", "morphe_niconico_comments_separate_portrait"].forEach(x => setPref(x, true)); renderAll();
          setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 700)); stopScenario(); select(k, "list"); await new Promise(r => setTimeout(r, 1200));
          const cuts = () => [...document.querySelectorAll("#canvas .dev.crop7")].map(d => parseFloat(getComputedStyle(d).getPropertyValue("--cut7")) || 0);
          const before = cuts(), seen = [];
          for (const step of [1, 2, 3]) {
            const was = V(k), e = PREF[k]; setPref(k, (+was || 0) + step * (k.endsWith("font_size") ? 1 : -5)); liveScenario(k, was);
            for (let f = 0; f < 12; f++) { await new Promise(r => requestAnimationFrame(r)); seen.push(...cuts()); }
          }
          out[k] = { before, seen, phones: document.querySelectorAll("#canvas .dev.crop7").length };
          stopScenario(); setPref(k, defaults[k]);
        }
        return out;
      });
      for (const [k, v] of Object.entries(r)) {
        ok(v.phones > 0 && v.before.every(c => c > 40), `${k}: its phones should be cut under the player: ${JSON.stringify(v)}`);
        const low = Math.min(...v.seen);
        ok(low >= Math.min(...v.before) - 1, `${k}: a wheel step redraws the phones and their cut should stay put, not grow back from nothing (lowest cut seen ${low} px, settled ${Math.min(...v.before)} px)`);
      }
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "a-list-keeps-its-columns-while-its-lock-opens",
    report: "Dec 2 (Max, round 14): Comments carousel filter: there is a glitch when toggling it on, the toggle animation restarts or there's a weird effect mid animation. Channel tab filter doesn't have it. (PC emulator: under the opening doors the names fell back to equal columns, \"Community\" cut short, and jumped back once the lock had gone.)",
    async run() {
      const { p, ctx, errors } = await open("index.html", { touch: true });
      const k = "morphe_hide_comments_carousel_filter_strings", par = "morphe_hide_comments_carousel";
      const pos = await p.evaluate(async ([k, par]) => {
        theme = "glass"; applyTheme(); setPref(par, false); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1200));
        const row = document.querySelector(`[data-row="${par}"]`), s = row.querySelector(".lt7, .sw"); s.scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 300));
        const b = s.getBoundingClientRect(); return { x: b.x + b.width * .7, y: b.y + b.height / 2 };
      }, [k, par]);
      // (Glass: its doors hold copies of the names; and the list is laid out again mid-opening, as the app's answer does)
      await p.evaluate(k => { window.__cols = []; const t0 = performance.now(); let fitted = false; const loop = () => { const g = document.querySelector(`[data-row="${k}"] .ctl.lch2`); if (g) { window.__cols.push([Math.round(performance.now() - t0), g.style.gridTemplateColumns, !!g.querySelector(".lk7")]); if (!fitted && g.querySelector(".lkcopy")) { fitted = true; fitLines(document.getElementById("list")); } } if (performance.now() - t0 < 2600) requestAnimationFrame(loop); }; loop(); }, k);
      await p.touchscreen.tap(pos.x, pos.y);
      await new Promise(r => setTimeout(r, 2900));
      const cols = await p.evaluate(() => window.__cols);
      const end = cols[cols.length - 1], locked = cols.filter(c => c[2]);
      ok(end && end[1], `the carousel filter's names should end in their own (unequal) columns: ${JSON.stringify(end)}`);
      ok(locked.length > 3, `the lock should have been seen opening: ${locked.length} frames`);
      const changed = [...new Set(cols.filter(c => cols.indexOf(c) > 0 && c[1] !== end[1] && cols.slice(0, cols.indexOf(c)).some(x => x[1] === end[1])).map(c => c[0] + ":" + (c[1] || "equal")))];
      ok(!changed.length, `once the names had their columns they should keep them through the unlock: ${changed.slice(0, 6).join(", ")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "app-view-unlocks-a-child-with-the-tap-not-after-morphes-answer",
    report: "Dec 2 (Max, round 14): Channel tab filter: for some reason only in the app view, it doesn't do the animation as fast as in the web preview. It seems to wait for the toggle to finish before showing the list. (PC: the redraw waited for Morphe's answer, then for the toggle's glide to land, about 0.6 s.)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { touch: true });
      const k = "morphe_hide_channel_tab_filter_strings", par = "morphe_hide_channel_tab";
      const pos = await p.evaluate(async ([k, par]) => {
        setPref(par, false); renderAll(); store.save(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1500));
        const s = document.querySelector(`[data-row="${par}"]`).querySelector(".lt7, .sw"); s.scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 400));
        const sc = document.getElementById("scroller"); for (let i = 0; i < 20; i++) { const b = s.getBoundingClientRect(), e = document.elementFromPoint(b.x + b.width * .7, b.y + b.height / 2); if (e && s.contains(e)) break; sc.scrollTop -= 40; await new Promise(r => setTimeout(r, 120)); }
        const b = s.getBoundingClientRect(); return { x: b.x + b.width * .7, y: b.y + b.height / 2 };
      }, [k, par]);
      await p.evaluate(k => { window.__h = []; window.__draws = 0; const t0 = performance.now(); const loop = () => { const r = document.querySelector(`[data-row="${k}"]`); window.__h.push([Math.round(performance.now() - t0), r ? Math.round(r.getBoundingClientRect().height) : -1, !!(r && r.matches(".dis"))]); if (performance.now() - t0 < 1800) requestAnimationFrame(loop); }; loop(); }, k);
      await p.touchscreen.tap(pos.x, pos.y);
      await new Promise(r => setTimeout(r, 2000));
      const r = await p.evaluate(par => ({ on: V(par), h: window.__h }), par);
      ok(r.on === true, "the tap should turn Hide Channel tab on");
      const h0 = r.h[0][1], moved = r.h.find(x => Math.abs(x[1] - h0) > 2), unl = r.h.find(x => !x[2]);
      ok(unl && unl[0] < 300, `Channel tab filter should unlock with the tap, as in the web preview (unlocked at ${unl && unl[0]} ms)`);
      ok(moved && moved[0] < 300, `its row should start changing with the tap, not after the toggle has landed (first movement at ${moved && moved[0]} ms)`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "app-name-story-shows-the-name-and-custom-types-one-in",
    report: "Dec 2 (Max, round 14): \"App name\" choosing Custom doesn't seem to do anything. shouldn't it open a custom input box or something? read morphe code. (Morphe: Custom is the name given in the App name patch option while patching; the launcher shows it. The story had nothing for App name at all.)",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_custom_branding_name", out = {};
        for (const v of [3, 5]) {
          setPref(k, v); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 700)); stopScenario(); select(k, "list");
          await new Promise(r => setTimeout(r, 3200));
          out[v] = { vals: duoValues(k).map(x => String(x[0])), names: [...document.querySelectorAll("#canvas .dev .anm7")].map(e => e.textContent), crop: [...document.querySelectorAll("#canvas .dev")].map(d => d.classList.contains("crop7")) };
        }
        stopScenario(); setPref(k, defaults[k]); return out;
      });
      const three = r[3], five = r[5], i3 = three.vals.indexOf("3"), i5 = five.vals.indexOf("5");
      ok(three.names[i3] === "YT Morphe" && three.names[1 - i3] === "YouTube", `the name under the icon should be each side's App name: ${JSON.stringify(three)}`);
      ok(five.names[i5] && !/^custom$/i.test(five.names[i5]) && five.names[i5] !== five.names[1 - i5], `Custom should show a name of the user's own typed in, not the word Custom or nothing: ${JSON.stringify(five)}`);
      ok([...three.crop, ...five.crop].every(Boolean), `the home screen shows only its top part (faded half phone): ${JSON.stringify([three.crop, five.crop])}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "app-icon-story-shows-the-app-once-bigger-on-a-faded-half-phone",
    report: "Dec 2 (Max, round 14): App icon: use the faded crop to only show the top or bottom, and make the icon bigger; it doesn't need to show both the dock and the app grid.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_custom_branding_icon"; setPref(k, "DARK"); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 700)); stopScenario(); select(k, "list");
        await new Promise(r => setTimeout(r, 2000));
        const out = [...document.querySelectorAll("#canvas .dev")].map(d => { const k7 = d.getBoundingClientRect().width / d.offsetWidth; return { crop: d.classList.contains("crop7"), apps: d.querySelectorAll(".aic7, .dic7").length, tile: Math.round(d.querySelector(".aic7").getBoundingClientRect().width / k7) }; });
        stopScenario(); setPref(k, defaults[k]); return out;
      });
      ok(r.length === 2 && r.every(d => d.crop), `both phones should be faded half phones: ${JSON.stringify(r)}`);
      ok(r.every(d => d.apps === 1), `the app should be on the home screen once, not in the grid and the dock: ${JSON.stringify(r)}`);
      ok(r.every(d => d.tile >= 20), `the icon should be bigger (was 16 px of the phone's 92): ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "notification-icon-shade-opens-in-half-the-time",
    report: "Dec 2 (Max, round 14): Notification icon: reduce the animation time to show the notification shade by half.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_custom_branding_notification_icon", e = entriesFor(k); setPref(k, e[e.length - 1].value); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 700)); stopScenario(); select(k, "list");
        const st = scStretch; await new Promise(r => setTimeout(r, 1250 * st));
        const a = [...document.querySelectorAll("#canvas .sh7n")].flatMap(s => s.getAnimations()).map(x => x.effect.getTiming().duration / st);
        stopScenario(); setPref(k, defaults[k]); return a;
      });
      ok(r.length && r.every(d => d <= 215), `the shade should slide down in about 210 ms (was 420): ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "glass-wheels-keep-their-numbers-while-they-turn",
    report: "Dec 2 (Max, round 14): \"Glass navigation bar bottom margin\" when scrolling this in web preview, the numbers on the wheel disappear. this is what I reported a while ago seeing on my phone. (Every wheel in the glass design: the bent copy's filter was 40 px across.)",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const out = [];
      for (const k of ["morphe_navigation_bar_glass_bottom_margin", "morphe_niconico_comments_portrait_font_size"]) {
        const r = await p.evaluate(async k => {
          theme = "glass"; applyTheme(); ["morphe_navigation_bar_glass", "morphe_niconico_comments", "morphe_niconico_comments_portrait", "morphe_niconico_comments_separate_portrait"].forEach(x => setPref(x, true)); setPref("morphe_hide_navigation_bar", false); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1000));
          const w = document.querySelector(`[data-wheel="${k}"]`); w.scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 400));
          const sc = document.getElementById("scroller"); for (let i = 0; i < 20; i++) { const b = w.getBoundingClientRect(), e = document.elementFromPoint(b.x + b.width / 2, b.y + b.height / 2); if (e && w.contains(e)) break; sc.scrollTop += 40; await new Promise(r => setTimeout(r, 120)); }
          const b = w.getBoundingClientRect(); return { x: b.x + b.width / 2, y: b.y + b.height / 2, gt: $("phone").dataset.gt };
        }, k);
        await p.mouse.move(r.x, r.y); await p.mouse.down();
        const seen = [];
        for (let i = 1; i <= 16; i++) {
          await p.mouse.move(r.x, r.y - 12 * i); await sleep(30);
          seen.push(await p.evaluate(k => { const w = document.querySelector(`[data-wheel="${k}"]`); if (!w.classList.contains("wbend")) return null; const m = w.querySelector(".wmag"), id = (m.style.filter.match(/#(\w+)/) || [])[1], f = id && document.getElementById(id); return { fw: f ? +f.getAttribute("width") : 0, fh: f ? +f.getAttribute("height") : 0, w: m.offsetWidth, h: m.offsetHeight, shown: getComputedStyle(m).visibility }; }, k));
        }
        await p.mouse.up(); await sleep(600);
        out.push([k, r.gt, seen.filter(Boolean)]);
      }
      for (const [k, gt, bent] of out) {
        ok(bent.length > 0, `${k}: the wheel should bend while it turns in the glass design (gt ${gt})`);
        ok(bent.every(b => b.shown === "visible" && b.fw >= b.w && b.fh >= b.h && b.w > 0), `${k}: the bent copy of the numbers should be shown whole, its filter at least the drum's size: ${JSON.stringify(bent.slice(0, 2))}`);
      }
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "glass-nav-bar-edge-and-bottom-margin-change-the-preview-live",
    report: "Dec 2 (Max, round 14): \"Glass navigation bar edge\" you said this has a preview but nothing happens except the \"preview unsupported yet\". \"glass navigation bar bottom margin\" changing this setting does not update live.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        setPref("morphe_navigation_bar_glass", true); setPref("morphe_hide_navigation_bar", false); renderAll(); setPicker(false);
        const bar = () => document.querySelector("#stage .navbar.glassnav"), out = {};
        const k = "morphe_navigation_bar_glass_bottom_margin"; goToSetting(k); await new Promise(r => setTimeout(r, 900)); select(k, "list"); await new Promise(r => setTimeout(r, 600));
        const y0 = bar().getBoundingClientRect().bottom; const src = document.querySelector(`[data-row="${k}"] .wsrc`); src.dataset.before = src.value; src.value = "40"; src.dispatchEvent(new Event("input", { bubbles: true })); await new Promise(r => setTimeout(r, 900)); const y1 = bar().getBoundingClientRect().bottom;
        out.margin = { y0, y1, k: bar().getBoundingClientRect().width / bar().offsetWidth }; setPref(k, 0);
        const e = "morphe_navigation_bar_glass_edge";
        setPref(e, true); renderAll(); await new Promise(r => setTimeout(r, 300)); const on = getComputedStyle(bar()).borderTopColor;
        setPref(e, false); renderAll(); await new Promise(r => setTimeout(r, 300)); const off = getComputedStyle(bar()).borderTopColor;
        out.edge = { on, off }; setPref(e, true);
        out.known = ["morphe_navigation_bar_glass_edge", k].map(x => !unsupported(x));
        return out;
      });
      ok(r.margin.y0 - r.margin.y1 >= 30 * r.margin.k, `bottom margin 40 should lift the glass bar by 40 dp in the live preview: ${JSON.stringify(r.margin)}`);
      ok(r.edge.on !== r.edge.off && /, 0\)$|transparent/.test(r.edge.off), `Glass navigation bar edge Off should draw no light edge: ${JSON.stringify(r.edge)}`);
      ok(r.known.every(Boolean), `both settings should have a preview, not \"Preview unsupported yet\": ${JSON.stringify(r.known)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "device-pills-sit-in-one-even-grid",
    report: "Dec 2 (Max, round 14): screenshot 1 shows issues with the preview pills being a) poorly organized and b) poorly spaced/overlapped. (Phone, Phone landscape, Tablet on a row, Desktop alone, App view touching it.)",
    async run() {
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 1400, height: 900 } });
      const r = await p.evaluate(() => [...document.querySelectorAll("#inspector .devices .btn")].filter(b => b.offsetWidth).map(b => { const x = b.getBoundingClientRect(); return { t: b.textContent.trim(), l: Math.round(x.left), r: Math.round(x.right), top: Math.round(x.top), b: Math.round(x.bottom), w: Math.round(x.width) }; }));
      ok(r.length === 5 && r.some(x => x.t === "App view"), `the four devices and App view: ${JSON.stringify(r.map(x => x.t))}`);
      const rows = [...new Set(r.map(x => x.top))].sort((a, b) => a - b), gaps = rows.slice(1).map((t, i) => t - r.find(x => x.top === rows[i]).b);
      ok(gaps.every(g => g >= 6), `rows should have a gap between them, not touch: ${JSON.stringify(gaps)}`);
      ok(new Set(r.map(x => x.w)).size === 1, `the pills should be one width, in columns: ${JSON.stringify(r.map(x => x.t + " " + x.w))}`);
      ok(r.every(a => r.every(b => a === b || a.r <= b.l || b.r <= a.l || a.b <= b.top || b.b <= a.top)), "no pill overlaps another");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "series-hide-side-cross-flashes",
    report: "Dec 2 (Max, round 15): \"Series in navigation bar\" make the cross on the \"hide\" side flash. (Show Series in navigation bar, Off side: the red X blinks.)",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_series_tracker_show_navigation_button"; setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list");
        await new Promise(r => setTimeout(r, 1100 * scStretch));
        const xs = [...document.querySelectorAll("#canvas .x7")];
        const out = { xs: xs.length, blinks: xs.map(x => x.getAnimations().filter(a => (a.effect.getTiming().iterations || 1) >= 2 && a.effect.getKeyframes().some(f => +f.opacity < .5)).length) };
        stopScenario(); return out;
      });
      ok(r.xs >= 1, `the Off side should mark the missing Series button with an X: ${JSON.stringify(r)}`);
      ok(r.blinks.every(n => n > 0), `the X should blink a few times once it is in: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "any-external-display-on-shows-the-monitor-as-a-car-display",
    report: "Dec 2 (Max, round 15): \"Use on any external display\" it shows a Tv...not a car and it's not made clear what the ON option does in the animation. (Morphe CAR_DISPLAY_ANY: every other display, a TV or monitor too, counts as a car display: a car badge on the On side only.)",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_change_form_factor_car_display_any"; if (PREF.morphe_change_form_factor_car_display) setPref("morphe_change_form_factor_car_display", true); renderAll();
        setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list");
        await new Promise(r => setTimeout(r, 1400 * scStretch));
        const sides = [...document.querySelectorAll("#canvas .dl7")].map(c => ({ label: c.querySelector("span").textContent.trim(), badge: [...c.querySelectorAll(".mcar7")].map(b => +getComputedStyle(b).opacity) }));
        stopScenario(); return sides;
      });
      const off = r.find(s => /off/i.test(s.label)), on = r.find(s => /on/i.test(s.label) && s !== off);
      ok(off && on, `both sides should be drawn: ${JSON.stringify(r)}`);
      ok(!off.badge.length, `Off: the monitor is not a car display, no car badge: ${JSON.stringify(r)}`);
      ok(on.badge.length === 1 && on.badge[0] > .9, `On: the monitor gets a car badge, Morphe counts it as a car display: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "app-name-home-screen-has-three-columns-and-custom-says-what-it-needs",
    report: "Dec 2 (Max, round 15): \"App name\" reduce the homescreen to 3 columns instead of 4 to fit more text and better visibility. Custom: \"this must be made clear when pressing but patching was not done, otherwise it silently does nothing and users get confused.\"",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_custom_branding_name", e = entriesFor(k), custom = e[e.length - 1];
        setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list");
        await new Promise(r => setTimeout(r, 900 * scStretch));
        const grids = [...document.querySelectorAll("#canvas .anm7")].map(n => { const g = n.closest("[style*='grid-template-columns']"); return g ? getComputedStyle(g).gridTemplateColumns.split(" ").length : 0; });
        const fs = [...document.querySelectorAll("#canvas .anm7")].map(n => parseFloat(getComputedStyle(n).fontSize));
        stopScenario();
        const sumOf = () => (document.querySelector(`[data-row="${k}"] .sum`) || {}).textContent || "";
        setPref(k, defaults[k]); renderAll(); const plain = sumOf();
        setPref(k, custom.value); renderAll(); const onCustom = sumOf();
        setPref(k, defaults[k]); renderAll();
        return { grids, fs, custom: custom.label, plain, onCustom };
      });
      ok(r.grids.length && r.grids.every(n => n === 3), `the home screen should have 3 columns: ${JSON.stringify(r.grids)}`);
      ok(r.fs.every(f => f > 5.4), `the names under the icons should read larger than before (5.4 px): ${JSON.stringify(r.fs)}`);
      ok(/^custom$/i.test(r.custom), `the last App name choice should be Custom: ${r.custom}`);
      ok(/patch option/i.test(r.onCustom) && !/patch option/i.test(r.plain), `Custom without a name given while patching should say what it needs: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "hidden-parts-leave-soon-after-the-tap",
    report: "Dec 2 (Max, rounds 15-16): \"Channel tab filter\" choosing to hide has a delay in terms of the UI icon disappearing. Then: why is there a delay at all? remove it, this is not how other UI element toggles work in other screens. copy the behaviour. (Every outline-then-remove story.)",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_hide_channel_tab_filter_strings"; setPref("morphe_hide_channel_tab", true); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300));
        let gone = 0; const t0 = performance.now(); select(k, "list");
        await new Promise(res => { const loop = () => { if (document.querySelector("#canvas .gone7")) { gone = performance.now() - t0; return res(); } if (performance.now() - t0 > 4000) return res(); requestAnimationFrame(loop); }; loop(); });
        const st = scStretch; stopScenario(); setPref("morphe_hide_channel_tab", defaults.morphe_hide_channel_tab); return { gone, st };
      });
      ok(r.gone > 0, `the filtered tabs should be removed in the story: ${JSON.stringify(r)}`);
      ok(r.gone < 200, `the tabs should start going at once, as a toggle hides a part in the main preview (was about 600 ms, before that 900): gone at ${Math.round(r.gone)} ms, stretch ${r.st}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "glass-light-cards-stand-out-from-the-list",
    report: "Dec 2 (Max, round 15): in light mode I need better contrast specifically between setting pills, aka background of the settings list. only in the glass design",
    async run() {
      const { p, ctx, errors } = await open("index.html", { light: true });
      const r = await p.evaluate(async () => {
        theme = "glass"; applyTheme(); setYtTheme("light"); await new Promise(r => setTimeout(r, 300));
        const cs = getComputedStyle($("phone")), card = cs.getPropertyValue("--g-card").trim(), bg = cs.getPropertyValue("--g-bg").trim();
        const probe = document.createElement("i"); document.body.appendChild(probe); const rgb = c => { probe.style.color = ""; probe.style.color = c; return getComputedStyle(probe).color.match(/[\d.]+/g).map(Number); };
        const b = rgb(bg), c = rgb(card); probe.remove(); const a = c[3] === undefined ? 1 : c[3];
        const mix = c.slice(0, 3).map((v, i) => v * a + b[i] * (1 - a));
        const lum = x => { const l = x.map(v => { v /= 255; return v <= .03928 ? v / 12.92 : ((v + .055) / 1.055) ** 2.4; }); return .2126 * l[0] + .7152 * l[1] + .0722 * l[2]; };
        return { card, bg, ratio: (lum(mix) + .05) / (lum(b.slice(0, 3)) + .05), lite: $("phone").classList.contains("lite") };
      });
      ok(r.lite, "setup: the phone should be in light mode");
      ok(r.ratio >= 1.3, `a card should stand out from the list ground in Glass light (contrast ${r.ratio.toFixed(2)}, was 1.00): ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "docked-miniplayer-does-not-start-over-on-a-toggle",
    report: "Dec 2 (Max, round 15): \"Docked miniplayer\" why does the animation restart/reset every toggle...there's no use for it.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_miniplayer_docked", wait = ms => new Promise(r => setTimeout(r, ms));
        setPref("morphe_miniplayer_type", "MINIMAL_BAR"); renderAll(); setPicker(false); goToSetting(k); await wait(300);
        const ok0 = parentsOk(k);
        const pos = () => [...document.querySelectorAll("#canvas .mb7")].map(m => { const b = m.getBoundingClientRect(); return Math.round(b.width) + "/" + Math.round(b.bottom); }).join(" ");
        select(k, "list"); await wait(120); const opened = pos(); await wait(1600 * scStretch); const settled = pos();
        const seen = [];
        for (const round of [0, 1]) { const b = V(k); setPref(k, !b); afterChange(k, b, true); for (const gap of [40, 260, 400]) { await wait(gap); seen.push(pos()); } } // 40, 300 and 700 ms after each toggle
        await wait(6000); seen.push(pos());
        stopScenario(); setPref(k, false); setPref("morphe_miniplayer_type", defaults.morphe_miniplayer_type); renderAll();
        return { ok0, opened, settled, seen };
      });
      ok(r.ok0, "setup: Docked miniplayer should be available with the Minimal miniplayer");
      ok(r.opened !== r.settled, `selecting the card should still show the glide once: ${JSON.stringify(r)}`);
      ok(r.seen.every(s => s === r.settled), `a toggle (or the next round) should not put the bars back and glide again: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "zone-speed-swipe-fills-the-bar-to-8x",
    report: "Dec 2 (Max, round 16): \"Left/Right/Top swipe gesture\" then the animation must reach 8x...to reach the bar, like on the others.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_swipe_right_zone"; setPref(k, "SPEED"); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list");
        let p = 0, txt = ""; const t0 = performance.now();
        while (performance.now() - t0 < 1400) { const h = $("hud"), v = h && parseFloat(h.style.getPropertyValue("--p")); if (v > p) { p = v; txt = (h.querySelector(".hv") || {}).textContent; } await new Promise(r => setTimeout(r, 25)); }
        setPref(k, defaults[k]); renderAll(); return { p, txt };
      });
      ok(r.p >= 99 && r.txt === "8.00", `the speed swipe should run up to 8x and fill the bar, as volume and brightness fill theirs: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "keep-player-below-display-cutout-is-animated",
    report: "Dec 2 (Max, round 16): \"Keep player below display cutout\" make animation.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_hide_status_bar_avoid_cutout"; setPref("morphe_hide_status_bar", true); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list");
        await new Promise(r => setTimeout(r, 1600 * scStretch));
        const sides = [...document.querySelectorAll("#canvas .dl7")].map(c => { const d = c.querySelector(".dev"), v = c.querySelector(".wv7"), cam = c.querySelector(".cam7"); return { label: c.querySelector("span").textContent.trim(), top: v ? Math.round(v.getBoundingClientRect().top - d.getBoundingClientRect().top - d.clientTop) : null, cam: !!cam, bar: c.querySelector(".sb7") ? +getComputedStyle(c.querySelector(".sb7")).opacity : null }; });
        stopScenario(); setPref("morphe_hide_status_bar", defaults.morphe_hide_status_bar); return { story: !!SCN[k], sides };
      });
      ok(r.story, "the setting should have a story");
      const off = r.sides.find(s => /off/i.test(s.label)), on = r.sides.find(s => s !== off);
      ok(off && on && off.cam && on.cam, `both phones should have the camera cutout: ${JSON.stringify(r)}`);
      ok(off.bar < .1 && on.bar < .1, `the status bar should be hidden on both: ${JSON.stringify(r)}`);
      ok(on.top - off.top >= 5 && off.top < on.top / 3, `Off: the video under the cutout at the top; On: below it, an empty bar left: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "app-name-names-fit-their-column",
    report: "Dec 2 (Max, round 16): \"App name\" improve spacing usage of the three columns, as on the preview \"youtube\" appears cut off on the second column.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_custom_branding_name", out = []; setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300));
        for (const e of entriesFor(k)) { setPref(k, e.value); select(k, "list"); playScenario(k); await new Promise(r => setTimeout(r, 1800 * scStretch));
          document.querySelectorAll("#canvas .anm7").forEach(n => out.push({ v: e.label, t: n.textContent, w: [n.scrollWidth, n.clientWidth], h: [n.scrollHeight, n.clientHeight] })); }
        stopScenario(); setPref(k, defaults[k]); return out;
      });
      const cut = r.filter(x => x.w[0] > x.w[1] || x.h[0] > x.h[1]);
      ok(r.length >= 4 && !cut.length, `every app name should show whole under its icon: ${JSON.stringify(cut.length ? cut : r.slice(0, 2))}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "take-me-lands-high-and-brings-you-back-centred",
    report: "Dec 2 (Max, round 16): \"Docked miniplayer\" locked: the \"take me there\" button. a) change text to \"Take me\"; b) when the target of \"take me\" is present on screen, center it to the upper center area, instead of the center. c) when the target is on the same page, after taking the user there, if the user enables that dependency setting, the user is brought back to centering the setting that got unlocked from it.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_miniplayer_docked", par = "morphe_miniplayer_type", w = ms => new Promise(r => setTimeout(r, ms)), out = {};
        const mid = key => { const row = document.querySelector(`[data-row="${key}"]`), s = $("scroller").getBoundingClientRect(), st = $("stick").getBoundingClientRect(), b = row.getBoundingClientRect(); return Math.round(((b.top + b.bottom) / 2 - st.bottom) / (s.bottom - st.bottom) * 100); };
        setPref(par, defaults[par]); renderAll(); setPicker(false); goToSetting(k); await w(1500);
        const g = document.querySelector(`[data-row="${k}"] .goto`); out.text = g && g.textContent.trim(); g.click(); await w(1500);
        out.sel1 = selected; out.mid1 = mid(par);
        const mo = [...document.querySelectorAll(`[data-row="${par}"] .opt`)].find(o => o.textContent.trim() === "Minimal"); mo.click(); await w(2500);
        out.sel2 = selected; out.mid2 = mid(k); out.ok = parentsOk(k);
        setPref(par, defaults[par]); renderAll(); return out;
      });
      ok(r.text === "Take me", `the button should read "Take me": ${JSON.stringify(r)}`);
      ok(r.sel1 === "morphe_miniplayer_type" && r.mid1 >= 20 && r.mid1 <= 40, `Take me should land its target in the upper middle of the list (about 30%), not the middle: ${JSON.stringify(r)}`);
      ok(r.ok && r.sel2 === "morphe_miniplayer_docked" && r.mid2 >= 42 && r.mid2 <= 58, `unlocking should bring you back to the unlocked card, centred: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "a-flash-on-a-moving-part-ends-without-a-jump",
    report: "Dec 2 (Max, round 17): \"App name\" opening animation when \"custom\" is chosen has regressed, it has a hitch at the end of it. (A part's flash copied its moving transform and held it, then jumped at the end; every flashed part.)",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_custom_branding_name", e = entriesFor(k), cust = e[e.length - 1];
        setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1500));
        const opt = [...document.querySelectorAll(`[data-row="${k}"] .opt`)].find(o => o.textContent.trim() === cust.label);
        const ys = []; const t0 = performance.now(); opt.click();
        await new Promise(res => { const f = () => { const ls = [...document.querySelectorAll("#canvas .anm7")]; ys.push(ls.map(n => { n._id = n._id || Math.random(); const c = getComputedStyle(n); return [n._id, new DOMMatrix(c.transform).m42, +c.opacity]; })); if (performance.now() - t0 < 2400) requestAnimationFrame(f); else res(); }; f(); });
        stopScenario(); setPref(k, defaults[k]); renderAll();
        let jump = 0; for (let i = 1; i < ys.length; i++) for (const [id, y] of ys[i]) { const was = ys[i - 1].find(x => x[0] === id); if (was && was[2] > .5 && Math.abs(y - was[1]) > 1.5) (window.__j = window.__j || []).push([i, was[1], y]); if (was && was[2] > .5) jump = Math.max(jump, Math.abs(y - was[1])); } // the same label, frame to frame, while it can be seen (a redraw brings new ones; a name swaps while faded out)
        return { frames: ys.length, jump, at: window.__j };
      });
      ok(r.frames > 20, `setup: ${JSON.stringify(r)}`);
      ok(r.jump < 1.5, `a name label jumps ${r.jump.toFixed(2)} px in one frame while it rises in (the flash held its moving place, then let go): ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "the-way-back-after-take-me-cannot-be-interrupted",
    report: "Dec 2 (Max, round 17): when user is animated back to the setting after enabling the dependency, do not allow that to be interruptible. the user can't cancel this action, they must be directed back.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      await p.evaluate(async () => {
        const k = "morphe_miniplayer_docked", par = "morphe_miniplayer_type";
        setPref(par, defaults[par]); renderAll(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1500));
        document.querySelector(`[data-row="${k}"] .goto`).click(); await new Promise(r => setTimeout(r, 1500));
        [...document.querySelectorAll(`[data-row="${par}"] .opt`)].find(o => o.textContent.trim() === "Minimal").click();
      });
      // the user tries to scroll away and pick another card on the way back
      for (const t of [150, 500, 900, 1300]) { await sleep(t === 150 ? 150 : 350); await p.mouse.move(206, 700); await p.mouse.wheel(0, -400); await p.mouse.click(206, 650); }
      await sleep(1600);
      const r = await p.evaluate(() => {
        const k = "morphe_miniplayer_docked", row = document.querySelector(`[data-row="${k}"]`), s = $("scroller").getBoundingClientRect(), st = $("stick").getBoundingClientRect(), b = row.getBoundingClientRect();
        const out = { sel: selected, mid: Math.round(((b.top + b.bottom) / 2 - st.bottom) / (s.bottom - st.bottom) * 100), ok: parentsOk(k), free: !document.documentElement.classList.contains("guided") };
        setPref("morphe_miniplayer_type", defaults.morphe_miniplayer_type); renderAll(); return out;
      });
      ok(r.ok && r.sel === "morphe_miniplayer_docked" && r.mid >= 40 && r.mid <= 60, `the way back should end on the unlocked card, centred, whatever the user does on the way: ${JSON.stringify(r)}`);
      ok(r.free, `input should be let through again once the card is in place: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "a-card-whose-description-grows-grows-once-without-a-jump",
    report: "Dec 2 (Max, round 17 then 'not fixed'): App name: picking Custom opens the card with a hitch at the end (the card grew to its folded height, then jumped the rest when the longer description had unfolded)",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const k = "morphe_custom_branding_name", e = entriesFor(k), cust = e[e.length - 1];
        setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1500));
        const opt = [...document.querySelector(`#list [data-row="${k}"]`).querySelectorAll(".opt")].find(o => o.textContent.trim() === cust.label);
        const hs = []; const t0 = performance.now();
        await new Promise(done => { const f = () => { const row = document.querySelector(`#list [data-row="${k}"]`); hs.push(row ? row.getBoundingClientRect().height : 0); if (performance.now() - t0 < 900) requestAnimationFrame(f); else done(); }; opt.click(); requestAnimationFrame(f); });
        const steps = hs.slice(1).map((h, i) => h - hs[i]);
        return { first: hs[0], last: hs[hs.length - 1], maxStep: Math.max(...steps), dips: steps.filter(d => d < -.5).length, hs: hs.map(Math.round).join(",") };
      });
      ok(r.last - r.first > 20, `the card should grow (its description gets longer): ${JSON.stringify(r)}`);
      ok(r.maxStep < 25, `the card jumps ${Math.round(r.maxStep)} px in one frame: ${r.hs}`);
      ok(!r.dips, `the card shrinks back on the way: ${r.hs}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "speed-swipe-sensitivity-changes-how-far-the-speed-bar-fills",
    report: "Dec 2 (Max, round 11): the speed swipe sensitivity does not adjust animation? possible to implement?",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(() => { const at = s => { setPref("morphe_swipe_speed_sensitivity", s); return [speedFill(1), speedAt(1)]; }; const o = { s5: at(5), s10: at(10), s40: at(40) }; setPref("morphe_swipe_speed_sensitivity", 10); return o; });
      ok(r.s5[0] > r.s10[0] && r.s10[0] > r.s40[0] && r.s5[1] !== r.s40[1], `the speed bar does not follow the sensitivity: ${JSON.stringify(r)}`);
      ok(Math.abs(r.s10[0] - (2 - .25) / 7.75) < .01, `the speed bar is not filled as Morphe fills it (speed between 0.25x and 8x): ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "renamed-morphe-settings-keep-their-previews",
    report: "Dec 2 (Max): update the settings list to Morphe 2.5.0-dev.8 (14 settings were renamed upstream: their previews follow the new names)",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(() => ["morphe_comment_search", "morphe_hide_comments_preview_comment_cards", "morphe_hide_shorts_live_streams", "morphe_hide_live_chat_gift_button", "morphe_hide_live_chat_timed_reactions", "morphe_hide_comments_none_yet", "morphe_hide_live_chat_donators_bar"]
        .filter(k => !PREF[k] || !(A[k] || (typeof SCN !== "undefined" && SCN[k])) || isNewKey(k)));
      ok(!r.length, `renamed settings without their preview (or tagged New): ${r.join(", ")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "custom-font-file-names-what-it-needs",
    report: "Dec 2 (Max, round 8): \"Custom font file\" reports a yellow \"not available with the current settings\" and pressing reveals \"not available right now\"",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(() => ({ ok: parentsOk("morphe_custom_font_file"), need: needText("morphe_custom_font_file").replace(/<[^>]*>/g, ""), blocker: blockerOf("morphe_custom_font_file") }));
      ok(!r.ok && r.blocker === "morphe_custom_font_type" && /Font/.test(r.need) && /Custom/i.test(r.need), `Custom font file does not say it needs Font set to Custom font file: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "app-webview-draws-small-text-at-its-size",
    report: "Dec 2 (Max, round 8): \"Settings search history\": on the phone the pill that says \"search settings\" is cut in two lines, while in the app/web preview it doesn't happen",
    async run() {
      // (Android's WebView draws text under 8 px at 8 px unless its minimum font size is lowered: the preview's
      // small story text came out wider on the phone; a headless browser has no such minimum, so this reads the app's code)
      const java = fs.readFileSync(path.join(VE, "..", "extensions/visualeditor/src/main/java/app/morphe/extension/youtube/visualeditor/WebEditorDialog.java"), "utf8");
      ok(/setMinimumFontSize\(1\)/.test(java) && /setMinimumLogicalFontSize\(1\)/.test(java), "the editor's WebView keeps Android's 8 px minimum font size");
    },
  },
  {
    name: "settings-menu-filter-opens-the-editors-own-dialog",
    report: "Dec 2 (Max, round 8): \"Settings menu filter\" doesn't open in the preview; on the phone it opens a menu that doesn't follow our design language",
    async run() {
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 412, height: 915 } });
      await p.evaluate(async () => { setPicker(false); goToSetting("morphe_settings_menu_filter"); await new Promise(r => setTimeout(r, 1500)); });
      const pill = await p.$('#list [data-act="morphe_settings_menu_filter"]'); ok(pill, "setup: Settings menu filter has no button");
      await pill.click(); await sleep(700);
      const r1 = await p.evaluate(() => ({ open: $("dlg").classList.contains("open"), rows: document.querySelectorAll("#dlgBox .mfrow").length, sw: document.querySelectorAll("#dlgBox .mfrow .lt7").length, reset: $("mfReset")?.disabled }));
      ok(r1.open && r1.rows > 5 && r1.sw === r1.rows, `the filter did not open as a dialog of rows with switches: ${JSON.stringify(r1)}`);
      ok(r1.reset === true, "Reset is not greyed out while nothing is filtered");
      await (await p.$("#dlgBox .mfrow.cat .lt7")).click(); await sleep(500);
      const r2 = await p.evaluate(() => ({ dim: document.querySelectorAll("#dlgBox .mfrow.dim").length, reset: $("mfReset").disabled }));
      ok(r2.dim > 0 && !r2.reset, `hiding a group did not lock its items or enable Reset: ${JSON.stringify(r2)}`);
      await (await p.$("#mfOk")).click(); await sleep(500);
      const r3 = await p.evaluate(() => ({ v: state.morphe_settings_menu_filter_strings, pend: pendingRestart() }));
      ok(r3.v && r3.pend.includes("morphe_settings_menu_filter_strings"), `OK did not keep the filter for the restart: ${JSON.stringify(r3)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "colour-picker-fits-the-room-it-has",
    report: "Dec 2 (Max, round 8): the colour pickers spawn with UI items cut off if there's not enough bottom space but fine if there's sufficient; make the boxes adjust correctly based on space",
    async run() {
      for (const h of [600, 540]) {
        const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: h }, touch: true });
        const r = await p.evaluate(async () => {
          ensureMod(); setPref("morphe_custom_snackbar_theme", true); commit();
          const k = "morphe_custom_snackbar_stroke_color"; setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1300));
          select(k, "list"); colorPop(k); await new Promise(r => setTimeout(r, 900));
          const b = $("dlgBox"), a = b.querySelector(".acts").getBoundingClientRect();
          return { open: $("dlg").classList.contains("open"), over: b.scrollHeight - b.clientHeight, actsBottom: Math.round(a.bottom), vh: innerHeight, boxTop: Math.round(b.getBoundingClientRect().top) };
        });
        ok(r.open, `${h}: setup: the colour picker did not open`);
        ok(r.over <= 0 && r.actsBottom <= r.vh && r.boxTop >= 0, `${h} px tall screen: the colour picker is cut off: ${JSON.stringify(r)}`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "typing-follows-the-keyboard-and-drops-when-it-closes",
    report: "Dec 2 (Max, round 8): for all the UI items where you type: a) they don't go back down automatically on keyboard close, just stay floating near the top bar; b) adjust them to the keyboard top edge instead, dynamically for any keyboard app and height",
    async run() {
      const kbOpen = (p, px) => p.setViewportSize({ width: 412, height: 915 - px }); // (the app shrinks the page to end at the keyboard)
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const tapSel = async s => { const xy = await p.evaluate(s => { const r = document.querySelector(s).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, s); await p.touchscreen.tap(xy[0], xy[1]); };
      // a list's Add field
      const sel = "[data-lin=morphe_custom_filter_strings]";
      await p.evaluate(() => { setPref("morphe_custom_filter", true); renderAll(); setPicker(false); goToSetting("morphe_custom_filter_strings"); }); await sleep(1500);
      await p.evaluate(s => { document.querySelector(s).scrollIntoView({ block: "end" }); $("scroller").scrollTop += 120; }, sel); await sleep(500);
      const card = () => p.evaluate(s => { const e = document.querySelector(s), c = e.closest(".group > *") || e.closest(".row"), r = c.getBoundingClientRect(); return { bottom: Math.round(r.bottom), vh: innerHeight, focus: document.activeElement === e, lifted: c.classList.contains("typing7") }; }, sel);
      await tapSel(sel); await sleep(150);
      for (const px of [330, 380]) { await kbOpen(p, px); await sleep(900); const c = await card(); ok(c.focus && c.lifted && Math.abs(c.vh - 8 - c.bottom) <= 2, `list box, ${px} px keyboard: the card does not sit on the keyboard's top edge: ${JSON.stringify(c)}`); }
      await kbOpen(p, 0); await sleep(900);
      const gone = await card(); ok(!gone.focus && !gone.lifted, `list box: the card stayed up after the keyboard closed: ${JSON.stringify(gone)}`);
      // a text setting's dialog
      const k = "morphe_aislist_submit_username";
      await p.evaluate(k => { setPref("morphe_aislist_submit_flyout_menu", true); renderAll(); setPicker(false); goToSetting(k); }, k); await sleep(1500);
      await p.evaluate(k => document.querySelector(`[data-txtbtn="${k}"]`).scrollIntoView({ block: "center" }), k); await sleep(400);
      await tapSel(`[data-txtbtn="${k}"]`); await sleep(800); await tapSel("#dText"); await sleep(150);
      await kbOpen(p, 330); await sleep(900);
      const d = await p.evaluate(() => ({ bottom: Math.round($("dlgBox").getBoundingClientRect().bottom), vh: innerHeight, focus: document.activeElement === $("dText") }));
      ok(d.focus && Math.abs(d.vh - 8 - d.bottom) <= 2, `text dialog: it does not sit on the keyboard's top edge: ${JSON.stringify(d)}`);
      await kbOpen(p, 0); await sleep(900);
      const d2 = await p.evaluate(() => ({ focus: document.activeElement === $("dText"), lifted: $("dlgBox").classList.contains("dtyping") }));
      ok(!d2.focus && !d2.lifted, `text dialog: it stayed up after the keyboard closed: ${JSON.stringify(d2)}`);
      await p.evaluate(() => closeDialog()); await sleep(600);
      // the colour picker's hex box: the picker ends above the keyboard, whole
      await p.evaluate(async () => { ensureMod(); setPref("morphe_seekbar_custom_color", true); commit(); select("morphe_seekbar_custom_color_accent", "list"); colorPop("morphe_seekbar_custom_color_accent"); await new Promise(r => setTimeout(r, 800)); });
      await tapSel("#cpHex"); await sleep(150); await kbOpen(p, 330); await sleep(900);
      const c = await p.evaluate(() => ({ bottom: Math.round($("dlgBox").getBoundingClientRect().bottom), vh: innerHeight, over: $("dlgBox").scrollHeight - $("dlgBox").clientHeight }));
      ok(c.bottom <= c.vh && c.over <= 0, `colour picker: cut off by the keyboard: ${JSON.stringify(c)}`);
      await kbOpen(p, 0); await sleep(900);
      ok(await p.evaluate(() => document.activeElement !== $("cpHex")), "colour picker: the hex box kept the keyboard after it closed");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "search-comments-off-marks-the-missing-button",
    report: "Dec 2 (Max, engine review): Search comments: \"Not searchable\" can be removed and a simple flashing red cross can substitute it in the position where the icon would be expected when ON.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        await play("morphe_comment_search", 1100);
        const xs = [...side(0).querySelectorAll(".x7")], out = { xs: xs.length, blinks: xs.map(x => x.getAnimations().filter(a => (a.effect.getTiming().iterations || 1) >= 2).length), words: /Not searchable/.test(document.getElementById("canvas").textContent) };
        stopScenario(); return out;
      });
      ok(r.xs === 1 && r.blinks[0] > 0, `the Off side should get one blinking red X where the button would be: ${JSON.stringify(r)}`);
      ok(!r.words, `"Not searchable" should be gone: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "select-text-selection-takes-in-pine",
    report: "Dec 2 (Max, engine review): Select text of descriptions and posts: the text copy simulation does not happen to the second word \"pine.\" even though the finger gets guided that direction over it.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        await play("morphe_copy_select_text", 2700);
        const w = side(1).querySelector(".dlg7 .w8"), out = { text: w && w.textContent, size: w && getComputedStyle(w).backgroundSize };
        stopScenario(); return out;
      });
      ok(r.text && r.text.includes("pine."), `the second word with its full stop should be selectable: ${JSON.stringify(r)}`);
      ok(r.size && r.size.startsWith("100%"), `" pine." should be selected once the hand has dragged over it: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "copy-video-title-no-underline-and-off-opens-the-description",
    report: "Dec 2 (Max, engine review): Copy video title: the text underline is offset downwards, and shouldn't be on the before side; the animation starts with text selected instead of the finger selecting it; the before animation is supposed to show a description opening up but it doesn't.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        const clear = e => /rgba\(0, 0, 0, 0\)|transparent/.test(getComputedStyle(e).backgroundColor);
        await play("morphe_copy_video_title", 250);
        const t0 = [0, 1].map(i => side(i).querySelector(".tt7")), lines = [0, 1].map(i => [...side(i).querySelectorAll(".dv-below i")]);
        const over = [0, 1].some(i => lines[i].some(l => { const a = t0[i].getBoundingClientRect(), b = l.getBoundingClientRect(); return Math.min(a.bottom, b.bottom) - Math.max(a.top, b.top) > 0 && Math.min(a.right, b.right) - Math.max(a.left, b.left) > 0; }));
        const start = t0.map(clear);
        await new Promise(r => setTimeout(r, 1100 * scStretch));
        const out = { over, start, onSel: !clear(side(1).querySelector(".tt7")), offSel: !clear(side(0).querySelector(".tt7")), sheet: !!side(0).querySelector(".sh7") && /Description/.test(side(0).querySelector(".sh7").textContent) };
        stopScenario(); return out;
      });
      ok(!r.over, `the title should not lie over the placeholder lines (they read as an underline): ${JSON.stringify(r)}`);
      ok(r.start.every(Boolean), `neither title should be selected when the story starts: ${JSON.stringify(r)}`);
      ok(r.onSel && !r.offSel, `only the On title should be selected, after the hold: ${JSON.stringify(r)}`);
      ok(r.sheet, `Off: the description panel should open: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dont-remember-loop-video-has-no-sentence-on-top",
    report: "Dec 2 (Max, engine review): Don't remember loop video: the blue sentence is redundant and not necessary.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        await play("morphe_do_not_remember_loop_video", 600);
        const out = { sit: (document.querySelector("#canvas .sit") || {}).textContent || "" };
        stopScenario(); return out;
      });
      ok(!r.sit.trim(), `no sentence should show above the phones: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "widen-playlist-drag-handles-glow-blue-when-on",
    report: "Dec 2 (Max, engine review): Widen playlist drag handles: the larger handles should also glow blue outline when ON.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        await play("morphe_playlist_wide_drag_handles", 400);
        const glow = i => [...side(i).querySelectorAll(".hd7")].map(h => /62, 166, 255/.test(getComputedStyle(h).boxShadow));
        const out = { off: glow(0), on: glow(1) };
        stopScenario(); return out;
      });
      ok(r.on.length && r.on.every(Boolean), `every wide handle should glow blue on the On side: ${JSON.stringify(r)}`);
      ok(!r.off.some(Boolean), `the thin handles of the Off side should not glow: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "navigation-bar-animations-draw-only-what-morphe-does",
    report: "Dec 2 (Max, engine review): Enable navigation bar animations: animation should be refined based on Morphe's code (Morphe only turns on YouTube's animated tabs flag 45680008: no ring, tilt or page slide of its own).",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        await play("morphe_navigation_bar_animations", 700);
        const pg = side(1).querySelector(".pg2"), out = { ring: !!document.querySelector("#canvas .nr7"), slide: pg && pg.style.transform && pg.style.transform !== "none", pop: [...side(1).querySelectorAll(".dev *")].some(e => e.getAnimations().some(a => JSON.stringify(a.effect.getKeyframes()).includes("scale"))) };
        stopScenario(); return out;
      });
      ok(!r.ring && !r.slide, `no made-up ring or page slide: ${JSON.stringify(r)}`);
      ok(r.pop, `On: the tapped icon still animates: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "settings-done-partly-by-a-missing-patch-say-so",
    report: "Dec 3 (Max): \"Movies section\" in Feed > Home was set to hide, but movies still showed on Home (YouTube 21.47.483). Most of that hiding runs in the \"Hide ads\" patch; a build without it showed the switch as if it did everything",
    async run() {
      const movies = "morphe_hide_movies_section";
      const once = async withAds => {
        const ctx = await h.browser.newContext({ viewport: { width: 412, height: 915 }, hasTouch: true, isMobile: true, colorScheme: "dark" });
        const p = await ctx.newPage(); const errors = []; p.on("pageerror", e => errors.push(e.message)); await routeFonts(p);
        await p.addInitScript(withAds => {
          try { localStorage.setItem("morphe-visual-editor-v1-tutorial", "1"); } catch (e) { /* none */ }
          const rows = { morphe_hide_movies_section: true, morphe_hide_youtube_doodles: false, morphe_hide_surveys: true, morphe_hide_horizontal_shelves: true };
          if (withAds) rows.morphe_hide_general_ads = true;
          const meta = {}; for (const k in rows) meta[k] = { type: "boolean", default: rows[k] };
          let v; Object.defineProperty(window, "MorpheApp", { configurable: true, get: () => v, set: o => { v = o; o.preview = false; o.state = () => JSON.stringify({ values: rows, version: "21.47.483", meta }); } });
        }, withAds);
        await p.goto(h.BASE + "app/index.html"); await sleep(1500);
        const r = await p.evaluate(async k => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1400));
          const row = document.querySelector(`.row[data-row="${k}"]`), line = row && row.querySelector(".sum.part");
          return { row: !!row, miss: PREF[k] && PREF[k].partMissing, line: line ? line.textContent : "", surveys: PREF.morphe_hide_surveys && PREF.morphe_hide_surveys.partMissing }; }, movies);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
        return r;
      };
      const no = await once(false);
      ok(no.row, "setup: the Movies section card is not drawn in the app");
      ok(/Hide ads/.test(no.line), `without the Hide ads patch the Movies section card does not say it works only in part: ${JSON.stringify(no)}`);
      ok(JSON.stringify(no.surveys) === JSON.stringify(["Hide Shorts components"]), `Surveys should name the missing Hide Shorts components patch: ${JSON.stringify(no.surveys)}`);
      const yes = await once(true);
      ok(yes.row && !yes.line && !yes.miss, `with the Hide ads patch in the build the Movies section card still warns: ${JSON.stringify(yes)}`);
    },
  },
  {
    name: "values-morphe-refuses-are-refused-with-its-message",
    report: "Dec 3 (Max, engine review page): \"All toasts morphe settings natively shows should show in our redesign menus too\". Morphe's own rows refuse a Time adjustment step of 0 or a bad SponsorBlock API URL with a message; the redesign saved them silently",
    async run() {
      const { p, ctx, errors } = await open();
      const r = await p.evaluate(async () => {
        const out = {}, snackText = () => document.getElementById("snack").classList.contains("show") ? document.getElementById("snackMsg").textContent : "";
        const tryVal = async (k, v) => { const before = state[k]; setPref(k, v); afterChange(k, before, true); await new Promise(r => setTimeout(r, 120)); return { now: state[k], before, snack: snackText() }; };
        out.step = await tryVal("morphe_dearrow_vote_time_step", 0);
        out.url = await tryVal("morphe_sb_api_url", "https://sponsor.ajay.app/api/");
        out.urlOk = await tryVal("morphe_sb_api_url", "https://sb.example.org");
        out.id = await tryVal("morphe_sb_private_user_id_Do_Not_Share", "short");
        out.sbStep = await tryVal("morphe_sb_create_new_segment_step", -50);
        out.checks = Object.values(PREF).filter(p => p.onChange).length;
        return out;
      });
      ok(r.checks >= 5, `setup: only ${r.checks} settings carry Morphe's row messages (catalogue onChange)`);
      ok(String(r.step.now) === String(r.step.before) && /positive number/.test(r.step.snack), `Time adjustment step 0 was kept or said nothing: ${JSON.stringify(r.step)}`);
      ok(r.url.now === r.url.before && /API URL is invalid/.test(r.url.snack), `a SponsorBlock API URL with a path was kept or said nothing: ${JSON.stringify(r.url)}`);
      ok(r.urlOk.now === "https://sb.example.org" && /API URL changed/.test(r.urlOk.snack), `a good SponsorBlock API URL did not say it changed: ${JSON.stringify(r.urlOk)}`);
      ok(r.id.now === r.id.before && /at least 30/.test(r.id.snack), `a short private user ID was kept or said nothing: ${JSON.stringify(r.id)}`);
      ok(String(r.sbStep.now) === "-50", `a negative SponsorBlock step (Morphe takes it) was refused: ${JSON.stringify(r.sbStep)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "a-wheel-landing-on-a-value-morphe-refuses-is-refused-too",
    report: "Dec 4 (review of the merged card-opening and glass work): Time adjustment step's wheel goes down to 0, and a wheel's change skipped the check Morphe's row makes (Value must be a positive number), so 0 was saved silently while a typed 0 was refused",
    async run() {
      const { p, ctx, errors } = await open();
      const r = await p.evaluate(async () => {
        const snackText = () => document.getElementById("snack").classList.contains("show") ? document.getElementById("snackMsg").textContent : "";
        // the wheel's own source input, as the wheel drives it (list.js: an integer without a stated range)
        const wheel = async (k, v) => {
          const before = state[k], t = document.createElement("input");
          t.className = "wsrc"; t.type = "number"; t.dataset.set = k; t.value = String(v);
          document.getElementById("list").appendChild(t); t.dispatchEvent(new Event("change", { bubbles: true })); t.remove();
          await new Promise(res => setTimeout(res, 120)); return { now: state[k], before, snack: snackText() };
        };
        return { step: await wheel("morphe_dearrow_vote_time_step", 0), ok: await wheel("morphe_dearrow_vote_time_step", 250) };
      });
      ok(String(r.step.now) === String(r.step.before) && /positive number/.test(r.step.snack), `Time adjustment step's wheel at 0 was kept or said nothing: ${JSON.stringify(r.step)}`);
      ok(String(r.ok.now) === "250", `Time adjustment step's wheel at 250 was refused: ${JSON.stringify(r.ok)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "glass-frame-watch-keeps-flagships-full-and-drops-slow-phones",
    report: "Dec 3 (Max): I don't want reports from low end devices complaining on performance or high end devices on not having a strong enough glass effect, as well as how it behaves with all the different webviews it must support",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      const r = await p.evaluate(() => {
        const K = LS, keys = ["-glasscap", "-glasswin", "-glassup"].map(x => K + x), clear = () => keys.forEach(k => localStorage.removeItem(k));
        const real = glassDevice, fake = d => { window.glassDevice = () => ({ tier: 2, cls: "", flagship: false, noWarn: false, low: false, why: [], ...d }); };
        const win = ms => Array.from({ length: 90 }, () => ms), out = {};
        theme = "glass"; applyTheme();
        const at = (t, c = 2) => { glassTier = t; glassCap = c; $("phone").dataset.gt = t; };
        // a flagship that falls behind (battery saver, a hot phone): down for this visit only, nothing kept
        clear(); fake({ cls: "high", flagship: true, noWarn: true }); at(2);
        glassJudge(win(30)); glassJudge(win(30)); out.flagAfter2 = glassTier;
        glassJudge(win(30)); glassJudge(win(30)); out.flagAfter4 = glassTier; out.flagKept = keys.map(k => localStorage.getItem(k)).filter(Boolean).length;
        // a mid phone that crawls from the start: down after two windows, and kept
        clear(); fake({ cls: "mid", tier: 1 }); at(1);
        glassJudge(win(40)); out.crawl1 = glassTier; glassJudge(win(40)); out.crawl2 = glassTier; out.crawlCap = JSON.parse(localStorage.getItem(K + "-glasscap") || "null")?.cap;
        // a phone only somewhat slow: eight windows decide, as before (six of them slow)
        clear(); fake({ cls: "mid", tier: 1 }); at(1);
        for (let i = 0; i < 2; i++) glassJudge(win(25)); out.some2 = glassTier;
        for (let i = 0; i < 4; i++) glassJudge(win(25)); glassJudge(win(14)); out.some7 = glassTier; glassJudge(win(25)); out.some8 = glassTier;
        // an unknown GPU at Light, smooth for eight windows: Full from the next visit
        clear(); fake({ cls: "", tier: 1 }); at(1);
        for (let i = 0; i < 8; i++) glassJudge(win(16.6)); out.up = !!localStorage.getItem(K + "-glassup"); out.upTier = glassTierDetect();
        // battery saver: the window is not counted
        const mp = window.MorpheApp; window.MorpheApp = { ...(mp || {}), power: () => JSON.stringify({ save: true, thermal: 0 }) }; out.busy = glassBusyPhone();
        window.MorpheApp = { ...(mp || {}), power: () => JSON.stringify({ save: false, thermal: 4 }) }; out.hot = glassBusyPhone();
        window.MorpheApp = { ...(mp || {}), power: () => JSON.stringify({ save: false, thermal: 1 }) }; out.cool = glassBusyPhone();
        window.MorpheApp = mp; window.glassDevice = real; clear();
        // the probe runs once (at the first look at the device) and is kept
        real(); out.probe = JSON.parse(localStorage.getItem(K + "-glassprobe") || "null");
        return out;
      });
      ok(r.flagAfter2 === 2 && r.flagAfter4 === 1, `a flagship dropped too soon or never (after 2 slow windows: ${r.flagAfter2}, after 4: ${r.flagAfter4})`);
      ok(r.flagKept === 0, "a flagship's drop was kept for later visits");
      ok(r.crawl1 === 1 && r.crawl2 === 0 && r.crawlCap === 0, `a phone crawling from the start did not drop at once (${r.crawl1}, ${r.crawl2}, cap ${r.crawlCap})`);
      ok(r.some2 === 1 && r.some7 === 1 && r.some8 === 0, `a somewhat slow phone: ${r.some2}, ${r.some7}, ${r.some8} (2 windows: no drop, 7 windows: no drop, 8 with 7 slow: drop)`);
      ok(r.up && r.upTier === 2, `an unknown GPU smooth at Light did not get Full next time (${r.up}, ${r.upTier})`);
      ok(r.busy && r.hot && !r.cool, `battery saver or a hot phone was counted (${r.busy}, ${r.hot}, ${r.cool})`);
      ok(r.probe && typeof r.probe.gpu === "string", `the GPU probe was not kept: ${JSON.stringify(r.probe)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "comment-search-cross-blinks-until-the-round-ends",
    report: "Dec 2 (Max, engine review round 3): Search comments: good but the red X should keep flashing until the loop ends.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = async (k, ms, v) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        await play("morphe_comment_search", 1100);
        const x = side(0).querySelector(".x7"), out = { x: !!x, its: x ? x.getAnimations().map(a => String(a.effect.getTiming().iterations)) : [] };
        // late in the round (the X of this round, still there)
        await new Promise(r => setTimeout(r, 1800 * scStretch)); out.later = x && x.isConnected ? x.getAnimations().filter(a => a.playState === "running").length : -1;
        stopScenario(); return out;
      });
      ok(r.x && r.its.includes("Infinity"), `the red X should blink with no end: ${JSON.stringify(r)}`);
      ok(r.later > 0, `it should still be blinking late in the round: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "timed-comments-several-fly-at-their-times",
    report: "Dec 2 (Max, engine review round 3): Show timed comments: show more comments flying, not just one; a single comment flying is almost no different from the left column.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = async (k, ms, v) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        await play("morphe_niconico_comments_timed_comments", 0);
        const seen = new Set(); let off = 0;
        for (let i = 0; i < 30; i++) { await new Promise(r => setTimeout(r, 100 * scStretch)); side(1)?.querySelectorAll(".nc7").forEach(e => seen.add(e.textContent.trim())); off += side(0)?.querySelectorAll(".nc7").length || 0; }
        const out = { on: [...seen], off, labels: [...document.querySelectorAll("#canvas .duo7.gen > .dl7")].map(e => e.textContent.slice(0, 40)), caption: (document.querySelector("#canvas .sf7")?.textContent || "").trim() };
        stopScenario(); return out;
      });
      ok(r.on.length >= 3, `On: at least three comments should fly: ${JSON.stringify(r)}`);
      ok(r.off === 0, `Off: none fly: ${JSON.stringify(r)}`);
      ok(!r.caption, `no sentence under it: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "comments-carousel-shows-more-than-one-page",
    report: "Dec 2 (Max, cut-off words review): Hide comments carousel: maybe make them smaller so more than 1 can fit.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = async (k, ms, v) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        await play("morphe_hide_comments_carousel", 300);
        const row = side(0).querySelector(".crs7").getBoundingClientRect(), pages = [...side(0).querySelectorAll(".cpg7")].map(e => e.getBoundingClientRect());
        const out = { whole: pages.filter(b => b.left >= row.left - 1 && b.right <= row.right + 1).length, cut: [...side(0).querySelectorAll(".cpg7 b")].filter(e => e.scrollWidth > e.clientWidth + .5).map(e => e.textContent) };
        stopScenario(); return out;
      });
      ok(r.whole >= 2, `two pages whole side by side: ${JSON.stringify(r)}`);
      ok(!r.cut.length, `page titles whole: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
];
