"use strict";
// Stories: feed, search, playlists and toolbar settings of Morphe 2.7 to 2.9.
import "./new-player.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { ART, AV, V } from "../core.js";
import { PARTS } from "../parts.js";
import { KEEP, SCN_HOLD, at, device, later, part7, scStretch, scen, tapF } from "./kit.js";
import { pageRows, sheet7 } from "../demos/more.js";
import {
  big7,
  chips7,
  feed7,
  fingerOn,
  hidePage,
  ico7,
  item7,
  markGone,
  next7,
  pageTurn7,
  player7,
  row7,
  search7,
  tgt7,
  top7,
  topHalf7,
  you7,
} from "./kit-more.js";
import { SCRUB_PICS, kwCap, kwIn, kwWords, scrubStory } from "./feed.js";
import { drPhone, drPlay } from "./playback-more.js";

// ------------------------------------------------------------------ the Home feed
// Scrubbing opens video (FeedThumbnailScrubPatch.openOnRelease): letting go of a scrubbed thumbnail opens the video at that
// time. Off: the pill has no play icon and the feed stays
SCN_HOLD.morphe_feed_thumbnail_scrub_open_on_release = 4300;
scen("feed", "feed_thumbnail_scrub_open_on_release", (box, on) => scrubStory(box, true, on, false));

// Restore Home feed (RestoreHomeFeedPatch): after a refresh an undo button comes first in the toolbar; a tap brings the feed
// before it back. Show the redo button: it then stays, mirrored, and a tap brings the newer feed back; without it it goes.
const homeOld8 = () => big7(3, "Building a tiny cabin") + row7(4, "Night train to Bodø") + row7(5, "Why ice is slippery") + row7(2, "Lo-fi beats");
const homeNew8 = () => big7(0, "Lake at dusk, uncut") + row7(6, "Stove install, part 2") + row7(1, "Live: northern lights") + row7(7, "Top 10 axes");
const undo8 = shown => `<span class="ub8" style="display:block;flex:none;height:9px;width:${shown ? 9 : 0}px;opacity:${shown ? 1 : 0};transition:width ${250 * scStretch}ms var(--ease),opacity ${250 * scStretch}ms,scale ${250 * scStretch}ms var(--ease)"><svg viewBox="0 0 24 24" style="display:block;width:9px;height:9px;fill:none;stroke:#fff;stroke-width:2;stroke-linecap:round;stroke-linejoin:round"><path d="M8.5,4.5L4,9l4.5,4.5M4,9h10.5a5,5 0 0 1 0,10H8"/></svg></span>`; // (morphe_restore_home_feed_button.xml)
const toolFeed8 = (feed, shown) => pageRows(top7("YouTube", [undo8(shown), "bell", "search"]) + part7(PARTS.feed.chips, chips7(["All", "Music", "Live", "Gaming"])) + `<div class="fd8" style="display:grid;gap:5px;background:#0f0f0f">${feed}</div>`);
const feedTo8 = (dev, feed) => { const fd = dev.querySelector(".fd8"); pageTurn7(fd, () => { fd.innerHTML = feed; }, "fade"); };
const undoShow8 = (dev, how) => { const b = dev.querySelector(".ub8"); b.style.width = how ? "9px" : 0; b.style.opacity = how ? 1 : 0; b.style.scale = how === "redo" ? "-1 1" : "1 1"; };
// a tap on the button at ms: the older feed comes back and the button turns into redo, or goes
function undoTap8(dev, f, ms, feed, how) {
  at(ms, () => fingerOn(dev, f, dev.querySelector(".ub8")));
  at(ms + 350, () => tapF(f));
  at(ms + 500, () => { f.classList.remove("show"); feedTo8(dev, feed); undoShow8(dev, how); });
}
SCN_HOLD.morphe_restore_home_feed = 4400;
scen("feed", "restore_home_feed", (box, on) => {
  box.innerHTML = device("port", toolFeed8(homeOld8(), false));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), fd = dev.querySelector(".fd8");
  at(0, KEEP);
  // pulled down: the feed is refreshed
  at(800, () => fingerOn(dev, f, fd, .5, .15));
  at(1050, () => fingerOn(dev, f, fd, .5, .6, 350 * scStretch));
  at(1300, () => dev.insertAdjacentHTML("beforeend", `<div class="spin7"><i></i></div>`));
  at(1500, () => f.classList.remove("hold", "show"));
  at(1950, () => { const s = dev.querySelector(".spin7"); if (s) s.animate([{ opacity: 1 }, { opacity: 0 }], { duration: 200 * scStretch, fill: "forwards" }).onfinish = () => s.remove(); feedTo8(dev, homeNew8()); if (on) undoShow8(dev, "undo"); });
  if (on) undoTap8(dev, f, 2700, homeOld8(), V("morphe_restore_home_feed_redo") ? "redo" : "");
  return "";
});
SCN_HOLD.morphe_restore_home_feed_redo = 4200;
scen("feed", "restore_home_feed_redo", (box, on) => {
  box.innerHTML = device("port", toolFeed8(homeNew8(), true));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  at(0, KEEP);
  undoTap8(dev, f, 800, homeOld8(), on ? "redo" : "");
  if (on) undoTap8(dev, f, 2400, homeNew8(), "undo");
  return "";
});

