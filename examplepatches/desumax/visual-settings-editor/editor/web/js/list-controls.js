"use strict";
// Each setting's control: switches, pills, wheels, text and list boxes.
import "./list-words.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { INAPP, expose } from "./env.js";
import {
  I,
  NEG_WORD,
  NEW_TAG,
  OFF_CHOICE,
  PREF,
  ROW_TOGGLES,
  SECTIONS,
  colCss,
  defaults,
  design,
  esc,
  isNewVal,
  parentsOk,
  section,
  setPref,
  shownTitle,
  state,
  tapFeel,
} from "./core.js";
import { ORDER_KEYS, fixedParts, orderRow } from "./btnorder.js";
import { OFF_LIST, TEMPLATE_CUSTOM, entriesFor, inVersion } from "./stories/version.js";
import { sbColor } from "./stories/sponsorblock.js";
import { themeColor } from "./stories/misc.js";
import { sectionOf, underMain } from "./stories/members.js";
import { SEL_ENTS, SERIES_KEYS, isColor, pickSummary, seriesSetting } from "./list-dialogs.js";
import { FILE_PICK } from "./list-fit.js";
import { renderList } from "./list-render.js";
import { GLIDE_REDUCED } from "./list-glide.js";
import { cssVar } from "./list-popups.js";
import { touchSel } from "./interactions.js";
import { afterChange, ensureMod } from "./select.js";
import { typingRebind } from "./keyboard.js";
import { wheelHTML } from "./press.js";

// Morphe fills some descriptions at run time (String.format: "Saved videos: %s"). The preview fills the
// same slots, in every place a description shows, so a raw %s never reaches the screen: the setting's own
// value when it has one, else a stand-in from FMT_FILL (slot 1, 2, ...), else an ellipsis.
const FMT_FILL = { morphe_loop_count_clear: ["0"], morphe_series_tracker_completion: () => SERIES_KEYS.map((k, i) => String(seriesSetting(k, [92, 30][i]))), morphe_export_download_folder: ["Download"] };
// Morphe lists what may be typed as "Placeholders: {video.name}, {channel.name}", which read as garbled text (Max, Dec 27):
// each is said with what it stands for. A list with one not known here stays as Morphe wrote it.
const HOLES = { "{video.name}": "the video's title", "{channel.name}": "the channel's name" };
const holeWords = t => { const m = /^[^{}]*:\s*((?:\{[\w.]+\}(?:,\s*)?)+)$/.exec(t), hs = m ? m[1].match(/\{[\w.]+\}/g) : [];
  return hs.length && hs.every(h => HOLES[h]) ? `Type any text. ${hs.map(h => `${h} becomes ${HOLES[h]}`).join(", ")}` : t; };
function fmtSum(k, t) {
  t = holeWords(t);
  if (!/%(\d+\$)?[sd]/.test(t)) return t;
  const v = state[k], own = v !== undefined && v !== null && v !== "" && typeof v !== "boolean" ? String(v) : null, fill = (typeof FMT_FILL[k] === "function" ? FMT_FILL[k]() : FMT_FILL[k]) || [];
  let n = 0;
  return t.replace(/%%|%(\d+\$)?[sd]/g, (m, pos) => m === "%%" ? "%" : (i => own ?? fill[i] ?? "…")(pos ? parseInt(pos, 10) - 1 : n++));
}
const RANGES = { font_size: [8, 48], travel_duration: [2, 15], caption_scale: [50, 300], blur: [0, 100], smoothing: [0, 100], dim_duration: [0, 10] };
// what Morphe's own code accepts where it has no slider range; outside it Morphe resets or clamps the value at the next start
// (the miniplayer's widest is the screen's, which only the phone knows: MiniplayerPatch)
const dipMax = () => { if (!INAPP || window.MorpheApp?.preview) return 400; const d = 5 * Math.floor((Math.min(screen.width, screen.height) - 15) / 5); return d > 170 ? d : 340; };
const LIMITS = { morphe_speed_tap_and_hold: [0, 8], morphe_replay_video_speed: [.05, 8], morphe_hold_gesture_speed_min: [.1, 8], morphe_hold_gesture_speed_max: [.1, 8],
  morphe_seek_notification_media_rewind_length: [1, 3600], morphe_seek_notification_media_fast_forward_length: [1, 3600], morphe_proxy_port: [1, 65535],
  morphe_miniplayer_width_dip: [170, dipMax] };
