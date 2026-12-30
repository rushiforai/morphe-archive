"use strict";
// Stories: the home feed.
import "./kit-more.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { ART, AV, P, PREF, V, def, esc, svgArt } from "../core.js";
import { PARTS } from "../parts.js";
import { SCN_HOLD, at, device, duo7, fingerTo, later, part7, scStretch, scen, situation, tapF } from "./kit.js";
import { flash7 } from "./fullscreen.js";
import { DLG7_BOX, cmt7, holdAt, midOf, pageRows, sheet7, toast7 } from "../demos/more.js";
import {
  MARK_T,
  acts7,
  big7,
  chat7,
  check7,
  chip7,
  chips7,
  clock7,
  feed7,
  fingerOn,
  hidePage,
  ico7,
  item7,
  markGone,
  nav7,
  next7,
  pageTurn7,
  player7,
  row7,
  search7,
  sheetRows,
  tab7,
  tgt7,
  top7,
  views7,
  x7,
  you7,
} from "./kit-more.js";
import { lchPeek } from "../list-controls.js";

// ---------- Home feed
// The feed goes stale while you are away. Stock: YouTube pulls a refresh by itself and your place is gone.
// On: nothing happens until you pull down yourself.
SCN_HOLD.morphe_disable_auto_feed_refresh = 4600;
scen("feed", "disable_auto_feed_refresh", (box, on) => {
  situation("You scrolled to a video, then left the app for a while", true);
  const mark = `<span class="bm7" style="position:absolute;right:-3px;top:-3px;padding:0 3px;border-radius:3px;background:#3ea6ff;color:#000;font-size:5px;font-weight:700">YOUR SPOT</span>`;
  box.innerHTML = device("port", pageRows(feed7(`<div class="fd7" style="display:grid;gap:5px;transition:opacity .25s">${big7(3, "Building a tiny cabin")}${row7(4, "Night train to Bodø")}<div style="position:relative;outline:1.5px solid #3ea6ff;outline-offset:1px;border-radius:2px">${row7(5, "Why ice is slippery")}${mark}</div>${row7(2, "Lo-fi beats")}</div>`)));
  const dev = box.querySelector(".dev"), fd = dev.querySelector(".fd7"), f = dev.querySelector(".finger"), W = dev.clientWidth, H = dev.clientHeight;
  const spinner = () => { dev.insertAdjacentHTML("beforeend", `<div class="spin7"><i></i></div>`); return dev.querySelector(".spin7"); };
  let c;
  at(300, () => { c = clock7(dev, "40 min later, the feed is old"); });
  at(1400, () => { c.remove(); });
  if (!on) {
    at(1600, () => spinner());
    at(2400, () => { fd.style.opacity = 0; later(() => { fd.innerHTML = `${big7(6, "Stove install, part 2")}${row7(0, "Shorts you missed")}${row7(1, "Live: northern lights")}${row7(7, "Top 10 axes")}`; fd.style.opacity = 1; dev.querySelector(".spin7")?.remove(); }, 260); });
    at(2900, () => toast7(dev, "Refreshed itself, your spot is lost", "82%"));
  } else {
    at(1600, () => { const sp = spinner(); sp.classList.add("dead"); });
    at(1850, () => x7(dev, dev.querySelector(".spin7")));
    at(2400, () => { dev.querySelectorAll(".spin7,.x7").forEach(e => e.remove()); check7(dev, "Same videos, same spot"); dev.querySelector(".check7").style.top = "74%"; });
    // you can still refresh whenever you want, by pulling down
    at(3300, () => { dev.querySelector(".check7")?.remove(); fingerTo(f, W * .5, H * .25, 0); });
    at(3400, () => fingerTo(f, W * .5, H * .45, 500));
    at(3700, () => spinner());
    at(4100, () => { f.classList.remove("show"); toast7(dev, "Pull down to refresh anytime", "82%"); });
  }
  return on ? "The feed stays as you left it; refresh by pulling down" : "The feed refreshes by itself and you lose your place (stock)";
});
scen("feed", "feed_long_press_menu", (box, on) => {
  situation("Holding a video in the feed");
  box.innerHTML = device("port", pageRows(feed7(`${big7(3, "Building a tiny cabin")}${row7(4, "Night train to Bodø")}`)));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  at(250, () => holdAt(f, W * .5, H * .3));
  at(1100, () => { f.classList.remove("hold", "show"); if (on) sheet7(dev, sheetRows([["clock", "Save to Watch later"], ["plist", "Save to playlist"], ["dl", "Download"], ["share", "Share"], ["close", "Not interested"]])); else { dev.querySelector(".pg7").style.filter = "brightness(.6)"; toast7(dev, "Inline preview plays", "40%"); } });
  return on ? "Hold a video: its menu opens" : "Hold a video: it starts an inline preview (stock)";
});
// Playback in feeds (YouTube's own "Playback in feeds" setting, kept in Morphe's menu): while you scroll the feed,
// the video that comes to rest in view plays a muted preview in its thumbnail: always, only on Wi-Fi, or never.
// Nothing is tapped (it sat under "Tapping a video" and the story was confusing). The finger scrolls
// one video into view on Wi-Fi, the phone moves to mobile data, and it scrolls the next one in: the three values
// end differently, the same way on both phones.
// The network badge sits in a strip of its own at the bottom of the phone (like the gesture bar's), which the feed
// scrolls behind: it never covers a title (a pill over words "cannot happen"; the engine found the
// badge on "Northern lights timelapse").
SCN_HOLD.morphe_playback_in_feeds = 3600;
scen("feed", "playback_in_feeds", (box, v) => {
  const n = Number(v), plays = wifi => n === 2 || (n === 1 && wifi);
  const art = `<span class="pz7" style="position:absolute;inset:0;border-radius:3px;background:inherit;transition:scale 2.4s linear"></span><span class="badge7 mu7" style="left:3px;top:3px;opacity:0;visibility:hidden;transition:opacity .2s,visibility .2s">${ico7("mute", 6)} Muted</span><i class="pp7" style="position:absolute;left:0;bottom:0;height:2px;width:0;background:#ff0033"></i><span class="badge7 du7" style="left:auto;right:3px;top:auto;bottom:3px;transition:opacity .2s">12:04</span>`;
  box.innerHTML = device("port", pageRows(feed7(`<div style="overflow:hidden;margin:0 -6px;padding:0 6px"><div class="fd7" style="display:grid;gap:5px;transition:transform .55s var(--ease)">${row7(4, "Night train to Bodø")}<div class="v7">${big7(3, "Building a tiny cabin", art)}</div><div class="v7">${big7(5, "Northern lights timelapse", art)}</div>${row7(2, "Lo-fi beats")}</div></div>`))
    + `<i class="nst7" style="position:absolute;left:0;right:0;bottom:0;height:calc(3px + var(--pill7) * 2.95 / var(--dsc, 1.7));background:var(--yt-bg,#0f0f0f);z-index:30"></i><span class="badge7 net7" data-stay style="left:4px;top:auto;bottom:2px;display:inline-grid">${[["wifi", "Wi-Fi", 1], ["phone", "Mobile data", 0]].map(([ic, t, on]) => `<span class="nt7" style="grid-area:1/1;transition:opacity .2s;opacity:${on}">${ico7(ic, 6)} ${t}</span>`).join("")}</span>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), fd = dev.querySelector(".fd7"), vids = [...dev.querySelectorAll(".v7")], net = dev.querySelector(".net7");
  const W = dev.clientWidth, H = dev.clientHeight;
  const play = (el, on) => {
    const pp = el.querySelector(".pp7"), pz = el.querySelector(".pz7");
    const mu = el.querySelector(".mu7"); mu.style.opacity = on ? 1 : 0; mu.style.visibility = on ? "visible" : "hidden"; el.querySelector(".du7").style.opacity = on ? 0 : 1;
    pp.getAnimations().forEach(a => a.cancel());
    if (on) { pp.animate([{ width: "0%" }, { width: "30%" }], { duration: 1500 * scStretch, fill: "forwards" }); pz.style.scale = "1.05"; }
    else { pp.style.width = "0"; pz.style.scale = "1"; }
  };
  // a scroll: the finger pushes the feed up until the next video rests in view
  // (what changes after a scroll waits for the feed to rest: a badge that changed while it slid read as a jump)
  const scroll = (to, t, then) => {
    at(t, () => fingerTo(f, W * .55, H * .78));
    at(t + 120, () => { if (to) { const mu = vids[0].querySelector(".mu7"); mu.style.transition = "none"; mu.style.opacity = 0; mu.style.visibility = "hidden"; } // the preview stops as the feed moves
      fingerTo(f, W * .55, H * .5, 450); fd.style.transform = `translateY(${-(vids[to].offsetTop - fd.offsetTop - 2)}px)`; later(then, 620); });
    at(t + 620, () => f.classList.remove("show"));
  };
  scroll(0, 60, () => play(vids[0], plays(true)));
  // on mobile data now; the next video comes into view and the first one stops, out of view
  at(1800, () => { net.querySelectorAll(".nt7").forEach((e, i) => { e.style.opacity = i; }); flash7(net); });
  scroll(1, 2000, () => { play(vids[0], false); play(vids[1], plays(false)); });
  return "";
});
// Swap thumbnail queue actions (Show queue button on thumbnails): a tap on the queue button adds the video to the
// end of the queue and a hold plays it next; swapped, a tap plays it next and a hold adds it to the end
// (it had no animation; then: it showed only the tap, though the setting swaps two actions). The finger taps the
// first video's button, then holds the second's, and each phone says what each did. (A tap's "play next" message
// is YouTube's "Video will play next", a hold's is "Playing next", so no pill reads as one message changing sides.)
SCN_HOLD.morphe_native_queue_thumbnail_swap_actions = 3600;
// FeedVideoActionsPatch.runThumbnailAction: the queue button's tap adds the video to the end of the queue and a hold
// plays it next; the setting swaps them (playLast = longPress == swap). The queue is drawn under the feed, so where
// each video lands shows (the engine's weak check, only the pills told the sides apart).
scen("feed", "native_queue_thumbnail_swap_actions", (box, on) => {
  const qb = part7(PARTS.feed.queue, `<span class="qb7" style="position:absolute;right:4px;top:4px;width:12px;height:12px;border-radius:50%;background:rgba(0,0,0,.65);display:grid;place-items:center">${ico7("queue", 7)}</span>`, false, true);
  const qrow = (art, t, now) => `<div class="qr7" style="display:flex;gap:3px;align-items:center;overflow:hidden;font-size:5px;color:${now ? "#fff" : "#ccc"}"><i style="width:14px;height:8px;border-radius:1.5px;background:${ART[art]};flex:none"></i><span style="white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${now ? "▶ " : ""}${t}</span></div>`;
  box.innerHTML = device("port", pageRows(feed7(big7(3, "Building a tiny cabin", qb, "height:30px") + big7(4, "Night train to Bodø", qb, "height:30px")))
    + `<div class="qp7" style="position:absolute;left:0;right:0;bottom:0;background:#212121;border-radius:6px 6px 0 0;padding:3px 5px 4px;display:grid;gap:2px;z-index:3"><b style="font-size:5.5px">Queue</b><div class="ql7" style="display:grid;gap:2px">${qrow(2, "Lo-fi beats", true)}${qrow(5, "Aurora timelapse")}</div></div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), [b1, b2] = dev.querySelectorAll(".qb7"), list = dev.querySelector(".ql7");
  const squeeze = (b, ms) => b.animate([{ scale: 1 }, { scale: .8, offset: .4 }, { scale: 1 }], { duration: ms, easing: "ease-out" });
  // a video joins the queue: right under the playing one (play next) or at the end (add to queue), and glows as it lands
  const join = (art, t, next) => { const d = document.createElement("div"); d.innerHTML = qrow(art, t); const r = d.firstElementChild;
    if (next) list.children[0].after(r); else list.appendChild(r);
    r.animate([{ height: "0px", opacity: 0, background: "rgba(62,166,255,.0)" }, { height: "8px", opacity: 1, background: "rgba(62,166,255,.35)", offset: .5 }, { height: "8px", opacity: 1, background: "rgba(62,166,255,0)" }], { duration: 700 * scStretch, easing: "ease-out" }); };
  // the tap
  at(60, () => fingerOn(dev, f, b1)); at(380, () => { tapF(f); squeeze(b1, 300); });
  // Morphe's snackbar says "Added to queue" for both (NativePlaylistQueuePatch.addToQueue, morphe_queue_added): only
  // the queue shows the difference ("check morphe code"; the old pills said "Video will play next" and
  // "Playing next", words Morphe never shows)
  at(600, () => { f.classList.remove("show"); join(3, "Building a tiny cabin", on); toast7(dev, `${ico7("queue", 7)} Added to queue`, "20%"); });
  // the hold: FeedVideoActionsPatch BADGE_LONG_PRESS_TIMEOUT_MS, 300 ms on the button, then the action runs while the
  // finger is still down
  at(1700, () => fingerOn(dev, f, b2)); at(2000, () => { f.classList.add("hold"); squeeze(b2, 350); });
  at(2300, () => { join(4, "Night train to Bodø", !on); toast7(dev, `${ico7("queue", 7)} Added to queue`, "20%"); });
  at(2700, () => f.classList.remove("hold", "show"));
  return "";
});
// Show Watch later button on thumbnails (FeedVideoActionsPatch, "double check the completeness of the
// animation of this setting since it does several things"): a button on the thumbnail's top right (setBounds at the
// thumbnail's right edge), the clock of Watch later, a check mark while the video is saved (getWatchLaterIcon(saved)).
// runVideoCommand: a tap saves the video to Watch later, or removes it if it's saved; a hold (BADGE_LONG_PRESS_TIMEOUT_MS,
// 300 ms) opens YouTube's Save to playlist panel (AddToPlaylistEndpoint). Off: no button on the thumbnails.
SCN_HOLD.morphe_feed_watch_later_button = 3600;
scen("feed", "feed_watch_later_button", (box, on) => {
  const wb = on ? `<span class="wb7" style="position:absolute;right:4px;top:4px;width:12px;height:12px;border-radius:50%;background:rgba(0,0,0,.65);display:grid;place-items:center">${ico7("clock", 7)}</span>` : "";
  box.innerHTML = device("port", pageRows(feed7(big7(3, "Building a tiny cabin", wb, "height:30px") + big7(4, "Night train to Bodø", wb, "height:30px"))));
  if (!on) return "";
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), [b1, b2] = dev.querySelectorAll(".wb7");
  const squeeze = (b, ms) => b.animate([{ scale: 1 }, { scale: .8, offset: .4 }, { scale: 1 }], { duration: ms, easing: "ease-out" });
  const icon = (b, saved) => { b.innerHTML = ico7(saved ? "check" : "clock", 7); b.firstElementChild.animate([{ scale: .4, opacity: 0 }, { scale: 1, opacity: 1 }], { duration: 220, easing: "ease-out" }); };
  // a tap saves it: the clock turns into a check mark
  at(60, () => fingerOn(dev, f, b1)); at(380, () => { tapF(f); squeeze(b1, 300); });
  at(520, () => { f.classList.remove("show"); icon(b1, true); });
  // another tap removes it again: the clock comes back
  at(1150, () => fingerOn(dev, f, b1)); at(1400, () => { tapF(f); squeeze(b1, 300); });
  at(1540, () => { f.classList.remove("show"); icon(b1, false); });
  // a hold on the next video's button opens Save to playlist, while the finger is still down
  at(2000, () => fingerOn(dev, f, b2)); at(2250, () => { f.classList.add("hold"); squeeze(b2, 350); });
  at(2550, () => {
    const box7 = t => `<span style="width:7px;height:7px;border:1px solid #aaa;border-radius:1.5px;flex:none"></span><span style="flex:1;min-width:0;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${t}</span>`;
    sheet7(dev, `<b style="font-size:7px">Save video to…</b>${["Watch later", "Cabin ideas", "Road trips"].map(t => `<div style="display:flex;gap:5px;align-items:center;font-size:6.5px">${box7(t)}</div>`).join("")}<div style="display:flex;gap:4px;align-items:center;font-size:6.5px;color:#3ea6ff">${ico7("plus", 7, "#3ea6ff")}New playlist</div>`);
  });
  at(2900, () => f.classList.remove("hold", "show"));
  return "";
});
// Play next in queue type (AddToQueuePatch.QueueType): what "Play next in queue" in a video's menu does.
// Default adds nothing (YouTube's own item, as without Morphe); Native queue opens the queue in YouTube's
// own playlist panel; Morphe queue keeps it as a playlist on your YouTube account; client side keeps it on
// the phone, with a Queue (n) button. The story taps the item and shows where the video went.
// Round 136 (no animation for Default; Native vs Morphe hard to tell apart): Default now opens the menu
// too, without a queue item (AddToQueuePatch.QueueType.DEFAULT: "No queue features are added"). The three
// queues end on different pictures of where the video went: YouTube's own queue panel under a playing video
// (NATIVE), a private playlist in the account's playlists (MORPHE), a Queue (1) button on the phone (LOCAL).
SCN_HOLD.morphe_queue_type = 4100;
scen("feed", "queue_type", (box, v) => {
  const stock = v === "DEFAULT";
  situation(stock ? "A video's menu in the feed" : "Play next in queue, from a video's menu");
  const dots = `<span class="qd7" style="position:absolute;right:1px;top:41px;width:8px;height:8px;display:grid;place-items:center">${ico7("more", 7)}</span>`;
  box.innerHTML = device("port", pageRows(feed7(`<div style="position:relative">${big7(3, "Building a tiny cabin")}${dots}</div>${row7(4, "Night train to Bodø")}${row7(2, "Lo-fi beats")}`)));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  const items = [["queue", "Play next in queue"], ["clock", "Save to Watch later"], ["plist", "Save to playlist"], ["share", "Share"]];
  at(60, () => fingerOn(dev, f, dev.querySelector(".qd7"), .5, .5, 250));
  at(400, () => { tapF(f); sheet7(dev, sheetRows(stock ? items.slice(1) : items)); });
  if (stock) { at(800, () => { f.classList.remove("show"); toast7(dev, "No queue item (stock)", "30%"); }); return ""; }
  at(800, () => fingerOn(dev, f, dev.querySelector(".sh7 > div"), .4, .5, 250));
  at(1150, () => tapF(f));
  // Morphe queue (AddToQueuePatch.flyoutButtonClickLogic -> PlaylistPatch.prepareDialogBuilder): the item opens Morphe's
  // own sheet of queue actions first; Add to queue makes the private playlist ("Queue created" the first time)
  const mq = v === "MORPHE", T = mq ? 900 : 0;
  if (mq) {
    at(1350, () => { f.classList.remove("show"); dev.querySelectorAll(".sh7,.shs7").forEach(e => e.remove());
      sheet7(dev, sheetRows([["queue", "Add to queue"], ["queue", "Add to queue and open"], ["play", "Add to queue and play"], ["plist", "Open queue"]])); });
    at(1650, () => fingerOn(dev, f, dev.querySelector(".sh7 > div"), .4, .5, 250));
    at(2000, () => tapF(f));
  }
  at(1350 + T, () => {
    f.classList.remove("show"); dev.querySelectorAll(".sh7,.shs7").forEach(e => e.remove());
    const add = html => dev.insertAdjacentHTML("beforeend", `<div class="qr7" style="position:absolute;left:5%;width:90%;box-sizing:border-box;bottom:6px;z-index:4;display:grid;gap:3px;animation:sheetup .3s var(--ease)">${html}</div>`);
    const shell = (head, body, note) => `<div style="border-radius:5px;background:#212121;padding:4px;display:grid;grid-template-columns:minmax(0,1fr);gap:3px;box-shadow:0 -2px 8px rgba(0,0,0,.5)"><div style="display:flex;gap:3px;align-items:center;font-size:6.5px">${head}</div>${body}<div style="color:#aaa;font-size:5.5px;line-height:1.3">${note}</div></div>`;
    const line = (art, t, sub, lead = "") => `<div style="display:flex;gap:3px;align-items:center;font-size:6px">${lead}<span style="width:20px;height:11px;border-radius:2px;background:${ART[art]};flex:none"></span><span style="min-width:0;flex:1;line-height:1.25"><span style="display:block;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${t}</span><span style="display:block;color:#aaa;font-size:5px">${sub}</span></span></div>`;
    if (v === "NATIVE") add(shell(`${ico7("queue", 7)}<b style="flex:1">Queue</b><span style="color:#aaa">1 / 2</span>${ico7("close", 7)}`,
      line(4, "Night train to Bodø", "Playing now", ico7("play", 5)) + line(3, "Building a tiny cabin", "Next"),
      "Native: YouTube's own queue panel, under the player"));
    else if (v === "MORPHE") { add(shell(`${ico7("plist", 7)}<b style="flex:1">Your playlists</b>`,
      `<div style="display:flex;gap:3px;align-items:center;font-size:6px"><span style="width:20px;height:11px;border-radius:2px;background:${ART[3]};flex:none;position:relative"><i style="position:absolute;right:0;top:0;bottom:0;width:8px;background:rgba(0,0,0,.7);display:grid;place-items:center;font-size:4.5px;font-style:normal">1</i></span><span style="min-width:0;flex:1;line-height:1.25"><b style="display:block">Morphe queue</b><span style="display:block;color:#aaa;font-size:5px">Private playlist · 1 video</span></span></div>`,
      "")); toast7(dev, "Queue created", "16%"); }
    else { add(shell(`${ico7("phone", 7)}<b style="flex:1">Queue (1)</b>`, line(3, "Building a tiny cabin", "Next"), "Client side: kept only on this phone")); toast7(dev, "Added to queue", "16%"); }
  });
  return "";
});
// Show view count on thumbnails: Morphe moves the count from the line under the title to the bottom left
// of the thumbnail (it does not add or remove it). Both phones start as stock; the On phone's count moves.
scen("feed", "feed_view_count", (box, on) => {
  situation("Video rows in the feed");
  const card = (art, av, title, ch, views, age) => `<div><div style="height:38px;border-radius:3px;background:${ART[art]};position:relative"><span class="vc7" style="position:absolute;left:2px;bottom:2px;padding:0 3px;border-radius:2px;background:rgba(0,0,0,.78);font-size:5.5px;line-height:1.5;opacity:0;transition:opacity .3s">${views} views</span></div><div style="display:flex;gap:3px;margin-top:3px"><span style="width:9px;height:9px;border-radius:50%;background:${AV[av]};flex:none"></span><div style="min-width:0;flex:1"><div style="font-size:6.5px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${title}</div><div style="display:flex;gap:2px;padding:2px 0;font-size:5.5px;color:#aaa;white-space:nowrap">${ch} ${part7(PARTS.feed.views, tgt7(`· ${views} views`, 1), false, true)} · ${age}</div></div></div></div>`;
  box.innerHTML = device("port", pageRows(feed7(card(4, 1, "Night train to Bodø", "Fjord", "1.2M", "3d") + card(2, 2, "Cabin build, part 2", "Fjord", "84K", "1w") + card(5, 3, "Why ice is slippery", "Pocket", "410K", "2d"))));
  const dev = box.querySelector(".dev");
  if (!on) return "";
  markGone(dev.querySelectorAll(".tgt7"), true, { then: () => dev.querySelectorAll(".vc7").forEach(e => { e.style.opacity = 1; }) });
  return "";
});
// The You tab's bottom menu, one picture for its three settings (Downloads needs the same
// picture as the menu filter it sits under). LayoutComponentsFilter: with "Enable Library / You bottom menu
// filter" on, items whose name contains a line of the filter are removed (hideAccountItem, any case);
// Downloads is a video lockup the name filter can't match, so it has its own switch.
// Every item the filter's toggles name is drawn where it sits in the You tab ("unknown how they look,
// how they are organized and where"), in its section: what you made, what you pay for, your account.
// "Your Premium benefits" takes Get YouTube Premium's place for a Premium member.
const YOU_MENU = [[["play", "Your videos"], ["dl", "Downloads"], ["tv", "Your movies & TV"], ["clip", "Your clips"], ["music", "Your courses"]], [["shop", "Get YouTube Premium"], ["dollar", "Purchases and memberships"]], [["timer", "Time watched"], ["eye", "Your data in YouTube"], ["help", "Help & feedback"]]];
const youFilter = v => String(v || "").split("\n").map(x => x.trim()).filter(Boolean);
// The toggle just switched (or the name just tapped, lchPeek in list-controls.js): that item alone is marked and leaves
// (Hide) or comes back (Show) where it sits; the items the filter already removes are gone from the start.
// With nothing just switched, every item the filter removes is marked and leaves, as before.
function menuFocus(k, v, prev) {
  if (lchPeek && lchPeek.k === k && performance.now() - lchPeek.t < 4000) return lchPeek.name;
  if (prev === undefined) return null;
  const a = youFilter(v), b = youFilter(prev), d = [...a.filter(x => !b.includes(x)), ...b.filter(x => !a.includes(x))];
  return d.length === 1 ? d[0] : null;
}
function menuMarks(dev, focus, hit) {
  const t = [...dev.querySelectorAll(".tgt7")], f = focus ? t.filter(e => hit([focus])(e.dataset.it)) : [];
  // a menu longer than the phone starts scrolled so the marked item is in view, as a person scrolls to it
  const out = f.filter(e => e.dataset.out), back = f.filter(e => !e.dataset.out);
  if (f.length) t.filter(e => !out.includes(e)).forEach(e => e.classList.add("gone7", "instant7"));
  const pg = dev.querySelector(".pg7"), low = Math.max(0, ...(f.length ? f : t).map(e => { e.classList.remove("gone7"); const b = e.offsetTop + e.offsetHeight; if (back.includes(e)) e.classList.add("gone7"); return b; }));
  if (pg && low > dev.clientHeight - 10) pg.style.transform = `translateY(${-Math.ceil(low - dev.clientHeight + 14)}px)`;
  if (!f.length) { markGone(t, true); return; }
  markGone(out, true); markGone(back, false, { reveal: true });
}
// where a part sits in its phone, in the phone's own px (a finger goes there)
const ptOf = (dev, el) => { const r = el.getBoundingClientRect(), d = dev.getBoundingClientRect(), k = d.width / dev.clientWidth; return [(r.left - d.left + r.width / 2) / k, (r.top - d.top + r.height / 2) / k]; };
// A menu filter's own switch (opens): the menu is first opened by a finger, as a person opens it, and the items the
// filter takes out are marked and leave as it appears (a menu that was simply there, two rows folding at
// once, didn't say what it showed). The filter's name toggles keep the menu open, their one name marked.
function opener(box, page, open, then) {
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), btn = dev.querySelector(".op7");
  at(0, () => fingerTo(f, ...ptOf(dev, btn))); at(250, () => tapF(f));
  at(420, () => { f.classList.remove("show"); open(dev); then(dev); });
}
function youMenuScen(key, plan, opens = false, menu = YOU_MENU) {
  scen("feed", key, (box, v, prev) => {
    const { gone, focus, was } = plan(v, prev);
    const prem = focus && /premium benefits/i.test(focus);
    const row = ([i, t]) => { if (prem && t === "Get YouTube Premium") { i = "spark"; t = "Your Premium benefits"; } const h = i ? item7(i, t) : `<div style="font-size:5.5px;color:#aaa;text-align:center;padding:2px 0">${t}</div>`, g = gone(t), w = was ? was(t) : g; return g || w ? `<div class="tgt7" data-it="${esc(t)}"${g ? ' data-out="1"' : ""}>${h}</div>` : h; };
    const secs = menu.map(sec => `<div style="display:grid;gap:0">${sec.map(row).join("")}</div>`).join(`<div style="height:1px;background:#2a2a2a;margin:1px 0"></div>`);
    const you = pageRows(you7(`<div style="display:grid;gap:2px">${secs}</div>`));
    if (!opens) { box.innerHTML = device("port", you); menuMarks(box.querySelector(".dev"), focus, nameHit); return ""; }
    // Home first; the You tab is tapped in the bar at the bottom
    box.innerHTML = device("port", `<div class="yh7" style="position:absolute;left:0;right:0;top:0;bottom:16px">${pageRows(feed7(big7(3, "Building a tiny cabin") + row7(4, "Night train to Bodø") + row7(5, "Why ice is slippery")))}</div>` + nav7(["home", "shorts", "plus", "subs", `<span class="op7" style="display:grid">${ico7(tab7("you"), 8)}</span>`]));
    // the tab opens scrolled so its last row clears the bar, the same on both phones (the rows are the same until the
    // filter's leave), so Time watched is in view on the phone that keeps it too
    opener(box, you, dev => { const h = dev.querySelector(".yh7"); h.innerHTML = you; h.style.animation = "ghostin .2s var(--ease)";
      const pg = h.querySelector(".pg7"), last = pg.lastElementChild, low = last.offsetTop + last.offsetHeight + 4;
      if (low > h.clientHeight) pg.style.transform = `translateY(${-Math.ceil(low - h.clientHeight)}px)`; }, dev => menuMarks(dev, focus, nameHit));
    return "";
  });
}
const nameHit = names => t => names.some(n => String(t).toLowerCase().includes(n.toLowerCase()));
// the filter's own lines when it has some, otherwise an example of what it does
const youNames = () => { const n = youFilter(V("morphe_hide_account_menu_filter_strings")); return n.length ? n : ["Premium", "Time watched"]; };
youMenuScen("hide_account_menu", on => {
  const names = youNames(), dl = !!V("morphe_hide_account_menu_downloads");
  return { gone: t => !!on && (nameHit(names)(t) || (dl && t === "Downloads")) };
}, true);
youMenuScen("hide_account_menu_filter_strings", (v, prev) => {
  const focus = menuFocus("morphe_hide_account_menu_filter_strings", v, prev);
  const names = youFilter(v).length || focus ? youFilter(v) : ["Premium", "Time watched"]; // empty: what two lines would do
  const dl = !!V("morphe_hide_account_menu_downloads"); // drawn among these toggles (LIST_SWITCHES)
  return { gone: t => nameHit(names)(t) || (dl && t === "Downloads"), focus, was: focus ? t => nameHit([focus])(t) : null };
});
youMenuScen("hide_account_menu_downloads", on => ({ gone: t => !!on && t === "Downloads" }));
// Morphe 2.5.0-dev.9 (LayoutComponentsFilter libraryItemGroupList, found by thumbnail, icon or playlist as the titles are
// localized): Watch later (/playlist?list=WL), Liked videos (list=LL), Badges (FEtrophies), and the Privacy Policy /
// Terms of Service line at the bottom of the You tab (privacy_tos_cell). Newer You tabs show these rows; the other You
// tab stories keep their menu (New tab stories, Morphe's code read first)
const YOU_MENU_25 = [[["play", "Your videos"], ["clock", "Watch later"], ["like", "Liked videos"], ["dl", "Downloads"]], [["spark", "Badges"], ["shop", "Get YouTube Premium"]], [["timer", "Time watched"], ["help", "Help & feedback"]], [[null, "Privacy Policy · Terms of Service"]]];
for (const [k, t] of [["your_videos", "Your videos"], ["watch_later", "Watch later"], ["liked_videos", "Liked videos"], ["badges", "Badges"], ["privacy_tos_footer", "Privacy Policy · Terms of Service"]])
  // the footer is the tab's last line: a shorter tab, so the line is in view on the phone
  youMenuScen("hide_account_menu_" + k, on => ({ gone: x => !!on && x === t }), false, k === "privacy_tos_footer" ? [YOU_MENU_25[0], YOU_MENU_25[2], YOU_MENU_25[3]] : YOU_MENU_25);