// Show full video titles in feeds (FeedTitlePatch): the titles of a feed's cards and rows get as many lines as they need
SCN_HOLD.morphe_show_full_feed_titles = 2600;
scen("feed", "show_full_feed_titles", (box, on) => {
  const long = (t, w) => `<div class="ft8" style="${w};font-size:6.5px;line-height:1.25;display:-webkit-box;-webkit-box-orient:vertical;-webkit-line-clamp:2;overflow:hidden">${t}</div>`;
  const row = (i, t) => `<div style="display:flex;gap:4px;align-items:flex-start"><div style="width:32px;height:18px;border-radius:2px;background:${ART[i]};flex:none"></div>${long(t, "flex:1;min-width:0")}</div>`;
  box.innerHTML = device("port", pageRows(feed7(`<div><div style="height:34px;border-radius:3px;background:${ART[3]}"></div><div style="display:flex;gap:3px;margin-top:3px;align-items:flex-start"><span style="width:9px;height:9px;border-radius:50%;background:${AV[3]};flex:none"></span>${long("I spent 100 days building a tiny cabin in the Norwegian forest with only hand tools", "flex:1;min-width:0")}</div></div>`
    + row(4, "Night train from Oslo to Bodø: 18 hours north") + row(2, "Lo-fi beats for late night coding and rainy days"))));
  const dev = box.querySelector(".dev");
  if (on) at(900, () => dev.querySelectorAll(".ft8").forEach(t => {
    const h = t.offsetHeight; t.style.webkitLineClamp = "none"; t.style.display = "block"; const full = t.offsetHeight;
    t.animate([{ height: h + "px" }, { height: full + "px" }], { duration: 400 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)" });
  }));
  return "";
});

// ------------------------------------------------------------------ the search page
// Its keyboard, and a letter pressed on it
const searchKeys8 = () => `<div class="kb8" data-part="" style="position:absolute;left:0;right:0;bottom:0;height:44px;background:#1b1b1d;z-index:6;padding:3px 2px;box-sizing:border-box;display:grid;gap:2px;font-size:5px;color:#ddd">${["qwertyuiop", "asdfghjkl", "zxcvbnm", " "].map(r => `<div style="display:flex;gap:1.5px;justify-content:center">${[...r].map(c => `<span data-c="${c}" style="width:${c === " " ? 42 : 7}px;border-radius:1.5px;background:#3a3a3d;display:grid;place-items:center;line-height:1">${c}</span>`).join("")}</div>`).join("")}</div>`;
const pressKey8 = (dev, c) => dev.querySelector(`.kb8 [data-c="${c}"]`)?.animate([{ background: "#8a8a90" }, { background: "#3a3a3d" }], { duration: 260 * scStretch });
// the search field's text and its cursor after it
const caret8 = (text, hint = "") => `<span style="position:relative;display:inline-block;height:11px;vertical-align:top"><span class="tx8">${text}</span><i class="ct8" style="position:absolute;left:${text ? "100%" : 0};top:1px;width:1px;height:8px;border-radius:1px;background:#3ea6ff"></i></span><span style="color:#8a8a8a;margin-left:2px">${hint}</span>`;
const past8 = () => `<div style="display:grid;gap:2px">${["cabin build", "lo-fi beats", "night train"].map(t => item7("history", t)).join("")}</div>`;

// Clear search when opened (NavigationBarPatch.getOpenedSearchQuery): the search page opens with what was searched for last
// still in the field, or empty
SCN_HOLD.morphe_clear_search_on_open = 3000;
scen("look", "clear_search_on_open", (box, on) => {
  box.innerHTML = device("port", pageRows(feed7(homeOld8())));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  at(0, KEEP);
  at(800, () => fingerOn(dev, f, dev.querySelector('[data-part="morphe_hide_toolbar_search_button"]')));
  at(1150, () => tapF(f));
  at(1300, () => { f.classList.remove("show"); const pg = dev.querySelector(".pg7"); pageTurn7(pg, () => { pg.innerHTML = search7(on ? caret8("", "Search") : caret8("cabin build"), past8()) + searchKeys8(); }); });
  return "";
});

// Animate search bar cursor (ForceAnimationsPatch.AnimatedCursor): the cursor glides to its new place (160 ms), stays half a
// second, then fades out and in (600 ms each); the system's own jumps there and blinks
SCN_HOLD.morphe_animate_search_cursor = 5600;
scen("look", "animate_search_cursor", (box, on) => {
  box.innerHTML = topHalf7(pageRows(search7(caret8(""), past8())));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), tx = dev.querySelector(".tx8"), ct = dev.querySelector(".ct8"), word = "cabin tour";
  let blink = null;
  const put = x => {
    const from = ct.offsetLeft; ct.style.left = x + "px"; if (blink) blink.cancel();
    if (on) ct.animate([{ left: from + "px" }, { left: x + "px" }], { duration: 160 * scStretch, easing: "ease-out" });
    blink = on ? ct.animate([{ opacity: 1 }, { opacity: 0 }], { duration: 600 * scStretch, delay: 500 * scStretch, easing: "ease-in-out", iterations: Infinity, direction: "alternate" })
      : ct.animate([{ opacity: 1 }, { opacity: 1, offset: .5 }, { opacity: 0, offset: .5 }, { opacity: 0 }], { duration: 1000 * scStretch, iterations: Infinity });
  };
  at(0, KEEP);
  [...word].forEach((c, i) => at(800 + i * 190, () => { tx.textContent = word.slice(0, i + 1).replace(/ $/, "\u00a0"); put(tx.offsetWidth); }));
  // a tap near the start of the text moves it there
  at(4300, () => fingerOn(dev, f, tx, .12, .7));
  at(4600, () => { tapF(f); put(tx.offsetWidth * .1); });
  at(4800, () => f.classList.remove("show"));
  return "";
});

