"use strict";
// Stories: community posts, live streams, thumbnails, the media notification and Yandex's voices, settings of Morphe
// 2.9.0-dev.4.
import "./new-glass.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { ART, AV } from "../core.js";
import { KEEP, SCN_HOLD, at, device, scStretch, scen, tapF } from "./kit.js";
import { DLG7_BOX, holdAt, midOf, pageRows, toast7 } from "../demos/more.js";
import { big7, feed7, fingerOn, ico7, next7, pageTurn7, player7, row7, search7, top7 } from "./kit-more.js";
import { UB_ROWS, ubPic } from "./feed.js";
import { homeScreen7 } from "./screens.js";

// ---------- Community shelves (CommunityShelfPostsPatch): a shelf of the feed with the community's name on top and its posts
// side by side, their text cut off after a few lines
const SHELF_TEXT = "Frost drew ferns on every window last night. It grows from tiny scratches in the glass, so no two panes look alike. Send us yours!";
const cut7 = (t, full) => `<div class="ptx7" style="font-size:6.5px;line-height:1.3;overflow:hidden;height:${full ? 68 : 17}px">${t}</div>`;
const shelfPost7 = (i, name, text, full) => `<div class="pst7" style="flex:none;width:64px;box-sizing:border-box;padding:4px;border-radius:5px;background:#1f1f1f;display:grid;grid-template-columns:minmax(0,1fr);gap:3px;align-content:start"><div style="display:flex;gap:3px;align-items:center"><span style="width:9px;height:9px;border-radius:50%;background:${AV[i]};flex:none"></span><b style="font-size:6px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${name}</b></div>${cut7(text, full)}<div style="display:flex;gap:4px;align-items:center;font-size:5px;color:#aaa">${ico7("like", 6)}312${ico7("comment", 6)}48</div></div>`;
const shelf7 = full => `<div class="cshelf7" style="display:grid;grid-template-columns:minmax(0,1fr);gap:4px"><div class="sht7" style="display:flex;gap:4px;align-items:center"><span style="width:12px;height:12px;border-radius:50%;background:${AV[3]};flex:none"></span><b style="font-size:7px;flex:1;white-space:nowrap">Pocket Science</b><span style="font-size:8px;color:#aaa">›</span></div><div style="display:flex;gap:4px;margin-right:-6px;overflow:hidden">${shelfPost7(1, "Kari N.", SHELF_TEXT, full)}${shelfPost7(4, "Jonas", "My first ice crystal through a phone lens", full)}</div></div>`;
const shelfFeed7 = full => pageRows(feed7(row7(4, "Night train to Bodø") + shelf7(full) + big7(3, "Building a tiny cabin")));
const community7 = () => pageRows(top7("Community", ["search", "more"]) + `<div style="display:flex;gap:5px;align-items:center"><span style="width:18px;height:18px;border-radius:50%;background:${AV[3]};flex:none"></span><div><b style="font-size:7px;white-space:nowrap">Pocket Science</b><div style="font-size:5.5px;color:#aaa">12K members</div></div></div>`
  + [[1, "Kari N.", SHELF_TEXT], [4, "Jonas", "My first ice crystal through a phone lens"]].map(([i, n, t]) => `<div style="display:grid;gap:3px;padding:4px;border-radius:4px;background:#1b1b1b"><div style="display:flex;gap:4px;align-items:center"><span style="width:10px;height:10px;border-radius:50%;background:${AV[i]}"></span><b style="font-size:6.5px">${n}</b></div><div style="font-size:6.5px;line-height:1.3">${t}</div></div>`).join(""));
// the feed (.fpg7) is a page of its own: the community slides in over it
const shelfStory7 = (box, full) => { box.innerHTML = device("port", `<div class="fpg7" style="position:absolute;inset:0;background:#0f0f0f">${shelfFeed7(full)}</div>`); const dev = box.querySelector(".dev"); return [dev, box.querySelector("#scFinger"), dev.querySelector(".fpg7")]; };
const openCommunity7 = pg => pageTurn7(pg, () => { pg.innerHTML = community7(); });

