"use strict";
// Snackbar, proxies, flashes, scrolling the preview to an element, and the selection ring.
import "./list-captions.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";
import { $, stageSel } from "./dom.js";
import { cssNum } from "./motion.js";
import { A, newSince, hintOk, PREF, selected, setSelected, state, ghosts, clock } from "./core.js";
import { AWAY, SCN, moveEase } from "./stories/kit.js";
import { availOk } from "./stories/version.js";
import { stopScenario } from "./stories/section-order.js";
import { DEMOS } from "./demos/gestures.js";
import { PARENT_OF } from "./stories/members.js";
import { availKeys } from "./list-needs.js";
import { isNote } from "./list-dialogs.js";
import { syncLocked } from "./list-render.js";
import { GLIDE_REDUCED } from "./list-glide.js";
import { renderInspector } from "./list-search.js";
import { progScrollUntil, setProgScrollUntil } from "./list-changes.js";
import { fT, unghost } from "./select.js";
import { pressWait, cancelPress } from "./press.js";

// ------------------------------------------------------------------ interactions
let snackTimer = null, undoFn = null;
function snack(msg, undo) {
  $("snackMsg").innerHTML = msg; undoFn = undo || null; $("snackUndo").hidden = !undo;
  $("snack").classList.add("show"); clearTimeout(snackTimer);
  snackTimer = setTimeout(() => $("snack").classList.remove("show"), 3200);
}
// A setting or a value this editor has no preview for yet (Morphe added it after the editor was written: a new
// key the catalogue doesn't know, or a new value of a list, STALE_VALUES): picking or pressing it says so in a
// large toast on the preview instead of lighting up the preview as if something changed (Feed card
// layout's two new choices only flashed the whole preview)
const UNSUPPORTED_TEXT = "Preview unsupported yet";
// no preview for it yet: a row the catalogue does not know (the app's own), a list value no story knows, or a
// setting or value Morphe added since the previews were reviewed (newSince, core.js)
// (a new setting that has been given its own animation or demo is drawn: no toast for it)
// Settings with nothing to draw, by Max's setting types (Dec 9): list pickers (they only pick in a menu) and settings
// with no visible effect (About notes, buttons that open one of Morphe's screens, a key, a provider). Pressing one shows
// no "preview not supported yet" message: there is nothing for the preview to show (Dec 11, Max: All bookmarks
// "spawns a 'preview unsupported yet' on the live preview when it's not applicable here")
const NO_PREVIEW = new Set(["morphe_about", "morphe_caption_appearance_editor", "morphe_caption_known_audio_languages", "morphe_caption_language_order",
  "morphe_caption_translation_menu", "morphe_caption_reset_cc", "morphe_captions_about_$section", "morphe_discord_rpc_about", "morphe_discord_rpc_account",
  "morphe_niconico_comments_translate_deepl_api_key", "morphe_niconico_comments_translate_provider", "morphe_playlist_cleanup_open",
  "morphe_unwatched_videos_about", "morphe_video_bookmarks_library", "morphe_daily_video_limit_screen", "morphe_settings_ai_search_type",
  "morphe_music_playlists_select", "morphe_dearrow_anonymize", "morphe_microg_remote_auth", "morphe_microg_stream_spoofing", "morphe_auto_export", "morphe_debug_render_next", "morphe_disable_litho_thread_limit",
  "morphe_force_rendernext", "morphe_theme_colors"]); // (another renderer for the same picture; a row that opens the colour choices)
function unsupported(k, v = state[k]) {
  const p = PREF[k];
  if (!p || NO_PREVIEW.has(k)) return false;
  if (p.live || !p.type) return !!p.type; // Native actions open their own UI.
  if (!hintOk(k, v)) return true;
  return newSince().unreviewed.has(k) && !SCN[k] && !DEMOS[k] && !A[k] && !isNote(k);
}
let toastTimer = null;
function previewToast(msg = UNSUPPORTED_TEXT) {
  // (only where there is a live preview to speak about, never beside a pop-up: Miscellaneous has none and said it in
  // a message over Auto-export settings' own question)
  const box = document.querySelector(".stagebox"); if (!box || !box.offsetHeight || document.querySelector("#dlg.open")) return;
  // (over the outline layer, in the middle of the preview's frame)
  const host = box.parentElement; let t = host.querySelector(":scope > .pvtoast");
  if (!t) { t = document.createElement("div"); t.className = "pvtoast"; t.setAttribute("role", "status"); host.append(t); }
  t.style.left = box.offsetLeft + box.offsetWidth / 2 + "px"; t.style.top = box.offsetTop + box.offsetHeight / 2 + "px";
  t.textContent = msg; t.classList.remove("show"); void t.offsetWidth; t.classList.add("show");
  clearTimeout(toastTimer); toastTimer = setTimeout(() => t.classList.remove("show"), 2200);
}
// the toast is about the setting or value just picked: picking one the preview does draw (another pill, another
// setting) fades it out at once instead of leaving it over that one's picture (Auto captions
// visibility, Default to any other pill kept "Preview unsupported yet" over the animation)
function previewToastOff() {
  const t = document.querySelector(".stick > .pvtoast"); clearTimeout(toastTimer);
  if (t) t.classList.remove("show");
}
$("canvas").addEventListener("click", () => stopScenario());
$("snackUndo").onclick = () => { if (undoFn) undoFn(); undoFn = null; $("snack").classList.remove("show"); };