// ------------------------------------------------------------------ the You tab
// Hide Settings button on account page (NavigationBarPatch): YouTube's gear at the top of the You tab. Morphe hides it only
// while a Settings button is in the navigation bar or the toolbar, so the navigation bar has one here
hidePage("nav", "hide_toolbar_settings_button", "", () => you7(`<div style="display:grid;gap:1px"><b style="font-size:7px">History</b><div style="display:flex;gap:3px;margin:2px 0 3px">${[2, 4, 6].map(i => `<div style="width:26px;height:15px;border-radius:2px;background:${ART[i]};flex:none"></div>`).join("")}</div>${item7("plist", "Playlists")}${item7("play", "Your videos")}${item7("dl", "Downloads")}</div>`)
  .replace(/<svg data-part="morphe_hide_toolbar_settings_button"[\s\S]*?<\/svg>/, m => tgt7(m, true)), { nav: ["home", "shorts", "subs", "gear", "you"] });

// ------------------------------------------------------------------ the Save to playlist menu
const plRow8 = t => `<div class="pr8" style="display:flex;gap:5px;align-items:center;font-size:6.5px;padding:1.5px 0"><span style="width:7px;height:7px;box-sizing:border-box;border:1px solid #aaa;border-radius:1.5px;flex:none"></span><span style="flex:1;min-width:0;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${t}</span></div>`;
const plMenu8 = (rows, field = "") => `<b style="font-size:7px">Save video to…</b>${field}<div>${rows}</div><div style="display:flex;gap:4px;align-items:center;font-size:6.5px;color:#3ea6ff">${ico7("plus", 7, "#3ea6ff")}New playlist</div>`;
const plPage8 = () => pageRows(player7(3) + `<b style="font-size:7px">Building a tiny cabin</b><div style="font-size:5.5px;color:#aaa">Fjord & Timber · 1.2M views</div>` + next7(4, "Night train to Bodø") + next7(2, "Lo-fi beats") + next7(5, "Why ice is slippery") + next7(6, "Stove install, part 2"));

