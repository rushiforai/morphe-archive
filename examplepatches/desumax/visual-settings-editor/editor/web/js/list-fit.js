"use strict";
// Fitting cards: sub-option pills, families and areas, two-column packing, titles and their reflow.
import "./list-dialogs.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";
import { textOf } from "./text-plan.js";
import { $ } from "./dom.js";
import { I, esc, PLAYER_BUTTONS, PREF, section, rowOf, design, shownTitle, cleanBroken } from "./core.js";
import { OFF_LIST } from "./stories/version.js";
import { DIRECT_PARENT, PARENT_OF, KIDS, kidVisible, sectionKeys } from "./stories/members.js";
import { fitLinesSoon, listQuiet } from "./list.js";
import { sumHtml, summaryFor } from "./list-words.js";
import { rowHTML, overOf, peekKid, peekPar, relockRedraw } from "./list-render.js";
import { GLIDE_REDUCED, BAND_PILL, bandAttrs, ULK_MS } from "./list-glide.js";
import { glassPlain } from "./layout.js";

// A sub-option that has sub-options of its own (Audio pitch controls > Audio time stretching): its own
// dependents sit right under it inside the parent's group, so it gets the same pill as a top-level parent,
// a lock with the count while they are hidden and the count while they show (no folding of its own).
function deepKidPill(k) {
  if (!PARENT_OF[k]) return "";
  // (only inside its parent's group: a screen that lists the sub-option without its parent, the New tab, draws it as a
  // row of its own and its dependents as rows after it, so a pill there opened nothing: Use QuackJS showed "1", Dec 9)
  const keys = sectionKeys(); if (!keys.includes(PARENT_OF[k])) return "";
  const dk = keys.filter(x => DIRECT_PARENT[x] === k); if (!dk.length) return "";
  const shown = dk.filter(x => kidVisible(x) || peeking(x)).length;
  return shown ? `<span class="kidbtn kidin" aria-expanded="true" aria-label="${shown} sub-settings, shown below">${shown}${I("expand")}</span>`
    : kidLock(k, dk.length);
}
// the lock pill of a parent whose sub-settings are hidden: a button that shows them, locked
const peeking = x => x === peekKid || (!!peekPar && (PARENT_OF[x] === peekPar || DIRECT_PARENT[x] === peekPar));
// the pill as drawn, without a press's glass on it (liquid.js puts a .lqbub and its classes in while it is held):
// a fold puts this copy back for a moment, and the copy of a held pill kept a stale glass
function kidBtnHTML(el) {
  if (!el) return undefined; const c = el.cloneNode(true);
  c.querySelectorAll(".lqbub").forEach(e => e.remove()); c.classList.remove("lqhold", "lensing", "lqbtn", "lqflat");
  c.querySelectorAll(".lensin, .lqhide").forEach(e => e.classList.remove("lensin", "lqhide"));
  if (!c.classList.length) c.removeAttribute("class");
  return c.outerHTML;
}
const kidLock = (k, n) => `<button class="kidbtn kidoff" data-kidpeek="${k}" aria-expanded="${peekPar === k}" title="Show the ${n} locked sub-settings" aria-label="${n} sub-settings, locked: show them">${n}${I("lock")}</button>`;
// Two columns for a family of plain switches (Fullscreen's Action bar). A parent whose
// sub-settings are all on/off, at least four of them, each Morphe title ending in the same word ("Hide Like
// button", "Hide Dislike button"), lists them two to a line, title then toggle. The shared word is dropped
// from each title ("Like") and said once on the parent ("Action bar buttons"). It is read from Morphe's
// titles, so a button Morphe adds joins the grid, and a family that stops matching gets the usual list.
const COMPACT_MIN = 4;
const lastWord = x => ((/([A-Za-z]+)\W*$/.exec(String(PREF[x]?.title || "")) || [])[1] || "").toLowerCase().replace(/(.{4,})s$/, "$1"); // "Previous & Next buttons" is one of the buttons
function compactWord(k) {
  const ks = KIDS[k]; if (!ks || ks.length < COMPACT_MIN) return "";
  if (!ks.every(x => PREF[x].type === "boolean" && !OFF_LIST.has(x) && !KIDS[x] && DIRECT_PARENT[x] === k)) return "";
  const w = lastWord(ks[0]); return w.length > 2 && ks.every(x => lastWord(x) === w) ? w : "";
}
// A sub-settings group whose titles mostly end in the same word ("Home button", "Shorts button" ... under Navigation bar,
// 19 "... button" under Action bar, "... menu" under Explore button) says it on none of them in the clean design: the
// group sits under its parent, which names the place (Max, Dec 9: "it's a permanent part of the clean design logic").
// It is the word most of the group's titles end in, when at least KIDWORD_MIN do. A title that holds the word twice ("Swap
// Create button with Notifications button") keeps it, and so does one that names its parent's own thing ("Narrow
// navigation buttons" under Navigation bar: the bar's buttons as a whole). A family of plain toggles two to a line
// (compactWord) also says it on the parent.
// Only a word that names a kind of part (button, menu, section, colour...), on a title that names a thing, not one that says
// what happens ("Use compact Skip button", "Drag down to lock the speed" keep every word).
const KIDWORD_MIN = 3, PART_WORDS = new Set(["button", "menu", "section", "color", "colour", "shelf", "label", "icon", "chip", "tab", "card", "banner", "panel", "haptic"]);
const SAYS_ACTION = /^(automatically|use|show|hide|enable|disable|drag|open|tap|swipe|allow|always|keep|remember|restore|override|change|set|separate)\b/i;
const endWord = t => SAYS_ACTION.test(String(t).trim()) ? "" : ((/([A-Za-z]+)\W*$/.exec(String(t)) || [])[1] || "").toLowerCase().replace(/(.{4,})s$/, "$1");
function kidWord(par) {
  const ks = KIDS[par]; if (design !== "clean" || !ks || ks.length < KIDWORD_MIN || compactWord(par)) return "";
  const n = {}; ks.forEach(x => { const w = endWord(shownTitle(x)); if (PART_WORDS.has(w)) n[w] = (n[w] || 0) + 1; });
  const [w, c] = Object.entries(n).sort((a, b) => b[1] - a[1])[0] || [];
  return c >= KIDWORD_MIN ? w : "";
}
// the title without its group's word, or "" when it keeps it. A sub-setting one step further in also drops an "in ..." its
// own parent already says ("Comment font size in portrait" under "Separate settings for portrait")
function kidTitle(k) {
  const t = shownTitle(k), dp = DIRECT_PARENT[k];
  if (design === "clean" && dp && dp !== PARENT_OF[k]) { const pw = ((/([A-Za-z-]+)\W*$/.exec(shownTitle(dp)) || [])[1] || "");
    const m = pw.length > 3 && new RegExp(`^(.{3,}?)\\s+(?:in|for|on) (?:the )?${pw}$`, "i").exec(t); if (m) return m[1]; }
  if (textOf(k)?.title) return ""; // (a title written for the clean design stays as written: "Middle button" read "Middle")
  const w = PARENT_OF[k] && kidWord(PARENT_OF[k]); if (!w || endWord(t) !== w) return "";
  if ((t.match(new RegExp(`\\b${w}s?\\b`, "gi")) || []).length !== 1) return "";
  const own = new Set(String(shownTitle(PARENT_OF[k])).toLowerCase().match(/[a-z]{4,}/g) || []); own.delete(w); own.delete(w + "s");
  if ((t.toLowerCase().match(/[a-z]{4,}/g) || []).some(x => own.has(x))) return "";
  const short = dropWord(t, w).trim();
  return KIDS[PARENT_OF[k]].some(x => x !== k && shownTitle(x) === short) ? "" : short; // ("Miniplayer buttons" beside "Miniplayer")
}
const dropWord = (t, w) => t.replace(new RegExp(`\\s+${w}s?$`, "i"), "").replace(/'([^']+)'$/, "$1"); // 'Live chat' button: Live chat
const withWord = (t, w) => new RegExp(`\\b${w}s?$`, "i").test(t) ? t : `${t} ${w}s`;
// Morphe's overlay buttons of a player row, in their order in its box (core.js PLAYER_BUTTONS row and area)
const playerAreaKeys = row => PLAYER_BUTTONS.filter(b => b.row === row && b.area).sort((a, b) => a.area - b.area).map(b => b.key);
// Cards grouped by where their part sits ("a split based on location", Player → Controls had
// 19 "button" cards). On a tab in AREAS, the plain on/off cards of each area share one box under the area's
// name, two to a line, title then toggle, without the repeated word ("Cast" for "Cast button") and without
// their descriptions. A card of that area with sub-settings (or any other control) follows right after the
// box, before the next area's box. The tables list Morphe's keys in the order the parts appear; a key the
// installed Morphe doesn't have is skipped, a key Morphe adds keeps its own card after the areas (a plain toggle of the Morphe sub-screen a box is named after joins that box), and an area
// with one plain card still gets its box (the card then spans the box), so the areas read top to bottom. Fullscreen keeps its captions (LAYOUT).
const AREAS = {
  player: [
    // Morphe's buttons sit where its code adds them (core.js PLAYER_BUTTONS row): addTopControl in the top row beside the video
    // title, addPlayerBottomButton in the bottom row left of Fullscreen (engine+ round 1)
    ["Top area", ["hide_collapse_button", "hide_autoplay_button", "hide_captions_button", "hide_cast_button", "hide_settings_button", ...playerAreaKeys("top")]],
    ["Middle area", ["hide_player_previous_next_buttons"]],
    ["Bottom area", ["hide_fullscreen_button", ...playerAreaKeys("bottom")]],
    // the shading behind all three areas comes right after their boxes, before the Bottom area's cards
    // (asked twice: at the end of the list it read as not done); a card of its own (it has sub-settings)
    ["Behind the controls", ["hide_player_control_buttons_background"], { early: true }],
  ],
  shorts: [
    ["Top area", ["hide_shorts_header", "hide_shorts_gemini_button", "hide_shorts_chat_button", "hide_shorts_auto_dubbed_label"]],
    ["Middle area", ["hide_shorts_gesture_hints", "hide_shorts_paused_overlay_buttons"]],
    // Morphe's Clear Screen and Download buttons sit above Like; the labels switch acts on the whole column, last
    ["Right side", ["shorts_clear_screen_button", "shorts_download_action_button", "shorts_view_count", "hide_shorts_like_button", "hide_shorts_comments_button", "hide_shorts_share_button", "hide_shorts_save_button", "hide_shorts_remix_button", "hide_shorts_sound_button", "hide_shorts_action_button_labels"]],
    // the pills above the channel name, the channel bar, the title and what is under it, the navigation bar
    // 'New posts' is one of the suggested actions (ShortsFilter suggestedAction: box pencil icon), the pills above the channel
    ["Bottom area", ["hide_shorts_upcoming_button", "hide_shorts_save_sound_button", "hide_shorts_new_posts_button", "hide_shorts_use_sound_button", "hide_shorts_use_template_button", "hide_shorts_effect_button", "hide_shorts_green_screen_button",
      "hide_shorts_tagged_products", "hide_shorts_shop_button", "hide_shorts_super_thanks_button", "hide_shorts_location_label", "hide_shorts_hashtag_button", "hide_shorts_info_panel",
      "hide_shorts_channel_bar", "hide_shorts_subscribe_button", "hide_shorts_join_button", "hide_shorts_video_title", "hide_shorts_preview_comment",
      "hide_shorts_sound_metadata_label", "hide_shorts_ai_button", "hide_shorts_full_video_link_label", "hide_shorts_navigation_bar"]],
    // no part on the Shorts player: the entries of its menu, and the places Shorts can be taken out of
    // in the order the sheet in the preview lists them (Morphe's items first, then YouTube's), read left to
    // right, top to bottom
    ["Shorts menu", ["shorts_playback_speed_flyout_button", "shorts_autoplay_flyout_button", "shorts_copy_link_flyout_button", "shorts_download_flyout_button", "hide_shorts_flyout_captions", "hide_shorts_flyout_audio_track"]],
    ["Shorts in other places", ["hide_shorts_search", "hide_shorts_search_suggestions", "hide_shorts_subscriptions", "hide_shorts_channel", "hide_shorts_history", "hide_shorts_notifications", "hide_shorts_video_description"]],
  ],
  // the comments sheet scrolls, so its areas are its parts, top to bottom
  comments: [
    ["Top of the sheet", ["hide_live_chat_top_fans_button", "hide_comments_info_button", "hide_comments_filter_bar_options", "hide_comments_topics", "hide_live_chat_timed_reactions", "hide_live_chat_ai_chat_summary",
      "hide_comments_community_guidelines", "hide_comments_channel_guidelines", "hide_subscribers_community_guidelines", "hide_comments_by_members_header"]],
    ["Comment box", ["hide_comments_emoji_button", "hide_comments_timestamp_button", "hide_comments_gif_button", "hide_comments_thanks_button", "hide_comments_create_a_short_button"]],
    ["On each comment", ["hide_comments_contexts", "hide_comments_menu_button", "hide_comments_translate_button", "hide_comments_dislike_button", "hide_live_chat_gift_button", "hide_comments_gifs_and_images", "hide_live_chat_gift_animation_and_cards"]],
    ["Live chat", ["hide_live_chat_donators_bar", "hide_live_chat_scroll_to_bottom_button", "hide_live_chat_tooltips"]],
  ],
  // the player menu is one list: the top and bottom of it mean nothing there, so it is split by
  // who adds the entry, Morphe's first (they sit at the top of the menu), then YouTube's in the menu's order,
  // two to a line like every other box; Quality, Captions and Audio track keep their cards
  // (they have sub-settings) right after the box
  flyout: [
    ["Added by Morphe", ["pip_button_flyout", "save_to_watch_later_flyout_button", "video_delay_button_flyout"]],
    ["YouTube's entries", ["hide_player_flyout_quality", "hide_player_flyout_captions", "hide_player_flyout_speed", "hide_player_flyout_sleep_timer", "hide_player_flyout_loop_video", "hide_player_flyout_ambient_mode",
      "hide_player_flyout_lock_screen", "hide_player_flyout_stable_volume", "hide_player_flyout_audio_track", "hide_player_flyout_listen_with_youtube_music", "hide_player_flyout_watch_in_vr",
      "hide_player_flyout_on_the_go", "hide_player_flyout_additional_settings", "hide_player_flyout_help"]],
  ],
  description: [
    ["Top area", ["hide_video_details_section", "hide_ai_generated_video_summary_section", "hide_ask_section", "hide_hype_points", "hide_key_concepts_section"]],
    ["Middle area", ["hide_chapters_section", "hide_search_inside_this_video_section", "hide_transcript_section", "hide_how_this_was_made_section", "hide_corrections_section", "hide_attributes_section"]],
    ["Bottom area", ["hide_hashtag_section", "hide_info_cards_section", "hide_explore_section", "hide_course_progress_section", "hide_quizzes_section"]],
  ],
  channel: [
    ["Top area", ["hide_links_preview", "hide_subscribe_button_in_channel_page", "hide_join_button", "hide_store_button", "hide_community_button"]],
    ["Under the header", ["hide_filter_bar_in_channel_page", "hide_members_shelf", "hide_members_only_videos", "hide_posts_shelf"]],
  ],
  // Navigation: every part of the top bar in one box, as Morphe's Toolbar screen lists them, left to right as the top bar draws them
  // (Chat, Cast and Companion sat loose, the twins of the Navigation bar's buttons in a "Toolbar" box of their own); the
  // logo, the order of the buttons and the Settings button with its action are in it, under its switches (Dec 11)
  nav: [
    // (Ghost mode's toggle last: it is Ghost mode's own button, added to the bar, and in the middle it sat on an awkward 3rd place, Max, Dec 10)
    ["Toolbar", ["header_logo", "hide_toolbar_cast_button", "hide_toolbar_companion_button", "hide_toolbar_chat_button", "hide_toolbar_notification_button",
      "hide_toolbar_create_button", "hide_toolbar_search_button", "show_toolbar_settings_button", "hide_toolbar_microphone_button", "disable_toolbar_navigation_tabs", "toolbar_buttons_order", "ghost_play_toolbar_button"]],
  ],
  // DeArrow's titles: one box with the five places (Dec 11, Max, UX review); the thumbnails follow as one block (LAYOUT.dearrow)
  dearrow: [["Titles from DeArrow", ["dearrow_titles_home", "dearrow_titles_subscription", "dearrow_titles_search", "dearrow_titles_player", "dearrow_titles_library", "dearrow_titles_icon", "dearrow_icon"]]],
  // the seekbar's parts on the player, then the two families with no part of their own
  seekbar: [
    ["On the player", ["hide_player_gesture_hints", "seekbar_thumbnail_preview", "hide_tap_and_hold_gradient", "hide_timestamp", "hide_chapters_button", "hide_seekbar", "seekbar_custom_color", "custom_seekbar_thumb"]],
    ["Seeking gestures", ["tap_to_seek", "slide_to_seek", "disable_precise_seeking_gesture", "disable_chapter_skip_double_tap"]],
    ["Haptics", ["disable_haptic_feedback_chapters", "disable_haptic_feedback_precise_seeking", "disable_haptic_feedback_seek_undo", "disable_haptic_feedback_tap_and_hold", "disable_haptic_feedback_zoom"]],
  ],
};
// What a box's titles say once, dropped from each: the word they share ("Cast button": Cast; "Previous & Next
// buttons": Previous & Next, but "Paused overlay buttons" keeps it, it would not say what it is; "menu",
// "section", "haptics"), where the menu is ("... in the Shorts menu"), a lead-in "In" ("In search results"
// under "Shorts in other places"), and the box's own name ("Live chat tooltips" under "Live chat").
const AREA_WORDS = /(?:\s+button)?\s+in (?:the )?(?:Shorts menu|player settings flyout)$|\s+(?:button|menu|section|haptics)$|(?<=&.*)\s+buttons$/i;
// a box title without the part word its box shares (gatherAreas), when it holds that word once
function areaRowTitle(k) {
  const t = areaTitle(shownTitle(k), FAMILY[k] || AREA_WIDE[k]), w = AREA_WORD[k];
  return w && endWord(t) === w && (t.match(new RegExp(`\\b${w}s?\\b`, "gi")) || []).length === 1 ? dropWord(t, w).trim() || t : t;
}
function areaTitle(t, box) {
  const cap = x => x.charAt(0).toUpperCase() + x.slice(1);
  let d = t.replace(AREA_WORDS, "").replace(/^'([^']+)'$/, "$1").replace(/^In\s+/, "");
  if (box && d.toLowerCase().startsWith(box.toLowerCase() + " ")) d = d.slice(box.length + 1);
  return cap(d.trim() || t);
}
let FAMILY = {}, AREA_BOX = [], AREA_OVER = {}, AREA_WORD = {}, AREA_WIDE = {};
// (what the screen's draw noted here, taken down and put back: ready.js)
function areasState(s) { if (s) [FAMILY, AREA_BOX, AREA_OVER, AREA_WORD, AREA_WIDE] = s; return [FAMILY, AREA_BOX, AREA_OVER, AREA_WORD, AREA_WIDE]; }
const areaWordOf = k => AREA_WORD[k]; // setting -> its area box's name; the boxes on the screen drawn last; titles taken from a sub-screen
const boxable = k => PREF[k]?.type === "boolean" && !KIDS[k] && !OFF_LIST.has(k) && !cleanBroken(k);
// a switch with sub-settings (a box lists it under its plain switches, gatherAreas)
const boxParent = k => PREF[k]?.type === "boolean" && !!KIDS[k] && !OFF_LIST.has(k) && !cleanBroken(k);
function gatherAreas(list, rest) {
  FAMILY = {}; AREA_BOX = []; AREA_OVER = {}; AREA_WORD = {}; AREA_WIDE = {}; const spec = AREAS[section]; if (!spec) return;
  const pool = new Set([...list, ...rest]), taken = new Set(), out = [];
  // a plain toggle of the Morphe sub-screen a box is named after joins that box when no box lists it (Live chat's
  // Shop, Emoji and Thanks buttons, new in Morphe, had a second "Live chat" box of their own under the first,
  // each title still ending in "button"; the Toolbar's Chat and Cast sat loose beside a "Toolbar" box): a button
  // Morphe adds to its Toolbar screen lands in the Toolbar box
  const listed = new Set(spec.flatMap(([, ks]) => ks.map(x => rowOf("morphe_" + x))));
  const joins = name => [...pool].filter(k => !listed.has(k) && boxable(k) && !PARENT_OF[k] && String(PREF[k].subScreenTitle || "").toLowerCase() === name.toLowerCase());
  for (const [name, ks0, opt] of spec) {
    const ks = [...new Set(ks0.map(x => rowOf("morphe_" + x))), ...joins(name)].filter(k => pool.has(k) && !taken.has(k) && !PARENT_OF[k]);
    ks.forEach(k => taken.add(k));
    // Every card a box lists is in the box (Dec 11, Max, UX review: "Area boxes keep their cards with sub-settings
    // inside"): its plain switches two to a line, then its other cards (a switch with sub-settings, a picker) one to a
    // line under them, as cards (areaCard). They sat after the box, outside its heading.
    const box = ks.filter(boxable), wide = ks.filter(k => !boxable(k));
    // early: cards that go straight after the boxes above, ahead of the last box's own cards
    if (!box.length && opt && opt.early) { const at = out.findLastIndex(x => String(x).startsWith("@area:")); out.splice(at + 1, 0, ...ks); continue; }
    if (!box.length) { out.push(...ks); continue; }
    box.forEach(k => { FAMILY[k] = name; });
    // a card that is one of a Morphe sub-screen's "Hide in ..." rows, alone in its box, goes by that
    // sub-screen's title ("In channel page" of Filter bar, in the Channel tab: Filter bar)
    box.forEach(k => { const o = overOf(k); if (o && !box.some(x => x !== k && overOf(x) === o)) AREA_OVER[k] = o; });
    // the part word most of the box's titles still end in, at least KIDWORD_MIN of them, as for a card's sub-settings
    // ("Location label", "Sound metadata label", "Video link label" in Shorts' Bottom area)
    // (the box's full-width cards count and drop it too: they are in the box since Dec 11, and "Quality menu",
    // "Captions menu", "'Audio Track' menu" under YouTube's entries said it again; AREA_WIDE)
    wide.forEach(k => { AREA_WIDE[k] = name; });
    const n = {}; box.forEach(k => { const w = endWord(areaTitle(shownTitle(k), name)); if (PART_WORDS.has(w)) n[w] = (n[w] || 0) + 1; });
    const [bw, bc] = Object.entries(n).sort((a, b) => b[1] - a[1])[0] || [];
    if (design === "clean" && bc >= KIDWORD_MIN) box.forEach(k => { AREA_WORD[k] = bw; });
    // (counted on their whole titles, with the box's switches that had it: the switches' titles lose it already, AREA_WORDS)
    const m = {}; [...box, ...wide].forEach(k => { const w = endWord(shownTitle(k)); if (PART_WORDS.has(w)) m[w] = (m[w] || 0) + 1; });
    if (design === "clean") wide.forEach(k => { const w = endWord(shownTitle(k)); if (m[w] >= KIDWORD_MIN) AREA_WORD[k] = w; });
    out.push("@area:" + (AREA_BOX.push({ name, keys: box, wide }) - 1));
  }
  list.splice(0, list.length, ...out, ...list.filter(k => !taken.has(k)));
  for (let i = rest.length - 1; i >= 0; i--) if (taken.has(rest[i])) rest.splice(i, 1);
}
function areaCard(i, live, withKids) {
  const a = AREA_BOX[i]; if (!a) return "";
  const wide = (a.wide || []).map(k => withKids ? withKids(k) : rowHTML(k, live(k))).join("");
  return `<div class="shared fam2" data-share="${esc(a.name)}" data-area="${esc(a.name)}"><div class="shead${bandAttrs(a.name)}">${esc(a.name)}${BAND_PILL}</div><div class="kin duo2">${a.keys.map(k => rowHTML(k, live(k))).join("")}</div>${wide ? `<div class="kin boxwide">${wide}</div>` : ""}</div>`;
}
// One-line titles beside toggles (two-column cells, a list's name toggles): one that doesn't fit is marked
// (.ovf: it fades out with an ellipsis), and a press slides it right to left to show the rest, then back.
// What a file setting's picker takes, as Morphe's own picker does: the seekbar thumb asks for an image
// (CustomSeekbarThumbPreference: image/*); the font asks for any file and keeps only a .ttf or .otf, with
// Morphe's message for anything else (CustomFontFilePreference; it said "Choose image" and took
// only images).
const FILE_PICK = {
  image: { icon: "image", word: "image", accept: "image/*" },
  morphe_custom_font_file: { icon: "font", word: "font", accept: ".ttf,.otf,font/ttf,font/otf", only: /\.(ttf|otf)$/i, bad: "The picked file is not a TTF or OTF font" },
};
const FIT_LINE = ":is(.kids, .shared) > .kin.duo2 .ttl, .lchn";
// An area box whose titles mostly don't fit two to a line (Comments: "Community Guidelines") lists them one
// to a line instead (.one), measured again at every width, so a wide screen gets its two columns back.
const overflows = e => e.scrollWidth > e.clientWidth + 1;
// Two columns of toggles: the longer names in the first column and the shorter ones in the second, each column in the
// order the parts appear (Dec 9, Max, Fullscreen's Action bar: "prioritize 1st length of the name ... and 2nd order of
// appearance", "a permanent change for all menus"). The columns then share the width by what their names need, not half
// and half: the short names on the right let their toggles move in, so the long names on the left keep their letters
// (Comments carousel filter). Equal halves stay whenever both columns fit in them. The places are CSS order, so the
// rows stay where they are in the page; a grid with a card across both columns (a locked one) keeps its own order.
const PACK_COLS = ".ctl.lch2:not(.one), :is(.kids, .shared) > .kin.duo2:not(.one)";
// the place of each cell (by its name's width): the longer half in the first column, rows read left then right
function colOrder(w) {
  const long = new Set(w.map((_, i) => i).sort((a, b) => w[b] - w[a] || a - b).slice(0, Math.ceil(w.length / 2)));
  const L = w.map((_, i) => i).filter(i => long.has(i)), S = w.map((_, i) => i).filter(i => !long.has(i)), at = [];
  L.forEach((i, n) => { at[i] = 2 * n; }); S.forEach((i, n) => { at[i] = 2 * n + 1; });
  return { at, cols: [L, S] };
}
// (every grid is reset first and measured after, then all are set: one layout for the lot, not one per grid; the
// emulator, Dec 2: a card's first frame laid the page out again for each grid and each title)
function packCols(root) {
  const gs = [...root.querySelectorAll(PACK_COLS)], set = [];
  gs.forEach(g => { g.style.gridTemplateColumns = ""; g.style.columnGap = ""; for (const c of g.children) if (c.style.order) c.style.order = ""; });
  gs.forEach(g => {
    if (!g.offsetWidth) return;
    // (only the grid's own cells: something laid over it, out of the flow, is no cell. The lock's cover holds copies
    // of the names while it opens, and read as one cell across both columns: the names fell back to equal columns
    // under the opening doors, then jumped back once it had gone. Comments carousel filter.)
    const cells = [...g.children].filter(c => c.offsetWidth && c.querySelector(".lchn, .ttl") && !/^(absolute|fixed)$/.test(getComputedStyle(c).position));
    if (cells.length < 2) return;
    const cs = getComputedStyle(g), gap = parseFloat(cs.columnGap) || 0;
    const total = g.clientWidth - parseFloat(cs.paddingLeft) - parseFloat(cs.paddingRight) - gap;
    if (cells.some(c => c.offsetWidth > total / 2 + gap + 2)) return; // a cell across both columns: leave the grid as it is
    // each cell's width with its whole name on one line
    const need = cells.map(c => {
      const n = c.querySelector(".lchn, .ttl"), r = document.createRange(); r.selectNodeContents(n);
      const k = c.getBoundingClientRect().width / c.offsetWidth || 1; // (a card may be scaled mid-motion)
      return c.offsetWidth - n.clientWidth + Math.ceil(r.getBoundingClientRect().width / k) + 1;
    });
    const { at, cols } = colOrder(need);
    const [a, b] = cols.map(ix => Math.max(0, ...ix.map(i => need[i]))), half = total / 2;
    let c1 = 0, c2 = 0, colGap = "";
    if (a <= half && b <= half) c1 = 0; // both fit in halves
    else if (a + b <= total) { const slack = (total - a - b) / 2; c1 = a + slack; c2 = b + slack; } // both fit: the room left over shared evenly
    else if (a + b <= total + gap * .6) { c1 = a; c2 = b; colGap = (gap - (a + b - total)).toFixed(1) + "px"; } // a few px short: the gap between the columns gives them
    else if (b < half) { c1 = total - b; c2 = b; } // the short names: the long column takes the rest
    else if (a < half) { c1 = a; c2 = total - a; }
    set.push([g, cells, at, c1 ? `minmax(0, ${c1.toFixed(1)}fr) minmax(0, ${c2.toFixed(1)}fr)` : "", colGap]);
  });
  set.forEach(([g, cells, at, cols, colGap]) => { cells.forEach((c, i) => { c.style.order = at[i]; }); if (cols) g.style.gridTemplateColumns = cols; if (colGap) g.style.columnGap = colGap; });
}
// (every two-column grid: an area's box, a family of sub-settings, a list's names; .fit1 marks a grid put on one
// column here, so a list drawn one to a line from the start keeps its .one; toggles in two columns
// took the full toggle size, which leaves less room for the names)
const TWO_COLS = ":is(.kids, .shared[data-area]) > .kin.duo2, .ctl.lch2:not(.one:not(.fit1))";
// A two-column bullet list (sumHtml ul.cols2) is packed by width ("shortest titles go to first
// column, second column gets the longest ones but is wider by reclaiming space saved from the first ... to a) reduce 2
// lines and b) reduce total height"). The k shortest items take a first column as wide as its longest one, the rest the
// remaining width; each column keeps the original order. The k with the fewest rows wins, then the fewest wrapped items.
// The list may also take the width under the toggle (the toggle then sits beside the title, the list starts below it):
// that layout is used when it makes the card shorter, nothing overlapping.
function packTry(w, W, gap, em) {
  const bySize = w.map((_, i) => i).sort((a, b) => w[a] - w[b] || a - b); let best = null;
  for (let k = 1; k < w.length; k++) {
    const one = new Set(bySize.slice(0, k)), w1 = Math.max(...[...one].map(i => w[i])), w2 = W - w1 - gap; if (w2 < 3 * em) continue;
    const lines = w.map((_, i) => i).filter(i => !one.has(i)).map(i => Math.ceil(w[i] / w2));
    const rows = Math.max(k, lines.reduce((a, b) => a + b, 0)), wraps = lines.filter(n => n > 1).length;
    if (!best || rows < best.rows || (rows === best.rows && wraps < best.wraps)) best = { rows, wraps, w1, one };
  }
  return best;
}
const bulletsAfterFont = new Set(); // roots already waiting for the font: one repack each when it is in, not one per call
function packBullets(root) {
  if (document.fonts && document.fonts.status !== "loaded" && !bulletsAfterFont.has(root)) { bulletsAfterFont.add(root); document.fonts.ready.then(() => { bulletsAfterFont.delete(root); packBullets(root); }); } // (widths change once the font is in)
  // (read first, all lists at once: a list whose room and items are as they were when it was packed keeps its columns.
  // Each list was taken apart, measured and rebuilt on every redraw, a forced layout per list: a toggle on Feed flyout
  // menu filter's tab cost hundreds of ms, Dec 11)
  const uls = [...root.querySelectorAll(".sum ul.cols2")].map(ul => { const row = ul.closest(".row"), side = row && row.querySelector(":scope > .side");
    return [ul, `${ul.clientWidth}|${side ? side.offsetWidth + "x" + side.offsetHeight : ""}|${document.fonts ? document.fonts.status : ""}|${ul.textContent}`]; });
  uls.filter(([ul, sig]) => ul._packSig !== sig).forEach(([ul, sig]) => {
    ul._packSig = sig;
    const row = ul.closest(".row"), side = row && row.querySelector(":scope > .side");
    const sum = ul.closest(".sum"); if (row) row.classList.remove("listUnder"); sum.style.marginRight = sum.style.marginTop = ""; // (the description box takes the room, as it clips its height)
    const flat = ul.classList.contains("packed") ? [...ul.querySelectorAll(":scope > li.col > ul > li")] : [...ul.children];
    const W = ul.clientWidth; if (!W || flat.length < 2) return;
    const items = flat.sort((a, b) => +a.dataset.i - +b.dataset.i), cs = getComputedStyle(items[0]), em = parseFloat(cs.fontSize);
    const lh = parseFloat(cs.lineHeight) || em * 1.4, gap = 1.4 * em;
    // each item's width on one line, as laid out (a canvas measure missed the page's own font in the App view)
    ul.classList.remove("packed"); ul.replaceChildren(...items); ul.classList.add("measure");
    const w = items.map(li => Math.ceil(li.getBoundingClientRect().width) + 1); ul.classList.remove("measure");
    let best = packTry(w, W, gap, em), under = 0, extra = 0;
    if (side && side.offsetWidth) {
      const sg = parseFloat(getComputedStyle(row).columnGap) || 0, wide = side.offsetWidth + sg, txt = sum.closest(".txt") || sum.parentElement;
      const top = Math.max(0, side.offsetHeight + 4 - (sum.getBoundingClientRect().top - txt.getBoundingClientRect().top));
      const b2 = packTry(w, W + wide, gap, em);
      if (b2 && (!best || b2.rows * lh + top < best.rows * lh - 1)) { best = b2; under = wide; extra = top; }
    }
    if (!best) return;
    const col = pick => `<li class="col"><ul>${items.filter(li => pick(+li.dataset.i)).map(li => li.outerHTML).join("")}</ul></li>`;
    ul.classList.add("packed"); ul.style.setProperty("--c1", best.w1 + "px");
    if (under) { row.classList.add("listUnder"); sum.style.marginRight = -under + "px"; sum.style.marginTop = extra + "px"; }
    ul.innerHTML = col(i => best.one.has(i)) + col(i => !best.one.has(i));
  });
}
// The two-word toggles of one group are one size (Dec 11, Max: "I don't like that off/on toggle pill for 'Navigation
// tabs' doesn't match the length of the other toggles"; Off / On is narrower than Hide / Show): each half as wide as the
// widest word of the toggles in its box, its sub-settings, or the list's own cards. Set before the columns are packed.
const STD_WORDS = new Set(["Off", "On", "Hide", "Show"]);
// Measure all four labels together on a change of type. A Range on a live switch sees its card's
// animated scale, and a word below the first page has no box yet. CSS widths see neither problem.
const toggleMeasures = new Map();
if (document.fonts) document.fonts.addEventListener("loadingdone", () => { toggleMeasures.clear(); fitLinesSoon(); });
function toggleWidths(span) {
  const cs = getComputedStyle(span), font = cs.font || `${cs.fontStyle} ${cs.fontWeight} ${cs.fontSize} ${cs.fontFamily}`;
  const key = [font, cs.letterSpacing, cs.paddingLeft, cs.paddingRight, document.fonts?.status].join("|");
  if (toggleMeasures.has(key)) return toggleMeasures.get(key);
  const probe = document.createElement("div"), pad = parseFloat(cs.paddingLeft) + parseFloat(cs.paddingRight);
  probe.style.cssText = "position:fixed;visibility:hidden;contain:strict;pointer-events:none";
  probe.style.font = font; probe.style.letterSpacing = cs.letterSpacing;
  for (const word of STD_WORDS) {
    const el = document.createElement("span"); el.style.cssText = "display:block;width:max-content";
    el.textContent = word; probe.append(el);
  }
  document.body.append(probe);
  const widths = new Map([...probe.children].map(el => [el.textContent, Math.max(34, Math.ceil(parseFloat(getComputedStyle(el).width) + pad))]));
  probe.remove();
  toggleMeasures.set(key, widths);
  return widths;
}
function evenToggles(root) {
  // (each group measured whole, whatever part of the list is being fitted: fitted from a few of its cards, a box took
  // the narrower size, packed two to a line, then went back to one to a line at the next full pass, a jump)
  const SEL = ".row > .side > .lt7", groupOf = t => t.closest(".shared[data-area], .kids") || t.closest("#list") || root;
  const groups = new Set([...root.querySelectorAll(SEL)].map(groupOf)), set = [];
  for (const g of groups) {
    const ts = [], words = new Set();
    let sample;
    for (const t of g.querySelectorAll(SEL)) {
      if (groupOf(t) !== g) continue;
      // growwait defers layout only. Reserve room for those words before painting the first page
      // (Playback and Feed), without unfolding hidden rows or letting locks widen a group.
      // A folded section keeps its say too: with it left out, the toggles of the others changed width at the next tap.
      if (!t.offsetWidth && (!t.closest(".growwait, .secfold") || t.closest(".gone, .row.hide, [hidden]"))) continue;
      const spans = [...t.querySelectorAll(":scope > span")], labels = spans.map(x => x.textContent.trim());
      if (labels.length !== 2 || !labels.every(word => STD_WORDS.has(word))) continue;
      ts.push(t);
      if (t.closest(".row.dis")) continue;
      sample ||= spans[0];
      labels.forEach(word => words.add(word));
    }
    if (!ts.length) continue;
    const widths = sample && toggleWidths(sample);
    set.push([ts, Math.max(0, ...[...words].map(word => widths.get(word)))]);
  }
  set.forEach(([ts, w]) => ts.forEach(t => { const v = w > 0 ? w + "px" : ""; if (t.style.getPropertyValue("--lt-half") !== v) { if (v) t.style.setProperty("--lt-half", v); else t.style.removeProperty("--lt-half"); } }));
}
function fitLines(root, togglesReady = false) {
  // (a box showing a locked card, which spans it and stops the columns being packed, keeps the columns it had: drawn
  // again with a locked card that was about to fold away, the box went one to a line for a frame and the list jumped)
  // (nor while its locked cards fold away and the redraw after them is still to come, relockFold: it changed twice, 40 ms apart)
  const held = b => [...b.querySelectorAll(":scope > .row.dis")].some(r => r.offsetWidth ? !r.classList.contains("closing") : relockRedraw && (b.classList.contains("fit1") || b.style.gridTemplateColumns));
  root.querySelectorAll(TWO_COLS).forEach(b => { if (held(b)) return; if (b.classList.contains("fit1")) b.classList.remove("one", "fit1"); b.style.gridTemplateColumns = ""; });
  // The first page includes the whole group's words. Revealing an already fitted
  // member changes no widths. Rechecking every sibling in every batch was quadratic.
  if (!togglesReady) evenToggles(root);
  packCols(root);
  packBullets(root);
  const one = [...root.querySelectorAll(TWO_COLS)].filter(b => !held(b)).filter(b => { const t = [...b.querySelectorAll(":scope > .row:is(:not(.dis), .closing) .ttl, :scope > .lchc > .lchn")]; return t.filter(overflows).length * 3 >= t.length; }); // (a locked card spans the box and is not counted: one about to fold away made its box one to a line for a frame) (a third of the names cut or more: one to a line, every name whole)
  one.forEach(b => { b.classList.add("one", "fit1"); b.style.gridTemplateColumns = ""; for (const c of b.children) c.style.order = ""; }); // (one to a line: in the order the parts appear)
  const lines = [...root.querySelectorAll(FIT_LINE)], ovf = lines.map(overflows); // (all read, then all set)
  lines.forEach((e, i) => e.classList.toggle("ovf", ovf[i]));
  fitLocks(root);
  fitTitles(root);
  resumeSlide();
}
// A locked card's column (its control under the gold lock, the "Needs ..." line, Take me) stands on one axis: the
// lock's centre. The line and the button are centred under the control, which stays where the unlocked control will be
// (the orange text was poorly aligned, most of all when short: it sat at the column's left edge, the
// control and Take me at its right). Shifted with `translate` (--lkx), so the column keeps its width; never past the
// card's edge (LOCK_EDGE).
const LOCK_EDGE = 4;
function fitLocks(root) {
  const sides = [...root.querySelectorAll(".row.dis > .side")].filter(sd => sd.querySelector(":scope > .need3, :scope > .goto"));
  const items = sd => [...sd.querySelectorAll(":scope > .need3, :scope > .goto")];
  sides.forEach(sd => items(sd).forEach(e => e.style.removeProperty("--lkx")));
  const set = sides.map(sd => {
    if (!sd.offsetWidth) return null;
    const row = sd.parentElement, rr = row.getBoundingClientRect(), k = rr.width / row.offsetWidth || 1;
    const host = sd.querySelector(":scope > .lt7, :scope > .sw, :scope > .state") || sd.querySelector(":scope > .goto"); if (!host) return null;
    const h = host.getBoundingClientRect(), axis = (h.left + h.right) / 2, edge = rr.right - LOCK_EDGE * k;
    return items(sd).filter(e => e !== host).map(e => { const q = e.getBoundingClientRect(); return [e, Math.min(axis - (q.left + q.right) / 2, edge - q.right) / k]; });
  }).filter(Boolean).flat();
  set.forEach(([e, dx]) => { if (Math.abs(dx) > .5) e.style.setProperty("--lkx", dx.toFixed(1) + "px"); });
}
// A card's title takes the room the card has ("Automotive layout on car displays", "Remember playback speed
// on Shorts", "Resolution on Quality button" broke onto two lines with room left). Two causes, both fixed here for every
// list card:
// - the toggle, the lock and the "Needs ..." line keep a column on the right for the card's whole height, though they
//   fill only part of it: a title may run on past its column into that column's empty part (.tfit, a negative right
//   margin), only where it then clears everything drawn there by TITLE_GAP;
// - the title's last word was held together with the pieces after it (the lock, the New tag, the sub-options pill), so
//   when those did not fit, the word went down with them: the words now stay on one line when they fit, and only
//   those pieces go to the line under them (.tsplit).
// First the whole title on one line, else its words on one line and the pieces under them. Each is tried on the laid
// out card and checked there (the toggle is centred in the card, so a card one line shorter moves it up), kept only
// where nothing overlaps; fitted again after every redraw, resize and lock change (fitLines), so a card that unlocks
// gets the room its lock and "Needs ..." line leave, its words gliding there (titleReflowAll). The description and
// everything else keep their place. (Not the one-line titles of two-column cells, which slide, see FIT_LINE.)
const TITLE_GAP = 6;
const FIT_TITLE = ".row > .txt > .ttl";
// (the line's last part: not the glass's canvas, which follows the pill while it is pressed, list.css)
const titlePill = t => t.querySelector(":scope > .nw > .tico > .kidbtn:not(.tghost):not(:has(~ :not(.tghost)))");
// a title's layout: ext px past its column, split (the pieces on a line of their own), pill (the sub-options pill up in
// the card's top right corner, above the toggle, which its column moves down to make room)
// (pill: the pill's height, read beforehand: writes only, so setting many titles lays the page out once, not once each)
function titleSet(t, ext, split, pill) {
  t.classList.toggle("tfit", ext > 0); t.style.marginRight = ext > 0 ? -ext + "px" : ""; t.classList.toggle("tsplit", !!split);
  const row = t.parentElement.parentElement;
  t.classList.toggle("tpill", !!pill);
  if (pill) row.style.setProperty("--tproom", pill + TITLE_GAP + "px"); else { row.style.removeProperty("--tproom"); t.style.removeProperty("--tpx"); t.style.removeProperty("--tpy"); }
}
// the corner pill's place, once its column has made room: at the column's top, its right edge on the toggle's (in the
// card's own pixels, from its top left corner)
function titlePillPlace({ t, row, k }) {
  const b = titlePill(t), sd = row.querySelector(":scope > .side"), c = sd && sd.querySelector(":scope > :is(.lt7, .sw, .state)"); if (!b || !c) return null;
  const rr = row.getBoundingClientRect();
  return [(c.getBoundingClientRect().right - rr.left) / k - b.offsetWidth, (sd.getBoundingClientRect().top - rr.top) / k];
}
// laid out as wanted: on one line (split: the words on one line, the pieces on the next), clear of the side's parts and
// of the corner pill. Checked with every description folded (.tmeas): a selected card's unfolded description makes the
// card taller and moves its toggle down, so a title fitted only then would jump back to two lines when another card is
// picked.
// a title's boxes as a range over it gives them (its parts' boxes, its words' lines), but not the press glass's bubble and
// lens copies (drawing over its own parts, grown with the press: they made a title being pressed look too wide)
const LENS_NODES = ".lqbub, .lqgl";
function titleInk(t) {
  const out = [], walk = n => { for (const c of n.childNodes) {
    if (c.nodeType === 1) { if (c.matches(LENS_NODES)) continue; out.push(...c.getClientRects()); walk(c); }
    else if (c.nodeType === 3) { const g = document.createRange(); g.selectNodeContents(c); out.push(...g.getClientRects()); } } };
  walk(t); return out;
}
function titleClear({ t, row, lh, k }, split, pill) {
  if (Math.round(t.offsetHeight / lh) !== (split ? 2 : 1)) return false; // (split: the pieces' line is the second, so the words fit the first)
  const r = document.createRange(); r.selectNodeContents(t);
  const p = split && t.querySelector(".tico"), pb = p && p.getBoundingClientRect(); // (the pieces' line is a block as wide as the title: its pieces count, not it)
  const cp = pill && titlePill(t), cb = cp && cp.getBoundingClientRect();
  const inside = q => cb && q.left >= cb.left - .5 && q.right <= cb.right + .5 && q.top >= cb.top - .5 && q.bottom <= cb.bottom + .5;
  const ink = (t.querySelector(LENS_NODES) ? titleInk(t) : [...r.getClientRects()]).filter(q => q.width > 0 && q.height > 0 && !(pb && q.left === pb.left && q.right === pb.right && q.top === pb.top) && !inside(q));
  // (the "Needs ..." line by its letters: its box is as wide as its widest allowed line, its lines are centred in it)
  const parts = [...row.querySelectorAll(":scope > .side > *")].flatMap(c => { if (!c.matches(".need3")) return [c.getBoundingClientRect()]; const g = document.createRange(); g.selectNodeContents(c); return [...g.getClientRects()]; }).filter(q => q.width > 0 && q.height > 0);
  const hit = (a, q, gx, gy) => q.left < a.right + gx && q.right > a.left - gx && q.top < a.bottom + gy && q.bottom > a.top - gy;
  if (cb && parts.some(q => hit(cb, q, 0, 4 * k))) return false;
  return !ink.some(i => (cb ? [...parts, cb] : parts).some(q => hit(i, q, TITLE_GAP * k, 0)));
}
// A title is fitted again only when something it depends on changed (its words and pieces, the card's width, its side,
// its description, the design and fonts): the last layout found for the same inputs is set straight away, writes only.
// (Every tap redraws cards and runs this; trying each layout anew cost the page several layouts per tap, more where
// many titles wrap: Dec 4, the Niconico comments taps on GitHub's machines.)
const titleFits = new Map();
// The layout must be the same whichever way a card's switch is (Dec 23, Max: "the 'new' tag shifts to second line of the
// title from toggling"): a switch may show other words under its title in each position, which makes the card taller or
// shorter and moves its toggle, so a title that ran past its column was clear of the toggle in one position only. So the
// words of both positions decide, and the position itself is no part of what the layout is remembered by.
const sumBoth = row => { const k = row.dataset.row, sm = row.querySelector(":scope > .txt > .sum");
  return sm && PREF[k]?.type === "boolean" && !sm.querySelector("ul") ? [true, false].map(v => summaryFor(k, v)) : null; };
