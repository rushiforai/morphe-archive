"use strict";
// Stories: keyboard shortcuts.
import "./new-lists.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { ART, AV, V } from "../core.js";
import { PARTS } from "../parts.js";
import { SCN_HOLD, scen, part7, device, scStretch, SCN_TURNS, later, at, KEEP } from "./kit.js";
import { turnTo } from "./fullscreen.js";
import { pageRows, sheet7 } from "../demos/more.js";
import { ico7, row7, big7, item7, pageTurn7, nav7, feed7, search7, pb7 } from "./kit-more.js";

// ------------------------------------------------------------------ keyboard shortcuts (KeyboardShortcutsPatch, ShortcutActions)
// The phone's screen ends above a strip with the keys of a real keyboard. Both phones get the same presses at the same
// moments; the shortcut acts at the moment its key goes down.
const KEYS8_H = 36, FILM8_MS = 5200;
const KEY8 = { ctrl: "Ctrl", shift: "Shift", space: "Space", home: "Home", end: "End", up: "↑", down: "↓" };
const cap8 = k => `<span class="kc8" data-k="${k}" style="box-sizing:border-box;min-width:${k === "space" ? 50 : /\d/.test(k) ? 12 : 14}px;height:${/\d/.test(k) ? 12 : 13}px;padding:0 ${/\d/.test(k) ? 1 : 3}px;border-radius:3px;border:1px solid #7a7a7a;background:#2c2c2c;box-shadow:0 1.5px 0 #6a6a6a;color:#f1f1f1;font-size:${/^(up|down)$/.test(k) ? 8.5 : 6.5}px;font-weight:600;line-height:${/\d/.test(k) ? 10 : 11}px;text-align:center;transition:transform .08s,box-shadow .08s,background .2s linear,color .2s linear">${KEY8[k] || k.toUpperCase()}</span>`;
// The video: a train at night, the land passing behind it, so playing, pausing, 2× and a single frame can be seen
const film8 = () => {
  const spruce = [[8, 20], [34, 14], [66, 25], [92, 17], [120, 23], [146, 13]].flatMap(([x, h]) => [x, x + 160].map(X => `M${X - h * .35} 72L${X} ${72 - h * 1.5}L${X + h * .35} 72z`)).join("");
  return `<svg viewBox="0 0 160 90" preserveAspectRatio="xMidYMid slice" style="position:absolute;inset:0;width:100%;height:100%;background:linear-gradient(#16204a,#6b4a86 75%)"><circle cx="128" cy="19" r="7" fill="#f6e7b8"/><path d="M0 62L30 40L58 60L90 34L126 58L160 44V90H0z" fill="#2b2d5c"/>
    <g class="fg8"><path d="${spruce}" fill="#0f3b3a"/><path d="M0 72h320v18H0z" fill="#10142a"/><path d="M0 80h320" stroke="#59608f" stroke-width="3" stroke-dasharray="10 10"/></g>
    <rect x="36" y="55" width="88" height="18" rx="5" fill="#d0463c"/>${[42, 55, 68, 81, 94, 107].map(x => `<rect x="${x}" y="59" width="9" height="6" rx="1" fill="#ffe2a0"/>`).join("")}</svg>`;
};
const time8 = t => `${Math.floor(t / 60)}:${String(Math.floor(t % 60)).padStart(2, "0")}`;
// show: the player's controls are up from the start. lend: the story moves the seekbar and the time
const player8 = (show, lend) => `<div class="pl8" style="position:absolute;left:0;right:0;top:0;height:52px;overflow:hidden;background:#000;transform-origin:0 0;z-index:2">${film8()}<div class="nv8" style="position:absolute;inset:0" hidden></div>
  <div class="ct8" style="position:absolute;inset:0;background:rgba(0,0,0,.45);opacity:${show && !V("morphe_keyboard_shortcuts_hide_controls") ? 1 : 0};transition:opacity .2s"><span style="position:absolute;left:3px;top:3px">${pb7("down", 8)}</span><span style="position:absolute;right:3px;top:3px;display:flex;gap:4px">${pb7("cast", 8)}${pb7("cc", 8)}${pb7("gear", 8)}</span>
    <span style="position:absolute;left:50%;top:48%;translate:-50% -50%;display:flex;gap:10px;align-items:center">${part7(PARTS.player.prevNext, ico7("prev", 9))}<span class="pp8" style="display:grid">${ico7("pause", 14)}</span>${part7(PARTS.player.prevNext, ico7("next", 9))}</span>
    ${part7(PARTS.player.time, `<span class="tm8" style="position:absolute;left:4px;bottom:5px;font-size:6px;line-height:1">0:30 / 2:00</span>`, true, lend)}<span style="position:absolute;right:3px;bottom:4px">${pb7("full", 8)}</span></div>
  ${part7(PARTS.player.seekbar, `<div style="position:absolute;left:0;right:0;bottom:0;height:2px;background:rgba(255,255,255,.35)"><i class="sp8" style="display:block;height:2px;width:25%;background:#f03;transition:width .25s var(--ease)"></i></div>`, true, lend)}</div>`;
