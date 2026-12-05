"use strict";
// Stories: flying comments (Niconico comments).
import "./members.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { ART, slid, V } from "../core.js";
import { SCN_HOLD, scen, device, playerArea, MOVE_MS, scSide, later, at } from "./kit.js";
import { turn } from "./fullscreen.js";
import { DUO_OTHER, DUO_UNIT, scLive } from "./section-order.js";
import { pageRows, cmt7, toast7 } from "../demos/more.js";
import { ico7, row7, feed7 } from "./kit-more.js";

// ---------- Flying comments (Niconico comments), the settings under it that change when or how comments fly.
// Read from NiconicoCommentsController / YouTubeChatSource / NiconicoCommentsOverlayView (Max, Nov 24: each of
// these gets its own animation; the others under it, such as Max refresh rate, can't be drawn and don't flash).
const NICO7 = ["8888888", "the stove!!", "cosy", "wow", "need this cabin", "lol", "草"];
// The size, pace, area and opacity every flying-comment story draws with, read from the settings (Max, Nov 25:
// the stories ignored the Display area slider). NiconicoCommentsController: in portrait, with "Separate
// settings for portrait" on, the portrait font size, travel duration and display area are used instead.
// 20 sp is 6 px in a story phone and a 7 s flight is 2.4 s, the pace the stories were drawn at.
function nicoCfg(portrait, over = {}, force) {
  const P = force || portrait && V("morphe_niconico_comments_portrait") && V("morphe_niconico_comments_separate_portrait");
  const g = k => { const key = "morphe_niconico_comments_" + (P ? "portrait_" : "") + k; return slid(key, over[k] ?? V(key)); };
  return { fs: 6 * g("font_size") / 20, ms: Math.round(2400 * g("travel_duration") / 7), area: g("display_area"), op: slid("morphe_niconico_comments_opacity") / 100 };
}
// the layer comments fly in: the top part of the video the display area allows (dashed when it is not all of it)
const naLayer = (c = nicoCfg(false), css = "") => `<div class="na7" data-fs="${c.fs}" data-ms="${c.ms}" style="position:absolute;left:0;right:0;top:0;height:${c.area}%;overflow:hidden;opacity:${c.op};${c.area < 100 ? "outline:1px dashed rgba(255,255,255,.3);outline-offset:-1px;" : ""}${css}"></div>`;
// after a turn, the layer takes the other orientation's values
function naApply(dev, c) { const a = dev.querySelector(".na7"); if (!a) return; a.dataset.fs = c.fs; a.dataset.ms = c.ms; a.style.height = c.area + "%"; a.style.outline = c.area < 100 ? "1px dashed rgba(255,255,255,.3)" : ""; }
// how many lanes of comments fit the layer
const naLanes = (area, fs) => Math.max(1, Math.floor((area.clientHeight - 2) / (fs * 1.25)));
// one comment flies right to left across the area (.na7), in a lane (taken modulo the lanes that fit), at the
// layer's size and pace unless the story gives its own (o.k scales them, for a small window)
function nico7(area, text, lane, o = {}) {
  if (!area || !area.isConnected) return null;
  const k = o.k || 1, fs = o.fs || (Number(area.dataset.fs) || 6) * k, e = document.createElement("span");
  e.className = "nc7"; e.textContent = text;
  e.style.cssText = `position:absolute;left:100%;top:${2 + (lane % naLanes(area, fs)) * fs * 1.25}px;white-space:nowrap;font-size:${fs}px;font-weight:700;color:${o.color || "#fff"};text-shadow:0 0 2px #000,0 0 2px #000;${o.css || ""}`;
  area.appendChild(e);
  const w = area.clientWidth + e.offsetWidth + 4;
  const a = e.animate([{ transform: "translateX(0)" }, { transform: `translateX(-${w}px)` }], { duration: o.ms || (Number(area.dataset.ms) || 2400) * (o.k ? .8 : 1), easing: "linear" });
  a.onfinish = () => e.remove();
  if (o.elapsed) a.currentTime = o.elapsed; // a comment already on its way (nicoFlow: a slider moved)
  return e;
}
// The stream of a slider's story, kept going while the slider moves (Max, Dec 1: Max comment length and the three
// portrait sliders started their comments over at every step). Comment i starts `gap` ms after the one before, on
// one clock per side that a slider step keeps: a redraw puts the comments already on their way back where they
// are now (at the new size, pace and area) and only starts the ones still to come. each(e, text, i) dresses one.
const nicoFlows = {};
function nicoFlow(dev, list, key, { from = 60, gap = 300, lanes = 3 } = {}, each) {
  const id = key + "|" + (scSide ? scSide.i : 0), now = performance.now();
  if (!scLive || !nicoFlows[id]) nicoFlows[id] = { t0: now + from };
  const t0 = nicoFlows[id].t0, area = () => dev.querySelector(".na7"), fly = Number(area()?.dataset.ms) || 2400, period = list.length * gap + fly;
  list.forEach((t, i) => {
    // the stream goes round while the slider is used: a comment whose flight is over comes again on its next round,
    // so a wheel taken again later still has comments flying (Max, Dec 1: once they had all gone, the next turn of
    // the wheel had nothing to change)
    let start = t0 + i * gap; if (scLive && now - start >= fly) start += Math.ceil((now - start - fly) / period) * period;
    const wait = start - now, go = elapsed => { const a = area(); if (!a) return; const ms = Number(a.dataset.ms) || 2400; if (elapsed >= ms) return; const e = nico7(a, t, i % lanes, { elapsed }); if (e && each) each(e, t, i, elapsed); };
    if (wait > 0) later(() => go(0), wait); else go(-wait);
  });
}
// a stream of comments, one every `gap` ms from `from`, lanes taken in turn
function nicoRun(dev, list, { from = 250, gap = 330, lanes = 3, fs, ms, k, area = ".na7" } = {}) {
  list.forEach((t, i) => at(from + i * gap, () => nico7(dev.querySelector(area), t, i % lanes, { fs, ms, k })));
}
// the video's corner badge, readable on any picture: a near-opaque fill, a thin light rim and a shadow (Max, Dec 2: On
// Premieres and On ended Premieres, the badge was hard to see on the evening sky)
// (readable: Max, round 7.5, "make also the Premiered 2 days ago larger. remember readability is important for users";
// the flying comments are the showcase, the badge is what a user reads)
const badge7n = (t, bg) => `<span class="nb7" style="position:absolute;left:6px;top:6px;z-index:2;padding:2.5px 6px;border-radius:4px;background:${bg};box-shadow:0 0 0 .6px rgba(255,255,255,.55),0 1px 3px rgba(0,0,0,.6);color:#fff;font-size:9.5px;font-weight:700;letter-spacing:.2px">${t}</span>`;
// YouTubeChatSource: a video's kind decides whether its chat flies (live stream, Premiere playing, ended Premiere)
for (const [key, badge, bg, on1, off1] of [
  ["niconico_comments_live_streams", "● LIVE", "#cc0000", "The live chat flies across the video", "No flying comments on live streams"],
  ["niconico_comments_live_premieres", "PREMIERE", "#0f0f0f", "The Premiere's chat flies across the video", "No flying comments while a Premiere plays"],
  ["niconico_comments_ended_premieres", "Premiered 2 days ago", "rgba(10,10,10,.92)", "Its chat replay flies across the video", "No flying comments on ended Premieres"]]) {
  scen("danmaku", key, (box, on) => {
    box.innerHTML = device("land", `<div style="position:absolute;inset:0;background:${ART[3]}"></div>${badge7n(badge, bg)}${naLayer()}`);
    const dev = box.querySelector(".dev");
    if (on) nicoRun(dev, NICO7); else at(300, () => toast7(dev, "No flying comments", "80%"));
    return on ? on1 : off1;
  });
}
// CommentSchedule.place (setHideCrowdedComments): a new comment takes a free lane; with every lane taken it is
// drawn over the lane whose comment has moved the farthest (Off), or not drawn at all (On). Every comment crosses
// in the same time, so a long one moves faster and runs into the short one ahead of it in its lane: the lanes fill
// with short comments, then two long ones come while all are taken; Off, they are drawn over the short ones and the
// two texts cross; On, they never appear (Max, Dec 1: drawn large, no faint ghosts; Dec 2: refined so the overlap
// itself is seen, and the message sits under the phone).
scen("danmaku", "niconico_comments_hide_crowded", (box, on) => {
  box.innerHTML = device("land", `<div style="position:absolute;inset:0;background:${ART[3]}"></div>${naLayer()}`);
  const dev = box.querySelector(".dev"), area = () => dev.querySelector(".na7"), fs = 13, n = Math.min(4, naLanes(area(), fs)), ms = 2600;
  const fill = ["lol", "wow", "8888", "cosy", "nice"], late = ["the coziest cabin I have ever seen!!", "草草草草草草草草草草草草"];
  // every lane taken, one after the other
  for (let i = 0; i < n; i++) at(200 + i * 70, () => nico7(area(), fill[i % fill.length], i, { fs, ms }));
  // two long ones while all lanes are still taken: Off, over the two lanes that started first, overtaking them
  late.forEach((t, i) => at(200 + n * 70 + 120 + i * 90, () => { if (!on) nico7(area(), t, i, { fs, ms, color: "#ffe066" }); }));
  at(1500, () => toast7(dev, on ? "2 comments not shown" : "2 comments drawn over others", "80%"));
  return "";
});
// NiconicoCommentsController: a comment longer than the limit is never shown (100 is "no limit")
scen("danmaku", "niconico_comments_max_length", (box, v) => {
  const max = Number(v) || 100, none = max >= 100;
  box.innerHTML = device("land", `<div style="position:absolute;inset:0;background:${ART[3]}"></div>${naLayer()}`);
  const dev = box.querySelector(".dev"), long = "the most relaxing cabin build I have seen in my whole life";
  // the long comment is struck out and fades where it is; past its fade, a redraw leaves it out
  nicoFlow(dev, ["cosy", long, "wow", "8888888"], "morphe_niconico_comments_max_length", { gap: 380 }, (e, t, i, el) => {
    if (t !== long || none) return;
    e.style.textDecoration = "line-through"; e.style.color = "#ff6b6b";
    if (el > 750) e.remove(); else e.animate([{ opacity: 1 }, { opacity: 0 }], { duration: 500, delay: Math.max(0, 250 - el), fill: "forwards" });
  });
  if (!scLive) at(1500, () => toast7(dev, none ? "Every comment flies" : `1 comment over ${max} characters hidden`, "72%"));
  else toast7(dev, none ? "Every comment flies" : `1 comment over ${max} characters hidden`, "72%");
  return none ? "Comments of any length fly" : `Comments over ${max} characters are hidden`;
});
// NiconicoCommentsController: in picture-in-picture the comments are drawn scaled down to fit the window
scen("danmaku", "niconico_comments_pip", (box, on) => {
  box.innerHTML = device("port", pageRows(feed7(row7(2, "Night train to Bodø") + row7(4, "Lo-fi beats") + row7(5, "Aurora timelapse"))) + `<div style="position:absolute;right:4px;bottom:22px;width:52px;height:30px;border-radius:3px;overflow:hidden;background:${ART[3]};box-shadow:0 2px 6px rgba(0,0,0,.6);z-index:3">${naLayer()}</div>`);
  const dev = box.querySelector(".dev");
  if (on) nicoRun(dev, NICO7.slice(0, 5), { k: .6, lanes: 4 }); else at(400, () => toast7(dev, "No comments", "40%")); // (the small window: two words fit its pill)
  return ""; // no sentences under a redrawn animation (Max, Nov 25, permanent)
});
// NiconicoCommentsController.shouldShow: in portrait only with "Show in portrait"; in landscape always
scen("danmaku", "niconico_comments_portrait", (box, on) => {
  box.innerHTML = device("land", playerArea(3, naLayer()));
  const dev = box.querySelector(".dev");
  nicoRun(dev, NICO7.slice(0, 3), { gap: 300 });
  at(1300, () => turn(dev, "port", () => naApply(dev, nicoCfg(true))));
  if (on) nicoRun(dev, NICO7.slice(3), { from: 2000, gap: 300, k: .75 });
  else at(2000, () => toast7(dev, "Only in landscape", "60%"));
  return on ? "Comments keep flying in portrait" : "Comments stop when the phone is upright";
});
// NiconicoCommentsController.usesPortraitSettings: portrait uses its own font size, travel duration and
// display area (the "in portrait" settings) instead of the landscape ones. The turn is 20% quicker than the
// others (Max, Nov 25).
scen("danmaku", "niconico_comments_separate_portrait", (box, on) => {
  box.innerHTML = device("land", playerArea(3, naLayer()));
  const dev = box.querySelector(".dev"), L = nicoCfg(false), P0 = nicoCfg(true, {}, true);
  // the same values in portrait: an example of a smaller portrait size, so the two sides differ
  const P = on ? { ...P0, fs: P0.fs === L.fs ? L.fs * .6 : P0.fs } : L, sp = c => Math.round(c.fs * 20 / 6);
  nicoRun(dev, NICO7.slice(0, 3), { gap: 300 });
  at(1300, () => turn(dev, "port", () => naApply(dev, P), MOVE_MS * .8));
  // the landscape size in the small portrait player reads as big; its own size fits it
  nicoRun(dev, NICO7.slice(3), { from: 1900, gap: 320, lanes: 2 });
  at(2200, () => toast7(dev, on ? `Own ${sp(P)} sp` : `Same ${sp(L)} sp`, "78%"));
  return ""; // no sentences under a redrawn animation (Max, Nov 25, permanent)
});
SCN_HOLD.morphe_niconico_comments_portrait = SCN_HOLD.morphe_niconico_comments_separate_portrait = 3800;
// The three "in portrait" sliders (Max, Nov 25: they did nothing): the upright player with comments flying at
// the slider's value, the other portrait values as set
for (const [k, other, unit] of [["portrait_font_size", 12, " sp"], ["portrait_travel_duration", 4, " s"], ["portrait_display_area", 50, "%"]]) {
  const key = "morphe_niconico_comments_" + k;
  DUO_OTHER[key] = other; DUO_UNIT[key] = unit;
  scen("danmaku", "niconico_comments_" + k, (box, v) => {
    box.innerHTML = device("port", playerArea(3, naLayer(nicoCfg(true, { [k.slice(9)]: v }, true))));
    nicoFlow(box.querySelector(".dev"), NICO7, key, { gap: 300 });
    return "";
  });
}
// YouTubeChatSource: on a video without a chat, top comments with a time in them (1:23) fly at that time. Several
// timed comments, each flying as the clock reaches its time (Max's review, Dec 2: one comment flying was hardly
// different from the Off side)
const TIMED7 = [[21, "the roof goes on"], [22, "so cosy"], [23, "the stove is lit!"]];
scen("danmaku", "niconico_comments_timed_comments", (box, on) => {
  box.innerHTML = device("port", playerArea(3, naLayer(nicoCfg(true)) + `<b class="tc7" style="position:absolute;left:4px;bottom:3px;font-size:5.5px;text-shadow:0 0 2px #000">1:20</b>`));
  const dev = box.querySelector(".dev"), below = dev.querySelector(".dv-below");
  below.style.cssText = "font-size:6px;gap:3px;padding:5px"; below.innerHTML = `<b style="font-size:6.5px">Comments</b>${TIMED7.map(([s, t], i) => cmt7([2, 5, 3][i], `<span style="color:#3ea6ff">1:${s}</span> ${t}`)).join("")}`;
  TIMED7.forEach(([s, t], i) => at(450 + i * 450, () => {
    const c = dev.querySelector(".tc7"); if (c) c.textContent = "1:" + s;
    if (on) nico7(dev.querySelector(".na7"), t, i % 3, { k: .85 });
  }));
  at(1800, () => { const c = dev.querySelector(".tc7"); if (c) c.textContent = "1:24"; });
  if (!on) at(1350, () => toast7(dev, "Nothing flies", "22%"));
  return ""; // no sentences under a redrawn animation (Max, Nov 25, permanent)
});
// YouTubeChatSource: on replays of live streams and Premieres, the timed comments are added to the chat replay
scen("danmaku", "niconico_comments_timed_comments_with_replay", (box, on) => {
  box.innerHTML = device("land", `<div style="position:absolute;inset:0;background:${ART[3]}"></div>${badge7n("Chat replay", "rgba(10,10,10,.92)")}${naLayer()}`);
  const dev = box.querySelector(".dev");
  nicoRun(dev, ["8888888", "cosy", "lol", "wow"], { gap: 420 });
  if (on) at(620, () => nico7(dev.querySelector(".na7"), "1:23 the stove is lit!", 2, { css: "color:#9fd3ff" }));
  at(1400, () => toast7(dev, on ? "Chat replay + timed comments" : "Chat replay only", "72%"));
  return on ? "The chat replay and timed comments fly together" : "Only the chat replay flies (stock)";
});