// The comments carousel under a video (CommentsFilter.onCommentsLoaded: video_metadata_carousel): the comments
// box is a row of pages you swipe sideways, titled Comments, Ask, Community, Hype, Listen. With "Enable comments
// carousel filter" on, every page whose title contains a line of "Comments carousel filter" is taken out
// (title.contains, case as typed); comments themselves are never filtered, and taking out every page hides
// the whole comments section. drawn as the swipeable row it is, the pages that go are marked
// and removed, then a swipe runs through the pages that are left; no blue line.
// A name toggle pressed or switched under the filter (menuFocus): that page alone is marked where it sits, the
// row already turned to it, and it leaves (Hide) or comes back (Show); the pages the filter already takes out are
// gone from the start (pressing the sub-settings didn't show the item to be hidden). Listen is one of
// the names Morphe's summary gives. Two pages fit whole side by side, their titles whole ("make them
// smaller so more than 1 can fit"); the icon moved to the line under the title to give the title the room.
const CAROUSEL = [["comment", "Comments", "1.2K · Lovely build!"], ["spark", "Ask", "Ask about this video"], ["fire", "Hype", "Hype this video"], ["plist", "Community", "Fjord & Timber posted"], ["music", "Listen", "Songs in this video"]];
const pageHit = names => t => names.some(n => String(t).includes(n)); // title.contains, case as typed
function carouselScen(key, plan) {
  scen("comments", key, (box, v, prev) => {
    const { gone, focus } = plan(v, prev);
    const pages = CAROUSEL.map(([i, t, sub]) => `<div class="cpg7${gone(t) || (focus && pageHit([focus])(t)) ? " tgt7 w7" : ""}" data-it="${esc(t)}"${gone(t) ? ' data-out="1"' : ""} style="flex:none;width:50%"><div style="flex:1;min-width:0;margin-right:3px;padding:3px 2px;border-radius:5px;background:#272727;display:grid;gap:2px"><b style="display:block;font-size:5px;white-space:nowrap;min-width:0">${t}</b><span style="display:flex;gap:1.5px;align-items:center;font-size:4.5px;color:#aaa;white-space:nowrap;min-width:0">${ico7(i, 5)}<span style="min-width:0;overflow:hidden;text-overflow:ellipsis">${sub}</span></span></div></div>`).join("");
    const left = CAROUSEL.filter(c => !gone(c[1])).length;
    box.innerHTML = device("port", pageRows(player7(3) + `<b style="font-size:7px">Building a tiny cabin</b>${part7(PARTS.watch.comments, `<div style="display:grid;gap:5px"><div class="crs7" style="overflow:hidden;padding:2px 0;margin:-2px 0"><div class="crt7" style="display:flex;transition:transform .45s var(--ease)">${pages}</div></div><div class="cdt7" style="display:flex;gap:2px;justify-content:center">${CAROUSEL.map((_, i) => `<i style="width:3px;height:3px;border-radius:50%;background:${i ? "#555" : "#f1f1f1"};transition:background .2s,width .3s,opacity .3s"></i>`).join("")}</div></div>`, false, true)}` + next7(2, "Night train to Bodø") + next7(4, "Lo-fi beats")));
    const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), W = dev.clientWidth;
    const fp = focus ? [...dev.querySelectorAll(".cpg7.tgt7")].find(e => pageHit([focus])(e.dataset.it)) : null;
    if (fp) {
      menuMarks(dev, focus, pageHit);
      // the row turned to the page, as a person swipes to it; the dots show which page that is
      const tr = dev.querySelector(".crt7"), vis = [...dev.querySelectorAll(".cpg7")].filter(e => !e.classList.contains("gone7") || e === fp), n = vis.indexOf(fp);
      tr.style.transition = "none"; fp.classList.remove("gone7"); tr.style.transform = `translateX(${-Math.max(0, fp.offsetLeft - W * .14)}px)`; if (!fp.dataset.out) fp.classList.add("gone7");
      dev.querySelectorAll(".cdt7 i").forEach((d, i) => { d.style.background = i === n ? "#f1f1f1" : "#555"; if (i >= vis.length) { d.style.width = "0"; d.style.opacity = "0"; d.style.marginLeft = "-2px"; } });
      return "";
    }
    markGone(dev.querySelectorAll(".tgt7"), true);
    // the dots follow: one per page that is left
    at(MARK_T.gone, () => dev.querySelectorAll(".cdt7 i").forEach((d, i) => { if (i >= left) { d.style.width = "0"; d.style.opacity = "0"; d.style.marginLeft = "-2px"; } }));
    // a swipe through the pages that are left, one page at a time
    const yOf = () => { const r = dev.querySelector(".crs7").getBoundingClientRect(), d = dev.getBoundingClientRect(); return (r.top - d.top + r.height / 2) / (d.width / W); };
    const swipe = (n, t0) => {
      at(t0, () => fingerTo(f, W * .8, yOf()));
      at(t0 + 120, () => {
        fingerTo(f, W * .3, yOf(), 380);
        const p = [...dev.querySelectorAll(".cpg7")].filter(e => !e.classList.contains("gone7"))[n]; if (p) dev.querySelector(".crt7").style.transform = `translateX(${-p.offsetLeft}px)`;
        dev.querySelectorAll(".cdt7 i").forEach((d, i) => d.style.background = i === n ? "#f1f1f1" : "#555");
      });
      at(t0 + 560, () => f.classList.remove("show"));
    };
    for (let n = 1; n < Math.min(left, 3); n++) swipe(n, 900 + (n - 1) * 750);
    return ""; // no sentences under a redrawn animation (permanent)
  });
}
const carouselNames = v => youFilter(v);
carouselScen("hide_comments_carousel", on => {
  const own = carouselNames(V("morphe_hide_comments_carousel_filter_strings")), names = own.length ? own : ["Ask", "Hype"];
  if (!on) return { gone: () => false };
  return { gone: pageHit(names) };
});
carouselScen("hide_comments_carousel_filter_strings", (v, prev) => {
  const names = carouselNames(v), focus = menuFocus("morphe_hide_comments_carousel_filter_strings", v, prev);
  if (names.length || focus) return { gone: pageHit(names), focus };
  return { gone: t => t === "Ask" || t === "Hype" }; // empty: what two lines would do
});
// LayoutComponentsFilter.hideAlbumCard (album_card): the album cards under the artist description on an artist's channel
hidePage("feed", "hide_album_cards", "", () => `<div style="height:26px;margin:-6px -6px 0;background:${ART[6]}"></div><div style="display:flex;gap:5px;align-items:center"><span style="width:18px;height:18px;border-radius:50%;background:${AV[4]};flex:none"></span><div style="font-size:7px"><b>Midnight Tapes</b><div style="font-size:5.5px;color:#aaa">Artist · 1.1M subscribers</div></div></div><div style="font-size:6px;color:#ccc">Lo-fi duo from Bergen making tapes since 2019.</div>` + tgt7(`<div style="display:flex;gap:4px">${[6, 2, 5].map((i, n) => `<div style="flex:none;width:28px"><div style="width:28px;height:28px;border-radius:2px;background:${ART[i]}"></div><div style="font-size:5.5px;margin-top:1px">${["Neon Fjord", "Night Bus", "Tapes I"][n]}</div></div>`).join("")}</div>`) + row7(2, "Midnight Tapes live") + row7(3, "Lo-fi to study to"));
hidePage("feed", "hide_artist_cards", "Searching for an artist", () => search7("midnight tapes", tgt7(`<div style="display:flex;gap:5px;align-items:center;padding:3px;border-radius:3px;background:#1b1b1b"><span style="width:22px;height:22px;border-radius:50%;background:${AV[4]};flex:none"></span><div style="font-size:6.5px">Midnight Tapes<div style="font-size:5.5px;color:#aaa">Artist · 1.1M subscribers</div></div></div>`) + row7(2, "Midnight Tapes live") + row7(3, "Lo-fi to study to")));
hidePage("feed", "hide_channel_buttons", "A channel row in search", () => search7("fjord timber", `<div style="display:flex;gap:5px;align-items:center"><span style="width:14px;height:14px;border-radius:50%;background:${AV[0]};flex:none"></span><div style="font-size:6.5px;line-height:1.15;flex:1;min-width:0;overflow:hidden;white-space:nowrap;text-overflow:ellipsis">Fjord<div style="font-size:5.5px;color:#aaa;overflow:hidden;text-overflow:ellipsis">412K</div></div>${tgt7(`<span style="display:inline-block;flex:none;padding:2px 5px;border-radius:6px;background:#f1f1f1;color:#000;font-size:6px">Subscribe</span>`, 1)}</div>` + row7(3, "Building a tiny cabin")));
hidePage("feed", "hide_compact_banner", "Home feed: a small banner and the empty dividers", () => feed7(tgt7(`<div style="display:flex;gap:4px;align-items:center;padding:3px 4px;border-radius:4px;background:#1f2a3a;font-size:6px">${ico7("info", 8)}<span style="flex:1">Your feed is paused. <span style="color:#3ea6ff">Turn on history</span></span>${ico7("close", 7)}</div>`) + big7(3, "Building a tiny cabin") + tgt7(`<div style="height:7px;border-top:1px solid #2a2a2a;border-bottom:1px solid #2a2a2a;background:repeating-linear-gradient(45deg,#161616 0 3px,#0f0f0f 3px 6px)"></div>`) + row7(4, "Night train to Bodø") + tgt7(`<div style="height:7px;border-top:1px solid #2a2a2a;border-bottom:1px solid #2a2a2a;background:repeating-linear-gradient(45deg,#161616 0 3px,#0f0f0f 3px 6px)"></div>`) + row7(5, "Why ice is slippery")), { hidden: "Compact banners (small notices like this) and the empty divider strips are removed" });
// The ⋮ menu of a video in the feed with every item the filter's toggles name, in YouTube's order (LIST_NAMES,
// list.js). With "Enable feed flyout menu filter" on, an item whose whole name is a line of "Feed flyout menu
// filter" is left out (any case).
const FLYOUT_MENU = [["queue", "Play next in queue"], ["queue", "Add to queue"], ["clock", "Save to Watch later"], ["plist", "Save to playlist"], ["dl", "Download video"], ["share", "Share"], ["close", "Not interested"], ["close", "Don't recommend channel"], ["flag", "Report"]];
const FLYOUT_EX = ["Not interested", "Report"]; // an empty filter: what two lines would do
const wholeHit = names => t => names.some(n => n.toLowerCase() === String(t).toLowerCase());
function flyoutScen(key, plan, opens = false) {
  scen("feed", key, (box, v, prev) => {
    const { gone, focus } = plan(v, prev);
    const rows = FLYOUT_MENU.map(([i, t]) => { const h = item7(i, t), g = gone(t); return g || (focus && wholeHit([focus])(t)) ? `<div class="tgt7" data-it="${esc(t)}"${g ? ' data-out="1"' : ""}>${h}</div>` : h; }).join("");
    if (!opens) {
      box.innerHTML = device("port", pageRows(feed7(big7(3, "Building a tiny cabin", "", "height:18px")) + `<div style="background:#212121;border-radius:6px 6px 0 0;padding:3px 4px;display:grid;gap:0;margin:0 -6px -6px">${rows}</div>`));
      menuMarks(box.querySelector(".dev"), focus, wholeHit);
      return "";
    }
    // the video's ⋮ is tapped and its menu slides up from the bottom
    const card = big7(3, "Building a tiny cabin", "", undefined, `<span class="op7" style="margin-left:auto;display:grid">${ico7("more", 7)}</span>`);
    box.innerHTML = device("port", pageRows(feed7(card + row7(4, "Night train to Bodø") + row7(5, "Why ice is slippery"))));
    opener(box, rows, dev => dev.insertAdjacentHTML("beforeend", `<div class="fm7" style="position:absolute;left:0;right:0;bottom:0;background:#212121;border-radius:6px 6px 0 0;padding:3px 6px;display:grid;gap:0;font-size:7px;color:#ddd;z-index:4;animation:sheetup .25s var(--ease)">${rows}</div>`), dev => at(250, () => markGone(dev.querySelectorAll(".fm7 .tgt7"), true)));
    return "";
  });
}
const flyNames = () => { const n = youFilter(V("morphe_hide_feed_flyout_menu_filter_strings")); return n.length ? n : FLYOUT_EX; };
flyoutScen("hide_feed_flyout_menu", on => ({ gone: on ? wholeHit(flyNames()) : () => false }), true);
flyoutScen("hide_feed_flyout_menu_filter_strings", (v, prev) => { const focus = menuFocus("morphe_hide_feed_flyout_menu_filter_strings", v, prev); return { gone: wholeHit(youFilter(v).length || focus ? youFilter(v) : FLYOUT_EX), focus }; });
hidePage("feed", "hide_floating_microphone_button", "The search screen", () => search7("", `<div style="display:grid;gap:3px">${item7("clock", "cabin build")}${item7("clock", "lo-fi beats")}${item7("clock", "night train")}</div><div style="height:12px"></div>` + `<div style="display:flex;justify-content:flex-end;padding-right:4px">${tgt7(`<span style="width:20px;height:20px;border-radius:50%;background:#ff0033;display:grid;place-items:center">${ico7("mic", 10)}</span>`, true)}</div>`)); // lower right, as Morphe says; the outline hugs the round button
hidePage("feed", "hide_get_premium_button", "The You tab", () => you7(tgt7(`<div style="padding:3px 5px;border-radius:4px;background:#ff0033;font-size:6.5px;text-align:center">Get YouTube Premium</div>`) + `<div style="display:grid;gap:1px">${item7("clock", "History")}${item7("plist", "Playlists")}</div>`));
hidePage("feed", "hide_handle", "The account menu", () => you7("").replace("@kari · View channel", `<span class="tgt7 w7" style="display:inline-flex">@kari ·&nbsp;</span>View channel`), { raw: false, hidden: "Your @handle is not shown" });
// LayoutComponentsFilter.hideHelpFeedbackMenuRow: the row of an app bar's ⋮ menu (search results, for one)
// whose title is YouTube's "Help & feedback" is measured at no height (it used to be drawn in the You tab)
// (the menu is as wide as its longest item, so "Help & feedback" is never cut)
hidePage("feed", "hide_help_feedback_menu", "The ⋮ menu of the search results", () => search7("cabin build", `<div style="position:relative">${row7(2, "Cabin build, part 2")}${row7(4, "Building a tiny cabin")}${row7(5, "Cabin tour")}<div style="position:absolute;right:-3px;top:-4px;width:max-content;padding:3px 6px 3px 5px;border-radius:4px;background:#282828;box-shadow:0 3px 8px rgba(0,0,0,.6);display:grid;gap:1px;white-space:nowrap">${item7("gear", "Settings")}${item7("tv", "Watch on TV")}${tgt7(item7("help", "Help & feedback"))}</div></div>`));
hidePage("feed", "hide_history_shelf", "The You tab", () => you7(tgt7(`<div><b style="font-size:7px">History</b><div style="display:flex;gap:3px;margin-top:2px">${[2, 4, 6].map(i => `<div style="width:26px;height:15px;border-radius:2px;background:${ART[i]};flex:none"></div>`).join("")}</div></div>`) + `<div style="display:grid;gap:1px">${item7("plist", "Playlists")}${item7("dl", "Downloads")}</div>`));
hidePage("feed", "hide_image_shelf", "Search results", () => search7("aurora", tgt7(`<div style="display:grid;grid-template-columns:repeat(3,1fr);gap:2px">${[0, 5, 7].map(i => `<div style="height:18px;border-radius:2px;background:${ART[i]}"></div>`).join("")}</div>`) + row7(2, "Aurora timelapse 4K")));
// Morphe: "the invite card shown in the Notifications tab Messages section" (it was drawn on the Home feed)
hidePage("feed", "hide_invite_to_message_card", "Notifications, the Messages section", () => top7("Notifications", ["search", "gear"]) + chips7(["Messages", "Activity"]) + tgt7(`<div style="padding:4px;border-radius:4px;background:#1b1b1b;font-size:6px;line-height:1.3;display:flex;gap:4px;align-items:center">${ico7("chat", 9)}<span style="flex:1">Invite others to message on YouTube <span style="color:#3ea6ff">Invite</span></span></div>`) + row7(2, "Kari: saw the new cabin video?", "", "2 hours ago") + row7(4, "Lars sent a video", "", "1 day ago"));
// Morphe: "the blue 'Latest videos' banner that appears at the top of the Home feed" (it was a grey pill on Subscriptions)
hidePage("feed", "hide_latest_videos_button", "Home feed, new videos are waiting", () => feed7(`<div style="display:flex;justify-content:center">${tgt7(`<div style="padding:2px 7px;border-radius:7px;background:#3ea6ff;color:#000;font-size:6px;font-weight:500;display:inline-flex;gap:2px;align-items:center">${ico7("arrow", 6, "#000")}Latest videos</div>`)}</div>` + big7(3, "Building a tiny cabin") + row7(4, "Night train to Bodø")));
hidePage("feed", "hide_movies_section", "Home feed", () => feed7(big7(3, "Building a tiny cabin") + tgt7(`<div><b style="font-size:7px">Movies for you</b><div style="display:flex;gap:3px;margin-top:2px">${[1, 6, 7].map(i => `<div style="width:20px;height:28px;border-radius:2px;background:${ART[i]}"></div>`).join("")}</div></div>`)));
// Hide Notifications menu header (LayoutComponentsFilter: subscribe_menu_notifications with a support.google.com/youtube/answer
// link): the menu the bell beside Subscribed opens (All, Personalized, None) loses its header with the help link; not the
// Notifications tab
hidePage("feed", "hide_notifications_menu_header", "Tapping the bell beside Subscribed", () => top7("", ["search", "more"]) + `<div style="display:flex;gap:4px;align-items:center;padding:4px 5px"><span style="width:16px;height:16px;border-radius:50%;background:${AV[2]};flex:none"></span><b style="flex:1;font-size:7px">Fjord &amp; Timber</b><span style="display:flex;gap:2px;align-items:center;background:#272727;border-radius:7px;padding:1px 5px;font-size:6px">${part7("", ico7("bell", 7))} Subscribed</span></div>` + row7(2, "Cabin build, part 3", "", "2 days ago") + `<div style="position:absolute;left:0;right:0;bottom:0;background:#212121;border-radius:7px 7px 0 0;padding:4px 5px 6px;display:grid;gap:3px;font-size:6.5px">` + tgt7(`<div style="display:grid;gap:1px;padding-bottom:3px;border-bottom:1px solid #333"><b style="font-size:7px">Notifications</b><span style="color:#aaa;font-size:5.5px;line-height:1.3">Choose what you're notified about. <span style="color:#3ea6ff">Learn more</span></span></div>`) + item7("bell", "All") + item7("bell", "Personalized") + item7("close", "None") + `</div>`, { hidden: "" });
hidePage("feed", "hide_notify_me_button", "An upcoming premiere in the feed", () => feed7(big7(6, "Premieres Friday 18:00", `<span style="position:absolute;left:3px;bottom:3px;padding:0 3px;border-radius:2px;background:rgba(0,0,0,.7);font-size:5px">UPCOMING</span>`) + `<div style="display:flex;justify-content:flex-end;margin-top:-2px">${tgt7(`<span style="padding:2px 6px;border-radius:7px;background:#f1f1f1;color:#000;font-size:6px;display:inline-flex;gap:2px;align-items:center">${ico7("bell", 7, "#000")}Notify me</span>`, 1)}</div>` + row7(3, "Building a tiny cabin")), { hidden: "No reminder button on upcoming streams and premieres" });
hidePage("feed", "hide_search_term_thumbnails", "Search suggestions", () => search7("cab", `<div style="display:grid;gap:3px">${["cabin build", "cabin tour", "cabin in the woods"].map((t, i) => `<div style="display:flex;gap:4px;align-items:center;font-size:6.5px">${part7("", ico7("search", 7))}<span style="flex:1">${t}</span>${tgt7(`<div style="width:20px;height:11px;border-radius:2px;background:${ART[i + 2]}"></div>`, 1)}</div>`).join("")}</div>`));
hidePage("feed", "hide_show_more_button", "Search results", () => search7("cabin", row7(2, "Cabin build in 30 days") + row7(3, "Cabin tour") + tgt7(`<div style="text-align:center;font-size:6px;padding:2px;border:1px solid #333;border-radius:8px">Show more</div>`) + row7(4, "Off-grid cabin")));
hidePage("feed", "hide_subscribed_channels_bar", "Subscriptions", () => top7("Subscriptions", ["search"]) + tgt7(`<div style="display:flex;gap:5px">${[0, 1, 2, 3].map(i => `<span style="width:13px;height:13px;border-radius:50%;background:${AV[i]}"></span>`).join("")}</div>`) + row7(3, "Building a tiny cabin") + row7(5, "Why ice is slippery"));
hidePage("feed", "hide_subscribed_channels_bar_names", "Subscriptions", () => top7("Subscriptions", ["search"]) + `<div style="display:flex;gap:5px">${["Fjord", "Pocket", "Tapes", "Nico"].map((n, i) => `<div style="display:grid;justify-items:center;gap:1px"><span style="width:13px;height:13px;border-radius:50%;background:${AV[i]}"></span>${tgt7(`<span style="font-size:5px">${n}</span>`)}</div>`).join("")}</div>` + row7(3, "Building a tiny cabin"));
hidePage("feed", "hide_unavailable_videos_hidden_banner", "A playlist with removed videos", () => top7("Road trip mix", ["search", "more"]) + tgt7(`<div style="padding:3px;border-radius:3px;background:#1b1b1b;font-size:6px;color:#aaa">2 unavailable videos are hidden</div>`) + row7(1, "Night train to Bodø") + row7(2, "Lo-fi beats"));
hidePage("feed", "hide_web_search_results", "Search results", () => search7("how to split wood", row7(2, "Splitting wood the easy way") + tgt7(`<div style="padding:3px;border-radius:3px;background:#1b1b1b;font-size:6px">${ico7("search", 7)} Results from the web · wikihow.com</div>`) + row7(3, "Axe vs maul")));
// LayoutComponentsFilter.hideYouMayLikeSection: the section of the search suggestions, shown while nothing is typed
hidePage("feed", "hide_you_may_like_section", "", () => search7("", `<div style="display:grid;gap:2px">${item7("clock", "cabin build")}${item7("clock", "lo-fi beats")}</div>` + tgt7(`<div style="display:grid;gap:2px"><b style="font-size:6.5px">You may like</b>${item7("search", "tiny house tour")}${item7("search", "wood stove install")}</div>`)));
// the four flyout additions above share one scene: an item added to the video menu
for (const [k, icon, text] of [["ads_channel_whitelist_flyout_menu", "dollar", "Allow ads on this channel"], ["ask_summarize_flyout_menu", "spark", "Summarize with Ask"], ["playback_speed_channel_whitelist_flyout_menu", "speed", "Use normal speed on this channel"], ["aislist_submit_flyout_menu", "flag", "Report as AI slop"]])
  hidePage("feed", k, "The ⋮ menu of a video", () => feed7(big7(3, "Building a tiny cabin")) + `<div style="background:#212121;border-radius:6px 6px 0 0;padding:4px;display:grid;gap:1px;margin:0 -6px -6px">${item7("clock", "Save to Watch later")}${tgt7(item7(icon, text))}${item7("share", "Share")}</div>`, { invert: true, shown: `“${text}” is added to the menu`, hidden: "Not in the menu (stock)" });
