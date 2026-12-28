"use strict";
// The description sheet.
import "./sections.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { I, esc, ART, VIDEOS, thumb, av, C } from "../core.js";
import { PARTS } from "../parts.js";
import { SCENES, videoFrame } from "./shared.js";

const DESC = [
  ["hide_video_details_section", "Details", "1.2M views · 3 days ago · #cabin #norway"],
  ["hide_ai_generated_video_summary_section", "✦ Summary", "A two-week build of a 12 m² cabin using reclaimed pine."],
  ["hide_ask_section", "Ask", "Ask questions about this video"],
  ["hide_hype_points", "Hype", "2,410 points this week"],
  ["hide_key_concepts_section", "Key concepts", "Timber framing · Wood stove · Insulation"],
  [PARTS.description.chapters, "Chapters", "0:00 Intro · 2:14 Foundation · 7:40 Walls · 12:04 Stove"],
  ["hide_search_inside_this_video_section", "Search inside this video", "Find moments by keyword"],
  ["hide_transcript_section", "Transcript", "Follow along using the transcript"],
  ["hide_how_this_was_made_section", "How this was made", "Altered or synthetic content: No"],
  ["hide_corrections_section", "Corrections", "1:20 The wall is 2.4 m, not 2.6 m"],
  ["hide_attributes_section", "Music", "Northern Lights · Midnight Tapes"],
  ["hide_featured_links_section", "Featured links", "fjordtimber.no · Tool list"],
  ["hide_featured_videos_section", "Featured videos", "Part 1 · Part 2 · Roofing"],
  ["hide_featured_playlists_section", "Featured playlists", "Cabin build (14 videos)"],
  ["hide_featured_channels_section", "Featured channels", "Slow Rails · Darkroom Diaries"],
  ["hide_channel_links_section", "Channel links", "Instagram · Patreon"],
  ["hide_hashtag_section", "Hashtags", "#cabin #norway #woodworking"],
  ["hide_explore_section", "Explore", "Explore more in Woodworking"],
  ["hide_explore_course_section", "Course", "Timber framing basics · 8 lessons"],
  ["hide_course_progress_section", "Course progress", "Lesson 3 of 8 completed"],
  ["hide_quizzes_section", "Quiz", "Which joint holds the roof beam?"],
  ["hide_explore_podcast_section", "Podcast", "Fjord & Timber Talks"],
  ["hide_info_cards_section", "Info cards", "Featured items and the channel card"],
];
// Morphe's Info cards section is YouTube's infocards_section (DescriptionComponentsFilter): the featured
// videos, playlists, channels and links (compact_infocard lockups), the channel card's Subscribe button and
// its link buttons all sit inside it, which is why Morphe makes them its sub-settings (parentNot). Hiding
// it takes all of them away; each sub-setting hides only its own part.
const INFO_PARTS = ["hide_featured_videos_section", "hide_featured_playlists_section", "hide_featured_channels_section", "hide_featured_links_section", "hide_channel_links_section"];
// The description sheet as YouTube draws it: player on top, sheet with title, stats, text, then each
// section in its own shape (chapter strip, music row, chips, link rows, channel row at the end).
SCENES.description = () => {
  const H = (t, extra = "") => `<div style="display:flex;align-items:center;gap:6px;padding:14px 14px 8px"><b style="font-size:15px;flex:1">${t}</b>${extra}</div>`;
  const strip = items => `<div class="hs7" style="display:flex;gap:8px;padding:0 14px;overflow-x:auto;scrollbar-width:none">${items}</div>`;
  const linkRow = (icon, t, sub) => `<div style="display:flex;gap:12px;align-items:center;padding:6px 14px">${I(icon, "ico", 'style="fill:#aaa;flex:none"')}<div style="min-width:0"><div style="font-size:13px">${t}</div><div class="t2" style="color:#3ea6ff">${sub}</div></div></div>`;
  const btn = t => `<div style="margin:6px 14px 2px"><span class="chip" style="height:32px;background:transparent;border:1px solid #555;width:100%;justify-content:center">${t}</span></div>`;
  const SEC = {
    hide_video_details_section: () => `<div style="padding:4px 14px 6px"><div style="font-size:16px;font-weight:600;line-height:1.3">${esc(VIDEOS[0].t)}</div>
      <div style="display:grid;grid-template-columns:repeat(3,1fr);text-align:center;margin:12px 0 10px">${[["48K", "Likes"], ["1.2M", "Views"], ["14 Nov", "2026"]].map(([a, b]) => `<div><b style="font-size:16px">${a}</b><div class="t2">${b}</div></div>`).join("")}</div>
      <div style="font-size:13px;line-height:1.45">Two weeks, one 12 m² cabin and a lot of reclaimed pine. <span style="color:#3ea6ff">#cabin #norway</span></div></div>`,
    hide_ai_generated_video_summary_section: () => `<div style="margin:10px 14px 0;padding:10px 12px;border-radius:12px;background:linear-gradient(135deg,rgba(62,166,255,.14),rgba(180,120,255,.12))"><div style="display:flex;gap:6px;align-items:center;font-size:12px;font-weight:600">${I("spark", "ico", 'style="width:16px;height:16px"')}Summary</div><div style="font-size:12.5px;margin-top:4px;line-height:1.4">A two-week build of a 12 m² cabin using reclaimed pine, with a wood stove.</div></div>`,
    hide_ask_section: () => `<div style="padding:10px 14px 0"><span class="chip" style="height:32px;background:rgba(255,255,255,.1)">${I("spark")} Ask about this video</span></div>`,
    hide_hype_points: () => `<div style="display:flex;gap:10px;align-items:center;margin:10px 14px 0;padding:8px 12px;border-radius:12px;background:#2c2c2c">${I("fire", "ico", 'style="fill:#ff8a3d"')}<div><b style="font-size:13px">2,410 hype points</b><div class="t2">#4 in Woodworking this week</div></div></div>`,
    hide_key_concepts_section: () => H("Key concepts") + `<div style="display:flex;flex-wrap:wrap;gap:6px;padding:0 14px">${["Timber framing", "Wood stove", "Insulation", "Off-grid"].map(t => `<span class="chip" style="height:28px">${t}</span>`).join("")}</div>`,
    [PARTS.description.chapters]: () => H("Chapters", `<span class="t2">View all</span>`) + strip([["0:00", "Intro", 0], ["2:14", "Foundation", 3], ["7:40", "Walls", 4], ["12:04", "Stove", 6]].map(([t, n, i]) => `<div style="width:118px;flex:none">${thumb(i, "border-radius:8px")}<div style="font-size:12px;margin-top:4px">${n}</div><div class="t2" style="color:#3ea6ff">${t}</div></div>`).join("")),
    hide_search_inside_this_video_section: () => `<div style="margin:12px 14px 0;display:flex;align-items:center;gap:8px;height:36px;border-radius:18px;background:#2c2c2c;padding:0 12px;color:#aaa;font-size:13px">${I("search", "ico", 'style="width:18px;height:18px;fill:#aaa"')}Search inside this video</div>`,
    hide_transcript_section: () => H("Transcript") + `<div class="t2" style="padding:0 14px">Follow along using the transcript.</div>` + btn("Show transcript"),
    hide_how_this_was_made_section: () => H("How this was made") + `<div style="display:flex;gap:10px;padding:0 14px;align-items:flex-start">${I("info", "ico", 'style="fill:#aaa;flex:none"')}<div style="font-size:12.5px">Altered or synthetic content<div class="t2">Sound or visuals were not significantly edited or digitally generated.</div></div></div>`,
    hide_corrections_section: () => H("Corrections") + `<div style="padding:0 14px;font-size:12.5px"><span style="color:#3ea6ff">1:20</span> The wall is 2.4 m, not 2.6 m</div>`,
    hide_attributes_section: () => H("Music") + `<div style="display:flex;gap:10px;align-items:center;padding:0 14px"><div style="width:44px;height:44px;border-radius:6px;background:${ART[7]};flex:none"></div><div><div style="font-size:13px">Northern Lights</div><div class="t2">Midnight Tapes · Fjord Sessions</div></div></div>` + btn(`${I("music")} Music`),
    hide_featured_links_section: () => H("Featured links") + linkRow("link", "Tool list", "fjordtimber.no/tools") + linkRow("link", "Plans", "fjordtimber.no/plans"),
    hide_featured_videos_section: () => H("Featured videos") + strip([1, 2, 5].map(i => `<div style="width:140px;flex:none">${thumb(i, "border-radius:8px")}<div style="font-size:12px;margin-top:4px">${esc(VIDEOS[i].t.slice(0, 32))}…</div></div>`).join("")),
    hide_featured_playlists_section: () => H("Featured playlists") + `<div style="display:flex;gap:10px;padding:0 14px;align-items:center"><div style="width:120px;position:relative;flex:none">${thumb(4, "border-radius:8px")}<span class="dur">${I("plist", "ico", 'style="width:12px;height:12px;vertical-align:-2px"')} 14</span></div><div><div style="font-size:13px">Cabin build</div><div class="t2">Fjord & Timber · Playlist</div></div></div>`,
    hide_featured_channels_section: () => H("Featured channels") + strip([[1, "Slow Rails"], [3, "Darkroom Diaries"], [5, "Pocket Science"]].map(([i, n]) => `<div style="display:grid;justify-items:center;gap:4px;width:84px;flex:none">${av(i, 52)}<div style="font-size:11.5px;text-align:center">${n}</div></div>`).join("")),
    hide_channel_links_section: () => `<div class="hs7" style="display:flex;gap:8px;padding:6px 14px;overflow-x:auto;scrollbar-width:none">${["Videos", "About", "Instagram", "Patreon"].map(t => `<span class="chip" style="height:32px;flex:none;padding:0 16px;justify-content:center;background:transparent;border:1px solid #555">${t}</span>`).join("")}</div>`,
    hide_info_cards_section: () => INFO_PARTS.slice(0, 4).map(k => sec(DESC.find(d => d[0] === k))).join("")
      + `<div style="display:flex;align-items:center;gap:10px;padding:16px 14px 6px;margin-top:10px;border-top:1px solid #333">${av(0, 36)}<div style="flex:1;min-width:0"><div class="t1">${VIDEOS[0].c}</div><div class="t2">412K subscribers</div></div>
        ${C("hide_subscribe_button", `<span class="chip" style="background:#f1f1f1;color:#0f0f0f;height:30px">Subscribe</span>`)}</div>`
      + sec(DESC.find(d => d[0] === "hide_channel_links_section")),
    hide_hashtag_section: () => `<div style="padding:10px 14px 0;font-size:13px;color:#3ea6ff">#cabin #norway #woodworking #offgrid</div>`,
    hide_explore_section: () => H("Explore more") + `<div style="margin:0 14px;padding:10px 12px;border-radius:12px;background:#2c2c2c;display:flex;gap:10px;align-items:center">${I("tv")}<div style="font-size:13px">Woodworking<div class="t2">Topic</div></div></div>`,
    hide_explore_course_section: () => H("Course") + `<div style="margin:0 14px;padding:10px 12px;border-radius:12px;background:#2c2c2c;display:flex;gap:10px;align-items:center">${thumb(3, "width:72px;border-radius:6px;flex:none")}<div style="font-size:13px">Timber framing basics<div class="t2">8 lessons · Free</div></div></div>`,
    hide_course_progress_section: () => `<div style="margin:10px 14px 0"><div style="font-size:12.5px">Lesson 3 of 8 completed</div><div style="height:4px;border-radius:2px;background:#3a3a3a;margin-top:6px"><div style="width:37%;height:4px;border-radius:2px;background:#3ea6ff"></div></div></div>`,
    hide_quizzes_section: () => H("Quiz") + `<div style="margin:0 14px;padding:10px 12px;border-radius:12px;border:1px solid #444;font-size:13px">Which joint holds the roof beam?<div style="display:flex;gap:6px;margin-top:8px">${["Mortise", "Dovetail", "Lap"].map(t => `<span class="chip" style="height:28px">${t}</span>`).join("")}</div></div>`,
    hide_explore_podcast_section: () => H("Podcast") + `<div style="display:flex;gap:10px;padding:0 14px;align-items:center"><div style="width:52px;height:52px;border-radius:8px;background:${ART[6]};flex:none"></div><div style="font-size:13px">Fjord & Timber Talks<div class="t2">Podcast · 32 episodes</div></div></div>`,
  };
  function sec([k, t, b]) { return C(k, SEC[k] ? SEC[k]() : H(esc(t)) + `<div class="t2" style="padding:0 14px">${esc(b)}</div>`, { blk: 1 }); }
  return `<div style="background:#0f0f0f;height:350px;position:relative;overflow:hidden">
    <div style="height:84px;position:relative">${videoFrame(0)}</div>
    <div class="inner-scroll" style="position:absolute;left:0;right:0;top:70px;bottom:0;background:#212121;border-radius:14px 14px 0 0;overflow-y:auto;scrollbar-width:thin;padding-bottom:14px">
      <div style="width:36px;height:4px;border-radius:2px;background:#555;margin:8px auto 0"></div>
      <div style="display:flex;align-items:center;padding:6px 14px 2px;border-bottom:1px solid #333"><b style="font-size:17px;flex:1;padding:6px 0">Description</b>${I("close", "ico", 'style="width:20px;height:20px"')}</div>
      ${DESC.filter(d => !INFO_PARTS.includes(d[0])).map(sec).join("")}
    </div></div>`;
};
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { DESC };
expose({ DESC: () => DESC, INFO_PARTS: () => INFO_PARTS });