// The like and dislike pill under a video in the stories. Its labels get room to spare on both sides of the
// divider: tiny text in the scaled phone is measured at its small size but drawn larger, and on some phones
// (other font metrics) it came out wider than measured and ran into the divider (Max, Nov 25: "Hidden by
// owner" clipped). Nothing in it may shrink, so the pill grows instead of cutting a label.
const likePill7 = (like, dislike) => `<div class="lkp7" style="display:flex;width:max-content;border-radius:8px;background:#272727;font-size:5.5px;align-items:center;white-space:nowrap"><span style="display:flex;flex:none;gap:2px;align-items:center;padding:2px 3px;border-right:1px solid #444">${ico7("like", 6)}<span style="padding-right:1.5px">${like}</span></span><span style="display:flex;flex:none;gap:2px;align-items:center;padding:2px 4px 2px 3px">${ico7("dislike", 6)}${dislike}</span></div>`;
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { likePill7 };
expose({ NICO7: () => NICO7, nicoCfg: () => nicoCfg, naLayer: () => naLayer, naApply: () => naApply,
  naLanes: () => naLanes, nico7: () => nico7, nicoFlows: () => nicoFlows, nicoFlow: () => nicoFlow,
  nicoRun: () => nicoRun, badge7n: () => badge7n, TIMED7: () => TIMED7, likePill7: () => likePill7 },
  { nicoCfg: v => (nicoCfg = v), naApply: v => (naApply = v), nico7: v => (nico7 = v), nicoFlow: v => (nicoFlow = v),
  nicoRun: v => (nicoRun = v) });
