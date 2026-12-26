"use strict";
// Navigation buttons order and Toolbar buttons order (Morphe's NavigationButtonsOrderPreference): the buttons of the
// navigation bar or the toolbar, each with its id as Morphe saves it, its label, its icon and the setting that shows
// or hides it. The setting holds the ids joined by commas; empty keeps YouTube's order. Morphe lists the buttons it
// has seen in the bar; the preview has seen every button it draws. In the app, the list Morphe saved of the buttons
// it saw (…_discovered, JSON of id and label) is used when it can be read, so the ids are the phone's own.
import "./core.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";
import { state, V } from "./core.js";

const SWAP_KEY = "morphe_swap_create_with_notifications_button", YOU_KEY = "morphe_move_you_button_to_toolbar";
// (Move You button to toolbar, Morphe 2.8: You is a button of the toolbar instead, NavigationBarPatch.modifyToolbarButtons)
const YOU = ["FElibrary", "You", "you", "morphe_hide_you_button"];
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
};
// The parts of the bar the order can't move, as icons in the order the bar draws them (scenes/nav.js): in the toolbar
// the Cast button (a menu item), the Companion button Morphe adds after it (addToolbarCompanionButton) and the Ghost mode
// toggle (GhostPlayToolbarButton, an added view); only the guide's ButtonRenderers are sorted (getToolbarButtonOrder)
const FIXED = {
  morphe_navigation_buttons_order: () => [],
  morphe_toolbar_buttons_order: () => [
    ["cast", !state.morphe_hide_toolbar_cast_button], ["phone", !state.morphe_hide_toolbar_companion_button],
    ["ghost", !!(state.morphe_ghost_play_toolbar_button && state.morphe_ghost_play_enabled)]].filter(x => x[1]).map(x => x[0]),
};
const fixedParts = k => (FIXED[k] ? FIXED[k]() : []);
const ORDER_KEYS = new Set(Object.keys(BTNS));
const ADDS = /^morphe_(series_tracker_)?show_/; // a setting that adds a button (the others hide one)
const isShown = (s, get = V) => !s || (ADDS.test(s) ? !!get(s) : !get(s));
const savedOrder = (k, get = V) => String(get(k) || "").split(",").filter(Boolean);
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
// The list with no saved order: the buttons shown, then the others (what Reset gives back)
const defaultOrderList = k => { const all = buttonsOf(k); return [...all.filter(b => b.shown), ...all.filter(b => !b.shown)]; };
// The dialog's list (onClick): the saved order, or the order of the buttons shown, then the others as seen
function orderList(k) {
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
export { SWAP_KEY, BTNS, fixedParts, ORDER_KEYS, ADDS, isShown, defaultOrderList, orderList, inOrder };
expose({ SWAP_KEY: () => SWAP_KEY, YOU_KEY: () => YOU_KEY, YOU: () => YOU, BTNS: () => BTNS, FIXED: () => FIXED,
  fixedParts: () => fixedParts, ORDER_KEYS: () => ORDER_KEYS, ADDS: () => ADDS, isShown: () => isShown,
  savedOrder: () => savedOrder, buttonsOf: () => buttonsOf, defaultOrderList: () => defaultOrderList,
  orderList: () => orderList, inOrder: () => inOrder },
  { buttonsOf: v => (buttonsOf = v), orderList: v => (orderList = v), inOrder: v => (inOrder = v) });