// Disable tapping community shelf posts: a tap on a post opens nothing, the shelf's title still opens the community
SCN_HOLD.morphe_disable_post_card_community_navigation = 3600;
scen("feed", "disable_post_card_community_navigation", (box, on) => {
  const [dev, f, pg] = shelfStory7(box);
  at(0, KEEP);
  at(600, () => fingerOn(dev, f, dev.querySelector(".pst7"), .5, .6)); at(950, () => tapF(f));
  if (!on) { at(1150, () => { f.classList.remove("show"); openCommunity7(pg); }); return ""; }
  at(1900, () => fingerOn(dev, f, dev.querySelector(".sht7"), .4)); at(2250, () => tapF(f));
  at(2450, () => { f.classList.remove("show"); openCommunity7(pg); });
  return "";
});
// Expand text of community shelf posts: a tap on the cut-off text opens it in place, another closes it. Off: it opens the community
SCN_HOLD.morphe_expand_feed_post_text = 4000;
scen("feed", "expand_feed_post_text", (box, on) => {
  const [dev, f, pg] = shelfStory7(box), t = dev.querySelector(".ptx7");
  t.style.transition = `height ${260 * scStretch}ms var(--ease)`;
  at(0, KEEP);
  at(600, () => fingerOn(dev, f, t, .6, .7)); at(950, () => tapF(f));
  if (!on) { at(1150, () => { f.classList.remove("show"); openCommunity7(pg); }); return ""; }
  at(1100, () => { t.style.height = "68px"; });
  at(2450, () => tapF(f)); at(2600, () => { f.classList.remove("show"); t.style.height = "17px"; });
  return "";
});
// Show full text of community shelf posts: nothing is cut off to begin with
scen("feed", "show_full_feed_post_text", (box, on) => {
  const [dev] = shelfStory7(box), t = dev.querySelector(".ptx7");
  if (on) at(900, () => { t.style.transition = `height ${300 * scStretch}ms var(--ease)`; t.style.height = "68px"; });
  return "";
});

// Copy post text (CopyTextPatch): holding a post copies all of its text. Off: Android's own text selection, one word at a time
SCN_HOLD.morphe_copy_post_text = 2800;
scen("look", "copy_post_text", (box, on) => {
  const words = SHELF_TEXT.split(" ").map((w, i) => i === 5 ? `<span class="sel7" style="position:relative;border-radius:1px">${w}</span>` : w).join(" ");
  box.innerHTML = device("port", pageRows(top7("Post", ["more"]) + `<div style="display:flex;gap:4px;align-items:center"><span style="width:12px;height:12px;border-radius:50%;background:${AV[3]};flex:none"></span><b style="font-size:7px">Pocket Science</b></div><div class="ptx8" style="font-size:7px;line-height:1.35;border-radius:2px;transition:background .2s">${words}</div><div style="height:44px;border-radius:4px;background:${ART[0]}"></div>`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), sel = dev.querySelector(".sel7");
  at(0, KEEP);
  at(500, () => holdAt(f, ...midOf(dev, sel, .5, .7)));
  at(1200, () => {
    f.classList.remove("hold", "show");
    if (on) { dev.querySelector(".ptx8").style.background = "rgba(255,255,255,.14)"; toast7(dev, `${ico7("copy", 7)} Copied`); return; }
    sel.style.background = "rgba(62,166,255,.45)";
    sel.insertAdjacentHTML("beforeend", ["left:-1px;translate:-50% 0;border-radius:50% 0 50% 50%", "right:-1px;translate:50% 0;border-radius:0 50% 50% 50%"].map(s => `<i style="position:absolute;top:100%;width:4px;height:4px;background:#3ea6ff;${s}"></i>`).join("")
      + `<span data-part="" style="position:absolute;left:50%;top:-12px;translate:-50% 0;padding:2px 4px;border-radius:5px;background:#303030;font-size:5.5px;line-height:1.2;white-space:nowrap;box-shadow:0 1px 4px rgba(0,0,0,.5)">Copy · Share</span>`);
  });
  return "";
});

// Uncensor thumbnails (UncensorThumbnailsPatch): a thumbnail YouTube blurs as sensitive comes without the blur
SCN_HOLD.morphe_uncensor_thumbnails = 2200;
scen("feed", "uncensor_thumbnails", (box, on) => {
  const card = ([i, t, sens]) => `<div style="display:flex;gap:4px;align-items:center"><div class="ut7" style="width:38px;height:21px;border-radius:2px;flex:none;position:relative;overflow:hidden">${ubPic(i, sens)}</div><div style="min-width:0;flex:1"><div style="font-size:6.5px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${t}</div><div style="font-size:5.5px;color:#aaa;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">Fjord & Timber</div></div></div>`;
  box.innerHTML = device("port", pageRows(search7("cabin by the lake", UB_ROWS.map(card).join(""))));
  if (!on) return "";
  const n = UB_ROWS.findIndex(r => r[2]), t = box.querySelectorAll(".ut7")[n];
  t.insertAdjacentHTML("beforeend", ubPic(UB_ROWS[n][0], false));
  const clear = t.lastElementChild; clear.style.opacity = 0; at(800, () => { clear.style.opacity = 1; });
  return "";
});

// Add live streams to calendar (LiveStreamCalendarPatch): "Notify me" of a stream that has not begun also asks to add it to the
// calendar. Off: it only sets YouTube's reminder
SCN_HOLD.morphe_live_stream_calendar = 4200;
scen("look", "live_stream_calendar", (box, on) => {
  box.innerHTML = device("port", pageRows(player7(6, `<span style="position:absolute;left:4px;bottom:4px;padding:2px 4px;border-radius:3px;background:rgba(0,0,0,.65);font-size:5.5px;line-height:1.2">Live tomorrow, 20:00</span>`) + `<b style="font-size:7px">Northern lights, live from Bodø</b><div style="font-size:5.5px;color:#aaa">Fjord & Timber · 1.2K waiting</div><div style="display:flex"><span class="ntf7" style="display:flex;gap:3px;align-items:center;padding:3px 7px;border-radius:8px;background:#f1f1f1;color:#0f0f0f;font-size:6.5px;font-weight:600;line-height:1.1">${ico7("bell", 7, "#0f0f0f")}<span>Notify me</span></span></div>` + next7(2, "Roof day!") + next7(4, "Night train to Bodø")));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), b = dev.querySelector(".ntf7");
  at(0, KEEP);
  at(600, () => fingerOn(dev, f, b)); at(950, () => tapF(f));
  at(1100, () => {
    f.classList.remove("show"); b.style.background = "#272727"; b.style.color = "#f1f1f1"; b.querySelector("svg").style.fill = "#f1f1f1"; b.lastElementChild.textContent = "Reminder set";
    if (on) dev.insertAdjacentHTML("beforeend", `<div class="scr7" style="position:absolute;inset:0;background:rgba(0,0,0,.45);z-index:5;animation:ghostin .2s"></div><div class="cal7" data-part="" style="${DLG7_BOX};top:26%"><b style="font-size:7px;color:#fff">Add to calendar</b><span style="display:flex;gap:3px;align-items:center">${ico7("live", 7)}<span>Northern lights, live from Bodø</span></span><span style="display:flex;gap:3px;align-items:center;color:#aaa">${ico7("clock", 7)}Tomorrow, 20:00</span><span style="justify-self:end;display:flex;gap:8px"><span style="color:#aaa">Cancel</span><b class="add7" style="color:#3ea6ff">Add</b></span></div>`);
  });
  if (!on) return "";
  at(2200, () => fingerOn(dev, f, dev.querySelector(".add7"))); at(2550, () => tapF(f));
  at(2750, () => { f.classList.remove("show"); dev.querySelectorAll(".scr7, .cal7").forEach(e => e.remove()); toast7(dev, `${ico7("toggle", 7, "#4caf50")} Added to Calendar`); });
  return "";
});

