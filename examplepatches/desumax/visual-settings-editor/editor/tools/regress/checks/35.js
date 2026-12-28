// Regression checks, part 35 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
// Max, Dec 27: "yes, execute the refactor" (one table of YouTube's screen parts and the settings that hide them, shared
// by the live previews, the story kit and the engine's follow check: web/js/parts.js), and on the Shorts Subscribe
// button, which Morphe hides by default: "if the user can show it, then it should appear as UI icon/animation".
"use strict";
const { open, ok } = require("../harness.js");
const WEB = { viewport: { width: 1600, height: 980 } };
const on = (name, report, run) => ({ name: "parts-table-" + name, report, async run() {
  const { p, ctx, errors } = await open("index.html", WEB);
  try { await run(p); ok(!errors.length, errors.join("; ")); } finally { await ctx.close(); }
} });
const SAID = "Max, Dec 27 (one table of screen parts): ";
// page side: every part of the table that the story kit draws, in one piece of markup; the settings of the parts drawn
const kit = `window.__all = () => shortUI7(1) + shortsNav7() + nav7() + top7("YouTube", ["cast", "phone", "chat", "bell", "search"]) + feed7("") + search7("", "")
    + Object.keys(PARTS.player).filter(n => !/^(seekbar|time)$/.test(n)).map(n => pb7(n, 8)).join("") + miniSeek() + miniTime("1:00") + next7(2, "")
    + acts7(["like", "comment", "share", "save", "clip", "moreh"].map(n => [n, chip7(n)])) + Object.keys(PARTS.menu).map(n => menu7(n, n)).join("") + views7("1K views");
  window.__drawn = () => { const t = document.createElement("template"); t.innerHTML = __all();
    return [...new Set([...t.content.querySelectorAll("[data-part]")].filter(e => e.dataset.part && e.dataset.partNow !== "gone").flatMap(e => e.dataset.part.split(" ")))]; };`;

