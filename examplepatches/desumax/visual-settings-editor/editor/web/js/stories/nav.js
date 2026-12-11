"use strict";
// Stories: the navigation bar (glass bar).
import "./shorts.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { $ } from "../dom.js";
import { ART, def, PREF, slid, V } from "../core.js";
import { navBar, glassNavOn, setNavBar, glassPaint } from "../scenes/nav.js";
import { SCN_HOLD, scen, pairPill, device, devScale, scStretch, situation, at, fingerTo, tapF } from "./kit.js";
import { pageRows, holdAt } from "../demos/more.js";
import { top7, row7, morpheMenu7, ytSettings7, nav7 } from "./kit-more.js";

// ------------------------------------------------------------------ navigation: glass bar
// Drawn from YouTubeGlassNavigationBar, GlassNavigationBarLayout and GlassCapsuleDrawable (dark style):
// a capsule 12 dp from the screen edges and 10 dp above the bottom; height = Glass navigation bar size %
// of the bar's 52 dp (never less than the buttons need); corners 0.3 x the height, 0.5 (round ends) with
// Round glass navigation bar; fill = the app background lifted 14% toward white at alpha 0.5 x opacity/50
// (Glass opacity 20 = a clear glass); a light rim on top; a soft pill behind the selected tab. Maximum
// width and Button spacing (same size dialog) shape the width: each button is its content plus the
// spacing, at least 48 dp, all within the most width; buttons that don't fit are cut.
// (The match used to look for an older opening tag of the bar, so glass changed nothing in the preview.)
{
  const base = navBar;
  let measure = null;
  const textW = t => { measure = measure || document.createElement("canvas").getContext("2d"); measure.font = "10px Roboto, sans-serif"; return measure.measureText(t).width; };
  setNavBar(function (plain) {
    const html = base(plain);
    if (!glassNavOn()) return html;
    const num = (k, d) => { const key = "morphe_navigation_bar_glass_" + k, v = V(key); return PREF[key] ? slid(key) : v === "" || v == null || !isFinite(Number(v)) ? d : Number(v); };
    const tpl = document.createElement("template"); tpl.innerHTML = html.trim();
    const bar = tpl.content.firstElementChild; if (!bar) return html;
    // the buttons drawn (a hidden one is drawn collapsed: "off") and the content of the widest: icon and label
    // (GlassNavigationBarLayout.measureButtons)
    const tabs = [...bar.children].filter(e => e.classList.contains("ntab") && !e.classList.contains("off"));
    const labelOf = e => { const l = e.querySelector('[data-k="morphe_hide_navigation_button_labels"]'); return l && !l.classList.contains("off") ? l.textContent.trim() : ""; };
    const labels = tabs.map(labelOf), anyLabel = labels.some(Boolean);
    const content = Math.ceil(Math.max(24, ...labels.map(t => t ? textW(t) : 0))), contentH = anyLabel ? 38 : 24;
    // getButtonsLayout: the most width is the screen less 12 dp each side, times Maximum width; a button is its
    // content plus Button spacing (at least 48 dp, content + 8 dp to fit); buttons that don't fit are hidden from the end
    const W = ($("stage") && $("stage").clientWidth) || 360, maxW = Math.max(0, (W - 24) * num("width", 100) / 100);
    const minBtn = Math.max(48, content + 8), shown = Math.max(1, Math.min(tabs.length || 1, Math.floor(maxW / minBtn)));
    const bw = Math.floor(Math.min(Math.max(48, content + num("button_spacing", 48)), maxW / shown));
    tabs.slice(shown).forEach(e => e.classList.add("gcut"));
    if (tabs[0]) tabs[0].classList.add("gsel"); // the selected button (Home) has the indicator
    // getCapsuleHeight: Glass navigation bar size % of the bar's 52 dp, never less than the content + 4 dp each side
    const minH = contentH + 8, h = Math.max(minH, Math.round(Math.max(52, minH) * num("height", 100) / 100));
    const r = (V("morphe_navigation_bar_glass_round") ? .5 : .3) * h;
    // GlassCapsuleDrawable, dark style: fill = the app background lifted 14% toward white at 0.5 x opacity/50, a soft
    // white sheen at the top, a rim lit from outside (top 30%, ends 50%, bottom 6%) with a dark line inside it,
    // a faint shadow; the app's own blurred background shows through (translucent bar, Android 14+)
    const alpha = Math.min(1, .5 * num("opacity", 20) / 50);
    bar.classList.add("glassnav");
    // Glass navigation bar edge (getRimScale: the light edge drawn, or none) and bottom margin (BOTTOM_MARGIN: room added
    // under the capsule, so it floats higher; 0 to 48 dp)
    const rim = V("morphe_navigation_bar_glass_edge") === false ? 0 : 1, lift = Math.max(0, num("bottom_margin", 0));
    bar.setAttribute("style", `--gr:${r}px;--gbw:${bw}px;width:${shown * bw}px;height:${h}px;border-radius:${r}px;margin-bottom:${10 + lift}px;${glassPaint(alpha, rim)}`);
    return bar.outerHTML;
  });
}
def("nav", "style", "navigation_bar_glass navigation_bar_glass_opacity navigation_bar_glass_height navigation_bar_glass_round navigation_bar_glass_width navigation_bar_glass_button_spacing navigation_bar_glass_edge navigation_bar_glass_bottom_margin");
scen("nav", "disable_auto_hide_navigation_bar", (box, on) => {
  situation("Scrolling the home feed");
  box.innerHTML = device("port", `<div class="feedscroll" style="position:absolute;left:0;right:0;top:0;transition:transform 1s var(--ease)">${[0, 1, 2, 3, 4].map(i => `<div style="height:46px;margin:6px;background:${ART[i]};border-radius:4px"></div>`).join("")}</div>${nav7().replace('<div style="', '<div class="nb" style="transition:transform .35s var(--ease);')}`); // the bar shows its tab icons
  at(300, () => { box.querySelector(".feedscroll").style.transform = "translateY(-90px)"; if (!on) box.querySelector(".nb").style.transform = "translateY(100%)"; });
  return on ? "The navigation bar stays while scrolling" : "The navigation bar slides away while scrolling";
});
// NavigationBarPatch.useAnimatedNavigationButtons turns on YouTube's own flag 45680008 ("animated navigation
// tabs"; summary: animates transitions when switching between tabs; needs a restart). Morphe draws nothing
// itself and its code says only that the tab switch is animated (no views, timings or curves of its own), so
// the story draws only that (the review, Dec 2: refine from Morphe's code): On, the tapped icon fills in
// with one soft pop and the new page fades in; Off, the icon and page swap in a single frame. (The ring, the
// tilt and the page slide of Nov 29 were made up and are gone.)
scen("nav", "navigation_bar_animations", (box, on) => {
  // the tabs are visited there and back (Home, Shorts, Subscriptions, Home), so the switch is seen several times, not
  // once (Max: "navigate back and forth to demonstrate what kind of animations are added")
  // Played at half speed, both phones (Max, Dec 10 19:50: one pill under both, both slowed), told by one info pill (Max, Dec 10: "animation continues to struggle to
  // show the transition improvement. how about in the bottom you include 1 single info pill saying animation was slowed
  // 0.5x and then run it correctly"); the hand taps each icon where it is on the screen (it was placed from the bar's own
  // offsets) and stays on it through the tap, then lifts off before the pop.
  const SLOW = 2, feed = n => [0, 1, 2].map(i => `<div style="height:38px;margin:5px;background:${ART[(i + n) % ART.length]};border-radius:4px"></div>`).join("");
  box.innerHTML = device("port", `<div class="pg" style="position:absolute;inset:0 0 16px 0;background:#0f0f0f;overflow:hidden">${feed(0)}</div>`
    + `<div class="pg" style="position:absolute;inset:0 0 16px 0;background:${ART[5]};opacity:0"></div>`
    + `<div class="pg" style="position:absolute;inset:0 0 16px 0;background:#0f0f0f;overflow:hidden;opacity:0">${feed(3)}</div>` + nav7());
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), pages = [...box.querySelectorAll(".pg")];
  const bar = [...dev.querySelectorAll("div")].find(d => d.style.height === "16px" && d.style.bottom === "0px"), icons = bar ? [...bar.children] : [];
  icons.forEach((e, i) => { e.style.opacity = i ? .55 : 1; });
  const centre = el => { const k = devScale(dev), d = dev.getBoundingClientRect(), r = el.getBoundingClientRect(); return [(r.left + r.width / 2 - d.left) / k, (r.top + r.height / 2 - d.top) / k]; };
  // tab -> its page: Home, Shorts, Subscriptions (the bar's 1st, 2nd and 4th buttons)
  const TABS = [[0, 0], [1, 1], [3, 2]];
  let at0 = 0;
  const go = ([tab, page], t) => {
    const ic = icons[tab]; if (!ic) return;
    at(t - 650, () => { const [x, y] = centre(ic); fingerTo(f, x, y, f.classList.contains("show") ? 300 * SLOW : 0); }); // (the hand slowed on both phones too: the pair is one slowed film)
    at(t, () => tapF(f));
    at(t + 60, () => {
      const was = TABS[at0]; at0 = TABS.findIndex(x => x[0] === tab);
      const pin = pages[page], pout = pages[was[1]], iin = ic, iout = icons[was[0]];
      if (!on) { pin.style.opacity = 1; pout.style.opacity = 0; iout.style.opacity = .55; iin.style.opacity = 1; return; }
      pin.style.transition = pout.style.transition = `opacity ${300 * SLOW}ms var(--ease)`; pin.style.opacity = 1; pout.style.opacity = 0;
      iout.getAnimations().forEach(a => a.cancel()); iout.style.transition = `opacity ${250 * SLOW}ms`; iout.style.opacity = .55; iin.style.opacity = 1;
      iin.animate([{ transform: "scale(.8)", opacity: .55 }, { transform: "scale(1.3)", opacity: 1, offset: .45 }, { transform: "scale(1)", opacity: 1 }], { duration: 380 * SLOW * scStretch, easing: "ease-out", fill: "forwards" });
    });
    at(t + 260, () => f.classList.remove("show"));
  };
  go(TABS[1], 500); go(TABS[2], 1900); go(TABS[0], 3300); go(TABS[1], 4700); // (four switches a round: Nov 25 "loops 4 times")
  return pairPill("Animation slowed to 0.5x"); // (one pill under both phones: both play at half speed; Off has no transition in Morphe either: useAnimatedNavigationButtons returns the setting, so off YouTube swaps tabs in one frame)
});
SCN_HOLD.morphe_navigation_bar_animations = 5800;

