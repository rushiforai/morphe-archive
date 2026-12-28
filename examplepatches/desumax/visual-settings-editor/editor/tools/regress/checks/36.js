// Regression checks, part 36 (one per reported bug, in the order they were written). Run them with tools/regress/regress.js.
// Max, Dec 27: "intertwined settings getting updated in terms of previews between each other would be great" (batch 2 of
// the coverage plan: what is under a video).
"use strict";
const { open, ok } = require("../harness.js");

module.exports = [{
  name: "under-a-video-stories-follow-the-other-settings",
  report: "Max, Dec 27: \"intertwined settings getting updated in terms of previews between each other would be great\": the videos that come next, the action bar, the comments, the channel and the chapters were drawn by hand in 51 stories, so they stayed when their settings hide them.",
  async run() {
    const { p, ctx, errors } = await open("index.html", { viewport: { width: 1600, height: 980 } });
    const r = await p.evaluate(async () => {
      setPicker(false);
      const now = async (story, parts) => { await __rt.play("morphe_" + story, 400); return parts.map(k => [...new Set([...document.querySelectorAll(`#canvas .dev [data-part~="morphe_${k}"]`)].map(e => e.dataset.partNow || "shown"))].join() || "not drawn"); };
      const W = PARTS.watch, bad = [], GONE = "not drawn", DIM = "lent";
      // [story, what is left once the settings hide the parts (dimmed where the story acts on them), parts]; the bar and
      // the channel are hidden apart from what is inside them
      for (const [story, left, ...parts] of [
        ["miniplayer_swipe_up_expand", GONE, W.subscribe, W.like, W.share, W.save, W.clip, W.comments, W.related],
        ["miniplayer_swipe_up_expand", GONE, W.bar, W.channel.split(" ")[0]], ["miniplayer_swipe_up_expand", GONE, W.channel.split(" ")[1]],
        ["loop_count", GONE, W.related], ["bypass_ambient_mode_restrictions", GONE, W.related, W.like], ["hide_shorts_video_description", GONE, PARTS.description.chapters],
        ["enhanced_ambient_mode_dim_duration", DIM, W.related], ["open_system_share_sheet", DIM, W.bar, W.share], ["ryd_estimated_like", DIM, W.like],
        ["hide_disabled_comments_button", DIM, W.bar, W.comment], ["hide_comments_carousel", DIM, W.comments], ["hide_comments_preview_comment_cards", DIM, W.preview],
      ]) {
        const a = await now(story, parts); parts.forEach(k => setPref("morphe_" + k, true));
        const b = await now(story, parts); parts.forEach(k => setPref("morphe_" + k, false));
        parts.forEach((k, i) => { if (a[i] !== "shown" || b[i] !== left) bad.push(`${story} / ${k}: ${a[i]}, then ${b[i]}`); });
      }
      return bad;
    });
    ok(!r.length, `each part is drawn, and goes (or dims, where the story acts on it) with its setting: ${r.join("; ")}`);
    ok(!errors.length, errors.join("; "));
    await ctx.close();
  },
}];