// Search in Save to playlist menu (SaveToPlaylistSearchPatch): a search field over the playlists; the ones whose name has
// the typed text stay
SCN_HOLD.morphe_save_to_playlist_search = 4600;
scen("look", "save_to_playlist_search", (box, on) => {
  box.innerHTML = device("port", plPage8());
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  const field = `<div class="sf8" style="height:11px;border-radius:6px;background:#3a3a3a;font-size:6.5px;line-height:11px;padding:0 5px">${caret8("", "Search playlists")}</div>`;
  at(0, KEEP);
  at(800, () => { sheet7(dev, plMenu8(["Watch later", "Road trips", "Cabin ideas", "Recipes", "Workouts"].map(t => tgt7(plRow8(t))).join(""), on ? field : "")); const c = dev.querySelector(".ct8"); if (c) c.style.visibility = "hidden"; });
  if (!on) return "";
  at(1700, () => fingerOn(dev, f, dev.querySelector(".sf8"), .4));
  at(2050, () => tapF(f));
  at(2200, () => {
    f.classList.remove("show"); dev.querySelector(".ct8").style.visibility = "";
    dev.insertAdjacentHTML("beforeend", searchKeys8()); const T = { duration: 250 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)" }, sh = dev.querySelector(".sh7");
    dev.querySelector(".kb8").animate([{ transform: "translateY(100%)" }, { transform: "none" }], T); sh.style.bottom = "44px"; sh.animate([{ bottom: 0 }, { bottom: "44px" }], T);
  });
  [..."cab"].forEach((c, i) => at(2700 + i * 250, () => {
    const q = "cab".slice(0, i + 1), tx = dev.querySelector(".sf8 .tx8"); pressKey8(dev, c);
    tx.textContent = q; tx.parentElement.nextElementSibling.textContent = ""; dev.querySelector(".ct8").style.left = "100%";
    dev.querySelectorAll(".sh7 .tgt7").forEach(r => r.classList.toggle("gone7", !r.textContent.toLowerCase().includes(q)));
  }));
  return "";
});

// Hide music playlists (HideMusicPlaylistsPatch, MusicPlaylistsFilter): the music playlists' rows go from that menu. Music
// playlist words: a playlist with one of the typed words in its name is one; the rows here are named after them
const plHide8 = rows => plPage8() + `<div style="position:absolute;inset:0;background:rgba(0,0,0,.5);z-index:5"></div><div class="sh7" data-part="" style="position:absolute;left:0;right:0;bottom:0;background:#212121;border-radius:8px 8px 0 0;padding:6px;display:grid;grid-template-columns:minmax(0,1fr);gap:4px;font-size:7.5px;z-index:5">${plMenu8(rows)}</div>`;
hidePage("look", "hide_music_playlists", "", () => plHide8(plRow8("Watch later") + tgt7(plRow8("Gym music")) + plRow8("Cabin ideas") + tgt7(plRow8("Music for driving")) + plRow8("Road trips")), { raw: true });
scen("look", "music_playlist_words", (box, v, other) => {
  const ws = kwWords(v || other), words = ws.length ? ws : ["music"], a = words[0], b = words[1] || a;
  box.innerHTML = device("port", plHide8(plRow8("Watch later") + tgt7(plRow8(`Gym ${kwIn(a)}`)) + plRow8("Cabin ideas") + tgt7(plRow8(`${kwIn(kwCap(b))} for driving`)) + plRow8("Road trips")));
  markGone(box.querySelectorAll(".tgt7"), kwWords(v).length > 0);
  return "";
});