const under8 = lend => pageRows(`<i style="height:46px"></i><b class="ti8" style="font-size:7px">Night train to Bodø</b>${part7(PARTS.watch.channel, `<div class="ch8" style="display:flex;gap:4px;align-items:center;font-size:6px;color:#aaa"><span style="width:9px;height:9px;border-radius:50%;background:${AV[3]}"></span>nightrails</div>`, false, lend)}` + part7(PARTS.watch.related, row7(2, "Building a tiny cabin"), false, lend) + part7(PARTS.watch.related, row7(4, "Lo-fi beats"), false, lend));
const watch8 = (show, lend) => under8() + player8(show, lend);
const home8 = () => pageRows(feed7(`<div class="fd8" style="display:grid;gap:5px;transition:opacity .25s">${big7(3, "Building a tiny cabin")}${row7(4, "Lo-fi beats")}</div>`)) + nav7();
// keys: the rows of keys under the screen, "shift , ."
function keys8(box, keys, page) {
  box.innerHTML = device("port", `<div class="ap8" style="position:absolute;left:0;right:0;top:0;bottom:${KEYS8_H}px;overflow:hidden;background:#0f0f0f">${page}</div>
    <div class="kb8" data-part="" style="position:absolute;left:0;right:0;bottom:0;height:${KEYS8_H}px;box-sizing:border-box;border-top:2px solid #555;background:#161616;display:grid;align-content:center;justify-content:center;gap:3px">${keys.map(r => `<div style="display:flex;gap:3px;justify-content:center">${r.split(" ").map(cap8).join("")}</div>`).join("")}</div>`);
  const dev = box.querySelector(".dev"), q = s => dev.querySelector(s), k = { dev, q, t: 30, on: true };
  k.roll = from => { const g = q(".fg8"); if (g) { k.film = g.animate([{ transform: "none" }, { transform: "translateX(-160px)" }], { duration: FILM8_MS, iterations: Infinity }); if (from) k.film.currentTime = from; } };
  k.roll();
  const down = (key, is) => { const c = q(`[data-k="${key}"]`); if (c) Object.assign(c.style, { transform: is ? "translateY(1.5px)" : "", background: is ? "#e8eaed" : "#2c2c2c", color: is ? "#111" : "#f1f1f1", boxShadow: is ? "0 0 0 #6a6a6a" : "0 1.5px 0 #6a6a6a" }); };
  k.hold = (a, b, key) => { at(a, () => down(key, true)); at(b, () => down(key, false)); };
  k.press = (ms, key, act) => { at(ms, () => { down(key, true); if (act) act(); }); at(ms + 220, () => down(key, false)); };
  k.controls = is => { q(".ct8").style.opacity = is ? 1 : 0; };
  // pausing or seeking brings the player's controls up, unless Keep the player controls hidden is on (PlayerControlsHider)
  k.acted = () => k.controls(!V("morphe_keyboard_shortcuts_hide_controls"));
  k.seek = t => { k.t = Math.max(0, Math.min(119, t)); q(".sp8").style.width = k.t / 1.2 + "%"; q(".tm8").textContent = time8(k.t) + " / 2:00"; k.acted(); }; // (VideoInformation.seekTo stops a second before the end)
  k.play = is => { k.on = is; k.film[is ? "play" : "pause"](); q(".pp8").innerHTML = ico7(is ? "pause" : "play", 14); k.acted(); };
  k.full = () => { const from = k.film.currentTime; turnTo(dev, "land", `<div style="position:absolute;inset:0;background:#000">${film8()}</div>`); later(() => k.roll(from), 190); };
  at(0, KEEP);
  return k;
}
// the phone's own volume panel (AudioManager.FLAG_SHOW_UI)
function volume8(k, level) {
  let p = k.q(".vo8");
  if (!p) {
    k.q(".ap8").insertAdjacentHTML("beforeend", `<div class="vo8" data-part="" style="position:absolute;right:4px;top:36px;width:14px;padding:3px 0;border-radius:7px;background:#303134;box-shadow:0 2px 6px #000;display:grid;justify-items:center;gap:3px;z-index:5"><div style="width:6px;height:42px;border-radius:3px;background:#5f6368;overflow:hidden;position:relative"><i style="position:absolute;left:0;right:0;bottom:0;height:60%;border-radius:3px;background:#e8eaed;transition:height .15s var(--ease)"></i></div><span style="display:grid"></span></div>`);
    p = k.q(".vo8"); p.animate([{ opacity: 0, transform: "translateX(8px)" }, { opacity: 1, transform: "none" }], { duration: 180 * scStretch }); void p.offsetWidth;
  }
  p.querySelector("i").style.height = level + "%"; p.lastElementChild.innerHTML = ico7(level ? "vol" : "mute", 8);
}

