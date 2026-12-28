"use strict";
// The home feed.
import "./player.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { I, esc, ART, AV, VIDEOS, thumb, av, selected, PREF, V, C } from "../core.js";
import { PARTS } from "../parts.js";
import { SCENES, SCENE_SEL } from "./shared.js";
import { liquid, liquidTint, headerLogo } from "./nav.js";

// the Default layout's note shows while Feed card layout is selected (abNote);
// Minimum / Maximum views draw the feed of view counts (viewsFeed)
const feedSel = x => x === "morphe_feed_card_layout" || /^morphe_hide_videos_by_views_(minimum|maximum)$/.test(x || "");
SCENE_SEL.feed = (k, prev) => feedSel(k) || feedSel(prev);
// View count filter, Minimum views and Maximum views (ViewCountFilter; New tab review: "need some kind of light rejection
// animation as I scroll the wheel"). A live UI icon: while one of them is picked, the Home feed lists videos whose
// view counts run from a few hundred to millions (rounded as YouTube shows them, so 4.8K counts as 4,800). A video
// with fewer views than Minimum or more than Maximum (0 = none) is rejected the moment the value passes its count:
// a small shake as it fades to grey, its count in red; one let back in fades up again. Each draw remembers what was
// rejected (VIEW_WAS), so only a video whose state just changed moves.
const VIEW_KEYS = new Set(["morphe_hide_videos_by_views_minimum", "morphe_hide_videos_by_views_maximum"]);
const VIEW_FEED = [[2, 2900000, "2.9M"], [1, 486000, "486K"], [3, 48000, "48K"], [5, 4800, "4.8K"], [0, 860, "860"]]; // (all five in view)
const VIEW_WAS = {}, VIEW_MOVE_MS = 340; // (the longer of the two motions, base.css rjin7)
const viewRejected = (n, min, max) => (min > 0 && n < min) || (max > 0 && n > max); // ViewCountFilter isOutsideRange
function viewsFeed() {
  const min = +V("morphe_hide_videos_by_views_minimum") || 0, max = +V("morphe_hide_videos_by_views_maximum") || 0;
  const rows = VIEW_FEED.map(([i, n, short]) => {
    // a redraw while it still moves (the next value of a fast turn) carries the motion on where it was
    const out = viewRejected(n, min, max), now = performance.now(), was = VIEW_WAS[i];
    if (!was || was.out !== out) VIEW_WAS[i] = { out, t: was ? now : -1e9 };
    const age = now - VIEW_WAS[i].t, moving = age < VIEW_MOVE_MS;
    const cls = (out ? "rj7" : "") + (moving ? (out ? " rjin7" : " rjout7") : "");
    return `<div class="vrow7 ${cls}" data-views="${n}" style="${moving ? `animation-delay:${-Math.round(age)}ms;` : ""}display:flex;gap:10px;padding:0 12px 8px">${thumb(i, "width:90px;flex:none;border-radius:6px", `<span class="dur">${VIDEOS[i].d}</span>`)}
      <div style="flex:1;min-width:0"><div class="t1" style="white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${esc(VIDEOS[i].t)}</div>
      <div class="t2" style="margin-top:2px">${esc(VIDEOS[i].c)}</div><div class="t2"><span class="vc7">${short} views</span> · ${VIDEOS[i].a}</div></div></div>`;
  }).join("");
  const logo = `<div style="width:28px;height:20px;border-radius:6px;background:${headerLogo()[1]};display:grid;place-items:center">${I("play", "ico", 'style="width:14px;height:14px"')}</div><b style="font-size:17px;letter-spacing:-.5px">${headerLogo()[0]}</b>`;
  return `<div style="background:#0f0f0f;height:350px;overflow-y:auto;scrollbar-width:thin" class="inner-scroll">
    <div style="display:flex;align-items:center;padding:8px 6px 10px 12px;gap:4px">${logo}<div style="flex:1"></div>${I("bell", "ico", 'style="margin:0 8px"')}${I("search", "ico", 'style="margin:0 8px"')}</div>
    ${C("hide_videos_by_views_minimum", rows, { also: "hide_videos_by_views_maximum" })}</div>`;
}
// Glass thumbnail badges: switching it, the badges grow, frost over (or clear) while they are big, and shrink back; at
// their own size the change could hardly be seen (Dec 12). A redraw while they move carries the motion on (as VIEW_WAS).
const GLASS_KEY = "morphe_feed_glass_badges", GLASS_MOVE_MS = 1900; // (preview.css fgbin7 / fgbout7)
let glassAt = -1e9;
// (select.js afterChange: the switch itself starts it, not a redraw that finds another value. Switched where the feed is
// not on screen yet, such as the New tab, it waits for the preview to open)
function glassFlip() { glassAt = performance.now() + (document.querySelector("#stage .dur") ? 0 : 450); }
function glassMotion(on) {
  const age = performance.now() - glassAt;
  return age < GLASS_MOVE_MS ? { cls: on ? " fgbm7 fgbin7" : " fgbm7 fgbout7", css: `animation-delay:${-Math.round(age)}ms` } : { cls: "", css: "" };
}
// Feed card layout (FeedCardLayoutPatch.FeedCardLayout): cards, their like, comment and save buttons, and a glow from the
// colours of the channel's picture. Default leaves it to YouTube's A/B test, which on most accounts now sends the cards
const feedCards = (v = V("morphe_feed_card_layout")) => ({ cards: /^CARDS|^DEFAULT$/.test(v), actions: /ACTION_BUTTONS/.test(v), glow: /GLOW/.test(v) });
// a card's background, with the glow of channel picture i
const cardPaint = (glow, i) => `background:${glow ? `linear-gradient(to top right, color-mix(in srgb, ${AV[i % AV.length]} 45%, #1c1c1c), #1c1c1c 75%)` : "#1c1c1c"}`;
SCENES.feed = () => {
  if (VIEW_KEYS.has(selected)) return viewsFeed();
  const layout = V("morphe_feed_card_layout");
  const { cards, actions, glow } = feedCards(layout);
  const abNote = layout === "DEFAULT" && selected === "morphe_feed_card_layout" ? `<div class="demo-label" style="position:sticky;top:6px;left:8px;z-index:30;display:inline-block;margin:6px 8px 0">Default: YouTube picks per account (A/B test), often cards</div>` : "";
  const glass = !!V(GLASS_KEY), gm = glassMotion(glass);
  const vcard = (i, opts = {}) => {
    const progress = C("hide_seekbar_thumbnail", `<div style="height:3px;background:rgba(255,255,255,.3)"><div style="height:3px;width:${opts.prog || 0}%;background:#ff0033"></div></div>`, { style: "position:absolute;left:0;right:0;bottom:0" });
    // Glass thumbnail badges (GlassThumbnailBadgesPatch): the duration and Morphe's thumbnail buttons drawn as frosted
    // glass (the thumbnail behind blurred 8 dp, a light dark tint, a thin white rim), corners at 0.3 of the height
    // instead of a pill
    const lg = glass && liquid("badges"), gb = (glass ? " fgb7" : "") + (lg ? " lgb7" : "") + gm.cls;
    const gs = gm.css + (lg ? `;--lgt:${Math.min(.54, .18 + liquidTint() * .42).toFixed(3)}` : ""); // (LiquidGlassBadges)
    const tn = C("hide_video_thumbnail", `<div style="position:relative">${thumb(i, cards ? "border-radius:12px 12px 0 0" : "border-radius:0", `${C("feed_glass_badges", VIDEOS[i].d, { tag: "span", cls: "dur" + gb, style: gs })}${opts.prog ? progress : ""}${C("feed_watch_later_button", `<span class="tbb7${gb}" style="${gs}">${I("clock", "ico", 'style="width:16px;height:16px"')}</span>`, { style: "position:absolute;right:8px;top:8px" })}${C(PARTS.feed.queue, `<span class="tbb7${gb}" style="--go:62px 0;${gs}">${I("queue", "ico", 'style="width:16px;height:16px"')}</span>`, { style: "position:absolute;right:42px;top:8px" })}${i === 1 ? C("hide_video_labels", `<span style="display:flex;gap:4px"><span style="padding:1px 5px;border-radius:3px;background:#f1f1f1;color:#0f0f0f;font-size:10px;font-weight:600">NEW</span><span style="padding:1px 5px;border-radius:3px;background:rgba(0,0,0,.7);font-size:10px;font-weight:600">4K</span></span>`, { style: "position:absolute;left:8px;top:8px" }) : ""}`)}</div>`, { blk: 1 });
    const meta = `<div style="display:flex;gap:10px;padding:10px 12px ${actions ? 4 : 12}px">${av(i, 34)}<div style="flex:1;min-width:0"><div class="t1"${cards ? ' style="font-weight:400"' : ""}>${esc(VIDEOS[i].t)}</div>
      <div class="t2" style="display:flex;flex-wrap:wrap;gap:0 4px;margin-top:2px"><span>${VIDEOS[i].c}</span>${C(PARTS.feed.views, `<span>· ${VIDEOS[i].v}</span>`, { tag: "span" })}${C("hide_upload_time", `<span>· ${VIDEOS[i].a}</span>`, { tag: "span" })}</div></div>${I("more", "ico", 'style="width:18px;height:18px;flex:none"')}</div>`;
    // FeedCardLayoutPatch: compact mono text buttons under the card: like, comment (opens the video with its
    // comments) and save (to Watch later), lined up under the title
    const tb = (n, t) => `<span style="display:inline-flex;align-items:center;gap:5px;height:28px;padding:0 8px;border-radius:14px;font-size:12px;font-weight:500;color:#f1f1f1">${I(n, "ico", 'style="width:18px;height:18px"')}${t}</span>`;
    const acts = actions ? `<div class="c" data-also="morphe_feed_card_layout"${i ? "" : ' data-focus="morphe_feed_card_layout"'} style="display:flex;gap:2px;padding:0 8px 8px 48px">${tb("like", ["48K", "12K", "3.4K"][i % 3])}${tb("comment", ["1.2K", "341", "88"][i % 3])}${tb("save", "Save")}</div>` : "";
    // cards: 12 dp corners, 12 dp at the sides and 6 dp above and below each card (12 between two)
    // what the layout changes stands for the setting, so it flashes on a change instead of the whole preview
    // (round 137): the action rows when the layout adds them, otherwise each card's frame
    return `<div${actions ? "" : ' class="c" data-also="morphe_feed_card_layout"'} style="${cards ? `margin:6px 12px;${cardPaint(glow, i)};border-radius:12px;overflow:hidden` : "margin-bottom:6px"}">${tn}${meta}${acts}</div>`;
  };
  const logo = `<div style="width:28px;height:20px;border-radius:6px;background:${headerLogo()[1]};display:grid;place-items:center">${I("play", "ico", 'style="width:14px;height:14px"')}</div><b style="font-size:17px;letter-spacing:-.4px">${headerLogo()[0]}</b>`;
  const doodle = `<div class="doodle"><span style="background:#4285f4">Y</span><span style="background:#ea4335">o</span><span style="background:#fbbc05">u</span><span style="background:#34a853">T</span><span style="background:#ff0033">ube</span></div>`;
  // the cards of a playlist, a course and a podcast (LayoutComponentsFilter.hidePlaylistCards, by the icon of their badge)
  const listCards = [["playlist", 3, "plist", "14 videos", "Cabin build, start to finish", "Fjord & Timber · Playlist"], ["course", 5, "course", "12 lessons", "Woodworking for beginners", "Pocket Science · Course"],
    ["podcast", 6, "podcast", "38 episodes", "The slow train podcast", "Slow Rails · Podcast"]].map(([kind, i, icon, n, t, sub]) => !PREF[`morphe_hide_${kind}_cards`] ? "" : C(`hide_${kind}_cards`, `<div style="display:flex;gap:10px;padding:4px 12px 14px"><div style="width:150px;flex:none;position:relative"><i style="position:absolute;left:8px;right:8px;top:-4px;height:8px;border-radius:6px;background:#5a5a5a"></i>${thumb(i, "position:relative;box-shadow:0 0 0 1.5px #0f0f0f")}<span style="position:absolute;right:5px;bottom:5px;display:flex;gap:3px;align-items:center;padding:1px 5px 1px 3px;border-radius:4px;background:rgba(0,0,0,.8);font-size:11px;font-weight:500">${I(icon, "ico", 'style="width:13px;height:13px"')}${n}</span></div><div><div class="t1" style="font-size:13px">${t}</div><div class="t2">${sub}</div></div></div>`, { blk: 1 })).join("");
  return `<div style="background:#0f0f0f;height:350px;overflow-y:auto;scrollbar-width:thin" class="inner-scroll">
    ${abNote}
    <div style="display:flex;align-items:center;padding:8px 6px 4px 12px;gap:4px">
      ${C("hide_youtube_doodles", doodle, { style: "display:flex;align-items:center" })}<div class="plainlogo" style="display:flex;align-items:center;gap:4px">${logo}</div>
      <div style="flex:1"></div>${C(PARTS.toolbar.cast, I("cast", "ico", 'style="margin:0 8px"'))}${I("bell", "ico", 'style="margin:0 8px"')}${I("search", "ico", 'style="margin:0 8px"')}
    </div>
    ${C(PARTS.feed.chips, `<div class="hs7" style="display:flex;gap:8px;padding:10px 12px;overflow-x:auto;scrollbar-width:none">${["All", "Music", "Live", "Gaming", "Podcasts", "Trains"].map((t, i) => `<span class="chip" style="${i === 0 ? "background:#f1f1f1;color:#0f0f0f" : ""}">${t}</span>`).join("")}</div>`, { blk: 1 })}
    ${vcard(0, { prog: 64 })}
    ${C("hide_shorts_home", `<div style="padding:4px 12px 14px"><div style="display:flex;gap:6px;align-items:center;margin-bottom:8px">${I("shorts", "ico", 'style="fill:#ff0033"')}<b style="font-size:16px">Shorts</b></div>
      <div style="display:grid;grid-template-columns:repeat(3,1fr);gap:6px">${[5, 6, 7].map(i => `<div style="aspect-ratio:9/16;border-radius:8px;background:${ART[i]};position:relative"><div style="position:absolute;left:6px;bottom:6px;right:6px;font-size:11px;font-weight:500">${["Snow in 3 seconds", "Cat vs cucumber", "Tiny pancakes"][i - 5]}</div></div>`).join("")}</div></div>`, { blk: 1 })}
    ${C(PARTS.feed.post, `<div style="margin:0 12px 14px;border:1px solid #333;border-radius:12px;padding:12px"><div style="display:flex;gap:8px;align-items:center">${av(3, 24)}<span class="t1" style="font-size:13px">Pocket Science</span><span class="t2">· 1 day ago</span></div><div style="font-size:13.5px;margin-top:8px;line-height:1.4">Next week: why ice is slippery. Guess the answer below!</div><div style="display:flex;gap:16px;margin-top:10px" class="t2">${I("like", "ico", 'style="width:18px;height:18px;fill:#aaa"')} 2.1K ${I("comment", "ico", 'style="width:18px;height:18px;fill:#aaa"')} 340</div></div>`, { blk: 1 })}
    ${C("hide_mix_playlists", `<div style="display:flex;gap:10px;padding:0 12px 14px"><div style="width:150px;flex:none;position:relative">${thumb(4)}<div style="position:absolute;right:0;top:0;bottom:0;width:44%;background:rgba(0,0,0,.7);display:grid;place-items:center;border-radius:0 8px 8px 0">${I("queue")}</div></div><div><div class="t1" style="font-size:13px">Mix: Lo-fi beats</div><div class="t2">Midnight Tapes, Nujabes and more</div></div></div>`, { blk: 1 })}
    ${listCards}
    ${vcard(1)}
    ${C("hide_live_streams", `<div style="position:relative">${vcard(2)}<span style="position:absolute;left:${cards ? 18 : 8}px;top:8px;background:#cc0000;font-size:11px;font-weight:700;padding:1px 5px;border-radius:3px">LIVE</span></div>`, { blk: 1 })}
  </div>`;
};
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { GLASS_KEY, glassFlip, feedCards, cardPaint };
expose({ feedSel: () => feedSel, VIEW_KEYS: () => VIEW_KEYS, VIEW_FEED: () => VIEW_FEED, VIEW_WAS: () => VIEW_WAS,
  VIEW_MOVE_MS: () => VIEW_MOVE_MS, viewRejected: () => viewRejected, viewsFeed: () => viewsFeed,
  GLASS_KEY: () => GLASS_KEY, GLASS_MOVE_MS: () => GLASS_MOVE_MS, glassAt: () => glassAt, glassFlip: () => glassFlip,
  glassMotion: () => glassMotion, feedCards: () => feedCards, cardPaint: () => cardPaint },
  { viewsFeed: v => (viewsFeed = v), glassAt: v => (glassAt = v), glassFlip: v => (glassFlip = v),
  glassMotion: v => (glassMotion = v) });
