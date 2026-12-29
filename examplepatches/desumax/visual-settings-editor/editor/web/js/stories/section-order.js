"use strict";
// The section order with the sections the stories add.
import "./misc.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { $ } from "../dom.js";
import { esc, SECTIONS, hintOk, hintFailed, PREF, selected, section, defaults, V, design, cleanOf, shownTitle, NEG_WORD,
  clock } from "../core.js";
import { SCENES } from "../scenes/shared.js";
import { SC_HOLD, SC_FADE, SCN_HOLD, SCN, labAttr, cropCut, ENGINE, autoCrop, setScKey, cropOf, setScDrawing, fitDev,
  scSide, setScStretch, setScSide, setScAgain, scTold, setScTold, scTurns, setScTurns, setScPlaying, turnsPhone,
  SCN_TURNS, toldInside, setLiveRedraw, scCollect, setScCollect, startCollected } from "./kit.js";
import { TEMPLATE_CUSTOM, entriesFor } from "./version.js";
import { diffFlash } from "./fullscreen.js";
import { stageStale, renderStage } from "../list-menu.js";
import { sameVal } from "../list-controls.js";
import { stageEase, stageShut } from "../select.js";

// ------------------------------------------------------------------ section order with the new ones
{
  const order = ["player", "endscreen", "seekbar", "fullscreen", "flyout", "captions", "sponsorblock", "playback", "behaviour", "watch", "description", "ambient", "comments", "danmaku", "miniplayer", "feed", "channel", "explore", "shorts", "nav", "ads", "look", "ghost", "snackbar", "discord", "dearrow", "misc", "new"];
  const all = [...SECTIONS]; SECTIONS.length = 0;
  order.forEach(id => { const s = all.find(x => x.id === id); if (s) SECTIONS.push(s); });
}

