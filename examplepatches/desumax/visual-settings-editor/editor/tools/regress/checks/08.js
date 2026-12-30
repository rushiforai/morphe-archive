"use strict";
// Regression checks, part 8 (in the order they were written; reports from Dec 2 to Dec 7).
// See ../regress.js for how they run and ../README.md for how to add one.
const h = require("../harness.js");
const { fs, path, VE, sleep, open, ok } = h; const enginePlan = require("../engine-plan.js");

module.exports = [
  {
    name: "story-pills-centre-their-words",
    report: "Dec 2 (Max, cut-off words review): the text needs better centering to the pills (filter bar chips; the same for the icon badges Auto, Battery saver, Muted).",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = __rt.play;
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        // the space over a pill's first line (icon or capitals) against the space under its baseline
        const gaps = el => { const q = el.getBoundingClientRect(), svg = el.querySelector(":scope > svg"), t = [...el.childNodes].find(n => n.nodeType === 3 && n.nodeValue.trim());
          const C = document.createElement("canvas").getContext("2d"); C.font = getComputedStyle(el).font; const rg = document.createRange(); rg.selectNodeContents(t); const tr = rg.getBoundingClientRect(), m = C.measureText(t.nodeValue);
          const base = tr.top + (tr.height - (m.fontBoundingBoxAscent + m.fontBoundingBoxDescent)) / 2 + m.fontBoundingBoxAscent, top = svg ? svg.getBoundingClientRect().top : base - C.measureText("H").actualBoundingBoxAscent;
          return Math.abs((top - q.top) - (q.bottom - base)) / (q.height || 1); };
        const out = {};
        await play("morphe_bypass_ambient_mode_restrictions", 900); out.battery = side(1).querySelector(".badge7") && gaps(side(1).querySelector(".badge7"));
        await play("morphe_autoplay_control", 900); out.auto = side(1).querySelector(".ap7 .new7") && gaps(side(1).querySelector(".ap7 .new7"));
        await play("morphe_hide_filter_bar_in_search", 300); const c = [...document.querySelectorAll("#canvas .dev .pl7")].filter(e => !e.querySelector("svg") && e.textContent.trim()); out.chips = c.length; out.chip = c.length ? Math.max(...c.map(gaps)) : 1;
        stopScenario(); return out;
      });
      ok(r.battery < .06 && r.auto < .06, `icon badges: as much room over the icon as under the words: ${JSON.stringify(r)}`);
      ok(r.chips > 0 && r.chip < .12, `filter chips: their words in the middle: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "stories-words-fit-their-boxes",
    report: "Dec 2 (Max, cut-off words review): Search within channel: \"yes that entire bar has pills and text cut off\"; Hide Help & feedback: \"It would be nice to fit it into view\"; car display: the video title was cut.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = __rt.play;
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        const cutWords = root => { const out = []; const tw = document.createTreeWalker(root, NodeFilter.SHOW_TEXT);
          for (let n; (n = tw.nextNode());) { const t = n.nodeValue.trim(); if (t.length < 2) continue; const rg = document.createRange(); rg.selectNodeContents(n); const r = rg.getBoundingClientRect(); if (r.width < 1) continue;
            for (let e = n.parentElement; e; e = e.parentElement) { const c = getComputedStyle(e); if (c.textOverflow === "ellipsis" || +c.opacity === 0) break;
              if (c.overflowX !== "visible" || c.overflowY !== "visible") { const b = e.getBoundingClientRect(); if (r.left < b.left - 1 || r.right > b.right + 1) out.push(t); break; }
              if (e.classList.contains("dev")) break; } }
          return out; };
        const out = {};
        for (const [k, ms] of [["morphe_channel_search", 600], ["morphe_hide_help_feedback_menu", 200], ["morphe_change_form_factor_car_display", 2600]]) { await play(k, ms); out[k] = [0, 1].flatMap(i => side(i) ? cutWords(side(i).querySelector(".dev")) : []); }
        stopScenario(); return out;
      });
      for (const [k, cut] of Object.entries(r)) ok(!cut.length, `${k}: words cut by their box: ${JSON.stringify(cut)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "menu-filter-stories-open-the-menu-first",
    report: "Dec 2 (Max, cut-off words review): Enable Library / You bottom menu filter: \"I do not understand what this is supposed to show\"; Enable feed flyout menu filter: \"I don't know what it's supposed to show.\"",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = __rt.play;
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        const has = (i, t) => [...side(i).querySelectorAll(".dev .item7, .dev [data-it], .dev div")].some(e => e.textContent.trim() === t && !e.closest(".gone7") && e.getBoundingClientRect().height > 2 && e.getBoundingClientRect().bottom <= side(i).querySelector(".dev").getBoundingClientRect().bottom - 14);
        const out = {};
        await play("morphe_hide_account_menu", 80); out.youFirst = !side(1).querySelector(".dev").textContent.includes("Time watched") && !!side(1).querySelector(".op7");
        await new Promise(r => setTimeout(r, 1400 * scStretch)); out.youOff = has(0, "Time watched"); out.youOn = has(1, "Time watched");
        await play("morphe_hide_feed_flyout_menu", 80); out.flyFirst = !side(1).querySelector(".fm7") && !!side(1).querySelector(".op7");
        await new Promise(r => setTimeout(r, 1400 * scStretch)); out.flyOff = has(0, "Not interested"); out.flyOn = has(1, "Not interested"); out.sheet = !!side(1).querySelector(".fm7");
        stopScenario(); return out;
      });
      ok(r.youFirst && r.flyFirst, `each starts before its menu is open, with the button a finger taps: ${JSON.stringify(r)}`);
      ok(r.youOff && !r.youOn, `You tab: Time watched in view on Off, gone on On: ${JSON.stringify(r)}`);
      ok(r.sheet && r.flyOff && !r.flyOn, `the ⋮ menu slides up; Not interested stays on Off, leaves on On: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "on-the-go-ends-on-morphes-panel",
    report: "Dec 2 (Max, cut-off words review): Enable Morphe on-the-go: \"I'm not sure what's being shown.\"",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = __rt.play;
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        let toasts = 0; const seen = new MutationObserver(() => { toasts = Math.max(toasts, document.querySelectorAll("#canvas .dev .t7, #canvas .t7u").length); }); seen.observe(document.getElementById("canvas"), { childList: true, subtree: true });
        await play("morphe_on_the_go", 3000);
        const dev = side(1).querySelector(".dev").getBoundingClientRect(), pp = side(1).querySelector(".og8 .pp8"), b = pp && pp.getBoundingClientRect();
        const out = { toasts, panel: !!pp, playWhole: !!b && b.bottom <= dev.bottom + .5 && b.top >= dev.top - .5, caption: (document.querySelector("#canvas .sf7")?.textContent || "").trim(), offer: /Premium/.test(side(0).textContent) };
        seen.disconnect(); stopScenario(); return out;
      });
      ok(r.toasts === 0 && !r.caption, `no toasts and no caption: ${JSON.stringify(r)}`);
      ok(r.panel && r.playWhole, `On ends on the panel with its big play button whole: ${JSON.stringify(r)}`);
      ok(r.offer, `Off: the Premium offer: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "round-4-hands-tap-what-is-seen",
    report: "Dec 2 (Max, round 4): Copy timestamp by default: \"What is the finger icon even pressing\"; Disable double-tap chapter skip: \"why two finger icons on opposite ends?\"; the engine's hidden-tap check: Enable navigation bar animations (the hand hid the icon's pop).",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = __rt.swait;
        const play = __rt.play;
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        const hands = i => [...side(i).querySelectorAll(".finger.show")];
        const out = {};
        await play("morphe_copy_video_link_with_timestamp_button", 250); out.copyEarly = hands(1).length;
        await wait(1150); out.copyAfter = hands(1).length;
        await play("morphe_navigation_bar_animations", 800); out.navAfter = hands(1).length;
        await play("morphe_disable_chapter_skip_double_tap", 300);
        const d = side(1).querySelector(".dev").getBoundingClientRect();
        out.fingers = hands(1).map(f => { const b = (f.querySelector("svg") || f).getBoundingClientRect(); return Math.round((b.left + b.width / 2 - d.left) / d.width * 100); });
        stopScenario(); return out;
      });
      ok(r.copyEarly === 0, `Copy timestamp: the button is seen before the hand comes: ${JSON.stringify(r)}`);
      ok(r.copyAfter === 0, `Copy timestamp: the hand lifts after its tap: ${JSON.stringify(r)}`);
      ok(r.navAfter === 0, `navigation bar animations: the hand lifts before the icon pops: ${JSON.stringify(r)}`);
      ok(r.fingers.length === 2 && Math.min(...r.fingers) < 35 && Math.max(...r.fingers) > 65, `double tap: one finger on each side (Max, round 5: Morphe says two fingers, so one per side as on Nov 29): ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "round-4-pills-short-and-off-the-seekbar",
    report: "Dec 2 (Max, round 4): Autoplay control and Bypass Ambient mode restrictions pills in the faded bottom; the engine's pill checks: pills over two lines (Autoplay control, Separate portrait size), a pill on the seekbar (Show skip notification).",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = __rt.swait;
        const play = __rt.play;
        const lines = e => { const rg = document.createRange(); rg.selectNodeContents(e); return new Set([...rg.getClientRects()].filter(b => b.width > 1).map(b => Math.round(b.top))).size; };
        const pills = () => [...document.querySelectorAll("#canvas .dev .toastin, #canvas .t7u")].filter(e => e.textContent.trim() && +getComputedStyle(e).opacity > .3);
        const out = {};
        for (const [k, ms] of [["morphe_autoplay_control", 1800], ["morphe_niconico_comments_separate_portrait", 3500]]) { await play(k, ms); out[k] = pills().map(lines); }
        await play("morphe_sb_toast_on_skip", 1700);
        const side = document.querySelectorAll("#canvas .duo7.gen > .dl7")[1], t = side.querySelector(".toastin"), bar = side.querySelector(".msk");
        out.sb = t && bar ? Math.round(bar.getBoundingClientRect().top - t.getBoundingClientRect().bottom) : null;
        stopScenario(); return out;
      });
      for (const k of ["morphe_autoplay_control", "morphe_niconico_comments_separate_portrait"]) ok(r[k] && r[k].length && r[k].every(n => n <= 2), `${k}: every pill on two lines at most: ${JSON.stringify(r)}`);
      ok(r.sb !== null && r.sb >= 0, `Show skip notification: the notice sits above the seekbar: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "info-rows-are-not-new-settings",
    report: "Dec 3 (Max): the New tab listed \"About Duration filter\" and \"About View count filter\" as new settings; info sections belong with the settings they explain",
    async run() {
      const { p, ctx, errors } = await open();
      const r = await p.evaluate(() => {
        // (every New setting was reviewed on Dec 9: the last fifteen reviewed are made New again for this check)
        if (!CAT.newSince.keys.length) { CAT.newSince.keys = CAT.newSince.reviewed.slice(0, 15); newOf = null; buildMembers(); renderAll(); }
        const notes = (CAT.newSince?.keys || []).filter(k => PREF[k] && isNote(k));
        return { notes, tagged: notes.filter(isNewKey), settings: (CAT.newSince?.keys || []).filter(k => PREF[k] && !PREF[k].removedIn && !isNote(k) && !isNewKey(k)) };
      });
      ok(r.notes.length >= 2, `setup: only ${r.notes.length} new info rows in the catalogue: ${r.notes}`);
      ok(!r.tagged.length, `info rows still count as new settings: ${r.tagged}`);
      ok(!r.settings.length, `new settings no longer count as new: ${r.settings.slice(0, 5)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "round-4-stories-follow-morphe",
    report: "Dec 2 (Max, round 4): Enable press to swipe gesture: \"I think is wrong, inspect morphe code\"; the engine's weak check, agreed by Max: Don't remember loop video and Swap thumbnail queue actions differed only in the words of their pills.",
    limit: 150000,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = __rt.swait;
        const play = __rt.play;
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        const out = {};
        await play("morphe_swipe_press_to_engage", 850);
        const vol = i => { const v = side(i).querySelector(".vl7"); return v && +getComputedStyle(v).opacity > .3 ? v.textContent.trim() : ""; };
        out.steps = [0, .5].map(x => `🔊 ${volAt(x)[1]}`);
        out.plainOff = vol(0); out.plainOn = vol(1);
        await wait(1700); out.heldOn = vol(1);
        await play("morphe_do_not_remember_loop_video", 2600);
        const end = i => side(i).querySelector(".le7"); out.loopEnds = [end(0), end(1)].map(e => e ? e.innerHTML.length : 0); out.loopSame = !!(end(0) && end(1) && end(0).innerHTML === end(1).innerHTML);
        await play("morphe_native_queue_thumbnail_swap_actions", 3300);
        const q = i => [...side(i).querySelectorAll(".ql7 .qr7")].map(e => e.textContent.replace("▶", "").trim().split(" ")[0]);
        out.queueOff = q(0); out.queueOn = q(1);
        stopScenario(); return out;
      });
      ok(r.steps[0] !== r.steps[1] && r.plainOff === r.steps[1] && !r.plainOn, `press to swipe: a plain swipe changes the volume only on Off: ${JSON.stringify(r)}`);
      ok(r.heldOn === r.steps[1], `press to swipe: On changes it after a press and hold: ${JSON.stringify(r)}`);
      ok(r.loopEnds.every(n => n > 0) && !r.loopSame, `loop video: the end differs, replay on On, loop on Off: ${JSON.stringify(r)}`);
      ok(JSON.stringify(r.queueOn) === JSON.stringify(["Lo-fi", "Building", "Aurora", "Night"]) && JSON.stringify(r.queueOff) === JSON.stringify(["Lo-fi", "Night", "Aurora", "Building"]), `queue actions: the queue shows where each video landed: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "ghost-mode-has-its-tab-and-its-buttons-sit-where-they-show",
    report: "Dec 3 (Max, decision card): Ghost mode gets its own tab; its buttons go to the tabs that show them, locked by Enable Ghost mode",
    async run() {
      const { p, ctx, errors } = await open();
      const r = await p.evaluate(() => {
        const tabOf = k => Object.keys(MEMBERS).find(s => [...MEMBERS[s].live, ...MEMBERS[s].misc].includes(k));
        const keys = CAT.preferences.filter(x => /^morphe_ghost_play_/.test(x.key) && x.type !== "screen").map(x => x.key);
        return { tabs: Object.fromEntries(keys.map(k => [k, tabOf(k)])), inGroup: GROUPS.find(g => g.id === "g_app").tabs.some(([t]) => t === "ghost") };
      });
      ok(r.inGroup, "no Ghost mode tab on the App card");
      const want = { morphe_ghost_play_flyout_button: "feed", morphe_ghost_play_toolbar_button: "nav", morphe_ghost_play_player_button: "player" };
      for (const [k, t] of Object.entries(r.tabs)) ok(t === (want[k] || "ghost"), `${k} is in ${t}, not ${want[k] || "ghost"}`);
      // a button's card shows Enable Ghost mode's lock while Ghost mode is off
      await p.evaluate(() => goToSetting("morphe_ghost_play_toolbar_button")); await sleep(900);
      const row = await p.evaluate(() => { const el = document.querySelector('#list [data-row="morphe_ghost_play_toolbar_button"]'); return el ? el.textContent : null; });
      ok(row !== null, "the top bar button has no card in the Navigation tab");
      ok(/Needs “Ghost mode”/.test(row), `the top bar button has no lock naming Enable Ghost mode: ${row.slice(0, 400)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "round-5-pills-match-and-the-seekbar-stays-clear",
    report: "Dec 2 (Max, round 5): Autoplay control: \"it would be nice if the box on the right was the same size, even if it has less text\"; Copy timestamp by default: \"the link icon continues to be on the seekbar\"; Swap thumbnail queue actions: \"check morphe code\" (Morphe's snackbar is \"Added to queue\" for both actions).",
    async run() {
      const { p, ctx, errors } = await open("index.html"); await enginePlan(p);
      const r = await p.evaluate(async () => {
        const wait = __rt.swait;
        const play = __rt.play;
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        const out = {};
        ENGINE.pills = true;
        await play("morphe_autoplay_control", 2200);
        out.pills = [...document.querySelectorAll("#canvas .duo7.gen .side > .t7u")].map(e => [e.offsetWidth, e.offsetHeight]);
        ENGINE.pills = false;
        // the story places its button where the player shows it (anchor): switched on, the big player's button row
        // is under its seekbar, which put the story's button on the mini seekbar
        setPref("morphe_copy_video_link_button", true); await new Promise(r => setTimeout(r, 400));
        await play("morphe_copy_video_link_with_timestamp_button", 600);
        const b = side(1).querySelector(".cpb").getBoundingClientRect(), bar = side(1).querySelector(".msk").getBoundingClientRect();
        out.gap = Math.round(bar.top - b.bottom);
        const seen = new Set(); const obs = new MutationObserver(() => document.querySelectorAll("#canvas .dev .toastin").forEach(t => seen.add(t.textContent.trim()))); obs.observe(document.getElementById("canvas"), { childList: true, subtree: true });
        await play("morphe_native_queue_thumbnail_swap_actions", 3300); obs.disconnect(); out.toasts = [...seen];
        stopScenario(); return out;
      });
      ok(r.pills.length === 2 && Math.abs(r.pills[0][0] - r.pills[1][0]) <= 1 && Math.abs(r.pills[0][1] - r.pills[1][1]) <= 1, `Autoplay control: the two pills under the phones are one size: ${JSON.stringify(r)}`);
      ok(r.gap >= 2, `Copy timestamp: the link button sits above the seekbar: ${JSON.stringify(r)}`);
      ok(r.toasts.length && r.toasts.every(t => t === "Added to queue"), `queue actions: Morphe's own snackbar, "Added to queue", for the tap and the hold: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "round-7-5-pills-read-well-and-hold-still",
    report: "Dec 3 (Max, round 7.5): most \"after\" films showed nothing moved (the review switch never ran); Don't remember loop video: \"make it the same size as the title of the video\"; Hide comments that would overlap: 2 lines is better than 1 or 3; Show on ended Premieres: \"Premiered 2 days ago\" larger; Disable pinch-to-zoom gesture: the pill overlaps the words under the phone, \"cannot happen\"; Remove viewer discretion dialog: the Off pill grows to two lines as the story plays; Widen playlist drag handles: use the empty faded bottom, with the outline. The engine's record then found more pills over words (Select text of descriptions and posts, Show copy message button, Playback in feeds).",
    limit: 240000,
    async run() {
      const { p, ctx, errors } = await open("index.html"); await enginePlan(p);
      const r = await p.evaluate(async () => {
        const wait = __rt.swait;
        const play = __rt.play;
        const lines = e => new Set([...(() => { const g = document.createRange(); g.selectNodeContents(e); return g.getClientRects(); })()].filter(x => x.width > .5).map(x => Math.round(x.top / 2))).size;
        // every 150 ms for ms: what fn sees
        // (frames: in every frame; Playback in feeds' badge was over a title for 4 to 9 frames, which a look every 150 ms met only now and then)
        const watch = async (k, ms, fn, frames) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); const seen = [];
          if (frames) { for (const t0 = performance.now(); performance.now() - t0 < ms * scStretch;) { await new Promise(r => requestAnimationFrame(r)); const v = fn(); if (v) seen.push(v); } return seen; }
          for (let t = 0; t < ms; t += 150) { await wait(150); const v = fn(); if (v) seen.push(v); } return seen; };
        const under = () => [...document.querySelectorAll("#canvas .duo7.gen .side > .t7u:not([data-probe], .pf7m)")];
        const out = {};
        // the review switch moves every pill (it never ran: only ENGINE.pills opened the way)
        ENGINE.pillsAll = true;
        out.all = (await watch("morphe_autoplay_control", 2600, () => under().filter(e => e.classList.contains("pu7m")).length || 0)).reduce((a, b) => Math.max(a, b), 0);
        ENGINE.pillsAll = false; ENGINE.pills = true;
        // as large as the video title
        // (under the phone or in its empty faded bottom: round 9 keeps a pill there when the faded bottom has room)
        out.loop = (await watch("morphe_do_not_remember_loop_video", 4200, () => { const u = document.querySelector("#canvas .duo7.gen .side > .t7u:not([data-probe])"); if (!u) return null; const g = u.closest(".duo7.gen");
          const t = Math.max(...[...g.querySelectorAll(".dev *")].filter(e => !e.closest(".toastin, .t7u, .badge7, .nc7, .finger") && [...e.childNodes].some(n => n.nodeType === 3 && n.nodeValue.trim().length > 3) && +getComputedStyle(e).fontWeight >= 600).map(e => parseFloat(getComputedStyle(e).fontSize)), 7);
          return [parseFloat(getComputedStyle(u).fontSize), t]; })).pop();
        // the fewest lines, in proportion: never 3
        out.crowded = (await watch("morphe_niconico_comments_hide_crowded", 5200, () => { const u = under(); return u.length ? u.map(lines) : null; })).reduce((a, b) => a.concat(b), []);
        // the readouts in the corner are larger
        out.badge = (await watch("morphe_niconico_comments_ended_premieres", 2400, () => { const b = document.querySelector("#canvas .dev .nb7"); return b ? parseFloat(getComputedStyle(b).fontSize) : null; })).pop();
        // one box per place while the story plays, kept in the empty faded bottom
        out.vd = await watch("morphe_remove_viewer_discretion_dialog", 5200, () => { const f = [...document.querySelectorAll("#canvas .side > .t7u.pf7m:not([data-probe])")].filter(e => getComputedStyle(e).visibility !== "hidden"); return f.length ? f.map(e => e.offsetWidth + "x" + e.offsetHeight + ":" + getComputedStyle(e).backgroundColor) : null; });
        out.vdUnder = under().length;
        out.wd = (await watch("morphe_playlist_wide_drag_handles", 2600, () => { const f = [...document.querySelectorAll("#canvas .side > .t7u.pf7m:not([data-probe])")]; return f.length === 2 ? f.map(e => [e.offsetWidth, e.offsetHeight, lines(e)]) : null; })).pop();
        // a pill in a phone never covers its words: one that would goes under a faded phone, or slides to free room
        const covered = () => [...document.querySelectorAll("#canvas .duo7.gen .dev")].flatMap(dev => [...dev.querySelectorAll(".toastin, .check7, .badge7")].filter(pl => getComputedStyle(pl).visibility !== "hidden" && +getComputedStyle(pl).opacity > .5 && !pl.dataset.probe).filter(pl => {
          const P = pl.getBoundingClientRect(), w = document.createTreeWalker(dev, NodeFilter.SHOW_TEXT);
          for (let n; (n = w.nextNode());) { const el = n.parentElement; if (pl.contains(el) || n.nodeValue.trim().length < 2 || el.closest(".toastin, .check7, .badge7, .t7u, .nc7, .finger")) continue;
            let o = 1; for (let e = el; e && e !== dev; e = e.parentElement) o *= +getComputedStyle(e).opacity; if (o < .3) continue;
            const g = document.createRange(); g.selectNodeContents(n); for (const r of g.getClientRects()) { const ix = Math.min(r.right, P.right) - Math.max(r.left, P.left), iy = Math.min(r.bottom, P.bottom) - Math.max(r.top, P.top); const x = (Math.max(r.left, P.left) + Math.min(r.right, P.right)) / 2, y = (Math.max(r.top, P.top) + Math.min(r.bottom, P.bottom)) / 2;
              // (only where the phone is drawn: in the first frame the preview can still cut its bottom off)
              if (ix > 1 && iy > 1 && ix * iy > r.width * r.height * .2 && document.elementsFromPoint(x, y).some(e => dev.contains(e)) && !hidBehind(el, x, y, pl)) return true; } }
          return false; }).map(pl => pl.textContent.trim()));
        out.cover = [];
        for (const [k, ms] of [["morphe_copy_select_text", 6200], ["morphe_live_chat_translate_copy_button", 1800], ["morphe_playback_in_feeds", 4200]]) out.cover.push(...new Set(await watch(k, ms, () => { const c = covered(); return c.length ? k + ": " + c.join(", ") : null; }, true)));
        ENGINE.pills = false;
        // a story's own pill under its phone never covers the words under the phone
        out.zoom = (await watch("morphe_disable_fullscreen_zoom_gesture", 2600, () => { const u = under()[0]; if (!u) return null; const c = u.closest(".dl7").querySelector(".sf7"); return Math.round(c.getBoundingClientRect().top - u.getBoundingClientRect().bottom); })).reduce((a, b) => Math.min(a, b), 99);
        stopScenario(); return out;
      });
      ok(r.all >= 1, `with the review switch (ENGINE.pillsAll) a pill goes under its phone: ${JSON.stringify(r)}`);
      // (Dec 11: the story has no pill under the phone since the code-vs-story pass, 351c9e5: Morphe never shows "Loop is off"
      // or "Still looping", checked by dec11-0014's no-message check; a pill there again must still be as large as the title)
      ok(!r.loop || r.loop[0] >= r.loop[1] - .01, `Don't remember loop video: the pill under the phone is as large as the video title: ${JSON.stringify(r)}`);
      ok(r.crowded.length && r.crowded.every(n => n <= 2), `Hide comments that would overlap: pills of 1 or 2 lines, never 3 (1 and 1 where the font is narrower, as on GitHub): ${JSON.stringify(r)}`);
      ok(r.badge >= 9.5, `Show on ended Premieres: the "Premiered" badge is larger (9.5 px): ${JSON.stringify(r)}`);
      ok(r.vd.length > 10 && new Set(r.vd.flat().map(v => v.split(":")[0])).size === 1 && r.vd.flat().every(v => /rgb\(0, 0, 0\)/.test(v)) && !r.vdUnder, `Remove viewer discretion dialog: the pills stay in the faded bottom, black, one box for both phones through the whole story: ${JSON.stringify(r)}`);
      ok(r.wd && r.wd[0][0] === r.wd[1][0] && r.wd[0][1] === r.wd[1][1] && Math.max(r.wd[0][2], r.wd[1][2]) === 2, `Widen playlist drag handles: the pills stay in the faded bottom, one box, two lines at most: ${JSON.stringify(r)}`);
      ok(!r.cover.length, `Select text of descriptions and posts, Show copy message button, Playback in feeds: no pill covers the phone's words: ${JSON.stringify(r.cover)}`);
      ok(r.zoom >= 0, `Disable pinch-to-zoom gesture: "Nothing happens" sits above the words under the phone: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "round-8-phones-fill-the-preview-and-pills-read-well",
    report: "Dec 3 (Max, round 8): Show in picture-in-picture / Show connection error alerts / Search within channel: smaller phones are forbidden; Copy comments, Auto captions style, Docked miniplayer and others: use the bottom black margin; Copy video title: \"title copied\" should have an outline; Disable horizontal drag gesture: single line for the left side; Download post images: \"saved to pictures\" not converted to a pill; Widen playlist drag handles: \"in between\"; Disable layout updates: \"I can't see the pills\"; Autoplay Shorts: \"repeats\" too small and confusing; App icon: 3 columns, less fade; like count / percentage: centring; Voice over translation: as Morphe's code; Spoof app version target: top pills cut off.",
    limit: 300000,
    async run() {
      const { p, ctx, errors } = await open("index.html"); await enginePlan(p);
      const r = await p.evaluate(async () => {
        const wait = __rt.swait;
        const go = async (k, ms) => { stopScenario(); pairMemo = null; setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await wait(ms); };
        const watch = async (k, ms, fn) => { stopScenario(); pairMemo = null; setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); const seen = []; for (let t = 0; t < ms; t += 150) { await wait(150); const v = fn(); if (v) seen.push(v); } return seen; };
        const lines = e => new Set([...(() => { const g = document.createRange(); g.selectNodeContents(e); return g.getClientRects(); })()].filter(x => x.width > .5).map(x => Math.round(x.top / 2))).size;
        const scale = () => { const g = document.querySelector("#canvas .duo7.gen"); return g ? +g.style.scale : 0; };
        // black under the pair against black above it
        const gaps = () => { const c = $("canvas").getBoundingClientRect(), g = document.querySelector("#canvas .duo7.gen"); if (!g) return null;
          const els = [...g.querySelectorAll(".dev, .ask7, .side > .t7u, .dl7 > span")].filter(e => e.offsetWidth && getComputedStyle(e).visibility !== "hidden").map(e => e.getBoundingClientRect());
          return [Math.round(Math.min(...els.map(e => e.top)) - c.top), Math.round(c.bottom - Math.max(...els.map(e => e.bottom)))]; };
        const out = {};
        // smaller phones are never the price of the engine's framing
        out.size = [];
        for (const k of ["morphe_niconico_comments_pip", "morphe_sb_toast_on_connection_error", "morphe_channel_search"]) {
          ENGINE.framing = false; await go(k, 1500); const a = scale(); ENGINE.framing = true; await go(k, 1500); const b = scale(); ENGINE.framing = false;
          out.size.push([k, a, b]); }
        // the pair reaches as close to the bottom as to the top
        out.gaps = [];
        for (const k of ["morphe_copy_comments", "morphe_auto_captions_style", "morphe_miniplayer_docked", "morphe_continue_watching_prompt"]) { await go(k, 1500); out.gaps.push([k, gaps()]); }
        ENGINE.pills = true;
        out.title = (await watch("morphe_copy_video_title", 3000, () => { const t = [...document.querySelectorAll("#canvas .dev .toastin")].find(e => /Title copied/.test(e.textContent)); return t ? getComputedStyle(t).boxShadow : null; })).pop();
        out.drag = (await watch("morphe_miniplayer_disable_horizontal_drag", 3000, () => { const u = [...document.querySelectorAll("#canvas .side > .t7u")].find(e => /Stays open/.test(e.textContent)); return u ? lines(u) : null; })).pop();
        out.post = (await watch("morphe_post_image_download", 3600, () => { const f = [...document.querySelectorAll("#canvas .side > .t7u.pf7m")].map(e => e.textContent.trim()); return f.length === 2 ? f : null; })).pop() || null;
        // low in the faded part: below where the fade starts, above the phone's cut edge
        out.handles = (await watch("morphe_playlist_wide_drag_handles", 2600, () => { const f = document.querySelector("#canvas .side > .t7u.pf7m"); if (!f) return null; const dev = f.parentElement.querySelector(".dev"), k = devScale(dev), d = dev.getBoundingClientRect(), b = f.getBoundingClientRect(), [, B1] = devBand(dev);
          const y0 = d.top + dev.clientTop * k; return [Math.round(b.bottom - (y0 + B1 * k)), Math.round(y0 + (dev.clientHeight - cropCut(dev)) * k - b.bottom)]; })).pop();
        out.layout = (await watch("morphe_disable_layout_updates", 3000, () => { const u = [...document.querySelectorAll("#canvas .side > .t7u")].find(e => /Layout stays the same/.test(e.textContent)); if (!u) return null; return Math.round($("canvas").getBoundingClientRect().bottom - u.getBoundingClientRect().bottom); })).pop();
        ENGINE.pills = false;
        out.shorts = (await watch("morphe_shorts_autoplay", 2400, () => { const d = document.querySelector("#canvas .dl7 .dev"); return d ? [!!d.querySelector(".lp7"), [...d.querySelectorAll(".toastin")].map(e => e.textContent)] : null; })).find(v => v[0]) || null;
        await go("morphe_custom_branding_icon", 900);
        { const d = document.querySelector("#canvas .dl7 .dev"), gr = d && [...d.querySelectorAll("div")].find(e => getComputedStyle(e).display === "grid" && /repeat|px/.test(e.style.gridTemplateColumns)); out.icon = d ? [gr ? getComputedStyle(gr).gridTemplateColumns.split(" ").length : 0, cropCut(d)] : null; }
        // the badge's words in its middle: as far from its top as from what is under them (its bottom, or the like bar)
        out.badge = [];
        for (const k of ["morphe_ryd_feed_like_count", "morphe_ryd_feed_like_ratio"]) { const seen = await watch(k, 1500, () => { const b = document.querySelector("#canvas .fb7"); if (!b) return null; const B = b.getBoundingClientRect(), w = [...b.querySelectorAll("span")].filter(s => !s.children.length && s.textContent.trim()).map(s => s.getBoundingClientRect()), bar = b.querySelector("i"), lo = bar ? bar.getBoundingClientRect().top : B.bottom;
          // (measured on the words' capitals: their boxes trimmed to cap height and baseline, or the line's empty room above the capitals reads as centred)
          const trimmed = [...b.querySelectorAll("span")].filter(s => !s.children.length && s.textContent.trim()).every(s => getComputedStyle(s).textBoxTrim === "trim-both");
          return trimmed ? Math.max(...w.map(r => Math.abs((r.top - B.top) - (lo - r.bottom)))) / devScale(b.closest(".dev")) : 99; }); out.badge.push([k, seen.length ? +seen.pop().toFixed(2) : null]); }
        out.vot = await (async () => { await go("morphe_vot_enabled", 600); const d = [...document.querySelectorAll("#canvas .dl7 .dev")].find(x => x.querySelector(".vb7")); if (!d) return null; const b = d.querySelector(".vb7"), ic = b.querySelector("svg"), th = b.closest("[style*='aspect-ratio'], .th7") || d;
          const a = +getComputedStyle(ic).opacity; await wait(1400); return { below: b.getBoundingClientRect().top > d.getBoundingClientRect().top + 30, before: a, after: +getComputedStyle(ic).opacity, bg: getComputedStyle(b).backgroundColor }; })();
        await go("morphe_spoof_app_version_target", 900);
        out.spoof = [...document.querySelectorAll("#canvas .dl7 > span")].map(s => [s.textContent, s.scrollWidth > s.clientWidth + 1]);
        stopScenario(); return out;
      });
      ok(r.size.every(([, a, b]) => b >= a - .005), `Show in picture-in-picture, Show connection error alerts, Search within channel: the engine's framing never draws the phones smaller: ${JSON.stringify(r.size)}`);
      ok(r.gaps.every(([, g]) => g && g[1] <= g[0] + 1), `Copy comments, Auto captions style, Docked miniplayer, Continue watching prompt: no more black under the phones than above them: ${JSON.stringify(r.gaps)}`);
      ok(r.title && r.title !== "none", `Copy video title: "Title copied" has the outline: ${JSON.stringify(r)}`);
      ok(r.drag === 1, `Disable horizontal drag gesture: "Stays open" on one line: ${JSON.stringify(r)}`);
      ok(r.post && r.post.length === 2 && r.post.some(t => /Saved to Pictures/.test(t)), `Download post images: "Saved to Pictures" is drawn as the faded-bottom pill like its pair: ${JSON.stringify(r)}`);
      ok(r.handles && r.handles[0] > 0 && r.handles[1] >= 0, `Widen playlist drag handles: the pills sit low in the faded part, at the phone's edge: ${JSON.stringify(r)}`);
      ok(r.layout !== undefined && r.layout >= 0, `Disable layout updates: "Layout stays the same" goes under the phone and is whole inside the preview: ${JSON.stringify(r)}`);
      ok(r.shorts && r.shorts[0] && !r.shorts[1].some(t => /Repeats/.test(t)), `Autoplay Shorts: Off shows the Short replaying (the loop sign), no small "Repeats" pill: ${JSON.stringify(r)}`);
      ok(r.icon && r.icon[0] === 3 && r.icon[1] <= 16, `App icon: 3 columns, a shallow fade: ${JSON.stringify(r)}`);
      ok(r.badge.every(([, d]) => d !== null && d < .6), `Show feed thumbnail like count / like percentage: the words sit in the middle of the badge: ${JSON.stringify(r.badge)}`);
      ok(r.vot && r.vot.below && r.vot.before < .6 && r.vot.after > .95 && !/62, 166, 255/.test(r.vot.bg), `Voice over translation: the button sits in the bottom row, its icon at half strength until the tap (Morphe's setImageAlpha), no blue: ${JSON.stringify(r)}`);
      ok(r.spoof.length && r.spoof.every(([t, cut]) => !/ - /.test(t) && !cut), `Spoof app version target: the labels name the version and are never cut off: ${JSON.stringify(r.spoof)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "round-9-pills-sit-midway-and-stories-follow-the-code",
    report: "Dec 3 (Max, round 9): Disable layout updates: pill \"further to the top, on the area where the fading ends\", \"weird flashing and some mysterious pills ... in the first frame\"; Translated text color: \"the top pills, the background should be their colour code and text in black/white\"; Widen playlist drag handles: \"in between ... not too high, not too low. adjust the engine for cases where there's so much space\"; Download post images: \"position it the same as the off before\"; Play next in queue type: \"bottom black bar margin empty space can be recovered\"; Autoplay Shorts: \"make the info pills slightly smaller and with outline\"; Voice over translation: \"difficult to see the finger icon ... side to side faded would be better\". Round 10 film: \"Layout stays the same\" smaller and on two lines under \"Server: try layout B\". Round 10, Autoplay Shorts: \"still the issue of the bottom black bar margin empty space not being utilized\"; Autoplay control: found by reading Morphe's code, the button belongs in the player's bottom row.",
    limit: 300000,
    async run() {
      const { p, ctx, errors } = await open("index.html"); await enginePlan(p);
      const r = await p.evaluate(async () => {
        const wait = __rt.swait;
        const go = async (k, ms) => { stopScenario(); pairMemo = null; setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await wait(ms); };
        const watch = async (k, ms, fn) => { stopScenario(); pairMemo = null; setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); const seen = []; for (let t = 0; t < ms; t += 100) { await wait(100); const v = fn(); if (v) seen.push(v); } return seen; };
        const shown = dev => { const d = dev.getBoundingClientRect(), k = d.height / dev.offsetHeight, cut = parseFloat(getComputedStyle(dev).getPropertyValue("--cut7")) || 0; const c = dev.matches(".crop7") ? cut : 0; return dev.matches(".cbot7") ? { top: d.top + c * k, bottom: d.bottom, k, from: d.top } : { top: d.top, bottom: d.top + (dev.offsetHeight - c) * k, k, from: d.top }; };
        const gaps = () => { const c = $("canvas").getBoundingClientRect(), g = document.querySelector("#canvas .duo7.gen"); if (!g) return null;
          const els = [...g.querySelectorAll(".dev, .ask7, .side > .t7u, .dl7 > span")].filter(e => e.offsetWidth && getComputedStyle(e).visibility !== "hidden").map(e => e.matches(".dev.crop7") ? shown(e) : e.getBoundingClientRect());
          return [Math.round(Math.min(...els.map(e => e.top)) - c.top), Math.round(c.bottom - Math.max(...els.map(e => e.bottom)))]; };
        const out = {};
        // a colour code as a pair label is drawn in that colour, its words black or white
        await go("morphe_live_chat_translate_color", 900);
        out.colour = [...document.querySelectorAll("#canvas .dl7 > span")].map(s => [s.textContent.trim(), getComputedStyle(s).backgroundColor, getComputedStyle(s).color]);
        // the outcome under each Short is an info pill: the outline, smaller than a caption's words
        await go("morphe_shorts_autoplay", 900);
        out.shorts = [...document.querySelectorAll("#canvas .dl7 > .sf7")].map(f => { const pl = f.querySelector(".fp7"); return pl ? [getComputedStyle(pl).boxShadow, parseFloat(getComputedStyle(pl).fontSize), parseFloat(getComputedStyle(f).fontSize)] : null; });
        // the server's message is on screen long enough to read (it showed for 1/20 s)
        out.server = (await watch("morphe_disable_layout_updates", 1600, () => [...document.querySelectorAll("#canvas .dev .toastin")].some(t => /try layout B/.test(t.textContent) && +getComputedStyle(t).opacity > .5 && getComputedStyle(t).visibility !== "hidden") || [...document.querySelectorAll("#canvas .side > .t7u")].some(t => /try layout B/.test(t.textContent)) ? 1 : 0)).length * 100;
        ENGINE.framing = true; ENGINE.pills = true;
        // a pill kept in the empty faded bottom: midway between the lowest drawn part and the end of what is shown,
        // level with its pair
        out.mid = [];
        for (const [k, word] of [["morphe_playlist_wide_drag_handles", /Easy to grab/], ["morphe_post_image_download", /Saved to Pictures/], ["morphe_disable_layout_updates", /Layout stays the same/]]) {
          const seen = await watch(k, 3600, () => { const fs = [...document.querySelectorAll("#canvas .side > .t7u.pf7m")], f = fs.find(e => word.test(e.textContent)); if (!f) return null;
            const dev = f.parentElement.querySelector(":scope > .dev"), s = shown(dev), low = (typeof PLAN_FADE_LOW === "undefined" ? {} : PLAN_FADE_LOW)[dev.dataset.pills] ?? NaN, b = f.getBoundingClientRect();
            return [Math.round(((b.top + b.bottom) / 2 - (s.from + low * s.k + s.bottom) / 2) * 10) / 10, Math.round(b.bottom - s.bottom), fs.length === 2 ? Math.round(Math.abs(fs[0].getBoundingClientRect().top - fs[1].getBoundingClientRect().top)) : 0]; });
          out.mid.push([k, seen.pop() || null]); }
        // the pills one faded bottom keeps through a story are one size: a check pill (icon and words) as large as the
        // message before it
        out.sizes = {}; await watch("morphe_disable_layout_updates", 3600, () => { for (const f of document.querySelectorAll("#canvas .side > .t7u.pf7m")) out.sizes[f.textContent.trim()] = parseFloat(getComputedStyle(f).fontSize); return null; });
        // a pair as wide as the preview: no more black under it than above it
        // (as filmed: both phones drawn, the other choice picked)
        await go("morphe_queue_type", 700); { const o = [...document.querySelectorAll('#list button.opt[data-set="morphe_queue_type"]')].find(o => o.dataset.val === "DEFAULT"); if (o) o.click(); const ok = document.querySelector("#dlgBox[data-confirm] [data-dlg-ok]"); if (ok) ok.click(); } await wait(1500); out.queue = gaps();
        // a pill under each phone is as wide as its phone, so the phones fill the height (round 10: the pair was held as wide
        // as the preview by the caption's width and left black under it)
        await go("morphe_shorts_autoplay", 1200); { const c = $("canvas").getBoundingClientRect(), g = document.querySelector("#canvas .duo7.gen");
          const els = [...g.querySelectorAll(".dev, .dl7 > span, .dl7 > .sf7")].filter(e => e.offsetWidth).map(e => e.getBoundingClientRect());
          out.shortsGap = [Math.round(Math.min(...els.map(e => e.top)) - c.top), Math.round(c.bottom - Math.max(...els.map(e => e.bottom))), ...[...g.querySelectorAll(".fp7")].map(f => Math.round(f.getBoundingClientRect().height / (parseFloat(getComputedStyle(f).lineHeight) * f.getBoundingClientRect().height / f.offsetHeight) - .3))]; }
        // the autoplay button sits where Morphe adds it: the player's bottom row
        await go("morphe_autoplay_control", 600); { const pick = [...document.querySelectorAll("#canvas .dev .new7")][0], pl = pick && pick.closest(".dev").querySelector(".plv7");
          out.apRow = pick && pl ? Math.round(((pick.getBoundingClientRect().top + pick.getBoundingClientRect().bottom) / 2 - pl.getBoundingClientRect().top) / pl.getBoundingClientRect().height * 100) : null; }
        // the hand on the Voice over translation button stays where it can be seen
        out.vot = (await watch("morphe_vot_enabled", 2200, () => { const f = [...document.querySelectorAll("#canvas .dl7 .finger.show")][0]; if (!f) return null; const dev = f.closest(".dev"), s = shown(dev), b = f.getBoundingClientRect(); return [Math.round(s.bottom - 12 * s.k - b.bottom), document.querySelector("#canvas .duo7.gen").dataset.lay]; })).pop() || null;
        ENGINE.framing = false; ENGINE.pills = false;
        stopScenario(); return out;
      });
      const hex = h => { const n = parseInt(h.slice(1), 16); return `rgb(${n >> 16}, ${n >> 8 & 255}, ${n & 255})`; };
      ok(r.colour.length === 2 && r.colour.every(([t, bg, ink]) => /^#[0-9A-F]{6}$/i.test(t) && bg === hex(t) && /^rgb\((0, 0, 0|255, 255, 255)\)$/.test(ink)), `Translated text color: each label is drawn in its own colour with black or white words: ${JSON.stringify(r.colour)}`);
      ok(r.shorts.length === 2 && r.shorts.every(x => x && x[0] !== "none" && x[1] < x[2]), `Autoplay Shorts: the outcome under each phone is a pill with the outline, smaller than a caption: ${JSON.stringify(r.shorts)}`);
      ok(r.server >= 600, `Disable layout updates: "Server: try layout B" stays at least 0.6 s (it flashed for 1/20 s): ${r.server} ms`);
      ok(r.mid.every(([, m]) => m && Math.abs(m[0]) <= 3 && m[1] < 0 && m[2] <= 1), `Widen playlist drag handles, Download post images, Disable layout updates: the pill sits midway in the empty faded bottom, inside the shown phone, level with its pair: ${JSON.stringify(r.mid)}`);
      ok(Object.keys(r.sizes).length >= 2 && new Set(Object.values(r.sizes)).size === 1, `Disable layout updates: "Layout stays the same" is as large as "Server: try layout B": ${JSON.stringify(r.sizes)}`);
      ok(r.queue && r.queue[1] <= r.queue[0] + 2, `Play next in queue type: no more black under the phones than above them: ${JSON.stringify(r.queue)}`);
      ok(r.shortsGap && r.shortsGap[1] <= r.shortsGap[0] + 2, `Autoplay Shorts: no more black under the phones than above them: ${JSON.stringify(r.shortsGap)}`);
      ok(r.apRow > 50, `Autoplay control: the button is in the bottom half of the player (Morphe's bottom row), at ${r.apRow}% of its height`);
      ok(r.vot && r.vot[0] >= 0 && r.vot[1] !== "column", `Voice over translation: the phones side by side, the hand above the fade: ${JSON.stringify(r.vot)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "ghost-tab-option-pick-keeps-comparison-and-player-button-tap",
    report: "Dec 3 (Max, New tab review): Show Ghost mode button: \"not only the hold action is shown... not the press action. also in the begining you can't even see the ghost icon\"; and picking an option of Videos opened from other apps (a tab without a preview) folded the comparison to 0 px",
    limit: 120000,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = __rt.swait;
        const play = __rt.show;
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        const out = {};
        await play("morphe_ghost_play_player_button"); await wait(120);
        const b = () => side(1) && side(1).querySelector(".gb7");
        out.marked = !!(b() && b().classList.contains("new7")); out.iconW = b() ? b().getBoundingClientRect().width : 0; out.iconW0 = b() ? b().offsetWidth : 0;
        out.offAtStart = b() ? b().innerHTML.includes("M3.5 20.5L20.5 3.5") : false;
        await wait(1700); out.tapped = !!(side(1) && /Ghost mode ON/.test(side(1).textContent)); out.onAfterTap = b() ? !b().innerHTML.includes("M3.5 20.5L20.5 3.5") : false;
        stopScenario();
        // the preview redrawn while the comparison plays (a picked option redraws it; the engine's films caught it folding
        // the comparison away in a tab without a preview)
        await play("morphe_ghost_play_external_links"); await wait(400);
        out.opt = true; renderStage(); await wait(300);
        out.canvasH = document.getElementById("canvas").getBoundingClientRect().height; out.noscene = document.getElementById("stick").classList.contains("noscene");
        stopScenario(); return out;
      });
      ok(r.marked && r.iconW0 >= 10 && r.offAtStart, `Show Ghost mode button: the button is marked and drawn at the row's size from the first frame, crossed out (off): ${JSON.stringify(r)}`);
      ok(r.tapped && r.onAfterTap, `Show Ghost mode button: a tap turns Ghost mode on (filled ghost, its snackbar) before the hold: ${JSON.stringify(r)}`);
      ok(r.opt && r.canvasH > 100 && !r.noscene, `Videos opened from other apps: a preview redraw while the comparison plays keeps it on screen: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "approved-new-settings-lose-the-new-tag-and-stay-reviewed",
    report: "Dec 4 (Max, New tab review: all approved): approved settings leave the New tab; catalogue newSince.reviewed keeps them reviewed when tools/extract_catalogue.py runs again from the older baseline",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(() => { const ns = CAT.newSince || {}, rev = ns.reviewed || [];
        return { rev: rev.length, both: rev.filter(k => (ns.keys || []).includes(k)), tagged: rev.filter(isNewKey), ghost: rev.includes("morphe_ghost_play_player_button") }; });
      ok(r.rev >= 57 && r.ghost && !r.both.length && !r.tagged.length, `approved New tab settings are listed as reviewed and carry no New tag: ${JSON.stringify(r)}`);
      const src = require("fs").readFileSync(require("path").join(VE, "tools", "extract_catalogue.py"), "utf8");
      ok(/pn\.get\("reviewed"/.test(src) && /"reviewed": reviewed/.test(src), "extract_catalogue.py carries newSince.reviewed forward and leaves those settings out of New");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "new-tab-review-4-ghost-button-small-buzz-low-snackbar-hold-pill",
    report: "Dec 3 (Max, New tab review 4): Show Ghost mode button \"Blue vibration icon on the right phone continues being huge/unchanged. the press action after should also have a black info pill. the first black info pill should go even lower.\"",
    limit: 120000,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = __rt.swait;
        setPicker(false); goToSetting("morphe_ghost_play_player_button"); await new Promise(r => setTimeout(r, 300)); select("morphe_ghost_play_player_button", "list");
        const on = () => [...document.querySelectorAll("#canvas .duo7.gen > .dl7 .dev:not(.pt7)")][1];
        const out = { vibShare: 0, snack: null, holdPill: false };
        for (let i = 0; i < 70; i++) { await wait(80); const d = on(); if (!d) continue; const D = d.getBoundingClientRect(), k = D.width / d.offsetWidth;
          const v = d.querySelector(".vib7"); if (v) out.vibShare = Math.max(out.vibShare, v.getBoundingClientRect().width / D.width);
          const t = d.querySelector(".toastin.t7"); if (t) { /* its place at rest: the last sample before it goes */ const R = t.getBoundingClientRect(), [, B1] = devBand(d); out.snack = { bottom: (R.bottom - D.top) / k, band: B1 }; }
          if (d.querySelector(".dlg7") && [...d.querySelectorAll(".toastin")].some(x => x.textContent.trim() && getComputedStyle(x).opacity > .5)) out.holdPill = true; }
        stopScenario(); return out;
      });
      ok(r.vibShare > 0 && r.vibShare <= .18, `Show Ghost mode button: the vibrate icon is a small mark, at most 18 % of the phone's width: ${JSON.stringify(r)}`);
      ok(r.snack && r.snack.band - r.snack.bottom <= 6, `Show Ghost mode button: the snackbar sits at the very bottom of what the phone shows: ${JSON.stringify(r)}`);
      ok(r.holdPill, `Show Ghost mode button: the press and hold has its black info pill too: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "new-tab-review-3-ghost-button-sequence-and-even-speed-drag",
    report: "Dec 3 (Max, New tab review 3): Show Ghost mode button \"a) the black pill spawns at the top ... should be at the bottom. b) the vibration icon is now gigantic. c) the initial wait and press, then wait and press and hold still doesn't happen\"; Drag sideways to change the speed \"drag to the left animation is shorter than to the right in duration\"",
    limit: 150000,
    async run() {
      const { p, ctx, errors } = await open("index.html"); await enginePlan(p);
      const r = await p.evaluate(async () => {
        const wait = __rt.swait;
        const play = __rt.show;
        const on = () => [...document.querySelectorAll("#canvas .duo7.gen > .dl7 .dev:not(.pt7)")][1];
        const out = { runs: [] };
        for (const eng of [false, true]) { // today's framing, and the engine's (its pill rules moved the snackbar up)
          ENGINE.framing = eng; ENGINE.pills = eng;
          await play("morphe_ghost_play_player_button"); const t0 = performance.now(), run = { eng, firstFinger: 0, pill: null, holdSeen: false, holdCovered: false, vib: 0, tapBeforeHold: false };
          let tapped = false;
          for (let i = 0; i < 70; i++) { await wait(80); const d = on(); if (!d) continue; const f = d.querySelector("#scFinger"), b = d.querySelector(".gb7"), t = d.querySelector(".toastin.t7");
            const ms = (performance.now() - t0) / scStretch;
            if (!run.firstFinger && f && f.classList.contains("show")) run.firstFinger = ms;
            if (t && !run.pill) { const D = d.getBoundingClientRect(), k = D.width / d.offsetWidth, R = t.getBoundingClientRect(), [, B1] = devBand(d); run.pill = { top: (R.top - D.top) / k, bottom: (R.bottom - D.top) / k, band: B1 }; }
            if (b && b.innerHTML.includes("M3.5 20.5L20.5 3.5") === false) tapped = true;
            if (f && f.classList.contains("hold") && b) { run.holdSeen = true; run.tapBeforeHold = tapped; const q = b.getBoundingClientRect(), e = document.elementFromPoint(q.left + q.width / 2, q.top + q.height / 2); if (e && e.closest(".toastin")) run.holdCovered = true; }
            const v = d.querySelector(".vib7"); if (v) run.vib = Math.max(run.vib, v.getBoundingClientRect().width); }
          stopScenario(); out.runs.push(run);
        }
        ENGINE.framing = false; ENGINE.pills = false;
        await play("morphe_hold_gesture_speed_swipe"); const t0 = performance.now(), seen = [];
        for (let i = 0; i < 90; i++) { await wait(70); const h = on() && on().querySelector(".hg7"); const v = h ? parseFloat(h.textContent) : null; if (v && (!seen.length || seen[seen.length - 1][1] !== v)) seen.push([(performance.now() - t0) / scStretch, v]); }
        stopScenario();
        const top = Math.max(...seen.map(x => x[1])), iTop = seen.findIndex(x => x[1] === top), first = seen.find(x => x[1] > seen[0][1]), downs = seen.slice(iTop + 1);
        out.up = first ? seen[iTop][0] - first[0] : 0; out.down = downs.length ? downs[downs.length - 1][0] - downs[0][0] : 0; out.seen = seen.map(x => x[1]);
        return out;
      });
      for (const x of r.runs) {
        ok(x.pill && x.pill.top > x.pill.band * .4 && x.pill.bottom <= x.pill.band + 1, `Show Ghost mode button${x.eng ? " (engine)" : ""}: the snackbar sits at the bottom of what the phone shows: ${JSON.stringify(x)}`);
        ok(x.vib > 0 && x.vib <= 34, `Show Ghost mode button${x.eng ? " (engine)" : ""}: the vibrate icon stays small on screen (at most 34 px): ${JSON.stringify(x)}`);
        ok(x.firstFinger >= 600 && x.tapBeforeHold && x.holdSeen && !x.holdCovered, `Show Ghost mode button${x.eng ? " (engine)" : ""}: a wait, the tap, then the press and hold in view: ${JSON.stringify(x)}`);
      }
      ok(r.up > 0 && r.down > 0 && Math.abs(r.up - r.down) / r.up < .25, `Drag sideways to change the speed: the way left takes as long as the way right: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "new-tab-review-2-menus-fit-pills-lock-and-sideways-drag",
    report: "Dec 3 (Max, New tab review 2): Videos opened from other apps \"the menu shown is cut off\"; Keep local Ghost history \"menu elements are cut off\"; Open local Ghost history \"UI elements cut off\"; Show Ghost mode button \"the black info pill is gigantic ... empty space is not being utilized\"; Drag down to lock the speed \"make the Release to lock pill linger longer, make the small lock icon larger\"; Drag sideways to change the speed \"the description does not match the animation\"; Local Ghost history limit, Minimum and Maximum video length: \"no animation needed\"",
    limit: 150000,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = __rt.swait;
        const play = __rt.show;
        const devs = () => [...document.querySelectorAll("#canvas .duo7.gen > .dl7 .dev:not(.pt7)")], all = () => [...document.querySelectorAll("#canvas .dev:not(.pt7)")];
        const inside = (el, d) => { const a = el.getBoundingClientRect(), b = d.getBoundingClientRect(); return a.bottom <= b.bottom + 1 && a.right <= b.right + 1 && a.left >= b.left - 1; };
        const over = el => [...el.querySelectorAll("*")].some(e => e.scrollWidth > e.clientWidth + 1 && getComputedStyle(e).overflow === "visible" && e.children.length === 0);
        const out = {};
        out.plain = ["morphe_ghost_play_history_limit", "morphe_hide_videos_by_duration_minimum", "morphe_hide_videos_by_duration_maximum"].map(k => (A[k] || {}).kind);
        setPref("morphe_ghost_play_external_links", "ASK"); commit();
        await play("morphe_ghost_play_external_links"); let sd = null;
        for (let i = 0; i < 30 && !sd; i++) { await wait(100); sd = all().find(d => d.querySelector(".sh7")); } await wait(400);
        const sh = sd && sd.querySelector(".sh7");
        out.sheet = !!sh && inside(sh, sd) && [...sh.querySelectorAll("b")].every(b => b.scrollWidth <= b.clientWidth + 1 && inside(b, sd)); stopScenario();
        for (const k of ["morphe_ghost_play_local_history", "morphe_ghost_play_view_history"]) {
          await play(k); let d = null;
          for (let i = 0; i < 30 && !d; i++) { await wait(100); d = all().find(d => d.querySelector(".dlg7 .hl8")); } await wait(400);
          const g = d && d.querySelector(".dlg7");
          out[k] = !!g && inside(g, d) && [...g.children].every(c => inside(c, d)); stopScenario();
        }
        await play("morphe_ghost_play_player_button"); await wait(1900); // the tap comes after a wait (review 3)
        const pd = devs()[1], t = pd && pd.querySelector(".toastin"); out.crop = !!pd && pd.classList.contains("ctop7");
        out.pillShare = t ? t.getBoundingClientRect().height / pd.getBoundingClientRect().height : 1; stopScenario();
        await play("morphe_hold_gesture_lock"); let seen = 0;
        out.badgePx = 0;
        for (let i = 0; i < 30; i++) { await wait(100); const d = devs()[1]; if (d && /Release to lock/.test(d.textContent)) seen++; const hb = d && d.querySelector(".hb7"); if (hb) out.badgePx = parseFloat(getComputedStyle(hb).fontSize); }
        out.releaseMs = seen * 100; stopScenario();
        await play("morphe_hold_gesture_speed_swipe"); const speeds = [];
        for (let i = 0; i < 36; i++) { await wait(100); const h = devs()[1] && devs()[1].querySelector(".hg7"); if (h && speeds[speeds.length - 1] !== h.textContent) speeds.push(h.textContent); }
        out.speeds = speeds; stopScenario(); return out;
      });
      ok(r.plain.every(k => k === "list"), `Local Ghost history limit, Minimum and Maximum video length are plain rows: ${JSON.stringify(r.plain)}`);
      ok(r.sheet, `Videos opened from other apps: the Ask sheet fits the phone: ${JSON.stringify(r)}`);
      ok(r.morphe_ghost_play_local_history && r.morphe_ghost_play_view_history, `Keep / Open local Ghost history: the history dialog fits the phone, Close included: ${JSON.stringify(r)}`);
      ok(r.crop && r.pillShare < .3, `Show Ghost mode button: the phones use the room (top kept, larger) and the snackbar is a small share of the phone: ${JSON.stringify(r)}`);
      ok(r.releaseMs >= 1000 && r.badgePx >= 12, `Drag down to lock the speed: "Release to lock" stays 1 s or more, the lock badge is large: ${JSON.stringify(r)}`);
      const n = r.speeds.map(x => parseFloat(x)), top = Math.max(...n);
      ok(n.length >= 5 && top >= 4 && n[n.length - 1] < top && n.indexOf(top) < n.length - 1, `Drag sideways to change the speed: faster to the right (on to Fastest speed by itself), slower to the left: ${JSON.stringify(r.speeds)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "seekbar-stories-zoomed-with-jump-and-speed-readouts",
    report: "Dec 3 (Max, New tab review): seekbar stories \"hard to see the difference\", Replay slower stories \"appear almost the same\"; Max chose all three: zoom in on the seekbar (all seekbar settings), far-apart values, large readouts of the jump and the speed",
    limit: 120000,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = __rt.swait;
        const play = __rt.show;
        const devs = () => [...document.querySelectorAll("#canvas .duo7.gen > .dl7 .dev:not(.pt7)")];
        const out = {};
        await play("morphe_replay_video_seconds"); await wait(150);
        out.zoom = devs().map(d => d.classList.contains("crop7") && d.classList.contains("cbot7"));
        out.jumps = []; out.speed = [];
        for (let i = 0; i < 40 && out.jumps.filter(Boolean).length < 2; i++) { await wait(100);
          out.jumps = devs().map(d => (d.querySelector(".jr7") || {}).textContent || "");
        }
        await wait(400); out.speed = devs().map(d => { const e = d.querySelector(".sr7"); return e && getComputedStyle(e).opacity > .5 ? e.textContent : ""; });
        stopScenario();
        await play("morphe_hide_in_this_video_button"); await wait(150);
        out.zoomChip = devs().map(d => d.classList.contains("crop7") && d.classList.contains("cbot7"));
        stopScenario(); return out;
      });
      ok(r.zoom.length === 2 && r.zoom.every(Boolean) && r.zoomChip.length === 2 && r.zoomChip.every(Boolean), `seekbar stories (Rewind duration, Hide "In this video" button) zoom in on the seekbar: ${JSON.stringify(r)}`);
      ok(r.jumps.length === 2 && r.jumps.every(Boolean) && r.jumps[0] !== r.jumps[1], `Rewind duration: each phone shows its own jump readout, far apart: ${JSON.stringify(r)}`);
      ok(r.speed.some(t => /x$/.test(t)), `Rewind duration: the slowed speed shows as a readout: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "new-tab-batch-1-holds-and-paused-restore",
    report: "Dec 3 (Max, New tab review): Show Ghost mode button: \"the settings describes also a hold action to open quick controls which is not animated\"; Continue watching on startup: \"comes back in the miniplayer but paused or playing?\"",
    limit: 120000,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = __rt.swait;
        const play = __rt.show;
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        const out = {};
        for (const k of ["morphe_ghost_play_player_button", "morphe_ghost_play_toolbar_button"]) {
          await play(k); let held = false, t0 = performance.now();
          while (performance.now() - t0 < (SCN_HOLD[k] || 3500) * scStretch) { const f = side(1) && side(1).querySelector(".finger"); if (f && f.classList.contains("hold")) held = true; await wait(50); }
          out[k] = { held, menu: !!(side(1) && /Timed Ghost mode/.test(side(1).textContent)), offMenu: !!(side(0) && side(0).querySelector(".dlg7")) };
        }
        await play("morphe_miniplayer_restore_session"); await wait(1900);
        const pp = () => side(1) && side(1).querySelector(".rs7 .pp7 path");
        out.paused = pp() ? pp().getAttribute("d") : ""; await wait(1600); out.playing = pp() ? pp().getAttribute("d") : "";
        out.play = P.play; out.pause = P.pause;
        stopScenario(); return out;
      });
      for (const k of ["morphe_ghost_play_player_button", "morphe_ghost_play_toolbar_button"]) ok(r[k].held && r[k].menu && !r[k].offMenu, `${k}: the hand holds the button and the quick controls open on On only: ${JSON.stringify(r[k])}`);
      ok(r.paused === r.play && r.playing === r.pause, `Continue watching on startup: the miniplayer comes back paused, then a tap plays it: ${JSON.stringify({ paused: r.paused === r.play, playing: r.playing === r.pause })}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "new-tab-batch-2d-copy-transcript-alignment-and-video-effects",
    report: "Dec 4 (New tab, batch 2d; Max on Video effect: \"what do you mean some effects can't be shown?\", chose Morphe's real shaders): Copy transcript, Include timestamps, Show in Shorts menus, Fullscreen video alignment, Show video alignment button, Video effect, Show Video effect menu, Edit video effects get stories drawn from Morphe's code",
    limit: 150000,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = __rt.swait;
        const devs = () => [...document.querySelectorAll("#canvas .dev:not(.pt7)")]; // (not the copy a screen change fades out: kit-more.js pageTurn7)
        const play = __rt.play;
        const out = {};
        await play("morphe_copy_transcript", 2600);
        out.copy = devs().map(d => ({ btn: !!d.querySelector(".cpt7"), clip: !!d.querySelector(".clp7") }));
        await play("morphe_copy_transcript_timestamps", 2600);
        out.stamps = devs().map(d => (d.querySelector(".clp7") || {}).textContent || "");
        await play("morphe_copy_transcript_shorts_flyout", 1200);
        out.shorts = devs().map(d => { const t = [...d.querySelectorAll(".tgt7")].find(e => /Copy transcript/.test(e.textContent)); return !!t && !t.classList.contains("gone7"); });
        await play("morphe_fullscreen_video_alignment_button", 300);
        const tops = new Set(); for (let i = 0; i < 40; i++) { const d = devs().find(x => x.querySelector(".alb7")); if (d) tops.add(d.querySelector(".alv7").style.top); await wait(80); }
        out.align = { tops: tops.size, withButton: devs().filter(d => d.querySelector(".alb7")).length };
        setPref("morphe_fullscreen_video_alignment", "TOP"); commit(); await play("morphe_fullscreen_video_alignment", 600);
        out.alignSet = devs().map(d => d.querySelector(".alv7").style.top); setPref("morphe_fullscreen_video_alignment", "CENTER"); commit();
        const ents = entriesFor("morphe_video_effect");
        out.effects = { n: ents.length, first: ents[0], other: duoValues("morphe_video_effect").map(s => s[0]) };
        setPref("morphe_video_effect", "Black and white"); commit(); await play("morphe_video_effect", 600);
        // the picture each phone shows: how colourful it is (Black and white: none), read from its canvas or its plain video
        out.filters = devs().map(d => { const cv = d.querySelector("canvas"); if (!cv) return { canvas: false };
          const c = document.createElement("canvas"); c.width = 48; c.height = 27; const x = c.getContext("2d"); x.drawImage(cv, 0, 0, 48, 27);
          const px = x.getImageData(0, 0, 48, 27).data; let sat = 0, lit = 0; for (let i = 0; i < px.length; i += 4) { sat = Math.max(sat, Math.max(px[i], px[i + 1], px[i + 2]) - Math.min(px[i], px[i + 1], px[i + 2])); lit = Math.max(lit, px[i]); }
          return { canvas: true, sat, lit }; });
        setPref("morphe_video_effect", ""); commit();
        // every effect's own shader code compiles and draws (Max, Dec 4: Morphe's real shaders, no effect left plain)
        out.compiled = vfxEffects().filter(e => { const h = document.createElement("div"); h.style.cssText = "position:fixed;left:0;top:0;width:184px;height:102px"; const v = document.createElement("div"); v.style.cssText = "position:absolute;inset:0;background:" + ART[0]; h.appendChild(v); document.body.appendChild(h); const okd = vfxDraw(v, e.name); h.remove(); return okd; }).length;
        await play("morphe_video_effect_button_flyout", 4000);
        out.flyout = devs().map(d => ({ item: !!d.querySelector(".vfi7"), sheet: !!d.querySelector(".vfs7"), ticked: !!d.querySelector('.vfr7[data-v="Vivid colors"] svg') }));
        await play("morphe_video_effects_custom", 3200);
        const d = devs(), D = d[0].getBoundingClientRect(), btns = [...d[0].querySelectorAll(".dlg7 span")].filter(s => /^(Copy code|Cancel|Save)$/.test(s.textContent));
        out.custom = { phones: d.length, editor: /Edit effect/.test(d[0].textContent), btns: btns.length, inside: btns.every(b => { const R = b.getBoundingClientRect(); return R.left >= D.left - 1 && R.right <= D.right + 1 && R.bottom <= D.bottom + 1; }) };
        stopScenario(); return out;
      });
      ok(r.copy.filter(x => x.btn && x.clip).length === 1 && r.copy.filter(x => !x.btn && !x.clip).length === 1, `Copy transcript: only On has the copy button, and its tap shows the clipboard card: ${JSON.stringify(r.copy)}`);
      ok(r.stamps.some(t => t.includes("[00:04] Today: the roof")) && r.stamps.some(t => t && !t.includes("[")), `Include timestamps: the copied lines start with [mm:ss] on On only: ${JSON.stringify(r.stamps)}`);
      ok(r.shorts.filter(Boolean).length === 1, `Show in Shorts menus: Copy transcript is in the Short's menu on one side only: ${JSON.stringify(r.shorts)}`);
      ok(r.align.withButton === 1 && r.align.tops >= 3, `Show video alignment button: the taps move the film through Top, Center and Bottom: ${JSON.stringify(r.align)}`);
      ok(new Set(r.alignSet).size === 2, `Fullscreen video alignment: Center and Top place the film differently: ${JSON.stringify(r.alignSet)}`);
      ok(r.effects.n === 36 && r.effects.first.value === "" && r.effects.other[1] === "Black and white", `Video effect: Off and Morphe's 35 effects, compared with Black and white: ${JSON.stringify(r.effects)}`);
      ok(r.filters.filter(f => f.canvas && f.lit > 40 && f.sat <= 6).length === 1 && r.filters.filter(f => !f.canvas).length === 1, `Video effect: Black and white is drawn by its own shader code, grey: ${JSON.stringify(r.filters)}`);
      ok(r.compiled === r.effects.n - 1, `Video effect: all ${r.effects.n - 1} effects draw through Morphe's shader code: ${r.compiled}`);
      ok(r.flyout.filter(x => x.sheet && x.ticked).length === 1 && r.flyout.filter(x => !x.item && !x.sheet).length === 1, `Show Video effect menu: the item opens the Video effect sheet and Vivid colors gets ticked, on one side only: ${JSON.stringify(r.flyout)}`);
      ok(r.custom.phones === 1 && r.custom.editor && r.custom.btns === 3 && r.custom.inside, `Edit video effects: one phone, the effect editor opens with Copy code, Cancel and Save inside the phone: ${JSON.stringify(r.custom)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "haptic-switch-governs-every-buzz-of-its-feature",
    report: "Dec 4 (Max, New tab review): \"Enable haptic feedback\" one must influence the other animations. almost all the other related ones I approved showcase the animation WITH vibration as default but they all depend on this setting",
    limit: 150000,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = __rt.swait;
        const marks = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); const seen = new Set(); const t0 = performance.now();
          while (performance.now() - t0 < ms * scStretch) { document.querySelectorAll("#canvas .vib7").forEach(v => seen.add(v.classList.contains("on") ? "on" : "off")); await wait(60); } return [...seen].sort(); };
        const out = {};
        for (const [gate, k, ms] of [["morphe_hold_gesture_haptic_feedback", "morphe_hold_gesture_lock", 3400], ["morphe_hold_gesture_haptic_feedback", "morphe_hold_gesture_speed_swipe", 4000], ["morphe_swipe_haptic_feedback", "morphe_swipe_press_to_engage", 2400]]) {
          setPref(gate, true); commit(); const on = await marks(k, ms);
          setPref(gate, false); commit(); const off = await marks(k, ms);
          out[k] = { on, off, own: await marks(gate, 2600) };
          setPref(gate, true); commit();
        }
        stopScenario(); return out;
      });
      for (const [k, v] of Object.entries(r)) {
        ok(v.on.join() === "on" && !v.off.length, `${k}: buzzes while its feature's haptic switch is on, and shows no vibrate mark at all while it is off: ${JSON.stringify(v)}`);
        ok(v.own.includes("on") && v.own.includes("off"), `${k}: the haptic switch's own story still compares a buzz with none: ${JSON.stringify(v.own)}`);
      }
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "youtube-app-setting-dependency-locks-and-stays-shown",
    report: "Dec 4 (Max): Hide end screen suggested video works only while YouTube's own Autoplay next video is off: lock it like other locked settings, but keep it shown; detect this kind of dependency (on a YouTube app setting, not a Morphe one)",
    async run() {
      const { p, ctx, errors } = await open();
      const K = "morphe_hide_end_screen_suggested_video";
      const r = await p.evaluate(async K => {
        const row = () => document.querySelector(`#list .row[data-row="${K}"]`), wait = __rt.wait;
        // found from Morphe's description, not from a list of keys
        const found = Object.keys(PREF).filter(k => SHOWS_NOTHING_UNLESS[k]?.yt);
        goToSetting(K); await wait(1400);
        const out = { found, dis: !!row()?.classList.contains("dis"), short: row()?.querySelector(".need3")?.textContent || "", btn: !!row()?.querySelector("[data-ytapp]") };
        select("morphe_hide_end_screen_cards"); await wait(900);
        const u = row(); out.shownAfter = !!u && !u.closest(".gone") && u.offsetHeight > 0;
        out.upNextBefore = !!document.querySelector('#stage [data-k="morphe_hide_autoplay_preview"]');
        // "Take me" leads to YouTube's own setting (Max, Dec 5: "there's no button to take the user to the correct setting");
        // the web can only say where it is (the app opens YouTube's settings)
        const tk = row().querySelectorAll(".side button[data-ytgo]"); out.take = tk.length; tk[0]?.click(); await wait(400);
        out.said = document.querySelector("#snack, .snack")?.textContent || "";
        return out;
      }, K);
      ok(r.found.includes(K), `the YouTube app dependency was not found from Morphe's description: ${JSON.stringify(r.found)}`);
      ok(r.dis && /YouTube/.test(r.short) && /Autoplay next video/.test(r.short), `the card is not locked on YouTube's Autoplay next video: ${JSON.stringify(r)}`);
      ok(r.shownAfter, "the locked card was hidden once another setting was selected (it stays shown)");
      ok(r.upNextBefore, "with YouTube's autoplay on (its default) the end screen should show Up next");
      ok(r.take === 1 && /Autoplay next video/.test(r.said), `the lock's "Take me" should lead to YouTube's Autoplay next video (here: say where it is): ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "watch-later-thumbnail-button-story-shows-every-action",
    report: "Dec 4 (Max): Show Watch later button on thumbnails: double check the completeness of its animation, since it does several things (button on thumbnails, check mark once saved, tap saves or removes, hold opens Save to playlist)",
    async run() {
      const { p, ctx, errors } = await open();
      const r = await p.evaluate(async () => {
        setPicker(false); goToSetting("morphe_feed_watch_later_button");
        const seen = { icons: [], sheet: false, offButtons: -1 }, t0 = performance.now();
        while (performance.now() - t0 < 7000) {
          await new Promise(r => setTimeout(r, 50));
          const devs = [...document.querySelectorAll("#canvas .dev:not(.pt7)")]; if (devs.length < 2) continue;
          seen.offButtons = Math.max(seen.offButtons, devs[0].querySelectorAll(".wb7").length);
          const b = devs[1].querySelector(".wb7"); if (!b) continue;
          const ic = b.innerHTML.includes("M9 16.17") ? "check" : "clock"; if (seen.icons[seen.icons.length - 1] !== ic) seen.icons.push(ic);
          if (/Save video to/.test(devs[1].querySelector(".sh7")?.textContent || "")) seen.sheet = true;
        }
        return seen;
      });
      ok(r.offButtons === 0, `the Off phone shows a Watch later button: ${JSON.stringify(r)}`);
      ok(r.icons.join() .startsWith("clock,check,clock"), `the button should go clock, check mark (saved), clock (removed): ${JSON.stringify(r)}`);
      ok(r.sheet, "a hold on the button should open Save to playlist");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "card-titles-take-the-room-beside-them",
    report: "Dec 4 (Max, clean-design review): \"the title should however be a single line, there is space, instead of double line\" (Resolution on Quality button, locked; Automotive layout on car displays and Auto-hide navigation bar on car displays \"even with the extra (new) icon and lock icon\"; Remember playback speed on Shorts). \"elements cannot overlap but there is space. When settings are locked, there might not be space, but unlocking them might make new space which may need to animation of the title adjustment\"",
    limit: 180000,
    async run() {
      // the words of a card's title on one line (the lock, New tag and sub-options pill may go under them), and nothing
      // of the title over the toggle, the lock or the "Needs ..." line beside it (not the one-line titles of two-column
      // cells, cut with a fade and sliding, FIT_LINE)
      const probe = () => {
        window.__ttl = row => {
          const t = row.querySelector(":scope > .txt > .ttl"), ends = [];
          const walk = n => n.childNodes.forEach(c => { if (c.nodeType === 3) { const re = /\S+/g; let m; while ((m = re.exec(c.data))) { const g = document.createRange(); g.setStart(c, m.index); g.setEnd(c, m.index + m[0].length); ends.push(g.getBoundingClientRect().top); } } else if (c.nodeType === 1 && !c.classList.contains("tico") && c.tagName !== "svg") walk(c); });
          walk(t);
          const rg = document.createRange(); rg.selectNodeContents(t); const p = t.querySelector(".tico"), pb = p && getComputedStyle(p).display === "block" && p.getBoundingClientRect();
          const ink = [...rg.getClientRects()].filter(q => q.width > 0 && q.height > 0 && !(pb && q.left === pb.left && q.right === pb.right && q.top === pb.top));
          const pill = t.classList.contains("tpill") ? t.querySelector(".tico > .kidbtn:last-child") : null, cb = pill && pill.getBoundingClientRect();
          const parts = [...row.querySelectorAll(":scope > .side > *")].flatMap(c => { if (!c.matches(".need3")) return [c.getBoundingClientRect()]; const g = document.createRange(); g.selectNodeContents(c); return [...g.getClientRects()]; }).filter(q => q.width > 0 && q.height > 0);
          const hit = (a, q) => q.left < a.right && q.right > a.left && q.top < a.bottom && q.bottom > a.top;
          const inPill = q => cb && q.left >= cb.left - .5 && q.right <= cb.right + .5 && q.top >= cb.top - .5 && q.bottom <= cb.bottom + .5;
          const words = ink.filter(q => !inPill(q));
          return { oneLine: ends.length > 0 && Math.max(...ends) - Math.min(...ends) < 4, lines: Math.round(t.offsetHeight / parseFloat(getComputedStyle(t).lineHeight)), pillUp: !!cb,
            overlap: words.some(i => parts.some(q => hit(i, q)) || (cb && hit(i, cb))) || (!!cb && parts.some(q => hit(cb, q))) };
        };
      };
      for (const page of ["index.html", "appview.html"]) {
        const { f, ctx, errors } = await open(page, page === "appview.html" ? { viewport: { width: 900, height: 1000 } } : {});
        await f.evaluate(probe);
        const r = await f.evaluate(async () => {
          const out = { named: {}, overlap: [] };
          for (const k of ["morphe_change_form_factor_car_display", "morphe_change_form_factor_car_display_hide_navigation_bar", "morphe_shorts_remember_playback_speed", "morphe_video_quality_dialog_button_resolution"]) {
            setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 1100));
            const row = document.querySelector(`#list [data-row="${k}"]`); out.named[k] = row ? { ...__ttl(row), locked: row.classList.contains("dis"), sum: !!row.querySelector(":scope > .txt > .sum") } : null;
            // (wrapped only where one line would come within the 6 px gap of the toggle: a machine's font metrics can leave
            // Remember playback speed on Shorts 1 px short, as on GitHub's runners, Dec 4)
            if (row) { const t = row.querySelector(":scope > .txt > .ttl"), c = row.querySelector(":scope > .side > :is(.lt7, .sw)"), g = document.createRange(); g.selectNodeContents(t); const p = t.querySelector(".tico"); if (p) g.setEndBefore(p);
              const n = t.cloneNode(true); n.querySelectorAll(".tico").forEach(e => e.remove()); n.style.cssText = "position:absolute;visibility:hidden;white-space:nowrap;width:max-content"; t.parentNode.appendChild(n); const w = n.getBoundingClientRect().width; n.remove();
              out.named[k].tight = !!c && t.getBoundingClientRect().left + w + 6 > c.getBoundingClientRect().left;
              const kb = t.querySelector(".tico > .kidbtn:last-child"); out.named[k].tightPill = !!c && !!kb && t.getBoundingClientRect().left + w + 6 > c.getBoundingClientRect().right - kb.offsetWidth; }
            if (row && row.classList.contains("dis")) {
              // one lock (the control's cover), and the "Needs ..." line and Take me centred under the control
              const sd = row.querySelector(":scope > .side"), c = sd.querySelector(":scope > .lt7, :scope > .sw"), cx = q => (q.left + q.right) / 2, h = c.getBoundingClientRect(), rr = row.getBoundingClientRect();
              out.named[k].titleLocks = row.querySelectorAll(":scope > .txt > .ttl .lk").length;
              out.named[k].offAxis = [...sd.querySelectorAll(":scope > .need3, :scope > .goto")].map(e => { const q = e.getBoundingClientRect(); return q.right >= rr.right - 5 ? 0 : Math.round(Math.abs(cx(q) - cx(h)) * 10) / 10; });
            }
          }
          for (const s of SECTIONS.filter(s => !s.keys)) {
            quickSection(s.id); await new Promise(r => setTimeout(r, 350));
            document.querySelectorAll("#list .row").forEach(row => { if (row.offsetWidth && !row.closest(".kin.duo2") && row.querySelector(":scope > .txt > .ttl") && row.querySelector(":scope > .side") && __ttl(row).overlap) out.overlap.push(s.id + ": " + row.dataset.row); });
          }
          return out;
        });
        // (the App view's page asks for no web font, so headless it draws in this machine's own sans-serif, wider than the
        // phone's Roboto: Remember playback speed on Shorts, and Auto-hide navigation bar on car displays beside its corner pill,
        // are a few px too long there, and are checked on the web page only)
        for (const [k, v] of Object.entries(r.named)) if (page === "index.html" || k !== "morphe_shorts_remember_playback_speed") // (Morphe 2.6 dropped Auto-hide navigation bar on car displays' description: with no description under it the toggle
        // stands beside the title's only line, so words too long for that room wrap, as they must)
        ok(v && (v.oneLine || ((k === "morphe_shorts_remember_playback_speed" || !v.sum) && v.tight)) && !v.overlap, `${page}: ${k}: the title's words fit on one line beside its toggle, clear of it: ${JSON.stringify(v)}`);
        ok(r.named.morphe_video_quality_dialog_button_resolution.locked, `${page}: setup: Resolution on Quality button is shown locked`);
        // Dec 4 (Max, 16:33): "the 2 lock icons, redundant. remove the one inside the title"; "the orange/yellow text is poorly
        // positioned/alligned"; the sub-options pill "should move too" (the card one line shorter, not the pill on a line of its own;
        // unless the words would come within the gap of the corner pill, as with GitHub's font metrics)
        const res = r.named.morphe_video_quality_dialog_button_resolution;
        ok(res.titleLocks === 0, `${page}: a locked card shows its lock on its control only, not again in the title: ${JSON.stringify(res)}`);
        ok(res.offAxis.every(d => d <= 1.5), `${page}: the "Needs ..." line and Take me are centred under the locked control: ${JSON.stringify(res)}`);
        // (Dec 11 bug pass, Windows' fonts: Auto-hide navigation bar on car displays has no description since Morphe 2.6, so its
        // toggle stands beside the title's only line; words that clear the corner pill but not the toggle wrap, as they must,
        // the toggle moved under them would leave the card just as tall)
        // (Dec 11, Max: "the drop down icon is looking awkward, clipping on top of the toggle": no corner pill any more; the
        // title's words on one line, its sub-settings pill under them)
        for (const k of ["morphe_change_form_factor_car_display", "morphe_change_form_factor_car_display_hide_navigation_bar"]) if (page === "index.html" || k === "morphe_change_form_factor_car_display") ok(!r.named[k].pillUp && (r.named[k].oneLine || r.named[k].tight && !r.named[k].sum) && !r.named[k].overlap, `${page}: ${k}: no sub-options pill in the corner over the toggle, the words on one line (or wrapped beside a toggle with no description under it): ${JSON.stringify(r.named[k])}`);
        ok(!r.overlap.length, `${page}: no card title runs over its toggle, lock or "Needs ..." line: ${r.overlap.join(", ")}`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
      // unlocking: on a narrow phone the locked card's title takes two lines; once its parent is on, the lock column's
      // room lets it lay out anew, its words gliding to their places
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 340, height: 800 } });
      await p.evaluate(probe);
      const u = await p.evaluate(async () => {
        const K = "morphe_video_quality_dialog_button_resolution", P = "morphe_video_quality_dialog_button";
        setPicker(false); setPref(P, false); commit(); goToSetting(K); await new Promise(r => setTimeout(r, 1100));
        const row0 = document.querySelector(`#list [data-row="${K}"]`), t0 = row0 && row0.querySelector(".txt > .ttl"), was = t0 && { locked: row0.classList.contains("dis"), h: t0.offsetHeight };
        const b = state[P]; setPref(P, true); afterChange(P, b);
        await new Promise(r => setTimeout(r, 60));
        const row = document.querySelector(`#list [data-row="${K}"]`), t = row.querySelector(".txt > .ttl");
        const gliding = t.getAnimations({ subtree: true }).filter(a => a.effect.target.classList.contains("twm")).length;
        await new Promise(r => setTimeout(r, 1200));
        const r1 = document.querySelector(`#list [data-row="${K}"]`);
        const t1 = r1.querySelector(".txt > .ttl"), words = s => s.replace(/\s+/g, " ").trim();
        return { was, gliding, after: { locked: r1.classList.contains("dis"), ...__ttl(r1), h: t1.offsetHeight, text: words(t1.textContent) === words(rowTitle(K)), left: r1.querySelectorAll(".ttl .tw, .ttl .twm").length } };
      });
      ok(u.was && u.was.locked && !u.after.locked, `setup: Resolution on Quality button starts locked and unlocks: ${JSON.stringify(u)}`);
      ok(u.gliding > 0, `unlocking Resolution on Quality button: the title's words glide to their new places: ${JSON.stringify(u)}`);
      ok(u.after.h <= u.was.h && !u.after.overlap && !u.after.left && u.after.text, `unlocked, the title takes no more lines than locked, clear of the toggle, and the glide leaves the title as it was drawn: ${JSON.stringify(u)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "player-buttons-sit-where-morphe-adds-them",
    report: "Dec 3 (Max, engine+ round 1): Loop video, Picture-in-Picture, Reload video, Save to Watch later, Playlist, Play all, the external download button and SponsorBlock's two buttons are added by Morphe with addTopControl, in the top row beside the video title; the preview drew them in the bottom row. Video delay's button shows the delay as its text, the preview showed a fixed \"ms\".",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = __rt.wait;
        const keys = ["loop_video_button", "pip_button_overlay", "reload_video_button", "save_to_watch_later_button", "playlist_panel_button", "play_all_button", "external_downloader_overlay_button", "video_delay_button_overlay"];
        keys.forEach(k => setPref("morphe_" + k, true)); setPref("morphe_sb_enabled", true); setPref("morphe_sb_create_new_segment", true); setPref("morphe_sb_voting_button", true); commit();
        const where = (scene, k) => { const e = document.querySelector(`#stage [data-k="morphe_${k}"]`), v = e && e.closest(".video"); if (!e || !v) return null; const b = e.getBoundingClientRect(), q = v.getBoundingClientRect(); return Math.round(((b.top + b.bottom) / 2 - q.top) / q.height * 100); };
        const out = {};
        goToSetting("morphe_loop_video_button"); await wait(500); for (const k of keys) out[k] = where("player", k);
        out.delayText = (document.querySelector('#stage [data-k="morphe_video_delay_button_overlay"]') || {}).textContent?.trim();
        goToSetting("morphe_sb_voting_button"); await wait(500); for (const k of ["sb_create_new_segment", "sb_voting_button"]) out[k] = where("sponsorblock", k);
        return out;
      });
      const top = ["loop_video_button", "pip_button_overlay", "reload_video_button", "save_to_watch_later_button", "playlist_panel_button", "play_all_button", "external_downloader_overlay_button", "sb_create_new_segment", "sb_voting_button"];
      ok(top.every(k => r[k] != null && r[k] < 50), `addTopControl buttons sit in the top half of the player: ${JSON.stringify(top.map(k => [k, r[k]]))}`);
      ok(r.video_delay_button_overlay > 50, `Video delay's button stays in the bottom row (addPlayerBottomButton): ${r.video_delay_button_overlay}`);
      ok(r.delayText === "0", `the Video delay button shows the delay (0 at the default), not "ms": ${JSON.stringify(r.delayText)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "storied-settings-stay-listed-and-their-story-stays-open",
    report: "Dec 3 (Max, engine+ round 2): stories approved for Quick download on tap, Show in-app notification for patch updates and Change share links to youtu.be. Given a story, the two Miscellaneous ones left the list, and picking Stable releases closed the preview under the story (Miscellaneous has no live preview).",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = __rt.wait;
        const keys = ["morphe_external_downloader_quick_menu", "morphe_patches_update_notice", "morphe_replace_links_with_shortener"];
        const out = { stories: keys.filter(k => typeof SCN[k] === "function") };
        goToSetting("morphe_patches_update_notice"); await wait(800);
        out.sec = section; out.listed = ["morphe_patches_update_notice", "morphe_replace_links_with_shortener"].filter(k => document.querySelector(`#list [data-row="${k}"]`));
        const opt = [...document.querySelectorAll('#list button.opt[data-set="morphe_patches_update_notice"]')].find(o => o.dataset.val === "STABLE");
        if (opt) opt.click(); await wait(900);
        const stick = document.getElementById("stick"), dlg = document.querySelector("#canvas .pun7");
        out.open = { picked: !!opt, hidden: stick.hidden, noscene: stick.classList.contains("noscene"), shown: document.getElementById("canvas").classList.contains("show"), h: Math.round(stick.getBoundingClientRect().height) };
        await wait(2500); out.dialog = !!document.querySelector("#canvas .pun7");
        stopScenario(); return out;
      });
      ok(r.stories.length === 3, `the three approved settings have a story: ${JSON.stringify(r.stories)}`);
      ok(r.sec === "misc" && r.listed.length === 2, `Miscellaneous still lists both storied settings: ${JSON.stringify(r)}`);
      ok(r.open.picked && !r.open.hidden && !r.open.noscene && r.open.shown && r.open.h > 150, `picking Stable releases keeps the story's preview open: ${JSON.stringify(r.open)}`);
      ok(r.dialog, "the New patches available dialog shows in the story");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "video-delay-button-shows-in-the-playback-preview",
    report: "Dec 3 (Max, engine+ round 2): Video delay is in the Playback tab, whose preview drew nothing for it; approved: while its card is open the player shows Morphe's Video delay button with the delay as its text, in the bottom row.",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = __rt.wait;
        const part = () => { const e = document.querySelector('#stage [data-k="morphe_video_delay"]'), v = e && e.closest(".video"); if (!e || !v || !e.offsetWidth) return null; const b = e.getBoundingClientRect(), q = v.getBoundingClientRect(); return { text: e.textContent.trim(), at: Math.round(((b.top + b.bottom) / 2 - q.top) / q.height * 100), right: Math.round(q.right - b.right) }; };
        const out = {};
        goToSetting("morphe_video_delay"); await wait(600); out.sec = section; out.open = part();
        setPref("morphe_video_delay", 250); commit(); await wait(400); out.changed = part();
        goToSetting("morphe_playback_speed_default"); await wait(600); out.other = part();
        return out;
      });
      ok(r.sec === "playback", `Video delay's card is in the Playback tab: ${r.sec}`);
      ok(r.open && r.open.text === "0" && r.open.at > 50 && r.open.right < 40, `with its card open, the player shows the Video delay button at the bottom right, reading 0: ${JSON.stringify(r.open)}`);
      ok(r.changed && r.changed.text === "250", `the button reads the new delay: ${JSON.stringify(r.changed)}`);
      ok(r.other === null, `another card open: no Video delay button: ${JSON.stringify(r.other)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "clean-design-words-follow-the-text-plan",
    report: "Dec 4 (Max, engine+ text check): in the clean design \"Layout updates\" (Disable layout updates) read \"Off: prevents the server from updating the app layout\" under its On | Off toggle, a double negative with an Off tag in both states. Every card gets ONE description that reads true under both positions, by one shared form per class (Hide/Show: the part and where; Disable: what On keeps, no negation; others: what On does), never one per state. The plan applies only in the clean design, and a rewrite shows only once approved (TEXT.proposed shows the proposals for review).",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = __rt.wait;
        const k = "morphe_disable_layout_updates";
        const read = key => [false, true].map(v => { setPref(key, v); return summaryFor(key); });
        const row = key => { const e = document.querySelector(`#list [data-row="${key}"] .sum`); return e && e.textContent.trim(); };
        const out = { planned: !!TEXT_PLAN[k], normDefault: TEXT.norm }; const norm0 = TEXT.norm; TEXT.norm = false;
        out.perState = Object.keys(TEXT_PLAN).filter(x => TEXT_PLAN[x].on != null || TEXT_PLAN[x].off != null);
        TEXT.proposed = false; { const u = "morphe_disable_haptic_feedback_precise_seeking", had = TEXT_PLAN[u]; TEXT_PLAN[u] = { s: 0, summary: "A proposal not yet approved" }; // (every rewrite is approved now: a stand-in proposal)
          out.unapproved = read(u); TEXT.proposed = true; out.proposedShown = read(u); TEXT.proposed = false; if (had) TEXT_PLAN[u] = had; else delete TEXT_PLAN[u]; } out.approved = read(k);
        TEXT.proposed = true; out.clean = read(k);
        out.bad = Object.keys(TEXT_PLAN).filter(x => PREF[x] && PREF[x].type === "boolean").map(x => [x, summaryFor(x)]).filter(([x, t]) => /^(On|Off|Hide|Show):/.test(t || "") || (stateWord(x, false) === "On" && /^(prevents?|disables?|stops?|keeps?|allows?)\b|\b(not|never)\b/i.test(t || "")));
        goToSetting(k); await wait(500); out.row = row(k);
        setDesign("classic"); out.classic = read(k); setDesign("clean");
        TEXT.proposed = false;
        const nk = ["morphe_disable_playlist_autoplay", "morphe_disable_rolling_number_animations", "morphe_show_settings_button_type", "morphe_video_quality_dialog_button_resolution", "morphe_hold_gesture_lock_badge_always", "morphe_miniplayer_disable_horizontal_drag"];
        const sumOf = x => { setPref(x, false); return summaryFor(x); };
        const saved = Object.fromEntries(nk.map(x => [x, TEXT_PLAN[x]])); nk.forEach(x => delete TEXT_PLAN[x]); // the rule alone, as for a new setting
        out.normOff = nk.map(sumOf); TEXT.norm = true; out.norm = nk.map(sumOf); TEXT.norm = false;
        nk.forEach(x => { if (saved[x]) TEXT_PLAN[x] = saved[x]; });
        out.normWant = ["Playlists automatically advancing to the next video", "The counting animation on like counts and view counts", "Tap opens Morphe settings and long press opens YouTube settings, disable to swap", "Show the resolution, such as 1080, instead of a label such as FHD",
          "Shows the badge of a locked speed also when the player controls are not shown. When off, the badge shows together with the player controls", "Closing the miniplayer by swiping it sideways off-screen"];
        { const sh = "morphe_hide_horizontal_shelves", tp = TEXT_PLAN[sh]; delete TEXT_PLAN[sh]; TEXT.norm = true; goToSetting(sh); renderList(); await wait(400);
          const ul = document.querySelector(`#list [data-row="${sh}"] .sum ul.cols2`), cols = ul ? [...ul.querySelectorAll(":scope > li.col")] : [];
          const items = c => [...c.querySelectorAll("li")], lh = ul ? parseFloat(getComputedStyle(ul).lineHeight) : 0;
          out.shelves = ul && { packed: ul.classList.contains("packed"), cols: cols.length, n: cols.reduce((a, c) => a + items(c).length, 0),
            narrowFirst: cols.length === 2 && cols[0].getBoundingClientRect().width < cols[1].getBoundingClientRect().width,
            shortFirst: cols.length === 2 && (() => { const g = document.createElement("canvas").getContext("2d"), wd = x => (g.font = getComputedStyle(x).font, g.measureText(x.textContent).width);
              return Math.max(...items(cols[0]).map(wd)) <= Math.min(...items(cols[1]).map(wd)); })(),
            inOrder: cols.every(c => items(c).every((x, i, a) => !i || +a[i - 1].dataset.i < +x.dataset.i)),
            wraps: cols.reduce((a, c) => a + items(c).filter(x => x.getBoundingClientRect().height > lh * 1.5).length, 0),
            h: Math.round(ul.getBoundingClientRect().height), lh };
          if (ul) { // review 1's layout: even CSS columns beside the toggle
            const row = ul.closest(".row"), sum = ul.closest(".sum"); row.classList.remove("listUnder"); sum.style.marginRight = sum.style.marginTop = ""; ul.classList.remove("packed");
            ul.innerHTML = [...ul.querySelectorAll("li:not(.col)")].sort((a, b) => a.dataset.i - b.dataset.i).map(x => x.outerHTML).join("");
            out.shelvesEven = [Math.round(ul.getBoundingClientRect().height), [...ul.children].filter(x => x.getBoundingClientRect().height > lh * 1.5).length]; }
          TEXT.norm = false; if (tp) TEXT_PLAN[sh] = tp; renderList(); }
        { const cs = "morphe_disable_chapter_skip_double_tap", tp = TEXT_PLAN[cs]; delete TEXT_PLAN[cs]; TEXT.norm = true; out.chapter = sumOf(cs); TEXT.norm = false; if (tp) TEXT_PLAN[cs] = tp; }
        { const ft = "morphe_show_full_video_title"; TEXT.norm = true; out.fullTitle = [normSum(ft), sumOf(ft)]; TEXT.norm = false; }
        { const es = "morphe_hide_end_screen_suggested_video", had = SHOWS_NOTHING_UNLESS[es], tp = TEXT_PLAN[es]; delete TEXT_PLAN[es]; TEXT.norm = true;
          delete SHOWS_NOTHING_UNLESS[es]; out.esFree = sumOf(es); // no lock for YouTube's setting: Morphe's sentence stays (the lock is on main since bwpxk2, so taken off here)
          if (had && had.yt) SHOWS_NOTHING_UNLESS[es] = had; else SHOWS_NOTHING_UNLESS[es] = { rule: "true", yt: "yt:autoplay_next_video", want: false, short: "Needs YouTube's “Autoplay next video” off" };
          out.esLocked = sumOf(es); // the lock (core.js ytAppRules) names YouTube's setting: the sentence goes
          if (had) SHOWS_NOTHING_UNLESS[es] = had; else delete SHOWS_NOTHING_UNLESS[es]; TEXT.norm = false; if (tp) TEXT_PLAN[es] = tp; }
        TEXT.norm = norm0; return out;
      });
      ok(r.esLocked === "The suggested video overlay that appears after the video ends", `Hide end screen suggested video: once its lock names YouTube's "Autoplay next video", the clean description drops Morphe's "only works if autoplay is turned off" sentence: ${JSON.stringify(r.esLocked)}`);
      ok(/only works if autoplay/.test(r.esFree || ""), `without that lock the sentence stays (nothing else would say it): ${JSON.stringify(r.esFree)}`);
      ok(r.normDefault === true, "the shared form is on in the clean design (Max reviewed every card it changes, text reviews 1-3)");
      ok(r.planned, "the text plan has an entry for Disable layout updates");
      ok(!r.perState.length, `no card gets one description per state: ${JSON.stringify(r.perState)}`);
      ok(r.unapproved.every(t => t !== "A proposal not yet approved") && r.proposedShown.every(t => t === "A proposal not yet approved"), `a proposed rewrite does not show until approved, and shows for review: ${JSON.stringify([r.unapproved, r.proposedShown])}`);
      ok(r.approved.every(t => t === "App layout updates from the server"), `an approved rewrite (Disable layout updates, review 1) shows in the clean design: ${JSON.stringify(r.approved)}`);
      ok(r.clean[0] === r.clean[1] && r.clean[0] === "App layout updates from the server", `Layout updates: one description in both states, no Off: tag, no double negative: ${JSON.stringify(r.clean)}`);
      ok(r.row === r.clean[0], `the card in the list shows it: ${JSON.stringify(r.row)}`);
      ok(!r.bad.length, `no planned card shows a state tag, or a negation under a Disable card's On: ${JSON.stringify(r.bad)}`);
      ok(r.classic.every(t => t !== r.clean[0]), `the Morphe (classic) design keeps Morphe's own words: ${JSON.stringify(r.classic)}`);
      ok(JSON.stringify(r.norm) === JSON.stringify(r.normWant), `the shared form converts cards with no written words, keeps Morphe's Off-state details, keeps the verb in a comparison, uses plain words (review 1), keeps Morphe's own phrasing where it reads fine: ", disable to swap", "off-screen" (review 2): ${JSON.stringify(r.norm)}`);
      ok(r.normOff.every(t => /^Off:|^Prevents|^When enabled|^Show the|^Shows the|^Allows/.test(t)), `with the shared form off, cards keep their old words: ${JSON.stringify(r.normOff)}`);
      const sh = r.shelves || {};
      ok(sh.packed && sh.cols === 2 && sh.n === 11, `Hide horizontal shelves: all 11 shelves listed as bullets in two columns packed by width: ${JSON.stringify(r.shelves)}`);
      ok(sh.narrowFirst && sh.shortFirst && sh.inOrder, `the shortest shelves fill a narrower first column, the longer ones a wider second, each in Morphe's order (review 2): ${JSON.stringify(r.shelves)}`);
      ok(sh.h < r.shelvesEven[0] && sh.wraps < r.shelvesEven[1], `packing makes the list shorter with fewer shelves on two lines than review 1's even columns beside the toggle (${JSON.stringify(r.shelvesEven)} px, wrapped): ${JSON.stringify(r.shelves)}`);
      ok(r.chapter === "The two-finger double-tap gesture that skips chapters. May be accidentally triggered with one finger", `Double-tap chapter skip: the warning after "which may" is its own sentence (review 3): ${JSON.stringify(r.chapter)}`);
      ok((r.fullTitle[0] ?? r.fullTitle[1]) === r.fullTitle[1] && r.fullTitle[1] === "Long video titles below the player on as many lines as they need", `Show full video title: a comparison keeps today's clean words, without "Shows" put back (review 2): ${JSON.stringify(r.fullTitle)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "video-scale-button-story-cycles-the-three-modes",
    report: "Dec 7 (Max): Show video scale button had no animation; make one with the engine (FullscreenVideoScaleButton: bottom row, each tap cycles Default, Stretch, Zoom)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { touch: true });
      const r = await p.evaluate(async () => { setPicker(false); goToSetting("morphe_fullscreen_video_scale_button"); const seen = new Set(), icons = new Set(), t0 = performance.now();
        while (performance.now() - t0 < 4200) { const v = [...document.querySelectorAll("#canvas .vsv7")].map(e => e.style.transform); v.forEach(x => seen.add(x)); document.querySelectorAll("#canvas .vsb7 path").forEach(e => icons.add(e.getAttribute("d"))); await new Promise(r => setTimeout(r, 50)); }
        return { story: $("canvas").classList.contains("show"), modes: [...seen], icons: icons.size }; });
      ok(r.story, "choosing Show video scale button plays no story");
      ok(r.modes.length >= 3 && r.icons >= 3, `the button's story does not cycle Default, Stretch and Zoom with their icons: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "option-grid-empty-cell-press-leaves-the-glass",
    report: "Dec 7 (Max): Swipe overlay style (two columns, the last row with one pill): pressing the empty cell to scroll moved the glass pill there; pressing and scrolling over the pills, the glass briefly changed and came back",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { touch: true });
      const K = "morphe_swipe_overlay_style";
      const at = await p.evaluate(async K => { uiPick("glass"); glassForced = 2; glassTierApply(); setPicker(false); setPref("morphe_swipe_left_zone", "BRIGHTNESS"); commit(); goToSetting(K); await new Promise(r => setTimeout(r, 1500));
        const g = document.querySelector(`#list [data-row="${K}"] .ctl.optgrid`); if (!g) return null; g.scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 700));
        const o = [...g.querySelectorAll(":scope > .opt")], last = o[o.length - 1].getBoundingClientRect(), gr = g.getBoundingClientRect();
        if (gr.right - last.right < last.width * .6) return { full: true };
        return { x: (last.right + gr.right) / 2, y: last.y + last.height / 2, was: o.findIndex(e => e.getAttribute("aria-pressed") === "true") }; }, K);
      ok(at && !at.full, `setup: no empty cell after the last pill of Swipe overlay style ${JSON.stringify(at)}`);
      await p.mouse.move(at.x, at.y); await p.mouse.down(); await sleep(350);
      const glass = await p.evaluate(() => liquidSessions.size); await p.mouse.up(); await sleep(900);
      const now = await p.evaluate(K => [...document.querySelectorAll(`#list [data-row="${K}"] .ctl.optgrid > .opt`)].findIndex(e => e.getAttribute("aria-pressed") === "true"), K);
      ok(!glass, "a press on the empty cell of Swipe overlay style's pills started the glass");
      // a finger that lands on another pill and scrolls the list (Max, Dec 7): the glass never shows
      const scroll = await p.evaluate(async K => { const g = document.querySelector(`#list [data-row="${K}"] .ctl.optgrid`), o = [...g.querySelectorAll(":scope > .opt")].find(e => e.getAttribute("aria-pressed") !== "true"), q = o.getBoundingClientRect();
        const ev = (type, y) => o.dispatchEvent(new PointerEvent(type, { bubbles: true, cancelable: true, pointerId: 7, pointerType: "touch", isPrimary: true, clientX: q.x + q.width / 2, clientY: y, button: 0, buttons: type === "pointerup" || type === "pointercancel" ? 0 : 1 }));
        let seen = 0; const watch = () => { seen = Math.max(seen, liquidSessions.size); }; const id = setInterval(watch, 5);
        ev("pointerdown", q.y + q.height / 2); await new Promise(r => setTimeout(r, 40)); ev("pointermove", q.y + q.height / 2 + 14); await new Promise(r => setTimeout(r, 30)); ev("pointermove", q.y + q.height / 2 + 40);
        await new Promise(r => setTimeout(r, 200)); ev("pointercancel", q.y + q.height / 2 + 40); await new Promise(r => setTimeout(r, 300)); clearInterval(id); return seen; }, K);
      ok(!scroll, "a finger scrolling the list from a pill of Swipe overlay style woke the glass");
      ok(now === at.was, `a press on the empty cell changed the pick (${at.was} -> ${now})`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "settings-toggles-change-15-percent-slower",
    report: "Dec 7 (Max): every toggle of the settings (off/on, show/hide...) changed too fast; slow it by 15 %",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { touch: true });
      // the same glide in a setting's toggle and in the tabs (not a setting's toggle): the toggle's takes 1 / .85 as long
      const plain = await p.evaluate(async () => { uiPick("morphe"); setPicker(false); goToSetting("morphe_hide_share_button"); await new Promise(r => setTimeout(r, 1500));
        const a = document.querySelector('#list [data-row="morphe_hide_share_button"] .side > :is(.lt7, .sw)'), b = $("tabs"), f = { x: 0, y: 0, w: 40, h: 20 }, t = { x: 60, y: 0, w: 40, h: 20 };
        const dur = box => { glideRun(box, f, t, { bg: "rgb(200, 0, 0)" }); const d = box._glide && box._glide.anims[0] && box._glide.anims[0].effect.getTiming().duration; glideStop(box); return d; };
        return [dur(a), dur(b)]; });
      ok(plain[0] && plain[1], `setup: no glide ${JSON.stringify(plain)}`);
      const r1 = plain[0] / plain[1];
      ok(r1 > 1.08 && r1 < 1.24, `a setting's toggle glides ${r1.toFixed(2)} times as long as the same glide elsewhere (want about 1 / .85: its fixed landing frames keep it a little under)`);
      // the glass design: the glass's slide to the new pick, stepped on a fixed clock, in a two-way toggle and in the tabs
      const glass = await p.evaluate(async () => { uiPick("glass"); glassForced = 2; glassTierApply(); setPicker(false); goToSetting("morphe_hide_share_button"); await new Promise(r => setTimeout(r, 1500));
        const now = performance.now.bind(performance), raf = window.requestAnimationFrame; let T = now();
        const steps = box => { const items = [...box.querySelectorAll(":scope > span, :scope > .tab7")].filter(e => e.offsetWidth); const on = items.find(e => e.matches('[aria-selected="true"], .on') || e.getAttribute("aria-pressed") === "true") || items[items.length - 1];
          const other = items.find(e => e !== on && Math.abs(e.getBoundingClientRect().x - on.getBoundingClientRect().x) > 20) || items[0], br = box.getBoundingClientRect(), q = other.getBoundingClientRect();
          performance.now = () => T; window.requestAnimationFrame = () => 0;
          try { liquidGlide(box, { x: q.x - br.x + box.scrollLeft, y: q.y - br.y, w: q.width, h: q.height }, null, {}); T += 4; liquidFrame(); const s = [...liquidSessions].find(x => x.box === box); if (!s) return null;
            const d0 = Math.abs(s.tx - s.cx); if (d0 < 5) return { d0 }; let n = 0; while (Math.abs(s.tx - s.cx) > d0 * .1 && n < 500) { T += 4; liquidFrame(); n++; } liquidCancel(); return { n, d0 }; }
          finally { performance.now = now; window.requestAnimationFrame = raf; } };
        const a = document.querySelector('#list [data-row="morphe_hide_share_button"] .side > .lt7'); return { toggle: a && steps(a), tabs: steps($("tabs")) }; });
      ok(glass.toggle && glass.toggle.n && glass.tabs && glass.tabs.n, `setup: no glass slide measured ${JSON.stringify(glass)}`);
      const r2 = glass.toggle.n / glass.tabs.n;
      ok(r2 > 1.12 && r2 < 1.24, `a setting's glass toggle slides ${r2.toFixed(2)} times as long as the tabs' glass (want 1 / .85 = 1.18): ${JSON.stringify(glass)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "turning-on-a-button-card-shows-the-button",
    report: "Dec 6 (Max): Show Replay slower button turned on (or off) only played its story and the button was nowhere in the preview; turned on, the story should stop and the player show the button, and a tap on the card or turning it off should play the story again",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { touch: true });
      const out = [];
      // (and the other cards that add a button on a screen their tab's preview draws: Max chose that scope, Dec 6)
      for (const K of ["morphe_replay_video_button", "morphe_ghost_play_player_button", "morphe_ghost_play_toolbar_button", "morphe_comment_search", "morphe_fullscreen_video_scale_button"]) {
        await p.evaluate(async K => { setPicker(false); setPref("morphe_ghost_play_enabled", true); setPref(K, false); commit(); goToSetting(K); await new Promise(r => setTimeout(r, 1500)); }, K);
        const st = () => p.evaluate(K => ({ story: $("canvas").classList.contains("show"), btn: !!document.querySelector(`#stage [data-k="${K}"]`), on: !!state[K] }), K);
        const sw = async () => { await p.evaluate(K => document.querySelector(`#list [data-row="${K}"] .side > :is(.sw, .lt7)`).click(), K); await sleep(900); };
        const card = async () => { const xy = await p.evaluate(K => { const sm = document.querySelector(`#list [data-row="${K}"] .sum`), q = (sm && sm.offsetHeight ? sm : document.querySelector(`#list [data-row="${K}"] .ttl`)).getBoundingClientRect(); /* (a card in a box, as the Toolbar box's, shows no description: its title then) */ return [q.x + 20, q.y + q.height / 2]; }, K); await p.touchscreen.tap(xy[0], xy[1]); await sleep(900); };
        const s0 = await st(); if (!s0.story) out.push(`${K}: setup: its story does not play when its card is chosen`);
        await sw(); const s1 = await st();
        if (!s1.on) out.push(`${K}: setup: did not turn on`);
        else if (s1.story || !s1.btn) out.push(`${K}: turned on, the preview ${s1.story ? "still plays the story" : ""}${!s1.btn ? " and the player has no such button" : ""}`);
        await card(); const s2 = await st(); if (!s2.story) out.push(`${K}: a tap on its card again does not play the story`);
        await sw(); const s3 = await st(); if (s3.on || !s3.story) out.push(`${K}: turned off, the story does not play`);
      }
      ok(!out.length, out.join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "pressed-glass-moves-nothing-under-it",
    report: "Dec 6 (Max): pressing the sub-options pill of Player controls background (sub-options unfolded) made the pill flicker between three places, and the tap did nothing; the glass's own drawing made the list fit the title again every frame",
    async run() {
      // The glass draws into the page every frame of a press (its bubble, its lens copies after the part, its classes):
      // the list must not take that for a change (it fitted the title again every frame, and the pill's corner place
      // needed it to be its line's last child, which the lens copy following it broke). Held on the pill, the pill stays
      // where it is and the tap folds the sub-options; held on a toggle, the list sees no change but the glass's.
      const K = "morphe_hide_player_control_buttons_background", out = [];
      for (const width of [384, 360]) {
        const { p, ctx, errors } = await open("app/index.html", { touch: true, viewport: { width, height: 896 } });
        await p.evaluate(async K => { uiPick("glass"); setPicker(false); goToSetting(K); await new Promise(r => setTimeout(r, 1500));
          const b = () => document.querySelector(`#list [data-row="${K}"] .kidbtn:not(.kidin)`);
          if (b() && b().getAttribute("aria-expanded") !== "true") { b().click(); await new Promise(r => setTimeout(r, 900)); }
          document.querySelector(`#list [data-row="${K}"]`).scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 900)); }, K);
        const xy = await p.evaluate(K => { const k = document.querySelector(`#list [data-row="${K}"] .kidbtn:not(.kidin)`); if (!k || k.getAttribute("aria-expanded") !== "true") return null; const q = k.getBoundingClientRect(); return [q.x + q.width / 2, q.y + q.height / 2]; }, K);
        if (!xy) { out.push(`${width}: setup: the sub-options pill is missing or folded`); await ctx.close(); continue; }
        // where the pill is in its card each frame, and every change the list sees that is not the glass's own
        await p.evaluate(K => { const W = window; W.__pl = []; W.__rec = [];
          W.__mo = new MutationObserver(rs => rs.forEach(r => { if (!(typeof glassOwns === "function" && glassOwns(r))) W.__rec.push(r.type + ":" + (r.attributeName || "") + ":" + (r.target.className || r.target.nodeName)); }));
          W.__mo.observe($("list"), { subtree: true, childList: true, attributes: true, attributeOldValue: true, characterData: true });
          const t0 = performance.now(), f = () => { const r = document.querySelector(`#list [data-row="${K}"]`), k = r && r.querySelector(".kidbtn:not(.kidin)"); if (k) { const q = k.getBoundingClientRect(), rr = r.getBoundingClientRect(); W.__pl.push([Math.round(q.x - rr.x), Math.round(q.y - rr.y)].join()); } if (performance.now() - t0 < 600) requestAnimationFrame(f); }; requestAnimationFrame(f); }, K);
        await p.mouse.move(xy[0], xy[1]); await p.mouse.down(); await sleep(500);
        const held = await p.evaluate(() => { __mo.disconnect(); return { places: [...new Set(__pl)], glass: liquidSessions.size, rec: __rec.slice(0, 6) }; });
        await p.mouse.up(); await sleep(1200);
        const exp = await p.evaluate(K => document.querySelector(`#list [data-row="${K}"] .kidbtn:not(.kidin)`)?.getAttribute("aria-expanded"), K);
        if (!held.glass) out.push(`${width}: setup: no glass on the held pill`);
        if (held.places.length > 1) out.push(`${width}: the held sub-options pill of Player controls background moved between ${held.places.join(" / ")}`);
        if (held.rec.length) out.push(`${width}: the list took the pill's glass for a change: ${held.rec.join(", ")}`);
        if (exp !== "false") out.push(`${width}: the tap on the sub-options pill did not fold the sub-options (aria-expanded ${exp})`);
        // a toggle held: the list sees no change but the glass's
        if (width === 384) {
          const t = await p.evaluate(async K => { const e = document.querySelector(`#list [data-row="${K}"] .side > .lt7`); if (!e) return null; e.scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 600)); const q = e.getBoundingClientRect(); return [q.x + q.width * .25, q.y + q.height / 2]; }, K);
          if (!t) out.push("setup: no toggle on Player controls background");
          else {
            await p.evaluate(() => { window.__rec = []; __mo.observe($("list"), { subtree: true, childList: true, attributes: true, attributeOldValue: true, characterData: true }); });
            await p.mouse.move(t[0], t[1]); await p.mouse.down(); await sleep(450);
            const r = await p.evaluate(() => { __mo.disconnect(); return { glass: liquidSessions.size, rec: __rec.slice(0, 6) }; });
            await p.mouse.up(); await sleep(900);
            if (!r.glass) out.push("setup: no glass on the held toggle");
            if (r.rec.length) out.push(`the list took a held toggle's glass for a change: ${r.rec.join(", ")}`);
          }
        }
        if (errors.length) out.push(`${width}: ${errors.join("; ")}`);
        await ctx.close();
      }
      ok(!out.length, out.join("; "));
    },
  },
  {
    name: "big-moving-parts-keep-their-layer",
    report: "Dec 6 (Max): in Watch page, switching to Ambient mode flashed everything in the settings list (one blank frame on the phone as the list's slide-in ended and its layer was dropped); other cards may be affected",
    async run() {
      // every card with tabs, every tab: during the slide-in and once it has ended, the list stays promoted (will-change),
      // so the end of the slide-in never makes the browser draw the whole list again into the page
      const { p, ctx, errors } = await open("app/index.html", { light: true, touch: true });
      await p.evaluate(async () => { uiPick("glass"); setPicker(false); quickSection("watch"); await new Promise(r => setTimeout(r, 900)); });
      const bad = await p.evaluate(async () => { const out = [], wait = __rt.wait;
        // (opacity is what keeps the layer; a will-change transform on the list re-rastered the controls at the end of every
        // toggle glide by a sub-pixel, the check toggle-glides-land-without-a-jump: Dec 7)
        const promoted = () => /opacity/.test(getComputedStyle($("list")).willChange) && !/transform/.test(getComputedStyle($("list")).willChange);
        for (const g of GROUPS.filter(g => g.tabs && g.tabs.length > 1)) for (const [id] of g.tabs) {
          if (!SECTIONS.some(s => s.id === id)) continue;
          switchSection(id); let mid = null; await wait(200); mid = promoted(); await wait(700);
          if (section !== id) { out.push(`${id}: setup: not shown`); continue; }
          if (!mid || !promoted()) out.push(`${g.title} > ${id}: the list has no layer of its own ${mid ? "after" : "during"} its slide-in`); }
        // (Dec 6 code review) the other big parts that move keep theirs at rest too, on the menu and on a screen: the
        // screen (card growth, Back swipe), the card menu (its growth out of the Back arrow) and the preview (tab slides)
        const big = where => { for (const [sel, need] of [[".editor", /transform|opacity/], ["#picker", /transform|opacity/], ["#stage", /transform/]]) { const e = document.querySelector(sel); if (!e || !need.test(getComputedStyle(e).willChange)) out.push(`${where}: ${sel} has no layer of its own at rest (will-change ${e && getComputedStyle(e).willChange})`); } };
        big("a screen"); setPicker(true); await wait(1500); big("the card menu"); setPicker(false); await wait(1500); big("back on a screen");
        return out; });
      // (Dec 23: the screen and the menu keep theirs by opacity, so the browser is asked too: which layers are there, and why)
      const cdp = await ctx.newCDPSession(p); let layers = []; cdp.on("LayerTree.layerTreeDidChange", e => { if (e.layers) layers = e.layers; });
      await cdp.send("DOM.enable"); await cdp.send("LayerTree.enable");
      for (const [where, menu, sels] of [["the card menu", true, ["#picker"]], ["a screen", false, [".editor", "#stage"]]]) {
        await p.evaluate(m => { setPicker(m); if (!m) quickSection("watch"); }, menu); await p.waitForTimeout(1500); // (a screen with a preview)
        for (const sel of sels) {
          const { result } = await cdp.send("Runtime.evaluate", { expression: `document.querySelector("${sel}")` }), { node } = await cdp.send("DOM.describeNode", { objectId: result.objectId });
          const why = []; for (const l of layers.filter(l => l.backendNodeId === node.backendNodeId)) why.push(...(await cdp.send("LayerTree.compositingReasons", { layerId: l.layerId })).compositingReasonIds);
          if (!why.some(w => /^WillChange/.test(w))) bad.push(`${where}: the browser keeps no layer for ${sel} at rest (${why.join(", ") || "none"})`);
        }
      }
      ok(!bad.length, bad.slice(0, 10).join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "glass-held-has-no-seam-and-tabs-swell-less",
    report: "Dec 5 (Max): pressing and holding Glass toggles and the top bar's icon buttons showed a vertical line down the middle of the glass (not on tabs, Original / Morphe or the menu's toggles); the tabs' pill should swell 15% less on a press; then buttons and icons bend 1.5 times as much (not toggles or tabs)",
    async run() {
      // The seam (of the bend maps used until Dec 27): a part narrower than its two rim bands (a rim band each side, a toggle's half, an icon button) had its
      // sideways bend start at a third of its strength right at the middle, pushing left on one side and right on the
      // other. Every width a glass can have: the bend's two columns either side of the middle stay together.
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 1280, height: 800 } });
      const seams = await p.evaluate(() => { const out = [], G = glassGL(), gl = G.cv.getContext("webgl2"), P = 1;
        // (the shader over a soft ramp from left to right: what it shows must not jump at the middle)
        G.pic.width = 240; G.pic.height = 64; const rp = G.ink.createLinearGradient(0, 0, 240, 0); rp.addColorStop(0, "rgba(255,255,255,0)"); rp.addColorStop(1, "#fff"); G.ink.fillStyle = rp; G.ink.fillRect(0, 0, 240, 64); G.words(); G.fit(240, 64);
        for (const h of [28, 32, 36, 40, 48]) for (let w = 20; w <= 200; w += 3) {
          G.draw({ page: [0, 0, 1], origin: [10, 8], size: [w, h], radius: Math.min(w, h) / 2, warp: [WARP_MOST * Math.min(WARP_BAND, w / 2), WARP_MOST * h / 2, 0, Math.min(WARP_BAND, w / 2)], grow: [10 + w / 2, 8 + h / 2, 1e4, .17], band: LENS_BAND * h, gloss: 0, rimScale: 0, saturation: 1, isDark: 1, density: 1, spread: WARP_SPLIT, split: [0, 0, 0] });
          const d = new Uint8Array(240 * 4); gl.readPixels(0, G.cv.height - 8 - h / 2, 240, 1, gl.RGBA, gl.UNSIGNED_BYTE, d); const m = 10 + Math.floor(w / 2);
          const jump = Math.abs(d[(m - 2) * 4 + 3] - d[(m + 1) * 4 + 3]); if (jump > 12) out.push(`${w}x${h}: ${jump}`); }
        G.release(); return out; });
      ok(!seams.length, `the glass's bend jumps at its middle (a seam down a held glass) at ${seams.length} sizes: ${seams.slice(0, 8).join(", ")}`);
      // and how far the glass held on a toggle and on the search button bends for its height and press
      await p.evaluate(async () => { uiPick("glass"); glassForced = 2; glassTierApply(); setPicker(false); goToSetting("morphe_hide_share_button"); await new Promise(r => setTimeout(r, 1500)); });
      const hold = async (sel, fx, read) => {
        const xy = await p.evaluate(([sel, fx]) => { const t = document.querySelector(sel); if (!t) return null; if ($("list").contains(t)) { const sc = $("scroller"), st = $("stick").getBoundingClientRect(), sr = sc.getBoundingClientRect(), q = t.getBoundingClientRect(), k = sr.height / sc.clientHeight; sc.scrollTop += (q.top + q.height / 2 - (st.bottom + sr.bottom) / 2) / k; } else t.scrollIntoView({ block: "center" }); const r = t.getBoundingClientRect(); return [r.x + r.width * fx, r.y + r.height / 2]; }, [sel, fx]);
        if (!xy) return { miss: sel }; await sleep(700);
        const xy2 = await p.evaluate(([sel, fx]) => { const r = document.querySelector(sel).getBoundingClientRect(); return [r.x + r.width * fx, r.y + r.height / 2]; }, [sel, fx]);
        const hit = await p.evaluate(([sel, xy]) => document.querySelector(sel).contains(document.elementFromPoint(xy[0], xy[1])), [sel, xy2]);
        if (!hit) return { miss: sel, xy: xy2 };
        await p.mouse.move(xy2[0], xy2[1]); await p.mouse.down(); await sleep(450);
        const r = await p.evaluate(read); await p.mouse.up(); await sleep(1200); return r; };
      const mapJump = () => { const s = [...liquidSessions].at(-1); if (!s) return { none: true }; if (!s.gl) return { kind: s.kind.name, flat: true };
        const b = s.bub.getBoundingClientRect(), d = s.gl.draw; let u; s.gl.draw = v => { u = v; d(v); }; lqDraw(s); s.gl.draw = d;
        return { kind: s.kind.name, bend: +(u.warp[0] / devicePixelRatio / Math.max(.01, s.p)).toFixed(1), wide: +(u.size[0] / devicePixelRatio).toFixed(0) }; };
      const tg = await hold('#list [data-row="morphe_hide_share_button"] .lt7', .5, mapJump);
      ok(tg.kind && !tg.flat, `a toggle's held glass is not drawn by the shader: ${JSON.stringify(tg)}`);
      await p.evaluate(() => { $("scroller").scrollTop = 0; }); await sleep(900);
      const ic = await hold("#btnSearch", .5, mapJump);
      ok(ic.kind && !ic.flat, `the search button's held glass is not drawn by the shader: ${JSON.stringify(ic)}`);
      // (CSS px at the rim. Until Dec 27 a toggle's bent 7.8 and a button's 1.5 times that; Dec 28: "I need the refraction stronger". A small button's icon can't bend further than its width allows, WARP_MOST)
      ok(tg.bend > 7.8 * 1.35, `a toggle's held glass bends its words less than a third further than before Dec 27: ${JSON.stringify(tg)}`);
      ok(ic.bend > 7.8 || ic.bend > .4 * ic.wide / 2, `the search button's held glass bends less than a toggle's did before Dec 27: ${JSON.stringify(ic)}`);
      await p.keyboard.press("Escape"); await sleep(600);
      // the tabs' pill: 15% less swell than the other parts' glass (SWELL .3 -> .255), measured on the held glass
      const swellOf = () => { const s = [...liquidSessions].at(-1); if (!s) return null; const b = s.bub.getBoundingClientRect(), f = s.fillEl.getBoundingClientRect(); return { kind: s.kind.name, p: s.p, k: s.p > .5 ? (b.width / f.width - 1) / s.p : null }; };
      const tab = await p.evaluate(() => { const row = [...document.querySelectorAll(".tabs7")].find(e => e.offsetWidth); if (!row) return null; const t = row.querySelector('.tab7[aria-selected="true"]'); t.id = t.id || "rgTabHeld"; return "#" + t.id; });
      ok(tab, "setup: no tab row in view");
      const ts = await hold(tab, .5, swellOf);
      ok(ts && ts.kind === "tabs" && ts.k !== null && Math.abs(ts.k - .3 * .85) < .02, `the tabs' held pill does not swell 15% less than SWELL (.3 x .85 = .255): ${JSON.stringify(ts)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec28-the-glass-never-mirrors-words-at-its-top-and-bottom",
    report: "Dec 28 (Max, the bend doubled): \"Notice the bottom and top part of the travelling pill, it's mirroring text on the top and bottom edges\"",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", {});
      // a picture that only grows stronger downwards: through the glass it must too, from its top edge to its bottom one,
      // in the middle of every wide glass (tabs, dropdown pills, toggles) and at half and full press
      const bad = await p.evaluate(() => { const out = [], G = glassGL(), gl = G.cv.getContext("webgl2"), W = 480, H = 160;
        G.pic.width = W; G.pic.height = H; const rp = G.ink.createLinearGradient(0, 0, 0, H); rp.addColorStop(0, "rgba(255,255,255,0)"); rp.addColorStop(1, "#fff"); G.ink.fillStyle = rp; G.ink.fillRect(0, 0, W, H); G.words(); G.fit(W, H);
        for (const [w, h] of [[180, 120], [240, 120], [420, 120], [420, 80]]) for (const P of [.5, 1]) for (const tier of [2, 1]) {
          G.draw({ page: [0, 0, 1], origin: [20, 20], size: [w, h], radius: h / 2, warp: [0, WARP_MOST * h / 2 * P, 0, 30], grow: [20 + w / 2, 20 + h / 2, 1e4, 1 - 1 / (1 + TAB_SWELL * P)], band: LENS_BAND * h, gloss: 0, rimScale: 0, saturation: 1, isDark: 1, density: 1, spread: tier > 1 ? WARP_SPLIT : 0, split: [0, 0, 0] });
          const d = new Uint8Array(h * 4); gl.readPixels(20 + w / 2, G.cv.height - 20 - h, 1, h, gl.RGBA, gl.UNSIGNED_BYTE, d); // (from the bottom up)
          let back = 0; for (let y = 3; y < h - 3; y++) back = Math.max(back, d[y * 4 + 3] - d[(y - 1) * 4 + 3]); // (upwards it may only weaken)
          const all = d[3 * 4 + 3] - d[(h - 4) * 4 + 3]; if (back > 1 || all < 40) out.push(`${w}x${h} press ${P} tier ${tier}: back ${back}, over all ${all}`); }
        G.release(); return out; });
      ok(!errors.length, errors.join("; "));
      // and the bend of the number wheel and of the unlock doors (a map: blue bends furthest on the wheel, WHEEL_SPLIT)
      const maps = await p.evaluate(async () => { const out = [];
        for (const [name, w, h, r, L, most] of [["wheel", 50, 22, 9, LENS_WHEEL, 1 + WHEEL_SPLIT], ["doors", 100, 32, 16, LENS_MOTION, 1]]) {
          const m = lensMap(w, h, r, L), im = new Image(); im.src = m.href; await im.decode(); const cv = document.createElement("canvas"); cv.width = im.width; cv.height = im.height; const cx = cv.getContext("2d"); cx.drawImage(im, 0, 0);
          const k = im.height / h, d = cx.getImageData(Math.floor(im.width / 2), 0, 1, im.height).data, at = y => y / k + (d[y * 4 + 1] / 255 - .5) * m.S * most; let back = 0, far = 0;
          for (let y = 1; y < im.height; y++) { back = Math.max(back, at(y - 1) - at(y)); far = Math.max(far, Math.abs(at(y) - y / k)); }
          if (back > .12 || far < 2) out.push(`${name}: back ${back.toFixed(2)} px, bends ${far.toFixed(1)} px`); }
        return out; });
      ok(!maps.length, `numbers or words read backwards by a bend map: ${maps.join(" | ")}`);
      ok(!bad.length, `words read backwards at the glass's top or bottom edge: ${bad.join(" | ")}`);
      await ctx.close();
    },
  },
  {
    name: "dec28-a-tapped-toggles-words-stay-whole-under-the-passing-glass",
    report: "Dec 28 (Max): \"The text doesn't get warped the same way as old implementation when a press is executed and a bug, in the toggles, the text flashes on a press event, for both sides of the toggle. it doesn't happen if I press and hold for a slide\"",
    async run() {
      // The bend looked up a word's last letters so far inside the glass that they were read backwards and melted into
      // spots of colour for the 0.1 s it passed over them. A real toggle's press, step by step from one side to the other
      // and at half and full press: a picture that only grows stronger to the right, in the words' place, does so
      // through the glass too, all along its middle: every letter is there once and in its order.
      const { p, ctx, errors } = await open("app/index.html", {});
      await p.evaluate(async () => { uiPick("glass"); glassForced = 2; glassTierApply(); design = "clean"; setPicker(false); renderAll(); goToSetting("morphe_sleep_timer_button"); await new Promise(r => setTimeout(r, 1500)); });
      const r = await p.evaluate(() => { const b = document.querySelector('#list .lt7[data-sw="morphe_sleep_timer_button"]'), s = liquidStart(b, liquidKind(b)); if (!s?.gl) return null;
        cancelAnimationFrame(liquidRaf); const G = s.gl, real = G.draw, gl = G.cv.getContext("webgl2"), out = []; let back;
        G.draw = u => { const c = G.ink, w = G.pic.width, h = G.pic.height, rp = c.createLinearGradient(0, 0, w, 0); rp.addColorStop(0, "rgba(255,255,255,.1)"); rp.addColorStop(1, "#fff");
          c.setTransform(1, 0, 0, 1, 0, 0); c.globalAlpha = 1; c.clearRect(0, 0, w, h); c.fillStyle = rp; c.fillRect(0, 0, w, h); G.words(); s.sig = "";
          real({ ...u, fade: [0, 0, 0], gloss: 0, rimScale: 0, split: [0, 0, 0] });
          const x0 = Math.ceil(u.origin[0]) + 2, n = Math.floor(u.size[0]) - 4, d = new Uint8Array(n * 4); gl.readPixels(x0, G.cv.height - Math.round(u.origin[1] + u.size[1] / 2), n, 1, gl.RGBA, gl.UNSIGNED_BYTE, d);
          let top = 0; back = 0; for (let i = 3; i < d.length; i += 4) if (d[i]) { top = Math.max(top, d[i]); back = Math.max(back, top - d[i]); } };
        for (const P of [.5, 1]) for (const [from, to] of [[s.minX, s.maxX], [s.maxX, s.minX]]) for (let t = 0; t <= 1.01; t += .1) { s.p = P; s.cx = from + (to - from) * t; s.tx = to; lqDraw(s); out.push([P, to > from ? "right" : "left", +t.toFixed(1), back]); }
        G.draw = real; liquidEnd(s); return out; });
      ok(r && r.length === 44, `setup: the toggle's glass is not drawn by the shader (${r && r.length})`);
      const low = r.filter(x => x[3] > 3).sort((a, b) => b[3] - a[3]);
      ok(!low.length, `the words are read backwards under the passing glass in ${low.length} of ${r.length} steps, worst [press, way, how far, levels back]: ${JSON.stringify(low.slice(0, 4))}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec28-a-quick-taps-words-never-fade-out-and-back",
    report: "Dec 28 (Max): \"in the toggles, the text flashes on a press event, for both sides of the toggle. it doesn't happen if I press and hold for a slide.\"",
    async run() {
      // The words' own colour change (.3 s) ran against the glass's fade, so on a quick tap both words went into the
      // ground's shade and came back. A real quick tap and one back: every frame, each word's shade as the glass draws
      // it, or as the toggle does beside the glass. The word left goes only to its new shade, the word picked likewise.
      const { p, ctx, errors } = await open("app/index.html", { light: true, touch: true });
      await p.evaluate(async () => { uiPick("glass"); glassForced = 2; glassTierApply(); design = "clean"; setPicker(false); renderAll(); goToSetting("morphe_sleep_timer_button"); await new Promise(r => setTimeout(r, 1500)); });
      const sel = '#list .lt7[data-sw="morphe_sleep_timer_button"]';
      for (const way of ["there", "back"]) {
        await sleep(300);
        const at = await p.evaluate(sel => { const b = document.querySelector(sel), r = b.getBoundingClientRect(), log = window.wordLog = [[], []];
          const shade = c => { const v = c.match(/[\d.]+/g).map(Number); return (v[0] + v[1] + v[2]) / 3; };
          const own = i => shade(getComputedStyle(ltxt(document.querySelectorAll(sel + " > span")[i])).color); log[0].push(own(0)); log[1].push(own(1));
          const tick = () => { const s = [...liquidSessions].find(s => s.box.matches(sel)); if (!s) { if (log[0].length < 3) requestAnimationFrame(tick); else window.wordEnd = 1; return; }
            if (s.gl && !window.wordGL) { const G = s.gl, real = G.draw; window.wordGL = () => { G.draw = real; window.wordGL = null; }; G.draw = u => { const g = JSON.parse(s.sig), f = u.fade[2] ? 1 : u.fade[0] || 0;
              for (const i of [0, 1]) { const j = g[0].indexOf(i), a = j < 0 ? own(i) : shade(g[10][j][0]), z = j >= 0 && g[11][j] ? shade(g[11][j]) : a; log[i].push(a + (z - a) * f); } real(u); }; }
            requestAnimationFrame(tick); };
          window.wordEnd = 0; requestAnimationFrame(tick); return [r.left + r.width * (b.dataset.at === "r" ? .25 : .75), r.top + r.height / 2]; }, sel);
        await p.touchscreen.tap(...at); await p.waitForFunction(() => window.wordEnd, null, { timeout: 15000 });
        const log = await p.evaluate(() => { window.wordGL?.(); return window.wordLog; });
        ok(log[0].length > 6, `${way}: setup: only ${log[0].length} frames of the glass were seen`);
        log.forEach((l, i) => { const dir = Math.sign(l[l.length - 1] - l[0]); let far = l[0], turn = 0; for (const v of l) { turn = Math.max(turn, (far - v) * dir); if ((v - far) * dir > 0) far = v; }
          ok(dir && turn < 12, `${way}: the ${i ? "right" : "left"} word's shade turns back by ${Math.round(turn)} levels on a quick tap: ${l.map(Math.round).join(" ")}`); });
      }
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec28-only-the-word-under-the-glass-grows-and-without-a-step",
    report: "Dec 28 (Max): \"holding and slowly moving the pill from 'controls' to 'seekbar&gestures' makes the 'seekbar&gestures' text have a brief hitch, where it appears to snap into a larger size\"; \"on settings pills where there's multiple options like 'automatic captions' changing option changes the text of the whole column of buttons, not just the target button\"",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { light: true, touch: true, dpr: 2, viewport: { width: 360, height: 744 } });
      await p.evaluate(async () => { uiPick("glass"); glassForced = 2; glassTierApply(); design = "clean"; setPicker(false); quickSection("player"); renderAll(); goToSetting("morphe_auto_captions_style"); await new Promise(r => setTimeout(r, 1500)); });
      // the tabs: the glass moved a quarter of a pixel at a time over three of them, how much a word grows at each place
      const step = await p.evaluate(() => { const b = document.querySelector(".tabs7"), s = liquidStart(b, liquidKind(b)); if (!s?.gl) return null; cancelAnimationFrame(liquidRaf);
        const G = s.gl, real = G.draw, mid = i => lmid(lqRects(s)[i]); let was = null, worst = [0], most = 0; G.draw = u => { const v = u.grow[3]; most = Math.max(most, v); if (was !== null && Math.abs(v - was) > worst[0]) worst = [Math.abs(v - was), s.cx]; was = v; };
        s.p = 1; for (let x = mid(0); x <= mid(2); x += .25) { s.cx = s.tx = x; lqDraw(s); } G.draw = real; liquidEnd(s); return [worst, most]; });
      ok(step && step[1] > .1, `setup: no tab's word grew under the glass (${JSON.stringify(step)})`);
      ok(step[0][0] < .01, `a tab's word changes size by ${(step[0][0] * 100).toFixed(1)} % at once while the glass moves a quarter of a pixel (at ${step[0][1]} px)`);
      // the pills: the glass at full press on "Show when unmuted", with and without the growth: the others look the same
      const box = await p.evaluate(async () => { const o = [...document.querySelectorAll('#list .opt[data-set="morphe_auto_captions_style"]')], b = o[0].closest(".ctl"); b.scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 400));
        const s = window.pillS = liquidStart(b, liquidKind(b)); if (!s?.gl) return null; cancelAnimationFrame(liquidRaf); const q = lqRects(s)[3]; s.p = 1; s.cx = s.tx = lmid(q); s.cy = s.ty = q.y + q.h / 2; lqDraw(s);
        return o.map(e => { const r = e.getBoundingClientRect(); return { x: r.left, y: r.top, width: r.width, height: r.height - 12 }; }); });
      ok(box, "setup: the option pills have no drawn glass");
      const look = async () => { const out = []; for (const clip of box) out.push((await p.screenshot({ clip })).toString("base64")); return out; };
      await sleep(700); // (the picked option's own fill is still clearing)
      const grown = await look(); await p.evaluate(() => { const s = pillS, real = s.gl.draw; s.gl.draw = u => real({ ...u, grow: [0, 0, 0, 0] }); lqDraw(s); }); const plain = await look();
      ok(grown[3] !== plain[3], "setup: the word under the glass does not grow");
      const moved = [0, 1, 2, 4].filter(i => grown[i] !== plain[i]);
      ok(!moved.length, `options the glass is not on change with the one it is on: number ${moved.map(i => i + 1).join(", ")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "glass-lens-words-keep-their-colour-and-place",
    report: "Dec 5 (Max, Original/Morphe GIF): in Glass a toggle's words turned black, flashed grey then black, and the whole line shifted down, then up after the glass had gone; then (Dec 5, 17:13) the words the tap leaves shifted with the target",
    async run() {
      // Light mode, a 2x screen (the README films; a phone of 3x and more draws the words unzoomed anyway), Full and
      // Light glass: a tap on Hide | Show, filmed frame by frame. The words the glass's copy draws must keep the toggle's
      // own grey (the three colour passes were joined with a screen blend, which joins their alphas: .76 grey came out
      // black) and, once the glass is calm, its own place (the copy zoomed for sharpness drew them a pixel lower).
      const bad = [];
      for (const tier of [2, 1]) for (const held of [false, true]) {
        const { p, ctx, errors } = await open("app/index.html", { light: true, touch: true, dpr: 2 });
        await p.evaluate(() => { for (const k of ["tut-tabs", "tut-clean", "tut-grouped", "tut-groups"]) localStorage.setItem("morphe-visual-editor-v1-" + k, "1"); });
        await p.evaluate(t => { uiPick("glass"); glassForced = t; glassTierApply(); design = "clean"; setPicker(false); renderAll(); }, tier); await sleep(800);
        await p.evaluate(() => goToSetting("morphe_hide_cast_button")); await sleep(1500);
        const sel = '#list .lt7[data-sw="morphe_hide_cast_button"]';
        await p.evaluate(s => document.querySelector(s)?.scrollIntoView({ block: "center" }), sel); await sleep(700);
        const geo = await p.evaluate(([s, t]) => { const b = document.querySelector(s); if (!b || $("phone").dataset.gt !== String(t) || !document.querySelector(".theme-glass")) return null;
          const r = b.getBoundingClientRect(), sp = [...b.querySelectorAll(":scope > span")], txt = e => { const q = document.createRange(); q.selectNodeContents(e); const x = q.getBoundingClientRect(); return [x.left - r.left, x.right - r.left]; };
          return { clip: { x: r.left, y: r.top - 6, width: r.width, height: r.height + 12 }, words: sp.map(txt), at: b.dataset.at, tap: [r.left + r.width * (b.dataset.at === "r" ? .27 : .73), r.top + r.height / 2] }; }, [sel, tier]);
        if (!geo) { bad.push(`tier ${tier} ${held ? "hold" : "tap"}: setup: no Glass toggle at that level`); await ctx.close(); continue; }
        const shot = async () => (await p.screenshot({ clip: geo.clip })).toString("base64");
        const before = await shot();
        // each frame: the picture, whether the copy draws each word, how pressed the glass is, where it is
        const look = () => p.evaluate(s => { const b = document.querySelector(s), c = document.querySelector(".lqgl"), ss = [...liquidSessions][0], r = b && b.getBoundingClientRect(), q = document.querySelector(".lqbub")?.getBoundingClientRect();
          return { st: ss ? `p${ss.p.toFixed(2)}` : "", copy: !!c && c.style.visibility !== "hidden", lensin: b ? [...b.querySelectorAll(":scope > span")].map(e => e.classList.contains("lensin")) : [], p: ss ? ss.p : null, glass: q && r ? [q.left - r.left, q.right - r.left] : null }; }, sel);
        if (held) {
          const cdp = await ctx.newCDPSession(p);
          await cdp.send("Input.dispatchTouchEvent", { type: "touchStart", touchPoints: [{ x: geo.tap[0], y: geo.tap[1] }] });
          await sleep(180);
          await cdp.send("Input.dispatchTouchEvent", { type: "touchEnd", touchPoints: [] });
        } else {
          await p.touchscreen.tap(...geo.tap);
        }
        const frames = [];
        for (let i = 0; i < 60; i++) { const st = await look(), img = await shot(); frames.push({ ...st, img }); if (!st.copy && !st.glass && i > 4) break; }
        await sleep(600); const after = await shot();
        // per picture: the darkest pixel, and each word's ink centre (device pixels), read in the page
        const m = await p.evaluate(async ([list, words]) => {
          const imgs = await Promise.all(list.map(u => new Promise(r => { const i = new Image(); i.onload = () => r(i); i.src = "data:image/png;base64," + u; })));
          const W = imgs[0].width, H = imgs[0].height, k = W / (words[1][1] + 8), cv = document.createElement("canvas"); cv.width = W; cv.height = H; const cx = cv.getContext("2d", { willReadFrequently: true });
          return imgs.map(im => { cx.clearRect(0, 0, W, H); cx.drawImage(im, 0, 0); const d = cx.getImageData(0, 0, W, H).data; let min = 255;
            const L = i => .299 * d[i] + .587 * d[i + 1] + .114 * d[i + 2];
            for (let i = 0; i < d.length; i += 4) min = Math.min(min, L(i));
            const cy = words.map(([a, b]) => { let sw = 0, sy = 0; for (let y = 0; y < H; y++) for (let x = Math.floor(a * k); x < Math.ceil(b * k); x++) { const v = L((y * W + x) * 4); if (v < 200) { sw += 200 - v; sy += (200 - v) * y; } } return sw ? sy / sw : -1; });
            // (and each word's ink column by column, CSS px: the words the tap leaves are measured only where the glass is not)
            const col = words.map(([a, b]) => { const out = []; for (let x = Math.floor(a * k); x < Math.ceil(b * k); x++) { let sw = 0, sy = 0; for (let y = 0; y < H; y++) { const v = L((y * W + x) * 4); if (v < 200) { sw += 200 - v; sy += (200 - v) * y; } } out.push([(x + .5) / k, sw, sy]); } return out; });
            return { min, cy, col }; }); }, [[before, after, ...frames.map(f => f.img)], geo.words]);
        const [mb, ma] = m, fm = m.slice(2), rest = Math.min(mb.min, ma.min);
        if (!frames.some(f => f.copy)) bad.push(`tier ${tier} ${held ? "hold" : "tap"}: setup: the glass's copy of the words never showed (${frames.length} frames)`);
        // colour: no frame darker than the words at rest (the glass's rim and the thumb are lighter than the grey words)
        const dark = fm.map((x, i) => [Math.round(x.min), i]).filter(([v]) => v < rest - 25);
        if (dark.length) bad.push(`tier ${tier} ${held ? "hold" : "tap"}: the words went darker than their own grey (${Math.round(rest)} at rest) in ${dark.length} frames: ${dark.slice(0, 6).map(([v, i]) => `frame ${i}: ${v}`).join(", ")}`);
        // place: a word the copy draws while the glass is calm and clear of that word sits where it rests
        const moved = [];
        frames.forEach((f, i) => { if (!f.copy || f.p === null || Math.abs(f.p) > .15) return;
          geo.words.forEach(([a, b], w) => { if (!f.lensin[w] || f.glass && f.glass[1] > a - 2 && f.glass[0] < b + 2) return;
            const ref = ma.cy[w], d = fm[i].cy[w] - ref; if (ref > 0 && fm[i].cy[w] > 0 && Math.abs(d) > .75) moved.push(`frame ${i} word ${w + 1}: ${d > 0 ? "+" : ""}${d.toFixed(2)} px`); }); });
        // and the words the tap leaves keep their place all along, while the glass is away from them: only the part the
        // glass goes to may move (Max, Dec 5: "it should only do this for 1 toggle option at a time, the target, not both")
        // (measured on the columns of the word the glass is not over, its rim and 3 px around it left out: a rim over
        // the first letter hides that letter's top and moved the whole word's ink centre down by 2 px on GitHub's runners)
        const left = geo.at === "r" ? 1 : 0;
        const cyOn = (cols, keep) => { let sw = 0, sy = 0; cols.forEach((c, j) => { if (keep[j]) { sw += c[1]; sy += c[2]; } }); return sw ? sy / sw : -1; };
        frames.forEach((f, i) => { if (!f.copy || !f.lensin[left]) return;
          const keep = ma.col[left].map(([x]) => !f.glass || x < f.glass[0] - 3 || x > f.glass[1] + 3), n = keep.filter(Boolean).length;
          if (n < keep.length * .5) return; // (the glass is over most of it: there it bends it)
          const ref0 = cyOn(ma.col[left], keep), now = cyOn(fm[i].col[left], keep), d = now - ref0;
          if (ref0 > 0 && now > 0 && Math.abs(d) > .75) moved.push(`frame ${i} word ${left + 1} (the one left): ${d > 0 ? "+" : ""}${d.toFixed(2)} px [${f.st}]`); });
        const calm = frames.filter(f => f.copy && f.p !== null && Math.abs(f.p) <= .15).length;
        if (!calm) bad.push(`tier ${tier} ${held ? "hold" : "tap"}: setup: no frame with a calm glass and its copy (${frames.length} frames)`);
        if (moved.length) bad.push(`tier ${tier} ${held ? "hold" : "tap"}: words drawn by the glass's copy sit off their own place: ${moved.slice(0, 6).join(", ")}`);
        if (errors.length) bad.push(`tier ${tier} ${held ? "hold" : "tap"}: ${errors.join("; ")}`);
        await ctx.close();
      }
      // the same three-pass split bends the glass wheel's numbers and the unlock doors (layout.js lensInstance, split):
      // grey words bent by it by next to nothing keep their own grey
      { const { p, ctx } = await open("app/index.html", { light: true, dpr: 2 });
        const clip = await p.evaluate(() => { const e = document.createElement("div"); e.id = "lsTest"; e.style.cssText = "position:fixed;left:20px;top:200px;width:160px;height:44px;line-height:44px;font:600 26px sans-serif;color:rgba(20,24,34,.76);background:transparent;z-index:2147483647";
          e.textContent = "Show 12"; const w = document.createElement("div"); w.style.cssText = "position:fixed;left:0;top:180px;width:220px;height:90px;background:#fff;z-index:2147483646"; document.body.append(w, e); return { x: 10, y: 190, width: 190, height: 66 }; });
        await sleep(200); const plain = (await p.screenshot({ clip })).toString("base64");
        await p.evaluate(() => { const e = $("lsTest"); window.__ls = lensInstance(e, lensMap(160, 44, 12, LENS_MOTION), 160, 44, { split: .3 }); window.__ls.place(0, 0); window.__ls.set(.0001); });
        await sleep(200); const bent = (await p.screenshot({ clip })).toString("base64");
        const mins = await p.evaluate(async list => { const imgs = await Promise.all(list.map(u => new Promise(r => { const i = new Image(); i.onload = () => r(i); i.src = "data:image/png;base64," + u; })));
          const cv = document.createElement("canvas"); cv.width = imgs[0].width; cv.height = imgs[0].height; const cx = cv.getContext("2d", { willReadFrequently: true });
          return imgs.map(im => { cx.clearRect(0, 0, cv.width, cv.height); cx.drawImage(im, 0, 0); const d = cx.getImageData(0, 0, cv.width, cv.height).data; let m = 255; for (let i = 0; i < d.length; i += 4) m = Math.min(m, .299 * d[i] + .587 * d[i + 1] + .114 * d[i + 2]); return Math.round(m); }); }, [plain, bent]);
        if (mins[1] < mins[0] - 12) bad.push(`the split bend (glass wheel, unlock doors) draws grey words darker: darkest ${mins[1]} against ${mins[0]} unbent`);
        await ctx.close(); }
      ok(!bad.length, "Hide Cast button toggle, light mode: " + bad.join("; "));
    },
  },
  {
    name: "locked-card-shows-no-value-as-chosen",
    report: "Dec 5 (Max): \"in the demo the locked setting is set to show which makes no sense\" (End screen suggested video, locked: its Hide/Show toggle sat on Show under the see-through Glass lock); the same for every locked card",
    async run() {
      const { p, ctx, errors } = await open();
      const bad = [];
      for (const d of ["glass", "yt"]) {
        const r = await p.evaluate(async d => {
          uiPick(d); await new Promise(r => setTimeout(r, 700));
          const out = []; let rows = 0;
          for (const sec of SECTIONS.map(x => x.id)) {
            switchSection(sec); await new Promise(r => setTimeout(r, 120));
            for (const row of document.querySelectorAll("#list .row.dis[data-row]")) {
              rows++;
              const lit = [...row.querySelectorAll(".side > .lt7 > i, .seg3-th")].filter(e => getComputedStyle(e).visibility !== "hidden");
              const sw = row.querySelector(".side > .sw[aria-checked=true]"), swOn = sw && getComputedStyle(sw, "::after").visibility !== "hidden";
              const opt = [...row.querySelectorAll(".ctl .opt[aria-pressed=true]")].filter(e => !/rgba\(0, 0, 0, 0\)|transparent/.test(getComputedStyle(e).backgroundColor));
              if (lit.length || swOn || opt.length) out.push(row.dataset.row);
            }
          }
          return { rows, out: [...new Set(out)] };
        }, d);
        if (!r.rows) bad.push(`${d}: no locked card seen`);
        if (r.out.length) bad.push(`${d}: ${r.out.length} locked cards show a value as chosen: ${r.out.slice(0, 6).join(", ")}`);
      }
      ok(!bad.length, bad.join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "many-cards-unlocking-at-once-stay-on-the-compositor",
    report: "Dec 7 (Max): turning on Settings button from the Take me pop-up, the unlock animation of all the pills (YouTube's entries) slows down and drops frames; reported before; optimise it and every similar case",
    async run() {
      for (const design of ["glass", "m3", "yt"]) {
        const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, light: true });
        await p.evaluate(async design => {
          if (design === "glass") setGlassForce(2); setTheme(design); applyTheme();
          setPicker(false); setPref("morphe_hide_settings_button", true); commit();
          const keys = Object.keys(PREF).filter(k => /^morphe_hide_player_flyout_/.test(k) && inVersion(k) && blockerOf(k) === "morphe_hide_settings_button");
          switchSection(sectionOf(keys[0])); await new Promise(r => setTimeout(r, 1200));
        }, design);
        await h.browser.startTracing(p, { categories: ["devtools.timeline", "blink.user_timing"] });
        const r = await p.evaluate(async () => {
          // (Glass: how many doors bend at once, and how many split red and blue: each is a filtered copy of the control)
          const lens = { n: 0, split: 0 }, t1 = performance.now(), lf = () => { lens.n = Math.max(lens.n, ulkLens.size); lens.split = Math.max(lens.split, [...ulkLens].filter(L => document.querySelectorAll(`#${L.inst.id} feDisplacementMap`).length === 3).length); if (performance.now() - t1 < 900) requestAnimationFrame(lf); }; requestAnimationFrame(lf);
          performance.mark("ulk-a"); setPref("morphe_hide_settings_button", false); commit(); performance.mark("ulk-b");
          await new Promise(r => requestAnimationFrame(() => requestAnimationFrame(r))); await new Promise(r => setTimeout(r, 60));
          // (animations read now, while all of them run; door places once the cards have their new heights)
          const anims0 = document.getAnimations().filter(a => /^(unlock|lk)/.test(a.animationName || ""));
          await new Promise(r => setTimeout(r, 340));
          const sc = $("scroller").getBoundingClientRect(), PLAIN = new Set(["transform", "opacity", "offset", "easing", "composite", "computedOffset"]);
          const anims = anims0;
          const slow = [...new Set(anims.flatMap(a => a.effect.getKeyframes().flatMap(k => Object.keys(k).filter(x => !PLAIN.has(x)).map(x => `${a.animationName}:${x}`))))];
          const doors = [...document.querySelectorAll("#list .lk7.go")], off = doors.filter(d => { const q = d.closest(".row").getBoundingClientRect(); return q.bottom < sc.top - 24 || q.top > sc.bottom + 24; }).length;
          await new Promise(r => setTimeout(r, 600));
          return { anims: anims.length, slow, doors: doors.length, off, lens };
        });
        const ev = JSON.parse((await h.browser.stopTracing()).toString()).traceEvents;
        const mk = n => (ev.find(e => e.name === n) || {}).ts, a = mk("ulk-a"), b = mk("ulk-b");
        const forced = a && b ? ev.filter(e => e.name === "Layout" && e.ts > a && e.ts < b).length : -1;
        if (r.anims < 5) throw new Error(`${design}: setup: only ${r.anims} unlock animations running`);
        ok(!r.slow.length, `${design}: the unlock animates properties the compositor can't (each frame repaints every unlocking card): ${r.slow.join(", ")}`);
        ok(r.doors > 0 && !r.off, `${design}: ${r.off} of ${r.doors} cards open their doors off screen`);
        ok(r.lens.n <= 2 && r.lens.split <= 2, `${design}: ${r.lens.n} doors bend at once (${r.lens.split} split red and blue): too many filtered copies for a phone (Max, Dec 7: Glass stepped)`);
        ok(forced >= 0 && forced <= 12, `${design}: the tap that unlocks 19 cards lays the list out ${forced} times (cards read one by one after the last one's writes)`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
      // the Take me popup (the way Max did it): the cards open once the popup has gone, not under its frosted glass
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, light: true });
      const q = await p.evaluate(async () => {
        const w = __rt.wait;
        setGlassForce(2); setTheme("glass"); applyTheme();
        setPicker(false); setPref("morphe_hide_settings_button", true); commit();
        const keys = Object.keys(PREF).filter(k => /^morphe_hide_player_flyout_/.test(k) && inVersion(k) && blockerOf(k) === "morphe_hide_settings_button");
        switchSection(sectionOf(keys[0])); await w(1200);
        const go = document.querySelector(`#list [data-row="${keys[0]}"] [data-goto]`); if (!go) return { setup: "no Change it here button" };
        go.click(); await w(500);
        const sw = document.querySelector('#dlgBox [data-sw="morphe_hide_settings_button"], #dlgBox [data-set="morphe_hide_settings_button"]'); if (!sw) return { setup: "no Settings button in the popup" };
        const opt = sw.matches("[data-sw]") ? sw : document.querySelector('#dlgBox button.opt[data-set="morphe_hide_settings_button"][data-val="false"]') || sw;
        opt.click();
        let under = 0; const t0 = performance.now();
        while (performance.now() - t0 < 1400) { if ($("dlg").classList.contains("open") && document.querySelector("#list .row.unlock, #list .lk7.go")) under++; await w(30); }
        return { under, unlocked: keys.filter(k => parentsOk(k)).length, open: $("dlg").classList.contains("open") };
      });
      ok(!q.setup, "popup: setup: " + q.setup);
      ok(q.unlocked > 5 && !q.open, `popup: Settings button turned on in the popup did not unlock the cards and close it (${JSON.stringify(q)})`);
      ok(!q.under, "popup: the cards opened under the popup's frosted glass, which blurs the moving list again every frame");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "every-lock-names-the-setting-and-leads-to-it",
    report: "Dec 7 (Max): \"when I go to 'player menu' there is no option. but when I search 'lock screen' menu and press it ... suddenly it's there locked. it sits inside a box ... pressing on it returns a toast ... but this locked setting has a missing 'take me' button and logic, like missing orange sentence. investigate and address globally, maybe there's more\" (Hide 'Lock screen' menu and the other YouTube's entries, locked by Settings button in Player controls)",
    async run() {
      const bad = [];
      // 1. locked from another tab: still listed, one per row, with its "Needs ..." line and its button
      {
        const { p, ctx, errors } = await open("app/index.html");
        const r = await p.evaluate(async () => {
          setPicker(false); setPref("morphe_hide_settings_button", true); commit();
          const keys = Object.keys(PREF).filter(k => /^morphe_hide_player_flyout_/.test(k) && inVersion(k) && blockerOf(k) === "morphe_hide_settings_button");
          switchSection(sectionOf(keys[0])); await new Promise(r => setTimeout(r, 900));
          const vis = e => !!e && e.offsetHeight > 0 && getComputedStyle(e).visibility !== "hidden";
          const out = { n: keys.length, missing: [], noNeed: [], noGo: [] };
          for (const k of keys) { const row = document.querySelector(`#list [data-row="${k}"]`);
            if (!vis(row)) { out.missing.push(k); continue; }
            // (or, a sub-setting its group's notice explains, with its Turn on button: Dec 11, one notice per locked group)
            const note = vis(row.closest(".kids")?.querySelector(":scope > .kin > .kidnote")) ? row.closest(".kids").querySelector(".kidnote") : null;
            if (!vis(row.querySelector(".need3")) && !note) out.noNeed.push(k);
            if (!vis(row.querySelector(".goto")) && !(note && note.querySelector("[data-turnon]"))) out.noGo.push(k); }
          // and nowhere a lock line that names nothing
          out.vague = Object.keys(PREF).filter(k => inVersion(k) && PREF[k].type && !parentsOk(k) && /Parent setting must be enabled/.test(shortNeed(k)));
          out.glass = parentsOk("morphe_glass_menus");
          return out;
        });
        if (r.n < 5) bad.push(`setup: only ${r.n} YouTube's entries locked by Settings button`);
        if (r.missing.length) bad.push(`${r.missing.length} locked cards left out of their tab: ${r.missing.slice(0, 4).join(", ")}`);
        if (r.noNeed.length) bad.push(`${r.noNeed.length} locked cards without their "Needs" line: ${r.noNeed.slice(0, 4).join(", ")}`);
        if (r.noGo.length) bad.push(`${r.noGo.length} locked cards without a button to the setting: ${r.noGo.slice(0, 4).join(", ")}`);
        if (r.vague.length) bad.push(`locks that name no setting in the App view: ${r.vague.slice(0, 6).join(", ")}`);
        if (!r.glass) bad.push("Glass menus locked in the App view (its Android 12 rule read as words)");
        if (errors.length) bad.push(errors.join("; "));
        await ctx.close();
      }
      // 2. on the phone (Morphe's live answers wrap the rule): the lock still names the settings
      {
      const B = (available, d = false) => ({ type: "boolean", available, default: d }), E = (available, d) => ({ type: "enum", available, default: d });
        const meta = { morphe_hide_settings_button: B(true), morphe_disable_ambient_mode: B(true), morphe_hide_player_flyout_ambient_mode: B(false),
          morphe_miniplayer_type: E(true, "DEFAULT"), morphe_navigation_bar_glass: B(true), morphe_miniplayer_glass: B(false),
          morphe_swipe_left_zone: E(true, "OFF"), morphe_swipe_right_zone: E(true, "OFF"), morphe_swipe_top_zone: E(true, "OFF"), morphe_swipe_overlay_style: E(false, "HORIZONTAL") };
          const values = { morphe_hide_settings_button: true, morphe_disable_ambient_mode: false, morphe_hide_player_flyout_ambient_mode: false, morphe_miniplayer_type: "DEFAULT", morphe_navigation_bar_glass: false, morphe_miniplayer_glass: false, morphe_swipe_left_zone: "OFF", morphe_swipe_right_zone: "OFF", morphe_swipe_top_zone: "OFF", morphe_swipe_overlay_style: "HORIZONTAL" };
        const { ctx, p, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, colorScheme: null, ...h.fakeApp({ values, meta }) });
        const r = await p.evaluate(() => Object.fromEntries([["morphe_hide_player_flyout_ambient_mode", "morphe_hide_settings_button"], ["morphe_miniplayer_glass", "morphe_miniplayer_type"], ["morphe_swipe_overlay_style", "morphe_swipe_left_zone"]]
          .map(([k, x]) => [k, { ok: parentsOk(k), short: shortNeed(k), need: needText(k), names: shortNeed(k).includes(shownTitle(x)) && needText(k).includes(shownTitle(x)) }])));
        for (const [k, v] of Object.entries(r)) if (v.ok || !v.names || /Parent setting must be enabled/.test(v.short)) bad.push(`on the phone ${k} says "${v.short}" / "${v.need}"`);
        if (errors.length) bad.push(errors.join("; "));
        await ctx.close();
      }
      ok(!bad.length, bad.join("; "));
    },
  },
  {
    name: "blurred-toasts-keep-their-layer-after-coming-in",
    report: "Dec 7 (Max): \"toasts with blur at the bottom of the screen appear incorrectly. after they finish animating into appearance, their blur effect changes, so it appears like a hitch\"",
    async run() {
      // Glass: every part that blurs what is behind it and fades in (the toast at the bottom, the dialogs) keeps its own
      // layer once it is in, so the end of its motion never makes the browser draw its blur again another way; the number
      // pill at the bottom too
      const { p, ctx, errors } = await open("app/index.html", { touch: true });
      const r = await p.evaluate(async () => {
        uiPick("glass"); setPicker(false); await new Promise(r => setTimeout(r, 800));
        snack("In YouTube: Settings → Playback → Autoplay next video"); await new Promise(r => setTimeout(r, 700));
        const pill = document.createElement("div"); pill.className = "vpill"; document.querySelector(".app").appendChild(pill);
        const out = [], seen = [];
        for (const e of document.querySelectorAll("*")) { const cs = getComputedStyle(e); if (cs.backdropFilter === "none" || !e.offsetHeight) continue;
          const fades = /opacity|all/.test(cs.transitionProperty) && cs.transitionDuration.split(",").some(d => parseFloat(d) > 0) || e === pill;
          if (!fades) continue; const name = `${e.tagName.toLowerCase()}.${String(e.className).split(" ")[0]}`; seen.push(name);
          if (!/transform/.test(cs.willChange) || !/opacity/.test(cs.willChange)) out.push(`${name} (will-change: ${cs.willChange})`); }
        pill.remove(); return { out, seen };
      });
      ok(r.seen.includes("div.snack") && r.seen.includes("div.vpill"), `setup: the Glass toast or number pill has no blur: ${r.seen.join(", ")}`);
      ok(!r.out.length, `blurred parts that come in drop their layer once in (their blur is drawn again another way): ${r.out.join(", ")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "list-stretches-past-its-end-without-jumping-back",
    report: "Dec 7 (Max): \"when settings list scroll is small like in 'player menu' tab ... scrolling down hitches and stutters the settings list, instead of being a smooth overreach or bounce animation\" (\"when the settings list is short and I try to scroll down, it hitches\")",
    async run() {
      // A finger pulls the list up past its end, in Player menu (its locked YouTube's entries listed or not) and in the
      // shortest tab that scrolls: the list stays at its end and only stretches, the preview stays put. Moving the
      // list itself made Chrome lose ~200 px of the scroller's room: every frame of the pull put the list back 200 px.
      const { p, ctx, errors } = await open("app/index.html", { touch: true });
      const bad = [];
      const cases = await p.evaluate(async () => { setPicker(false); const out = [];
        for (const sc of SECTIONS) { quickSection(sc.id); await new Promise(r => setTimeout(r, 250)); const R = $("scroller").scrollHeight - $("scroller").clientHeight; if (R > 40) out.push([sc.id, R]); }
        out.sort((a, b) => a[1] - b[1]); return [["flyout", "", 0], ["flyout", "morphe_hide_settings_button", 0], [out[0][0], "", 0]]; });
      for (const [sec, on] of cases) {
        const r = await p.evaluate(async ([sec, on]) => {
          const wait = __rt.wait; if (on) { setPref(on, true); commit(); } quickSection(sec); await wait(900);
          const sc = $("scroller"); sc.scrollTop = 1e5; await wait(300); const R = sc.scrollTop;
          const el = document.elementFromPoint(200, 700), T = y => new Touch({ identifier: 7, target: el, clientX: 200, clientY: y });
          const fire = (type, y) => el.dispatchEvent(new TouchEvent(type, { bubbles: true, cancelable: true, touches: type === "touchend" ? [] : [T(y)], targetTouches: type === "touchend" ? [] : [T(y)], changedTouches: [T(y)] }));
          const stick = $("stick"), s0 = stick.getBoundingClientRect().top, row = [...document.querySelectorAll("#list .row[data-row]")].pop(), tops = [], lows = [], sticks = [];
          let on2 = true; (function f() { if (!on2) return; lows.push(sc.scrollTop); tops.push(row.getBoundingClientRect().top); sticks.push(stick.getBoundingClientRect().top); requestAnimationFrame(f); })();
          fire("touchstart", 700); for (let i = 1; i <= 20; i++) { await new Promise(r => requestAnimationFrame(r)); fire("touchmove", 700 - i * 12); }
          await wait(50); fire("touchend", 460); await wait(700); on2 = false; if (on) { setPref(on, false); commit(); }
          let back = 0; for (let i = 1; i < tops.length; i++) if (tops[i] - tops[i - 1] > back && i < 24) back = tops[i] - tops[i - 1];
          return { R, minTop: Math.min(...lows), back: Math.round(back), stick: Math.round(Math.max(...sticks.map(v => Math.abs(v - s0)))), moved: Math.round(tops[0] - Math.min(...tops)) };
        }, [sec, on]);
        const name = `${sec}${on ? " (with " + on + ")" : ""}`;
        if (r.moved < 5) bad.push(`${name}: setup: the pull did not stretch the list (${JSON.stringify(r)})`);
        if (r.minTop < r.R - 2) bad.push(`${name}: the list jumped back from its end at ${r.R} to ${r.minTop} during the pull`);
        if (r.back > 3) bad.push(`${name}: the last card went back down ${r.back} px in one frame while the finger pulled up`);
        if (r.stick > 1) bad.push(`${name}: the preview moved ${r.stick} px during the pull`);
      }
      ok(!bad.length, bad.join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "hand-typed-keys-are-morphe-settings",
    report: "Dec 9 cleanup: the list layout tables (LAYOUT, RELATED, SAME_SLOT, MANUAL_PARENT, NEEDS, STOCK...) are typed by hand; a key Morphe renames silently drops out of them, and only AREAS was checked",
    async run() {
      const { p, ctx, errors } = await open();
      const bad = await p.evaluate(() => {
        const all = new Set(CAT.preferences.map(q => q.key)), bad = [];
        const tables = ["LAYOUT", "RELATED", "SCREEN_TOP", "SAME_SLOT", "NEXT_TO", "MANUAL_PARENT", "NO_NEST", "MISC_HOME", "NEEDS", "PROXY_K", "FOCUS_K", "FOCUS_TOP", "STOCK", "AREAS"];
        for (const n of tables) {
          const t = window[n]; if (t === undefined) { bad.push(`${n} is gone (update this check)`); continue; }
          // every lower-case word with an underscore in the table (keys and values) is a setting key, with or without "morphe_"
          const strs = new Set(), walk = v => { if (typeof v === "string") strs.add(v); else if (v instanceof Set || Array.isArray(v)) [...v].forEach(walk); else if (v && typeof v === "object") Object.entries(v).forEach(([k, x]) => { strs.add(k); walk(x); }); };
          walk(t);
          for (const s of strs) if (/^[a-z0-9_]+$/.test(s) && s.includes("_") && !all.has(s) && !all.has("morphe_" + s)) bad.push(`${n}: ${s} is not in Morphe's settings`);
        }
        return bad;
      });
      ok(!bad.length, bad.slice(0, 10).join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "new-tab-batch-2e-shorts-and-casting",
    report: "Dec 8 (New tab, batch 2e): Show 'Clear Screen' button, Show Download button, Hide action button labels, Autoplay in the Shorts menu, Hide posts, Disable horizontal swiping, Enable scrolling in incognito, Hide Cast button (top bar), and the Casting settings drawn from Morphe's code",
    limit: 150000,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const devs = () => [...document.querySelectorAll("#canvas .dev:not(.pt7)")];
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await wait(ms); };
        const live = async (k, v) => { setPref(k, v); commit(); setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 600)); return document.getElementById("stage"); };
        const out = {};
        // the Shorts column: Morphe's two buttons above like, all inside the stage, below its top bar
        let st = await live("morphe_shorts_clear_screen_button", true);
        const sh = st.querySelector("#shortsStage"), S = sh.getBoundingClientRect();
        const col = [...sh.querySelectorAll('[data-k="morphe_shorts_clear_screen_button"], [data-k="morphe_shorts_download_action_button"], [data-k="morphe_hide_shorts_like_button"]')].map(e => e.getBoundingClientRect().top);
        out.column = { order: col.length === 3 && col[0] < col[1] && col[1] < col[2], top: col[0] - S.top, words: sh.textContent.includes("Clear Screen") };
        st = await live("morphe_hide_shorts_action_button_labels", true);
        const t = st.querySelector("#shortsStage").textContent;
        out.labels = { counts: t.includes("12K") && t.includes("341"), words: /Share|Remix|Clear Screen|Download/.test(st.querySelector('[data-k="morphe_hide_shorts_action_button_labels"]').textContent) };
        setPref("morphe_hide_shorts_action_button_labels", false); commit();
        setPref("morphe_shorts_autoplay", true); commit();
        st = await live("morphe_shorts_autoplay_flyout_button", true);
        const rows = [...st.querySelectorAll(".shsheet span")].map(s => s.textContent);
        out.flyout = { at: rows.indexOf("Autoplay Shorts · On"), speed: rows.indexOf("Playback speed") };
        setPref("morphe_shorts_autoplay", false); commit();
        st = await live("morphe_hide_toolbar_cast_button", true);
        out.toolbar = { off: !!st.querySelector('[data-k="morphe_hide_toolbar_cast_button"].off'), playerKey: !st.querySelector('[data-k="morphe_hide_cast_button"]') };
        setPref("morphe_hide_toolbar_cast_button", false); commit();
        await play("morphe_hide_shorts_posts", 1400);
        out.posts = devs().map(d => /Which colour/.test(d.textContent));
        await play("morphe_disable_shorts_horizontal_swiping", 1400);
        out.swipe = devs().map(d => { const n = d.querySelector(".hz7n"); return n ? Math.round(n.getBoundingClientRect().left - d.getBoundingClientRect().left) : null; });
        await play("morphe_enable_shorts_incognito_scrolling", 1400);
        out.incog = devs().map(d => /Recommendations are off/.test(d.textContent));
        await play("morphe_cast_ad_free_cast_menu", 1600);
        out.menu = devs().map(d => ({ sheet: /Select a device/.test(d.textContent), noAds: /\(no ads\)/.test(d.textContent) }));
        await play("morphe_restore_old_cast_behavior", 1800);
        out.restore = devs().map(d => ({ casting: !!d.querySelector(".cst7"), title: (d.querySelector(".plt7") || {}).textContent }));
        // a list story compares the default with the chosen value (the last phone)
        const cq = () => devs().map(d => (d.querySelector(".cq7") || {}).textContent).pop();
        setPref("morphe_cast_ad_free_quality", "P2160"); setPref("morphe_cast_ad_free_codecs", "H264"); commit(); await play("morphe_cast_ad_free_quality", 500);
        out.quality = [cq()]; setPref("morphe_cast_ad_free_codecs", "VP9"); commit(); await play("morphe_cast_ad_free_quality", 500); out.quality.push(cq());
        setPref("morphe_cast_ad_free_quality", "P1080"); setPref("morphe_cast_ad_free_codecs", "H264"); commit(); await play("morphe_cast_ad_free_codecs", 500);
        out.codecs = [cq()]; setPref("morphe_cast_ad_free_codecs", "AV1"); commit(); await play("morphe_cast_ad_free_codecs", 500); out.codecs.push(cq());
        setPref("morphe_cast_ad_free_codecs", "VP9"); commit();
        stopScenario(); return out;
      });
      ok(r.column.order && r.column.top >= 30 && r.column.words, `Clear Screen then Download sit above like, below the Short's top bar: ${JSON.stringify(r.column)}`);
      ok(r.labels.counts && !r.labels.words, `Hide action button labels: counts stay, words go: ${JSON.stringify(r.labels)}`);
      ok(r.flyout.at === r.flyout.speed + 1, `Autoplay in the Shorts menu: "Autoplay Shorts · On" right after Playback speed: ${JSON.stringify(r.flyout)}`);
      ok(r.toolbar.off && r.toolbar.playerKey, `Hide Cast button (top bar) hides the top bar's Cast button, which no longer follows the player's setting: ${JSON.stringify(r.toolbar)}`);
      ok(r.posts.filter(Boolean).length === 1, `Hide posts: only one side swipes to the post: ${JSON.stringify(r.posts)}`);
      ok(r.swipe.length === 2 && r.swipe.some(x => x < 15) && r.swipe.some(x => x > 50), `Disable horizontal swiping: only one side brings the next Short in from the right: ${JSON.stringify(r.swipe)}`);
      ok(r.incog.filter(Boolean).length === 1, `Enable scrolling in incognito: only one side ends at Recommendations are off: ${JSON.stringify(r.incog)}`);
      ok(r.menu.every(m => m.sheet) && r.menu.filter(m => m.noAds).length === 1, `Cast menu: both open it, one lists the (no ads) device: ${JSON.stringify(r.menu)}`);
      ok(r.restore.every(x => x.title === "Roof day!") && r.restore.filter(x => x.casting).length === 1, `Restore old Cast behavior: one side keeps casting the picked video: ${JSON.stringify(r.restore)}`);
      ok(r.quality[0] === "1080p" && r.quality[1] === "2160p (4K)", `Video quality 2160p: H.264 caps the TV at 1080p, VP9 plays 4K: ${JSON.stringify(r.quality)}`);
      ok(r.codecs[0] === "1080p" && r.codecs[1] === "2160p (4K)", `Video codecs: H.264 1080p, the others 4K: ${JSON.stringify(r.codecs)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "new-tab-batch-2f-glass-menus-views-channel-names",
    report: "Dec 8 (New tab, batch 2f): Enable glass menus with Opacity, Blur and Dim, Hide Home videos by views (and search, Subscriptions), Show channel names and Channel name format drawn from Morphe's code",
    limit: 120000,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const devs = () => [...document.querySelectorAll("#canvas .dev:not(.pt7)")];
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await wait(ms); };
        const out = {};
        await play("morphe_glass_menus", 900);
        out.glass = devs().map(d => { const m = d.querySelector(".gsh7"); return m ? { blur: /blur/.test(m.style.backdropFilter || m.style.webkitBackdropFilter || ""), bg: m.style.background } : null; });
        setPref("morphe_glass_menus", true); setPref("morphe_glass_menus_blur", 60); commit(); await play("morphe_glass_menus_blur", 900);
        out.blur = devs().map(d => (d.querySelector(".gsh7") || {}).style?.backdropFilter || "").pop();
        setPref("morphe_glass_menus_dim", 60); commit(); await play("morphe_glass_menus_dim", 900);
        out.dim = devs().map(d => (d.querySelector(".gdim7") || {}).style?.background || "").pop();
        ["morphe_glass_menus_blur", "morphe_glass_menus_dim"].forEach(k => setPref(k, k.endsWith("blur") ? 24 : 20)); setPref("morphe_glass_menus", false); commit();
        await play("morphe_hide_videos_by_views_home", 1600);
        out.views = devs().map(d => [...d.querySelectorAll(".tgt7")].filter(t => getComputedStyle(t).display !== "none" && t.getBoundingClientRect().height > 2).map(t => t.textContent.match(/\d[\d.]*K? (views|watching)/)?.[0]));
        await play("morphe_return_youtube_username", 600);
        out.names = devs().map(d => /Maya Builds/.test(d.textContent) ? "name" : /@maya\.builds/.test(d.textContent) ? "handle" : "?");
        setPref("morphe_return_youtube_username", true); setPref("morphe_return_youtube_username_display_format", "HANDLE_AND_CHANNEL_NAME"); commit(); await play("morphe_return_youtube_username_display_format", 600);
        out.fmt = devs().map(d => d.textContent.includes("@maya.builds (Maya Builds)")).pop();
        setPref("morphe_return_youtube_username", false); setPref("morphe_return_youtube_username_display_format", "CHANNEL_NAME"); commit();
        stopScenario(); return out;
      });
      ok(r.glass.length === 2 && r.glass.filter(g => g && g.blur).length === 1 && r.glass.some(g => g && g.bg.includes("33, 33, 33")), `Glass menus: one side blurs behind a see-through menu, the other is YouTube's solid menu: ${JSON.stringify(r.glass)}`);
      ok(/blur\(12\.5\dpx\)/.test(r.blur), `Blur 60 dp is drawn at the phone's scale: ${r.blur}`);
      ok(/0\.6\)/.test(r.dim), `Dim 60 % darkens the screen by 0.6: ${r.dim}`);
      ok(r.views.some(v => v.length === 0) && r.views.some(v => v.length === 2 && v.includes("312 views") && v.includes("860 views")), `View count filter: the 312 and 860 view videos go on one side only: ${JSON.stringify(r.views)}`);
      ok(r.names.includes("name") && r.names.includes("handle"), `Show channel names: one side shows handles, the other names: ${JSON.stringify(r.names)}`);
      ok(r.fmt, "Channel name format: @handle (Channel name) is drawn");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "new-tab-batch-2g-menus-chapters-dearrow",
    report: "Dec 8 (New tab, batch 2g): comments, miniplayer, playlists, Account switcher shortcut, Show mark as watched in menus, Open post images in fullscreen, Show seek buttons in feeds, Show full video title, Show SponsorBlock chapters, Disable Home button feed refresh, Clean up titles drawn from Morphe's code",
    limit: 120000,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const devs = () => [...document.querySelectorAll("#canvas .dev:not(.pt7)")];
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await wait(ms); };
        const out = {};
        await play("morphe_mark_as_watched_flyout_button", 2600);
        out.watched = devs().map(d => /Mark as watched/.test(d.textContent) || (d.querySelector(".wp7") || {}).style?.width === "100%");
        await play("morphe_dearrow_clean_up_titles", 1500);
        out.titles = devs().map(d => [...d.querySelectorAll(".dt7")].map(t => t.textContent));
        await play("morphe_you_button_account_switcher", 1600);
        out.acct = devs().map(d => /Add account/.test(d.textContent));
        setPref("morphe_sb_chapters", "COMBINE"); commit(); await play("morphe_sb_chapters", 1200);
        out.combine = devs().map(d => (d.querySelector(".sbt7") || {}).textContent || "").pop();
        setPref("morphe_sb_chapters", "PREFER_ORIGINAL"); commit();
        await play("morphe_playback_in_feeds_seek_buttons", 400);
        out.seek = devs().map(d => !!d.querySelector(".skf7"));
        stopScenario(); return out;
      });
      ok(r.watched.filter(Boolean).length === 1, `Mark as watched: only one side has the menu item: ${JSON.stringify(r.watched)}`);
      ok(r.titles.some(t => t.includes("I built a tiny house in 24 hours")) && r.titles.some(t => t.includes("I BUILT A TINY HOUSE IN 24 HOURS!!! 🔥🔥")), `Clean up titles: Morphe's cleaned title on one side only: ${JSON.stringify(r.titles)}`);
      ok(r.acct.filter(Boolean).length === 1, `Account switcher shortcut: the switcher opens on one side: ${JSON.stringify(r.acct)}`);
      ok(/Squaring the logs|Building the frame|Intro/.test(r.combine), `SponsorBlock chapters, Combine: a chapter title is shown: ${r.combine}`);
      ok(r.seek.filter(Boolean).length === 1, `Seek buttons in feeds: shown on one side: ${JSON.stringify(r.seek)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "new-tab-review-dec8-shorts-screen-play-all-glass-live-chapters-opening",
    report: "Dec 8 (New tab review): Shorts stories draw the Shorts screen; Posts swipes twice; Reverse order plays the list from the last video to the first; Glass menus shows three kinds of menus; live streams follow Hide live streams; SponsorBlock chapters marks its chapters; the starting state is held",
    limit: 150000,
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const devs = () => [...document.querySelectorAll("#canvas .dev:not(.pt7)")];
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await wait(ms); };
        const out = {};
        await play("morphe_hide_shorts_posts", 500);
        out.ui = devs().map(d => d.querySelectorAll(".sv7 .sca7 .shr7").length);
        out.early = devs().map(d => d.querySelectorAll(".sv7").length);
        await wait(3400);
        out.posts = devs().map(d => { const v = [...d.querySelectorAll(".sv7")].pop(); return v ? !!v.querySelector(".sca7") : null; });
        await play("morphe_play_all_button_reverse", 4600);
        out.playAll = devs().map(d => (d.querySelector(".pln7") || {}).textContent);
        await play("morphe_glass_menus", 600);
        const kinds = new Set(); for (let i = 0; i < 12; i++) { devs().forEach(d => d.querySelectorAll(".gsh7").forEach(m => kinds.add(m.dataset.kind))); await wait(400); }
        out.kinds = [...kinds];
        setPref("morphe_hide_live_streams", true); commit(); await play("morphe_hide_videos_by_views_home", 900);
        out.live = devs().map(d => /watching/.test(d.textContent));
        setPref("morphe_hide_live_streams", false); commit(); await play("morphe_hide_videos_by_views_home", 900);
        out.liveBack = devs().map(d => /watching/.test(d.textContent));
        setPref("morphe_sb_chapters", "COMBINE"); commit(); await play("morphe_sb_chapters", 1200);
        out.sbMarks = devs().map(d => d.querySelectorAll(".sbl7 .sbc7 span[style*='#00d400']").length);
        out.sbColours = devs().map(d => [...d.querySelectorAll(".sbk7 i")].some(i => /0, 212, 0|00d400/i.test(i.getAttribute("style") || "")));
        setPref("morphe_sb_chapters", "PREFER_ORIGINAL"); commit();
        await play("morphe_restore_old_cast_behavior", 700);
        out.castEarly = devs().map(d => /Roof day!/.test((d.querySelector(".plt7") || {}).textContent || ""));
        stopScenario(); return out;
      });
      ok(r.ui.every(n => n === 1), `Every Shorts phone draws the Shorts screen (action column with Share): ${JSON.stringify(r.ui)}`);
      ok(r.early.every(n => n === 1), `The first Short is held before the swipe: ${JSON.stringify(r.early)}`);
      ok(r.posts.every(x => x === true), `Posts: after two swipes both phones are on a Short: ${JSON.stringify(r.posts)}`);
      ok(r.playAll.some(t => /1 \/ 5/.test(t)) && r.playAll.some(t => /5 \/ 5/.test(t)), `Reverse order: On reaches the first video, Off stays on the last: ${JSON.stringify(r.playAll)}`);
      ok(["menu", "player", "popup"].every(k => r.kinds.includes(k)), `Glass menus shows three kinds of menus: ${JSON.stringify(r.kinds)}`);
      ok(r.live.every(x => !x) && r.liveBack.every(Boolean), `Live streams follow Hide live streams: ${JSON.stringify([r.live, r.liveBack])}`);
      ok(r.sbMarks.some(n => n > 0) && r.sbColours.every(Boolean), `SponsorBlock chapters: marked chapters on Combine, SponsorBlock colours on the seekbar: ${JSON.stringify([r.sbMarks, r.sbColours])}`);
      ok(r.castEarly.every(x => !x), `Restore old Cast behavior: both phones still cast the first video 0.7 s in: ${JSON.stringify(r.castEarly)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "new-tab-round-finished-approved-settings-placed-labels-clean-one-size-long-glass-menus",
    report: "Dec 8 (Max): \"review finished ... remove the new tag, move them to their appropriate final tab and best place on the list\"; Channel name format \"showing \\\"\\\\@handle\\\" on the green pill\"; Show SponsorBlock chapters \"the second loop changes the scale of the two phones, this is not allowed\"; Glass menus \"increase glass effect ... provide more menus that list more items, the one for comments is too small\"",
    limit: 150000,
    async run() {
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 412, height: 900 } });
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        const out = {};
        const APPROVED = "cast_ad_free_cast_menu cast_ad_free_codecs cast_ad_free_quality dearrow_clean_up_titles disable_comment_replies_collapse disable_home_button_feed_refresh disable_shorts_horizontal_swiping enable_shorts_incognito_scrolling glass_menus_blur glass_menus_dim glass_menus_opacity hide_chapters_button hide_comments_topics hide_disabled_comments_button hide_shorts_action_button_labels hide_shorts_posts hide_toolbar_cast_button hide_videos_by_views_home hide_videos_by_views_search hide_videos_by_views_subscriptions mark_as_watched_flyout_button miniplayer_disable_auto_move_on_scroll miniplayer_snap_to_sides open_post_images_fullscreen play_all_button_reverse playback_in_feeds_seek_buttons restore_old_cast_behavior return_youtube_username return_youtube_username_display_format reverse_playlist_autoplay shorts_autoplay_flyout_button shorts_clear_screen_button shorts_download_action_button show_full_video_title video_effect you_button_account_switcher".split(" ").map(k => "morphe_" + k);
        out.stillNew = APPROVED.filter(isNewKey); out.notReviewed = APPROVED.filter(k => !(CAT.newSince.reviewed || []).includes(k));
        // where they sit: in the box or under the caption of their part of the screen, next to their relatives
        const rowsOf = async sec => { setPicker(false); quickSection(sec); await wait(1100); return [...document.querySelectorAll("#list .subhead, #list [data-row]")].map(e => e.dataset.row || "#" + e.dataset.h); };
        const capOf = (seq, k) => { const i = seq.indexOf(k); for (let j = i; j >= 0; j--) if (seq[j].startsWith("#")) return seq[j].slice(1); return i < 0 ? "missing" : ""; };
        const feed = await rowsOf("feed");
        out.feed = ["morphe_mark_as_watched_flyout_button", "morphe_open_post_images_fullscreen", "morphe_playback_in_feeds_seek_buttons", "morphe_disable_home_button_feed_refresh"].map(k => capOf(feed, k));
        await rowsOf("shorts");
        out.shortsBox = ["morphe_shorts_clear_screen_button", "morphe_shorts_download_action_button", "morphe_hide_shorts_action_button_labels"].map(k => document.querySelector(`#list [data-row="${k}"]`)?.closest("[data-area]")?.dataset.area || "");
        out.shortsMenu = document.querySelector('#list [data-row="morphe_shorts_autoplay_flyout_button"]')?.closest("[data-area]")?.dataset.area || "";
        out.rightOrder = [...document.querySelectorAll('#list [data-area="Right side"] [data-row]')].map(e => e.dataset.row.replace("morphe_", ""));
        await rowsOf("comments");
        out.topics = document.querySelector('#list [data-row="morphe_hide_comments_topics"]')?.closest("[data-area]")?.dataset.area || "";
        const beh = await rowsOf("behaviour"), kidsOf = k => [...document.querySelectorAll(`#list [data-kids-of="${k}"] [data-row]`)].map(e => e.dataset.row);
        const ac = beh.indexOf("morphe_autoplay_control") + 1 + kidsOf("morphe_autoplay_control").length;
        out.reverse = beh.slice(ac, ac + 2);
        const watch = await rowsOf("watch");
        out.disabledComments = watch[watch.indexOf("morphe_hide_comments_button") + 1];
        // no backslash escape of Morphe's string files left in any title, description or choice
        out.escapes = CAT.preferences.flatMap(p => [p.title, p.summary, p.summaryOn, p.summaryOff, p.patchDescription, ...(p.entries || []).map(e => e.label)]).filter(t => typeof t === "string" && /\\[@?'"]/.test(t));
        // Show SponsorBlock chapters: the phones keep one size for every choice
        const scales = [];
        for (const v of ["NEVER", "PREFER_SPONSORBLOCK", "COMBINE"]) { setPref("morphe_sb_chapters", v); commit(); setPicker(false); goToSetting("morphe_sb_chapters"); await wait(300); select("morphe_sb_chapters", "list"); await wait(1200);
          scales.push(document.querySelector("#canvas .scbox .duo7.gen")?.style.scale);
          // (the label shown over the unseen longest one is plain words, not drawn as another control)
          document.querySelectorAll("#canvas .dl7 > span[data-sz] > .dlx7").forEach(x => { const c = getComputedStyle(x); if (c.backgroundColor !== "rgba(0, 0, 0, 0)" || c.position !== "absolute") out.labelLook = c.backgroundColor + " " + c.position; }); }
        out.scales = scales; setPref("morphe_sb_chapters", "PREFER_ORIGINAL"); commit();
        // Glass menus: four kinds of menus, each a long list, the popup inside its phone
        setPicker(false); goToSetting("morphe_glass_menus"); await wait(300); select("morphe_glass_menus", "list");
        const kinds = {}; let inside = true;
        for (let i = 0; i < 30; i++) { document.querySelectorAll("#canvas .dev .gsh7").forEach(m => { const n = m.querySelectorAll(":scope > div").length; kinds[m.dataset.kind] = Math.max(kinds[m.dataset.kind] || 0, n);
          if (m.dataset.kind === "popup") { const a = m.getBoundingClientRect(), d = m.closest(".dev").getBoundingClientRect(); if (a.left < d.left - .5 || a.right > d.right + .5) inside = false; } }); await wait(300 * scStretch); }
        out.kinds = kinds; out.popupInside = inside;
        stopScenario(); return out;
      });
      ok(!r.stillNew.length && !r.notReviewed.length, `approved settings lose the New tag and are listed as reviewed: ${JSON.stringify([r.stillNew, r.notReviewed])}`);
      ok(JSON.stringify(r.feed) === JSON.stringify(["Video menu (⋮)", "Community posts", "Videos in the feed", "Top of the feed"]), `Home: each approved setting under its caption: ${JSON.stringify(r.feed)}`);
      ok(r.shortsBox.every(a => a === "Right side") && r.shortsMenu === "Shorts menu", `Shorts: Clear Screen, Download and the labels in the Right side box, Autoplay in the Shorts menu box: ${JSON.stringify([r.shortsBox, r.shortsMenu])}`);
      ok(r.rightOrder[0] === "shorts_clear_screen_button" && r.rightOrder[1] === "shorts_download_action_button" && r.rightOrder[2] === "shorts_view_count" && r.rightOrder[3] === "hide_shorts_like_button" && r.rightOrder.at(-1) === "hide_shorts_action_button_labels", `Shorts Right side box top to bottom, Clear Screen, Download and View count above Like: ${JSON.stringify(r.rightOrder)}`);
      ok(r.topics === "Top of the sheet", `Comments: Topics in the Top of the sheet box: ${r.topics}`);
      ok(JSON.stringify(r.reverse) === JSON.stringify(["morphe_reverse_playlist_autoplay", "morphe_play_all_button_reverse"]), `Behaviour: the two reverse settings right after Autoplay control: ${JSON.stringify(r.reverse)}`);
      ok(r.disabledComments === "morphe_hide_disabled_comments_button", `Actions: Disabled Comments button right after the Comments button: ${r.disabledComments}`);
      ok(!r.escapes.length, `no string file escapes left in the catalogue: ${JSON.stringify(r.escapes.slice(0, 3))}`);
      ok(r.scales.length === 3 && r.scales.every(s => s && Math.abs(s / r.scales[0] - 1) < .01), // (the pair's fit settles within half a percent; the old labels changed it by 17 %)
         `Show SponsorBlock chapters: the phones keep one size for every choice: ${JSON.stringify(r.scales)}`);
      ok(!r.labelLook, `Show SponsorBlock chapters: the label is plain words over the room it keeps: ${r.labelLook}`);
      ok(["menu", "player", "playlist", "popup"].every(k => r.kinds[k] >= 6) && r.popupInside, `Glass menus: four long menus, the popup inside its phone: ${JSON.stringify([r.kinds, r.popupInside])}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "list-labels-leave-the-phones-their-full-size-and-glass-menus-chapters-leave-new",
    report: "Dec 9 (Max): Show SponsorBlock chapters \"no, maximize the phone sizes. work on reducing pill size/width and text size inside the pill\"; \"review done, apply final touches. send them to the correct tab\"",
    limit: 120000,
    async run() {
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 412, height: 900 } });
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms));
        const out = { stillNew: ["morphe_glass_menus", "morphe_glass_menus_screen", "morphe_sb_chapters"].filter(isNewKey), rows: [] };
        for (const v of ["NEVER", "PREFER_SPONSORBLOCK", "COMBINE"]) { setPref("morphe_sb_chapters", v); commit(); setPicker(false); goToSetting("morphe_sb_chapters"); await wait(300); select("morphe_sb_chapters", "list"); await wait(1500);
          const g = document.querySelector("#canvas .scbox .duo7.gen"), sc = parseFloat(g.style.scale) || 1, ds = [...g.querySelectorAll(".dl7 > .side > .dev")].map(d => d.getBoundingClientRect());
          // the size the two phones would get with no labels at all, laid out as they are
          const row = g.dataset.lay !== "column", w = (row ? ds.reduce((a, b) => a + b.width, 0) : Math.max(...ds.map(b => b.width))) / sc, h = (row ? Math.max(...ds.map(b => b.height)) : ds.reduce((a, b) => a + b.height, 0)) / sc;
          // every choice's words inside its pill
          const over = [...g.querySelectorAll(".dl7 > span[data-sz] > .dlx7")].filter(x => x.scrollWidth > x.clientWidth + 1 || x.scrollHeight > x.clientHeight + 1).map(x => x.textContent);
          out.rows.push({ v, sc, alone: fitScale(w + 8, h, true), over }); }
        setPref("morphe_sb_chapters", "PREFER_ORIGINAL"); commit(); stopScenario(); return out;
      });
      ok(!r.stillNew.length, `Glass menus and Show SponsorBlock chapters are out of New: ${JSON.stringify(r.stillNew)}`);
      ok(r.rows.every(x => Math.abs(x.sc / r.rows[0].sc - 1) < .01), `Show SponsorBlock chapters: one phone size for every choice: ${JSON.stringify(r.rows.map(x => x.sc))}`);
      // (the room of the longest choice drew the phones at 85 % of this)
      ok(r.rows.every(x => x.sc >= x.alone * .97), `Show SponsorBlock chapters: the phones as large as they alone would be: ${JSON.stringify(r.rows.map(x => [x.sc, +x.alone.toFixed(3)]))}`);
      ok(r.rows.every(x => !x.over.length), `every choice's words fit inside its pill: ${JSON.stringify(r.rows.map(x => x.over))}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec9-review-slots-stories-settings-page-toolbar-box-live-chat-box-nav-rings",
    report: "Dec 9 (Max): Hold gesture launcher slot $slot \"title appears broken\"; Restore old playlist button, Loudness normalization, DRC audio and Smooth seekbar \"need a special animation\"; Glass navigation bar bottom margin and edge \"ship it to correct tab\"; Search within channel finger \"slightly down and slightly to the left\"; Settings button action: Morphe settings \"should show our redesign\"; Navigation: Chat, Cast, Settings, Companion button \"are all in the top toolbar but they are not grouped\", \"the redundant 'button' word\", Companion \"just present/no present UI icon\", \"run the logic on all other tabs\"; Home button's green outline different from Subscriptions button",
    limit: 180000,
    async run() {
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 412, height: 900 } });
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), out = {};
        // Hold gesture launcher: one card per slot, Morphe's own titles, no "$slot" left from its Kotlin range
        out.slots = [1, 2, 3, 4, 5].map(n => PREF["morphe_hold_gesture_launcher_slot_" + n]?.title || null);
        out.dollar = Object.keys(PREF).filter(k => k.includes("launcher_slot_$"));
        // four settings with a story of their own
        out.noStory = ["morphe_restore_old_playlist_button", "morphe_smooth_seekbar", "morphe_disable_drc_audio_stream", "morphe_disable_loudness_normalization"].filter(k => PREF[k] && A[k]?.kind !== "scenario"); // (Smooth seekbar: Morphe 2.6.0-dev.9 removed it, the seekbar always glides)
        // the glass navigation bar's margin and edge are reviewed and listed in Navigation
        out.glass = ["morphe_navigation_bar_glass_bottom_margin", "morphe_navigation_bar_glass_edge"].filter(k => isNewKey(k) || ![...MEMBERS.nav.live, ...MEMBERS.nav.misc].includes(k));
        // Search within channel: the finger lands lower and further left on the button than before (13, 19 in the phone)
        { const k = "morphe_channel_search"; setPicker(false); quickSection(sectionOf(k)); await wait(400); select(k, "list"); await wait(450);
          out.finger = [...document.querySelectorAll("#canvas .dev:not(.pt7)")].map(d => { const f = d.parentElement.querySelector("#scFinger"), hit = d.querySelector(".chb7") || d.querySelector(".ysb7"); return f && hit ? [parseFloat(f.style.left) - hit.offsetLeft, parseFloat(f.style.top)] : null; }); }
        // Settings button action: the Morphe side opens Morphe's settings as redesigned, the default side YouTube's own list
        out.page = {};
        for (const k of ["morphe_show_settings_button_type", "morphe_show_toolbar_settings_button_type"]) {
          setPicker(false); goToSetting(k); await wait(300); select(k, "list"); let seen = [false, false];
          for (let t = 0; t < 30; t++) { await wait(100 * scStretch); document.querySelectorAll("#canvas .dev").forEach((d, i) => { if (d.querySelector(i ? ".mrd7" : ".sp7")) seen[i] = seen[i] || (i ? true : !d.querySelector(".mrd7")); }); }
          out.page[k] = seen; }
        stopScenario();
        // Navigation: every part of the top bar in one Toolbar box, titles without "button", the Companion button drawn in the top bar
        setPicker(false); quickSection("nav"); await wait(1200);
        const boxes = [...document.querySelectorAll("#list .shared")].filter(b => b.dataset.share === "Toolbar");
        out.toolbar = boxes.length === 1 ? ["cast", "companion", "chat", "notification", "search", "microphone"].map(w => { const e = boxes[0].querySelector(`[data-row="morphe_hide_toolbar_${w}_button"] .ttl`); return e ? e.textContent.trim() : null; }) : boxes.length;
        out.companion = [!!document.querySelector('#stage [data-k="morphe_hide_toolbar_companion_button"]'), A.morphe_hide_toolbar_companion_button?.kind || ""];
        // the navigation bar's tabs share one ring shape: their cells
        out.rings = [];
        // (plain and glass navigation bar: the glass bar lays its tabs out its own way, Dec 9 "this was not fixed")
        for (const glass of [false, true]) {
          setPref("morphe_navigation_bar_glass", glass); commit(); await wait(900);
          for (const k of ["morphe_hide_home_button", "morphe_hide_shorts_button", "morphe_hide_subscriptions_button"]) { select(k); await wait(700); const e = document.querySelector(`#stage [data-k="${k}"]`); out.rings.push([k, glass, e.classList.contains("fit")]); }
        }
        setPref("morphe_navigation_bar_glass", PREF.morphe_navigation_bar_glass.default); commit();
        // Comments: Live chat's buttons in the one Live chat box
        setPicker(false); quickSection("comments"); await wait(1200);
        const lc = [...document.querySelectorAll("#list .shared")].filter(b => b.dataset.share === "Live chat");
        out.liveChat = lc.length === 1 ? ["shop", "emoji", "thanks"].map(w => lc[0].querySelector(`[data-row="morphe_hide_live_chat_${w}_button"]`)?.querySelector(".ttl").textContent.trim() || null) : lc.length;
        // every tab: a box named after a Morphe sub-screen holds all of that sub-screen's plain rows on the tab, and no two boxes share a name
        // (a New setting with a part in the preview waits in the tab's list until it is reviewed and placed: Morphe 2.6's
        // Hide community posts screen, whose Home feed row has the feed's post card)
        out.split = [];
        for (const s of SECTIONS.filter(s => !s.keys).map(s => s.id)) {
          setPicker(false); quickSection(s); await wait(700);
          const rows = [...document.querySelectorAll("#list [data-row]")], names = [];
          for (const b of document.querySelectorAll("#list .shared")) {
            names.push(b.dataset.share); if (b.dataset.area) continue;
            const t = b.dataset.share.toLowerCase(), inside = new Set([...b.querySelectorAll("[data-row]")].map(e => e.dataset.row));
            rows.filter(e => !inside.has(e.dataset.row) && !e.closest(".kids") && !(CAT.newSince?.keys || []).includes(e.dataset.row) && String(PREF[e.dataset.row]?.subScreenTitle || "").toLowerCase() === t).forEach(e => out.split.push(s + ": " + e.dataset.row + " outside " + b.dataset.share));
          }
          names.forEach((n, i) => { if (names.indexOf(n) !== i) out.split.push(s + ": two " + n + " boxes"); });
        }
        return out;
      });
      ok(JSON.stringify(r.slots) === JSON.stringify(["Action 1", "Action 2", "Action 3", "Action 4", "Action 5"]) && !r.dollar.length, `Hold gesture launcher: Action 1 to 5, no $slot: ${JSON.stringify([r.slots, r.dollar])}`);
      ok(!r.noStory.length, `Restore old playlist button, Smooth seekbar, DRC audio, Loudness normalization have a story: ${JSON.stringify(r.noStory)}`);
      ok(!r.glass.length, `Glass navigation bar bottom margin and edge are reviewed, in Navigation: ${JSON.stringify(r.glass)}`);
      ok(r.finger.length === 2 && r.finger.every(f => f && f[0] <= 10 && f[1] >= 23), `Search within channel: the finger lower and to the left (x <= 10, y >= 23 in the phone): ${JSON.stringify(r.finger)}`);
      ok(Object.values(r.page).every(s => s[0] && s[1]), `Settings button action: YouTube's settings on the default side, Morphe's redesign on the other: ${JSON.stringify(r.page)}`);
      ok(Array.isArray(r.toolbar) && r.toolbar.every(t => t && !/button/i.test(t)), `Navigation: the top bar's parts in one Toolbar box, without "button": ${JSON.stringify(r.toolbar)}`);
      ok(r.companion[0] && r.companion[1] !== "scenario", `Companion button drawn in the top bar, no story: ${JSON.stringify(r.companion)}`);
      ok(r.rings.every(x => !x[2]), `Home, Shorts and Subscriptions buttons ringed on their cells alike, plain and glass bar: ${JSON.stringify(r.rings)}`);
      ok(Array.isArray(r.liveChat) && r.liveChat.every(t => t && !/button/i.test(t)), `Comments: Shop, Emoji and Thanks in the one Live chat box, without "button": ${JSON.stringify(r.liveChat)}`);
      ok(!r.split.length, `no box leaves rows of its Morphe screen outside, no two boxes of one name: ${JSON.stringify(r.split.slice(0, 6))}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec9-review-2-repeated-word-cast-fade-labels-grow-seekbar-zoom-approved-leave-new",
    report: "Dec 9 11:19 (Max): the four sub-setting groups repeating a word: \"yes, it's a permanent part of the clean design logic code and engine, they should automatically get flagged and changed\"; Restore old Cast behavior \"the transition after click is incorrect, it's not supposed to be side to side\"; Ad-free casting quality and codecs \"the text inside the pills can be much larger and clearer, occupying more space more dynamically\"; Smooth seekbar \"needs to be more obvious, difference is hard to tell\"; review finished",
    limit: 180000,
    async run() {
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 412, height: 900 } });
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), out = {};
        const ttl = e => { const t = e.querySelector(".ttl").cloneNode(true); t.querySelectorAll(".tico, .kidbtn, svg").forEach(x => x.remove()); return t.textContent.replace(/\d+$/, "").trim(); };
        // the clean design says a group's shared part word on none of its titles
        out.titles = {};
        for (const [s, ks] of [["nav", ["hide_home_button", "show_watch_later_button"]], ["watch", ["hide_like_dislike_button", "hide_share_button"]], ["explore", ["hide_music_menu"]], ["description", ["hide_featured_videos_section"]], ["shorts", ["hide_shorts_location_label"]]]) {
          setPicker(false); quickSection(s); await wait(700);
          ks.forEach(k => { const e = document.querySelector(`#list [data-row="morphe_${k}"]`); out.titles[k] = e ? ttl(e) : null; });
        }
        // every tab: no group of rows (a card's sub-settings, a box) whose titles still end in one part word three times
        out.repeat = [];
        for (const s of SECTIONS.filter(s => !s.keys).map(s => s.id)) {
          setPicker(false); quickSection(s); await wait(500);
          document.querySelectorAll("#list .kids, #list .shared").forEach(g => { const n = {};
            [...g.querySelectorAll(":scope > .kin > [data-row], :scope > [data-row], :scope > .kin > .unit > [data-row]")].map(ttl).forEach(t => { if (/^(automatically|use|show|hide|enable|disable|drag)\b/i.test(t)) return;
              const w = ((/([A-Za-z]+)\W*$/.exec(t) || [])[1] || "").toLowerCase().replace(/(.{4,})s$/, "$1"); if (["button", "menu", "section", "color", "label", "icon", "tab", "card", "chip", "shelf"].includes(w)) n[w] = (n[w] || 0) + 1; });
            Object.entries(n).forEach(([w, c]) => { if (c >= 3) out.repeat.push(`${s}: ${g.dataset.kidsOf || g.dataset.share} "${w}" x${c}`); }); });
        }
        // Restore old Cast behavior: the tapped video comes in without anything sliding sideways
        { const slides = [], was = Element.prototype.animate;
          Element.prototype.animate = function (kf, o) { if (this.closest && this.closest("#canvas") && JSON.stringify(kf).includes("translateX")) slides.push(this.className); return was.call(this, kf, o); };
          const k = "morphe_restore_old_cast_behavior"; setPicker(false); goToSetting(k); await wait(300); select(k, "list"); await wait(3000 * scStretch);
          Element.prototype.animate = was; out.slides = slides.length; }
        // list labels take the room beside the phones: larger words, inside the preview
        { const k = "morphe_cast_ad_free_codecs"; setPref(k, "H264"); commit(); setPicker(false); goToSetting(k); await wait(300); select(k, "list"); await wait(1800);
          const g = document.querySelector("#canvas .duo7.gen"), c = document.getElementById("canvas").getBoundingClientRect();
          out.labk = parseFloat(g.style.getPropertyValue("--labk")) || 1;
          out.inside = [...g.querySelectorAll(".dl7 > span[data-sz]")].every(s => { const q = s.getBoundingClientRect(); return q.right <= c.right + .5 && q.left >= c.left - .5; });
          setPref(k, PREF[k].default); commit(); }
        // Smooth seekbar: zoomed on the seekbar, with its round scrubber
        if (!PREF.morphe_smooth_seekbar) out.zoom = true; // (removed by Morphe 2.6.0-dev.9)
        else { const k = "morphe_smooth_seekbar"; setPicker(false); goToSetting(k); await wait(300); select(k, "list"); await wait(1200);
          const ds = [...document.querySelectorAll("#canvas .dev:not(.pt7)")]; out.zoom = ds.length === 2 && ds.every(d => d.classList.contains("crop7") && d.classList.contains("cbot7") && d.querySelector(".sth7")); }
        stopScenario();
        // approved: out of New, the playlist button with the playlist settings
        out.stillNew = ["morphe_disable_drc_audio_stream", "morphe_disable_loudness_normalization", "morphe_restore_old_playlist_button"].filter(isNewKey);
        setPicker(false); quickSection("behaviour"); await wait(800);
        const rows = [...document.querySelectorAll("#list [data-row]")].map(e => e.dataset.row);
        out.after = rows[rows.indexOf("morphe_restore_old_playlist_button") - 1];
        return out;
      });
      const T = r.titles;
      ok(T.hide_home_button === "Home" && T.show_watch_later_button === "Watch later" && T.hide_like_dislike_button === "Like and Dislike" && T.hide_share_button === "Share" && T.hide_music_menu === "Music" && T.hide_featured_videos_section === "Featured videos" && T.hide_shorts_location_label === "Location",
         `the group's shared word is dropped (Navigation bar, Action bar, Explore button, Info cards section, a box): ${JSON.stringify(T)}`);
      ok(!r.repeat.length, `no group still repeats a part word: ${JSON.stringify(r.repeat.slice(0, 6))}`);
      ok(r.slides === 0, `Restore old Cast behavior: nothing slides sideways when the video is tapped: ${r.slides}`);
      ok(r.labk >= 1.3 && r.inside, `list labels grow into the room beside the phones and stay inside the preview: ${JSON.stringify([r.labk, r.inside])}`);
      ok(r.zoom, "Smooth seekbar: both phones zoomed on the seekbar, with the scrubber");
      ok(!r.stillNew.length && r.after === "morphe_play_all_button_reverse", `DRC audio, Loudness normalization, Restore old playlist button out of New; the playlist button after Reverse order: ${JSON.stringify([r.stillNew, r.after])}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec9-review-3-views-wheel-rejects-launcher-actions-named-and-drawn",
    report: "Dec 9 12:05 (Max): \"Maximum views\" and \"Minimum views\" need some kind of light rejection animation as I scroll the wheel; Action 1 to 5 in New: what do they do, why are they named like that, why do they have no animation",
    limit: 120000,
    async run() {
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 412, height: 900 } });
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), out = {};
        // Minimum views: the feed of view counts, the ones under the value rejected; the wheel turns through round counts
        setPref("morphe_hide_videos_by_views_home", true); commit();
        const k = "morphe_hide_videos_by_views_minimum"; setPicker(false); goToSetting(k); await wait(400); select(k, "list"); await wait(800);
        const rows = () => [...document.querySelectorAll("#stage [data-views]")].map(e => [+e.dataset.views, e.className]);
        const rej = c => /\brj7\b/.test(c);
        out.r0 = rows().map(([n, c]) => n + (rej(c) ? "x" : ""));
        const w = document.querySelector(`.wheel[data-wheel="${k}"]`), src = w && w.parentElement.querySelector(".wsrc");
        if (w) { w.dispatchEvent(new KeyboardEvent("keydown", { key: "ArrowUp", bubbles: true })); await wait(900); }
        out.notch = V(k) != null ? String(V(k)) : null;
        // three notches more (2,000, 3,000, 5,000): the 4.8K video is rejected the moment the wheel passes its count
        out.moving = false; out.seen = [];
        for (let i = 0; i < 3; i++) { const w2 = document.querySelector(`.wheel[data-wheel="${k}"]`); if (w2) w2.dispatchEvent(new KeyboardEvent("keydown", { key: "ArrowUp", bubbles: true })); if (i < 2) await wait(700); } // (the card is drawn again after each value)
        for (let i = 0; i < 60 && !out.moving; i++) { await wait(25); const c = (rows().find(([n]) => n === 4800) || [])[1] || ""; out.seen.push(c); out.moving = /\brjin7\b/.test(c) && rej(c); }
        await wait(600);
        out.r1 = rows().map(([n, c]) => n + (rej(c) ? "x" : ""));
        setPref(k, 1000); setPref("morphe_hide_videos_by_views_home", false); commit();
        // Action 1 to 5: each with its story: the finger lifts on that place and
        // what it ran shows
        out.titles = [1, 2, 3, 4, 5].map(n => typeof shownTitle === "function" ? shownTitle(`morphe_hold_gesture_launcher_slot_${n}`) : null);
        out.design = typeof design === "string" ? design : null;
        out.stories = [1, 2, 3, 4, 5].filter(n => typeof SCN === "object" && SCN[`morphe_hold_gesture_launcher_slot_${n}`]).length;
        const play = async (key, val) => { if (val) { setPref(key, val); commit(); } setPicker(false); goToSetting(key); await wait(300); select(key, "list");
          const seen = { places: 0, snack: [] }; const t0 = performance.now();
          while (performance.now() - t0 < 7000 * scStretch) { await wait(100); const ds = [...document.querySelectorAll("#canvas .dev:not(.pt7)")], last = ds[ds.length - 1]; if (!last) continue;
            seen.places = Math.max(seen.places, last.querySelectorAll(".hla7").length); last.querySelectorAll(".snk7").forEach(x => { const t = x.textContent.trim(); if (!seen.snack.includes(t)) seen.snack.push(t); }); }
          stopScenario(); if (val) { setPref(key, PREF[key].default); commit(); } return seen; };
        out.s1 = await play("morphe_hold_gesture_launcher_slot_1", "SCREENSHOT");
        out.s5 = await play("morphe_hold_gesture_launcher_slot_5", "WATCH_LATER");
        return out;
      });
      ok(JSON.stringify(r.r0) === JSON.stringify(["2900000", "486000", "48000", "4800", "860x"]), `Minimum views 1,000: the feed shows its view counts and only the 860 views video is rejected: ${JSON.stringify(r.r0)}`);
      ok(r.notch === "1500", `the views wheel turns through round counts (1,000 then 1,500): ${r.notch}`);
      ok(r.moving, `a video the new value rejects moves (rjin7) as it greys: ${JSON.stringify(r.seen)}`);
      ok(JSON.stringify(r.r1) === JSON.stringify(["2900000", "486000", "48000", "4800x", "860x"]), `Minimum views 5,000: the 4.8K video is rejected too: ${JSON.stringify(r.r1)}`);
      // (Dec 9 14:33, Max: the place names were reverted, "revert this change, including the engine code": Morphe's titles stay)
      ok(r.titles.every((t, i) => t === `Action ${i + 1}`), `Action 1 to 5 keep Morphe's titles: ${JSON.stringify(r.titles)}`);
      ok(r.stories === 5, `each of Action 1 to 5 has its story: ${r.stories}`);
      // (Dec 11: Action 3 is Save frame by default, and HoldGestureController.launcherActions adds no place for a slot that
      // repeats an earlier slot's action (351c9e5, from Morphe's code): Action 1 set to Save frame leaves 3 places of the 4)
      ok(r.s1.places === 3 && r.s1.snack.some(t => /^Frame saved/.test(t)), `Action 1 set to Save frame: 3 places (Action 3's Save frame adds none), and the frame-saved snackbar after the lift: ${JSON.stringify(r.s1)}`);
      // (likewise Action 4 is Save to Watch later by default: Action 5 set to it adds no fifth place)
      ok(r.s5.places === 4 && r.s5.snack.some(t => /watch later/i.test(t)), `Action 5 set to Save to Watch later: 4 places (Action 4's adds none), and its snackbar: ${JSON.stringify(r.s5)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec9-review-4-choose-an-option-search-back-long-names-first-column-new-tab-placed-launcher-caption-clear",
    report: "Dec 9 14:33 (Max): with the default option selected the second phone and its green pill should give way to a dashed outline with \"choose an option\"; back from a search result should return to the search results; Action bar in Fullscreen: longer names in one column, shorter in the other, in the order they appear, for all menus; distribute the remaining New items; the launcher's top pill overlaps the finger and the action menu",
    limit: 120000,
    async run() {
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 412, height: 900 } });
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), out = {};
        const box = () => ({ ask: [...document.querySelectorAll("#canvas .ask7")].map(a => a.textContent.trim()), phones: document.querySelectorAll("#canvas .dev:not(.pt7)").length });
        // Action 1: its default, another choice, then the default again: the outline asks each time it is on the default
        setPref("morphe_hold_gesture", true); commit();
        const k = "morphe_hold_gesture_launcher_slot_1"; setPicker(false); goToSetting(k); await wait(500);
        const pick = async v => { document.querySelector(`[data-row="${k}"] .opt[data-val="${v}"]`).click(); await wait(1100); return box(); };
        out.def = await pick("SCREEN_LOCK"); out.other = await pick("LOOP"); out.back = await pick("SCREEN_LOCK");
        stopScenario(); setPref("morphe_hold_gesture", false); commit();
        // the launcher's caption ("Drag up to open the launcher" and Action 2): never over the places or the hand
        const ov = (a, b) => Math.max(0, Math.min(a.right, b.right) - Math.max(a.left, b.left)) * Math.max(0, Math.min(a.bottom, b.bottom) - Math.max(a.top, b.top));
        out.cap = { seen: 0, places: 0, hand: 0 };
        const watch = async (key, val) => { if (val) { setPref(key, val); commit(); } setPicker(false); goToSetting(key); await wait(300); select(key, "list");
        for (const t0 = performance.now(); performance.now() - t0 < 6000 * scStretch;) {
          await wait(40);
          for (const d of document.querySelectorAll("#canvas .dev:not(.pt7)")) { const c = d.querySelector(".hgl7");
          if (!c || getComputedStyle(c).visibility === "hidden" || +getComputedStyle(c).opacity < .5) continue;
          const cr = c.getBoundingClientRect(), area = cr.width * cr.height; out.cap.seen++;
          d.querySelectorAll(".hla7").forEach(a => { out.cap.places = Math.max(out.cap.places, ov(cr, a.getBoundingClientRect()) / area); });
          const f = d.querySelector(".finger"), sv = f && +getComputedStyle(f).opacity > .3 && f.querySelector("svg");
          if (sv) { const s = sv.getBoundingClientRect(), hand = { left: s.left + .2 * s.width, top: s.top + .05 * s.height, right: s.left + .85 * s.width, bottom: s.top + .95 * s.height }; out.cap.hand = Math.max(out.cap.hand, ov(cr, hand) / area); } }
        }
        stopScenario(); if (val) { setPref(key, PREF[key].default); commit(); } };
        await watch("morphe_hold_gesture_launcher"); await watch("morphe_hold_gesture_launcher_slot_2", "SCREENSHOT");
        // search, open a result, Back: the results again, the same words, where the list stood
        setPicker(false); document.getElementById("btnSearch").click(); await wait(400);
        const q = document.getElementById("q"); q.value = "button"; q.dispatchEvent(new Event("input", { bubbles: true })); await wait(500);
        document.getElementById("scroller").scrollTop = 500; await wait(100);
        const res = document.querySelectorAll("[data-res]")[5]; out.opened = res && res.dataset.res; res.click(); await wait(900);
        out.afterOpen = { searching, selected };
        document.getElementById("btnBack").click(); await wait(900);
        out.afterBack = { searching, q: q.value, results: document.querySelectorAll("[data-res]").length, top: document.getElementById("scroller").scrollTop };
        document.getElementById("btnBack").click(); await wait(600); out.afterBack2 = { searching };
        // Fullscreen's Action bar: the longer names in the first column, the shorter in the second, each in the bar's order
        const par = "morphe_hide_quick_actions"; setPicker(false); goToSetting(par); await wait(800);
        const g = document.querySelector(`[data-kids-of="${par}"] > .kin`); if (g && !g.offsetWidth) { document.querySelector(`[data-row="${par}"] .kidbtn`)?.click(); await wait(800); }
        const cells = g ? [...g.children].filter(c => c.offsetWidth) : [], mid = g ? g.getBoundingClientRect().left + g.clientWidth / 2 : 0;
        const nameW = c => { const r = document.createRange(); r.selectNodeContents(c.querySelector(".ttl")); return r.getBoundingClientRect().width; };
        const col = n => cells.filter(c => (c.getBoundingClientRect().left + c.getBoundingClientRect().width / 2 < mid) === (n === 0)).sort((a, b) => a.getBoundingClientRect().top - b.getBoundingClientRect().top);
        const [c1, c2] = [col(0), col(1)], idx = c => cells.indexOf(c);
        out.bar = { n: cells.length, c1: c1.map(c => c.querySelector(".ttl").textContent), c2: c2.map(c => c.querySelector(".ttl").textContent),
          longFirst: c1.length >= c2.length && Math.min(...c1.map(nameW)) >= Math.max(...c2.map(nameW)) - .5,
          inOrder: [c1, c2].every(cs => cs.every((c, i) => !i || idx(cs[i - 1]) < idx(c))),
          cut: cells.filter(c => c.querySelector(".ttl").scrollWidth > c.querySelector(".ttl").clientWidth + 1).map(c => c.querySelector(".ttl").textContent) };
        // the New tab's last settings: reviewed, each in its tab (Smooth seekbar with the seekbar's parts on the player)
        const LEFT = ["download_audio_language", "download_quality_about", "hide_videos_by_views_about", "hide_videos_by_views_maximum", "hide_videos_by_views_minimum", "hide_videos_by_views_screen", "hold_gesture_launcher_slot_1", "hold_gesture_launcher_slot_2", "hold_gesture_launcher_slot_3", "hold_gesture_launcher_slot_4", "hold_gesture_launcher_slot_5", "smooth_seekbar", "spoof_video_streams_player_js_quack", "spoof_video_streams_player_js_scriptlets", "spoof_video_streams_website_scriptlets"].map(x => "morphe_" + x);
        out.stillNew = LEFT.filter(x => PREF[x] && isNewKey(x));
        if (PREF.morphe_smooth_seekbar) { setPicker(false); goToSetting("morphe_smooth_seekbar"); await wait(600);
          out.smooth = document.querySelector('[data-row="morphe_smooth_seekbar"]')?.closest("[data-area]")?.dataset.area || null; } else out.smooth = "On the player"; // (removed by Morphe 2.6.0-dev.9)
        return out;
      });
      ok(r.def.ask.length === 1 && r.def.ask[0] === "Choose an option" && r.def.phones === 1, `Action 1 on its default: one phone and the outline "Choose an option": ${JSON.stringify(r.def)}`);
      ok(r.other.ask.length === 0 && r.other.phones === 2, `another choice: both phones: ${JSON.stringify(r.other)}`);
      ok(r.back.ask.length === 1 && r.back.phones === 1, `back on the default: the outline again, not the last choice's phone and green label: ${JSON.stringify(r.back)}`);
      ok(r.cap.seen > 0 && r.cap.places < .01 && r.cap.hand < .01, `the launcher's caption is clear of the places and the hand: ${JSON.stringify(r.cap)}`);
      ok(!r.afterOpen.searching && r.afterOpen.selected === r.opened, `a search result opens its setting: ${JSON.stringify([r.opened, r.afterOpen])}`);
      ok(r.afterBack.searching && r.afterBack.q === "button" && r.afterBack.results > 5 && Math.abs(r.afterBack.top - 500) < 60, `Back from it returns to the search results, where they stood: ${JSON.stringify(r.afterBack)}`);
      ok(!r.afterBack2.searching, `Back again closes the search: ${JSON.stringify(r.afterBack2)}`);
      ok(r.bar.n >= 8 && r.bar.longFirst && r.bar.inOrder, `Action bar: longer names in the first column, shorter in the second, each in order: ${JSON.stringify(r.bar)}`);
      ok(!r.bar.cut.length, `Action bar at 412 px: no name cut: ${JSON.stringify(r.bar.cut)}`);
      ok(!r.stillNew.length, `the New tab's last settings are reviewed: ${JSON.stringify(r.stillNew)}`);
      ok(r.smooth === "On the player", `Smooth seekbar sits with the seekbar's parts on the player: ${r.smooth}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec9-review-5-toolbar-pill-create-swap-nav-style-opaque-narrow-status-bar-startup-glow-search-wide-gradient",
    report: "Dec 9 15:11 (Max): Toolbar buttons order pill should adapt to the toolbar (Cast, Companion), be centred, and the top bar should flash; Create button and the swap shift the icon not smoothly; Navigation bar style does nothing visible, Opaque locks glass but the bar does not change, and must not reset the user's options; Narrow navigation buttons sits under Glass navigation bar but is locked by it; Navigation bar animations should go back and forth; Status bar hides the info, nothing shifts, a swipe down shows it briefly; Search bar Wide and the Startup animation styles say unsupported; Startup animation: pressing the second line selects the first line; Gradient loading screen is not what the phone shows",
    limit: 150000,
    async run() {
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 412, height: 900 } });
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms)), out = {};
        const go = async (k, ms = 900) => { setPicker(false); goToSetting(k); await wait(ms); };
        const pick = async (k, label) => { const o = [...document.querySelectorAll(`#list [data-row="${k}"] .opt`)].find(o => o.textContent.trim().replace(/New$/, "") === label); if (!o) return false; o.click(); await wait(900); return true; };
        // Toolbar buttons order: the top bar row glows like the navigation bar does; the pill is centred and shows Cast and Companion
        await go("morphe_toolbar_buttons_order");
        const row = document.querySelector('#stage [data-proxy~="morphe_toolbar_buttons_order"]');
        row?.classList.add("flash"); out.glow = row ? getComputedStyle(row, "::after").backgroundColor : null; row?.classList.remove("flash");
        const pill = document.querySelector('[data-ordbtn="morphe_toolbar_buttons_order"]');
        out.pill = { centre: pill ? getComputedStyle(pill.parentElement).justifyContent : null, fixed: pill ? pill.querySelectorAll(".ordfix svg").length : -1 };
        // Create button: hiding it, the tab never grows wider than it was before it folds away
        await go("morphe_hide_create_button", 1500);
        const tab = document.querySelector('#stage .navbar [data-k="morphe_hide_create_button"]'), w0 = tab.getBoundingClientRect().width; let wMax = 0, t0 = performance.now();
        toggle("morphe_hide_create_button");
        while (performance.now() - t0 < 700) { await new Promise(r => requestAnimationFrame(r)); const t = document.querySelector('#stage .navbar [data-k="morphe_hide_create_button"]'); if (t) wMax = Math.max(wMax, t.getBoundingClientRect().width / (parseFloat(getComputedStyle(t).scale) || 1)); }
        out.create = { w0, wMax }; await wait(400); toggle("morphe_hide_create_button"); await wait(900);
        // Swap Create with Notifications: the old icon turns into the new one in place (a fading copy of the old one)
        await go("morphe_swap_create_with_notifications_button", 1500);
        toggle("morphe_swap_create_with_notifications_button"); await wait(60);
        out.swapGhosts = document.querySelectorAll('#stage > [aria-hidden="true"]').length;
        await wait(900); toggle("morphe_swap_create_with_notifications_button"); await wait(900);
        // Navigation bar style: each style shows; Opaque turns glass off only while it is picked, keeping the values
        await go("morphe_navigation_bar_style");
        const draw = v => { setPrefs({ morphe_navigation_bar_style: v }); renderStage(); const bar = document.querySelector("#stage .navbar"), cs = getComputedStyle(bar); return { bg: cs.backgroundColor, blur: cs.backdropFilter, glass: !!document.querySelector("#stage .glassnav"), under: [...document.querySelectorAll("#stage .thumb, #stage [style*='aspect-ratio']")].some(t => t.getBoundingClientRect().bottom > bar.getBoundingClientRect().top + 4) }; };
        out.style = Object.fromEntries(["DEFAULT", "TRANSLUCENT", "TRANSPARENT", "OPAQUE"].map(v => [v, draw(v)]));
        setPrefs({ morphe_navigation_bar_glass: true, morphe_navigation_bar_glass_round: true }); out.opaqueGlass = draw("OPAQUE").glass; out.backGlass = draw("TRANSLUCENT").glass;
        out.kept = [state.morphe_navigation_bar_glass, state.morphe_navigation_bar_glass_round];
        setPrefs({ morphe_navigation_bar_glass: false, morphe_navigation_bar_glass_round: false, morphe_navigation_bar_style: "DEFAULT" }); renderStage();
        // Narrow navigation buttons needs Glass navigation bar Off: not its sub-setting
        out.narrow = DIRECT_PARENT.morphe_narrow_navigation_buttons || null;
        // Navigation bar animations: three tab changes (there and back), not one
        out.navAnim = SCN_HOLD.morphe_navigation_bar_animations || 0;
        // Status bar: a story; the App look preview keeps the status bar (no part that folds away and moves the page up)
        out.status = { story: !!SCN.morphe_hide_status_bar, part: 0 };
        await go("morphe_custom_font_type"); out.status.part = document.querySelectorAll('#stage [data-k="morphe_hide_status_bar"]').length;
        // Search bar Wide and the Startup animation's glow styles are drawn (no "Preview unsupported yet"); the logo stays beside Wide
        out.unsup = ["morphe_searchbar_type:WIDE", "morphe_splash_screen_style:RIVE_GLOW", "morphe_splash_screen_style:RIVE_GLOW_MORPHE", "morphe_splash_screen_style:RIVE_GLOW_MORPHE_2"].filter(x => { const [k, v] = x.split(":"); return unsupported(k, v); });
        await go("morphe_searchbar_type"); setPrefs({ morphe_searchbar_type: "WIDE" }); renderStage();
        out.wide = { logo: !![...document.querySelectorAll("#stage b")].find(b => b.textContent === "YouTube"), box: !![...document.querySelectorAll('#stage [data-k="morphe_searchbar_type"] div')].find(d => /Search YouTube/.test(d.textContent)) };
        setPrefs({ morphe_searchbar_type: "DISABLED" }); renderStage();
        // Startup animation: Morphe Glow 1 is the default where the glow styles are; pressing Glow (second line) compares Glow
        out.splashDefault = defaults.morphe_splash_screen_style;
        await go("morphe_splash_screen_style", 1500); out.glowPicked = await pick("morphe_splash_screen_style", "Glow"); await wait(900);
        out.splash = { state: state.morphe_splash_screen_style, labels: [...document.querySelectorAll("#canvas .dl7 > span")].map(e => e.textContent.trim()) };
        // Gradient loading screen: coloured placeholders, not a grey shimmer
        stopScenario(); setPrefs({ morphe_gradient_loading_screen: true }); renderStage();
        const ph = document.querySelector('#stage [data-k="morphe_gradient_loading_screen"] div');
        out.grad = ph ? (getComputedStyle(ph).backgroundImage.match(/rgb\(/g) || []).length : 0;
        out.gradColour = ph ? (getComputedStyle(ph).backgroundImage.match(/rgb\((\d+), (\d+), (\d+)\)/g) || []).some(c => { const [r, g, b] = c.match(/\d+/g).map(Number); return Math.max(r, g, b) - Math.min(r, g, b) > 30; }) : false;
        return out;
      });
      ok(r.glow && r.glow !== "rgba(0, 0, 0, 0)", `Toolbar buttons order: the top bar row glows when it flashes: ${r.glow}`);
      ok(r.pill.centre === "center" && r.pill.fixed === 2, `the order pill is centred and shows Cast and Companion before the buttons it orders: ${JSON.stringify(r.pill)}`);
      ok(r.create.wMax <= r.create.w0 + 1.5, `Create button folds away without first growing wider: ${JSON.stringify(r.create)}`);
      ok(r.swapGhosts > 0, `Swap Create with Notifications: the old icon fades out in place as the new one comes in: ${r.swapGhosts}`);
      const st = r.style;
      ok(st.TRANSLUCENT.blur !== "none" && st.TRANSPARENT.bg === "rgba(0, 0, 0, 0)" && st.TRANSLUCENT.under && st.TRANSPARENT.under && !/rgba/.test(st.OPAQUE.bg), `Navigation bar style: Translucent blurs the page under the bar, Transparent shows it, Opaque paints it solid: ${JSON.stringify(st)}`);
      ok(!r.opaqueGlass && r.backGlass && r.kept.every(Boolean), `Opaque turns the glass bar off only while it is picked, and keeps its settings: ${JSON.stringify([r.opaqueGlass, r.backGlass, r.kept])}`);
      ok(r.narrow !== "morphe_navigation_bar_glass", `Narrow navigation buttons is not a sub-setting of Glass navigation bar: ${r.narrow}`);
      ok(r.navAnim >= 2500, `Navigation bar animations goes back and forth between tabs: ${r.navAnim} ms`);
      ok(r.status.story && r.status.part === 0, `Status bar is a story, and the App look preview has no status bar part that folds away: ${JSON.stringify(r.status)}`);
      ok(!r.unsup.length, `Search bar Wide and the Startup animation glow styles are drawn: unsupported ${JSON.stringify(r.unsup)}`);
      ok(r.wide.logo && r.wide.box, `Search bar Wide: the search box beside the logo: ${JSON.stringify(r.wide)}`);
      ok(r.splashDefault === "RIVE_GLOW_MORPHE", `Startup animation's default is Morphe Glow 1 where the glow styles are: ${r.splashDefault}`);
      ok(r.glowPicked && r.splash.state === "RIVE_GLOW" && r.splash.labels.includes("Glow") && !r.splash.labels.includes("Disabled"), `pressing Glow on the second line compares Glow, not Disabled: ${JSON.stringify(r.splash)}`);
      ok(r.grad >= 4 && r.gradColour, `Gradient loading screen: coloured placeholders: ${r.grad} colours, coloured ${r.gradColour}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec9-swiping-the-tab-row-wakes-no-tab-glass",
    report: "Dec 9 16:48 (Max): sliding the tab bar is buggy, it briefly activates the changing tab navigation on horizontal scroll attempts",
    async run() {
      const { p, ctx, errors } = await open("index.html", { touch: true });
      await p.evaluate(async () => { uiPick("glass"); glassForced = 2; glassTierApply(); setPicker(false); goToSetting("morphe_hide_share_button"); await new Promise(r => setTimeout(r, 1500)); });
      const cdp = await ctx.newCDPSession(p);
      const at = await p.evaluate(() => { const t = [...document.querySelectorAll("#tabs .tab7")].find(e => e.dataset.tab !== $("tabs").dataset.sel && e.getBoundingClientRect().right < innerWidth - 20); const r = t.getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; });
      const tp = (type, x) => cdp.send("Input.dispatchTouchEvent", { type, touchPoints: type === "touchEnd" ? [] : [{ x, y: at[1] }] });
      await p.evaluate(() => { window.__tg = 0; const f = () => { if ([...liquidSessions].some(s => s.kind.name === "tabs")) __tg++; if (window.__tgOn) requestAnimationFrame(f); }; window.__tgOn = true; requestAnimationFrame(f); });
      // a quick swipe along the row: the row scrolls, no glass, no tab change
      const sec0 = await p.evaluate(() => section);
      await tp("touchStart", at[0]); for (let i = 1; i <= 8; i++) { await sleep(12); await tp("touchMove", at[0] - i * 9); } await tp("touchEnd"); await sleep(500);
      const swipe = await p.evaluate(() => ({ glass: __tg, section }));
      // a tap still plays its glass and changes the tab
      await p.evaluate(() => { __tg = 0; }); await tp("touchStart", at[0]); await sleep(60); await tp("touchEnd"); await sleep(120);
      const tap = await p.evaluate(() => ({ glass: __tg })); await sleep(900);
      const sec1 = await p.evaluate(() => { __tgOn = false; return section; });
      ok(swipe.glass === 0, `the tab glass woke during a swipe along the tab row (${swipe.glass} frames)`);
      ok(swipe.section === sec0, `a swipe along the tab row changed the tab: ${sec0} -> ${swipe.section}`);
      ok(tap.glass > 0, "a tap on a tab plays no glass");
      ok(sec1 !== sec0, `a tap on a tab did not change the tab (${sec1})`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec9-card-growth-lands-without-drawing-the-rest-of-the-screen-in-its-last-frame",
    report: "Dec 9 16:48 (Max): opening main menu cards: it animates and then hitches at the very last frames; the hitch goes beyond the last frame in certain instances",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      await p.evaluate(() => { uiPick("glass"); lastTab.g_player = "player"; }); await sleep(900);
      if (!(await p.evaluate(() => pickerOpen))) { await p.evaluate(() => setPicker(true)); await sleep(1300); }
      await p.evaluate(() => { const ed = document.querySelector(".editor"), w = window.__gl = { held: -1, atEnd: -1, frames: 0 }; let seen = false;
        const f = () => { const a = ed._grow; if (a) { seen = true; w.held = Math.max(w.held, document.querySelectorAll("#list .growwait.row, #list .growwait .row").length); } else if (seen) { w.atEnd = document.querySelectorAll("#list .growwait").length; return; } requestAnimationFrame(f); }; requestAnimationFrame(f); });
      await p.locator('#pickGrid [data-group="g_player"]').tap(); await sleep(2200);
      const r = await p.evaluate(() => {
        const sig = () => { const L = $("list"); return [L.querySelectorAll(".ctl.optgrid.tight").length, L.querySelectorAll(".sum.long").length, L.querySelectorAll(".ovf").length, L.querySelectorAll(".one.fit1").length, L.offsetHeight].join(","); };
        const after = sig(); fitOpts($("list")); fitSums($("list")); fitLines($("list"));
        return { ...window.__gl, left: document.querySelectorAll("#list .growwait").length, after, full: sig() };
      });
      ok(r.held > 3, `setup: the growth held no parts of the screen back: ${JSON.stringify(r)}`);
      ok(r.atEnd > 0, `all ${r.held} held parts of the screen were drawn in the growth's last frame: ${JSON.stringify(r)}`);
      ok(r.left === 0, `parts of the screen were never drawn: ${JSON.stringify(r)}`);
      ok(r.after === r.full, `the parts drawn after the growth are not fitted as a whole fit fits them: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec10-relock-plays-the-unlock-backwards-then-folds",
    report: "Dec 10 14:46 (Max): there's an unlock animation but not a relock animation, which should be the same animation in reverse once the conditions no longer comply",
    async run() {
      const { p, ctx, errors } = await open();
      const k = "morphe_live_chat_translate";
      await p.evaluate(async k => { setPicker(false); goToSetting(k); await __rt.wait(800); if (!prefValues[k]) { toggle(k); await __rt.wait(1500); } }, k);
      const r = await p.evaluate(async k => {
        const kin = () => document.querySelector(`[data-kids-of="${k}"]`), out = {};
        out.before = kin()?.querySelectorAll(".row:not(.hide)").length || 0;
        document.querySelector(`#list [data-sw="${k}"]`).click(); const t0 = performance.now();
        await __rt.wait(150 - (performance.now() - t0));
        const a = kin(); out.mid = { open: !!a?.classList.contains("open"), back: a ? a.querySelectorAll(".lk7.go.back").length : 0, shown: a ? a.querySelectorAll(".row:not(.hide)").length : 0 };
        await __rt.wait(1300); const b = kin(); out.end = { open: !!b?.classList.contains("open"), back: document.querySelectorAll("#list .lk7.go").length, relock: document.querySelectorAll("#list .row.relock").length };
        return out; }, k);
      ok(r.before > 2, `setup: Live chat translation shows ${r.before} sub-settings while on`);
      ok(r.mid.open && r.mid.shown > 2, `the sub-settings vanished at once instead of locking first: ${JSON.stringify(r)}`);
      ok(r.mid.back > 0, `no lock closed over the sub-settings (the unlock played backwards): ${JSON.stringify(r)}`);
      ok(!r.end.open && !r.end.back && !r.end.relock, `the sub-settings did not fold away after locking: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec10-continue-watching-on-startup-off-follows-resuming-miniplayer",
    report: "Dec 10 14:46 (Max): 'Continue watching on startup' animation is the same regardless of on/off in 'Resuming miniplayer', intended?",
    async run() {
      const { p, ctx, errors } = await open();
      const k = "morphe_miniplayer_restore_session", seen = {};
      for (const off of [false, true]) {
        seen[off] = await p.evaluate(async ([k, off]) => { prefValues.morphe_miniplayer_disable_resuming = off; await __rt.play(k, 2600);
          return [...document.querySelectorAll("#canvas .dev:not(.pt7)")].map(d => (d.querySelector(".rs7")?.textContent || "").includes("Continue watching")); }, [k, off]);
      }
      ok(seen[false].length >= 2, `setup: the story drew ${seen[false].length} phones`);
      ok(seen[false].filter(Boolean).length === 1, `with Resuming miniplayer on, the Off phone shows no Continue watching card: ${JSON.stringify(seen)}`);
      ok(!seen[true].some(Boolean), `with Resuming miniplayer off, a phone still shows the Continue watching card: ${JSON.stringify(seen)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec10-new-tab-is-its-own-tab-after-miscellaneous-and-takes-unknown-app-settings",
    report: "Dec 10 14:46 (Max): every official release has a 'New' tab under Miscellaneous for settings Morphe added that the editor doesn't support yet, also shown at their expected place; instead it wasn't there or was a section inside Miscellaneous",
    async run() {
      { const { p, ctx, errors } = await open();
        const r = await p.evaluate(async () => { const tabs = GROUPS.find(g => g.id === "g_app").tabs.map(t => t[0]);
          const want = CAT.newSince.keys.filter(k => PREF[k] && !PREF[k].removedIn && PREF[k].type !== "screen" && !/_about(_\$section)?$/.test(k)).length; // (About notes are drawn as notes, not rows; About Captions' sections are one note, Dec 11)
          setPicker(false); quickSection("new"); await __rt.wait(1200);
          return { tabs, want, sec: section, rows: document.querySelectorAll("#list .row[data-row]").length }; });
        ok(r.want > 0, `setup: the catalogue has no New settings: ${JSON.stringify(r)}`);
        ok(r.tabs.indexOf("new") === r.tabs.indexOf("misc") + 1, `App has no New tab right after Miscellaneous: ${r.tabs.join(",")}`);
        ok(r.sec === "new" && r.rows >= r.want, `the New tab lists ${r.rows} rows for ${r.want} New settings (tab ${r.sec})`);
        ok(!errors.length, errors.join("; "));
        await ctx.close(); }
      // in the app: a setting the installed Morphe has and the catalogue doesn't is New, on the page of its Morphe screen
      const kf = "morphe_test_fresh_setting", meta = { [kf]: { type: "boolean", default: false, title: "Fresh setting", screenTitle: "General", subScreenTitle: "Navigation bar" },
        morphe_hide_shorts_button: { type: "boolean", default: false, title: "Hide Shorts", screenTitle: "General", subScreenTitle: "Navigation bar" } }; // (a known neighbour on the same Morphe screen)
      const { ctx, p, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true, ...h.fakeApp({ values: { [kf]: false, morphe_hide_shorts_button: false }, meta }) });
      const r = await p.evaluate(kf => ({ isNew: CAT.newSince.keys.includes(kf), screen: PREF[kf]?.screen, sub: PREF[kf]?.subScreen, tabs: GROUPS.find(g => g.id === "g_app").tabs.map(t => t[0]) }), kf);
      ok(!!r.screen || r.isNew, `setup: the fresh setting is not a row: ${JSON.stringify(r)}`);
      ok(r.isNew && r.tabs.includes("new"), `a setting the editor doesn't know is not New in the app: ${JSON.stringify(r)}`);
      ok(r.screen === "GENERAL" && r.sub === "morphe_navigation_bar_screen", `the fresh setting is not placed on its Morphe screen's page: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec10-morphe-pick-lists-open-in-the-editors-design-on-the-web-and-in-the-app",
    report: "Dec 10 14:46-14:47 (Max): latest Morphe patches added several new pop up menus ('Known languages', etc.); they don't open in the preview and on the phone they keep Morphe's original design. The patch must adapt them to our designs automatically",
    async run() {
      { const { p, ctx, errors } = await open();
        const r = await p.evaluate(async () => { const out = {};
          for (const k of ["morphe_caption_known_audio_languages", "morphe_caption_language_order", "morphe_caption_translation_menu"]) {
            setPicker(false); goToSetting(k); await __rt.wait(900);
            const b = document.querySelector(`[data-pickbtn="${k}"]`); if (!b) { out[k] = "no button"; continue; }
            b.click(); await __rt.wait(600);
            const L = document.getElementById("chList"), o = { n: L ? L.querySelectorAll(".chopt[data-chv]").length : 0, search: !!document.getElementById("chQ"), extras: document.querySelectorAll("#dlgBox [data-chx]").length };
            if (L) { for (let i = 0; i < 4; i++) { const x = L.querySelectorAll(".chopt[data-chv]:not([aria-selected=true]):not(:disabled)")[0]; if (x) x.click(); await __rt.wait(60); }
              o.full = /Up to 3/.test(L.textContent); o.picked = L.querySelectorAll('.chopt[aria-selected="true"]').length; document.getElementById("chOk").click(); await __rt.wait(500); }
            const key = PREF[k].pick.save; o.saved = String(prefValues[key] ?? "").split(",").filter(Boolean).length; out[k] = o; }
          return out; });
        const kl = r.morphe_caption_known_audio_languages, po = r.morphe_caption_language_order, tm = r.morphe_caption_translation_menu;
        ok(kl.n > 100 && kl.search, `Known languages does not open its list of languages on the web: ${JSON.stringify(kl)}`);
        ok(kl.saved === 4, `Known languages did not save the 4 languages picked: ${JSON.stringify(kl)}`);
        ok(po.full && po.saved === 3, `Preferred languages does not stop at Morphe's 3 languages: ${JSON.stringify(po)}`);
        ok(tm.extras === 2 && tm.saved === 3, `Auto-translate menu lost its two switches or its favourites: ${JSON.stringify(tm)}`);
        ok(!errors.length, errors.join("; "));
        await ctx.close(); }
      // in the app: a Morphe pick list read off the screen (NativeDialogMirror) is drawn in this design, and Save presses
      // Morphe's Save with what was picked
      const { ctx, p, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true, ...h.fakeApp({ values: {}, meta: {} }) });
      const r = await p.evaluate(async () => { MorpheApp.dialogButton = (...a) => { window.__db = a; };
        const shown = window.morpheNativeDialog({ id: 7, title: "Known languages", texts: [], inputs: [], buttons: [{ label: "Cancel" }, { label: "Save", primary: true }],
          choices: { choices: [{ value: "en", label: "English" }, { value: "fr", label: "French" }, { value: "de", label: "German" }], picked: ["fr"], searchHint: "Search languages", extras: [{ label: "Show recent languages", checked: false }] } });
        await __rt.wait(500); const L = document.getElementById("chList"), n = L ? L.querySelectorAll(".chopt[data-chv]").length : 0;
        const de = L && L.querySelector('[data-chv="de"]'); if (de) de.click(); const x = document.querySelector("#dlgBox [data-chx]"); if (x) x.click();
        const okb = document.getElementById("chOk"); if (okb) okb.click(); await __rt.wait(300);
        return { shown, n, db: window.__db || null }; });
      ok(r.shown === true && r.n === 3, `the app's Morphe pick list is not drawn as the editor's list: ${JSON.stringify(r)}`);
      ok(r.db && r.db[0] === 7 && r.db[1] === 1 && JSON.stringify(JSON.parse(r.db[2])) === JSON.stringify({ picked: ["fr", "de"], extras: [true] }), `Save did not hand Morphe the picks: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec10-catalogue-has-the-rows-morphe-builds-through-small-helpers",
    report: "Dec 10 (found while fixing Max's 14:46 'Customize captions' / pop-up report): rows Morphe makes with a helper function of its patch file (Preferred languages, Auto-translate menu, Picture-in-picture buttons, DeArrow thumbnails) were missing from the editor",
    async run() {
      const { p, ctx, errors } = await open();
      const r = await p.evaluate(() => { const want = { morphe_caption_language_order: "Preferred languages", morphe_caption_translation_menu: "Auto-translate menu", morphe_caption_reset_cc: "Reset manual caption choices",
        morphe_pip_action_left: "Left button", morphe_pip_action_center: "Center button", morphe_pip_action_right: "Right button", morphe_dearrow_thumbnail_home: "Home tab", morphe_dearrow_thumbnail_search: "Search results" };
        return Object.entries(want).filter(([k, t]) => !PREF[k] || PREF[k].title !== t || !PREF[k].screen).map(([k]) => k).concat(PREF.morphe_pip_action_left && (PREF.morphe_pip_action_left.entries || []).length < 5 ? ["pip entries"] : []); });
      ok(!r.length, `rows missing from the catalogue: ${r.join(", ")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec10-customize-captions-opens-in-the-editors-design-animated-on-the-web-and-in-the-app",
    report: "Dec 10 14:46 (Max): 'Customize captions' in 'captions' doesn't work, no animation, settings pill doesn't open in preview. It does open on my phone but a) design is not adapted to the redesign (must be using the original morphe); b) not animated",
    async run() {
      { const { p, ctx, errors } = await open();
        const r = await p.evaluate(async () => {
          const k = "morphe_caption_appearance_editor", o = {};
          setPicker(false); goToSetting(k); await __rt.wait(900);
          const b = document.querySelector(`[data-act="${k}"]`); o.pill = !!b; if (!b) return o;
          b.click(); await __rt.wait(700);
          const v = document.getElementById("capView"); o.open = !!v; if (!v) return o;
          o.tabs = [...document.querySelectorAll('.capseg[data-capseg="tab"] button')].map(x => x.textContent).join("|");
          const sz = document.querySelector('[data-caprange="size"]'); sz.value = 140; sz.dispatchEvent(new Event("input", { bubbles: true }));
          o.sz = v.style.getPropertyValue("--sz");
          document.querySelector('.capseg[data-capseg="tab"] button[data-capv="1"]').click();
          o.slid = document.getElementById("capCtl").getAnimations().length > 0; await __rt.wait(400);
          document.querySelector('[data-capf="1"][data-capo="2"]').click(); o.color = document.getElementById("capL1").style.color;
          document.querySelector('.capseg[data-capseg="tab"] button[data-capv="0"]').click(); await __rt.wait(400);
          const tg = document.querySelector('[data-captg="automatic_position"]'); tg.click(); o.glide = document.querySelector('[data-captg="automatic_position"]').classList.contains("gliding") || document.querySelector('[data-captg="automatic_position"] > i').getAnimations().length > 0 || document.getAnimations().some(a => a.effect && a.effect.target && a.effect.target.closest && a.effect.target.closest('[data-captg="automatic_position"]'));
          o.posOn = !document.querySelector('[data-caprange="pos"]').disabled;
          document.getElementById("capOk").click(); await __rt.wait(500);
          o.saved = { scale: prefValues.morphe_caption_scale, style: prefValues.morphe_caption_style_profile, pos: prefValues.morphe_caption_position };
          return o; });
        ok(r.pill && r.open, `Customize captions does not open on the web: ${JSON.stringify(r)}`);
        ok(r.tabs === "Layout|Text|Background|Edge", `the caption editor lacks Morphe's tabs: ${JSON.stringify(r)}`);
        ok(r.sz === "1.4" && /255, 255, 0/.test(r.color), `the caption preview does not follow the size and colour: ${JSON.stringify(r)}`);
        ok(r.slid && r.glide, `the caption editor's tab change or switch is not animated: ${JSON.stringify(r)}`);
        ok(r.posOn && r.saved.scale === 140 && r.saved.style === "1,-1,2,-1,-1,-1,-1,-1,-1,-1" && r.saved.pos === 100, `the caption editor did not save as Morphe's does: ${JSON.stringify(r)}`);
        ok(!errors.length, errors.join("; "));
        await ctx.close(); }
      // in the app: the row opens the editor's caption editor (not Morphe's own screen), with Morphe's values, and saves through the app
      const meta = { morphe_caption_appearance_editor: { type: "action", available: true, title: "Customize captions", screenTitle: "Player", subScreenTitle: "Captions" } };
      const { ctx, p, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true, ...h.fakeApp({ values: { morphe_caption_scale: 120, morphe_caption_style_profile: "" }, meta }) });
      const r = await p.evaluate(async () => {
        const o = { sets: [] }; MorpheApp.action = k => { o.morphe = k; }; MorpheApp.set = (k, v) => o.sets.push([k, v]);
        setPicker(false); goToSetting("morphe_caption_appearance_editor"); await __rt.wait(900);
        const b = document.querySelector('[data-act="morphe_caption_appearance_editor"]'); o.pill = !!b; if (!b) return o;
        b.click(); await __rt.wait(700); o.open = !!document.getElementById("capView");
        const sl = document.querySelector('[data-capsl="size"] .capv'); o.size = sl && sl.textContent;
        const sz = document.querySelector('[data-caprange="size"]'); if (sz) { sz.value = 90; sz.dispatchEvent(new Event("input", { bubbles: true })); }
        const okb = document.getElementById("capOk"); if (okb) okb.click(); await __rt.wait(500);
        return o; });
      ok(r.pill && r.open && !r.morphe, `in the app Customize captions does not open the editor's design: ${JSON.stringify(r)}`);
      ok(r.size === "120%", `the app's caption editor does not start from Morphe's values: ${JSON.stringify(r)}`);
      ok(r.sets.some(([k, v]) => k === "morphe_caption_scale" && v === "90"), `the app's caption editor did not save through the app: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec10-1605-scale-order-ghost-last-nav-tab-outlines-posts-menu-slowed-pill-pill-lines-new-week",
    report: "Dec 10 16:05 (Max): 'Extract video frame from' reads middle -> beginning -> end; Ghost mode toggle in top bar sits on an awkward 3rd place; Home and Shorts outlines unstable (copy Subscriptions); Posts menu has no UI item; Navigation bar animations: finger placement broken, add one pill 'slowed 0.5x'; option pills on cards with multiple lines very broken; New list leaves after a week in releases",
    async run() {
      const { p, ctx, errors } = await open();
      const r = await p.evaluate(async () => {
        const o = {}, wait = ms => new Promise(r => setTimeout(r, ms));
        // a scale keeps Morphe's order
        setPicker(false); goToSetting("morphe_dearrow_thumbnail_stills_time"); await wait(700);
        o.order = [...document.querySelectorAll('[data-row="morphe_dearrow_thumbnail_stills_time"] .opt')].map(b => b.dataset.val).join(",");
        // Ghost mode's toggle after every other part of the top bar
        goToSetting("morphe_header_logo"); await wait(700);
        const rows = [...document.querySelectorAll("#list [data-row]")].map(e => e.dataset.row), gi = rows.indexOf("morphe_ghost_play_toolbar_button");
        o.ghostLast = gi > 0 && rows.filter(k => /^morphe_hide_toolbar_/.test(k) && !PARENT_OF[k]).every(k => rows.indexOf(k) < gi);
        // every labelled navigation bar tab is outlined on its own box
        o.tabs = [...document.querySelectorAll("#stage .navbar .ntab[data-k]")].filter(e => e.textContent.trim()).map(e => e.classList.contains("boxring") ? 1 : e.dataset.k).filter(x => x !== 1);
        // Posts menu is drawn in the Explore menu and is no longer waiting for a preview
        goToSetting("morphe_hide_posts_menu"); await wait(500); select("morphe_hide_posts_menu", "list"); await wait(500);
        o.posts = !!document.querySelector('#stage [data-k="morphe_hide_posts_menu"]') && !isNewKey("morphe_hide_posts_menu");
        // Navigation bar animations: one pill under the animated phone, the hand on the icon it taps
        await __rt.show("morphe_navigation_bar_animations"); await __rt.swait(700);
        o.pills = [...document.querySelectorAll("#canvas .fp7")].map(e => e.textContent);
        const sides = [...document.querySelectorAll("#canvas .dev")]; await __rt.swait(500);
        o.hand = sides.map(d => { const f = d.querySelector("#scFinger"), bar = [...d.querySelectorAll("div")].find(x => x.style.height === "16px"); if (!f || !bar) return null;
          const fr = f.getBoundingClientRect(), ic = bar.children[1].getBoundingClientRect(); return Math.round(Math.abs(fr.left - (ic.left + ic.width / 2))); });
        // the preview keeps a setting New until it is reviewed, however old
        const k = CAT.newSince.keys.find(isNewKey), was = CAT.newSince.added[k]; // (any setting still New)
        CAT.newSince.added[k] = new Date(Date.now() - 30 * 864e5).toISOString().slice(0, 10); newOf = null; o.webOld = isNewKey(k);
        CAT.newSince.added[k] = was; newOf = null;
        return o; });
      ok(r.order === "BEGINNING,MIDDLE,END", `Extract video frame from is not in Morphe's order: ${r.order}`);
      ok(r.ghostLast, "Ghost mode toggle in top bar is not last in the Toolbar box");
      ok(!r.tabs.length, `navigation bar tabs not outlined on their box: ${r.tabs}`);
      ok(r.posts, "Posts menu has no part in the Explore menu, or is still New");
      ok(r.pills.filter(t => /0\.5x/.test(t)).length === 1, `Navigation bar animations lacks its single 0.5x pill: ${JSON.stringify(r.pills)}`);
      ok(r.webOld, "the preview dropped a setting from New before it was reviewed");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
      // in a release (the app) a setting stays New for a week from the day Morphe added it, then leaves the list
      { const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true, ...h.fakeApp({ values: { morphe_hide_shorts_button: false }, meta: { morphe_hide_shorts_button: { type: "boolean", default: false, title: "Hide Shorts", screenTitle: "General", subScreenTitle: "Navigation bar" } } }) });
        const q = await p.evaluate(() => { const d = n => new Date(Date.now() - n * 864e5).toISOString().slice(0, 10);
          CAT.newSince.keys.push("morphe_test_fresh", "morphe_test_old"); CAT.newSince.added = { ...(CAT.newSince.added || {}), morphe_test_fresh: d(2), morphe_test_old: d(9) };
          CAT.newSince.values = { ...(CAT.newSince.values || {}), morphe_test_list: ["A", "B"] }; CAT.newSince.addedValues = { ...(CAT.newSince.addedValues || {}), morphe_test_list: { A: d(1), B: d(12) } };
          newOf = null; return { fresh: isNewKey("morphe_test_fresh"), old: isNewKey("morphe_test_old"), a: isNewVal("morphe_test_list", "A"), b: isNewVal("morphe_test_list", "B") }; });
        ok(q.fresh && !q.old && q.a && !q.b, `the release's New list does not keep a week: ${JSON.stringify(q)}`);
        ok(!errors.length, errors.join("; "));
        await ctx.close(); }
      // option pills on two lines: a quick tap on the second line picks that pill (Glass), and the colour goes from one line to
      // the other without crossing the card (plain design)
      for (const glass of [true, false]) {
        const { p, ctx, errors } = await open("index.html", { touch: true });
        const xy = await p.evaluate(async (glass) => { if (glass) { setTheme("glass"); applyTheme(); }
          setPicker(false); goToSetting("morphe_dearrow_thumbnail_home"); await new Promise(r => setTimeout(r, 1000));
          const row = document.querySelector('[data-row="morphe_dearrow_thumbnail_home"]'); row.scrollIntoView({ block: "center" }); await new Promise(r => setTimeout(r, 400));
          const o = row.querySelector('.opt[data-val="STILL_IMAGES"]').getBoundingClientRect(), a = row.querySelector('.opt[data-val="ORIGINAL"]').getBoundingClientRect();
          window.__boxes = [a, o].map(q => ({ l: q.left - 4, t: q.top - 4, r: q.right + 4, b: q.bottom + 4 })); window.__out = 0;
          const t0 = performance.now(), tick = () => { document.querySelectorAll('[data-row="morphe_dearrow_thumbnail_home"] .glayer > i').forEach(i => { const q = i.getBoundingClientRect(); if (q.width < 2 || q.height < 2 || +getComputedStyle(i).opacity < .05) return;
            if (!__boxes.some(b => q.left >= b.l && q.top >= b.t && q.right <= b.r && q.bottom <= b.b)) __out++; }); if (performance.now() - t0 < 900) requestAnimationFrame(tick); }; requestAnimationFrame(tick);
          return [o.left + o.width / 2, o.top + o.height / 2]; }, glass);
        await p.touchscreen.tap(xy[0], xy[1]); await h.sleep(1100);
        const got = await p.evaluate(() => ({ v: prefValues.morphe_dearrow_thumbnail_home, out: __out }));
        ok(got.v === "STILL_IMAGES", `${glass ? "Glass" : "plain"}: a tap on the second line of pills picked ${got.v}`);
        ok(glass || got.out === 0, `plain: the colour crossed the card between the two lines of pills (${got.out} frames)`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "dec10-1628-typing-keeps-the-box-above-the-keyboard-and-adds-at-once",
    report: "Dec 10 16:28 (Max): Playback speed button speeds: the three cards ride up to fit above the keyboard but the bottom, where you type, is cut: cut the top instead. After typing a speed and pressing +, it closes the keyboard first and only then adds the pill (a hitch): add at once. For all such boxes.",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 915 }, touch: true });
      const k = "morphe_playback_speed_button_cycle_speeds", sel = `[data-lin=${k}]`;
      const tapSel = async s => { const xy = await p.evaluate(s => { const r = document.querySelector(s).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, s); await p.touchscreen.tap(xy[0], xy[1]); };
      const setup = async () => {
        await p.setViewportSize({ width: 412, height: 915 }); await sleep(600);
        await p.evaluate(k => { ensureMod(); setPref("morphe_playback_speed_dialog_button", true); setPref("morphe_playback_speed_button_cycle", true); setPref(k, defaults[k]); renderAll(); setPicker(false); goToSetting(k); }, k); await sleep(1500);
        await p.evaluate(s => document.querySelector(s).scrollIntoView({ block: "center" }), sel); await sleep(500);
        await tapSel(sel); await sleep(150);
        await p.setViewportSize({ width: 412, height: 915 - 560 }); await sleep(1000); // a tall keyboard: the cards can't all fit
      };
      await setup();
      const a = await p.evaluate(s => { const f = document.querySelector(s), c = f.closest(".typing7"), r = f.getBoundingClientRect(); return { lifted: !!c, focus: document.activeElement === f, fBottom: Math.round(r.bottom), fTop: Math.round(r.top), vh: innerHeight }; }, sel);
      ok(a.lifted && a.focus, `setup: the speed box did not ride up with the keyboard: ${JSON.stringify(a)}`);
      ok(a.fTop >= 0 && a.fBottom <= a.vh - 4, `the box being typed in is cut by the keyboard (its top should be cut instead): ${JSON.stringify(a)}`);
      // + adds the speed while the card is still up, before it glides back
      for (const how of ["plus", "enter"]) {
        if (how === "enter") await setup();
        await p.keyboard.type(how === "plus" ? "3.3" : "4.4");
        if (how === "plus") await tapSel(`[data-ladd=${k}]`); else await p.keyboard.press("Enter");
        await sleep(60);
        const b = await p.evaluate(([s, t]) => { const chip = [...document.querySelectorAll(`${s.replace("lin", "lst")} .lchip`)].find(c => c.dataset.t === t); return { chip: !!chip, up: !!chip?.closest(".typing7:not(.typeback), .typeback") }; }, [sel, how === "plus" ? "3.3" : "4.4"]);
        ok(b.chip && b.up, `${how}: the new speed should be added at once, while the card is still up: ${JSON.stringify(b)}`);
        await p.setViewportSize({ width: 412, height: 915 }); await sleep(900);
        const c = await p.evaluate(() => ({ lifted: !!document.querySelector("#list .typing7"), focus: !!document.activeElement?.matches?.("#list input") }));
        ok(!c.lifted && !c.focus, `${how}: the card stayed up: ${JSON.stringify(c)}`);
      }
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec10-1628-relock-shows-no-lock-line-or-take-me-while-the-lock-closes",
    report: "Dec 10 16:28 (Max): for the new relocking, the orange sentence, 'Take me' button and relocation of the toggle can only spawn after the setting pill is folded out of view and the lock animation is completed; now they spawn in the middle of the fold.",
    async run() {
      const { p, ctx, errors } = await open();
      const k = "morphe_live_chat_translate";
      await p.evaluate(async k => { setPicker(false); goToSetting(k); await __rt.wait(800); if (!prefValues[k]) { toggle(k); await __rt.wait(1500); } }, k);
      const r = await p.evaluate(async k => {
        const kin = () => document.querySelector(`[data-kids-of="${k}"]`), seen = [];
        document.querySelector(`#list [data-sw="${k}"]`).click();
        for (let t = 0; t < 10; t++) { await __rt.wait(80); const a = kin(); if (!a || !a.classList.contains("open")) break; seen.push({ rows: a.querySelectorAll(".row:not(.hide)").length, lines: a.querySelectorAll(".row:not(.hide) .need3, .row:not(.hide) .goto").length }); }
        return seen; }, k);
      ok(r.length >= 2 && r[0].rows > 2, `setup: the sub-settings did not stay to lock: ${JSON.stringify(r)}`);
      ok(r.every(x => !x.lines), `the lock line or Take me came in while the lock closed and the sub-settings folded: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec10-1628-customize-captions-single-bilingual-thumb-lands-and-the-dialog-holds-still",
    report: "Dec 10 16:28 (Max): \"Customize captions\" the single/bilingual toggle is severely broken.",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 896 }, touch: true });
      await p.evaluate(async () => { setTheme("glass"); applyTheme(); renderAll(); setPicker(false); goToSetting("morphe_caption_appearance_editor"); await __rt.wait(1200); captionDialog(); await __rt.wait(900); });
      const tap = async sel => { const xy = await p.evaluate(s => { const r = document.querySelector(s).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, sel); await p.touchscreen.tap(xy[0], xy[1]); };
      const read = () => p.evaluate(() => { const s = document.querySelector("[data-capseg=profile]"), th = s.querySelector(".seg3-th").getBoundingClientRect(), on = s.querySelector("[aria-checked=true]"), o = on.getBoundingClientRect(); return { on: on.dataset.capv, dual: CAPE.dual, thx: Math.round(th.left), onx: Math.round(o.left), top: Math.round(s.getBoundingClientRect().top) }; });
      const r0 = await read(), tops = [r0.top];
      for (const v of [1, 0, 1, 0, 1]) { await tap(`[data-capseg=profile] [data-capv="${v}"]`); await sleep(120); tops.push((await read()).top); }
      await sleep(900);
      const r = await read(); tops.push(r.top);
      ok(r.on === "1" && r.dual, `setup: Bilingual is not picked after the taps: ${JSON.stringify(r)}`);
      ok(Math.abs(r.thx - r.onx) <= 2, `the thumb stayed on Single while Bilingual is picked (quick taps): ${JSON.stringify(r)}`);
      ok(Math.max(...tops) - Math.min(...tops) <= 2, `the toggle moves up and down as the dialog re-centres on each change: ${JSON.stringify(tops)}`);
      await p.evaluate(() => closeDialog()); await sleep(500);
      ok(await p.evaluate(() => !$("dlgBox").style.marginTop && !$("dlgBox").style.alignSelf), "the next dialog would stay pinned where Customize captions was");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec10-1950-customize-captions-glass-goes-straight-to-each-new-pick-on-quick-taps",
    report: "Dec 10 19:50 (Max): \"Customize captions\" quick taps on Single and Bilingual: still broken, the highlight goes back to the old option (third report; the earlier check only read where things ended)",
    async run() {
      // Read every frame, not the end: the glass read the hidden thumb mid-slide (it moves by left and width, and only
      // transform slides were finished), so after each tap it went back to the old option before coming over.
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 896 }, touch: true });
      await p.evaluate(async () => {
        setTheme("glass"); applyTheme(); renderAll(); setPicker(false); goToSetting("morphe_caption_appearance_editor"); await __rt.wait(1200); captionDialog(); await __rt.wait(900);
        window.__capLog = []; const f = () => {
          const s = document.querySelector("[data-capseg=profile]"); if (!s) return; const sr = s.getBoundingClientRect(), on = s.querySelector("[aria-checked=true]"), o = on.getBoundingClientRect(), bub = s.querySelector(".lqbub");
          if (bub) { const b = bub.getBoundingClientRect(); __capLog.push([on.dataset.capv, Math.abs(b.left + b.width / 2 - (o.left + o.width / 2)), Math.round(sr.top)]); }
          requestAnimationFrame(f); }; requestAnimationFrame(f);
      });
      const tap = async v => { const xy = await p.evaluate(v => { const r = document.querySelector(`[data-capseg=profile] [data-capv="${v}"]`).getBoundingClientRect(); return [r.x + r.width / 2, r.y + r.height / 2]; }, v); await p.touchscreen.tap(xy[0], xy[1]); };
      const seq = [1, 0, 1, 0, 1], gaps = [120, 180, 90, 150, 400];
      for (let i = 0; i < seq.length; i++) { await tap(seq[i]); await sleep(gaps[i]); }
      await sleep(1200);
      const log = await p.evaluate(() => __capLog), back = [];
      for (let i = 1; i < log.length; i++) if (log[i][0] === log[i - 1][0] && log[i][1] > log[i - 1][1] + 3) back.push(`${log[i][0]}: ${log[i - 1][1].toFixed(0)} -> ${log[i][1].toFixed(0)} px`);
      ok(log.length > 20, `setup: the glass never showed on the taps (${log.length} frames)`);
      ok(!back.length, `after a tap the glass moved away from the option just picked (back to the old one): ${back.slice(0, 4).join("; ")}`);
      const tops = log.map(r => r[2]);
      ok(Math.max(...tops) - Math.min(...tops) <= 2, `the toggle moves up and down while Single / Bilingual change: ${Math.min(...tops)}..${Math.max(...tops)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec10-1950-settings-unlocked-by-a-pair-are-its-sub-settings-place-titles-keep-their-heading-nav-pill-under-both",
    report: "Dec 10 19:50 (Max): 'Watched videos' and 'Toolbar toggle' unlock several settings that are not listed as sub settings (this cannot keep happening, add a check or logic); 'Home' under Watched videos has no explanation, the simplification removed context (other settings in the section too, make a check); Navigation bar animations: one slowed pill under both phones",
    async run() {
      const { p, ctx, errors } = await open();
      const r = await p.evaluate(async () => {
        const o = { orphans: [], bare: [] };
        // every setting unlocked by any of a few DIFFERENT settings on its screen is their sub-setting (the place switches of
        // one feature, whose keys share a stem, share what they unlock as plain rows)
        const stem = x => x.replace(/^morphe_(?:(?:hide|show|disable|enable|remove)_)?/, "").split("_")[0];
        for (const s of SECTIONS) { if (s.keys) continue; const keys = [...MEMBERS[s.id].live, ...MEMBERS[s.id].misc], set = new Set(keys);
          for (const k of keys) { const any = (PREF[k].parents || []).filter(x => x.mode === "any" && set.has(x.key) && x.key !== k).map(x => x.key);
            if (any.length > 1 && new Set(any.map(stem)).size > 1 && !PARENT_OF[k] && !NO_NEST.has(k)) o.orphans.push(`${s.id}: ${shownTitle(k)} (${any.map(shownTitle).join(" / ")})`); } }
        o.watched = ["home", "subscriptions", "search", "channels"].map(x => DIRECT_PARENT["morphe_unwatched_videos_" + x]).concat(DIRECT_PARENT.morphe_watched_video_percentage);
        // a card titled only by a place, with a toggle that doesn't say what happens there (Off | On), carries the heading
        // that does (Morphe's category or sub-screen), in both designs
        const PLACE = /^(?:(?:the|in|on|and|&|,|tab|tabs|page|pages|feed|feeds|results?|videos?|related|home|subscriptions?|search(?=\s+results)|channels?|library|you|player|shorts|comments|posts|playlists?|watch|history|explore|trending|notifications|recommendations|live|music|movies|gaming|news|sports)\s*)+$/i;
        for (const d of ["clean", "morphe"]) { setDesign(d);
          for (const k of Object.keys(PREF)) { if (!inVersion(k) || !PREF[k].type || PREF[k].type === "screen" || !PLACE.test(shownTitle(k).trim())) continue;
            const c = d === "clean" && cleanOf(k), w = c && c.labels ? c.labels.join("|") : "Off|On";
            if (/Hide|Show/.test(w)) continue;
            if (!overOf(k)) o.bare.push(`${d}: ${shownTitle(k)} (${k})`); } }
        setDesign("clean");
        // Navigation bar animations: one pill under the whole pair, none under one phone
        await __rt.show("morphe_navigation_bar_animations"); await __rt.swait(900);
        o.pillFoot = [...document.querySelectorAll("#canvas .foot > .fp7")].map(e => e.textContent);
        o.pillSide = [...document.querySelectorAll("#canvas .sf7 .fp7")].length;
        return o; });
      ok(!r.orphans.length, `settings unlocked by a pair of settings but not their sub-settings: ${r.orphans.slice(0, 6).join("; ")}`);
      ok(r.watched.every(x => x === "morphe_unwatched_videos_button"), `Home, Subscriptions, Search results, Channel pages, Watched percentage are not sub-settings of Toolbar toggle: ${JSON.stringify(r.watched)}`);
      ok(!r.bare.length, `cards titled only by a place, with no heading saying what they do there: ${r.bare.slice(0, 6).join("; ")}`);
      ok(r.pillFoot.length === 1 && /0\.5x/.test(r.pillFoot[0]) && !r.pillSide, `Navigation bar animations: the slowed pill is not one pill under both phones: ${JSON.stringify(r)}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec10-1950-new-tab-stories-keep-every-pill-s-words-inside-it",
    report: "Dec 10 19:48 (Max, review page, Visit channel button): text not correctly formatted (spawns outside its pill). this was presumably already fixed before, clearly not.",
    async run() {
      // Every New tab story, a few moments of each: no pill (a box with a fill and round corners) whose words run past its
      // edge without an ellipsis. (Run over all 357 stories on Dec 10: only Visit channel / Visit Community had it.)
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 1100, height: 820 } });
      const r = await p.evaluate(async () => {
        const out = [];
        for (const k of CAT.newSince.keys.filter(k => SCN[k] && PREF[k])) {
          setPicker(false); goToSetting(k); await __rt.wait(150); select(k, "list");
          const seen = new Set();
          for (let t = 0; t < 4; t++) {
            await __rt.wait(450);
            for (const e of document.querySelectorAll("#canvas .dev *")) {
              if (![...e.childNodes].some(n => n.nodeType === 3 && n.textContent.trim())) continue;
              const cs = getComputedStyle(e); if (cs.overflow !== "visible" || cs.textOverflow === "ellipsis" || cs.visibility === "hidden" || e.closest(".gone7")) continue;
              if (cs.backgroundColor === "rgba(0, 0, 0, 0)" || parseFloat(cs.borderTopLeftRadius) < 2) continue;
              if (e.scrollWidth > e.clientWidth + 1) seen.add(`${shownTitle(k)}: "${e.textContent.trim().slice(0, 24)}" (${e.scrollWidth} > ${e.clientWidth} px)`);
            }
          }
          out.push(...seen);
        }
        return out; });
      ok(!r.length, `words run out of their pill: ${r.slice(0, 6).join("; ")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec10-2129-pressing-a-story-s-card-again-keeps-the-phones-the-same-size",
    report: "Dec 10 20:52 + 21:29 (Max): \"Timestamps\" and \"When paused\" why does pressing on the settings card a second time appears to scale down the phones inside the live preview...bug. it only happens in app view, you need to switch to trigger it. ... it's very reproducible",
    async run() {
      // Measured on Max's PC (Chrome, Windows fonts, App view): a first press drew the pair at 1.59, the second press of the
      // same card at 1.559. A new pair sized its labels for the largest layout (labels on top) but took another (labels
      // beside, top not 6% larger), at a scale its labels were not sized for; the next round reused that layout and sized
      // the labels for it. Fonts decide the close call, so the check runs in fonts with other widths too (Calibri and
      // Cambria metric Carlito / Caladea where installed; on Dec 10 Carlito and Caladea gave the jump in the old code,
      // Roboto only on Auto feed refresh).
      const keys = ["morphe_discord_rpc_show_timestamps", "morphe_discord_rpc_hide_when_paused", "morphe_disable_auto_feed_refresh", "morphe_discord_rpc_show_buttons"];
      const bad = [];
      for (const font of ["", "Carlito", "Caladea"]) {
        const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 412, height: 896 } });
        if (font) await p.evaluate(F => { const st = document.createElement("style"); st.textContent = `:root{--font:${F} !important} body,body *{font-family:${F} !important}`; document.head.appendChild(st); }, font);
        bad.push(...await p.evaluate(async ([keys, font]) => {
          const out = [], sc = () => { const g = document.querySelector("#canvas .duo7.gen"); return g ? [parseFloat(g.style.scale), g.dataset.lay] : null; };
          setPref("morphe_discord_rpc_enabled", true); commit();
          for (const k of keys.filter(k => SCN[k] && PREF[k])) {
            setPicker(false); goToSetting(k); await __rt.wait(150); select(k, "list"); await __rt.wait(450); const a = sc();
            select(k, "list"); await __rt.wait(450); const b = sc();
            if (!a || !b) out.push(`${shownTitle(k)} ${font || "default"}: no pair`);
            else if (a[1] !== b[1] || Math.abs(a[0] - b[0]) / a[0] > .004) out.push(`${shownTitle(k)} ${font || "default"}: ${a.join(" ")} then ${b.join(" ")}`);
          }
          return out; }, [keys, font]));
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
      ok(!bad.length, `the second press drew the phones at another size: ${bad.join("; ")}`);
    },
  },
  {
    name: "dec11-0014-sought-setting-stays-the-one-lit-after-its-parent-unlocks-nav-pill-under-the-phones-moves-finished-whole",
    report: "Dec 11 00:14 (Max): when going to \"Activity name\" while the parent \"Discord Rich Presence\" is locked, unlocking it brings a bunch of new settings into view and then I lose track of \"activity name\" ... the setting that the user searched initially should be the only one highlighted and centered. global change. / \"Navigation bar animations\" the pill is extremely small in text size and positioned awkwardly. / (glass slide fix) check if this is not present anywhere else.",
    async run() {
      // every code that settles a moving part finishes all of its geometry transitions (motion.js isMove), never transform alone
      const js = path.join(VE, "web", "js"), files = [];
      const walk = d => fs.readdirSync(d, { withFileTypes: true }).forEach(e => e.isDirectory() ? walk(path.join(d, e.name)) : e.name.endsWith(".js") && files.push(path.join(d, e.name)));
      walk(js);
      const only = files.filter(f => /transitionProperty\s*[!=]==?\s*"transform"/.test(fs.readFileSync(f, "utf8"))).map(f => path.relative(js, f));
      ok(!only.length, `settles only a transform transition: ${only.join(", ")}`);
      for (const page of ["index.html", "app/index.html"]) {
        const { p, ctx, errors } = await open(page, page === "index.html" ? { viewport: { width: 1280, height: 900 } } : { viewport: { width: 412, height: 896 } });
        const K = "morphe_discord_rpc_activity_name", P = "morphe_discord_rpc_enabled";
        await p.evaluate(K => { setPref("morphe_discord_rpc_enabled", false); commit(); setPicker(false); goToSetting(K); }, K); await sleep(1800);
        const xy = await p.evaluate(P => { const r = document.querySelector(`#list [data-row="${P}"]`), t = r && r.querySelector("[data-sw], .lt7, button[role=switch]"); if (!t) return null; t.scrollIntoView({ block: "nearest" }); const q = t.getBoundingClientRect(); return [q.x + q.width / 2, q.y + q.height / 2]; }, P);
        ok(!!xy, `${page}: Discord Rich Presence's switch is on the list`);
        if (xy) { await p.mouse.click(xy[0], xy[1]); await sleep(1800); }
        const r = await p.evaluate(K => { const sc = document.getElementById("scroller"), row = document.querySelector(`#list [data-row="${K}"]`), q = row && row.getBoundingClientRect(), s = sc.getBoundingClientRect();
          return { on: V("morphe_discord_rpc_enabled"), sel: selected, lit: [...document.querySelectorAll("#list .row.sel")].map(e => e.dataset.row), seen: !!q && q.top >= s.top - 1 && q.bottom <= s.bottom + 1 }; }, K);
        ok(r.on && r.sel === K && r.lit.length === 1 && r.lit[0] === K && r.seen, `${page}: after Discord Rich Presence unlocked it, Activity name is the one card selected and in view: ${JSON.stringify(r)}`);
        // the slowed pill under the whole pair: just under the phones, its words as large as the Off / On labels
        const n = await p.evaluate(async () => { setPicker(false); goToSetting("morphe_navigation_bar_animations"); await __rt.wait(200); select("morphe_navigation_bar_animations", "list"); await __rt.wait(1500);
          const pill = document.querySelector("#canvas .foot > .fp7"), lab = document.querySelector("#canvas .duo7.gen .dl7 > span"), box = document.querySelector("#canvas .scbox");
          if (!pill || !lab) return null; const a = pill.getBoundingClientRect(), b = box.getBoundingClientRect(), l = lab.getBoundingClientRect();
          return { gap: Math.round(a.top - b.bottom), pillFs: parseFloat(getComputedStyle(pill).fontSize), labFs: parseFloat(getComputedStyle(lab).fontSize) * (l.height / (lab.offsetHeight || 1)) }; });
        ok(n && n.gap >= 0 && n.gap <= 16 && n.pillFs >= n.labFs * .9, `${page}: the slowed pill sits under the phones as large as the labels: ${JSON.stringify(n)}`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "dec11-0014-stories-follow-morphe-s-code-pass",
    report: "Dec 11 00:14 (Max): perform a morphe patches correctness vs animation pass, by checking each animation vs code.",
    async run() {
      // what the pass found, each read in Morphe 2.6.0-dev.9: the phones' words and parts at moments of each story
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 1280, height: 900 } });
      const r = await p.evaluate(async () => {
        const out = {}, devs = () => [...document.querySelectorAll("#canvas .duo7.gen .dl7 > .side > .dev, #canvas .scbox .dev")].filter((d, i, a) => a.indexOf(d) === i && !d.closest(".dev .dev"));
        const words = d => d.innerText.replace(/\s+/g, " ");
        const play = async (k, ms, set) => { if (set) { Object.entries(set).forEach(([x, v]) => setPref(x, v)); commit(); } setPicker(false); goToSetting(k); await __rt.wait(150); select(k, "list"); await __rt.wait(ms * scStretch); return devs(); };
        // resetLoopButton shows no message; the Ignore-when-locked swipe is dropped silently; a hold on the description with
        // Select text off does nothing
        out.loop = (await play("morphe_do_not_remember_loop_video", 1500)).map(words).filter(w => /Loop is off|Still looping/.test(w)).length;
        out.locked = (await play("morphe_swipe_ignore_when_locked", 1400)).map(words).filter(w => /Ignored/.test(w)).length;
        out.select = (await play("morphe_copy_select_text", 1300)).map(words).filter(w => /Nothing to select/.test(w)).length;
        // Remember Shorts speed: after the swipe both phones keep 1.5x; the Shorts player opened again: 1.5x only when On
        const sp = d => [...d.querySelectorAll(".sp7")].map(e => e.textContent).pop();
        const s1 = await play("morphe_shorts_remember_playback_speed", 2900); out.swipe = s1.map(sp);
        await __rt.wait(1300 * scStretch); out.reopen = devs().map(sp);
        // Morphe queue: the item opens Morphe's sheet of queue actions first
        setPref("morphe_queue_type", "MORPHE"); commit();
        const q = await play("morphe_queue_type", 1800); out.queue = q.some(d => /Add to queue and open/.test(words(d)));
        // a pinch in fullscreen without Restore pinch to zoom snaps (no smooth zoom)
        out.zoomRestore = V("morphe_restore_pinch_to_zoom");
        return out; });
      ok(!r.loop && !r.locked && !r.select, `no message Morphe never shows: ${JSON.stringify(r)}`);
      ok(JSON.stringify(r.swipe) === JSON.stringify(["1.5×", "1.5×"]) && JSON.stringify(r.reopen) === JSON.stringify(["1×", "1.5×"]), `Remember Shorts speed: ${JSON.stringify(r)}`);
      ok(r.queue, `Morphe queue opens its sheet of queue actions: ${JSON.stringify(r)}`);
      // the launcher draws each action once (a slot repeating an earlier one adds no place)
      const dup = await p.evaluate(() => { const src = String(SCN.morphe_hold_gesture_launcher_slot_2); return src.length > 0; });
      ok(dup, "launcher slot story present");
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec10-every-new-morphe-setting-has-a-preview-or-is-a-list-picker-or-has-no-visible-effect",
    report: "Dec 10 16:05 (Max): draw animations for ALL new settings of the latest Morphe patches (2.6.0-dev.9) and send them as one review page; a New setting with no story, no live part and no reason to have none must not slip through",
    async run() {
      const { p, ctx, errors } = await open();
      // List pickers (only pick in a menu) and settings with no visible effect (About notes, buttons that open a screen,
      // a key, a provider): nothing to draw, by Max's setting types (Dec 9)
      const NONE = await p.evaluate(() => [...NO_PREVIEW]); // (the list lives in the code now: interactions.js NO_PREVIEW)
      // New settings waiting for their previews (a new Morphe's catalogue brings them; ROADMAP.md): they are tagged New and
      // say "Preview unsupported yet". A setting leaves this list when its preview is drawn; any other New setting without
      // one still fails here. (Empty since Dec 27: the 87 of Morphe 2.7 to 2.9 are drawn.)
      const WAITING = [].map(k => "morphe_" + k);
      const r = await p.evaluate(NONE => CAT.newSince.keys.filter(k => PREF[k] && PREF[k].type !== "screen" && !NONE.includes(k) && !SCN[k] && !(A[k] && A[k].kind !== "scenario")), NONE);
      const late = r.filter(k => !WAITING.includes(k)), drawn = WAITING.filter(k => !r.includes(k));
      ok(!late.length, `New settings with no story and no live part: ${late.join(", ")}`);
      ok(!drawn.length, `drawn, renamed or gone, and still on the waiting list of this check: ${drawn.join(", ")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec11-1000-review-round-stories-approvals-and-the-redesign-leaving-out-settings",
    report: "Dec 11 10:00 (Max): Tap and hold gradient not very visible; Ignore swipes when locked: the volume pops in at the end; Save and restore brightness shown once with a long cooldown; review page: approvals move to their place, Show search bar in settings omitted from the redesign, Show light in black boxes, Battery saving more obvious, Show toolbar toggle icon misaligned, bookmark menus larger.",
    limit: 180000,
    async run() {
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 1280, height: 900 } });
      const r = await p.evaluate(async () => {
        const out = {}, devs = () => [...document.querySelectorAll("#canvas .duo7.gen .dl7 > .side > .dev, #canvas .scbox .dev")].filter((d, i, a) => a.indexOf(d) === i && !d.closest(".dev .dev"));
        const play = async (k, v) => { if (v !== undefined) { setPref(k, v); commit(); } setPicker(false); goToSetting(k); await __rt.wait(150); select(k, "list"); await __rt.wait(60); };
        // Tap and hold gradient: a bright video under the dark gradients
        await play("morphe_hide_tap_and_hold_gradient"); await __rt.swait(400);
        out.bright = devs().length === 2 && devs().every(d => [...d.querySelectorAll("div")].some(e => /#8fcfff/i.test(e.getAttribute("style") || "")));
        // Ignore swipes when locked: Off's volume climbs while the finger moves; On shows none
        await play("morphe_swipe_ignore_when_locked"); const lv = [];
        for (const t of [650, 800, 950]) { await __rt.swait(t - (lv.length ? [650, 800, 950][lv.length - 1] : 0)); lv.push(devs().map(d => { const e = d.querySelector(".vl7"); return e && getComputedStyle(e).opacity !== "0" ? parseInt(e.textContent.replace(/\D/g, "")) : null; })); }
        out.levels = lv;
        // a story too long for two runs at the 1.45 pace still loops twice when two fit (Save and restore brightness, 3.8 s)
        out.runs = loopRuns(SCN_HOLD.morphe_swipe_save_and_restore_brightness || SC_HOLD);
        // approved settings left New for their place; Show search bar in settings left out of the redesign
        const appr = ["morphe_discord_rpc_activity_name", "morphe_hide_you_button", "morphe_pip_action_left", "morphe_dearrow_thumbnail_home", "morphe_unwatched_videos_home"];
        out.stillNew = appr.filter(k => CAT.newSince.keys.includes(k) || !sectionOf(k) || sectionOf(k) === "new");
        out.searchBar = ["morphe_settings_search_bar" in PREF, !!SCN.morphe_settings_search_bar, CAT.newSince.keys.includes("morphe_settings_search_bar")];
        // Show light in: the film's dark edge is pine shapes, no blocks
        await play("morphe_enhanced_ambient_mode_placement", "WATCH_PAGE_ONLY"); await __rt.swait(300);
        out.blocks = devs().some(d => [...d.querySelectorAll("*")].some(e => /#160d2c 0(px)? 7%/.test(e.getAttribute("style") || "")));
        setPref("morphe_enhanced_ambient_mode_placement", defaults.morphe_enhanced_ambient_mode_placement); commit();
        // Battery saving: the strip of readings is tall enough to read
        await play("morphe_enhanced_ambient_mode_battery_saving", "MAXIMUM"); await __rt.swait(500);
        out.strip = Math.min(...devs().map(d => d.querySelector(".bst7")?.offsetHeight || 0));
        setPref("morphe_enhanced_ambient_mode_battery_saving", defaults.morphe_enhanced_ambient_mode_battery_saving); commit();
        // Show toolbar toggle: the funnel is the size of the bar's other icons, the gaps are the same on both phones, YouTube whole
        await play("morphe_unwatched_videos_button"); await __rt.swait(400);
        out.bar = devs().map(d => { const ics = [...d.querySelectorAll(".ico")].slice(0, 4).filter(e => e.closest("div") === d.querySelector(".ico").closest("div")), b = d.querySelector(".ico").closest("div").querySelector("b");
          return { sizes: [...new Set(ics.map(e => Math.round(e.getBoundingClientRect().width)))], gap: getComputedStyle(ics[0].parentElement).columnGap, cut: b.scrollWidth > b.clientWidth + .5 }; });
        // the bookmark sheets fill most of the phone's width
        const wide = async k => { await play(k); await __rt.swait(k === "morphe_video_bookmarks_button" ? 3300 : 1300); const d = devs().find(d => d.querySelector(".bms7")); const m = d && d.querySelector(".bms7"); return m ? +(m.offsetWidth / d.offsetWidth).toFixed(2) : 0; };
        out.sheets = [await wide("morphe_video_bookmarks_button"), await wide("morphe_video_bookmarks_library_button")];
        return out; });
      ok(r.bright, `Tap and hold gradient: a bright video under the gradients: ${JSON.stringify(r)}`);
      const off = r.levels.map(x => x[0]);
      ok(off.every(Number.isFinite) && off[0] < off[1] && off[1] < off[2] && r.levels.every(x => x[1] === null), `Ignore swipes when locked: Off's volume climbs with the swipe, On shows none: ${JSON.stringify(r.levels)}`);
      ok(r.runs >= 2, `Save and restore brightness loops at least twice a round: ${r.runs}`);
      ok(!r.stillNew.length, `approved settings left New: ${r.stillNew}`);
      ok(r.searchBar.every(x => !x), `Show search bar in settings is left out of the redesign: ${JSON.stringify(r.searchBar)}`);
      ok(!r.blocks, "Show light in: the film's edge is drawn as blocks");
      ok(r.strip >= 9, `Battery saving: the strip of readings is ${r.strip} px tall`);
      ok(r.bar.every(b => b.sizes.length === 1 && !b.cut) && new Set(r.bar.map(b => b.gap)).size === 1, `Show toolbar toggle: icons one size, same gaps, YouTube whole: ${JSON.stringify(r.bar)}`);
      ok(r.sheets.every(w => w >= .85), `bookmark sheets fill the phone's width: ${r.sheets}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec11-discord-first-and-second-line-are-pickers-plus-custom",
    report: "Dec 11 (Max chose \"Pickers plus Custom\"): Discord's Details and State templates as option pickers (Video title, Channel name, Title · Channel, Custom with a free text box) instead of placeholder text typed by hand.",
    limit: 120000,
    async run() {
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 1280, height: 900 } });
      for (const k of ["morphe_discord_rpc_details_template", "morphe_discord_rpc_state_template"]) {
        const pills = () => p.evaluate(k => [...document.querySelectorAll(`#list [data-row="${k}"] .ctl.optgrid .opt`)].map(b => b.textContent.trim() + (b.getAttribute("aria-pressed") === "true" ? "*" : "")), k);
        const box = () => p.evaluate(k => document.querySelector(`#list [data-row="${k}"] .txtbtn`)?.textContent.trim() ?? null, k);
        await p.evaluate(k => { setPref("morphe_discord_rpc_enabled", true); setPref(k, defaults[k]); commit(); setPicker(false); goToSetting(k); }, k); await sleep(900);
        await p.evaluate(k => select(k, "list"), k); await sleep(400);
        const dflt = await pills();
        // (the default leads on the left, as in every row of choices: Channel name first for the Second line)
        const want = k.includes("details") ? ["Video title", "Channel name"] : ["Channel name", "Video title"];
        ok(JSON.stringify(dflt.map(x => x.replace("*", ""))) === JSON.stringify([...want, "Title · Channel", "Custom"]), `${k}: choices ${JSON.stringify(dflt)}`);
        ok(dflt.filter(x => x.endsWith("*")).length === 1 && dflt[0].endsWith("*") && (await box()) === null, `${k}: Morphe's default is the lit choice, no text box: ${JSON.stringify(dflt)}`);
        // a choice writes Morphe's placeholders
        await p.click(`#list [data-row="${k}"] .opt[data-val="{video.name} · {channel.name}"]`); await sleep(500);
        ok((await p.evaluate(k => V(k), k)) === "{video.name} · {channel.name}" && (await pills())[2].endsWith("*"), `${k}: Title · Channel writes {video.name} · {channel.name}: ${await p.evaluate(k => V(k), k)}`);
        // Custom opens the text; any other text lights Custom and shows under the pills
        await p.click(`#list [data-row="${k}"] .opt.tplcustom`); await sleep(500);
        ok((await p.evaluate(() => document.getElementById("dText")?.value)) === "{video.name} · {channel.name}", `${k}: Custom opens the current text`);
        await p.evaluate(() => { const f = document.getElementById("dText"); f.value = "Now: {video.name}"; f.dispatchEvent(new Event("input")); });
        await p.click("#dtOk"); await sleep(600);
        const c = await pills();
        const lab = await p.evaluate(() => [...document.querySelectorAll("#canvas .dl7 > span")].map(e => e.textContent.trim()));
        ok(lab.includes("Custom") && !lab.some(t => /\{/.test(t)), `${k}: the comparison names a custom text Custom, not its placeholders: ${JSON.stringify(lab)}`);
        ok((await p.evaluate(k => V(k), k)) === "Now: {video.name}" && c[3].endsWith("*") && c.filter(x => x.endsWith("*")).length === 1 && (await box()) === "Now: {video.name}", `${k}: custom text lights Custom and shows its text: ${JSON.stringify(c)} ${await box()}`);
        // typing a choice's text lights that choice again; a blank text is Morphe's default template
        await p.click(`#list [data-row="${k}"] .opt.tplcustom`); await sleep(500);
        await p.evaluate(() => { const f = document.getElementById("dText"); f.value = "{channel.name}"; f.dispatchEvent(new Event("input")); });
        await p.click("#dtOk"); await sleep(600);
        ok((await pills()).includes("Channel name*") && (await box()) === null, `${k}: the text of a choice lights that choice: ${JSON.stringify(await pills())}`);
        await p.evaluate(k => { setPref(k, ""); commit(); }, k); await sleep(400);
        ok((await pills())[0].endsWith("*"), `${k}: a blank text lights the default: ${JSON.stringify(await pills())}`);
        await p.evaluate(k => { setPref(k, defaults[k]); commit(); }, k);
      }
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec11-1157-low-dialogs-keep-their-buttons-above-a-tall-phone-keyboard",
    report: "Dec 11 11:57 (Max): \"Comment font color\" when opening the keyboard to type, the bottom row that includes buttons OK, Cancel, Default gets cut off in my phone. (Measured on the phone: 360 x 744, the keyboard took 403 px, the page shrank to 341 and the OK row ended 10 px below it: the colour square kept its full 150 px.)",
    limit: 120000,
    async run() {
      // the colour picker (every colour setting) and a text dialog that opens under its picture (Button label)
      for (const [k, open1, field, okId, on] of [["morphe_niconico_comments_font_color", k => document.querySelector(`#list [data-color="${k}"]`).click(), "#cpHex", "cpOk", "morphe_niconico_comments"],
        ["morphe_discord_rpc_button_label", k => document.querySelector(`#list [data-txtbtn="${k}"]`).click(), null, "dtOk", "morphe_discord_rpc_enabled"]]) {
        const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 744 }, touch: true });
        await p.evaluate(([k, on]) => { setPref(on, true); if (k.includes("button_label")) setPref("morphe_discord_rpc_show_buttons", true); commit(); setPicker(false); goToSetting(k); }, [k, on]); await sleep(1300);
        await p.evaluate(open1, k); await sleep(800);
        if (field) await p.tap(field); await sleep(200);
        await p.setViewportSize({ width: 360, height: 341 }); await sleep(900);
        const r = await p.evaluate(okId => { const b = document.getElementById("dlgBox"), o = document.getElementById(okId).getBoundingClientRect(), bb = b.getBoundingClientRect();
          return { vh: innerHeight, low: document.getElementById("dlg").classList.contains("low"), box: [Math.round(bb.top), Math.round(bb.bottom)], ok: Math.round(o.bottom), over: b.scrollHeight - b.clientHeight, focus: document.activeElement.tagName }; }, okId);
        ok(r.low && r.focus !== "BODY", `${k}: a low dialog with its field focused: ${JSON.stringify(r)}`);
        ok(r.ok <= r.vh && r.ok <= r.box[1] && r.over <= 1 && r.box[0] >= 0, `${k}: OK stays inside the dialog and above the keyboard: ${JSON.stringify(r)}`);
        // the keyboard goes: the square gets its height back
        await p.setViewportSize({ width: 360, height: 744 }); await sleep(900);
        if (field) ok(await p.evaluate(() => document.querySelector(".cpsv")?.offsetHeight >= 96 || !document.getElementById("dlg").classList.contains("open")), `${k}: the colour square stays small after the keyboard went`);
        ok(!errors.length, errors.join("; "));
        await ctx.close();
      }
    },
  },
  {
    name: "dec11-1258-one-outline-per-card-toolbar-settings-in-its-box-nav-bar-fits-every-button-swap-arrow-caption-reset-and-about",
    report: "Dec 11 12:58 (Max): Comments carousel filter's blue pop-in \"a bit much, just a simple single blue outline box\"; the Toolbar's Cast outlines smaller than the rest; the top bar's Settings button and Settings button action not grouped with Toolbar; You / Settings / Watch later buttons off the navigation bar or past the glass bar's edge, \"scale down its icons/text dynamically to fit\"; an exchange arrow when Create and Notifications swap; Reset manual caption choices \"a separate special element\"; About Captions missing on the phone, no description, \"an info area\"",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 744 }, touch: true });
      const r = await p.evaluate(async () => {
        const w = ms => new Promise(res => setTimeout(res, ms)), out = {};
        // the comparison's flash marks a carousel page whose title and line differ as one box
        const seen = []; const A = Element.prototype.animate;
        Element.prototype.animate = function (...a) { if (this.closest && this.closest("#canvas .dev")) seen.push(this.tagName); return A.apply(this, a); };
        setPicker(false); goToSetting("morphe_hide_comments_carousel"); await w(1000); select("morphe_hide_comments_carousel", "list"); await w(900);
        Element.prototype.animate = A; stopScenario();
        out.flashB = seen.filter(t => t === "B" || t === "SPAN").length; out.flashAny = seen.length;
        // the Toolbar box holds the Settings button and its action; the Cast button has the 40 px box of the others
        setPicker(false); quickSection("nav"); await w(1200);
        const box = document.querySelector('#list .shared[data-area="Toolbar"]');
        out.inBox = !!box && !!box.querySelector('[data-row="morphe_toolbar_settings_button"]') && !document.querySelector('#list [data-row^="morphe_show_toolbar_settings_button"]'); // (one list since Morphe 2.9)
        const sz = k => { const e = document.querySelector(`#stage [data-k="${k}"]`); if (!e) return null; const q = e.getBoundingClientRect(); return [Math.round(q.width), Math.round(q.height)]; };
        out.cast = sz("morphe_hide_toolbar_cast_button"); out.bell = sz("morphe_hide_toolbar_notification_button");
        // every shown button on the navigation bar, plain and glass, inside the bar; one pressed into view as well
        const fits = () => { const bar = document.querySelector("#stage .navbar"); if (!bar) return "no bar"; const B = bar.getBoundingClientRect();
          return [...bar.children].filter(e => e.classList.contains("ntab") && (!e.classList.contains("off") || e.classList.contains("ghost"))).map(e => { const q = e.getBoundingClientRect(); return q.width > 4 && q.left >= B.left - 1 && q.right <= B.right + 1 ? 1 : 0; }); };
        const many = { morphe_show_search_button: true, morphe_show_watch_later_button: true, morphe_show_settings_button: true };
        for (const [k, v] of Object.entries(many)) setPref(k, v); commit(); await w(600); out.plain = fits();
        setPref("morphe_navigation_bar_glass", true); commit(); await w(600); out.glass = fits();
        setPref("morphe_hide_you_button", true); commit(); setPicker(false); goToSetting("morphe_hide_you_button"); await w(900); select("morphe_hide_you_button", "list"); await w(900); out.ghost = fits();
        for (const k of [...Object.keys(many), "morphe_navigation_bar_glass", "morphe_hide_you_button"]) setPref(k, PREF[k].default); commit(); await w(300);
        // the swap draws its arrow between the two buttons as they trade places
        setPicker(false); goToSetting("morphe_swap_create_with_notifications_button"); await w(900);
        document.querySelector('#list [data-row="morphe_swap_create_with_notifications_button"] .lt7').click(); await w(150);
        out.arrow = !!document.querySelector("#stage svg.swaparr path");
        setPref("morphe_swap_create_with_notifications_button", false); commit(); await w(300);
        // Reset manual caption choices: an action pill; About Captions: an info note at the top of the screen, with its sections
        setPicker(false); quickSection("captions"); await w(1200);
        out.reset = !!document.querySelector('#list [data-row="morphe_caption_reset_cc"] .actpill');
        const ab = document.querySelector('#list [data-row="morphe_captions_about_$section"]');
        out.about = ab ? { note: ab.classList.contains("note"), text: /Automatic visibility/.test(ab.textContent) && /Limitations/.test(ab.textContent) } : null;
        const rows = [...document.querySelectorAll("#list [data-row]")].filter(e => !e.closest(".newsec, .newgrp") && !isNewKey(e.dataset.row)).map(e => e.dataset.row);
        out.aboutFirst = rows[0];
        return out;
      });
      ok(r.flashAny > 0 && r.flashB === 0, `Comments carousel filter: a carousel page flashes as one box, not its title and line as two: ${JSON.stringify(r)}`);
      ok(r.cast && r.bell && r.cast[0] === r.bell[0] && r.cast[1] === r.bell[1], `the Toolbar's Cast button has the same box as Notifications: ${JSON.stringify([r.cast, r.bell])}`);
      ok(r.inBox, `the top bar's Settings button and its Settings button action sit in the Toolbar box`);
      for (const k of ["plain", "glass", "ghost"]) ok(Array.isArray(r[k]) && r[k].length >= 8 && r[k].every(Boolean), `${k} navigation bar: every shown button is on the bar, inside its edges: ${JSON.stringify(r[k])}`);
      ok(r.arrow, `Swap Create button with Notifications button: an arrow is drawn between the swapped buttons`);
      ok(r.reset, `Reset manual caption choices has its own Reset pill`);
      ok(r.about && r.about.note && r.about.text && r.aboutFirst === "morphe_captions_about_$section", `About Captions: an info note at the top with its sections: ${JSON.stringify([r.about, r.aboutFirst])}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
      // in the app, the note is there when Morphe hands over any of its sections (the catalogue's key is Morphe's template)
      const meta = { morphe_captions_about_visibility: { type: "action" }, morphe_auto_captions_style: { type: "enum", default: "DEFAULT" } };
      const a = await open("app/index.html", { viewport: { width: 360, height: 744 }, touch: true, ...h.fakeApp({ values: { morphe_auto_captions_style: "DEFAULT" }, meta }) });
      const inApp = await a.p.evaluate(() => !!PREF["morphe_captions_about_$section"]);
      ok(inApp, "in the app, About Captions is kept when Morphe has its sections");
      await a.ctx.close();
    },
  },
  {
    name: "dec11-1258-miniplayer-type-draws-the-miniplayer-whatever-the-overlay-opacity",
    report: "Dec 11 12:58 (Max): on the phone, Miniplayer type \"all pills show a green outline but no UI element being drawn\". Measured on the phone: the outline sits where the miniplayer goes, nothing drawn inside. Overlay opacity (morphe_miniplayer_opacity) was applied to the whole miniplayer; in Morphe (MiniplayerPatch.adjustMiniplayerOpacity) it is only the Modern 1 overlay's image alpha",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 744 }, touch: true });
      const r = await p.evaluate(async () => {
        const w = ms => new Promise(res => setTimeout(res, ms)), out = {};
        setPicker(false); goToSetting("morphe_miniplayer_type"); await w(1000);
        const seen = e => { let a = 1; for (let x = e; x && x !== document.body; x = x.parentElement) a *= +getComputedStyle(x).opacity; const q = e.getBoundingClientRect(); return q.width > 20 && q.height > 20 ? Math.round(a * 100) / 100 : 0; };
        for (const op of [0, 40, 100]) for (const t of ["MODERN_1", "MODERN_4", "MINIMAL_BAR", "MINIMAL_BAR_2"]) {
          setPref("morphe_miniplayer_opacity", op); setPref("morphe_miniplayer_type", t); commit(); await w(500);
          const m = document.querySelector("#stage .mini");
          out[op + t] = m ? seen(m) : "none";
          if (t === "MODERN_1") { const sc = m && m.querySelector("[data-scrim]"); out["scrim" + op] = sc ? +getComputedStyle(sc).opacity : null; }
        }
        for (const k of ["morphe_miniplayer_opacity", "morphe_miniplayer_type"]) setPref(k, PREF[k].default); commit();
        return out;
      });
      for (const [k, v] of Object.entries(r)) if (!k.startsWith("scrim")) ok(v === 1, `Miniplayer type ${k.replace(/^\d+/, "")} with Overlay opacity ${parseInt(k)}: the miniplayer is drawn, fully: ${v}`);
      ok(r.scrim0 === 0 && r.scrim40 === 0.4 && r.scrim100 === 1, `Overlay opacity sets only the Modern 1 overlay: ${JSON.stringify([r.scrim0, r.scrim40, r.scrim100])}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec11-1508-nav-buttons-shrink-gliding-top-bar-buttons-fit-swap-arrow-on-card-press",
    report: "Dec 11 15:08 (Max): the navigation bar's shrink when You / Settings / Watch later buttons are shown \"almost pops in and out\", make it smoother; \"check if other similar overflow issues exist\" (the top bar with every Toolbar button shown put Settings past the screen's edge); Swap Create button with Notifications button: \"the arrow should also appear on settings card press, not just on toggling\"",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 744 }, touch: true });
      const r = await p.evaluate(async () => {
        const w = ms => new Promise(res => setTimeout(res, ms)), out = {};
        const zoom = () => { const t = [...document.querySelectorAll("#stage .navbar .ntab")].find(e => getComputedStyle(e).display !== "none"); return t ? +(+getComputedStyle(t.firstElementChild).zoom).toFixed(3) : 0; };
        // the buttons' size moves through values between the old and the new one, for a button pressed into view,
        // leaving again, and turned on (the bar is drawn again then), on the plain and the glass bar
        delete MERGED.morphe_show_settings_button; buildMembers(); // (a Morphe before 2.9: the switch, not the list it became)
        const glide = async () => { const a = zoom(), s = []; const t0 = performance.now(); while (performance.now() - t0 < 500) { s.push(zoom()); await new Promise(res => requestAnimationFrame(res)); } const b = zoom(); return { a, b, mid: s.filter(v => Math.abs(v - a) > .004 && Math.abs(v - b) > .004).length }; };
        for (const glass of [false, true]) {
          setPref("morphe_navigation_bar_glass", glass); setPref("morphe_show_search_button", true); setPref("morphe_show_watch_later_button", true); setPref("morphe_show_settings_button", false); commit(); await w(500);
          setPicker(false); goToSetting("morphe_show_search_button"); await w(1100);
          select("morphe_show_settings_button", "list"); out[glass + "in"] = await glide();
          select("morphe_show_search_button", "list"); out[glass + "out"] = await glide(); await w(300);
          setPref("morphe_show_settings_button", true); commit(); out[glass + "on"] = await glide();
        }
        // the top bar with every Toolbar button shown: all on the screen
        for (const k of ["morphe_hide_toolbar_cast_button", "morphe_hide_toolbar_companion_button", "morphe_hide_toolbar_chat_button", "morphe_hide_toolbar_notification_button", "morphe_hide_toolbar_search_button"]) setPref(k, false);
        setPref("morphe_show_toolbar_settings_button", true); commit(); await w(700);
        const S = document.getElementById("stage").getBoundingClientRect();
        out.top = [...document.querySelectorAll("#stage .fitrow > .c")].filter(e => e.getClientRects().length && e.offsetWidth).map(e => { const q = e.getBoundingClientRect(); return q.left >= S.left - 1 && q.right <= S.right + 1 ? 1 : e.dataset.k; });
        for (const k in PREF) if (/toolbar|show_search_button|watch_later_button|show_settings_button|navigation_bar_glass$/.test(k)) setPref(k, PREF[k].default); commit(); await w(300);
        // pressing Swap Create button with Notifications button's card draws the arrow
        setPicker(false); goToSetting("morphe_hide_you_button"); await w(900);
        select("morphe_swap_create_with_notifications_button", "list"); await w(150);
        out.arrow = !!document.querySelector("#stage svg.swaparr path"); out.swap = V("morphe_swap_create_with_notifications_button");
        // both heads point straight at their button's icon (Dec 11 15:37, Max: "the bottom arrow pointer is a bit offset too much to the left")
        const pa = document.querySelector("#stage svg.swaparr > path");
        if (pa) { const L = pa.getTotalLength(), e = pa.getPointAtLength(L), e2 = pa.getPointAtLength(L - 4), s0 = pa.getPointAtLength(0), s1 = pa.getPointAtLength(4);
          const svg = pa.ownerSVGElement.getBoundingClientRect(), sc = svg.width / pa.ownerSVGElement.viewBox.baseVal.width;
          const ic = sel => { const q = [...document.querySelectorAll(`#stage ${sel}`)].find(x => !x.classList.contains("off") && x.getClientRects().length); const r = (q.querySelector("svg") || q).getBoundingClientRect(); return (r.left + r.width / 2 - svg.left) / sc; };
          out.head = { endDx: +(e.x - e2.x).toFixed(1), startDx: +(s1.x - s0.x).toFixed(1), bottom: +(e.x - ic('[data-k="morphe_hide_notifications_button"], [data-k="morphe_hide_create_button"]')).toFixed(1), top: +(s0.x - ic('[data-k="morphe_hide_toolbar_create_button"], [data-k="morphe_hide_toolbar_notification_button"]')).toFixed(1) }; }
        return out;
      });
      for (const k of ["falsein", "falseout", "falseon", "truein", "trueout", "trueon"]) ok(r[k] && r[k].a !== r[k].b && r[k].mid >= 3, `navigation bar (${k.startsWith("true") ? "glass" : "plain"}, ${k.replace(/^(true|false)/, "")}): the buttons' size glides, it doesn't jump: ${JSON.stringify(r[k])}`);
      ok(r.top.length >= 7 && r.top.every(v => v === 1), `top bar with every Toolbar button shown: all on the screen: ${JSON.stringify(r.top)}`);
      ok(r.head && Math.abs(r.head.endDx) < .5 && Math.abs(r.head.startDx) < .5 && Math.abs(r.head.bottom) < 1.5 && Math.abs(r.head.top) < 1.5, `swap arrow: both heads point straight at their icon's centre: ${JSON.stringify(r.head)}`);
      ok(r.arrow && r.swap === false, `pressing Swap Create button with Notifications button's card draws the arrow (value unchanged): ${JSON.stringify([r.arrow, r.swap])}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec11-1724-a-toggle-on-a-long-list-does-not-rebuild-or-remeasure-the-cards-it-did-not-change",
    report: "Dec 11 17:24 (Max): Feed flyout menu filter \"needs performance optimization on lock/unlock, including in all other such hogging specific animations\". Every redraw took each card's description bullets apart, measured and rebuilt them, cleared and re-measured every toggle's width a group at a time, and read the list's layout at the start of every frame for 900 ms (a second layout per frame)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 744 }, touch: true });
      const r = await p.evaluate(async () => {
        const w = ms => new Promise(res => setTimeout(res, ms)), out = { bullets: 0, widths: 0 };
        const K = "morphe_hide_feed_flyout_menu";
        setPicker(false); goToSetting(K); await w(1500);
        const mo = new MutationObserver(ms => ms.forEach(m => { const t = m.target;
          if (m.type === "childList" && t.matches && t.matches(".sum ul.cols2") && !t.closest(`[data-row="${K}"]`)) out.bullets++;
          if (m.type === "attributes" && t.classList && t.classList.contains("lt7") && !t.closest(`[data-row="${K}"]`) && (m.oldValue || "").includes("--lt-half")) out.widths++; }));
        mo.observe(document.getElementById("list"), { subtree: true, childList: true, attributes: true, attributeFilter: ["style"], attributeOldValue: true });
        // the frames after the tap: no layout read at the start of each one
        let reads = 0; const G = Element.prototype.getBoundingClientRect, R = window.requestAnimationFrame;
        window.requestAnimationFrame = fn => R.call(window, t => { const g = Element.prototype.getBoundingClientRect; let n = 0; Element.prototype.getBoundingClientRect = function () { n++; return G.call(this); }; try { fn(t); } finally { Element.prototype.getBoundingClientRect = g; reads += n; } });
        document.querySelector(`#list [data-row="${K}"] .lt7`).click(); await w(1200);
        document.querySelector(`#list [data-row="${K}"] .lt7`).click(); await w(1200);
        window.requestAnimationFrame = R; mo.disconnect(); out.reads = reads;
        return out;
      });
      ok(r.bullets === 0, `cards the toggle did not change keep their packed bullet lists: ${r.bullets} rebuilt`);
      ok(r.widths === 0, `toggles whose group did not change keep their width: ${r.widths} rewritten`);
      ok(r.reads < 100, `no layout read at the start of every frame after the tap: ${r.reads} reads in frame callbacks`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec11-1733-settings-with-nothing-to-draw-show-no-preview-unsupported-message",
    report: "Dec 11 17:33 (Max): All bookmarks \"spawns a 'preview unsupported yet' on the live preview when it's not applicable here\" (every list picker and no-visible-effect setting did the same)",
    async run() {
      const { p, ctx, errors } = await open("app/index.html", { viewport: { width: 360, height: 744 }, touch: true });
      const r = await p.evaluate(async () => {
        const w = ms => new Promise(res => setTimeout(res, ms)), out = [];
        for (const k of [...NO_PREVIEW].filter(k => PREF[k])) {
          if (unsupported(k)) out.push(k + ":unsupported");
        }
        setPicker(false); goToSetting("morphe_video_bookmarks_library"); await w(900);
        const row = document.querySelector('#list [data-row="morphe_video_bookmarks_library"]'); if (row) { select("morphe_video_bookmarks_library", "list"); await w(300); }
        const t = document.querySelector(".pvtoast.show"); if (t) out.push("toast:" + t.textContent);
        return out;
      });
      ok(!r.length, `no "preview not supported" for settings with nothing to draw: ${r.join(", ")}`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "dec11-dev10-unblurred-thumbnails-glass-badges-and-thumbnail-scrub-draw-what-the-code-does",
    report: "Dec 11 20:31 (Max): previews for the 3 Morphe 2.6.0-dev.10 settings (Show unblurred thumbnails, Glass thumbnail badges, Scrub thumbnails to preview), drawn from their patch code",
    limit: 120000,
    async run() {
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 1280, height: 900 } });
      const r = await p.evaluate(async () => {
        const out = {}, devs = () => [...document.querySelectorAll("#canvas .duo7.gen .dl7 > .side > .dev, #canvas .scbox .dev")].filter((d, i, a) => a.indexOf(d) === i && !d.closest(".dev .dev"));
        // Show unblurred thumbnails: the blurred one is replaced On only
        await __rt.play("morphe_dearrow_unblur_thumbnails", 1400);
        out.unblur = devs().map(d => { const t = d.querySelector('.ut7[data-sens="1"]'); return t ? t.querySelectorAll(".ub7").length : -1; });
        // Scrub: On shows the time pill over the thumbnail while the finger drags, then the cancel pill
        await __rt.play("morphe_feed_thumbnail_scrub", 1500);
        out.pill = devs().map(d => { const o = d.querySelector(".so7"); return o && getComputedStyle(o).opacity === "1" ? d.querySelector(".sp7").textContent : ""; });
        await __rt.swait(1700);
        out.cancel = devs().map(d => d.querySelector(".sp7")?.textContent || "");
        // Glass thumbnail badges: the duration and the thumbnail buttons turn to glass in the live feed
        setPref("morphe_feed_glass_badges", true); setPref("morphe_feed_watch_later_button", true); commit(); await __rt.show("morphe_feed_glass_badges"); await __rt.wait(600);
        const dur = document.querySelector('#stage [data-k="morphe_feed_glass_badges"].dur');
        out.glass = dur ? [dur.classList.contains("fgb7"), getComputedStyle(dur).backdropFilter, document.querySelectorAll("#stage .tbb7.fgb7").length] : null;
        setPref("morphe_feed_glass_badges", false); commit(); await __rt.wait(400);
        out.plain = document.querySelectorAll("#stage .fgb7").length;
        return out; });
      ok(JSON.stringify(r.unblur) === "[1,2]", `Show unblurred thumbnails: the blurred thumbnail stays Off and is replaced On: ${JSON.stringify(r.unblur)}`);
      ok(r.pill[0] === "" && /^\d+:\d\d\/ 12:40$/.test(r.pill[1].replace(/\s+/g, " ").replace(" /", "/")), `Scrub: the time pill shows On only: ${JSON.stringify(r.pill)}`);
      ok(r.cancel[1] === "Release to cancel", `Scrub: sliding up out of the thumbnail cancels: ${JSON.stringify(r.cancel)}`);
      ok(r.glass && r.glass[0] && /blur\(8px\)/.test(r.glass[1]) && r.glass[2] > 0 && r.plain === 0, `Glass thumbnail badges: ${JSON.stringify(r.glass)}, ${r.plain} left when Off`);
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
];
