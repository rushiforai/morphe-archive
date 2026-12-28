"use strict";
// Stories: the watch page, per action bar layout.
import "./version.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { I, esc, VIDEOS, thumb, av, def, V, C } from "../core.js";
import { PARTS } from "../parts.js";
import { SCENES, videoFrame } from "../scenes/shared.js";

// ------------------------------------------------------------------ watch page, per action bar layout
SCENES.watch = () => {
  // RestoreOldVideoActionBarPatch.VideoActionBarLayout:
  //   DEFAULT: what the server sends (21.36+: the channel at the start of the action bar, "compact_channel_bar");
  //   CLASSIC: pills with their text, scrolling in one row that starts with the subscribe button;
  //   CLASSIC_TWO_ROWS: the same pills in their own row, below a channel row with the subscribe button at its end;
  //   MINIMAL: like, dislike, share and save as an icon above its text (at most 5 visible, 150 wide), every
  //   other button in a "More actions" menu, the subscribe button in the channel row.
  const layout = V("morphe_video_action_bar_layout");
  const modern = layout === "DEFAULT", minimal = layout === "MINIMAL", classic = layout === "CLASSIC";
  // the dislike count always exists: off, it's hidden like any other element, so its outline and ghost show
  const dislike = V("morphe_ryd_dislike_percentage") ? "4%" : "2.1K", rydOn = !!V("morphe_ryd_enabled");
  const act = (k, icon, label) => C(k, `<div class="chip">${I(icon)}${label}</div>`);
  // Hide like count: only the number goes, the Like button stays (VideoActionButtonsFilter)
  const LIKES = C("hide_like_count", `<span class="rollnum" data-n="48">48K</span>`, { tag: "span" });
  const likeChip = C(PARTS.watch.like, `<div class="chip likechip" style="padding:0;gap:0"><span style="display:flex;gap:6px;align-items:center;padding:0 10px 0 12px;border-right:1px solid #444">${I("like")}${LIKES}</span><span style="padding:0 12px;display:flex;gap:6px;align-items:center">${I("dislike")}${C("ryd_enabled", `<span>${dislike}</span>`, { tag: "span", also: "ryd_dislike_percentage" })}</span></div>`);
  const subBtn = `<div class="chip subbtn" style="background:#f1f1f1;color:#0f0f0f">Subscribe</div>`;
  // The channel element (compact_channel_bar): avatar and name, then Join and Subscribe
  // (compact_channel_bar_animated_buttons). Read from Morphe's filters: Hide channel bar removes every
  // compact_channel_bar (LayoutComponentsFilter), so the whole element, not only the avatar; Hide channel
  // and Subscribe button removes it in the action bar or in the channel row above it, Hide Subscribe button
  // its Join and Subscribe buttons (VideoActionButtonsFilter), Hide Join button its Join button
  // (compact_channel_bar_inner with "sponsorships"). Join is part of this element, never an action button.
  const subGroup = (join, sub) => C(PARTS.watch.subscribe, C("hide_join_membership_button", join, { tag: "span", style: "display:inline-flex" }) + sub, { tag: "span", style: "display:inline-flex;align-items:center;gap:6px;flex:none" });
  const [chBar, chProfile] = PARTS.watch.channel.split(" ");
  const channelEl = (inner, o = {}) => C(chBar, C(chProfile, inner, { style: o.inner || "" }), { blk: o.blk, style: o.outer || "" });
  const channelChip = channelEl(`<div class="chip" style="padding:0 4px 0 4px;gap:6px">${av(0, 26)}<span style="font-size:12.5px">Fjord & Timber</span>${subGroup(`<span class="chip" style="height:26px;background:transparent;border:1px solid #555;font-size:12px;padding:0 10px">Join</span>`, `<span class="chip subbtn" style="height:26px;background:#f1f1f1;color:#0f0f0f;font-size:12px;padding:0 10px">Subscribe</span>`)}</div>`, { outer: "display:flex;flex:none", inner: "display:flex" });
  const rest = [act(PARTS.watch.comment, "comment", "1.2K"), act(PARTS.watch.share, "share", "Share"), act(PARTS.watch.save, "save", "Save"), act("hide_remix_button", "remix", "Remix"), act("hide_thanks_button", "dollar", "Thanks"),
    act("hide_download_button", "dl", "Download"), act(PARTS.watch.clip, "clip", "Clip"), act("hide_ask_button", "spark", "Ask"),
    act("hide_hype_button", "fire", "Hype"), act("hide_shop_button", "shop", "Shop"), act("hide_connect_button", "link", "Connect"), act("hide_promote_button", "speed", "Promote"), act("hide_stop_ads_button", "close", "Stop ads"),
    act("hide_report_button", "flag", "Report"), act("hide_more_button", "moreh", "")].join("");
  // minimal: five equal tiles, an icon above its text; the last one opens the menu with the other buttons
  const tile0 = (icon, label, extra = "") => `<div class="mtile" ${extra}style="flex:1 1 0;min-width:0;display:grid;justify-items:center;gap:3px;padding:6px 0;border-radius:12px;font-size:11px;color:#f1f1f1">${I(icon)}<span style="white-space:nowrap">${label}</span></div>`;
  const tile = (k, icon, label, extra) => C(k, tile0(icon, label, extra), { style: "flex:1 1 0;min-width:0;display:flex" });
  const minimalBar = `<div class="mbar" style="display:flex;gap:2px;padding:0 8px 10px">${C(PARTS.watch.like, `<div style="flex:1;display:flex;gap:2px">${tile0("like", LIKES, 'data-glow="1" ')}${tile0("dislike", rydOn ? dislike : "Dislike")}</div>`, { style: "flex:2 1 0;min-width:0;display:flex" })}${tile(PARTS.watch.share, "share", "Share")}${tile(PARTS.watch.save, "save", "Save")}${tile("hide_more_button", "moreh", "More", 'data-more="1" ')}</div>`;
  // Round 136, read again from setVideoActionBarLayout: the classic row is built as the subscribe item first
  // (the compact channel bar: avatar, name and Subscribe in one pill), then like and dislike, then share and
  // save in the server's order, then every item of the minimal layout's menu. One row has no channel row
  // above it; two rows moves that first item into its own row (name beside the avatar, Subscribe at the end).
  const actions = modern || classic ? channelChip + likeChip + rest : likeChip + rest;
  const rowStyle = "display:flex;gap:8px;overflow-x:auto;scrollbar-width:none";
  // the channel row above the buttons: with the subscribe button at its end (two rows, minimal), without it
  // when the button leads the row of pills (classic)
  const classicBar = channelEl(`<div style="display:flex;align-items:center;gap:10px;padding:10px 12px">${av(0, 32)}<div style="flex:1;min-width:0"><span class="t1">${VIDEOS[0].c}</span> <span class="t2">412K</span></div>
      ${subGroup(`<div class="chip" style="background:transparent;border:1px solid #555">Join</div>`, subBtn)}</div>`, { blk: 1 });
  return `<div style="background:#0f0f0f;height:330px;overflow-y:auto;scrollbar-width:thin;position:relative" class="inner-scroll">
    <div class="finger"></div>
    <div style="height:96px;position:relative">${videoFrame(0)}<div class="seek" style="bottom:0;left:0;right:0;border-radius:0"><div class="played" style="width:30%"></div></div></div>
    <div style="padding:10px 12px ${modern || classic ? 8 : 0}px">
      <div style="font-size:17px;font-weight:500;line-height:1.3">${esc(VIDEOS[0].t)}</div>
      <div class="t2" style="margin-top:4px"><span class="rollnum" data-n="1.2">1.2M</span> views · ${VIDEOS[0].a} <b style="color:#fff">...more</b></div>
    </div>
    ${modern || classic ? "" : classicBar}
    ${C(PARTS.watch.bar, minimal ? minimalBar : `<div class="abrow hs7" style="${rowStyle};padding:12px 12px 10px;margin-top:-12px">${actions}</div>`, { blk: 1 })}
    ${C(PARTS.watch.comments, `<div style="margin:0 12px 10px;background:#272727;border-radius:12px;padding:10px 12px">
        <div class="t1">Comments <span class="t2">1.2K</span></div>
        ${C(PARTS.watch.preview, `<div style="display:flex;gap:8px;margin-top:8px;align-items:center">${av(4, 24)}<div class="t2" style="color:#ddd;flex:1;min-width:0;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">The wood stove at 12:04 is pure cosiness</div></div>`)}
      </div>`, { blk: 1 })}
    ${C("hide_info_panels", `<div style="margin:0 12px 10px;border:1px solid #333;border-radius:12px;padding:10px 12px;display:flex;gap:10px">${I("info", "ico", 'style="fill:#aaa;flex:none"')}<div><div class="t1" style="font-size:13px">Norway · Context</div><div class="t2">Norway is a Nordic country in Northern Europe. Wikipedia</div></div></div>`, { blk: 1 })}
    ${C(PARTS.watch.related, `<div style="padding:0 12px 12px;display:grid;gap:10px">${[2, 3].map(i => `<div style="display:flex;gap:10px">${thumb(i, "width:150px;flex:none")}<div style="min-width:0"><div class="t1" style="font-size:13px">${esc(VIDEOS[i].t)}</div><div class="t2">${VIDEOS[i].c} · ${VIDEOS[i].v}</div></div></div>`).join("")}</div>`, { blk: 1 })}
  </div>`;
};
def("watch", "vis", "hide_channel_profile_button hide_channel_profile_subscribe_button hide_comments_button hide_connect_button");
def("watch", "vis", "ryd_enabled");
def("watch", "style", "ryd_dislike_percentage");
// Extra panels (emergency, medical, crowdfunding) go above the related videos on every layout.
const watchExtras = html => html
    .replace(/(<div class="c[^"]*" data-k="morphe_hide_player_related_videos")/, `${C("hide_emergency_box", `<div style="margin:0 12px 10px;background:#3b1f1f;border-radius:12px;padding:10px 12px"><div class="t1" style="font-size:13px">Emergency information</div><div class="t2">Call 112 for emergency services in Norway</div></div>`, { blk: 1 })}
      ${C("hide_medical_panels", `<div style="margin:0 12px 10px;border:1px solid #333;border-radius:12px;padding:10px 12px"><div class="t1" style="font-size:13px">Health info from a licensed source</div><div class="t2">Carbon monoxide safety · NHS</div></div>`, { blk: 1 })}
      ${C("hide_crowdfunding_box", `<div style="margin:0 12px 10px;background:#272727;border-radius:12px;padding:10px 12px;display:flex;gap:10px;align-items:center">${I("heart", "ico", 'style="fill:#f06292;flex:none"')}<div><div class="t1" style="font-size:13px">Support the cabin on Patreon</div><div class="t2">Crowdfunding</div></div></div>`, { blk: 1 })}$1`);
{ const base = SCENES.watch; SCENES.watch = () => watchExtras(base()); }
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
expose({ watchExtras: () => watchExtras });
