"use strict";
// Demos and stories added later: comments, channel, description, watch page, Shorts, action bar.
import "./seekbar.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { $ } from "../dom.js";
import { P, I, esc, ART, AV, VIDEOS, thumb, av, def, selected, V, entryLabel, C } from "../core.js";
import { ICON_STYLES } from "../iconstyles.js";
import { SCENES, SCENE_SEL, videoFrame } from "../scenes/shared.js";
import { SCN_HOLD, scen, part7, devBand, device, playerArea, scStretch, situation, later, at, fingerTo,
  tapF } from "../stories/kit.js";
import { speedList } from "../stories/version.js";
import { keepPillIn } from "../stories/fullscreen.js";
import { demoStep, dT, onDemoStop, label, finger, place, hideF, tapAt, showPill } from "./engine.js";
import { DEMOS, swipeZones, zonePulse } from "./gestures.js";
import { sb7, x7, flashX7, fingerOn, pb7, acts7 } from "../stories/kit-more.js";
import { popOrigin } from "../interactions.js";

// ------------------------------------------------------------------ section membership
let MEMBERS = {};
function setMEMBERS(v) { return (MEMBERS = v); } // set from another file
// ------------------------------------------------------------------ round 7 additions
Object.assign(DEMOS, {
  // The + button opens the segment editor and the like button the voting menu. Each panel opens once
  // (the finger taps its button) and stays while the setting is selected; the rounds only move the
  // highlight through its steps. It used to be drawn again every round, so it popped in, bounced and
  // shifted every 1.5 s (reported before).
  morphe_sb_create_new_segment(on) { sbPanel("morphe_sb_create_new_segment", on); },
  morphe_sb_create_new_segment_step() { sbPanel("morphe_sb_create_new_segment_step", true); },
  morphe_sb_voting_button(on) { sbPanel("morphe_sb_voting_button", on); },
});
function sbPanel(k, on) {
  const st = $("stage").firstElementChild; if (!st) return;
  const vote = k === "morphe_sb_voting_button", btnKey = vote ? "morphe_sb_voting_button" : "morphe_sb_create_new_segment";
  if (!on) { st.querySelectorAll(".sbedit").forEach(n => n.remove()); label(vote ? "The voting button is hidden" : "The 'Create new segment' button is hidden", true, 1300); return; }
  const step = Number(V("morphe_sb_create_new_segment_step")) || 150;
  let ed = st.querySelector(`.sbedit[data-for="${btnKey}"]`);
  if (!ed) {
    st.querySelectorAll(".sbedit").forEach(n => n.remove());
    ed = document.createElement("div"); ed.className = "sbedit"; ed.dataset.for = btnKey;
    const ic = n => I(n, "ico", 'style="width:14px;height:14px"');
    // voting (SponsorBlockUtils): the button lists the video's segments first; the vote options come for the one picked
    ed.innerHTML = vote
      ? `<span class="chip">Sponsor 0:30 to 1:10</span><span class="chip">Intro 0:00 to 0:12</span>`
      : `<span class="chip" data-s="minus">${ic("prev")} −${step} ms</span><span class="chip" data-s="start">Start <b class="sbt">1:30.000</b></span><span class="chip" data-s="end">End …</span><span class="chip" data-s="plus">+${step} ms ${ic("next")}</span><span class="chip" data-s="pub">${ic("arrow")} Publish</span>`;
    ed.style.visibility = "hidden"; st.appendChild(ed);
    const btn = st.querySelector(`[data-k="${btnKey}"] .pbtn`), f = finger();
    if (btn && f) { const sr = $("stage").getBoundingClientRect(), r = btn.getBoundingClientRect(); tapAt(r.left - sr.left + r.width / 2, r.top - sr.top + r.height / 2); }
    dT(() => { ed.style.visibility = ""; ed.animate([{ opacity: 0, transform: "translateY(-4px)" }, { opacity: 1, transform: "none" }], { duration: 200, easing: "cubic-bezier(.2,0,0,1)" }); }, 220);
    onDemoStop(() => ed.remove());
  }
  const chips = [...ed.querySelectorAll(".chip")], n = demoStep;
  const lit = i => chips.forEach((c, j) => { c.style.transition = "background .2s, color .2s"; c.style.background = j === i ? "#3ea6ff" : ""; c.style.color = j === i ? "#000" : ""; });
  if (vote) {
    const ic = n => I(n, "ico", 'style="width:14px;height:14px"');
    ed.innerHTML = n % 2 ? `<span class="chip">${ic("like")} Upvote</span><span class="chip">${ic("dislike")} Downvote</span><span class="chip">Change category</span>` : `<span class="chip">Sponsor 0:30 to 1:10</span><span class="chip">Intro 0:00 to 0:12</span>`;
    const cs = [...ed.querySelectorAll(".chip")]; cs.forEach((c, j) => { c.style.background = j === 0 ? "#3ea6ff" : ""; c.style.color = j === 0 ? "#000" : ""; });
    return;
  }
  if (k === "morphe_sb_create_new_segment_step") {
    const plus = n % 2 === 0, t = ed.querySelector(".sbt"), ms = 30000 + (plus ? step : -step);
    lit(plus ? 3 : 0); if (t) t.textContent = `1:${String(Math.floor(ms / 1000)).padStart(2, "0")}.${String(ms % 1000).padStart(3, "0")}`;
    label(`${plus ? "+" : "−"}${step} ms: the start moves by one step`, false, 1300); return;
  }
  lit([1, 2, 4][n % 3]); label(["Mark where the segment starts", "Mark where it ends", "Publish it to SponsorBlock"][n % 3], false, 1300);
}
// Shared pieces for small "phone" scenarios: a page made of rows, a toast, a sheet.
const pageRows = (rows) => `<div class="pg7" style="position:absolute;inset:0;background:#0f0f0f;padding:6px;display:grid;grid-template-columns:minmax(0,1fr);grid-auto-rows:max-content;gap:5px;align-content:start;font-size:7px;color:#ddd">${rows}</div>`;
const bar7 = (w = 100, c = "#2a2a2a", h = 6) => `<i style="display:block;height:${h}px;width:${w}%;border-radius:3px;background:${c}"></i>`;
const cmt7 = (i, txt) => `<div class="cm7" style="display:flex;gap:4px;align-items:flex-start;padding:3px;border-radius:4px;transition:background .2s"><span style="width:12px;height:12px;border-radius:50%;background:${AV[i % AV.length]};flex:none"></span><span style="line-height:1.3">${txt}</span></div>`;
// A message in a pair of landscape phones goes under its phone, in the empty room there, instead of over the video
// (Comments that would overlap: no reason to put the black pills inside the two displays when there is so
// much empty space underneath). It stays linked to a hidden stand-in inside the phone, so a story that clears the
// phone's messages (.t7) clears it too.
const UNDER_MIN = 24; // px of room under the phone that a message needs
function underSide(dev) {
  const side = dev.parentElement; if (!side || !side.classList.contains("side") || !dev.classList.contains("land") || !dev.closest(".duo7.gen")) return null;
  const st = $("stage"), d = dev.getBoundingClientRect(); if (!st || !d.height) return side; // (drawn before layout: a landscape pair always has room)
  return st.getBoundingClientRect().bottom - d.bottom >= UNDER_MIN ? side : null;
}
function toast7(dev, text, top = "78%") {
  dev.querySelectorAll(".t7").forEach(n => n.remove());
  const side = underSide(dev);
  if (side) {
    side.querySelectorAll(":scope > .t7u").forEach(n => n.remove());
    side.insertAdjacentHTML("beforeend", `<div class="toastin t7u">${text}</div>`);
    const pill = side.lastElementChild, stand = document.createElement("i"); stand.className = "t7"; stand.hidden = true; dev.appendChild(stand);
    const mo = new MutationObserver(() => { if (!stand.isConnected) { pill.remove(); mo.disconnect(); } }); mo.observe(dev, { childList: true });
    return;
  }
  dev.insertAdjacentHTML("beforeend", `<div class="toastin t7" style="top:${top}">${text}</div>`); keepPillIn(dev.lastElementChild); /* fitted at once, not a frame later */
}
// a sheet in a scenario phone dims what it opens over, like the player menu sheets in the preview
// (the sheet's one column never grows past the phone: a long line ending in "…" shortens instead, animcheck overrun)
function sheet7(dev, rows) { dev.insertAdjacentHTML("beforeend", `<div class="shs7" style="position:absolute;inset:0;background:rgba(0,0,0,.5);animation:ghostin .25s var(--ease);z-index:5"></div><div class="sh7" data-part="" style="position:absolute;left:0;right:0;bottom:0;background:#212121;border-radius:8px 8px 0 0;padding:6px;display:grid;grid-template-columns:minmax(0,1fr);gap:4px;font-size:7.5px;animation:sheetup .25s var(--ease);z-index:5">${rows}</div>`); }
// A dialog in a story phone: one box for all of them, sized so a title and three buttons fit a phone 92px wide
// (Search comments' dialog ran out of the phone's right side). One column that may not grow past
// the box, so nothing in it pushes the box wider than the phone.
const DLG7_BOX = "position:absolute;left:5%;right:5%;box-sizing:border-box;background:#282828;border-radius:7px;padding:6px;display:grid;grid-template-columns:minmax(0,1fr);gap:5px;font-size:6px;color:#ddd;z-index:6;animation:dlgin7 .25s var(--ease)";
function holdAt(f, x, y) { fingerTo(f, x, y); f.classList.add("hold"); }
// the middle of a part of a story phone, in the phone's own px: where the hand goes to press it (a spot typed in
// by hand drifts off its part when the page above it changes; Copy comments held the gap over the comment)
function midOf(dev, el, fx = .5, fy = .5) { const r = el.getBoundingClientRect(), d = dev.getBoundingClientRect(), z = d.width / dev.offsetWidth || 1; return [(r.left - d.left + r.width * fx) / z - dev.clientLeft, (r.top - d.top + r.height * fy) / z - dev.clientTop]; } // (the hand is placed from inside the phone's frame)

