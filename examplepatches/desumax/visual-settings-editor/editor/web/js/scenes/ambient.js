"use strict";
// Ambient mode.
import "./description.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { esc, VIDEOS, av, slid, V, C } from "../core.js";
import { SCENES } from "./shared.js";

// Ambient mode (the old drawing read poorly): a watch page with a film in the player
// (black bars above and below it). Ambient mode: a soft glow of the film's colours spills from under the
// player onto the page. Disabled: a plain dark page. Enhanced: the whole page and the black bars are lit
// with the film itself, as bright as Light strength, as soft as Light blur (0 keeps its shapes), with a
// shade behind the text when Keep text readable is on. Light strength is the light's opacity, as in
// AmbientLightController (paint alpha = strength): 10% leaves only a trace of it (the
// slider seemed to do nothing, it only moved the light between 40% and 85%).
// The film's bottom edge has shapes (a row of dark trees), as a real film has: the light below the player is made
// from that edge, so Light blur has something to keep or melt (AMB_TREES, also drawn in the light)
// (Dec 11, Max on Show light in: "what are these black boxes in the image": the trees were flat blocks; now pine shapes)
const AMB_PINES = [[0, 4], [3, 5], [20, 4], [23.5, 5], [53, 4.5], [81, 4], [84.5, 5]]
  .map(([x, w]) => `M${x} 10L${x + w / 2} 0L${x + w} 10Z`).join("");
