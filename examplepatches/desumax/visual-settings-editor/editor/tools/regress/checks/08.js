"use strict";
// Regression checks, part 8 (in the order they were written; reports from Dec 2 to Dec 7).
// See ../regress.js for how they run and ../README.md for how to add one.
const h = require("../harness.js");
const { routeFonts, fs, path, VE, sleep, open, ok } = h;

module.exports = [
  {
    name: "story-pills-centre-their-words",
    report: "Dec 2 (Max, cut-off words review): the text needs better centering to the pills (filter bar chips; the same for the icon badges Auto, Battery saver, Muted).",
    async run() {
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const play = async (k, ms, v) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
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
        const play = async (k, ms, v) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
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
        const play = async (k, ms, v) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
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
        const play = async (k, ms, v) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await new Promise(r => setTimeout(r, ms * scStretch)); };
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
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await wait(ms); };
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
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await wait(ms); };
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
        const notes = (CAT.newSince?.keys || []).filter(k => PREF[k] && isNote(k));
        return { notes, tagged: notes.filter(isNewKey), settings: (CAT.newSince?.keys || []).filter(k => PREF[k] && !isNote(k) && !isNewKey(k)) };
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
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await wait(ms); };
        const side = i => document.querySelectorAll("#canvas .duo7.gen > .dl7")[i];
        const out = {};
        await play("morphe_swipe_press_to_engage", 850);
        const vol = i => { const v = side(i).querySelector(".vl7"); return v && +getComputedStyle(v).opacity > .3 ? v.textContent.trim() : ""; };
        out.plainOff = vol(0); out.plainOn = vol(1);
        await wait(1700); out.heldOn = vol(1);
        await play("morphe_do_not_remember_loop_video", 2600);
        const end = i => side(i).querySelector(".le7"); out.loopEnds = [end(0), end(1)].map(e => e ? e.innerHTML.length : 0); out.loopSame = !!(end(0) && end(1) && end(0).innerHTML === end(1).innerHTML);
        await play("morphe_native_queue_thumbnail_swap_actions", 3300);
        const q = i => [...side(i).querySelectorAll(".ql7 .qr7")].map(e => e.textContent.replace("▶", "").trim().split(" ")[0]);
        out.queueOff = q(0); out.queueOn = q(1);
        stopScenario(); return out;
      });
      ok(/%/.test(r.plainOff) && !r.plainOn, `press to swipe: a plain swipe changes the volume only on Off: ${JSON.stringify(r)}`);
      ok(/75%/.test(r.heldOn), `press to swipe: On changes it after a press and hold: ${JSON.stringify(r)}`);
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
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await wait(ms); };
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
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await wait(ms); };
        const lines = e => new Set([...(() => { const g = document.createRange(); g.selectNodeContents(e); return g.getClientRects(); })()].filter(x => x.width > .5).map(x => Math.round(x.top / 2))).size;
        // every 150 ms for ms: what fn sees
        const watch = async (k, ms, fn) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); const seen = []; for (let t = 0; t < ms; t += 150) { await wait(150); const v = fn(); if (v) seen.push(v); } return seen; };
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
            const g = document.createRange(); g.selectNodeContents(n); for (const r of g.getClientRects()) { const ix = Math.min(r.right, P.right) - Math.max(r.left, P.left), iy = Math.min(r.bottom, P.bottom) - Math.max(r.top, P.top); if (ix > 1 && iy > 1 && ix * iy > r.width * r.height * .2 && !hidBehind(el, (Math.max(r.left, P.left) + Math.min(r.right, P.right)) / 2, (Math.max(r.top, P.top) + Math.min(r.bottom, P.bottom)) / 2, pl)) return true; } }
          return false; }).map(pl => pl.textContent.trim()));
        out.cover = [];
        for (const [k, ms] of [["morphe_copy_select_text", 6200], ["morphe_live_chat_translate_copy_button", 1800], ["morphe_playback_in_feeds", 4200]]) out.cover.push(...(await watch(k, ms, () => { const c = covered(); return c.length ? k + ": " + c.join(", ") : null; })));
        ENGINE.pills = false;
        // a story's own pill under its phone never covers the words under the phone
        out.zoom = (await watch("morphe_disable_fullscreen_zoom_gesture", 2600, () => { const u = under()[0]; if (!u) return null; const c = u.closest(".dl7").querySelector(".sf7"); return Math.round(c.getBoundingClientRect().top - u.getBoundingClientRect().bottom); })).reduce((a, b) => Math.min(a, b), 99);
        stopScenario(); return out;
      });
      ok(r.all >= 1, `with the review switch (ENGINE.pillsAll) a pill goes under its phone: ${JSON.stringify(r)}`);
      ok(r.loop && r.loop[0] >= r.loop[1] - .01, `Don't remember loop video: the pill under the phone is as large as the video title: ${JSON.stringify(r)}`);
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
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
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
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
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
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const play = async (k) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); };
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
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        setPicker(false); goToSetting("morphe_ghost_play_player_button"); await new Promise(r => setTimeout(r, 300)); select("morphe_ghost_play_player_button", "list");
        const on = () => [...document.querySelectorAll("#canvas .duo7.gen > .dl7 .dev")][1];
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
      const { p, ctx, errors } = await open("index.html");
      const r = await p.evaluate(async () => {
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const play = async (k) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); };
        const on = () => [...document.querySelectorAll("#canvas .duo7.gen > .dl7 .dev")][1];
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
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const play = async (k) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); };
        const devs = () => [...document.querySelectorAll("#canvas .duo7.gen > .dl7 .dev")], all = () => [...document.querySelectorAll("#canvas .dev")];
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
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const play = async (k) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); };
        const devs = () => [...document.querySelectorAll("#canvas .duo7.gen > .dl7 .dev")];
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
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const play = async (k) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); };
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
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
        const devs = () => [...document.querySelectorAll("#canvas .dev")];
        const play = async (k, ms) => { setPicker(false); goToSetting(k); await new Promise(r => setTimeout(r, 300)); select(k, "list"); await wait(ms); };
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
        const wait = ms => new Promise(r => setTimeout(r, ms * scStretch));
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
        const row = () => document.querySelector(`#list .row[data-row="${K}"]`), wait = ms => new Promise(r => setTimeout(r, ms));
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
          const devs = [...document.querySelectorAll("#canvas .dev")]; if (devs.length < 2) continue;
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
            const row = document.querySelector(`#list [data-row="${k}"]`); out.named[k] = row ? { ...__ttl(row), locked: row.classList.contains("dis") } : null;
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
        for (const [k, v] of Object.entries(r.named)) if (page === "index.html" || k !== "morphe_shorts_remember_playback_speed") ok(v && (v.oneLine || (k === "morphe_shorts_remember_playback_speed" && v.tight)) && !v.overlap, `${page}: ${k}: the title's words fit on one line beside its toggle, clear of it: ${JSON.stringify(v)}`);
        ok(r.named.morphe_video_quality_dialog_button_resolution.locked, `${page}: setup: Resolution on Quality button is shown locked`);
        // Dec 4 (Max, 16:33): "the 2 lock icons, redundant. remove the one inside the title"; "the orange/yellow text is poorly
        // positioned/alligned"; the sub-options pill "should move too" (the card one line shorter, not the pill on a line of its own;
        // unless the words would come within the gap of the corner pill, as with GitHub's font metrics)
        const res = r.named.morphe_video_quality_dialog_button_resolution;
        ok(res.titleLocks === 0, `${page}: a locked card shows its lock on its control only, not again in the title: ${JSON.stringify(res)}`);
        ok(res.offAxis.every(d => d <= 1.5), `${page}: the "Needs ..." line and Take me are centred under the locked control: ${JSON.stringify(res)}`);
        for (const k of ["morphe_change_form_factor_car_display", "morphe_change_form_factor_car_display_hide_navigation_bar"]) if (page === "index.html" || k === "morphe_change_form_factor_car_display") ok((r.named[k].lines === 1 && r.named[k].pillUp) || (r.named[k].tightPill && !r.named[k].overlap), `${page}: ${k}: the sub-options pill moves up with the title (top right, above the toggle), no line of its own: ${JSON.stringify(r.named[k])}`);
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
        const wait = ms => new Promise(r => setTimeout(r, ms));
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
        const wait = ms => new Promise(r => setTimeout(r, ms));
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
        const wait = ms => new Promise(r => setTimeout(r, ms));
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
        const wait = ms => new Promise(r => setTimeout(r, ms));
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
      ok(r.fullTitle[0] === null && r.fullTitle[1] === "Long video titles below the player on two lines instead of one", `Show full video title: a comparison keeps today's clean words, without "Shows" put back (review 2): ${JSON.stringify(r.fullTitle)}`);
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
        const card = async () => { const xy = await p.evaluate(K => { const q = document.querySelector(`#list [data-row="${K}"] .sum`).getBoundingClientRect(); return [q.x + 20, q.y + q.height / 2]; }, K); await p.touchscreen.tap(xy[0], xy[1]); await sleep(900); };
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
      const bad = await p.evaluate(async () => { const out = [], wait = ms => new Promise(r => setTimeout(r, ms));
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
        const big = where => { for (const [sel, need] of [[".editor", /transform/], ["#picker", /transform/], ["#stage", /transform/]]) { const e = document.querySelector(sel); if (!e || !need.test(getComputedStyle(e).willChange)) out.push(`${where}: ${sel} has no layer of its own at rest (will-change ${e && getComputedStyle(e).willChange})`); } };
        big("a screen"); setPicker(true); await wait(1500); big("the card menu"); setPicker(false); await wait(1500); big("back on a screen");
        return out; });
      ok(!bad.length, bad.slice(0, 10).join("; "));
      ok(!errors.length, errors.join("; "));
      await ctx.close();
    },
  },
  {
    name: "glass-held-has-no-seam-and-tabs-swell-less",
    report: "Dec 5 (Max): pressing and holding Glass toggles and the top bar's icon buttons showed a vertical line down the middle of the glass (not on tabs, Original / Morphe or the menu's toggles); the tabs' pill should swell 15% less on a press; then buttons and icons bend 1.5 times as much (not toggles or tabs)",
    async run() {
      // The seam: a part narrower than its two rim bands (RIM_BAND each side, a toggle's half, an icon button) had its
      // sideways bend start at a third of its strength right at the middle, pushing left on one side and right on the
      // other. Every width a glass can have: the bend's two columns either side of the middle stay together.
      const { p, ctx, errors } = await open("index.html", { viewport: { width: 1280, height: 800 } });
      const seams = await p.evaluate(() => { const out = [];
        for (const h of [28, 32, 36, 40, 48]) for (let w = 20; w <= 200; w += 3) {
          const cv = lqBendMap(w, h, h / 2, 0).cv, W = cv.width, H = cv.height, d = cv.getContext("2d").getImageData(0, Math.floor(H / 2), W, 1).data, m = Math.floor(W / 2);
          const jump = Math.abs(d[(m - 2) * 4] - d[(m + 1) * 4]); if (jump > 8) out.push(`${w}x${h}: ${jump}`); }
        return out; });
      ok(!seams.length, `the glass's bend jumps at its middle (a seam down a held glass) at ${seams.length} sizes: ${seams.slice(0, 8).join(", ")}`);
      // and the glass held on a toggle and on the search button really uses such a map, with no jump at its middle
      await p.evaluate(async () => { uiPick("glass"); glassForced = 2; glassTierApply(); setPicker(false); goToSetting("morphe_hide_share_button"); await new Promise(r => setTimeout(r, 1500)); });
      const hold = async (sel, fx, read) => {
        const xy = await p.evaluate(([sel, fx]) => { const t = document.querySelector(sel); if (!t) return null; if ($("list").contains(t)) { const sc = $("scroller"), st = $("stick").getBoundingClientRect(), sr = sc.getBoundingClientRect(), q = t.getBoundingClientRect(), k = sr.height / sc.clientHeight; sc.scrollTop += (q.top + q.height / 2 - (st.bottom + sr.bottom) / 2) / k; } else t.scrollIntoView({ block: "center" }); const r = t.getBoundingClientRect(); return [r.x + r.width * fx, r.y + r.height / 2]; }, [sel, fx]);
        if (!xy) return { miss: sel }; await sleep(700);
        const xy2 = await p.evaluate(([sel, fx]) => { const r = document.querySelector(sel).getBoundingClientRect(); return [r.x + r.width * fx, r.y + r.height / 2]; }, [sel, fx]);
        const hit = await p.evaluate(([sel, xy]) => document.querySelector(sel).contains(document.elementFromPoint(xy[0], xy[1])), [sel, xy2]);
        if (!hit) return { miss: sel, xy: xy2 };
        await p.mouse.move(xy2[0], xy2[1]); await p.mouse.down(); await sleep(450);
        const r = await p.evaluate(read); await p.mouse.up(); await sleep(1200); return r; };
      const mapJump = () => { const s = [...liquidSessions].at(-1); if (!s) return { none: true, n: liquidSessions.size }; const all = [...liquidSessions].map(x => x.kind.name).join(); const m = s.maps; if (!m || !m.cv) return { kind: s.kind.name, caps: true, all };
        const cv = m.cv, W = cv.width, H = cv.height, d = cv.getContext("2d").getImageData(0, Math.floor(H / 2), W, 1).data, k = Math.floor(W / 2);
        // (and how far it bends for its swell: the warp pass's scale over 2 x swell x press x WARP_PX)
        const b = s.bub.getBoundingClientRect(), f = s.fillEl.getBoundingClientRect(), sc = (b.width / f.width + b.height / f.height) / 2, dm = s.filter.d, ws = +dm[dm.length === 3 ? 1 : 0].getAttribute("scale");
        return { kind: s.kind.name, all, w: s.mw, jump: Math.abs(d[(k - 2) * 4] - d[(k + 1) * 4]), bend: +(ws / (2 * sc * Math.max(0, s.p) * WARP_PX)).toFixed(2) }; };
      const tg = await hold('#list [data-row="morphe_hide_share_button"] .lt7', .5, mapJump);
      ok(tg.kind && tg.jump <= 8, `a toggle's held glass bends with a jump at its middle: ${JSON.stringify(tg)}`);
      await p.evaluate(() => { $("scroller").scrollTop = 0; }); await sleep(900);
      const ic = await hold("#btnSearch", .5, mapJump);
      ok(ic.kind && ic.jump <= 8, `the search button's held glass bends with a jump at its middle: ${JSON.stringify(ic)}`);
      // the buttons' glass bends 1.5 times as far as a toggle's (Max, Dec 5: pills like buttons and icons, not toggles or tabs)
      ok(Math.abs(tg.bend - 1) < .12, `a toggle's held glass no longer bends as far as before: ${JSON.stringify(tg)}`);
      ok(Math.abs(ic.bend - 1.5) < .15, `the search button's held glass does not bend 1.5 times as far as a toggle's: ${JSON.stringify(ic)}`);
      await p.keyboard.press("Escape"); await sleep(600);
      // the tabs' pill: 15% less swell than the other parts' glass (SWELL .3 -> .255), measured on the held glass
      const swellOf = () => { const s = [...liquidSessions].at(-1); if (!s) return null; const b = s.bub.getBoundingClientRect(), f = s.fillEl.getBoundingClientRect(); return { kind: s.kind.name, p: s.p, k: s.p > .5 ? (b.width / f.width - 1) / s.p : null }; };
      const tab = await p.evaluate(() => { const row = [...document.querySelectorAll(".tabs7")].find(e => e.offsetWidth && !e.classList.contains("lenscopy")); if (!row) return null; const t = row.querySelector('.tab7[aria-selected="true"]'); t.id = t.id || "rgTabHeld"; return "#" + t.id; });
      ok(tab, "setup: no tab row in view");
      const ts = await hold(tab, .5, swellOf);
      ok(ts && ts.kind === "tabs" && ts.k !== null && Math.abs(ts.k - .3 * .85) < .02, `the tabs' held pill does not swell 15% less than SWELL (.3 x .85 = .255): ${JSON.stringify(ts)}`);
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
      for (const tier of [2, 1]) {
        const { p, ctx, errors } = await open("app/index.html", { light: true, touch: true, dpr: 2 });
        await p.evaluate(() => { for (const k of ["tut-tabs", "tut-clean", "tut-grouped", "tut-groups"]) localStorage.setItem("morphe-visual-editor-v1-" + k, "1"); });
        await p.evaluate(t => { uiPick("glass"); glassForced = t; glassTierApply(); design = "clean"; setPicker(false); renderAll(); }, tier); await sleep(800);
        await p.evaluate(() => goToSetting("morphe_hide_cast_button")); await sleep(1500);
        const sel = '#list .lt7[data-sw="morphe_hide_cast_button"]';
        await p.evaluate(s => document.querySelector(s)?.scrollIntoView({ block: "center" }), sel); await sleep(700);
        const geo = await p.evaluate(([s, t]) => { const b = document.querySelector(s); if (!b || $("phone").dataset.gt !== String(t) || !document.querySelector(".theme-glass")) return null;
          const r = b.getBoundingClientRect(), sp = [...b.querySelectorAll(":scope > span")], txt = e => { const q = document.createRange(); q.selectNodeContents(e); const x = q.getBoundingClientRect(); return [x.left - r.left, x.right - r.left]; };
          return { clip: { x: r.left, y: r.top - 6, width: r.width, height: r.height + 12 }, words: sp.map(txt), at: b.dataset.at, tap: [r.left + r.width * (b.dataset.at === "r" ? .27 : .73), r.top + r.height / 2] }; }, [sel, tier]);
        if (!geo) { bad.push(`tier ${tier}: setup: no Glass toggle at that level`); await ctx.close(); continue; }
        const shot = async () => (await p.screenshot({ clip: geo.clip })).toString("base64");
        const before = await shot();
        // each frame: the picture, whether the copy draws each word, how pressed the glass is, where it is
        const look = () => p.evaluate(s => { const b = document.querySelector(s), c = document.querySelector(".lenscopy.lqcopy"), ss = [...liquidSessions][0], r = b && b.getBoundingClientRect(), q = document.querySelector(".lqbub")?.getBoundingClientRect();
          return { st: ss ? `${ss.zoomed ? "zoomed" : "plain"} p${ss.p.toFixed(2)} copy:${ss.twins.map(t => t.classList.contains("lensin") ? 1 : 0).join("")}${c && c.style.filter && c.style.filter !== "none" ? "+filter" : ""}${ss.zc ? ` zoomed copy:${ss.zc.twins.map(t => t.classList.contains("lensin") ? 1 : 0).join("")}${ss.zc.el.style.filter && ss.zc.el.style.filter !== "none" ? "+filter" : ""}` : ""}` : "", copy: !!c, lensin: b ? [...b.querySelectorAll(":scope > span")].map(e => e.classList.contains("lensin")) : [], p: ss ? ss.p : null, glass: q && r ? [q.left - r.left, q.right - r.left] : null }; }, sel);
        await p.touchscreen.tap(geo.tap[0], geo.tap[1]);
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
        if (!frames.some(f => f.copy)) bad.push(`tier ${tier}: setup: the glass's copy of the words never showed (${frames.length} frames)`);
        // colour: no frame darker than the words at rest (the glass's rim and the thumb are lighter than the grey words)
        const dark = fm.map((x, i) => [Math.round(x.min), i]).filter(([v]) => v < rest - 25);
        if (dark.length) bad.push(`tier ${tier}: the words went darker than their own grey (${Math.round(rest)} at rest) in ${dark.length} frames: ${dark.slice(0, 6).map(([v, i]) => `frame ${i}: ${v}`).join(", ")}`);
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
        if (!calm) bad.push(`tier ${tier}: setup: no frame with a calm glass and its copy (${frames.length} frames)`);
        if (moved.length) bad.push(`tier ${tier}: words drawn by the glass's copy sit off their own place: ${moved.slice(0, 6).join(", ")}`);
        if (errors.length) bad.push(`tier ${tier}: ${errors.join("; ")}`);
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
        const w = ms => new Promise(r => setTimeout(r, ms));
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
            if (!vis(row.querySelector(".need3"))) out.noNeed.push(k);
            if (!vis(row.querySelector(".goto"))) out.noGo.push(k); }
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
        const ctx = await h.browser.newContext({ viewport: { width: 412, height: 915 } });
        const p = await ctx.newPage(); const errors = []; p.on("pageerror", e => errors.push(e.message)); await routeFonts(p);
        await p.addInitScript(() => {
          try { localStorage.setItem("morphe-visual-editor-v1-tutorial", "1"); } catch (e) { /* none */ }
          const B = (available, d = false) => ({ type: "boolean", available, default: d }), E = (available, d) => ({ type: "enum", available, default: d });
          const meta = { morphe_hide_settings_button: B(true), morphe_disable_ambient_mode: B(true), morphe_hide_player_flyout_ambient_mode: B(false),
            morphe_miniplayer_type: E(true, "DEFAULT"), morphe_navigation_bar_glass: B(true), morphe_miniplayer_glass: B(false),
            morphe_swipe_left_zone: E(true, "OFF"), morphe_swipe_right_zone: E(true, "OFF"), morphe_swipe_top_zone: E(true, "OFF"), morphe_swipe_overlay_style: E(false, "HORIZONTAL") };
          const values = { morphe_hide_settings_button: true, morphe_disable_ambient_mode: false, morphe_hide_player_flyout_ambient_mode: false, morphe_miniplayer_type: "DEFAULT", morphe_navigation_bar_glass: false, morphe_miniplayer_glass: false, morphe_swipe_left_zone: "OFF", morphe_swipe_right_zone: "OFF", morphe_swipe_top_zone: "OFF", morphe_swipe_overlay_style: "HORIZONTAL" };
          let v; Object.defineProperty(window, "MorpheApp", { configurable: true, get: () => v, set: o => { v = o; o.preview = false; o.state = () => JSON.stringify({ values, version: "", meta }); } });
        });
        await p.goto(h.BASE + "app/index.html"); await sleep(1500);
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
          const wait = ms => new Promise(r => setTimeout(r, ms)); if (on) { setPref(on, true); commit(); } quickSection(sec); await wait(900);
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
];