// ------------------------------------------------------------------ DeArrow
// Icon to show original title & thumbnail (DeArrowTitleIcon): Morphe's DeArrow icon before a title that came from DeArrow, a
// title whose thumbnail was replaced, or both: the icon of its settings row (morphe_settings_screen_dearrow_bold), .85 of
// the title's size, in its colour at half strength, a fifth once tapped. A tap on it shows the video's own title and thumbnail, the icon faded.
SCN_HOLD.morphe_dearrow_icon = 4200;
scen("dearrow", "dearrow_icon", (box, v, other) => {
  const all = "TITLES_AND_THUMBNAILS", onTitle = v === "TITLES" || v === all, onPic = v === "THUMBNAILS" || v === all;
  const icon = has => (has ? `<span class="di8" style="display:inline-block;width:0;height:5.5px;vertical-align:-.5px;opacity:0;transition:opacity ${250 * scStretch}ms,width ${250 * scStretch}ms var(--ease)">${ico7("dearrow", 5.5)}</span>` : "");
  const bait = `<span class="bt8" style="position:absolute;inset:0;display:grid;place-items:center;background:${ART[4]};font:900 13px/1 Roboto,sans-serif;color:#ffeb3b;text-shadow:0 1px 2px #000,0 0 5px #e53935;transition:opacity ${300 * scStretch}ms">WOW?!</span>`;
  const card = (cls, i, title, has, over) => `<div class="${cls}"><div style="height:36px;border-radius:3px;overflow:hidden;position:relative;background:${ART[i]}">${over}</div><div style="display:flex;gap:3px;margin-top:3px;align-items:flex-start"><span style="width:9px;height:9px;border-radius:50%;background:${AV[i]};flex:none"></span><div style="flex:1;min-width:0;font-size:6.5px;line-height:1.25;min-height:16.3px">${icon(has)}<span class="tt8">${title}</span></div></div></div>`;
  const own = "I BUILT A HOUSE IN 24 HOURS!!!";
  box.innerHTML = device("port", pageRows(feed7(card("ca8", 3, own, onTitle, "") + card("cb8", 4, "Northern lights", onPic, bait))));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), q = s => dev.querySelector(s);
  // (faded with animate(), not the style: a small part faded up by its style gets the blue ring of a new part, fullscreen.js revealFlash)
  const fade = (e, a, b, ms = 200) => e.animate([{ opacity: a }, { opacity: b }], { duration: ms * scStretch, fill: "forwards" });
  const words = t => { const e = q(".ca8 .tt8"); fade(e, 1, 0); later(() => { e.textContent = t; fade(e, 0, 1); }, 200 * scStretch); };
  at(0, KEEP);
  // DeArrow's title and the replaced thumbnail come in
  at(500, () => { words("Building a tiny house in one day"); fade(q(".bt8"), 1, 0, 300); dev.querySelectorAll(".di8").forEach(e => { e.style.opacity = .5; e.style.width = "7px"; }); });
  const pic = [v, other].includes("THUMBNAILS"), ic = q((pic ? ".cb8" : ".ca8") + " .di8");
  if (!ic) return "";
  at(2000, () => fingerOn(dev, f, ic));
  at(2350, () => tapF(f));
  at(2500, () => { f.classList.remove("show"); ic.style.opacity = .2; if (pic) fade(q(".bt8"), 0, 1, 300); else words(own); });
  return "";
});

// ------------------------------------------------------------------ Discord
// Show animated preview (DiscordRpcManager.getAnimatedArtwork): the activity's picture is the video's short moving preview
SCN_HOLD.morphe_discord_rpc_animated_artwork = 4600;
scen("discord", "discord_rpc_animated_artwork", (box, on) => {
  box.innerHTML = device("port", drPhone({ enabled: true }));
  const dev = box.querySelector(".dev"), art = dev.querySelector(".dri7");
  at(0, KEEP); drPlay(dev);
  if (on) at(900, () => {
    // (the video's frames, one fading over the other)
    [2, 3, 4].forEach((n, i) => { art.insertAdjacentHTML("beforeend", `<i style="position:absolute;inset:0;background:${SCRUB_PICS[n]};opacity:0"></i>`);
      art.lastElementChild.animate([{ opacity: 0, scale: 1 }, { opacity: 1, scale: 1.1, offset: .12 }, { opacity: 1, scale: 1.35, offset: .4 }, { opacity: 0, scale: 1.4, offset: .52 }, { opacity: 0, scale: 1 }], { duration: 3000 * scStretch, delay: i * 1000 * scStretch, iterations: Infinity }); });
  });
  return "";
});
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
expose({
  caret8: () => caret8,
  feedTo8: () => feedTo8,
  homeNew8: () => homeNew8,
  homeOld8: () => homeOld8,
  past8: () => past8,
  plHide8: () => plHide8,
  plMenu8: () => plMenu8,
  plPage8: () => plPage8,
  plRow8: () => plRow8,
  pressKey8: () => pressKey8,
  searchKeys8: () => searchKeys8,
  toolFeed8: () => toolFeed8,
  undo8: () => undo8,
  undoShow8: () => undoShow8,
  undoTap8: () => undoTap8,
});
