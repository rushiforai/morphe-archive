// Regression checks, part 37 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
// Max, Dec 27: "intertwined settings getting updated in terms of previews between each other would be great" (batches 4 and 5
// of the coverage plan: comments, live chat, posts, the feed, the player and its menu, quick actions, the car's bar, the
// miniplayer and the media notification).
"use strict";
const { open, ok } = require("../harness.js");

module.exports = [{
  name: "comments-posts-and-player-stories-follow-the-other-settings",
  report: "Max, Dec 27: \"intertwined settings getting updated in terms of previews between each other would be great\": the emoji buttons, the buttons of a post, view counts, the player menu's rows, the quick actions, the car's navigation bar and the notification's buttons were drawn by hand in 30 stories, so they stayed when their settings hide them.",
  async run() {
    const { p, ctx, errors } = await open("index.html", { viewport: { width: 1600, height: 980 } });
    const r = await p.evaluate(async () => {
      setPicker(false);
      const bad = [], GONE = "not drawn", DIM = "lent";
      const look = parts => parts.map(k => [...new Set([...document.querySelectorAll(`#canvas .dev [data-part~="morphe_${k}"]`)].map(e => e.dataset.partNow || "shown"))].join() || GONE);
      // plays the story until it draws the parts as expected, for 4.5 s at most (a menu opens some way into its story)
      const play = async (story, parts, want) => { await __rt.show("morphe_" + story); let l, n = 0; do { await __rt.wait(100); l = look(parts); } while (l.some(x => x !== want) && ++n < 45); return l; };
      // [story, what is left once the settings hide the parts (dimmed where the story acts on them), a part that stays and tells the menu is open, parts]
      for (const [story, left, by, ...parts] of [
        ["hide_comments_none_yet", GONE, "", "hide_comments_emoji_button"], ["hide_live_chat_thanks_button", GONE, "", "hide_live_chat_emoji_button"],
        ["hide_comments_topics", DIM, "", "hide_comments_filter_bar_options"], ["post_image_download", GONE, "", "hide_post_share_button", "hide_post_comment_button"],
        ["show_full_video_title", GONE, "", "hide_view_count"], ["hide_videos_by_views_home", DIM, "", "hide_view_count"], ["open_post_images_fullscreen", DIM, "", "hide_community_posts_home"],
        ["quick_actions_top_margin", GONE, "", "hide_quick_actions_save_button"], ["quick_actions_top_margin", DIM, "", "hide_quick_actions"],
        ["on_the_go", GONE, "hide_player_flyout_quality", "hide_player_flyout_captions", "hide_player_flyout_speed"], ["video_effect_button_flyout", GONE, "hide_player_flyout_quality", "hide_player_flyout_lock_screen"],
        ["change_form_factor_car_display", GONE, "", "hide_shorts_button"], ["change_form_factor_car_display_hide_navigation_bar", DIM, "", "hide_navigation_bar"],
        ["miniplayer_disable_horizontal_drag_playback", DIM, "", "miniplayer_hide_overlay_buttons"], ["seek_notification_media_prev_next", DIM, "", "hide_notification_media_prev_next"],
      ]) {
        const a = await play(story, parts, "shown"); if (a.some(x => x !== "shown")) { bad.push(`${story} / ${parts.join(", ")}: ${a.join(", ")}`); continue; }
        parts.forEach(k => setPref("morphe_" + k, true));
        if (by) await play(story, [by], "shown");
        const b = by ? (look([by])[0] === "shown" ? look(parts) : parts.map(() => "no menu")) : await play(story, parts, left); parts.forEach(k => setPref("morphe_" + k, false));
        parts.forEach((k, i) => { if (b[i] !== left) bad.push(`${story} / ${k}: ${a[i]}, then ${b[i]}`); });
      }
      return bad;
    });
    ok(!r.length, `each part is drawn, and goes (or dims, where the story acts on it) with its setting: ${r.join("; ")}`);
    ok(!errors.length, errors.join("; "));
    await ctx.close();
  },
}];
