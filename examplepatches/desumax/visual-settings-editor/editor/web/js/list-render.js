"use strict";
// Drawing the list: rows, shared cards, order by place in the preview, renderList, unlocking.
import "./list-fit.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";
import { $, rowTexts, swapRowTexts } from "./dom.js";
import { I, esc, SECTIONS, A, isNewKey, NEW_TAG, PREF, selected, section, CAT, defaults, V, shown, parentsOk, title,
  design, cleanOf, shownTitle, cleanBroken, ROW_TOGGLES, toggleHTML } from "./core.js";
import { OFF_LIST } from "./stories/version.js";
import { sbColor, inkOn } from "./stories/sponsorblock.js";
import { MEMBERS } from "./demos/more.js";
import { DIRECT_PARENT, KIDS, PARENT_OF, kidVisible, sectionOf, placeLabel } from "./stories/members.js";
import { cardOf, listNote, listSeen, listQuiet, growTrim, paintList } from "./list.js";
import { sumHtml, DYN_SUMMARY, summaryFor } from "./list-words.js";
import { fmtSum, controlFor, isListBox, listItems, inlineSwOf, listNames, wwToggle } from "./list-controls.js";
import { shortNeed, partLine, needText, editorRuleUnmet, blockerOf, availKeys, borrowedParent } from "./list-needs.js";
import { ACTION_ROWS, isNote, NOTE_CARD, actionFor, LINK_PAGES, TAP_LINK, linkFor } from "./list-dialogs.js";
import { deepKidPill, peeking, kidBtnHTML, kidLock, compactWord, dropWord, withWord, areaTitle, FAMILY, AREA_OVER,
  gatherAreas, areaCard, fitLines, titleWords, titleReflowAll } from "./list-fit.js";
import { fitOpts, toggleGlide, lockedFromAfar, hideLocked, isOut, shownHeads, syncHeads, syncGroups, foldAway,
  mergeZonePreview, unlocking, ULK_MS, unlockBatch, unlockFx, carryUnlocks } from "./list-glide.js";
import { withLock, stripUnlock } from "./list-lock.js";
import { searching, renderSearch } from "./list-search.js";
import { afterBusy, fitSums } from "./interactions.js";
import { sizeAnim } from "./select.js";