// Settings button action (NavigationBarPatch): the Settings button Morphe adds to the navigation bar (or the
// toolbar) takes a tap and a long press. On: tap opens Morphe settings, long press opens YouTube settings;
// Off: the two are swapped (openMorpheSettings / openYouTubeSettings, setTabLongPressAction). the
// setting had no animation. One story for both buttons: tap, its page slides in and out, then a hold opens the
// other page. Pages are titles and rows only (no sentences).
{
  // Morphe's page is drawn as this editor's redesign (kit-more.js morpheMenu7) and YouTube's as its plain list
  // (ytSettings7): which page each press opens can be told at a glance (Max, Dec 9)
  const page7 = id => (id === "morphe" ? morpheMenu7("sp7") : ytSettings7("sp7")).replace('z-index:4"', 'z-index:4;transform:translateX(102%);transition:transform .38s var(--ease)"');
  const story = toolbar => (box, on) => {
    const top = toolbar ? top7("YouTube", ["bell", "search", "gear"]) : top7();
    box.innerHTML = device("port", pageRows(top + row7(3, "Building a tiny cabin") + row7(4, "Night train to Bodø") + row7(5, "Why ice is slippery")) + nav7(toolbar ? undefined : ["home", "shorts", "plus", "subs", "gear", "you"]));
    const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
    const gear = [...dev.querySelectorAll("svg")].find(s => s.innerHTML.includes('M19.14')) || dev;
    const r = gear.getBoundingClientRect(), d = dev.getBoundingClientRect(), k = devScale(dev);
    const gx = (r.left + r.width / 2 - d.left) / k, gy = (r.top + r.height / 2 - d.top) / k;
    const tapPage = on ? "morphe" : "youtube", holdPage = on ? "youtube" : "morphe";
    const open = id => { dev.insertAdjacentHTML("beforeend", page7(id)); const p = dev.lastElementChild; void p.offsetWidth; p.style.transform = "none"; return p; };
    let p1;
    at(200, () => fingerTo(f, gx, gy)); at(450, () => tapF(f));
    at(550, () => { f.classList.remove("show"); p1 = open(tapPage); });
    at(1350, () => { if (p1) p1.style.transform = "translateX(102%)"; });
    at(1750, () => { p1 && p1.remove(); holdAt(f, gx, gy); });
    at(2250, () => { f.classList.remove("hold", "show"); open(holdPage); });
    return "";
  };
  scen("nav", "show_settings_button_type", story(false));
  scen("nav", "show_toolbar_settings_button_type", story(true));
  SCN_HOLD.morphe_show_settings_button_type = SCN_HOLD.morphe_show_toolbar_settings_button_type = 3100;
}
