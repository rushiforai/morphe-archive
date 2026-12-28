"use strict";
// Stories: car displays (ChangeFormFactorPatch).
import "./screens.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { ART, V } from "../core.js";
import { PARTS } from "../parts.js";
import { scen, part7, device, scStretch, later, at, fingerTo } from "./kit.js";
import { ico7, NAV_ORDER, barNow, top7 } from "./kit-more.js";

// ---------- Car displays (ChangeFormFactorPatch, patches/car: CarDisplay, CarNavigationBar; needed
// animations). YouTube parked on a car display (Android Auto, DriveDeck) is drawn on a wide screen in a dashboard
// bezel; "any external display" is drawn on a monitor. The phone layout there is YouTube's phone feed stretched to
// the screen (one huge video per row); the automotive layout is the car form factor's grid of large tiles.
const CAR_BEZEL = "border-radius:8px;border:4px solid #262626;box-shadow:0 2px 0 3px #0b0b0b;background:#000";
const MON_BEZEL = "border-radius:3px;border:3px solid #3a3a3a;border-bottom-width:6px;background:#000";
const CAR_TITLES = ["Building a tiny cabin", "Night train to Bodø", "Rain on a tin roof", "Lo-fi beats", "Why ice is slippery", "Fjord timelapse"];
const carNav = () => part7(PARTS.app.navBar, `<div class="cn7" style="position:absolute;left:0;right:0;bottom:0;height:14px;background:#0f0f0f;border-top:1px solid #222;display:flex;justify-content:space-around;align-items:center;overflow:hidden">${barNow(NAV_ORDER, ["home", "shorts", "subs", "you"], 7).join("")}<i class="cnt7" style="position:absolute;left:0;top:0;height:1px;width:0;background:#3ea6ff"></i></div>`, true);
// fit: the first video a little shorter so the title under it is whole (Automotive layout on car displays).
// The auto-hide stories keep it cut by the bar on purpose: hiding the bar is what brings it into view.
const carPhoneUI = (fit) => `<div class="cpg7" style="position:absolute;left:0;right:0;top:0;bottom:14px;background:#0f0f0f;padding:4px 10px;font-size:6px;color:#ddd;display:grid;grid-auto-rows:max-content;gap:3px;overflow:hidden">${top7()}<div style="height:${fit ? 52 : 60}px;border-radius:3px;background:${ART[3]}"></div><div>${CAR_TITLES[0]}</div><div style="height:60px;border-radius:3px;background:${ART[4]}"></div></div>`;
const carAutoUI = () => `<div class="cpg7" style="position:absolute;left:0;right:0;top:0;bottom:14px;background:#0f0f0f;padding:5px 8px;font-size:6.5px;color:#ddd;display:grid;grid-auto-rows:max-content;gap:4px;overflow:hidden"><b style="font-size:8px">Home</b><div style="display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:5px">${[3, 4, 6, 2, 5, 1].map((a, i) => `<div><div style="height:25px;border-radius:3px;background:${ART[a]}"></div><div style="margin-top:1px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${CAR_TITLES[i]}</div></div>`).join("")}</div></div>`;
// the screen comes on with YouTube in the layout it gets there
function carOpen(box, bezel, auto, asCar = false, fit = false) {
  if (bezel === MON_BEZEL) return monOpen(box, auto, asCar);
  box.innerHTML = device("land", `<div class="cs7" style="position:absolute;inset:0;opacity:0">${auto ? carAutoUI() : carPhoneUI(fit)}${carNav()}</div>`, bezel);
  const dev = box.querySelector(".dev");
  at(300, () => dev.querySelector(".cs7").animate([{ opacity: 0, transform: "scale(.97)" }, { opacity: 1, transform: "none" }], { duration: 420 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" }));
  return dev;
}
// Any external display (the story was not right, it looked like the car screen): a monitor on its
// stand with the phone in front of it on a cable. The phone is plugged in, the monitor comes on, and YouTube opens
// there in the layout that display gets (the phone keeps its own screen).
// asCar (Use on any external display On; "not made clear what the ON option does"): Morphe counts the monitor
// as a car display (CarDisplay.isCarDisplay, CAR_DISPLAY_ANY: "every display other than the phone screen ... including
// a TV or a monitor"). A car badge pops up on the monitor's corner as the screen comes on, so the two sides differ by it
// at a glance, and the screen shows the layout a car display gets.
const CAR_GLYPH = `<svg viewBox="0 0 24 24" style="width:100%;height:100%;display:block"><path fill="currentColor" d="M5 11l1.6-4.6A2 2 0 0 1 8.5 5h7a2 2 0 0 1 1.9 1.4L19 11a2 2 0 0 1 2 2v4a1 1 0 0 1-1 1h-1a2 2 0 0 1-4 0H9a2 2 0 0 1-4 0H4a1 1 0 0 1-1-1v-4a2 2 0 0 1 2-2zm2.1 0h9.8l-1.2-3.5a.8.8 0 0 0-.7-.5H9a.8.8 0 0 0-.7.5zM7 15.5A1.25 1.25 0 1 0 7 13a1.25 1.25 0 0 0 0 2.5zm10 0a1.25 1.25 0 1 0 0-2.5 1.25 1.25 0 0 0 0 2.5z"/></svg>`;
function monOpen(box, auto, asCar = false) {
  const badge = asCar ? `<span class="mcar7" style="position:absolute;right:4px;top:4px;z-index:3;width:13px;height:13px;padding:2px;border-radius:50%;background:#3ea6ff;color:#0f0f0f;box-shadow:0 1px 3px rgba(0,0,0,.5);opacity:0">${CAR_GLYPH}</span>` : "";
  const scr = `<div class="scr7" style="position:absolute;left:30px;right:0;top:0;height:86px;${MON_BEZEL};box-sizing:border-box;overflow:hidden">`
    + `<div class="cs7" style="position:absolute;inset:0;opacity:0">${auto ? carAutoUI() : carPhoneUI()}${carNav()}</div>${badge}</div>`;
  const stand = `<i style="position:absolute;left:calc(30px + (100% - 30px) / 2 - 3px);top:86px;width:6px;height:14px;background:#2e2e2e"></i><i style="position:absolute;left:calc(30px + (100% - 30px) / 2 - 22px);top:99px;width:44px;height:4px;border-radius:2px;background:#3a3a3a"></i>`;
  const phone = `<div class="mph7" data-part="" style="position:absolute;left:2px;bottom:4px;width:20px;height:38px;border:2px solid #555;border-radius:4px;background:#0f0f0f;box-sizing:border-box;display:grid;place-items:center">${ico7("cast", 9, "#aaa")}</div>`;
  const cable = `<svg class="mcb7" viewBox="0 0 190 108" style="position:absolute;inset:0;width:100%;height:100%;overflow:visible;pointer-events:none"><path d="M12 104 C 12 108, 26 108, 30 96 L 40 84" fill="none" stroke="#666" stroke-width="1.5" stroke-linecap="round" pathLength="1" stroke-dasharray="1" stroke-dashoffset="1"/></svg>`;
  box.innerHTML = device("land", cable + stand + scr + phone, "border-color:transparent;background:transparent;overflow:visible;contain:size layout");
  const dev = box.querySelector(".dev"), ease = "cubic-bezier(.2,.8,.2,1)";
  at(100, () => dev.querySelector(".mcb7 path").animate([{ strokeDashoffset: 1 }, { strokeDashoffset: 0 }], { duration: 260 * scStretch, easing: ease, fill: "forwards" }));
  at(360, () => { dev.querySelector(".mph7 svg")?.animate([{ transform: "scale(1)" }, { transform: "scale(1.25)" }, { transform: "scale(1)" }], { duration: 300 * scStretch, easing: ease });
    dev.querySelector(".cs7").animate([{ opacity: 0, transform: "scale(.97)" }, { opacity: 1, transform: "none" }], { duration: 420 * scStretch, easing: ease, fill: "forwards" }); });
  if (asCar) at(560, () => dev.querySelector(".mcar7").animate([{ opacity: 0, transform: "scale(.3)" }, { opacity: 1, transform: "scale(1.3)", offset: .6 }, { opacity: 1, transform: "none" }], { duration: 420 * scStretch, easing: ease, fill: "forwards" }));
  return dev;
}
// Automotive layout on car displays: On, the car display gets the automotive layout; Off, the phone layout
scen("look", "change_form_factor_car_display", (box, on) => { carOpen(box, CAR_BEZEL, on, false, true); return ""; });
// Use on any external display: a monitor counts as a car display, so it gets the automotive layout (with Automotive
// layout on car displays on) and the bar that hides; Off, a monitor is no car display and keeps the phone layout
// (it needs one of the two: with only the auto-hide on, the monitor gets the bar that hides; with neither on yet, the
// automotive layout is shown, the first of the two)
scen("look", "change_form_factor_car_display_any", (box, on) => {
  const auto = !!V("morphe_change_form_factor_car_display"), hide = !!V("morphe_change_form_factor_car_display_hide_navigation_bar");
  if (on && hide) carAutoHide(box, true, Number(V("morphe_change_form_factor_car_display_hide_navigation_bar_delay")) || 5, MON_BEZEL, auto, true);
  else carOpen(box, MON_BEZEL, on && (auto || !hide), on);
  return "";
});
// Auto-hide navigation bar on car displays (CarNavigationBar): the bar collapses after the delay (the page takes its
// room), and a swipe up from the bottom edge brings it back. The thin line along its top runs down the delay.
function carAutoHide(box, hide, delayS, bezel = CAR_BEZEL, auto = !!V("morphe_change_form_factor_car_display"), asCar = false) {
  const dev = carOpen(box, bezel, auto, asCar), f = dev.querySelector(".finger"), sc = dev.querySelector(".scr7");
  // the finger swipes up from the bottom edge of the screen (the monitor's own screen when there is one)
  const x0 = sc ? sc.offsetLeft : 0, W = sc ? sc.offsetWidth : dev.clientWidth, H = sc ? sc.offsetTop + sc.offsetHeight - 3 : dev.clientHeight;
  if (!hide) return;
  const wait = Math.min(4200, Math.max(500, delayS * 140)); // a second of delay is 0.14 s here, so the stories fit
  const nav = dev.querySelector(".cn7"), pg = dev.querySelector(".cpg7"), T = ms => ({ duration: ms * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "forwards" });
  at(750, () => dev.querySelector(".cnt7").animate([{ width: "100%" }, { width: "0%" }], { duration: wait, easing: "linear", fill: "forwards" }));
  later(() => { nav.animate([{ height: "14px" }, { height: "0px" }], T(320)); pg.animate([{ bottom: "14px" }, { bottom: "0px" }], T(320)); }, (750 * scStretch) + wait);
  const back = (750 * scStretch) + wait + 700 * scStretch;
  later(() => fingerTo(f, x0 + W / 2, H - 3), back);
  later(() => fingerTo(f, x0 + W / 2, H - 28, 260), back + 120 * scStretch);
  later(() => { f.classList.remove("show"); nav.animate([{ height: "0px" }, { height: "14px" }], T(300)); pg.animate([{ bottom: "0px" }, { bottom: "14px" }], T(300)); }, back + 420 * scStretch);
}
scen("look", "change_form_factor_car_display_hide_navigation_bar", (box, on) => { carAutoHide(box, on, Number(V("morphe_change_form_factor_car_display_hide_navigation_bar_delay")) || 5); return ""; });
scen("look", "change_form_factor_car_display_hide_navigation_bar_delay", (box, v) => { carAutoHide(box, true, Number(v) || 5); return ""; });
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
expose({ CAR_BEZEL: () => CAR_BEZEL, MON_BEZEL: () => MON_BEZEL, CAR_TITLES: () => CAR_TITLES, carNav: () => carNav,
  carPhoneUI: () => carPhoneUI, carAutoUI: () => carAutoUI, carOpen: () => carOpen, CAR_GLYPH: () => CAR_GLYPH,
  monOpen: () => monOpen, carAutoHide: () => carAutoHide },
  { carOpen: v => (carOpen = v), monOpen: v => (monOpen = v), carAutoHide: v => (carAutoHide = v) });
