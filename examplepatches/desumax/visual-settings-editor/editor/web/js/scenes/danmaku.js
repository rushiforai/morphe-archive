"use strict";
// Flying comments.
import "./ambient.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { esc, slid, V, C } from "../core.js";
import { SCENES, videoFrame } from "./shared.js";
import { cssColor } from "../stories/playback.js";

const DANMAKU = ["8888888", "the stove!!", "cosy", "草", "need this cabin", "wow the view", "who else is here in 2026", "beautiful", "the snow sound", "lol", "this is so calming", "ASMR vibes"];
// What the comment settings change (NiconicoCommentsController): Comment filter (NiconicoCommentFilter: Text only
// strips the emojis and drops a comment left empty, Emoji only keeps the comments that are only emojis), Comment font
// color (regular comments), Translate comments (NiconicoCommentTranslator: comments in another language, not in Excluded
// languages, in Translation language, written as Translation style says). A few comments here carry emojis or another
// language for it; each comment is [text, its language, its meaning in English, other languages].
const DANMAKU_MORE = [["🔥🔥🔥", "", ""], ["so cosy ❄️", "", ""], ["きれい", "ja", "beautiful", { ko: "아름다워", es: "precioso", de: "wunderschön", fr: "magnifique" }],
  ["😍", "", ""], ["qué paz", "es", "so peaceful", { ja: "穏やか", ko: "평화로워", de: "so friedlich", fr: "si paisible" }], ["진짜 좋다", "ko", "really nice", { ja: "本当にいい", es: "muy bonito", de: "echt schön", fr: "vraiment bien" }]];
const EMOJI_RUN = /(?:\p{Extended_Pictographic}|\uFE0F|\u200D)+/gu;
// (mark: what the translated words are wrapped in, for their own color)
function danmakuShown(mark = x => x) {
  const filter = String(V("morphe_niconico_comments_filter") || "ALL"), tr = !!V("morphe_niconico_comments_translate");
  let to = String(V("morphe_niconico_comments_translate_language") || "default"); if (to === "default") to = "en";
  const skip = new Set(String(V("morphe_niconico_comments_translate_exclude") || "").split(",").map(x => x.trim().toLowerCase()).filter(Boolean));
  const style = String(V("morphe_niconico_comments_translate_style") || "TRANSLATED_ONLY");
  const all = []; DANMAKU.forEach((t, i) => { all.push([t, "", ""]); if (i % 2 && DANMAKU_MORE[i >> 1]) all.push(DANMAKU_MORE[i >> 1]); });
  return all.map(([t, lang, en, more]) => {
    const bare = t.replace(EMOJI_RUN, "").replace(/\s+/g, " ").trim(), emojiOnly = !bare;
    if (filter === "TEXT_ONLY") { if (emojiOnly) return null; t = bare; } else if (filter === "EMOJI_ONLY" && !emojiOnly) return null;
    if (tr && lang && lang !== to && !skip.has(lang)) { const x = to === "en" ? en : (more && more[to]) || en; t = style === "ORIGINAL_AND_TRANSLATED" ? `${t} ${mark(`(${x})`)}` : style === "TRANSLATED_AND_ORIGINAL" ? `${mark(`(${x})`)} ${t}` : mark(x); }
    return t;
  }).filter(x => x != null);
}
const danmakuClock = { phase: 0, last: 0, period: 1 };
SCENES.danmaku = () => {
  const on = !!V("morphe_niconico_comments");
  const fs = slid("morphe_niconico_comments_font_size");
  const op = slid("morphe_niconico_comments_opacity") / 100;
  const area = slid("morphe_niconico_comments_display_area") / 100;
  const dur = slid("morphe_niconico_comments_travel_duration");
  const lanes = Math.max(1, Math.floor(203 * area / (fs * .8)));
  // Keep the flight position across re-renders: phase advances with time at the old speed,
  // so changing size, opacity, area or duration never restarts the comments.
  const period = dur * .55, now = performance.now();
  if (danmakuClock.last) danmakuClock.phase += (now - danmakuClock.last) / 1000 / danmakuClock.period;
  danmakuClock.last = now; danmakuClock.period = period;
  // Translated text color (NiconicoCommentTranslator, ChatTranslator.getTextColor): none keeps the comment's own color
  const pick = String(V("morphe_niconico_comments_translate_text_color") || "none"), trInk = pick === "none" ? "" : cssColor(pick === "custom" ? V("morphe_niconico_comments_translate_color") || "#38BDF8" : pick);
  const tinted = t => esc(t).replace("\u0001", `<span style="color:${trInk}">`).replace("\u0002", "</span>");
  const shown = danmakuShown(trInk ? x => `\u0001${x}\u0002` : undefined), ink = /^#[0-9a-f]{6}$/i.test(String(V("morphe_niconico_comments_font_color"))) ? String(V("morphe_niconico_comments_font_color")) : "#fff";
  const items = on ? shown.map((t, i) => { const f = (danmakuClock.phase + i * 1.7 / shown.length) % 1; return `<span style="position:absolute;white-space:nowrap;left:100%;top:${(i % lanes) * fs * .8}px;font-size:${fs * .6}px;font-weight:700;color:${ink};text-shadow:0 0 2px #000,0 0 2px #000;animation:fly ${period}s linear ${-f * period}s infinite">${tinted(t)}</span>`; }).join("") : "";
  return `<div class="video">${videoFrame(0)}<div class="scrim" style="opacity:.15"></div>
    <style>@keyframes fly{from{transform:translateX(0)}to{transform:translateX(calc(-360px - 100%))}}</style>
    ${C("niconico_comments", `<div style="position:absolute;left:0;right:0;top:0;height:${area * 100}%;overflow:hidden;opacity:${op};outline:${on ? "1px dashed rgba(255,255,255,.18)" : "0"}">${items}</div>`, { style: "position:absolute;inset:0", also: "niconico_comments_display_area" })}
    ${on ? "" : `<div class="demo-label">Flying comments are off</div>`}
  </div>`;
};
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
expose({ DANMAKU: () => DANMAKU, DANMAKU_MORE: () => DANMAKU_MORE, EMOJI_RUN: () => EMOJI_RUN,
  danmakuShown: () => danmakuShown, danmakuClock: () => danmakuClock },
  { danmakuShown: v => (danmakuShown = v) });
