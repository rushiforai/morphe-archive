"use strict";
// Stories: SponsorBlock.
import "./miniplayer.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { P, I, SECTIONS, def, V, C } from "../core.js";
import { SCENES, playerWith } from "../scenes/shared.js";
import { SCN_HOLD, scen, device, scStretch, at, KEEP, miniVideo } from "./kit.js";

// ------------------------------------------------------------------ SponsorBlock
SECTIONS.splice(SECTIONS.findIndex(s => s.id === "captions") + 1, 0, { id: "sponsorblock", icon: "skip", title: "SponsorBlock", scopes: [["SPONSORBLOCK", null]] });
P.skip = "M6 18l8.5-6L6 6v12zM16 6v12h2V6h-2z";
// Segment categories: Morphe builds these rows in code (not in the patch's preference list), so the
// catalogue misses them. Keys, defaults and colours follow Settings.java.
// A segment category's colour (its own colour setting, else SponsorBlock's), and an ink that reads on it:
// the category's choices are filled with it in the list (Max, Nov 23: the colour showcased in its toggle)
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
  const noseg = !!V("morphe_sb_video_length_without_segments");
  const segs = on ? SB_CATS.filter(([k]) => SB_SEGS[k] && V("morphe_sb_" + k) !== "ignore").map(([k, , , col]) => `<i data-seg="${k}" style="position:absolute;left:${SB_SEGS[k][0]}%;width:${SB_SEGS[k][1]}%;top:0;bottom:0;background:${String(V("morphe_sb_" + k + "_color") || col).replace(/^#..(......)$/, "#$1")}"></i>`).join("") : "";
  const sbBtn = (k, icon, o) => C(k, `<div class="pbtn" style="width:32px;height:32px;border-radius:${sq ? 4 : 16}px">${I(icon)}</div>`, o);
  return playerWith({
    // (in the top row: SponsorBlockPatch adds both with addTopControl; Max, Dec 3, engine+ round 1)
    topButtons: on ? sbBtn("sb_create_new_segment", "plus", { also: "sb_create_new_segment_step" }) + sbBtn("sb_voting_button", "like") : "",
    segs: C("sb_enabled", segs, { also: "sb_video_length_without_segments", style: "position:absolute;inset:0" }),
    time: `3:12 / ${on && noseg ? `18:42 <span style="color:#9be89b">(16:50)</span>` : "18:42"}`,
    over: (on ? C("sb_compact_skip_button", `<div class="sbskip" style="display:flex;align-items:center;gap:6px;height:34px;padding:0 ${compact ? 10 : 14}px;border-radius:${r}px;background:rgba(0,0,0,.72);border:1px solid rgba(255,255,255,.25);font-size:12.5px;font-weight:500">${I("skip", "ico", 'style="width:18px;height:18px"')}${compact ? "Skip" : "Skip sponsor"}</div>`, { style: "position:absolute;right:12px;bottom:58px", also: "sb_square_layout" }) : `<div class="demo-label">SponsorBlock is off</div>`)
      + `<div class="finger" id="finger"></div>`,
  });
};
def("sponsorblock", "style", "sb_enabled sb_square_layout sb_compact_skip_button sb_video_length_without_segments");
def("sponsorblock", "vis", "sb_create_new_segment sb_voting_button");
def("sponsorblock", "style", SB_CATS.map(c => "sb_" + c[0]).join(" "));
def("sponsorblock", "style", "sb_create_new_segment_step");
scen("sponsorblock", "sb_toast_on_skip", (box, on) => {
  box.innerHTML = device("land", `${miniVideo(2)}<div class="msk" style="position:absolute;left:8%;right:8%;bottom:16%;height:3px;background:rgba(255,255,255,.3)"><i style="position:absolute;left:30%;width:25%;top:0;bottom:0;background:#00d400"></i><div class="mp" style="position:absolute;left:0;top:0;bottom:0;width:20%;background:#ff0033;transition:width .9s linear"></div></div>`);
  const dev = box.querySelector(".dev"), mp = dev.querySelector(".mp");
  at(200, () => { mp.style.width = "30%"; });
  at(1100, () => { mp.style.transition = "width .15s"; mp.style.width = "55%"; if (on) dev.insertAdjacentHTML("beforeend", `<div class="toastin" style="bottom:calc(16% + 7px);top:auto">Skipped sponsor</div>`); });
  // the notice sits above the seekbar, never on it (Max, round 4; the engine's pill-on-seekbar check), and no sentence
  // under the phones (Max, Nov 25, permanent)
  return "";
});
scen("sponsorblock", "sb_auto_hide_skip_button", (box, on) => {
  box.innerHTML = device("land", `${miniVideo(2)}<div class="sk" style="position:absolute;right:8px;bottom:22px;font-size:9px;background:rgba(0,0,0,.75);border:1px solid #666;border-radius:9px;padding:2px 7px;transition:opacity .4s">Skip sponsor ▸</div>`);
  const sk = box.querySelector(".sk");
  // it stays 1 s, then fades and the loop begins again (Max, Nov 30: 4.5 s was far too long)
  at(0, KEEP); if (on) at(1000 / scStretch, () => { sk.style.opacity = "0"; });
  return "";
});
SCN_HOLD.morphe_sb_auto_hide_skip_button = 1500; // a short round: the button is back about 1 s after it fades
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { sbColor, inkOn, SB_BEHAVIOUR, SB_CATS };
expose({ sbColor: () => sbColor, inkOn: () => inkOn, SB_BEHAVIOUR: () => SB_BEHAVIOUR, SB_CATS: () => SB_CATS,
  SB_SEGS: () => SB_SEGS },
  { sbColor: v => (sbColor = v), inkOn: v => (inkOn = v) });
