"use strict";
// Off / On comparison animations: the kit (scen, the canvas, phones, finger, captions helpers).
import "./plan-framing.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { $ } from "../dom.js";
import { cssNum } from "../motion.js";
import { I, esc, ART, A, PREF, selected, NEEDS, V, shown, NEG_WORD, clock } from "../core.js";
import { PARTS } from "../parts.js";
import { PLAN_FRAMING, PLAN_PILLS, PLAN_UNDER, PLAN_FADE, PLAN_FADE_LOW } from "./plan-framing.js";
import { inVersion } from "./version.js";

// ------------------------------------------------------------------ scenario animations (standard canvas)
// Every scenario uses the same frame: fade the preview to black (220 ms), caption top-left with the
// setting and its new state, device illustration in the middle, one-line outcome at the bottom,
// a progress line, then fade back (220 ms). Body length is SC_HOLD.
const SC_FADE = 220, SC_HOLD = 3000;
const SCN_HOLD = {}; // per-scenario body length when a story needs longer than SC_HOLD
// Settings whose story acts away from their parent's part in the preview (a feed thumbnail, an alert), so
// selecting them doesn't flash that part (Feed thumbnail like count flashed the dislike count)
const AWAY = new Set();
const SCN = {};
// list values Morphe added that a story already draws (Auto captions visibility's Default was drawn, yet
// still said "Preview unsupported yet"): key -> Set of values; such a value keeps its New tag but gets no toast
const SCN_KNOWS = {};
const scen = (section, keys, fn) => keys.split(/\s+/).forEach(k => { A["morphe_" + k] = { section, kind: "scenario" }; SCN["morphe_" + k] = fn; });
// Device illustration. Content that depends on orientation goes in .dv-video (the player area)
// and .dv-below (the page under the player); CSS lays both out for .port and .land, so a
// scenario can rotate the phone with rotate() and nothing ends up covering anything else.
const DEV_SIZE = { port: [92, 172], land: [190, 108], duo: [206, 186] };
// Two phones side by side (stock on the left, the setting on the right), scaled together as one.
// sides: [[value, label], [value, label]] from duoValues, so the words and sides match the card's toggle
// a hand-built pair: the same markup as a generated one, so it is laid out the same way (labels beside it)
// A pair label that is a colour code (Translated text color: "#38BDF8") is drawn in that colour, its words black or
// white, whichever reads ("the background should be their colour code and text in black/white").
// Morphe reads it with Color.parseColor: #RRGGBB or #AARRGGBB.
const labLook = l => {
  const m = /^#(?:([0-9a-f]{2}))?([0-9a-f]{6})$/i.exec(String(l).trim()); if (!m) return null;
  const n = parseInt(m[2], 16), lin = c => { c /= 255; return c <= .04045 ? c / 12.92 : ((c + .055) / 1.055) ** 2.4; };
  const lum = .2126 * lin(n >> 16) + .7152 * lin(n >> 8 & 255) + .0722 * lin(n & 255);
  return { bg: "#" + m[2], ink: lum > .179 ? "#000" : "#fff" };
};
const labAttr = (l, cls) => { const c = labLook(l); return c ? `class="hex7" style="background:${c.bg};color:${c.ink}"` : `class="${cls}"`; };
// An outcome told under its phone as an info pill (black, with the edge of the pills under phones), not as a white
// sentence (Autoplay Shorts: "make the info pills slightly smaller and with outline of the pill box").
// A story returns footPill(words) instead of the words.
// One info pill under the whole pair, for words that hold for both phones (Navigation bar animations: "the slowed down
// animation is a single pill under both phone previews, both should be slowed, to be comparable", Max, Dec 10)
const pairPill = t => { if (!scSide || scSide.i === 0) { const el = document.querySelector("#canvas .foot"); if (el && !el.querySelector(".fp7")) el.innerHTML = `<span class="fp7">${esc(t)}</span>`; } return ""; };
const footPill = t => { if (scSide && scSide.foot) scSide.foot.innerHTML = `<span class="fp7">${esc(t)}</span>`; return ""; };
const duo7 = (left, right, sides = [[false, "Off"], [true, "On"]]) => `<div class="duo7 gen">${[left, right].map((html, i) => `<div class="dl7"><span ${labAttr(sides[i][1], NEG_WORD.has(sides[i][1]) ? "neg" : i ? "on" : "")}>${esc(sides[i][1])}</span><div class="side">${device("port", html)}</div><div class="sf7"></div></div>`).join("")}</div>`;
// The faded half phone. Two whole upright phones side by side are narrow and
// tall: the preview's height limits them and most of its width stays black. A story whose point sits
// in the top part of the screen (or the bottom part) shows only that part: the rest of the phone fades
// out and takes no room, so the pair is drawn about a third larger. The phone keeps its whole drawing
// (92 x 172, every position in a story stays as it was); only CROP_CUT px of it, at the far end, is
// cut away (preview.css .crop7). Turned on its side the phone is whole again, the cut sliding away
// with the turn. Message pills stay in the part that is shown (devBand, keepPillIn, pillOffText).
// The stories are listed here, by setting, not at each story: one list, one place to add or take out.
// Never a story that swipes whole Shorts (.sv7): the swipe is the story, top to bottom.
// Not for stories that turn the phone with turn() / turnTo() (their slot is sized for the whole phone);
// rotate() is fine.
const CROP_CUT = cssNum("--crop-cut"), CROP_FADE = cssNum("--crop-fade"); // --cut7 and --fade7 of a portrait phone (preview.css take them from base.css)
// a story whose phone keeps more of its lower half: a shorter cut (Remove viewer discretion
// dialog, its messages even lower, under the dialog)
// the same for parts that reached into the fade (Nov 29 17:11, found by the faded rule once it allowed 2 px)
// (Download post images: its messages in the black part under the post)
// (Search within channel: less of its bottom faded)
const CROP_CUT_OF = { morphe_post_image_download: 16, morphe_animate_search_cursor: 16, morphe_hide_status_bar_avoid_cutout: 16, morphe_custom_branding_icon: 16, morphe_channel_search: 20, morphe_remove_viewer_discretion_dialog: 20, morphe_dearrow_connection_toast: 24, morphe_hide_comments_none_yet: 24, morphe_custom_filter: 38, morphe_override_youtube_music_buttons: 38 };
const cropCut = dev => (dev && +dev.dataset.cut) || CROP_CUT;
// The animation engine's decisions (an experimental engine, not in this repo: docs/ARCHITECTURE.md), each
// switched on only once it is approved side by side with today. framing: an upright pair's fade comes
// from PLAN_FRAMING (generated from what each story draws) instead of CROP7 and CROP_CUT_OF; its depth is
// picked at the preview's own size (planCut, in fitDev). pills: in a pair of faded or landscape phones, the
// outcome pills PLAN_PILLS names go under their phone, one per phone (pillsUnder, below).
const ENGINE = { framing: false, pills: false, pillsAll: false, film: false }; // film: every round plays as the first (the review films show one later round)
// The stories whose engine framing and pills are approved and drawn that way for good (review of Dec 12, step enginedec12).
const ENGINE_ON = new Set(["morphe_copy_select_text", "morphe_live_chat_translate_copy_button"]);
const framed = k => ENGINE.framing || ENGINE_ON.has(k), piled = k => ENGINE.pills || ENGINE_ON.has(k);
const MIN_CUT = 16; // a cut under this is not made (the engine uses the same)
const DEEP_GAIN = 1.15; // how much larger a fade deeper than today's must draw the pair (planCut)
// the engine puts the Off / On labels on top only when that draws the phones at least as large (fitDev): smaller
// phones are never the price (Show in picture-in-picture and Show connection error alerts: "this reduces
// the size of the preview phones, forbidden"; it was .88, from the Dec 2 verdicts on labels beside the phones)
const TOP_COST = 1;
const planOf = orient => scKey && framed(scKey) && orient === "port" && PLAN_FRAMING[scKey] || null;
const CROP7 = {};
("hide_artist_cards hide_channel_buttons hide_get_premium_button hide_handle hide_help_feedback_menu "
  + "hide_history_shelf hide_image_shelf hide_invite_to_message_card hide_latest_videos_button "
  + "hide_notify_me_button hide_search_term_thumbnails hide_show_more_button hide_subscribed_channels_bar "
  + "hide_subscribed_channels_bar_names subscribed_channels_bar hide_unavailable_videos_hidden_banner hide_web_search_results hide_you_may_like_section "
  + "hide_floating_microphone_button playlist_hide_removal_snackbar hide_aislist_blocklist_home hide_aislist_blocklist_search "
  + "hide_aislist_warnlist_home hide_aislist_warnlist_search hide_filter_bar_in_comments hide_filter_bar_in_history "
  + "hide_filter_bar_in_related_videos hide_filter_bar_in_search hide_keyword_content_comments hide_keyword_content_home hide_keyword_content_subscriptions hide_keyword_content_search hide_keyword_content_posts hide_channel_tab "
  + "override_youtube_music_buttons settings_search_history series_tracker hide_toolbar_microphone_button "
  + "hide_subscribers_community_guidelines hide_comments_carousel hide_comments_none_yet disable_layout_updates "
  + "fix_status_bar_layout spoof_app_version theme_color_change_foreground custom_filter bypass_ambient_mode_restrictions "
  + "enhanced_ambient_mode_dim_while_scrolling fix_transcript hide_comments_preview_comment_cards sanitize_comments_highlighted_search_links "
  + "hide_shorts_channel hide_shorts_history hide_shorts_notifications hide_shorts_search hide_shorts_subscriptions "
  + "autoplay_control disable_playlist_autoplay do_not_remember_loop_video "
  + "seek_notification_media_prev_next notification_media_prev_next force_original_audio remember_live_stream_position video_delay_bluetooth_only "
  + "disable_playback_speed_music shorts_quality_default_mobile shorts_quality_default_wifi remember_playback_speed_last_selected "
  + "remember_video_quality_last_selected remember_shorts_quality_last_selected vot_enabled dearrow_connection_toast "
  + "restore_original_titles playlist_wide_drag_handles post_image_download open_channel_of_live_avatar "
  + "fullscreen_video_scale_button_fullscreen_only disable_rolling_number_animations "
  + "comment_search copy_select_text remove_viewer_discretion_dialog channel_search custom_branding_icon custom_branding_name").split(" ").forEach(k => CROP7["morphe_" + k] = "top");
("queue_type hide_ask_gemini_button hide_sync_button download_force_4k auto_translate_additional_languages "
  + "advanced_video_quality_menu hide_premium_video_quality live_chat_translate "
  + "live_chat_translate_bold live_chat_translate_use_color live_chat_translate_copy_button hide_live_chat_donators_bar "
  + "hide_live_chat_scroll_to_bottom_button hide_live_chat_tooltips hide_shorts_video_description "
  + "hide_shorts_search_suggestions narrow_navigation_buttons navigation_bar_animations miniplayer_disable_horizontal_drag "
  + "miniplayer_disable_horizontal_drag_playback").split(" ").forEach(k => CROP7["morphe_" + k] = "bot");
// Seekbar actions are drawn zoomed in on the player's lower half, where the seekbar, the time and the player's buttons are
// ("a more zoomed in perspective when it's seekbar actions (global, not just new settings)"): the landscape
// phone's top half is faded away, so the pair is drawn about twice as large. Only stories whose whole action happens down
// there (a pull up to the thumbnails or a pill at the top would be cut away).
// Show Ghost mode button: the player and its quick controls are at the top; the lower half (Up next) fades, so the phones
// are drawn larger and the black above and below them is used (New tab review)
CROP7.morphe_ghost_play_player_button = "top"; CROP_CUT_OF.morphe_ghost_play_player_button = 20;
const SEEK_ZOOM_CUT = 50;
("replay_video_button replay_video_seconds replay_video_slow_seconds replay_video_speed replay_video_swipe hide_in_this_video_button "
  + "hide_auto_generated_chapters disable_haptic_feedback_chapters smooth_seekbar").split(" ").forEach(k => { CROP7["morphe_" + k] = "bot"; CROP_CUT_OF["morphe_" + k] = SEEK_ZOOM_CUT; });
