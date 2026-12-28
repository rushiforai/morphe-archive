"use strict";
// Stories: Return YouTube Dislike.
import "./danmaku.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { textSwap } from "../dom.js";
import { V } from "../core.js";
import { AWAY, scen, device, at } from "./kit.js";
import { pageRows } from "../demos/more.js";
import { ico7, row7, big7, tgt7, hidePage, feed7, player7, next7 } from "./kit-more.js";
import { likePill7 } from "./danmaku.js";

// ---------- Return YouTube Dislike: the settings that act away from the action bar (they did nothing)
// ReturnYouTubeDislike.createDislikeSpan: on a video whose creator hid the likes, the like button says "Hidden by
// owner" unless estimated likes are on, which show the like count Return YouTube Dislike estimates
scen("watch", "ryd_estimated_like", (box, on) => {
  // the dislike count is left out: the phone is narrow and "Hidden by owner" is what the story is about
  const pill = likePill7(`<span class="lkc7">Like</span>`, "");
  box.innerHTML = device("port", pageRows(player7(3) + `<b style="font-size:7px">Building a tiny cabin</b>` + pill + next7(2, "Night train to Bodø")));
  const dev = box.querySelector(".dev");
  // the count arrives from Return YouTube Dislike a moment after the page, as it does in the app
  at(450, () => { const l = dev.querySelector(".lkc7"), was = l.textContent; l.textContent = on ? "~41K" : "Hidden by owner"; l.classList.add("chg7"); textSwap(l, was); });
  return ""; // no lines (a permanent rule for every new animation)
});
// FeedEngagementCountsPatch: a badge on feed thumbnails with the like icon and count and/or the like ratio
// (with a like bar under it). Its place: in one row continuing the view count badge at the bottom
// (NEXT_TO_VIEW_COUNT), stacked at the middle of the right edge under the Watch later button (MIDDLE_RIGHT), or
// stacked at the top left (TOP_LEFT). One picture for its three settings.
// The badge is 10% smaller than the stock badges' text was drawn here and its contents sit in its middle,
// top to bottom and side to side: one line height, the same room above and below, the like
// bar inside that room. The thumbnail is a real one, 16:9 and the full width of the screen as in the app's
// feed, so the badge's place reads clearly.
// (the like bar as far under the words as the badge's edge is above them: Show feed thumbnail like
// percentage, "the text above the like bar need better centering")
function feedLikeBadge({ count, ratio, pos }) {
  if (!count && !ratio) return "";
  const bar = ratio ? `<i style="display:block;height:1.35px;margin-top:1.2px;border-radius:1px;background:linear-gradient(90deg,#f1f1f1 96%,#ff4e45 96%)"></i>` : "";
  const c = count ? `<span style="display:flex;gap:1.35px;align-items:center">${ico7("like", 4.95, "#fff")}<span>48K</span></span>` : "", r = ratio ? `<span>96%</span>` : "";
  const box7 = "background:rgba(0,0,0,.75);border-radius:2px;padding:1.2px 2.3px;font-size:4.5px;font-weight:600;color:#fff;line-height:1;align-content:center";
  if (pos === "NEXT_TO_VIEW_COUNT") return `<div class="fb7" style="position:absolute;left:3px;bottom:3px;${box7};display:grid"><div style="display:flex;gap:2px;align-items:center;justify-content:center"><span>1.2M views</span><span style="width:.5px;height:4.5px;background:#888"></span>${c}${r}</div>${bar}</div>`;
  // stacked: the like bar spans the badge right under the ratio (it had no width in the centred grid, so
  // the badge only showed an empty strip at its bottom), and at MIDDLE_RIGHT the badge ends
  // under the Watch later button and above the duration badge (FeedEngagementCountsPatch: top =
  // max(minTop, middle - height / 2)) instead of covering either
  const at7 = pos === "MIDDLE_RIGHT" ? "right:3px;top:50%;translate:0 -50%" : "left:3px;top:3px";
  return `<div class="fb7" style="position:absolute;${at7};${box7};font-size:4.15px;display:grid;justify-items:center;gap:.6px">${c}${r}${bar.replace("margin-top:1.2px", "margin-top:0;justify-self:stretch")}</div>`;
}
function feedLikeScen(key, plan) {
  AWAY.add("morphe_" + key);
  scen("watch", key, (box, v) => {
    // the Watch later button at the top right is stock and drawn in every place (the badge sits under it at
    // MIDDLE_RIGHT, FeedEngagementCountsPatch's TOP_BUTTON_DP), so comparing two places flashes only the badge
    const o = plan(v), d = `<span style="position:absolute;right:3px;top:3px;width:9px;height:9px;border-radius:50%;background:rgba(0,0,0,.6);display:grid;place-items:center">${ico7("clock", 6, "#fff")}</span>`;
    // the stock badges: views at the bottom left (or none where the like row takes its place), the duration at the bottom right
    const base = `${o.pos === "NEXT_TO_VIEW_COUNT" && (o.count || o.ratio) ? "" : `<span class="ctx7" style="position:absolute;left:3px;bottom:3px;background:rgba(0,0,0,.75);border-radius:2px;padding:1px 2.5px;font-size:5px;font-weight:600">1.2M views</span>`}<span style="position:absolute;right:3px;bottom:3px;background:rgba(0,0,0,.75);border-radius:2px;padding:1px 2.5px;font-size:5px;font-weight:600">12:04</span>${d}`;
    box.innerHTML = device("port", pageRows(feed7(big7(3, "Building a tiny cabin", base, "aspect-ratio:16/9;margin:0 -6px;border-radius:0") + row7(2, "Night train to Bodø") + row7(4, "Lo-fi beats"))));
    const dev = box.querySelector(".dev"), th = dev.querySelector(".th7"); // big7's thumbnail
    // the badge comes in once the counts are fetched, as in the app
    const badge = feedLikeBadge(o);
    if (badge && th) at(400, () => { th.insertAdjacentHTML("beforeend", badge); const b = th.querySelector(".fb7"); b.classList.add("chg7"); b.animate([{ opacity: 0, scale: .8 }, { opacity: 1, scale: 1 }], { duration: 260, easing: "ease-out" }); if (o.pos === "NEXT_TO_VIEW_COUNT") th.querySelectorAll(":scope > span").forEach(s => { if (/views/.test(s.textContent)) s.remove(); }); });
    return "";
  });
}
const feedNow = () => ({ count: !!V("morphe_ryd_feed_like_count"), ratio: !!V("morphe_ryd_feed_like_ratio"), pos: String(V("morphe_ryd_feed_counts_position") || "NEXT_TO_VIEW_COUNT") });
feedLikeScen("ryd_feed_like_count", on => ({ ...feedNow(), count: !!on }));
feedLikeScen("ryd_feed_like_ratio", on => ({ ...feedNow(), ratio: !!on }));
// (the list Morphe 2.9 made of the two)
feedLikeScen("ryd_feed_likes", v => ({ ...feedNow(), count: v === "COUNT" || v === "BOTH", ratio: v === "PERCENTAGE" || v === "BOTH" }));
// the place only shows with something in it: with neither switched on, the picture shows both
feedLikeScen("ryd_feed_counts_position", v => { const n = feedNow(), any = n.count || n.ratio; return { count: any ? n.count : true, ratio: any ? n.ratio : true, pos: String(v) }; });
// The connection error alerts of Return YouTube Dislike and SponsorBlock, drawn as DeArrow's is
AWAY.add("morphe_ryd_toast_on_connection_error"); AWAY.add("morphe_sb_toast_on_connection_error");
hidePage("watch", "ryd_toast_on_connection_error", "Return YouTube Dislike can't reach its server", () => player7(3) + `<b style="font-size:7px">Building a tiny cabin</b>${likePill7("48K", "")}` + next7(2, "Night train to Bodø") + tgt7(`<div style="padding:3px 5px;border-radius:8px;background:#323232;font-size:6px;text-align:center">Dislikes are temporarily not available (API timed out)</div>`), { invert: true });
hidePage("sponsorblock", "sb_toast_on_connection_error", "SponsorBlock can't reach its server", () => player7(3, `<div style="position:absolute;left:4px;right:4px;bottom:3px;height:1.5px;background:rgba(255,255,255,.35)"><div style="width:30%;height:100%;background:#f00"></div></div>`) + `<b style="font-size:7px">Building a tiny cabin</b>` + next7(2, "Night train to Bodø") + next7(4, "Lo-fi beats") + tgt7(`<div style="padding:3px 5px;border-radius:8px;background:#323232;font-size:6px;text-align:center">SponsorBlock is temporarily not available (API timed out)</div>`), { invert: true });
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
expose({ feedLikeBadge: () => feedLikeBadge, feedLikeScen: () => feedLikeScen, feedNow: () => feedNow },
  { feedLikeBadge: v => (feedLikeBadge = v), feedLikeScen: v => (feedLikeScen = v) });
