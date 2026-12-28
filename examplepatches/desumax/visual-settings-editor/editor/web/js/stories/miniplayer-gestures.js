"use strict";
// Stories: miniplayer gestures.
import "./nav.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { ART, AV } from "../core.js";
import { PARTS } from "../parts.js";
import { scen, part7, device, playerArea, scStretch, scAgain, situation, at, fingerTo, tapF } from "./kit.js";
import { VE } from "./version.js";
import { pageRows, toast7 } from "../demos/more.js";
import { ico7, row7, big7, nav7, feed7, next7, acts7 } from "./kit-more.js";

// ------------------------------------------------------------------ miniplayer gestures (scenarios)
const miniDev = () => `${playerArea(3)}<div class="mp2" style="position:absolute;right:6px;bottom:20px;width:40px;height:23px;border-radius:4px;background:${ART[0]};box-shadow:0 2px 6px #000;transition:all .55s var(--ease)"></div><div style="position:absolute;left:0;right:0;bottom:0;height:14px;background:#0f0f0f;border-top:1px solid #333"></div>`;
// Drag and drop ("doesn't actually do a snap to corner"): YouTube's modern miniplayer follows the
// finger anywhere and, let go, settles into the nearest corner of the screen (Morphe's MiniplayerPatch only
// switches that drag on or off: getMiniplayerDragAndDrop). Off, the finger slides over it and it stays put.
// No sentences in the phones (redrawn animations carry none).
scen("miniplayer", "miniplayer_disable_drag_and_drop", (box, disabled) => {
  box.innerHTML = device("port", miniDev());
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), m = box.querySelector(".mp2"); const W = dev.clientWidth, H = dev.clientHeight;
  const mw = 40, mh = 23, gap = 6, rx = W * .34, ry = H * .42; // let go up and to the left of the middle: the top left corner is nearest
  at(150, () => { fingerTo(f, W - 26, H - 31); f.classList.add("hold"); });
  at(450, () => { fingerTo(f, rx, ry, 650 * scStretch); if (!disabled) { m.style.transition = `right ${650 * scStretch}ms var(--ease), bottom ${650 * scStretch}ms var(--ease)`; m.style.right = (W - rx - mw / 2) + "px"; m.style.bottom = (H - ry - mh / 2) + "px"; } });
  at(1150, () => { f.classList.remove("hold"); if (!disabled) { m.style.transition = `right ${420 * scStretch}ms var(--spring), bottom ${420 * scStretch}ms var(--spring)`; m.style.right = (W - mw - gap) + "px"; m.style.bottom = (H - mh - gap) + "px"; } });
  at(1450, () => f.classList.remove("show"));
  return "";
});
scen("miniplayer", "miniplayer_disable_horizontal_drag", (box, disabled) => {
  situation("Flinging the miniplayer sideways");
  box.innerHTML = device("port", miniDev());
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), m = box.querySelector(".mp2"); const W = dev.clientWidth, H = dev.clientHeight;
  at(150, () => fingerTo(f, W - 26, H - 31)); at(400, () => { fingerTo(f, W + 10, H - 31, 400); if (!disabled) { m.style.right = "-60px"; m.style.opacity = "0"; } });
  at(1000, () => { if (disabled) dev.insertAdjacentHTML("beforeend", `<div class="toastin" style="top:20%">Stays open</div>`); else dev.insertAdjacentHTML("beforeend", `<div class="toastin" style="top:20%">Closed</div>`); });
  return disabled ? "A sideways fling does not close it" : "A sideways fling closes it (stock)";
});
// Snap to nearest side (MiniplayerPatch.snapToSide, New tab batch 2g, from Morphe's code): let go after a drag, YouTube
// moves the miniplayer to the nearest corner; On, it keeps the height it was dropped at and only moves to the nearer
// left or right edge (a fling's speed counts toward the side)
scen("miniplayer", "miniplayer_snap_to_sides", (box, on) => {
  box.innerHTML = device("port", miniDev());
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), m = box.querySelector(".mp2"); const W = dev.clientWidth, H = dev.clientHeight;
  const mw = 40, mh = 23, gap = 6, rx = W * .36, ry = H * .55; // dropped left of the middle, a little below it: the nearest corner is the bottom left one
  at(150, () => { fingerTo(f, W - 26, H - 31); f.classList.add("hold"); });
  at(450, () => { fingerTo(f, rx, ry, 650 * scStretch); m.style.transition = `right ${650 * scStretch}ms var(--ease), bottom ${650 * scStretch}ms var(--ease)`; m.style.right = (W - rx - mw / 2) + "px"; m.style.bottom = (H - ry - mh / 2) + "px"; });
  at(1150, () => {
    f.classList.remove("hold"); m.style.transition = `right ${420 * scStretch}ms var(--spring), bottom ${420 * scStretch}ms var(--spring)`;
    m.style.right = (W - mw - gap) + "px"; if (!on) m.style.bottom = "20px"; // stock: the corner above the navigation bar
  });
  at(1450, () => f.classList.remove("show"));
  return "";
});
// Disable miniplayer moving on scroll (MiniplayerPatch.keepPositionOnBottomBarChange / keepPositionOnLayout): scrolling
// the page hides the navigation bar, and YouTube moves the miniplayer down with it; On, it stays where it is
scen("miniplayer", "miniplayer_disable_auto_move_on_scroll", (box, on) => {
  box.innerHTML = device("port", pageRows(feed7(big7(3, "Building a tiny cabin") + row7(2, "Roof day!") + row7(4, "Night train to Bodø") + row7(1, "Rain on a tin roof") + row7(5, "Fjord timelapse")))
    + `<div class="mp2" style="position:absolute;right:6px;bottom:20px;width:40px;height:23px;border-radius:4px;background:${ART[0]};box-shadow:0 2px 6px #000;z-index:3"></div>${nav7()}`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), m = box.querySelector(".mp2"), pg = dev.querySelector(".pg7"), nav = dev.lastElementChild.previousElementSibling; const W = dev.clientWidth, H = dev.clientHeight;
  const navBar = [...dev.children].find(e => e.style && e.style.bottom === "0px" && e.style.height === "16px") || nav;
  at(300, () => fingerTo(f, W * .4, H * .7));
  at(500, () => {
    const o = { duration: 450 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" };
    fingerTo(f, W * .4, H * .35, 450 * scStretch);
    pg.animate([{ transform: "none" }, { transform: "translateY(-30px)" }], o);
    navBar.animate([{ transform: "none" }, { transform: "translateY(100%)" }], o);
    if (!on) m.animate([{ bottom: "20px" }, { bottom: "6px" }], o);
  });
  at(1100, () => f.classList.remove("show"));
  return "";
});
// Dragging the miniplayer off the side tucks it into a thin tab at the edge (YouTube's horizontal drag).
// The two settings below change what happens then: whether the video keeps playing, and whether the tab
// stays tucked when you move on. The miniplayer shows its own pause / play mark and progress line.
const miniTuck = (box, situationText) => {
  situation(situationText);
  box.innerHTML = device("port", miniDev());
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), m = box.querySelector(".mp2"); const W = dev.clientWidth, H = dev.clientHeight;
  m.style.overflow = "hidden";
  m.innerHTML = part7(PARTS.miniplayer.buttons, `<span class="mpi chg7" style="position:absolute;left:50%;top:50%;translate:-50% -50%;transition:left .55s var(--ease),translate .55s var(--ease);display:grid;place-items:center;width:11px;height:11px;border-radius:50%;background:rgba(0,0,0,.5)">${ico7("pause", 7)}</span>`, false, true) + `<div class="mpp" style="position:absolute;left:0;bottom:0;height:1.5px;width:22%;background:#f03"></div>`;
  const prog = m.querySelector(".mpp");
  requestAnimationFrame(() => { prog.style.transition = `width ${9000 * scStretch}ms linear`; prog.style.width = "100%"; }); // playing
  const pause = () => { prog.style.width = getComputedStyle(prog).width; prog.style.transition = "none"; m.querySelector(".mpi").innerHTML = ico7("play", 7); };
  at(150, () => { fingerTo(f, W - 26, H - 31); f.classList.add("hold"); });
  // tucked: a strip stays at the edge, its pause / play mark moved onto the strip so the state still shows
  const mark = m.querySelector(".mpi");
  at(450, () => { fingerTo(f, W + 8, H - 31, 450); m.style.right = "-25px"; mark.style.left = "2.5px"; mark.style.translate = "0 -50%"; });
  at(950, () => f.classList.remove("hold", "show"));
  return { dev, f, m, W, H, pause, back: () => { m.style.right = "6px"; mark.style.left = "50%"; mark.style.translate = "-50% -50%"; } };
};
scen("miniplayer", "miniplayer_disable_horizontal_drag_playback", (box, on) => {
  const t = miniTuck(box, "Dragging the miniplayer off the side");
  at(1000, () => { if (on) { t.pause(); toast7(t.dev, `${ico7("pause", 7)} Paused`, "30%"); } else toast7(t.dev, `${ico7("play", 7)} Still playing`, "30%"); });
  return on ? "Tucked away at the edge, the video pauses" : "Tucked away at the edge, the video keeps playing (stock)";
});
scen("miniplayer", "miniplayer_disable_horizontal_reposition", (box, on) => {
  const t = miniTuck(box, "Tucking the miniplayer away, then opening another page");
  at(1250, () => { fingerTo(t.f, t.W * .5, t.H * .17); }); // onto the video: another page opens
  at(1650, () => tapF(t.f));
  at(1850, () => { t.f.classList.remove("show"); const v = t.dev.querySelector(".dv-video"); if (v) v.style.background = ART[5]; if (!on) t.back(); toast7(t.dev, on ? "Stays tucked at the edge" : "Back in its corner", "30%"); });
  return on ? "It stays tucked away while you move around" : "It pops back out to its corner (stock)";
});
// Docked miniplayer (MinimalMiniplayerPatch DOCKED, BAR_MARGIN; "no animation?"): the minimal bar
// miniplayer floats over the page, a margin off the navigation bar and the screen's sides, with rounded corners
// (glass, when Glass miniplayer is on); docked, it moves down onto the navigation bar and out to both sides,
// square. The phone starts with the other choice and glides to the picked one, once, when the card is
// selected: a toggle or the next round of the loop draws each phone in its own state at once ("why
// does the animation restart/reset every toggle...there's no use for it", scAgain)
scen("miniplayer", "miniplayer_docked", (box, on) => {
  const glass = !!VE("morphe_miniplayer_glass"), r = glass || !VE("morphe_miniplayer_disable_rounded_corners") ? 5 : 0;
  const surface = glass ? "background:rgba(40,40,40,.55);backdrop-filter:blur(6px) saturate(1.4);-webkit-backdrop-filter:blur(6px) saturate(1.4);box-shadow:inset 0 0 0 .5px rgba(255,255,255,.18)" : "background:#212121";
  box.innerHTML = device("port", pageRows(feed7(big7(3, "Building a tiny cabin") + row7(4, "Night train to Bodø") + row7(5, "Rain on a tin roof")))
    + `<div class="mb7" style="position:absolute;height:18px;${surface};display:flex;gap:4px;align-items:center;padding:0 4px 0 0;overflow:hidden;z-index:3"><div style="width:28px;height:18px;background:${ART[0]};flex:none"></div><span style="flex:1;min-width:0;font-size:6px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">Lo-fi beats</span>${ico7("pause", 8)}${ico7("close", 8)}<i style="position:absolute;left:0;bottom:0;height:1px;width:30%;background:#f03"></i></div>` + nav7());
  const m = box.querySelector(".mb7"), float = { left: "4px", right: "4px", bottom: "20px", borderRadius: r + "px" }, dock = { left: "0px", right: "0px", bottom: "16px", borderRadius: "0px" };
  Object.assign(m.style, on === !scAgain ? float : dock);
  if (!scAgain) at(650, () => { m.style.transition = `left ${520 * scStretch}ms var(--spring), right ${520 * scStretch}ms var(--spring), bottom ${520 * scStretch}ms var(--spring), border-radius ${420 * scStretch}ms var(--ease)`; Object.assign(m.style, on ? dock : float); });
  return "";
});
// MinimalMiniplayerPatch: only the minimal bar miniplayer (a full-width strip over the navigation bar); a swipe up
// opens the full player when on, and moves the bar to the top of the screen when off
scen("miniplayer", "miniplayer_swipe_up_expand", (box, on) => {
  box.innerHTML = device("port", pageRows(feed7(big7(3, "Building a tiny cabin") + row7(4, "Night train to Bodø"))) + `<div class="mb7" style="position:absolute;left:0;right:0;bottom:16px;height:18px;background:#212121;display:flex;gap:4px;align-items:center;padding:0 4px;transition:all .45s var(--ease);z-index:3"><div class="mbv7" style="width:28px;height:14px;border-radius:2px;background:${ART[3]};flex:none;transition:all .45s var(--ease)"></div><span style="flex:1;min-width:0;font-size:6px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">Lo-fi beats</span>${ico7("pause", 8)}${ico7("close", 8)}</div>` + nav7());
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), m = dev.querySelector(".mb7"), v = dev.querySelector(".mbv7"); const W = dev.clientWidth, H = dev.clientHeight;
  at(150, () => fingerTo(f, W * .5, H - 25)); at(400, () => fingerTo(f, W * .5, H * .3, 500));
  // the opened player is a whole watch page: title, channel row with Subscribe, action pills, the next videos
  // (the space under the video was an empty grey block)
  const pill = t => `<span class="pl7" style="flex:none;padding:2.5px 5px;border-radius:7px;background:#272727;font-size:5.5px">${t}</span>`;
  m.insertAdjacentHTML("beforeend", `<div class="wp7" style="position:absolute;left:0;right:0;top:${W * 9 / 16}px;padding:4px 5px;display:flex;flex-direction:column;gap:4px;opacity:0;transition:opacity .35s var(--ease) .2s">`
    + `<div style="font-size:7px;font-weight:600;line-height:1.2">Lo-fi beats to build a cabin to</div><div style="font-size:5.5px;color:#aaa">1.2M views · 3 days ago</div>`
    + part7(PARTS.watch.channel, `<div style="display:flex;gap:4px;align-items:center"><span style="width:12px;height:12px;border-radius:50%;background:${AV[2]};flex:none"></span><span style="font-size:6px;flex:1">Fjord Radio</span>${part7(PARTS.watch.subscribe, `<span style="padding:2px 5px;border-radius:7px;background:#f1f1f1;color:#000;font-size:5.5px">Subscribe</span>`)}</div>`)
    + acts7([["like", pill("👍 48K")], ["share", pill("Share")], ["save", pill("Save")], ["clip", pill("Clip")]], "", false)
    + part7(PARTS.watch.comments, `<div style="height:22px;border-radius:4px;background:#272727;padding:3px 4px;font-size:5.5px;color:#aaa">Comments 312</div>`)
    + next7(4, "Night train to Bodø") + next7(5, "Rain on a tin roof") + `</div>`);
  at(800, () => { f.classList.remove("show"); if (on) { m.style.bottom = "0"; m.style.height = H + "px"; m.style.alignItems = "start"; m.style.padding = "0"; m.style.background = "#0f0f0f"; [...m.children].forEach(c => { if (c !== v && !c.classList.contains("wp7")) c.style.display = "none"; }); m.querySelector(".wp7").style.opacity = 1; v.style.width = W + "px"; v.style.height = (W * 9 / 16) + "px"; v.style.borderRadius = "0"; } else m.style.bottom = (H - 30) + "px"; });
  return "";
});
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
expose({ miniDev: () => miniDev, miniTuck: () => miniTuck });