// A setting that has no element of its own in the preview (it changes how something behaves) points
// at the element that does the behaviour: its parent's element (Playback speed button for "Tap to
// cycle speeds"), or a named one (the seekbar for the seekbar colour and thumb settings).
const PROXY_K = { morphe_seekbar_custom_color: "morphe_hide_seekbar" };
// Where a setting without a part of its own acts in the preview, so selecting it (or picking one of its
// options) scrolls the preview there first (scrolled down on the video page, "Video action bar
// layout" and "Like and Subscribe glow" left the action bar out of view). Its proxy part when it has one.
const FOCUS_K = { morphe_video_action_bar_layout: '[data-k="morphe_hide_action_bar"]', morphe_disable_like_subscribe_glow: '[data-k="morphe_hide_action_bar"]' };
// ...and the ones whose screen goes all the way back to its top instead, so the part is seen with the video,
// title and channel above it, as when the page opens (centring the action bar was not enough)
const FOCUS_TOP = new Set(["morphe_video_action_bar_layout", "morphe_disable_like_subscribe_glow"]);
function scrollStageTop() {
  let moved = false;
  document.querySelectorAll("#stage *").forEach(b => { if (b.scrollTop > 0 && /auto|scroll/.test(getComputedStyle(b).overflowY)) { b.scrollTo({ top: 0, behavior: "smooth" }); moved = true; } });
  return moved;
}
function focusEls(k) {
  const pr = proxyEls(k); if (pr.length) return pr;
  return FOCUS_K[k] ? [...document.querySelectorAll(`#stage ${FOCUS_K[k]}`)].filter(e => e.getClientRects().length) : [];
}
const coversStage = e => { const s = $("stage").getBoundingClientRect(), r = e.getBoundingClientRect(); return r.width * r.height > s.width * Math.min(s.height, 420) * .8; };
function proxyEls(k) {
  const q = x => [...document.querySelectorAll(stageSel(x))].filter(e => e.getClientRects().length && (!e.classList.contains("off") || e.classList.contains("ghost")));
  if (q(k).length || AWAY.has(k)) return [];
  // data-proxy="<key>": a part that flashes for a setting without being its selectable part, so the
  // setting and the ones under it all flash it the same way (the seekbar thumb's ring:
  // "Custom seekbar thumb" must flash as "Thumb image" does)
  const qp = x => [...document.querySelectorAll(`#stage [data-proxy~="${x}"]`)].filter(e => e.getClientRects().length);
  if (qp(k).length) return qp(k);
  const seen = new Set();
  for (let p = PROXY_K[k] || PARENT_OF[k]; p && !seen.has(p); p = PROXY_K[p] || PARENT_OF[p]) { seen.add(p); const e = q(p).length ? q(p) : qp(p); if (e.length) return e; }
  return [];
}
// Any interaction with a card (tap, hold, its toggle or options, or its element in the preview)
// selects it, and a selected card always shows its whole description.
// Selecting by tapping a card's control (a switch, a value pill) ends the running comparison too: it used
// to set the selection before select() ran, so select() saw no change and the last setting's comparison
// kept playing (it happened only when the new setting was picked through its control)
function touchSel(k) { if (selected === k) return; stopScenario(); if (ghosts.has(selected)) unghost(selected); setSelected(k); highlight(k, false); renderInspector(); }
// Descriptions show two lines; a longer one is cut (with a fade) and unfolds when its setting is
// selected, folding back when another one is. Every card keeps the same size whatever its state.
// An unfold starts two frames later, after the work that selected the card (a redraw, the preview,
// the demo) is done, so it never begins in a busy frame and stutters.
const afterBusy = fn => requestAnimationFrame(() => requestAnimationFrame(fn));
function unfold(el) { afterBusy(() => { if (el.isConnected && el.classList.contains("long") && el.closest(".row.sel")) el.classList.add("open"); }); }
function fitSums(root = $("list"), keep = new Set()) {
  // every description measured first, then marked: one layout for the list, not one per row (performance)
  const els = (Array.isArray(root) ? root : [root]).flatMap(r => [...r.querySelectorAll(":scope > .txt > .sum:not(.need), .row > .txt > .sum:not(.need)")]); // one box, or the cards just drawn
  const sizes = els.map(el => [parseFloat(getComputedStyle(el).lineHeight) || 17.5, el.scrollHeight]);
  els.forEach((el, i) => {
    const [lh, full] = sizes[i];
    el.classList.toggle("long", full > lh * 2 + 3); // (how far it unfolds is CSS's: .sum.open, max-content)
    const want = el.classList.contains("long") && !!el.closest(".row.sel");
    if (!want) el.classList.remove("open"); else if (keep.has(el)) el.classList.add("open"); else if (!el.classList.contains("open")) unfold(el);
  });
}
function highlight(k, flash = true, reveal = false) {
  document.querySelectorAll(".sel").forEach(e => e.classList.remove("sel", "selx")); wakeRings(); syncLocked(k);
  document.querySelectorAll(`[data-k="${k}"], [data-row="${k}"], [data-also~="${k}"]`).forEach(e => e.classList.add("sel"));
  document.querySelectorAll("#list .sum.open").forEach(e => { if (!e.closest(".row.sel")) e.classList.remove("open"); }); document.querySelectorAll(`#list [data-row="${k}"] > .txt > .sum.long:not(.open)`).forEach(unfold);
  const els = [...document.querySelectorAll(stageSel(k))];
  // a parent's part that covers the whole preview (the flying comments layer) doesn't flash for the settings
  // under it: the whole preview lit up for every one of them, saying nothing (Niconico comments)
  const proxy = els.length ? [] : proxyEls(k).filter(e => !coversStage(e));
  const finish = () => { els.forEach(e => {
    fitOutline(e);
    // big components (bars, shelves) only glow: scaling them up looked like the whole preview jumping
    if (flash) flashStage(e);
  }); if (flash) proxy.forEach(e => flashStage(e)); };
  const finish0 = finish;
  const finishAll = () => { finish0(); lastFlash = { k, t: Date.now() }; if (parentFlashFor === k) flashParents(k); };
  if (!reveal || skipReveal) { skipReveal = false; return finishAll(); }
  // wait until a growing (ghost-revealed or restored) element has its full size, then scroll to it
  const liveEls = () => [...document.querySelectorAll(stageSel(k))];
  // a setting with no part of its own still scrolls to where it acts (focusEls), without an outline of its own
  const go = () => { if (selected !== k) return; const live = liveEls(); els.splice(0, els.length, ...live); fT(finishAll, (!live.length && FOCUS_TOP.has(k) ? scrollStageTop() : revealInStage(live.length ? live : focusEls(k))) ? 340 : 0); };
  fT(() => {
    if (selected !== k) return;
    const growing = liveEls().flatMap(e => e.getAnimations()).filter(a => a.playState === "running" && isFinite(a.effect?.getComputedTiming().endTime) && a.effect?.getComputedTiming().fill !== "forwards");
    if (growing.length) { const run = clock.run("focus"); Promise.all(growing.map(a => a.finished.catch(() => {}))).then(() => { if (clock.alive("focus", run)) go(); }); } else go();
  }, 60);
}
let skipReveal = false;
function setSkipReveal(v) { return (skipReveal = v); } // set from another file
// One flash look for everything: the selected element, and the parent settings it depends on,
// in the preview and in the list, all start on the same frame with the same pulse (FLASH_MS each).
const FLASH_MS = cssNum("--flash-ms"); // (base.css: the CSS animations take the same)
let lastFlash = { k: null, t: 0 }, parentFlashFor = null, quietFlashUntil = 0;
function setQuietFlashUntil(v) { return (quietFlashUntil = v); } // set from another file
function setParentFlashFor(v) { return (parentFlashFor = v); } // set from another file
function flashStage(e, times = 1) {
  if (times === 1 && Date.now() < quietFlashUntil) return;
  if (e.classList.contains("fgbm7")) return; // (its own motion shows the change; the glow would cover it)
  // a part that is folded away (hidden by its setting, drawn at no size) has nothing to light up: its glow showed
  // around the part next to it (on the Explore menu the previous item flashed, not the one changed)
  const q = e.getBoundingClientRect(); if (q.width < 2 || q.height < 2 || e.classList.contains("leaving")) return;
  if (!e.matches(".sel, .ghost")) fitRing(e);
  const big = e.offsetWidth > $("stage").clientWidth * .5 || e.offsetHeight > 80; // big components only glow
  clearTimeout(e._flashT); e.classList.remove("flash", "flat", "twice"); void e.offsetWidth;
  if (!big) popOrigin(e);
  e._flashN = (e._flashN || 0) + 1;
  e.classList.add("flash"); e.classList.toggle("flat", big); e.classList.toggle("twice", times > 1); wakeRings();
  e._flashT = setTimeout(() => { e.classList.remove("flash", "flat", "twice"); wakeRings(); }, FLASH_MS * times + 40);
}
function flashRow(el) { clearTimeout(el._attnT); el.classList.remove("attn"); void el.offsetWidth; el.classList.add("attn"); el._attnT = setTimeout(() => el.classList.remove("attn"), FLASH_MS * 2 + 40); }
// The setting and its element(s) flash together: used when arriving at a setting (search, "Take me there").
function flashTarget(k) {
  document.querySelectorAll(stageSel(k)).forEach(e => flashStage(e, 2));
  document.querySelectorAll(`[data-row="${k}"]`).forEach(el => { if (el.offsetParent) flashRow(el); });
}
// Only the parents that actually block k: "Hide snackbar" is already off, so it does not flash
// when "Custom snackbar" is the one to switch on.
function blockingParents(k) {
  const p = PREF[k], out = [];
  const any = p.parents.filter(x => x.mode === "any");
  for (const x of p.parents) if (x.mode !== "any" && (x.mode === "not" ? !!state[x.key] : !state[x.key])) out.push(x.key);
  if (any.length && !any.some(x => !!state[x.key])) out.push(...any.map(x => x.key));
  if (!availOk(k)) out.push(...(p.availabilityParents || []), ...availKeys(k));
  return [...new Set(out)];
}
function flashParents(k) {
  parentFlashFor = null;
  flashTarget(k);
  for (const key of blockingParents(k)) {
    document.querySelectorAll(stageSel(key)).forEach(e => flashStage(e, 2));
    document.querySelectorAll(`[data-row="${key}"]`).forEach(flashRow);
  }
}
// Scrollable boxes inside the preview (feeds, action bars, chip rows) scroll so the selected
// element is centred before it flashes. Works for overflow:hidden strips too.
function scrollBoxes(el) {
  const out = [], stage = $("stage");
  for (let p = el.parentElement; p && p !== stage; p = p.parentElement) {
    const cs = getComputedStyle(p);
    // a sideways strip stays sideways even while a flashing (slightly scaled up) child makes it a
    // few pixels taller than its box; reading it as a vertical scroller sent the selection off screen
    // only real scrollers move: a clipped screen (overflow hidden) never scrolls, or selecting a part at
    // its edge (the fullscreen action bar) shifted the whole preview up
    const sx = !p.classList.contains("inner-scroll") && p.scrollWidth > p.clientWidth + 1 && /auto|scroll/.test(cs.overflowX);
    const sy = p.scrollHeight > p.clientHeight + (sx ? 12 : 1) && /auto|scroll/.test(cs.overflowY);
    if (sx || sy) out.push([p, sx, sy]);
  }
  return out;
}
function frameFor(el, box) {
  const lim = box.clientHeight * .9; let best = el;
  for (let q = el.parentElement; q && q !== box; q = q.parentElement) { const h = q.getBoundingClientRect().height; if (h > lim) break; if (h > best.getBoundingClientRect().height + 2) best = q; }
  return best;
}
function revealInStage(els) {
  let moved = false;
  els.filter(e => e.offsetParent || e.getClientRects().length).slice(0, 1).forEach(el => {
    scrollBoxes(el).forEach(([box, sx, sy]) => {
      // a small element inside a bigger card (a label on a thumbnail) centres the whole card,
      // so you see what it belongs to
      const r = (sy ? frameFor(el, box) : el).getBoundingClientRect(), b = box.getBoundingClientRect();
      let dx = 0, dy = 0;
      if (sx && (r.left < b.left + 4 || r.right > b.right - 4)) dx = (r.left + r.width / 2) - (b.left + b.width / 2);
      if (sy && (r.top < b.top + 4 || r.bottom > b.bottom - 4)) dy = (r.top + Math.min(r.height, b.height) / 2) - (b.top + b.height / 2);
      // absolute targets: a relative scrollBy issued while an earlier smooth scroll is still running
      // lands off target (quick successive selections). With nothing to move, stop any scroll still
      // running from the previous selection so it can't carry this element out of view.
      if (dx || dy) { box.scrollTo({ left: box.scrollLeft + dx, top: box.scrollTop + dy, behavior: "smooth" }); moved = true; }
      else box.scrollTo({ left: box.scrollLeft, top: box.scrollTop, behavior: "instant" });
    });
  });
  return moved;
}
// The selection outline sits outside the element; when that would be clipped by the preview edge,
// draw it inside instead.
// The ring (outline, flash, hold, ghost dashes) goes around what an element actually draws, not
// around its wrapper: a caption line is centred in a full-width positioning box, a menu item's text
// sits in a padded row, a dot sits in a corner of its button. Measure the painted content and, when
// the wrapper is clearly bigger, draw the ring at those insets. Runs after every render and whenever
// the selected element changes size (a slider, text typed in by an animation).
const paints = st => st.backgroundColor !== "rgba(0, 0, 0, 0)" || st.backgroundImage !== "none" || parseFloat(st.borderTopWidth) > 0 || parseFloat(st.borderBottomWidth) > 0 || st.boxShadow !== "none";
function paintedBox(el) {
  let l = 1e9, t = 1e9, r = -1e9, b = -1e9, best = null, bestA = 0, items = 0, icons = 0;
  const add = q => { if (q.width < .5 || q.height < .5) return; items++; l = Math.min(l, q.left); t = Math.min(t, q.top); r = Math.max(r, q.right); b = Math.max(b, q.bottom); };
  // the biggest thing drawn inside: its corners are the shape the ring follows (ringRadius)
  const shape = (q, st) => { const a = q.width * q.height; if (a > bestA) { bestA = a; best = { q, st }; } };
  const walk = n => {
    for (const c of n.childNodes) {
      if (c.nodeType === 3) { if (c.textContent.trim()) { const rg = document.createRange(); rg.selectNodeContents(c); for (const q of rg.getClientRects()) add(q); } continue; }
      if (c.nodeType !== 1) continue;
      const st = getComputedStyle(c);
      if (st.display === "none" || st.visibility === "hidden" || st.opacity === "0") continue;
      const tag = c.tagName.toLowerCase();
      if (tag === "svg" || tag === "img" || tag === "canvas" || paints(st)) { const q = c.getBoundingClientRect(); add(q); if (tag !== "svg") shape(q, st); else icons++; }
      if (tag !== "svg" && st.overflow === "visible") walk(c); else if (tag !== "svg") add(c.getBoundingClientRect());
    }
  };
  walk(el);
  return r > l ? { l, t, r, b, best, icon: icons === 1 && items === 1 } : null;
}
// The ring follows the corners of what it surrounds (the outline of a round button was a
// rounded square; every part): a part that draws itself keeps its own corners (.rown, the outline takes
// them); a part that only holds what it draws takes the corners of the biggest thing inside, when that
// fills most of the ring (a pill, a round avatar or button), grown by the room between them; a lone icon
// is round. Anything
// else (text, a row of icons) keeps the usual slight rounding. --ring-r is also used by the flash glow
// and the hold line, so all three share one shape.
const cornerPx = (st, q) => { const v = st.borderTopLeftRadius, n = parseFloat(v) || 0; return Math.min(String(v).endsWith("%") ? n * Math.min(q.width, q.height) / 100 : n, Math.min(q.width, q.height) / 2); };
// (a shadow alone, such as the slow pulse of a selected hidden part, gives no corners of its own)
const fills = st => st.backgroundColor !== "rgba(0, 0, 0, 0)" || st.backgroundImage !== "none" || parseFloat(st.borderTopWidth) > 0 || parseFloat(st.borderBottomWidth) > 0;
function ringRadius(el, box, u, st) {
  // its own corners are read with .rown on, so the ring's rounding (.c.sel) is not read back as them
  if (fills(st)) { el.classList.add("rown"); el.style.setProperty("--ring-r", Math.round(cornerPx(getComputedStyle(el), box)) + "px"); return; }
  el.classList.remove("rown");
  // a lone icon (a player button) is a round button, as its touch ripple is
  if (u && u.icon) { el.style.setProperty("--ring-r", Math.round(Math.min(box.right - box.left, box.bottom - box.top) / 2) + "px"); return; }
  const q = u && u.best && u.best.q, A = (box.right - box.left) * (box.bottom - box.top);
  if (!q || !A || q.width * q.height < A * .5) { el.style.removeProperty("--ring-r"); return; }
  const room = Math.max(0, Math.min(q.left - box.left, q.top - box.top, box.right - q.right, box.bottom - q.bottom));
  const r = cornerPx(u.best.st, q);
  el.style.setProperty("--ring-r", Math.round(Math.min(r + room, Math.min(box.right - box.left, box.bottom - box.top) / 2)) + "px");
}
// a part that is one of three or more labelled cells of a bar, side by side and as wide as each other (the navigation
// bar's tabs, plain or glass: the glass bar lays its tabs out its own way, and there Home and Shorts still hugged
// their labels)
function equalCell(el) {
  const p = el.parentElement; if (!p || !el.textContent.trim() || !getComputedStyle(p).display.includes("flex")) return false;
  const w = el.getBoundingClientRect().width, top = el.getBoundingClientRect().top;
  const cells = [...p.children].filter(x => x.classList.contains("c") && x.textContent.trim() && x.offsetWidth).map(x => x.getBoundingClientRect());
  return cells.filter(q => Math.abs(q.width - w) < 1.5 && Math.abs(q.top - top) < 2).length >= 3;
}
function fitRing(el) {
  if (!el.isConnected || el.classList.contains("shade")) { el.classList.remove("fit"); return; }
  const st = getComputedStyle(el);
  if (st.display === "none") return;
  const box = el.getBoundingClientRect();
  if (paints(st)) { el.classList.remove("fit"); ringRadius(el, box, null, st); return; }
  const u = paintedBox(el);
  if (!u || !box.width) { el.classList.remove("fit"); ringRadius(el, box, null, st); return; }
  const P = 3; // breathing room between the content and the ring
  const g = [u.l - box.left, u.t - box.top, box.right - u.r, box.bottom - u.b].map(x => Math.max(0, Math.round(x - P)));
  // a part marked .boxring keeps its ring on its own box, never hugging what it shows: Morphe's added navigation bar
  // buttons pop in, and a hugging ring snapped to its shape at the end (Search button and Settings button
  // to work as Watch later button does, whose label fills its box)
  // so does a labelled cell of a row of equal cells (the navigation bar's tabs, plain or glass): every cell gets the same ring, its box
  // (Home and Shorts hugged their short labels while Subscriptions, whose label fills its cell, and Watch later
  // were ringed on their cells: one bar, two shapes)
  if (el.classList.contains("boxring") || equalCell(el) || Math.max(...g) < 8) { el.classList.remove("fit"); ringRadius(el, box, u, st); return; }
  // an unselected ghost's ring that would run into the edge of what clips it stays just inside; a
  // selected part's ring is drawn on the ring layer instead, which may run past the preview's border
  if (!el.classList.contains("sel")) {
    const c = clipOf(el).getBoundingClientRect(), edge = [box.left - c.left, box.top - c.top, c.right - box.right, c.bottom - box.bottom];
    g.forEach((x, i) => { if (edge[i] > -3 && edge[i] + x < 4) g[i] = Math.max(x, 4 - Math.max(0, edge[i])); });
  }
  ["--fl", "--ft", "--fr", "--fb"].forEach((v, i) => el.style.setProperty(v, g[i] + "px"));
  el.classList.add("fit");
  // the fitted ring's box: the part's box less the gaps
  ringRadius(el, { left: box.left + g[0], top: box.top + g[1], right: box.right - g[2], bottom: box.bottom - g[3] }, u, st);
}
let ringObs = null;
function watchRing(el) {
  if (ringObs) ringObs.disconnect();
  if (!window.ResizeObserver || !el) return;
  ringObs = new ResizeObserver(() => { fitRing(el); wakeRings(); });
  ringObs.observe(el); el.querySelectorAll("*").forEach(c => ringObs.observe(c));
  if ($("stage")) ringObs.observe($("stage"));
}
function clipOf(el) {
  for (let p = el.parentElement; p && p !== $("stage"); p = p.parentElement) { const cs = getComputedStyle(p); if (cs.overflowX !== "visible" || cs.overflowY !== "visible") return p; }
  return $("stage");
}
function fitOutline(el) { fitRing(el); watchRing(el); wakeRings(); }
// ---- The selection ring above the preview frame
// The frame's rounded border clips the preview, so the ring of a part that sits against it (the
// whole-window controls background, the fullscreen action bar) and its selection pop were cut off.
// Such a ring is drawn on a layer above the frame instead, where it may run past the border; it
// follows the part through the pop, scrolling and resizing. An inner scroller's edge still applies:
// a part scrolled under a header shows no ring there, and one sitting against that edge has its
// ring drawn just inside it.
const RING_ROOM = 6;
let ringRAF = 0, ringQuiet = 0, ringKey = "", ringQuick = "", ringEls = [];
function wakeRings() { ringQuiet = 0; if (!ringRAF) ringRAF = requestAnimationFrame(ringTick); }
function ringTick() {
  ringRAF = 0;
  ringQuiet = syncRings() ? 0 : ringQuiet + 1;
  // Once the preview is still, polling its geometry can force layout on
  // every frame of an unrelated list animation. Keep the longer watch for
  // delayed motion inside the preview or on a container moving it.
  if (ringQuiet === 6) {
    const st = $("stage");
    if (!st || !ringQuick) return;
    const running = a => a.pending || a.playState === "running";
    let moving = st.getAnimations({ subtree: true }).some(running);
    for (let el = st.parentElement; el && !moving; el = el.parentElement) moving = el.getAnimations().some(running);
    if (!moving) return;
  }
  if (ringQuiet < 45) ringRAF = requestAnimationFrame(ringTick);
}
// The boxes around el that clip it (overflow other than visible), up to stop. The ring layer asks every
// frame while a part moves; which boxes clip does not change from one frame to the next, so the list is
// kept for a moment instead of reading every ancestor's style each frame (performance).
const clipCache = new WeakMap();
function clipChain(el, stop) {
  const now = performance.now(), c = clipCache.get(el);
  if (c && c.stop === stop && now - c.at < 400) return c.list;
  const list = [];
  for (let p = el.parentElement; p && p !== stop; p = p.parentElement) {
    const cs = getComputedStyle(p); if (cs.overflowX !== "visible" || cs.overflowY !== "visible") list.push(p);
  }
  clipCache.set(el, { stop, at: now, list }); return list;
}
// the box that actually clips el: the frame, narrowed by any scroller inside it
function clipEdges(el, F) {
  let l = F.left, t = F.top, r = F.right, b = F.bottom;
  for (const p of clipChain(el, $("stage"))) {
    const q = p.getBoundingClientRect();
    l = Math.max(l, q.left); t = Math.max(t, q.top); r = Math.min(r, q.right); b = Math.min(b, q.bottom);
  }
  return { l, t, r, b };
}
function ringGeom(el, F, frameR) {
  const r = el.getBoundingClientRect();
  if (r.width < 1 || r.height < 1) return null;
  const A = clipEdges(el, F), s = el.offsetWidth ? r.width / el.offsetWidth : 1;
  const fit = el.classList.contains("fit"), ghost = el.classList.contains("ghost");
  const off = (ghost && fit ? 1 : 2) * s, w = (ghost ? 1.5 : 2) * s, d = off + w;
  const v = n => fit ? (parseFloat(el.style.getPropertyValue(n)) || 0) * s : 0;
  const bx = { l: r.left + v("--fl"), t: r.top + v("--ft"), r: r.right - v("--fr"), b: r.bottom - v("--fb") };
  // only a ring that would reach what clips the part (now, or while the pop scales it) moves here
  const mx = Math.max(RING_ROOM, r.width * .06), my = Math.max(RING_ROOM, r.height * .06);
  // a flashing part that clips itself (it is growing or shrinking: .sizing) would cut its own glow anywhere
  const selfClip = el.classList.contains("flash") && getComputedStyle(el).overflowX !== "visible";
  if (!selfClip && bx.l - d - mx >= A.l && bx.t - d - my >= A.t && bx.r + d + mx <= A.r && bx.b + d + my <= A.b) return null;
  const R = { l: bx.l - d, t: bx.t - d, r: bx.r + d, b: bx.b + d }, cut = { l: -1e9, t: -1e9, r: 1e9, b: 1e9 };
  // the frame's own edge: the ring runs past it, unless the part itself is cut off there
  // a scroller's edge inside the frame: the ring is drawn just inside it, or cut where the part is scrolled past it
  if (A.l > F.left + 2) { if (bx.l >= A.l - 3) R.l = Math.max(R.l, A.l); else cut.l = A.l; } else if (bx.l < F.left - 3) cut.l = F.left;
  if (A.t > F.top + 2) { if (bx.t >= A.t - 3) R.t = Math.max(R.t, A.t); else cut.t = A.t; } else if (bx.t < F.top - 3) cut.t = F.top;
  if (A.r < F.right - 2) { if (bx.r <= A.r + 3) R.r = Math.min(R.r, A.r); else cut.r = A.r; } else if (bx.r > F.right + 3) cut.r = F.right;
  if (A.b < F.bottom - 2) { if (bx.b <= A.b + 3) R.b = Math.min(R.b, A.b); else cut.b = A.b; } else if (bx.b > F.bottom + 3) cut.b = F.bottom;
  const ins = [cut.t - R.t, R.r - cut.r, R.b - cut.b, cut.l - R.l].map(x => Math.max(0, x));
  const hidden = R.r - R.l - ins[1] - ins[3] < 2 * w + 1 || R.b - R.t - ins[0] - ins[2] < 2 * w + 1;
  // corners follow the ring's usual curve; one at a corner of the frame follows the frame's curve
  const cs = getComputedStyle(el, fit ? "::before" : null), ref = Math.min(bx.r - bx.l, bx.b - bx.t);
  const px = x => String(x).endsWith("%") ? parseFloat(x) * ref / 100 : parseFloat(x) || 0;
  const aL = Math.abs(bx.l - F.left) <= 3, aR = Math.abs(bx.r - F.right) <= 3, aT = Math.abs(bx.t - F.top) <= 3, aB = Math.abs(bx.b - F.bottom) <= 3;
  const corner = (prop, x, y) => Math.round((x && y ? frameR : px(cs[prop]) * s) + d);
  const rad = [corner("borderTopLeftRadius", aL, aT), corner("borderTopRightRadius", aR, aT), corner("borderBottomRightRadius", aR, aB), corner("borderBottomLeftRadius", aL, aB)];
  return { R, ins, hidden, w, ghost, rad };
}
function syncRings() {
  const st = $("stage"), layer = $("ringLayer");
  if (!st || !layer) return false;
  st.querySelectorAll(".selx:not(.sel)").forEach(e => e.classList.remove("selx"));
  // nothing selected in the preview, or the preview hidden: no ring to place, and no layout to read
  // (asking whether the preview is shown is itself a layout, so it comes second; performance)
  // (nor while a comparison covers the preview: a setting that has both a part in the preview and a
  // comparison, such as Bypass Ambient mode restrictions, drew its part's ring across the two phones)
  // a flashing part (a switch just changed it, or it is the parent of one) is placed here too: its glow
  // was cut off by the box around it just like a ring (Navigation bar buttons began their
  // hide and show with a glow clipped at the top and bottom), so the layer draws it, ring or not
  // (a glass badge on the move, fgbm7, has no ring until it is back at its size)
  const sel = [...new Set([...st.querySelectorAll(".c.sel:not(.fgbm7), .c.flash")])], live = sel.length && st.offsetParent && !$("canvas").classList.contains("show") ? sel : [];
  if (!live.length) { if (layer.firstChild) layer.replaceChildren(); ringQuick = ""; const k = ""; const ch = k !== ringKey; ringKey = k; return ch; }
  const L = layer.getBoundingClientRect(), F = st.getBoundingClientRect();
  // nothing moved since the last frame (the same parts, at the same places, the frame and the layer
  // where they were): the rings stay as drawn, without reading any styles (performance)
  const rk = q => `${q.left},${q.top},${q.width},${q.height}`;
  const quick = [rk(L), rk(F), innerWidth, innerHeight, ...live.map(el => rk(el.getBoundingClientRect()) + el.className + el.getAttribute("style"))].join("|");
  if (quick === ringQuick && live.length === ringEls.length && live.every((el, i) => el === ringEls[i])) return false;
  ringQuick = quick; ringEls = live;
  const sb = getComputedStyle(st.parentElement);
  const frameR = Math.max(0, parseFloat(sb.borderTopLeftRadius) - parseFloat(sb.borderTopWidth) || 0);
  const out = [];
  // what of the ring layer can be seen: the screen and every clipping box around the preview. A ring
  // that would run past it (the preview pinned at the top of the screen after scrolling, its edge on the
  // screen's edge) is drawn just inside instead, so no side of it ever disappears
  const V = { l: 0, t: 0, r: innerWidth, b: innerHeight };
  for (const a of clipChain(layer, document.documentElement)) {
    const q = a.getBoundingClientRect(); V.l = Math.max(V.l, q.left); V.t = Math.max(V.t, q.top); V.r = Math.min(V.r, q.right); V.b = Math.min(V.b, q.bottom);
  }
  let key = `${Math.round(F.left)},${Math.round(F.top)},${Math.round(V.t)},${Math.round(V.b)}`;
  for (const el of live) {
    const g = ringGeom(el, F, frameR);
    if (g) {
      const R = g.R, was = { ...R };
      R.l = Math.max(R.l, V.l); R.t = Math.max(R.t, V.t); R.r = Math.min(R.r, V.r); R.b = Math.min(R.b, V.b);
      g.ins = [g.ins[0] - (R.t - was.t), g.ins[1] - (was.r - R.r), g.ins[2] - (was.b - R.b), g.ins[3] - (R.l - was.l)].map(x => Math.max(0, x));
      if (R.r - R.l < 2 * g.w + 1 || R.b - R.t < 2 * g.w + 1) g.hidden = true;
    }
    el.classList.toggle("selx", !!g);
    if (!g) { const q = el.getBoundingClientRect(); key += `|${q.left | 0},${q.top | 0},${q.width | 0},${q.height | 0}`; continue; }
    // a big part ("flat": it only glows, without the pop) glows here too: its own glow is hidden against the frame
    // edge, so a full-width item lit up nothing (on the Explore menu the item brought back did not flash)
    const f = n => Math.round(n * 10) / 10, fl = el.classList.contains("flash");
    out.push({ el, ghost: g.ghost, ring: el.classList.contains("sel"), flash: fl ? el._flashN || 1 : 0, red: el.classList.contains("off") || el.classList.contains("ghost"), twice: el.classList.contains("twice"), css: g.hidden ? "display:none" : `left:${f(g.R.l - L.left)}px;top:${f(g.R.t - L.top)}px;width:${f(g.R.r - g.R.l)}px;height:${f(g.R.b - g.R.t)}px;border-width:${f(g.w)}px;border-radius:${g.rad.map(x => x + "px").join(" ")};clip-path:inset(${g.ins.map(x => f(x) + "px").join(" ")})` });
  }
  // each ring stays with its part: rings were handed out by place in the list, so when a part above the old one was
  // picked, the old part's glow moved onto the new one (already played, so it showed nothing) and the old part got a
  // fresh ring that played its glow again (on the Explore menu the previous item flashed, not the new one).
  // A ring is never moved in the layer either: moving it would restart its glow.
  const mine = new Map([...layer.children].map(r => [r._el, r]));
  const rings = out.map(o => { const r = mine.get(o.el); mine.delete(o.el); return r; });
  mine.forEach(r => r.remove());
  out.forEach((o, i) => { if (!rings[i]) { rings[i] = layer.appendChild(document.createElement("i")); rings[i]._el = o.el; } });
  out.forEach((o, i) => {
    const ring = rings[i]; if (ring._css !== o.css) { ring.style.cssText = o.css; ring._css = o.css; }
    ring.classList.toggle("ghost", o.ghost); ring.classList.toggle("bare", !o.ring); ring.classList.toggle("red", o.red); ring.classList.toggle("twice", o.twice);
    // a new flash starts the glow again (the part's own flash restarted)
    if (o.flash !== ring._fl) { ring.classList.remove("flash"); if (o.flash) { void ring.offsetWidth; ring.classList.add("flash"); } ring._fl = o.flash; }
    key += "|" + o.css + o.ring + o.flash;
  });
  const changed = key !== ringKey; ringKey = key;
  return changed;
}
// anything that moves or resizes the selected part wakes the ring layer for a moment
["scroll", "animationstart", "animationiteration", "transitionrun", "transitionstart"].forEach(t => document.addEventListener(t, e => {
  // a comparison or demo playing over the preview (#canvas) moves nothing a ring follows
  const st = $("stage"); if (st && e.target instanceof Element && (st.contains(e.target) || e.target.contains(st)) && !e.target.closest("#canvas")) wakeRings();
}, { capture: true, passive: true }));
window.addEventListener("resize", wakeRings);
document.addEventListener("animationend", e => { if (/^fgb(in|out)7$/.test(e.animationName)) { e.target.classList.remove("fgbm7", "fgbin7", "fgbout7"); wakeRings(); } });
// the pop grows away from a clipping edge the part sits against, so it is never cut off there
function popOrigin(e) {
  const st = $("stage"); if (!st || !st.contains(e)) return;
  const r = e.getBoundingClientRect(), A = clipEdges(e, st.getBoundingClientRect()), gx = r.width * .06 + 1, gy = r.height * .06 + 1;
  const L = r.left - A.l < gx, R = A.r - r.right < gx, T = r.top - A.t < gy, B = A.b - r.bottom < gy;
  e.style.setProperty("--pop", `${L === R ? "center" : L ? "left" : "right"} ${T === B ? "center" : T ? "top" : "bottom"}`);
}
// A scroll that follows its target while it moves: the row's place is read again on every frame, so a
// preview, top bar or description changing size mid-scroll bends the path instead of ending off target
// and needing a second scroll. Touching the list takes over at once.
// The way back after a "Take me" (select.js afterChange returnTo) can't be interrupted: from the change until the
// unlocked card is in place, touches, clicks, wheels and keys inside the editor are swallowed, so the list can't be
// scrolled away or another card picked on the way ("the user can't cancel this action, they
// must be directed back"). GUIDE_MAX ends it whatever happens.
const GUIDE_MAX = 4000;
let guideUntil = 0, guideT = 0;
function guideLock(on) {
  clearTimeout(guideT);
  guideUntil = on ? performance.now() + GUIDE_MAX : 0;
  document.documentElement.classList.toggle("guided", !!on);
  if (on) guideT = setTimeout(() => guideLock(false), GUIDE_MAX);
}
const guided = () => performance.now() < guideUntil;
["pointerdown", "pointerup", "pointermove", "pointercancel", "touchstart", "touchmove", "touchend", "mousedown", "mouseup", "click", "dblclick", "contextmenu", "wheel", "keydown"].forEach(t => document.addEventListener(t, e => {
  if (!guided() || !(e.target instanceof Node) || !$("app")?.contains(e.target)) return;
  if (e.cancelable) e.preventDefault(); e.stopImmediatePropagation();
}, { capture: true, passive: false }));
let rowGlide = null;
["wheel", "touchstart", "pointerdown", "keydown"].forEach(t => document.addEventListener(t, e => { if (rowGlide && !guided() && $("scroller")?.contains(e.target)) rowGlide = null; }, { capture: true, passive: true }));
function glideScrollTo(sc, targetOf, ms = 620) {
  const id = {}, t0 = performance.now(), y0 = sc.scrollTop; rowGlide = id;
  setProgScrollUntil(t0 + ms + 400);
  const step = now => {
    if (rowGlide !== id) return;
    const raw = targetOf(); if (Number.isNaN(raw)) { rowGlide = null; return; }
    const t = Math.max(0, Math.min(1, (now - t0) / ms)), y1 = Math.max(0, Math.min(sc.scrollHeight - sc.clientHeight, raw));
    sc.scrollTop = y0 + (y1 - y0) * moveEase(t);
    // after the move, hold the row in place a little longer while late layout changes settle
    if (now - t0 < ms + 350) requestAnimationFrame(step); else rowGlide = null;
  };
  requestAnimationFrame(step);
}
// "Take me" on the same screen lands its target in the upper middle of the list, not the middle:
// the next centred move after takeMeHigh() puts the row's middle TAKE_ME_Y of the way down the list area
const TAKE_ME_Y = .3;
let takeMeUntil = 0;
function takeMeHigh() { takeMeUntil = performance.now() + 1500; }
function scrollRowIntoView(k, center) {
  const row = document.querySelector(`[data-row="${k}"]`); if (!row) return;
  if (center) { // centred: one continuous move that tracks the row (see glideScrollTo)
    const sc = $("scroller"), y = performance.now() < takeMeUntil ? TAKE_ME_Y : .5; takeMeUntil = 0;
    glideScrollTo(sc, () => {
      const r = document.querySelector(`[data-row="${k}"]`); if (!r || selected !== k) return NaN;
      const two = $("content").offsetWidth >= 600 && !$("content").classList.contains("stacked"), stickH = two ? 0 : $("stick").offsetHeight;
      const top = r.getBoundingClientRect().top - sc.getBoundingClientRect().top + sc.scrollTop;
      return top - stickH - (sc.clientHeight - stickH) * y + r.offsetHeight / 2;
    });
    return;
  }
  const sc = $("scroller"), two = $("content").offsetWidth >= 600 && !$("content").classList.contains("stacked"), stickH = two ? 0 : $("stick").offsetHeight;
  const top = row.getBoundingClientRect().top - sc.getBoundingClientRect().top + sc.scrollTop;
  const target = center ? top - stickH - (sc.clientHeight - stickH) / 2 + row.offsetHeight / 2 : top - stickH - 8;
  if (center || top < sc.scrollTop + stickH || top + row.offsetHeight > sc.scrollTop + sc.clientHeight) { setProgScrollUntil(performance.now() + 900); sc.scrollTo({ top: target, behavior: "smooth" }); }
}

