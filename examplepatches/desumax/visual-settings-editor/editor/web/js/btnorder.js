"use strict";
// Navigation buttons order and Toolbar buttons order (Morphe's NavigationButtonsOrderPreference): the buttons of the
// navigation bar or the toolbar, each with its id as Morphe saves it, its label, its icon and the setting that shows
// or hides it. The setting holds the ids joined by commas; empty keeps YouTube's order. Morphe lists the buttons it
// has seen in the bar; the preview has seen every button it draws. In the app, the list Morphe saved of the buttons
// it saw (…_discovered, JSON of id and label) is used when it can be read, so the ids are the phone's own.
import "./parts.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";
import { state, mergedOn, V } from "./core.js";
import { PARTS } from "./parts.js";

const SWAP_KEY = "morphe_swap_create_with_notifications_button", YOU_KEY = "morphe_move_you_button_to_toolbar";
// (Move You button to toolbar, Morphe 2.8: You is a button of the toolbar instead, NavigationBarPatch.modifyToolbarButtons)
const YOU = ["FElibrary", "You", "you", "morphe_hide_you_button"];
const LAYOUT_KEY = "morphe_player_buttons_layout", ROW_LINE = "|";
// [id, label, icon, setting]: in the order the preview draws them (setting null: always there).
// swap: Swap Create with Notifications, as the settings have it or as a story sees it (barNow, stories/kit-more.js)
const BTNS = {
  morphe_navigation_buttons_order: (swap = V(SWAP_KEY), you = V(YOU_KEY)) => [
    ["FEwhat_to_watch", "Home", "home", "morphe_hide_home_button"],
    ["FEshorts", "Shorts", "shorts", "morphe_hide_shorts_button"],
    swap ? ["FEactivity", "Notifications", "bell", "morphe_hide_notifications_button"] : ["FEuploads", "Create", "plus", "morphe_hide_create_button"],
    ["FEsubscriptions", "Subscriptions", "subs", "morphe_hide_subscriptions_button"],
    // (Morphe's own, in the order it adds them: NavigationBarPatch.getPivotBarRendererList, then HistoryNavigation)
    ["morphe_watch_later", "Watch later", "clock", "morphe_show_watch_later_button"],
    ["morphe_downloads", "Downloads", "dl", "morphe_show_downloads_button"],
    ["morphe_history", "History", "history", "morphe_show_history_button"],
    ["morphe_search", "Search", "search", "morphe_show_search_button"],
    ["morphe_settings", "Settings", "gear", "morphe_show_settings_button"],
    ...(V("morphe_series_tracker") ? [["morphe_series_tracker", "Series", "plist", "morphe_series_tracker_show_navigation_button"]] : []),
    ...(you ? [] : [YOU]),
  ],
  // the toolbar's ids: a button's browse id, or its icon's name when it has none (getToolbarButtonId); Cast is a
  // menu item, not one of these buttons, and keeps its place
  morphe_toolbar_buttons_order: (swap = V(SWAP_KEY), you = V(YOU_KEY)) => [
    ["MESSAGE_BUBBLE_OVERLAP", "Chat", "chat", "morphe_hide_toolbar_chat_button"],
    swap ? ["CREATION_ENTRY", "Create", "plus", "morphe_hide_toolbar_create_button"] : ["FEactivity", "Notifications", "bell", "morphe_hide_toolbar_notification_button"],
    ["SEARCH_CAIRO", "Search", "search", "morphe_hide_toolbar_search_button"],
    ["SETTINGS_CAIRO", "Settings", "gear", "morphe_show_toolbar_settings_button"],
    ...(you ? [YOU] : []),
  ],
  // Button positions (PlayerButtonsLayout, Morphe 2.9): Morphe's buttons of the player in PlayerButton's own order; the
  // "|" is where the bottom row begins. A 5th item: the setting that must be on too
  morphe_player_buttons_layout: () => [
    ["DEARROW_VOTE", "DeArrow", "arrow", "morphe_dearrow_vote_button"],
    ["SPONSOR_BLOCK_CREATE_SEGMENT", "SponsorBlock", "sblogo", "morphe_sb_player_button", "morphe_sb_enabled"],
    ["SLEEP_TIMER", "Sleep timer", "moonz", "morphe_sleep_timer_button"],
    ["SERIES_TRACKER", "Series Tracker", "list", "morphe_series_tracker_show_button", "morphe_series_tracker"],
    ["SAVE_TO_WATCH_LATER", "Save to Watch later", "clock", "morphe_save_to_watch_later_button"],
    ["RELOAD_VIDEO", "Reload video", "reload", "morphe_reload_video_button"],
    ["PLAYLIST_PANEL", "Playlist", "plist", "morphe_playlist_panel_button"],
    ["PLAY_ALL", "Play all", "queue", "morphe_play_all_button"],
    ["PICTURE_IN_PICTURE", "Picture-in-picture", "pip", "morphe_pip_button_overlay"],
    ["LOOP_VIDEO", "Loop video", "loop", "morphe_loop_video_button"],
    ["EXTERNAL_DOWNLOAD", "Download", "dl", "morphe_external_downloader_overlay_button"],
    [ROW_LINE, "Bottom of the player", null, null],
    ["AUTOPLAY", "Autoplay", "toggle", "morphe_autoplay_control"],
    ["COPY_VIDEO_LINK", "Copy video link", "link", "morphe_copy_video_link_button"],
    ["FULLSCREEN_VIDEO_SCALE", "Video scale", "crop", "morphe_fullscreen_video_scale_button"],
    ["FULLSCREEN_VIDEO_ALIGNMENT", "Video alignment", "layout", "morphe_fullscreen_video_alignment_button"],
    ["GHOST_PLAY", "Ghost mode", "ghost", "morphe_ghost_play_player_button", "morphe_ghost_play_enabled"],
    ["MUTE_VIDEO", "Mute video", "vol", "morphe_mute_video_button"],
    ["NICONICO_COMMENTS", "Niconico comments", "comment", "morphe_niconico_comments"],
    ["PLAYBACK_SPEED", "Playback speed", "speed", "morphe_playback_speed_dialog_button"],
    ["REPLAY_VIDEO", "Replay slower", "restart", "morphe_replay_video_button"],
    ["VIDEO_BOOKMARKS_LIBRARY", "All bookmarks", "vbooklib", "morphe_video_bookmarks_library_button"],
    ["VIDEO_BOOKMARK", "Bookmark", "vbookmark", "morphe_video_bookmarks_button"],
    ["VIDEO_DELAY", "Video delay", "timer", "morphe_video_delay_button_overlay"],
    ["VIDEO_QUALITY", "Video quality", "tune", "morphe_video_quality_dialog_button"],
    ["VOICE_OVER_TRANSLATION", "Voice over", "translate", "morphe_vot_enabled"],
  ],
};
// The parts of the bar the order can't move, as icons in the order the bar draws them (scenes/nav.js): in the toolbar
// the Cast button (a menu item), the Companion button Morphe adds after it (addToolbarCompanionButton) and the Ghost mode
// toggle (GhostPlayToolbarButton, an added view); only the guide's ButtonRenderers are sorted (getToolbarButtonOrder)
const FIXED = {
  morphe_navigation_buttons_order: () => [],
  morphe_toolbar_buttons_order: () => [
    ...["cast", "phone"].map(n => [n, !state["morphe_" + PARTS.toolbar[n]]]),
    ["ghost", !!(state.morphe_ghost_play_toolbar_button && state.morphe_ghost_play_enabled)]].filter(x => x[1]).map(x => x[0]),
};
const fixedParts = k => (FIXED[k] ? FIXED[k]() : []);
const ORDER_KEYS = new Set(Object.keys(BTNS));
const ADDS = /^morphe_(series_tracker_)?show_/; // a setting that adds a button (the others hide one)
const isShown = (s, get = V) => { if (!s) return true; const v = !!get(s) || mergedOn(s, get); return ADDS.test(s) ? v : !v; }; // (mergedOn: Morphe 2.9 has the Settings buttons as lists)
// (Button positions is saved as its two rows, A,B|C,D: the "|" is read and written as one of its items)
const savedOrder = (k, get = V) => String(get(k) || "").replace(ROW_LINE, `,${ROW_LINE},`).split(",").filter(Boolean);
const orderValue = ids => ids.join(",").replace(/,?\|,?/, ROW_LINE);
// The two rows as PlayerButtonsLayout.parse reads them: the saved ones, each button not in them put into its default row
// after the last default button of that row that comes before it
function playerLayout(get = V) {
  const all = BTNS[LAYOUT_KEY](), at = id => all.findIndex(b => b[0] === id), mid = at(ROW_LINE), saved = savedOrder(LAYOUT_KEY, get);
  if (!saved.includes(ROW_LINE)) return all;
  const cut = saved.indexOf(ROW_LINE), known = ids => [...new Set(ids)].filter(id => id !== ROW_LINE && at(id) >= 0);
  const rows = [known(saved.slice(0, cut))]; rows.push(known(saved.slice(cut + 1)).filter(id => !rows[0].includes(id)));
  all.forEach(([id], i) => {
    if (i === mid || rows.some(r => r.includes(id))) return;
    const row = rows[i < mid ? 0 : 1]; let to = 0;
    row.forEach((x, n) => { if (at(x) < mid === i < mid && at(x) < i) to = n + 1; });
    row.splice(to, 0, id);
  });
  return [...rows[0], ROW_LINE, ...rows[1]].map(id => all[at(id)]);
}
const layoutList = get => playerLayout(get).map(([id, label, icon, s, also]) => ({ id, label, icon, line: id === ROW_LINE, shown: id === ROW_LINE || !!state[s] && (!also || !!state[also]) }));
// (from here to orderList, the setting's row and dialog: your settings, also while the preview shows Original)
// every button of the list: the preview's own, or the ones the app saved it saw (with the preview's icon when known)
function buttonsOf(k) {
  const saved = x => state[x], own = BTNS[k](state[SWAP_KEY], state[YOU_KEY]);
  let seen = null;
  // (…_discovered has no row of its own: the app hands its value over beside the order's, WebEditorDialog)
  try { const d = k.replace(/_order$/, "_discovered"), raw = state[d]; if (raw) seen = JSON.parse(raw); } catch (e) { seen = null; }
  if (!Array.isArray(seen) || !seen.length) return own.map(([id, label, icon, s]) => ({ id, label, icon, shown: isShown(s, saved) }));
  return seen.filter(b => b && b.id).map(b => { const o = own.find(x => x[0] === b.id); return { id: b.id, label: b.label || b.id, icon: o ? o[2] : null, shown: o ? isShown(o[3], saved) : true }; });
}
// what the setting's row draws of it: the buttons shown (Button positions with none on: words in their place)
const orderRow = k => { const on = orderList(k).filter(b => b.shown); return on.every(b => b.line) ? [{ words: "No buttons on" }] : on; };
// The list with no saved order: the buttons shown, then the others (what Reset gives back)
const defaultOrderList = k => { if (k === LAYOUT_KEY) return layoutList(() => ""); const all = buttonsOf(k); return [...all.filter(b => b.shown), ...all.filter(b => !b.shown)]; };
// The dialog's list (onClick): the saved order, or the order of the buttons shown, then the others as seen
function orderList(k) {
  if (k === LAYOUT_KEY) return layoutList(x => state[x]);
  const all = buttonsOf(k), byId = new Map(all.map(b => [b.id, b])), out = [];
  const own = savedOrder(k, x => state[x]), first = own.length ? own : all.filter(b => b.shown).map(b => b.id);
  first.forEach(id => { if (byId.has(id) && !out.includes(byId.get(id))) out.push(byId.get(id)); });
  all.forEach(b => { if (!out.includes(b)) out.push(b); });
  return out;
}
// The bar drawn in that order. Navigation bar (getPivotBarRendererList): the buttons in the order setting are sorted
// within the places they take, the others stay where they are. Toolbar (getToolbarButtonOrder): the buttons in the
// order setting come first, in its order, then the others as they were.
// parts: [[id, html]] in the drawn order
function inOrder(k, parts) {
  const order = savedOrder(k); if (!order.length) return parts.map(p => p[1]);
  const rank = id => order.indexOf(id);
  if (k === "morphe_toolbar_buttons_order") return [...parts.filter(p => rank(p[0]) >= 0).sort((a, b) => rank(a[0]) - rank(b[0])), ...parts.filter(p => rank(p[0]) < 0)].map(p => p[1]);
  const places = parts.map((p, i) => rank(p[0]) >= 0 ? i : -1).filter(i => i >= 0), moved = places.map(i => parts[i]).sort((a, b) => rank(a[0]) - rank(b[0])), out = parts.slice();
  places.forEach((i, n) => { out[i] = moved[n]; });
  return out.map(p => p[1]);
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { SWAP_KEY, LAYOUT_KEY, BTNS, fixedParts, ORDER_KEYS, ADDS, isShown, orderValue, playerLayout, orderRow,
  defaultOrderList, orderList, inOrder };
expose({ SWAP_KEY: () => SWAP_KEY, YOU_KEY: () => YOU_KEY, YOU: () => YOU, LAYOUT_KEY: () => LAYOUT_KEY,
  ROW_LINE: () => ROW_LINE, BTNS: () => BTNS, FIXED: () => FIXED, fixedParts: () => fixedParts,
  ORDER_KEYS: () => ORDER_KEYS, ADDS: () => ADDS, isShown: () => isShown, savedOrder: () => savedOrder,
  orderValue: () => orderValue, playerLayout: () => playerLayout, layoutList: () => layoutList,
  buttonsOf: () => buttonsOf, orderRow: () => orderRow, defaultOrderList: () => defaultOrderList,
  orderList: () => orderList, inOrder: () => inOrder },
  { playerLayout: v => (playerLayout = v), buttonsOf: v => (buttonsOf = v), orderList: v => (orderList = v),
  inOrder: v => (inOrder = v) });