const sameVal = (a, b) => String(a) === String(b) || (a !== "" && b !== "" && a != null && b != null && !isNaN(a) && !isNaN(b) && Number(a) === Number(b));
// a row that opens one of Morphe's pick lists (pickDialog): the picked entries, and a press opens the list
// A short pick list (Launcher actions: six of them) is a toggle for each choice, in the card itself (Max, Dec 28: "has a text
// fill ... is it possible to make it toggles here based on what the code accepts?"). The value keeps Morphe's order, a choice
// turned on goes to its end; Order opens Morphe's list to drag them. A choice whose patch this app lacks is left out, as
// Morphe leaves it out (LauncherAction.isAvailable).
const PICK_ROWS_MAX = 8, PICK_NEEDS = { LOOP: "morphe_loop_video", WATCH_LATER: "morphe_save_to_watch_later_button", TRANSCRIPT_SEARCH: "morphe_transcript_search" };
const pickRows = k => { const pk = PREF[k]?.pick; return !!pk && !pk.single && PREF[k].type === "string" && pk.choices.length <= PICK_ROWS_MAX; };
const pickOn = k => String(state[k] ?? "").split(PREF[k].pick.join || ",").map(x => x.trim()).filter(Boolean);
function pickToggles(k, dis) {
  const on = pickOn(k), list = PREF[k].pick.choices.filter(c => !PICK_NEEDS[c.value] || inVersion(PICK_NEEDS[c.value]));
  const tog = (c, y) => design === "clean"
    ? `<button class="lt7" role="switch" data-lch="${esc(c.value)}" aria-checked="${y}" data-at="${y ? "r" : "l"}" data-tone="${y ? "pos" : "neg"}" ${dis} aria-label="${esc(c.label)}: ${y ? "On" : "Off"}"><i></i><span>Off</span><span>On</span></button>`
    : `<button class="sw" role="switch" data-lch="${esc(c.value)}" aria-checked="${y}" ${dis} aria-label="${esc(c.label)}"></button>`;
  return `<div class="ctl lch2 one" data-lst="${k}">${list.map(c => `<span class="lchc"><span class="lchn">${esc(c.label)}</span>${tog(c, on.includes(c.value))}</span>`).join("")}${PREF[k].pick.ordered ? `<span class="lchc"><span class="lchn">Order</span><button class="selbtn pickbtn" data-pickbtn="${k}" ${dis || (on.length < 2 ? "disabled" : "")} aria-haspopup="dialog" aria-label="Order of ${esc(shownTitle(k))}"><span>Change</span>${I("dragh")}</button></span>` : ""}</div>`;
}
const pickControl = (k, dis) => pickRows(k) ? pickToggles(k, dis) : `<div class="ctl"><button class="selbtn pickbtn" data-pickbtn="${k}" ${dis} aria-haspopup="dialog" aria-label="${esc(shownTitle(k))}: ${esc(pickSummary(k))}"><span>${esc(pickSummary(k))}</span>${I("expand")}</button></div>`;
// A list whose words are steps of one scale (Beginning, Middle, End; Small, Medium, Large; Left, Center, Right) keeps Morphe's
// order like a numbered one: "Extract video frame from" read Middle, Beginning, End with its default pulled first (Max,
// Dec 10: "just organize in the correct order and the default middle is in the middle of them")
const WORD_SCALES = [["beginning|start|first", "middle|center|centre", "end|last"], ["left", "center|centre|middle", "right"], ["top", "middle|center|centre", "bottom"],
  ["lowest|low", "medium|mid|normal|balanced", "high|highest"], ["small|smaller", "medium|normal|regular", "large|larger|big"], ["short|shorter", "medium|normal", "long|longer"],
  ["slow|slower", "normal|medium", "fast|faster"], ["thin|light", "regular|normal|medium", "bold|thick|heavy"], ["min|minimum|less", "max|maximum|more"]];