// Every scenario plays for SC_TOTAL as an Off / On comparison, whatever the setting is set to now.
// A short story is slowed down (up to 1.6x) and played again if there is time; a list setting
// compares its default with the chosen value (or the first other value when it is on the default).
const SC_TOTAL = 11000;
// The white line under the phones is a scenario's return value or setFoot. It is hidden when the story
// is told by a message inside the phones (toldInside) and for every key in FOOT_OFF: the one list of
// lines taken out as redundant. tools/captions.js writes every line each comparison renders (blue line,
// white lines per side, messages in the phones) with the ones that look like repeats flagged, so a
// redundant line is found from that list and its key added here, instead of a blanket rule.
const FOOT_OFF = new Set([
  "morphe_fullscreen_video_scale_button_fullscreen_only", // the button is there or not, in each turn of the phone: drawn (no white sentences)
  "morphe_auto_translate_additional_languages", // "More languages in the auto-translate list": the list is drawn
  "morphe_open_channel_of_live_avatar", // "The avatar opens the channel": the channel page opens in the phone
  "morphe_shorts_player_type", // "Opens in the Shorts player": the Off / On labels say it
  "morphe_custom_filter", // "No custom filter": the labels and the drawing say it
  "morphe_swipe_haptic_feedback", // the buzz icon on each phone says it
  "morphe_navigation_bar_animations", // the tab change is drawn
  "morphe_seek_notification_media_prev_next", // the buttons and their -10 s / +10 s say it
  "morphe_show_menu_icons", // the icons are drawn
  "morphe_continue_watching_prompt", // the prompt, the countdown and the phone's own message say it
  "morphe_disable_auto_hide_navigation_bar", // the bar staying or sliding away is drawn
  "morphe_disable_player_popup_panels", // the panels jumping open or waiting, and the phones' messages, say it
  "morphe_download_force_4k", "morphe_sb_auto_hide_skip_button", "morphe_disable_fullscreen_ambient_mode", // the phones say it
  "morphe_hide_comments_preview_comment_cards", "morphe_sanitize_comments_highlighted_search_links", // the button and the link are drawn: no white lines, the phones get the room
]);
let askOnly = false; // drawing only the default side while the other waits for a choice
const SCN_NO_FLASH = new Set(["morphe_disable_drc_audio_stream", "morphe_post_buttons_layout", "morphe_enhanced_ambient_mode_smoothing", "morphe_enhanced_ambient_mode_dim_duration"]); // its differences are the whole text card: no blue flash
const SCN_SELF_DUO = new Set(["morphe_video_bookmarks_library", "morphe_shorts_like_photo_file", "morphe_disable_player_popup_panels", "morphe_playback_buffer_size", "morphe_skip_silence_minimum_pause", "morphe_hide_account_menu_filter_strings", "morphe_hide_feed_flyout_menu_filter_strings", "morphe_hide_comments_carousel_filter_strings", "morphe_hide_channel_tab_filter_strings", "morphe_hide_keyword_content_phrases", "morphe_hide_keyword_content_about_whole_words", "morphe_series_tracker_completion", "morphe_ghost_play_view_history", "morphe_ghost_play_manage_channels", "morphe_video_effects_custom"]); // one phone that tells all values itself (a text: what it holds now)
// a picture drawn for both sides at once that still plays its story more than once a round (Match whole
// words played once and then stood still; it loops 3 times)
const SCN_RUNS = { morphe_hide_keyword_content_about_whole_words: 3 };
const DUO_OTHER = { morphe_hold_gesture_launcher_actions: "SCREENSHOT,TIMESTAMP_URL", morphe_shorts_like_photo: "PHOTO", morphe_shorts_seekbar_position: "MOVED", morphe_shorts_seekbar_position_percent: 50, morphe_shorts_seekbar_side_margin: 48, morphe_shorts_like_photo_size: 145, morphe_watched_video_percentage: 50, morphe_daily_video_limit_max: 3, morphe_video_effect: "Black and white", morphe_glass_menus_opacity: 80, morphe_glass_menus_blur: 60, morphe_glass_menus_dim: 60, morphe_live_chat_translate_color: "#FACC15", morphe_speed_tap_and_hold: 4, morphe_quick_actions_top_margin: 24, morphe_niconico_comments_max_length: 30, morphe_enhanced_ambient_mode_smoothing: 15, morphe_enhanced_ambient_mode_dim_duration: 0,
  // far apart until the slider is moved (seekbar stories need "more difference on the comparison")
  morphe_replay_video_seconds: 15, morphe_replay_video_slow_seconds: 6, morphe_replay_video_speed: .25,
  // free text: the default label against another one (both phones drew "Watch on YouTube")
  morphe_discord_rpc_button_label: "Watch with me", morphe_discord_rpc_custom_activity_name: "{video.name} by {channel.name}", morphe_music_playlist_words: "music" };
