"use strict";
// Stories: Copy transcript, video alignment, video effects (Morphe 2.5).
import "./playback-ghost.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { esc, ART, AV, CAT, PREF, V } from "../core.js";
import { PARTS } from "../parts.js";
import { liquidTint, bendAs } from "../scenes/nav.js";
import { SCN_HOLD, scen, part7, device, scStretch, situation, at, KEEP, fingerTo, tapF, miniSeek, miniTime,
  miniVideo } from "./kit.js";
import { vfxEffects } from "./version.js";
import { flash7 } from "./fullscreen.js";
import { scLive } from "./section-order.js";
import { pageRows, toast7, sheet7, DLG7_BOX, midOf } from "../demos/more.js";
import { ico7, top7, row7, big7, item7, menu7, chip7, chips7, tgt7, pageTurn7, short7, fingerOn, hidePage, pb7, player7,
  next7, acts7 } from "./kit-more.js";
import { watch7 } from "./playback.js";
import { ghTap } from "./playback-ghost.js";

// ---------- New in Morphe 2.5, batch 2d: Copy transcript, video alignment, video effects (each from Morphe's code)
// CopyTranscriptPatch: a copy button (yt_outline_copy) added to the transcript panel's header, right before its X, styled
// like the X; a tap fetches the captions' track and copies it. Android 13+ shows its own clipboard message (the preview card
// in the corner); Morphe's snackbar "Transcript copied to clipboard" is only for Android 12 and older, so the phone (Android
// 16) shows the system card. With Include timestamps each line starts with "[mm:ss] " (formatTimestamp, [h:mm:ss] past an hour).
const TR_LINES = [[0, "Welcome back to the cabin"], [4, "Today: the roof"], [9, "First the beams go up"]];
// Include chapters (TranscriptFormat.format): each chapter's title on a line before its first line, a blank line before
// every chapter but the first, stamped like the lines with Include timestamps
const TR_CHAPTERS = [[0, "Intro"], [9, "Raising the beams"]];
const trTime = s => `[${String(Math.floor(s / 60)).padStart(2, "0")}:${String(s % 60).padStart(2, "0")}]`;
const trPanel7 = (copy, tools = "") => pageRows(player7(3) + `<div style="display:flex;align-items:center;gap:5px;height:12px"><b style="font-size:7.5px;flex:1">Transcript</b>${copy ? `<span class="cpt7 new7" style="display:grid;place-items:center;width:10px;height:10px">${ico7("copy", 8)}</span>` : ""}${tools}${ico7("more", 8)}${ico7("close", 8)}</div>`
  + TR_LINES.map(([s, t]) => `<div style="display:flex;gap:4px;align-items:baseline;font-size:6.5px;line-height:1.25"><span style="flex:none;padding:0 2px;border-radius:2px;background:#272727;font-size:5.5px;color:#aaa">0:${String(s).padStart(2, "0")}</span><span>${t}</span></div>`).join(""));
// the system's clipboard card (Android 13+): a small card in the bottom corner holding the start of what was copied
const clip7 = (stamps, chapters = !!V("morphe_copy_transcript_chapters")) => `<div class="clp7" style="position:absolute;left:5%;right:5%;bottom:4%;box-sizing:border-box;background:#303134;border-radius:6px;padding:4px 5px;display:grid;gap:1.5px;font-size:5.5px;line-height:1.25;color:#e8e8e8;z-index:6;box-shadow:0 2px 6px rgba(0,0,0,.5);animation:dlgin7 .25s var(--ease)">${TR_LINES.map(([s, t]) => { const h = chapters && TR_CHAPTERS.find(c => c[0] === s); return `${h ? `<div class="tch7"${s ? ' style="margin-top:3px"' : ""}><b>${stamps ? `<span class="tst7">${trTime(s)}</span> ` : ""}${h[1]}</b></div>` : ""}<div>${stamps ? `<span class="tst7">${trTime(s)}</span> ` : ""}${t}</div>`; }).join("")}</div>`;
function copyTr7(box, stamps) {
  box.innerHTML = device("port", trPanel7(true));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  at(0, KEEP); // the button is seen before the hand comes
  ghTap(dev, f, () => dev.querySelector(".cpt7"), 700, () => dev.insertAdjacentHTML("beforeend", clip7(stamps)));
  return "";
}
SCN_HOLD.morphe_copy_transcript = 3600;
scen("captions", "copy_transcript", (box, on) => {
  situation("The transcript panel");
  if (on) return copyTr7(box, !!V("morphe_copy_transcript_timestamps"));
  box.innerHTML = device("port", trPanel7(false));
  return "";
});
SCN_HOLD.morphe_copy_transcript_timestamps = 3600;
scen("captions", "copy_transcript_timestamps", (box, on) => (situation("Copying the transcript"), copyTr7(box, on)));
SCN_HOLD.morphe_copy_transcript_chapters = 3600;
scen("captions", "copy_transcript_chapters", (box, on) => {
  box.innerHTML = device("port", trPanel7(true));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  at(0, KEEP);
  ghTap(dev, f, () => dev.querySelector(".cpt7"), 700, () => { dev.insertAdjacentHTML("beforeend", clip7(!!V("morphe_copy_transcript_timestamps"), !!on)); dev.querySelectorAll(".tch7").forEach(e => e.classList.add("new7")); });
  return "";
});
// Show in Shorts menus (FlyoutUtils.addShortsPlayerFlyoutButtons): "Copy transcript" with the copy icon among Morphe's items
// at the top of a Short's menu, after Playback speed and Autoplay Shorts and before Download, above a divider and YouTube's
// own items (also in the ⋮ menu of a Short in the feed)
hidePage("shorts", "copy_transcript_shorts_flyout", "A Short's menu", () => short7(5) + `<div style="position:absolute;inset:0;background:rgba(0,0,0,.45)"></div><div style="position:absolute;left:0;right:0;bottom:0;background:#212121;border-radius:7px 7px 0 0;padding:3px 6px 5px;font-size:6px;display:grid">
  <i style="width:14px;height:2px;border-radius:1px;background:#555;justify-self:center;margin-bottom:2px"></i>${item7("speed", "Playback speed · 1x")}${item7("loop", "Autoplay Shorts · Off")}${tgt7(item7("copy", "Copy transcript"))}${item7("dl", "Download")}
  <i style="height:1px;background:#3a3a3a;margin:2px 0"></i>${item7("cc", "Captions")}${item7("music", "Audio track")}${item7("flag", "Report")}</div>`, { raw: true, invert: true });

// Fullscreen video alignment (FullscreenVideoScalePatch): with the video scale at Default, YouTube letterboxes a video wider
// than the screen, and the alignment moves it from the middle (CENTER) to the top or bottom of the window (direction -1 / 1
// times the free space), so the black space is all on the other side. A film in cinema width shows it.
const AL_ICON = { TOP: "M200,200L200,160L760,160L760,200L200,200ZM460,800L460,384.31L336,508.31L307.69,480L480,307.69L652.31,480L624,508.31L500,384.31L500,800L460,800Z",
  CENTER: "M460,840L460,632L376,716L347.69,687.69L480,555.38L612.31,687.69L584,716L500,632L500,840L460,840ZM200,500L200,460L760,460L760,500L200,500ZM480,404.62L347.69,272.31L376,244L460,328L460,120L500,120L500,328L584,244L612.31,272.31L480,404.62Z",
  BOTTOM: "M200,800L200,760L760,760L760,800L200,800ZM480,652.31L307.69,480L336,451.69L460,575.69L460,160L500,160L500,575.69L624,451.69L652.31,480L480,652.31Z" };
const alIco7 = (v, s = 10) => `<svg viewBox="0 0 960 960" width="${s}" height="${s}" style="display:block;fill:#fff"><path d="${AL_ICON[v] || AL_ICON.CENTER}"/></svg>`;
const AL_NEXT = { TOP: "CENTER", CENTER: "BOTTOM", BOTTOM: "TOP" };
const AL_H = 66; // the film's height in % of the screen (cinema width on the wider phone screen)
const alTop = v => (v === "TOP" ? 0 : v === "BOTTOM" ? 100 - AL_H : (100 - AL_H) / 2) + "%";
function alPage7(v, btn) {
  return `<div style="position:absolute;inset:0;background:#000"></div><div class="alv7" style="position:absolute;left:0;right:0;top:${alTop(v)};height:${AL_H}%;background:${ART[0]};background-size:cover;transition:top .45s var(--ease)"></div>
    <div class="alc7" style="position:absolute;inset:0;background:rgba(0,0,0,.35);transition:opacity .4s">
      <b style="position:absolute;left:6%;top:7%;font-size:7px;font-weight:500">Night train to Bodø</b>
      <span style="position:absolute;right:5%;bottom:calc(16% + 5px);display:flex;gap:5px;align-items:center">${btn ? `<span class="alb7 new7" style="display:grid;place-items:center;width:11px;height:11px">${alIco7(v)}</span>` : ""}${pb7("full", 9)}</span>
      ${miniTime("21:40 / 1:52:05")}${miniSeek(19)}</div>`;
}
scen("fullscreen", "fullscreen_video_alignment", (box, v) => {
  situation("A film in cinema width, in fullscreen");
  box.innerHTML = device("land", alPage7(String(v || "CENTER"), false));
  const dev = box.querySelector(".dev");
  // the controls hide as they do while a video plays, leaving the film and its black space
  at(1100, () => { dev.querySelector(".alc7").style.opacity = 0; });
  return "";
});
// Show video alignment button (FullscreenVideoAlignmentButton): a button in the player's bottom row, beside the other Morphe
// buttons and left of fullscreen, shown only in fullscreen when there is free space to align in; its icon is the current
// alignment and each tap cycles Top → Center → Bottom → Top (cycleAlignment), saving the setting and moving the video
SCN_HOLD.morphe_fullscreen_video_alignment_button = 4200;
scen("player", "fullscreen_video_alignment_button", (box, on) => {
  situation("A film in cinema width, in fullscreen");
  let v = String(V("morphe_fullscreen_video_alignment") || "CENTER");
  box.innerHTML = device("land", alPage7(v, on));
  if (!on) return "";
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), b = dev.querySelector(".alb7");
  at(0, KEEP);
  at(600, () => { const [x, y] = midOf(dev, b); fingerTo(f, x, y); });
  [1000, 1900, 2800].forEach(t => {
    at(t, () => tapF(f));
    at(t + 100, () => { v = AL_NEXT[v]; b.innerHTML = alIco7(v); dev.querySelector(".alv7").style.top = alTop(v); });
  });
  at(3200, () => f.classList.remove("show"));
  return "";
});