function wordScale(ents) {
  const words = ents.map(e => String(e.label).toLowerCase().split(/[^a-z]+/).filter(Boolean)[0] || "");
  return WORD_SCALES.some(sc => { const steps = words.map(w => sc.findIndex(st => st.split("|").includes(w))); const hit = steps.filter(i => i >= 0);
    return hit.length >= Math.min(3, ents.length) && hit.length * 2 > ents.length && hit.every((x, i) => !i || x > hit[i - 1]); });
}
// Theme backgrounds as colour swatches (Dec 11, Max, UX review: approved; "Dark yellow" said less than the colour, and 16
// text pills took about 430 px): a grid of round swatches with short names, the colour each theme shows (stories/misc.js
// themeColor); Material You ones carry a small M, they follow the wallpaper. Custom is a soft blended colour wheel
// ("the rainbow circle looks like it's from 2010. like more blended").
const SWATCHES = { morphe_theme_color_dark: { dark: true }, morphe_theme_color_light: { dark: false } };
const swatchName = l => String(l).replace(/^(Dark|Light)\s+(?=\S)/, "").replace(/^Material You\s*/i, "").replace(/^\((.*)\)$/, "$1").replace(/^./, c => c.toUpperCase()) || String(l);
function swatchGrid(k, ents, v, dis) {
  const dark = SWATCHES[k].dark;
  return `<div class="ctl swgrid">${ents.map(e => { const you = /^MATERIAL_YOU/.test(String(e.value)), custom = e.value === "CUSTOM";
    const c = custom ? "" : themeColor(dark, x => x === k ? e.value : state[x]), on = sameVal(e.value, v);
    return `<button class="opt swc${sameVal(e.value, defaults[k]) ? " def" : ""}${custom ? " swcustom" : ""}" data-set="${k}" data-val="${esc(e.value)}" aria-pressed="${on}" aria-label="${esc(e.label)}" ${dis}><span class="swd"${custom ? "" : ` style="--c:${c}"`}>${you ? '<i class="swm">M</i>' : ""}${on ? I("check", "swk") : ""}</span><span class="swl">${you ? "You · " : ""}${esc(swatchName(e.label))}</span></button>`; }).join("")}</div>`;
}
const SB_ORDER = ["skip", "skip-once", "manual-skip", "seekbar-only", "ignore"];
const sbAt = v => { const i = SB_ORDER.indexOf(String(v)); return i < 0 ? 2.5 : i; };
function controlFor(k) {
  const p = PREF[k]; const v = state[k]; const dis = !parentsOk(k) && !underMain(k) ? "disabled" : ""; // (greyed on the card: markUnder)
  let ents = entriesFor(k).filter(e => !(OFF_LIST.has(k) && e.value === "off"));
  // The default (the grey pill) always leads on the far left of a row of choices (Expandable
  // cards under videos, then Play next in queue type, whose default is Native queue). Lists that count
  // (speeds, qualities, sizes: most labels carry a number) keep their order, a default in the middle of a
  // scale would read wrong; so do the long ones drawn as a grid or a dropdown.
  // A default that turns the thing off (Disable) stays at the end where Morphe puts it (Hook/Greetings
  // had Disable first while every other SponsorBlock row ends with it).
  const offDef = ents.some(e => sameVal(e.value, defaults[k]) && OFF_CHOICE.test(String(e.label)));
  if (ents.length > 1 && ents.length <= 8 && !offDef && !sameVal(ents[0].value, defaults[k]) && ents.filter(e => /\d/.test(String(e.label))).length * 2 < ents.length && !wordScale(ents))
    ents = [...ents.filter(e => sameVal(e.value, defaults[k])), ...ents.filter(e => !sameVal(e.value, defaults[k]))];
  // SponsorBlock's segment categories: the same choices in the same place in every category, the default lit wherever it
  // is (Dec 11, Max, UX review: approved; "Skip automatically" was top right on Sponsor and top left on Hook)
  if (sbColor(k)) ents = [...ents].sort((a, b) => sbAt(a.value) - sbAt(b.value));
  if (OFF_LIST.has(k) && String(v) === "off") return "";
  // up to 8 choices: a row of pills; 9 to 16 (icon styles, theme colours, qualities): a 3-column grid
  // of pills built from the same entries, so it follows whatever list Morphe ships; more: a dropdown
  // a text with placeholders picked as choices (Discord's First line / Second line, TEMPLATE_CUSTOM): a last pill, Custom,
  // opens the text in the editor's text dialog and is the one lit while the text is none of the choices; the text
  // then shows under the pills in the same box as any text setting (a blank text is Morphe's default template)
  const tpl = TEMPLATE_CUSTOM.has(k), pv = tpl && !String(v ?? "").trim() ? defaults[k] : v, custom = tpl && !ents.some(e => sameVal(e.value, pv));
  if (SWATCHES[k] && ents.length) return swatchGrid(k, ents, v, dis);
  if (ents.length && ents.length <= 16) return `<div class="ctl optgrid">${ents.map(e => `<button class="opt${NEG_WORD.has(String(e.label)) ? " neg" : ""}${sameVal(e.value, defaults[k]) ? " def" : ""}${OFF_CHOICE.test(String(e.label)) ? " offw" : ""}" data-set="${k}" data-val="${esc(e.value)}" aria-pressed="${sameVal(e.value, pv)}" ${dis}><span class="ol">${esc(e.label)}${isNewVal(k, e.value) ? NEW_TAG : ""}</span></button>`).join("")}${tpl ? `<button class="opt tplcustom" data-set="${k}" data-txtbtn="${k}" aria-haspopup="dialog" aria-pressed="${custom}" ${dis}><span class="ol">Custom</span></button>` : ""}</div>` // .ol: the label sits over the gliding colour, the colour over the pill borders
    + (custom ? `<div class="ctl"><button class="selbtn txtbtn" data-txtbtn="${k}" ${dis} aria-haspopup="dialog" aria-label="${esc(shownTitle(k))}: ${esc(v ?? "")}"><span>${esc(v ?? "")}</span>${I("pencil")}</button></div>` : "");
  // more than 16: a button that opens the choices as one of the editor's own dialogs (the system's
  // dropdown was plain white in every design and had no pop-in), growing out of the button (openDialog)
  if (ents.length) { SEL_ENTS[k] = ents; const cur = ents.find(e => sameVal(e.value, v)); return `<div class="ctl"><button class="selbtn" data-selbtn="${k}" ${dis} aria-haspopup="listbox" aria-label="${esc(shownTitle(k))}"><span>${esc(cur ? cur.label : String(v ?? ""))}</span>${I("expand")}</button></div>`; }
  if (p.type === "integer" || p.type === "float" || p.type === "long") {
    const r = Object.entries(RANGES).find(([n]) => k.includes(n));
    // a range Morphe states in the description ("0-5000 ms", "(5-75)") makes a slider too, so a new
    // setting with one needs no entry here
    const sr = /\(?(\d+)\s*[-–]\s*(\d+)\s*(ms|dp|sp|%)?\)/.exec(String(p.summary || ""));
    // Morphe's own range and step (its SeekBarConfig, catalogue "range") win; the guesses below are for a
    // slider the catalogue does not know yet (correctness pass, caption size went to 300% here
    // while Morphe stops at 150%)
    const sb = p.range;
    if (sb || r || sr || /opacity|scale|strength|display_area/.test(k)) {
      const [min, max] = sb ? [sb.min, sb.max] : r ? r[1] : sr ? [Number(sr[1]), Number(sr[2])] : [0, 100], step = sb && sb.step > 0 ? sb.step : 1;
      return `<div class="ctl side whl">${wheelHTML(k, min, max, step, v, dis)}<input class="wsrc" type="range" min="${min}" max="${max}" step="${step}" value="${v}" data-set="${k}" style="--pct:${max > min ? Math.round((v - min) / (max - min) * 1000) / 10 : 0}%;--pf:${max > min ? Math.round((v - min) / (max - min) * 1000) / 1000 : 0}" ${dis} tabindex="-1" aria-hidden="true"><span class="val" data-val-of="${k}">${v}</span></div>`;
    }
    // a number without a stated range: the same wheel, open-ended or up to Morphe's own limit (LIMITS); a value
    // already outside stays on the wheel
    const st = p.type === "float" ? .05 : 1, n = Number(v) || 0, [lo, top] = LIMITS[k] || [0, Infinity], hi = typeof top === "function" ? top() : top;
    return `<div class="ctl side whl">${wheelHTML(k, Math.min(lo, n), Math.max(hi, n), st, n, dis)}<input class="wsrc" type="number" value="${v}" data-set="${k}" ${dis} tabindex="-1" aria-hidden="true" step="${st}"></div>`;
  }
  if (p.type === "string") {
    // Morphe opens the system file picker for these; the preview does the same (FILE_PICK: what each one takes)
    if (p.widget === "NonInteractivePreference" && /_file$/.test(k)) { const fp = FILE_PICK[k] || FILE_PICK.image; return `<div class="ctl side"><label class="opt filepick" ${dis ? 'aria-disabled="true"' : ""}>${I(fp.icon)}${v ? "Change " + fp.word : "Choose " + fp.word}<input type="file" accept="${fp.accept}" data-file="${k}" ${dis} hidden></label>${v ? `<span class="val">${esc(v)}</span>` : ""}</div>`; }
    if (isColor(k)) return `<div class="ctl side"><button class="colpill" data-color="${k}" style="--c:${colCss(v)}" ${dis} aria-label="${esc(shownTitle(k))}: ${esc(v)}"></button><span class="val" data-val-of="${k}">${esc(v)}</span></div>`;
    if (isListBox(k)) return listBox(k, dis);
    // Navigation buttons order, Toolbar buttons order: the buttons in their order, and a press opens Morphe's dialog
    // of drag handles (orderDialog; the description says to drag buttons, and there were none)
    // The pill sits in the middle of the card, and shows the whole bar: the parts Morphe can't move (Cast, Companion, Ghost
    // mode in the toolbar: menu items and added views, not the guide's buttons NavigationBarPatch.applyToolbarButtonsOrder
    // sorts) come first, faded, behind a line, as the bar draws them (fixedParts)
    if (ORDER_KEYS.has(k)) { const fx = fixedParts(k); return `<div class="ctl ordctl"><button class="selbtn ordbtn" data-ordbtn="${k}" ${dis} aria-haspopup="dialog" aria-label="${esc(shownTitle(k))}">${fx.length ? `<span class="ordfix" aria-hidden="true">${fx.map(i => I(i)).join("")}</span>` : ""}<span class="ordic">${orderRow(k).map(b => b.line ? `<i class="ordline"></i>` : b.words ? `<b>${b.words}</b>` : b.icon ? I(b.icon) : `<b>${esc(b.label.slice(0, 1))}</b>`).join("")}</span>${I("dragh")}</button></div>`; }
    // a text value (API endpoint, Submitter name): a box that opens the value in one of the editor's dialogs, grown
    // out of the box like every popup; the dialog rides up under the top bar while it has the keyboard (textDialog;)
    return `<div class="ctl"><button class="selbtn txtbtn" data-txtbtn="${k}" ${dis} aria-haspopup="dialog" aria-label="${esc(shownTitle(k))}: ${esc(v ?? "")}"><span>${esc(v ?? "")}</span>${I("pencil")}</button></div>`;
  }
  return "";
}
// Settings that hold a list as text, one entry per line (speeds, filter words, channel whitelists):
// one shared editor for all of them. Each entry is a chip with a remove button, and a field at the end
// adds one (Enter or +). It reads and writes exactly Morphe's format, the entries joined by new lines,
// so Morphe parses what it always did.
// Only a list of words, names or numbers becomes chips ("Edit video effects" in Miscellaneous,
// a setting this editor doesn't know that holds code, showed hundreds of removable pills of garbled code).
// Code, JSON objects, long lines or a very long list keep a plain text field (or Morphe's own editor, app-pre.js).
const LIST_MAX = 60;
// (a keyword in double quotes is a whole word, below: its own pair of quotes is not code)
const wordLine = s => { const t = s.replace(/^"(.*)"$/, "$1"); return t.length <= 80 && !/[{}<>;=\\`]|":|^\s*"|\b(function|return|var|const)\b/.test(t); };
// Morphe's word lists: what is typed there is a word, whatever it looks like ("return", "<3", "[mv]")
const WORD_LIST = /_filter_strings$|^morphe_(hide_keyword_content_phrases|music_playlist_words)$/;
const isListBox = k => {
  const words = WORD_LIST.test(k);
  if (PREF[k].type !== "string" || !(words || String(PREF[k].default ?? "").includes("\n") || /strings|phrases|speeds|whitelist|filter/.test(k))) return false;
  if (/_channel_whitelist$/.test(k)) return true;
  const v = String(state[k] ?? PREF[k].default ?? "");
  if (!words && /^\s*[[{]/.test(v)) return false; // JSON that isn't a channel whitelist
  const items = listItems(k, v);
  return items.length <= LIST_MAX && (words || items.every(wordLine));
};
const listNumeric = k => /speeds/.test(k);
// Channel whitelists are stored by Morphe as JSON ([{"id":"UC…","name":"Fjord & Timber"}]), not one per line.
// Their chips show the names and can be removed; channels are added from a video's ⋮ menu (Morphe needs the
// channel id), so they have no add field. Their format is kept exactly, so Morphe still parses it.
const listJSON = k => /_channel_whitelist$/.test(k);
function jsonEntries(v) { try { const a = JSON.parse(String(v || "[]")); return Array.isArray(a) ? a.filter(e => e && typeof e === "object") : []; } catch (e) { return []; } }
function listItems(k, from = state[k]) {
  if (listJSON(k)) return jsonEntries(from).map(e => String(e.name || e.id || "")).filter(Boolean);
  const v = String(from ?? "");
  // older or hand-typed values may use spaces or commas; Morphe's own default is one per line
  const parts = v.includes("\n") || !listNumeric(k) ? v.split("\n") : v.split(/[\s,]+/);
  return parts.map(x => x.trim()).filter(Boolean);
}
// A list whose Morphe description names its entries ("Enter a keyword or full name (e.g., Ask, Community,
// Hype, Listen)", Comments carousel filter) gets one toggle per name instead of typing, two to
// a line like a family of switches. Hide adds the name as its own line, Show takes that line out, so the value
// stays Morphe's newline list and Morphe matches it as before (title.contains, case as written). A line that
// was typed before (or in Morphe) and isn't one of the names gets a toggle of its own, so nothing is lost;
// one switched to Show keeps its toggle until the editor reloads. The names are read from the description, of
// the setting or of its parent, so a name Morphe adds there shows up on its own.
let lchPeek = null; // a list name just tapped ({ k, name, t }): its menu picture marks where that item sits
function setLchPeek(v) { return (lchPeek = v); } // set from another file
const lchOff = {}; // names switched to Show in this visit that aren't Morphe's: their toggles stay
// Menus whose filter takes the names of YouTube's own menu items, which Morphe's description does not list:
// the items those menus really have (YouTube's English names). LayoutComponentsFilter: the Library / You
// bottom menu hides an item whose name CONTAINS a line (hideAccountItem; Downloads is a video lockup the name
// can't reach, it has its own switch), the feed flyout menu one whose WHOLE name is a line, any case
// (isFlyoutMenuFiltered). toggles of the real items, no box to type in.
const LIST_NAMES = {
  morphe_hide_account_menu_filter_strings: ["Your videos", "Your movies", "Your clips", "Your courses", "Your Premium benefits", "Get YouTube Premium", "Purchases and memberships", "Time watched", "Your data in YouTube", "Help & feedback"],
  // Channel tab filter (as toggles): the tabs of a channel page; Morphe hides a tab whose name equals an entry
  // (LayoutComponentsFilter.hideChannelTab, any case). Community is the older name of Posts.
  morphe_hide_channel_tab_filter_strings: ["Home", "Videos", "Shorts", "Live", "Podcasts", "Courses", "Playlists", "Posts", "Community", "Store", "Releases", "Membership"],
  morphe_hide_feed_flyout_menu_filter_strings: ["Play next in queue", "Add to queue", "Save to Watch later", "Save to playlist", "Download video", "Share", "Not interested", "Don't recommend channel", "Report"],
};
// Switches of their own that hide an item of the same menu, drawn among the list's toggles at the item's place
// (Downloads sat apart under the Library / You bottom menu filter's toggles; Morphe keeps it a
// separate switch because the name filter can't reach that item). [name, switch, index in the names]
const LIST_SWITCHES = { morphe_hide_account_menu_filter_strings: [["Downloads", "morphe_hide_account_menu_downloads", 1]] };
// the list a switch is drawn in, while that list is drawn as toggles and the switch hangs under the same parents
// (Morphe 2.5.0-dev.8 made Downloads a switch of its own outside "Hide Library / You bottom menu": drawn in the
// list it would vanish while that menu switch is off, so it keeps its own row); else the switch keeps its own row
const sameParents = (k, x) => (PREF[k].parents || []).every(p => (PREF[x].parents || []).some(q => q.key === p.key));
const inlineSwOf = x => { for (const [k, l] of Object.entries(LIST_SWITCHES)) if (PREF[k] && PREF[x] && l.some(e => e[1] === x) && sameParents(k, x) && isListBox(k) && listNames(k)) return k; return null; };
function listNames(k) {
  if (LIST_NAMES[k]) return LIST_NAMES[k];
  const src = [PREF[k].summary, ...(PREF[k].parents || []).map(x => PREF[x.key]?.summary)].map(t => /\(e\.g\.,?\s*([^)]+)\)/i.exec(String(t || ""))).find(Boolean);
  return src ? src[1].split(",").map(x => x.trim().replace(/\.$/, "")).filter(Boolean) : null;
}
// lists Morphe matches in any case (LIST_NAMES above): a line typed in another case is that name's toggle, not a second one
const LCH_ANYCASE = new Set(["morphe_hide_channel_tab_filter_strings", "morphe_hide_feed_flyout_menu_filter_strings"]);
const lchHas = (k, list, t) => LCH_ANYCASE.has(k) ? list.some(x => x.toLowerCase() === t.toLowerCase()) : list.includes(t);
function listChoices(k, dis) {
  const names = listNames(k), items = listItems(k);
  const all = [...names, ...items.filter(t => !lchHas(k, names, t)), ...(lchOff[k] || []).filter(t => !lchHas(k, names, t) && !lchHas(k, items, t))];
  const tog = (t, on) => design === "clean"
    ? `<button class="lt7" role="switch" data-lch="${esc(t)}" aria-checked="${on}" data-at="${on ? "l" : "r"}" data-tone="${on ? "neg" : "pos"}" ${dis} aria-label="${esc(t)}: ${on ? "Hide" : "Show"}"><i></i><span>Hide</span><span>Show</span></button>`
    : `<button class="sw" role="switch" data-lch="${esc(t)}" aria-checked="${on}" ${dis} aria-label="Hide ${esc(t)}"></button>`;
  // long names (menu items) one to a line, so they are read whole instead of cut
  const one = all.reduce((n, t) => n + t.length, 0) / Math.max(1, all.length) > 12;
  const cells = all.map(t => `<span class="lchc"><span class="lchn">${esc(t)}</span>${tog(t, lchHas(k, items, t))}</span>`);
  // a menu item with a switch of its own (LIST_SWITCHES): the same toggle, bound to that switch (data-sw)
  (LIST_SWITCHES[k] || []).filter(([, x]) => inlineSwOf(x) === k).forEach(([t, x, i]) => { const on = !!state[x];
    const b = design === "clean"
      ? `<button class="lt7" role="switch" data-sw="${x}" aria-checked="${on}" data-at="${on ? "l" : "r"}" data-tone="${on ? "neg" : "pos"}" ${dis} aria-label="${esc(t)}: ${on ? "Hide" : "Show"}"><i></i><span>Hide</span><span>Show</span></button>`
      : `<button class="sw" role="switch" data-sw="${x}" aria-checked="${on}" ${dis} aria-label="Hide ${esc(t)}"></button>`;
    cells.splice(Math.min(i, cells.length), 0, `<span class="lchc" data-lchsw="${x}"><span class="lchn">${esc(t)}</span>${b}</span>`); });
  return `<div class="ctl lch2${one ? " one" : ""}" data-lst="${k}">${cells.join("")}</div>`;
}
function listChoose(k, t) {
  if (pickRows(k)) { const on = pickOn(k), before = state[k]; ensureMod(); touchSel(k); setPref(k, (on.includes(t) ? on.filter(x => x !== t) : [...on, t]).join(PREF[k].pick.join || ",")); return afterChange(k, before); }
  lchPeek = null;
  const had = listItems(k), items = had.filter(x => !lchHas(k, [t], x));
  if (items.length < had.length) { if (!listNames(k).includes(t)) (lchOff[k] ||= []).includes(t) || lchOff[k].push(t); }
  else { const names = listNames(k); items.push(t); items.sort((a, b) => (names.indexOf(a) + 1 || 1e3) - (names.indexOf(b) + 1 || 1e3)); }
  ensureMod(); touchSel(k); const before = state[k]; setPref(k, items.join("\n")); afterChange(k, before);
}
function listBox(k, dis) {
  if (!listJSON(k) && !listNumeric(k) && listNames(k)) return listChoices(k, dis);
  const items = listItems(k), num = listNumeric(k);
  const chips = items.map((t, i) => `<span class="lchip" data-t="${esc(t)}">${esc(t)}${num ? "×" : ""}<button class="lx" data-lx="${i}" ${dis} aria-label="Remove ${esc(t)}">${I("close")}</button></span>`).join("");
  // a channel whitelist (Morphe keeps channels by their ID): a channel's ID or link can be pasted here too
  // (there was no way to add one in the editor); the ⋮ menu of a video still adds by tapping
  if (listJSON(k)) return `<div class="ctl lst" data-lst="${k}">${chips}
    <span class="ladd"><input class="lin" data-lin="${k}" ${dis} placeholder="Channel link or ID" autocapitalize="off" spellcheck="false" aria-label="Add to ${esc(shownTitle(k))}"><button class="lplus" data-ladd="${k}" ${dis} aria-label="Add">${I("plus")}</button></span><span class="lhint">or from a video's ⋮ menu</span></div>`;
  return `<div class="ctl lst" data-lst="${k}">${chips}
    <span class="ladd"><input class="lin" data-lin="${k}" ${dis} placeholder="${num ? "Add speed" : "Add entry"}" ${num ? 'inputmode="decimal"' : ""} aria-label="Add to ${esc(shownTitle(k))}"><button class="lplus" data-ladd="${k}" ${dis} aria-label="Add">${I("plus")}</button></span></div>`;
}
// returns an error to show, or null once the entry is added
// The list editor moves (Custom filter, "this part of the UI is not animated"): a new entry grows out
// of the field it was typed in, a removed one shrinks away where it was, the others glide to their new places, and
// the field glides with them. One helper for every list of chips (filters, speeds, channel whitelists).
function listFlip(k, fn, added, removed) {
  const sel = `[data-lst="${CSS.escape(k)}"]`, box0 = document.querySelector(sel);
  if (!box0 || GLIDE_REDUCED.matches) return fn();
  const was = new Map(); box0.querySelectorAll(".lchip").forEach(c => was.set(c.dataset.t, c.getBoundingClientRect()));
  const add0 = box0.querySelector(".ladd")?.getBoundingClientRect(), gone = removed != null ? [...box0.querySelectorAll(".lchip")].find(c => c.dataset.t === removed) : null;
  const ghost = gone && (() => { const r = gone.getBoundingClientRect(), g = gone.cloneNode(true); g.removeAttribute("data-t"); g.classList.add("lghost"); g.querySelector("button")?.setAttribute("tabindex", "-1"); return { g, r }; })();
  const out = fn(); typingRebind(); // (a card lifted over the preview for typing stays up there, drawn again)
  const box = document.querySelector(sel); if (!box) return out;
  const spring = cssVar("--spring") || "ease-out", dur = 460;
  box.querySelectorAll(".lchip").forEach(c => {
    const r = c.getBoundingClientRect(), o = was.get(c.dataset.t);
    if (o) { const dx = o.left - r.left, dy = o.top - r.top; if (Math.abs(dx) + Math.abs(dy) > .5) c.animate([{ transform: `translate(${dx}px, ${dy}px)` }, { transform: "none" }], { duration: dur, easing: spring }); }
    else if (c.dataset.t === added && add0) { // out of the field
      const dx = add0.left + 11 - r.left, dy = add0.top + add0.height / 2 - (r.top + r.height / 2);
      c.animate([{ transform: `translate(${dx}px, ${dy}px) scale(.6)`, opacity: 0 }, { opacity: 1, offset: .35 }, { transform: "none", opacity: 1 }], { duration: dur + 80, easing: spring });
    }
  });
  const add1 = box.querySelector(".ladd"), r1 = add1?.getBoundingClientRect();
  if (add0 && r1) { const dx = add0.left - r1.left, dy = add0.top - r1.top; if (Math.abs(dx) + Math.abs(dy) > .5) add1.animate([{ transform: `translate(${dx}px, ${dy}px)` }, { transform: "none" }], { duration: dur, easing: spring }); }
  if (ghost) { // the removed entry shrinks where it was, over the others gliding in
    const br = box.getBoundingClientRect(), { g, r } = ghost;
    Object.assign(g.style, { position: "absolute", left: `${r.left - br.left}px`, top: `${r.top - br.top}px`, width: `${r.width}px`, height: `${r.height}px`, margin: 0, pointerEvents: "none", zIndex: 1 });
    if (getComputedStyle(box).position === "static") box.style.position = "relative";
    box.appendChild(g);
    g.animate([{ transform: "none", opacity: 1 }, { transform: "scale(.6)", opacity: 0 }], { duration: 240, easing: "cubic-bezier(.4,0,1,1)", fill: "forwards" }).onfinish = () => g.remove();
  }
  return out;
}
// an entry that is already there, or a speed out of range: the field shakes, the entry it matches pulses
function listNope(k, t) {
  const box = document.querySelector(`[data-lst="${CSS.escape(k)}"]`); if (!box || GLIDE_REDUCED.matches) return;
  box.querySelector(".ladd")?.animate([{ transform: "none" }, { transform: "translateX(-5px)" }, { transform: "translateX(4px)" }, { transform: "translateX(-2px)" }, { transform: "none" }], { duration: 320, easing: "ease-out" });
  const same = [...box.querySelectorAll(".lchip")].find(c => c.dataset.t === t || (listNumeric(k) && Number(c.dataset.t) === Number(String(t).replace(",", "."))));
  same?.animate([{ transform: "none", boxShadow: "0 0 0 0 transparent" }, { transform: "scale(1.08)", boxShadow: "0 0 0 2px var(--m-primary)", offset: .4 }, { transform: "none", boxShadow: "0 0 0 0 transparent" }], { duration: 520, easing: "ease-out" });
}
// Match whole words ("no toggle"). Morphe has no switch for it: a keyword in double quotes matches only
// whole words (KeywordContentFilter). The row gets a toggle that writes those quotes into Keywords to hide: On puts
// every keyword in quotes, and keywords added while it is on get them; Off takes them off. With every keyword quoted
// it reads On, so the list typed by hand on the phone shows the same. With no keywords yet it remembers the choice.
const WHOLE_WORDS = "morphe_hide_keyword_content_about_whole_words", KW_LIST = "morphe_hide_keyword_content_phrases";
let wwWanted = false;
const wwQuoted = t => t.length > 1 && t.startsWith('"') && t.endsWith('"');
function wholeWordsOn() { const it = PREF[KW_LIST] ? listItems(KW_LIST) : []; return it.length ? it.every(wwQuoted) : wwWanted; }
function setWholeWords(on) {
  wwWanted = on; tapFeel("tick");
  const it = PREF[KW_LIST] ? listItems(KW_LIST) : [];
  if (!it.length) return renderList();
  listSet(KW_LIST, it.map(t => on ? (wwQuoted(t) ? t : `"${t}"`) : wwQuoted(t) ? t.slice(1, -1) : t));
}
ROW_TOGGLES[WHOLE_WORDS] = { on: wholeWordsOn, flip: () => setWholeWords(!wholeWordsOn()) };
function wwToggle(k) {
  const on = wholeWordsOn(), t = esc(shownTitle(k));
  return design === "clean"
    ? `<button class="lt7" role="switch" data-sw="${k}" aria-checked="${on}" data-at="${on ? "r" : "l"}" data-tone="${on ? "pos" : "neg"}" aria-label="${t}: ${on ? "On" : "Off"}"><i></i><span>Off</span><span>On</span></button>`
    : `<button class="sw" role="switch" data-sw="${k}" aria-checked="${on}" aria-label="${t}"></button>`;
}
function listAdd(k, raw) {
  const t = String(raw).trim(); if (!t) { listNope(k, ""); return null; }
  const err = listAdd0(k, t); if (err) listNope(k, t); return err;
}
// the channel ID in what was pasted: UC and 22 more letters, alone or in a link (youtube.com/channel/UC...)
const channelIdIn = t => (/(?:^|\/channel\/|[^A-Za-z0-9_-])(UC[A-Za-z0-9_-]{22})(?![A-Za-z0-9_-])/.exec(String(t)) || [])[1] || null;
function listAdd0(k, t) {
  if (listJSON(k)) { // Morphe's own entries: {"id": channel ID, "name": channel name}; the name fills in once Morphe sees the channel
    const id = channelIdIn(t); if (!id) return /@/.test(t) ? "A @handle can't be read here: add it from a video's ⋮ menu, or paste the channel's link" : "Paste a channel link or ID (it starts with UC)";
    const es = jsonEntries(state[k]).filter(e => e.name || e.id); if (es.some(e => e.id === id)) return "Already in the list";
    es.push({ id, name: "" });
    listFlip(k, () => { ensureMod(); touchSel(k); const before = state[k]; setPref(k, JSON.stringify(es)); afterChange(k, before); }, id); return null;
  }
  const items = listItems(k);
  if (listNumeric(k)) { const n = Number(t.replace(",", ".")); if (!(n >= .05 && n <= 8)) return "Enter a speed between 0.05 and 8"; if (items.some(x => Number(x) === n)) return "Already in the list"; items.push(String(n).includes(".") ? String(n) : n.toFixed(1)); if (!/cycle/.test(k)) items.sort((a, b) => a - b); } // a cycle keeps its order: it is the order taps go through
  else { if (k === KW_LIST && wholeWordsOn() && !wwQuoted(t)) t = `"${t}"`; if (items.includes(t)) return "Already in the list"; items.push(t); }
  const shown = listNumeric(k) ? items.find(x => Number(x) === Number(t.replace(",", "."))) : t;
  listFlip(k, () => listSet(k, items), shown); return null;
}
function listRemove(k, i) {
  const t = listItems(k)[i];
  return listFlip(k, () => listRemove0(k, i), null, t);
}
function listRemove0(k, i) {
  if (!listJSON(k)) { const items = listItems(k); items.splice(i, 1); return listSet(k, items); }
  const es = jsonEntries(state[k]).filter(e => e.name || e.id); es.splice(i, 1);
  ensureMod(); touchSel(k); const before = state[k]; setPref(k, es.length ? JSON.stringify(es) : ""); afterChange(k, before);
}
function listSet(k, items) { if (listJSON(k)) { ensureMod(); touchSel(k); const before = state[k]; setPref(k, items.length ? JSON.stringify(items.map(n => ({ id: n, name: n }))) : ""); afterChange(k, before); return; }
  ensureMod(); touchSel(k); const before = state[k]; setPref(k, items.join("\n")); afterChange(k, before); } // (the keyboard stays away: typing again takes a new press on the box)
const whereOf = x => { const s = sectionOf(x); return s !== section ? ` (${esc(SECTIONS.find(z => z.id === s)?.title || "Miscellaneous")})` : ""; };
// a choice's name in the list the setting shows (the version's own choices first, then the catalogue's), so a rule naming
// two choices names both (Glass miniplayer said only "Minimal 2" was needed, though Minimal works too)
// what Morphe shows instead of the number at the end of a slider ("No limit", catalogue range.maxLabel / minLabel)
const rangeLabel = (k, v) => { const r = PREF[k]?.range; return r && (Number(v) === r.max ? r.maxLabel : Number(v) === r.min ? r.minLabel : "") || ""; };
const entryLabelOf = (x, v) => (entriesFor(x) || []).find(e => String(e.value) === v)?.label || (PREF[x].entries || []).find(e => String(e.value) === v)?.label;
// up to three settings by name, more as "“A” or 4 other settings" (the lock line stays short)
const fewNames = keys => keys.length > 3 ? `“${shownTitle(keys[0])}” or ${keys.length - 1} other settings` : keys.map(x => `“${shownTitle(x)}”`).join(" or ");
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export {
  controlFor,
  entryLabelOf,
  fewNames,
  fmtSum,
  inlineSwOf,
  isListBox,
  lchPeek,
  listAdd,
  listChoose,
  listItems,
  listJSON,
  listNames,
  listNumeric,
  listRemove,
  listSet,
  pickControl,
  rangeLabel,
  sameVal,
  setLchPeek,
  whereOf,
  wwToggle,
};
expose({
  FMT_FILL: () => FMT_FILL,
  HOLES: () => HOLES,
  KW_LIST: () => KW_LIST,
  LCH_ANYCASE: () => LCH_ANYCASE,
  LIMITS: () => LIMITS,
  LIST_MAX: () => LIST_MAX,
  LIST_NAMES: () => LIST_NAMES,
  LIST_SWITCHES: () => LIST_SWITCHES,
  PICK_NEEDS: () => PICK_NEEDS,
  PICK_ROWS_MAX: () => PICK_ROWS_MAX,
  RANGES: () => RANGES,
  SB_ORDER: () => SB_ORDER,
  SWATCHES: () => SWATCHES,
  WHOLE_WORDS: () => WHOLE_WORDS,
  WORD_LIST: () => WORD_LIST,
  WORD_SCALES: () => WORD_SCALES,
  channelIdIn: () => channelIdIn,
  controlFor: () => controlFor,
  dipMax: () => dipMax,
  entryLabelOf: () => entryLabelOf,
  fewNames: () => fewNames,
  fmtSum: () => fmtSum,
  holeWords: () => holeWords,
  inlineSwOf: () => inlineSwOf,
  isListBox: () => isListBox,
  jsonEntries: () => jsonEntries,
  lchHas: () => lchHas,
  lchOff: () => lchOff,
  lchPeek: () => lchPeek,
  listAdd: () => listAdd,
  listAdd0: () => listAdd0,
  listBox: () => listBox,
  listChoices: () => listChoices,
  listChoose: () => listChoose,
  listFlip: () => listFlip,
  listItems: () => listItems,
  listJSON: () => listJSON,
  listNames: () => listNames,
  listNope: () => listNope,
  listNumeric: () => listNumeric,
  listRemove: () => listRemove,
  listRemove0: () => listRemove0,
  listSet: () => listSet,
  pickControl: () => pickControl,
  pickOn: () => pickOn,
  pickRows: () => pickRows,
  pickToggles: () => pickToggles,
  rangeLabel: () => rangeLabel,
  sameParents: () => sameParents,
  sameVal: () => sameVal,
  sbAt: () => sbAt,
  setLchPeek: () => setLchPeek,
  setWholeWords: () => setWholeWords,
  swatchGrid: () => swatchGrid,
  swatchName: () => swatchName,
  whereOf: () => whereOf,
  wholeWordsOn: () => wholeWordsOn,
  wordLine: () => wordLine,
  wordScale: () => wordScale,
  wwQuoted: () => wwQuoted,
  wwToggle: () => wwToggle,
  wwWanted: () => wwWanted,
}, { lchPeek: v => (lchPeek = v), wwWanted: v => (wwWanted = v) });
