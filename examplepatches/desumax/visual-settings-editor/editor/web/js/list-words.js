"use strict";
// Cards' words: hugging parts, descriptions in their shared form, typed lines.
import "./list-menu.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "./env.js";
import { TEXT, textOf } from "./text-plan.js";
import { esc, PREF, state, defaults, SHOWS_NOTHING_UNLESS, title, design, cleanOf, shownTitle } from "./core.js";
import { entriesFor } from "./stories/version.js";
import { KIDS } from "./stories/members.js";
import { fmtSum, sameVal, isListBox, listNumeric, listJSON, listNames } from "./list-controls.js";

// Many components are drawn as a wrapper around one card that carries its own margins. The outline,
// flash and ghost dashes belong to the card, not to the full-width wrapper, so move the card's margins
// (and its corner radius) onto the wrapper. Layout stays the same.
const MARGINS = ["marginTop", "marginRight", "marginBottom", "marginLeft"];
// Performance: every card is read first and changed after, so the preview is laid out once
// instead of once per card (a read after a change makes the browser redo the layout).
function hugComponents(root) {
  const moves = [];
  root.querySelectorAll(".c").forEach(c => {
    if (c.children.length !== 1 || c.childNodes.length > 1 && [...c.childNodes].some(n => n.nodeType === 3 && n.textContent.trim())) return;
    const ch = c.firstElementChild, cs = ch.style;
    if (!MARGINS.some(m => cs[m]) || c.style.padding || c.style.background) return;
    const own = getComputedStyle(ch);
    // an auto margin (a centred card) stays on the card: its computed px is only today's free room, and pinned on the
    // wrapper it left the card at the start of a wider place (Create button off centre in the navigation bar)
    moves.push([c, ch, MARGINS.map(m => cs[m] === "auto" ? "auto" : own[m]), own.borderTopLeftRadius]);
  });
  moves.forEach(([c, ch, ms, rad]) => {
    MARGINS.forEach((m, i) => { if (ms[i] && ms[i] !== "0px" && ms[i] !== "auto") { c.style[m] = ms[i]; ch.style[m] = "0px"; } });
    if (rad !== "0px") c.style.borderRadius = rad;
  });
  // a left-aligned card narrower than its block wrapper: shrink the wrapper to the card
  [...root.querySelectorAll(".c.blk, div.c")].filter(hugsNarrow).forEach(c => { c.style.width = "fit-content"; });
}
function hugsNarrow(c) {
  if (c.children.length !== 1 || c.style.width) return false;
  const r = c.getBoundingClientRect(), q = c.firstElementChild.getBoundingClientRect();
  if (!r.width || q.width > r.width - 6 || Math.abs(q.left - r.left) > 1) return false;
  const cs = getComputedStyle(c); return cs.display === "block" && !getComputedStyle(c.parentElement).display.includes("flex");
}
function hugWidth(c) { if (hugsNarrow(c)) c.style.width = "fit-content"; }

// a description as drawn: escaped, with Morphe's bold and italic parts kept (its HTML descriptions, boot.js)
// A list of short bullets ("• A" lines, six or more) is drawn in two columns (Horizontal shelves: "they
// should be all listed. perhaps in two column bullet points? for better readability and compactness")
const sumHtml = t => { const h = s => esc(s).replace(/&lt;(\/?)(b|i)&gt;/g, "<$1$2>"), L = String(t).split("\n"), i = L.findIndex(x => /^• /.test(x)), B = i < 0 ? [] : L.slice(i);
  return B.length >= 6 && B.every(x => /^• .{1,32}$/.test(x)) ? `${i ? h(L.slice(0, i).join("\n")) : ""}<ul class="cols2">${B.map((x, n) => `<li data-i="${n}">${h(x.slice(2))}</li>`).join("")}</ul>` : h(t); };