// Show video scale button (FullscreenVideoScaleButton, PlayerOverlayButton.addButton; "make an animation using
// our engine"): a button in the player's bottom row, left of fullscreen (with "Show only in fullscreen" off it also shows
// in the portrait player). Its icon is the current Video scale mode (VideoScaleMode.iconBaseName) and each tap cycles
// Default → Stretch → Zoom → Default (cycleScaleMode), saving the setting and applying it at once
// (FullscreenVideoScalePatch.applyScale): Default leaves the picture letterboxed as YouTube draws it, Stretch fills the
// screen for any shape by distorting the picture, Zoom covers the screen uniformly and crops it. Off: no button. (A film
// in cinema width on a phone on its side, as the alignment button's story, so the three modes differ; Morphe's icons.)
const VS_ICON = { DEFAULT: "M800,360L800,264.62Q800,255.38 792.31,247.69Q784.62,240 775.38,240L680,240L680,200L775.38,200Q803,200 821.5,218.5Q840,237 840,264.62L840,360L800,360ZM120,360L120,264.62Q120,237 138.5,218.5Q157,200 184.62,200L280,200L280,240L184.62,240Q175.38,240 167.69,247.69Q160,255.38 160,264.62L160,360L120,360ZM680,760L680,720L775.38,720Q784.62,720 792.31,712.31Q800,704.62 800,695.38L800,600L840,600L840,695.38Q840,723 821.5,741.5Q803,760 775.38,760L680,760ZM184.62,760Q157,760 138.5,741.5Q120,723 120,695.38L120,600L160,600L160,695.38Q160,704.62 167.69,712.31Q175.38,720 184.62,720L280,720L280,760L184.62,760ZM273.85,606.15L273.85,353.85L686.15,353.85L686.15,606.15L273.85,606.15ZM313.85,566.15L646.15,566.15L646.15,393.85L313.85,393.85L313.85,566.15Z",
  STRETCH: "M160,800L160,520L200,520L200,732.46L732.46,200L520,200L520,160L800,160L800,440L760,440L760,227.54L227.54,760L440,760L440,800L160,800Z",
  ZOOM: "M160,800L160,600L200,600L200,731.69L344,587.69L372.31,616L228.31,760L360,760L360,800L160,800ZM600,800L600,760L731.69,760L587.69,616L616,587.69L760,731.69L760,600L800,600L800,800L600,800ZM344,372.31L200,228.31L200,360L160,360L160,160L360,160L360,200L228.31,200L372.31,344L344,372.31ZM616,372.31L587.69,344L731.69,200L600,200L600,160L800,160L800,360L760,360L760,228.31L616,372.31Z" };
const vsIco7 = (v, s = 10) => `<svg viewBox="0 0 960 960" width="${s}" height="${s}" style="display:block;fill:#fff"><path d="${VS_ICON[v] || VS_ICON.DEFAULT}"/></svg>`;
const VS_NEXT = { DEFAULT: "STRETCH", STRETCH: "ZOOM", ZOOM: "DEFAULT" };
// the cinema-width film (AL_H % of the screen's height): Default as it is, Stretch only taller, Zoom taller and wider
const vsScale = v => { const k = (100 / AL_H).toFixed(3); return v === "STRETCH" ? `scale(1, ${k})` : v === "ZOOM" ? `scale(${k})` : "scale(1)"; };
SCN_HOLD.morphe_fullscreen_video_scale_button = 4200;
scen("player", "fullscreen_video_scale_button", (box, on) => {
  let v = String(V("morphe_fullscreen_video_scale") || "DEFAULT"); if (!VS_ICON[v]) v = "DEFAULT";
  box.innerHTML = device("land", `<div style="position:absolute;inset:0;background:#000"></div><div class="vsv7" style="position:absolute;left:0;right:0;top:${(100 - AL_H) / 2}%;height:${AL_H}%;background:${ART[0]};background-size:cover;transition:transform .45s var(--ease)"></div>
    <div style="position:absolute;inset:0;background:rgba(0,0,0,.35)">
      <b style="position:absolute;left:6%;top:7%;font-size:7px;font-weight:500">Night train to Bodø</b>
      <span style="position:absolute;right:5%;bottom:calc(16% + 5px);display:flex;gap:5px;align-items:center">${on ? `<span class="vsb7 new7" style="display:grid;place-items:center;width:11px;height:11px">${vsIco7(v)}</span>` : ""}${pb7("full", 9)}</span>
      ${miniTime("21:40 / 1:52:05")}${miniSeek(19)}</div>`);
  const dev = box.querySelector(".dev"), vid = dev.querySelector(".vsv7");
  vid.style.transform = vsScale(v);
  if (!on) return "";
  const f = box.querySelector("#scFinger"), b = dev.querySelector(".vsb7");
  at(0, KEEP);
  at(600, () => { const [x, y] = midOf(dev, b); fingerTo(f, x, y); });
  [1000, 1900, 2800].forEach(t => {
    at(t, () => tapF(f));
    at(t + 100, () => { v = VS_NEXT[v]; b.innerHTML = vsIco7(v); vid.style.transform = vsScale(v); });
  });
  at(3200, () => f.classList.remove("show"));
  return "";
});