// the title and its pieces as far as they take room: not whether its sub-settings are locked or folded
const roomOf = el => glassPlain(el).replace(/<path[^>]*>(?:<\/path>)?/g, "").replace(/ (?:aria-[a-z]+|title|data-[a-z-]+)="[^"]*"/g, "").replace(/<(\/?)button/g, "<$1span").replace(/ kid(?:off|in)\b/g, "");
const titleSig = (t, row) => { const sd = row.querySelector(":scope > .side"), sm = row.querySelector(":scope > .txt > .sum");
  return [row.offsetWidth, t.parentElement.clientWidth, $("phone").className.replace(/(?:^|\s)(?!theme-)\S+/g, ""), design, document.fonts ? document.fonts.status : "", roomOf(t), sd ? [...sd.children].filter(c => !c.matches(LENS_NODES)).map(c => `${c.classList[0]} ${c.offsetWidth}x${c.offsetHeight}`).join() : "", sumBoth(row)?.join("\u0001") ?? (sm ? sm.textContent : "")].join("\u0001"); };
function titleUse(t, f) { titleSet(t, f.ext, f.split, f.pill); if (f.pill) { t.style.setProperty("--tpx", f.tpx); t.style.setProperty("--tpy", f.tpy); } }
function fitTitles(root) {
  const all = [...root.querySelectorAll(FIT_TITLE)].filter(t => !t.closest(".kin.duo2") && !t.querySelector(".tw"));
  if (titleFits.size > 2000) titleFits.clear();
  const sigs = all.map(t => { const row = t.parentElement.parentElement; return [t, row.dataset.row, row.offsetWidth ? titleSig(t, row) : null]; });
  const fresh = [];
  sigs.forEach(([t, k, sig]) => { const f = k && sig && titleFits.get(k); if (f && f.sig === sig) titleUse(t, f); else fresh.push([t, k, sig]); });
  const todo = fresh.map(x => x[0]);
  todo.forEach(t => { if (t.classList.contains("tfit") || t.classList.contains("tsplit") || t.classList.contains("tpill")) titleSet(t, 0, false, 0); });
  const keep = () => fresh.forEach(([t, k, sig]) => { if (k && sig) titleFits.set(k, { sig, ext: t.classList.contains("tfit") ? -parseFloat(t.style.marginRight) : 0, split: t.classList.contains("tsplit"), pill: t.classList.contains("tpill") ? parseFloat(t.parentElement.parentElement.style.getPropertyValue("--tproom")) - TITLE_GAP : 0, tpx: t.style.getPropertyValue("--tpx"), tpy: t.style.getPropertyValue("--tpy") }); });
  // (all read, then all set, then all checked: a few layouts for the list, not a few per card)
  const wraps = todo.map(t => {
    const row = t.parentElement.parentElement; if (!t.offsetWidth || !row.querySelector(":scope > .side")) return null;
    const lh = parseFloat(getComputedStyle(t).lineHeight) || 20;
    return t.offsetHeight > lh * 1.5 ? { t, row, lh } : null;
  }).filter(Boolean);
  if (!wraps.length) return keep();
  // (every description, not only the open one: a card just picked is measured before its description is marked open)
  const open = wraps.map(w => w.row.querySelector(":scope > .txt > .sum")).filter(Boolean);
  open.forEach(e => { e.style.transition = "none"; e.closest(".row").classList.add("tmeas"); });
  wraps.forEach(w => w.t.classList.add("tone"));
  wraps.forEach(w => {
    const { t, row } = w, rr = row.getBoundingClientRect(), k = w.k = rr.width / row.offsetWidth || 1;
    const room = (rr.right - parseFloat(getComputedStyle(row).paddingRight) * k - t.getBoundingClientRect().left) / k, col = t.parentElement.clientWidth;
    const fit = width => width <= room + .5 ? Math.max(0, Math.ceil(width - col) + 1) : -1;
    // widths on one line: the whole title; the words alone (to the end of the last word)
    const p = t.querySelector(".tico"), upTo = e => { const r = document.createRange(); r.selectNodeContents(t); r.setEndBefore(e); return r.getBoundingClientRect().width / k; };
    w.tries = [[fit(t.offsetWidth), false, 0]];
    // (no corner pill: the sub-settings pill sat in the card's top right corner over the toggle, Dec 11, Max: "the drop
    // down icon is looking awkward, clipping on top of the toggle. bug?"; a title that needs the room moves its pieces
    // to the next line instead, as everywhere else)
    if (p) w.tries.push([fit(upTo(p)), true, 0]);
    w.tries = w.tries.filter(x => x[0] >= 0);
  });
  wraps.forEach(w => w.t.classList.remove("tone"));
  // each layout in turn, for every title still open: set, place the corner pill, check, take back what doesn't fit
  let left = wraps.filter(w => w.tries.length);
  while (left.length) {
    const now = left.map(w => [w, w.tries.shift()]);
    now.forEach(([w, [ext, split, pill]]) => titleSet(w.t, ext, split, pill));
    now.filter(([, x]) => x[2]).map(([w]) => [w, titlePillPlace(w)]).forEach(([w, at]) => { if (at) { w.t.style.setProperty("--tpx", at[0].toFixed(1) + "px"); w.t.style.setProperty("--tpy", at[1].toFixed(1) + "px"); } });
    const bad = now.filter(([w, [, split, pill]]) => !titleClear(w, split, pill));
    // the same with the words of the switch's other position (sumBoth), for those that ran past their column
    const flip = now.filter(x => x[1][0] > 0 && !bad.includes(x)).map(x => {
      const row = x[0].row, sm = row.querySelector(":scope > .txt > .sum"), both = sumBoth(row);
      return both && both[0] !== both[1] ? { x, sm, was: [...sm.childNodes], html: sumHtml(both.find(b => b !== summaryFor(row.dataset.row))) } : null;
    }).filter(Boolean);
    flip.forEach(f => { f.sm.innerHTML = f.html; });
    const no = flip.filter(({ x: [w, [, split, pill]] }) => !titleClear(w, split, pill));
    flip.forEach(f => f.sm.replaceChildren(...f.was));
    bad.push(...no.map(f => f.x));
    bad.forEach(([w]) => titleSet(w.t, 0, false, 0));
    left = bad.map(([w]) => w).filter(w => w.tries.length);
  }
  keep();
  if (!open.length) return;
  open.forEach(e => e.closest(".row").classList.remove("tmeas")); void open[0].offsetHeight; // (unfolded again at once, not easing open)
  open.forEach(e => (e.style.transition = ""));
}
// The title's words where they are drawn, in the card's own pixels (each word, and each piece after the words: the
// lock, the New tag, the sub-options pill, as one), for titleReflowAll
const titleTokens = (t, fn) => t.childNodes.forEach(n => n.nodeType === 1 ? (n.classList.contains("nw") ? titleTokens(n, fn) : n.tagName !== "WBR" && fn(n, null)) : n.nodeType === 3 && fn(null, n));
function titleWords(row) {
  const t = row.querySelector(":scope > .txt > .ttl"); if (!t || !t.offsetWidth) return null;
  const rr = row.getBoundingClientRect(), k = rr.width / row.offsetWidth || 1, out = new Map(); let i = 0;
  const at = (key, q) => out.set(key, [(q.left - rr.left) / k, (q.top - rr.top) / k]);
  titleTokens(t, (e, n) => {
    if (e) return at(e.getAttribute("class") || e.tagName, e.getBoundingClientRect());
    const re = /\S+/g; let m; while ((m = re.exec(n.data))) { const g = document.createRange(); g.setStart(n, m.index); g.setEnd(n, m.index + m[0].length); at("w" + i++ + m[0], g.getBoundingClientRect()); }
  });
  return out;
}
// A card whose lock came or went may lay its title out anew (the room the lock column left, TITLE_GAP): its words
// move to their new places in step with the card easing to its new height (unlockMorph), instead of jumping
// (unlocking may make new room, which the title takes with an animation). The words that move fade out where they
// were, then fade in where they go (the others stay still), so no word ever crosses or covers another on the way.
const REFLOW_MS = () => ULK_MS * .6;
// Many cards at once (a switch unlocking a whole list) in passes: every card's words read, then every title split into
// words, then all read again, then all written. Card by card, each read after the last card's writes laid the whole
// list out again (Settings button unlocking all of YouTube's entries dropped frames).
function titleReflowAll(items) {
  if (GLIDE_REDUCED.matches) return;
  const jobs = items.map(([row, was]) => {
    const now = was && titleWords(row); if (!now) return null;
    // (matched by word, and the pieces by kind: the lock that went with the lock is not there to move)
    const by = new Map([...now].filter(([key, q]) => was.has(key) && (Math.abs(q[0] - was.get(key)[0]) > 1 || Math.abs(q[1] - was.get(key)[1]) > 1)));
    return by.size ? { row, was, by, t: row.querySelector(":scope > .txt > .ttl"), moved: [], ghosts: [] } : null;
  }).filter(Boolean);
  if (!jobs.length) return;
  listQuiet(() => jobs.forEach(({ t, moved }) => {
    let i = 0; const nodes = []; titleTokens(t, (e, n) => nodes.push(e || n));
    nodes.forEach(n => {
      if (n.nodeType === 1) { moved.push([n, n.getAttribute("class") || n.tagName]); return; }
      const f = document.createDocumentFragment();
      n.data.split(/(\s+)/).forEach(w => { if (!w) return; if (/^\s/.test(w)) { f.append(w); return; } const s = document.createElement("span"); s.className = "tw"; s.textContent = w; f.append(s); moved.push([s, "w" + i++ + w]); });
      n.replaceWith(f);
    });
    moved.forEach(([e]) => e.classList.add("twm"));
  }));
  // (a ghost is placed in the card, the nearest box with a position: where the word's box was, from where its letters were)
  jobs.forEach(j => {
    const rr = j.row.getBoundingClientRect(), k = rr.width / j.row.offsetWidth || 1;
    j.plan = j.moved.map(([e, key]) => { const q = j.by.get(key); if (!q) return null; const w = j.was.get(key), b = e.getBoundingClientRect();
      return { e, x: w[0] + (b.left - rr.left) / k - q[0], y: w[1] + (b.top - rr.top) / k - q[1] }; }).filter(Boolean);
  });
  const opt = { duration: REFLOW_MS(), easing: "cubic-bezier(.4,0,.2,1)" };
  jobs.forEach(({ t, plan, ghosts }) => {
    listQuiet(() => plan.forEach(p => { const g = p.e.cloneNode(true); g.classList.add("tghost"); g.setAttribute("aria-hidden", "true"); g.style.left = p.x + "px"; g.style.top = p.y + "px"; t.appendChild(g); ghosts.push([g, p]); }));
    const anims = plan.map(p => p.e.animate([{ opacity: 0 }, { opacity: 0, offset: .45 }, { opacity: 1 }], opt));
    ghosts.forEach(([g]) => anims.push(g.animate([{ opacity: 1 }, { opacity: 0, offset: .45 }, { opacity: 0 }], { ...opt, fill: "forwards" })));
    const done = () => listQuiet(() => { if (!t.isConnected) return; ghosts.forEach(([g]) => g.remove()); t.querySelectorAll(".tw").forEach(s => s.replaceWith(s.textContent)); t.normalize(); t.querySelectorAll(".twm").forEach(e => e.classList.remove("twm")); });
    Promise.all(anims.map(a => a.finished.catch(() => {}))).then(done);
  });
}
// The slide goes far enough for the last letter to clear the fade at the right edge (it stopped 6 px
// past the edge, so a short overflow like "Course progress" never showed its end), and the start of the
// line is only faded once it has moved (--mql). The press usually redraws the card a moment later, which
// threw the sliding title away mid-slide, so every title broke off after about 0.4 s: fitLines, which runs
// after every redraw, finds the new title by its setting and carries the slide on from the same point
// ("broken universally").
const MQ_FADE = 10;
let mqLast = null;
function slideLine(e, key, from = 0) {
  const over = e.scrollWidth - e.clientWidth; if (over < 2 || e.classList.contains("mq")) return;
  e.classList.add("mq");
  const d = -(over + MQ_FADE + 4) + "px", l = MQ_FADE + "px", dur = 1600 + over * 22;
  const a = e.animate([{ textIndent: "0px", "--mql": "0px" }, { "--mql": l, offset: .12 }, { textIndent: d, "--mql": l, offset: .42 }, { textIndent: d, "--mql": l, offset: .62 }, { "--mql": l, offset: .88 }, { textIndent: "0px", "--mql": "0px" }], { duration: dur, easing: "cubic-bezier(.45,0,.25,1)" });
  if (from) a.currentTime = Math.min(from, dur - 1);
  a.onfinish = a.oncancel = () => e.classList.remove("mq");
  mqLast = key ? { key, el: e, t0: performance.now() - from, dur } : null;
}
function resumeSlide() {
  const m = mqLast; if (!m || m.el.isConnected) return;
  const at = performance.now() - m.t0; if (at >= m.dur) { mqLast = null; return; }
  const t = $("list").querySelector(m.key); if (t) slideLine(t, m.key, at);
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { deepKidPill, peeking, kidBtnHTML, kidLock, compactWord, KIDWORD_MIN, PART_WORDS, endWord, kidTitle, dropWord,
  withWord, areaRowTitle, FAMILY, AREA_OVER, AREA_WIDE, AREA_BOX, areasState, areaWordOf, gatherAreas, areaCard,
  FILE_PICK, fitLines, LENS_NODES, titleWords, titleReflowAll, slideLine };
expose({ deepKidPill: () => deepKidPill, peeking: () => peeking, kidBtnHTML: () => kidBtnHTML, kidLock: () => kidLock,
  COMPACT_MIN: () => COMPACT_MIN, lastWord: () => lastWord, compactWord: () => compactWord,
  KIDWORD_MIN: () => KIDWORD_MIN, PART_WORDS: () => PART_WORDS, SAYS_ACTION: () => SAYS_ACTION, endWord: () => endWord,
  kidWord: () => kidWord, kidTitle: () => kidTitle, dropWord: () => dropWord, withWord: () => withWord,
  playerAreaKeys: () => playerAreaKeys, AREAS: () => AREAS, AREA_WORDS: () => AREA_WORDS,
  areaRowTitle: () => areaRowTitle, areaTitle: () => areaTitle, FAMILY: () => FAMILY, AREA_BOX: () => AREA_BOX,
  AREA_OVER: () => AREA_OVER, AREA_WORD: () => AREA_WORD, AREA_WIDE: () => AREA_WIDE, areasState: () => areasState,
  areaWordOf: () => areaWordOf, boxable: () => boxable, boxParent: () => boxParent, gatherAreas: () => gatherAreas,
  areaCard: () => areaCard, FILE_PICK: () => FILE_PICK, FIT_LINE: () => FIT_LINE, overflows: () => overflows,
  PACK_COLS: () => PACK_COLS, colOrder: () => colOrder, packCols: () => packCols, TWO_COLS: () => TWO_COLS,
  packTry: () => packTry, bulletsAfterFont: () => bulletsAfterFont, packBullets: () => packBullets,
  STD_WORDS: () => STD_WORDS, toggleMeasures: () => toggleMeasures, toggleWidths: () => toggleWidths,
  evenToggles: () => evenToggles, fitLines: () => fitLines, LOCK_EDGE: () => LOCK_EDGE, fitLocks: () => fitLocks,
  TITLE_GAP: () => TITLE_GAP, FIT_TITLE: () => FIT_TITLE, titlePill: () => titlePill, titleSet: () => titleSet,
  titlePillPlace: () => titlePillPlace, LENS_NODES: () => LENS_NODES, titleInk: () => titleInk,
  titleClear: () => titleClear, titleFits: () => titleFits, sumBoth: () => sumBoth, roomOf: () => roomOf,
  titleSig: () => titleSig, titleUse: () => titleUse, fitTitles: () => fitTitles, titleTokens: () => titleTokens,
  titleWords: () => titleWords, REFLOW_MS: () => REFLOW_MS, titleReflowAll: () => titleReflowAll,
  MQ_FADE: () => MQ_FADE, mqLast: () => mqLast, slideLine: () => slideLine, resumeSlide: () => resumeSlide },
  { deepKidPill: v => (deepKidPill = v), kidBtnHTML: v => (kidBtnHTML = v), compactWord: v => (compactWord = v),
  kidWord: v => (kidWord = v), kidTitle: v => (kidTitle = v), areaRowTitle: v => (areaRowTitle = v),
  areaTitle: v => (areaTitle = v), FAMILY: v => (FAMILY = v), AREA_BOX: v => (AREA_BOX = v),
  AREA_OVER: v => (AREA_OVER = v), AREA_WORD: v => (AREA_WORD = v), AREA_WIDE: v => (AREA_WIDE = v),
  areasState: v => (areasState = v), gatherAreas: v => (gatherAreas = v), areaCard: v => (areaCard = v),
  colOrder: v => (colOrder = v), packCols: v => (packCols = v), packTry: v => (packTry = v),
  packBullets: v => (packBullets = v), toggleWidths: v => (toggleWidths = v), evenToggles: v => (evenToggles = v),
  fitLines: v => (fitLines = v), fitLocks: v => (fitLocks = v), titleSet: v => (titleSet = v),
  titlePillPlace: v => (titlePillPlace = v), titleInk: v => (titleInk = v), titleClear: v => (titleClear = v),
  titleUse: v => (titleUse = v), fitTitles: v => (fitTitles = v), titleWords: v => (titleWords = v),
  titleReflowAll: v => (titleReflowAll = v), mqLast: v => (mqLast = v), slideLine: v => (slideLine = v),
  resumeSlide: v => (resumeSlide = v) });