module.exports = [
  on("a-part-hidden-by-default-appears-once-its-setting-shows-it", SAID + "stories leave the Shorts Subscribe button out because Morphe hides it by default; it has to appear as soon as its setting shows it, and so has every other part, in both directions.", async p => {
    await p.evaluate(kit);
    const r = await p.evaluate(() => {
      setPicker(false);
      const sub = "morphe_hide_shorts_subscribe_button", has = k => __drawn().includes(k), a = has(sub);
      setPref(sub, false); const b = has(sub); setPref(sub, true); const c = has(sub);
      // every part: drawn while its setting shows it, gone while it hides it (a Show setting the other way round)
      const table = [...Object.values(PARTS).flatMap(z => Object.values(z)).filter(Boolean).flatMap(k => k.split(" ").map(x => "morphe_" + x)),
        ...Object.entries(BTNS).filter(([k]) => k !== LAYOUT_KEY).flatMap(([, f]) => f(false, false)).map(x => x[3]).filter(Boolean)].filter(k => PREF[k] && inVersion(k));
      const showing = k => !isHideKey(k), bad = [];
      for (const k of table) setPref(k, showing(k));
      const all = __drawn(), undrawn = table.filter(k => !all.includes(k));
      for (const k of all) { setPref(k, !showing(k)); if (has(k)) bad.push(k + " stays"); setPref(k, showing(k)); if (!has(k)) bad.push(k + " does not come back"); }
      return { a, b, c, n: all.length, undrawn, bad };
    });
    ok(!r.a && r.b && !r.c, `the Subscribe button on a story's Short: out at Morphe's default, drawn once shown, out again once hidden (${r.a}, ${r.b}, ${r.c})`);
    ok(r.n >= 30 && !r.bad.length, `each of the ${r.n} parts the kit draws goes and comes back with its setting: ${r.bad.join("; ") || "all do"}`);
    // (Morphe's own player buttons, LAYOUT_KEY, are no parts of the table: new-player.js draws them)
    // the kit has no Save, Live chat or Gemini button on its Short, no Watch later button on a thumbnail and no gear on the You tab, and draws Morphe's own bar buttons only in the bar they belong to; the
    // channel, the comments and the chapters under a video are drawn by their few stories (36.js plays them), and so are
    // the quick actions, the comments, a post, the live chat, the miniplayer and the notification (37.js)
    const fine = /^morphe_(hide_channel_bar|hide_channel_profile_button|hide_channel_profile_subscribe_button|hide_comments_section|hide_comments_preview_comment|hide_chapters_section|hide_quick_actions\w*|hide_comments_\w+|hide_live_chat_emoji_button|hide_post_\w+|hide_community_posts_home|native_queue_thumbnail_button|miniplayer_hide_overlay_buttons|\w+_notification_media_\w+|hide_shorts_(save|chat|gemini)_button|feed_watch_later_button|hide_toolbar_settings_button|hide_toolbar_create_button|show_toolbar_settings_button|series_tracker_show_navigation_button)$/;
    ok(!r.undrawn.filter(k => !fine.test(k)).length, `every part of the table is drawn by the kit: missing ${r.undrawn.filter(k => !fine.test(k)).join(", ")}`);
  }),
  on("a-story-taps-its-own-button-not-the-one-in-its-place", "The follow check's new rule, a button found by its position (Max, Dec 27: \"yes\"): the Settings button type story tapped the first gear on the phone, which is the top bar's once Show Settings button (toolbar) is on; the Navigation bar animations story tapped the bar's 1st, 2nd and 4th buttons, which are other buttons once one is hidden.", async p => {
    const r = await p.evaluate(async () => {
      setPicker(false);
      // where the finger is on each story phone, and whether that is inside the navigation bar / on the Shorts icon
      const look = () => [...document.querySelectorAll("#canvas .dev")].map(dev => { const f = dev.querySelector(".finger.show"); if (!f) return null;
        const q = f.getBoundingClientRect(), bar = dev.querySelector('[data-part~="morphe_hide_navigation_bar"]').getBoundingClientRect();
        const under = [...dev.querySelectorAll("svg")].find(s => { const b = s.getBoundingClientRect(); return !s.closest(".finger") && q.left > b.left - 2 && q.left < b.right + 2 && q.top > b.top - 2 && q.top < b.bottom + 2; });
        return { inBar: q.top > bar.top && q.top < bar.bottom, shorts: !!under && under.innerHTML.includes(P.shorts) }; }).filter(Boolean);
      setPref("morphe_show_toolbar_settings_button", true); await __rt.play("morphe_show_settings_button_type", 420); const a = look();
      setPref("morphe_show_toolbar_settings_button", false); setPref("morphe_hide_home_button", true); await __rt.play("morphe_navigation_bar_animations", 420); const b = look();
      return { a, b };
    });
    ok(r.a.length > 0 && r.a.every(x => x.inBar), `with a gear in the top bar too, the finger is on the navigation bar's Settings button: ${JSON.stringify(r.a)}`);
    ok(r.b.length > 0 && r.b.every(x => x.shorts), `with Home hidden, the finger's first tap is still on Shorts: ${JSON.stringify(r.b)}`);
  }),
  on("a-story-that-acts-on-the-seekbar-or-the-bar-keeps-it-dimmed", "The follow check, once it could see the finger (Dec 27): the three haptic feedback stories dragged along a seekbar that Hide seekbar had made unseen, and the Settings button type story tapped a navigation bar that Hide navigation bar had made unseen.", async p => {
    const r = await p.evaluate(async () => {
      setPicker(false); setPref("morphe_hide_seekbar", true); setPref("morphe_hide_navigation_bar", true);
      const now = async (k, part) => { await __rt.play(k, 500); return [...document.querySelectorAll(`#canvas .dev [data-part~="${part}"]`)].map(e => e.dataset.partNow || "shown").join(); };
      const out = {};
      for (const k of ["disable_haptic_feedback_chapters", "disable_haptic_feedback_precise_seeking", "disable_haptic_feedback_seek_undo"]) out[k] = await now("morphe_" + k, "morphe_hide_seekbar");
      out.show_settings_button_type = await now("morphe_show_settings_button_type", "morphe_hide_navigation_bar");
      return out;
    });
    for (const k in r) ok(/^lent(,lent)*$/.test(r[k]), `${k}: the part it acts on stays, dimmed (now: ${r[k] || "not drawn"})`);
  }),
  on("the-live-previews-and-the-stories-name-a-part-from-the-same-table", SAID + "the setting that hides a part was written once in the live preview, once in the story kit and once in the engine's check.", async p => {
    const r = await p.evaluate(() => {
      setPicker(false);
      const live = new Set();
      for (const tab of Object.keys(SCENES)) { let html; try { setSection(tab); html = SCENES[tab](); } catch (e) { continue; }
        const t = document.createElement("template"); t.innerHTML = html; for (const el of t.content.querySelectorAll("[data-k]")) live.add(el.dataset.k); }
      // (the microphone, the loop button, the live chat's emoji button and the You tab's gear have stories only)
      // each part of the table (the first of its settings: the bar under a Short) is a part of some live preview
      const keys = Object.values(PARTS).flatMap(z => Object.values(z)).filter(Boolean).map(k => rowOf("morphe_" + k.split(" ")[0])).filter(k => PREF[k] && inVersion(k)); // (rowOf: a switch Morphe made a list of is the list's part)
      return { n: keys.length, missing: keys.filter(k => !live.has(k)) };
    });
    ok(r.n >= 20 && !r.missing.filter(k => !/^morphe_(hide_toolbar_(microphone|settings)_button|loop_video_button|hide_live_chat_emoji_button)$/.test(k)).length, `the ${r.n} parts of the table are parts of the live previews too: missing ${r.missing.join(", ") || "none"}`);
  }),
];