// the title a row shows in the list: shortened in a two-column family, the family's word added to its parent
function rowTitle(k) {
  if (FAMILY[k]) return AREA_OVER[k] || areaTitle(shownTitle(k), FAMILY[k]);
  // a sub-setting Morphe titles like the switch it sits under ("Library / You bottom menu filter" twice, once
  // as "Enable ..."): it holds what the switch filters, so it is called that (titles repeated)
  const up = DIRECT_PARENT[k]; if (up && !FAMILY[up] && shownTitle(up) === shownTitle(k)) return listNames(k) ? "" : "Filter"; // the toggles under it need no title of their own (remove "Items")
  const pw = DIRECT_PARENT[k] && compactWord(DIRECT_PARENT[k]); if (pw) return dropWord(shownTitle(k), pw);
  const w = compactWord(k); return w ? withWord(shownTitle(k), w) : shownTitle(k);
}
// A list sub-option with no title of its own (its switch's card names it, "Comments carousel filter"): its
// Reset sits under that switch's Off / On toggle instead of on a row of its own, sliding in while the
// toggle rises to keep the pair centred, in step with the drop-down, only while the switch is on and its
// drop-down open (.sreset in list.css, every such card)
const soleList = par => PREF[par] && PREF[par].type === "boolean" ? (KIDS[par] || []).find(x => isListBox(x) && DIRECT_PARENT[x] === par && !rowTitle(x)) : undefined;
const lresetHTML = (k, dis) => { const same = String(V(k) ?? "") === String(defaults[k] ?? "") || JSON.stringify(listItems(k)) === JSON.stringify(listItems(k, defaults[k])); return `<button class="resetbtn lreset" data-lreset="${k}" ${same || dis ? "disabled" : ""} title="Restore the default list" aria-label="Restore the default list">${I("reset")}Reset</button>`; };
function rowHTML(k, live) {
  const p = PREF[k]; const a = A[k];
  const dis = !parentsOk(k);
  const isBool = p.type === "boolean";
  // an info row Morphe still stores a value for (a picked file, a channel whitelist) keeps its editor
  // (Morphe draws these with its own slider, picker or list dialog; any one with a value type has an editor here)
  const editInfo = p.widget === "NonInteractivePreference" && !!p.type && p.type !== "screen";
  const info = !editInfo && (!p.type || p.type === "screen" || p.widget === "NonInteractivePreference" || p.widget === "IntentPreference");
  let right = "", ctl = "";
  const swHTML = () => `<button class="sw" role="switch" data-sw="${k}" aria-checked="${!!V(k)}" aria-label="${esc(shownTitle(k))}"></button>`;
  if (OFF_LIST.has(k)) { right = `<button class="sw" role="switch" data-sw="${k}" aria-checked="${String(V(k)) !== "off"}" aria-label="${esc(shownTitle(k))}"></button>`; ctl = controlFor(k); }
  else if (isBool && design === "clean" && cleanOf(k)) right = toggleHTML(k);
  else if (isBool) right = swHTML(); // the Morphe design, and a setting the Clean design can't read: a switch
  else if (live && a.kind !== "scenario") ctl = controlFor(k);
  else if (!info) ctl = controlFor(k);
  else if (ACTION_ROWS[k]) right = actionFor(k); // a compact pill on the right, where the toggles sit
  else ctl = linkFor(k);
  if (ROW_TOGGLES[k]) { ctl = ""; right = wwToggle(k); }
  // A list setting (speeds, filter words): the chips are the control, so nothing sits on the right and
  // they get the card's full width. Its Reset is a small pill beside the title, greyed out like the
  // screen's Reset until the list differs from Morphe's own (it asks before restoring).
  // locked: the control is greyed out under a cover that shows only the gold lock; when the
  // setting unlocks, the lock breaks and the cover opens from the middle to both ends (unlockFx)
  if (dis) { if (right) right = withLock(right); else if (ctl) ctl = withLock(ctl); }
  let lreset = "";
  const sole = !info && isListBox(k) && DIRECT_PARENT[k] && soleList(DIRECT_PARENT[k]) === k;
  if (!info && isListBox(k)) { right = ""; if (!sole) lreset = lresetHTML(k, dis); }
  const lk = right && soleList(k); if (lk) right += `<div class="sreset"><div>${lresetHTML(lk, !parentsOk(lk))}</div></div>`;
  const note = isNote(k);
  const cls = note ? ["row", "note", live ? "live" : "fallback"] : ["row", live ? "live" : "fallback"];
  if (sole) cls.push("lsole");
  if (selected === k) cls.push("sel");
  if (dis) cls.push("dis");
  if (PARENT_OF[k]) { if (peeking(k)) cls.push("peek"); else if (!kidVisible(k)) cls.push("hide"); }
  if (live && (a.kind === "vis" || a.kind === "overlay") && !shown(k)) cls.push("offstate");
  const sum = info ? (fmtSum(k, String(p.summary || (DYN_SUMMARY[k] ? DYN_SUMMARY[k]() : ""))).replace(LINK_PAGES[k] ? TAP_LINK : /\s*Tap here to open \S+\s*$/, "") || (p.type === "screen" ? "Opens a sub-screen in Morphe settings" : "Information")) : summaryFor(k); // the link has its own button (linkFor)
  const blk = dis ? blockerOf(k) : null;
  const bp = dis ? null : borrowedParent(k);
  // a lock on one of YouTube's own settings leads there too ("there's no button to take the user to the
  // correct setting"): in the app it opens YouTube's settings, elsewhere it says where the setting is (press.js)
  const ytLock = dis && !blk ? editorRuleUnmet(k) : null;
  const goto = ytLock && ytLock.yt ? `<button class="goto" data-ytgo="${k}" title="${esc(ytLock.need)}">Take me ${I("arrow")}</button>`
    : blk ? `<button class="goto" data-goto="${k}">${sectionOf(blk) !== section ? "Change it here" : "Take me"} ${I("arrow")}</button>`
    : bp ? `<button class="goto more" data-more="${k}" data-target="${bp}" title="${esc(shownTitle(bp))}">More ${I("arrow")}</button>` : "";
  // locked: a short line beside "Take me there" (the full reason is its tooltip), so the card keeps
  // the height of an unlocked one
  const need = dis ? `<div class="need3" title="${esc(needText(k).replace(/<[^>]*>/g, ""))}">${shortNeed(k)}</div>` : "";
  const tags = isNewKey(k) ? NEW_TAG : "";
  const kids = KIDS[k] ? KIDS[k].filter(x => kidVisible(x) || (x === peekKid && peekPar !== k)).length : 0;
  const kidbtn = kids ? `<button class="kidbtn" data-kidtoggle="${k}" aria-expanded="${!collapsed.has(k)}" aria-label="${kids} sub-options">${kids}${I("expand")}</button>`
    : KIDS[k] ? kidLock(k, KIDS[k].length)
    : deepKidPill(k); // same footprint as the open/close button, so the card never changes width
  const over = overOf(k) ? `<div class="over">${esc(overOf(k))}</div>` : "";
  // (a locked card shows its lock once, on its control's cover; only a card with no control to cover keeps it beside
  // the title. two locks on Resolution on Quality button were redundant)
  const segCol = sbColor(k); if (segCol) cls.push("segcol");
  return `<div class="${cls.join(" ")}" data-row="${k}" data-k="${k}" tabindex="0"${segCol ? ` style="--seg-col:${segCol};--seg-ink:${inkOn(segCol)}"` : ""}>
    <div class="txt">${over}${lreset ? '<div class="ttlrow">' : ""}<div class="ttl">${note ? I("info", "noteico") : ""}${ttlHTML(rowTitle(k), (dis && !right && !ctl ? I("lock", "lk") : "") + tags + kidbtn)}</div>${lreset ? lreset + "</div>" : ""}
      ${sum ? `<div class="sum">${sumHtml(sum)}</div>` : ""}${partLine(k)}${ctl}</div>${right || goto || need ? `<div class="side">${right}${need}${goto}</div>` : ""}</div>`;
}
// "Hide in comments" alone does not say what is hidden: the row carries its Morphe sub-screen's title
// ("Filter bar") above its own. Rows of one such family that end up next to each other share one card
// with that title once (five small "Filter bar" titles in a row were redundant). Any family
// Morphe groups this way gets it (shareCards), wherever its rows land; a lone row keeps its small title.
// Rows Morphe tells apart only by the category heading above them ("Hide videos in Home" under Blocklist and
// again under Warnlist: titles repeated) carry that heading the same way.
const twinTitled = k => { const p = PREF[k]; return !!p && !!p.categoryTitle && Object.values(PREF).some(q => q !== p && q.subScreen === p.subScreen && q.categoryTitle && q.categoryTitle !== p.categoryTitle && q.title === p.title); };
// (Shorts' "Hide in Home feed & related videos" sits in Feed > Home, away from the other Shorts places: it says "Shorts")
const OVER_AWAY = { morphe_hide_shorts_home: "Shorts" };
// Rows of two Morphe sub-screens with the same title on one editor screen ("Hide Create button" in Navigation bar
// and again in Toolbar: "I don't understand") carry their sub-screen's title, so each says which bar
// (compared by the title the row shows, so "Show Search button" and "Hide Search button" count as one; a row
// whose title already names its sub-screen needs no caption; worked out once per design)
let subTwins = null, subTwinsOf = "";
const subTwin = k => {
  if (!subTwins || subTwinsOf !== design) {
    subTwinsOf = design; subTwins = new Set(); const by = {};
    for (const q of Object.keys(PREF)) { const p = PREF[q]; if (!p.subScreen || !p.subScreenTitle || FAMILY[q]) continue; const id = p.screen + "|" + rowTitle(q).toLowerCase(); (by[id] = by[id] || []).push(q); }
    for (const ks of Object.values(by)) if (new Set(ks.map(q => PREF[q].subScreen)).size > 1) ks.forEach(q => { if (!rowTitle(q).toLowerCase().includes(PREF[q].subScreenTitle.toLowerCase())) subTwins.add(q); });
  }
  return subTwins.has(k);
};
const overRaw = k => OVER_AWAY[k] || (/^(hide|show) in /i.test(title(k)) && PREF[k] && PREF[k].subScreenTitle ? PREF[k].subScreenTitle : twinTitled(k) ? PREF[k].categoryTitle : subTwin(k) ? PREF[k].subScreenTitle : "");
// The line over a title says where a setting acts when another card has the same title ("Toolbar" over Toolbar's
// Notifications button). A card inside a parent of that very name doesn't repeat it ("Navigation bar"
// over Notifications button and Settings button, under the Navigation bar card).
const overOf = k => { const o = overRaw(k); if (!o) return ""; for (let p = DIRECT_PARENT[k] || PARENT_OF[k], n = 0; p && n < 6; p = DIRECT_PARENT[p] || PARENT_OF[p], n++) if (shownTitle(p) === o || title(p) === o) return ""; return o; };
function shareCards(cards) {
  const keyOf = t => { const r = /^<div class="row[^"]*" data-row="([^"]+)"/.exec(t); return r ? r[1] : null; };
  const out = [];
  for (let i = 0; i < cards.length;) {
    const k = keyOf(cards[i]), o = k && overOf(k);
    let j = i + 1;
    if (o) while (j < cards.length && keyOf(cards[j]) && overOf(keyOf(cards[j])) === o) j++;
    if (j - i < 2) { out.push(cards[i]); i = j; continue; }
    const drop = `<div class="over">${esc(o)}</div>`;
    out.push(`<div class="shared" data-share="${esc(o)}"><div class="shead">${esc(o)}</div>${cards.slice(i, j).map(t => t.replace(drop, "")).join("")}</div>`);
    i = j;
  }
  return out;
}
// A "Disable X" card shown as "X" with Off | On keeps Morphe's description as written, with no
// "When Off:" lead-in (dropped on every such card).
// The last word of a title and the badges after it never wrap apart, so a sub-options pill can't end up alone on a line.
// (the pieces after the title stay with its last word; fitTitles may put them on a line of their own, .tico)
function ttlHTML(t, after) { if (!after) return esc(t); const i = t.lastIndexOf(" "); return `${esc(t.slice(0, i + 1))}<span class="nw">${esc(t.slice(i + 1))}<span class="tico">${after}</span></span>`; }

// Rows follow the order their components appear in the preview, top to bottom, left to right
// (doodle and top bar first). Settings without a component (scenarios) keep their order after them.
// Measured once per screen with every hidden component drawn, so toggling never reshuffles the list.
let posCache = { sec: null, pos: {} };
// the settings a screen starts with, before those ordered by the preview: DeArrow opens with its About note and the
// API endpoint it is about
const SCREEN_TOP = { dearrow: ["dearrow_about", "dearrow_api_url"], sponsorblock: ["sb_about_api"] }; // (SponsorBlock's About this screen at the very top, as on DeArrow)
const LAYOUT = {
  fullscreen: [
    ["On the player", ["hide_video_title", "hide_live_chat_replay_button", "hide_player_related_videos_overlay", "hide_quick_actions", "fullscreen_video_scale", "fullscreen_playlist_panel"]],
    ["Swipe zones", ["swipe_left_zone", "swipe_right_zone", "swipe_top_zone", "swipe_zone_preview", "swipe_zone_width"]],
    ["Shared by every swipe zone", ["swipe_overlay_style", "swipe_overlay_background_opacity", "swipe_overlay_progress_brightness_color", "swipe_overlay_progress_volume_color", "swipe_overlay_progress_speed_color", "swipe_text_overlay_size", "swipe_haptic_feedback", "swipe_press_to_engage", "volume_boost", "swipe_ignore_when_locked", "swipe_lowest_value_enable_auto_brightness", "swipe_save_and_restore_brightness", "swipe_threshold", "swipe_brightness_sensitivity", "swipe_volume_distance", "swipe_volume_steps"]],
    ["Swipe to seek", ["swipe_seek"]],
    ["Entering and leaving fullscreen", ["open_videos_fullscreen", "exit_fullscreen", "force_fullscreen_landscape", "disable_fullscreen_dragged_down_gesture", "disable_fullscreen_pulled_up_gesture", "disable_fullscreen_sliding_down_gesture"]],
    ["Pinch to zoom", ["disable_fullscreen_zoom_gesture", "restore_pinch_to_zoom"]],
  ],
  // Feed > Home holds Morphe's whole Feed screen, which lists its switches A to Z (items seemed
  // to repeat and were grouped poorly): grouped by where each one acts in YouTube, read from Morphe's code
  feed: [
    ["Top of the feed", ["hide_youtube_doodles", "hide_latest_videos_button", "disable_auto_feed_refresh", "hide_filter_bar_in_feed", "hide_filter_bar_in_search", "hide_filter_bar_in_related_videos", "hide_filter_bar_in_history", "hide_filter_bar_in_comments"]],
    ["Videos in the feed", ["feed_card_layout", "hide_video_thumbnail", "hide_seekbar_thumbnail", "feed_watch_later_button", "hide_view_count", "feed_view_count", "hide_upload_time", "hide_video_labels", "restore_original_titles", "hide_live_streams", "open_channel_of_live_avatar", "hide_notify_me_button", "playback_in_feeds"]],
    ["Tapping a video", ["feed_long_press_menu", "queue_type"]],
    ["Video menu (⋮)", ["hide_feed_flyout_menu", "ask_summarize_flyout_menu", "feed_download_flyout_button", "ads_channel_whitelist_flyout_menu", "playback_speed_channel_whitelist_flyout_menu"]],
    ["Shelves and sections", ["hide_shorts_home", "hide_horizontal_shelves", "hide_mix_playlists", "hide_movies_section", "hide_ticket_shelf", "hide_playables", "hide_surveys", "hide_compact_banner"]],
    ["Community posts", ["hide_community_posts", "hide_post_like_dislike_buttons", "hide_post_comment_button", "hide_post_share_button", "hide_post_comments_preview", "post_buttons_layout", "post_image_download", "post_translate"]],
    ["Search", ["hide_floating_microphone_button", "hide_search_term_thumbnails", "hide_you_may_like_section", "hide_artist_cards", "hide_album_cards", "hide_channel_buttons", "hide_image_shelf", "hide_web_search_results", "hide_show_more_button", "hide_help_feedback_menu"]],
    ["Subscriptions and notifications", ["hide_subscribed_channels_bar", "hide_notifications_menu_header", "hide_invite_to_message_card"]],
    ["You tab", ["hide_account_menu", "hide_handle", "hide_history_shelf", "hide_get_premium_button"]],
    ["Playlists", ["playlist_long_press_drag", "playlist_wide_drag_handles", "playlist_hide_removal_snackbar", "hide_unavailable_videos_hidden_banner"]],
    ["Keyword filter", ["hide_keyword_content_home", "hide_keyword_content_subscriptions", "hide_keyword_content_search", "hide_keyword_content_comments", "hide_keyword_content_posts", "hide_keyword_content_phrases", "hide_keyword_content_about_whole_words", "hide_keyword_content_about"]],
    ["AI channel filter", ["hide_aislist_blocklist_home", "hide_aislist_blocklist_search", "hide_aislist_warnlist_home", "hide_aislist_warnlist_search", "aislist_submit_flyout_menu", "hide_aislist_about", "hide_aislist_attribution"]],
  ],
};
function stagePositions() {
  const st = $("stage");
  if (posCache.sec === section || st.dataset.sec !== section) return posCache.pos;
  const pos = {}, sr = st.getBoundingClientRect();
  st.classList.add("measure");
  st.querySelectorAll("[data-k], [data-also]").forEach(e => {
    const k = e.dataset.k || (e.dataset.also || "").split(" ")[0], r = e.getBoundingClientRect(); if (!r.width && !r.height) return;
    let y = r.top - sr.top, x = r.left - sr.left;
    for (let q = e.parentElement; q && q !== st; q = q.parentElement) { y += q.scrollTop; x += q.scrollLeft; }
    const v = Math.round(y / 14) * 10000 + Math.max(0, Math.round(x));
    if (pos[k] === undefined || v < pos[k]) pos[k] = v;
    if (e.dataset.also && e.dataset.k && (pos[e.dataset.k] === undefined || v < pos[e.dataset.k])) pos[e.dataset.k] = v;
  });
  st.classList.remove("measure");
  // a part drawn in another part's slot, one at a time (the top bar's Notifications button where Create is, by the swap)
  // takes that slot's place in the list when it isn't drawn (it sat with the navigation bar's cards)
  for (const [k, like] of Object.entries(SAME_SLOT)) if (pos[k] === undefined && pos[like] !== undefined) pos[k] = pos[like] + 1;
  posCache = { sec: section, pos };
  return pos;
}
const SAME_SLOT = { morphe_hide_toolbar_notification_button: "morphe_hide_toolbar_create_button", morphe_hide_toolbar_create_button: "morphe_hide_toolbar_notification_button" };
function byPosition(keys) {
  const pos = stagePositions(), idx = new Map(keys.map((k, i) => [k, i]));
  const at = k => pos[k] !== undefined ? pos[k] : null;
  const placed = keys.filter(k => at(k) !== null).sort((a, b) => at(a) - at(b) || idx.get(a) - idx.get(b));
  const rest = placeDependents([placed], keys.filter(k => at(k) === null));
  return keepTogether([...placed, ...rest]);
}
// Related settings sit together in a tab's list (the three Shorts speed settings were apart),
// whatever their parts' places in the preview and whether they have a preview at all: each group lands,
// in this order, where its first member would be. A member without a preview leaves "More settings" for
// its group; a group with no previewed member stays together under "More settings". Members in another
// tab, or that are sub-options, are left where they are. One table for every tab.
const RELATED = [
  // Shorts
  ["shorts_playback_speed_default", "shorts_remember_playback_speed", "shorts_playback_speed_flyout_button"],
  ["shorts_autoplay", "shorts_autoplay_background", "shorts_disable_background_playback"],
  ["hide_shorts_flyout_audio_track", "hide_shorts_flyout_captions", "shorts_download_flyout_button"],
  // Video & audio
  ["playback_speed_default", "custom_speed_menu", "remember_playback_speed_last_selected", "disable_playback_speed_music", "playback_speed_channel_whitelist"],
  ["video_quality_default_wifi", "video_quality_default_mobile", "remember_video_quality_last_selected", "prioritize_video_quality", "advanced_video_quality_menu", "hide_premium_video_quality"],
  ["shorts_quality_default_wifi", "shorts_quality_default_mobile", "remember_shorts_quality_last_selected"],
  ["video_delay", "video_delay_bluetooth_only"],
  // Watch page: Ambient mode first, its fullscreen switch next to it, then Enhanced (which replaces it) with its options
  ["disable_ambient_mode", "bypass_ambient_mode_restrictions", "disable_fullscreen_ambient_mode", "enhanced_ambient_mode"],
  // Behaviour
  ["do_not_remember_loop_video", "loop_count", "loop_count_clear"],
  ["download_force_4k", "download_mode"],
  // Look
  ["theme_color_dark", "theme_color_dark_custom", "theme_color_light", "theme_color_light_custom", "theme_color_change_foreground"],
  ["custom_font_type", "custom_font_file"],
  ["gradient_loading_screen", "splash_screen_style", "splash_screen_duration"],
  ["series_tracker", "series_tracker_completion", "series_tracker_backup"],
  // Feed
  ["hide_view_count", "feed_view_count"],
  ["hide_community_posts", "hide_post_like_dislike_buttons", "hide_post_comment_button", "hide_post_share_button", "hide_post_comments_preview", "post_buttons_layout", "post_image_download", "post_translate"],
  ["hide_filter_bar_in_feed", "hide_filter_bar_in_search", "hide_filter_bar_in_related_videos", "hide_filter_bar_in_history", "hide_filter_bar_in_comments"],
  ["hide_keyword_content_home", "hide_keyword_content_subscriptions", "hide_keyword_content_search", "hide_keyword_content_comments", "hide_keyword_content_posts", "hide_keyword_content_phrases", "hide_keyword_content_about_whole_words", "hide_keyword_content_about"],
  ["hide_aislist_blocklist_home", "hide_aislist_blocklist_search", "hide_aislist_warnlist_home", "hide_aislist_warnlist_search", "aislist_submit_flyout_menu", "hide_aislist_about", "hide_aislist_attribution"],
  ["hide_feed_flyout_menu", "ads_channel_whitelist_flyout_menu", "ask_summarize_flyout_menu", "playback_speed_channel_whitelist_flyout_menu", "feed_download_flyout_button"],
  ["playlist_long_press_drag", "playlist_wide_drag_handles", "playlist_hide_removal_snackbar"],
  // Captions
  ["preferred_caption_language", "secondary_caption_language", "auto_translate_additional_languages"],
];
function relate(list, rest) {
  for (const g of RELATED) {
    const ks = g.map(x => "morphe_" + x).filter(k => !PARENT_OF[k] && (list.includes(k) || rest.includes(k))); if (ks.length < 2) continue;
    const at = Math.min(...ks.map(k => list.indexOf(k)).filter(i => i >= 0)), into = isFinite(at) ? list : rest;
    const where = isFinite(at) ? at : Math.min(...ks.map(k => rest.indexOf(k)));
    ks.forEach(k => [list, rest].forEach(l => { const i = l.indexOf(k); if (i >= 0) l.splice(i, 1); }));
    into.splice(where, 0, ...ks);
  }
}
// settings that belong right after another one wherever their own parts sit
const NEXT_TO = { morphe_custom_speed_menu: "morphe_playback_speed_default" };
function keepTogether(list) {
  for (const [k, after] of Object.entries(NEXT_TO)) {
    const i = list.indexOf(k); if (i < 0 || !list.includes(after)) continue;
    list.splice(i, 1); list.splice(list.indexOf(after) + 1, 0, k);
  }
  return list;
}
// A setting that only matters once another one is set up (Speed step needs a Speed swipe zone) and has
// nothing of its own in the preview goes right after the related settings: after the one that unlocks
// under the same condition and is most alike by name (Overlay timeout after the overlay settings), else
// after the setting it depends on. Not at the top or the bottom of the screen. One rule for every tab,
// the captioned ones and sub-options included.
// lists: the arrays the rows are placed into (changed in place); returns the rows with nothing related.
const condOf = k => String(PREF[k].availability || "") + "|" + (PREF[k].parents || []).map(x => x.key + x.mode).join(",");
const alike = (a, b) => { let n = 0; while (n < a.length && a[n] === b[n]) n++; return n; };
function placeDependents(lists, movable) {
  const rest = [];
  for (const k of movable) {
    const c = condOf(k); let at = null, best = -1;
    if (c !== "|") lists.forEach(l => l.forEach((x, i) => { if (x !== k && condOf(x) === c && alike(x, k) >= best) { best = alike(x, k); at = [l, i]; } }));
    if (!at) { const deps = new Set([...(PREF[k].parents || []).map(x => x.key), ...availKeys(k)]); lists.forEach(l => l.forEach((x, i) => { if (deps.has(x)) at = [l, i]; })); }
    if (at) at[0].splice(at[1] + 1, 0, k); else rest.push(k);
  }
  return rest;
}
// a switch's identity across a redraw: its setting, or its list and name for a list's own toggles (listChoices)
const swKey = x => x.dataset.sw ?? `${x.closest("[data-lst]")?.dataset.lst}|${x.dataset.lch}`;
let lastVis = { sec: null, keys: new Set() };
const pickedFiles = {}; // images chosen with a file picker, kept for this visit only
const KID_TURN_MS = 280; // a sub-settings pill changing its look: as long as its arrow takes to turn (workbench.css)
const foldingKids = new Map(); // sub-option groups still folding away: their old rows, and until when
// peekPar: a parent whose locked sub-settings are shown, locked, after a tap on its lock pill
// (the pill looked like a button and did nothing). Each one says what unlocks it.
let peekKid = null, peekPar = null, lastOpen = new Set(), lastDis = { sec: null, keys: new Set() };
function setPeekKid(v) { return (peekKid = v); } // set from another file
function setPeekPar(v) { return (peekPar = v); } // set from another file
const collapsed = new Set();
// a screen whose settings come from all over (SECTIONS entry with byPlace) lists them under where each one lives
const byPlaceOf = id => !!SECTIONS.find(s => s.id === id)?.byPlace;
function renderList() {
  if (searching) return renderSearch();
  const m = MEMBERS[section];
  const parts = []; // a heading's markup, or a group as an array of its cards' markup (see paintList)
  const isLive = k => m.live.includes(k);
  const wantOpen = new Set();
  const withKids = k => {
    if (k.startsWith("@area:")) return areaCard(+k.slice(6), isLive);
    let out = rowHTML(k, isLive(k));
    const ks = KIDS[k];
    if (ks) {
      const any = ks.some(x => kidVisible(x) || peeking(x));
      if (any && (!collapsed.has(k) || ks.some(peeking))) wantOpen.add(k);
      // parent and its sub-options travel as one unit, so in two columns they stay in the same column
      // a sub-option of a sub-option (Audio time stretching needs Audio pitch controls) sits right under
      // the one it depends on, one step further in
      const deep = x => DIRECT_PARENT[x] && DIRECT_PARENT[x] !== k && ks.includes(DIRECT_PARENT[x]);
      const flat = byPosition(ks).filter(x => !deep(x) && !inlineSwOf(x)), order = []; // (a switch drawn among a list's toggles has no row)
      const put = x => { order.push(x); byPosition(ks.filter(y => deep(y) && DIRECT_PARENT[y] === x)).forEach(put); };
      flat.forEach(put); ks.forEach(x => { if (!order.includes(x) && !inlineSwOf(x)) order.push(x); });
      out = `<div class="unit">${out}<div class="kids ${lastOpen.has(k) ? "open" : ""}" data-kids-of="${k}"><div class="kin${compactWord(k) ? " duo2" : ""}">${order.map(x => { const h = rowHTML(x, isLive(x)); return deep(x) ? h.replace('class="row ', 'class="row deep ') : h; }).join("")}</div></div></div>`;
    }
    return out;
  };
  // Settings Morphe added that have not been reviewed for the editor yet (isNewKey, core.js) are pinned to the top
  // of their screen under "New settings", with their sub-settings, instead of going to the end under "More
  // settings", which holds the reviewed ones without an animation (the New tag is part of the editor
  // for good: whenever Morphe adds settings, they are first on their screen until reviewed).
  const isNewTop = k => isNewKey(k) && !PARENT_OF[k];
  const unreviewed = byPlaceOf(section) ? [] : [...m.live, ...m.misc].filter(isNewTop);
  // (the note says "no preview yet" only while none of them has one: a new setting given its animation stays here
  // until it has been reviewed)
  if (unreviewed.length) parts.push(`<div class="sechead newhead" data-h="new">New settings<span class="nolive">${unreviewed.some(k => m.live.includes(k)) ? "Added by Morphe" : "Added by Morphe, no preview yet"}</span></div>`, shareCards(unreviewed.map(withKids)));
  const notNew = k => !unreviewed.includes(k);
  if (byPlaceOf(section)) {
    // a screen listing settings from all over (byPlace): each group is headed by where its settings live
    const groups = Object.groupBy(m.misc.filter(k => !PARENT_OF[k] || !m.misc.includes(PARENT_OF[k])), k => placeLabel(sectionOf(k)));
    for (const g of Object.keys(groups).sort()) parts.push(`<div class="gtitle" data-h="${esc(g)}">${esc(g)} · <span class="gn">${groups[g].length}</span></div>`, shareCards(groups[g].map(withKids)));
  } else if (section !== "misc") {
    const top = m.live.filter(k => !PARENT_OF[k] && notNew(k));
    // in the clean design a setting whose title can't be converted keeps Morphe's look, at the end
    const ordered0 = byPosition(top), ordered = [...ordered0.filter(k => !cleanBroken(k)), ...ordered0.filter(cleanBroken)];
    const rest = m.misc.filter(k => !PARENT_OF[k] && notNew(k));
    relate(ordered, rest);
    gatherAreas(ordered, rest);
    // settings a screen opens with, whatever their preview (SCREEN_TOP)
    const first = (SCREEN_TOP[section] || []).map(x => "morphe_" + x).filter(x => ordered.includes(x) || rest.includes(x));
    first.forEach(x => [ordered, rest].forEach(a => { const i = a.indexOf(x); if (i >= 0) a.splice(i, 1); }));
    let live = [];
    const lay = LAYOUT[section];
    if (lay) {
      // screens with a lot of related settings get small captions so it is clear what belongs together
      // a caption can take settings without a preview too: they leave "More settings" for it
      const used = new Set(), caps = lay.map(([cap, ks]) => [cap, ks.map(x => "morphe_" + x).filter(x => ordered.includes(x) || rest.includes(x))]);
      caps.forEach(([, inSec]) => inSec.forEach(x => { const i = rest.indexOf(x); if (i >= 0) rest.splice(i, 1); }));
      caps.forEach(([, inSec]) => inSec.forEach(x => used.add(x)));
      // settings not in a caption join the related ones (see placeDependents); only the rest go first
      const left = placeDependents(caps.map(c => c[1]), ordered.filter(x => !used.has(x))).map(withKids);
      for (const [cap, inSec] of caps) {
        const body = inSec.map(withKids);
        if (body.length) live.push(`<div class="subhead" data-h="${esc(cap)}">${esc(cap)}</div>`, ...body);
      }
      live = [...left, ...live];
    } else live = ordered.map(withKids);
    live = [...first.map(withKids), ...live];
    if (live.length) parts.push(shareCards(live));
    if (unreviewed.length && live.length) parts.splice(parts.length - 1, 0, `<div class="sechead" data-h="all">Settings</div>`);
    if (rest.length) { if (ordered.length || unreviewed.length) parts.push(`<div class="sechead" data-h="more">More settings<span class="nolive">No live preview or animation</span></div>`); parts.push(shareCards(rest.map(withKids))); }
  } else {
    // (the screen you are on is not named again: "Miscellaneous › PoToken provider" on Miscellaneous;
    // its own settings lead without a heading, each of its sub-screens is headed by its own name)
    const here = placeLabel(section).split(" › ").pop();
    // (settings Morphe places on no screen go without a heading too: remove "Unplaced · 5")
    // (settings with a story are on this screen too, in Morphe's order: engine+ round 2, Show in-app
    // notification for patch updates and Change share links to youtu.be were given stories and left the list)
    const at = k => CAT.preferences.findIndex(p => p.key === k), mine = [...m.misc, ...m.live].sort((a, b) => at(a) - at(b));
    const groups = Object.groupBy(mine.filter(k => !PARENT_OF[k] && notNew(k)), k => { const sc = PREF[k].screenTitle, sub = PREF[k].subScreenTitle; return !sc ? "" : sc === here ? sub || "" : sc + (sub ? " › " + sub : ""); });
    if (unreviewed.length && groups[""]) parts.push(`<div class="sechead" data-h="all">Settings</div>`); // (after New settings, the screen's own ones)
    for (const g of Object.keys(groups).sort()) parts.push(...(g ? [`<div class="gtitle" data-h="${esc(g)}">${esc(g)} · <span class="gn">${groups[g].length}</span></div>`] : []), shareCards(groups[g].map(withKids)));
  }
  const list = $("list");
  // sub-options that are about to fold away keep their old look (no locks popping in) while they
  // close; the new state is swapped in once they are out of sight
  // (a second render during the fold, e.g. from the selection that follows the toggle, keeps them too)
  const closingOld = new Map(), now0 = performance.now();
  if (lastVis.sec !== section) foldingKids.clear();
  foldingKids.forEach((v, grp) => { if (v.until > now0 && !wantOpen.has(grp)) closingOld.set(grp, v.old); else foldingKids.delete(grp); });
  if (lastVis.sec === section) list.querySelectorAll(".kids.open").forEach(b => { if (!wantOpen.has(b.dataset.kidsOf)) { const old = b.querySelector(".kin").innerHTML, btn = kidBtnHTML(list.querySelector(`[data-row="${b.dataset.kidsOf}"] .kidbtn`)); closingOld.set(b.dataset.kidsOf, old); foldingKids.set(b.dataset.kidsOf, { old, btn, until: now0 + 320 }); } });
  // a lock pill that stays a lock pill through the redraw (its locked sub-settings shown or hidden again by a tap
  // on it) keeps its old look for a frame, so its change eases like the count pill of a parent that is on
  const kidWas = new Map(); if (lastVis.sec === section) list.querySelectorAll("[data-row] .kidbtn.kidoff[data-kidpeek]").forEach(x => kidWas.set(x.dataset.kidpeek, [x.getAttribute("aria-expanded"), getComputedStyle(x).opacity]));
  // switches keep their old position for a frame so the change slides instead of snapping
  const swWas = new Map(); list.querySelectorAll("[data-sw], [data-lch]").forEach(x => swWas.set(swKey(x), [x.getAttribute("aria-checked"), x.dataset.at, x.dataset.tone]));
  // groups caught mid-fold by this render: their new box carries on from the height it had
  const midFold = new Map(); list.querySelectorAll(".kids:not(.open)").forEach(b => { const h = b.getBoundingClientRect().height; if (h > .5 && foldingKids.has(b.dataset.kidsOf)) midFold.set(b.dataset.kidsOf, h); });
  // descriptions that were unfolded stay unfolded through the redraw, without playing the unfold again
  // (one caught mid-unfold, e.g. by the switch tap that selected its card, carries on from its height)
  // a sub-option that folds away inside a group that stays open keeps its old look while it folds:
  // drawn in its new state it showed a lock and its "Needs ..." line, grew, then shrank
  const oldKidRows = new Map(); list.querySelectorAll(".kids .row:not(.hide)").forEach(r => oldKidRows.set(r.dataset.row, r.outerHTML));
  const wasOpen = new Map([...list.querySelectorAll(".row > .txt > .sum.open")].map(e => [e.closest(".row").dataset.row, e.getBoundingClientRect().height]));
  const headsWere = list.dataset.view === section ? shownHeads(list) : null;
  // a locked card that unlocks loses its "Take me there" and its "needs ..." line: the card eases to its new
  // height and the two fade where they were, instead of the card snapping shorter
  const lockedWas = new Map(); if (list.dataset.view === section) list.querySelectorAll(".row.dis[data-row]").forEach(r => { const sd = r.querySelector(":scope > .side"); if (!sd || !r.offsetHeight || sd.offsetParent !== r) return; lockedWas.set(r.dataset.row, { h: r.offsetHeight, side: sd.cloneNode(true), x: sd.offsetLeft, y: sd.offsetTop, w: sd.offsetWidth }); });
  const textsWere = list.dataset.view === section ? rowTexts(list) : null;
  // cards whose lock may come or go keep where their title's words were (titleReflowAll)
  const titlesWere = new Map(); if (list.dataset.view === section) list.querySelectorAll(".row.dis[data-row], .row[data-row]:has(> .txt > .ttl.tfit)").forEach(r => { const w = titleWords(r); if (w) titlesWere.set(r.dataset.row, w); });
  // an info note leaves its group: the cards before and after it stay groups of their own (isNote)
  for (let i = parts.length - 1; i >= 0; i--) {
    const g = parts[i]; if (!Array.isArray(g) || !g.some(c => NOTE_CARD.test(c))) continue;
    const out = []; let run = [];
    for (const c of g) { if (NOTE_CARD.test(c)) { if (run.length) out.push(run); run = []; out.push(c); } else run.push(c); }
    if (run.length) out.push(run);
    parts.splice(i, 1, ...out);
  }
  const fresh = paintList(list, parts, mergeZonePreview); list.dataset.view = section;
  if (textsWere) requestAnimationFrame(() => { if (list.dataset.view === section) swapRowTexts(list, textsWere); });
  const goneNow = listQuiet(() => { fitOpts(fresh); fitLines(list); return hideLocked(list); });
  growTrim(list);
  midFold.forEach((h, grp) => {
    const box = list.querySelector(`[data-kids-of="${grp}"]`), left = (foldingKids.get(grp)?.until ?? 0) - performance.now(); if (!box || left < 30) return;
    box.classList.remove("open");
    box.animate([{ height: h + "px", gridTemplateRows: "1fr" }, { height: "0px", gridTemplateRows: "1fr" }], { duration: left, easing: "cubic-bezier(.2,0,0,1)" });
  });
  list.querySelectorAll("[data-sw], [data-lch]").forEach(x => {
    const was = swWas.get(swKey(x)), now = [x.getAttribute("aria-checked"), x.dataset.at, x.dataset.tone];
    if (!was || was[0] === now[0]) return;
    const put = v => { x.setAttribute("aria-checked", v[0]); if (v[1]) x.dataset.at = v[1]; else delete x.dataset.at; if (v[2]) x.dataset.tone = v[2]; else delete x.dataset.tone; };
    toggleGlide(x, was, now, put); // a switch or the two-way toggle: the thumb glides like every other choice
  });
  closingOld.forEach((old, grp) => {
    // the parent's sub-options pill keeps its count until the fold is over, then turns into the
    // lock pill: switching it at once drew the lock mid-fold. It fades in to its own resting opacity (the
    // lock pill is dimmed): fading to full and dropping to the dim value made it flash
    const fold = foldingKids.get(grp), nb = list.querySelector(`[data-row="${grp}"] .kidbtn`);
    // (a lock pill that stays one never leaves: swapped out and faded in from nothing it flashed;
    // it eases between its two looks below, see kidWas)
    if (fold && fold.btn && nb && nb.outerHTML !== fold.btn && !(nb.matches(".kidoff") && /class="kidbtn kidoff"/.test(fold.btn))) {
      const fresh = nb.outerHTML; nb.outerHTML = fold.btn;
      setTimeout(() => { const cur = list.querySelector(`[data-row="${grp}"] .kidbtn`); if (cur && !list.querySelector(`[data-kids-of="${grp}"]`)?.classList.contains("open")) { cur.outerHTML = fresh; const n = list.querySelector(`[data-row="${grp}"] .kidbtn`); if (n) n.animate([{ opacity: 0 }, { opacity: getComputedStyle(n).opacity }], { duration: 160 }); } }, Math.max(0, fold.until - performance.now()) + 20);
    }
    const kin = list.querySelector(`[data-kids-of="${grp}"] > .kin`); if (!kin) return;
    // (taken clean: a card that stayed through this redraw may still wear an unlock that is playing)
    const now = kin.cloneNode(true); stripUnlock(now); const fresh = now.innerHTML; kin.innerHTML = old; stripUnlock(kin);
    kin.querySelectorAll(".row").forEach(r => r.classList.remove("sel", "attn", "nudge"));
    const left = Math.max(0, (foldingKids.get(grp)?.until ?? now0) - performance.now());
    setTimeout(() => { if (kin.isConnected && !kin.parentElement.classList.contains("open")) kin.innerHTML = fresh; }, left + 20);
  });
  list.querySelectorAll("[data-row] .kidbtn.kidoff[data-kidpeek]").forEach(x => {
    const was = kidWas.get(x.dataset.kidpeek), now = x.getAttribute("aria-expanded"); if (!was || was[0] === now) return;
    // the icon turns through its own transition (old state for one style pass), the pill's strength eases with it
    x.setAttribute("aria-expanded", was[0]); void getComputedStyle(x.querySelector("svg") || x).transform; x.setAttribute("aria-expanded", now);
    x.animate([{ opacity: was[1] }, { opacity: getComputedStyle(x).opacity }], { duration: KID_TURN_MS, easing: "cubic-bezier(.2,0,0,1)" });
  });
  const keepOpen = [...list.querySelectorAll(".row > .txt > .sum")].filter(e => wasOpen.has(e.closest(".row").dataset.row));
  keepOpen.forEach(e => { e.style.transition = "none"; e.style.maxHeight = wasOpen.get(e.closest(".row").dataset.row) + "px"; });
  listQuiet(() => fitSums(fresh, new Set(keepOpen)));
  // the unfold carries on once the redraw and everything after it is done (two frames on), so it
  // doesn't start inside that busy stretch and skip its first frames
  if (keepOpen.length) { void list.offsetHeight; afterBusy(() => keepOpen.forEach(e => { e.style.transition = ""; e.style.maxHeight = ""; })); }
  // animate sub-option groups and rows from their previous state to the new one
  void list.offsetHeight;
  const sameSec = lastVis.sec === section;
  const nowVis = new Set();
  list.querySelectorAll(".kids .row").forEach(r => {
    const k = r.dataset.row, vis = !r.classList.contains("hide"), box = r.closest(".kids"), grp = box.dataset.kidsOf;
    if (vis) nowVis.add(k);
    if (!sameSec) return;
    const was = lastVis.keys.has(k);
    if (was && !vis) {
      // keep it on screen while it folds away, then hide it
      r.classList.remove("hide");
      if (wantOpen.has(grp) && lastOpen.has(grp) && oldKidRows.has(k)) { const t = document.createElement("div"); t.innerHTML = oldKidRows.get(k); const o = t.firstElementChild; o.classList.remove("sel", "attn", "nudge"); stripUnlock(o); r.replaceWith(o); r = o; }
      if (wantOpen.has(grp) && lastOpen.has(grp)) { const an = sizeAnim(r, false); const end = () => { r.classList.add("hide"); r.getAnimations().forEach(a => a.cancel()); }; if (an) an.onfinish = end; else end(); }
      else setTimeout(() => r.classList.add("hide"), 300);
    } else if (!was && vis && lastOpen.has(grp) && wantOpen.has(grp)) sizeAnim(r, true);
  });
  // (a card just drawn takes the open state into the markup it is kept by: the next draw writes it open from the
  // start, and the card is the same one, not drawn new)
  // (card opens hitch): a screen drawn new (another screen, a card opened) had its open sub-options
  // unfold from nothing, 280 ms of the list changing height at every frame while the card grew out of the menu
  // (layout and a repaint of the whole list each frame; Watch page from 1900 to 3600 px). A new screen shows them
  // open at once; only a change on the same screen unfolds them.
  const drawnNow = new Set(fresh), still = [];
  list.querySelectorAll(".kids").forEach(e => {
    const k = e.dataset.kidsOf, on = wantOpen.has(k);
    if (!sameSec && on !== e.classList.contains("open")) { e.style.transition = "none"; still.push(e); }
    e.classList.toggle("open", on);
    const c = cardOf(e); if (c && drawnNow.has(c)) c.__src = c.__src.replace(`<div class="kids ${lastOpen.has(k) ? "open" : ""}" data-kids-of="${k}"`, `<div class="kids ${on ? "open" : ""}" data-kids-of="${k}"`);
  });
  if (still.length) { void list.offsetHeight; still.forEach(e => (e.style.transition = "")); } // (in place before the transition comes back)
  lastOpen = wantOpen; lastVis = { sec: section, keys: nowVis };
  // locked settings that came or went fold in and out like sub-options
  if (lastGone.sec === section) {
    list.querySelectorAll(".row[data-row]").forEach(r => {
      const k = r.dataset.row, box = r.closest(".gunit") || r;
      if (lastGone.keys.has(k) && !goneNow.has(k)) sizeAnim(box, true);
      else if (!lastGone.keys.has(k) && goneNow.has(k)) { box.classList.add("going"); foldAway(box, () => syncGroups(list)); }
    });
    syncGroups(list);
    syncHeads(list, headsWere);
  }
  lastGone = { sec: section, keys: goneNow };
  // rows that just became available on this screen get the unlock animation
  // read from the settings, not the drawn rows: a sub-option folding away keeps its unlocked look
  // while it folds, and read from the DOM it never counted as locked, so it unlocked only once
  const dis = new Set([...list.querySelectorAll(".row[data-row]")].map(r => r.dataset.row).filter(k => PREF[k] && !parentsOk(k)));
  if (lastDis.sec === section) unlockBatch(() => { carryUnlocks(list); lastDis.keys.forEach(k => { if (!dis.has(k)) { const r = list.querySelector(`[data-row="${k}"]`); if (r && !r.dataset.ulk && !r.classList.contains("hide")) unlockFx(r); } }); });
  else unlocking.clear();
  lastDis = { sec: section, keys: dis };
  // (all heights read first, then every card written: read card by card after the last one's writes, each read made the
  // browser lay the whole list out again, 19 times for Settings button unlocking YouTube's entries)
  const morphs = []; lockedWas.forEach((w, k) => { const r = list.querySelector(`.row[data-row="${k}"]:not(.dis)`); if (r) morphs.push([r, w, r.offsetHeight]); });
  morphs.forEach(([r, w, h1]) => unlockMorph(r, w, h1));
  const reflows = []; titlesWere.forEach((w, k) => { const r = list.querySelector(`.row[data-row="${k}"]`); if (r && !r.classList.contains("hide")) reflows.push([r, w]); });
  titleReflowAll(reflows);
  // the classes and styles these steps gave the cards just drawn (a sub-option box open, a locked card hidden, the
  // columns packed) are how those cards are drawn, not a change to them: counted, every card holding sub-options was
  // drawn new again at the next tap (the list flashed when a Swipe gesture was changed). Content they
  // swapped (a closing fold showing its old rows) and anything still moving keeps the card from being kept.
  listNote(listSeen.takeRecords().filter(r => r.type !== "attributes" || !drawnNow.has(cardOf(r.target))));
}
// the unlocking card: height from the locked card's to its own, the old side column fading in place
function unlockMorph(r, w, h1 = r.offsetHeight) {
  if (!h1) return;
  const ghost = w.side; ghost.classList.add("sidefade"); ghost.querySelectorAll("button").forEach(b => { b.disabled = true; b.tabIndex = -1; });
  ghost.style.cssText = `position:absolute;left:${w.x}px;top:${w.y}px;width:${w.w}px;margin:0;pointer-events:none;z-index:3`;
  r.appendChild(ghost);
  ghost.animate([{ opacity: 1, transform: "none" }, { opacity: 0, transform: "scale(.92)" }], { duration: ULK_MS * .45, easing: "ease-out", fill: "forwards" }).onfinish = () => ghost.remove();
  if (Math.abs(h1 - w.h) > 1) r.animate([{ height: w.h + "px", minHeight: "0px", overflow: "hidden" }, { height: h1 + "px", minHeight: "0px", overflow: "hidden" }], { duration: ULK_MS * .6, easing: "cubic-bezier(.4,0,.2,1)" });
}
// "Swipe zone preview" is one column on the right of the left, right and top zone rows, its title
// running vertically, since it previews all three
// A locked setting (its parent is off) isn't listed until the parent is on; one reached by search or
// "Take me there" stays while it is selected, with its lock and the way to unlock it.
let lastGone = { sec: null, keys: new Set() };
// selecting a locked setting (from search) unfolds it; selecting something else folds it away again
function syncLocked(k) {
  const list = $("list"); if (!list || searching) return;
  const before = shownHeads(list); let changed = false;
  list.querySelectorAll(".gunit").forEach(box => {
    const row = box.classList.contains("row") ? box : box.querySelector(":scope > .row"); if (!row) return;
    const want = row.dataset.row === k || !row.classList.contains("dis") || lockedFromAfar(row.dataset.row), out = isOut(box);
    if (want && out) {
      box.getAnimations().forEach(a => a.cancel()); box.classList.remove("gone", "going"); lastGone.keys.delete(row.dataset.row); changed = true;
      syncGroups(list); fitOpts(box); listQuiet(() => fitLines(box)); sizeAnim(box, true);
    } else if (!want && !out) {
      lastGone.keys.add(row.dataset.row); changed = true;
      foldAway(box, () => syncGroups(list));
    }
  });
  if (changed) syncHeads(list, before);
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { rowHTML, overOf, pickedFiles, peekKid, peekPar, lastOpen, setPeekKid, setPeekPar, collapsed, renderList,
  syncLocked };
expose({ rowTitle: () => rowTitle, soleList: () => soleList, lresetHTML: () => lresetHTML, rowHTML: () => rowHTML,
  twinTitled: () => twinTitled, OVER_AWAY: () => OVER_AWAY, subTwins: () => subTwins, subTwinsOf: () => subTwinsOf,
  subTwin: () => subTwin, overRaw: () => overRaw, overOf: () => overOf, shareCards: () => shareCards,
  ttlHTML: () => ttlHTML, posCache: () => posCache, SCREEN_TOP: () => SCREEN_TOP, LAYOUT: () => LAYOUT,
  stagePositions: () => stagePositions, SAME_SLOT: () => SAME_SLOT, byPosition: () => byPosition,
  RELATED: () => RELATED, relate: () => relate, NEXT_TO: () => NEXT_TO, keepTogether: () => keepTogether,
  condOf: () => condOf, alike: () => alike, placeDependents: () => placeDependents, swKey: () => swKey,
  lastVis: () => lastVis, pickedFiles: () => pickedFiles, KID_TURN_MS: () => KID_TURN_MS,
  foldingKids: () => foldingKids, peekKid: () => peekKid, peekPar: () => peekPar, lastOpen: () => lastOpen,
  lastDis: () => lastDis, setPeekKid: () => setPeekKid, setPeekPar: () => setPeekPar, collapsed: () => collapsed,
  byPlaceOf: () => byPlaceOf, renderList: () => renderList, unlockMorph: () => unlockMorph, lastGone: () => lastGone,
  syncLocked: () => syncLocked },
  { rowTitle: v => (rowTitle = v), rowHTML: v => (rowHTML = v), subTwins: v => (subTwins = v),
  subTwinsOf: v => (subTwinsOf = v), shareCards: v => (shareCards = v), ttlHTML: v => (ttlHTML = v),
  posCache: v => (posCache = v), stagePositions: v => (stagePositions = v), byPosition: v => (byPosition = v),
  relate: v => (relate = v), keepTogether: v => (keepTogether = v), placeDependents: v => (placeDependents = v),
  lastVis: v => (lastVis = v), peekKid: v => (peekKid = v), peekPar: v => (peekPar = v), lastOpen: v => (lastOpen = v),
  lastDis: v => (lastDis = v), setPeekKid: v => (setPeekKid = v), setPeekPar: v => (setPeekPar = v),
  renderList: v => (renderList = v), unlockMorph: v => (unlockMorph = v), lastGone: v => (lastGone = v),
  syncLocked: v => (syncLocked = v) });