const DUO_UNIT = { morphe_seek_notification_media_rewind_length: " s", morphe_seek_notification_media_fast_forward_length: " s", morphe_shorts_seekbar_position_percent: " %", morphe_shorts_seekbar_side_margin: " dp", morphe_shorts_like_photo_size: " %", morphe_glass_menus_opacity: " %", morphe_glass_menus_blur: " dp", morphe_glass_menus_dim: " %", morphe_quick_actions_top_margin: " dp", morphe_niconico_comments_max_length: " characters", morphe_enhanced_ambient_mode_smoothing: " s", morphe_enhanced_ambient_mode_dim_duration: " s", morphe_replay_video_seconds: " s", morphe_replay_video_slow_seconds: " s" }; // the slider's unit on its Off / On labels
// a slider Morphe shows divided (Light smoothing: 0 to 30 stored, 0.0 to 3.0 s shown, its SeekBarConfig divisor)
const duoShown = (k, v) => { if (k === "morphe_hold_gesture_launcher_actions") { const n = String(v || "").split(",").filter(Boolean).length; return n === 1 ? "1 action" : `${n || "No"} actions`; } const dv = DUO_UNIT[k] && PREF[k].range && PREF[k].range.divisor; return dv > 1 && isFinite(Number(v)) ? String(Number(v) / dv) : String(v); };
// Short words beside the phones where Morphe's option names don't read as a contrast on their own
// ("Default" next to "Disabled, always show the autoplay countdown"). Only the comparison
// labels change; the list keeps Morphe's names.
const DUO_LABEL = {
  morphe_live_chat_translate_text_color: { none: "As the message" },
  // (two rows that open a studio of Morphe's and hold no value: the picture without it and one made with it)
  morphe_shorts_like_photo: { "": "Red heart", null: "Red heart", undefined: "Red heart", PHOTO: "Your photo" }, morphe_shorts_seekbar_position: { "": "Bottom", null: "Bottom", undefined: "Bottom", MOVED: "Moved up" },
  morphe_hold_gesture_launcher_actions: { "SCREEN_LOCK,LOOP,SCREENSHOT,WATCH_LATER": "Default" },
  morphe_music_playlist_words: { "": "No words" }, morphe_dearrow_icon: { TITLES: "Titles", THUMBNAILS: "Thumbnails", TITLES_AND_THUMBNAILS: "Both" },
  morphe_continue_watching_prompt: { DEFAULT: "Asks to continue", DISABLED: "Never asks", ALWAYS_COUNTDOWN: "Countdown only" },
  // (Morphe's names say the tap and the long press, three lines in a pill; the story shows both)
  morphe_settings_button: { MORPHE_SETTINGS: "Tap: Morphe", APP_SETTINGS: "Tap: YouTube" }, morphe_toolbar_settings_button: { MORPHE_SETTINGS: "Tap: Morphe", APP_SETTINGS: "Tap: YouTube" },
  morphe_niconico_comments_max_length: { 100: "No limit" }, // Settings.NICONICO_COMMENTS_MAX_LENGTH_NO_LIMIT
};
// a choice's label under its phone (a choice named "version - what it brings back" is labelled by its version, as its phone
// shows it: the whole name was cut off over the phone, Spoof app version target)
const duoLabel = (k, v, ents = entriesFor(k)) => { const short = l => l && /^\d[\d.]*\d - /.test(l) ? l.split(" - ")[0] : l;
  // (a text of one's own in a list that ends with Custom, Discord's First line: "Custom", as its pill, not the raw placeholders)
  return DUO_LABEL[k]?.[v] || short(ents.find(e => sameVal(e.value, v))?.label) || (TEMPLATE_CUSTOM.has(k) ? "Custom" : duoShown(k, v) + (DUO_UNIT[k] || (/speed/.test(k) ? "×" : ""))); };