// Descriptions Morphe writes in code, not in the settings list (empty in the catalogue): worked out from the settings
// as Morphe does. Spoofing side effects: SpoofVideoStreamsSideEffectsPreference.updateUI, one bullet per side effect
// of the chosen client (its text was empty). WebView is taken as up to date, as on a normal phone.
const SPOOF_FX = { tracks: "'Audio Track' menu is missing", stable: "Stable volume is not available", av1: "No AV1 video codec", p720: "Quality may be limited to 720p", orig: "Force original audio is not available", vr: "Sign in to Android VR is required", fail: "Playback may fail at 1 minute", early: "Playback may end 1 second early", js: "If deobfuscation fails, playback may fail", immersive: "360° VR immersive mode is not available" };
// The Captions screen's About (CaptionsPatch: a ScreenInfoCategory of notes, one per section, each a title and a text): one
// note here, each section's title with the first sentence of its text (Dec 11, Max: it had no description and was drawn as a
// settings card). Community captions only where Morphe adds it (YouTube 21.15 and newer: its switch is there).
const CAPTION_ABOUT = [["Automatic visibility", "Choose whether captions follow YouTube, always appear, stay off, or appear only when audio is muted or unmuted."],
  ["Language preferences", "Arrange Preferred languages in priority order."], ["Bilingual captions", "Choose a Secondary language, then turn on Bilingual captions in the video’s Captions menu."],
  ["Stable caption blocks", "Enable Stable caption blocks to read supported automatic captions in complete blocks instead of frequently changing fragments."],
  ["Appearance and layout", "Open Customize captions, or Size and style in the player menu."],
  ["Publisher formatting", "Supported uploaded captions keep their fonts, relative text sizes, colors, transparency, backgrounds, text edges and placement, including differences within a line."],
  ["Community captions", "Enable community captions to find public tracks on NekoCap using the current video ID.", "morphe_community_captions"],
  ["Transcript export", "Enable Copy transcript under Advanced, then open the video’s transcript panel."],
  ["Playback modes", "Captions follow the player when you seek or switch to fullscreen."], ["Limitations", "Caption and translation availability depends on the video and the selected service."]];
