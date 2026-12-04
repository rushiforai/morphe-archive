"use strict";
// The miniplayer, over the home feed.
import "./sheets.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { I, esc, ART, VIDEOS, thumb, av, slid, V, C } from "../core.js";
import { SCENES } from "./shared.js";
import { glassPaint, glassAlpha } from "./nav.js";

SCENES.miniplayer = () => {
  const type = V("morphe_miniplayer_type");
  const round = !V("morphe_miniplayer_disable_rounded_corners");
  const op = slid("morphe_miniplayer_opacity") / 100;
  const w = Math.max(140, Math.min(260, Number(V("morphe_miniplayer_width_dip")) || 192));
  let mini = "";
  if (type === "DISABLED") mini = `<div class="demo-label" style="top:auto;bottom:66px;left:12px">Miniplayer disabled: closing the player stops the video</div>`;
  else if (type === "DEFAULT" || type === "MINIMAL" || type === "MINIMAL_BAR_2") {
    const minimal = type !== "DEFAULT";
    mini = `<div style="position:absolute;left:0;right:0;bottom:52px;background:#212121;display:flex;align-items:center;gap:10px;padding-right:8px;opacity:${op}">
      <div style="width:${minimal ? 70 : 96}px;flex:none">${thumb(0, "border-radius:0")}</div>
      ${C("miniplayer_hide_title", `<div style="min-width:0"><div style="font-size:12.5px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${esc(VIDEOS[0].t)}</div><div class="t2">${VIDEOS[0].c}</div></div>`, { style: "flex:1;min-width:0" })}
      ${C("miniplayer_hide_overlay_buttons", `<div style="display:flex">${I("pause", "ico", 'style="margin:6px"')}${I("close", "ico", 'style="margin:6px"')}</div>`)}
      <div style="position:absolute;left:0;right:0;top:0;height:2px;background:#555"><div style="width:30%;height:2px;background:#ff0033"></div></div></div>`;
  } else {
    mini = `<div style="position:absolute;right:10px;bottom:62px;width:${w}px;opacity:${op}">
      <div style="position:relative;border-radius:${round ? 12 : 0}px;overflow:hidden;box-shadow:0 6px 18px rgba(0,0,0,.6)">${thumb(0, "border-radius:0")}
        ${C("miniplayer_hide_overlay_buttons", `<div style="position:absolute;inset:0;background:rgba(0,0,0,.35);display:flex;justify-content:space-between;padding:4px">${I("full", "ico", 'style="width:18px;height:18px"')}<div style="display:flex;gap:10px;align-self:center">${I("prev", "ico", 'style="width:20px;height:20px"')}${I("pause", "ico", 'style="width:26px;height:26px"')}${I("next", "ico", 'style="width:20px;height:20px"')}</div>${I("close", "ico", 'style="width:18px;height:18px"')}</div>`, { style: "position:absolute;inset:0" })}
      </div>
      ${C("miniplayer_hide_title", `<div style="font-size:11.5px;margin-top:4px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${esc(VIDEOS[0].t)}</div>`)}
    </div>`;
  }
  return `<div style="background:#0f0f0f;height:350px;position:relative;overflow:hidden">
    <div style="margin:8px 10px;background:#2b2b2b;border-radius:16px;padding:10px 12px;display:flex;gap:10px;align-items:center">
      <div style="width:40px;height:40px;border-radius:8px;background:${ART[0]};flex:none"></div>
      <div style="flex:1;min-width:0"><div style="font-size:12.5px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${esc(VIDEOS[0].t)}</div><div class="t2">YouTube · media notification</div>
        ${C("disable_notification_media_seekbar", `<div style="height:3px;background:#555;border-radius:2px;margin-top:6px"><div style="width:30%;height:3px;background:#fff;border-radius:2px"></div></div>`)}</div>
      <div style="display:flex;align-items:center">${C("hide_notification_media_prev_next", I("prev", "ico", 'style="width:20px;height:20px;margin:4px"'))}${I("pause", "ico", 'style="margin:4px"')}${C("hide_notification_media_prev_next", I("next", "ico", 'style="width:20px;height:20px;margin:4px"'))}</div>
    </div>
    <div style="padding:0 12px">${thumb(3)}<div style="display:flex;gap:10px;padding:10px 0">${av(3, 34)}<div><div class="t1">${esc(VIDEOS[3].t)}</div><div class="t2">${VIDEOS[3].c} · ${VIDEOS[3].v}</div></div></div></div>
    ${mini}
    <div style="position:absolute;left:0;right:0;bottom:0">${navBarStatic()}</div>
  </div>`;
};
function navBarStatic() {
  return `<div style="display:flex;justify-content:space-around;align-items:center;height:52px;background:#0f0f0f;border-top:1px solid #222">${["home", "shorts", "plus", "subs", "you"].map(n => I(n)).join("")}</div>`;
}
// ...and as the glass navigation bar draws it: a capsule 12 dp from the edges and 10 dp above the bottom, the page
// running on behind it (stories/nav.js has the full bar)
function navBarGlassStatic() {
  const r = (V("morphe_navigation_bar_glass_round") ? .5 : .3) * 52;
  return `<div style="display:flex;justify-content:space-around;align-items:center;height:52px;margin:0 12px 10px;border-radius:${r}px;${glassPaint(glassAlpha())};box-sizing:border-box">${["home", "shorts", "plus", "subs", "you"].map(n => I(n)).join("")}</div>`;
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { navBarStatic, navBarGlassStatic };
expose({ navBarStatic: () => navBarStatic, navBarGlassStatic: () => navBarGlassStatic },
  { navBarStatic: v => (navBarStatic = v), navBarGlassStatic: v => (navBarGlassStatic = v) });