// The room every label of a list setting keeps beside its phone: the default choice's label, which every pair
// shows under its left phone. Each label keeps that room, unseen (preview.css span[data-sz]), so the pair is drawn
// at one size whatever choice is compared (Max, Dec 8, Show SponsorBlock chapters: "the second loop changes the
// scale of the two phones, this is not allowed ... the rest like text must adapt to the space provided"), and the
// phones as large as that pair gets: a longer choice's words get smaller inside it (kit.js fitDuoText), they don't
// take the phones' room (Max, Dec 9: "no, maximize the phone sizes. work on reducing pill size/width and text size
// inside the pill"; the longest choice's room had drawn every pair 15 % smaller). A list of 3 to 12 choices; an
// on/off setting has its two words and needs none.
const DUO_SIZER_MAX = 12;
function duoSizer(k) {
  const p = PREF[k]; if (!p || p.type === "boolean") return "";
  const ents = entriesFor(k); if (ents.length < 3 || ents.length > DUO_SIZER_MAX) return "";
  const labs = ents.map(e => String(duoLabel(k, e.value, ents))), d = String(duoLabel(k, defaults[k], ents));
  // beside the phones the room is as narrow as its longest word (preview.css): the longest word of any choice, so no
  // choice has a word wider than the room
  const word = labs.join(" ").split(/\s+/).reduce((a, b) => b.length > a.length ? b : a, "");
  return d.split(/\s+/).some(w => w.length >= word.length) ? d : d + " " + word;
}
function duoValues(k, prev) {
  const p = PREF[k];
  // an on/off setting is compared under the same words, on the same sides, as its card's toggle
  // (Hide | Show for "Hide X" in the clean design: Hide on the left drawing it hidden), never Off | On
  // with the sides swapped
  if (p.type === "boolean") {
    const c = design === "clean" && cleanOf(k);
    if (!c) return [[false, "Off"], [true, "On"]];
    const [l0, l1] = c.labels; return NEG_WORD.has(l0) ? [[false, l0], [true, l1]] : [[true, l1], [false, l0]];
  }
  const ents = entriesFor(k), lab = v => duoLabel(k, v, ents);
  const d = defaults[k], cur = V(k);
  if (scLive && typeof d === "number" && sameVal(cur, d)) return [[d, lab(d)], [d, lab(d)]]; // (a wheel in hand: its own value, never an example)
  // a clearer contrast than the next step up for a few settings (2x vs 4x speed)
  if (DUO_OTHER[k] !== undefined && sameVal(cur, d) && (prev === undefined || sameVal(prev, d))) return [[d, lab(d)], [DUO_OTHER[k], lab(DUO_OTHER[k])]];
  // (a whole-number setting gets a whole number: Auto-hide delay, 5 s, was compared with 7.5 s, Dec 2)
  const whole = /^(integer|long)$/.test(p.type), up = n => whole ? Math.max(Math.round(n * 1.5), n + 1) : Math.round(n * 150) / 100;
  const other = ents.length ? ents.find(e => !sameVal(e.value, d))?.value : typeof d === "number" ? up(d) : undefined;
  const r = !sameVal(cur, d) ? cur : prev !== undefined && !sameVal(prev, d) ? prev : (other ?? cur);
  return [[d, lab(d)], [r, lab(r)]];
}
// A slider whose setting has a comparison redraws it while it moves (Quick actions top margin
// didn't follow the slider; neither did any other slider with a comparison, not even on release). One redraw a
// frame; scLive tells a story it is being redrawn for a slider step, so it can skip its opening motion.
let scLive = false, liveRaf = 0;
// A slider's picture that follows the finger: where its moving part is drawn at this moment, so the next
// value glides on from there (not from the last value it was heading to) and a fast drag reads as one
// smooth movement (dragging Quick actions top margin cut from the 24 dp example, then glided
// in steps). Returns [from, to] while the slider moves, undefined otherwise.
const liveGlides = {}, LIVE_GLIDE_MS = 260, liveEase = t => 1 - (1 - t) ** 3; // matches LIVE_GLIDE_EASE
const LIVE_GLIDE_EASE = "cubic-bezier(.33,1,.68,1)";
function liveGlide(k, v) {
  const id = k + "|" + (scSide ? scSide.i : 0), g = liveGlides[id], now = performance.now();
  const at = g ? g.from + (g.to - g.from) * liveEase(Math.max(0, Math.min(1, (now - g.t0) / LIVE_GLIDE_MS))) : v;
  liveGlides[id] = { from: scLive ? at : v, to: v, t0: now };
  return scLive && g ? [at, v] : undefined;
}
const glideFresh = k => { for (const i of [0, 1]) delete liveGlides[k + "|" + i]; }; // (a story just opened has not moved yet: nothing to glide back from)
const glides = k => k + "|0" in liveGlides || k + "|1" in liveGlides; // (its picture follows the finger from where it stands)
function liveScenario(k, before) {
  cancelAnimationFrame(liveRaf);
  liveRaf = requestAnimationFrame(() => { liveRaf = 0; if (selected !== k || !SCN[k]) return; scLive = true; setLiveRedraw(true); try { playScenario(k, before === undefined || sameVal(before, V(k)) ? undefined : before); } finally { scLive = false; setLiveRedraw(false); } });
}
// How many times a story plays in one comparison round. A round fits as many as leave each its body at least
// 1.45 times; a story too long for two that way still plays twice when two fit at its own pace (Dec 11, Max:
// Save and restore brightness "should be looping, instead it's shown only once with a long cooldown at the end":
// at one run a 3.8 s story was stretched to its cap and then stood still for the rest of the 11 s round).
const loopRuns = L => { const n = Math.floor(SC_TOTAL / (L * 1.45)); return n >= 2 ? n : Math.max(1, Math.floor(SC_TOTAL / (L + 400))); };
// An animation started from code runs on after its part is taken off the page, and the page draws every frame for it (the
// progress line for the rest of its 11 s, the Gradient loading screen's shimmer for good). drawOver(box, draw): draw changes
// what box holds, and the animations of the parts it took away end. (Listed before, as a removed part tells of none, and
// ended after: a part that draw keeps, or reads to go on from, moves on.)
function drawOver(box, draw) {
  const was = box.firstChild ? box.getAnimations({ subtree: true }) : [];
  try { return draw(); } finally { was.forEach(a => { if (!a.effect.target.isConnected) a.cancel(); }); }
}
// An icon in the middle of a round button is drawn as large as the button, with room around it: both then start on the same
// pixel. As a smaller box it was rounded to a pixel of its own, half a step off the middle (Max, Dec 28: "center the play
// button better and in other similar instances").
const MIDDLE = /place-items:\s*center|align-items:\s*center;.*justify-content:\s*center|justify-content:\s*center;.*align-items:\s*center/;
const middleIcons = box => box.querySelectorAll('svg.ico[viewBox="0 0 24 24"]').forEach(i => {
  const p = i.parentElement, s = p.style, w = parseFloat(s.width), h = parseFloat(s.height), n = parseFloat(i.style.width);
  if (!(w > n && h > n && n === parseFloat(i.style.height)) || !/^[\d.]+px$/.test(s.width) || !/^[\d.]+px$/.test(s.height) || s.padding || s.border || !MIDDLE.test(s.cssText) || p.textContent.trim() || [...p.children].some(e => e !== i && !e.classList.contains("gb7"))) return;
  const u = 24 / n; i.setAttribute("viewBox", `${12 - w * u / 2} ${12 - h * u / 2} ${w * u} ${h * u}`); i.style.width = w + "px"; i.style.height = h + "px";
});
function playScenario(k, prevValue) {
  const fn = SCN[k]; if (!fn) return;
  if (!hintOk(k, V(k), prevValue === undefined ? V(k) : prevValue, ...duoValues(k, prevValue).map(s => s[0]))) return; // a value without a story: shown plainly (core.js)
  clock.start("scenario"); clock.stop("steps");
  const canvas = $("canvas"); const stick = $("stick");
  // a tab with no preview opens the preview area for the comparison; stopping it closes the area again
  // (the comparison loops now, so there is no end of story to do it)
  // (it eases open and shut: stageEase, select.js)
  const shutting = stick.classList.contains("stageshut"), opens = shutting || stick.hidden || stick.classList.contains("noscene");
  if (opens) {
    stick.hidden = false; stick.classList.remove("noscene", "stageshut"); $("stage").innerHTML = `<div style="height:320px"></div>`;
    scClose = () => { if (!SCENES[section]) stageShut(); };
  }
  // (after the comparison is drawn: it is measured in the preview at its full height)
  const easeOpen = () => { if (opens && scClose) stageEase(shutting ? document.querySelector(".stagebox").offsetHeight : 0); };
  // the comparison draws inside the preview as it is: the preview area never grows for it
  // (shown first: drawOver has the page's look worked out, and a canvas just told to fade out would start to)
  canvas.classList.add("show");
  drawOver(canvas, () => { canvas.innerHTML = `<div class="cap"><b>${esc(shownTitle(k))}</b></div><div class="sit"></div><div class="scbox" style="display:grid;place-items:center"></div><div class="foot"></div><div class="prog"></div>`; });
  const box = canvas.querySelector(".scbox"), self = SCN_SELF_DUO.has(k);
  // no title line in any comparison, the phones get that height (the selected card already names it);
  // the ones that draw both sides in one picture (SCN_SELF_DUO) used to keep it: a white title over
  // the phones that no other comparison has (Player popup panels)
  canvas.querySelector(".cap").remove();
  canvas.classList.add("nocap");
  const L = SCN_HOLD[k] || SC_HOLD, runs = SCN_RUNS[k] || (self ? 1 : loopRuns(L));
  const slot = SC_TOTAL / runs, stretch = Math.max(1, Math.min(1.6, (slot - 400) / L));
  let vals = duoValues(k, prevValue);
  // A list setting with several choices, on its default (tapping the card or its value, or picking the
  // default again after another choice): instead of guessing which choice to compare, the right side
  // asks. The story starts once another one is picked. Picking a choice in the list itself compares
  // straight away. (Dec 9, Max: back on the default it used to keep the last choice's phone and its
  // green label, "when the default option is selected [they] should disappear")
  const d = defaults[k], choices = entriesFor(k).filter(e => !sameVal(e.value, d));
  const ask = !self && PREF[k].type !== "boolean" && choices.length > 1 && sameVal(V(k), d);
  let drawn = 0; // draws since this call: only the first one, opened by selecting the card, is not scAgain
  const draw = () => {
    setScAgain((drawn++ > 0 && !ENGINE.film) || prevValue !== undefined || scLive);
    clock.start("steps"); setScKey(k); setScPlaying(k + "=" + JSON.stringify(vals) + (askOnly ? "?" : "")); setScStretch(stretch); setScTold(toldInside(fn) || FOOT_OFF.has(k)); setScTurns(turnsPhone(fn) || SCN_TURNS.has(k)); canvas.classList.toggle("turns7", scTurns); setScCollect([]);
    setScDrawing(true);
    let failed = null;
    try { drawOver(box, () => { drawSides(); middleIcons(box); }); } catch (err) { failed = err; } finally { setScDrawing(false); setScKey(null); const list = scCollect; setScCollect(null); if (!failed) startCollected(list); }
    if (failed) { hintFailed(k, failed); stopScenario(); return false; } // the story broke on this build's data: the comparison closes, the editor goes on (false: and no round after it is booked)
    if (!scTurns) autoCrop(box);
    fitDev();
    if (!self && !SCN_NO_FLASH.has(k) && !scLive) diffFlash(box); // a slider step redraws without a flash (it read as starting over)
  };
  // The waiting side, drawn with the pair (before it is laid out, so the pair is laid out once with it:
  // Nov 24, the second report: it was added after, and the layout picked without it, labels beside
  // the phones, stayed for the whole wait). The request sits in an outline the shape of the default
  // side's phone, a faded half phone too when that one is (CROP7), not as a label beside it.
  const askSide = cell => {
    // its label keeps its room, unseen, so the outline sits level with the phone beside it
    cell.querySelector("span").style.visibility = "hidden";
    const dev = box.querySelector(".dl7 .dev"), c = cropOf(dev), dw = dev ? dev.style.width : "92px", dh = dev ? dev.style.height : "172px";
    cell.querySelector(".side").innerHTML = `<div class="ask7${c ? " ask" + c + "7" : ""}" style="width:${dw};height:${c ? `calc(${dh} - ${cropCut(dev)}px)` : dh}"><span>Choose an option</span></div>`;
  };
  const drawSides = () => {
    if (self) {
      const foot = fn(box, V(k), prevValue);
      if (foot && !scTold) canvas.querySelector(".foot").textContent = foot;
    } else {
      const sz = duoSizer(k), len = l => sz ? sz.length : String(l).length; // (every label the size class of the room it keeps)
      box.innerHTML = `<div class="duo7 gen">${vals.map(([, l], i) => `<div class="dl7"><span ${labAttr(l, `${NEG_WORD.has(String(l)) ? "neg" : i ? "on" : ""} ${len(l) > 14 ? "xlong" : len(l) > 8 ? "long" : ""}`)}${sz ? ` data-sz="${esc(sz)}"><span class="dlx7">${esc(l)}</span>` : `>${esc(l)}`}</span><div class="side"></div><div class="sf7"></div></div>`).join("")}</div>`;
      box.querySelectorAll(".dl7").forEach((cell, i) => {
        if (i && askOnly) return askSide(cell); // waiting for a choice: an outline instead of the right phone (see below)
        const side = { i, foot: cell.querySelector(".sf7") };
        setScSide(side);
        try { const ft = fn(cell.querySelector(".side"), vals[i][0], vals[1 - i][0]); if (ft && !scTold && !side.foot.textContent) side.foot.textContent = ft; }
        finally { setScSide(null); }
      });
    }
  };
  // The comparison plays over and over while its setting stays selected; selecting
  // another setting or leaving the tab stops it (stopScenario). The progress line shows each round.
  const round = (first) => {
    if (!first && draw() === false) return;
    for (let r = 1; r < runs; r++) clock.after("scenario", (first ? SC_FADE : 0) + r * slot, draw);
    // each round's line replaces the last one's (it ran on for a frame under the new one: tools/fuzz, Dec 1)
    const pg = canvas.querySelector(".prog"); if (pg._round) pg._round.cancel();
    pg._round = pg.animate([{ transform: "scaleX(0)" }, { transform: "scaleX(1)" }], { duration: SC_TOTAL, delay: first ? SC_FADE : 0, fill: "forwards" });
    clock.after("scenario", (first ? SC_FADE : 0) + SC_TOTAL, () => round(false));
  };
  const start = () => { if (draw() !== false) round(true); };
  if (!ask) { start(); easeOpen(); return; }
  // the default side is drawn as its first frame and held; the other side waits, empty, until a
  // choice is picked on the setting's pills in the list (which plays the comparison)
  // the default side plays its whole story and stays on its last frame (it used to freeze on its first
  // frame, which cut the story short: the Shorts quality badge never appeared)
  // (it plays again and again too, while it waits)
  const askRound = () => {
    let drew; askOnly = true; try { drew = draw(); } finally { askOnly = false; }
    if (drew !== false) clock.after("scenario", slot, askRound);
  };
  askRound(); easeOpen();
  document.querySelectorAll(`#list [data-row="${k}"] .ctl .opt`).forEach(o => { o.classList.remove("nudge7"); void o.offsetWidth; o.classList.add("nudge7"); });
}
let scClose = null;
function stopScenario() {
  clock.stop("scenario"); clock.stop("steps"); cancelAnimationFrame(liveRaf); $("canvas").classList.remove("show");
  clock.after("scenario", 500, () => drawOver($("canvas"), () => $("canvas").replaceChildren())); // faded out: its drawings, and the loops that run while they are on the page, go (a new comparison drops this)
  if (scClose) { const c = scClose; scClose = null; c(); }
  if (stageStale) renderStage(); // the redraw skipped while the comparison covered the preview
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { DUO_OTHER, DUO_UNIT, duoValues, scLive, LIVE_GLIDE_MS, LIVE_GLIDE_EASE, liveGlide, glideFresh, glides,
  liveScenario, playScenario, stopScenario };
expose({ SC_TOTAL: () => SC_TOTAL, FOOT_OFF: () => FOOT_OFF, askOnly: () => askOnly, SCN_NO_FLASH: () => SCN_NO_FLASH,
  SCN_SELF_DUO: () => SCN_SELF_DUO, SCN_RUNS: () => SCN_RUNS, DUO_OTHER: () => DUO_OTHER, DUO_UNIT: () => DUO_UNIT,
  duoShown: () => duoShown, DUO_LABEL: () => DUO_LABEL, duoLabel: () => duoLabel, DUO_SIZER_MAX: () => DUO_SIZER_MAX,
  duoSizer: () => duoSizer, duoValues: () => duoValues, scLive: () => scLive, liveRaf: () => liveRaf,
  liveGlides: () => liveGlides, LIVE_GLIDE_MS: () => LIVE_GLIDE_MS, liveEase: () => liveEase,
  LIVE_GLIDE_EASE: () => LIVE_GLIDE_EASE, liveGlide: () => liveGlide, glideFresh: () => glideFresh,
  glides: () => glides, liveScenario: () => liveScenario, loopRuns: () => loopRuns, drawOver: () => drawOver,
  MIDDLE: () => MIDDLE, middleIcons: () => middleIcons, playScenario: () => playScenario, scClose: () => scClose,
  stopScenario: () => stopScenario },
  { askOnly: v => (askOnly = v), duoSizer: v => (duoSizer = v), duoValues: v => (duoValues = v),
  scLive: v => (scLive = v), liveRaf: v => (liveRaf = v), liveGlide: v => (liveGlide = v),
  liveScenario: v => (liveScenario = v), drawOver: v => (drawOver = v), playScenario: v => (playScenario = v),
  scClose: v => (scClose = v), stopScenario: v => (stopScenario = v) });