SCN_TURNS.add("morphe_keyboard_shortcuts").add("morphe_keyboard_shortcut_fullscreen"); // (k.full turns the phone)
// The switch over all of them: Off, the app has none of these keys
SCN_HOLD.morphe_keyboard_shortcuts = 5000;
scen("look", "keyboard_shortcuts", (box, on) => {
  const k = keys8(box, ["k l f"], watch8());
  k.press(1000, "k", on && (() => k.play(false)));
  k.press(1900, "k", on && (() => k.play(true)));
  k.press(2700, "l", on && (() => k.seek(40)));
  k.press(3500, "f", on && (() => k.full()));
  return "";
});
scen("look", "keyboard_shortcut_play_pause", (box, on) => {
  const k = keys8(box, ["k"], watch8());
  k.press(1000, "k", on && (() => k.play(false)));
  k.press(2300, "k", on && (() => { k.play(true); later(() => k.controls(false), 700 * scStretch); }));
  return "";
});
SCN_HOLD.morphe_keyboard_shortcut_play_pause = 4200;
// Holding space (startHoldSpeed): twice the speed until it is let go. Off, the app plays or pauses on every repeat of the held key
SCN_HOLD.morphe_keyboard_shortcut_hold_speed = 4400;
scen("look", "keyboard_shortcut_hold_speed", (box, on) => {
  const k = keys8(box, ["space"], watch8()), pill = t => { k.q(".rd8").textContent = t; };
  k.q(".pl8").insertAdjacentHTML("beforeend", `<div class="rd8 toastin" style="top:auto;bottom:4px;left:69%;z-index:2">1×</div>`);
  k.hold(1000, 3200, "space");
  if (on) { at(1400, () => { k.film.playbackRate = 2; pill("2×"); }); at(3200, () => { k.film.playbackRate = 1; pill("1×"); }); }
  else for (let t = 1000; t < 3200; t += 240) at(t, () => k.play(!k.on));
  return "";
});
SCN_HOLD.morphe_keyboard_shortcut_seek = 4200;
scen("look", "keyboard_shortcut_seek", (box, on) => {
  const k = keys8(box, ["j l"], watch8(true, true)), s = Number(String(V("morphe_keyboard_shortcut_seek_length")).split("_")[1]) || 10;
  k.press(1000, "l", on && (() => k.seek(k.t + s)));
  k.press(1900, "l", on && (() => k.seek(k.t + s)));
  k.press(2800, "j", on && (() => k.seek(k.t - s)));
  return "";
});
scen("look", "keyboard_shortcut_seek_length", (box, v) => {
  const k = keys8(box, ["j l"], watch8(true, true));
  k.press(1000, "l", () => k.seek(30 + Number(v.split("_")[1])));
  return "";
});
// Each press a quarter faster or slower (SPEED_STEP)
SCN_HOLD.morphe_keyboard_shortcut_speed = 4700;
scen("look", "keyboard_shortcut_speed", (box, on) => {
  const k = keys8(box, ["shift , ."], watch8()), to = r => on && (() => { k.film.playbackRate = r; k.q(".rd8").textContent = r + "×"; });
  k.q(".pl8").insertAdjacentHTML("beforeend", `<div class="rd8 toastin" style="top:auto;bottom:4px;left:69%;z-index:2">1×</div>`);
  k.hold(750, 3500, "shift");
  k.press(1000, ".", to(1.25)); k.press(1900, ".", to(1.5)); k.press(3000, ",", to(1.25));
  return "";
});
// Pauses and moves the video by 33 ms (STEP_MILLISECONDS); drawn larger, so the step is seen
SCN_HOLD.morphe_keyboard_shortcut_step = 4200;
scen("look", "keyboard_shortcut_step", (box, on) => {
  const k = keys8(box, [", ."], watch8()), step = d => on && (() => { if (k.on) k.play(false); else k.acted(); k.film.currentTime += d * 170; });
  [1000, 1650, 2300].forEach(t => k.press(t, ".", step(1))); k.press(2950, ",", step(-1));
  return "";
});
SCN_HOLD.morphe_keyboard_shortcut_start_end = 3400;
scen("look", "keyboard_shortcut_start_end", (box, on) => {
  const k = keys8(box, ["home end"], watch8(true, true));
  k.press(1000, "home", on && (() => k.seek(0)));
  k.press(2200, "end", on && (() => k.seek(120)));
  return "";
});
SCN_HOLD.morphe_keyboard_shortcut_percentage = 3400;
scen("look", "keyboard_shortcut_percentage", (box, on) => {
  const k = keys8(box, ["1 2 3 4 5", "6 7 8 9 0"], watch8(true, true));
  k.press(1000, "5", on && (() => k.seek(60)));
  k.press(2200, "8", on && (() => k.seek(96)));
  return "";
});
// Off, the app's own use of the arrows: they move the focus from one thing on the screen to the next
SCN_HOLD.morphe_keyboard_shortcut_volume = 4200;
scen("look", "keyboard_shortcut_volume", (box, on) => {
  const k = keys8(box, ["up down"], under8(!on) + player8()), spots = [".ch8", ".ch8 + div", ".ch8 + div + div"].map(k.q);
  const focus = i => () => spots.forEach((e, n) => { e.style.outlineColor = n === i ? "#fff" : "transparent"; e.style.background = n === i ? "rgba(255,255,255,.18)" : "transparent"; });
  if (!on) spots.forEach(e => Object.assign(e.style, { outline: "1px solid transparent", outlineOffset: "1.5px", borderRadius: "2px", background: "transparent", transition: `outline-color ${250 * scStretch}ms,background ${250 * scStretch}ms` }));
  k.press(1000, "down", on ? () => volume8(k, 50) : focus(0));
  k.press(1700, "down", on ? () => volume8(k, 40) : focus(1));
  k.press(2500, "up", on ? () => volume8(k, 50) : focus(0));
  return "";
});
SCN_HOLD.morphe_keyboard_shortcut_mute = 3600;
scen("look", "keyboard_shortcut_mute", (box, on) => {
  const k = keys8(box, ["m"], watch8());
  k.press(1000, "m", on && (() => volume8(k, 0)));
  k.press(2400, "m", on && (() => volume8(k, 60)));
  return "";
});
scen("look", "keyboard_shortcut_fullscreen", (box, on) => {
  const k = keys8(box, ["f"], watch8());
  k.press(1000, "f", on && (() => k.full()));
  return "";
});
// Back out of the video (toggleMiniplayer): the miniplayer of the picked type, and I again opens it
SCN_HOLD.morphe_keyboard_shortcut_miniplayer = 4200;
scen("look", "keyboard_shortcut_miniplayer", (box, on) => {
  const bar = /^(DEFAULT|MINIMAL)/.test(String(V("morphe_miniplayer_type")));
  const k = keys8(box, ["i"], `${home8()}<div class="mb8" style="position:absolute;left:4px;right:4px;bottom:20px;height:16px;border-radius:4px;background:#282828;display:flex;gap:4px;align-items:center;padding:0 4px 0 32px;font-size:6px;opacity:0;transition:opacity .3s"><span style="flex:1;min-width:0;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">Night train to Bodø</span>${ico7("pause", 8)}${ico7("close", 8)}</div>
    <div class="wp8" style="position:absolute;inset:0;transition:opacity .35s,transform .45s var(--ease)">${under8()}</div>${player8()}`);
  const pl = k.q(".pl8"), ap = k.q(".ap8"), W = ap.clientWidth, H = ap.clientHeight, w = bar ? 28 : 42, sc = w / W, h = 52 * sc;
  pl.style.transition = `transform ${450 * scStretch}ms var(--ease)`;
  const mini = is => on && (() => {
    pl.style.transform = is ? `translate(${bar ? 4 : W - w - 5}px, ${H - (bar ? 20 : 21) - h}px) scale(${sc})` : "";
    Object.assign(k.q(".wp8").style, { opacity: is ? 0 : 1, transform: is ? "translateY(40%)" : "" }); k.q(".mb8").style.opacity = is && bar ? 1 : 0;
  });
  k.press(1000, "i", mini(true)); k.press(2600, "i", mini(false));
  return "";
});
// The player's Next and Previous buttons (clickPlayerButton), here in a playlist
SCN_HOLD.morphe_keyboard_shortcut_next_previous = 4600;
scen("look", "keyboard_shortcut_next_previous", (box, on) => {
  const list = [[6, "Night train to Bodø"], [4, "Lo-fi beats"]];
  const k = keys8(box, ["shift n p"], pageRows(`<i style="height:46px"></i><b class="ti8" style="font-size:7px"></b><div class="pn8" style="font-size:6px;color:#aaa"></div>` + list.map(([i, t]) => `<div class="li8" style="border-radius:3px">${row7(i, t, i === 6 ? `<div style="position:absolute;inset:0;border-radius:2px;overflow:hidden">${film8().replace("fg8", "")}</div>` : "")}</div>`).join("")) + player8());
  const show = n => { const nv = k.q(".nv8"); nv.hidden = !n; nv.style.background = ART[list[n][0]]; k.q(".ti8").textContent = list[n][1]; k.q(".pn8").textContent = `Road trip mix · ${n + 2} / 12`; k.q(".sp8").style.width = n ? "1%" : "25%";
    k.dev.querySelectorAll(".ap8:not(.pt7) .li8").forEach((e, i) => { e.style.background = i === n ? "#333" : ""; }); };
  show(0);
  const go = n => on && (() => pageTurn7(k.q(".ap8"), () => show(n), "fade"));
  k.hold(750, 3200, "shift");
  k.press(1000, "n", go(1)); k.press(2700, "p", go(0));
  return "";
});
// The top bar's search button (openSearch)
scen("look", "keyboard_shortcut_search", (box, on) => {
  const k = keys8(box, ["ctrl f"], home8());
  k.hold(750, 1350, "ctrl");
  k.press(1000, "f", on && (() => { const ap = k.q(".ap8"); pageTurn7(ap, () => { ap.innerHTML = pageRows(search7(`<span style="color:#aaa;font-size:5px">Search YouTube</span>`, ["night train", "tiny cabin", "lo-fi beats", "northern lights"].map(t => item7("history", t)).join(""))); }, "fade"); }));
  return "";
});
// The feed reloads as when it is pulled down (refreshFeed)
SCN_HOLD.morphe_keyboard_shortcut_refresh = 3400;
scen("look", "keyboard_shortcut_refresh", (box, on) => {
  const k = keys8(box, ["ctrl r"], home8());
  k.hold(750, 1350, "ctrl");
  k.press(1000, "r", on && (() => k.q(".ap8").insertAdjacentHTML("beforeend", `<div class="spin7"><i></i></div>`)));
  if (on) at(1900, () => { const fd = k.q(".fd8"); fd.style.opacity = 0; later(() => { fd.innerHTML = big7(6, "Stove install, part 2") + row7(1, "Live: northern lights"); fd.style.opacity = 1; k.q(".spin7").remove(); }, 260); });
  return "";
});
// Control on its own opens the app's own list. The app's keys, as KeyboardShortcutsPatch names them: space, the left and
// right arrows (with alt: the chapter) and C
scen("look", "keyboard_shortcuts_show_list", (box, on) => {
  const k = keys8(box, ["ctrl"], watch8());
  k.press(1000, "ctrl", on && (() => sheet7(k.q(".ap8"), `<b>Keyboard shortcuts</b>` + [["Play or pause", "Space"], ["Rewind", "←"], ["Fast forward", "→"], ["Previous chapter", "Alt ←"], ["Next chapter", "Alt →"], ["Captions", "C"]].map(([t, c]) => `<div style="display:flex;justify-content:space-between;font-size:6.5px"><span>${t}</span><span style="color:#aaa">${c}</span></div>`).join(""))));
  return "";
});
// Off, a press that seeks or pauses brings the player's controls up over the video
SCN_HOLD.morphe_keyboard_shortcuts_hide_controls = 3600;
scen("look", "keyboard_shortcuts_hide_controls", (box, on) => {
  const k = keys8(box, ["k l"], watch8(false, true));
  k.acted = () => k.controls(!on);
  k.press(1000, "l", () => k.seek(60));
  k.press(2300, "k", () => k.play(false));
  return "";
});
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
expose({ KEYS8_H: () => KEYS8_H, FILM8_MS: () => FILM8_MS, KEY8: () => KEY8, cap8: () => cap8, film8: () => film8,
  time8: () => time8, player8: () => player8, under8: () => under8, watch8: () => watch8, home8: () => home8,
  keys8: () => keys8, volume8: () => volume8 },
  { keys8: v => (keys8 = v), volume8: v => (volume8 = v) });
