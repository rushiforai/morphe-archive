"use strict";
const { open, ok } = require("../harness.js");

module.exports = [{
  name: "dec23-a-title-keeps-its-lines-whichever-way-its-switch-is",
  report: "Dec 23 (Max): \"the 'new' tag shifts to second line of the title from toggling. This specific issue has been constantly happening with other elements. Fix this once and for all.\"",
  async run() {
    // the cards that did it, in the two designs of a card (of all cards tapped on every screen, 1,035 taps each)
    const CARDS = { dearrow: ["dearrow_anonymize"], shorts: ["shorts_copy_link_flyout_button"], feed: ["feed_watch_later_button", "native_queue_thumbnail_button", "aislist_submit_flyout_menu", "mark_as_watched_flyout_button", "feed_thumbnail_scrub"],
      look: ["native_snackbar", "fix_status_bar_layout", "save_to_playlist_search", "override_youtube_music_buttons"], misc: ["bypass_image_region_restrictions"], miniplayer: ["miniplayer_restore_session", "notification_media_prev_next"], behaviour: ["disable_tv_autoconnect"], captions: ["transcript_search"] };
    const seen = [], moved = [];
    for (const [theme, design, width] of [["glass", "clean", 395], ["original", "toggles", 360]]) {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width, height: 860 }, touch: true, light: true });
      try {
        await p.evaluate(([theme, design]) => { setTheme(theme); setGlassForce(2); setDesign(design); applyTheme(); renderAll(); setPicker(false); }, [theme, design]);
        for (const [sec, keys] of Object.entries(CARDS)) {
          await p.evaluate(s => quickSection(s), sec); await p.waitForTimeout(700);
          for (const k of keys) {
            const sel = `#list .row[data-row="morphe_${k}"]:not(.dis):has(> .side > :is(.lt7, .sw))`; // (a row that became a list has no switch)
            const at = () => p.evaluate(s => { const r = document.querySelector(s); if (!r || !r.offsetHeight) return null; const t = r.querySelector(":scope > .txt > .ttl"); return `${Math.round(t.offsetHeight / parseFloat(getComputedStyle(t).lineHeight))} lines${t.classList.contains("tsplit") ? ", pieces under them" : ""}`; }, sel);
            const was = await at(); if (!was) continue; // (not in this YouTube version, or locked)
            seen.push(k);
            for (let i = 0; i < 2; i++) {
              // (scrolled before the first tap only: while a tapped card opens, the list holds it where it was)
              const xy = await p.evaluate(([s, i]) => { const r = document.querySelector(s), q = r.getBoundingClientRect(), under = $("tabs").getBoundingClientRect().bottom + 8; if (!i && (q.top < under || q.bottom > 700)) $("scroller").scrollTop += q.top - under; const b = r.querySelector(":scope > .side > :is(.lt7, .sw)").getBoundingClientRect(); return [b.left + b.width / 2, b.top + b.height / 2]; }, [sel, i]);
              await p.touchscreen.tap(...xy); await p.waitForTimeout(380);
              const now = await at(); if (now !== was) moved.push(`${design} ${k}, tap ${i + 1}: ${was} -> ${now}`);
            }
          }
        }
        ok(!errors.length, errors.join("; "));
      } finally { await ctx.close(); }
    }
    ok(seen.length >= 20, "too few of the cards are on their screens: " + seen.length);
    ok(!moved.length, "titles moved: " + moved.join(" | "));
  },
}, {
  name: "dec23-a-rising-keyboard-is-told-to-the-page-before-it-takes-its-room",
  report: "Dec 23 (Max): \"when search is triggered, the background area where the keyboard will cover as it spawns briefly shows a white block of nothing\" (the app ended the page at the keyboard's edge before the keyboard was there; it now waits, and tells the page, WebEditorDialog.java: the wait itself is Android's and not seen here)",
  async run() {
    const KB = 330, H = 915, { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: H }, touch: true });
    try {
      const tapSel = async s => { const xy = await p.evaluate(s => { const r = document.querySelector(s).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, s); await p.touchscreen.tap(...xy); };
      const low = s => p.evaluate(s => { const e = document.querySelector(s), c = s === "#cpHex" ? $("dlgBox") : e.closest(".group > *") || e.closest(".row"); return { bottom: Math.round(c.getBoundingClientRect().bottom), focus: document.activeElement === e }; }, s);
      const rides = async (s, what) => {
        await tapSel(s); await p.waitForTimeout(150);
        await p.evaluate(px => morpheKeyboard(px), KB); await p.waitForTimeout(700);
        const up = await low(s); ok(up.focus && up.bottom <= H - KB, `${what}: not above the rising keyboard: ` + JSON.stringify(up));
        await p.setViewportSize({ width: 412, height: H - KB }); await p.waitForTimeout(400);
        const stands = await low(s); ok(stands.focus && Math.abs(stands.bottom - up.bottom) <= 2, `${what}: moved again when the keyboard stood: ` + JSON.stringify([up, stands]));
        await p.setViewportSize({ width: 412, height: H }); await p.waitForTimeout(700);
        ok(!(await low(s)).focus, `${what}: still typing after the keyboard went`);
        // a keyboard that turns back before it stands
        await tapSel(s); await p.waitForTimeout(150);
        await p.evaluate(px => morpheKeyboard(px), KB); await p.waitForTimeout(150); await p.evaluate(() => morpheKeyboard(0)); await p.waitForTimeout(500);
        ok(!(await low(s)).focus, `${what}: still typing after the keyboard turned back`);
      };
      const list = "[data-lin=morphe_custom_filter_strings]";
      await p.evaluate(() => { setPref("morphe_custom_filter", true); renderAll(); setPicker(false); goToSetting("morphe_custom_filter_strings"); }); await p.waitForTimeout(1500);
      await p.evaluate(s => { document.querySelector(s).scrollIntoView({ block: "end" }); $("scroller").scrollTop += 120; }, list); await p.waitForTimeout(500);
      await rides(list, "list box");
      await p.evaluate(async () => { ensureMod(); setPref("morphe_seekbar_custom_color", true); commit(); select("morphe_seekbar_custom_color_accent", "list"); colorPop("morphe_seekbar_custom_color_accent"); await new Promise(r => setTimeout(r, 800)); });
      await rides("#cpHex", "colour picker");
      ok(!errors.length, errors.join("; "));
    } finally { await ctx.close(); }
  },
},
  {
    name: "dec23-a-fold-only-moves-the-cards-below-it",
    report: "Dec 23 (Max): \"Controls ... when I press on the drop down button for 'Bottom area', at the end of the animation there's a fast flash of the settings list\": every frame of the fold drew the whole list again, the arrow's turn put all that follows it on a layer that went with it, and its end fitted every card again.",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 411, height: 860 }, touch: true, dpr: 2 });
      try {
        await p.evaluate(() => { setTheme("glass"); setGlassForce(2); setDesign("clean"); applyTheme(); renderAll(); setPicker(false); quickSection("player"); });
        await p.waitForTimeout(1200);
        const cdp = await ctx.newCDPSession(p); await cdp.send("LayerTree.enable");
        const seen = []; cdp.on("LayerTree.layerTreeDidChange", e => { if (e.layers) seen.push(new Map(e.layers.filter(l => l.drawsContent && l.width > 200).map(l => [l.layerId, `${Math.round(l.width)}x${Math.round(l.height)}`]))); });
        const bad = [];
        // (pressed from the script: a finger's glass lens over the pill is a layer of its own)
        const arrows = { "Bottom area": () => [...document.querySelectorAll("#list .band")].find(x => x.textContent.trim() === "Bottom area").querySelector(".bandbtn"),
          "Top area": () => [...document.querySelectorAll("#list .band")].find(x => x.textContent.trim() === "Top area").querySelector(".bandbtn"),
          "sub-settings": () => [...document.querySelectorAll("#list .unit .kidbtn")].find(x => x.offsetHeight && !x.closest(".band")) };
        for (const [name, find] of Object.entries(arrows)) {
          await p.evaluate(f => { window.__arrow = eval(f); $("scroller").scrollTop += __arrow().getBoundingClientRect().top - 330; }, `(${find})`); await p.waitForTimeout(500);
          for (const way of ["first", "second"]) {
            seen.length = 0; await p.evaluate(() => {
              window.__fit = 0; const own = __arrow().closest(".shared, .unit"), rows = [...document.querySelectorAll("#list .row, #list .kin")].filter(e => !own.contains(e));
              window.__watch?.disconnect(); window.__watch = new MutationObserver(l => { __fit += l.filter(m => rows.includes(m.target)).length; });
              __watch.observe($("list"), { subtree: true, attributes: true, attributeFilter: ["style", "class"] }); __arrow().click(); });
            await p.waitForTimeout(650);
            // the cards from the arrow down only move: each is drawn once, on a layer of its own (all of them were drawn again in every frame)
            const flat = await p.evaluate(() => { const a = __arrow(); return [...document.querySelectorAll("#list > :not(.group), #list > .group > *")].filter(e => e.offsetHeight && (e.contains(a) || a.compareDocumentPosition(e) & 4) && e.getBoundingClientRect().top < innerHeight && getComputedStyle(e).willChange !== "transform").length; });
            if (flat) bad.push(`${name}, ${way} tap: ${flat} cards below share the list's layer`);
            if (name !== "sub-settings") { const n = await p.evaluate(() => __fit); if (n) bad.push(`${name}, ${way} tap: ${n} other cards were fitted again`); }
            ok(seen.length > 5, `${name}, ${way} tap: nothing moved (${seen.length} frames)`);
            seen.slice(1).forEach((now, i) => { for (const [id, size] of seen[i]) if (!now.has(id)) bad.push(`${name}, ${way} tap: a layer of ${size} px went`); });
          }
        }
        ok(!bad.length, bad.join("; ")); ok(!errors.length, errors.join("; "));
      } finally { await ctx.close(); }
    },
  },
  {
    name: "dec23-a-finger-on-a-long-list-just-opened-does-not-wait-for-all-of-it",
    report: "Dec 23 (Max): \"opening feed with the home tab as default seems to be the slowest ... not as smooth\": a finger on Feed right after it opened drew its 97 waiting cards in one frame.",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 395, height: 860 }, touch: true });
      try {
        await p.evaluate(() => { setTheme("glass"); setGlassForce(2); setDesign("clean"); applyTheme(); renderAll(); setPicker(true, null); });
        await p.waitForFunction(() => nav.is("menu"));
        await p.evaluate(() => {
          const left = () => document.querySelectorAll("#list .growwait").length, step = () => {
            if (!nav.is("screen")) return requestAnimationFrame(step);
            const before = left(); $("scroller").dispatchEvent(new WheelEvent("wheel", { bubbles: true, deltaY: 1 })); const at = left(), per = []; let last = at, frames = 0;
            const count = () => { const n = left(); per.push(last - n); last = n; frames++; if (n && frames < 200) requestAnimationFrame(count); else window.__hurry = { before, at, most: Math.max(...per), left: n, frames }; };
            requestAnimationFrame(count);
          };
          requestAnimationFrame(step);
        });
        await p.locator("#pickGrid [data-group=g_feed]").tap();
        await p.waitForFunction(() => window.__hurry, null, { timeout: 8000 });
        const r = await p.evaluate(() => __hurry);
        ok(r.before > 60, `Feed had no waiting cards when it had opened: ${JSON.stringify(r)}`);
        ok(r.at === r.before && r.most <= 12, `the touch drew ${r.before - r.at} cards at once, a frame after it ${r.most}: ${JSON.stringify(r)}`);
        ok(!r.left, `cards were never drawn: ${JSON.stringify(r)}`);
        // near the end of what is drawn the rest comes at once: a fling never meets the end of a short list
        const jump = await p.evaluate(async () => {
          switchSection("feed"); quickSection("shorts"); await new Promise(r => setTimeout(r, 900)); $("tabs").querySelector("[data-tab=feed]").click();
          await new Promise(done => { const f = () => section === "feed" && $("list").querySelector(".growwait") ? done() : requestAnimationFrame(f); f(); });
          const sc = $("scroller"), had = $("list").querySelectorAll(".growwait").length; sc.scrollTop = sc.scrollHeight; sc.dispatchEvent(new WheelEvent("wheel", { bubbles: true, deltaY: 1 }));
          return { had, left: $("list").querySelectorAll(".growwait").length };
        });
        ok(jump.had > 0 && !jump.left, `at the end of the drawn part the rest was not drawn: ${JSON.stringify(jump)}`);
        ok(!errors.length, errors.join("; "));
      } finally { await ctx.close(); }
    },
  },
];