// Media notification only in background (FixMediaSessionStopPatch.isBackgroundPlaybackPrepareAllowed): the phone shows the
// controls of the app that started playing last. Music is playing and a video is started in YouTube. Off: YouTube's controls take
// the place of the music app's at once. On: the music app keeps them while YouTube is open, and YouTube's come once it is left
SCN_HOLD.morphe_media_notification_only_in_background = 6200;
scen("behaviour", "media_notification_only_in_background", (box, on) => {
  const media = (cls, icon, color, title, sub, art, shown) => `<div class="${cls}" data-stay style="position:absolute;inset:0;border-radius:7px;background:${art};background-size:cover;overflow:hidden;opacity:${shown ? 1 : 0}"><div style="position:absolute;inset:0;background:rgba(0,0,0,.5);padding:5px 6px;display:flex;flex-direction:column;justify-content:space-between">
    <span style="display:flex;gap:3px;align-items:center;font-size:7px;line-height:1;font-weight:600">${ico7(icon, 9, color)}${sub}</span><b style="font-size:7px;line-height:1.1;white-space:nowrap">${title}</b>
    <span style="display:flex;justify-content:center;align-items:center;gap:9px">${ico7("prev", 8)}${ico7("pause", 10)}${ico7("next", 8)}</span></div></div>`;
  box.innerHTML = device("port", `<div class="hom8" style="position:absolute;inset:0;opacity:0">${homeScreen7()}</div><div class="app8" style="position:absolute;inset:0;background:#0f0f0f;overflow:hidden">${pageRows(player7(3, `<span class="ply8" style="position:absolute;left:50%;top:50%;translate:-50% -50%;width:20px;height:20px;border-radius:50%;background:rgba(0,0,0,.55);display:grid;place-items:center">${ico7("play", 12)}</span><i style="position:absolute;left:0;right:0;bottom:0;height:2px;background:rgba(255,255,255,.3)"><i class="pro8" style="display:block;height:2px;width:0;background:#ff0033"></i></i>`) + `<b style="font-size:7px">Building a tiny cabin</b>` + next7(2, "Roof day!") + next7(4, "Night train to Bodø"))}</div>`
    + `<div class="shd8" data-part="" style="position:absolute;left:0;right:0;top:0;z-index:4;padding:9px 4px 5px;background:rgba(18,18,18,.96);border-radius:0 0 8px 8px;transform:translateY(-100%)"><div style="position:relative;height:42px">${media("mus8", "music", "#4caf50", "Neon Fjord", "Music player", ART[6], true)}${media("ytn8", "play", "#ff0033", "Building a tiny cabin", "YouTube", ART[3], false)}</div></div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), q = s => dev.querySelector(s), shade = q(".shd8"), ms = n => n * scStretch, ease = "cubic-bezier(.3,.8,.3,1)";
  const drop = open => { shade.animate([{ transform: `translateY(${open ? -100 : 0}%)` }, { transform: `translateY(${open ? 0 : -100}%)` }], { duration: ms(320), easing: ease, fill: "forwards" }); };
  const youtube = () => { q(".ytn8").style.opacity = 1; q(".mus8").style.opacity = 0; };
  at(0, KEEP);
  at(400, () => drop(true)); // (what plays before: the music)
  at(1500, () => drop(false));
  at(1700, () => fingerOn(dev, f, q(".ply8")));
  at(2050, () => tapF(f));
  at(2200, () => { f.classList.remove("show"); q(".ply8").style.opacity = 0; q(".pro8").animate([{ width: "0" }, { width: "60%" }], { duration: ms(5000), fill: "forwards" }); if (!on) youtube(); });
  at(2500, () => drop(true));
  at(3900, () => drop(false));
  at(4200, () => { // the app is left: it shrinks away over the home screen
    q(".hom8").style.opacity = 1;
    q(".app8").animate([{ transform: "none", borderRadius: "0", opacity: 1 }, { transform: "translateY(20%) scale(.3)", borderRadius: "20px", opacity: 0 }], { duration: ms(380), easing: "ease-in", fill: "forwards" });
  });
  at(4700, () => { youtube(); drop(true); });
  return "";
});

// Fallback voice for Yandex (VotYandexVoice): Yandex needs a moment to prepare its translation. On: another voice speaks the
// translation until then. Off: the video keeps its own sound until then
SCN_HOLD.morphe_vot_yandex_fallback = 4200;
scen("playback", "vot_yandex_fallback", (box, on) => {
  const bars = [5, 9, 7, 11, 6, 10, 8], said = (icon, t, color) => `<span class="say8" data-part="" style="position:absolute;left:50%;bottom:8px;translate:-50% 0;display:flex;gap:4px;align-items:center;padding:3px 6px;border-radius:8px;background:rgba(0,0,0,.72);font-size:6.5px;line-height:1;white-space:nowrap">${ico7(icon, 8, color)}${t}<span style="display:flex;gap:1px;align-items:center;height:11px">${bars.map(h => `<i class="bar8" style="width:1.4px;height:${h}px;border-radius:1px;background:${color}"></i>`).join("")}</span></span>`;
  const wait = `<span class="wai8" data-part="" style="position:absolute;right:4px;top:4px;display:flex;gap:3px;align-items:center;font-size:5.5px;line-height:1;padding:2px 4px;border-radius:6px;background:rgba(0,0,0,.6)"><i style="width:5px;height:5px;box-sizing:border-box;border:1px solid rgba(255,255,255,.35);border-top-color:#fff;border-radius:50%"></i>Yandex</span>`;
  box.innerHTML = device("port", pageRows(player7(3, wait + (on ? said("translate", "Other voice", "#ffb74d") : said("vol", "Original", "#bdbdbd"))) + `<b style="font-size:7px">Building a tiny cabin</b>` + next7(2, "Up next · Night train") + next7(4, "Up next · Lo-fi beats")));
  const pl = box.querySelector(".plv7"), move = () => pl.querySelectorAll(".bar8").forEach((b, i) => b.animate([{ scale: "1 .35" }, { scale: "1 1" }, { scale: "1 .5" }], { duration: 520 + i * 60, iterations: Infinity, direction: "alternate" }));
  at(0, KEEP); move();
  pl.querySelector(".wai8 i").animate([{ rotate: "0deg" }, { rotate: "360deg" }], { duration: 900, iterations: Infinity });
  at(2300, () => { pl.querySelector(".wai8").remove(); pl.querySelector(".say8").outerHTML = said("translate", "Yandex", "#4caf50"); move(); });
  return "";
});
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
expose({
  SHELF_TEXT: () => SHELF_TEXT,
  community7: () => community7,
  cut7: () => cut7,
  openCommunity7: () => openCommunity7,
  shelf7: () => shelf7,
  shelfFeed7: () => shelfFeed7,
  shelfPost7: () => shelfPost7,
  shelfStory7: () => shelfStory7,
});
