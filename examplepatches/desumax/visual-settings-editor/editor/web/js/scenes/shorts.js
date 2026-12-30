"use strict";
// The Shorts player.
import "./feed.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { ART, C, I, V, av, mine, shown } from "../core.js";
import { PARTS } from "../parts.js";
import { SCENES } from "./shared.js";
import { glassNavOn } from "./nav.js";
import { navBarGlassStatic, navBarStatic, navRoom } from "./miniplayer.js";

// Where each part sits follows ShortsFilter (round 136 fix pass): everything in its suggestedActionsBuffer
// (shop, tagged products, location, save music, search suggestions, Super Thanks, use sound, use template,
// upcoming, effect, green screen, new posts, hashtag) is a pill in the row above the channel; the AI button,
// the full video link and the sound label are items of the reel carousel, the line of labels at the bottom.
SCENES.shorts = () => {
  // Hide action button labels (ShortsFilter.onLithoTextLoaded): the words under the buttons go, the like and comment
  // counts stay (any label with a digit is kept), and the buttons sit closer together. Morphe's own buttons (Clear
  // Screen, Download: ShortsActionButtonsPatch) then also leave out their labels.
  const barRoom = () => shown("morphe_hide_shorts_navigation_bar") ? navRoom() : 0, room = barRoom(); // (the glass bar stays glass over a Short: YouTubeGlassNavigationBar.isOverDarkPlayer)
  const noWords = !!V("morphe_hide_shorts_action_button_labels");
  const lab = label => noWords && !/\d/.test(label) ? "" : `<span style="font-size:10px;font-weight:500;line-height:12px">${label}</span>`;
  // with Morphe's two buttons on top the column holds eight buttons: they get a little smaller and the stage is
  // a little taller, so the column stays below the Short's top bar (a phone's Shorts player is taller than this stage)
  const extra = ["morphe_shorts_clear_screen_button", "morphe_shorts_download_action_button", "morphe_shorts_view_count"];
  const many = extra.some(k => shown(k)), bs = many ? 32 : 36, dense = extra.filter(k => shown(k)).length > 1; // (two or three: the column as a whole a little smaller, so the third, also as a faint ghost, has its room)
  // (always that much, room for all three: the preview grew and shrank as each was switched; Max, Dec 28)
  const tall = 44;
  const rb = (k, icon, label) => C(k, `<div style="display:grid;justify-items:center;gap:1px"><div class="pbtn" style="width:${bs}px;height:${bs}px;background:rgba(255,255,255,.12)">${icon}</div>${lab(label)}</div>`);
  // ShortsActionButtonsPatch: Clear Screen (YouTube 21.20+) then Download, added above the topmost action button (like)
  // and styled like the action buttons; Clear Screen turns on the menu's clear screen, Download starts a download
  const added = rb("shorts_clear_screen_button", I("full"), "Clear Screen") + rb("shorts_download_action_button", I("dl"), "Download")
    // the number of views, right above Like: a play triangle over the count, no button (ShortsActionButtonsPatch)
    + C("shorts_view_count", `<div style="display:grid;justify-items:center;gap:1px">${I("playo")}${lab("1.4M")}</div>`);
  return `<div style="position:relative;height:${420 + tall + Math.max(0, mine(barRoom) - 52)}px;background:${ART[5]};overflow:hidden" id="shortsStage">
    <div style="position:absolute;inset:0;background:linear-gradient(transparent 55%,rgba(0,0,0,.7))"></div>
    ${C(PARTS.short.header, `<div style="display:flex;align-items:center;gap:14px">${I("back")}<span style="flex:1"></span>${I("search")}${C(PARTS.short.gemini, I("spark"))}${C(PARTS.short.chat, I("chat"))}${I("more")}</div>`, { style: "position:absolute;left:10px;right:10px;top:8px" })}
    ${C("hide_shorts_action_button_labels", `
      ${added}${rb(PARTS.short.like, I("like"), "12K")}
      ${rb(PARTS.short.comment, I("comment"), "341")}${rb(PARTS.short.share, I("share"), "Share")}${rb(PARTS.short.save, I("save"), "Save")}${rb(PARTS.short.remix, I("remix"), "Remix")}
      ${C(PARTS.short.sound, `<div style="width:30px;height:30px;border-radius:8px;border:2px solid #fff;background:${ART[3]}"></div>`)}
    `, { style: `position:absolute;right:6px;bottom:${room ? room + 12 : 14}px;display:grid;gap:${noWords ? 3 : many ? 3 : 6}px;justify-items:center${dense ? ";scale:.88;transform-origin:100% 100%" : ""}` })}
    <div style="position:absolute;left:10px;right:70px;bottom:${room ? room + 8 : 12}px;display:grid;gap:6px">
      <div style="display:flex;flex-wrap:wrap;gap:6px">
        ${C("hide_shorts_tagged_products", `<span class="chip" style="height:26px;font-size:11.5px;background:rgba(0,0,0,.5)">${I("shop")} 2 products</span>`)}
        ${C("hide_shorts_shop_button", `<span class="chip" style="height:26px;font-size:11.5px;background:rgba(0,0,0,.5)">${I("shop")} Shop</span>`)}
        ${C("hide_shorts_use_template_button", `<span class="chip" style="height:26px;font-size:11.5px;background:rgba(0,0,0,.5)">Use template</span>`)}
        ${C("hide_shorts_effect_button", `<span class="chip" style="height:26px;font-size:11.5px;background:rgba(0,0,0,.5)">${I("spark")} Effect</span>`)}
        ${C("hide_shorts_green_screen_button", `<span class="chip" style="height:26px;font-size:11.5px;background:rgba(0,0,0,.5)">Green screen</span>`)}
        ${C("hide_shorts_use_sound_button", `<span class="chip" style="height:26px;font-size:11.5px;background:rgba(0,0,0,.5)">${I("music")} Use sound</span>`)}
        ${C("hide_shorts_super_thanks_button", `<span class="chip" style="height:26px;font-size:11.5px;background:rgba(0,0,0,.5)">${I("dollar")} Thanks</span>`)}
        ${C("hide_shorts_location_label", `<span class="chip" style="height:26px;font-size:11.5px;background:rgba(0,0,0,.5)">📍 Lisbon</span>`)}
        ${C("hide_shorts_hashtag_button", `<span class="chip" style="height:26px;font-size:11.5px;background:rgba(0,0,0,.5)"># cooking</span>`)}
      </div>
      ${C("hide_shorts_info_panel", `<div style="background:rgba(0,0,0,.5);border-radius:8px;padding:6px 8px;font-size:11px">${I("info", "ico", 'style="width:14px;height:14px;display:inline;vertical-align:-2px"')} Context: Snowflakes form around dust particles.</div>`)}
      ${C(PARTS.short.channel, `<div style="display:flex;align-items:center;gap:8px">${av(5, 30)}<b style="font-size:13px">@tinykitchen</b>
          ${C(PARTS.short.subscribe, `<span class="chip" style="height:28px;background:#f1f1f1;color:#0f0f0f">Subscribe</span>`)}
          ${C("hide_shorts_join_button", `<span class="chip" style="height:28px;background:transparent;border:1px solid #fff">Join</span>`)}</div>`)}
      ${C(PARTS.short.title, `<div style="font-size:13.5px;line-height:1.3">Tiny pancakes for a tiny breakfast</div>`)}
      ${C("hide_shorts_preview_comment", `<div style="font-size:11.5px;color:#ddd;display:flex;gap:6px;align-items:center">${av(1, 18)}"I need these in my life"</div>`)}
      <div style="display:flex;gap:10px;flex-wrap:wrap">
        ${C(PARTS.short.soundLabel, `<span style="font-size:11.5px">${I("music", "ico", 'style="width:14px;height:14px;display:inline;vertical-align:-3px"')} Original sound · tinykitchen</span>`, { tag: "span" })}
        ${C("hide_shorts_ai_button", `<span style="font-size:11.5px">${I("info", "ico", 'style="width:14px;height:14px;display:inline;vertical-align:-3px"')} AI</span>`, { tag: "span" })}
        ${C("hide_shorts_full_video_link_label", `<span style="font-size:11.5px">${I("play", "ico", 'style="width:14px;height:14px;display:inline;vertical-align:-3px"')} Full video</span>`, { tag: "span" })}
      </div>
    </div>
    ${C("hide_shorts_navigation_bar", glassNavOn() ? navBarGlassStatic(true) : navBarStatic(), { style: "position:absolute;left:0;right:0;bottom:0" })}
    <div id="heart" style="position:absolute;left:50%;top:40%;transform:translate(-50%,-50%) scale(0);transition:transform .25s;z-index:70">${I("heart", "ico", 'style="width:80px;height:80px;fill:#fff;filter:drop-shadow(0 2px 8px rgba(0,0,0,.55))"')}</div>
    <div class="finger" id="finger"></div>
  </div>`;
};
