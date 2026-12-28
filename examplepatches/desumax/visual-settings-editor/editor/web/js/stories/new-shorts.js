"use strict";
// Stories: Shorts, comments and app look settings of Morphe 2.7 to 2.9.
import "./new-feed.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { P, ART } from "../core.js";
import { PARTS } from "../parts.js";
import { SCN_HOLD, scen, device, scSide, scStretch, at, KEEP, fingerTo, tapF } from "./kit.js";
import { item7, tgt7, short7, hidePage } from "./kit-more.js";

// Show Copy link in the Shorts menu (CopyVideoLinkButton.addFlyoutButton): an item among Morphe's at the top of a Short's menu
hidePage("shorts", "shorts_copy_link_flyout_button", "A Short's menu", () => short7(5) + `<div style="position:absolute;inset:0;background:rgba(0,0,0,.45);z-index:3"></div><div style="position:absolute;left:0;right:0;bottom:0;z-index:4;background:#212121;border-radius:7px 7px 0 0;padding:3px 6px 5px;font-size:6px;display:grid">
  <i style="width:14px;height:2px;border-radius:1px;background:#555;justify-self:center;margin-bottom:2px"></i>${item7("speed", "Playback speed · 1x")}${item7("loop", "Autoplay Shorts · Off")}${tgt7(item7("copy", "Copy link"))}${item7("dl", "Download")}
  <i style="height:1px;background:#3a3a3a;margin:2px 0"></i>${item7("cc", "Captions")}${item7("music", "Audio track")}${item7("flag", "Report")}</div>`, { raw: true, invert: true });

// Shorts liked heart (ShortsCustomLikePatch, ShortsLikePhotoSettings): the picked photo, cut to a heart, takes the place of the red
// heart: the liked one of the action column (112 % of its size; its box is the heart itself, the icon has room around it: .93) and the big one of a double tap
SCN_HOLD.morphe_shorts_like_photo = 3000;
scen("shorts", "shorts_like_photo", (box, v) => {
  const heart = (s, cls = "") => v !== "PHOTO" ? `<svg class="${cls}" viewBox="0 0 24 24" style="width:${s}px;height:${s}px;display:block;fill:#ff0033"><path d="${P.heart}"/></svg>`
    : `<span class="${cls}" style="display:block;width:${s * .93}px;height:${s * .93}px;background:${ART[3]};background-size:cover;clip-path:url(#nsh7${scSide ? scSide.i : 0})"></span>`;
  box.innerHTML = device("port", `<svg width="0" height="0" style="position:absolute"><clipPath id="nsh7${scSide ? scSide.i : 0}" clipPathUnits="objectBoundingBox"><path transform="translate(-.091 -.079) scale(.0492)" d="${P.heart}"/></clipPath></svg>` + short7(5));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), W = dev.clientWidth, H = dev.clientHeight;
  at(0, KEEP);
  at(500, () => fingerTo(f, W * .42, H * .5));
  at(850, () => tapF(f)); at(1050, () => tapF(f));
  at(1150, () => {
    f.classList.remove("show");
    dev.insertAdjacentHTML("beforeend", `<div class="nsb7" data-part="" style="position:absolute;left:42%;top:40%;translate:-50% -50%;z-index:4">${heart(38)}</div>`);
    dev.querySelector(".nsb7").animate([{ scale: .3, opacity: 0 }, { scale: 1.12, opacity: 1, offset: .6 }, { scale: 1, opacity: 1 }], { duration: 380 * scStretch, easing: "ease-out" });
    const i = dev.querySelector(`.sca7 [data-part~="morphe_${PARTS.short.like}"] i`); if (i) { i.innerHTML = heart(10); i.style.overflow = "visible"; }
  });
  at(2350, () => dev.querySelector(".nsb7").animate([{ opacity: 1, scale: 1 }, { opacity: 0, scale: 1.2 }], { duration: 260 * scStretch, fill: "forwards" }));
  return "";
});

// Shorts seekbar (SeekbarStudio, ShortsSeekbarPositionPatch): the bar moves up from where the app puts it, up to just below the
// status bar, and its sides are pulled in by the chosen margin; its place is picked by dragging in the studio
SCN_HOLD.morphe_shorts_seekbar_position = 2600;
scen("shorts", "shorts_seekbar_position", (box, v) => {
  box.innerHTML = device("port", short7(2));
  const dev = box.querySelector(".dev"), bar = dev.querySelector(".su7 > i");
  bar.outerHTML = `<div class="nsk7" style="position:absolute;left:0;right:0;bottom:calc(var(--sb, 18px) - 2px);height:2px;background:rgba(255,255,255,.3);transition:bottom .6s var(--ease),left .6s var(--ease),right .6s var(--ease),border-radius .6s"><i style="position:absolute;left:0;top:0;bottom:0;width:34%;background:#ff0033"></i></div>`;
  if (v !== "MOVED") return "";
  at(0, KEEP);
  at(900, () => Object.assign(dev.querySelector(".nsk7").style, { bottom: "56%", left: "8px", right: "8px", borderRadius: "1px" }));
  return "";
});