scen("comments", "copy_comments", (box, on) => {
  situation("Holding a comment");
  box.innerHTML = device("port", pageRows(`<b style="font-size:8px">Comments</b>${cmt7(2, "The wood stove at 12:04 is pure cosiness")}${cmt7(5, "Kom igjen! Taket trenger en egen video.")}${cmt7(3, "Subscribed for part 2")}`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  const c = dev.querySelectorAll(".cm7")[0];
  at(200, () => holdAt(f, ...midOf(dev, c, .6))); at(700, () => { c.style.background = "rgba(255,255,255,.12)"; });
  at(1100, () => { f.classList.remove("hold", "show"); if (on) toast7(dev, "Comment copied"); else sheet7(dev, ["Report", "Block user"].map(t => `<div>${t}</div>`).join("")); });
  return on ? "Hold a comment: its text is copied" : "Hold a comment: only the report menu (stock)";
});
// Morphe (CommentsSearchFilter): a search button beside the comments panel's close button opens a "Search
// comments" dialog (hint "Words to search for"; Clear, Cancel, Search). Search reloads the panel with only the
// loaded comments that contain all the words, and the button's icon is filled while a search is on.
scen("comments", "comment_search", (box, on) => {
  const list = ["The wood stove at 12:04 is pure cosiness", "Which stove model is that?", "Subscribed for part 2", "Rain on the roof = perfect"];
  const icon = fill => `<span class="srch7" data-part="" style="width:11px;height:11px;display:grid;place-items:center;border-radius:50%;transition:background .2s;${fill ? "background:#f1f1f1" : ""}">${I("search", "ico", `style="width:8px;height:8px;${fill ? "fill:#0f0f0f" : ""}"`)}</span>`;
  box.innerHTML = device("port", pageRows(`<div style="display:flex;align-items:center;gap:5px"><b style="font-size:8px;flex:1">Comments</b>${on ? icon(false) : ""}${I("close", "ico", 'style="width:9px;height:9px"')}</div><div class="cl7" style="display:grid;gap:5px;transition:opacity .2s">${list.map((t, i) => cmt7([2, 5, 3, 1][i], t)).join("")}</div>`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  // Off: the search button's place gets the blinking red X, no words (the review, Dec 2)
  if (!on) { const slot = document.createElement("span"); slot.style.cssText = "width:11px;height:11px;flex:none"; dev.querySelector(".ico").before(slot); at(500, () => flashX7(x7(dev, slot))); return ""; }
  const T = ms => Math.round(ms * .9); // 10% faster
  const spot = q => { const e = dev.querySelector(q), r = e.getBoundingClientRect(), d = dev.getBoundingClientRect(), z = d.width / W; return [(r.left - d.left + r.width / 2) / z, (r.top - d.top + r.height / 2) / z]; };
  at(T(150), () => fingerTo(f, ...spot(".srch7"))); at(T(450), () => tapF(f));
  at(T(650), () => {
    f.classList.remove("show");
    dev.insertAdjacentHTML("beforeend", `<div class="dim7" style="position:absolute;inset:0;background:rgba(0,0,0,.55);animation:ghostin .2s var(--ease);z-index:5"></div><div class="dlg7" style="${DLG7_BOX};top:24%"><b style="font-size:7.5px;color:#fff">Search comments</b><div style="border-bottom:1px solid #3ea6ff;padding:2px 1px;font-size:6.5px;white-space:nowrap;overflow:hidden"><span class="q7" style="color:#fff"></span><span class="ph7" style="color:#888">Words to search for</span></div><div style="display:flex;gap:5px;font-weight:600;color:#3ea6ff"><span style="flex:1">Clear</span><span>Cancel</span><span class="go7">Search</span></div></div>`);
  });
  "stove".split("").forEach((ch, i) => at(T(950 + i * 110), () => { dev.querySelector(".ph7")?.remove(); const q = dev.querySelector(".q7"); if (q) q.textContent += ch; }));
  at(T(1650), () => fingerTo(f, ...spot(".go7"))); at(T(1900), () => tapF(f));
  // the panel reloads with the matches only, and the button stays filled
  at(T(2100), () => {
    f.classList.remove("show"); dev.querySelectorAll(".dim7, .dlg7").forEach(n => n.remove());
    const cl = dev.querySelector(".cl7"), s7 = dev.querySelector(".srch7"); cl.style.opacity = "0";
    later(() => { cl.innerHTML = list.map((t, i) => /stove/i.test(t) ? cmt7([2, 5, 3, 1][i], t.replace(/stove/i, m => `<b style="color:#fff">${m}</b>`)) : "").join(""); cl.style.opacity = "1"; s7.style.background = "#f1f1f1"; s7.querySelector("svg").style.fill = "#0f0f0f"; }, T(220));
  });
  return "";
});
SCN_HOLD.morphe_comment_search = 3060;
// Morphe (ChannelSearchPatch): on a channel page a second button, Morphe's own channel search icon (a
// magnifier with a person in it, tinted like the toolbar), sits just left of YouTube's search. It opens the
// same search field with the hint "Search channel"; the search then opens a sheet (SheetBottomDialog, slides
// up in 300 ms, 8dp from the edges, 12dp corners, handle bar): the query in bold, "Channel search results •
// <channel>", a divider, Videos / Posts chips and the sort button, then the channel's matching videos. Off:
// YouTube's only search button searches all of YouTube, results from other channels on the results page.
const CH_SEARCH_ICO = sz => `<svg viewBox="0 0 24 24" style="width:${sz}px;height:${sz}px;flex:none;display:block"><path d="M3,11a8,8 0,1 0,16 0a8,8 0,1 0,-16 0M16.66,16.66L21,21" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"/><path fill="currentColor" d="M11,8.6m-2.1,0a2.1,2.1 0,1 0,4.2 0a2.1,2.1 0,1 0,-4.2 0M7.3,15.2C7.6,13.1 9.1,12 11,12C12.9,12 14.4,13.1 14.7,15.2C13.7,15.9 12.4,16.3 11,16.3C9.6,16.3 8.3,15.9 7.3,15.2Z"/></svg>`;
scen("channel", "channel_search", (box, on) => {
  const ico = () => I("search", "ico", 'style="width:10px;height:10px;display:block"');
  const btn = (inner, cls) => `<span class="${cls}" style="display:grid;place-items:center;width:14px;height:14px;border-radius:50%;color:#f1f1f1;transition:background .18s">${inner}</span>`;
  box.innerHTML = device("port", pageRows(`<div class="top7" style="height:14px;display:flex;align-items:center;justify-content:flex-end;gap:2px;white-space:nowrap;overflow:hidden">${on ? btn(CH_SEARCH_ICO(10), "chb7") : ""}${part7("", btn(ico(), "ysb7"))}</div><div style="height:22px;border-radius:4px;background:${ART[3]}"></div><div style="display:flex;gap:4px;align-items:center"><span style="width:16px;height:16px;border-radius:50%;background:${AV[0]};flex:none"></span><b style="font-size:8px">Fjord &amp; Timber</b></div><div class="body7" style="display:grid;gap:5px">${bar7(80)}${bar7(60)}${[0, 1, 2].map(i => `<div style="display:flex;gap:4px;align-items:center"><div style="width:26px;height:15px;border-radius:2px;background:${ART[i + 1]}"></div>${bar7(50)}</div>`).join("")}</div>`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth;
  const top = dev.querySelector(".top7"), body = dev.querySelector(".body7"), hit = dev.querySelector(on ? ".chb7" : ".ysb7");
  // the button's middle across, its lower edge down: the hand sits lower, under the button (pageRows pads 6px;
  // finger lower; Dec 2: a little lower again, and a little to the left; Dec 9: slightly down and slightly left again)
  const tx = hit.offsetLeft + 7 + 6 - 4, ty = 6 + 13 + 5;
  at(150, () => fingerTo(f, tx, ty));
  at(500, () => { tapF(f); hit.style.background = "rgba(255,255,255,.2)"; });
  // the field opens out of the tapped button, its hint fades in
  at(720, () => {
    f.classList.remove("show");
    top.style.justifyContent = "flex-start";
    top.innerHTML = `${I("back", "ico", 'style="width:9px;height:9px;flex:none;opacity:0;transition:opacity .2s"')}<div class="fld7" style="flex:1;min-width:0;height:13px;border-radius:7px;background:#2c2c2c;font-size:7px;line-height:13px;padding:0 6px;color:#ddd;overflow:hidden;white-space:nowrap;transform-origin:${tx + 2 - 6}px 50%;transform:scaleX(.12);opacity:.4;transition:transform .32s var(--spring-soft, var(--ease)),opacity .2s"><span class="q7" style="color:#fff"></span><span class="ph7" style="color:#888">${on ? "Search channel" : "Search YouTube"}</span></div>`;
    void top.offsetWidth; top.querySelector(".fld7").style.transform = "none"; top.querySelector(".fld7").style.opacity = "1"; top.querySelector(".ico").style.opacity = "1";
  });
  "stove".split("").forEach((ch, i) => at(1000 + i * 85, () => { dev.querySelector(".ph7")?.remove(); const q = dev.querySelector(".q7"); if (q) q.textContent += ch; }));
  const row = (art, name, ch, d) => `<div class="rw7" style="display:flex;gap:4px;align-items:center;opacity:0;transform:translateY(5px);transition:opacity .22s ${d}ms,transform .3s var(--ease) ${d}ms"><div style="width:26px;height:15px;border-radius:2px;background:${ART[art]};flex:none"></div><span style="display:grid;gap:1px;min-width:0"><span style="font-size:6.5px;color:#f1f1f1;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${name}</span><span style="display:flex;gap:2px;align-items:center;font-size:5.5px;color:#aaa;white-space:nowrap"><i style="width:5px;height:5px;border-radius:50%;background:${AV[ch]};flex:none"></i>${ch ? ["", "Pocket Camp", "Tapes", "Nico Outdoors"][ch] : "Fjord &amp; Timber"}</span></span></div>`;
  const rise = host => requestAnimationFrame(() => requestAnimationFrame(() => host.querySelectorAll(".rw7").forEach(r => { r.style.opacity = "1"; r.style.transform = "none"; })));
  at(1550, () => {
    if (!on) {
      // YouTube's results page takes the whole screen: the channel page is left behind (the
      // results showed inside the channel page, under its banner), filter chips, then videos from all of
      // YouTube, other channels first
      const pg = dev.querySelector(".pg7"), rest = [...pg.children].filter(c => c !== top);
      rest.forEach(c => { c.style.transition = "opacity .16s"; c.style.opacity = "0"; });
      later(() => {
        rest.forEach(c => c.remove());
        const card = (art, name, ch, d) => `<div class="rw7" style="display:grid;gap:2px;opacity:0;transform:translateY(5px);transition:opacity .22s ${d}ms,transform .3s var(--ease) ${d}ms"><div style="height:30px;border-radius:3px;background:${ART[art]}"></div><div style="display:flex;gap:3px;align-items:center;min-width:0"><i style="width:7px;height:7px;border-radius:50%;background:${AV[ch]};flex:none"></i><span style="display:grid;min-width:0"><span style="font-size:6.5px;color:#f1f1f1;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${name}</span><span style="font-size:5.5px;color:#aaa;white-space:nowrap">${["Fjord &amp; Timber", "Pocket Camp", "Tapes", "Nico Outdoors"][ch]}</span></span></div></div>`;
        pg.insertAdjacentHTML("beforeend", `<div style="display:flex;gap:2px;font-size:5.5px;white-space:nowrap;overflow:hidden">${["All", "Shorts", "Videos"].map((t, i) => `<span class="pl7" style="flex:none;padding:2px 3.5px;border-radius:5px;${i ? "background:rgba(255,255,255,.1)" : "background:#f1f1f1;color:#0f0f0f"}">${t}</span>`).join("")}</div><div class="res7" style="display:grid;gap:5px">${[[4, "Stove review 2026", 1], [5, "Camping stoves ranked", 2], [6, "Wood stove in a van", 3]].map(([a, n, c], i) => card(a, n, c, i * 70)).join("")}</div>`);
        rise(pg);
      }, 170);
      return;
    }
    // Morphe's sheet slides up over a dimmed page with this channel's videos only
    dev.insertAdjacentHTML("beforeend", `<div class="dim7" style="position:absolute;inset:0;background:rgba(0,0,0,0);transition:background .3s;z-index:5"></div><div class="sht7" data-part="" style="position:absolute;left:2px;right:2px;bottom:2px;height:60%;border-radius:4px;background:#212121;z-index:6;padding:3px 4px 0;display:grid;grid-template-columns:minmax(0,1fr);grid-auto-rows:max-content;gap:3px;overflow:hidden;font-size:7px;color:#f1f1f1;transform:translateY(105%);transition:transform .3s cubic-bezier(.2,0,0,1)"><i style="justify-self:center;width:12px;height:1.5px;border-radius:1px;background:#4a4a4a"></i><div style="display:flex;gap:4px;align-items:center">${I("search", "ico", 'style="width:7px;height:7px;flex:none"')}<span style="display:grid;min-width:0;flex:1"><b style="font-size:8px">stove</b><span style="font-size:5.5px;opacity:.7;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">Channel search results  •  Fjord &amp; Timber</span></span></div><i style="height:.5px;margin:0 -5px;background:#3a3a3a"></i><div style="display:flex;gap:2px;font-size:5px;white-space:nowrap"><span style="padding:1px 2.5px;border-radius:5px;background:#f1f1f1;color:#0f0f0f">Videos</span><span style="padding:1px 2.5px;border-radius:5px;background:rgba(255,255,255,.1)">Posts</span><span style="padding:1px 2.5px;border-radius:5px;background:rgba(255,255,255,.1)">Relevance</span></div><div class="lst7" style="display:grid;gap:4px">${[[1, "Stove install, part 1"], [2, "Stove vs rain"], [3, "Cabin stove tour"]].map(([a, n], i) => row(a, n, 0, 160 + i * 60)).join("")}</div></div>`);
    const sh = dev.querySelector(".sht7"); void sh.offsetWidth;
    dev.querySelector(".dim7").style.background = "rgba(0,0,0,.5)"; sh.style.transform = "none"; rise(sh);
  });
  return "";
});
SCN_HOLD.morphe_channel_search = 3200;
// Morphe (PlaylistSearchPatch): on a playlist page a second button, Morphe's playlist search icon (a magnifier with
// three lines of a list in it, tinted like the toolbar), sits just left of YouTube's search. It opens Morphe's search
// dialog (SearchDialog: title and hint "Search playlist", Cancel / Search), and the search opens the same results
// sheet as the channel search: the query in bold, "Playlist search results • <playlist>", then the playlist's
// matching videos. Off: YouTube's only search button searches all of YouTube.
const PL_SEARCH_ICO = sz => `<svg viewBox="0 0 24 24" style="width:${sz}px;height:${sz}px;flex:none;display:block"><path d="M3,11a8,8 0,1 0,16 0a8,8 0,1 0,-16 0M16.66,16.66L21,21" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"/><path d="M7.5,8.2L14.5,8.2M7.5,11L14.5,11M7.5,13.8L12,13.8" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round"/></svg>`;
scen("look", "playlist_search", (box, on) => {
  const btn = (inner, cls) => `<span class="${cls}" style="display:grid;place-items:center;width:14px;height:14px;border-radius:50%;color:#f1f1f1;transition:background .18s">${inner}</span>`;
  const vids = [[4, "Cabin build, day 1"], [5, "Stove install, part 1"], [6, "Roof in the rain"], [3, "Stove vs rain"], [2, "Night train to Bodø"]];
  const vrow = (a, n, i) => `<div style="display:flex;gap:4px;align-items:center"><span style="font-size:5px;color:#aaa;width:5px;flex:none">${i + 1}</span><div style="width:26px;height:15px;border-radius:2px;background:${ART[a]};flex:none"></div><span style="display:grid;gap:1px;min-width:0"><span style="font-size:6.2px;color:#f1f1f1;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${n}</span><span style="font-size:5px;color:#aaa">Fjord &amp; Timber</span></span></div>`;
  box.innerHTML = device("port", pageRows(`<div class="top7" style="height:14px;display:flex;align-items:center;gap:2px;white-space:nowrap;overflow:hidden">${I("back", "ico", 'style="width:9px;height:9px;flex:none"')}<i style="flex:1"></i>${on ? btn(PL_SEARCH_ICO(10), "plb7") : ""}${part7("", btn(I("search", "ico", 'style="width:10px;height:10px;display:block"'), "ysb7"))}${btn(I("more", "ico", 'style="width:9px;height:9px;display:block"'), "mor7")}</div><div style="height:30px;border-radius:4px;background:${ART[4]}"></div><b style="font-size:8px;color:#f1f1f1">Cabin build</b><span style="font-size:5.5px;color:#aaa;margin-top:-3px">Fjord &amp; Timber · 24 videos</span><div style="display:flex;gap:3px"><span style="flex:1;text-align:center;padding:2px 0;border-radius:6px;background:#f1f1f1;color:#0f0f0f;font-size:5.5px;font-weight:600">Play all</span><span style="flex:1;text-align:center;padding:2px 0;border-radius:6px;background:rgba(255,255,255,.1);font-size:5.5px;font-weight:600">Shuffle</span></div>${vids.map(([a, n], i) => vrow(a, n, i)).join("")}`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), hit = dev.querySelector(on ? ".plb7" : ".ysb7"), [tx, ty] = midOf(dev, hit, .5, .9);
  at(150, () => fingerTo(f, tx, ty));
  at(480, () => { tapF(f); hit.style.background = "rgba(255,255,255,.2)"; });
  "stove".split("").forEach((ch, i) => at(1000 + i * 90, () => { dev.querySelector(".ph7")?.remove(); const q = dev.querySelector(".q7"); if (q) q.textContent += ch; }));
  if (!on) {
    // YouTube's own search: its field opens in the top bar and the results are from all of YouTube
    at(700, () => {
      f.classList.remove("show"); const top = dev.querySelector(".top7");
      top.innerHTML = `${I("back", "ico", 'style="width:9px;height:9px;flex:none"')}<div style="flex:1;min-width:0;height:13px;border-radius:7px;background:#2c2c2c;font-size:7px;line-height:13px;padding:0 6px;color:#ddd;overflow:hidden;white-space:nowrap;animation:ghostin .2s var(--ease)"><span class="q7" style="color:#fff"></span><span class="ph7" style="color:#888">Search YouTube</span></div>`;
    });
    at(1650, () => {
      const pg = dev.querySelector(".pg7"), top = dev.querySelector(".top7");
      [...pg.children].filter(c => c !== top).forEach(c => c.remove());
      pg.insertAdjacentHTML("beforeend", [[3, "Stove review 2026", 1], [5, "Camping stoves ranked", 2], [6, "Wood stove in a van", 3]].map(([a, n, c], i) => `<div style="display:grid;gap:2px;animation:ghostin .25s var(--ease) ${i * 70}ms both"><div style="height:30px;border-radius:3px;background:${ART[a]}"></div><div style="display:flex;gap:3px;align-items:center"><i style="width:7px;height:7px;border-radius:50%;background:${AV[c]};flex:none"></i><span style="font-size:6.5px;color:#f1f1f1">${n}</span></div></div>`).join(""));
    });
    return "";
  }
  // Morphe's search dialog
  at(700, () => {
    f.classList.remove("show"); hit.style.background = "";
    dev.insertAdjacentHTML("beforeend", `<div class="dim7" style="position:absolute;inset:0;background:rgba(0,0,0,.55);animation:ghostin .2s var(--ease);z-index:5"></div><div class="dlg7" style="${DLG7_BOX};top:24%"><b style="font-size:7.5px;color:#fff">Search playlist</b><div style="border-bottom:1px solid #3ea6ff;padding:2px 1px;font-size:6.5px;white-space:nowrap;overflow:hidden"><span class="q7" style="color:#fff"></span><span class="ph7" style="color:#888">Search playlist</span></div><div style="display:flex;gap:5px;font-weight:600;color:#3ea6ff;justify-content:flex-end"><span>Cancel</span><span class="go7">Search</span></div></div>`);
  });
  at(1550, () => fingerTo(f, ...midOf(dev, dev.querySelector(".go7"), .5, .8)));
  at(1800, () => tapF(f));
  // the results sheet slides up with the playlist's matching videos
  at(1950, () => {
    f.classList.remove("show"); dev.querySelectorAll(".dlg7").forEach(n => n.remove());
    const row = (a, n, d) => `<div class="rw7" style="display:flex;gap:4px;align-items:center;opacity:0;transform:translateY(5px);transition:opacity .22s ${d}ms,transform .3s var(--ease) ${d}ms"><div style="width:26px;height:15px;border-radius:2px;background:${ART[a]};flex:none"></div><span style="display:grid;gap:1px;min-width:0"><span style="font-size:6.5px;color:#f1f1f1;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${n.replace(/stove/i, m => `<b>${m}</b>`)}</span><span style="font-size:5.5px;color:#aaa">Fjord &amp; Timber</span></span></div>`;
    dev.insertAdjacentHTML("beforeend", `<div class="sht7" data-part="" style="position:absolute;left:2px;right:2px;bottom:2px;height:55%;border-radius:4px;background:#212121;z-index:6;padding:3px 4px 0;display:grid;grid-template-columns:minmax(0,1fr);grid-auto-rows:max-content;gap:3px;overflow:hidden;font-size:7px;color:#f1f1f1;transform:translateY(105%);transition:transform .3s cubic-bezier(.2,0,0,1)"><i style="justify-self:center;width:12px;height:1.5px;border-radius:1px;background:#4a4a4a"></i><div style="display:flex;gap:4px;align-items:center">${I("search", "ico", 'style="width:7px;height:7px;flex:none"')}<span style="display:grid;min-width:0;flex:1"><b style="font-size:8px">stove</b><span style="font-size:5.5px;opacity:.7;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">Playlist search results  •  Cabin build</span></span></div><i style="height:.5px;margin:0 -5px;background:#3a3a3a"></i><div style="display:grid;gap:4px">${[[5, "Stove install, part 1"], [3, "Stove vs rain"]].map(([a, n], i) => row(a, n, 160 + i * 60)).join("")}</div></div>`);
    const sh = dev.querySelector(".sht7"); void sh.offsetWidth; sh.style.transform = "none";
    requestAnimationFrame(() => requestAnimationFrame(() => sh.querySelectorAll(".rw7").forEach(r => { r.style.opacity = "1"; r.style.transform = "none"; })));
  });
  return "";
});
SCN_HOLD.morphe_playlist_search = 3300;
// Morphe (CopyTextPatch.showSelectTextDialog): holding a description or a post opens a "Select text" dialog
// with the whole text, selectable (setTextIsSelectable), and Cancel / "Copy all"; Copy all puts it all on the
// clipboard with "Text copied to clipboard". So On: hold, the dialog opens, a word is held and the selection
// dragged over a part, Android's own Copy bar copies just that part.
scen("description", "copy_select_text", (box, on) => {
  situation("Holding the description text");
  const txt = `Two weeks, one 12 m² cabin and a lot of <span class="w7" style="border-radius:2px;transition:background .25s">reclaimed</span><span class="w8" style="border-radius:2px;background:linear-gradient(rgba(62,166,255,.45),rgba(62,166,255,.45)) no-repeat 0 0 / 0% 100%"> pine.</span>`;
  box.innerHTML = device("port", pageRows(`<b style="font-size:8px">Description</b><span class="d7" style="line-height:1.35">${txt.replace(/class="w[78]"/g, "")}</span>${bar7(90)}${bar7(70)}`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  at(200, () => holdAt(f, W * .45, H * .13));
  // (stock: the hold does nothing and nothing says so: no message of Morphe's or YouTube's)
  if (!on) { at(900, () => { f.classList.remove("hold", "show"); }); return "Hold the description: nothing to select (stock)"; }
  at(800, () => {
    f.classList.remove("hold", "show");
    dev.insertAdjacentHTML("beforeend", `<div style="position:absolute;inset:0;background:rgba(0,0,0,.55);animation:ghostin .2s var(--ease);z-index:5"></div><div class="dlg7" style="position:absolute;left:8%;right:8%;top:22%;background:#282828;border-radius:7px;padding:7px;display:grid;gap:5px;font-size:6.5px;color:#ddd;z-index:6;animation:dlgin7 .25s var(--ease)"><b style="font-size:8px;color:#fff">Select text</b><span style="line-height:1.4">${txt}</span><div style="display:flex;justify-content:flex-end;gap:8px;font-weight:600;color:#3ea6ff"><span>Cancel</span><span class="all7">Copy all</span></div></div>`);
  });
  // hold a word: it is selected with its two handles, then the end handle is dragged to take in the next word
  const sel = (el, on2) => { if (el) el.style.background = on2 ? "rgba(62,166,255,.45)" : ""; };
  const spot = q => { const e = dev.querySelector(q), r = e.getBoundingClientRect(), d = dev.getBoundingClientRect(), z = d.width / W; return [(r.left - d.left) / z, (r.top - d.top) / z, r.width / z, r.height / z]; };
  at(1300, () => { const [x, y, w, h] = spot(".dlg7 .w7"); holdAt(f, x + w * .5, y + h * .5); });
  at(1750, () => { sel(dev.querySelector(".dlg7 .w7"), true); f.classList.remove("hold"); });
  // the end handle is dragged over " pine.": the selection grows with the finger, in its own time (the review,
  // Dec 2: the hand went over the word and nothing was selected)
  at(1950, () => { const [x, y, w, h] = spot(".dlg7 .w8"), e = dev.querySelector(".dlg7 .w8"); fingerTo(f, x + w, y + h * .5, 450);
    e.animate([{ backgroundSize: "0% 100%" }, { backgroundSize: "100% 100%" }], { duration: 450 * scStretch, easing: "cubic-bezier(.4,0,.2,1)", fill: "forwards" }); });
  at(2400, () => {
    f.classList.remove("show");
    const y = spot(".dlg7 .w7")[1]; // Android's bar sits over the selection, kept inside the screen
    dev.insertAdjacentHTML("beforeend", `<div class="bar7" style="position:absolute;left:50%;translate:-50% 0;top:${y - 15}px;display:flex;gap:6px;padding:2px 6px;border-radius:4px;background:#3c3c3c;font-size:6px;white-space:nowrap;color:#fff;box-shadow:0 2px 6px rgba(0,0,0,.5);z-index:7;animation:dlgin7 .2s var(--ease)"><span class="cp7">Copy</span><span>Select all</span><span>Share</span></div>`);
  });
  at(2900, () => { const [x, y, w, h] = spot(".bar7 .cp7"); fingerTo(f, x + w / 2, y + h / 2); });
  at(3150, () => { tapF(f); });
  at(3400, () => { f.classList.remove("show"); dev.querySelector(".bar7")?.animate({ opacity: 0 }, { duration: 200 * scStretch, easing: "ease-out", fill: "forwards" }); toast7(dev, "\u201Creclaimed pine\u201D copied"); });
  return "Hold the description: select any part of it and copy it";
});
SCN_HOLD.morphe_copy_select_text = 4400;
// The title is a row under the player (it used to lie over the placeholder lines there, which read as an
// underline from the first frame; the review, Dec 2). On: the hold selects it (after the story starts) and it is
// copied. Off: a hold is a tap, and the description panel slides up over the page.
scen("watch", "copy_video_title", (box, on) => {
  situation("Holding the video title");
  box.innerHTML = device("port", `<div class="dv-video" style="background:${ART[0]}"></div><div class="dv-below"><div class="tt7" style="font-size:8px;font-weight:600;line-height:1.3;border-radius:2px;transition:background .25s">Building a tiny cabin in the Norwegian forest</div><i></i><i></i></div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), tt = dev.querySelector(".tt7");
  at(200, () => fingerOn(dev, f, tt, .5, .5, 300)); at(500, () => f.classList.add("hold"));
  at(1000, () => {
    f.classList.remove("hold", "show");
    if (on) { tt.style.background = "rgba(62,166,255,.35)"; toast7(dev, "Title copied"); return; }
    sheet7(dev, `<b style="font-size:8px;color:#fff">Description</b><div style="display:flex;justify-content:space-around;text-align:center;font-size:5.5px;color:#aaa"><span><b style="display:block;font-size:7px;color:#fff">48K</b>Likes</span><span><b style="display:block;font-size:7px;color:#fff">1.2M</b>Views</span><span><b style="display:block;font-size:7px;color:#fff">14 Nov</b>2026</span></div>`); // (no sentence: the faded bottom of the phone would cut it)
  });
  return on ? "Hold the title: it is copied" : "Hold the title: same as a tap, the description opens (stock)";
});
// Off: YouTube's own share panel (its title, a row of round targets with Copy link first).
// On: Android's share sheet (OpenSystemShareSheetPatch): a drag handle, the link with its copy button,
// people you share with, then the apps installed on the phone. Each is drawn after its real layout so
// the difference is the panel itself, not a caption.
scen("watch", "open_system_share_sheet", (box, on) => {
  situation("Tapping Share under a video");
  const pill = (ic, t, cls = "") => `<span class="${cls}" style="flex:none;display:inline-flex;align-items:center;gap:2px;background:#272727;border-radius:7px;padding:2px 5px;font-size:6px">${I(ic, "ico", 'style="width:7px;height:7px"')}${t}</span>`;
  box.innerHTML = device("port", `<div class="dv-video" style="background:${ART[0]}"></div><div class="dv-below" style="padding:5px 5px;gap:4px"><div style="font-size:6.5px;font-weight:600;line-height:1.25;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">Building a tiny cabin in the Norwegian forest</div>${acts7([["like", pill("like", "48K")], ["share", pill("share", "Share", "shr7")], ["save", pill("save", "Save")]], "share")}</div>`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  at(200, () => fingerOn(dev, f, dev.querySelector(".shr7"), .5, .5, 300)); at(600, () => tapF(f));
  const round = (bg, ic, t) => `<span style="display:grid;justify-items:center;gap:1px;width:18px"><span style="width:13px;height:13px;border-radius:50%;background:${bg};display:grid;place-items:center">${ic ? I(ic, "ico", 'style="width:7px;height:7px"') : ""}</span><span style="font-size:4.3px;color:#ccc;white-space:nowrap">${t}</span></span>`;
  const yt = `<div style="display:flex;justify-content:space-between;align-items:center;font-weight:600">Share${I("close", "ico", 'style="width:8px;height:8px"')}</div>
    <div style="display:flex;justify-content:space-between">${round("#3a3a3a", "link", "Copy")}${round("#2e7d32", "", "Messages")}${round("#1565c0", "", "Email")}${round("#3a3a3a", "moreh", "More")}</div>`;
  const sys = `<div style="justify-self:center;width:18px;height:2px;border-radius:1px;background:#777"></div>
    <div style="display:flex;align-items:center;gap:4px;background:#2b2b2b;border-radius:5px;padding:3px"><span style="width:16px;height:10px;border-radius:2px;background:${ART[0]};flex:none"></span><span style="min-width:0;flex:1;display:grid"><span style="font-size:5.5px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">Building a tiny cabin in the Norwegian forest</span><span style="font-size:5px;color:#aaa">youtu.be/…</span></span>${I("copy", "ico", 'style="width:7px;height:7px;flex:none"')}</div>
    <div style="display:flex;justify-content:space-between">${[1, 2, 3, 4].map((i, n) => round(AV[i], "", ["Ana", "Leo", "Mia", "Sam"][n])).join("")}</div>
    <div style="height:1px;background:#333"></div>
    <div style="display:flex;justify-content:space-between">${round("#2e7d32", "", "Messages")}${round("#1565c0", "", "Email")}${round("#6a1b9a", "", "Notes")}${round("#455a64", "", "Nearby")}</div>`;
  at(850, () => { f.classList.remove("show"); sheet7(dev, on ? sys : yt); if (on) dev.querySelector(".sh7").style.background = "#2b2c30"; });
  return "";
});
// The dialog sits high on the phone, over the player, so its "I understand" button is clear of the faded
// cut at the bottom of the half phone (the button was in the fade), and the hand presses
// that button itself (it used to tap a fixed spot in the dialog's text).
// the messages sit at the bottom of the part of the phone that is shown (above the crop's cut and fade),
// under the dialog, on both phones (move them to the bottom part)
function dlgPill(dev, text) { toast7(dev, text); const t = dev.querySelector(".t7"); if (t) { t.style.top = "auto"; t.style.bottom = (dev.clientHeight - devBand(dev)[1] + 3) + "px"; } }
scen("watch", "remove_viewer_discretion_dialog", (box, on) => {
  situation("Opening an age-sensitive video");
  box.innerHTML = device("port", playerArea(2));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  dev.insertAdjacentHTML("beforeend", `<div class="dlg7" style="position:absolute;left:8%;right:8%;top:3%;background:#282828;border-radius:6px;padding:6px;font-size:7px;display:grid;gap:4px;transition:opacity .25s"><b>Viewer discretion advised</b><span style="color:#aaa">This video may be inappropriate for some users.</span><span class="ok7" style="justify-self:end;color:#3ea6ff">I understand</span></div>`);
  const d = dev.querySelector(".dlg7");
  if (on) { d.style.opacity = "0"; at(100, () => d.style.opacity = "1"); at(400, () => { d.style.opacity = "0"; dlgPill(dev, "Accepted for you"); }); return "The dialog is accepted automatically (age limits still apply)"; }
  dlgPill(dev, "Playback waits for you");
  at(1300, () => fingerOn(dev, f, d.querySelector(".ok7"), .5, .5)); at(1900, () => tapF(f)); at(2100, () => { d.style.opacity = "0"; f.classList.remove("show"); dev.querySelectorAll(".t7").forEach(e => e.remove()); });
  at(2300, () => dlgPill(dev, "Every time you open one"));
  return "You have to confirm the dialog each time (stock)";
});

def("player", "style", "player_icon_style");
// DeArrow: the same video card in each place DeArrow can rewrite, original vs crowd-sourced title
SCENES.dearrow = () => {
  const places = [["dearrow_titles_home", "Home"], ["dearrow_titles_subscription", "Subscriptions"], ["dearrow_titles_search", "Search"], ["dearrow_titles_player", "Up next"], ["dearrow_titles_library", "You"]];
  const icon = !!V("morphe_dearrow_titles_icon"), casual = !!V("morphe_dearrow_casual_mode");
  const card = ([k, where], i) => {
    const on = !!V("morphe_" + k);
    const t = on ? (casual && i % 2 ? "I built a tiny cabin in Norway (original title kept)" : "Building a 12 m² cabin from reclaimed pine in two weeks") : "I BUILT a TINY CABIN in the FOREST?! 😱 (insane)";
    // the thumbnail follows the place's own Thumbnails setting (DeArrowPatch.ThumbnailOption): Original keeps YouTube's,
    // DeArrow takes the crowd-sourced one (the video here has one, so DeArrow & Still captures shows it too), Still captures
    // shows a frame taken from the video at the time Extract video frame from names
    const tk = "dearrow_thumbnail_" + k.slice("dearrow_titles_".length), to = String(V("morphe_" + tk) ?? "ORIGINAL"), da = /^DEARROW/.test(to), still = to === "STILL_IMAGES";
    // (one video: YouTube's thumbnail carries the clickbait words, DeArrow's is the same picture clean, a still is a
    // closer frame of it)
    const pic = still ? `<div style="border-radius:8px;overflow:hidden">${thumb(0, "transform:scale(1.6);transform-origin:62% 70%")}</div>` : thumb(0, "border-radius:8px;position:relative", da ? "" : `<span style="position:absolute;left:6px;top:5px;font:900 13px/1 Roboto,sans-serif;color:#ffeb3b;text-shadow:0 1px 2px #000,0 0 6px #e53935">INSANE?!</span>`);
    const tag = da ? `<span class="dur" style="left:4px;right:auto;background:#1e88e5">DeArrow</span>` : still ? `<span class="dur" style="left:4px;right:auto">still · ${entryLabel("morphe_dearrow_thumbnail_stills_time", V("morphe_dearrow_thumbnail_stills_time"))}</span>` : "";
    return C(k, `<div style="display:flex;gap:10px;padding:8px 12px;align-items:flex-start">${C(tk, `<div style="width:132px;flex:none;position:relative">${pic}${tag}</div>`, { blk: 1 })}
      <div style="min-width:0"><div class="t2" style="font-size:10.5px;margin-bottom:2px">${where}</div><div class="t1" style="font-size:13px;line-height:1.3">${on && icon ? C("dearrow_titles_icon", `<span style="display:inline-grid;place-items:center;width:15px;height:15px;border-radius:4px;background:#1e88e5;margin-right:4px;vertical-align:1px;font-size:9px;line-height:1">DA</span>`, { tag: "span" }) : ""}${esc(t)}</div><div class="t2">Fjord & Timber · 1.2M views</div></div></div>`, { blk: 1 });
  };
  return `<div class="inner-scroll" style="background:#0f0f0f;max-height:350px;overflow-y:auto;padding:4px 0">
    ${places.map(card).join("")}
    ${C("dearrow_vote_button", `<div style="margin:6px 12px 10px"><span class="chip" style="height:30px">${I("like")} DeArrow: vote for a title</span></div>`, { blk: 1 })}
  </div>`;
};
def("dearrow", "vis", "dearrow_titles_icon dearrow_vote_button");
def("dearrow", "style", "dearrow_titles_home dearrow_titles_subscription dearrow_titles_search dearrow_titles_player dearrow_titles_library dearrow_casual_mode dearrow_thumbnail_stills_time");
def("dearrow", "style", "dearrow_thumbnail_home dearrow_thumbnail_subscription dearrow_thumbnail_search dearrow_thumbnail_player dearrow_thumbnail_library");
// Playback: the player shows what its defaults lead to (speed, quality, HDR, codec), with the
// speed list of the custom speed menu under it.
SCENE_SEL.playback = (k, prev) => k === "morphe_video_delay" || prev === "morphe_video_delay"; // its button shows while it is selected
SCENES.playback = () => {
  const spd = Number(V("morphe_playback_speed_default")), q = String(V("morphe_video_quality_default_wifi")), qm = String(V("morphe_video_quality_default_mobile"));
  const hdr = !V("morphe_disable_hdr_video") || !!V("morphe_force_hdr_video");
  const codec = V("morphe_video_codec"), pitch = Number(V("morphe_playback_audio_pitch_default"));
  const badge = (k, t, extra = "") => C(k, `<span class="chip" style="height:22px;font-size:11px;padding:0 7px;background:rgba(0,0,0,.6)${extra}">${t}</span>`, { tag: "span" });
  const speeds = speedList();
  // While Video delay's card is open, the player shows Morphe's Video delay button, whose text is the delay
  // itself (VideoDelayDialogButton: String.valueOf(VIDEO_DELAY)), in the bottom row where addPlayerBottomButton
  // puts it (engine+ round 2: approved)
  return `<div class="inner-scroll" style="background:#0f0f0f;max-height:350px;overflow-y:auto">
    <div class="video" style="position:relative">${videoFrame(5)}<div class="scrim" style="opacity:.25"></div>
      <div style="position:absolute;left:8px;top:8px;display:flex;gap:5px;flex-wrap:wrap">
        ${badge("playback_speed_default", spd > 0 ? spd + "x" : "Auto speed")}
        ${badge("video_quality_default_wifi", `${I("wifi", "ico", 'style="width:12px;height:12px"')}${q === "-2" ? "Auto" : q + "p"}`)}
        ${badge("video_quality_default_mobile", `${I("phone", "ico", 'style="width:12px;height:12px"')}${qm === "-2" ? "Auto" : qm + "p"}`)}
        ${C("disable_hdr_video", `<span class="chip" style="height:22px;font-size:11px;padding:0 7px;background:${hdr ? "#d4a000;color:#000" : "rgba(0,0,0,.6)"}">${hdr ? "HDR" : "SDR"}</span>`, { tag: "span", also: "force_hdr_video" })}
        ${badge("video_codec", codec === "VP9" ? "VP9" : codec === "AVC" ? "H.264" : "Codec: auto")}
        ${pitch > 0 ? badge("playback_audio_pitch_default", `Pitch ${pitch}x`) : ""}
      </div>
      <div class="pbtn bigbtn" style="position:absolute;left:50%;top:50%;transform:translate(-50%,-50%);background:rgba(0,0,0,.3)">${I("pause")}</div>
      ${selected === "morphe_video_delay" ? C("video_delay", `<div class="pbtn" style="width:32px;height:32px"><span class="badge-txt">${esc(String(V("morphe_video_delay") ?? 0))}</span></div>`, { style: "position:absolute;right:8px;bottom:16px" }) : ""}
      <div class="time" id="pbTime" style="position:absolute;left:12px;bottom:14px">3:12 / 18:42</div>
      <div class="seek" style="bottom:6px"><div class="played" style="width:17%"></div></div>
    </div>
    ${C("custom_playback_speeds", `<div style="padding:10px 12px 4px"><div class="t2" style="margin-bottom:6px">Playback speed</div><div class="hs7" style="display:flex;gap:6px;overflow-x:auto;scrollbar-width:none">${speeds.map(n => `<span class="chip" style="height:28px;flex:none;${n === (spd > 0 ? spd : 1) ? "background:#f1f1f1;color:#0f0f0f" : ""}">${n}x</span>`).join("")}</div></div>`, { blk: 1, also: "custom_speed_menu" })}
    <div style="padding:10px 12px 14px"><div class="t1">${esc(VIDEOS[5].t)}</div><div class="t2">${VIDEOS[5].c} · ${VIDEOS[5].v}</div></div>
  </div>`;
};
// Behaviour: a watch page, the place where autoplay, loops, live chat and the player's popups happen.
// Every setting here plays its own Off / On scenario; the page is what the tab shows between them.
SCENES.behaviour = () => {
  const ap = !!V("morphe_autoplay_control"), lc = !!V("morphe_loop_count");
  return `<div class="inner-scroll" style="background:#0f0f0f;max-height:350px;overflow-y:auto">
    <div class="video" style="position:relative">${videoFrame(3)}<div class="scrim" style="opacity:.25"></div>
      ${C("autoplay_control", `<span class="chip" style="position:absolute;right:8px;top:8px;height:22px;font-size:11px;padding:0 7px;background:rgba(0,0,0,.6)">${I("play", "ico", 'style="width:12px;height:12px"')} Autoplay ${ap ? "on" : "off"}</span>`, { tag: "span" })}
      ${lc ? C("loop_count", `<span class="chip" style="position:absolute;left:8px;top:8px;height:22px;font-size:11px;padding:0 7px;background:rgba(0,0,0,.6)">${I("loop", "ico", 'style="width:12px;height:12px"')} Loop 2</span>`, { tag: "span" }) : ""}
      <div class="pbtn bigbtn" style="position:absolute;left:50%;top:50%;transform:translate(-50%,-50%);background:rgba(0,0,0,.3)">${I("pause")}</div>
      <div class="time" style="position:absolute;left:12px;bottom:14px">12:05 / ${VIDEOS[3].d}</div>
      <div class="seek" style="bottom:6px"><div class="played" style="width:96%"></div></div>
    </div>
    <div style="padding:10px 12px 4px"><div class="t1">${esc(VIDEOS[3].t)}</div><div class="t2">${VIDEOS[3].c} · ${VIDEOS[3].v}</div></div>
    <div class="t2" style="padding:8px 12px 4px">Up next</div>
    ${[4, 5].map(i => `<div style="display:flex;gap:10px;padding:6px 12px">${thumb(i, "width:120px;border-radius:8px;flex:none")}<div><div class="t1" style="font-size:13px">${esc(VIDEOS[i].t)}</div><div class="t2">${VIDEOS[i].c}</div></div></div>`).join("")}
  </div>`;
};
def("playback", "style", "playback_speed_default video_quality_default_wifi video_quality_default_mobile disable_hdr_video force_hdr_video video_codec playback_audio_pitch_default custom_playback_speeds custom_speed_menu");
// A tap on one of the preview's chips: it takes the picked look (and text, when given) for the length of
// the demo, then the preview is as it was. msg is the toast that answers the pick, if any.
function pickDemo(want, msg, text) {
  const st = $("stage"), chip = [...st.querySelectorAll(".chip")].find(c => c.offsetWidth && want(c)); if (!chip) { if (msg) showPill(msg, 1300); return; }
  const s0 = st.getBoundingClientRect(), k = (s0.width / (st.offsetWidth || 1)) || 1, r = chip.getBoundingClientRect();
  tapAt((r.left - s0.left + r.width / 2) / k, (r.top - s0.top + r.height / 2) / k);
  const was = { bg: chip.style.background, col: chip.style.color, html: chip.innerHTML }, others = [...(chip.parentElement?.children || [])].filter(c => c !== chip && c.classList.contains("chip")).map(c => [c, c.style.background, c.style.color]);
  const undo = () => { chip.style.background = was.bg; chip.style.color = was.col; if (text) chip.innerHTML = was.html; others.forEach(([c, b, col]) => { c.style.background = b; c.style.color = col; }); };
  dT(() => { if (!document.body.contains(chip)) return; if (text) { const tn = [...chip.childNodes].reverse().find(n => n.nodeType === 3); if (tn) tn.nodeValue = text; else chip.append(text); } else others.forEach(([c]) => { c.style.background = ""; c.style.color = ""; }); chip.style.background = "#f1f1f1"; chip.style.color = "#0f0f0f"; }, 260);
  if (msg) dT(() => showPill(msg, 1000), 420);
  onDemoStop(undo);
}
Object.assign(DEMOS, {
  // The toasts answer a change, so the change is shown: a tap on a speed (or on the quality readout),
  // the new value taking over, then the toast. With the setting off the same happens without a word.
  morphe_remember_playback_speed_last_selected_toast(on) { pickDemo(c => /^1\.5x$/.test(c.textContent.trim()), on && "Changed default speed to: 1.5x"); label(on ? "A toast confirms the new default speed" : "No toast when the default speed changes", !on, 1300); },
  morphe_remember_video_quality_last_selected_toast(on) { pickDemo(c => !!c.closest('[data-k="morphe_video_quality_default_wifi"]'), on && "Changed default Wi-Fi quality to: 1080p", "1080p"); label(on ? "A toast confirms the new default quality" : "No toast when the default quality changes", !on, 1300); },
});
def("playback", "behaviour", "remember_playback_speed_last_selected_toast remember_video_quality_last_selected_toast"); // skip silence: a comparison (stories/section-order.js)
// Stories that leave the screen the tab draws (shared: a video opening from the feed, the player leaving
// fullscreen, anything that goes to another screen and back). The other screens are covers: layers the
// size of the preview box that hold another tab's real scene (coverOf) or a copy of the preview exactly
// as it is right now (coverNow). A cover only ever moves as a whole, the way a screen does on the phone
// (it slides in or out, or shrinks into the player): nothing is morphed between two layouts, so no part
// can be squashed or left behind. The live preview under the covers is never touched, so ending a
// story is removing its covers, and a story that is cut short leaves nothing to put back.
const COVER_EASE = "cubic-bezier(.2,0,0,1)";
function cover7(content, z) {
  const el = document.createElement("div"); el.className = "sm7 dyn";
  if (typeof content === "string") el.innerHTML = content.replace(/background:#0f0f0f/g, "background:var(--yt-bg,#0f0f0f)"); else el.appendChild(content);
  // scenery only: not a setting target, no message or finger of the story it was copied in
  el.querySelectorAll("[id]").forEach(e => e.removeAttribute("id"));
  el.querySelectorAll("[data-k], [data-also]").forEach(e => { e.removeAttribute("data-k"); e.removeAttribute("data-also"); e.classList.remove("sel", "selx", "flash", "pressing"); });
  el.querySelectorAll(".toastin.dyn, .demo-label.dyn, .finger, .sm7").forEach(e => e.remove());
  Object.assign(el.style, { position: "absolute", inset: "0", zIndex: String(z), overflow: "hidden", pointerEvents: "none", background: "#000" });
  $("stage").appendChild(el);
  return el;
}
const coverOf = (otherId, edit = html => html, z = 29) => (SCENES[otherId] && $("stage").firstElementChild ? cover7(edit(SCENES[otherId]()), z) : null);
const coverNow = (z = 30) => { const here = $("stage").firstElementChild; return here && !here.classList.contains("sm7") ? cover7(here.cloneNode(true), z) : null; };
const covers = () => [...$("stage").querySelectorAll(".sm7")];
const clearCovers = () => covers().forEach(n => n.remove());
// The video of the Fullscreen preview, on the other screens of its stories (same title and length).
const fsVideo = html => html.split(esc(VIDEOS[0].t)).join(esc(VIDEOS[2].t)).split(`>${VIDEOS[0].d}<`).join(`>${VIDEOS[2].d}<`);
// The player leaving fullscreen: a copy of the preview shrinks into the watch page's player (measured)
// and fades into it. back = true plays it the other way (into fullscreen again).
function fullscreenMove(watch, back, ms = 460) {
  const st = $("stage"), copy = coverNow(30), strip = watch && watch.querySelector(".frame"); if (!copy || !strip) return 0;
  const b = st.getBoundingClientRect(), r = strip.getBoundingClientRect(), k = (b.width / (st.offsetWidth || 1)) || 1;
  const small = `translate(${((r.left + r.right) / 2 - (b.left + b.right) / 2) / k}px, ${(r.top - b.top) / k}px) scale(${r.height / (b.height || 1)})`;
  copy.style.transformOrigin = "50% 0"; copy.style.background = "transparent";
  // the fullscreen player is the picture while it moves: the watch page's own picture takes over at the end
  const fadeAt = back ? .35 : .65, key = (x, y) => (back ? [{ opacity: y }, { opacity: x, offset: fadeAt }, { opacity: x }] : [{ opacity: x }, { opacity: x, offset: fadeAt }, { opacity: y }]);
  copy.animate(back ? [{ transform: small }, { transform: "none" }] : [{ transform: "none" }, { transform: small }], { duration: ms, easing: COVER_EASE, fill: "both" });
  copy.animate(key(1, 0), { duration: ms, easing: "linear", fill: "both" });
  strip.animate(key(0, 1), { duration: ms, easing: "linear", fill: "both" });
  return ms;
}
Object.assign(DEMOS, {
  // The video reaches its end on the fullscreen preview. If the chosen option covers this (landscape)
  // fullscreen, the player shrinks into the watch page and stays there until the next round, which
  // starts by going fullscreen again. Otherwise a message says it stays. One story every three loops.
  morphe_exit_fullscreen(v) {
    if (demoStep % 3) return;
    const st = $("stage"), root = st.firstElementChild, pl = root.querySelector(".seek .played"), kn = root.querySelector(".seek .knob"), time = root.querySelector(".time");
    const set = (w, ms) => [pl, kn].forEach(e => { if (!e) return; e.style.transition = ms ? `${e === pl ? "width" : "left"} ${ms}ms linear` : "none"; e.style[e === pl ? "width" : "left"] = w + "%"; });
    const total = VIDEOS[2].d, clockAt = t => { if (time) time.textContent = `${t} / ${total}`; };
    const rest = time ? time.textContent : "";
    if (!demoStep) onDemoStop(() => { clearCovers(); set(52, 0); if (time) time.textContent = rest; });
    // the last round ended on the watch page: back into fullscreen first, a little before the end
    const was = covers(); set(88, was.length ? 0 : 200); clockAt("36:10");
    let t = 260;
    if (was.length) { const ms = fullscreenMove(was[0], true, 380); dT(clearCovers, ms + 20); t = ms + 260; }
    dT(() => set(100, 900), t); dT(() => clockAt(total), t + 900);
    const exits = /LANDSCAPE/.test(String(v)); // the preview is a landscape fullscreen
    dT(() => {
      if (!exits) { showPill(String(v) === "PORTRAIT" ? "Stays in landscape fullscreen" : "Stays in fullscreen", 1700); return; }
      const watch = coverOf("watch", fsVideo, 29); if (!watch) return;
      const played = watch.querySelector(".seek .played"); if (played) played.style.width = "100%"; // the same video, at its end
      const ms = fullscreenMove(watch, false);
      dT(() => { covers().forEach(n => { if (n !== watch) n.remove(); }); showPill("Leaves fullscreen", 1500); }, ms + 20);
    }, t + 1050);
  },
});
def("fullscreen", "behaviour", "exit_fullscreen");
// a plain row on the Fullscreen tab, in its "Entering and leaving fullscreen" group, with no animation
def("fullscreen", "list", "open_videos_fullscreen");
// Comments: context lines (pinned, creator heart), gift cards, and a scrollable panel
{ const base = SCENES.comments; SCENES.comments = () => base()
    .replace('<div style="position:absolute;left:0;right:0;top:44px;bottom:0;background:#212121;border-radius:14px 14px 0 0;overflow-y:auto;scrollbar-width:thin">', '<div class="inner-scroll" style="position:absolute;left:0;right:0;top:44px;bottom:0;background:#212121;border-radius:14px 14px 0 0;overflow-y:auto;scrollbar-width:thin;padding-bottom:10px">')
    .replace(/(<div style="display:flex;gap:10px;padding:10px 12px">)/, `${C("hide_comments_contexts", `<div class="t2" style="padding:6px 12px 0 50px;display:flex;gap:6px;align-items:center;font-size:11.5px">${I("lock", "ico", 'style="width:12px;height:12px;fill:#aaa"')}Pinned by @fjordtimber</div>`, { blk: 1 })}$1`)
    .replace(/(<\/div>\s*<\/div>\s*)$/, `${C("hide_live_chat_gift_animation_and_cards", `<div style="margin:6px 12px;padding:10px 12px;border-radius:12px;background:linear-gradient(90deg,#3b2a12,#2a2a2a);display:flex;gap:10px;align-items:center">${I("gift", "ico", 'style="fill:#ffb74d"')}<div><b style="font-size:12.5px">@carpenter_jo sent 5 gifts</b><div class="t2">Gifted memberships to the community</div></div></div>`, { blk: 1 })}
      <div style="display:flex;gap:10px;padding:10px 12px">${av(7, 28)}<div style="flex:1"><div class="t2">@slowrails · 5h ${I("heart", "ico", 'style="width:12px;height:12px;fill:#ff4e45;vertical-align:-2px"')}</div><div style="font-size:13.5px;margin-top:2px">Which stove model is that?</div></div></div>$1`); }
def("comments", "vis", "hide_comments_contexts hide_live_chat_gift_animation_and_cards");
// "Player icon style": the player buttons draw the real icons of the chosen set, from the patch's own drawables
const styledIcons = (html, style) => {
  const set = typeof ICON_STYLES !== "undefined" && ICON_STYLES[style];
  if (!set) return html;
  return html.replace(/(<div class="pbtn[^"]*"[^>]*>\s*)<svg class="ico" viewBox="0 0 24 24"\s*><path d="([^"]*)"\/><\/svg>/g, (m, open, d) => {
    const name = Object.keys(set).find(k => P[k] === d);
    return name ? `${open}<svg class="ico sty" viewBox="${set[name][0]}">${set[name][1]}</svg>` : m;
  });
};
{ const base = SCENES.player; SCENES.player = () => { const st = V("morphe_player_icon_style") || "AUTO"; return styledIcons(base(), st).replace(/^\s*<div/, `<div data-icons="${esc(st)}"`); }; }
// Open Shorts with (review these animations): the tapped Short grows out of its tile into
// the player the option picks, so each side ends on a clearly different screen and no sentences are needed.
// Shorts player: the Short fills the screen, the action column on the right, title and channel at the
// bottom, the thin Shorts progress line. Regular player: a 16:9 player with the vertical video between black
// bars, the title, channel and comments under it. Regular player fullscreen: black screen, the video at full
// height with the regular player's seekbar and time (no Shorts buttons).
SCN_HOLD.morphe_shorts_player_type = 2400; // three plays per loop
scen("shorts", "shorts_player_type", (box, v) => {
  const shelf = `<div class="dv-feed" style="position:absolute;inset:0;background:#0f0f0f;padding:6px;display:grid;grid-template-columns:1fr 1fr;gap:4px;align-content:start;transition:opacity .25s">
    <div style="grid-column:1/-1;height:8px;width:40%;border-radius:3px;background:#ff0033;opacity:.8"></div>
    ${[5, 6].map(i => `<div class="${i === 5 ? "sh7" : ""}" style="aspect-ratio:9/16;border-radius:5px;background:${ART[i]}"></div>`).join("")}<i style="grid-column:1/-1;height:8px;border-radius:3px;background:#2a2a2a"></i><i style="grid-column:1/-1;height:8px;width:70%;border-radius:3px;background:#2a2a2a"></i></div>`;
  box.innerHTML = device("port", shelf);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"); const W = dev.clientWidth, H = dev.clientHeight;
  const tile = dev.querySelector(".sh7"), tx = tile.offsetLeft + 6, ty = tile.offsetTop + 6; // pageRows-like 6px padding is inside .dv-feed
  const vid = (css) => `<div style="position:absolute;${css};background:${ART[5]}"></div>`;
  const screen = v === "REGULAR_PLAYER"
    ? `<div style="position:absolute;inset:0;background:#0f0f0f"><div style="position:absolute;left:0;right:0;top:0;height:${Math.round(W * 9 / 16)}px;background:#000">${vid("left:39%;right:39%;top:0;bottom:0")}<div style="position:absolute;left:0;right:0;bottom:0;height:2px;background:rgba(255,255,255,.25)"><div style="width:22%;height:2px;background:#ff0033"></div></div></div><div style="position:absolute;left:6px;right:6px;top:${Math.round(W * 9 / 16) + 5}px;display:grid;gap:4px"><i style="display:block;height:6px;width:85%;border-radius:3px;background:#eee"></i><div style="display:flex;gap:3px;align-items:center"><span style="width:10px;height:10px;border-radius:50%;background:${AV[2]};flex:none"></span><i style="height:5px;width:40%;border-radius:3px;background:#555"></i></div><i style="display:block;height:14px;border-radius:4px;background:#272727"></i><i style="display:block;height:14px;border-radius:4px;background:#1e1e1e"></i></div></div>`
    : v === "REGULAR_PLAYER_FULLSCREEN"
    ? `<div style="position:absolute;inset:0;background:#000">${vid("left:14%;right:14%;top:0;bottom:0")}<div style="position:absolute;left:8%;right:8%;bottom:9%;height:2px;background:rgba(255,255,255,.35)"><div style="width:22%;height:2px;background:#ff0033"></div><i style="position:absolute;left:22%;top:-2px;width:6px;height:6px;margin-left:-3px;border-radius:50%;background:#ff0033"></i></div><span style="position:absolute;left:8%;bottom:calc(9% + 5px);font-size:5.5px;color:#ddd">0:04 / 0:19</span>${pb7("full", 7, "#fff").replace('style="', 'style="position:absolute;right:8%;bottom:calc(9% + 4px);')}</div>`
    : `<div style="position:absolute;inset:0">${vid("inset:0")}<div style="position:absolute;right:4px;bottom:20%;display:grid;gap:6px;justify-items:center">${["like", "dislike", "comment", "share"].map(n => sb7(n, 9, "#fff")).join("")}</div><div style="position:absolute;left:6px;bottom:7%;display:grid;gap:3px;width:62%"><div style="display:flex;gap:3px;align-items:center"><span style="width:9px;height:9px;border-radius:50%;background:${AV[2]};flex:none"></span><i style="height:4px;width:50%;border-radius:2px;background:rgba(255,255,255,.75)"></i></div><i style="display:block;height:4px;border-radius:2px;background:rgba(255,255,255,.55)"></i></div><div style="position:absolute;left:0;right:0;bottom:0;height:1.5px;background:rgba(255,255,255,.3)"><div style="width:22%;height:1.5px;background:#fff"></div></div></div>`;
  at(150, () => fingerTo(f, tx + tile.offsetWidth * .5, ty + tile.offsetHeight * .5));
  at(450, () => tapF(f));
  at(620, () => {
    f.classList.remove("show");
    // the tile grows into the screen
    const r = tile.getBoundingClientRect(), d = dev.getBoundingClientRect(), z = d.width / W;
    const x = (r.left - d.left) / z, y = (r.top - d.top) / z, w = r.width / z, h = r.height / z;
    dev.insertAdjacentHTML("beforeend", `<div class="grow7" style="position:absolute;inset:0;overflow:hidden;z-index:2;transform-origin:0 0;border-radius:${5 * W / w}px;transform:translate(${x}px,${y}px) scale(${w / W},${h / H});transition:transform ${380 * scStretch}ms cubic-bezier(.2,0,0,1),border-radius ${380 * scStretch}ms">${screen}</div>`);
    const g = dev.querySelector(".grow7"); void g.offsetWidth; g.style.transform = "none"; g.style.borderRadius = "0";
    dev.querySelector(".dv-feed").style.opacity = ".35";
  });
  return "";
});

Object.assign(DEMOS, {
  // every other loop, so the zones fade in, stay, fade out completely and the player shows clear before the
  // next play (back to back plays cross-faded and read as flashing)
  morphe_swipe_zone_preview() { zonePulse(); label("Swipe zones: left, right and top, with their gesture", false, 1400); },
  morphe_swipe_speed_zone_height() { swipeZones(1400, true); label(`Top zone: ${V("morphe_swipe_speed_zone_height")}% of the player height`, false, 1400); },

});

// Video action bar layout: the pill layouts scroll their row (a finger drags it along and back), the
// minimal one keeps four buttons and its More button opens the menu with all the others
// moves a row's scroll with the finger that drags it (a smooth scrollTo runs on its own clock)
function scrollTween(el, to, ms) {
  const from = el.scrollLeft, t0 = performance.now(), ease = t => 1 - Math.pow(1 - t, 3), id = el.__tw = (el.__tw || 0) + 1;
  const step = () => { if (!el.isConnected || el.__tw !== id) return; /* a newer move, or the demo stopped (it bumps __tw) */ const t = Math.min(1, (performance.now() - t0) / ms); el.scrollLeft = from + (to - from) * ease(t); if (t < 1) requestAnimationFrame(step); };
  requestAnimationFrame(step);
}
DEMOS.morphe_video_action_bar_layout = v => {
  const root = $("stage").firstElementChild, f = finger(); if (!root || !f) return;
  const st = $("stage").getBoundingClientRect(), at = (el, fx = .5) => { const r = el.getBoundingClientRect(); return [r.left - st.left + r.width * fx, r.top - st.top + r.height / 2]; };
  if (String(v) === "MINIMAL") {
    const more = root.querySelector(".mtile[data-more]"); if (!more) return;
    let menu = root.querySelector(".abmenu");
    if (!menu) {
      const items = [["remix", "Remix"], ["dollar", "Thanks"], ["dl", "Download"], ["clip", "Clip"], ["spark", "Ask"], ["flag", "Report"]];
      // a small menu that opens from the More button, as YouTube's overflow menus do
      root.insertAdjacentHTML("beforeend", `<div class="abmenu" style="position:absolute;right:10px;width:46%;z-index:20;background:#282828;border-radius:12px;padding:4px 0;box-shadow:0 6px 24px rgba(0,0,0,.6);opacity:0;scale:.92;transform-origin:85% 100%;transition:opacity .18s,scale .22s var(--ease)">${items.map(([i, t]) => `<div style="display:flex;align-items:center;gap:10px;padding:4px 12px;font-size:12px;color:#f1f1f1">${I(i, "ico", 'style="width:18px;height:18px"')}${t}</div>`).join("")}</div>`);
      menu = root.querySelector(".abmenu");
      const rr = root.getBoundingClientRect(), mr = more.getBoundingClientRect();
      menu.style.top = Math.max(4, mr.top - rr.top + root.scrollTop - menu.offsetHeight - 2) + "px";
      onDemoStop(() => root.querySelectorAll(".abmenu").forEach(n => n.remove()));
    }
    if (demoStep % 2 === 0) { const [x, y] = at(more); tapAt(x, y); dT(() => { more.style.background = "rgba(255,255,255,.12)"; menu.style.opacity = 1; menu.style.scale = "1"; }, 160); }
    else { tapAt(st.width * .5, 40); dT(() => { more.style.background = ""; menu.style.opacity = 0; menu.style.scale = ".92"; }, 160); }
    return;
  }
  const row = root.querySelector(".abrow"); if (!row) return;
  const max = row.scrollWidth - row.clientWidth; if (max < 8) return;
  // back at the start; parts whose pop origin was worked out at the clipped edge get it again
  if (!demoStep) onDemoStop(() => { row.__tw = (row.__tw || 0) + 1; row.scrollLeft = 0; row.querySelectorAll('[style*="--pop"]').forEach(popOrigin); });
  const fwd = demoStep % 2 === 0, [x0, y] = at(row, fwd ? .82 : .25);
  // the sideways drag, 15% quicker than it was (650 ms); where it goes is measured when it goes:
  // the page may still be scrolling to the row (selected from another setting), and a spot measured 120 ms
  // earlier sent the finger up to 76 px above the row
  place(f, x0, y); f.classList.add("hold");
  dT(() => { const [x1, y1] = at(row, fwd ? .25 : .82); place(f, x1, y1, 553); scrollTween(row, fwd ? Math.min(max, 220) : 0, 553); }, 120);
  hideF(f, 780);
};
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { MEMBERS, setMEMBERS, pageRows, bar7, cmt7, toast7, sheet7, DLG7_BOX, holdAt, midOf, covers };
expose({ MEMBERS: () => MEMBERS, setMEMBERS: () => setMEMBERS, sbPanel: () => sbPanel, pageRows: () => pageRows,
  bar7: () => bar7, cmt7: () => cmt7, UNDER_MIN: () => UNDER_MIN, underSide: () => underSide, toast7: () => toast7,
  sheet7: () => sheet7, DLG7_BOX: () => DLG7_BOX, holdAt: () => holdAt, midOf: () => midOf,
  CH_SEARCH_ICO: () => CH_SEARCH_ICO, PL_SEARCH_ICO: () => PL_SEARCH_ICO, dlgPill: () => dlgPill,
  pickDemo: () => pickDemo, COVER_EASE: () => COVER_EASE, cover7: () => cover7, coverOf: () => coverOf,
  coverNow: () => coverNow, covers: () => covers, clearCovers: () => clearCovers, fsVideo: () => fsVideo,
  fullscreenMove: () => fullscreenMove, styledIcons: () => styledIcons, scrollTween: () => scrollTween },
  { MEMBERS: v => (MEMBERS = v), setMEMBERS: v => (setMEMBERS = v), sbPanel: v => (sbPanel = v),
  underSide: v => (underSide = v), toast7: v => (toast7 = v), sheet7: v => (sheet7 = v), holdAt: v => (holdAt = v),
  midOf: v => (midOf = v), dlgPill: v => (dlgPill = v), pickDemo: v => (pickDemo = v), cover7: v => (cover7 = v),
  fullscreenMove: v => (fullscreenMove = v), scrollTween: v => (scrollTween = v) });