const DYN_SUMMARY = {
  // Morphe's own words change with the choice (AiSearchTypePreference) and the catalogue holds none ("this option has no
  // description, is this regarding searching morphe settings?")
  morphe_settings_ai_search_type: () => { const v = String(state.morphe_settings_ai_search_type);
    return "For the search in Morphe's settings. " + (v === "GEMINI_NANO" ? "Describe what you want in your own words, Gemini Nano finds the settings on your phone" : v === "GEMMA_EMBEDDINGS" ? "Describe what you want in your own words, a downloaded Gemma model finds the settings on your phone" : "Finds settings by the words in their name and description"); },
  "morphe_captions_about_$section": () => CAPTION_ABOUT.filter(([, , need]) => !need || PREF[need]).map(([t, x]) => `• ${t}: ${x}`).join("\n"),
  // App name on Custom ("this must be made clear when pressing but patching was not done, otherwise it
  // silently does nothing"): Custom is the name given in the "App name" patch option while patching
  // (BaseCustomBrandingPatch customName); without one Morphe leaves Custom out of its list. In the app, where the
  // launcher has that name (MorpheApp.icon("label")), nothing needs saying.
  morphe_custom_branding_name: () => {
    const k = "morphe_custom_branding_name", e = entriesFor(k), last = e[e.length - 1];
    if (!last || !/^custom$/i.test(String(last.label)) || !sameVal(state[k], last.value)) return "";
    let live = ""; try { if (window.MorpheApp && typeof MorpheApp.icon === "function") live = String(MorpheApp.icon("label", String(last.value)) || ""); } catch { /* an older app */ }
    return live ? "" : "Custom uses the name typed into the \u201cApp name\u201d patch option in Morphe Manager while patching. Without one, patch again with a name: Morphe offers Custom only then.";
  },
  morphe_spoof_video_streams_about: () => {
    const c = String(state.morphe_spoof_video_streams_client_type ?? defaults.morphe_spoof_video_streams_client_type ?? "");
    const fx = c === "ANDROID_CREATOR" ? ["tracks", "stable", "av1", "p720", "orig"] : /^ANDROID_(VR|XR)_DASH$/.test(c) ? ["tracks", "stable", "vr"]
      : /^ANDROID_(VR|XR)_/.test(c) ? ["stable", "vr"] : /^VISIONOS_/.test(c) ? ["fail", "early"] : /^(TV_|MWEB$|WEB$)/.test(c) ? ["js"] : [];
    if (!/^ANDROID_(VR|XR)_/.test(c)) fx.push("immersive"); // (ClientType.supportsVRImmersiveMode: the VR and XR clients)
    return fx.map(f => "• " + SPOOF_FX[f]).join("\n");
  },
};
// (v: the words for another value than today's, list-fit.js)
function summaryFor(k, v = state[k]) { const p = PREF[k];
  // the engine's words for the clean design (text-plan.js): a description for each state of a switch, or one in place
  // of Morphe's; they already say which state they describe, so no "Off:" goes in front (cleanSum)
  const tp = design === "clean" && textOf(k);
  if (tp && p.type === "boolean" && (tp.on != null || tp.off != null)) return fmtSum(k, (v ? tp.on : tp.off) ?? tp.on ?? tp.off);
  if (tp && tp.summary != null) return fmtSum(k, tp.summary);
  if (DYN_SUMMARY[k] && !p.summary) return DYN_SUMMARY[k]();
  // a list drawn as toggles (listChoices): Morphe's "Enter ... separated by new lines" would ask for typing
  if (p.type === "string" && isListBox(k) && !listJSON(k) && !listNumeric(k) && listNames(k)) return ""; // name lists carry no explanation line (menu items, then the carousel filter)
  if (p.type === "boolean") { const n = design === "clean" && TEXT.norm && normSum(k); if (n) return fmtSum(k, n); return cleanSum(k, fmtSum(k, typedLinesOut(k, (v ? p.summaryOn : p.summaryOff) || p.summary || ""))); } return fmtSum(k, p.summary || ""); }
// The clean design's one shared form for a switch's description ("not one per toggle state ... the
// normalization should be standardized ... a common or shared logic"; "refine logic for future new settings to get a
// seamless conversion"). ONE description that reads true under both positions of the toggle, built from Morphe's words
// by the card's class, so a new or renamed setting converts by itself:
//   Show | Hide ("Hide X"):  the part and where it is: no Hides / Shows in front, except where the verb carries a
//                            comparison ("Show the resolution ... instead of a label": review 1, it lost clarity)
//   On | Off ("Disable X"):  what On keeps, no negation: "Prevents A from B-ing" -> "A B-ing", "Disables / Stops the A" -> "The A"
//   Off | On (others):       what On does: no Enables / "When on," in front
// Kept for all ("I did not like you removing details on the off state, when it's mentioned originally";
// "turn this off instruction is critical to keep"): Morphe's sentences about the Off state stay, as "When off, ...".
// Review 2 ("We need to try to maintain the original description, just reorganize/optimize it"; "original is
// better" x3): Morphe's own phrasing stays where it already reads fine (", disable to swap" is kept as it is;
// "off-screen" is not reworded; a comparison is not touched).
// Plain words (review 1: "horizontally" -> "sideways" was liked): PLAIN_WORDS. A long inline list ("such as A, B, ...")
// becomes bullets, drawn in two columns (sumHtml; review 1, Horizontal shelves). Returns null when the words fit no
// rule: the card keeps today's text and the engine (textcheck.js) flags it for written words.
const capFirst = t => t.charAt(0).toUpperCase() + t.slice(1);
const PLAIN_WORDS = [[/\bhorizontally\b/gi, "sideways"], [/\bvertically\b/gi, "up or down"], [/\bupwards\b/gi, "up"], [/\bdownwards\b/gi, "down"]];
// a warning tacked on with ", which may ..." is its own sentence (Double-tap chapter skip: "the
// sentences being connected makes it seem it's a continuation of the toggle function, when it's more of a warning")
const warnApart = t => t.replace(/,\s*which (may|might|can|could) /i, (m, v) => `. ${capFirst(v.toLowerCase())} `);
const plainWords = t => PLAIN_WORDS.reduce((s, [re, w]) => s.replace(re, m => m[0] === m[0].toUpperCase() ? capFirst(w) : w), t);
const listBullets = t => { const m = /^(.*?)\s+such as\s+(.+?)\.?$/i.exec(t); if (!m) return t; const items = m[2].split(/,\s*(?:and\s+)?|\s+and\s+/).map(x => x.trim()).filter(Boolean);
  return items.length >= 6 && items.every(x => x.length <= 32) ? `${m[1]}:\n${items.map(x => "• " + x).join("\n")}` : t; };