// A portrait phone that shows only its player (under it, nothing but the plain grey rows of playerArea) has nothing
// to show below the video: it is cut under the player and fades out there, as the hand-picked crops above are
// (Comment font size and Display area in portrait; asked that this be decided from what the story draws, so a
// new story of this kind is cut too). Not in a story that turns its phone (the cut is a portrait one).
const PLAYER_ONLY_KEEP = 8; // px of the page kept under the player, before the fade
// The cut is put on a phone that is already in the page, so preview.css's .crop7 transition (--cut7, --fade7)
// would grow it from nothing on every redraw: a wheel turn or slider step redraws the pair, and the phones
// showed whole and slid back to the cut each time (PC emulator, Dec 2, round 14 C). It is put on with the
// transition off, so it is there from the phone's first frame, as on a phone drawn with its crop.
function autoCrop(root) {
  const cut7 = [];
  root.querySelectorAll(".dev.port:not(.crop7)").forEach(dev => {
    const below = dev.querySelector(":scope > .dv-below"), video = dev.querySelector(":scope > .dv-video");
    if (!below || !video || below.textContent.trim() || [...below.children].some(c => c.tagName !== "I" || c.children.length)) return;
    if ([...dev.children].some(c => !c.matches(".waves, .dv-video, .dv-below, .finger"))) return;
    const h = parseFloat(dev.style.height) || DEV_SIZE.port[1], cut = Math.max(0, Math.round(h * (1 - .34) - PLAYER_ONLY_KEEP - CROP_FADE));
    dev.style.transition = "none"; dev.classList.add("crop7", "ctop7"); dev.style.setProperty("--cut7", cut + "px"); dev.dataset.cut = cut; cut7.push(dev);
  });
  if (!cut7.length) return;
  getComputedStyle(cut7[0]).getPropertyValue("--cut7"); // one style pass for all of them, with the transition off
  cut7.forEach(dev => { dev.style.transition = ""; });
}
let scKey = null; // the setting whose comparison is being drawn (playScenario), for its phones' crop
function setScKey(v) { return (scKey = v); } // set from another file
// ------------------------------------------------------------------ parts that follow the user's settings
// A part of YouTube's screen that one of Morphe's settings hides, drawn in a story's phone (a toolbar button, the
// navigation bar, a Short's Share button, the seekbar). It follows the settings the user has already changed, as the
// live preview's parts do (C, core.js): hidden there, it is not in a story either (Max, Dec 14: "if I remove an icon on
// a screen that is later shown in another ... the preview should respect already modified settings"). Two exceptions:
// the playing story's own setting is never applied here (the story draws both of its sides itself), and a part the
// story acts on (NEEDS, core.js) stays, dimmed, as the live preview's ghosts do.
// Every such part carries data-part (its settings) and, when it is not plainly shown, data-part-now ("gone" or "lent"):
// the engine's follow check reads both, and motion.css styles them. Shared builders wrap their parts (top7, nav7,
// shortUI7, miniSeek ...); a story that draws such a part by hand wraps it with part7 too.
const storyKey = () => scKey || (scPlaying || "").split("=")[0]; // while it draws, and in its steps afterwards
// keys: one setting or several, without "morphe_" (a part two settings can hide: the Shorts navigation bar)
function partNow(keys) {
  const own = storyKey(), hid = keys.split(" ").map(k => "morphe_" + k).filter(f => PREF[f] && inVersion(f) && f !== own && !shown(f));
  return !hid.length ? "" : hid.every(f => (NEEDS[own] || []).includes(f)) ? "lent" : "gone";
}
// html: the part's markup (one element). keep: a hidden part keeps its place, unseen (the seekbar, the time and the
// navigation bar, which stories' steps look up and move); without it the part is left out and its neighbours close the
// gap, as in the app. lend: the story acts on this part, so it stays (dimmed) when the settings hide it.
// keys "": a part of YouTube's that looks like one a setting hides but that no setting of Morphe's does (a Short's
// Dislike button): tagged so the engine's follow check knows it was not forgotten.
function part7(keys, html, keep, lend) {
  let now = keys ? partNow(keys) : "";
  if (now === "gone" && lend) now = "lent";
  if (now === "gone" && !keep) return "";
  return html.replace(/^(\s*<[a-z][a-z0-9]*)/i, `$1 data-part="${keys && keys.split(" ").map(k => "morphe_" + k).join(" ")}"${now ? ` data-part-now="${now}"` : ""}`);
}
const cropOf = dev => !dev || !dev.classList.contains("crop7") ? "" : dev.classList.contains("cbot7") ? "bot" : "top";
// the part of a phone that is shown, top to bottom in its own px: all of it, or the part a crop keeps
// (without the fade, so a message there reads in full)
function devBand(dev) {
  const H = dev.clientHeight, c = dev.classList.contains("port") ? cropOf(dev) : "";
  const cut = cropCut(dev);
  return c === "top" ? [0, H - cut - CROP_FADE] : c === "bot" ? [cut + CROP_FADE, H] : [0, H];
}
// A story phone's hand is sized from the phone (30% of its short side, at most the live preview's 40px):
// a fixed 40px hand covered almost half of a portrait phone (Rolling number animations,
// Open system share sheet, Select text, Drag and drop and others too big).
// FINGER_SCALE: a story whose hand still reads too big next to what it touches (Rolling
// number animations 20% smaller, Open system share sheet 10% smaller); every phone of that story uses it.
const FINGER_K = .3, FINGER_SCALE = { morphe_disable_rolling_number_animations: .8, morphe_open_system_share_sheet: .9, morphe_playlist_wide_drag_handles: .8, morphe_channel_search: .8, morphe_feed_thumbnail_scrub: .8 }; // (Widen playlist drag handles, Search within channel and Scrub thumbnails to preview 20% smaller)
const fingerSize = (w, h, k = FINGER_SCALE[scKey] || 1) => (Math.min(40, Math.min(w, h) * FINGER_K) * k).toFixed(1) + "px";
function device(orient, inner, extra = "", crop) {
  // a story that names its phone's crop keeps it; otherwise the engine's plan (when on) or the lists above
  const pf = crop === undefined ? planOf(orient) : null;
  if (crop === undefined) crop = pf ? (pf.max >= MIN_CUT ? pf.end : "") : scKey && CROP7[scKey];
  const [w, h] = DEV_SIZE[orient], c = crop === true ? "top" : crop || "", cut = c && (pf ? pf.max : CROP_CUT_OF[scKey]);
  // (room for two lines when a planned pill is long: it wraps inside its phone's width)
  // (ENGINE.pillsAll, for review sheets only: every pill of every story goes under its phone, whole and upright phones too)
  const pu = ENGINE.pillsAll && scKey ? " pu7 pa7 pu72" : scKey && piled(scKey) && PLAN_PILLS[scKey] ? " pu7" + (PLAN_PILLS[scKey].some(t => t.length > PILL_LINE) ? " pu72" : "") : scKey && piled(scKey) && PLAN_FADE[scKey] ? " pf7d" : "";
  // a story that shows its own pill under its phone (toast7) has that room from the first frame, so the words under the
  // phone never sit behind the pill (Disable pinch-to-zoom gesture: "cannot happen")
  const pr = scKey && PLAN_UNDER[scKey] ? " pr7" + (PLAN_UNDER[scKey].some(t => t.length > PILL_LINE) ? " pr72" : "") : "";
  // with the engine's pills on, every info pill inside a phone is black with the edge, like the ones under it
  // (Copy video title: "title copied" should have an outline)
  const pe = scKey && piled(scKey) ? " pe7" : "";
  return `<div class="dev ${orient}${c ? ` crop7 c${c}7` : ""}${pu}${pr}${pe}" style="width:${w}px;height:${h}px;--fz7:${fingerSize(w, h)};${cut ? `--cut7:${cut}px;` : ""}${extra}" data-fk="${FINGER_SCALE[scKey] || 1}"${cut ? ` data-cut="${cut}"` : ""}${pf ? ` data-plan="${scKey}"` : ""}${pu || pr ? ` data-pills="${scKey}"` : ""}><div class="waves l"></div><div class="waves r"></div>${inner}<div class="finger" id="scFinger">${I("gesture")}</div></div>`;
}
// Engine pills (ENGINE.pills): a phone drawn with .pu7 has room under it (the CSS reserves it while the phone
// is faded or landscape, so the pair's layout counts it), and a pill the plan names that appears in it is shown
// there instead: the story's own pill stays in the phone, hidden, and the copy under the phone follows its text
// and opacity each frame and leaves with it (a story that clears its pills clears the copy too). One per phone:
// a newer one replaces the older.
const PILL_LINE = 24; // characters that fit one line of a pill under an upright phone
const PILL_SEL = ".toastin, .check7", pillText = s => s.replace(/\s+/g, " ").trim().slice(0, 40); // (the engine records the first 40 characters)
function pillUnder(p) {
  const dev = p.closest(".dev"), side = dev && dev.parentElement;
  if (!(piled(dev.dataset.pills) || ENGINE.pillsAll) || p._under || p.dataset.probe || !dev.matches(".pu7, .pf7d") || !side.classList.contains("side") || !side.closest(".duo7.gen")) return;
  // an empty faded bottom keeps its pill (Widen playlist drag handles: "use the empty faded area for the
  // pill ... with the grey outline for visibility"), black with the edge of the pills under phones, one box for the pair
  // and for every pill the story shows there (pillsMatch). It sits low in the faded part, at the phone's bottom edge:
  // between where the story put it (inside, above the fade) and under the phone (Widen playlist drag
  // handles: "Before it showed under the device under the faded area, now its inside the device. I want in between").
  // The fade is a mask on the whole phone, so the pill is drawn beside the phone (.pf7m), over its faded part.
  const fadeKept = !ENGINE.pillsAll && dev.matches(".crop7") && (PLAN_FADE[dev.dataset.pills] || []).includes(pillText(p.textContent));
  if (!fadeKept && !ENGINE.pillsAll && (!dev.matches(".land, .crop7") || !(PLAN_PILLS[dev.dataset.pills] || []).includes(pillText(p.textContent)))) return;
  const cls = fadeKept ? "pf7m" : "pu7m";
  side.querySelectorAll(":scope > ." + cls).forEach(n => n.remove());
  const m = document.createElement("div"); m.className = "t7u " + cls; m.innerHTML = p.innerHTML; p._under = m; p.style.visibility = "hidden"; side.appendChild(m);
  const g = side.closest(".duo7.gen");
  // New pills and edits are matched by the canvas observer. The occasional geometry
  // check also catches a late resize, without building hidden probes every eight frames.
  const room = () => [side.clientWidth, dev.clientWidth, dev.className, g.style.getPropertyValue("--dsc"), fontRound].join("|");
  let frames = 0, lastRoom = room();
  const tick = () => {
    if (!p.isConnected || !m.isConnected || p.closest(".dev") !== dev) { m.remove(); p._under = null; pillsMatch(g); return; }
    if (m.innerHTML !== p.innerHTML) m.innerHTML = p.innerHTML;
    else if (++frames % 8 === 0) {
      const now = room();
      if (now !== lastRoom) { lastRoom = now; pillsMatch(g); }
    }
    m.style.opacity = getComputedStyle(p).opacity; if (fadeKept) pfPlace(m, dev); requestAnimationFrame(tick);
  };
  tick();
}
// A pill kept in the empty faded bottom sits midway between the lowest thing the pair draws (PLAN_FADE_LOW, phone px)
// and the end of what is shown, the same height on both phones (Widen playlist drag handles: "in between
// ... not too high, not too low"; Download post images: where round 8 drew "No way to save the image"; Disable layout
// updates: "further to the top, on the area where the fading ends"). Followed each frame: the fade's depth and the
// phone's size glide.
function pfPlace(m, dev) {
  const low = PLAN_FADE_LOW[dev.dataset.pills], side = m.parentElement; if (low == null || !side) return;
  const h = dev.offsetHeight, cut = parseFloat(getComputedStyle(dev).getPropertyValue("--cut7")) || 0;
  const dr = dev.getBoundingClientRect(), sr = side.getBoundingClientRect(), k = h ? dr.height / h : 1, sk = side.offsetHeight ? sr.height / side.offsetHeight : 1;
  // (never above the lowest drawn part: with less room the pill reaches into the fade and the black under it)
  const mid = dr.top + (low + Math.max(low, h - cut)) / 2 * k, floor = (dr.top + low * k - sr.top) / (sk || 1) + 2;
  const top = Math.round(Math.max(floor, (mid - sr.top) / (sk || 1) - m.offsetHeight / 2) * 2) / 2;
  if (m.style.top !== top + "px") { m.style.top = top + "px"; m.style.bottom = "auto"; }
}
// The pills under a pair's phones are one size, the larger one's, with the shorter words in the middle
// (Autoplay control: "it would be nice if the box on the right was the same size, even if it has less text. just for
// consistency"; the pair rule: same colour, same placement, now the same box)
const TITLE_PX = 7; // a video title in the stories' phones (feed7, playerArea)
// A pill's words measured on a hidden copy of it: one line (nowrap) or at a width (its height). The copy is marked
// data-probe, so the observers below and pillUnder leave it alone.
function pillProbe(m, t, w) {
  const c = m.cloneNode(true); c.dataset.probe = "1"; c.classList.remove("pu7m", "pf7m");
  // (another pill's words replace all of this one's: a check pill's words sit in a span after its icon, and were measured
  // together with the other pill's, which made the pair's box too wide and the pills small, Disable layout
  // updates: "Layout stays the same" smaller and on two lines under "Server: try layout B")
  if (t !== undefined) c.textContent = t;
  Object.assign(c.style, { position: "absolute", visibility: "hidden", left: "0", top: "0", bottom: "auto", transform: "none", animation: "none", paddingTop: "", paddingBottom: "",
    whiteSpace: w ? "normal" : "nowrap", width: w ? w + "px" : "max-content", maxWidth: "none" });
  m.parentElement.appendChild(c); const r = w ? c.offsetHeight : c.offsetWidth; c.remove(); return r;
}
function pillsMatch(g) {
  if (!g || !g.isConnected || !g.querySelector(".side > .t7u:not([data-probe])")) return;
  const k = (g.querySelector(".dev[data-pills]") || {}).dataset?.pills, on = piled(k) || ENGINE.pillsAll;
  // as large as the phone's video title where there is room ("there's plenty of space and text is a bit
  // too small. make it the same size as the title of the video"): the largest bold words in the phones, leaving out the
  // pills and the flying comments (a showcase, not text to read)
  // (a phone with no title of its own, drawn as grey bars: the size the stories give a video title, TITLE_PX)
  const title = Math.max(TITLE_PX, ...[...g.querySelectorAll(".dev *")].filter(e => !e.closest(".toastin, .t7u, .badge7, .nc7, .finger")
    && [...e.childNodes].some(n => n.nodeType === 3 && n.nodeValue.trim().length > 3) && +getComputedStyle(e).fontWeight >= 600).map(e => parseFloat(getComputedStyle(e).fontSize)));
  // the pills under the phones (the engine's and the stories' own), and the pills an empty faded bottom keeps
  pillSet(g, [...g.querySelectorAll(".side > .t7u:not([data-probe], .pf7m)")], k ? [...(on ? PLAN_PILLS[k] || [] : []), ...(PLAN_UNDER[k] || [])] : [], ms => Math.min(...ms.map(m => m.parentElement.clientWidth)), title, true);
  pillSet(g, [...g.querySelectorAll(".side > .t7u.pf7m:not([data-probe])")], k && on ? PLAN_FADE[k] || [] : [], ms => Math.min(...ms.map(m => m.parentElement.querySelector(":scope > .dev").clientWidth * .88)), title, false);
}
// One box for a pair's pills: the size of the larger one, with the shorter words in the middle (Autoplay
// control: "it would be nice if the box on the right was the same size, even if it has less text. just for consistency"),
// sized for every pill the story shows there while it plays (texts: the engine's record of the story), so a pill never
// grows or takes another line midway (Remove viewer discretion dialog: "the Off pill grows to two lines
// as the story plays")
function pillSet(g, ms, texts, roomOf, title, under) {
  ms.forEach(m => { m.style.minWidth = m.style.paddingTop = m.style.paddingBottom = m.style.fontSize = m.style.width = m.style.maxWidth = m.style.whiteSpace = ""; });
  if (!ms.length) return;
  const was = ms.map(m => m.parentElement.style.paddingBottom); if (under) ms.forEach(m => { m.parentElement.style.paddingBottom = ""; });
  const room = roomOf(ms), shown = new Set(ms.map(m => pillText(m.textContent))), more = [...new Set(texts.map(pillText))].filter(t => t && !shown.has(t));
  const all = [...ms.map(m => pillText(m.textContent)), ...more], base = parseFloat(getComputedStyle(ms[0]).fontSize);
  // one line each, measured at the size they will have
  const one = () => [...ms.map(m => pillProbe(m)), ...more.map(t => pillProbe(ms[0], t))];
  // the pills laid out at a font size: their box and height
  const lay = fs => {
    ms.forEach(m => { m.style.fontSize = fs > base ? fs + "px" : ""; m.style.whiteSpace = m.style.maxWidth = m.style.width = m.style.paddingTop = m.style.paddingBottom = ""; });
    const ws = one();
    // lines (Hide comments that would overlap / Max comment length): as few as the room allows, and the
    // pair in proportion: one box width for both, the shorter pill's one line (or half the longer one's), so a pair
    // reads 1 and 1, or 1 and 2, never 3 and 4
    // (half the longer one's words, not half its box: the box's padding stays whole, and a box just wide enough for half
    // the words still broke them into three lines, Widen playlist drag handles: widened until the longest takes two)
    const short = Math.min(...ws), long = Math.max(...ws), li = ws.indexOf(long), lt = li < ms.length ? undefined : more[li - ms.length], lm = ms[Math.min(li, ms.length - 1)];
    let box = Math.ceil(Math.min(room, long <= short * 1.35 ? long : Math.max(short, long / 2))) + 1;
    if (long > short * 1.35) { const line = pillProbe(lm, lt, long + 1); while (box < room && pillProbe(lm, lt, box) > line * 1.9) box += 2; box = Math.min(box, Math.ceil(room)); }
    // a short pill (two words or fewer) stays on one line: it is not broken just to match its pair
    // (Disable horizontal drag gesture: "single line for the left side")
    ws.forEach((w, i) => { if (all[i].split(" ").filter(Boolean).length <= 2 && w + 1 > box) box = Math.min(Math.ceil(room), Math.ceil(w) + 1); });
    ms.forEach(m => { m.style.whiteSpace = "normal"; m.style.maxWidth = "none"; m.style.width = box + "px"; });
    const hs = ms.map(m => m.offsetHeight);
    return { ws, hs, h: Math.max(...hs, ...more.map(t => pillProbe(ms[0], t, box))) };
  };
  let fs = Math.max(title, base), r = lay(fs);
  // too big for the room even on two lines each: the size it had
  if (fs > base && Math.max(...r.ws) > room * 2) r = lay(fs = base);
  // a pill under its phone fits the room kept under the phone from the first frame: a smaller size before more room, so
  // the phones keep their size (Auto captions visibility) and the pill is never cut off at the bottom of
  // the preview (Disable layout updates: "I can't see the pills": two lines at the video title's size in the
  // room of one)
  const dsc = parseFloat(getComputedStyle(g).getPropertyValue("--dsc")) || 1.7, gap = 6 / dsc;
  if (under) { const kept = Math.min(...ms.map(m => parseFloat(getComputedStyle(m.parentElement).paddingBottom) || 0));
    while (r.h + gap > kept + .5 && fs > base) r = lay(fs = Math.max(base, fs - .5)); }
  // (the extra height goes above and below the words, so they stay in the middle)
  ms.forEach((m, i) => { if (r.hs[i] < r.h - .5) m.style.paddingTop = m.style.paddingBottom = `calc(.42em + ${(r.h - r.hs[i]) / 2}px)`; });
  // still more than the room: the room grows with it, so the pill never covers the phone or the words under it, and the
  // pair is fitted again (it stays inside the preview)
  if (under) { ms.forEach(m => { const sd = m.parentElement, need = r.h + gap; if (parseFloat(getComputedStyle(sd).paddingBottom) < need) sd.style.paddingBottom = need + "px"; });
    if (ms.some((m, i) => m.parentElement.style.paddingBottom !== was[i])) fitDevSoon(); }
}
// A pill in a phone never covers its words (Disable pinch-to-zoom gesture: "cannot happen so refine the
// engine"; the engine's record found more: Select text of descriptions and posts' "copied" pill over the dialog's Cancel,
// Show copy message button's "Copied" over a message, Playback in feeds' Wi-Fi badge over a title). While ENGINE.pills is
// on, a pill that lands on words slides up or down to the nearest height where it covers none, inside what the phone
// shows (above or below its faded cut). Words are judged as the engine's check does (record.js pillFit): a pill over a
// fifth of a line of text covers it; the flying comments are the showcase and fly over everything.
const CLEAR_SEL = ".toastin, .check7, .badge7";
// words the phone's own opaque parts hide (a feed scrolled behind a bar) are not words a pill covers
function hidBehind(el, x, y, pill) {
  for (const e of document.elementsFromPoint(x, y)) { if (e === el || el.contains(e)) return false; if (pill && pill.contains(e)) continue;
    if (!e.contains(el) && e.closest(".dev") && parseFloat((getComputedStyle(e).backgroundColor.match(/[\d.]+/g) || [])[3] ?? 1) > .9 && getComputedStyle(e).backgroundColor !== "rgba(0, 0, 0, 0)") return true; }
  return false;
}
// (a part fading away is gone before the pill is read: Community captions' message made room for the closing list of
// tracks, and went up over the subtitles it had just switched on)
const leaving = e => e.getAnimations().some(a => a.effect && a.effect.getKeyframes().at(-1)?.opacity === "0" && a.playState !== "idle" && a.effect.getTiming().fill === "forwards");
function pillClear(p) {
  // data-stay keeps a pill where its story put it, here as in pillOffText (Show Ghost mode button: the
  // snackbar belongs at the bottom; moved off the words it went up over the button the story then holds)
  const dev = p.closest(".dev"); if (!dev || p.dataset.probe || p._under || p.dataset.stay !== undefined || getComputedStyle(p).position !== "absolute") return;
  const D = dev.getBoundingClientRect(), k = D.width / dev.offsetWidth || 1, H = dev.offsetHeight, cut = +dev.dataset.cut || 0;
  const lo = dev.matches(".cbot7") ? cut : 0, hi = H - (dev.matches(".ctop7") ? cut : 0);
  const words = [], w = document.createTreeWalker(dev, NodeFilter.SHOW_TEXT);
  for (let n; (n = w.nextNode());) { const el = n.parentElement; if (!el || p.contains(el) || n.nodeValue.trim().length < 2 || el.closest(".toastin, .check7, .badge7, .t7u, .nc7, .finger, [data-probe]")) continue;
    let o = 1; for (let e = el; e && e !== dev; e = e.parentElement) { const c = getComputedStyle(e); o *= +c.opacity; if (c.visibility === "hidden" || c.display === "none" || leaving(e)) o = 0; } if (o < .3) continue;
    const g = document.createRange(); g.selectNodeContents(n); for (const r of g.getClientRects()) if (r.width > .5) words.push({ el, l: (r.left - D.left) / k, r: (r.right - D.left) / k, t: (r.top - D.top) / k, b: (r.bottom - D.top) / k }); }
  if (!words.length) return;
  const R = p.getBoundingClientRect(), P = { l: (R.left - D.left) / k, r: (R.right - D.left) / k, t: (R.top - D.top) / k, b: (R.bottom - D.top) / k };
  // (judged where the pill and the words meet: words hidden there by the phone's own opaque parts are not covered)
  const covers = dy => words.some(r => { const l = Math.max(r.l, P.l), rr = Math.min(r.r, P.r), t = Math.max(r.t, P.t + dy), b = Math.min(r.b, P.b + dy), ix = rr - l, iy = b - t;
    return ix > 1 && iy > 1 && ix * iy > (r.r - r.l) * (r.b - r.t) * .2 && !hidBehind(r.el, D.left + (l + rr) / 2 * k, D.top + (t + b) / 2 * k, p); });
  if (!covers(0)) return;
  for (let d = 1; d < H; d++) for (const dy of [d, -d]) { if (P.t + dy < lo + 2 || P.b + dy > hi - 2 || covers(dy)) continue;
    const t = getComputedStyle(p).translate, [x = "0px", y = "0px"] = t === "none" ? [] : t.split(" ");
    p.style.translate = `${x} calc(${y} + ${dy}px)`; return; }
}
// every pair's pills under the phones, the engine's or a story's own (toast7 under a faded or landscape phone): matched
// when one appears or its words change, and again once the pair has settled
new MutationObserver(ms => {
  const gs = new Set();
  for (const m of ms) { const el = m.target.nodeType === 3 ? m.target.parentElement : m.target, t = el && el.closest && el.closest(".side > .t7u:not([data-probe])"); if (t) gs.add(t.closest(".duo7.gen"));
    for (const n of m.addedNodes) if (n.nodeType === 1 && n.matches(".side > .t7u") && !n.dataset.probe) gs.add(n.closest(".duo7.gen")); }
  // (one frame and one settling match wait per pair, however many pills came in between)
  gs.forEach(g => { if (!g) return; pillsMatch(g); const again = () => { if (g.isConnected) pillsMatch(g); };
    if (!g._pillFrame) g._pillFrame = requestAnimationFrame(() => { g._pillFrame = 0; again(); });
    clearTimeout(g._pillRest); g._pillRest = setTimeout(again, 400); });
}).observe(document.getElementById("canvas") || document.body, { childList: true, subtree: true, characterData: true });
new MutationObserver(ms => {
  for (const m of ms) for (const n of m.addedNodes) if (n.nodeType === 1 && n.closest(".dev.pu7, .dev.pf7d")) [...(n.matches(PILL_SEL) ? [n] : []), ...n.querySelectorAll(PILL_SEL)].forEach(pillUnder);
  for (const m of ms) for (const n of m.addedNodes) if (n.nodeType === 1 && n.closest(ENGINE.pills || ENGINE.pillsAll ? ".duo7.gen .dev" : ".duo7.gen .dev.pe7")) [...(n.matches(CLEAR_SEL) ? [n] : []), ...n.querySelectorAll(CLEAR_SEL)].forEach(pillClear);
}).observe(document.getElementById("canvas") || document.body, { childList: true, subtree: true });
const playerArea = (i, overlay = "") => `<div class="dv-video" style="background:${ART[i]}">${overlay}</div><div class="dv-below"><i></i><i></i><i></i></div>`;
function setOrient(dev, orient) { const [w, h] = DEV_SIZE[orient]; dev.classList.remove("port", "land"); dev.classList.add(orient); dev.style.width = w + "px"; dev.style.height = h + "px"; dev.style.setProperty("--fz7", fingerSize(w, h, +dev.dataset.fk || 1)); }
// in a pair, a phone changing shape re-lays out the pair, and everything glides there (see fitDev)
function rotate(dev, orient) { const g = dev.closest(".duo7.gen"); if (g) { g._turn = true; g._was = g._was || pairSnap(g); } setOrient(dev, orient); fitDevSoon(orient); }
// Performance: a phone turning and its caption changing in the same step, or both phones
// changing at the same moment, re-lay out the pair once, at the end of that step and before it is drawn,
// instead of once per change (each one measured the whole pair again). While a comparison is being
// drawn nothing is laid out until both phones are there (draw lays them out once at its end).
let fitQueue = null, scDrawing = false;
function setScDrawing(v) { return (scDrawing = v); } // set from another file
function fitDevSoon(orient, after) {
  if (scDrawing) return;
  if (!fitQueue) { fitQueue = { orient, after: [] }; queueMicrotask(() => { const q = fitQueue; fitQueue = null; fitDev(q.orient); q.after.forEach(f => f()); }); }
  else if (orient) fitQueue.orient = orient;
  if (after) fitQueue.after.push(after);
}
// The phone in a scenario is drawn at a fixed small size (so all coordinates stay simple) and then
// scaled up to fill the space the canvas has, between the caption line and the footer.
function fitScale(w, h, pair) {
  // the preview keeps its size during a comparison, so use all of it: room for the title, the
  // situation line, and the bottom caption only when there is one
  const canvas = $("canvas"), sit = canvas.querySelector(".sit"), foot = canvas.querySelector(".foot");
  // only a few px of black stay above, below and beside the phones (the phones take the room);
  // a story where a phone turns keeps a little more, for the corners of the phone while it is mid-turn
  const t = scTurns ? 6 : 0;
  // (the situation line's room only while it shows: an empty one is not drawn, and its 4 px left a black strip under every
  // pair; Copy comments / Auto captions style: "you can still utilize more of the bottom bar/margin")
  // a pair reaches as close to the bottom as the labels sit to the top (4 px; the canvas padding), nothing more under it
  // (a phone on its own keeps its old room: its box is drawn 6 px taller than the phone, and reached the progress line)
  const availW = canvas.clientWidth - 6 - t, availH = canvas.clientHeight - (canvas.querySelector(".cap") ? 30 : 6) - (foot && foot.textContent.trim() ? foot.querySelector(".fp7") ? 36 : 24 : 0) - (sit && (sit.offsetHeight || !pair) ? sit.offsetHeight + 4 : 0) - 2 - t;
  return Math.max(.35, Math.min(3, availW / (w + 2 + t), availH / (h + (pair ? 0 : 2) + t)));
}
// The pair is measured, not estimated: an invisible copy with every transition switched off shows
// the final size of everything in it (a phone that is still turning, a caption that wraps to more
// lines, a long label), laid out side by side and stacked.
// Performance: a phone's drawing never changes the pair's size (each .dev has its own
// width and height), so the copy is made without it, and a pair whose labels, captions, phone sizes
// and label scale are unchanged reuses the last measurement: a comparison asks many times a second.
// (Quick actions top margin's wheel lagged) a slider or wheel redraws the pair at every value,
// a new pair each time, so the last measurements are kept for the comparison, not for one pair; digits
// count as one shape ("12 dp" and "13 dp" take the same room: the editor's font draws digits all one width).
const PAIR_MEMO = new Map();
let fontRound = 0; // counts the fonts that arrived late: a size measured before is another font's
function measurePair(gen) {
  const devs = [...gen.querySelectorAll(".dev")], cap = c => c.textContent.replace(/\d/g, "0");
  // (a phone's classes too: a cropped phone, crop7, is shorter; a story after one with the same labels took
  // its size and cut its phones, found by the animation check in CI, Nov 30)
  // and its cut: the same classes with a deeper cut are shorter again (engine sheet, Dec 2)
  // While turnInPair rotates the old drawing, its slot already occupies the destination size.
  const slots = [...gen.querySelectorAll(".side")].map(s => [s.style.width, s.style.height, s.style.paddingBottom].join("/"));
  const key = [devs.map(d => d.style.width + "x" + d.style.height + " " + d.className + " " + (d.dataset.cut || "")).join(), [...gen.querySelectorAll(":scope > .dl7 > span")].map(cap).join("|"),
    [...gen.querySelectorAll(":scope > .dl7 > .sf7")].map(cap).join("|"), gen.style.getPropertyValue("--dsc"), gen.querySelectorAll(".ask7").length, gen.parentElement.clientWidth, slots.join(), fontRound].join("#");
  if (gen._measured && gen._measured.key === key) return gen._measured.m;
  const memo = PAIR_MEMO.get(key); if (memo) { gen._measured = { key, m: memo }; return memo; }
  const base = gen.cloneNode(true);
  base.querySelectorAll(".dev").forEach(d => d.replaceChildren());
  base.removeAttribute("data-fit"); base.classList.add("probe7");
  base.style.removeProperty("--labk"); base.querySelectorAll(":scope > .dl7 > span[data-sz]").forEach(s => { s.style.width = ""; s.style.minHeight = ""; }); // (measured at their own room: growLabels)
  base.querySelectorAll("[id]").forEach(e => e.removeAttribute("id")); base.querySelectorAll(".glide7, .pt7").forEach(e => e.remove()); base.classList.remove("capgo");
  // one copy per layout, all laid out together and read after: the page is laid out once for the four
  // instead of once per layout tried (performance)
  // labels beside the phones (labout side by side, labright stacked): see the CSS
  const variant = (dir, side = false, top = false) => { const v = base.cloneNode(true); v.classList.toggle("capside", side); v.classList.toggle("labright", dir === "column" && !top); v.classList.toggle("labout", dir === "row" && !top); v.style.flexDirection = dir; return v; };
  // captions beside the phones: only for portrait pairs (landscape phones are already wide)
  const portrait = !base.querySelector(".dev.land");
  // labels above the phones, side by side: taken only when it draws the phones clearly larger (a wide,
  // short preview gives the width to the labels beside; a tall one can spare a line on top)
  const probes = [variant("row"), variant("column"), portrait ? variant("row", true) : null, variant("row", false, true)];
  probes.forEach(v => v && gen.parentElement.appendChild(v));
  const [rowWH, colWH, sideWH, topWH] = probes.map(v => v ? [v.offsetWidth, v.offsetHeight] : null);
  probes.forEach(v => v && v.remove());
  const m = { rowWH, colWH, sideWH, topWH };
  gen._measured = { key, m };
  PAIR_MEMO.set(key, m); if (PAIR_MEMO.size > 24) PAIR_MEMO.delete(PAIR_MEMO.keys().next().value);
  return m;
}
// where an element sits inside the pair, in the pair's own unscaled pixels (whatever its scale is right
// now), measured from the pair's centre: the pair is centred in the preview, so when it changes size its
// centre stays put while its corner moves
function inPair(gen, el) {
  const G = gen.getBoundingClientRect(), r = el.getBoundingClientRect(), k = G.width / (gen.offsetWidth || 1) || 1, cs = getComputedStyle(el);
  return { x: (r.left - (G.left + G.width / 2)) / k, y: (r.top - G.top) / k, w: el.offsetWidth, fs: cs.fontSize, lh: cs.lineHeight };
}
// The one motion curve of a comparison: phones turning, the pair resizing and captions moving all
// use .5 s on --ease (cubic-bezier(.4, 0, .2, 1)), started on the same frame, so they move as one.
const MOVE_MS = 500;
let pairMs = MOVE_MS; // a quicker turn (turn(..., ms)) moves the rest of its pair on the same clock
function setPairMs(v) { return (pairMs = v); } // set from another file
const moveEase = (() => { // cubic-bezier(.4, 0, .2, 1), the CSS --ease
  const x1 = .4, y1 = 0, x2 = .2, y2 = 1, B = (t, a, b) => 3 * a * t * (1 - t) ** 2 + 3 * b * t * t * (1 - t) + t ** 3;
  return x => { if (x <= 0) return 0; if (x >= 1) return 1; let lo = 0, hi = 1, t = x; for (let n = 0; n < 24; n++) { t = (lo + hi) / 2; if (B(t, x1, x2) < x) lo = t; else hi = t; } return B(t, y1, y2); };
})();
// where a caption ends up once the phones have finished turning: an untransitioned copy of the pair
function finalCapPlaces(gen) {
  const probe = gen.cloneNode(true); probe.removeAttribute("data-fit"); probe.classList.add("probe7");
  probe.querySelectorAll(".dev").forEach(d => d.replaceChildren()); // sizes only (see measurePair)
  probe.querySelectorAll("[id]").forEach(e => e.removeAttribute("id")); probe.querySelectorAll(".glide7").forEach(e => e.remove());
  probe.classList.remove("capgo"); probe.classList.toggle("capside", gen.dataset.lay === "side"); probe.classList.toggle("labright", gen.classList.contains("labright")); probe.classList.toggle("labout", gen.classList.contains("labout"));
  gen.parentElement.appendChild(probe);
  const out = [...probe.querySelectorAll(".dl7 > .sf7")].map(c => inPair(probe, c));
  probe.remove(); return out;
}
// A caption moving to a new layout: a stand-in copy goes from where the caption was to where it will
// be, on the same curve and clock as the phones, morphing its width, font size and line breaks, then
// hands over to the real caption.
function glideCap(gen, cap, from, to) {
  if (cap._gliding) { cap._gliding.remove(); }
  const g = cap.cloneNode(true); g.className = "sf7 glide7"; cap._gliding = g; g._to = to;
  const px = v => parseFloat(v) || 0, t0 = performance.now(), duration = pairMs;
  g.style.cssText = `position:absolute;margin:0;min-width:0;pointer-events:none;z-index:2;text-align:center;left:calc(50% + ${from.x}px);top:${from.y}px;width:${from.w}px;font-size:${from.fs};line-height:${from.lh}`;
  gen.appendChild(g); cap.style.opacity = "0";
  const lerp = (a, b, e) => a + (b - a) * e;
  const step = now => {
    // replaced by a newer glide (the other phone turning, a new caption): that one owns the caption now;
    // clearing it here showed the real caption under the new copy (two lines drawn over each other)
    if (cap._gliding !== g) { g.remove(); return; }
    if (!g.isConnected || !cap.isConnected) { g.remove(); cap.style.opacity = ""; cap._gliding = null; return; }
    const t = duration > 0 ? Math.max(0, Math.min(1, (now - t0) / duration)) : 1, e = moveEase(t), to = g._to;
    if (g.textContent !== cap.textContent) g.textContent = cap.textContent;
    // measured from the pair's centre, which the pair's own resize keeps in place
    g.style.left = `calc(50% + ${lerp(from.x, to.x, e)}px)`; g.style.top = lerp(from.y, to.y, e) + "px";
    g.style.width = lerp(from.w, to.w, e) + "px";
    g.style.fontSize = lerp(px(from.fs), px(to.fs), e) + "px"; g.style.lineHeight = lerp(px(from.lh), px(to.lh), e) + "px";
    // out of its old place and into the new one: it never crosses over (or hides behind) the phones
    // that are growing past it at mid-move
    g.style.opacity = String(e < .5 ? Math.max(0, 1 - 3 * e) : Math.max(0, (e - .65) / .35));
    if (t < 1) requestAnimationFrame(step);
    else { g.remove(); cap.style.opacity = ""; cap._gliding = null; cap._pos = inPair(gen, cap); }
  };
  step(t0); // step queues its own next frame
}
// The labels and phone slots of a pair, and where each one's centre is drawn right now, in the pair's
// own (unscaled) pixels measured from its top centre, whatever its scale or a running glide.
const pairParts = gen => [...gen.querySelectorAll(":scope > .dl7 > span, :scope > .dl7 > .side")];
function pairSnap(gen) {
  const G = gen.getBoundingClientRect(), k = G.width / (gen.offsetWidth || 1) || 1;
  return pairParts(gen).map(el => { const r = el.getBoundingClientRect(); return [el, (r.left + r.width / 2 - (G.left + G.width / 2)) / k, (r.top + r.height / 2 - G.top) / k]; });
}
// Whenever the pair re-lays out (a phone turning, a caption growing), its final layout lands at once
// and every label and phone glides from where it was drawn to its new place, on the pair's own curve
// and clock (MOVE_MS, --ease), while the pair rescales: one continuous motion, nothing snapping across
// halfway or at the end.
// where each part's centre sits in the new layout, in the same coordinates; offsets ignore transforms,
// so a glide still running doesn't count
const absOff = el => { let x = 0, y = 0; for (let e = el; e; e = e.offsetParent) { x += e.offsetLeft; y += e.offsetTop; } return [x, y]; };
function pairTargets(gen) {
  const [gx, gy] = absOff(gen), gw = gen.offsetWidth;
  return new Map(pairParts(gen).map(el => { const [x, y] = absOff(el); return [el, [x - gx + el.offsetWidth / 2 - gw / 2, y - gy + el.offsetHeight / 2]]; }));
}
function pairGlide(gen, was) {
  if (!was) return;
  const to = pairTargets(gen);
  was.forEach(([el, x, y]) => {
    const n = to.get(el); if (!n) return;
    const run = el.getAnimations().filter(a => a.id === "pairglide" && a.playState === "running");
    // already on its way to the same place: let it carry on rather than starting over
    if (run.length && el._at && Math.abs(el._at[0] - n[0]) < .5 && Math.abs(el._at[1] - n[1]) < .5) return;
    run.forEach(a => a.cancel()); el._at = n;
    const dx = x - n[0], dy = y - n[1]; if (Math.abs(dx) < .5 && Math.abs(dy) < .5) return;
    el.animate([{ translate: `${dx}px ${dy}px` }, { translate: "0px 0px" }], { id: "pairglide", duration: pairMs, easing: "cubic-bezier(.4,0,.2,1)" });
  });
}
// Engine framing (step 2): how deep an upright pair's fade goes is picked at this preview's size. A deeper
// cut draws the pair larger only while the preview's height limits it; past that it only takes away what
// the phone shows. So the cut is the shallowest at which the pair is drawn as large as it gets (with any of
// its layouts), at a place where the fade starts between parts, never deeper than the story's point allows.
// A pair the width limits stays whole.
const SLACK_PX = 3; // black (screen px) a deeper cut may leave under a pair that is as wide as the preview
function planCut(gen) {
  // (the story's key is on its phones: the pair is laid out after the story has been drawn)
  const devs = [...gen.querySelectorAll(":scope > .dl7 > .side > .dev.port[data-plan]")], pf = devs[0] && framed(devs[0].dataset.plan) && PLAN_FRAMING[devs[0].dataset.plan];
  if (!devs.length || !pf) return;
  const key = devs[0].dataset.plan, tEnd = CROP7[key] === true ? "top" : CROP7[key] || "", tCut = tEnd ? CROP_CUT_OF[key] || CROP_CUT : 0;
  if (!(pf.max >= MIN_CUT)) { if (tEnd) keepToday(gen, devs, tEnd, tCut, 0); return; }
  const c0 = cropOf(devs[0]) ? cropCut(devs[0]) : 0, m = measurePair(gen);
  // each layout's height at cut c: one phone tall, or two when stacked
  const f = (wh, k, c) => wh ? fitScale(wh[0], wh[1] + k * (c0 - c), true) : 0;
  // (stacking the phones counts only when it draws them clearly larger: a stacked pair with a deep cut
  // shows much less of each phone for a few per cent)
  const beside = c => Math.max(f(m.rowWH, 1, c), f(m.sideWH, 1, c), f(m.topWH, 1, c)), stacked = c => f(m.colWH, 2, c);
  // (never in a story whose phone turns: fitDev keeps those side by side, so a cut made for stacking only took
  // the phones away; the verdicts, Dec 2: Enable navigation bar animations)
  const stack = !scTurns && stacked(pf.max) > beside(pf.max) * 1.15, best = c => stack ? Math.max(beside(c), stacked(c)) : beside(c);
  const most = best(pf.max) * .99, ok = c => c === 0 || pf.stops.some(([a, b]) => c >= a && c <= b);
  let need = pf.max; // the shallowest cut that gives the pair its largest size
  // (from 1 px: a pair as wide as the preview may need less than MIN_CUT to fill the height; the rule below keeps
  // MIN_CUT's boundary unless that leaves black under the phones)
  // (phones with room kept under them for pills keep the old steps: that room grows once the pills are sized, into
  // the black a deeper cut leaves, and the phones would shrink instead)
  const room = devs.some(d => d.matches(".pu7, .pr7"));
  for (let c = 0; c <= pf.max; c = c || !room ? c + 1 : MIN_CUT) if (best(c) >= most) { need = c; break; }
  // then a cut where the fade starts between parts: a little deeper, or a little shallower when the pair
  // stays nearly as large; else the fade goes through a part rather than take away much more of the phone
  let cut = need;
  // one phone beside a choice still to pick (a dashed outline as tall as a whole phone): it stays whole too
  if (devs.length < 2) cut = 0;
  else if (!ok(need)) {
    let up = need; while (up <= pf.max && !ok(up)) up++;
    let down = need; while (down > 0 && !ok(down)) down = down - 1 < MIN_CUT ? 0 : down - 1;
    if (need < MIN_CUT && best(0) < most * .96) down = -1; // (whole is no option when it draws the pair much smaller)
    cut = up <= pf.max && up - need <= 12 ? up : down >= 0 && best(down) >= most * .96 ? down : need;
    // a pair as wide as the preview gains nothing from a deeper cut: the depth past need only leaves black under the
    // phones (Play next in queue type: "bottom black bar margin empty space can be recovered": cut 24
    // for a part boundary left 9 px of black under the pair, against 4 above). Then the fade starts where the phones
    // fill the height, even through a part (a fade's start is soft: 12 px)
    if (cut > need && !room) { const top = best(cut) * .999; let full = need; while (full < cut && best(full) < top) full++;
      if ((cut - full) * best(cut) > SLACK_PX) cut = full; }
  }
  // a fade deeper than today's must draw the pair clearly larger, or today's depth stays (the verdicts, Dec 2:
  // Enable navigation bar animations kept only its navigation bar for no real gain)
  if (tEnd === pf.end && cut > tCut && tCut <= pf.max && best(cut) < best(tCut) * DEEP_GAIN) cut = tCut;
  // and never smaller phones than today's crop draws them (Search within channel: the engine took
  // today's fade away and the phones shrank)
  if (tEnd && (tEnd !== pf.end || tCut > cut) && keepToday(gen, devs, tEnd, tCut, cut, best)) return;
  if (cut === c0) return;
  devs.forEach(d => {
    d.style.transition = "none";
    if (cut) { d.classList.add("crop7", "c" + pf.end + "7"); d.style.setProperty("--cut7", cut + "px"); d.dataset.cut = cut; }
    else { d.classList.remove("crop7", "ctop7", "cbot7"); d.style.removeProperty("--cut7"); delete d.dataset.cut; }
  });
  getComputedStyle(devs[0]).getPropertyValue("--cut7"); // one style pass, with the transition off (see autoCrop)
  devs.forEach(d => { d.style.transition = ""; });
}
// today's crop instead of the plan's, when the plan would draw the pair smaller (true: today's is put on)
function keepToday(gen, devs, tEnd, tCut, cut, best) {
  const c0 = cropOf(devs[0]) ? cropCut(devs[0]) : 0;
  if (!best) { const m = measurePair(gen), f = (wh, c) => wh ? fitScale(wh[0], wh[1] + (c0 - c), true) : 0; best = c => Math.max(f(m.rowWH, c), f(m.sideWH, c), f(m.topWH, c)); }
  if (best(tCut) <= best(cut) * 1.01) return false;
  // as shallow as draws them that large: a pair as wide as the preview takes no more off its phones than it must, and
  // the rest of the height shows more of them (Change foreground color, Dim while scrolling and others:
  // "the bottom black bar margin could be used to make the phones larger"; today's fade left 55 px of black under them)
  const most = best(tCut) * .999; let c = cut; while (c < tCut && best(c) < most) c = c ? c + 1 : MIN_CUT;
  c = Math.min(c, tCut);
  devs.forEach(d => { d.style.transition = "none"; d.classList.remove("ctop7", "cbot7"); d.classList.add("crop7", "c" + tEnd + "7"); d.style.setProperty("--cut7", c + "px"); d.dataset.cut = c; });
  getComputedStyle(devs[0]).getPropertyValue("--cut7");
  devs.forEach(d => { d.style.transition = ""; });
  return true;
}
// A list setting's label inside the room its pair keeps for labels (section-order.js duoSizer): a longer choice's
// words get smaller until they fit, never wider than the room (Max, Dec 9, Show SponsorBlock chapters: "maximize the
// phone sizes. work on reducing pill size/width and text size inside the pill"). The room and the words are both sized
// in the label's em, so the fit holds at any scale; it is redone when the layout or the words change.
const FIT_MIN = .6;
function fitDuoText(gen) {
  gen.querySelectorAll(":scope > .dl7 > span[data-sz] > .dlx7").forEach(x => {
    const key = gen.dataset.lay + "|" + x.textContent + "|" + gen.className + "|" + gen.style.getPropertyValue("--labk") + "|" + x.parentElement.style.width + x.parentElement.style.minHeight;
    if (x._fit === key) return; x._fit = key;
    const over = () => x.scrollWidth > x.clientWidth + .5 || x.scrollHeight > x.clientHeight + .5;
    x.style.removeProperty("--fit7"); x.classList.remove("brk7"); if (!over()) return;
    let lo = FIT_MIN, hi = 1;
    x.style.setProperty("--fit7", String(lo)); if (over()) { x.classList.add("brk7"); return; } // (a word wider than the room at the smallest size breaks)
    for (let n = 0; n < 6; n++) { const mid = (lo + hi) / 2; x.style.setProperty("--fit7", mid.toFixed(3)); if (over()) hi = mid; else lo = mid; }
    x.style.setProperty("--fit7", lo.toFixed(3));
  });
}
// Labels beside the phones take the room the phones leave (Max, Dec 9, Ad-free casting quality and codecs: "the text inside
// the pills can be much larger and clearer, occupying more space more dynamically. especially for the green one when
// there's more than a few characters"): the phones keep the size the layout gave them, and the labels grow into the
// preview's free width beside them, their words up to LAB_MAX times larger and never taller than a phone. Every list
// comparison with labels beside its phones.
const LAB_MAX = 1.9, LAB_EDGE = 6;
function growLabels(gen, sc, canvas) {
  const spans = [...gen.querySelectorAll(":scope > .dl7 > span[data-sz]:not(.ask)")];
  gen.style.removeProperty("--labk"); spans.forEach(s => { s.style.width = ""; s.style.minHeight = ""; });
  const lay = gen.dataset.lay; if (!spans.length || !["column", "row", "side"].includes(lay)) return 0;
  const was = gen.offsetWidth, free = canvas.clientWidth / sc - was - 2 * LAB_EDGE / sc; if (free < 4) return 0;
  const per = lay === "column" ? free : free / 2; // (side by side, a label on each side)
  const w0 = Math.max(...spans.map(s => s.offsetWidth)), devH = Math.min(...[...gen.querySelectorAll(".side > .dev")].map(d => d.offsetHeight));
  let k = Math.min(LAB_MAX, (w0 + per) / w0);
  const set = () => { gen.style.setProperty("--labk", k.toFixed(3)); spans.forEach(s => { s.style.width = ""; }); };
  set(); while (k > 1.02 && spans.some(s => s.offsetHeight > devH * .9 || s.offsetWidth > w0 + per)) { k -= .08; set(); }
  if (k <= 1.02) { gen.style.removeProperty("--labk"); return 0; }
  // the whole free width is the label's: a longer choice's words then need shrinking less (fitDuoText)
  spans.forEach(s => { s.style.width = (w0 + per).toFixed(1) + "px"; s.style.minHeight = ""; });
  // a choice longer than the label's room takes more lines at that size (up to the phone's height) before its words shrink
  spans.forEach(s => { const x = s.querySelector(".dlx7"); if (!x) return; x.style.removeProperty("--fit7"); x.classList.remove("brk7");
    if (x.scrollHeight > s.clientHeight + .5) s.style.minHeight = Math.min(devH * .9, x.scrollHeight + 2).toFixed(1) + "px"; });
  return gen.offsetWidth - was;
}
// which layout a pair takes, given each layout's scale (0 = not possible)
function layPick(gen, S) {
  let pick = S.side >= Math.max(S.row, S.column) * 1.04 ? "side" : S.row >= S.column || scTurns ? "row" : "column";
  if (S.top >= S[pick] * 1.06) pick = "top";
  // with the engine on, labels beside two phones side by side give way to labels on top, and the pair pays
  // for it in size (the verdicts, Dec 2: Restore original titles and Search comments looked awkward)
  if (pick !== "column" && pick !== "top" && [...gen.querySelectorAll(".dev[data-plan], .dev.pu7")].some(d => framed(d.dataset.plan || d.dataset.pills)) && S.top >= S[pick] * TOP_COST) pick = "top";
  return pick;
}
// The pill under a whole pair (pairPill: "Animation slowed to 0.5x") sits just under the phones, its words the size of the
// Off / On labels on screen (Max, Dec 11: at the preview's foot, 8.5 px, it was "extremely small in text size and
// positioned awkwardly", far under the phones)
function footUnder(canvas, box, gen, sc, h) {
  const foot = canvas.querySelector(":scope > .foot"); if (!foot || !foot.querySelector(".fp7")) return;
  const lab = gen.querySelector(".dl7 > span"), fs = lab ? parseFloat(getComputedStyle(lab).fontSize) * sc : 12;
  foot.style.fontSize = (fs / .74).toFixed(1) + "px";
  foot.style.top = (box.offsetTop + Math.round(h * sc) + Math.round(fs * .6)) + "px"; foot.style.bottom = "auto";
}
function fitDev(orient) {
  const canvas = $("canvas"), box = canvas.querySelector(".scbox"), gen = box && box.querySelector(".duo7.gen");
  if (gen) { // the two phones sit side by side or stacked, whichever lets them be drawn larger
    // the pair's first moments (its own setup calls, the first caption) settle without animating
    if (!gen.dataset.fit) gen.dataset.fit = String(performance.now());
    const first = performance.now() - Number(gen.dataset.fit) < 250, resized = canvasResized && !first; canvasResized = false;
    // where everything was drawn before this change (a turning phone measures it before it reshapes)
    const turning = gen._turn, wasParts = first ? null : gen._was || pairSnap(gen); gen._turn = false; gen._was = null;
    if (first) gen.style.transition = "none"; // a new pair appears at its size; only later changes animate
    // the Off / On labels are sized for the screen (divided by --dsc), so a new pair is measured once,
    // given its scale, and measured again with its labels at their real size
    // (a few rounds: a label that wraps differently at its real size changes the pair's width, and so its scale)
    // (again when the preview changed size: the labels keep their size on screen at the new scale)
    // a new round of the same comparison starts in the layout the last round ended in (see below): the
    // labels are then sized for that layout, not for the best one (Nov 24 round 4: sized for the best,
    // they stuck out of the preview for the first moment of a round in six comparisons)
    // (only a layout from an earlier round's pair: a pair's own first calls, made while it is still being
    // drawn, used to fix its layout for good: Nov 24, eight comparisons began with labels beside the phones)
    const memoLay = first && !resized && pairMemo && pairMemo.gen !== gen && pairMemo.k === scPlaying && pairMemo.size === canvas.clientWidth + "x" + canvas.clientHeight ? pairMemo.lay : null;
    const LAY_WH = { side: "sideWH", row: "rowWH", column: "colWH", top: "topWH" };
    let settledLay = null;
    if (first || resized) {
      const f = (wh) => wh ? fitScale(wh[0], wh[1], true) : 0;
      // labels sized for one layout: the pair's dsc follows that layout's scale until it settles
      const conv = (m, L) => { for (let n = 0; n < 6; n++) {
        const best = L ? f(m[LAY_WH[L]]) : scTurns ? Math.max(f(m.rowWH), f(m.sideWH), f(m.topWH)) : Math.max(f(m.rowWH), f(m.colWH), f(m.sideWH), f(m.topWH)), was = parseFloat(gen.style.getPropertyValue("--dsc")) || 0;
        gen.style.setProperty("--dsc", best.toFixed(3)); if (Math.abs(best - was) < .005) break;
        m = measurePair(gen);
      } return m; };
      // the layout is chosen with the labels sized for the largest one, and the labels are then sized for the layout
      // chosen (sized only for the largest, a pair that took another layout, labels on top larger but not by enough to
      // win, was drawn at a scale its labels were not sized for, and the next round of the same story, sized for its
      // real layout, came out 2% smaller: Timestamps / When paused in App view, Dec 10, "pressing the card a second time
      // scales the phones down"). The choice is kept below: with the labels at the chosen layout's size, a close call
      // could go the other way and flip back and forth.
      const settle = () => { let m = measurePair(gen), L = memoLay && m[LAY_WH[memoLay]] ? memoLay : null;
        if (!L) { m = conv(m, null); L = layPick(gen, { side: f(m.sideWH), row: f(m.rowWH), column: f(m.colWH), top: f(m.topWH) }); }
        conv(m, L); settledLay = L; };
      // the cut is planned again once the labels have their real size: planned with the labels at the starting
      // scale, the pair measured taller than it is drawn, and the fade went deeper than the phones needed
      // (Play next in queue type: 9 px of black under the pair)
      const cuts = () => [...gen.querySelectorAll(".side > .dev")].map(d => d.dataset.cut || "").join();
      planCut(gen); settle(); const c1 = cuts(); if (!gen.querySelector(".dev.pu7, .dev.pr7")) { planCut(gen); if (cuts() !== c1) settle(); }
    }
    const { rowWH, colWH, sideWH, topWH } = measurePair(gen);
    const row = fitScale(rowWH[0], rowWH[1], true), col = fitScale(colWH[0], colWH[1], true), side = sideWH ? fitScale(sideWH[0], sideWH[1], true) : 0, top = fitScale(topWH[0], topWH[1], true);
    const S = { side, row, column: col, top }, WH = { side: sideWH, row: rowWH, column: colWH, top: topWH };
    let pick = settledLay && S[settledLay] ? settledLay : layPick(gen, S);
    // a new round of the same comparison starts in the layout the last round ended in (Show
    // only in fullscreen flashed its labels beside the phones at each restart, before the turn put them
    // back on top): every round looks the same, and only a real change (another preview size) re-picks
    if (memoLay && S[memoLay]) pick = memoLay;
    // a caption changing mid-story must not flip the layout back and forth or nudge the size:
    // keep the current layout (and scale) unless the new one is clearly better
    // (not when the preview itself changed size: then the pair takes the layout a new pair would get there,
    // or the next round of the story would pop to it; see the observer below fitDev)
    const cur = gen.dataset.lay, curSc = parseFloat(gen.style.scale) || 0;
    if (!first && !resized && cur && S[cur] && S[pick] < S[cur] * 1.1) pick = cur;
    let sc = S[pick];
    // (never larger than what fits: with only a few px of black left around the phones, the old 3% of
    // slack cut a turning phone or a longer caption at the preview's edge)
    if (!first && !resized && pick === cur && Math.abs(sc - curSc) / curSc < .06 && sc > curSc * .97) sc = Math.min(curSc, sc);
    const [w0, h0] = WH[pick], w = w0, h = h0;
    // a layout change (a phone turning mid-story): each caption flows from its old place to the new one
    // while its box, font and line breaks morph into the new shape, in step with the phones resizing.
    // Positions are read in the pair's own (unscaled) coordinates, so the pair's scale animation and the
    // caption's move add up to one smooth path.
    const caps = [...gen.querySelectorAll(":scope > .dl7 > .sf7")], was = gen.dataset.lay, moved = !first && was && (was !== pick || turning);
    const snap = c => inPair(gen, c);
    // where each caption was last drawn (a phone may already have turned before this call)
    const before = moved ? caps.map(c => c._pos || snap(c)) : null;
    gen.dataset.lay = pick; pairMemo = { k: scPlaying, lay: pick, size: canvas.clientWidth + "x" + canvas.clientHeight, gen };
    // The final layout lands at once, captions in their final places (hidden while their gliding copies
    // move); the phones and labels glide there (pairGlide). Taking the captions out of the flow until
    // the end of the move made everything jump into place when they came back.
    gen.classList.remove("capgo"); gen.classList.toggle("capside", pick === "side"); gen.classList.toggle("labright", pick === "column"); gen.classList.toggle("labout", pick === "row" || pick === "side"); gen.style.flexDirection = pick === "column" ? "column" : "row";
    // a phone turning while the pair's scale changes a lot: the phone's size and the pair's scale glide together, and
    // their product swells past both ends mid-turn (Show light in at 360 px: a portrait pair at 1.64x turning to a
    // landscape pair at 0.83x was 174 px wide halfway, against 151 and 157 at the ends, and cut by the preview).
    // A shrinking scale arrives early and a growing one starts late, so the phones never pass their larger end.
    // (the next layout of the pair goes back to the usual glide)
    if (gen._trTurn && gen.style.transition === gen._trTurn) gen.style.transition = ""; gen._trTurn = null;
    if (turning && !first && curSc && Math.abs(sc - curSc) / curSc > .15) gen.style.transition = gen._trTurn = sc < curSc ? "scale .3s var(--ease)" : "scale .3s var(--ease) .2s";
    gen.style.scale = sc.toFixed(3); if (first || resized || !gen.style.getPropertyValue("--dsc")) gen.style.setProperty("--dsc", sc.toFixed(3));
    const grown = growLabels(gen, sc, canvas);
    fitDuoText(gen);
    pairGlide(gen, wasParts);
    if (before) { const ends = finalCapPlaces(gen); caps.forEach((c, i) => glideCap(gen, c, before[i], ends[i])); }
    // the other phone turning a moment later changes where the captions end: retarget them
    else if (caps.some(c => c._gliding)) { const ends = finalCapPlaces(gen); caps.forEach((c, i) => { if (c._gliding) c._gliding._to = ends[i]; }); }
    caps.forEach(c => { if (!c._gliding) c._pos = snap(c); });
    box.style.width = Math.round((w + grown) * sc) + "px"; box.style.height = Math.round(h * sc) + "px";
    // a pair held by the width (two Shorts phones in the taller Shorts preview) leaves black to spare up and down: it
    // sits in the middle of it, not all of it under the phones (only the spare: a pair that fills the height stays
    // where it was, clear of the progress line)
    // (measured in the preview height the pair appeared in: the preview area still opening or closing must not move
    // it, Nov 28)
    // (a preview area that is still opening counts at the height it opens to: the stage box's running size animation)
    { if (gen._mtH === undefined) { const sb = canvas.closest(".stagebox"), an = sb && sb.getAnimations().find(a => a.playState === "running" && a.effect && a.effect.getKeyframes().some(f => f.height)), kf = an && an.effect.getKeyframes().filter(f => f.height);
        gen._mtH = canvas.clientHeight + (kf && !canvas.style.height ? (parseFloat(kf[kf.length - 1].height) || sb.offsetHeight) - sb.offsetHeight : 0); } const mt0 = parseFloat(box.style.marginTop) || 0, top0 = box.offsetTop - mt0, free = gen._mtH - parseFloat(getComputedStyle(canvas).paddingBottom) - Math.round(h * sc);
      // (spare first, then the evening-out below: a pair with no spare gets none, whatever the correction)
      // (not for half phones, .crop7: their cut end is masked out, so the box's height is not what is drawn; nor for
      // a story that turns a phone, scTurns: the turned phone needs the room the box leaves; nor for landscape phones,
      // whose messages, toast7 low on the phone, reach into the room under them later in the story)
      const spare = scTurns || gen.querySelector(".dev.crop7, .dev.land") ? 0 : free / 2 - top0; let mt = spare > 2 ? Math.max(0, spare + (gen._mtFix || 0)) : 0; box.style.marginTop = mt > 0 ? mt.toFixed(1) + "px" : "";
      // evened out by what is drawn (the labels stand a little above the pair's box, the captions end a little inside it)
      if (spare > 2 && first) { const c = canvas.getBoundingClientRect(), k = c.height / canvas.offsetHeight || 1, els = [...gen.querySelectorAll(".dev, .dl7 > span, .dl7 > .sf7")].filter(e => e.offsetWidth).map(e => e.getBoundingClientRect());
        if (els.length) { const up = Math.min(...els.map(e => e.top)) - c.top, down = c.top + (gen._mtH - parseFloat(getComputedStyle(canvas).paddingBottom)) * k - Math.max(...els.map(e => e.bottom)); const fix = (down - up) / 2 / k; gen._mtFix = fix; mt = Math.max(0, mt + fix); box.style.marginTop = mt.toFixed(1) + "px"; } } }
    if (first) { box.style.transition = "none"; void gen.offsetWidth; gen.style.transition = ""; box.style.transition = ""; }
    footUnder(canvas, box, gen, sc, h);
    return;
  }
  const duo = box && box.querySelector(".duo7"), dev = duo || (box && box.querySelector(".dev")); if (!dev) return;
  const o = duo ? "duo" : orient || (dev.classList.contains("land") ? "land" : "port"), [w, h0] = DEV_SIZE[o], h = h0 - (o === "port" && cropOf(dev) ? cropCut(dev) : 0);
  const sc = fitScale(w, h), first = !dev.style.getPropertyValue("--dsc");
  // a phone or a hand-built pair appears at its size; only later changes animate (the popup panels pair
  // used to zoom in from its unscaled size because .duo7 transitions its scale)
  if (first) { dev.style.transition = "none"; box.style.transition = "none"; }
  dev.style.scale = sc.toFixed(3); if (first) dev.style.setProperty("--dsc", sc.toFixed(3));
  box.style.width = Math.round((w + 6) * sc) + "px"; box.style.height = Math.round((h + 6) * sc) + "px";
  if (first) { void dev.offsetWidth; dev.style.transition = ""; box.style.transition = ""; }
}
// The preview can change size while a comparison shows (its scene redrawn under it, the tab's preview area
// opening, the window turning). The pair is laid out again at once, gliding to the layout a new pair gets
// at that size; before, it kept the old one until the story's next round drew the pair again, which then
// popped to it (Voice over translation started with its Off / On labels beside the phones and
// jumped to the top a moment later). Fonts arriving late change the labels' size the same way.
let canvasResized = false;
(() => {
  const canvas = document.getElementById("canvas"); if (!canvas) return; // ($ is defined by a later script)
  let size = "";
  const refit = force => {
    if (force) { fontRound++; PAIR_MEMO.clear(); } // (also while no preview shows: the next one is measured anew)
    const now = canvas.clientWidth + "x" + canvas.clientHeight, gen = canvas.querySelector(".scbox .duo7.gen");
    if (!force && now === size) return; size = now;
    if (!gen || !canvas.classList.contains("show") || !gen.dataset.lay) return;
    canvasResized = true; fitDevSoon();
  };
  if (window.ResizeObserver) new ResizeObserver(() => refit(false)).observe(canvas);
  if (document.fonts) document.fonts.addEventListener("loadingdone", () => refit(true));
})();
const devScale = dev => (dev.getBoundingClientRect().width / (dev.offsetWidth || 1)) || 1;
// Scenarios are drawn twice, Off and On side by side. scSide is the side being drawn (null for a
// scenario that draws its own comparison); scStretch slows the whole story down to the 11 s budget.
let scSide = null, scStretch = 1;
function setScStretch(v) { return (scStretch = v); } // set from another file
function setScSide(v) { return (scSide = v); } // set from another file
// scAgain: this draw is not the first since the card was selected (a toggle redrew the comparison, or a
// round of its loop started again). A story whose motion only shows the change once reads it and draws its
// end state at once (Docked miniplayer, "why does the animation restart/reset every toggle")
let scAgain = false;
function setScAgain(v) { return (scAgain = v); } // set from another file
// A scenario that tells its story with a message inside the phones (toast7, check7, a .toastin pill)
// gets no caption under them: the caption only repeated that message and took room from the phones.
// Read from the scenario's own code, so every scenario follows it, including new ones.
let scTold = false;
function setScTold(v) { return (scTold = v); } // set from another file
// A story that turns a phone keeps its two phones side by side: stacked phones would have to swap to side
// by side as one turns (or back), and on the way the moving phone crosses the other. Read from the code.
let scTurns = false;
function setScTurns(v) { return (scTurns = v); } // set from another file
let scPlaying = null, pairMemo = null; // the comparison on screen (setting and the values compared: another value has other labels, Nov 24 round 4), and the layout its pair has now (fitDev)
function setScPlaying(v) { return (scPlaying = v); } // set from another file
const turnsPhone = fn => /\b(turn|turnTo|rotate)\(/.test(String(fn));
const SCN_TURNS = new Set(); // stories whose turn is in a helper they are given (gestureScen's result)
const toldInside = fn => /toast7\(|check7\(|toastin|dlgPill\(/.test(String(fn)); // dlgPill: toast7 at the bottom of a cropped phone (demos/more.js)
// The situation line: the first one of a story is there with the phones (it used to fade in 160 ms
// after them); a later, different line crossfades; the same line again (each new run) stays put.
// The blue line over a comparison only says what the drawing can't show: time passing, the app in the
// background, a tablet, a vibration, a step in a sequence (every line that only named the
// screen or the gesture drawn was redundant). Such a line passes keep = true; the rest are dropped here,
// so a new scenario has no line unless it asks for one, and the empty line takes no room.
function situation(text, keep) {
  if (!keep || scSide && scSide.i) return; const el = document.querySelector("#canvas .sit"); if (!el) return;
  if (el.textContent === text) return;
  if (!el.textContent) { el.style.transition = "none"; el.textContent = text; el.style.opacity = 1; void el.offsetWidth; el.style.transition = ""; return; }
  el.style.opacity = 0; later(() => { el.textContent = text; el.style.opacity = 1; }, 160);
}
function setFoot(text) {
  if (scTold) return;
  if (scSide) {
    const f = scSide.foot; if (f.textContent === text) return;
    const gen = f.closest(".duo7.gen");
    // a caption already on screen is swapped in one beat (out, new text and layout, in); the first one just appears
    // new words fade up in place (no gap); if the layout changes with them, fitDev flows it to its new place
    const shown = gen && f.textContent && gen.dataset.fit && performance.now() - Number(gen.dataset.fit) > 250;
    if (gen) gen._was = gen._was || pairSnap(gen); // the phones glide if the new words change the layout
    f.textContent = text;
    const fade = () => { if (shown && !f._gliding) f.animate([{ opacity: .35 }, { opacity: 1 }], { duration: 260, easing: "ease-out" }); };
    if (gen) fitDevSoon(undefined, fade); else fade();
    return;
  } const el = document.querySelector("#canvas .foot"); if (el) el.textContent = text; }
// A vibration: the phone trembles fast with a tiny amplitude (a big slow shake read as "no"), arcs
// ripple out on both sides, and a vibrate icon pops up over the phone and buzzes with it. Without
// vibration the same moment shows the icon crossed out and still, so both sides mark the event.
const BUZZ_MS = 120; // the drawn tremble and the phone's own vibration last the same and start together
// Haptics a Morphe setting switches on and off: a feature's own "... haptic feedback" switch (Hold gesture:
// HoldGestureController.haptic returns early when it is off; Swipe controls: config.shouldEnableHapticFeedback()). Every
// buzz a story of that feature (its Morphe patch) draws follows the switch ("Enable haptic feedback" must
// influence the other Hold gesture animations): the switch's own story compares its two sides (the vibrate mark crossed
// out on Off); any other story of the feature draws the buzz while the switch is on and no mark at all while it is off.
// Found from the catalogue, so a new feature with such a switch follows it by itself. (YouTube's own haptics, the
// Disable haptic feedback cards, are their own comparisons.)
const hapticGates = {};
function hapticGate(k) {
  if (!k || !PREF[k]) return undefined;
  if (k in hapticGates) return hapticGates[k];
  const patch = PREF[k].patch;
  return (hapticGates[k] = patch ? Object.keys(PREF).find(x => /_haptic_feedback$/.test(x) && !/^morphe_disable_/.test(x) && PREF[x].type === "boolean" && PREF[x].patch === patch) : undefined);
}
function buzz(dev, on) {
  { const k = scKey || selected, g = hapticGate(k); if (g && k !== g) { if (V(g) === false) { dev.querySelectorAll(".vib7").forEach(e => e.remove()); return; } on = true; } }
  // the real vibration first, so it lands on the same frame as the tremble below
  // the phone itself vibrates only while haptics are on for the setting (its toggle on On); the
  // drawn tremble still shows on the side that vibrates
  if (on && !(selected && /haptic/.test(selected) && V(selected))) try { navigator.vibrate && navigator.vibrate(BUZZ_MS); } catch { /* not supported */ }
  const host = dev;
  host.querySelectorAll(".vib7").forEach(e => e.remove());
  host.insertAdjacentHTML("beforeend", `<div class="vib7 ${on ? "on" : "off"}">${I(on ? "vibration" : "phone7")}</div>`);
  const ic = host.querySelector(".vib7");
  clock.after("steps", on ? 650 : 750, () => ic.classList.add("out")); clock.after("steps", 1000, () => ic.remove());
  if (!on) return;
  dev.classList.remove("buzz"); void dev.offsetWidth; dev.classList.add("buzz");
  dev.querySelectorAll(".waves").forEach(w => { w.classList.remove("go"); void w.offsetWidth; w.classList.add("go"); });
}
// steps belong to the scenario that scheduled them; a replaced scenario never runs its leftover steps
// a sub-step inside a comparison step (not slowed down again); it belongs to the same pass
const later = (fn, ms) => clock.after("steps", ms, fn);
const atNow = (ms, f, side) => clock.after("steps", ms * scStretch, () => { const p = scSide; scSide = side; try { f(); } finally { scSide = p; } });
// While a comparison is being drawn its steps are collected (scCollect) and then started together, with
// any idle lead-in trimmed: the first thing that happens comes at most LEAD_MS after the phones appear,
// in every story, whatever times it was written with (an 0.8 s wait with nothing moving read as lag).
const LEAD_MS = 60; // no delays anywhere, a story starts as its button is pressed
// ...except the starting state, which must be seen before it changes (New tab review, Dec 8, Restore old Cast behavior:
// "the initial part ... is too short ... it's important the engine shows/considers the initial state with enough time"):
// a comparison's first step comes OPEN_LEAD_MS after the phones appear (a slider's live redraw keeps LEAD_MS). A story
// that needs more holds it with at(0, KEEP); the engine flags a first change before 1 s (codecheck "opening").
const OPEN_LEAD_MS = 400;
let liveRedraw = false;
function setLiveRedraw(v) { return (liveRedraw = v); } // set from another file (section-order.js liveScenario)
let scCollect = null;
function setScCollect(v) { return (scCollect = v); } // set from another file
const at = (ms, f) => { if (scCollect) { scCollect.push([ms, f, scSide]); return; } return atNow(ms, f, scSide); };
// A wait that is the story itself (a button that stays up a while, then hides): at(0, KEEP) starts the clock
// at once, so the lead-in trim above keeps the wait (Auto hide skip button hid at once: its only step was the
// hide, so the 2.8 s before it counted as idle lead-in)
const KEEP = () => {};
// steps due at the same moment (the two phones' turns, say) run in one timer, in the order they were
// written, so their layout work is done once for both (see fitDevSoon)
function startCollected(list) {
  // a story that turns its phone keeps a 300 ms lead: a turn started while the pair is still settling into
  // place left a phone cut by the edge of the preview (animcheck phone-clipped, round 137)
  const lead = list.length ? Math.max(0, Math.min(...list.map(x => x[0])) - (scTurns ? Math.max(300, OPEN_LEAD_MS) : liveRedraw ? LEAD_MS : OPEN_LEAD_MS)) : 0, due = new Map();
  list.forEach(([ms, f, side]) => { const t = ms - lead; if (!due.has(t)) due.set(t, []); due.get(t).push([f, side]); });
  due.forEach((steps, t) => clock.after("steps", t * scStretch, () => steps.forEach(([f, side]) => {
    const p = scSide; scSide = side;
    try { f(); } catch (e) { setTimeout(() => { throw e; }); } finally { scSide = p; }
  })));
}
// One way for every finger to arrive (stage demos, phone stories, the tutorial): it fades in where
// it lands ("a fade in, rather than a pop in", for every animation). A hidden finger
// is first put in its place with transitions off: a finger just made or just reset had no drawn
// start to fade from, so it popped in, and one hidden elsewhere slid in from its last spot.
const FINGER_FADE = 200;
// A finger that fades in lands on the screen; moving it on from there before it taps is a drag, so it
// shows its hold ring (Pinch-to-zoom's fingers had none; every drag in every story). After
// a tap it is lifted, and a move is only the hand going to the next spot.
function fingerShow(f, x, y, ms = 0) {
  if (!f.classList.contains("show")) { f.style.transition = "none"; f.style.left = x + "px"; f.style.top = y + "px"; void f.offsetWidth; ms = 0; f._lifted = false; f.classList.remove("hold"); }
  else if (ms && !f._lifted) f.classList.add("hold");
  f.style.transition = (ms ? `left ${ms}ms var(--ease), top ${ms}ms var(--ease), ` : "") + `opacity ${FINGER_FADE}ms var(--ease)`;
  f.style.left = x + "px"; f.style.top = y + "px"; f.classList.add("show");
}
function fingerTo(f, x, y, ms = 0) { fingerShow(f, x, y, ms); }
function tapF(f) { f._lifted = true; f.classList.remove("hold", "tap"); void f.offsetWidth; f.classList.add("tap"); }
const miniSeek = (pct = 30, marks = []) => part7(PARTS.player.seekbar, `<div class="msk" style="position:absolute;left:8%;right:8%;bottom:16%;height:3px;background:rgba(255,255,255,.3)"><div class="mp" style="position:absolute;left:0;top:0;bottom:0;width:${pct}%;background:#ff0033;transition:width .9s linear"></div>${marks.map(m => `<i style="position:absolute;left:${m}%;top:-1px;width:2px;height:5px;background:#000"></i>`).join("")}</div>`, true);
// the time over the mini seekbar, as YouTube puts it: just above the bar's left end, never on it
// ("Copy timestamp by default" drew it across the seekbar); one helper for every story with a time
const miniTime = (txt, cls = "") => part7(PARTS.player.time, `<div class="mtm7${cls ? " " + cls : ""}" style="position:absolute;left:8%;bottom:calc(16% + 6px);font-size:8px;line-height:1;color:#ddd;white-space:nowrap">${txt}</div>`, true);
const miniVideo = (i = 0, h = "100%") => `<div style="position:absolute;left:0;right:0;top:0;height:${h};background:${ART[i]}"></div>`;
function haptic(eventLabel, script) {
  return (box, disabled) => {
    const portrait = script.portrait;
    // letterbox: a 16:9 video on the wider phone screen, with black bars at the sides (zoom fills them);
    // the seekbar stays drawn on top, as in the app
    const land = script.letterbox ? `<div style="position:absolute;inset:0;background:#000"></div><div class="mv7" style="position:absolute;top:0;bottom:0;left:11%;right:11%;background:${ART[1]}"></div>${miniSeek(30, [45, 62, 80])}` : `${miniVideo(1)}${miniSeek(30, [45, 62, 80])}`;
    box.innerHTML = device(portrait ? "port" : "land", portrait ? `${miniVideo(1, "34%")}<div style="position:absolute;left:0;right:0;top:34%;bottom:0;background:#0f0f0f"></div>` : land);
    const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
    script.run(dev, f, () => buzz(dev, !disabled));
    // the event is the situation line; vibrates / no vibration is what the buzz icon (or the crossed-out
    // one) shows on each phone, so there is no caption repeating it under them. No line when the phones
    // already say the event (the "Release to cancel" pill, the held finger with its 2x pill)
    if (eventLabel) situation(eventLabel); // no blue line on the haptics stories
    return "";
  };
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { SC_HOLD, SC_FADE, SCN_HOLD, AWAY, SCN, SCN_KNOWS, scen, DEV_SIZE, labAttr, pairPill, footPill, duo7, cropCut,
  ENGINE, autoCrop, scKey, setScKey, storyKey, part7, cropOf, devBand, device, playerArea, setOrient, rotate,
  setScDrawing, fitScale, inPair, MOVE_MS, setPairMs, moveEase, pairSnap, fitDev, devScale, scStretch, scSide,
  setScStretch, setScSide, scAgain, setScAgain, scTold, setScTold, scTurns, setScTurns, setScPlaying, turnsPhone,
  SCN_TURNS, toldInside, situation, buzz, later, setLiveRedraw, scCollect, setScCollect, at, KEEP, startCollected,
  fingerShow, fingerTo, tapF, miniSeek, miniTime, miniVideo, haptic };
expose({ SC_FADE: () => SC_FADE, SC_HOLD: () => SC_HOLD, SCN_HOLD: () => SCN_HOLD, AWAY: () => AWAY, SCN: () => SCN,
  SCN_KNOWS: () => SCN_KNOWS, scen: () => scen, DEV_SIZE: () => DEV_SIZE, labLook: () => labLook,
  labAttr: () => labAttr, pairPill: () => pairPill, footPill: () => footPill, duo7: () => duo7,
  CROP_CUT: () => CROP_CUT, CROP_FADE: () => CROP_FADE, CROP_CUT_OF: () => CROP_CUT_OF, cropCut: () => cropCut,
  ENGINE: () => ENGINE, ENGINE_ON: () => ENGINE_ON, framed: () => framed, piled: () => piled, MIN_CUT: () => MIN_CUT,
  DEEP_GAIN: () => DEEP_GAIN, TOP_COST: () => TOP_COST, planOf: () => planOf, CROP7: () => CROP7,
  SEEK_ZOOM_CUT: () => SEEK_ZOOM_CUT, PLAYER_ONLY_KEEP: () => PLAYER_ONLY_KEEP, autoCrop: () => autoCrop,
  scKey: () => scKey, setScKey: () => setScKey, storyKey: () => storyKey, partNow: () => partNow, part7: () => part7,
  cropOf: () => cropOf, devBand: () => devBand, FINGER_K: () => FINGER_K, FINGER_SCALE: () => FINGER_SCALE,
  fingerSize: () => fingerSize, device: () => device, PILL_LINE: () => PILL_LINE, PILL_SEL: () => PILL_SEL,
  pillText: () => pillText, pillUnder: () => pillUnder, pfPlace: () => pfPlace, TITLE_PX: () => TITLE_PX,
  pillProbe: () => pillProbe, pillsMatch: () => pillsMatch, pillSet: () => pillSet, CLEAR_SEL: () => CLEAR_SEL,
  hidBehind: () => hidBehind, leaving: () => leaving, pillClear: () => pillClear, playerArea: () => playerArea,
  setOrient: () => setOrient, rotate: () => rotate, fitQueue: () => fitQueue, scDrawing: () => scDrawing,
  setScDrawing: () => setScDrawing, fitDevSoon: () => fitDevSoon, fitScale: () => fitScale, PAIR_MEMO: () => PAIR_MEMO,
  fontRound: () => fontRound, measurePair: () => measurePair, inPair: () => inPair, MOVE_MS: () => MOVE_MS,
  pairMs: () => pairMs, setPairMs: () => setPairMs, moveEase: () => moveEase, finalCapPlaces: () => finalCapPlaces,
  glideCap: () => glideCap, pairParts: () => pairParts, pairSnap: () => pairSnap, absOff: () => absOff,
  pairTargets: () => pairTargets, pairGlide: () => pairGlide, SLACK_PX: () => SLACK_PX, planCut: () => planCut,
  keepToday: () => keepToday, FIT_MIN: () => FIT_MIN, fitDuoText: () => fitDuoText, LAB_MAX: () => LAB_MAX,
  LAB_EDGE: () => LAB_EDGE, growLabels: () => growLabels, layPick: () => layPick, footUnder: () => footUnder,
  fitDev: () => fitDev, canvasResized: () => canvasResized, devScale: () => devScale, scSide: () => scSide,
  scStretch: () => scStretch, setScStretch: () => setScStretch, setScSide: () => setScSide, scAgain: () => scAgain,
  setScAgain: () => setScAgain, scTold: () => scTold, setScTold: () => setScTold, scTurns: () => scTurns,
  setScTurns: () => setScTurns, scPlaying: () => scPlaying, pairMemo: () => pairMemo, setScPlaying: () => setScPlaying,
  turnsPhone: () => turnsPhone, SCN_TURNS: () => SCN_TURNS, toldInside: () => toldInside, situation: () => situation,
  setFoot: () => setFoot, BUZZ_MS: () => BUZZ_MS, hapticGates: () => hapticGates, hapticGate: () => hapticGate,
  buzz: () => buzz, later: () => later, atNow: () => atNow, LEAD_MS: () => LEAD_MS, OPEN_LEAD_MS: () => OPEN_LEAD_MS,
  liveRedraw: () => liveRedraw, setLiveRedraw: () => setLiveRedraw, scCollect: () => scCollect,
  setScCollect: () => setScCollect, at: () => at, KEEP: () => KEEP, startCollected: () => startCollected,
  FINGER_FADE: () => FINGER_FADE, fingerShow: () => fingerShow, fingerTo: () => fingerTo, tapF: () => tapF,
  miniSeek: () => miniSeek, miniTime: () => miniTime, miniVideo: () => miniVideo, haptic: () => haptic },
  { autoCrop: v => (autoCrop = v), scKey: v => (scKey = v), setScKey: v => (setScKey = v), partNow: v => (partNow = v),
  part7: v => (part7 = v), devBand: v => (devBand = v), device: v => (device = v), pillUnder: v => (pillUnder = v),
  pfPlace: v => (pfPlace = v), pillProbe: v => (pillProbe = v), pillsMatch: v => (pillsMatch = v),
  pillSet: v => (pillSet = v), hidBehind: v => (hidBehind = v), pillClear: v => (pillClear = v),
  setOrient: v => (setOrient = v), rotate: v => (rotate = v), fitQueue: v => (fitQueue = v),
  scDrawing: v => (scDrawing = v), setScDrawing: v => (setScDrawing = v), fitDevSoon: v => (fitDevSoon = v),
  fitScale: v => (fitScale = v), fontRound: v => (fontRound = v), measurePair: v => (measurePair = v),
  inPair: v => (inPair = v), pairMs: v => (pairMs = v), setPairMs: v => (setPairMs = v),
  finalCapPlaces: v => (finalCapPlaces = v), glideCap: v => (glideCap = v), pairSnap: v => (pairSnap = v),
  pairTargets: v => (pairTargets = v), pairGlide: v => (pairGlide = v), planCut: v => (planCut = v),
  keepToday: v => (keepToday = v), fitDuoText: v => (fitDuoText = v), growLabels: v => (growLabels = v),
  layPick: v => (layPick = v), footUnder: v => (footUnder = v), fitDev: v => (fitDev = v),
  canvasResized: v => (canvasResized = v), scSide: v => (scSide = v), scStretch: v => (scStretch = v),
  setScStretch: v => (setScStretch = v), setScSide: v => (setScSide = v), scAgain: v => (scAgain = v),
  setScAgain: v => (setScAgain = v), scTold: v => (scTold = v), setScTold: v => (setScTold = v),
  scTurns: v => (scTurns = v), setScTurns: v => (setScTurns = v), scPlaying: v => (scPlaying = v),
  pairMemo: v => (pairMemo = v), setScPlaying: v => (setScPlaying = v), situation: v => (situation = v),
  setFoot: v => (setFoot = v), hapticGate: v => (hapticGate = v), buzz: v => (buzz = v),
  liveRedraw: v => (liveRedraw = v), setLiveRedraw: v => (setLiveRedraw = v), scCollect: v => (scCollect = v),
  setScCollect: v => (setScCollect = v), startCollected: v => (startCollected = v), fingerShow: v => (fingerShow = v),
  fingerTo: v => (fingerTo = v), tapF: v => (tapF = v), haptic: v => (haptic = v) });
