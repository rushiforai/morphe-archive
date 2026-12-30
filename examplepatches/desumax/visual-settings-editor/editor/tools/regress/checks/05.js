"use strict";
// Regression checks, part 5 (in the order they were written; reports from Dec 1 to Dec 2).
// See ../regress.js for how they run and ../README.md for how to add one.
const h = require("../harness.js");
const { sleep, open, ok } = h;

module.exports = [
  {
    name: "info-rows-are-plain-notes-not-setting-cards",
    report: "Dec 1 (Max): \"Guidelines\" cards like this, that are informative rather than having a function, cannot be displayed inside a settings pill as that's reserved for functions (Still video captures, About this screen too)",
    async run() {
      for (const theme of ["m3", "glass", "yt"]) {
        const { p, ctx, errors } = await open("app/index.html");
        await p.evaluate(t => { localStorage.setItem(LS_STATE, JSON.stringify({ lv: 2, theme: t })); }, theme);
        await p.reload(); await sleep(1500);
        await p.evaluate(() => { setPicker(false); goToSetting("morphe_dearrow_guidelines"); }); await sleep(1200);
        const r = await p.evaluate(() => {
          const look = k => { const e = document.querySelector(`#list [data-row="${k}"]`); if (!e) return null; const cs = getComputedStyle(e); return { note: e.classList.contains("note"), inGroup: !!e.closest(".group"), bg: cs.backgroundColor, shadow: cs.boxShadow, icon: !!e.querySelector(".noteico") }; };
          return { notes: ["morphe_dearrow_guidelines", "morphe_dearrow_thumbnail_stills_about", "morphe_dearrow_about"].map(k => [k, look(k)]), setting: look("morphe_dearrow_api_url") };
        });
        for (const [k, x] of r.notes) {
          ok(x && x.note && x.icon, `${theme}: ${k} is not drawn as a note: ${JSON.stringify(x)}`);
          ok(x && !x.inGroup && /rgba\(0, 0, 0, 0\)|transparent/.test(x.bg) && x.shadow === "none", `${theme}: ${k} still sits in a card: ${JSON.stringify(x)}`);
        }
        ok(r.setting && !r.setting.note && r.setting.inGroup, `${theme}: API endpoint is no longer a setting card: ${JSON.stringify(r.setting)}`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "text-settings-open-a-dialog-that-rides-up-for-the-keyboard",
    report: "Dec 1 (Max): API endpoint should open the animated pop up when the box is pressed, apply to any other such instances, and work with the snap to top when the keyboard is shown. Dec 2 (Max, round 13): boxes like \"Music app package name\" should open the keyboard automatically when pressed ... we can save a click. this applies to other such instances, make a global pass.",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const k = "morphe_aislist_submit_username";
      await p.evaluate(k => { setPref("morphe_aislist_submit_flyout_menu", true); renderAll(); setPicker(false); goToSetting(k); }, k); await sleep(1500);
      const kinds = await p.evaluate(() => Object.keys(PREF).filter(k => PREF[k].type === "string" && document.querySelector(`#list [data-row="${k}"] input[type=text][data-set]`)));
      ok(!kinds.length, `text settings still drawn as a bare box: ${kinds.join(", ")}`);
      const sel = `[data-txtbtn="${k}"]`;
      await p.evaluate(s => document.querySelector(s).scrollIntoView({ block: "center" }), sel); await sleep(400);
      const xy = await p.evaluate(s => { const r = document.querySelector(s).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, sel); // (read once the list has settled)
      // the dialog grows out of the box (its first frame is small and sits on the box)
      await p.evaluate(() => { window.__dlgFrames = []; const box = $("dlgBox"); let n = 0; const f = () => { const r = box.getBoundingClientRect(); if ($("dlg").classList.contains("open")) window.__dlgFrames.push([r.width, r.y + r.height / 2]); if (window.__dlgFrames.length < 30 && n++ < 400) requestAnimationFrame(f); }; requestAnimationFrame(f); });
      await p.touchscreen.tap(xy[0], xy[1]); await sleep(800);
      const grow = await p.evaluate(s => { const b = document.querySelector(s).getBoundingClientRect(), fr = window.__dlgFrames.filter(x => x[0] > 0), full = $("dlgBox").getBoundingClientRect().width; return { open: $("dlg").classList.contains("open"), field: !!document.querySelector("#dlgBox .dtext"), first: fr[0], full, boxY: b.y + b.height / 2, focus: document.activeElement && document.activeElement.matches("#dlgBox .dtext") }; }, sel);
      ok(grow.open && grow.field, `pressing the box did not open its dialog with a text field: ${JSON.stringify(grow)}`);
      ok(grow.first && grow.first[0] < grow.full * .8, `the dialog did not grow from the box: ${JSON.stringify(grow)}`);
      // (Max, Dec 2: the field takes the keyboard as the dialog opens, "we can save a click"; it used to wait for a press)
      ok(grow.focus, "the dialog's field did not take the keyboard as the dialog opened");
      await sleep(1000); // (no keyboard here: the dialog waits for one, then goes under the top bar)
      const up = await p.evaluate(() => ({ focus: document.activeElement === $("dText"), top: $("dlgBox").getBoundingClientRect().top - document.querySelector(".appbar").getBoundingClientRect().bottom }));
      ok(up.top > 0 && up.top < 24, `the dialog did not ride up under the top bar while typing (${Math.round(up.top)} px below it)`);
      await p.keyboard.type("abc"); await p.keyboard.press("Enter"); await sleep(900);
      const after = await p.evaluate(k => ({ open: $("dlg").classList.contains("open"), val: String(state[k]), shown: document.querySelector(`[data-txtbtn="${k}"]`)?.textContent || "", lift: $("dlgBox").classList.contains("dtyping") }), k);
      ok(!after.open, "Enter did not close the dialog");
      ok(/abc/.test(after.val) && /abc/.test(after.shown), `the typed text was not kept: ${JSON.stringify(after)}`);
      ok(!after.lift, "the dialog's lift was not cleared after it closed");
      // the field gives the keyboard back without closing (a press on the dialog's text): the dialog glides back down
      // to where it rests, and a press on the field takes it up again
      await p.touchscreen.tap(xy[0], xy[1]); await sleep(1600);
      const t2 = await p.evaluate(() => { const r = $("dlgTitle").getBoundingClientRect(); return [r.x + 4, r.y + r.height / 2]; });
      await p.touchscreen.tap(t2[0], t2[1]); await sleep(900);
      const back = await p.evaluate(() => ({ top: $("dlgBox").getBoundingClientRect().top, lift: $("dlgBox").classList.contains("dtyping"), focus: document.activeElement === $("dText") }));
      ok(!back.focus && !back.lift && back.top > up.top + 40, `the dialog did not glide back when its field lost the keyboard: ${JSON.stringify(back)}`);
      const f2 = await p.evaluate(() => { const r = $("dText").getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; });
      await p.touchscreen.tap(f2[0], f2[1]); await sleep(300);
      ok(await p.evaluate(() => document.activeElement === $("dText")), "a press on the dialog's field did not give it the keyboard again");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "sub-setting-toggles-keep-their-right-gap",
    report: "Dec 1 (Max, round 4): the toggles shown in sub settings lists, their right side gets cutoff slightly and has no spacing; this doesn't happen for standalone settings cards with a single toggle",
    async run() {
      for (const theme of ["glass", "m3", "yt"]) {
        const { p, ctx, errors } = await open("app/index.html");
        await p.evaluate(t => { localStorage.setItem(LS_STATE, JSON.stringify({ lv: 2, theme: t })); }, theme); await p.reload(); await sleep(1500);
        await p.evaluate(() => { setPicker(false); setPref("morphe_live_chat_translate", true); renderAll(); goToSetting("morphe_live_chat_translate_bold"); }); await sleep(1200);
        const r = await p.evaluate(() => {
          const gap = row => { const t = row && row.querySelector(":scope > .side > :is(.lt7, .sw)"); if (!t) return null; return row.getBoundingClientRect().right - t.getBoundingClientRect().right; };
          const kid = [...document.querySelectorAll("#list :is(.kids, .shared) > .kin.duo2 > .row")].find(r => r.querySelector(":scope > .side > :is(.lt7, .sw)"));
          const lone = [...document.querySelectorAll("#list .group > .row, #list .group > .unit > .row")].find(r => r.querySelector(":scope > .side > :is(.lt7, .sw)"));
          return { kid: gap(kid), lone: gap(lone) };
        });
        ok(r.kid != null && r.lone != null, `${theme}: setup: no sub-setting or lone toggle found: ${JSON.stringify(r)}`);
        ok(r.kid >= r.lone - 1.5, `${theme}: a sub-setting's toggle sits ${r.kid.toFixed(1)} px from its card's right edge, a lone card's ${r.lone.toFixed(1)} px`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "unlock-doors-bend-like-glass",
    report: "Dec 1 (Max, round 4): the glass effect on setting unlock doesn't have glass like refraction on the animation, just looks frosted; we want a similar glass effect as for toggles and tabs",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { localStorage.setItem(LS_STATE, JSON.stringify({ lv: 2, theme: "glass" })); }); await p.reload(); await sleep(1500);
      await p.evaluate(() => { setPicker(false); setPref("morphe_live_chat_translate", false); renderAll(); goToSetting("morphe_live_chat_translate"); }); await sleep(1200);
      const r = await p.evaluate(async () => {
        const seen = { copies: 0, lens: false }; const obs = new MutationObserver(() => { const c = document.querySelectorAll("#list .lk7.go .lkh .lkcopy"); seen.copies = Math.max(seen.copies, c.length); if ([...c].some(e => /url\(/.test(getComputedStyle(e).filter) || e.querySelector("[style*='url(']"))) seen.lens = true; });
        obs.observe($("list"), { subtree: true, childList: true, attributes: true });
        touchSel("morphe_live_chat_translate"); toggle("morphe_live_chat_translate");
        // (the App view unlocks when Morphe answers, after the switch's glide, as on the phone)
        await new Promise(r => setTimeout(r, 1600)); obs.disconnect();
        return { ...seen, ok: motionLensOK() };
      });
      ok(!r.ok || r.copies >= 2, `the unlock doors carry no glass copy to bend: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "selection-pill-fades-in-and-out",
    report: "Dec 1 (Max, round 4): a settings pill changes colour on selection but it pops in and out; a very fast fade in on selection and fade out when selection is changed to another setting",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); setPref("morphe_live_chat_translate", true); renderAll(); goToSetting("morphe_live_chat_translate_bold"); }); await sleep(1200);
      const r = await p.evaluate(async () => {
        const A = "morphe_live_chat_translate_bold", B = "morphe_live_chat_translate_use_color";
        select(A, "list"); await new Promise(r => setTimeout(r, 400));
        const sel = k => parseFloat(getComputedStyle(document.querySelector(`#list [data-row="${k}"]`)).getPropertyValue("--sel"));
        select(B, "list");
        const mid = { in: [], out: [] }, t0 = performance.now();
        while (performance.now() - t0 < 350) { mid.in.push(sel(B)); mid.out.push(sel(A)); await new Promise(r => requestAnimationFrame(r)); }
        const between = v => v.some(x => x > .05 && x < .95);
        return { mid: { in: between(mid.in), out: between(mid.out), seen: mid }, end: { in: sel(B), out: sel(A) } };
      });
      ok(r.mid.in && r.mid.out, `the selection did not fade: ${JSON.stringify(r.mid.seen)}`);
      ok(r.end.in === 1 && r.end.out === 0, `the selection did not settle: ${JSON.stringify(r.end)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "option-pills-one-line-and-glide-lands-inside-the-pill",
    report: "Dec 1 (Max, round 4): Translation provider: \"Google Translate\" should be a single line; at the end of the glide the bubble expands over the borders of the static pill, which breaks the motion (global glass effect)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { localStorage.setItem(LS_STATE, JSON.stringify({ lv: 2, theme: "glass" })); }); await p.reload(); await sleep(1500);
      const k = "morphe_live_chat_translate_provider";
      await p.evaluate(k => { setPicker(false); setPref("morphe_live_chat_translate", true); renderAll(); goToSetting(k); }, k); await sleep(1200);
      const r = await p.evaluate(async k => {
        const opts = [...document.querySelectorAll(`#list [data-row="${k}"] .opt`)], h = opts.map(o => o.getBoundingClientRect().height), lines = opts.map(o => { const t = o.querySelector(".ol, span") || o; return Math.round(t.getBoundingClientRect().height / parseFloat(getComputedStyle(t).lineHeight || 16)); });
        const val = opts.find(o => o.getAttribute("aria-pressed") !== "true").dataset.val;
        // the Glass design answers with the liquid glass: its last frame must be the pill's own shape
        const land = new Promise(res => { const orig = liquidLand; window.liquidLand = s => { const b = s.bub.getBoundingClientRect(); orig(s); window.liquidLand = orig; res({ b: [b.top, b.left, b.width, b.height], p: s.p }); }; setTimeout(() => res(null), 4000); });
        opts.find(o => o.dataset.val === val).click();
        const l = await land;
        const t = document.querySelector(`#list [data-row="${k}"] .opt[data-val="${val}"]`).getBoundingClientRect();
        return { h, lines, l, pill: [t.top, t.left, t.width, t.height] };
      }, k);
      ok(Math.max(...r.h) - Math.min(...r.h) < 1, `the options are not one line each: heights ${JSON.stringify(r.h)}`);
      ok(r.l, `the moving glass never landed on the pill: ${JSON.stringify(r)}`);
      ok(r.l.b.every((v, i) => Math.abs(v - r.pill[i]) < 1.5) && r.l.p === 0, `the glass's last frame is not the pill's own shape: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "translation-styles-move-differently",
    report: "Dec 1 (Max, round 4): \"Translation style\" first and last button, the animation looks the same",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); setPref("morphe_live_chat_translate", true); renderAll(); goToSetting("morphe_live_chat_translate_style"); }); await sleep(1000);
      const r = await p.evaluate(async () => {
        const out = {};
        for (const v of ["ORIGINAL_AND_TRANSLATED", "TRANSLATED_AND_ORIGINAL", "TRANSLATED_ONLY"]) {
          const box = document.createElement("div"); document.body.appendChild(box);
          let list = []; const real = window.startCollected; window.startCollected = l => { list = l; };
          setScCollect([]); setScKey("morphe_live_chat_translate_style"); SCN.morphe_live_chat_translate_style(box, v); const l = scCollect; setScCollect(null); setScKey(null); window.startCollected = real;
          (l || []).sort((a, b) => a[0] - b[0]).forEach(([, f]) => f());
          const tt = [...box.querySelectorAll(".lt8")].map(e => e.getAnimations().map(a => a.effect.getKeyframes()[0].left || a.effect.getKeyframes()[0].top || "")).flat();
          out[v] = { ghosts: box.querySelectorAll(".lg8").length, from: [...new Set(tt)] };
          box.remove();
        }
        return out;
      });
      ok(JSON.stringify(r.ORIGINAL_AND_TRANSLATED) !== JSON.stringify(r.TRANSLATED_AND_ORIGINAL), `"Original (translated)" and "(Translated) original" move the same: ${JSON.stringify(r)}`);
      ok(r.TRANSLATED_ONLY.ghosts > 0 && r.ORIGINAL_AND_TRANSLATED.ghosts === 0, `the words don't leave as each style says: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "wheel-taken-again-does-not-restart-its-story",
    report: "Dec 1 (Max, round 4): Max comment length and the three portrait sliders update live, but once I let go of the slider and click again to adjust, the animation resets",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { touch: true });
      const k = "morphe_niconico_comments_max_length";
      await p.evaluate(k => { setPicker(false); PREF[k].parents.forEach(x => setPref(x.key, x.mode !== "not")); renderAll(); goToSetting(k); }, k); await sleep(1500);
      await p.evaluate(k => { const e = document.querySelector(`#list [data-row="${k}"] .wheel`); $("scroller").scrollTop += e.getBoundingClientRect().top - 560; select(k, "list"); }, k); await sleep(800);
      const xy = await p.evaluate(k => { const r = document.querySelector(`#list [data-row="${k}"] .wheel`).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, k);
      await p.evaluate(() => { document.querySelector("#canvas .scbox")._mark = 1; });
      await p.touchscreen.tap(xy[0], xy[1]); await sleep(300);
      const cdp = await ctx.newCDPSession(p);
      await cdp.send("Input.dispatchTouchEvent", { type: "touchStart", touchPoints: [{ x: xy[0], y: xy[1] }] }); await sleep(120);
      await cdp.send("Input.dispatchTouchEvent", { type: "touchEnd", touchPoints: [] }); await sleep(400);
      const kept = await p.evaluate(() => { const b = document.querySelector("#canvas .scbox"); return !!(b && b._mark); });
      ok(kept, "a press on the wheel of the setting already playing started its comparison over");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "search-forgives-typos-and-knows-other-words",
    report: "Dec 1 (Max, round 4): searching \"wap thumbnail queue actions\" (the first S forgotten) found nothing; it should bring in the correct setting. Also \"volume\" vs \"sound\"",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      const find = q => p.evaluate(async q => { setSearch(true); $("q").value = q; $("q").dispatchEvent(new Event("input", { bubbles: true })); await new Promise(r => setTimeout(r, 50)); return [...document.querySelectorAll("#list .sres")].map(e => e.dataset.res); }, q);
      const swap = await find("wap thumbnail queue actions");
      ok(swap[0] === "morphe_native_queue_thumbnail_swap_actions", `"wap thumbnail queue actions" did not bring Swap thumbnail queue actions first: ${swap.slice(0, 3)}`);
      const typo = await find("swap thumbnial queue");
      ok(typo.includes("morphe_native_queue_thumbnail_swap_actions"), `a typo ("thumbnial") found nothing: ${typo.slice(0, 3)}`);
      const sound = await find("sound"), volume = await find("volume");
      ok(volume.some(k => sound.includes(k) && /volume/.test(k)), `"sound" does not find the volume settings: ${sound.slice(0, 5)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "match-whole-words-plays-three-times-a-round",
    report: "Dec 1 (Max, round 4): \"Match whole words\" make this loop 3 times, it loops none",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      const k = "morphe_hide_keyword_content_about_whole_words";
      await p.evaluate(k => { setPicker(false); PREF[k].parents.forEach(x => setPref(x.key, x.mode !== "not")); renderAll(); goToSetting(k); }, k); await sleep(1000);
      const n = await p.evaluate(async k => {
        let draws = 0; const box = () => document.querySelector("#canvas .scbox"); let last = null;
        select(k, "list"); const t0 = performance.now();
        while (performance.now() - t0 < SC_TOTAL - 300) { const b = box(), d = b && b.firstElementChild; if (d && d !== last) { draws++; last = d; } await new Promise(r => setTimeout(r, 100)); }
        return draws;
      }, k);
      ok(n >= 3, `Match whole words played ${n} time(s) in a round`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "background-play-short-leaves-slowly-and-plays-in-a-pill",
    report: "Dec 1 (Max, round 4): Background play: the initial animation of the short going background is too fast, double it; for the On animation, show the short kind of playing in the notification as a pill",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      const k = "morphe_shorts_disable_background_playback";
      await p.evaluate(k => { setPicker(false); goToSetting(k); select(k, "list"); }, k); await sleep(500);
      const r = await p.evaluate(async () => {
        await new Promise(r => setTimeout(r, 2600));
        const devs = [...document.querySelectorAll("#canvas .dev:not(.pt7)")].slice(0, 2);
        const leave = devs.map(d => { const sv = d.querySelector(".sv7"), a = sv && sv.getAnimations()[0]; return a ? a.effect.getTiming().duration : null; });
        return { leave, pills: devs.map(d => !!d.querySelector(".np7")), bars: devs.map(d => d.querySelectorAll(".np7 .eq7 i").length) };
      });
      ok(r.leave.every(ms => ms >= 700), `the Short leaves the screen in ${JSON.stringify(r.leave)} ms (was 380, to be doubled)`);
      ok(r.pills.filter(Boolean).length === 1 && r.bars.some(n => n === 3), `the side that keeps playing shows no playing pill: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "typing-card-keeps-its-own-colours",
    report: "Dec 1 (Max, round 4): \"speed whitelist\" or other input animations: when the animation goes to the top bar, the settings card changes colour background and pill, why?",
    async run() {
      for (const theme of ["glass", "m3"]) {
        const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
        await p.evaluate(t => { localStorage.setItem(LS_STATE, JSON.stringify({ lv: 2, theme: t })); }, theme); await p.reload(); await sleep(1500);
        const k = "morphe_playback_speed_channel_whitelist", sel = `[data-lin="${k}"]`;
        await p.evaluate(k => { setPicker(false); goToSetting(k); }, k); await sleep(1400);
        await p.evaluate(s => { const e = document.querySelector(s); e.scrollIntoView({ block: "end" }); $("scroller").scrollTop += 120; }, sel); await sleep(500);
        const before = await p.evaluate(s => { const c = getComputedStyle(document.querySelector(s).closest(".row")); return { img: c.backgroundImage, col: c.backgroundColor, rad: c.borderTopLeftRadius }; }, sel);
        const xy = await p.evaluate(s => { const r = document.querySelector(s).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, sel);
        await p.touchscreen.tap(xy[0], xy[1]); await sleep(900);
        const up = await p.evaluate(s => { const row = document.querySelector(s).closest(".row"), c = getComputedStyle(row), ph = getComputedStyle(row.closest(".phone")); return { lifted: row.classList.contains("typing7"), img: c.backgroundImage, rad: c.borderTopLeftRadius, phone: ph.backgroundImage }; }, sel);
        ok(up.lifted, `${theme}: setup: the card did not ride up`);
        ok(before.img === "none" || up.img.startsWith(before.img), `${theme}: the lifted card lost its own fill: ${up.img.slice(0, 120)}`);
        ok(up.img.includes(`linear-gradient(${before.col}, ${before.col})`), `${theme}: the lifted card is not drawn in its own colour (${before.col})`);
        ok(up.phone === "none" || up.img.includes(up.phone.split("),")[0]), `${theme}: the lifted card does not carry the background it rests on`);
        ok(up.rad === before.rad, `${theme}: the lifted card's corners changed (${before.rad} to ${up.rad})`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "text-dialog-field-wraps-long-values",
    report: "Dec 1 (Max, round 4): API endpoint: the link gets cut off because only 1 line is allowed in the input box, allow more; boxes like these and Submitter name animate correctly with the keyboard as it opens",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const k = "morphe_dearrow_api_url";
      await p.evaluate(k => { setPicker(false); goToSetting(k); }, k); await sleep(1400);
      const r = await p.evaluate(async k => {
        textDialog(k); await new Promise(r => setTimeout(r, 600));
        const f = $("dText"), cs = getComputedStyle(f), line = parseFloat(cs.fontSize) * 1.2, pad = parseFloat(cs.paddingTop) + parseFloat(cs.paddingBottom);
        const one = { tag: f.tagName, h: f.clientHeight - pad, sh: f.scrollHeight - pad, line, val: f.value };
        return { one };
      }, k);
      // the keyboard resizes the page while the dialog rides up: it carries on from where it is seen
      await p.evaluate(() => { dlgTypeLift($("dText")); window.__tops = []; const t0 = performance.now(); const f = () => { window.__tops.push([$("dlgBox").getBoundingClientRect().top, performance.now()]); if (performance.now() - t0 < 900) requestAnimationFrame(f); }; requestAnimationFrame(f); });
      await sleep(120); await p.setViewportSize({ width: 412, height: 560 }); await sleep(900);
      const tops = await p.evaluate(() => window.__tops);
      // per frame of 16.7 ms: a frame the machine dropped (a loaded CI runner) is not a jump of the dialog
      r.jump = Math.max(...tops.slice(1).map(([y, t], i) => Math.abs(y - tops[i][0]) / Math.max(1, (t - tops[i][1]) / 16.7)));
      ok(r.one.tag === "TEXTAREA", `the field is a one-line box: ${JSON.stringify(r.one)}`);
      ok(r.one.h >= r.one.sh - 1 && r.one.h > r.one.line * 1.5, `the link does not show on more lines: ${JSON.stringify(r.one)}`);
      // (a share of its way: it moves on the keyboard's own curve since Dec 28, 300 ms, up to about a quarter of the way in a frame)
      const way = Math.max(...tops.map(t => t[0])) - Math.min(...tops.map(t => t[0]));
      ok(r.jump < Math.max(45, way * .4), `the dialog jumped ${r.jump.toFixed(1)} px in one frame when the page was resized (the keyboard opening)`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dearrow-opens-with-about-and-api-endpoint",
    report: "Dec 1 (Max, round 4): move \"About this screen\" of \"DeArrow\" to the top, along with its API endpoint",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); goToSetting("morphe_dearrow_casual_mode"); }); await sleep(1400);
      // (settings Morphe added that are not reviewed yet are pinned above, under New settings: Max, Dec 2)
      const rows = await p.evaluate(() => [...document.querySelectorAll("#list [data-row]")].map(e => e.dataset.row).filter(k => !isNewKey(k)).slice(0, 2));
      ok(JSON.stringify(rows) === JSON.stringify(["morphe_dearrow_about", "morphe_dearrow_api_url"]), `DeArrow starts with ${rows.join(", ")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "sponsorblock-opens-with-about-card",
    report: "Dec 1 (Max, round 5): \"About this screen\" in SponsorBlock: convert to a non-pill card and move it to the very top, like DeArrow",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); quickSection("sponsorblock"); }); await sleep(1400);
      const r = await p.evaluate(() => { const [m, e] = document.querySelectorAll("#list [data-row]"); return { main: m?.dataset.row, k: e && e.dataset.row, note: !!e && e.classList.contains("note") }; });
      ok(r.main === "morphe_sb_enabled" && r.k === "morphe_sb_about_api", `SponsorBlock starts with ${r.main}, ${r.k}`); // (its main switch first since Dec 26)
      ok(r.note, "About this screen is not drawn as an information card");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "spoofing-side-effects-has-text",
    report: "Dec 1 (Max, round 5): \"Spoofing side effects\" information text is empty",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); goToSetting("morphe_spoof_video_streams_about"); }); await sleep(1400);
      const t = await p.evaluate(() => (document.querySelector('[data-row="morphe_spoof_video_streams_about"] .sum') || {}).textContent || "");
      ok(/•/.test(t) && t.length > 30, `the side effects text is "${t.slice(0, 60)}"`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "miscellaneous-headings-do-not-repeat-the-screen",
    report: "Dec 1 (Max, round 5): Miscellaneous repeats its own name (\"Miscellaneous › PoToken provider\"); we are already in that screen",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); goToSetting("morphe_external_potoken_provider_about"); }); await sleep(1400);
      const heads = await p.evaluate(() => [...document.querySelectorAll("#list .gtitle")].map(e => e.textContent.trim()));
      ok(heads.length > 1, `setup: Miscellaneous has headings: ${heads.join(" | ")}`);
      ok(!heads.some(h => /^Miscellaneous\b/.test(h)), `a heading repeats the screen's name: ${heads.join(" | ")}`);
      // round 6: settings Morphe places on no screen have no "Unplaced" heading
      ok(!heads.some(h => /^Unplaced\b/.test(h)), `an "Unplaced" heading is shown: ${heads.join(" | ")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "pothelper-download-is-a-link",
    report: "Dec 1 (Max, round 5): \"PotHelper\" info card has a \"tap here to download pothelper\" link that is not a link",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); goToSetting("morphe_external_potoken_provider_about"); }); await sleep(1400);
      const hrefs = await p.evaluate(() => [...document.querySelectorAll('[data-row="morphe_external_potoken_provider_about"] a[href]')].map(a => a.href));
      ok(hrefs.some(h => /github\.com\/MorpheApp\/PotHelper/.test(h)), `the card links to ${JSON.stringify(hrefs)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "story-finger-waits-for-the-new-part-flash",
    report: "Dec 1 (Max, round 5): \"Download post images\" animation flashes the UI icon and the finger icon, making it seem like it's a double tap",
    async run() {
      const { p, ctx, errors } = await open();
      // when the new button flashes and when the hand taps it: the two must be well apart (or no flash), or they read as two taps
      await p.evaluate(() => {
        window.__ev = []; const t0 = performance.now(), anim = Element.prototype.animate;
        // (a flash's pulses only: the 160 ms ease back to rest as the finger is sent, kit-more.js calmFlash, has two keyframes)
        Element.prototype.animate = function (...a) { if (this.classList && this.classList.contains("pd7") && Array.isArray(a[0]) && a[0].length > 2) window.__ev.push(["flash", performance.now() - t0]); return anim.apply(this, a); };
        new MutationObserver(ms => ms.forEach(m => { if (m.target.id === "scFinger" && m.target.classList.contains("tap") && !/\btap\b/.test(m.oldValue || "") && document.querySelector("#canvas .pd7")) window.__ev.push(["tap", performance.now() - t0]); }))
          .observe(document.body, { subtree: true, attributes: true, attributeFilter: ["class"], attributeOldValue: true });
      });
      await p.evaluate(() => { setPicker(false); quickSection("feed"); }); await sleep(1200);
      await p.evaluate(() => { window.__ev.length = 0; select("morphe_post_image_download", "list"); });
      await sleep(3000);
      const ev = await p.evaluate(() => window.__ev);
      const taps = ev.filter(e => e[0] === "tap").map(e => e[1]), flashes = ev.filter(e => e[0] === "flash").map(e => e[1]);
      ok(taps.length, `setup: the hand never tapped the download button: ${JSON.stringify(ev)}`);
      const gap = flashes.length ? Math.min(...taps.flatMap(t => flashes.map(f => Math.abs(t - f)))) : Infinity; // (no flash under the hand at all is fine)
      ok(gap > 600, `the button flashed ${gap.toFixed(0)} ms from the tap: ${JSON.stringify(ev.map(e => [e[0], Math.round(e[1])]))}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "story-finger-sizes-follow-finger-scale",
    report: "Dec 1 (Max, round 5): \"Widen playlist drag handles\" and \"Search within channel\": reduce the finger icon by 20%",
    async run() {
      const { p, ctx, errors } = await open();
      // the hand's size against the size every story's hand has on a phone that size (min(40, 30% of its short side))
      const size = async (sec, k) => { await p.evaluate(sec => { setPicker(false); quickSection(sec); }, sec); await sleep(1200); await p.evaluate(k => select(k, "list"), k); await sleep(900);
        return p.evaluate(() => { const d = document.querySelector("#canvas .dev"); if (!d) return 0; const w = parseFloat(d.style.width), h = parseFloat(d.style.height); return parseFloat(getComputedStyle(d).getPropertyValue("--fz7")) / Math.min(40, Math.min(w, h) * .3); }); };
      for (const [sec, k] of [["feed", "morphe_playlist_wide_drag_handles"], ["channel", "morphe_channel_search"]]) {
        const s = await size(sec, k);
        ok(Math.abs(s - .8) < .03, `${k}: the hand is ${(s * 100).toFixed(0)}% of the usual size`);
      }
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "shown-again-part-flashes-itself-not-its-neighbour",
    report: "Dec 1 (Max, round 5): \"Explore button\": when changing items, the previously selected one flashes green instead of the new one",
    async run() {
      const { p, ctx, errors } = await open();
      await p.evaluate(() => { setPicker(false); quickSection("explore"); }); await sleep(1200);
      await p.evaluate(() => { window.__fl = []; new MutationObserver(ms => ms.forEach(m => { const e = m.target; if (!e.classList.contains("flash") || /\bflash\b/.test(m.oldValue || "") || !e.dataset.k) return; const q = e.getBoundingClientRect(); window.__fl.push({ k: e.dataset.k, h: q.height, w: q.width }); })).observe($("stage"), { subtree: true, attributes: true, attributeFilter: ["class"], attributeOldValue: true });
        // the glow itself: a full-width item against the frame edge glows on the ring layer, and it must glow there
        window.__rg = []; new MutationObserver(ms => ms.forEach(m => { const e = m.target; if (!e.classList.contains("flash") || /\bflash\b/.test(m.oldValue || "")) return; const q = e.getBoundingClientRect(); window.__rg.push({ t: q.top, b: q.bottom }); })).observe($("ringLayer"), { subtree: true, attributes: true, attributeFilter: ["class"], attributeOldValue: true }); });
      const tap = async k => { const t = await p.$(`[data-row="${k}"] .lt7, [data-row="${k}"] .sw`); await t.scrollIntoViewIfNeeded(); await t.click(); await sleep(1300); };
      const k = "morphe_hide_music_menu";
      await tap(k); const hiding = await p.evaluate(() => window.__fl.splice(0));
      await p.evaluate(() => window.__rg.splice(0));
      await tap(k); const showing = await p.evaluate(() => window.__fl.splice(0)), glows = await p.evaluate(() => window.__rg.splice(0));
      const at = await p.evaluate(k => { const q = document.querySelector(`#stage [data-k="${k}"]`).getBoundingClientRect(); return { t: q.top, b: q.bottom }; }, k);
      ok(glows.some(g => g.t < at.b && g.b > at.t), `the item brought back lit up no glow of its own: item ${JSON.stringify(at)}, glows ${JSON.stringify(glows)}`);
      ok(!glows.some(g => g.b <= at.t || g.t >= at.b), `a glow lit up away from the item brought back: item ${JSON.stringify(at)}, glows ${JSON.stringify(glows)}`);
      ok(!hiding.some(f => f.h < 2 || f.w < 2), `a folded part flashed when it was hidden: ${JSON.stringify(hiding)}`);
      ok(showing.some(f => f.k === k && f.h >= 2), `the part shown again did not flash: ${JSON.stringify(showing)}`);
      ok(!showing.some(f => f.h < 2 || f.w < 2), `a folded part flashed: ${JSON.stringify(showing)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "ring-follows-a-part-while-it-unfolds",
    report: "Dec 1 (Max, rounds 5 to 7): \"Search button\" hidden and selected: the red outline snaps to the shape at the end of the pop-in (also Settings button); Watch later button works well, copy its behaviour",
    async run() {
      for (const k of ["morphe_show_search_button", "morphe_show_settings_button"]) {
        const { p, ctx, errors } = await open();
        await p.evaluate(() => { delete MERGED.morphe_show_settings_button; buildMembers(); setPicker(false); quickSection("nav"); }); await sleep(1200); // (a Morphe before 2.9: the switch, not the list it became)
        await p.evaluate(k => document.querySelector(`[data-row="${k}"]`).scrollIntoView({ block: "center" }), k); await sleep(400);
        // picked while hidden: the button pops in as a ghost; its ring keeps one shape through the motion
        await p.evaluate(k => {
          window.__w = []; const t0 = performance.now();
          const f = () => { const e = document.querySelector(`#stage [data-k="${k}"]`), ring = $("ringLayer").firstElementChild; if (e && ring) window.__w.push([Math.round(performance.now() - t0), e.getBoundingClientRect().width, ring.getBoundingClientRect().width, e.classList.contains("fit")]); if (performance.now() - t0 < 900) requestAnimationFrame(f); };
          requestAnimationFrame(f);
          select(k, "list");
        }, k);
        await sleep(1100);
        const w = await p.evaluate(() => window.__w.filter(x => x[1] > 2 && x[2] > 2));
        ok(w.length > 10, `setup: no frames for ${k}: ${JSON.stringify(w)}`);
        // the ring never jumps more than the button moves: at the end it snapped from the button's box to its fitted shape
        const jumps = w.slice(1).map((x, i) => [x[0], Math.abs(x[2] - w[i][2]) - Math.abs(x[1] - w[i][1])]).filter(j => j[1] > 6);
        ok(!jumps.length, `${k}: the ring jumped while the button popped in (ms, px): ${JSON.stringify(jumps)}; frames ${JSON.stringify(w)}`);
        // round 7 (Max: "Watch later button works well, copy the behaviour"): the outline stays on the button's box
        // the whole way, as Watch later button's does, never hugging the icon and label
        ok(!w.some(x => x[3]), `${k}: the outline hugged the button's content on some frames: ${JSON.stringify(w.filter(x => x[3]).map(x => x[0]))}`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "navigation-cards-do-not-repeat-their-parent-title",
    report: "Dec 1 (Max, round 5): \"Notifications button\" has a small \"navigation bar\" line over its title, needed? If not, omit it; same for Settings button and others",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); quickSection("nav"); }); await sleep(1400);
      const over = await p.evaluate(() => Object.fromEntries(["morphe_hide_notifications_button", "morphe_show_settings_button", "morphe_hide_toolbar_notification_button"].map(k => [k, (document.querySelector(`[data-row="${k}"] .over`) || {}).textContent || ""])));
      ok(!over.morphe_hide_notifications_button && !over.morphe_show_settings_button, `"Navigation bar" is repeated under the Navigation bar card: ${JSON.stringify(over)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "swapped-create-button-stays-centred-and-both-buttons-flash",
    report: "Dec 1 (Max, round 5): \"Swap Create button with Notifications button\": Create is not centred in the nav bar; the setting should also flash the top item it changes",
    async run() {
      const { p, ctx, errors } = await open();
      const k = "morphe_swap_create_with_notifications_button";
      await p.evaluate(() => { setPicker(false); quickSection("nav"); }); await sleep(1200);
      // starts On, whatever Morphe's default (2.5.0-dev.8 made it Off), so the switch turns it Off
      await p.evaluate(k => { setPref(k, true); renderAll(); document.querySelector(`[data-row="${k}"]`).scrollIntoView({ block: "center" }); select(k, "list"); }, k); await sleep(1500);
      await p.evaluate(() => { window.__fl = []; new MutationObserver(ms => ms.forEach(m => { const e = m.target; if (e.classList.contains("flash") && !/\bflash\b/.test(m.oldValue || "") && e.dataset.k) window.__fl.push(e.dataset.k); })).observe($("stage"), { subtree: true, attributes: true, attributeFilter: ["class"], attributeOldValue: true }); });
      const sw = async () => { const t = await p.$(`[data-row="${k}"] .lt7, [data-row="${k}"] .sw`); await t.click(); await sleep(1300); };
      await sw(); // Off: the Create circle in the middle of the bar
      const c = await p.evaluate(() => { const e = document.querySelector('#stage [data-k="morphe_hide_create_button"]'), b = e.parentElement.getBoundingClientRect(), r = e.firstElementChild.getBoundingClientRect(); return { circle: r.left + r.width / 2, bar: b.left + b.width / 2 }; });
      const fl = await p.evaluate(() => window.__fl.splice(0));
      ok(Math.abs(c.circle - c.bar) < 2, `the Create button is ${(c.circle - c.bar).toFixed(1)}px off the middle of the navigation bar`);
      ok(fl.includes("morphe_hide_create_button") && fl.includes("morphe_hide_toolbar_notification_button"), `a swap flashed ${JSON.stringify(fl)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "buttons-order-has-drag-handles",
    report: "Dec 1 (Max, round 5): \"Navigation buttons order\" and \"Toolbar buttons order\" descriptions mention dragging buttons, but there are none",
    async run() {
      const { p, ctx, errors } = await open();
      await p.evaluate(() => { setPicker(false); quickSection("nav"); }); await sleep(1200);
      const k = "morphe_navigation_buttons_order";
      const b = await p.$(`[data-ordbtn="${k}"]`); ok(!!b, "the card has no button for the order");
      await b.scrollIntoViewIfNeeded(); await b.click(); await sleep(700);
      const h = await p.$$("#ordList .ordh"); ok(h.length >= 5, `the dialog has ${h.length} drag handles`);
      const bb = await h[0].boundingBox(); await p.mouse.move(bb.x + 24, bb.y + 24); await p.mouse.down();
      for (let i = 1; i <= 8; i++) { await p.mouse.move(bb.x + 24, bb.y + 24 + i * 9); await sleep(16); }
      await p.mouse.up(); await sleep(300);
      const ids = await p.evaluate(() => [...document.querySelectorAll("#ordList .ordrow")].map(r => r.dataset.id));
      ok(ids[1] === "FEwhat_to_watch", `dragging Home down one row gave ${ids.join(",")}`);
      await p.click("#odOk"); await sleep(900);
      const bar = await p.evaluate(() => [...document.querySelectorAll("#stage .navbar > .ntab")].filter(e => e.offsetWidth).map(e => e.dataset.k || "you"));
      ok(bar[0] === "morphe_hide_shorts_button" && bar[1] === "morphe_hide_home_button", `the navigation bar is drawn as ${bar.join(",")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "buttons-order-opens-the-editors-dialog-in-the-app",
    report: "Dec 2 (Max, round 8): \"Navigation buttons order\" and \"Toolbar buttons order\" opened Morphe's own white dialog on the phone, not the redesign's",
    async run() {
      // the app hands over its rows; Morphe flags the order rows "custom" (a format of its own), like any row that opens Morphe's editor
      const meta = { morphe_navigation_buttons_order: { type: "string", custom: true, default: "" }, morphe_toolbar_buttons_order: { type: "string", custom: true, default: "" }, morphe_test_custom_row: { type: "string", custom: true, default: "" } };
      const { ctx, p, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true, ...h.fakeApp({ values: { morphe_navigation_buttons_order: "", morphe_toolbar_buttons_order: "", morphe_test_custom_row: "" }, meta }) });
      const r = await p.evaluate(() => ({ acts: [...ext.liveActions], order: PREF.morphe_navigation_buttons_order?.type, tool: PREF.morphe_toolbar_buttons_order?.type }));
      ok(r.acts.includes("morphe_test_custom_row"), `setup: a custom row of Morphe's did not become a row that opens Morphe's editor: ${JSON.stringify(r)}`);
      ok(!r.acts.some(k => /_buttons_order$/.test(k)) && r.order === "string" && r.tool === "string", `a buttons order row opens Morphe's own dialog in the app: ${JSON.stringify(r)}`);
      await p.evaluate(async () => { setPicker(false); goToSetting("morphe_navigation_buttons_order"); await new Promise(r => setTimeout(r, 1400)); });
      const b = await p.$('[data-ordbtn="morphe_navigation_buttons_order"]'); ok(!!b, "the Navigation buttons order card has no button for the editor's dialog in the app");
      await b.scrollIntoViewIfNeeded(); await b.tap(); await sleep(800);
      ok(await p.evaluate(() => document.querySelectorAll("#ordList .ordrow").length >= 4), "the editor's buttons order dialog did not open in the app");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "hide-descriptions-leave-hide-to-the-toggle",
    report: "Dec 2 (Max, round 8): \"Live streams: Hides videos that are live now in the home feed and search results\": in the clean design the toggle already says Hide, so descriptions should not repeat it",
    async run() {
      const { p, ctx } = await open();
      const r = await p.evaluate(() => { design = "clean"; const bad = [], seen = [];
        for (const k of Object.keys(PREF)) { const raw = PREF[k].summary || ""; if (PREF[k].type !== "boolean" || PREF[k].summaryOn || PREF[k].summaryOff || !/^hides\s/i.test(raw) || !cleanOf(k)?.labels.includes("Hide")) continue; // (a toggle that reads On / Off keeps "Hides")
          const s = String(summaryFor(k) || ""); seen.push(k); if (/^(hides|shows)\s/i.test(s)) bad.push(`${shownTitle(k)}: ${s.slice(0, 60)}`); }
        return { bad, seen: seen.length, live: summaryFor("morphe_hide_live_streams"), title: shownTitle("morphe_hide_live_streams") }; });
      ok(r.seen > 10, `setup: only ${r.seen} descriptions start with Hides`);
      ok(/^Videos that are live now/.test(r.live), `Live streams reads ${JSON.stringify(r.live)}`);
      ok(!r.bad.length, `descriptions still say what the toggle says: ${r.bad.slice(0, 6).join("; ")}`);
      await ctx.close();
    },
  },
  {
    name: "channel-buttons-story-keeps-name-and-pill-apart",
    report: "Dec 2 (Max, round 8): \"Channel buttons\": the channel's name ran over the Subscribe pill in the animation on the phone (Android drew the small text at 8 px)",
    async run() {
      const { p, ctx } = await open();
      const k = "morphe_hide_channel_buttons";
      await p.evaluate(async k => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1200)); select(k, "list"); await new Promise(r => setTimeout(r, 2200)); }, k);
      const r = await p.evaluate(async () => {
        // Android WebView's 8 px minimum font size, as the phone drew it before 0.1.25
        document.querySelectorAll("#canvas *").forEach(e => { if ([...e.childNodes].some(n => n.nodeType === 3 && n.textContent.trim()) && parseFloat(getComputedStyle(e).fontSize) < 8) e.style.fontSize = "8px"; });
        await new Promise(r => setTimeout(r, 200));
        return [...document.querySelectorAll("#canvas .dev:not(.pt7)")].map(d => { const pill = [...d.querySelectorAll("span")].find(e => e.textContent.trim() === "Subscribe"); if (!pill) return null;
          const name = pill.closest(".tgt7, span").parentElement.closest("div[style*='display:flex']")?.querySelector("div[style*='flex:1']") || pill.parentElement.previousElementSibling;
          const P = pill.getBoundingClientRect(), N = name.getBoundingClientRect(), clips = getComputedStyle(name).overflow === "hidden";
          return { pillFits: pill.scrollWidth <= pill.clientWidth + 1, nameRight: (clips ? N.right : N.left + name.scrollWidth * (N.width / (name.offsetWidth || 1))) - P.left, shown: P.width > 1 }; }).filter(Boolean);
      });
      ok(r.length && r.some(x => x.shown), `setup: no Subscribe pill drawn: ${JSON.stringify(r)}`);
      for (const x of r.filter(x => x.shown)) ok(x.pillFits && x.nameRight <= 1, `the channel's name runs ${x.nameRight.toFixed(1)} px over the Subscribe pill (pill holds its word: ${x.pillFits})`);
      await ctx.close();
    },
  },
  {
    name: "card-growth-holds-its-corners-still",
    report: "Dec 2 (Max, round 8): opening a card from the main menu stutters; the round corners were animated, which redrew the whole screen every frame, and the menu was repainted during the growth",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { window.__kf = []; const real = Element.prototype.animate; Element.prototype.animate = function (kf, o) { if (this.classList && this.classList.contains("editor")) window.__kf.push(JSON.stringify(kf)); return real.call(this, kf, o); }; });
      await sleep(1500); // (past the menu's own fits after the page loads)
      const gid = await p.evaluate(() => groupOf("feed").id);
      await p.evaluate(() => { window.__mut = 0; window.__growing = false; new MutationObserver(ms => { ms = ms.filter(m => !(m.type === "attributes" && m.target.classList.contains("gcard"))); /* (the tapped card's own press state) */ if (document.querySelector(".editor")?._grow) ms.forEach(m => (window.__mutl ||= []).push(m.type + ":" + (m.attributeName || "") + ":" + (m.target.className || m.target.id || m.target.tagName) + ":" + String(m.oldValue ?? "").slice(0, 40))), window.__mut += ms.length; }).observe($("pickGrid"), { childList: true, subtree: true, attributes: true, attributeFilter: ["class", "style"] }); });
      const card = await p.$(`#pickGrid [data-group="${gid}"]`); await card.tap();
      const corners = await p.evaluate(async () => { await new Promise(r => setTimeout(r, 60)); return getComputedStyle(document.querySelector(".editor")).borderTopLeftRadius; });
      await sleep(1400);
      const r = await p.evaluate(() => ({ kf: window.__kf, mut: window.__mut, l: window.__mutl }));
      ok(r.kf.length, "setup: the card did not grow into its screen");
      ok(!r.kf.some(k => /border-?[Rr]adius/.test(k)), `the growth animates the round corners (redrawn every frame): ${String(r.kf.find(k => /border-?[Rr]adius/.test(k))).slice(0, 160)}`);
      ok(parseFloat(corners) > 0, `the growing screen has no round corners (${corners})`);
      ok(r.mut === 0, `the main menu was repainted ${r.mut} times while the card grew ${JSON.stringify(r.l)}`);
      await ctx.close();
    },
  },
  {
    name: "toggles-keep-their-glide-when-the-app-answers-late",
    report: "Dec 2 (Max, round 9): \"Custom playback speed menu\" and App refresh rate (Default to a rate) had no animation and no glass effect on the phone, while \"Speed change notifications\" did; only settings that unlock others were hit",
    async run() {
      for (const d of ["clean", "toggles"]) {
        const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
        const K = "morphe_custom_speed_menu", KID = "morphe_restore_old_speed_menu";
        await p.evaluate(async ([d, K]) => { theme = "glass"; applyTheme(); glassForced = 1; glassTierApply(); design = d; setPicker(false); renderAll(); goToSetting(K); await new Promise(r => setTimeout(r, 1400)); }, [d, K]);
        // Morphe's availability for the setting it unlocks, as the app keeps it; its answer to a change comes a moment later
        await p.evaluate(KID => { ext.liveAvail[KID] = true; window.__mv = 0; const t0 = performance.now(); const f = () => { if (performance.now() - t0 > 1500) return;
          if (document.querySelector("#list .glayer, #list glide-layer, #list .lqhold") || [...document.querySelectorAll("#list .sw")].some(x => x._swAnim && x._swAnim.playState === "running")) window.__mv++;
          requestAnimationFrame(f); }; requestAnimationFrame(f); }, KID);
        const t = await p.$(`#list [data-row="${K}"] .lt7, #list [data-row="${K}"] .sw`); ok(!!t, `${d}: setup: no toggle on Custom playback speed menu`);
        await t.tap(); await sleep(90);
        await p.evaluate(KID => morpheAvailability({ [KID]: false }), KID); await sleep(1600);
        const r = await p.evaluate(([K, KID]) => ({ frames: window.__mv, val: state[K], avail: ext.liveAvail[KID] }), [K, KID]);
        ok(r.val === false && r.avail === false, `${d}: setup: the change or Morphe's answer did not land: ${JSON.stringify(r)}`);
        ok(r.frames >= 12, `${d}: the toggle's glide was cut off by Morphe's answer (${r.frames} frames of motion)`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "top-bar-comes-back-only-from-the-preview",
    report: "Dec 2 (Max, round 9): scrolling up in the settings list no longer brings the top bar back; a swipe down on the live preview does, and a preview window that scrolls by itself takes the first swipe for the bar, the next one for itself",
    async run() {
      const { p, ctx } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { quickSection("sponsorblock"); setPicker(false); }); await sleep(1500);
      await p.evaluate(() => { $("scroller").scrollTop = 900; }); await sleep(300);
      const cdp = await ctx.newCDPSession(p);
      const tp = (type, x, y) => cdp.send("Input.dispatchTouchEvent", { type, touchPoints: type === "touchEnd" ? [] : [{ x, y }] });
      const swipe = async (x, y0, dy) => { await tp("touchStart", x, y0); for (let i = 1; i <= 12; i++) { await tp("touchMove", x, y0 + dy * i / 12); await sleep(16); } await tp("touchEnd"); await sleep(700); };
      const hid = () => p.evaluate(() => $("app").classList.contains("barhidden"));
      const listY = await p.evaluate(() => Math.round($("scroller").getBoundingClientRect().bottom - 120));
      await swipe(300, listY, -240); ok(await hid(), "setup: the top bar did not hide on a swipe up in the list");
      await swipe(300, listY - 300, 160);
      const r1 = await p.evaluate(() => ({ hid: $("app").classList.contains("barhidden"), y: $("scroller").scrollTop }));
      ok(r1.y > 8, `setup: the list reached its top (${r1.y})`);
      ok(r1.hid, "scrolling up in the list brought the top bar back");
      const st = await p.evaluate(() => { const r = $("stick").getBoundingClientRect(); return [Math.round(r.left + r.width / 2), Math.round(r.top + r.height * .4)]; });
      await swipe(st[0], st[1], 120);
      ok(!(await hid()), "a swipe down on the live preview did not bring the top bar back");
      // a window in the preview that scrolls by itself (a scene's .inner-scroll): the first swipe down brings the
      // bar, the next scrolls the window
      await p.evaluate(() => { quickSection("feed"); }); await sleep(1500);
      await p.evaluate(() => { $("scroller").scrollTop = 900; }); await sleep(300);
      await swipe(300, listY, -240); ok(await hid(), "setup: the top bar did not hide again");
      const w0 = await p.evaluate(() => { const w = [...document.querySelectorAll("#stick .inner-scroll")].find(e => e.scrollHeight > e.clientHeight + 40 && e.offsetHeight > 60); if (!w) return null; w.id = "__scr"; w.scrollTop = 40; const r = w.getBoundingClientRect(); return [Math.round(r.left + r.width / 2), Math.round(r.top + Math.min(30, r.height / 4)), w.scrollTop]; });
      ok(w0, "setup: no scrolling window in the Feed preview");
      await swipe(w0[0], w0[1], 80);
      const r2 = await p.evaluate(() => ({ hid: $("app").classList.contains("barhidden"), w: $("__scr").scrollTop }));
      ok(!r2.hid, "the first swipe down on a scrolling preview window did not bring the top bar back");
      ok(r2.w === w0[2], `the first swipe down scrolled the preview window instead (${w0[2]} to ${r2.w})`);
      const w1 = await p.evaluate(() => { const r = $("__scr").getBoundingClientRect(); return [Math.round(r.left + r.width / 2), Math.round(r.top + Math.min(30, r.height / 4))]; }); // (the bar moved it down)
      await swipe(w1[0], w1[1], 80);
      ok(await p.evaluate(() => $("__scr").scrollTop) < w0[2], "the second swipe down did not scroll the preview window");
      await ctx.close();
    },
  },
  {
    name: "glass-light-has-contrast-and-shaded-controls",
    report: "Dec 2 (Max, round 9): Glass in light mode had very poor contrast (cards, menus, separation); the tabs' shading in light mode appeared at once instead of with the glide; every toggle, pill and button in Glass should carry a shading",
    async run() {
      for (const light of [true, false]) {
        const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true, light });
        await p.evaluate(async light => { ext.ytDark = !light; theme = "glass"; applyTheme(); setPicker(false); quickSection("player"); await new Promise(r => setTimeout(r, 1400)); }, light);
        const r = await p.evaluate(() => {
          const rgba = c => { const m = /rgba?\(([\d.]+),\s*([\d.]+),\s*([\d.]+)(?:,\s*([\d.]+))?\)/.exec(c) || []; return m.length ? [+m[1], +m[2], +m[3], m[4] === undefined ? 1 : +m[4]] : null; };
          const drop = e => getComputedStyle(e).boxShadow.split(/,(?![^(]*\))/).some(x => !/inset/.test(x) && /px/.test(x) && !/^\s*none/.test(x));
          const els = ["#list .lt7", "#list .ctl .opt", ".tabs7 .tab7", ".appbar .iconbtn", "#list .kidbtn"].map(q => [q, document.querySelector(q)]).filter(([, e]) => e && e.offsetWidth);
          const card = document.querySelector("#list .group > .row, #list .group > .unit");
          return { lite: $("phone").classList.contains("lite"), shaded: els.map(([q, e]) => [q, drop(e)]), card: rgba(getComputedStyle(card).backgroundColor), track: rgba(getComputedStyle(document.querySelector("#list .lt7")).backgroundColor), line: rgba(getComputedStyle(document.querySelector("#phone")).getPropertyValue("--g-line")) };
        });
        const tag = light ? "light" : "dark";
        ok(r.lite === light, `${tag}: setup: the page is not in YouTube ${tag}`);
        ok(r.shaded.length >= 4 && r.shaded.every(x => x[1]), `${tag}: controls without a shading: ${JSON.stringify(r.shaded.filter(x => !x[1]).map(x => x[0]))}`);
        if (light) {
          ok(r.card && r.card[3] >= .6, `light: the setting cards are too see-through to stand off the ground: ${JSON.stringify(r.card)}`);
          ok(r.track && r.track[0] < 128 && r.track[3] >= .05, `light: toggles are not a step darker than their card: ${JSON.stringify(r.track)}`);
          ok(r.line && r.line[3] >= .12, `light: lines between settings are too faint: ${JSON.stringify(r.line)}`);
        }
        // the picked tab's shading moves with the glide: under way while the colour travels
        const t = await p.$('.tabs7 .tab7[aria-selected="false"]'); await t.tap(); await sleep(120);
        const sh = await p.evaluate(() => { const n = document.querySelector('.tabs7 .tab7[aria-selected="true"]'); const bub = n.parentElement.querySelector(":scope > .lqbub > b"); return { moving: n.getAnimations().some(a => a.playState === "running" && (a.transitionProperty === "box-shadow" || (a.effect?.getKeyframes() || []).some(k => "boxShadow" in k))) || !!(bub && n.parentElement.classList.contains("lqhold") && getComputedStyle(bub).boxShadow !== "none"), gliding: n.parentElement.classList.contains("gliding") || n.parentElement.classList.contains("lqhold") }; });
        ok(sh.moving, `${tag}: the picked tab's shading does not fade in with the glide (${JSON.stringify(sh)})`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "post-image-pills-sit-under-the-post",
    report: "Dec 1 (Max, round 6): \"Download post images\": lower the black pills to the bottom, the black part of the preview",
    async run() {
      const { p, ctx, errors } = await open();
      await p.evaluate(() => { setPicker(false); quickSection("feed"); }); await sleep(1200);
      await p.evaluate(() => select("morphe_post_image_download", "list")); await sleep(2600);
      // each phone's pill is under the post's buttons (the lowest icons), not over them
      const devs = await p.evaluate(() => [...document.querySelectorAll("#canvas .dev:not(.pt7)")].map(d => {
        const t = d.querySelector(".t7"), icons = [...d.querySelectorAll("svg")].filter(s => !s.closest(".t7, #scFinger")).map(s => s.getBoundingClientRect().bottom);
        return { pill: t && t.getBoundingClientRect().top, row: Math.max(...icons), text: t && t.textContent };
      }));
      ok(devs.length === 2 && devs.every(d => d.pill), `setup: two phones with a pill: ${JSON.stringify(devs)}`);
      ok(devs.every(d => d.pill >= d.row + 2), `a pill sits over the post: ${JSON.stringify(devs)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "flying-frame-lands-with-the-thumbnail-corners",
    report: "Dec 1 (Max, rounds 6 and 7): \"Extract video frame from\": at the end there's a stutter as the shape adjusts; the colour inside the square still shifts in the last frames",
    async run() {
      const { p, ctx, errors } = await open();
      await p.evaluate(() => { setPicker(false); quickSection("dearrow"); }); await sleep(1200);
      // the copy's drawn corners on its last frame against the thumbnail's: they must match, or the shape snaps
      await p.evaluate(() => {
        window.__c = []; const t0 = performance.now();
        const f = () => { document.querySelectorAll("#canvas .dev").forEach((d, n) => { const fl = [...d.children].find(c => c.style && c.style.transformOrigin === "0px 0px"), th = d.querySelector(".th8"); if (fl && th) { const cs = getComputedStyle(fl), m = new DOMMatrix(cs.transform), [rx, ry = rx] = cs.borderTopLeftRadius.split(" ").map(parseFloat); window.__c[n] = [rx * m.a, ry * m.d, parseFloat(getComputedStyle(th).borderTopLeftRadius), fl.offsetWidth - th.offsetWidth, fl.offsetHeight - th.offsetHeight]; } }); if (performance.now() - t0 < 2600) requestAnimationFrame(f); };
        requestAnimationFrame(f); select("morphe_dearrow_thumbnail_stills_time", "list");
      });
      await sleep(2800);
      const c = (await p.evaluate(() => window.__c)).filter(Boolean);
      ok(c.length, "setup: no flying copy seen");
      ok(c.every(([x, y, r]) => Math.abs(x - r) < 1 && Math.abs(y - r) < 1), `the copy's corners (x, y) end unlike the thumbnail's (r): ${JSON.stringify(c.map(a => a.map(v => +v.toFixed(1))))}`);
      // round 7: the copy draws its picture at the thumbnail's own size, so the picture doesn't shift when the thumbnail takes over
      ok(c.every(a => Math.abs(a[3]) < 1 && Math.abs(a[4]) < 1), `the copy is drawn at another size than the thumbnail (w, h px off): ${JSON.stringify(c.map(a => a.slice(3)))}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "channel-search-hand-sits-low-and-little-fade",
    report: "Dec 1 (Max, round 6): \"Search within channel\": finger icon lower, less fade on the bottom",
    async run() {
      const { p, ctx, errors } = await open();
      await p.evaluate(() => { setPicker(false); quickSection("channel"); }); await sleep(1200);
      await p.evaluate(() => { window.__t = []; new MutationObserver(ms => ms.forEach(m => { const f = m.target; if (f.id === "scFinger" && f.classList.contains("tap") && !/\btap\b/.test(m.oldValue || "")) { const d = f.closest(".dev"), hit = d.querySelector(".chb7") || d.querySelector(".ysb7"), a = f.getBoundingClientRect(), b = hit.getBoundingClientRect(); window.__t.push({ y: (a.top - b.top) / b.height, cut: +d.dataset.cut || 44 }); } })).observe(document.body, { subtree: true, attributes: true, attributeFilter: ["class"], attributeOldValue: true }); select("morphe_channel_search", "list"); });
      await sleep(1800);
      const t = await p.evaluate(() => window.__t);
      ok(t.length, "setup: the hand never tapped");
      // the hand's point on the button's lower edge (it was on its middle, the hand over the button)
      ok(t.every(x => x.y >= .8), `the hand points too high on the button (share of its height): ${JSON.stringify(t)}`);
      ok(t.every(x => x.cut <= 20), `the phone's bottom is cut and faded by ${JSON.stringify(t.map(x => x.cut))} px`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "toolbar-cards-sit-outside-the-navigation-bar-group",
    report: "Dec 1 (Max, round 6): \"Notifications button\" in Navigation says \"Toolbar\" (the top bar's card sat inside the Navigation bar group)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); quickSection("nav"); }); await sleep(1400);
      const rows = await p.evaluate(() => [...document.querySelectorAll("#list [data-row]")].map(r => ({ k: r.dataset.row, inNav: !!r.closest('.kids[data-kids-of="morphe_hide_navigation_bar"]') })));
      const at = k => rows.findIndex(r => r.k === k);
      for (const k of ["morphe_hide_toolbar_notification_button", "morphe_hide_toolbar_create_button"]) {
        ok(at(k) >= 0, `setup: no card ${k}`);
        ok(!rows[at(k)].inNav, `${k} sits inside the Navigation bar group`);
      }
      ok(Math.abs(at("morphe_hide_toolbar_notification_button") - at("morphe_hide_toolbar_create_button")) === 1, `the top bar's Notifications and Create cards are apart: ${rows.map(r => r.k.replace("morphe_", "")).join(", ")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "buttons-order-pill-fits-its-buttons",
    report: "Dec 1 (Max, round 6): \"Navigation buttons order\": make the pill not as long, the empty space makes it look awkward",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); quickSection("nav"); }); await sleep(1400);
      const g = await p.evaluate(() => [...document.querySelectorAll("[data-ordbtn]")].map(b => { const ic = b.querySelector(".ordic").getBoundingClientRect(), h = b.querySelector(":scope > svg").getBoundingClientRect(); return { k: b.dataset.ordbtn, space: Math.round(h.left - ic.right) }; }));
      ok(g.length >= 1, "setup: no order card");
      // the handle comes right after the buttons, not at the far end of a full-width pill
      ok(g.every(x => x.space <= 20), `empty space inside the pill (px): ${JSON.stringify(g)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "post-buttons-fit-inside-the-post",
    report: "Dec 1 (Max, round 7): \"Download post images\": the preview's items are not centred (Share ran past the phone's edge)",
    async run() {
      const { p, ctx, errors } = await open();
      await p.evaluate(() => { setPicker(false); quickSection("feed"); }); await sleep(1200);
      await p.evaluate(() => select("morphe_post_image_download", "list")); await sleep(2400);
      // every button of the post's row sits within the post's width (the image above sets it)
      const g = await p.evaluate(() => [...document.querySelectorAll("#canvas .dev:not(.pt7)")].map(d => {
        const img = [...d.querySelectorAll(".pg7 div")].find(e => e.style.height === "38px").getBoundingClientRect();
        const row = [...d.querySelectorAll(".pg7 span")].filter(s => s.style.borderRadius === "5px").map(s => s.getBoundingClientRect());
        return { l: Math.round(Math.min(...row.map(r => r.left)) - img.left), r: Math.round(img.right - Math.max(...row.map(r => r.right))), n: row.length };
      }));
      ok(g.length === 2 && g[1].n === 5, `setup: ${JSON.stringify(g)}`);
      ok(g.every(x => x.l >= -1 && x.r >= -1 && Math.abs(x.l - x.r) <= 2), `the row is not lined up with the post (px left, right): ${JSON.stringify(g)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "menu-disable-button-asks-and-turns-the-editor-off",
    report: "Dec 1 (Max, round 7): \"Disable redesign\" button on 0.1.23 is not working, I press and nothing happens",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { window.__off = 0; window.MorpheApp = Object.assign(window.MorpheApp || {}, { disableEditor() { window.__off++; } }); setPicker(true); }); await sleep(900);
      await p.click("#barOff"); await sleep(500);
      const asked = await p.evaluate(() => !!document.querySelector("#dlgBox [data-dlg-ok]") && /Disable/.test($("dlgBox").textContent));
      ok(asked, "pressing Disable opened no dialog");
      if (asked) { await p.click("#dlgBox [data-dlg-ok]"); await sleep(400); }
      ok(await p.evaluate(() => window.__off === 1), "confirming did not turn the editor off");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "reset-buttons-do-nothing-when-nothing-to-reset",
    report: "Dec 1 (Max, round 7): when any reset button is pressed with nothing to reset (already default), no popup and the button does nothing; Navigation buttons order and Toolbar buttons order Reset red as in other menus",
    async run() {
      const { p, ctx, errors } = await open("app/index.html");
      await p.evaluate(() => { setPicker(false); quickSection("nav"); }); await sleep(1200);
      // the top bar's Reset with every setting at its default: no popup, no message
      const top = await p.evaluate(async () => { $("btnReset").disabled = false; $("btnReset").click(); await new Promise(r => setTimeout(r, 400)); return { dlg: $("dlg").classList.contains("open"), snack: ($("snack")?.classList.contains("show") || false) }; });
      ok(!top.dlg && !top.snack, `Reset with nothing to reset still answered: ${JSON.stringify(top)}`);
      // the order dialog: Reset greyed out (and red) at Morphe's order, live once a button is moved
      const ord = await p.evaluate(async () => { orderDialog("morphe_navigation_buttons_order"); await new Promise(r => setTimeout(r, 500)); const b = $("odReset"), red = getComputedStyle(b).color;
        const l = $("ordList"); l.insertBefore(l.children[1], l.children[0]); l.dispatchEvent(new Event("ordmoved")); const after = b.disabled; closeDialog(); return { dis: b.disabled, before: true, red, neg: b.classList.contains("neg"), after }; });
      ok(ord.neg && /^rgb\((1[5-9]\d|2\d\d),/.test(ord.red), `the order dialog's Reset is not red: ${JSON.stringify(ord)}`);
      ok(!ord.after, `Reset stayed greyed out after a button was moved: ${JSON.stringify(ord)}`);
      const ord0 = await p.evaluate(async () => { orderDialog("morphe_toolbar_buttons_order"); await new Promise(r => setTimeout(r, 500)); const d = $("odReset").disabled; closeDialog(); return d; });
      ok(ord0, "the order dialog's Reset can be pressed with the buttons in Morphe's order");
      // a text dialog's Default: greyed out while the field holds the default
      const k = "morphe_aislist_submit_username";
      const txt = await p.evaluate(async k => { setPref(k, defaults[k]); textDialog(k); await new Promise(r => setTimeout(r, 400)); const b = $("dtDef"); if (!b) return null; const d0 = b.disabled; const f = $("dText"); f.value += "x"; f.dispatchEvent(new Event("input")); const d1 = b.disabled; closeDialog(); return { d0, d1 }; }, k);
      ok(txt && txt.d0 && !txt.d1, `the text dialog's Default does not follow the field: ${JSON.stringify(txt)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "option-pills-glide-on-a-busy-phone",
    report: "Dec 2 (Max, round 8): certain toggles have no animation at all, glass or not, like \"Left swipe gesture\", \"Fullscreen video scale\"",
    async run() {
      // (the phone is slower than this computer: at 6x CPU the redraw after a press took over 400 ms, and the glide
      // gave up waiting for it)
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const cdp = await ctx.newCDPSession(p); const out = {};
      for (const k of ["morphe_swipe_left_zone", "morphe_fullscreen_video_scale"]) {
        await p.evaluate(async k => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1500)); document.querySelector(`[data-row="${k}"]`).scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 400)); }, k);
        await cdp.send("Emulation.setCPUThrottlingRate", { rate: 6 });
        out[k] = await p.evaluate(k => {
          const o = document.querySelector(`#list .opt[data-set="${k}"]:not([aria-pressed="true"])`); if (!o) return { none: true };
          const t0 = performance.now(), before = state[k]; ensureMod(); optSnap(o); setPref(k, coerce(k, o.dataset.val)); afterChange(k, before); const ms = Math.round(performance.now() - t0); optGlide();
          const g = document.querySelector(`#list .opt[data-set="${k}"]`)?.closest(".optgrid"); return { ms, glide: !!(g && g._glide) };
        }, k);
        await cdp.send("Emulation.setCPUThrottlingRate", { rate: 1 }); await sleep(800);
      }
      for (const [k, r] of Object.entries(out)) ok(r.glide, `${k}: the pick did not glide after a slow redraw: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "controls-tray-pill-does-not-light-up-the-whole-preview",
    report: "Dec 2 (Max, round 8): in Player > Controls, pressing the little UI icon that enlarges into its list conflicts with the whole live preview green outline; not the press area, some kind of bug",
    async run() {
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(async () => { setPicker(false); quickSection("player"); await new Promise(r => setTimeout(r, 1200)); select("morphe_hide_player_control_buttons_background", "list"); await new Promise(r => setTimeout(r, 1200));
        window.__fl = 0; new MutationObserver(ms => { for (const m of ms) if (m.target.classList && m.target.classList.contains("flash")) window.__fl++; }).observe(document.getElementById("app"), { attributes: true, attributeFilter: ["class"], subtree: true }); });
      const xy = await p.evaluate(() => { const b = document.querySelector("#stage [data-tray]"); if (!b) return null; const q = b.getBoundingClientRect(); return [q.x + q.width / 2, q.y + q.height / 2]; });
      ok(xy, "setup: no tray pill in the Controls preview");
      await p.touchscreen.tap(xy[0], xy[1]); await sleep(700);
      const r = await p.evaluate(() => ({ tray: trayOpen, flashes: window.__fl }));
      ok(r.tray, `the tray pill did not open the tray: ${JSON.stringify(r)}`);
      ok(r.flashes === 0, `opening the tray lit up the preview (${r.flashes} flashes)`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "new-morphe-settings-are-tagged-new-and-say-preview-unsupported",
    report: "Dec 2 (Max, round 8): \"Feed card layout\" offers 2 more toggles on the phone; new things not processed yet must get their position and pressing must show a clear large toast on the live preview \"Preview unsupported yet\". Dec 2 01:26: update to 2.5.0-dev.8 and add a green \"new\" tag to the brand new settings or toggles",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const r = await p.evaluate(async () => {
        // (every New setting was reviewed on Dec 9: the last fifteen reviewed are made New again for this check)
        if (!CAT.newSince.keys.length) { CAT.newSince.keys = CAT.newSince.reviewed.slice(0, 15); newOf = null; buildMembers(); renderAll(); }
        const out = { src: CAT.source, since: CAT.newSince && CAT.newSince.keys.length + (CAT.newSince.reviewed || []).length }; // (new since the review, still New or approved since)
        setPicker(false); quickSection("feed"); await new Promise(r => setTimeout(r, 1200));
        // (Dec 11: once Home's last New settings were approved, the latest reviewed ones are made New again for this check)
        if (![...document.querySelectorAll("#list .tag.new")].some(t => !t.closest(".opt"))) { CAT.newSince.keys.push(...CAT.newSince.reviewed.filter(k => !CAT.newSince.keys.includes(k))); newOf = null; buildMembers(); renderAll(); setPicker(false); quickSection("feed"); await new Promise(r => setTimeout(r, 1200)); }
        const tags = [...document.querySelectorAll("#list .tag.new")];
        out.valTags = tags.filter(t => t.closest(".opt")).map(t => t.closest(".opt").dataset.val);
        out.rowTags = tags.filter(t => !t.closest(".opt")).map(t => t.closest("[data-row]").dataset.row);
        out.green = tags[0] ? getComputedStyle(tags[0]).color === getComputedStyle(document.body).getPropertyValue("--m-success").trim() || /rgb\(14[0-9], 2[01][0-9], 1[34][0-9]\)/.test(getComputedStyle(tags[0]).color) : false;
        const toast = () => { const t = document.querySelector(".pvtoast"); return !!t && t.classList.contains("show") && t.textContent; };
        const o = document.querySelector('#list .opt[data-set="morphe_feed_card_layout"][data-val="CARDS_WITH_AVATAR_GLOW"]'); o.scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 300));
        let fl = 0; const mo = new MutationObserver(ms => { for (const m of ms) if (m.target.classList && m.target.classList.contains("flash")) fl++; }); mo.observe($("app"), { attributes: true, attributeFilter: ["class"], subtree: true });
        o.click(); await new Promise(r => setTimeout(r, 300)); out.valueToast = toast(); out.valueFlash = fl;
        mo.disconnect(); await new Promise(r => setTimeout(r, 2600)); // (the toast has gone)
        // (a new setting that has an animation of its own shows it instead: 23b9aa9)
        // (a New setting with no preview: on Home while it has one, else on Behaviour, once Home's were approved)
        const plain = () => [...document.querySelectorAll("#list .tag.new")].filter(t => !t.closest(".opt")).map(t => t.closest("[data-row]").dataset.row).find(k => parentsOk(k) && !SCN[k] && !A[k] && document.querySelector(`#list [data-row="${k}"]`)?.offsetParent);
        let rk = plain(); if (!rk) { setPicker(false); quickSection("behaviour"); await new Promise(r => setTimeout(r, 1200)); rk = plain(); }
        // (Dec 11: every New setting has a preview now: a plain switch with none is made New for the check)
        if (!rk) {
          const k = [...document.querySelectorAll("#list [data-row]")].map(r => r.dataset.row).find(k => PREF[k] && !SCN[k] && !A[k] && PREF[k].type === "boolean" && parentsOk(k) && document.querySelector(`#list [data-row="${k}"] .ttl`));
          CAT.newSince.keys.push(k); newOf = null; buildMembers(); renderAll(); await new Promise(r => setTimeout(r, 800)); rk = k;
        }
        out.rowKey = rk;
        document.querySelector(`#list [data-row="${rk}"]`).scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 500));
        return out;
      });
      // a finger's tap on the new setting's title
      const xy = await p.evaluate(k => { const b = document.querySelector(`#list [data-row="${k}"] .ttl`).getBoundingClientRect(); window.__fl = 0; new MutationObserver(ms => { for (const m of ms) if (m.target.classList && m.target.classList.contains("flash")) window.__fl++; }).observe($("app"), { attributes: true, attributeFilter: ["class"], subtree: true }); return [b.x + 12, b.y + b.height / 2]; }, r.rowKey);
      await p.touchscreen.tap(xy[0], xy[1]); await sleep(300);
      Object.assign(r, await p.evaluate(() => { const t = document.querySelector(".pvtoast"); return { rowToast: !!t && t.classList.contains("show") && t.textContent, rowFlash: window.__fl, rowSel: selected }; }));

      ok(/morphe-patches@/.test(r.src) && !/ff240eb/.test(r.src) && r.since > 50, `the settings list is not Morphe 2.5.0-dev.8 or newer with its new settings listed: ${JSON.stringify(r).slice(0, 200)}`);
      ok(["CARDS_WITH_AVATAR_GLOW", "CARDS_WITH_ACTION_BUTTONS_AND_AVATAR_GLOW"].every(v => r.valTags.includes(v)), `Feed card layout's new choices carry no New tag: ${r.valTags}`);
      ok(r.rowTags.length > 0 && r.green, `new Home feed settings carry no green New tag: ${JSON.stringify(r.rowTags)} green=${r.green}`);
      ok(r.valueToast === "Preview unsupported yet" && r.rowToast === "Preview unsupported yet", `pressing a new choice or setting did not say "Preview unsupported yet": ${r.valueToast} / ${r.rowToast} (${r.rowKey}, ${r.rowSel})`);
      ok(!r.valueFlash && !r.rowFlash, `pressing a new choice or setting flashed the preview: ${r.valueFlash} / ${r.rowFlash}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "new-tag-keeps-the-choice-name-centred",
    report: "Dec 2 (Max, round 10): \"Auto captions visibility\" a) \"default\" text is not centered to the pill",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const r = await p.evaluate(async () => {
        const out = [];
        for (const k of ["morphe_auto_captions_style", "morphe_feed_card_layout"]) {
          setPicker(false); quickSection(sectionOf(k)); await new Promise(r => setTimeout(r, 1200));
          for (const b of document.querySelectorAll(`#list .opt[data-set="${k}"]`)) {
            const tag = b.querySelector(".tag.new"); if (!tag || !b.offsetWidth) continue;
            const rg = document.createRange(); rg.selectNodeContents(b.querySelector(".ol").firstChild);
            const t = rg.getBoundingClientRect(), br = b.getBoundingClientRect(), tr = tag.getBoundingClientRect();
            out.push({ k, v: b.dataset.val, off: Math.round(((t.left + t.right) / 2 - (br.left + br.right) / 2) * 10) / 10, tagIn: tr.left >= br.left && tr.right <= br.right && tr.bottom <= br.bottom + .5 });
          }
        }
        return out;
      });
      ok(r.some(x => x.v === "DEFAULT") && r.length >= 3, `no new choices found: ${JSON.stringify(r)}`);
      const bad = r.filter(x => Math.abs(x.off) > 1.5 || !x.tagIn);
      ok(!bad.length, `a new choice's name is not centred in its pill, or its New tag leaves the pill: ${JSON.stringify(bad)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "unsupported-toast-leaves-when-a-drawn-choice-is-picked",
    report: "Dec 2 (Max, round 10): \"Auto captions visibility\" b) switching from \"default\" to any other pill does not destroy the \"preview not supported yet\" warning pill, it just stays on screen, covering an existing animation",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const k = "morphe_auto_captions_style";
      await p.evaluate(async k => { SCN_KNOWS[k]?.delete("DEFAULT"); ensureMod(); setPref(k, "BOTH_ENABLED"); commit(); setPicker(false); quickSection(sectionOf(k)); await new Promise(r => setTimeout(r, 1200));
        document.querySelector(`#list .opt[data-set="${k}"]`).scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 400)); }, k);
      const tap = async v => { const xy = await p.evaluate(([k, v]) => { const b = document.querySelector(`#list .opt[data-set="${k}"][data-val="${v}"]`).getBoundingClientRect(); return [b.x + b.width / 2, b.y + b.height / 2]; }, [k, v]); await p.touchscreen.tap(xy[0], xy[1]); };
      const shown = () => p.evaluate(() => { const t = document.querySelector(".pvtoast"); return !!t && t.classList.contains("show"); });
      await tap("DEFAULT"); await sleep(400); const onDefault = await shown();
      await tap("BOTH_DISABLED"); await sleep(150); const afterOther = await shown();
      await tap("DEFAULT"); await sleep(400); const again = await shown();
      await tap("WITH_VOLUME_ONLY"); await sleep(150); const afterThird = await shown();
      // Dec 2 (Max, round 13): "if it's centered aka known, why does it show the unsupported then...support it": its
      // story draws Default, so it says nothing (above, the story was told it does not know it, as before)
      await p.evaluate(k => SCN_KNOWS[k].add("DEFAULT"), k);
      await tap("DEFAULT"); await sleep(400); const known = await shown();
      ok(onDefault && again, `picking a new choice no story draws did not say "Preview unsupported yet": ${onDefault} ${again}`);
      ok(!known, `Auto captions visibility's Default is drawn, yet says "Preview unsupported yet"`);
      ok(!afterOther && !afterThird, `the "Preview unsupported yet" toast stayed over the preview after picking a choice that has a picture: ${afterOther} ${afterThird}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "number-wheels-follow-the-value-while-they-turn",
    report: "Dec 2 (Max, round 10): \"Tap and hold playback speed\" I tested and it does not update live on value change, user must accept first. not intended. this applies to any such global instances, perform a pass",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const out = {};
      for (const k of ["morphe_speed_tap_and_hold", "morphe_quick_actions_top_margin"]) {
        out[k] = await p.evaluate(async k => {
          closeDialog(); ensureMod(); setPicker(false); quickSection(sectionOf(k)); await new Promise(r => setTimeout(r, 1200));
          const el = document.querySelector(`#list .wheel[data-wheel="${k}"]`); if (!el) return { missing: true };
          el.scrollIntoView({ block: "center" }); select(k, "list"); await new Promise(r => setTimeout(r, 1500));
          const src = el.parentElement.querySelector(".wsrc"), r = { type: src.type, start: scPlaying };
          // a finger turning it: the hidden input takes each value (input), and rests later (change)
          el._turning = true; const p0 = Math.round(Number(el.dataset.pos)); for (let i = 1; i <= 20; i++) wheelSet(el, p0 + i, false);
          await new Promise(r => setTimeout(r, 400)); r.value = state[k]; r.turning = scPlaying;
          el._turning = false; wheelSet(el, p0 + 20, true); return r;
        }, k);
      }
      const t = out.morphe_speed_tap_and_hold;
      ok(t && t.type === "number", `setup: Tap and hold playback speed's wheel is not open-ended: ${JSON.stringify(t)}`);
      for (const [k, r] of Object.entries(out)) {
        if (r.missing) continue;
        ok(String(r.turning).includes(JSON.stringify(r.value)), `${k} (${r.type} wheel): the comparison did not follow the wheel while it turned: value ${r.value}, comparison ${r.turning}`);
      }
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
];
