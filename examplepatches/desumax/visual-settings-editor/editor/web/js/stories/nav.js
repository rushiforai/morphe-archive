"use strict";
// Stories: the navigation bar (glass bar).
import "./shorts.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { $ } from "../dom.js";
import { ART, def, PREF, slid, V } from "../core.js";
import { navBar, setNavBar, glassPaint } from "../scenes/nav.js";
import { SCN_HOLD, scen, device, devScale, scStretch, situation, at, fingerTo, tapF } from "./kit.js";
import { pageRows, holdAt } from "../demos/more.js";
import { ico7, top7, row7, item7, nav7 } from "./kit-more.js";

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
    if (!V("morphe_navigation_bar_glass") || V("morphe_hide_navigation_bar")) return html;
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
  box.innerHTML = device("port", `<div class="feedscroll" style="position:absolute;left:0;right:0;top:0;transition:transform 1s var(--ease)">${[0, 1, 2, 3, 4].map(i => `<div style="height:46px;margin:6px;background:${ART[i]};border-radius:4px"></div>`).join("")}</div>${nav7().replace('<div style="', '<div class="nb" style="transition:transform .35s var(--ease);')}`); // the bar shows its tab icons (Max, Nov 20)
  at(300, () => { box.querySelector(".feedscroll").style.transform = "translateY(-90px)"; if (!on) box.querySelector(".nb").style.transform = "translateY(100%)"; });
  return on ? "The navigation bar stays while scrolling" : "The navigation bar slides away while scrolling";
});
// NavigationBarPatch.useAnimatedNavigationButtons turns on YouTube's own flag 45680008 ("animated navigation
// tabs"; summary: animates transitions when switching between tabs; needs a restart). Morphe draws nothing
// itself and its code says only that the tab switch is animated (no views, timings or curves of its own), so
// the story draws only that (Max's review, Dec 2: refine from Morphe's code): On, the tapped icon fills in
// with one soft pop and the new page fades in; Off, the icon and page swap in a single frame. (The ring, the
// tilt and the page slide of Nov 29 were made up and are gone.)
scen("nav", "navigation_bar_animations", (box, on) => {
  const feed = [0, 1, 2].map(i => `<div style="height:38px;margin:5px;background:${ART[i]};border-radius:4px"></div>`).join("");
  box.innerHTML = device("port", `<div class="pg" style="position:absolute;inset:0 0 16px 0;background:#0f0f0f;overflow:hidden">${feed}</div>`
    + `<div class="pg2" style="position:absolute;inset:0 0 16px 0;background:${ART[5]};opacity:0"></div>` + nav7());
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), pg2 = box.querySelector(".pg2"); const W = dev.clientWidth, H = dev.clientHeight;
  const bar = [...dev.querySelectorAll("div")].find(d => d.style.height === "16px" && d.style.bottom === "0px"), icons = bar ? [...bar.children] : [], home = icons[0], sh = icons[1];
  if (home) home.style.opacity = 1; if (sh) sh.style.opacity = .55;
  // the hand lifts as it taps: the icon's pop happens where it was (the engine's tap check: the hand hid the pop)
  at(150, () => fingerTo(f, W * .3, H - 6)); at(400, () => tapF(f));
  at(450, () => {
    f.classList.remove("show");
    if (!sh) return;
    if (!on) { pg2.style.opacity = 1; home.style.opacity = .55; sh.style.opacity = 1; return; }
    pg2.style.transition = "opacity .3s var(--ease)"; pg2.style.opacity = 1;
    home.style.transition = "opacity .25s"; home.style.opacity = .55;
    sh.animate([{ transform: "scale(.8)", opacity: .55 }, { transform: "scale(1.3)", opacity: 1, offset: .45 }, { transform: "scale(1)", opacity: 1 }], { duration: 380 * scStretch, easing: "ease-out", fill: "forwards" });
  });
  return "";
});
// four plays per loop instead of two (Max, Nov 25): a body under SC_TOTAL / (4 x 1.45), the story itself
// ends by 1250 ms, so each play is slowed only to fit its slot (stretch 1.3)
SCN_HOLD.morphe_navigation_bar_animations = 1800;

// Settings button action (NavigationBarPatch): the Settings button Morphe adds to the navigation bar (or the
// toolbar) takes a tap and a long press. On: tap opens Morphe settings, long press opens YouTube settings;
// Off: the two are swapped (openMorpheSettings / openYouTubeSettings, setTabLongPressAction). Max (Dec 1): the
// setting had no animation. One story for both buttons: tap, its page slides in and out, then a hold opens the
// other page. Pages are titles and rows only (no sentences).
{
  const PAGES = {
    morphe: ["Morphe", [["home", "Feed"], ["play", "Player"], ["shorts", "Shorts"], ["dollar", "Ads"], ["more", "Miscellaneous"]]],
    youtube: ["Settings", [["gear", "General"], ["you", "Account"], ["play", "Autoplay"], ["tune", "Video quality"], ["bell", "Notifications"]]],
  };
  const page7 = id => { const [t, rows] = PAGES[id]; return `<div class="sp7" style="position:absolute;inset:0;background:#0f0f0f;padding:6px;display:grid;grid-auto-rows:max-content;gap:3px;font-size:6.5px;color:#ddd;transform:translateX(102%);transition:transform .38s var(--ease);z-index:4"><div style="display:flex;gap:4px;align-items:center;height:12px">${ico7("back")}<b style="font-size:7.5px">${t}</b></div>${rows.map(([i, r]) => item7(i, r)).join("")}</div>`; };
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
