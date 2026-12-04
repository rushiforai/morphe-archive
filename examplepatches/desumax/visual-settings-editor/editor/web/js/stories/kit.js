"use strict";
// Off / On comparison animations: the kit (scen, the canvas, phones, finger, captions helpers).
import "../scenes/extras.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { $ } from "../dom.js";
import { I, esc, ART, A, selected, V, NEG_WORD, clock } from "../core.js";

// ------------------------------------------------------------------ scenario animations (standard canvas)
// Every scenario uses the same frame: fade the preview to black (220 ms), caption top-left with the
// setting and its new state, device illustration in the middle, one-line outcome at the bottom,
// a progress line, then fade back (220 ms). Body length is SC_HOLD.
const SC_FADE = 220, SC_HOLD = 3000;
const SCN_HOLD = {}; // per-scenario body length when a story needs longer than SC_HOLD
// Settings whose story acts away from their parent's part in the preview (a feed thumbnail, an alert), so
// selecting them doesn't flash that part (Max, Nov 25: Feed thumbnail like count flashed the dislike count)
const AWAY = new Set();
const SCN = {};
// list values Morphe added that a story already draws (Max, Dec 2: Auto captions visibility's Default was drawn, yet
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
const duo7 = (left, right, sides = [[false, "Off"], [true, "On"]]) => `<div class="duo7 gen">${[left, right].map((html, i) => `<div class="dl7"><span class="${NEG_WORD.has(sides[i][1]) ? "neg" : i ? "on" : ""}">${esc(sides[i][1])}</span><div class="side">${device("port", html)}</div><div class="sf7"></div></div>`).join("")}</div>`;
// The faded half phone (Max, rounds 140 to 142). Two whole upright phones side by side are narrow and
// tall: the preview's height limits them and most of its width stays black. A story whose point sits
// in the top part of the screen (or the bottom part) shows only that part: the rest of the phone fades
// out and takes no room, so the pair is drawn about a third larger. The phone keeps its whole drawing
// (92 x 172, every position in a story stays as it was); only CROP_CUT px of it, at the far end, is
// cut away (preview.css .crop7). Turned on its side the phone is whole again, the cut sliding away
// with the turn. Message pills stay in the part that is shown (devBand, keepPillIn, pillOffText).
// The stories are listed here, by setting, not at each story: one list, one place to add or take out.
// Never a story that swipes whole Shorts (.sv7): the swipe is the story, top to bottom (Max, Nov 30).
// Not for stories that turn the phone with turn() / turnTo() (their slot is sized for the whole phone);
// rotate() is fine.
const CROP_CUT = 44, CROP_FADE = 12; // the same lengths as --cut7 and --fade7 in preview.css
// a story whose phone keeps more of its lower half: a shorter cut (Max, Nov 28: Remove viewer discretion
// dialog, its messages even lower, under the dialog)
// the same for parts that reached into the fade (Nov 29 17:11, found by the faded rule once it allowed 2 px)
// (Download post images: its messages in the black part under the post, Max, Dec 1)
// (Search within channel: less of its bottom faded, Max, Dec 1)
const CROP_CUT_OF = { morphe_post_image_download: 16, morphe_channel_search: 20, morphe_remove_viewer_discretion_dialog: 20, morphe_dearrow_connection_toast: 24, morphe_hide_comments_none_yet: 24, morphe_custom_filter: 38, morphe_override_youtube_music_buttons: 38 };
const cropCut = dev => (dev && +dev.dataset.cut) || CROP_CUT;
const CROP7 = {};
("hide_artist_cards hide_channel_buttons hide_get_premium_button hide_handle hide_help_feedback_menu "
  + "hide_history_shelf hide_image_shelf hide_invite_to_message_card hide_notifications_menu_header hide_latest_videos_button "
  + "hide_notify_me_button hide_search_term_thumbnails hide_show_more_button hide_subscribed_channels_bar "
  + "hide_subscribed_channels_bar_names hide_unavailable_videos_hidden_banner hide_web_search_results hide_you_may_like_section "
  + "hide_floating_microphone_button playlist_hide_removal_snackbar hide_aislist_blocklist_home hide_aislist_blocklist_search "
  + "hide_aislist_warnlist_home hide_aislist_warnlist_search hide_filter_bar_in_comments hide_filter_bar_in_history "
  + "hide_filter_bar_in_related_videos hide_filter_bar_in_search hide_keyword_content_comments hide_keyword_content_home hide_keyword_content_subscriptions hide_keyword_content_search hide_keyword_content_posts hide_channel_tab "
  + "override_youtube_music_buttons settings_search_history series_tracker hide_toolbar_microphone_button "
  + "hide_subscribers_community_guidelines hide_comments_carousel hide_comments_none_yet disable_layout_updates "
  + "fix_status_bar_layout spoof_app_version theme_color_change_foreground custom_filter bypass_ambient_mode_restrictions "
  + "enhanced_ambient_mode_dim_while_scrolling fix_transcript hide_comments_preview_comment_cards sanitize_comments_highlighted_search_links "
  + "hide_shorts_channel hide_shorts_history hide_shorts_notifications hide_shorts_search hide_shorts_subscriptions "
  + "autoplay_control disable_playlist_autoplay do_not_remember_loop_video "
  + "seek_notification_media_prev_next force_original_audio remember_live_stream_position video_delay_bluetooth_only "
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
// A portrait phone that shows only its player (under it, nothing but the plain grey rows of playerArea) has nothing
// to show below the video: it is cut under the player and fades out there, as the hand-picked crops above are (Max,
// Dec 2: Comment font size and Display area in portrait; asked that this be decided from what the story draws, so a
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
const cropOf = dev => !dev || !dev.classList.contains("crop7") ? "" : dev.classList.contains("cbot7") ? "bot" : "top";
// the part of a phone that is shown, top to bottom in its own px: all of it, or the part a crop keeps
// (without the fade, so a message there reads in full)
function devBand(dev) {
  const H = dev.clientHeight, c = dev.classList.contains("port") ? cropOf(dev) : "";
  const cut = cropCut(dev);
  return c === "top" ? [0, H - cut - CROP_FADE] : c === "bot" ? [cut + CROP_FADE, H] : [0, H];
}
// A story phone's hand is sized from the phone (30% of its short side, at most the live preview's 40px):
// a fixed 40px hand covered almost half of a portrait phone (Max, Nov 25: Rolling number animations,
// Open system share sheet, Select text, Drag and drop and others too big).
// FINGER_SCALE: a story whose hand still reads too big next to what it touches (Max, Nov 28: Rolling
// number animations 20% smaller, Open system share sheet 10% smaller); every phone of that story uses it.
const FINGER_K = .3, FINGER_SCALE = { morphe_disable_rolling_number_animations: .8, morphe_open_system_share_sheet: .9, morphe_playlist_wide_drag_handles: .8, morphe_channel_search: .8 }; // (Max, Dec 1: Widen playlist drag handles and Search within channel 20% smaller)
const fingerSize = (w, h, k = FINGER_SCALE[scKey] || 1) => (Math.min(40, Math.min(w, h) * FINGER_K) * k).toFixed(1) + "px";
function device(orient, inner, extra = "", crop = scKey && CROP7[scKey]) {
  const [w, h] = DEV_SIZE[orient], c = crop === true ? "top" : crop || "", cut = c && CROP_CUT_OF[scKey];
  return `<div class="dev ${orient}${c ? ` crop7 c${c}7` : ""}" style="width:${w}px;height:${h}px;--fz7:${fingerSize(w, h)};${cut ? `--cut7:${cut}px;` : ""}${extra}" data-fk="${FINGER_SCALE[scKey] || 1}"${cut ? ` data-cut="${cut}"` : ""}><div class="waves l"></div><div class="waves r"></div>${inner}<div class="finger" id="scFinger">${I("gesture")}</div></div>`;
}
const playerArea = (i, overlay = "") => `<div class="dv-video" style="background:${ART[i]}">${overlay}</div><div class="dv-below"><i></i><i></i><i></i></div>`;
function setOrient(dev, orient) { const [w, h] = DEV_SIZE[orient]; dev.classList.remove("port", "land"); dev.classList.add(orient); dev.style.width = w + "px"; dev.style.height = h + "px"; dev.style.setProperty("--fz7", fingerSize(w, h, +dev.dataset.fk || 1)); }
// in a pair, a phone changing shape re-lays out the pair, and everything glides there (see fitDev)
function rotate(dev, orient) { const g = dev.closest(".duo7.gen"); if (g) { g._turn = true; g._was = g._was || pairSnap(g); } setOrient(dev, orient); fitDevSoon(orient); }
// Performance (Max, Nov 22): a phone turning and its caption changing in the same step, or both phones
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
function fitScale(w, h) {
  // the preview keeps its size during a comparison, so use all of it: room for the title, the
  // situation line, and the bottom caption only when there is one
  const canvas = $("canvas"), sit = canvas.querySelector(".sit"), foot = canvas.querySelector(".foot");
  // only a few px of black stay above, below and beside the phones (Max, Nov 23: the phones take the room);
  // a story where a phone turns keeps a little more, for the corners of the phone while it is mid-turn
  const t = scTurns ? 6 : 0;
  const availW = canvas.clientWidth - 6 - t, availH = canvas.clientHeight - (canvas.querySelector(".cap") ? 30 : 6) - (foot && foot.textContent.trim() ? 24 : 0) - (sit ? sit.offsetHeight + 4 : 0) - 2 - t;
  return Math.max(.35, Math.min(3, availW / (w + 2 + t), availH / (h + 2 + t)));
}
// The pair is measured, not estimated: an invisible copy with every transition switched off shows
// the final size of everything in it (a phone that is still turning, a caption that wraps to more
// lines, a long label), laid out side by side and stacked.
// Performance (Max, Nov 22): a phone's drawing never changes the pair's size (each .dev has its own
// width and height), so the copy is made without it, and a pair whose labels, captions, phone sizes
// and label scale are unchanged reuses the last measurement: a comparison asks many times a second.
// (Max, Nov 25: Quick actions top margin's wheel lagged) a slider or wheel redraws the pair at every value,
// a new pair each time, so the last measurements are kept for the comparison, not for one pair; digits
// count as one shape ("12 dp" and "13 dp" take the same room: the editor's font draws digits all one width).
const PAIR_MEMO = new Map();
function measurePair(gen) {
  const devs = [...gen.querySelectorAll(".dev")], cap = c => c.textContent.replace(/\d/g, "0");
  // (a phone's classes too: a cropped phone, crop7, is shorter; a story after one with the same labels took
  // its size and cut its phones, found by the animation check in CI, Nov 30)
  const key = [devs.map(d => d.style.width + "x" + d.style.height + " " + d.className).join(), [...gen.querySelectorAll(":scope > .dl7 > span")].map(cap).join("|"),
    [...gen.querySelectorAll(":scope > .dl7 > .sf7")].map(cap).join("|"), gen.style.getPropertyValue("--dsc"), gen.querySelectorAll(".ask7").length, gen.parentElement.clientWidth].join("#");
  if (gen._measured && gen._measured.key === key) return gen._measured.m;
  const memo = PAIR_MEMO.get(key); if (memo) { gen._measured = { key, m: memo }; return memo; }
  const base = gen.cloneNode(true);
  base.querySelectorAll(".dev").forEach(d => d.replaceChildren());
  base.removeAttribute("data-fit"); base.classList.add("probe7");
  base.querySelectorAll("[id]").forEach(e => e.removeAttribute("id")); base.querySelectorAll(".glide7").forEach(e => e.remove()); base.classList.remove("capgo");
  // one copy per layout, all laid out together and read after: the page is laid out once for the four
  // instead of once per layout tried (Max, Nov 22: performance)
  // labels beside the phones (labout side by side, labright stacked): see the CSS
  const variant = (dir, side = false, top = false) => { const v = base.cloneNode(true); v.classList.toggle("capside", side); v.classList.toggle("labright", dir === "column" && !top); v.classList.toggle("labout", dir === "row" && !top); v.style.flexDirection = dir; return v; };
  // captions beside the phones: only for portrait pairs (landscape phones are already wide)
  const portrait = !base.querySelector(".dev.land");
  // labels above the phones, side by side: taken only when it draws the phones clearly larger (a wide,
  // short preview gives the width to the labels beside; a tall one can spare a line on top; Max, Nov 20)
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
  const px = v => parseFloat(v) || 0, t0 = performance.now();
  g.style.cssText = `position:absolute;margin:0;min-width:0;pointer-events:none;z-index:2;text-align:center;left:calc(50% + ${from.x}px);top:${from.y}px;width:${from.w}px;font-size:${from.fs};line-height:${from.lh}`;
  gen.appendChild(g); cap.style.opacity = "0";
  const lerp = (a, b, e) => a + (b - a) * e;
  const step = now => {
    // replaced by a newer glide (the other phone turning, a new caption): that one owns the caption now;
    // clearing it here showed the real caption under the new copy (two lines drawn over each other)
    if (cap._gliding !== g) { g.remove(); return; }
    if (!g.isConnected || !cap.isConnected) { g.remove(); cap.style.opacity = ""; cap._gliding = null; return; }
    const t = Math.max(0, Math.min(1, (now - t0) / pairMs)), e = moveEase(t), to = g._to;
    g.textContent = cap.textContent;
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
  step(t0);
  requestAnimationFrame(step);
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
    if (first || resized) {
      const f = (wh) => wh ? fitScale(wh[0], wh[1]) : 0;
      for (let n = 0, m = measurePair(gen); n < 4; n++) {
        const best = memoLay && m[LAY_WH[memoLay]] ? f(m[LAY_WH[memoLay]]) : scTurns ? Math.max(f(m.rowWH), f(m.sideWH), f(m.topWH)) : Math.max(f(m.rowWH), f(m.colWH), f(m.sideWH), f(m.topWH)), was = parseFloat(gen.style.getPropertyValue("--dsc")) || 0;
        gen.style.setProperty("--dsc", best.toFixed(3)); if (Math.abs(best - was) < .005) break;
        m = measurePair(gen);
      }
    }
    const { rowWH, colWH, sideWH, topWH } = measurePair(gen);
    const row = fitScale(rowWH[0], rowWH[1]), col = fitScale(colWH[0], colWH[1]), side = sideWH ? fitScale(sideWH[0], sideWH[1]) : 0, top = fitScale(topWH[0], topWH[1]);
    const S = { side, row, column: col, top }, WH = { side: sideWH, row: rowWH, column: colWH, top: topWH };
    let pick = side >= Math.max(row, col) * 1.04 ? "side" : row >= col || scTurns ? "row" : "column";
    if (top >= S[pick] * 1.06) pick = "top";
    // a new round of the same comparison starts in the layout the last round ended in (Max, Nov 24: Show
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
    gen.style.scale = sc.toFixed(3); if (first || resized || !gen.style.getPropertyValue("--dsc")) gen.style.setProperty("--dsc", sc.toFixed(3));
    pairGlide(gen, wasParts);
    if (before) { const ends = finalCapPlaces(gen); caps.forEach((c, i) => glideCap(gen, c, before[i], ends[i])); }
    // the other phone turning a moment later changes where the captions end: retarget them
    else if (caps.some(c => c._gliding)) { const ends = finalCapPlaces(gen); caps.forEach((c, i) => { if (c._gliding) c._gliding._to = ends[i]; }); }
    caps.forEach(c => { if (!c._gliding) c._pos = snap(c); });
    box.style.width = Math.round(w * sc) + "px"; box.style.height = Math.round(h * sc) + "px";
    if (first) { box.style.transition = "none"; void gen.offsetWidth; gen.style.transition = ""; box.style.transition = ""; }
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
// popped to it (Max, Nov 24: Voice over translation started with its Off / On labels beside the phones and
// jumped to the top a moment later). Fonts arriving late change the labels' size the same way.
let canvasResized = false;
(() => {
  const canvas = document.getElementById("canvas"); if (!canvas) return; // ($ is defined by a later script)
  let size = "";
  const refit = force => {
    const now = canvas.clientWidth + "x" + canvas.clientHeight, gen = canvas.querySelector(".scbox .duo7.gen");
    if (!force && now === size) return; size = now;
    if (!gen || !canvas.classList.contains("show") || !gen.dataset.lay) return;
    if (force) gen._measured = null;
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
// end state at once (Docked miniplayer, Max, Dec 2: "why does the animation restart/reset every toggle")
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
// background, a tablet, a vibration, a step in a sequence (Max, Nov 20: every line that only named the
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
function buzz(dev, on) {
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
const LEAD_MS = 60; // Max, Nov 24: no delays anywhere, a story starts as its button is pressed
let scCollect = null;
function setScCollect(v) { return (scCollect = v); } // set from another file
const at = (ms, f) => { if (scCollect) { scCollect.push([ms, f, scSide]); return; } return atNow(ms, f, scSide); };
// A wait that is the story itself (a button that stays up a while, then hides): at(0, KEEP) starts the clock
// at once, so the lead-in trim above keeps the wait (Auto hide skip button hid at once: its only step was the
// hide, so the 2.8 s before it counted as idle lead-in; Max, Nov 29)
const KEEP = () => {};
// steps due at the same moment (the two phones' turns, say) run in one timer, in the order they were
// written, so their layout work is done once for both (see fitDevSoon)
function startCollected(list) {
  // a story that turns its phone keeps a 300 ms lead: a turn started while the pair is still settling into
  // place left a phone cut by the edge of the preview (animcheck phone-clipped, round 137)
  const lead = list.length ? Math.max(0, Math.min(...list.map(x => x[0])) - (scTurns ? 300 : LEAD_MS)) : 0, due = new Map();
  list.forEach(([ms, f, side]) => { const t = ms - lead; if (!due.has(t)) due.set(t, []); due.get(t).push([f, side]); });
  due.forEach((steps, t) => clock.after("steps", t * scStretch, () => steps.forEach(([f, side]) => {
    const p = scSide; scSide = side;
    try { f(); } catch (e) { setTimeout(() => { throw e; }); } finally { scSide = p; }
  })));
}
// One way for every finger to arrive (stage demos, phone stories, the tutorial): it fades in where
// it lands (Max, round 140: "a fade in, rather than a pop in", for every animation). A hidden finger
// is first put in its place with transitions off: a finger just made or just reset had no drawn
// start to fade from, so it popped in, and one hidden elsewhere slid in from its last spot.
const FINGER_FADE = 200;
// A finger that fades in lands on the screen; moving it on from there before it taps is a drag, so it
// shows its hold ring (Max, Nov 25: Pinch-to-zoom's fingers had none; every drag in every story). After
// a tap it is lifted, and a move is only the hand going to the next spot.
function fingerShow(f, x, y, ms = 0) {
  if (!f.classList.contains("show")) { f.style.transition = "none"; f.style.left = x + "px"; f.style.top = y + "px"; void f.offsetWidth; ms = 0; f._lifted = false; f.classList.remove("hold"); }
  else if (ms && !f._lifted) f.classList.add("hold");
  f.style.transition = (ms ? `left ${ms}ms var(--ease), top ${ms}ms var(--ease), ` : "") + `opacity ${FINGER_FADE}ms var(--ease)`;
  f.style.left = x + "px"; f.style.top = y + "px"; f.classList.add("show");
}
function fingerTo(f, x, y, ms = 0) { fingerShow(f, x, y, ms); }
function tapF(f) { f._lifted = true; f.classList.remove("hold", "tap"); void f.offsetWidth; f.classList.add("tap"); }
const miniSeek = (pct = 30, marks = []) => `<div class="msk" style="position:absolute;left:8%;right:8%;bottom:16%;height:3px;background:rgba(255,255,255,.3)"><div class="mp" style="position:absolute;left:0;top:0;bottom:0;width:${pct}%;background:#ff0033;transition:width .9s linear"></div>${marks.map(m => `<i style="position:absolute;left:${m}%;top:-1px;width:2px;height:5px;background:#000"></i>`).join("")}</div>`;
// the time over the mini seekbar, as YouTube puts it: just above the bar's left end, never on it (Max, Nov 25:
// "Copy timestamp by default" drew it across the seekbar); one helper for every story with a time
const miniTime = (txt, cls = "") => `<div class="mtm7${cls ? " " + cls : ""}" style="position:absolute;left:8%;bottom:calc(16% + 6px);font-size:8px;line-height:1;color:#ddd;white-space:nowrap">${txt}</div>`;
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
    if (eventLabel) situation(eventLabel); // no blue line on the haptics stories (Max, Nov 20)
    return "";
  };
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { SC_HOLD, SC_FADE, SCN_HOLD, AWAY, SCN, SCN_KNOWS, scen, DEV_SIZE, duo7, cropCut, autoCrop, scKey, setScKey,
  cropOf, devBand, device, playerArea, setOrient, rotate, setScDrawing, fitScale, inPair, MOVE_MS, setPairMs, moveEase,
  pairSnap, fitDev, devScale, scStretch, scSide, setScStretch, setScSide, scAgain, setScAgain, scTold, setScTold,
  scTurns, setScTurns, setScPlaying, turnsPhone, SCN_TURNS, toldInside, situation, buzz, later, scCollect, setScCollect,
  at, KEEP, startCollected, fingerShow, fingerTo, tapF, miniSeek, miniTime, miniVideo, haptic };
expose({ SC_FADE: () => SC_FADE, SC_HOLD: () => SC_HOLD, SCN_HOLD: () => SCN_HOLD, AWAY: () => AWAY, SCN: () => SCN,
  SCN_KNOWS: () => SCN_KNOWS, scen: () => scen, DEV_SIZE: () => DEV_SIZE, duo7: () => duo7, CROP_CUT: () => CROP_CUT,
  CROP_FADE: () => CROP_FADE, CROP_CUT_OF: () => CROP_CUT_OF, cropCut: () => cropCut, CROP7: () => CROP7,
  PLAYER_ONLY_KEEP: () => PLAYER_ONLY_KEEP, autoCrop: () => autoCrop, scKey: () => scKey, setScKey: () => setScKey,
  cropOf: () => cropOf, devBand: () => devBand, FINGER_K: () => FINGER_K, FINGER_SCALE: () => FINGER_SCALE,
  fingerSize: () => fingerSize, device: () => device, playerArea: () => playerArea, setOrient: () => setOrient,
  rotate: () => rotate, fitQueue: () => fitQueue, scDrawing: () => scDrawing, setScDrawing: () => setScDrawing,
  fitDevSoon: () => fitDevSoon, fitScale: () => fitScale, PAIR_MEMO: () => PAIR_MEMO, measurePair: () => measurePair,
  inPair: () => inPair, MOVE_MS: () => MOVE_MS, pairMs: () => pairMs, setPairMs: () => setPairMs,
  moveEase: () => moveEase, finalCapPlaces: () => finalCapPlaces, glideCap: () => glideCap, pairParts: () => pairParts,
  pairSnap: () => pairSnap, absOff: () => absOff, pairTargets: () => pairTargets, pairGlide: () => pairGlide,
  fitDev: () => fitDev, canvasResized: () => canvasResized, devScale: () => devScale, scSide: () => scSide,
  scStretch: () => scStretch, setScStretch: () => setScStretch, setScSide: () => setScSide, scAgain: () => scAgain,
  setScAgain: () => setScAgain, scTold: () => scTold, setScTold: () => setScTold, scTurns: () => scTurns,
  setScTurns: () => setScTurns, scPlaying: () => scPlaying, pairMemo: () => pairMemo, setScPlaying: () => setScPlaying,
  turnsPhone: () => turnsPhone, SCN_TURNS: () => SCN_TURNS, toldInside: () => toldInside, situation: () => situation,
  setFoot: () => setFoot, BUZZ_MS: () => BUZZ_MS, buzz: () => buzz, later: () => later, atNow: () => atNow,
  LEAD_MS: () => LEAD_MS, scCollect: () => scCollect, setScCollect: () => setScCollect, at: () => at, KEEP: () => KEEP,
  startCollected: () => startCollected, FINGER_FADE: () => FINGER_FADE, fingerShow: () => fingerShow,
  fingerTo: () => fingerTo, tapF: () => tapF, miniSeek: () => miniSeek, miniTime: () => miniTime,
  miniVideo: () => miniVideo, haptic: () => haptic },
  { autoCrop: v => (autoCrop = v), scKey: v => (scKey = v), setScKey: v => (setScKey = v), devBand: v => (devBand = v),
  device: v => (device = v), setOrient: v => (setOrient = v), rotate: v => (rotate = v), fitQueue: v => (fitQueue = v),
  scDrawing: v => (scDrawing = v), setScDrawing: v => (setScDrawing = v), fitDevSoon: v => (fitDevSoon = v),
  fitScale: v => (fitScale = v), measurePair: v => (measurePair = v), inPair: v => (inPair = v),
  pairMs: v => (pairMs = v), setPairMs: v => (setPairMs = v), finalCapPlaces: v => (finalCapPlaces = v),
  glideCap: v => (glideCap = v), pairSnap: v => (pairSnap = v), pairTargets: v => (pairTargets = v),
  pairGlide: v => (pairGlide = v), fitDev: v => (fitDev = v), canvasResized: v => (canvasResized = v),
  scSide: v => (scSide = v), scStretch: v => (scStretch = v), setScStretch: v => (setScStretch = v),
  setScSide: v => (setScSide = v), scAgain: v => (scAgain = v), setScAgain: v => (setScAgain = v),
  scTold: v => (scTold = v), setScTold: v => (setScTold = v), scTurns: v => (scTurns = v),
  setScTurns: v => (setScTurns = v), scPlaying: v => (scPlaying = v), pairMemo: v => (pairMemo = v),
  setScPlaying: v => (setScPlaying = v), situation: v => (situation = v), setFoot: v => (setFoot = v),
  buzz: v => (buzz = v), scCollect: v => (scCollect = v), setScCollect: v => (setScCollect = v),
  startCollected: v => (startCollected = v), fingerShow: v => (fingerShow = v), fingerTo: v => (fingerTo = v),
  tapF: v => (tapF = v), haptic: v => (haptic = v) });
