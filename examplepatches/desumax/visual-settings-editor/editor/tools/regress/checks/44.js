// Regression checks, part 44 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
// Max, Dec 28, 18:01: the New tab's settings go to their places, and what the previews of the others did not show.
"use strict";
const { open, ok } = require("../harness.js");
const MAX = "Max, Dec 28 18:01: ";
const check = (name, report, run, page = "index.html", opts = {}) => ({ name: "dec28-1801-" + name, report: MAX + report, async run() {
  const { p, ctx, errors } = await open(page, { latest: true, ...opts });
  try { await run(p, ctx); ok(!errors.length, errors.join("; ")); } finally { await ctx.close(); }
} });
const inNew = (p, k, ms = 900) => p.evaluate(async ([k, ms]) => { setPicker(false); if (section !== "new") { quickSection("new"); await __rt.wait(900); } select(k, "list"); await __rt.wait(ms); }, ["morphe_" + k, ms]);
// a setting's card in its own tab, its parent opened
const card = (p, k) => p.evaluate(async k => { setPicker(false); goToSetting(k); await __rt.wait(1200); return document.querySelector(`#list [data-row="${k}"]`)?.innerText || ""; }, "morphe_" + k);

module.exports = [
  check("the-named-settings-left-new", "From the \"New\" tab, move the following settings to it's final location.", async p => {
    const r = await p.evaluate(ks => ks.split(" ").map(k => "morphe_" + k).filter(k => !PREF[k] || isNewKey(k) || !sectionOf(k)), "copy_post_text live_stream_calendar snackbar_glass liquid_glass_heatmap liquid_glass_miniplayer_buttons liquid_glass_quick_actions liquid_glass_skip_buttons liquid_glass_snackbar liquid_glass_swipe_overlay "
      + "glass_player_controls_heatmap glass_player_controls_miniplayer_buttons glass_player_controls_player_buttons glass_player_controls_quick_actions glass_player_controls_skip_buttons glass_player_controls_swipe_overlay disable_post_card_community_navigation hide_account_menu_your_videos show_full_feed_post_text "
      + "uncensor_thumbnails unwatched_videos_related shorts_speed_lock shorts_view_count shorts_like_photo_enabled shorts_like_photo_big_heart shorts_like_photo_heart_shape shorts_like_photo_rim shorts_like_photo_size shorts_like_photo_file keep_playlist_panel_position disable_tv_autoconnect glass_player_control_buttons_tint_intensity "
      + "player_buttons_layout player_top_buttons_background sleep_timer_button notification_media_prev_next transcript_search_flyout disable_double_tap_seek_pill hide_like_count ryd_feed_likes disable_ambient_mode_where watch_page_ambient_colors comment_translate comment_translate_style live_chat_translate_text_color "
      + "niconico_comments_translate_text_color niconico_comments_font_color shorts_seekbar_position_percent shorts_seekbar_side_margin vot_yandex_account vot_yandex_custom_server vot_yandex_fallback vot_yandex_server vot_yandex_voice");
    ok(!r.length, "still in New, or nowhere: " + r);
  }),
  check("glass-and-theme-icons-show-in-new", "\"Glass player controls background\" the effect doesn't seem strong enough in the live preview ... \"edge\" doesn't change anything ... \"tint\" I don't see the selected tints", async p => {
    for (const k of ["glass_player_control_buttons", "glass_player_control_buttons_edge", "glass_player_control_buttons_tint", "tint_player_icons"]) {
      await inNew(p, k); const r = await p.evaluate(() => { const all = [...document.querySelectorAll("#stage .pbtn svg")]; return { n: all.length, grey: all.filter(e => e.closest(".fixed7")).length }; });
      ok(r.n > 3 && !r.grey, `${k}: ${r.grey} of ${r.n} buttons greyed`);
    }
  }),
  check("play-symbols-stay-in-the-middle", "center the play button better and in other similar instances ... as the colour applies, the centering even changes", async p => {
    for (const k of ["glass_player_controls_miniplayer_buttons", "glass_player_controls_player_buttons", "liquid_glass_miniplayer_buttons"]) {
      const r = await p.evaluate(async k => { setPicker(false); goToSetting(k); await __rt.wait(900); select(k, "list"); let worst = 0, n = 0; const first = new Map(), moved = [];
        for (let i = 0; i < 45; i++) { await __rt.wait(80); for (const s of document.querySelectorAll("#canvas .dev svg")) { const b = s.parentElement; if (!/50%|999/.test(b.style.borderRadius) || b.offsetWidth !== b.offsetHeight || !b.offsetWidth) continue; const a = s.getBoundingClientRect(), c = b.getBoundingClientRect(); n++;
          const d = [a.x + a.width / 2 - c.x - c.width / 2, a.y + a.height / 2 - c.y - c.height / 2]; worst = Math.max(worst, ...d.map(Math.abs)); const f = first.get(s) || d; first.set(s, f); if (Math.hypot(d[0] - f[0], d[1] - f[1]) > .05) moved.push(i); } }
        return { n, worst, moved: moved.length }; }, "morphe_" + k);
      ok(r.n && r.worst < .1 && !r.moved, `${k}: ${JSON.stringify(r)}`);
    }
  }),
  check("a-wheel-at-its-default-shows-its-own-value", "\"Height\" and \"Side space\" behave incorrectly when wheel is set to 0, as you begin to scroll especially a hitch is notices in the preview.", async p => {
    for (const [k, side] of [["shorts_seekbar_position_percent", "top"], ["shorts_seekbar_side_margin", "left"]]) {
      await card(p, k); const b = await p.locator(`#list .wheel[data-wheel="morphe_${k}"]`).boundingBox(), x = b.x + b.width / 2, y = b.y + b.height / 2;
      await p.evaluate(side => { window.__at = []; const f = () => { const d = [...document.querySelectorAll("#canvas .dl7")].pop(), bar = d?.querySelector(".nsk7"); if (bar) __at.push(bar.getBoundingClientRect()[side] - d.querySelector(".dev").getBoundingClientRect()[side]); window.__raf = requestAnimationFrame(f); }; f(); }, side);
      await p.mouse.move(x, y); await p.mouse.down(); await p.waitForTimeout(500); const rest = await p.evaluate(() => { const v = __at.at(-1); __at.length = 0; return v; });
      for (let i = 1; i <= 14; i++) { await p.mouse.move(x, y - i * 3); await p.waitForTimeout(30); } await p.waitForTimeout(500);
      const r = await p.evaluate(() => { cancelAnimationFrame(__raf); return __at; }); await p.mouse.up();
      const way = Math.sign(r.at(-1) - rest), far = r.map(v => (v - rest) * way); let back = 0; far.reduce((m, v) => { back = Math.max(back, m - v); return Math.max(m, v); }, 0);
      ok(way && r.length > 10 && back < 1, `${k}: ran back ${back.toFixed(1)} px (${far.filter((_, i) => i % 6 === 0).map(v => v.toFixed(0))})`);
    }
  }),
  check("media-lengths-follow-the-wheel", "\"Fast forward length\" and \"Rewind length\" should update live in the preview, right now they do nothing.", async p => {
    for (const k of ["seek_notification_media_rewind_length", "seek_notification_media_fast_forward_length"]) {
      await p.evaluate(() => { setPref("morphe_notification_media_prev_next", "SEEK"); commit(); }); await card(p, k);
      const b = await p.locator(`#list .wheel[data-wheel="morphe_${k}"]`).boundingBox(), x = b.x + b.width / 2, y = b.y + b.height / 2;
      await p.mouse.move(x, y); await p.mouse.down(); for (let i = 1; i <= 20; i++) { await p.mouse.move(x, y - i * 4); await p.waitForTimeout(30); } await p.waitForTimeout(400);
      const held = await p.evaluate(k => [V(k), document.querySelector("#canvas").innerText], "morphe_" + k); await p.mouse.up();
      ok(Number(held[0]) > 11 && new RegExp(`${held[0]} s`).test(held[1]), `${k} while the finger is on the wheel: ${JSON.stringify(held)}`);
    }
  }),
  check("every-named-preview-moves", "\"All bookmarks\" needs an animation. ... \"Translated text color\" no animation? ... \"Media notification only in background\" the preview doesn't make it clear.", async p => {
    for (const k of ["video_bookmarks_library", "media_notification_only_in_background", "live_chat_translate_text_color", "shorts_like_photo_file"]) {
      const n = await p.evaluate(async k => { setPicker(false); goToSetting(k); await __rt.wait(900); select(k, "list"); const seen = new Set(); for (let i = 0; i < 40; i++) { await __rt.wait(150); seen.add([...document.querySelectorAll("#canvas .dev *")].map(e => { const r = e.getBoundingClientRect(); return Math.round(r.x) + "," + Math.round(r.y) + getComputedStyle(e).opacity; }).join()); } return SCN[k] ? seen.size : 0; }, "morphe_" + k);
      ok(n > 3, `${k}: ${n} different pictures`);
    }
  }),
  check("launcher-actions-are-toggles", "\"Launcher actions\" has a text fill ... is it possible to make it toggles here based on what the code accepts?", async p => {
    const r = await p.evaluate(async () => { const k = "morphe_hold_gesture_launcher_actions"; setPref("morphe_hold_gesture", true); commit(); setPicker(false); goToSetting(k); await __rt.wait(1200); const row = () => document.querySelector(`#list [data-row="${k}"]`), out = { text: !!row().querySelector("input, textarea"), n: row().querySelectorAll("[data-lch]").length, v: [] };
      for (const a of ["LOOP", "TIMESTAMP_URL", "LOOP"]) { row().querySelector(`[data-lch="${a}"]`).click(); await __rt.wait(500); out.v.push(state[k]); } return out; });
    ok(!r.text && r.n === 6 && r.v.join("|") === "SCREEN_LOCK,SCREENSHOT,WATCH_LATER|SCREEN_LOCK,SCREENSHOT,WATCH_LATER,TIMESTAMP_URL|SCREEN_LOCK,SCREENSHOT,WATCH_LATER,TIMESTAMP_URL,LOOP", JSON.stringify(r));
  }),
  check("the-yandex-account-has-its-button-and-its-lock", "\"Yandex account\" ensure this and related yandex settings work", async p => {
    await p.evaluate(() => { setPref("morphe_vot_enabled", true); setPref("morphe_vot_yandex_voice", "LIVE"); commit(); });
    const t = await card(p, "vot_yandex_account"); ok(/Sign in/.test(t) && /live voice/.test(t), "card: " + t);
    const r = await p.evaluate(() => { const o = [["OFF", "DIRECT"], ["YANDEX", "CUSTOM"]].map(([v, s]) => { setPref("morphe_vot_yandex_voice", v); setPref("morphe_vot_yandex_server", s); return ["fallback", "custom_server"].map(x => parentsOk("morphe_vot_yandex_" + x)); }); setPref("morphe_vot_enabled", false); return [...o, parentsOk("morphe_vot_yandex_account")]; });
    ok(JSON.stringify(r) === "[[false,false],[true,true],false]", JSON.stringify(r));
  }),
  check("a-picked-photo-fills-the-heart", "\"Pick photo or PNG\" (ensure it works first)", async p => {
    ok(/Choose/.test(await card(p, "shorts_like_photo_file")), "no button to choose a photo");
    const chooser = p.waitForEvent("filechooser", { timeout: 5000 }); await p.locator('#list [data-row="morphe_shorts_like_photo_file"] button').first().click();
    await (await chooser).setFiles({ name: "p.png", mimeType: "image/png", buffer: Buffer.from("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8DwHwAFBQIAX8jx0gAAAABJRU5ErkJggg==", "base64") });
    const shown = await p.waitForFunction(() => [...document.querySelectorAll("#canvas .dev i")].some(e => /blob:|data:image\/(png|jpeg|webp)/.test(e.style.backgroundImage)), null, { timeout: 8000 }).then(() => true, () => false);
    const r = { on: await p.evaluate(() => state.morphe_shorts_like_photo_enabled), shown };
    ok(r.on === true && r.shown, JSON.stringify(r));
  }),
];
