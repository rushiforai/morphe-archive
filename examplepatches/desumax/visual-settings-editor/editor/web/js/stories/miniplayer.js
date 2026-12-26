"use strict";
// Stories: the miniplayer, one design per type.
import "./watch.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { I, esc, ART, VIDEOS, thumb, av, def, slid, V, mine, C } from "../core.js";
import { SCENES, SCENE_ABSENT } from "../scenes/shared.js";
import { barPaint, glassNavOn, glassPaint, glassAlpha, liquid, liquidPaint } from "../scenes/nav.js";
import { navBarStatic, navBarGlassStatic, navRoom } from "../scenes/miniplayer.js";
import { inVersion, VE } from "./version.js";

// ------------------------------------------------------------------ miniplayer, one design per type
// the miniplayer itself stands for its type and for every look setting: selecting one rings it
const MINI_LOOKS = "miniplayer_disable_rounded_corners miniplayer_glass miniplayer_docked miniplayer_opacity miniplayer_width_dip";
SCENE_ABSENT.miniplayer = k => /^morphe_miniplayer_/.test(k) ? "Not part of the current miniplayer type." : "";
SCENES.miniplayer = () => {
  const type = V("morphe_miniplayer_type");
  const round = !VE("morphe_miniplayer_disable_rounded_corners");
  // Glass miniplayer (MinimalMiniplayerPatch GLASS): only the two minimal bars, and only with the glass navigation bar
  // on (YouTubeGlassNavigationBar.isEnabled: glass on, a style other than Opaque, the bar not hidden). it
  // changed nothing, as its tint was near opaque over a dark part of the page
  // (with the glass bars, the video behind them is a light one, so the glass shows: a glass over a dark picture looks
  // like a plain dark bar)
  const navGlass = glassNavOn();
  const glass = !!VE("morphe_miniplayer_glass") && navGlass && /^MINIMAL_BAR/.test(type);
  const docked = !!VE("morphe_miniplayer_docked");
  // Overlay opacity: only the Modern 1 overlay (it once faded the whole miniplayer, so at 0 nothing was drawn)
  const op = slid("morphe_miniplayer_opacity", VE("morphe_miniplayer_opacity")) / 100;
  const w = Math.max(130, Math.min(260, Number(inVersion("morphe_miniplayer_width_dip") && VE("morphe_miniplayer_width_dip")) || 192));
  const ttl = (extra = "") => C("miniplayer_hide_title", `<div style="min-width:0;${extra}"><div style="font-size:12px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${esc(VIDEOS[0].t)}</div><div class="t2" style="font-size:11px">${VIDEOS[0].c}</div></div>`, { style: "flex:1;min-width:0" });
  const ic = (n, s = 20) => I(n, "ico", `style="width:${s}px;height:${s}px"`);
  // the glass of the glass navigation bar (its Glass opacity too), with 16 dp corners (none docked)
  const surface = glass ? (liquid("miniplayer") ? liquidPaint(1, { blur: 5 }) : glassPaint(glassAlpha())) + ";box-sizing:border-box" : "background:#212121";
  const radius = glass ? 16 : round ? 14 : 0;
  const prog = `<div style="position:absolute;left:0;right:0;bottom:0;height:2px;background:rgba(255,255,255,.25)"><div style="width:30%;height:2px;background:#ff0033"></div></div>`;
  const room = navRoom(), pos = docked ? `right:0;bottom:${room}px` : `right:10px;bottom:${room + 10}px`;
  let mini = "";
  if (type === "DISABLED") mini = `<div class="demo-label" style="top:auto;bottom:${room + 14}px;left:12px">Miniplayer disabled: closing the player stops the video</div>`;
  else if (type === "DEFAULT" || type === "MINIMAL" || type === "MINIMAL_BAR" || type === "MINIMAL_BAR_2") {
    // Bar miniplayers: a strip above the navigation bar. Morphe's minimal bars (MinimalMiniplayerPatch BAR_MARGIN)
    // float 8 dp off the navigation bar and the sides with their rounded corners, glass or not; docked, they sit
    // against both, square (Docked miniplayer)
    const minimal = type !== "DEFAULT";
    const bar2 = type === "MINIMAL_BAR_2";
    const side = glass ? 12 : 8; // the glass bar lines up with the glass navigation bar (YouTubeGlassNavigationBar.MARGIN_HORIZONTAL)
    mini = `<div class="mini" style="position:absolute;inset:0;${surface};border-radius:${docked ? 0 : radius}px;overflow:hidden;display:flex;align-items:center;gap:10px;padding-right:6px;">
      ${glass && bar2 ? `<div style="position:absolute;inset:0;z-index:-1">${thumb(0, "border-radius:0;height:100%;aspect-ratio:auto")}</div>` : ""}
      <div style="width:${minimal ? (bar2 ? 0 : 64) : 96}px;flex:none;display:${bar2 ? "none" : "block"};${glass && !docked ? "margin-left:6px;border-radius:10px;overflow:hidden" : ""}">${thumb(0, "border-radius:0")}</div>
      ${bar2 ? `<div style="width:8px"></div>` : ""}${ttl()}
      ${C("miniplayer_hide_overlay_buttons", `<div style="display:flex">${minimal ? "" : `<span style="margin:6px">${ic("prev")}</span>`}<span style="margin:6px">${ic("pause", 24)}</span>${minimal ? "" : `<span style="margin:6px">${ic("next")}</span>`}<span style="margin:6px">${ic("close")}</span></div>`)}
      ${prog}</div>`;
    // the miniplayer is the element of Miniplayer type and of every look setting (MINI_LOOKS): selecting
    // any of them rings and flashes it
    mini = C("miniplayer_type", mini, { also: MINI_LOOKS, style: `position:absolute;left:${docked ? 0 : side}px;right:${docked ? 0 : side}px;bottom:${room + (docked ? 0 : 8)}px;height:${bar2 ? 44 : 54}px;z-index:1;border-radius:${docked ? 0 : radius}px` });
  } else {
    // Floating miniplayers (Modern 1 to 4). Each type draws its controls differently.
    const ov = {
      // Overlay opacity is the alpha of this overlay's image only (MiniplayerPatch.adjustMiniplayerOpacity, Modern 1)
      MODERN_1: `<div style="position:absolute;inset:0;display:flex;justify-content:space-between;padding:4px"><div data-scrim style="position:absolute;inset:0;background:rgba(0,0,0,.35);opacity:${op}"></div><span style="position:relative">${ic("full", 18)}</span><div style="position:relative;display:flex;gap:12px;align-self:center">${ic("prev")}${ic("pause", 28)}${ic("next")}</div><span style="position:relative">${ic("close", 18)}</span></div>`,
      MODERN_2: `<div style="position:absolute;inset:0;background:linear-gradient(rgba(0,0,0,.55),transparent 40%,transparent 60%,rgba(0,0,0,.55));padding:4px"><div style="display:flex;justify-content:space-between">${ic("full", 18)}${ic("close", 18)}</div><div style="position:absolute;left:0;right:0;bottom:6px;display:flex;justify-content:center;gap:18px">${ic("reload", 18)}${ic("pause", 22)}${ic("reload", 18).replace("<svg", '<svg style="transform:scaleX(-1)"')}</div></div>`,
      MODERN_3: `<div style="position:absolute;right:4px;top:4px;display:flex;gap:6px;background:rgba(0,0,0,.45);border-radius:12px;padding:2px 6px">${ic("pause", 18)}${ic("close", 18)}</div>`,
      MODERN_4: `<div style="position:absolute;inset:0;display:grid;place-items:center;background:rgba(0,0,0,.25)"><div style="width:40px;height:40px;border-radius:50%;background:rgba(0,0,0,.55);display:grid;place-items:center">${ic("pause", 24)}</div><div style="position:absolute;right:4px;top:4px">${ic("close", 18)}</div><div style="position:absolute;left:4px;top:4px">${ic("full", 18)}</div></div>`,
    }[type === "TABLET" ? "MODERN_1" : type] || "";
    const below = type === "MODERN_3" ? `<div style="display:flex;align-items:center;gap:6px;padding:6px 8px">${ttl()}</div>` : type === "MODERN_2" ? `<div style="padding:4px 8px 6px">${ttl()}</div>` : "";
    mini = `<div class="mini" style="position:relative;width:100%;${type === "MODERN_2" || type === "MODERN_3" ? surface + ";" : ""}border-radius:${docked ? `${radius}px 0 0 0` : radius + "px"};overflow:hidden;box-shadow:0 6px 18px rgba(0,0,0,.6)">
      <div style="position:relative">${thumb(0, "border-radius:0")}${C("miniplayer_hide_overlay_buttons", ov, { style: "position:absolute;inset:0" })}${prog}</div>
      ${below}
      ${type === "MODERN_1" || type === "MODERN_4" ? C("miniplayer_hide_title", `<div style="position:absolute;left:0;right:0;bottom:2px;padding:10px 6px 4px;background:linear-gradient(transparent,rgba(0,0,0,.8));font-size:10.5px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${esc(VIDEOS[0].t)}</div>`, { style: "position:absolute;left:0;right:0;bottom:0" }) : ""}
    </div>`;
    mini = C("miniplayer_type", mini, { also: MINI_LOOKS, style: `position:absolute;${pos};width:${w}px;z-index:1;border-radius:${docked ? `${radius}px 0 0 0` : radius + "px"}` });
  }
  const resume = C("miniplayer_disable_resuming", `<div style="${surface};border-radius:14px;padding:8px;display:flex;gap:8px;align-items:center"><div style="width:72px;flex:none;border-radius:8px;overflow:hidden">${thumb(1, "border-radius:0")}</div><div style="min-width:0;flex:1"><div class="t2" style="font-size:10.5px">Continue watching</div><div style="font-size:12px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${esc(VIDEOS[1].t)}</div></div>${ic("close", 18)}</div>`, { also: "miniplayer_disable_resuming", style: "position:absolute;left:10px;right:10px;top:60px;z-index:2" });
  const notAvail = "";
  return `<div style="background:#0f0f0f;height:${350 + Math.max(0, mine(navRoom) - 62)}px;position:relative;overflow:hidden" id="miniStage">
    <div style="margin:8px 10px;background:#2b2b2b;border-radius:16px;padding:10px 12px;display:flex;gap:10px;align-items:center">
      <div style="width:40px;height:40px;border-radius:8px;background:${ART[0]};flex:none"></div>
      <div style="flex:1;min-width:0"><div style="font-size:12.5px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${esc(VIDEOS[0].t)}</div><div class="t2">YouTube · media notification</div>
        ${C("disable_notification_media_seekbar", `<div style="height:3px;background:#555;border-radius:2px;margin-top:6px"><div style="width:30%;height:3px;background:#fff;border-radius:2px"></div></div>`)}</div>
      <div style="display:flex;align-items:center">${C("hide_notification_media_prev_next", I("prev", "ico", 'style="width:20px;height:20px;margin:4px"'))}${I("pause", "ico", 'style="margin:4px"')}${C("hide_notification_media_prev_next", I("next", "ico", 'style="width:20px;height:20px;margin:4px"'))}</div>
    </div>
    <div style="padding:0 12px">${thumb(navGlass ? 6 : 3)}<div style="display:flex;gap:10px;padding:10px 0">${av(3, 34)}<div><div class="t1">${esc(VIDEOS[3].t)}</div><div class="t2">${VIDEOS[3].c} · ${VIDEOS[3].v}</div></div></div></div>
    ${resume}${mini}${notAvail}
    <div style="position:absolute;left:0;right:0;bottom:0">${navGlass ? navBarGlassStatic() : navBarStatic(barPaint())}</div>
    <div class="finger" id="finger"></div>
  </div>`;
};
def("miniplayer", "vis", "miniplayer_disable_resuming");

def("miniplayer", "style", "miniplayer_glass miniplayer_docked");
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
expose({ MINI_LOOKS: () => MINI_LOOKS });