scen("feed", "open_channel_of_live_avatar", (box, on) => {
  situation("Tapping the avatar of a live stream");
  box.innerHTML = device("port", pageRows(feed7(`<div style="position:relative">${big7(5, "Live: northern lights")}<span style="position:absolute;left:3px;top:3px;background:#cc0000;font-size:5px;font-weight:700;padding:0 3px;border-radius:2px">LIVE</span></div>`)));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  // the finger lands on the avatar itself and presses it (it tapped beside it, on a fixed spot)
  const avEl = dev.querySelector(".th7").nextElementSibling.firstElementChild;
  at(250, () => fingerOn(dev, f, avEl)); at(600, () => { tapF(f); avEl.animate([{ scale: 1, boxShadow: "0 0 0 0 rgba(255,255,255,.5)" }, { scale: .82, boxShadow: "0 0 0 3px rgba(255,255,255,.35)", offset: .4 }, { scale: 1, boxShadow: "0 0 0 0 rgba(255,255,255,0)" }], { duration: 300, easing: "ease-out" }); });
  at(900, () => { f.classList.remove("show"); dev.querySelector(".pg7").innerHTML = on ? top7("Pocket Science", ["search", "more"]) + `<div style="height:16px;border-radius:2px;background:${ART[5]}"></div><div style="display:flex;gap:4px;align-items:center"><span style="width:14px;height:14px;border-radius:50%;background:${AV[5]};flex:none"></span><b style="font-size:7px">Pocket Science</b></div>${row7(1, "Live now")}${row7(2, "Why ice is slippery")}` : player7(5, `<span style="position:absolute;left:3px;top:3px;background:#cc0000;font-size:5px;font-weight:700;padding:0 3px;border-radius:2px">LIVE</span>`) + chat7([[1, "ola", "wow!!"], [2, "mia", "green!"], [3, "ken", "😍"]]); });
  return on ? "The avatar opens the channel" : "The avatar opens the live stream (stock)";
});
// the middle of an element in the phone's own px (its drawing is scaled on screen)
const rowMid = (dev, el) => { const d = dev.getBoundingClientRect(), r = el.getBoundingClientRect(), z = d.width / dev.clientWidth; return (r.top - d.top + r.height / 2) / z; };
scen("feed", "playlist_long_press_drag", (box, on) => {
  box.innerHTML = device("port", pageRows(top7("Road trip mix", ["search", "more"]) + `<div class="pl7" style="display:grid;gap:4px;position:relative">${[1, 2, 3, 4].map(i => `<div class="pi7" style="transition:transform .3s">${row7(i, ["Night train to Bodø", "Lo-fi beats", "Fjord drive", "Coffee jazz"][i - 1])}</div>`).join("")}</div>`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), it = dev.querySelectorAll(".pi7"); const W = dev.clientWidth, H = dev.clientHeight;
  // the finger holds the first row and moves exactly as far as the row does (it ended a row
  // above the row it carried): both come from the rows' own places, measured in the phone
  const pitch = it[1].offsetTop - it[0].offsetTop, y0 = rowMid(dev, it[0]);
  at(250, () => holdAt(f, W * .5, y0));
  at(1000, () => { if (!on) { f.classList.remove("hold", "show"); sheet7(dev, sheetRows([["clock", "Save to Watch later"], ["close", "Remove from playlist"]])); return; } it[0].style.transform = "scale(1.05)"; it[0].style.background = "#333"; });
  at(1300, () => { if (!on) return; fingerTo(f, W * .5, y0 + 2 * pitch, 600); const mv = (f.style.transition.match(/top ([^,]+)/) || [0, `${600 * scStretch}ms var(--ease)`])[1]; it.forEach(e => { e.style.transition = "transform " + mv; }); /* the rows move with the finger's own timing */ it[0].style.transform = `translateY(${2 * pitch}px) scale(1.05)`; it[1].style.transform = `translateY(${-pitch}px)`; it[2].style.transform = `translateY(${-pitch}px)`; });
  at(2000, () => { if (!on) return; f.classList.remove("hold", "show"); it[0].style.transform = `translateY(${2 * pitch}px)`; it[0].style.background = ""; });
  return ""; // no sentences: the drag and the menu say it
});
scen("feed", "playlist_wide_drag_handles", (box, on) => {
  situation("Grabbing a playlist row to move it");
  box.innerHTML = device("port", pageRows(top7("Road trip mix", ["search", "more"]) + [1, 2, 3].map(i => `<div style="display:flex;gap:3px;align-items:center"><div class="hd7${on && i === 1 ? " new7" : ""}" style="width:${on ? 16 : 6}px;align-self:stretch;display:grid;place-items:center;border-radius:2px;background:${on ? "rgba(62,166,255,.18)" : "transparent"}${on ? ";box-shadow:0 0 0 1px #3ea6ff,0 0 5px rgba(62,166,255,.7)" : ""}">${ico7("list", 6, "#aaa")}</div><div style="flex:1">${row7(i, ["Night train to Bodø", "Lo-fi beats", "Fjord drive"][i - 1])}</div></div>`).join("")));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const H = dev.clientHeight;
  at(300, () => holdAt(f, on ? 13 : 9, H * .17));
  at(1000, () => { f.classList.remove("hold", "show"); toast7(dev, on ? "Easy to grab" : "Small target, often missed", "80%"); });
  return on ? "A wide drag handle on each row" : "A thin drag handle (stock)";
});
// Post buttons layout (LayoutComponentsFilter.PostButtonsLayout): Server keeps what YouTube sends the
// account (the classic posts: like and dislike at the start, comments and share far off at the end);
// Enforced turns on the grouped layout of the post template, the comment and share buttons right next to
// like and dislike, the same for every account. The Enforced phone starts like Server and pulls together.
// Round 136 ("shows nothing, maybe explanation is better"): the buttons are drawn large, each side says
// in words what it shows, and the Enforced side moves at once.
// Nov 24 ("keep the white text, remove the simulated phones"): words only. Each side is the
// explanation of its layout in white, where a phone would be; nothing moves or flashes.
scen("feed", "post_buttons_layout", (box, v) => {
  situation("The buttons below a community post");
  const enforced = v === "ENFORCED";
  const say = enforced
    ? ["Grouped", "Comment and Share sit right next to Like and Dislike", "The same for every account"]
    : ["As YouTube sends it", "Like and Dislike at the start, Comment and Share far off at the end", "It can differ between accounts"];
  box.innerHTML = device("port", `<div class="say7"><b>${say[0]}</b><span>${say[1]}</span><span>${say[2]}</span></div>`, "height:112px").replace('class="dev port', 'class="dev port txt7');
  return "";
});
// Morphe: "A download button is shown next to the Share button of posts with images or GIFs, and a
// download item is added to their menu" (the story used to be a long press on the image).
scen("feed", "post_image_download", (box, on) => {
  situation("A community post with an image");
  // (five buttons fit the post's width: with the download button the row ran past the phone's edge and Share was cut
  // off, the preview items were not centred)
  const act = (n, cls = "") => `<span class="${cls}" style="display:grid;place-items:center;width:11px;height:11px;border-radius:5px;background:#272727;flex:none">${ico7(n, 7)}</span>`;
  box.innerHTML = device("port", pageRows(`<div style="display:flex;gap:4px;align-items:center"><span style="width:12px;height:12px;border-radius:50%;background:${AV[3]};flex:none"></span><b style="font-size:7px;flex:1">Pocket Science</b>${ico7("more", 8)}</div><div style="font-size:6.5px">Frost patterns this morning ❄️</div><div style="height:38px;border-radius:4px;background:${ART[0]}"></div><div style="display:flex;gap:3px;align-items:center">${part7(PARTS.post.like, `<span style="display:flex;gap:3px">${act("like")}${part7(PARTS.post.dislike, act("dislike"))}</span>`)}${part7(PARTS.post.comment, act("comment"))}<span style="flex:1"></span>${on ? act("dl", "pd7 new7") : ""}${part7(PARTS.post.share, act("share"))}</div>`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  if (!on) { toast7(dev, "No way to save the image"); return "Images in posts can't be saved (stock)"; }
  at(700, () => fingerOn(dev, f, dev.querySelector(".pd7"))); at(1050, () => tapF(f));
  at(1350, () => { f.classList.remove("show"); toast7(dev, "Saved to Pictures"); });
  return "A download button next to Share saves the image";
});
// Morphe: "Adds a flyout menu item to translate content creator posts" (the story used to draw a link under the post).
scen("feed", "post_translate", (box, on) => {
  situation("A community post in another language");
  box.innerHTML = device("port", pageRows(`<div style="display:flex;gap:4px;align-items:center"><span style="width:12px;height:12px;border-radius:50%;background:${AV[0]};flex:none"></span><b style="font-size:7px;flex:1">Fjord & Timber</b><span class="mo7" style="display:grid">${ico7("more", 8)}</span></div><div class="tx7" style="font-size:6.5px;line-height:1.35;transition:opacity .25s">Taket er ferdig! Neste uke: vedovnen.</div><div style="height:34px;border-radius:4px;background:${ART[3]}"></div>`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  at(300, () => fingerOn(dev, f, dev.querySelector(".mo7"))); at(650, () => tapF(f));
  at(900, () => { f.classList.remove("show"); sheet7(dev, sheetRows([...(on ? [["translate", "Translate"]] : []), ["share", "Share"], ["flag", "Report"]])); if (on) dev.querySelector(".sh7 > div").classList.add("new7"); });
  if (!on) return ""; // the menu without the item, and the post staying as it is, say it
  at(1700, () => { fingerOn(dev, f, dev.querySelector(".sh7 > div"), .3); });
  at(2050, () => tapF(f));
  at(2300, () => { f.classList.remove("show"); dev.querySelectorAll(".sh7, .shs7").forEach(e => e.remove()); const t = dev.querySelector(".tx7"); t.style.opacity = 0; later(() => { t.textContent = "The roof is done! Next week: the wood stove."; t.style.opacity = 1; }, 260); });
  return "";
});
// NativePlaylistQueuePatch: On, scrolling near the end of the queue asks YouTube for the next page of the
// playlist (onNativePlaylistScroll > loadNextPlaylistPage), a page of several videos. Off, nothing loads on
// scroll; the queue only fetches the window around the video playing as playback moves (loadPlaylistWindow).
scen("feed", "native_queue_fetch_on_scroll", (box, on) => {
  box.innerHTML = device("port", pageRows(top7("Queue", ["more"]) + `<div class="q7" style="display:grid;gap:4px;transition:transform .6s var(--ease)">${[1, 2, 3, 4].map(i => row7(i, "Queued video " + i)).join("")}</div>`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), q = dev.querySelector(".q7"); const W = dev.clientWidth, H = dev.clientHeight;
  at(250, () => fingerTo(f, W * .5, H * .75)); at(500, () => { fingerTo(f, W * .5, H * .3, 600); q.style.transform = "translateY(-40px)"; });
  at(1200, () => { f.classList.remove("show"); if (!on) return; q.insertAdjacentHTML("beforeend", `<div class="qsp7" style="position:relative;height:14px"><div class="spin7" style="position:absolute;inset:0;margin:auto"><i></i></div></div>`); later(() => { q.querySelector(".qsp7")?.remove(); q.insertAdjacentHTML("beforeend", [5, 6, 7].map(i => row7(i, "Up next " + (i - 4))).join("")); }, 500); });
  return "";
});
scen("feed", "restore_original_titles", (box, on) => {
  situation("A video with a translated title");
  box.innerHTML = device("port", pageRows(feed7(`${big7(3, "")}<div class="tt7 chg7" style="font-size:7px;font-weight:600;transition:opacity .25s">Ich habe eine winzige Hütte gebaut</div>${row7(4, "Nachtzug nach Bodø")}`)));
  const dev = box.querySelector(".dev"), t = dev.querySelector(".tt7");
  toast7(dev, on ? "The creator's original title" : "Auto-translated title (stock)", "84%");
  at(300, () => { if (!on) return; t.style.opacity = 0; later(() => { t.textContent = "I built a tiny cabin"; t.style.opacity = 1; }, 260); });
  return on ? "Titles show as the creator wrote them" : "Titles are auto-translated to your language (stock)";
});
hidePage("feed", "playlist_hide_removal_snackbar", "Removing a video from a playlist", () => top7("Road trip mix", ["search", "more"]) + row7(1, "Night train to Bodø") + row7(2, "Lo-fi beats") + `<div style="height:16px"></div>` + tgt7(`<div style="display:flex;justify-content:space-between;align-items:center;gap:4px;padding:3px 5px;border-radius:3px;background:#f1f1f1;color:#000;font-size:6px"><span style="min-width:0;overflow:hidden;text-overflow:ellipsis;white-space:nowrap">Removed from Road trip mix</span><b style="color:#065fd4;flex:none">UNDO</b></div>`), { hidden: "No “Removed” snackbar after each removal" });
for (const [k, where, text] of [["hide_aislist_blocklist_home", "Home feed", "AI-generated channel"], ["hide_aislist_blocklist_search", "Search results", "AI-generated channel"]])
  hidePage("feed", k, where, () => (/Search/.test(where) ? search7("history facts", "") : feed7("")) + row7(2, "Real video") + tgt7(row7(7, "10 CRAZY facts (AI voice)", "", text)) + row7(3, "Another real video"), { hidden: "Videos from channels on the AI slop list are removed" });
for (const [k, where] of [["hide_aislist_warnlist_home", "Home feed"], ["hide_aislist_warnlist_search", "Search results"]])
  hidePage("feed", k, where, () => (/Search/.test(where) ? search7("space news", "") : feed7("")) + row7(2, "Real video") + tgt7(row7(6, "Space news daily", "", "⚠ on the AI warn list")) + row7(3, "Another real video"), { hidden: "Videos from channels on the warn list are removed" });
// each place has its own filter bar: the comments' one sorts comments (CommentsFilter hides its chip_bar
// while the player is open), the others filter videos with that page's chips
const vids7 = row7(2, "Building a tiny cabin") + row7(4, "Night train to Bodø");
for (const [k, where, page, chips, body] of [
  ["hide_filter_bar_in_comments", "Comments", () => top7("Comments", ["sort", "close"]), ["Top", "Newest", "Timed"], cmt7(2, "Lovely build!") + cmt7(3, "Subscribed for part 2") + cmt7(4, "That view at 3:12")],
  ["hide_filter_bar_in_history", "Watch history", () => top7("History", ["search", "more"]), ["All", "Videos", "Shorts", "Podcasts", "Music"], vids7],
  ["hide_filter_bar_in_related_videos", "Up next", () => player7(3), ["All", "From Fjord & Timber", "Related", "Watched"], () => part7(PARTS.watch.related, `<div style="display:grid;gap:5px">${vids7}</div>`, false, true)],
  ["hide_filter_bar_in_search", "Search results", () => search7("cabin", ""), ["All", "Shorts", "Videos", "Unwatched", "Live"], vids7]])
  hidePage("feed", k, where, () => page() + tgt7(chips7(chips)) + (typeof body === "function" ? body() : body)); // (page: drawn when the story plays, so its bar follows the settings then)
// Keyword filter (KeywordContentFilter): each switch hides, in its own place, what matches a keyword of Keywords to
// hide: video titles and channel names, comment text and authors, post text (the section had no
// animations). Every story uses the first keyword typed there ("minecraft" while the list is empty), marked in the
// title, so the stories follow the list.
const KW_PHRASES = "morphe_hide_keyword_content_phrases";
const kwWords = (v = V(KW_PHRASES)) => String(v ?? "").split("\n").map(x => x.trim()).filter(Boolean);
const kwBare = w => w.replace(/^"(.*)"$/, "$1"), kwCap = w => w.charAt(0).toUpperCase() + w.slice(1);
const kwWord = () => kwBare(kwWords()[0] || "minecraft") || "minecraft";
const kwIn = w => `<span class="kw7" style="background:rgba(255,213,79,.3);border-radius:2px;padding:0 1px">${esc(w)}</span>`;
const kwPost = (i, name, text) => `<div style="display:grid;gap:3px;padding:4px;border-radius:4px;background:#1b1b1b"><div style="display:flex;gap:4px;align-items:center"><span style="width:11px;height:11px;border-radius:50%;background:${AV[i % AV.length]}"></span><b style="font-size:6.5px;flex:1">${name}</b>${ico7("more", 7)}</div><div style="font-size:6.5px;line-height:1.3">${text}</div></div>`;
const KW_PAGES = {
  home: w => feed7(big7(3, "Building a tiny cabin") + tgt7(row7(1, `${kwIn(kwCap(w))} speedrun in 10 minutes`)) + row7(2, "Night train to Bergen")),
  subscriptions: w => top7("Subscriptions") + `<div style="display:flex;gap:5px">${[0, 1, 2, 3, 4].map(i => `<span style="width:13px;height:13px;border-radius:50%;flex:none;background:${AV[i % AV.length]}"></span>`).join("")}</div>` + row7(3, "Building a tiny cabin") + tgt7(row7(1, `My first ${kwIn(w)} house`)) + row7(2, "Night train to Bergen"),
  search: w => search7("cabin", row7(3, "Building a tiny cabin") + tgt7(row7(1, `${kwIn(kwCap(w))} cabin tour`)) + row7(4, "A cabin in the snow")),
  comments: w => top7("Comments", ["sort", "close"]) + cmt7(2, "Lovely build!") + tgt7(cmt7(4, `Anyone here from ${kwIn(w)}?`)) + cmt7(3, "Subscribed for part 2"),
  // (the matching post first: a post is two lines tall, so a second one would reach the half phone's faded end)
  posts: w => top7("Posts") + tgt7(kwPost(3, "Pocket Science", `New ${kwIn(w)} video out tonight`)) + kwPost(0, "Fjord & Timber", "The roof is done! Next week: the wood stove."),
};
for (const [k, page] of Object.entries(KW_PAGES)) hidePage("feed", "hide_keyword_content_" + k, "", () => page(kwWord()));
// Keywords to hide: the Home feed with a video for each typed keyword (the first three); they go as the list
// changes. One phone that tells the list it holds now.
scen("feed", "hide_keyword_content_phrases", (box, v) => {
  const ws = kwWords(v).slice(0, 3).map(kwBare).filter(Boolean);
  const mine = ws.map((w, i) => tgt7(row7(i + 1, [`${kwIn(kwCap(w))} speedrun in 10 minutes`, `Best ${kwIn(w)} moments`, `Why ${kwIn(w)} is everywhere`][i])));
  box.innerHTML = device("port", pageRows(feed7(big7(3, "Building a tiny cabin") + (mine[0] || "") + row7(2, "Night train to Bergen") + (mine[1] || "") + row7(4, "A cabin in the snow") + (mine[2] || ""))));
  markGone(box.querySelectorAll(".tgt7"), true);
  return "";
});
// Match whole words (Morphe's own example): "ai" in quotes hides "How does AI work?" but no longer "What does fair
// use mean?", where the letters sit inside a word. Off (no quotes) both go.
scen("feed", "hide_keyword_content_about_whole_words", box => {
  const v = (i, t) => big7(i, t, "", "height:24px");
  const page = whole => pageRows(feed7(tgt7(v(1, `How does ${kwIn("AI")} work?`)) + (whole ? v(2, `Is f${kwIn("ai")}r use fair?`) : tgt7(v(2, `Is f${kwIn("ai")}r use fair?`))) + v(4, "A cabin in the snow")));
  box.innerHTML = duo7(page(false), page(true));
  markGone(box.querySelectorAll(".tgt7"), true);
  return "";
});

// Duration filter (VideoDurationFilter, Morphe 2.5; New tab batch 2c, from Morphe's code). The duration is the
// thumbnail's length badge ("45:41"); a video shorter than Minimum or longer than Maximum (minutes, 0 = none) is removed
// where its switch is on: Home (and the videos under a playing one), Search, Subscriptions. Live streams, Shorts, playlists
// and mixes have no duration and stay. With both at 0 nothing is hidden, so the switches' stories use 5 minutes as their
// example minimum then (as the keyword filter uses "minecraft" while its list is empty). When nearly every video would go,
// Morphe pauses the filter and says "Duration filter will hide all videos" (BufferPhraseFilter, onBroadFilterDetected).
const DUR_VIDS = [[3, "Building a tiny cabin", "12:07"], [1, "Quick knot tip", "0:48"], [4, "Night train to Bodø", "1:12:30"], [2, "Rain on a tin roof", "3:12"], [6, "Fjord timelapse", "LIVE"]];
const durSec = t => { const p = String(t).split(/[:.]/); return p.length < 2 || p.some(x => !/^\d+$/.test(x)) ? 0 : p.reduce((a, x) => a * 60 + +x, 0); };
const durOut = (sec, min, max) => sec > 0 && ((min > 0 && sec < min * 60) || (max > 0 && sec > max * 60)); // isOutsideRange
const durRange = () => { const min = +V("morphe_hide_videos_by_duration_minimum") || 0, max = +V("morphe_hide_videos_by_duration_maximum") || 0; return min <= 0 && max <= 0 ? [5, 0] : [min, max]; };
const durBadge = t => `<span style="position:absolute;right:1px;bottom:1px;padding:0 1.5px;border-radius:1.5px;background:${t === "LIVE" ? "#cc0000" : "rgba(0,0,0,.8)"};font-size:4.5px;line-height:1.3;font-weight:600">${t}</span>`;
// A live stream in these feeds follows Hide live streams, the related setting (New tab review: "livestreams here are to
// be affected by the livestream hide in home setting"). Its filter (LayoutComponentsFilter liveStream: a feed or search
// lockup with the LIVE badge icon) checks no page, so on it is gone from both phones in all three feeds
const liveGone = place => !!place && !!V("morphe_hide_live_streams");
const durRows = (min, max, place) => DUR_VIDS.filter(v => !(v[2] === "LIVE" && liveGone(place))).map(([i, t, d]) => { const r = row7(i, t, durBadge(d), d === "LIVE" ? "Fjord & Timber · watching now" : ""); return durOut(durSec(d), min, max) ? tgt7(r) : r; }).join("");
for (const [k, page] of Object.entries({
  home: rows => feed7(rows),
  search: rows => search7("cabin", rows),
  subscriptions: rows => top7("Subscriptions") + `<div style="display:flex;gap:5px">${[0, 1, 2, 3, 4].map(i => `<span style="width:13px;height:13px;border-radius:50%;flex:none;background:${AV[i % AV.length]}"></span>`).join("")}</div>` + rows,
})) hidePage("feed", "hide_videos_by_duration_" + k, "", () => page(durRows(...durRange(), k)));
// Minimum and Maximum: plain rows with no animation (New tab review: "no animation needed for this, skip")
def("feed", "list", "hide_videos_by_duration_minimum hide_videos_by_duration_maximum");

// View count filter (ViewCountFilter, Morphe 2.6; New tab batch 2f, from Morphe's code): the same three places as the
// duration filter, read from the video's shortened view count ("4.7M", rounded: 1.2K is 1200). A video with fewer views
// than Minimum or more than Maximum (0 = none) is removed where its switch is on; Shorts too; live streams show viewers,
// so they stay. Minimum's default is 1,000; with both at 0 nothing goes, so the stories use that 1,000 then.
const VIEW_VIDS = [[3, "Building a tiny cabin", 48000, "48K views"], [1, "First try at a knot", 312, "312 views"], [4, "Night train to Bodø", 4700000, "4.7M views"], [2, "Rain on a tin roof", 860, "860 views"], [6, "Fjord timelapse", 0, "1.2K watching"]];
const viewRange = () => { const min = +V("morphe_hide_videos_by_views_minimum") || 0, max = +V("morphe_hide_videos_by_views_maximum") || 0; return min <= 0 && max <= 0 ? [1000, 0] : [min, max]; };
const viewOut = (n, min, max) => n > 0 && ((min > 0 && n < min) || (max > 0 && n > max));
const viewRows = (min, max, place) => VIEW_VIDS.filter(v => !(!v[2] && liveGone(place))).map(([i, t, n, sub]) => { const r = row7(i, t, n ? "" : durBadge("LIVE"), "Fjord & Timber" + (n ? views7(sub, true) : " · " + sub)); return viewOut(n, min, max) ? tgt7(r) : r; }).join("");
for (const [k, page] of Object.entries({
  home: rows => feed7(rows),
  search: rows => search7("cabin", rows),
  subscriptions: rows => top7("Subscriptions") + `<div style="display:flex;gap:5px">${[0, 1, 2, 3, 4].map(i => `<span style="width:13px;height:13px;border-radius:50%;flex:none;background:${AV[i % AV.length]}"></span>`).join("")}</div>` + rows,
})) hidePage("feed", "hide_videos_by_views_" + k, "", () => page(viewRows(...viewRange(), k)));
// Minimum and Maximum: plain rows like the duration filter's
def("feed", "list", "hide_videos_by_views_minimum hide_videos_by_views_maximum");

// Return YouTube Username (ReturnYouTubeUsernamePatch, Morphe 2.6; New tab batch 2f, from Morphe's code): where YouTube
// shows only a channel's handle (a comment's author, the line under a video's title, a Short's channel, a feed card's
// first line), the handle is swapped for the channel's name, in the chosen format: the name, "name (@handle)" or
// "@handle (name)". The handle shows until the name is fetched. Drawn on a video's page with its comments.
const RYU = [["@fjordtimber", "Fjord & Timber"], ["@maya.builds", "Maya Builds"], ["@railnorth", "Rail North"]];
const ryuName = (h, n, on, fmt) => !on ? h : fmt === "CHANNEL_NAME_AND_HANDLE" ? `${n} (${h})` : fmt === "HANDLE_AND_CHANNEL_NAME" ? `${h} (${n})` : n;
function ryuPage7(box, on, fmt) {
  const nm = i => `<span class="${on ? "new7" : ""}">${esc(ryuName(...RYU[i], on, fmt))}</span>`;
  box.innerHTML = device("port", pageRows(player7(3) + `<b style="font-size:7px">Building a tiny cabin</b><div style="font-size:5.5px;color:#aaa">${nm(0)}${views7("48K views")}</div>`
    + top7("Comments", ["sort", "close"]) + cmt7(2, `<span style="font-size:5.5px;color:#aaa">${nm(1)} · 2h</span><br>Lovely build!`) + cmt7(4, `<span style="font-size:5.5px;color:#aaa">${nm(2)} · 5h</span><br>That view at 3:12`)));
  return "";
}
scen("comments", "return_youtube_username", (box, on) => ryuPage7(box, on, String(V("morphe_return_youtube_username_display_format") || "CHANNEL_NAME")));
scen("comments", "return_youtube_username_display_format", (box, v) => ryuPage7(box, true, String(v || "CHANNEL_NAME")));

// Comments (CommentsFilter, VideoActionButtonsFilter; New tab batch 2g, from Morphe's code)
// (the three chips a little smaller, so Topics fits the phone)
// Hide 'Topics': the Topics option of the comments' filter bar (CommentsElements.removeTopicsFilter) and the Topic
// comment previews in the carousel below the video (filterCarousel) go
hidePage("comments", "hide_comments_topics", "", () => `<style>.tch7 .pl7{font-size:5.3px!important;padding:2px 4px!important}</style>` + top7("Comments", ["sort", "close"]) + `` + part7(PARTS.comments.filter, `<div class="tch7" style="display:flex;gap:2px;overflow:hidden">${chip7("Top", true)}${chip7("Newest")}${tgt7(chip7("Topics"), 1)}</div>`, false, true) + cmt7(2, "Lovely build!") + cmt7(3, "Subscribed for part 2"));
// Hide disabled Comments button: the action bar's Comments button when it is disabled (a video that cannot have
// comments: BUTTON_STATE_DISABLED), drawn greyed; a working Comments button stays
hidePage("watch", "hide_disabled_comments_button", "", () => player7(3) + `<b style="font-size:7px">Building a tiny cabin</b>${acts7([["like", chip7(ico7("like", 6) + " 48K")], ["comment", tgt7(`<span style="opacity:.45">${chip7(ico7("comment", 6) + " Comments")}</span>`, 1)], ["share", chip7(ico7("share", 6) + " Share")], ["save", chip7(ico7("save", 6) + " Save")]], "comment")}` + next7(2, "Roof day!") + next7(4, "Night train to Bodø"));
// Disable collapsing of replies (CommentsElements.setRepliesCollapse / removeReplyShortening / removeRepliesPageCommands):
// tapping a comment with its replies open folds them away (or opens them on their own page); On, the tap does nothing
// and the replies stay below it, and a long reply is shown whole instead of cut to a few lines
scen("comments", "disable_comment_replies_collapse", (box, on) => {
  const reply = (i, t) => `<div style="margin-left:14px">${cmt7(i, t)}</div>`;
  box.innerHTML = device("port", pageRows(top7("Comments", ["sort", "close"]) + `<div class="rc7">${cmt7(2, "Lovely build! What wood is the roof?")}</div><div class="rp7" style="display:grid;gap:2px;transition:opacity .25s">${reply(5, "Spruce, from the valley")}${reply(1, on ? "Same here! We used spruce for ours last summer and it held up through two storms and a lot of snow" : "Same here! We used spruce for ours last summer and it…")}</div>` + cmt7(3, "Subscribed for part 2")));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  at(400, () => { const [x, y] = midOf(dev, dev.querySelector(".rc7")); fingerTo(f, x, y); });
  at(750, () => tapF(f));
  at(900, () => { f.classList.remove("show"); if (!on) { const r = dev.querySelector(".rp7"); r.style.opacity = "0"; later(() => { r.style.display = "none"; }, 260); } });
  return "";
});

// ---------- New tab batch 2g (from Morphe's code)
// Account switcher shortcut (NavigationBarPatch: YOU_BUTTON_ACCOUNT_SWITCHER sets a long press action on the You
// button, openAccountSwitcher). Stock, holding the You button does nothing; On, the account switcher opens.
scen("nav", "you_button_account_switcher", (box, on) => {
  const you = `<span class="yb7" style="display:grid">${ico7("you", 8)}</span>`;
  box.innerHTML = device("port", pageRows(feed7(`${big7(3, "Building a tiny cabin")}${row7(4, "Night train to Bodø")}`)) + nav7(["home", "shorts", "plus", "subs", you]));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  at(350, () => { const [x, y] = midOf(dev, dev.querySelector(".yb7")); holdAt(f, x, y); });
  at(1250, () => { f.classList.remove("hold", "show"); if (on) sheet7(dev, `<b style="font-size:7px">Accounts</b>` + `<div style="display:flex;gap:4px;align-items:center"><span style="width:11px;height:11px;border-radius:50%;background:${AV[1]};flex:none"></span><span style="flex:1">Kari N.</span>${ico7("check", 7)}</div><div style="display:flex;gap:4px;align-items:center"><span style="width:11px;height:11px;border-radius:50%;background:${AV[4]};flex:none"></span><span style="flex:1">Fjord & Timber</span></div>` + item7("plus", "Add account")); });
  return "";
});
// Show mark as watched in menus (MarkAsWatchedPatch.addFlyoutButton): a "Mark as watched" item in the menus of
// videos in the feeds (added among Morphe's items at the top); it adds the video to the watch history as if watched
// to the end, without playing it, and toasts "Marked as watched". Needs a signed-in account.
scen("feed", "mark_as_watched_flyout_button", (box, on) => {
  const prog = `<i class="wp7" style="position:absolute;left:0;bottom:0;height:2px;width:0;background:#ff0033;transition:width .5s var(--ease)"></i>`;
  box.innerHTML = device("port", pageRows(feed7(`${big7(3, "Tiny cabin build", prog, undefined, `<span class="mo7" style="margin:0 0 1px auto;display:grid">${ico7("more", 8)}</span>`)}${row7(4, "Night train to Bodø")}`)));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  at(300, () => fingerOn(dev, f, dev.querySelector(".mo7"))); at(650, () => tapF(f));
  at(900, () => { f.classList.remove("show"); sheet7(dev, sheetRows([...(on ? [["check", "Mark as watched"]] : []), ["clock", "Save to Watch later"], ["plist", "Save to playlist"], ["dl", "Download"], ["share", "Share"], ["close", "Not interested"]])); if (on) dev.querySelector(".sh7 > div").classList.add("new7"); });
  if (!on) return "";
  at(1700, () => fingerOn(dev, f, dev.querySelector(".sh7 > div"), .3)); at(2050, () => tapF(f));
  at(2300, () => { f.classList.remove("show"); pageTurn7(dev, () => dev.querySelectorAll(".sh7, .shs7").forEach(e => e.remove()), "fade"); dev.querySelector(".wp7").style.width = "100%"; toast7(dev, "Marked as watched"); }); // (the menu goes away, not cut)
  return "";
});
SCN_HOLD.morphe_mark_as_watched_flyout_button = 3000;
// Open post images in fullscreen (OpenPostImagesFullscreenPatch.onElementLoaded): stock, tapping the image of a post
// opens the posts feed, where the image must be tapped again to open it in fullscreen. On, the first tap opens it.
const POSTIMG7 = `<div style="display:flex;gap:4px;align-items:center"><span style="width:12px;height:12px;border-radius:50%;background:${AV[3]};flex:none"></span><b style="font-size:7px;flex:1">Pocket Science</b>${ico7("more", 8)}</div><div style="font-size:6.5px">Frost patterns this morning ❄️</div><div class="pi7" style="height:44px;border-radius:4px;background:${ART[0]}"></div>`;
scen("feed", "open_post_images_fullscreen", (box, on) => {
  box.innerHTML = device("port", pageRows(feed7(`${row7(4, "Night train to Bodø")}${part7(PARTS.feed.post, `<div style="display:grid;gap:5px">${POSTIMG7}</div>`, false, true)}`)));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  const full = () => dev.insertAdjacentHTML("beforeend", `<div style="position:absolute;inset:0;background:#000;display:grid;align-items:center;z-index:6;animation:ghostin .25s var(--ease)"><div style="height:64px;background:${ART[0]}"></div><span style="position:absolute;left:6px;top:6px;display:grid">${ico7("close", 8)}</span></div>`);
  at(350, () => fingerOn(dev, f, dev.querySelector(".pi7"))); at(700, () => tapF(f));
  if (on) { at(900, () => { f.classList.remove("show"); full(); }); return ""; }
  at(900, () => { f.classList.remove("show"); dev.insertAdjacentHTML("beforeend", `<div class="pp7" style="position:absolute;inset:0;z-index:5;animation:ghostin .25s var(--ease)">${pageRows(top7("Posts", ["search", "more"]) + POSTIMG7 + `<div style="font-size:6.5px;color:#aaa">View all posts</div>`)}</div>`); });
  at(1700, () => fingerOn(dev, f, dev.querySelector(".pp7 .pi7"))); at(2050, () => tapF(f));
  at(2250, () => { f.classList.remove("show"); full(); });
  return "";
});
SCN_HOLD.morphe_open_post_images_fullscreen = 3000;
// Show seek buttons in feeds (PlaybackInFeedsPatch.showSeekButtons: original || setting): a video playing in a feed
// shows its seek back / forward buttons only when YouTube's server enables them for the video; On, always.
// The video here is one YouTube sends without them.
scen("feed", "playback_in_feeds_seek_buttons", (box, on) => {
  const sk = (n, cls) => `<span class="${cls}" style="display:grid;place-items:center;width:13px;height:13px;border-radius:50%;background:rgba(0,0,0,.55)">${ico7(n, 8)}</span>`;
  const over = `<div style="position:absolute;inset:0;display:flex;align-items:center;justify-content:center;gap:22px">${on ? sk("seekb", "skb7") + sk("seekf", "skf7") : ""}</div><span class="tm7" style="position:absolute;right:3px;bottom:3px;padding:0 2px;border-radius:2px;background:rgba(0,0,0,.7);font-size:5.5px">0:12</span><i style="position:absolute;left:0;bottom:0;height:1.5px;width:6%;background:#ff0033" class="pb7"></i>`;
  box.innerHTML = device("port", pageRows(feed7(`${big7(3, "Building a tiny cabin", over, "height:52px")}${row7(4, "Night train to Bodø")}`)));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  if (!on) return "";
  at(500, () => fingerOn(dev, f, dev.querySelector(".skf7"))); at(850, () => tapF(f));
  at(1000, () => { f.classList.remove("show"); dev.querySelector(".tm7").textContent = "0:22"; dev.querySelector(".pb7").style.width = "11%"; });
  return "";
});
// Show full video title (RestoreOldVideoActionBarPatch.setVideoMetadata > showFullTitle): a long title below the
// player takes two lines instead of being cut to one.
scen("watch", "show_full_video_title", (box, on) => {
  const t = "I built a tiny cabin in the woods with only hand tools, from the first tree to the wood stove";
  box.innerHTML = device("port", pageRows(player7(3) + `<b style="font-size:7px;line-height:1.3;${on ? "display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden" : "white-space:nowrap;overflow:hidden;text-overflow:ellipsis"}">${t}</b><div style="font-size:5.5px;color:#aaa">Fjord & Timber${views7("1.2M views")}</div>` + next7(2, "Roof day!") + next7(4, "Night train to Bodø")));
  return "";
});
// Disable Home button feed refresh (DisableAutoFeedRefreshPatch.refreshFeedWithHomeButton): stock, the first tap of
// the Home button scrolls the Home feed to the top and the second refreshes it with new videos. On, the Home button
// only scrolls to the top.
SCN_HOLD.morphe_disable_home_button_feed_refresh = 3600;
scen("feed", "disable_home_button_feed_refresh", (box, on) => {
  const home = `<span class="hb7" style="display:grid">${ico7("home", 8)}</span>`;
  const vids = `${big7(3, "Building a tiny cabin")}${row7(4, "Night train to Bodø")}${row7(5, "Why ice is slippery")}${row7(2, "Lo-fi beats")}${row7(6, "Stove install, part 2")}${row7(7, "Top 10 axes")}`;
  box.innerHTML = device("port", pageRows(`<div class="fs7" style="display:grid;gap:5px;transform:translateY(-62px);transition:transform .5s var(--ease)">${feed7(`<div class="fd7" style="display:grid;gap:5px;transition:opacity .25s">${vids}</div>`)}</div>`) + nav7([home, "shorts", "plus", "subs", "you"]));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  at(350, () => { const [x, y] = midOf(dev, dev.querySelector(".hb7")); fingerTo(f, x, y); });
  at(650, () => tapF(f));
  at(750, () => { dev.querySelector(".fs7").style.transform = "none"; });
  at(1600, () => tapF(f));
  if (on) { at(1800, () => f.classList.remove("show")); return ""; }
  at(1750, () => { f.classList.remove("show"); dev.insertAdjacentHTML("beforeend", `<div class="spin7"><i></i></div>`); });
  at(2400, () => { const fd = dev.querySelector(".fd7"); fd.style.opacity = 0; later(() => { fd.innerHTML = `${big7(6, "Stove install, part 2")}${row7(0, "Shorts you missed")}${row7(1, "Live: northern lights")}${row7(7, "Top 10 axes")}`; fd.style.opacity = 1; dev.querySelector(".spin7")?.remove(); }, 260); });
  return "";
});
// Clean up titles (DeArrow TitleCleanup.cleanUpTitle, for videos without a DeArrow title): words in capitals go to
// normal case, emojis, fancy text and repeated marks are removed. The cleaned titles are Morphe's own output for
// these titles (TitleCleanup run on them).
const DA_TITLES = [["I BUILT A TINY HOUSE IN 24 HOURS!!! 🔥🔥", "I built a tiny house in 24 hours"], ["𝗧𝗵𝗲 𝗕𝗘𝗦𝗧 Ramen in Tokyo 😱😱", "The Best Ramen in Tokyo"], ["We Tried The NEW iPhone 17 Pro... (SHOCKING)", "We Tried The New iPhone 17 Pro... (Shocking)"]];
scen("dearrow", "dearrow_clean_up_titles", (box, on) => {
  box.innerHTML = device("port", pageRows(feed7(DA_TITLES.map(([raw, clean], i) => `<div style="display:grid;gap:2px"><div style="height:22px;border-radius:2px;background:${ART[(i + 2) % ART.length]}"></div><div class="dt7" data-c="${esc(clean)}" style="font-size:6.5px;line-height:1.3;display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden;transition:opacity .25s">${esc(raw)}</div></div>`).join(""))));
  const dev = box.querySelector(".dev");
  if (on) at(900, () => dev.querySelectorAll(".dt7").forEach(t => { t.style.opacity = 0; later(() => { t.textContent = t.dataset.c; t.style.opacity = 1; }, 260); }));
  return "";
});
SCN_HOLD.morphe_dearrow_clean_up_titles = 2400;

// Show unblurred thumbnails (DeArrowPatch.overrideImageURL, Morphe 2.6.0-dev.10): YouTube blurs a sensitive video's
// thumbnail with a blur radius in the image URL's options (DecodedThumbnailURL.isBlurred). When a page's thumbnails are
// replaced (DeArrow or still captures; the setting needs that, ReplacedThumbnailsAvailability), Morphe leaves a blurred one
// as YouTube sent it, so it stays blurred; with this on it is replaced like the others, so the new picture is not blurred.
// Both phones: search results, every other video's thumbnail is replaced (its clickbait words go); the blurred one stays
// blurred Off and is replaced with a clear picture On.
const UB_ROWS = [[3, "Night city in 4K", 0], [0, "Lake at dusk, uncut", 1], [4, "Cabin build, day 3", 0]];
const ubPic = (i, blur) => `<span class="ub7" style="position:absolute;inset:0;background:${ART[i]};${blur ? "filter:blur(2.2px) brightness(.85);transform:scale(1.15);" : ""}transition:opacity .35s"></span>`;
scen("dearrow", "dearrow_unblur_thumbnails", (box, on) => {
  const bait = `<b class="bt7" style="position:absolute;left:2px;top:1px;font:900 5px/1 Roboto,sans-serif;color:#ffeb3b;text-shadow:0 0 2px #e53935;transition:opacity .35s">WOW?!</b>`;
  const card = ([i, t, sens]) => `<div style="display:flex;gap:4px;align-items:center"><div class="ut7" data-sens="${sens}" style="width:38px;height:21px;border-radius:2px;flex:none;position:relative;overflow:hidden">${ubPic(i, sens)}${sens ? "" : bait}</div>`
    + `<div style="min-width:0;flex:1"><div style="font-size:6.5px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${t}</div><div style="font-size:5.5px;color:#aaa;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">Fjord & Timber</div></div></div>`;
  box.innerHTML = device("port", pageRows(search7("cabin by the lake", UB_ROWS.map(card).join(""))));
  const dev = box.querySelector(".dev");
  // the replaced thumbnails come in: the others on both phones, the blurred one only On
  at(700, () => dev.querySelectorAll(".ut7").forEach(t => {
    if (t.dataset.sens === "1" && !on) return;
    const i = UB_ROWS[[...dev.querySelectorAll(".ut7")].indexOf(t)][0];
    t.insertAdjacentHTML("beforeend", ubPic(i, false).replace("transition:", "opacity:0;transition:"));
    const n = t.lastElementChild; t.querySelector(".bt7")?.style.setProperty("opacity", "0");
    void n.offsetWidth; n.style.opacity = "1";
    if (t.dataset.sens === "1") flash7(t);
  }));
  return "";
});
SCN_HOLD.morphe_dearrow_unblur_thumbnails = 2200;

// Scrub thumbnails to preview (FeedThumbnailScrubPatch + FeedThumbnailStoryboard, Morphe 2.6.0-dev.10): hold a feed
// video's thumbnail (HOLD_TO_ARM_DELAY_MS, 220 ms) and drag sideways: the thumbnail shows the storyboard frame of the
// time under the finger (computeScrubFraction: the finger's place on the track), with a dark scrim at the top and the
// bottom, a pill at the top (play icon, the time in white, " / length" in grey) and a red track with a white-ringed
// thumb at the bottom. Slide up or down well outside the thumbnail: a dark veil, the pill says "Release to cancel" and
// the track turns grey; coming back resumes. Letting go opens the video at that time (openAtTimestamp). Off: the same
// hold and drag do nothing to the thumbnail.
const SCRUB_LEN = 760; // 12:40
const scrubTime = s => `${Math.floor(s / 60)}:${String(Math.floor(s % 60)).padStart(2, "0")}`;
// what the video shows along its length (the storyboard), one picture per eighth of it: the lake, a boat, the cabin, a
// campfire, the moon, northern lights
const SCRUB_PICS = (() => {
  const bg = (a, b) => `<defs><linearGradient id="g" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="${a}"/><stop offset="1" stop-color="${b}"/></linearGradient></defs><rect width="160" height="90" fill="url(#g)"/>`;
  const boat = svgArt(bg("#f7a35c", "#d4606a") + `<circle cx="118" cy="38" r="15" fill="#ffe9a8"/><rect y="52" width="160" height="38" fill="#2b6f8f"/><path d="M38 56 H98 L86 70 H50Z" fill="#7a3b2e"/><path d="M68 54 V16 L94 50Z" fill="#fff4e0"/>`);
  const cabin = svgArt(bg("#8fd0c4", "#dff0d0") + `<path d="M0 66 Q80 52 160 66 V90 H0Z" fill="#4f8a4c"/><path d="M50 42 L82 18 L114 42Z" fill="#5a2f26"/><rect x="57" y="42" width="50" height="30" fill="#a8643c"/><rect x="76" y="50" width="13" height="22" fill="#3d211a"/><path d="M14 72 L28 26 L42 72Z M122 72 L136 22 L150 72Z" fill="#1f5a45"/>`);
  const fire = svgArt(bg("#1a0f14", "#4a1d14") + `<circle cx="80" cy="54" r="40" fill="#ff7a2a" opacity=".28"/><path d="M80 12 Q112 46 98 68 H62 Q48 46 80 12Z" fill="#ff8a1f"/><path d="M80 36 Q96 56 89 68 H71 Q64 56 80 36Z" fill="#ffe07a"/><path d="M48 70 H112 V78 H48Z" fill="#6b3d25"/>`);
  const moon = svgArt(bg("#0a1230", "#27477f") + `<circle cx="80" cy="34" r="19" fill="#f4f1dc"/><path d="M0 66 L36 46 L70 64 L112 42 L160 66 V90 H0Z" fill="#0c1530"/>`);
  const lights = svgArt(bg("#06131f", "#0d3340") + `<path d="M0 20 Q40 2 74 24 T160 14 V44 Q116 34 78 54 T0 48Z" fill="#37e0a0" opacity=".75"/><path d="M0 50 Q46 34 92 56 T160 46 V60 Q110 54 80 68 T0 64Z" fill="#8a5cf0" opacity=".6"/><path d="M0 76 L40 64 L90 76 L130 62 L160 72 V90 H0Z" fill="#04090f"/>`);
  return [ART[0], ART[0], boat, cabin, fire, moon, lights, lights];
})();
const scrubPic = x => SCRUB_PICS[Math.min(SCRUB_PICS.length - 1, Math.floor(x * SCRUB_PICS.length))];
SCN_HOLD.morphe_feed_thumbnail_scrub = 5200;
// Scrubbing opens video (Morphe 2.9), off: the pill has no play icon, there is nothing to cancel and letting go only takes
// the preview off the thumbnail
const scrubOpens = () => !PREF.morphe_feed_thumbnail_scrub_open_on_release || !!V("morphe_feed_thumbnail_scrub_open_on_release");
// cancels: the way out and back is shown too
function scrubStory(box, on, opens, cancels) {
  const dur = `<span class="sd7" style="position:absolute;right:2px;bottom:2px;padding:0 2px;border-radius:1.5px;background:rgba(0,0,0,.8);font-size:5px;line-height:1.5">12:40</span>`;
  const ov = `<div class="so7" style="position:absolute;inset:0;opacity:0;transition:opacity .2s">
    <span class="sf7" style="position:absolute;inset:0;background:${ART[0]}"></span>
    <span style="position:absolute;left:0;right:0;top:0;height:30%;background:linear-gradient(rgba(0,0,0,.6),transparent)"></span>
    <span style="position:absolute;left:0;right:0;bottom:0;height:28%;background:linear-gradient(transparent,rgba(0,0,0,.7))"></span>
    <span class="sv7" style="position:absolute;inset:0;background:rgba(0,0,0,.5);opacity:0;transition:opacity .2s"></span>
    <span class="sp7" style="position:absolute;left:50%;top:3px;translate:-50% 0;height:9px;padding:0 4px;border-radius:5px;background:rgba(15,15,15,.85);box-shadow:inset 0 0 0 .5px rgba(255,255,255,.22);display:flex;align-items:center;gap:2px;font:600 5px/1 Roboto,sans-serif;white-space:nowrap"></span>
    <span class="st7" style="position:absolute;left:6px;right:6px;bottom:5px;height:1.4px;border-radius:1px;background:rgba(255,255,255,.35)"><i class="sr7" style="position:absolute;left:0;top:0;bottom:0;width:0;border-radius:1px;background:#f03"></i><i class="sk7" style="position:absolute;left:0;top:50%;width:4.4px;height:4.4px;margin:-2.2px 0 0 -2.2px;border-radius:50%;background:#f03;box-shadow:0 0 0 .8px #fff"></i></span></div>`;
  box.innerHTML = device("port", pageRows(feed7(`<div class="fd7" style="display:grid;gap:5px;transition:opacity .25s">${big7(0, "Lake at dusk, uncut", dur + ov, "height:45px;overflow:hidden")}${row7(4, "Night train to Bodø")}${row7(2, "Lo-fi beats")}</div>`)));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), th = dev.querySelector(".th7");
  const so = dev.querySelector(".so7"), sp = dev.querySelector(".sp7"), st = dev.querySelector(".st7"), sf = dev.querySelector(".sf7");
  let cancel = false, sec = 0, shown = "";
  const pill = () => { sp.innerHTML = cancel ? "Release to cancel" : `${opens ? ico7("play", 4.5) : ""}<span>${scrubTime(sec)}</span><span style="color:rgba(255,255,255,.72);font-weight:400">/ ${scrubTime(SCRUB_LEN)}</span>`; };
  // the thumb sits under the finger, the frame and time follow it
  const follow = () => {
    const fr = f.getBoundingClientRect(), tr = st.getBoundingClientRect();
    const x = Math.max(0, Math.min(1, (fr.left + fr.width / 2 - tr.left) / (tr.width || 1)));
    sec = Math.round(x * SCRUB_LEN);
    st.querySelector(".sr7").style.width = x * 100 + "%"; st.querySelector(".sk7").style.left = x * 100 + "%";
    const pic = scrubPic(x); if (pic !== shown) { shown = pic; sf.style.background = pic; }
    pill();
  };
  const setCancel = c => { cancel = c; so.querySelector(".sv7").style.opacity = c ? 1 : 0; st.querySelectorAll("i").forEach(e => { e.style.background = c ? "rgba(255,255,255,.55)" : "#f03"; }); pill(); };
  at(150, () => fingerOn(dev, f, th, .25, .55));
  at(450, () => f.classList.add("hold"));
  at(700, () => fingerOn(dev, f, th, .78, .55, 1700));
  if (on) {
    at(700, () => { follow(); so.style.opacity = 1; });
    for (let t = 760; t <= 2460; t += 60) at(t, follow);
    if (cancels) {
      // up, well above the thumbnail: cancel
      at(2650, () => fingerOn(dev, f, th, .95, -.62, 350));
      at(2950, () => setCancel(true));
      // back onto the thumbnail: the scrub goes on
      at(3450, () => fingerOn(dev, f, th, .7, .55, 350));
      at(3700, () => { setCancel(false); follow(); });
    }
    // let go: the video opens at that time
    const end = cancels ? 4000 : 2800;
    at(end, () => { f.classList.remove("hold", "show"); so.style.opacity = 0; });
    if (opens) at(end + 150, () => {
      const at0 = sec, pct = at0 / SCRUB_LEN * 100;
      dev.querySelector(".pg7").innerHTML = player7(3, `<span style="position:absolute;left:4px;bottom:5px;font-size:5px">${scrubTime(at0)} / ${scrubTime(SCRUB_LEN)}</span><span style="position:absolute;left:0;right:0;bottom:0;height:1.5px;background:rgba(255,255,255,.3)"><i style="position:absolute;left:0;top:0;bottom:0;width:${pct}%;background:#f03"></i></span>`).replace(`background:${ART[3]}`, `background:${shown}`)
        + `<b style="font-size:7px;line-height:1.25">Lake at dusk, uncut</b><div style="font-size:5.5px;color:#aaa">Fjord & Timber${views7("1.2M views")}</div>` + next7(4, "Night train to Bodø") + next7(2, "Lo-fi beats");
      dev.querySelector(".pg7").animate([{ opacity: 0 }, { opacity: 1 }], { duration: 250, easing: "ease-out" });
    });
    return "";
  }
  at(2500, () => f.classList.remove("hold", "show"));
  return "";
}
scen("feed", "feed_thumbnail_scrub", (box, on) => scrubStory(box, on, scrubOpens(), scrubOpens()));

// Expandable cards under videos (LayoutComponentsFilter, expandable_metadata / inline_expander): the cards
// that fold open under a video's title, such as the AI summary ("PAfeedback_genai") and the chapter or
// music card. Hide summary card only removes the summary; Hide all removes every one of them. A card that
// stays is tapped open, so it is clear what kind of card this is.
scen("watch", "hide_expandable_card", (box, v) => {
  situation("Under a video's title");
  const card = (cls, ic, head, body) => `<div class="${cls}" style="border-radius:4px;background:#272727;padding:3px 4px;font-size:6px;display:grid;gap:2px"><div style="display:flex;gap:3px;align-items:center">${ico7(ic, 7)}<span style="flex:1;min-width:0;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${head}</span>${ico7("expand", 7)}</div><div class="xb7" style="display:grid;grid-template-rows:0fr;transition:grid-template-rows .35s var(--ease)"><div style="overflow:hidden;color:#bbb;line-height:1.3">${body}</div></div></div>`;
  const sum = card("xs7", "spark", "Summary", "Kari builds a 12 m² cabin from reclaimed pine in two weeks."), chap = card("xc7", "list", "Chapter 2 · Raising the roof", "0:00 Clearing the site<br>4:12 Raising the roof<br>9:40 The wood stove");
  const hideSum = v === "HIDE_SUMMARY_ONLY" || v === "HIDE_ALL", hideAll = v === "HIDE_ALL";
  box.innerHTML = device("port", pageRows(player7(0) + `<div style="font-size:7px;font-weight:600;line-height:1.25">Building a tiny cabin in the Norwegian forest</div>` + (hideSum ? tgt7(sum) : sum) + (hideAll ? tgt7(chap) : chap) + next7(2, "Night train to Bodø")));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  markGone(dev.querySelectorAll(".tgt7"), true);
  const keep = hideAll ? null : dev.querySelector(hideSum ? ".xc7" : ".xs7");
  if (keep) {
    at(1300, () => fingerOn(dev, f, keep, .5, .3, 300)); at(1650, () => tapF(f));
    at(1850, () => { f.classList.remove("show"); keep.querySelector(".xb7").style.gridTemplateRows = "1fr"; });
  }
  return "";
});
// Community posts (LayoutComponentsFilter, Morphe 2.6 split it in three): a post in the Home feed (and the videos
// under a playing one), in the Subscriptions feed (and the You tab), and on a channel's page; a post's own page keeps it.
const post7 = (i, name, text) => tgt7(kwPost(i, name, text));
const subsTop7 = () => top7("Subscriptions") + `<div style="display:flex;gap:5px">${[0, 1, 2, 3, 4].map(i => `<span style="width:13px;height:13px;border-radius:50%;flex:none;background:${AV[i % AV.length]}"></span>`).join("")}</div>`;
const chanTop7 = (tabs = ["Home", "Videos", "Shorts", "Posts"]) => `<div style="display:flex;gap:5px;align-items:center"><span style="width:18px;height:18px;border-radius:50%;background:${AV[3]};flex:none"></span><div><b style="font-size:7.5px">Pocket Science</b><div style="font-size:5.5px;color:#aaa">@pocketscience · 412K subscribers</div></div></div>`
  + `<div style="display:flex;gap:7px;font-size:6px;color:#aaa;border-bottom:1px solid #333;padding-bottom:2px">${tabs.map((t, n) => `<span style="${n ? "" : "color:#fff;font-weight:600"}">${t}</span>`).join("")}</div>`;
hidePage("feed", "hide_community_posts_subscriptions", "", () => subsTop7() + row7(3, "Building a tiny cabin") + post7(3, "Pocket Science", "Next week: why ice is slippery. Guess below!") + row7(2, "Night train to Bergen"));
hidePage("feed", "hide_community_posts_channel", "", () => chanTop7() + row7(1, "Why is ice slippery?") + post7(3, "Pocket Science", "Poll: which experiment next? 🧪") + row7(4, "Rainbows in a glass"));
// Watched videos (WatchedVideoFilter, Morphe 2.6): a video whose red bar has reached Watched percentage (90 % by
// default) is removed on the pages switched on below Hide watched videos (Home, Subscriptions, Search results, Channel
// pages, Related videos below a playing one). The Unwatched videos toolbar button turns Hide watched videos on and off.
const WATCHED = [[3, "Building a tiny cabin", 100], [1, "Night train to Bodø", 35], [4, "Rain on a tin roof", 94], [2, "Fjord timelapse", 0], [6, "Knots every camper needs", 62]];
const prog7 = p => p ? `<span style="position:absolute;left:0;right:0;bottom:0;height:1.5px;background:rgba(255,255,255,.35)"></span><span style="position:absolute;left:0;bottom:0;height:1.5px;width:${p}%;background:#f03"></span>` : "";
const watchedPct = () => { const n = Number(V("morphe_watched_video_percentage")); return n > 0 ? n : 90; };
const watchedRows = (pct = watchedPct(), mark = true) => WATCHED.map(([i, t, p]) => { const r = row7(i, t, prog7(p)); return mark && p >= pct ? tgt7(r) : r; }).join("");
const WATCHED_PAGES = { home: rows => feed7(rows), subscriptions: rows => subsTop7() + rows, search: rows => search7("cabin", rows), channels: rows => chanTop7(["Home", "Videos", "Shorts"]) + rows,
  related: rows => player7(5) + `<b style="font-size:7px">Roof day!</b>` + rows };
for (const [k, page] of Object.entries(WATCHED_PAGES)) hidePage("feed", "unwatched_videos_" + k, "", () => page(watchedRows()));
hidePage("feed", "hide_watched_videos", "", () => feed7(watchedRows()));
// Watched percentage: one phone, the Home feed with Hide watched videos on; the videos watched at least that far are gone
scen("feed", "watched_video_percentage", (box, v) => {
  const pct = Number(v) > 0 ? Number(v) : 90;
  box.innerHTML = device("port", pageRows(feed7(WATCHED.map(([i, t, p]) => { const r = row7(i, t, prog7(p), `${p ? p + " % watched" : "Not watched"}`); return p >= pct ? tgt7(r) : r; }).join(""))));
  markGone(box.querySelectorAll(".tgt7"), true);
  return "";
});
// Show toolbar toggle (UnwatchedVideosButton): a funnel in the top bar, before the other buttons, dimmed while every video
// shows; a tap turns Hide watched videos on, the button lights up and the page refreshes without the watched videos
// (Dec 11, Max: "icon misaligned, mis spaced": the funnel was a 9 px outline in an 11 px box and the On bar closed its gaps
// to 3.5 px; now it is an 8 px icon like the others, in the same bar with the same gaps as every top bar, top7)
P.funnel = "M4.25 5.61C6.27 8.2 10 13 10 13v6c0 .55.45 1 1 1h2c.55 0 1-.45 1-1v-6s3.72-4.8 5.74-7.39A.998.998 0 0 0 18.95 4H5.04c-.83 0-1.3.95-.79 1.61z";
scen("feed", "unwatched_videos_button", (box, on) => {
  // (the word YouTube stays whole: both bars close their gaps to 3 px, the same on both phones)
  const bar = top7("YouTube", [...(on ? ["funnel"] : []), "cast", "bell", "search"]).replace("gap:5px", "gap:3px").replace("flex:1;white-space:nowrap;overflow:hidden;text-overflow:ellipsis", "flex:none;margin-right:auto;white-space:nowrap");
  box.innerHTML = device("port", pageRows(bar + chips7(["All", "Music", "Live", "Gaming"]) + watchedRows(watchedPct(), on)));
  if (!on) return "";
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), b = dev.querySelector(".ico");
  b.classList.add("fun7"); b.style.opacity = ".5"; b.style.transition = "opacity .25s";
  at(900, () => fingerOn(dev, f, b, .5, .5, 300)); at(1250, () => tapF(f));
  at(1350, () => { b.style.opacity = "1"; f.classList.remove("show"); });
  at(1500, () => dev.querySelectorAll(".tgt7").forEach(e => e.classList.add("mark7")));
  at(2100, () => dev.querySelectorAll(".tgt7").forEach(e => e.classList.add("gone7")));
  return "";
});
SCN_HOLD.morphe_unwatched_videos_button = 3600;
// Show playlist cleanup (PlaylistCleanupPatch): "Clean up playlist" in the ⋮ menu of a playlist of yours; it asks what to
// keep (here: the first 50 of Watch later's 5000 videos, Watch later stops taking videos at 5000) and removes the rest.
const wlPage7 = () => top7("Watch later", ["cast", "search", "more"]).replace(/(<svg[^>]*>(?:(?!<svg).)*<\/svg>)(<\/div>)$/, `<span class="pm7" style="display:grid">$1</span>$2`)
  + `<div style="font-size:5.5px;color:#aaa">5,000 videos · Private</div>` + row7(3, "Building a tiny cabin") + row7(4, "Night train to Bodø") + row7(1, "Why ice is slippery") + row7(2, "Rain on a tin roof");
scen("feed", "playlist_cleanup", (box, on) => {
  box.innerHTML = device("port", pageRows(wlPage7()));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), more = dev.querySelector(".pm7") || dev.querySelector(".ico");
  at(300, () => fingerOn(dev, f, more)); at(650, () => tapF(f));
  at(900, () => { f.classList.remove("show"); sheet7(dev, sheetRows([...(on ? [["list", "Clean up playlist"]] : []), ["pencil", "Edit"], ["share", "Share"], ["plist", "Sort"]])); if (on) dev.querySelector(".sh7 > div").classList.add("new7"); });
  if (!on) return "";
  at(1700, () => fingerOn(dev, f, dev.querySelector(".sh7 > div"), .3)); at(2050, () => tapF(f));
  at(2250, () => {
    f.classList.remove("show"); dev.querySelectorAll(".sh7, .shs7").forEach(e => e.remove());
    const opt = (t, on) => `<div style="display:flex;gap:3px;align-items:center"><span style="width:6px;height:6px;border-radius:50%;flex:none;box-sizing:border-box;border:1.2px solid ${on ? "#3ea6ff" : "#888"};background:${on ? "radial-gradient(#3ea6ff 40%, transparent 45%)" : "none"}"></span><span>${t}</span></div>`;
    dev.insertAdjacentHTML("beforeend", `<div class="pc8" style="${DLG7_BOX};top:14%"><b style="font-size:7px">Clean up playlist</b><span style="color:#aaa">Watch later has 5000 videos.</span>${opt("Keep the first videos, remove the rest", true)}<span style="padding-left:9px;color:#aaa">Number of videos to keep: <b style="color:#fff">50</b></span>${opt("Remove watched videos", false)}${opt("Remove all videos", false)}<span class="pv8" style="color:#3ea6ff">Removes 4950 of 5000 videos</span><span style="justify-self:end;display:flex;gap:8px"><span style="color:#aaa">Cancel</span><b class="rm8" style="color:#3ea6ff">Remove</b></span></div>`);
  });
  return "";
});
SCN_HOLD.morphe_playlist_cleanup = 3800;
// 'View channel' (the You tab's header, LayoutComponentsFilter.hidePageHeaderButtons), 'Visit channel' and 'Visit Community'
// (the header shown when a channel of the subscribed channels bar is picked, hideSubscriptionsHeaderButtons): the hidden
// button is taken out of the header's data, so the other buttons take its room.
// (the words stay inside the button, on a second line when they need it: "Visit Community" ran out of its half of the
// row, Max, Dec 10)
const hdrBtn7 = (t, k) => `<span class="${k === 1 ? "tgt7 " : ""}hb7" style="flex:1 1 0;min-width:0;display:grid;place-items:center;text-align:center;padding:2px 3px;border-radius:6px;background:#272727;font-size:5.5px;line-height:1.15;overflow-wrap:break-word">${t}</span>`;
hidePage("feed", "hide_view_channel_button", "", () => top7("You", ["cast", "search", "yougear"]) + `<div style="display:flex;gap:5px;align-items:center"><span style="width:18px;height:18px;border-radius:50%;background:${AV[1]};flex:none"></span><div><b style="font-size:7.5px">Kari N.</b><div style="font-size:5.5px;color:#aaa">@kari</div></div></div>`
  + `<div style="display:flex;gap:4px">${hdrBtn7("Switch account", 0)}${hdrBtn7("View channel", 1)}</div>` + row7(3, "History: Building a tiny cabin") + row7(4, "History: Night train to Bodø"));
const subsPick7 = (hide) => subsTop7().replace(`background:${AV[1]}`, `background:${AV[1]};box-shadow:0 0 0 1.5px #fff`) + `<div style="display:flex;gap:4px">${hdrBtn7("Visit channel", hide === "channel" ? 1 : 0)}${hdrBtn7("Visit Community", hide === "community" ? 1 : 0)}</div>` + row7(1, "Rainbows in a glass") + row7(4, "Why ice is slippery");
hidePage("feed", "hide_visit_channel_button", "", () => subsPick7("channel"));
hidePage("feed", "hide_visit_community_button", "", () => subsPick7("community"));
// Disable post history (DisablePostHistoryPatch): YouTube adds the community posts you see or open to your history from
// the app's log events; on, those events go without your account, so History's Posts tab stays without them.
scen("feed", "disable_post_history", (box, on) => {
  box.innerHTML = device("port", pageRows(feed7(row7(3, "Building a tiny cabin") + part7(PARTS.feed.post, kwPost(3, "Pocket Science", "Next week: why ice is slippery. Guess below!"), false, true) + row7(2, "Night train to Bergen"))));
  const dev = box.querySelector(".dev");
  at(1200, () => pageTurn7(dev, () => { dev.querySelector(".pg7").outerHTML = pageRows(top7("History", ["search", "more"]) + chips7(["All", "Videos", "Shorts", "Posts"]).replace(">Posts<", ' style="background:#f1f1f1;color:#0f0f0f">Posts<') + (on ? `<div style="text-align:center;color:#aaa;font-size:6px;padding:10px 0">${ico7("clock", 12)}</div>` : `<div class="new7">${kwPost(3, "Pocket Science", "Next week: why ice is slippery. Guess below!")}</div>`)); }, "fade"));
  return "";
});
SCN_HOLD.morphe_disable_post_history = 3200;
// Daily video limit (DailyLimitManager + DailyLimitFeedBlocker): each new video opened counts; once Maximum videos per day
// is reached the Home and Subscriptions feeds are emptied down to their top bar, with "Daily video limit reached (5 / 5)".
const limitText = max => `<div class="new7" style="position:absolute;left:8%;right:8%;top:42%;text-align:center;font-size:6.5px;color:#ddd;z-index:3">Daily video limit reached (${max} / ${max})</div>`;
// (Maximum videos per day: any whole number, 0 included; DailyLimitManager.getMaxVideos takes a negative one as 0)
const dailyMax = v => String(v ?? "").trim() !== "" && Number.isFinite(+v) ? Math.max(0, Math.trunc(+v)) : 5;
function dailyLimit7(box, limit, max) {
  box.innerHTML = device("port", pageRows(feed7(`<div class="dv8">${big7(3, "Building a tiny cabin")}</div>` + row7(4, "Night train to Bodø") + row7(1, "Why ice is slippery"))));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  // a maximum of 0 is reached before any video is opened (DailyLimitManager.isLimitReached: count >= max)
  if (limit && !max) { dev.querySelectorAll(".pg7 > *").forEach((e, i) => { if (i > 0) e.style.opacity = 0; }); dev.insertAdjacentHTML("beforeend", limitText(0)); return ""; }
  at(400, () => fingerOn(dev, f, dev.querySelector(".dv8 .th7"))); at(750, () => tapF(f));
  at(900, () => { f.classList.remove("show"); dev.insertAdjacentHTML("beforeend", `<div class="wp8" style="position:absolute;inset:0;background:#0f0f0f;z-index:4;animation:sheetup .3s var(--ease)">${pageRows(player7(3) + `<div style="font-size:7px;font-weight:600">Building a tiny cabin</div>` + next7(4, "Night train to Bodø"))}</div>`); });
  at(2100, () => {
    const w = dev.querySelector(".wp8"); w.style.transition = "transform .3s var(--ease)"; w.style.transform = "translateY(100%)";
    if (limit) { dev.querySelectorAll(".pg7 > *").forEach((e, i) => { if (i > 0) { e.style.transition = "opacity .3s"; e.style.opacity = 0; } }); } // (faded, never cut: the engine's film check)
  });
  if (limit) at(2150, () => dev.insertAdjacentHTML("beforeend", limitText(max)));
  return "";
}
SCN_HOLD.morphe_daily_video_limit_enabled = SCN_HOLD.morphe_daily_video_limit_max = 3600;
// Show 'All messages' (CommentsFilter, Morphe 2.6): live chat opens on YouTube's 'Top messages', which leaves out messages it
// takes for spam or repeats; on, it opens on 'All messages' (Live chat), every message as it comes.
const LC_ALL = [[1, "ola", "wow!!", 1], [4, "liv", "first", 0], [2, "mia", "green!", 1], [5, "bo", "hi from Oslo", 0], [3, "ken", "😍", 1], [6, "sam", "!!!!", 0], [1, "ola", "so calm", 1], [2, "jo", "hello chat", 0]];
scen("comments", "show_live_chat_all_messages", (box, on) => {
  const head = `<div style="display:flex;align-items:center;gap:3px;height:11px"><b class="lch8${on ? " new7" : ""}" style="font-size:7px;flex:1">${on ? "Live chat" : "Top chat"} ▾</b>${ico7("more", 7)}${ico7("close", 7)}</div>`;
  box.innerHTML = device("port", pageRows(player7(5, `<span style="position:absolute;left:3px;top:3px;background:#cc0000;font-size:5px;font-weight:700;padding:0 3px;border-radius:2px">LIVE</span>`) + head + `<div class="lcl8" style="display:grid;gap:2px;align-content:end;height:62px;overflow:hidden"></div>`));
  const dev = box.querySelector(".dev"), list = dev.querySelector(".lcl8"), msgs = LC_ALL.filter(m => on || m[3]);
  msgs.forEach((m, i) => at(300 + i * (on ? 330 : 660), () => list.insertAdjacentHTML("beforeend", chat7([m]))));
  return "";
});
SCN_HOLD.morphe_show_live_chat_all_messages = 3400;
scen("feed", "daily_video_limit_enabled", (box, on) => dailyLimit7(box, !!on, dailyMax(V("morphe_daily_video_limit_max"))));
scen("feed", "daily_video_limit_max", (box, v) => dailyLimit7(box, true, dailyMax(v)));
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { SCRUB_PICS, UB_ROWS, kwCap, kwIn, kwWords, menuFocus, menuMarks, scrubStory, ubPic, wholeHit, youFilter };
expose({
  CAROUSEL: () => CAROUSEL,
  DA_TITLES: () => DA_TITLES,
  DUR_VIDS: () => DUR_VIDS,
  FLYOUT_EX: () => FLYOUT_EX,
  FLYOUT_MENU: () => FLYOUT_MENU,
  KW_PAGES: () => KW_PAGES,
  KW_PHRASES: () => KW_PHRASES,
  LC_ALL: () => LC_ALL,
  POSTIMG7: () => POSTIMG7,
  RYU: () => RYU,
  SCRUB_LEN: () => SCRUB_LEN,
  SCRUB_PICS: () => SCRUB_PICS,
  UB_ROWS: () => UB_ROWS,
  VIEW_VIDS: () => VIEW_VIDS,
  WATCHED: () => WATCHED,
  WATCHED_PAGES: () => WATCHED_PAGES,
  YOU_MENU: () => YOU_MENU,
  YOU_MENU_25: () => YOU_MENU_25,
  carouselNames: () => carouselNames,
  carouselScen: () => carouselScen,
  chanTop7: () => chanTop7,
  dailyLimit7: () => dailyLimit7,
  dailyMax: () => dailyMax,
  durBadge: () => durBadge,
  durOut: () => durOut,
  durRange: () => durRange,
  durRows: () => durRows,
  durSec: () => durSec,
  flyNames: () => flyNames,
  flyoutScen: () => flyoutScen,
  hdrBtn7: () => hdrBtn7,
  kwBare: () => kwBare,
  kwCap: () => kwCap,
  kwIn: () => kwIn,
  kwPost: () => kwPost,
  kwWord: () => kwWord,
  kwWords: () => kwWords,
  limitText: () => limitText,
  liveGone: () => liveGone,
  menuFocus: () => menuFocus,
  menuMarks: () => menuMarks,
  nameHit: () => nameHit,
  opener: () => opener,
  pageHit: () => pageHit,
  post7: () => post7,
  prog7: () => prog7,
  ptOf: () => ptOf,
  rowMid: () => rowMid,
  ryuName: () => ryuName,
  ryuPage7: () => ryuPage7,
  scrubOpens: () => scrubOpens,
  scrubPic: () => scrubPic,
  scrubStory: () => scrubStory,
  scrubTime: () => scrubTime,
  subsPick7: () => subsPick7,
  subsTop7: () => subsTop7,
  ubPic: () => ubPic,
  vids7: () => vids7,
  viewOut: () => viewOut,
  viewRange: () => viewRange,
  viewRows: () => viewRows,
  watchedPct: () => watchedPct,
  watchedRows: () => watchedRows,
  wholeHit: () => wholeHit,
  wlPage7: () => wlPage7,
  youFilter: () => youFilter,
  youMenuScen: () => youMenuScen,
  youNames: () => youNames,
});
