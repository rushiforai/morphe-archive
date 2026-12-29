// Regression checks, part 41 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
// Max, Dec 28, 14:13: eleven points on preview v295. (Glass thumbnail badges: checks/13.js)
"use strict";
const { open, ok, fs, path, fakeApp } = require("../harness.js");
const MAX = "Max, Dec 28 14:13: ", JAVA = path.join(__dirname, "../../../../extensions/visualeditor/src/main/java/app/morphe/extension/youtube/visualeditor");
const check = (name, report, page, opts, run) => ({ name: "dec28-1413-" + name, report: MAX + report, async run() {
  const { p, ctx, errors } = await open(page, opts);
  try { await run(p); ok(!errors.length, errors.join("; ")); } finally { await ctx.close(); }
} });
const WEB = {}, APP = { viewport: { width: 360, height: 632 }, touch: true };

module.exports = [
  check("settings-moved-to-their-places-left-new", "\"I had told you to move 'App › App look · 2' to its respective final location and I still see it under 'new'\", and Discord · 2, the two MicroG ones, the glass bar's edge, spacing and width, the feed's four, the channels bar, the like buttons, the Shorts heart and Copy link, Scrubbing opens video", "index.html", WEB, async p => {
    const bad = await p.evaluate(async () => { const at = { look: "hide_music_playlists music_playlist_words music_playlists_select save_to_playlist_search", discord: "discord_rpc_animated_artwork discord_rpc_custom_activity_name", misc: "microg_stream_spoofing microg_remote_auth",
        nav: "navigation_bar_glass_edge_match_player navigation_bar_glass_button_spacing navigation_bar_glass_width", feed: "hide_course_cards hide_playlist_cards hide_podcast_cards restore_home_feed restore_home_feed_redo subscribed_channels_bar post_like_dislike_buttons feed_thumbnail_scrub_open_on_release", shorts: "shorts_like_photo shorts_copy_link_flyout_button" };
      const out = [], fresh = new Set(newKeys()), all = Object.entries(at).flatMap(([s, ks]) => ks.split(" ").map(k => [s, "morphe_" + k]));
      for (const [s, k] of all) { if (!PREF[k]) out.push(k + ": no such setting"); else { if (fresh.has(k) || isNewKey(k)) out.push(k + ": still New"); if (sectionOf(k) !== s) out.push(`${k}: in ${sectionOf(k)}, not ${s}`); } }
      return out; });
    ok(!bad.length, bad.join("; "));
  }),
  check("a-lock-with-several-ways-out-names-only-what-is-needed", "\"Icon to show original title & thumbnail\" listed several settings, but one of them opened it; \"Unblurred thumbnails\" description of this pop up is gigantic", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { const out = []; let n = 0; setPicker(false);
      for (const k of Object.keys(PREF).filter(k => /\|\|/.test(PREF[k].availability || "") && !parentsOk(k) && blockerOf(k))) { n++; goToSetting(k); borrowPopup(k, blockerOf(k));
        const says = document.querySelector(".dlgwhere").innerText, rows = [...document.querySelectorAll("#dlgBox [data-row]")].map(e => e.dataset.row); closeDialog();
        if (says.length > 130) out.push(`${shownTitle(k)}: ${says.length} letters: ${says}`);
        // with "any one of these", each of them alone opens it
        if (/^(Set|Change) any one of these/.test(says)) for (const x of rows.filter(x => PREF[x].type === "boolean")) { const was = state[x]; setPref(x, !was); if (!parentsOk(k)) out.push(`${shownTitle(k)}: ${shownTitle(x)} alone does not open it`); setPref(x, was); }
        const line = needText(k).replace(/<[^>]*>/g, ""); if (line.length > 130) out.push(`${shownTitle(k)}: the message has ${line.length} letters: ${line}`); }
      return { n, out }; });
    ok(r.n >= 3, `setup: ${r.n} locked settings with an "or" in their rule`); ok(!r.out.length, r.out.join("\n"));
  }),
  check("the-you-button-travels-between-the-bars", "\"Move You button to toolbar\" smooth out the UI icon live preview animation, it has hitches (every button jumped to its new place in one frame)", "index.html", WEB, async p => {
    const r = await p.evaluate(async () => { const k = "morphe_move_you_button_to_toolbar", out = []; setPicker(false); goToSetting(k); await __rt.wait(1200); select(k, "list"); await __rt.wait(1200);
      // (the buttons' own icons: list-menu.js movable)
      const mid = () => Object.fromEntries([...movable($("stage"))].map(([k, v]) => [/you/.test(k) ? "You" : k, [v.x, v.y]]));
      for (const way of ["to the toolbar", "back"]) { const from = mid(); toggle(k); let run = [];
        for (let i = 0; i < 30 && !run.length; i++) { await new Promise(r => requestAnimationFrame(r)); run = document.getAnimations().filter(a => a.effect.getTiming().duration === BAR_MOVE.duration); }
        let last = from, worst = 0, who = ""; run.forEach(a => a.pause());
        for (let t = 0; t <= BAR_MOVE.duration; t += 16) { run.forEach(a => { a.currentTime = Math.min(t, BAR_MOVE.duration - 1); }); const now = mid(); for (const b in now) if (last[b]) { const d = Math.hypot(now[b][0] - last[b][0], now[b][1] - last[b][1]); if (d > worst) { worst = d; who = b; } } last = now; }
        const trip = Math.hypot(last.You[0] - from.You[0], last.You[1] - from.You[1]); run.forEach(a => a.finish()); out.push([way, run.length, Math.round(trip), Math.round(worst), who]); await __rt.wait(900); }
      return out; });
    for (const [way, n, trip, worst, who] of r) ok(n > 3 && trip > 100 && worst < trip * .16, `${way}: ${n} parts move, You goes ${trip} px, the longest step of a frame is ${worst} px (${who})`);
  }),
  check("full-video-titles-starts-at-once", "\"Full video titles in feeds\" animation has an initial delay that's too long (1.3 s)", "index.html", WEB, async p => {
    const r = await p.evaluate(() => ["morphe_show_full_feed_titles", "morphe_shorts_seekbar_position"].map(k => [k, /at\(0, KEEP\)/.test(String(SCN[k].run || SCN[k].fn || SCN[k]))]));
    ok(r.every(x => !x[1]), `the engine may leave out what these stories wait before their first change: ${JSON.stringify(r)}`);
    const t = await p.evaluate(async () => { const k = "morphe_show_full_feed_titles"; setPicker(false); goToSetting(k); await __rt.wait(1000); select(k, "list"); let shown = 0;
      for (const t0 = performance.now(); performance.now() - t0 < 5000;) { await new Promise(r => requestAnimationFrame(r)); const e = [...document.querySelectorAll("#canvas .ft8")]; if (e.length && !shown) shown = performance.now(); if (e.some(x => x.style.display === "block")) return Math.round(performance.now() - shown); } return 9999; });
    ok(t < 1000, `the titles open ${t} ms after the phones are there`);
  }),
  check("theme-colors-has-a-live-preview", "\"Theme colors\" needs a live preview", "app/index.html", { ...APP, ...fakeApp({ version: "21.47.483",
    values: { morphe_theme_color_dark: "DARK_BLUE", morphe_theme_color_light: "CUSTOM", morphe_theme_color_light_custom: "#ABCDEF", morphe_theme_color_dark_foreground: "#E0E8FF", morphe_theme_color_light_foreground: "#000000", morphe_theme_color_dark_accent: "@android:color/system_accent1_200", morphe_theme_color_light_accent: "#2F5FD0" },
    meta: { morphe_theme_colors: { type: "action", title: "Theme colors", summary: "Background, text and accent colors of the app", screenTitle: "General", available: true }, morphe_gradient_loading_screen: { type: "boolean", default: false, available: true, title: "Gradient loading screen", summary: "", screenTitle: "General" } } }) }, async p => {
    const r = await p.evaluate(async () => { const k = "morphe_theme_colors"; setPicker(false); goToSetting(k); await __rt.wait(900);
      const look = () => [...document.querySelectorAll("#stage .thp7")].map(e => { const c = x => getComputedStyle(x), hex = v => "#" + v.match(/\d+/g).slice(0, 3).map(n => (+n).toString(16).padStart(2, "0")).join(""); return [hex(c(e).backgroundColor), hex(c(e.firstElementChild).color), ...new Set([...e.querySelectorAll(".tha7")].map(x => hex(c(x).backgroundColor)))]; });
      const seen = new Set(); for (const t0 = performance.now(); performance.now() - t0 < 6200;) { await __rt.wait(100); const l = look(); if (l.length) seen.add(l[0][0]); }
      const own = look(), sys = lchHex(80, 36, youHue()); loadPrefs({ morphe_theme_color_dark: "PURE_BLACK", morphe_theme_color_dark_accent: "#FF0000" }); commit(); await __rt.wait(400);
      return { sec: section, seen: [...seen], own, sys, after: look()[0], stage: !!document.querySelector("#stage").offsetHeight }; });
    ok(r.sec === "look" && r.stage, `it sits in App look, which has a preview: ${r.sec}`);
    ok(JSON.stringify(r.own) === JSON.stringify([["#001029", "#e0e8ff", r.sys], ["#abcdef", "#0f0f0f", "#2f5fd0"]]), `both themes in the phone's own colours: ${JSON.stringify(r)}`);
    ok(["#2e3440", "#290025", "#002905"].every(c => r.seen.includes(c)), `selecting it goes through three presets: ${r.seen}`);
    ok(r.after[0] === "#000000" && r.after[2] === "#ff0033", `picked anew in Morphe's dialog, it follows: ${r.after}`);
  }),
  // (why Glass thumbnail badges was not caught: nothing compared the parts a setting's text names with the parts drawn.
  // Which are drawn can't be told from words, so a setting that names three or more is looked at once and noted here)
  check("a-setting-that-names-several-parts-shows-them", "\"Glass thumbnail badges\" is only showing 1 UI icon while listing several. why was this not caught?", "index.html", WEB, async p => {
    const SEEN = ["dearrow_casual_mode_min_votes", "hide_horizontal_shelves", "hide_members_only_videos", "debug_render_next", "hide_attributes_section", "hide_notification_media_prev_next", "glass_player_control_buttons", "hide_shorts_header",
      "debug_save_push_notifications", "remember_live_stream_position"].map(k => "morphe_" + k);
    const bad = await p.evaluate(SEEN => Object.keys(PREF).filter(k => { const t = [PREF[k].summary, PREF[k].summaryOn].join(" "); return !SCN[k] && !DEMOS[k] && PREF[k].type && PREF[k].type !== "screen" && inVersion(k) && !SEEN.includes(k) && !/\btap/i.test(t) && /\w+, [^,.]+(, [^,.]+)*,? and /.test(t); }).map(k => `${shownTitle(k)} (${k}): ${PREF[k].summary || PREF[k].summaryOn}`), SEEN);
    ok(!bad.length, `names several parts but has no animation of its own; draw them all, or note it here: ${bad.join("\n")}`);
  }),
  { name: "dec28-1413-a-picked-folder-is-said-by-its-name", report: MAX + "\"Auto-export settings\" lists location that's probably technical android language, not the one I set... \"msd/59126\" (the texts of Morphe's rows and dialogs go through FolderNames.readable; Android's own answer can only be seen on a phone)", async run() {
    const src = f => fs.readFileSync(path.join(JAVA, f), "utf8");
    const raw = [...src("LiveSettings.java").matchAll(/^.*getSummary\(\).*$/gm)].map(m => m[0].trim()).filter(l => /put/.test(l) && !/readable/.test(l));
    ok(!raw.length && /FolderNames\.readable/.test(src("NativeDialogMirror.java")), `a text reaches the page with Android's folder number: ${raw.join(" / ")}`);
  } },
];