// ------------------------------------------------------------------ scrolling and rubber-band ends
// (every design): pulling a list past its top or bottom drags it on with growing resistance
// and it springs back when let go; a fling that runs into an end bounces a little past it.
// scrolling 20% less sensitive. A finger on the list (or the screen menu) moves it
// SCROLL_K as far as the finger moves, and a fling leaves at SCROLL_K of the finger's speed, then slows on
// Android's own fling curve (OverScroller's spline and friction, flingPlan), so it feels like the phone's
// other lists, only shorter. The list does its own vertical scrolling for that: its touch-action keeps
// only sideways panning (strips, sliders) and pinch for the browser; a scrolling box inside it keeps its
// own native scrolling. At the top the whole page moves (preview and list); at the bottom only the list
// moves, under the pinned preview. Mouse wheels and trackpads scroll natively.
const RUBBER_REDUCED = GLIDE_REDUCED; // the same query (list-glide.js)
const SCROLL_K = .8;
// Android's fling (SplineOverScroller): the distance and time a fling at v px/s travels, and the shape of
// its slowing down (a table of the position along the way, 0 to 1)
const FLING_NB = 100, FLING_POS = (() => {
  const P = new Float64Array(FLING_NB + 1), I = .35, P1 = .5 * I, P2 = 1 - (1 - I);
  let xMin = 0;
  for (let i = 0; i < FLING_NB; i++) {
    const a = i / FLING_NB; let xMax = 1, x = 0, coef = 0;
    for (let n = 0; n < 60; n++) { x = xMin + (xMax - xMin) / 2; coef = 3 * x * (1 - x); const tx = coef * ((1 - x) * P1 + x * P2) + x * x * x; if (Math.abs(tx - a) < 1e-5) break; if (tx > a) xMax = x; else xMin = x; }
    P[i] = coef * ((1 - x) * .5 + x) + x * x * x;
  }
  P[FLING_NB] = 1; return P;
})();
function flingPlan(v) { // v in CSS px/s; Android works in device px with its screen density
  const dpr = window.devicePixelRatio || 1, fr = .015 * 9.80665 * 39.37 * 160 * dpr * .84, DR = Math.log(.78) / Math.log(.9);
  const l = Math.log(.35 * Math.abs(v) * dpr / fr);
  return { dist: Math.sign(v) * fr * Math.exp(DR / (DR - 1) * l) / dpr, dur: 1000 * Math.exp(l / (DR - 1)) };
}
function rubberBand(sc, topEl, botEl) {
  if (!sc || !topEl || !botEl) return;
  let pull = null, last = { s: 0, t: 0, v: 0 }, bounce = null, flingRaf = 0, selfUntil = 0, rbN = 0;
  const room = () => Math.max(0, sc.scrollHeight - sc.clientHeight);
  sc.style.touchAction = "pan-x pinch-zoom";
  // iOS's rubber curve, half as far ("reduce the bounciness by 50%"): 1:2 at first, never
  // more than half the list's height; measured in finger px past the end
  const RUBBER_K = .5;
  const rubber = d => { const D = sc.clientHeight || 600, x = Math.abs(d); return Math.sign(d) * (1 - 1 / (x * .55 / D + 1)) * D * RUBBER_K; };
  // Past the bottom the whole content moves up (topEl), and a part pinned at its top (the preview) is moved back
  // down by as much, so only the list seems to stretch. Moving the list itself made Chrome lose about 200 px of the
  // scroller's room while it was moved: the list was put back 200 px every frame of the pull, then pulled again
  // (a short list hitched instead of stretching when scrolled down; long lists at their end too).
  const BOT = botEl === topEl ? topEl : { bottom: true }, pinned = () => [...topEl.children].filter(c => getComputedStyle(c).position === "sticky");
  const put = (el, y) => { if (el === BOT && el !== topEl) { put(topEl, y); pinned().forEach(k => put(k, -y)); return; } el.style.translate = y ? `0 ${y}px` : ""; };
  const stopBounce = () => { if (bounce) { bounce.forEach(a => a.cancel()); bounce = null; } };
  const stopFling = () => { if (flingRaf) { cancelAnimationFrame(flingRaf); flingRaf = 0; } };
  // Every move the finger (or its fling) makes is handed to sc.__ownMove with how far the list really went:
  // on a touch screen the top bar follows only these (list-changes.js barFollow). Whatever else moves the list (the
  // page keeping a card in place while one above it changes size, a jump to a setting) never moves the bar.
  // (never a position that is not a number: scrollTop = NaN put the list at its top for one frame)
  const scrollTo = y => { if (!Number.isFinite(y)) return 0; selfUntil = performance.now() + 120; const b = sc.scrollTop; sc.scrollTop = y; const d = sc.scrollTop - b; if (d && sc.__ownMove) sc.__ownMove(d); return d; };
  // How far something else moved the list since the finger (or the fling) last put it at `at`. The page
  // keeps the card being read in place when a card above it changes size (scroll anchoring): the finger
  // used to put the list back where it was every frame, so it jumped back and forth (text doubled up,
  // and the jump read as scrolling the other way, which brought the top bar back). Now the
  // finger and the fling carry on from where the page put it.
  const shifted = at => at == null ? 0 : sc.scrollTop - at;
  // back to rest on a critically damped spring from offset y (px) with velocity v (px/s)
  const settle = (el, y, v = 0) => {
    stopBounce(); put(el, 0);
    const w = 16, xs = [];
    for (let t = 0; t <= .5; t += 1 / 60) xs.push((y + (v + w * y) * t) * Math.exp(-w * t));
    xs.push(0);
    // (each run first gives the element a style of its own to start from: Chrome's animation started from a style it
    // kept from earlier, from a moment the page was hidden behind the menu, and the whole page went blank after a
    // bounce at the bottom, its parts losing their glass: scrolling-any-page-never-changes-the-glass, Dec 11)
    const run = (e, k) => { e.style.setProperty("--rbk", String(++rbN)); return e.animate(xs.map(x => ({ translate: `0 ${(x * k).toFixed(2)}px` })), { duration: 500, easing: "linear" }); };
    const all = el === BOT && el !== topEl ? [run(topEl, 1), ...pinned().map(e => run(e, -1))] : [run(el, 1)];
    bounce = all; all[0].onfinish = () => { if (bounce === all) bounce = null; };
  };
  // a fling that runs into an end goes on a little past it, then comes back (at most about 17 px)
  const hitEnd = (atTop, vel) => { if (!RUBBER_REDUCED.matches) settle(atTop ? topEl : BOT, 0, Math.min(3000, Math.abs(vel)) * .5 * RUBBER_K * (atTop ? 1 : -1)); };
  const fling = v => {
    stopFling();
    const plan = flingPlan(v); if (!(plan.dur > 16) || Math.abs(plan.dist) < 1) return;
    let s0 = sc.scrollTop, at = s0; const t0 = performance.now();
    const step = now => {
      flingRaf = 0;
      // a jump to a setting wins over the fling; the page adjusting itself only moves where it goes on from
      const ext = shifted(at); if (Math.abs(ext) > 1) { if (performance.now() < progScrollUntil) return; s0 += ext; }
      const x = Math.max(0, Math.min(1, (now - t0) / plan.dur)), i = Math.min(FLING_NB - 1, Math.floor(x * FLING_NB)), d = FLING_POS[i + 1] - FLING_POS[i];
      const y = s0 + plan.dist * (FLING_POS[i] + d * (x * FLING_NB - i)), vel = d * FLING_NB * plan.dist / plan.dur * 1000, R = room();
      if (y <= 0 || y >= R) { scrollTo(y <= 0 ? 0 : R); if (x < 1) hitEnd(y <= 0, vel); return; }
      scrollTo(y); at = sc.scrollTop;
      if (x < 1) flingRaf = requestAnimationFrame(step);
    };
    flingRaf = requestAnimationFrame(step);
  };
  // a box inside the list that scrolls up and down itself keeps the finger
  const innerY = t => { for (let e = t; e && e !== sc && e.nodeType === 1; e = e.parentElement) if (e.scrollHeight > e.clientHeight + 1 && /auto|scroll/.test(getComputedStyle(e).overflowY)) return true; return false; };
  // The top bar comes back only from the preview (scrolling up in the list leaves it hidden, a swipe down
  // on the live preview brings it back; list-changes.js barFollow reads where the finger started). A preview window that
  // scrolls by itself keeps the finger, so while the bar is hidden its first swipe down only brings the bar back:
  // the next one scrolls the window.
  let barGrab = null;
  sc.addEventListener("touchstart", e => {
    sc.__touchOwn = true;
    sc.__fromStage = !!(e.target.closest && e.target.closest("#stick"));
    barGrab = sc.__fromStage && e.touches.length === 1 && innerY(e.target) && sc.__barHidden && sc.__barHidden() ? { y: e.touches[0].clientY, done: false } : null;
    const caught = !!flingRaf;
    eatEnd(); stopFling(); stopBounce(); put(topEl, 0); put(BOT, 0);
    if (e.touches.length !== 1 || innerY(e.target) || (e.target.closest && e.target.closest(".wheel:not(.off)"))) { pull = null; return; } // a value wheel turns under the finger instead
    const t = e.touches[0];
    pull = { x: t.clientX, y: t.clientY, s0: sc.scrollTop, on: false, pts: [], caught, over: 0, at: null };
  }, { passive: true });
  sc.addEventListener("touchmove", e => {
    if (barGrab) {
      const dy = e.touches[0].clientY - barGrab.y;
      if (dy > 0 && e.cancelable) e.preventDefault(); // (never up: the window scrolls that way as before)
      if (!barGrab.done && dy > 8) { barGrab.done = true; if (sc.__barShow) sc.__barShow(); }
      else if (!barGrab.done && dy < -8) barGrab = null;
      return;
    }
    // something inside holds this finger (a lifted menu card or tab follows it): the list stays put (a dragged
    // menu card drifted off the finger as the menu was pulled along under it)
    if (e.defaultPrevented && pull && !pull.on) pull = null;
    if (!pull) return;
    const t = e.touches[0], dx = t.clientX - pull.x, dy = t.clientY - pull.y;
    if (!pull.on) {
      if (Math.abs(dx) > 8 && Math.abs(dx) > Math.abs(dy)) { pull = null; return; } // sideways: the browser's
      if (Math.abs(dy) < 8) return;
      pull.on = true; pull.y += Math.sign(dy) * 8;
      pressWait(t.target); // no press looks while the list moves (as when the browser scrolled)
      // nor a hold: its line under a row, or a hidden part of the preview showing as it charges, lit up for a
      // moment on swipes that began slowly (the hold only let go 10 px in, two px after the list moved)
      if (typeof cancelPress === "function") cancelPress();
    }
    if (e.cancelable) e.preventDefault();
    const now = e.timeStamp; pull.pts.push([now, t.clientY]); // when the finger was there, not when a busy page got round to it
    while (pull.pts.length > 2 && now - pull.pts[0][0] > 100) pull.pts.shift();
    if (!pull.over) { const ext = shifted(pull.at); if (Math.abs(ext) > .5) pull.s0 += ext; }
    const R = room(), s = pull.s0 - (t.clientY - pull.y) * SCROLL_K, rub = !RUBBER_REDUCED.matches;
    put(topEl, 0); put(BOT, 0); pull.over = 0;
    if (s < 0 && rub) { scrollTo(0); pull.over = rubber(-s / SCROLL_K); pull.el = topEl; put(topEl, pull.over); }
    else if (s > R && rub) { scrollTo(R); pull.over = -rubber((s - R) / SCROLL_K); pull.el = BOT; put(BOT, pull.over); }
    else scrollTo(Math.max(0, Math.min(R, s)));
    pull.at = sc.scrollTop;
  }, { passive: false });
  // the click a lifted finger may still bring: a tap that stops a fling only stops it (as on the phone's own
  // lists), and a finger that moved the list taps nothing
  // (only that click: the next touch ends the wait)
  let eat = null;
  const eatEnd = () => { if (eat) { document.removeEventListener("click", eat, true); eat = null; } };
  const eatClick = () => { eatEnd(); eat = ev => { ev.stopPropagation(); ev.preventDefault(); eatEnd(); }; document.addEventListener("click", eat, true); setTimeout(eatEnd, 400); };
  const end = e => {
    barGrab = null;
    const p = pull; pull = null; if (!p) return;
    if (!p.on) { if (p.caught && e.type === "touchend") eatClick(); return; }
    if (e.type === "touchend") eatClick();
    if (p.over) { settle(p.el, p.over); return; }
    if (e.type !== "touchend") return;
    // the finger's speed over its last 100 ms (least squares), none when it stood still before lifting
    const pts = p.pts, now = e.timeStamp;
    if (pts.length < 2 || now - pts[pts.length - 1][0] > 40) return;
    const n = pts.length, mt = pts.reduce((a, q) => a + q[0], 0) / n, my = pts.reduce((a, q) => a + q[1], 0) / n;
    let num = 0, den = 0; pts.forEach(([t, y]) => { num += (t - mt) * (y - my); den += (t - mt) ** 2; });
    const vf = den ? Math.max(-8000, Math.min(8000, num / den * 1000)) : 0; // px/s, as Android's maximum fling
    // a finger that rolls back a little as it lifts is not a fling the other way: a slow one against the
    // way the list was pulled is dropped (it sent the list back a few px and flipped the top bar)
    const pulled = sc.scrollTop - p.s0;
    if (Math.abs(pulled) > 24 && Math.sign(-vf) !== Math.sign(pulled) && Math.abs(vf) < 1200) return;
    if (Math.abs(vf) >= 50) fling(-vf * SCROLL_K);
  };
  sc.addEventListener("touchend", end); sc.addEventListener("touchcancel", end);
  sc.addEventListener("scroll", () => {
    const now = performance.now(), s = sc.scrollTop, dt = now - last.t;
    if (dt > 0 && dt < 100) last.v = (s - last.s) / dt * 1000; else last.v = 0;
    // a wheel or trackpad fling (the browser's own) that runs into an end bounces too
    if (!pull && now > selfUntil && Math.abs(last.v) > 600 && (s <= .5 && last.s > .5 || s >= room() - .5 && last.s < room() - .5)) hitEnd(s <= .5, last.v);
    last.s = s; last.t = now;
  }, { passive: true });
}
rubberBand($("scroller"), $("content"), $("list"));
rubberBand($("picker"), $("pickGrid"), $("pickGrid"));
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { snack, unsupported, previewToast, previewToastOff, PROXY_K, proxyEls, touchSel, afterBusy, fitSums, highlight,
  setSkipReveal, lastFlash, parentFlashFor, setQuietFlashUntil, setParentFlashFor, flashStage, flashRow, flashTarget,
  flashParents, revealInStage, fitRing, watchRing, wakeRings, popOrigin, guideLock, takeMeHigh, scrollRowIntoView };
