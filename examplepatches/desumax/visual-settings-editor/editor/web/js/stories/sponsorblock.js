"use strict";
// Stories: SponsorBlock.
import "./miniplayer.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { P, I, ART, SECTIONS, def, mode, V, C } from "../core.js";
import { PARTS } from "../parts.js";
import { SCENES, SCENE_SEL, playerWith } from "../scenes/shared.js";
import { playerGlass, glassCss } from "../scenes/nav.js";
import { SCN_HOLD, scen, part7, device, scStretch, at, KEEP, miniVideo } from "./kit.js";
import { pageRows } from "../demos/more.js";
import { pageTurn7 } from "./kit-more.js";

// ------------------------------------------------------------------ SponsorBlock
SECTIONS.splice(SECTIONS.findIndex(s => s.id === "captions") + 1, 0, { id: "sponsorblock", icon: "skip", title: "SponsorBlock", scopes: [["SPONSORBLOCK", null]] });
P.skip = "M6 18l8.5-6L6 6v12zM16 6v12h2V6h-2z";
// Segment categories: Morphe builds these rows in code (not in the patch's preference list), so the
// catalogue misses them. Keys, defaults and colours follow Settings.java.
// A segment category's colour (its own colour setting, else SponsorBlock's), and an ink that reads on it:
// the category's choices are filled with it in the list (the colour showcased in its toggle)
function sbColor(k) {
  const c = SB_CATS.find(x => "morphe_sb_" + x[0] === k); if (!c) return null;
  const v = String(V(k + "_color") || c[3]).replace(/^#..(......)$/, "#$1");
  return /^#[0-9a-f]{6}$/i.test(v) ? v : c[3];
}
function inkOn(hex) {
  const n = parseInt(hex.slice(1), 16), lin = v => { v /= 255; return v <= .03928 ? v / 12.92 : ((v + .055) / 1.055) ** 2.4; };
  return .2126 * lin(n >> 16) + .7152 * lin((n >> 8) & 255) + .0722 * lin(n & 255) > .2 ? "#111" : "#fff";
}
const SB_BEHAVIOUR = [{ label: "Skip automatically", value: "skip" }, { label: "Skip automatically once", value: "skip-once" }, { label: "Show a skip button", value: "manual-skip" }, { label: "Show in seekbar", value: "seekbar-only" }, { label: "Disable", value: "ignore" }];
const SB_CATS = [["sponsor", "Sponsor", "skip-once", "#00d400"], ["selfpromo", "Unpaid/Self promotion", "manual-skip", "#ffff00"], ["interaction", "Interaction reminder", "manual-skip", "#cc00ff"], ["highlight", "Highlight", "manual-skip", "#ff1684"], ["hook", "Hook/Greetings", "ignore", "#395699"], ["intro", "Intermission/Intro animation", "manual-skip", "#00ffff"], ["outro", "Endcards/Credits", "manual-skip", "#0202ed"], ["preview", "Preview/Recap", "ignore", "#008fd6"], ["filler", "Filler tangent/Jokes", "ignore", "#7300ff"], ["music_offtopic", "Music: Non-music section", "manual-skip", "#ff9900"]];
const SB_SEGS = { sponsor: [8, 9], selfpromo: [46, 5], interaction: [30, 3], intro: [0, 3], outro: [88, 12], highlight: [60, 1], filler: [70, 6], music_offtopic: [20, 4], preview: [3, 2], hook: [36, 2] };
// The SponsorBlock preview is the Player controls preview with SponsorBlock's parts added (playerWith), so
// the buttons, opacity and icon style chosen under Player controls show here too. Its two buttons sit in
// the player's top row (addTopControl), the segments on the player's own seekbar.
SCENES.sponsorblock = () => {
  const on = !!V("morphe_sb_enabled");
  const sq = !!V("morphe_sb_square_layout");
  const compact = !!V("morphe_sb_compact_skip_button");
  const r = sq ? 2 : 18;
  const glass = playerGlass("rgba(0,0,0,.45)", { part: "skip_buttons" }); // (Glass player controls also draws the skip button's background)
  const noseg = !!V("morphe_sb_video_length_without_segments");
  const segs = on ? SB_CATS.filter(([k]) => SB_SEGS[k] && V("morphe_sb_" + k) !== "ignore").map(([k, , , col]) => `<i data-seg="${k}" style="position:absolute;left:${SB_SEGS[k][0]}%;width:${SB_SEGS[k][1]}%;top:0;bottom:0;background:${String(V("morphe_sb_" + k + "_color") || col).replace(/^#..(......)$/, "#$1")}"></i>`).join("") : "";
  const sbBtn = (k, icon, o) => C(k, `<div class="pbtn" style="width:32px;height:32px;border-radius:${sq ? 4 : 16}px">${I(icon)}</div>`, o);
  return playerWith({
    // (in the top row: SponsorBlockPatch adds both with addTopControl; engine+ round 1)
    topButtons: on ? sbBtn("sb_create_new_segment", "plus", { also: "sb_create_new_segment_step" }) + sbBtn("sb_voting_button", "like") : "",
    segs: C("sb_enabled", segs, { also: "sb_video_length_without_segments", style: "position:absolute;inset:0" }),
    time: `3:12 / ${on && noseg ? `18:42 <span style="color:#9be89b">(16:50)</span>` : "18:42"}`,
    over: (on ? C("sb_compact_skip_button", `<div class="sbskip" style="display:flex;align-items:center;gap:6px;height:34px;padding:0 ${compact ? 10 : 14}px;border-radius:${r}px;${glass ? glassCss(glass) : "background:rgba(0,0,0,.72);border:1px solid rgba(255,255,255,.25);"}font-size:12.5px;font-weight:500">${I("skip", "ico", 'style="width:18px;height:18px"')}${compact ? "Skip" : "Skip sponsor"}</div>`, { style: "position:absolute;right:12px;bottom:58px", also: "sb_square_layout" }) : `<div class="demo-label">SponsorBlock is off</div>`)
      + `<div class="finger" id="finger"></div>`,
  });
};
def("sponsorblock", "style", "sb_enabled sb_square_layout sb_compact_skip_button sb_video_length_without_segments");
def("sponsorblock", "vis", "sb_create_new_segment sb_voting_button sb_player_button");
// (the player draws it among Morphe's other buttons, core.js PLAYER_BUTTONS: selected while off, it is outlined there)
SCENE_SEL.sponsorblock = (k, prev) => mode === "mod" && (k === "morphe_sb_player_button" || prev === "morphe_sb_player_button");
def("sponsorblock", "style", SB_CATS.map(c => "sb_" + c[0]).join(" "));
def("sponsorblock", "style", "sb_create_new_segment_step");
scen("sponsorblock", "sb_toast_on_skip", (box, on) => {
  box.innerHTML = device("land", `${miniVideo(2)}<div class="msk" style="position:absolute;left:8%;right:8%;bottom:16%;height:3px;background:rgba(255,255,255,.3)"><i style="position:absolute;left:30%;width:25%;top:0;bottom:0;background:#00d400"></i><div class="mp" style="position:absolute;left:0;top:0;bottom:0;width:20%;background:#ff0033;transition:width .9s linear"></div></div>`);
  const dev = box.querySelector(".dev"), mp = dev.querySelector(".mp");
  at(200, () => { mp.style.width = "30%"; });
  at(1100, () => { mp.style.transition = "width .15s"; mp.style.width = "55%"; if (on) dev.insertAdjacentHTML("beforeend", `<div class="toastin" style="bottom:calc(16% + 7px);top:auto">Skipped sponsor</div>`); });
  // the notice sits above the seekbar, never on it (the engine's pill-on-seekbar check), and no sentence
  // under the phones (permanent)
  return "";
});
scen("sponsorblock", "sb_auto_hide_skip_button", (box, on) => {
  box.innerHTML = device("land", `${miniVideo(2)}<div class="sk" style="position:absolute;right:8px;bottom:22px;font-size:9px;background:rgba(0,0,0,.75);border:1px solid #666;border-radius:9px;padding:2px 7px;transition:opacity .4s">Skip sponsor ▸</div>`);
  const sk = box.querySelector(".sk");
  // it stays 1 s, then fades and the loop begins again (4.5 s was far too long)
  at(0, KEEP); if (on) at(1000 / scStretch, () => { sk.style.opacity = "0"; });
  return "";
});
SCN_HOLD.morphe_sb_auto_hide_skip_button = 1500; // a short round: the button is back about 1 s after it fades
// Show SponsorBlock chapters (SponsorBlockChapters, ChaptersMode): the seekbar's chapters come from the video's own
// chapters or from SponsorBlock's. Never: only the video's own. Prefer original: SponsorBlock's only when the video has
// none. Prefer SponsorBlock: SponsorBlock's replace the video's own (parts in no SponsorBlock chapter are untitled).
// Combine: SponsorBlock's chapters are put into the video's own, which fill the rest. Two videos play: the first has
// its own chapters, the second has none; both have SponsorBlock chapters.
const SBCH_A = { own: [[0, 18, "Intro"], [18, 60, "Building the frame"], [60, 100, "The roof"]], sb: [[18, 40, "Squaring the logs"], [60, 80, "Shingles"]] };
const SBCH_B = { own: [], sb: [[0, 25, "Packing"], [25, 70, "The night train"], [70, 100, "Arriving in Bodø"]] };
function sbChapters(vid, mode) {
  const fill = list => { const out = []; let at = 0; for (const [a, b, t] of list) { if (a > at) out.push([at, a, " "]); out.push([a, b, t]); at = b; } if (at < 100) out.push([at, 100, " "]); return out; };
  if (mode === "NEVER" || !vid.sb.length) return vid.own;
  if (mode === "PREFER_ORIGINAL") return vid.own.length ? vid.own : fill(vid.sb);
  if (mode === "PREFER_SPONSORBLOCK" || !vid.own.length) return fill(vid.sb);
  const cuts = [...new Set([0, 100, ...vid.own.flatMap(c => [c[0], c[1]]), ...vid.sb.flatMap(c => [c[0], c[1]])])].sort((a, b) => a - b), out = []; // COMBINE
  for (let i = 0; i < cuts.length - 1; i++) { const m = (cuts[i] + cuts[i + 1]) / 2, c = vid.sb.find(c => c[0] <= m && m < c[1]) || vid.own.find(c => c[0] <= m && m < c[1]); const last = out[out.length - 1]; if (last && last[2] === c[2] && last[3] === c) last[1] = cuts[i + 1]; else out.push([cuts[i], cuts[i + 1], c[2], c]); }
  return out;
}
// Drawn on the watch page (New tab review: "sponsorblock typical colours are lacking ... both animations do almost the
// same thing"): the player's seekbar carries SponsorBlock's coloured segments (Sponsor green, Unpaid/Self promotion
// yellow, from the category colours) and the chapters' gaps; under it the chapters list, as the chapter title opens it.
// A chapter that comes from SponsorBlock carries SponsorBlock's mark, so which source each list uses can be read at a
// glance. Each video is held while the playhead runs through it.
const SBCH_SEGS = [["sponsor", 44, 52], ["selfpromo", 86, 92]];
SCN_HOLD.morphe_sb_chapters = 5200;
scen("sponsorblock", "sb_chapters", (box, v) => {
  const mode = String(v || "PREFER_ORIGINAL");
  box.innerHTML = device("port", pageRows(`<div class="plv7" style="height:52px;border-radius:2px;background:${ART[2]};position:relative;margin:-6px -6px 0;transition:background .3s">
      <div class="sbt7" style="position:absolute;left:4px;bottom:7px;font-size:5.5px;color:#fff;text-shadow:0 0 2px #000;white-space:nowrap">${part7(PARTS.player.time, "<span></span>", true)}${part7(PARTS.player.chapter, "<span></span>", true)}</div>
      <div class="sbk7" style="position:absolute;left:4px;right:4px;bottom:3px;height:2px"></div></div>
    <b class="sbn7" style="font-size:7px">Building a tiny cabin</b><div class="sbl7" style="display:grid;gap:2px;border-radius:4px;background:#1b1b1b;padding:3px"></div>`));
  const dev = box.querySelector(".dev"), bar = dev.querySelector(".sbk7"), [tm, ch] = dev.querySelector(".sbt7").children, list = dev.querySelector(".sbl7");
  const mark = `<span style="display:grid;place-items:center;width:7px;height:7px;border-radius:2px;background:#00d400;flex:none">${I("skip", "ico", 'style="width:5px;height:5px;fill:#000"')}</span>`;
  let chs = [];
  const fromSb = (vid, c) => vid.sb.some(x => x[0] === c[0] && x[1] === c[1] && x[2] === c[2]);
  const draw = (vid, art, title, len) => {
    chs = sbChapters(vid, mode);
    dev.querySelector(".plv7").style.background = ART[art]; dev.querySelector(".sbn7").textContent = title;
    const parts = chs.length ? chs : [[0, 100, ""]];
    bar.innerHTML = parts.map(([a, b]) => `<i style="position:absolute;top:0;bottom:0;left:calc(${a}% + ${a ? 1 : 0}px);width:calc(${b - a}% - ${a ? 1 : 0}px);background:rgba(255,255,255,.3)"></i>`).join("")
      + SBCH_SEGS.map(([k, a, b]) => `<i style="position:absolute;top:0;bottom:0;left:${a}%;width:${b - a}%;background:${sbColor("morphe_sb_" + k)}"></i>`).join("")
      + `<b class="sbp7" style="position:absolute;left:0;top:0;bottom:0;width:0;background:#ff0033"></b>`;
    const named = chs.filter(c => c[2].trim());
    list.innerHTML = `<b style="font-size:6px">Chapters</b>` + (named.length ? named.map(c => { const s = Math.round(c[0] / 100 * len); return `<div class="sbc7" data-a="${c[0]}" style="display:flex;gap:3px;align-items:center;font-size:5.5px;padding:1px 2px;border-radius:2px;transition:background .2s"><span style="color:#3ea6ff;width:12px">${Math.floor(s / 60)}:${String(s % 60).padStart(2, "0")}</span><span style="flex:1;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${c[2]}</span>${fromSb(vid, c) ? mark : ""}</div>`; }).join("") : `<span style="font-size:5.5px;color:#888">No chapters</span>`);
  };
  const play = (from, to, ms, len) => {
    const p = bar.querySelector(".sbp7"), t0 = performance.now();
    const step = () => { if (!p.isConnected) return; const k = Math.min(1, (performance.now() - t0) / (ms * scStretch)), x = from + (to - from) * k; p.style.width = x + "%"; const c = chs.find(c => c[0] <= x && x < c[1]); const s = Math.round(x / 100 * len); tm.textContent = `${Math.floor(s / 60)}:${String(s % 60).padStart(2, "0")}`; ch.textContent = c && c[2].trim() ? ` · ${c[2]}` : "";
      list.querySelectorAll(".sbc7").forEach(r => { r.style.background = c && +r.dataset.a === c[0] && c[2].trim() ? "#333" : ""; }); if (k < 1) requestAnimationFrame(step); };
    step();
  };
  draw(SBCH_A, 2, "Building a tiny cabin", 1122); at(0, KEEP); at(300, () => play(5, 95, 2000, 1122));
  // (the next video comes in, it doesn't replace the first in one step: pageTurn7)
  at(2600, () => { pageTurn7(dev, () => draw(SBCH_B, 4, "Night train to Bodø", 754)); play(5, 95, 2000, 754); });
  return "";
});
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { sbColor, inkOn, SB_BEHAVIOUR, SB_CATS };
expose({ sbColor: () => sbColor, inkOn: () => inkOn, SB_BEHAVIOUR: () => SB_BEHAVIOUR, SB_CATS: () => SB_CATS,
  SB_SEGS: () => SB_SEGS, SBCH_A: () => SBCH_A, SBCH_B: () => SBCH_B, sbChapters: () => sbChapters,
  SBCH_SEGS: () => SBCH_SEGS },
  { sbColor: v => (sbColor = v), inkOn: v => (inkOn = v), sbChapters: v => (sbChapters = v) });