// Video effect (VideoEffectsPatch): the video is drawn through the chosen effect's shader; Off ("") draws it as it is. The story
// runs Morphe's own shader code with WebGL ("Run Morphe's real shaders"): the shared functions and the effect's
// code (catalogue videoEffects, the user's own effects in the app), on a picture the size of a phone video, with uTime
// running, so every effect looks as it does on the phone. An effect whose code does not compile is shown plainly, as Morphe
// does; without WebGL the colour effects fall back to a filter.
const VFX_CSS = { "Vivid colors": "saturate(1.9)", "More contrast": "contrast(1.6)", "Black and white": "grayscale(1)", "Inverted colors": "invert(1)" };
const VFX_RES = 960; // the picture's width in pixels (the effects that count pixels, ASCII art, Video wall, read sizes from it)
function vfxShader(code) {
  const fns = String(CAT?.videoEffects?.functions || "").replace(/vec3 pick\(vec2 uv\) \{[\s\S]*?\n\}\n/, "vec3 pick(vec2 uv) {\n    return texture2D(uTex, clamp(uv, 0.0, 1.0)).rgb;\n}\n");
  return `#ifdef GL_FRAGMENT_PRECISION_HIGH\nprecision highp float;\n#else\nprecision mediump float;\n#endif\nuniform sampler2D uTex;\nuniform float uTime;\nuniform vec2 uResolution;\nvarying vec2 vUv;\nfloat hdrBrightest = 0.0;\n${fns}${code}\nvoid main() { gl_FragColor = vec4(customEffect(vUv), 1.0); }`;
}
// draws the effect into a canvas in place of el (the video); returns false when it can't (no WebGL, code that fails)
function vfxDraw(el, name) {
  const fx = vfxEffects().find(e => e.name === name); if (!fx || !CAT?.videoEffects) return false;
  const cv = document.createElement("canvas"), r = el.clientWidth / Math.max(1, el.clientHeight);
  cv.width = VFX_RES; cv.height = Math.round(VFX_RES / (r || 16 / 9)); cv.className = el.className; cv.style.cssText = el.style.cssText + ";width:100%;height:100%;background:none";
  const gl = cv.getContext("webgl", { premultipliedAlpha: false, preserveDrawingBuffer: true }); if (!gl) return false;
  const sh = (t, src) => { const s = gl.createShader(t); gl.shaderSource(s, src); gl.compileShader(s); return gl.getShaderParameter(s, gl.COMPILE_STATUS) ? s : null; };
  const vs = sh(gl.VERTEX_SHADER, "attribute vec2 p; varying vec2 vUv; void main() { vUv = p * 0.5 + 0.5; gl_Position = vec4(p, 0.0, 1.0); }"), fs = sh(gl.FRAGMENT_SHADER, vfxShader(fx.code));
  if (!vs || !fs) return false;
  const pr = gl.createProgram(); gl.attachShader(pr, vs); gl.attachShader(pr, fs); gl.linkProgram(pr); if (!gl.getProgramParameter(pr, gl.LINK_STATUS)) return false;
  gl.useProgram(pr);
  gl.bindBuffer(gl.ARRAY_BUFFER, gl.createBuffer()); gl.bufferData(gl.ARRAY_BUFFER, new Float32Array([-1, -1, 1, -1, -1, 1, 1, 1]), gl.STATIC_DRAW);
  const a = gl.getAttribLocation(pr, "p"); gl.enableVertexAttribArray(a); gl.vertexAttribPointer(a, 2, gl.FLOAT, false, 0, 0);
  gl.uniform2f(gl.getUniformLocation(pr, "uResolution"), cv.width, cv.height);
  const uT = gl.getUniformLocation(pr, "uTime"), tex = gl.createTexture();
  gl.bindTexture(gl.TEXTURE_2D, tex); [[gl.TEXTURE_MIN_FILTER, gl.LINEAR], [gl.TEXTURE_MAG_FILTER, gl.LINEAR], [gl.TEXTURE_WRAP_S, gl.CLAMP_TO_EDGE], [gl.TEXTURE_WRAP_T, gl.CLAMP_TO_EDGE]].forEach(([k, v]) => gl.texParameteri(gl.TEXTURE_2D, k, v));
  el.replaceWith(cv);
  // the picture: the story's video art drawn to the canvas's shape (cover), bottom row first as GL reads it
  const img = new Image(), url = (/url\('([^']+)'\)/.exec(getComputedStyle(el).backgroundImage.replace(/"/g, "'")) || [])[1] || (/url\('([^']+)'\)/.exec(ART[0]) || [])[1];
  const t0 = performance.now(); let last = 0;
  const frame = now => {
    if (!cv.isConnected) { const l = gl.getExtension("WEBGL_lose_context"); if (l) l.loseContext(); return; }
    if (now - last > 50) { last = now; gl.uniform1f(uT, (now - t0) / 1000); gl.drawArrays(gl.TRIANGLE_STRIP, 0, 4); }
    requestAnimationFrame(frame);
  };
  img.onload = () => {
    const c2 = document.createElement("canvas"); c2.width = cv.width; c2.height = cv.height; const x = c2.getContext("2d");
    const iw = img.naturalWidth || 160, ih = img.naturalHeight || 90, k = Math.max(c2.width / iw, c2.height / ih);
    x.fillStyle = "#1b1f3a"; x.fillRect(0, 0, c2.width, c2.height); x.drawImage(img, (c2.width - iw * k) / 2, (c2.height - ih * k) / 2, iw * k, ih * k);
    gl.pixelStorei(gl.UNPACK_FLIP_Y_WEBGL, true); gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGB, gl.RGB, gl.UNSIGNED_BYTE, c2);
    requestAnimationFrame(frame);
  };
  img.src = url;
  return true;
}
scen("playback", "video_effect", (box, v) => {
  situation("Watching a video in fullscreen");
  const name = String(v || "");
  box.innerHTML = device("land", `<div class="vfv7" style="position:absolute;inset:0;background:${ART[0]};background-size:cover"></div>
    <div class="vfc7" style="position:absolute;inset:0;background:rgba(0,0,0,.3);transition:opacity .4s"><b style="position:absolute;left:6%;top:7%;font-size:7px;font-weight:500">Evening at the lake</b>${miniTime("3:12 / 18:42")}${miniSeek(17)}</div>`);
  const dev = box.querySelector(".dev"), vid = dev.querySelector(".vfv7");
  if (name && !vfxDraw(vid, name)) { if (VFX_CSS[name]) vid.style.filter = VFX_CSS[name]; else dev.insertAdjacentHTML("beforeend", `<div class="toastin" data-stay style="top:40%">${esc(name)}</div>`); }
  at(1100, () => { dev.querySelector(".vfc7").style.opacity = 0; });
  return "";
});
// Show Video effect menu (VideoEffectFlyoutButton): "Video effect" (morphe_ic_video_effect) among Morphe's items at the top of
// the player's settings menu, above a divider and YouTube's items; a tap closes the menu and opens the Video effect sheet
// (VideoEffectDialog): the list of effects with the chosen one ticked, and no dim behind it, so the video shows the effect
// while choosing
const VFX_ICO = `<svg viewBox="0 0 24 24" width="8" height="8" style="flex:none;fill:#fff"><path d="M19,9l1.25,-2.75L23,5l-2.75,-1.25L19,1l-1.25,2.75L15,5l2.75,1.25L19,9zM11.5,9.5L9,4L6.5,9.5L1,12l5.5,2.5L9,20l2.5,-5.5L17,12l-5.5,-2.5zM19,15l-1.25,2.75L15,19l2.75,1.25L19,23l1.25,-2.75L23,19l-2.75,-1.25L19,15z"/></svg>`;
const VFX_LIST = ["", "Enhance (low)", "Enhance (medium)", "Enhance (high)", "Vivid colors", "More contrast"];
SCN_HOLD.morphe_video_effect_button_flyout = 4600;
scen("flyout", "video_effect_button_flyout", (box, on) => {
  situation("Opening the player's settings menu");
  box.innerHTML = device("port", watch7(`<span class="vfg7" style="position:absolute;right:3px;top:3px;display:flex;gap:3px">${pb7("cc", 8)}${pb7("gear", 8, "", true)}</span>`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), pl = dev.querySelector(".plv7");
  pl.style.transition = "filter .3s";
  const row = (n, t, val = "", cls = "", ic = ico7(n)) => part7(PARTS.menu[n] || "", `<div class="${cls}" style="display:flex;gap:5px;align-items:center;padding:2px 0;line-height:1.15">${ic}<span style="flex:1;min-width:0">${t}</span><span style="color:#aaa;font-size:6px">${val}</span></div>`);
  const menu = `<div class="vfm7" data-part="" style="position:absolute;left:0;right:0;bottom:0;z-index:5;animation:sheetup .25s var(--ease)"><div style="background:#212121;border-radius:7px 7px 0 0;padding:4px 6px 6px;font-size:7px;display:grid">
    ${on ? row("", "Video effect", "", "vfi7 new7", VFX_ICO) + `<i style="height:1px;background:#3a3a3a;margin:2px 0"></i>` : ""}${row("tune", "Quality", "Auto (1080p)")}${row("cc", "Captions", "Off")}${row("speed", "Playback speed", "Normal")}${row("timer", "Sleep timer", "Off")}${row("lock", "Lock screen")}${row("gear", "Additional settings")}</div></div>`;
  at(0, KEEP);
  ghTap(dev, f, () => dev.querySelector('.vfg7 [data-part~="morphe_hide_settings_button"]'), 500, () => dev.insertAdjacentHTML("beforeend", `<div class="vfd7" style="position:absolute;inset:0;background:rgba(0,0,0,.5);z-index:4;animation:ghostin .25s var(--ease)"></div>` + menu));
  if (!on) return "";
  const pick = n => VFX_LIST.map(e => `<div class="vfr7" data-v="${esc(e)}" style="display:flex;gap:4px;align-items:center;padding:2.5px 0;line-height:1.15"><span style="width:8px;display:grid;flex:none">${e === n ? ico7("check", 8) : ""}</span><span>${e || "Off"}</span></div>`).join("");
  ghTap(dev, f, () => dev.querySelector(".vfi7"), 1600, () => {
    dev.querySelectorAll(".vfd7,.vfm7").forEach(e => e.remove());
    dev.insertAdjacentHTML("beforeend", `<div class="vfs7" style="position:absolute;left:0;right:0;bottom:0;z-index:5;background:#212121;border-radius:7px 7px 0 0;padding:4px 7px 6px;font-size:7px;display:grid;animation:sheetup .25s var(--ease)"><b style="font-size:7.5px;margin-bottom:2px">Video effect</b><div class="vfl7">${pick(String(V("morphe_video_effect") || ""))}</div></div>`);
  });
  ghTap(dev, f, () => dev.querySelector('.vfr7[data-v="Vivid colors"]'), 2700, () => { dev.querySelector(".vfl7").innerHTML = pick("Vivid colors"); pl.style.filter = VFX_CSS["Vivid colors"]; });
  return "";
});
// Edit video effects (VideoEffectCustomEffectsPreference): the row opens a dialog titled Edit video effects, a row per effect
// (its name, and a delete button with the trash icon morphe_settings_search_remove), and Add effect / Close (Restore defaults
// only once a default effect is gone). A tap on a name opens it in the effect editor (VideoEffectEditor): "Edit effect", the
// name, the effect's shader code, and Copy code / Cancel / Save. The code is VideoEffectPresets' own for Vivid colors.
const TRASH7 = `<svg viewBox="0 0 24 24" width="8" height="8" style="flex:none;fill:#ddd"><path d="M7.6 20c-.45 0-.83-.16-1.13-.47-.31-.31-.47-.7-.47-1.15V6H5V5h4v-.77h6V5h4v1h-1v12.38c0 .46-.15.85-.46 1.16-.31.31-.7.46-1.16.46H7.6zM17 6H7v12.38c0 .18.06.33.17.45.12.11.27.17.45.17h8.76c.16 0 .3-.06.43-.19.13-.13.19-.27.19-.43V6zM9.8 17h1V8h-1v9zm3.4 0h1V8h-1v9z"/></svg>`;
SCN_HOLD.morphe_video_effects_custom = 4200;
scen("playback", "video_effects_custom", (box) => {
  situation("Opening Edit video effects, then an effect");
  const set = (t, s, cls = "") => `<div class="${cls}" style="display:grid;gap:1px;padding:2px 0"><span style="font-size:7px">${t}</span>${s ? `<span style="font-size:5.5px;color:#aaa">${s}</span>` : ""}</div>`;
  box.innerHTML = device("port", pageRows(top7("Video", ["search"]) + set("Video effect", "Off") + set("Show Video effect menu", "") + set("Edit video effects", "Change, rename, delete or add video effects", "ve7")));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  const btns = (...b) => `<div style="display:flex;flex-wrap:wrap;gap:3px;justify-content:flex-end;font-size:5.5px;font-weight:600">${b.map(t => `<span style="white-space:nowrap;padding:2px 4px;border-radius:8px;background:rgba(255,255,255,.1)">${t}</span>`).join("")}</div>`;
  at(0, KEEP);
  ghTap(dev, f, () => dev.querySelector(".ve7"), 400, () => dev.insertAdjacentHTML("beforeend", `<div class="dim7" style="position:absolute;inset:0;background:rgba(0,0,0,.55);z-index:5;animation:ghostin .2s var(--ease)"></div><div class="dlg7 new7" style="${DLG7_BOX};top:6%"><b style="font-size:7.5px">Edit video effects</b><div style="display:grid">${["Enhance (low)", "Enhance (medium)", "Enhance (high)", "Vivid colors", "More contrast", "Sharpen"].map(n => `<div class="${n === "Vivid colors" ? "vv7" : ""}" style="display:flex;align-items:center;gap:3px;padding:2px 0;font-size:6.5px"><span style="flex:1;min-width:0">${n}</span>${TRASH7}</div>`).join("")}</div>${btns("Add effect", "Close")}</div>`));
  ghTap(dev, f, () => dev.querySelector(".vv7 span"), 1700, () => {
    dev.querySelectorAll(".dlg7").forEach(e => e.remove());
    const code = ["vec3 customEffect(vec2 uv) {", "  vec3 c = pick(uv);", "  float saturation = max(c.r, max(c.g, c.b))", "    - min(c.r, min(c.g, c.b));", "  return adjustSaturation(c, 1.15 + 0.5", "    * (1.0 - smoothstep(0.0, 0.5, saturation)));", "}"];
    dev.insertAdjacentHTML("beforeend", `<div class="dlg7" style="${DLG7_BOX};top:6%"><b style="font-size:7.5px">Edit effect</b><div style="height:11px;border-radius:3px;border:1px solid #555;font-size:6.5px;line-height:11px;padding:0 4px">Vivid colors</div><div style="border-radius:3px;background:#1b1b1b;padding:3px;font:4.5px/1.35 ui-monospace,monospace;color:#ddd;white-space:pre;overflow:hidden">${code.map(esc).join("\n")}</div>${btns("Copy code", "Cancel", "Save")}</div>`);
  });
  return "";
});

// Quick download on tap (ExternalDownloadButton.onDownloadClick; engine+ round 2: story approved): a tap on
// the download button opens the downloader app with all its options, or, with the setting on, Morphe's quick download
// menu (showQuickDownloadMenu: a sheet with "Quick download", Video · Full HD (1080p), Audio · Medium (192 kbps), then
// All options), which starts the download in the background. Tap and hold does the other one. Drawn with Morphe's
// download button in the player's top row (addTopControl).
scen("behaviour", "external_downloader_quick_menu", (box, on) => {
  box.innerHTML = device("port", pageRows(player7(3, `<span class="dlb7" style="position:absolute;right:4px;top:4px;display:grid;place-items:center;width:11px;height:11px;border-radius:50%;background:rgba(0,0,0,.55)">${ico7("dl", 7)}</span>`) + `<b style="font-size:7px">Building a tiny cabin</b>` + next7(2, "Up next · Night train") + next7(4, "Up next · Lo-fi beats")));
  const dev = box.querySelector(".dev"), f = dev.querySelector(".finger"), b = dev.querySelector(".dlb7");
  at(300, () => fingerOn(dev, f, b));
  at(600, () => tapF(f));
  const row = (n, t, sub, cls = "") => `<div class="${cls}" style="display:flex;gap:5px;align-items:center;padding:2px 0;line-height:1.2">${ico7(n)}<span style="min-width:0"><span>${t}</span>${sub ? `<br><span style="font-size:5.5px;color:#aaa">${sub}</span>` : ""}</span></div>`;
  if (on) {
    at(750, () => { f.classList.remove("show"); sheet7(dev, `<b style="font-size:7.5px">Quick download</b>${row("play", "Video", "Full HD (1080p)", "qv7")}${row("music", "Audio", "Medium (192 kbps)")}<i style="display:block;height:1px;background:#ffffff1f;margin:1px 0"></i>${row("gear", "All options")}`); });
    // Video: the menu closes and the downloader starts on its own, in the background
    at(1700, () => fingerOn(dev, f, dev.querySelector(".qv7")));
    at(2000, () => tapF(f));
    at(2150, () => { f.classList.remove("show"); dev.querySelectorAll(".sh7, .shs7").forEach(e => e.remove()); });
    return "";
  }
  // the downloader app opens over YouTube with the video, its formats and its own Download button
  at(750, () => {
    f.classList.remove("show");
    const opt = (t, hi) => `<div style="display:flex;justify-content:space-between;padding:3px 4px;border-radius:4px;background:${hi ? "#2f3a4a" : "#232323"}"><span>${t}</span>${hi ? ico7("toggle", 7) : ""}</div>`;
    dev.insertAdjacentHTML("beforeend", `<div class="dla7" style="position:absolute;inset:0;z-index:5;background:#17181c;padding:6px;display:grid;grid-template-columns:minmax(0,1fr);grid-auto-rows:max-content;gap:5px;font-size:6.5px;color:#ddd">${top7("Downloader", ["more"])}${row7(3, "Building a tiny cabin")}<div style="display:flex;gap:3px">${chip7("Video", true)}${chip7("Audio")}</div>${opt("1080p · mp4", true)}${opt("720p · mp4")}${opt("480p · mp4")}<div style="justify-self:end;padding:3px 8px;border-radius:8px;background:#a8c7fa;color:#0f0f0f;font-weight:600">Download</div></div>`);
    dev.lastElementChild.animate([{ transform: "translateY(12%)", opacity: 0 }, { transform: "none", opacity: 1 }], { duration: 300 * scStretch, easing: "cubic-bezier(.2,.8,.2,1)", fill: "backwards" });
  });
  return "";
});
// ---------- New in Morphe 2.5/2.6, batch 2e: Casting (CastingPatch, youtube/cast; each from Morphe's code)
// The phone's player with its Cast button (top right, beside captions and settings); while casting, YouTube dims the
// picture and writes "Casting to <device>" over it, and the Cast button is filled
const CAST_TV = "Living room TV";
const castPl7 = (art, casting, title) => player7(art, `<span class="cb7" style="position:absolute;right:4px;top:3px;display:flex;gap:4px">${pb7("cc", 7)}${pb7("cast", 7, casting ? "#3ea6ff" : "", true)}${pb7("gear", 7)}</span>`
  + (casting ? `<div class="cst7" data-part="" style="position:absolute;inset:0;background:rgba(0,0,0,.6);display:grid;place-content:center;justify-items:center;gap:2px;font-size:6px">${ico7("cast", 10, "#3ea6ff")}<span>Casting to ${CAST_TV}</span></div>` : ""))
  + `<b class="plt7" style="display:block;font-size:6.5px;margin-top:3px">${title}</b>`;
// Show Cast devices without ads in the Cast menu (CastMenuLounge, SCREEN_NAME_SUFFIX " (no ads)"): the Cast menu lists
// each Cast device of this network a second time, as "<name> (no ads)"; choosing it plays the video through this phone
// (CastAdFreeService) without ads. Off, the menu has only YouTube's own entries
SCN_HOLD.morphe_cast_ad_free_cast_menu = 3400;
scen("player", "cast_ad_free_cast_menu", (box, on) => {
  box.innerHTML = device("port", pageRows(castPl7(3, false, "Building a tiny cabin") + row7(2, "Roof day!") + row7(4, "Night train to Bodø")));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  const tv = (t, cls = "") => `<div class="${cls}" style="display:flex;gap:5px;align-items:center;padding:2px 0">${ico7("tv", 8)}<span>${t}</span></div>`;
  ghTap(dev, f, () => dev.querySelector('.cb7 [data-part~="morphe_hide_cast_button"]'), 500, () => sheet7(dev, `<b style="font-size:7.5px">Select a device</b>${tv(CAST_TV)}${on ? tgt7(tv(CAST_TV + " (no ads)", "nad7")) : ""}${item7("link", "Link with TV code")}`));
  return "";
});
// Restore old Cast behavior (CastingPatch.disconnectCastOnVideoSelect / disconnectCastOnPlayerClose): YouTube now ends
// the Cast session when another video is picked or the player is closed, and the new video plays on the phone. On,
// those server flags are turned off: the session stays and the picked video goes to the TV
SCN_HOLD.morphe_restore_old_cast_behavior = 3400;
scen("player", "restore_old_cast_behavior", (box, on) => {
  box.innerHTML = device("port", pageRows(castPl7(3, true, "Building a tiny cabin") + `<div class="nx7">${row7(2, "Roof day!")}</div>` + row7(4, "Night train to Bodø")));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  at(0, KEEP); // both phones cast first: that state is held before the tap (New tab review: +20 %)
  // (the tapped video opens in the same watch page, as YouTube swaps it in place: a fade, never a slide sideways;
  // New tab review Dec 9: "the transition after click is incorrect, it's not supposed to be side to side")
  ghTap(dev, f, () => dev.querySelector(".nx7"), 700, () => pageTurn7(dev, () => {
    const pl = dev.querySelector(".plv7");
    pl.outerHTML = castPl7(2, on, "").replace(/<b class="plt7"[^]*$/, "");
    dev.querySelector(".plt7").textContent = "Roof day!";
  }, "fade"));
  return "";
});
// Video quality (CastQuality: the highest height sent, 2160 to 480) and Video codecs (CastCodecs: H.264 for every Cast
// device, but YouTube offers H.264 only up to 1080p; VP9 and AV1 reach higher qualities). The TV's picture, sharper at
// higher qualities, with the quality it plays in its corner
const CAST_H = { P2160: 2160, P1440: 1440, P1080: 1080, P720: 720, P480: 480 };
const castBlur = h => ({ 2160: 0, 1440: .15, 1080: .35, 720: .7, 480: 1.2 })[h] ?? .35;
function castTv7(box, h) {
  box.innerHTML = device("land", `<div style="position:absolute;inset:0;background:${ART[0]};background-size:cover;filter:blur(${castBlur(h)}px);transform:scale(1.04)"></div>
    <b class="cq7 new7" style="position:absolute;right:5px;top:4px;font-size:6.5px;padding:1px 4px;border-radius:3px;background:rgba(0,0,0,.6)">${h >= 2160 ? "2160p (4K)" : h + "p"}</b>`);
  return "";
}
const castCap = codecs => (String(codecs || "VP9") === "H264" ? 1080 : 2160);
scen("player", "cast_ad_free_quality", (box, v) => castTv7(box, Math.min(CAST_H[String(v || "P1080")] || 1080, castCap(V("morphe_cast_ad_free_codecs")))));
// the codecs only change anything above 1080p, so this story sends a 4K video at 2160p unless Video quality is set
// above 1080p already
scen("player", "cast_ad_free_codecs", (box, v) => { const q = CAST_H[String(V("morphe_cast_ad_free_quality") || "P1080")] || 1080; return castTv7(box, Math.min(q > 1080 ? q : 2160, castCap(v))); });
// ---------- Glass menus (GlassMenusPatch, shared-youtube; batch 2f, from Morphe's code). A video's ⋮ menu over Home.
// On, the menu is a translucent tint of the app background, a little lighter than the page (8 % white in dark), at the
// Opacity percent, with a 1 dp light rim; only the content behind the menu is blurred, by Blur dp; the rest of the
// screen is darkened by Dim (the dialog window's dim amount). Off, YouTube's own opaque menu over its usual dim.
// Phone px per dp: the upright phone's drawing is 86 px wide for a phone 412 dp wide.
const GLASS_DP = 86 / 412;
// Glass menus reaches every kind of menu (GlassMenusPatch: onBottomSheetDialog, the bottom sheets such as a video's menu
// and the player settings; onAddToPlaylistView, Save to playlist; onPopupWindow / onListPopupWindow, the popup menus;
// onDialogShown, dialogs that are a panel). The story shows four in turn, each a long list over colourful thumbnails so
// the see-through, blurred glass reads (New tab review: "should show more menus affected"; then "increase glass effect
// inside the animation, provide more menus that list more items, the one for comments is too small"): a video's ⋮ menu
// over Home, the player settings over the watch page, Save to playlist, and a popup menu (a playlist's Sort menu), which
// dims nothing behind it. The sliders keep the ⋮ menu, the one the comparison is about.
// (the brightest thumbnails, the lake at dusk, the meadow with the sun, the red one, the city: behind a dark menu their
// colours and shapes show through, blurred, where the plain ones read as a grey menu either way)
const glassFeed7 = () => big7(0, "Lake at dusk") + big7(7, "Meadow in June") + big7(5, "Roof day!") + big7(3, "Building a tiny cabin") + big7(6, "Aurora timelapse");
// the same videos under a playing one, and its action bar: kept when they are hidden, they are what shows through the menu
const glassNext7 = () => part7(PARTS.watch.related, `<div style="display:grid;gap:5px">${glassFeed7()}</div>`, false, true);
const GLASS_KINDS = {
  menu: () => ({ page: pageRows(top7() + chips7(["All", "Music", "Live", "Gaming"]) + glassFeed7()), sheet: true,
    rows: item7("queue", "Play next in queue") + item7("clock", "Save to Watch later") + item7("plist", "Save to playlist") + item7("dl", "Download video") + item7("share", "Share")
      + item7("block", "Not interested") + item7("minusc", "Don't recommend channel") + item7("flag", "Report") }),
  player: () => ({ page: pageRows(player7(3) + `<b style="font-size:7px">Building a tiny cabin</b>` + acts7([["like", chip7("48K", true)], ["share", chip7("Share")], ["save", chip7("Save")], ["clip", chip7("Clip")]]) + glassNext7()), sheet: true,
    rows: menu7("tune", "Quality · Auto (1080p)") + menu7("speed", "Playback speed · Normal") + menu7("cc", "Captions · Off") + menu7("timer", "Sleep timer · Off") + menu7("loop", "Loop video · Off")
      + menu7("vol", "Stable volume · On") + menu7("lock", "Lock screen") + menu7("gear", "Additional settings") + menu7("help", "Help & feedback") }),
  playlist: () => ({ page: pageRows(player7(2) + `<b style="font-size:7px">Night train to Bodø</b>` + acts7([["like", chip7("12K", true)], ["share", chip7("Share")], ["save", chip7("Save")], ["clip", chip7("Clip")]]) + glassNext7()), sheet: true,
    rows: `<b style="font-size:7px;padding:0 0 2px">Save video to...</b>` + ["Watch later", "Cabin builds", "Train journeys", "Lo-fi to work to", "Roof ideas", "Northern lights", "Weekend list"]
      .map((t, i) => `<div style="display:flex;gap:5px;align-items:center;padding:2px 0">${ico7(i === 1 ? "check" : "plus", 7)}<span style="flex:1">${t}</span>${ico7(i ? "list" : "clock", 6, "#aaa")}</div>`).join("") }),
  popup: () => ({ page: pageRows(top7("Cabin builds", ["cast", "search", "more"]) + `<div style="display:flex;gap:3px">${chip7("Play all", true)}${chip7("Shuffle")}${chip7("Sort")}</div>` + glassFeed7()), sheet: false,
    rows: ["Manual", "Date added (newest)", "Date added (oldest)", "Most popular", "Date published (newest)", "Date published (oldest)"]
      .map((t, i) => `<div style="padding:2.5px 0;overflow-wrap:break-word${i === 0 ? ";font-weight:700" : ""}">${t}</div>`).join("") }),
};
// liq: as liquid glass (LiquidGlassMenus: clearer than frosted, a dark blue tint as strong as Liquid glass's own + 10 %, a bright rim)
function glassMenu7(box, glass, over = {}, kinds = ["menu"], liq = false) {
  const val = (k, d) => Number(over[k] ?? V("morphe_" + k) ?? d);
  const o = glass ? Math.max(0, Math.min(100, val("glass_menus_opacity", 30))) : 100;
  const bl = glass ? Math.max(4, Math.min(60, val("glass_menus_blur", 24))) : 0;
  const dm = glass ? Math.max(0, Math.min(80, val("glass_menus_dim", 20))) / 100 : .5;
  const fill = liq ? `linear-gradient(rgba(255,255,255,.12), transparent 30%) rgba(21,25,34,${Math.max(.16, Math.min(.72, liquidTint() + .1))})` : glass ? `rgba(29,29,29,${o / 100})` : "#212121";
  const lens = `blur(${(3.3 * GLASS_DP).toFixed(2)}px) saturate(1.24)`;
  const glassCss = k => liq ? `backdrop-filter:${lens};-webkit-backdrop-filter:${lens};box-shadow:inset 0 0 0 .5px rgba(255,255,255,.32),inset 0 .8px .4px rgba(255,255,255,.45);${bendAs(k.sheet ? "sheet" : "menu", 0, 0, 3.3)}` : glass ? `backdrop-filter:blur(${(bl * GLASS_DP).toFixed(2)}px);-webkit-backdrop-filter:blur(${(bl * GLASS_DP).toFixed(2)}px);box-shadow:inset 0 0 0 .5px rgba(255,255,255,.19);` : "";
  const draw = (kind, first) => {
    const k = GLASS_KINDS[kind](), anim = scLive && first ? "" : `animation:${k.sheet ? "sheetup" : "ghostin"} .25s var(--ease)`;
    const menu = k.sheet
      ? `<div class="gsh7${glass ? " new7" : ""}" data-part="" data-kind="${kind}" style="position:absolute;left:0;right:0;bottom:0;z-index:5;border-radius:6px 6px 0 0;padding:4px 6px 6px;display:grid;font-size:6.5px;background:${fill};${glassCss(k)}${anim}">
      <i style="width:14px;height:2px;border-radius:1px;background:#777;justify-self:center;margin-bottom:3px"></i>${k.rows}</div>`
      : `<div class="gsh7${glass ? " new7" : ""}" data-part="" data-kind="${kind}" style="position:absolute;left:10px;right:4px;top:30px;z-index:5;border-radius:5px;padding:4px 7px;display:grid;font-size:6.5px;background:${fill};${glassCss(k)}${anim}">${k.rows}</div>`;
    // (a popup menu dims nothing behind it, with or without the glass)
    return k.page + (k.sheet ? `<div class="gdim7" style="position:absolute;inset:0;background:rgba(0,0,0,${dm});z-index:4"></div>` : "") + menu;
  };
  box.innerHTML = device("port", `<div class="gk7" style="position:absolute;inset:0">${draw(kinds[0], true)}</div>`);
  const holder = box.querySelector(".gk7");
  if (kinds.length > 1) { at(0, KEEP); kinds.slice(1).forEach((kind, i) => {
    // the menu on screen closes (a sheet goes down, a popup fades), the page under it changes, and the next menu opens:
    // never one picture replaced by the next (the engine's cut check)
    at(1500 * (i + 1) - 300, () => { const m = holder.querySelector(".gsh7"), dim = holder.querySelector(".gdim7"), d = 250 * scStretch, ease = "cubic-bezier(.4, 0, .2, 1)";
      if (m) m.animate(m.style.top ? [{ opacity: 1 }, { opacity: 0 }] : [{ transform: "none" }, { transform: "translateY(100%)" }], { duration: d, easing: ease, fill: "forwards" });
      if (dim) dim.animate([{ opacity: 1 }, { opacity: 0 }], { duration: d, easing: ease, fill: "forwards" }); });
    at(1500 * (i + 1), () => { holder.querySelectorAll(".gsh7, .gdim7").forEach(e => e.remove()); pageTurn7(box.querySelector(".dev"), () => { holder.innerHTML = draw(kind, false); }, "fade"); });
  }); }
  return "";
}
SCN_HOLD.morphe_glass_menus = 6400;
scen("look", "glass_menus", (box, on) => glassMenu7(box, on, {}, ["menu", "player", "playlist", "popup"]));
// the three sliders draw the glass menu at the value being set (Glass menus is their parent, so it is on)
for (const k of ["glass_menus_opacity", "glass_menus_blur", "glass_menus_dim"]) scen("look", k, (box, v) => glassMenu7(box, true, { [k]: v }));
// ---------- Playlists (batch 2g, from Morphe's code)
// Reverse playlist autoplay (ReversePlaylistAutoplayPatch.shouldPlayPrevious) and Play all's Reverse order
// (PlayAllButton.isReversePlaylist): when a video of a playlist ends, the queue picks the previous video instead of the
// next one, so the playlist plays from the last video to the first (a Mix only goes forward). Drawn on the watch page
// with the playlist panel open: video 3 ends, then the one that plays next is marked.
const PL_VIDS = [[1, "Clearing the site"], [2, "Laying the base"], [3, "Building a tiny cabin"], [4, "Roof day!"], [5, "Moving in"]];
function plAuto7(box, back, title, playAll) {
  const row = (i, [a, t], cur) => `<div class="plr7" data-i="${i}" style="display:flex;gap:4px;align-items:center;padding:1.5px 2px;border-radius:3px;${cur ? "background:#2a2a2a" : ""}"><span style="width:6px;font-size:5px;color:#aaa;text-align:center">${cur ? ico7("play", 5) : i + 1}</span><div style="width:24px;height:13px;border-radius:2px;background:${ART[a % ART.length]};flex:none"></div><span style="font-size:6px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${t}</span></div>`;
  // Play all: its button sits in the player's top row (addTopControl); tapping it opens the generated playlist
  const pab = playAll ? `<span class="pab7" style="position:absolute;right:4px;top:4px;display:grid;place-items:center;width:11px;height:11px;border-radius:50%;background:rgba(0,0,0,.45)">${ico7("queue", 7)}</span>` : "";
  box.innerHTML = device("port", pageRows(player7(3, `<i class="plp7" style="position:absolute;left:0;bottom:0;height:2px;width:70%;background:#f00"></i>${pab}`)
    + `<div class="plb7" style="border-radius:4px;background:#1b1b1b;padding:3px;display:grid;gap:1px;${playAll ? "opacity:0;transition:opacity .25s" : ""}"><b style="font-size:6.5px">${title}</b><span class="pln7" style="font-size:5px;color:#aaa;margin-bottom:2px">Fjord &amp; Timber · 3 / 5</span>${PL_VIDS.map((v, i) => row(i, v, i === 2)).join("")}</div>`));
  const dev = box.querySelector(".dev"), pb = dev.querySelector(".plp7"), lead = playAll ? 1000 : 0;
  if (playAll) { const f = box.querySelector("#scFinger"); at(250, () => fingerOn(dev, f, dev.querySelector(".pab7"))); at(600, () => tapF(f)); at(800, () => { f.classList.remove("show"); dev.querySelector(".plb7").style.opacity = 1; }); }
  at(lead + 200, () => { pb.style.transition = `width ${700 * scStretch}ms linear`; pb.style.width = "100%"; });
  at(lead + 1000, () => {
    const to = back ? 1 : 3;
    dev.querySelectorAll(".plr7").forEach(r => { const i = +r.dataset.i; r.style.background = i === to ? "#2a2a2a" : ""; r.firstElementChild.innerHTML = i === to ? ico7("play", 5) : String(i + 1); if (i === to) r.classList.add("new7"); });
    pageTurn7(dev.querySelector(".plv7"), () => { dev.querySelector(".plv7").style.background = ART[PL_VIDS[to][0] % ART.length]; pb.style.transition = "none"; pb.style.width = "0"; }); // (the next video comes in)
    dev.querySelector(".pln7").innerHTML = `Fjord &amp; Timber · ${to + 1} / 5`;
  });
  return "";
}
SCN_HOLD.morphe_reverse_playlist_autoplay = 3000;
scen("playback", "reverse_playlist_autoplay", (box, on) => plAuto7(box, on, "Cabin build"));
// Play all's Reverse order (PlayAllButton.isReversePlaylist; New tab review: "the animation should show the very last and
// very first item on the list"): Play all opens the channel's uploads, newest first, at the video playing, here the
// channel's first upload, the last of the list. Off, the list has nothing after it: the video ends and playback stops.
// On, autoplay goes backwards through the whole list, from the last video up to the first (the newest).
SCN_HOLD.morphe_play_all_button_reverse = 4200;
scen("playback", "play_all_button_reverse", (box, on) => {
  const vids = [...PL_VIDS].reverse(); // newest first, as the uploads playlist lists them
  const row = (i, [a, t], cur) => `<div class="plr7" data-i="${i}" style="display:flex;gap:4px;align-items:center;padding:1.5px 2px;border-radius:3px;transition:background .2s;${cur ? "background:#2a2a2a" : ""}"><span style="width:6px;font-size:5px;color:#aaa;text-align:center">${cur ? ico7("play", 5) : i + 1}</span><div style="width:24px;height:13px;border-radius:2px;background:${ART[a % ART.length]};flex:none"></div><span style="font-size:6px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${t}</span></div>`;
  const pab = `<span class="pab7" style="position:absolute;right:4px;top:4px;display:grid;place-items:center;width:11px;height:11px;border-radius:50%;background:rgba(0,0,0,.45)">${ico7("queue", 7)}</span>`;
  box.innerHTML = device("port", pageRows(player7(vids[4][0], `<i class="plp7" style="position:absolute;left:0;bottom:0;height:2px;width:55%;background:#f00"></i>${pab}`)
    + `<div class="plb7" style="border-radius:4px;background:#1b1b1b;padding:3px;display:grid;gap:1px;opacity:0;transition:opacity .25s"><b style="font-size:6.5px">Fjord &amp; Timber · Play all</b><span class="pln7" style="font-size:5px;color:#aaa;margin-bottom:2px">Uploads · 5 / 5</span>${vids.map((v, i) => row(i, v, i === 4)).join("")}</div>`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), pb = dev.querySelector(".plp7");
  const playOn = (to, t) => at(t, () => {
    dev.querySelectorAll(".plr7").forEach(r => { const i = +r.dataset.i; r.style.background = i === to ? "#2a2a2a" : ""; r.firstElementChild.innerHTML = i === to ? ico7("play", 5) : String(i + 1); r.classList.toggle("new7", i === to); });
    pageTurn7(dev.querySelector(".plv7"), () => { dev.querySelector(".plv7").style.background = ART[vids[to][0] % ART.length]; pb.style.transition = "none"; pb.style.width = "0"; }); // (the next video comes in)
    dev.querySelector(".pln7").textContent = `Uploads · ${to + 1} / 5`;
    void pb.offsetWidth; pb.style.transition = `width ${380 * scStretch}ms linear`; pb.style.width = "100%";
  });
  at(0, KEEP); at(700, () => fingerOn(dev, f, dev.querySelector(".pab7"))); at(1050, () => tapF(f));
  at(1250, () => { f.classList.remove("show"); dev.querySelector(".plb7").style.opacity = 1; });
  at(1600, () => { pb.style.transition = `width ${500 * scStretch}ms linear`; pb.style.width = "100%"; });
  if (!on) { at(2150, () => dev.querySelector(".plv7").insertAdjacentHTML("beforeend", `<span style="position:absolute;left:50%;top:50%;transform:translate(-50%,-50%);display:grid;place-items:center;width:15px;height:15px;border-radius:50%;background:rgba(0,0,0,.55)">${ico7("restart", 9)}</span>`)); return ""; }
  [3, 2, 1, 0].forEach((to, n) => playOn(to, 2150 + n * 450));
  return "";
});
// ---------- Dec 9 (special animations, from Morphe's code)
// Restore old playlist button (PlaylistPatch.usePlaylistRoundButton: YouTube's round playlist button is a server
// experiment; the setting turns it off, so the old bar comes back). Off: the round button floats over the watch page and
// a tap opens the playlist as a sheet. On: the bar under the player names the next video, "Next: Roof day!", and a tap
// opens the playlist right below the player.
const plList7 = (cls = "") => `<div class="${cls}" style="border-radius:4px;background:#1b1b1b;padding:3px;display:grid;grid-template-columns:minmax(0,1fr);gap:1px"><b style="font-size:6.5px">Cabin build</b><span style="font-size:5px;color:#aaa;margin-bottom:2px">Fjord &amp; Timber · 3 / 5</span>${PL_VIDS.map(([a, t], i) => `<div style="display:flex;gap:4px;align-items:center;padding:1.5px 2px;border-radius:3px;${i === 2 ? "background:#2a2a2a" : ""}"><span style="width:6px;font-size:5px;color:#aaa;text-align:center">${i === 2 ? ico7("play", 5) : i + 1}</span><div style="width:24px;height:13px;border-radius:2px;background:${ART[a % ART.length]};flex:none"></div><span style="font-size:6px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${t}</span></div>`).join("")}</div>`;
SCN_HOLD.morphe_restore_old_playlist_button = 3000;
scen("behaviour", "restore_old_playlist_button", (box, on) => {
  const bar = `<div class="opb7" style="display:flex;align-items:center;gap:4px;border-radius:4px;background:#272727;padding:3px 5px"><div style="flex:1;min-width:0"><b style="font-size:6px;display:block;white-space:nowrap">Next: Roof day!</b><span style="font-size:5px;color:#aaa">Cabin build · 3 / 5</span></div>${ico7("expand", 8)}</div>`;
  const round = `<span class="orb7" style="position:absolute;right:7px;bottom:12px;z-index:3;display:grid;place-items:center;width:22px;height:22px;border-radius:50%;background:#f1f1f1;box-shadow:0 1px 4px rgba(0,0,0,.6)">${ico7("queue", 11, "#0f0f0f")}</span>`;
  box.innerHTML = device("port", pageRows(player7(3, `<i style="position:absolute;left:0;bottom:0;height:2px;width:35%;background:#f00"></i>`) + `<b style="font-size:7px">Building a tiny cabin</b>`
    + (on ? `<div class="opw7">${bar}</div>` : "") + row7(4, "Night train to Bodø") + row7(2, "Lo-fi beats")) + (on ? "" : round));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  at(0, KEEP); // the button (or the bar) is seen before the tap
  at(900, () => fingerOn(dev, f, dev.querySelector(on ? ".opb7" : ".orb7"))); at(1250, () => tapF(f));
  at(1450, () => {
    f.classList.remove("show");
    if (on) { const w = dev.querySelector(".opw7"); w.innerHTML = plList7(); w.animate([{ clipPath: "inset(0 0 100% 0)", opacity: .4 }, { clipPath: "inset(0 0 0 0)", opacity: 1 }], { duration: 300 * scStretch, easing: "cubic-bezier(.4, 0, .2, 1)" }); }
    else { dev.querySelector(".orb7").animate([{ opacity: 1 }, { opacity: 0 }], { duration: 150 * scStretch, fill: "forwards" }); sheet7(dev, plList7()); }
  });
  return "";
});
// Enable smooth seekbar (SmoothSeekbarPatch.onSeekbarDraw): YouTube moves the played part once a second; with the setting
// it is drawn at the video's time on every frame, and a double tap seek glides there in 250 ms, slowing down
// (SEEK_TRANSITION_DURATION_MS, remaining²). Made plain (New tab review Dec 9: "needs to be more obvious, difference is
// hard to tell"): a 16 second video, so each of stock's once-a-second steps is a sixteenth of the bar; the seekbar is
// zoomed in (kit.js SEEK_ZOOM list) and drawn with its round scrubber, which hops a step each second Off and slides
// On; the double tap's "+10 s" readout sits over the bar, and Off the scrubber jumps there while On it glides.
SCN_HOLD.morphe_smooth_seekbar = 5200; // (the first state held 0.8 s: the engine's opening rule)
scen("seekbar", "smooth_seekbar", (box, on) => {
  const LEN = 16;
  box.innerHTML = device("land", `${miniVideo(3)}${miniSeek(2 / LEN * 100)}${miniTime("0:02 / 0:16")}`);
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), mp = dev.querySelector(".mp"), tm = dev.querySelector(".mtm7"), W = dev.clientWidth, H = dev.clientHeight;
  const bar = mp.parentElement; mp.style.transition = "none"; bar.style.height = "5px"; bar.style.borderRadius = "3px"; mp.style.borderRadius = "3px";
  bar.insertAdjacentHTML("beforeend", `<i class="sth7" style="position:absolute;top:50%;width:11px;height:11px;margin:-5.5px 0 0 -5.5px;border-radius:50%;background:#ff0033;box-shadow:0 0 0 1.5px rgba(0,0,0,.35)"></i>`);
  const th = bar.querySelector(".sth7");
  let t0 = null, base = 2, glide = null;
  const pct = s => Math.min(100, s / LEN * 100), fmt = s => `0:${String(Math.min(LEN, Math.floor(s))).padStart(2, "0")} / 0:16`;
  const tick = now => {
    if (!mp.isConnected) return;
    const s = Math.min(LEN, base + (now - t0) / (1000 * scStretch));
    let x = on ? pct(s) : pct(Math.floor(s)); // (stock: the played part moves only when the second changes)
    if (glide && on) { const k = (now - glide.t) / (250 * scStretch); if (k < 1) x = x - (x - glide.from) * (1 - k) ** 2; else glide = null; }
    mp.style.width = x + "%"; th.style.left = x + "%"; tm.textContent = fmt(s);
    requestAnimationFrame(tick);
  };
  at(0, KEEP); at(800, () => { t0 = performance.now(); requestAnimationFrame(tick); });
  // a double tap on the right side: ten seconds on
  at(3000, () => fingerTo(f, W * .8, H * .6)); at(3250, () => tapF(f)); at(3420, () => tapF(f));
  at(3500, () => { const from = parseFloat(mp.style.width); base += 10; glide = { t: performance.now(), from };
    dev.insertAdjacentHTML("beforeend", `<div class="toastin" style="top:auto;bottom:calc(16% + 18px);left:70%;translate:-50% 0;font-size:11px;font-weight:700">+10 s</div>`); });
  at(4100, () => f.classList.remove("show"));
  return "";
});
// DRC audio and Loudness normalization (DisableDRCAudioPatch: the player stops asking for the DRC version of an audio
// format, and the normalization config gets no loudness, so the volume stays as uploaded). Nothing on the screen
// changes in the app, so both are drawn where YouTube itself shows them: Stats for nerds (its Codecs line names the
// DRC format, "251-drc"; its Volume / Normalized line the turned down volume) over the sound the video plays, a wave
// of loud and quiet parts. DRC squeezes the wave: quiet parts louder, loud parts held down. Normalization turns the
// whole wave down to the standard level.
const WAVE = [.18, .25, .2, .9, 1, .85, .95, .3, .22, .16, .7, .98, .8, .2, .15, .25, .6, .9, .75, .3];
function audio7(box, { drc, norm, mark }) {
  const lvl = a => (drc ? .45 + a * .4 : a) * (norm ? .63 : 1);
  const bars = WAVE.map((a, i) => `<i data-i="${i}" style="flex:1;border-radius:1px;background:#3ea6ff;height:${(lvl(a) * 100).toFixed(0)}%;opacity:.45;transition:opacity .15s"></i>`).join("");
  const nerd = `<div style="position:absolute;left:5px;top:5px;padding:3px 4px;border-radius:3px;background:rgba(0,0,0,.72);font:5px/1.45 monospace;color:#eee;white-space:nowrap">`
    + `<div>Codecs: avc1.4d401f (136) / <span${mark === "drc" ? ' class="new7"' : ""}>opus (${drc ? "251-drc" : "251"})</span></div>`
    + `<div>Volume / Normalized: <span${mark === "norm" ? ' class="new7"' : ""}>100% / ${norm ? "63%" : "100%"}</span> (content loudness 4.0dB)</div></div>`;
  // (the video under a dark veil: the sound is what is shown)
  box.innerHTML = device("land", `${miniVideo(4)}<div style="position:absolute;inset:0;background:rgba(0,0,0,.6)"></div>${nerd}<div class="wv7" style="position:absolute;left:8%;right:8%;bottom:calc(16% + 8px);height:38%;display:flex;align-items:center;gap:1.5px">${bars}</div>${miniSeek(10)}`);
  const dev = box.querySelector(".dev"), mp = dev.querySelector(".mp"), bs = [...dev.querySelectorAll(".wv7 i")];
  at(0, KEEP);
  at(200, () => { mp.style.transition = `width ${2600 * scStretch}ms linear`; mp.style.width = "100%"; const t0 = performance.now();
    const step = now => { if (!mp.isConnected) return; const k = Math.min(1, (now - t0) / (2600 * scStretch)), cur = Math.floor(k * bs.length);
      bs.forEach((b, i) => { b.style.opacity = i <= cur ? "1" : ".45"; }); if (k < 1) requestAnimationFrame(step); };
    requestAnimationFrame(step); });
  return "";
}
SCN_HOLD.morphe_disable_drc_audio_stream = 3200;
scen("playback", "disable_drc_audio_stream", (box, off) => audio7(box, { drc: !off, norm: false, mark: "drc" }));
SCN_HOLD.morphe_disable_loudness_normalization = 3200;
scen("playback", "disable_loudness_normalization", (box, off) => audio7(box, { drc: false, norm: !off, mark: "norm" }));
// Community captions (NekoCap, CaptionMenu.createControls + NekoCapPanel, Morphe 2.6): on, the captions menu of a video
// gets a "NekoCap" row once NekoCap has public subtitles for it (refreshCommunityRow shows it only when tracks are found);
// a tap opens NekoCap's list of tracks, each "language · author" over "Verified / Unverified · likes"; picking one loads
// it ("Community subtitles set for this video") and its lines play over the video. Off: Morphe asks NekoCap nothing and the
// menu holds only YouTube's own tracks. No sentences: the menu and the subtitles say it.
// a part that goes away fades out first (a part removed in one step is a cut in the film: the engine's film check)
const fadeOut7 = (el, then) => { if (!el) return; el.animate([{ opacity: 1 }, { opacity: 0 }], { duration: 200 * scStretch, fill: "forwards" }).onfinish = () => { el.remove(); if (then) then(); }; };
const ncRow7 = (t, cls = "") => `<div class="${cls}" style="display:flex;gap:5px;align-items:center;min-height:13px;padding:0 3px;border-radius:3px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${t}</div>`;
const ncTrack7 = (lang, who, ok, likes, cls = "") => `<div class="${cls}" style="padding:3px 5px;border-radius:5px;background:#333;line-height:1.3"><div>${lang} · ${who}</div><div style="color:#aaa;font-size:5.5px">${ok ? "Verified" : "Unverified"} · ${likes} likes</div></div>`;
SCN_HOLD.morphe_community_captions = 5200;
scen("captions", "community_captions", (box, on) => {
  box.innerHTML = device("port", watch7(`<span class="ncc7" style="position:absolute;right:5px;top:4px">${pb7("cc", 9, "", true)}</span><span class="ncl7" style="position:absolute;left:50%;bottom:7px;translate:-50% 0;font-size:6.5px;line-height:1.3;color:#fff;background:rgba(8,8,8,.8);padding:0 4px;border-radius:2px;white-space:nowrap;opacity:0;transition:opacity .25s">Welcome back to the cabin</span>`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  at(0, KEEP);
  ghTap(dev, f, () => dev.querySelector(".ncc7"), 500, () => dev.insertAdjacentHTML("beforeend", `<div class="ncm7" data-part="" style="position:absolute;left:4%;right:4%;bottom:0;background:#212121;border-radius:6px 6px 0 0;padding:5px 5px 7px;display:grid;gap:2px;font-size:6.5px;z-index:5;animation:sheetup .25s var(--ease)"><b style="font-size:7px;padding:0 3px 2px">Captions</b>${ncRow7("Off")}${ncRow7("English (auto-generated)")}${ncRow7("German")}${on ? ncRow7(`${ico7("cc", 7)}NekoCap`, "ncn7 new7") : ""}</div>`));
  if (!on) return "";
  ghTap(dev, f, () => dev.querySelector(".ncn7"), 1500, () => { fadeOut7(dev.querySelector(".ncm7")); dev.insertAdjacentHTML("beforeend", `<div class="ncd7" style="position:absolute;left:8%;right:8%;top:30%;background:#212121;border-radius:7px;padding:6px;display:grid;gap:3px;font-size:6px;z-index:6;box-shadow:0 2px 8px rgba(0,0,0,.6);animation:dlgin7 .25s var(--ease)"><b style="font-size:7.5px;text-align:center;padding-bottom:2px">NekoCap</b>${ncTrack7("English", "mika", true, 128, "nct7")}${ncTrack7("Japanese", "yuki", false, 12)}</div>`); });
  ghTap(dev, f, () => dev.querySelector(".nct7"), 2600, () => { fadeOut7(dev.querySelector(".ncd7")); toast7(dev, "Community subtitles set for this video", "80%"); const l = dev.querySelector(".ncl7"); l.style.opacity = 1; });
  return "";
});
// ------------------------------------------------------------------ Discord Rich Presence (Morphe 2.6, read from its code)
// DiscordPresence.activity: the activity on your Discord profile while a video plays. "Watching" + the Activity name
// (YouTube, YouTube Morphe, the channel's name / the video's title from the track, or a text of your own with the same
// placeholders: Custom, Morphe 2.7), the video's picture, the First line
// (details, a link to the video) and the Second line (state) from their templates ({video.name}, {channel.name}; a blank
// template uses the default), the elapsed and remaining time only while playing (Show timestamps), one button that opens
// the video (Show button; its Button label, blank = the default, cut at 32 characters). DiscordRpcManager: while paused
// the activity is removed when Hide when paused is on, kept without times when it is off. Each phone: the video playing in
// YouTube on top, your Discord profile under it. No sentences: the profile says it.
const DR_TRACK = { "video.name": "Building a tiny cabin", "channel.name": "Cabin Crafts" };
const DR_NAMES = { YOUTUBE: "YouTube", YOUTUBE_MORPHE: "YouTube Morphe", AUTHOR: DR_TRACK["channel.name"], TITLE: DR_TRACK["video.name"] };
const DR_HOLES = /\{(video\.name|channel\.name)\}/g;
const drRaw = (k, v) => (String(v ?? V(k) ?? "").trim() ? String(v ?? V(k)) : String(PREF[k] && PREF[k].default || ""));
const drText = (k, v) => drRaw(k, v).replace(DR_HOLES, (m, n) => DR_TRACK[n]);
const drTime = s => `${Math.floor(s / 60)}:${String(s % 60).padStart(2, "0")}`;
const DR_LEN = 250;
// one phone: o = the values to draw (each falls back to the setting's current value)
function drPhone(o = {}) {
  const val = (k, d) => (k in o ? o[k] : V("morphe_discord_rpc_" + k) ?? d);
  const on = val("enabled", false), playing = o.playing !== false, ts = playing && val("show_timestamps", true), btn = val("show_buttons", true);
  const pick = val("activity_name", "YOUTUBE_MORPHE");
  const name = esc(pick === "CUSTOM" ? drText("morphe_discord_rpc_custom_activity_name", o.custom_activity_name) : DR_NAMES[pick] || "YouTube Morphe");
  const l1 = esc(drText("morphe_discord_rpc_details_template", o.details_template)), l2 = esc(drText("morphe_discord_rpc_state_template", o.state_template));
  const label = esc(drText("morphe_discord_rpc_button_label", o.button_label).slice(0, 32));
  const act = on && (playing || !val("hide_when_paused", true));
  return `<div class="pg7" style="position:absolute;inset:0;background:#0f0f0f;display:flex;flex-direction:column;font-size:6.5px;color:#ddd">
    <div class="drv7" style="position:relative;height:30%;background:${ART[3]};flex:none"><span class="drp7" style="position:absolute;left:50%;top:50%;translate:-50% -50%;opacity:${playing ? 0 : 1};transition:opacity .2s">${ico7("pause", 13)}</span><div style="position:absolute;left:0;right:0;bottom:0;height:2px;background:rgba(255,255,255,.3)"><i class="drs7" style="position:absolute;left:0;top:0;bottom:0;width:13%;background:#f03"></i></div></div>
    <div style="flex:1;background:#232428;margin:3px;border-radius:6px;overflow:hidden;position:relative">
      <div style="height:13px;background:#5865f2"></div>
      <span style="position:absolute;left:5px;top:5px;width:15px;height:15px;border-radius:50%;background:${AV[1]};border:2px solid #232428"></span>
      <div style="padding:9px 4px 4px;display:grid;gap:3px"><b style="font-size:7.5px;color:#fff;padding-left:2px">max</b>
        <div class="dra7" style="display:${act ? "grid" : "none"};gap:2.5px;background:#2b2d31;border-radius:5px;padding:3px 4px;font-size:6px">
          <div class="drn7" style="font-size:5.5px;color:#b5bac1;font-weight:700;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">Watching ${name}</div>
          <div style="display:flex;gap:3px;align-items:center"><span class="dri7" style="position:relative;overflow:hidden;width:15px;height:15px;border-radius:3px;background:${ART[3]};flex:none"></span>
            <div style="min-width:0;flex:1;display:grid;gap:1px;line-height:1.25"><div class="drl1" style="color:#fff;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;text-decoration:underline">${l1}</div><div class="drl2" style="color:#b5bac1;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${l2}</div>
              </div></div>
          ${ts ? `<div class="drt7" style="display:flex;gap:3px;align-items:center;color:#b5bac1;font-size:5.5px"><span class="dre7">${drTime(32)}</span><i style="flex:1;height:2px;border-radius:1px;background:#4e5058;position:relative"><i class="drb7" style="position:absolute;left:0;top:0;bottom:0;width:13%;background:#dbdee1;border-radius:1px"></i></i><span>${drTime(DR_LEN)}</span></div>` : ""}
          ${btn ? `<div class="drk7" style="text-align:center;background:#4e5058;color:#fff;border-radius:3px;padding:2px 3px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${label}</div>` : ""}
        </div>
        <div style="height:3px;width:60%;border-radius:2px;background:#3a3c42;margin-left:2px"></div>
      </div></div></div>`;
}
// the video plays: its seekbar and the profile's elapsed time move on, one second a second
function drPlay(dev, from = 32, n = 6) {
  for (let i = 1; i <= n; i++) at(i * 1000, () => { const s = from + i, w = (s / DR_LEN * 100).toFixed(1) + "%"; dev.querySelectorAll(".drs7,.drb7").forEach(e => (e.style.width = w)); const e = dev.querySelector(".dre7"); if (e) e.textContent = drTime(s); });
}
const drStory = (key, o) => (box, v) => {
  box.innerHTML = device("port", drPhone(o(v)));
  at(0, KEEP); drPlay(box.querySelector(".dev"));
  return "";
};
SCN_HOLD.morphe_discord_rpc_enabled = 3200;
scen("discord", "discord_rpc_enabled", (box, on) => {
  box.innerHTML = device("port", drPhone({ enabled: true }));
  const dev = box.querySelector(".dev"), a = dev.querySelector(".dra7");
  a.style.display = "none"; // (drawn with the activity, which comes in on its own: no redraw, no cut)
  at(0, KEEP); drPlay(dev);
  at(800, () => { if (!on) return; a.style.display = "grid"; a.animate([{ opacity: 0, transform: "translateY(4px)" }, { opacity: 1, transform: "none" }], { duration: 300, easing: "ease-out" }); flash7(a); });
  return "";
});
for (const k of ["activity_name", "details_template", "state_template", "button_label", "show_buttons", "show_timestamps"]) {
  SCN_HOLD["morphe_discord_rpc_" + k] = 3200;
  scen("discord", "discord_rpc_" + k, drStory(k, v => ({ enabled: true, [k]: v })));
}
// (the text as it is typed first, then each placeholder turns into this video's name or channel: Max, Dec 27, "pressing on
// it should show in live preview the actual placeholders". Its line may wrap: a cut name would hide them)
SCN_HOLD.morphe_discord_rpc_custom_activity_name = 4600;
scen("discord", "discord_rpc_custom_activity_name", (box, v) => {
  box.innerHTML = device("port", drPhone({ enabled: true, activity_name: "CUSTOM", custom_activity_name: v }));
  const dev = box.querySelector(".dev"), n = dev.querySelector(".drn7");
  n.style.whiteSpace = "normal"; n.style.lineHeight = "1.35";
  n.innerHTML = "Watching " + esc(drRaw("morphe_discord_rpc_custom_activity_name", v)).replace(DR_HOLES, (m, x) => `<span class="drh7" data-to="${esc(DR_TRACK[x])}" style="color:#c9cdfb;background:rgba(88,101,242,.4);border-radius:2px;padding:0 1.5px;overflow-wrap:anywhere">${m}</span>`);
  at(0, KEEP); drPlay(dev);
  dev.querySelectorAll(".drh7").forEach((h, i) => at(1500 + i * 700, () => {
    h.animate([{ opacity: 1 }, { opacity: 0 }], { duration: 160 * scStretch, fill: "forwards" }).onfinish = () => { h.textContent = h.dataset.to; h.style.color = "#fff"; h.style.background = "none"; h.style.padding = "0"; h.animate([{ opacity: 0 }, { opacity: 1 }], { duration: 220 * scStretch, fill: "forwards" }); }; }));
  return "";
});
// Hide when paused: the finger pauses the video; On, the activity leaves the profile; Off, it stays, without its times
SCN_HOLD.morphe_discord_rpc_hide_when_paused = 3600;
scen("discord", "discord_rpc_hide_when_paused", (box, on) => {
  box.innerHTML = device("port", drPhone({ enabled: true, hide_when_paused: on }));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger");
  at(800, () => { const [x, y] = midOf(dev, dev.querySelector(".drv7")); fingerTo(f, x, y); });
  at(1150, () => tapF(f));
  at(0, KEEP); drPlay(dev, 32, 1); // (it plays until the tap)
  at(1300, () => { // paused: the pause sign; Hide takes the activity off, Show keeps it without its times
    f.classList.remove("show"); dev.querySelector(".drp7").style.opacity = 1;
    if (on) fadeOut7(dev.querySelector(".dra7"));
    else fadeOut7(dev.querySelector(".drt7"), () => flash7(dev.querySelector(".dra7")));
  });
  return "";
});
// ------------------------------------------------------------------ Morphe's settings search (Morphe 2.6)
// Show search bar in settings: left out of the redesign (core.js REDESIGN_OMITS), so it has no story.
// AI search: a list picker, no animation (Max, Dec 10 20:52: "no animation needed, remove")
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
export { trPanel7, CAST_TV, GLASS_DP, glassFeed7, glassMenu7, fadeOut7, drPhone, drPlay };
expose({ TR_LINES: () => TR_LINES, TR_CHAPTERS: () => TR_CHAPTERS, trTime: () => trTime, trPanel7: () => trPanel7,
  clip7: () => clip7, copyTr7: () => copyTr7, AL_ICON: () => AL_ICON, alIco7: () => alIco7, AL_NEXT: () => AL_NEXT,
  AL_H: () => AL_H, alTop: () => alTop, alPage7: () => alPage7, VS_ICON: () => VS_ICON, vsIco7: () => vsIco7,
  VS_NEXT: () => VS_NEXT, vsScale: () => vsScale, VFX_CSS: () => VFX_CSS, VFX_RES: () => VFX_RES,
  vfxShader: () => vfxShader, vfxDraw: () => vfxDraw, VFX_ICO: () => VFX_ICO, VFX_LIST: () => VFX_LIST,
  TRASH7: () => TRASH7, CAST_TV: () => CAST_TV, castPl7: () => castPl7, CAST_H: () => CAST_H, castBlur: () => castBlur,
  castTv7: () => castTv7, castCap: () => castCap, GLASS_DP: () => GLASS_DP, glassFeed7: () => glassFeed7,
  glassNext7: () => glassNext7, GLASS_KINDS: () => GLASS_KINDS, glassMenu7: () => glassMenu7, PL_VIDS: () => PL_VIDS,
  plAuto7: () => plAuto7, plList7: () => plList7, WAVE: () => WAVE, audio7: () => audio7, fadeOut7: () => fadeOut7,
  ncRow7: () => ncRow7, ncTrack7: () => ncTrack7, DR_TRACK: () => DR_TRACK, DR_NAMES: () => DR_NAMES,
  DR_HOLES: () => DR_HOLES, drRaw: () => drRaw, drText: () => drText, drTime: () => drTime, DR_LEN: () => DR_LEN,
  drPhone: () => drPhone, drPlay: () => drPlay, drStory: () => drStory },
  { copyTr7: v => (copyTr7 = v), alPage7: v => (alPage7 = v), vfxShader: v => (vfxShader = v),
  vfxDraw: v => (vfxDraw = v), castTv7: v => (castTv7 = v), glassMenu7: v => (glassMenu7 = v),
  plAuto7: v => (plAuto7 = v), audio7: v => (audio7 = v), drPhone: v => (drPhone = v), drPlay: v => (drPlay = v) });