// (written without quotes, everything escaped, as it goes inside style="…" attributes)
const AMB_TREES = `url(data:image/svg+xml,${encodeURIComponent(`<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 10' preserveAspectRatio='none'><path d='${AMB_PINES}' fill='#160d2c'/></svg>`).replace(/['()]/g, c => "%" + c.charCodeAt(0).toString(16).toUpperCase())})`;
const AMB_ART = `${AMB_TREES} bottom/100% 16% no-repeat,radial-gradient(circle at 72% 38%,#ffd36b 0 9%,transparent 10%),linear-gradient(180deg,#ff8a3d 0%,#e2456f 45%,#3b2a7a 100%)`;
// Enhanced Ambient mode's light, as AmbientLightMath makes it (render, soften), for a film VH px tall whose bottom is
// at y = VB in a page W px wide. Every point takes the colour of the nearest point of the film (its bottom edge
// stretched down, its top edge up into the bar), turning into the column averages over one film height, or 0.3 of
// one with all the blur (BLURRED_FAR_DISTANCE). Next to the film it is blurred by W/32 (x4 with all the blur,
// BLURRED_SHARP_BLUR); from 0.9 film heights below (0.15 with all the blur) only the soft light is left, blurred by
// W/10 (SOFT_DISTANCE, SOFT_BLUR_WIDTH_DIVISOR). b is Light blur from 0 to 1. (check Light blur
// against the code; before, the whole picture was blurred by 6 to 66 px, top to bottom.)
// Drawn once into a small picture: as live blurs behind masks it was blurred again for every frame of the opening card
// (Dec 24, Max on the Ambient mode tab: "when spawning a card with this tab it has a similar lag"). A quarter of the
// size, no detail is finer than the least blur (11 px).
const AMB_W = 360, AMB_H = 350, AMB_Q = 1 / 4, AMB_PAD = 60, ambMix = (a, z, b) => a + (z - a) * b;
const AMB_COLUMNS = [["#5c2f5a", 0, 7], ["#9b4a62", 7, 19], ["#5c2f5a", 19, 27], ["#a5506a", 27, 52], ["#5c2f5a", 52, 57], ["#b45a63", 57, 80], ["#5c2f5a", 80, 89], ["#a5506a", 89, 100]]; // column averages of the film (the tree columns darker)
const ambPics = new Map(); // by Light blur
function ambLight(b, VT, VB) {
  if (ambPics.has(b)) return ambPics.get(b);
  const VH = VB - VT, far = VH * ambMix(1, .3, b), soft = VH * ambMix(.9, .15, b), sharp = AMB_W / 32 * ambMix(1, 4, b), wide = AMB_W / 10;
  const sheet = pad => { const cv = document.createElement("canvas"); cv.width = (AMB_W + 2 * pad) * AMB_Q; cv.height = (AMB_H + 2 * pad) * AMB_Q; const g = cv.getContext("2d", { willReadFrequently: true }); g.scale(AMB_Q, AMB_Q); g.translate(pad, pad); return g; };
  const fade = (g, y0, y1, from, to) => { const f = g.createLinearGradient(0, y0, 0, y1); f.addColorStop(0, `rgba(0,0,0,${from})`); f.addColorStop(1, `rgba(0,0,0,${to})`); g.globalCompositeOperation = "destination-in"; g.fillStyle = f; g.fillRect(-AMB_PAD, -AMB_PAD, AMB_W + 2 * AMB_PAD, AMB_H + 2 * AMB_PAD); };
  const avg = sheet(AMB_PAD); for (const [c, x0, x1] of AMB_COLUMNS) { avg.fillStyle = c; avg.fillRect(x0 / 100 * AMB_W, VB, (x1 - x0) / 100 * AMB_W, AMB_H + AMB_PAD - VB); }
  fade(avg, VB, VB + far, 0, 1);
  const film = sheet(AMB_PAD), put = (g, from) => g.drawImage(from.canvas, -AMB_PAD, -AMB_PAD, AMB_W + 2 * AMB_PAD, AMB_H + 2 * AMB_PAD);
  film.fillStyle = "#ff8a3d"; film.fillRect(-AMB_PAD, -AMB_PAD, AMB_W + 2 * AMB_PAD, VT + AMB_PAD); // the top row (one colour), stretched up (past the edges, so the blur doesn't fade them)
  film.fillStyle = "#3b2a7a"; film.fillRect(0, VB, AMB_W, AMB_H + AMB_PAD - VB); // the bottom row, stretched down
  film.save(); film.translate(0, VB); film.scale(AMB_W / 100, (AMB_H + AMB_PAD - VB) / 10); film.fillStyle = "#160d2c"; film.fill(new Path2D(AMB_PINES)); film.restore();
  put(film, avg);
  const out = sheet(0);
  for (const [px, from, to] of [[sharp, 1, 0], [wide, 0, 1]]) {
    const l = sheet(0); l.filter = `blur(${px * AMB_Q}px) saturate(1.25)`; put(l, film); l.filter = "none"; fade(l, VB + soft * .25, VB + soft, from, to);
    out.drawImage(l.canvas, 0, 0, AMB_W, AMB_H);
  }
  const pic = `<div style="position:absolute;inset:0;background:url(${out.canvas.toDataURL()}) 0 0/100% 100% no-repeat"></div>`;
  ambPics.set(b, pic); return pic;
}
const AMB_GLOW = "radial-gradient(ellipse at 50% 30%,rgba(255,138,61,.85) 0%,rgba(226,69,111,.55) 38%,transparent 70%)";
SCENES.ambient = () => {
  const enh = !!V("morphe_enhanced_ambient_mode");
  const strength = slid("morphe_enhanced_ambient_mode_strength") / 100;
  const blur = slid("morphe_enhanced_ambient_mode_blur");
  const readable = enh && !!V("morphe_enhanced_ambient_mode_readable_text");
  const light = enh ? `<div class="amb-light" style="position:absolute;inset:0;opacity:${strength.toFixed(2)}">${ambLight(blur / 100, 24, 126)}</div><div style="position:absolute;inset:0;background:linear-gradient(180deg,rgba(15,15,15,0) 0%,rgba(15,15,15,.25) 55%,rgba(15,15,15,.5) 100%)"></div>` : "";
  return `<div style="background:#0f0f0f;height:300px;position:relative;overflow:hidden">
    ${C("enhanced_ambient_mode", light, { also: "enhanced_ambient_mode_strength enhanced_ambient_mode_blur enhanced_ambient_mode_smoothing enhanced_ambient_mode_dim_while_scrolling enhanced_ambient_mode_dim_duration", cls: "shade", style: "position:absolute;inset:0" })}
    ${C("disable_ambient_mode", enh ? "" : `<div style="position:absolute;inset:0;background:${AMB_GLOW}"></div>`, { also: "bypass_ambient_mode_restrictions", cls: "shade", style: "position:absolute;left:-12%;right:-12%;top:104px;height:130px" })}
    <div style="position:relative;z-index:1;height:150px;background:${enh ? "transparent" : "#000"}"><div style="position:absolute;left:0;right:0;top:24px;bottom:24px;background:${AMB_ART}"></div></div>
    ${C("enhanced_ambient_mode_readable_text", `<div style="padding:12px 14px 0">
      <div class="t1">${esc(VIDEOS[0].t)}</div><div class="t2">${VIDEOS[0].v} · ${VIDEOS[0].a}</div>
      <div style="display:flex;align-items:center;gap:8px;margin-top:10px">${av(0, 26)}<div class="t1" style="flex:1;font-size:13px">${VIDEOS[0].c}</div><span class="chip" style="background:#f1f1f1;color:#0f0f0f;height:28px">Subscribe</span></div>
      <div style="display:flex;gap:6px;margin-top:10px">${["Like", "Share", "Save", "Clip"].map(t => `<span class="chip" style="height:28px;background:rgba(255,255,255,.12)">${t}</span>`).join("")}</div>
    </div>`, { style: `position:relative;z-index:1;${readable ? "background:linear-gradient(180deg,rgba(0,0,0,.45),rgba(0,0,0,.6));border-radius:12px;margin:6px 6px 0;padding-bottom:10px" : ""}` })}
  </div>`;
};
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { AMB_ART, AMB_GLOW };
expose({ AMB_PINES: () => AMB_PINES, AMB_TREES: () => AMB_TREES, AMB_ART: () => AMB_ART, AMB_W: () => AMB_W,
  AMB_H: () => AMB_H, AMB_Q: () => AMB_Q, AMB_PAD: () => AMB_PAD, ambMix: () => ambMix, AMB_COLUMNS: () => AMB_COLUMNS,
  ambPics: () => ambPics, ambLight: () => ambLight, AMB_GLOW: () => AMB_GLOW },
  { ambLight: v => (ambLight = v) });