// the list's lead drops when it only repeats the card's title ("Horizontal shelves:" under "Horizontal shelves")
const dropTitleLead = (k, t) => { const L = t.split("\n"); return L.length > 1 && /^• /.test(L[1]) && L[0].replace(/:$/, "").toLowerCase() === String(shownTitle(k)).toLowerCase() ? L.slice(1).join("\n") : t; };
// A setting that works only with one of YouTube's own settings ("This setting only works if autoplay is turned off.
// You can change it in YouTube: Settings → … → Autoplay next video") is locked by that setting (core.js ytAppRules,
// whose lock line and tooltip name it), so the clean description drops the sentence once the lock carries it
// (Hide end screen suggested video; text check, review 1).
const YT_NEED_LINES = /\s*[^\n]*\bonly works if [^.\n]+? is turned (?:on|off)\b[\s\S]*?change it in YouTube:[^\n]*(?:\n[^\n]*(?:→|->)[^\n]*)?/i;
const ytNeedOut = (k, t) => (SHOWS_NOTHING_UNLESS[k] && SHOWS_NOTHING_UNLESS[k].yt ? t.replace(YT_NEED_LINES, "").trim() : t);
function normSum(k) {
  const p = PREF[k], c = cleanOf(k); let t = ytNeedOut(k, typedLinesOut(k, p.summary || ""));
  if (!c || !t || p.summaryOn || p.summaryOff || t.includes("\n")) return null;
  t = t.replace(/^(when (on|enabled)|if (on|enabled)),\s*/i, "").replace(/\bif (turned )?(off|disabled),/gi, "when off,")
    .replace(/(^|\.\s+)when off,/g, (m, a) => a + "When off,").trim().replace(/\s*\.$/, "");
  if (!t) return null;
  const done = x => dropTitleLead(k, listBullets(plainWords(warnApart(capFirst(x)))));
  let m;
  // a sentence that compares ("... on two lines instead of one") stays as the clean design shows it today
  // (Show resolution lost clarity without its verb, Show full video title read better without "Shows")
  if (/\b(instead of|rather than)\b/i.test(t)) return null;
  if (c.labels.includes("Hide")) return (m = /^(hides|shows|hide|show)\s+(.+)/i.exec(t)) ? done(m[2]) : done(t);
  if (c.labels[0] === "On") {
    if ((m = /^(?:prevents|disables|stops|blocks)\s+(.+?)\s+from\s+((?:\w+ly\s+)?\w+ing\b.*)$/i.exec(t))) return done(`${m[1]} ${m[2]}`);
    if ((m = /^prevents\s+(\w+ing\b.*)$/i.exec(t))) return done(m[1]);
    if ((m = /^(?:disables|stops|removes)\s+(the\s+.+)$/i.exec(t)) && !/\b(not|never|no)\b/i.test(m[1])) return done(m[1]);
    return null; // "Keeps ...", "Plays the original ...": written words (text plan)
  }
  return (m = /^enables\s+(.+)/i.exec(t)) ? done(m[1]) : done(t);
}
// A switch whose list under it is drawn as toggles (listChoices) drops the lines that say how to type its entries
// ("• Enter a keyword or full name (e.g., Ask, ...)" on Comments carousel filter); a single line left
// loses its bullet
const namedKid = k => (KIDS[k] || []).some(x => PREF[x].type === "string" && isListBox(x) && !listJSON(x) && !listNumeric(x) && listNames(x));
function typedLinesOut(k, t) {
  if (!t || !namedKid(k)) return t;
  const ls = String(t).split("\n").filter(l => !/^\s*[\u2022\u00b7]?\s*(Enter|Type|Add)\b/i.test(l));
  return (ls.filter(l => l.trim()).length === 1 ? ls.map(l => l.replace(/^\s*[\u2022\u00b7]\s*/, "")) : ls).join("\n");
}
// "Disable X" reads "X" in the clean design, with On on the left and Off on the right, but Morphe's
// description still tells what turning it on does ("Disables playlist and live chat panels from opening
// automatically" under "Player popup panels: On | Off" said the opposite of the toggle; again).
// One rule for every such setting: the description names the state it describes ("Off: disables ...").
// A setting with its own On and Off descriptions keeps them.
// A description that says what the switch prevents by doing something ("Prevents dragging ...") reads as what
// On allows instead, with no state in front (remove the "Off" tag from Drag and drop and Horizontal
// drag gesture). Others ("Prevents feeds from refreshing ...") would not read right turned round, and keep it.
// A title whose Hide or Show went to its toggle ("Live streams: Hide | Show") drops the same word from the start of
// its description too: "Hides videos that are live now ..." reads "Videos that are live now ..." ("a pass
// on the descriptions to reduce redundancies like hide on the clean design which moves it to the toggle").
function cleanSum(k, t) {
  const p = PREF[k], c = design === "clean" && cleanOf(k);
  if (t && c && c.labels.includes("Hide") && c.title !== title(k)) { const m = /^(?:hides|shows)\s+(\S)/i.exec(t); return m ? m[1].toUpperCase() + t.slice(m[0].length) : t; }
  if (!t || !c || c.labels[0] !== "On" || p.summaryOn || p.summaryOff) return t;
  if (/^prevents [a-z]+ing\b/i.test(t)) return "Allows " + t.replace(/^prevents\s+/i, "");
  return `${c.labels[1]}: ${t.charAt(0).toLowerCase()}${t.slice(1)}`;
}
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { hugComponents, hugWidth, sumHtml, DYN_SUMMARY, summaryFor, typedLinesOut, cleanSum };
expose({ MARGINS: () => MARGINS, hugComponents: () => hugComponents, hugsNarrow: () => hugsNarrow,
  hugWidth: () => hugWidth, sumHtml: () => sumHtml, SPOOF_FX: () => SPOOF_FX, CAPTION_ABOUT: () => CAPTION_ABOUT,
  DYN_SUMMARY: () => DYN_SUMMARY, summaryFor: () => summaryFor, capFirst: () => capFirst,
  PLAIN_WORDS: () => PLAIN_WORDS, warnApart: () => warnApart, plainWords: () => plainWords,
  listBullets: () => listBullets, dropTitleLead: () => dropTitleLead, YT_NEED_LINES: () => YT_NEED_LINES,
  ytNeedOut: () => ytNeedOut, normSum: () => normSum, namedKid: () => namedKid, typedLinesOut: () => typedLinesOut,
  cleanSum: () => cleanSum },
  { hugComponents: v => (hugComponents = v), hugsNarrow: v => (hugsNarrow = v), hugWidth: v => (hugWidth = v),
  summaryFor: v => (summaryFor = v), normSum: v => (normSum = v), typedLinesOut: v => (typedLinesOut = v),
  cleanSum: v => (cleanSum = v) });
