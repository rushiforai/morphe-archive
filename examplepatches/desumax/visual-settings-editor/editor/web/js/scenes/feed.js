"use strict";
// The home feed.
import "./player.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { I, esc, ART, VIDEOS, thumb, av, selected, V, C } from "../core.js";
import { SCENES } from "./shared.js";

SCENES.feed = () => {
  const layout = V("morphe_feed_card_layout");
  // Default leaves it to YouTube's A/B test, which on most accounts now sends the card layout
  const cards = layout === "CARDS" || layout === "CARDS_WITH_ACTION_BUTTONS" || layout === "DEFAULT";
  const actions = layout === "CARDS_WITH_ACTION_BUTTONS";
  const abNote = layout === "DEFAULT" && selected === "morphe_feed_card_layout" ? `<div class="demo-label" style="position:sticky;top:6px;left:8px;z-index:30;display:inline-block;margin:6px 8px 0">Default: YouTube picks per account (A/B test), often cards</div>` : "";
  const vcard = (i, opts = {}) => {
    const progress = C("hide_seekbar_thumbnail", `<div style="height:3px;background:rgba(255,255,255,.3)"><div style="height:3px;width:${opts.prog || 0}%;background:#ff0033"></div></div>`, { style: "position:absolute;left:0;right:0;bottom:0" });
    const tn = C("hide_video_thumbnail", `<div style="position:relative">${thumb(i, cards ? "border-radius:12px 12px 0 0" : "border-radius:0", `<span class="dur">${VIDEOS[i].d}</span>${opts.prog ? progress : ""}${C("feed_watch_later_button", `<span style="width:28px;height:28px;border-radius:50%;background:rgba(0,0,0,.65);display:grid;place-items:center">${I("clock", "ico", 'style="width:16px;height:16px"')}</span>`, { style: "position:absolute;right:8px;top:8px" })}${C("native_queue_thumbnail_button", `<span style="width:28px;height:28px;border-radius:50%;background:rgba(0,0,0,.65);display:grid;place-items:center">${I("queue", "ico", 'style="width:16px;height:16px"')}</span>`, { style: "position:absolute;right:42px;top:8px" })}${i === 1 ? C("hide_video_labels", `<span style="display:flex;gap:4px"><span style="padding:1px 5px;border-radius:3px;background:#f1f1f1;color:#0f0f0f;font-size:10px;font-weight:600">NEW</span><span style="padding:1px 5px;border-radius:3px;background:rgba(0,0,0,.7);font-size:10px;font-weight:600">4K</span></span>`, { style: "position:absolute;left:8px;top:8px" }) : ""}`)}</div>`, { blk: 1 });
    const meta = `<div style="display:flex;gap:10px;padding:10px 12px ${actions ? 4 : 12}px">${av(i, 34)}<div style="flex:1;min-width:0"><div class="t1"${cards ? ' style="font-weight:400"' : ""}>${esc(VIDEOS[i].t)}</div>
      <div class="t2" style="display:flex;flex-wrap:wrap;gap:0 4px;margin-top:2px"><span>${VIDEOS[i].c}</span>${C("hide_view_count", `<span>· ${VIDEOS[i].v}</span>`, { tag: "span" })}${C("hide_upload_time", `<span>· ${VIDEOS[i].a}</span>`, { tag: "span" })}</div></div>${I("more", "ico", 'style="width:18px;height:18px;flex:none"')}</div>`;
    // FeedCardLayoutPatch: compact mono text buttons under the card: like, comment (opens the video with its
    // comments) and save (to Watch later), lined up under the title
    const tb = (n, t) => `<span style="display:inline-flex;align-items:center;gap:5px;height:28px;padding:0 8px;border-radius:14px;font-size:12px;font-weight:500;color:#f1f1f1">${I(n, "ico", 'style="width:18px;height:18px"')}${t}</span>`;
    const acts = actions ? `<div class="c" data-also="morphe_feed_card_layout"${i ? "" : ' data-focus="morphe_feed_card_layout"'} style="display:flex;gap:2px;padding:0 8px 8px 48px">${tb("like", ["48K", "12K", "3.4K"][i % 3])}${tb("comment", ["1.2K", "341", "88"][i % 3])}${tb("save", "Save")}</div>` : "";
    // cards: 12 dp corners, 12 dp at the sides and 6 dp above and below each card (12 between two)
    // what the layout changes stands for the setting, so it flashes on a change instead of the whole preview
    // (round 137): the action rows when the layout adds them, otherwise each card's frame
    return `<div${actions ? "" : ' class="c" data-also="morphe_feed_card_layout"'} style="${cards ? "margin:6px 12px;background:#1c1c1c;border-radius:12px;overflow:hidden" : "margin-bottom:6px"}">${tn}${meta}${acts}</div>`;
  };
  const logo = `<div style="width:28px;height:20px;border-radius:6px;background:#ff0033;display:grid;place-items:center">${I("play", "ico", 'style="width:14px;height:14px"')}</div><b style="font-size:17px;letter-spacing:-.4px">YouTube</b>`;
  const doodle = `<div class="doodle"><span style="background:#4285f4">Y</span><span style="background:#ea4335">o</span><span style="background:#fbbc05">u</span><span style="background:#34a853">T</span><span style="background:#ff0033">ube</span></div>`;
  return `<div style="background:#0f0f0f;height:350px;overflow-y:auto;scrollbar-width:thin" class="inner-scroll">
    ${abNote}
    <div style="display:flex;align-items:center;padding:8px 6px 4px 12px;gap:4px">
      ${C("hide_youtube_doodles", doodle, { style: "display:flex;align-items:center" })}<div class="plainlogo" style="display:flex;align-items:center;gap:4px">${logo}</div>
      <div style="flex:1"></div>${C("hide_cast_button", I("cast", "ico", 'style="margin:0 8px"'))}${I("bell", "ico", 'style="margin:0 8px"')}${I("search", "ico", 'style="margin:0 8px"')}
    </div>
    ${C("hide_filter_bar_in_feed", `<div style="display:flex;gap:8px;padding:10px 12px;overflow-x:auto;scrollbar-width:none">${["All", "Music", "Live", "Gaming", "Podcasts", "Trains"].map((t, i) => `<span class="chip" style="${i === 0 ? "background:#f1f1f1;color:#0f0f0f" : ""}">${t}</span>`).join("")}</div>`, { blk: 1 })}
    ${vcard(0, { prog: 64 })}
    ${C("hide_shorts_home", `<div style="padding:4px 12px 14px"><div style="display:flex;gap:6px;align-items:center;margin-bottom:8px">${I("shorts", "ico", 'style="fill:#ff0033"')}<b style="font-size:16px">Shorts</b></div>
      <div style="display:grid;grid-template-columns:repeat(3,1fr);gap:6px">${[5, 6, 7].map(i => `<div style="aspect-ratio:9/16;border-radius:8px;background:${ART[i]};position:relative"><div style="position:absolute;left:6px;bottom:6px;right:6px;font-size:11px;font-weight:500">${["Snow in 3 seconds", "Cat vs cucumber", "Tiny pancakes"][i - 5]}</div></div>`).join("")}</div></div>`, { blk: 1 })}
    ${C("hide_community_posts", `<div style="margin:0 12px 14px;border:1px solid #333;border-radius:12px;padding:12px"><div style="display:flex;gap:8px;align-items:center">${av(3, 24)}<span class="t1" style="font-size:13px">Pocket Science</span><span class="t2">· 1 day ago</span></div><div style="font-size:13.5px;margin-top:8px;line-height:1.4">Next week: why ice is slippery. Guess the answer below!</div><div style="display:flex;gap:16px;margin-top:10px" class="t2">${I("like", "ico", 'style="width:18px;height:18px;fill:#aaa"')} 2.1K ${I("comment", "ico", 'style="width:18px;height:18px;fill:#aaa"')} 340</div></div>`, { blk: 1 })}
    ${C("hide_mix_playlists", `<div style="display:flex;gap:10px;padding:0 12px 14px"><div style="width:150px;flex:none;position:relative">${thumb(4)}<div style="position:absolute;right:0;top:0;bottom:0;width:44%;background:rgba(0,0,0,.7);display:grid;place-items:center;border-radius:0 8px 8px 0">${I("queue")}</div></div><div><div class="t1" style="font-size:13px">Mix: Lo-fi beats</div><div class="t2">Midnight Tapes, Nujabes and more</div></div></div>`, { blk: 1 })}
    ${vcard(1)}
    ${C("hide_live_streams", `<div style="position:relative">${vcard(2)}<span style="position:absolute;left:${cards ? 18 : 8}px;top:8px;background:#cc0000;font-size:11px;font-weight:700;padding:1px 5px;border-radius:3px">LIVE</span></div>`, { blk: 1 })}
  </div>`;
};