expose({ snackTimer: () => snackTimer, undoFn: () => undoFn, snack: () => snack,
  UNSUPPORTED_TEXT: () => UNSUPPORTED_TEXT, NO_PREVIEW: () => NO_PREVIEW, unsupported: () => unsupported,
  toastTimer: () => toastTimer, previewToast: () => previewToast, previewToastOff: () => previewToastOff,
  PROXY_K: () => PROXY_K, FOCUS_K: () => FOCUS_K, FOCUS_TOP: () => FOCUS_TOP, scrollStageTop: () => scrollStageTop,
  focusEls: () => focusEls, coversStage: () => coversStage, proxyEls: () => proxyEls, touchSel: () => touchSel,
  afterBusy: () => afterBusy, unfold: () => unfold, fitSums: () => fitSums, highlight: () => highlight,
  skipReveal: () => skipReveal, setSkipReveal: () => setSkipReveal, FLASH_MS: () => FLASH_MS,
  lastFlash: () => lastFlash, parentFlashFor: () => parentFlashFor, quietFlashUntil: () => quietFlashUntil,
  setQuietFlashUntil: () => setQuietFlashUntil, setParentFlashFor: () => setParentFlashFor,
  flashStage: () => flashStage, flashRow: () => flashRow, flashTarget: () => flashTarget,
  blockingParents: () => blockingParents, flashParents: () => flashParents, scrollBoxes: () => scrollBoxes,
  frameFor: () => frameFor, revealInStage: () => revealInStage, paints: () => paints, paintedBox: () => paintedBox,
  cornerPx: () => cornerPx, fills: () => fills, ringRadius: () => ringRadius, equalCell: () => equalCell,
  fitRing: () => fitRing, ringObs: () => ringObs, watchRing: () => watchRing, clipOf: () => clipOf,
  fitOutline: () => fitOutline, RING_ROOM: () => RING_ROOM, ringRAF: () => ringRAF, ringQuiet: () => ringQuiet,
  ringKey: () => ringKey, ringQuick: () => ringQuick, ringEls: () => ringEls, wakeRings: () => wakeRings,
  ringTick: () => ringTick, clipCache: () => clipCache, clipChain: () => clipChain, clipEdges: () => clipEdges,
  ringGeom: () => ringGeom, syncRings: () => syncRings, popOrigin: () => popOrigin, GUIDE_MAX: () => GUIDE_MAX,
  guideUntil: () => guideUntil, guideT: () => guideT, guideLock: () => guideLock, guided: () => guided,
  rowGlide: () => rowGlide, glideScrollTo: () => glideScrollTo, TAKE_ME_Y: () => TAKE_ME_Y,
  takeMeUntil: () => takeMeUntil, takeMeHigh: () => takeMeHigh, scrollRowIntoView: () => scrollRowIntoView,
  RUBBER_REDUCED: () => RUBBER_REDUCED, SCROLL_K: () => SCROLL_K, FLING_NB: () => FLING_NB, FLING_POS: () => FLING_POS,
  flingPlan: () => flingPlan, rubberBand: () => rubberBand },
  { snackTimer: v => (snackTimer = v), undoFn: v => (undoFn = v), snack: v => (snack = v),
  unsupported: v => (unsupported = v), toastTimer: v => (toastTimer = v), previewToast: v => (previewToast = v),
  previewToastOff: v => (previewToastOff = v), scrollStageTop: v => (scrollStageTop = v), focusEls: v => (focusEls = v),
  proxyEls: v => (proxyEls = v), touchSel: v => (touchSel = v), unfold: v => (unfold = v), fitSums: v => (fitSums = v),
  highlight: v => (highlight = v), skipReveal: v => (skipReveal = v), setSkipReveal: v => (setSkipReveal = v),
  lastFlash: v => (lastFlash = v), parentFlashFor: v => (parentFlashFor = v),
  quietFlashUntil: v => (quietFlashUntil = v), setQuietFlashUntil: v => (setQuietFlashUntil = v),
  setParentFlashFor: v => (setParentFlashFor = v), flashStage: v => (flashStage = v), flashRow: v => (flashRow = v),
  flashTarget: v => (flashTarget = v), blockingParents: v => (blockingParents = v),
  flashParents: v => (flashParents = v), scrollBoxes: v => (scrollBoxes = v), frameFor: v => (frameFor = v),
  revealInStage: v => (revealInStage = v), paintedBox: v => (paintedBox = v), ringRadius: v => (ringRadius = v),
  equalCell: v => (equalCell = v), fitRing: v => (fitRing = v), ringObs: v => (ringObs = v),
  watchRing: v => (watchRing = v), clipOf: v => (clipOf = v), fitOutline: v => (fitOutline = v),
  ringRAF: v => (ringRAF = v), ringQuiet: v => (ringQuiet = v), ringKey: v => (ringKey = v),
  ringQuick: v => (ringQuick = v), ringEls: v => (ringEls = v), wakeRings: v => (wakeRings = v),
  ringTick: v => (ringTick = v), clipChain: v => (clipChain = v), clipEdges: v => (clipEdges = v),
  ringGeom: v => (ringGeom = v), syncRings: v => (syncRings = v), popOrigin: v => (popOrigin = v),
  guideUntil: v => (guideUntil = v), guideT: v => (guideT = v), guideLock: v => (guideLock = v),
  rowGlide: v => (rowGlide = v), glideScrollTo: v => (glideScrollTo = v), takeMeUntil: v => (takeMeUntil = v),
  takeMeHigh: v => (takeMeHigh = v), scrollRowIntoView: v => (scrollRowIntoView = v), flingPlan: v => (flingPlan = v),
  rubberBand: v => (rubberBand = v) });
