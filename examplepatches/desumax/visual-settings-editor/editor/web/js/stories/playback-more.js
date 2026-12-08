"use strict";
// Stories: Copy transcript, video alignment, video effects (Morphe 2.5).
import "./playback-ghost.js"; // runs first: the files keep their old order (tools/esm/convert.js)
import { expose } from "../env.js";
import { esc, ART, CAT, V } from "../core.js";
import { SCN_HOLD, scen, device, scStretch, situation, at, KEEP, fingerTo, tapF, miniSeek, miniTime } from "./kit.js";
import { vfxEffects } from "./version.js";
import { pageRows, sheet7, DLG7_BOX, midOf } from "../demos/more.js";
import { ico7, top7, row7, item7, chip7, tgt7, short7, fingerOn, hidePage, player7 } from "./kit-more.js";
import { watch7 } from "./playback.js";
import { ghTap } from "./playback-ghost.js";

// ---------- New in Morphe 2.5, batch 2d: Copy transcript, video alignment, video effects (each from Morphe's code)
// CopyTranscriptPatch: a copy button (yt_outline_copy) added to the transcript panel's header, right before its X, styled
// like the X; a tap fetches the captions' track and copies it. Android 13+ shows its own clipboard message (the preview card
// in the corner); Morphe's snackbar "Transcript copied to clipboard" is only for Android 12 and older, so the phone (Android
// 16) shows the system card. With Include timestamps each line starts with "[mm:ss] " (formatTimestamp, [h:mm:ss] past an hour).
const TR_LINES = [[0, "Welcome back to the cabin"], [4, "Today: the roof"], [9, "First the beams go up"]];
const trTime = s => `[${String(Math.floor(s / 60)).padStart(2, "0")}:${String(s % 60).padStart(2, "0")}]`;
const trPanel7 = copy => pageRows(player7(3) + `<div style="display:flex;align-items:center;gap:5px;height:12px"><b style="font-size:7.5px;flex:1">Transcript</b>${copy ? `<span class="cpt7 new7" style="display:grid;place-items:center;width:10px;height:10px">${ico7("copy", 8)}</span>` : ""}${ico7("more", 8)}${ico7("close", 8)}</div>`
  + TR_LINES.map(([s, t]) => `<div style="display:flex;gap:4px;align-items:baseline;font-size:6.5px;line-height:1.25"><span style="flex:none;padding:0 2px;border-radius:2px;background:#272727;font-size:5.5px;color:#aaa">0:${String(s).padStart(2, "0")}</span><span>${t}</span></div>`).join(""));
// the system's clipboard card (Android 13+): a small card in the bottom corner holding the start of what was copied
const clip7 = (stamps) => `<div class="clp7" style="position:absolute;left:5%;right:5%;bottom:4%;box-sizing:border-box;background:#303134;border-radius:6px;padding:4px 5px;display:grid;gap:1.5px;font-size:5.5px;line-height:1.25;color:#e8e8e8;z-index:6;box-shadow:0 2px 6px rgba(0,0,0,.5);animation:dlgin7 .25s var(--ease)">${TR_LINES.map(([s, t]) => `<div>${stamps ? `<span class="tst7">${trTime(s)}</span> ` : ""}${t}</div>`).join("")}</div>`;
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
// Show in Shorts menus (FlyoutUtils.addShortsPlayerFlyoutButtons): "Copy transcript" with the copy icon among Morphe's items
// at the top of a Short's menu, after Playback speed and Autoplay Shorts and before Download, above a divider and YouTube's
// own items (also in the ⋮ menu of a Short in the feed)
hidePage("shorts", "copy_transcript_shorts_flyout", "A Short's menu", short7(5) + `<div style="position:absolute;inset:0;background:rgba(0,0,0,.45)"></div><div style="position:absolute;left:0;right:0;bottom:0;background:#212121;border-radius:7px 7px 0 0;padding:3px 6px 5px;font-size:6px;display:grid">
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
      <span style="position:absolute;right:5%;bottom:calc(16% + 5px);display:flex;gap:5px;align-items:center">${btn ? `<span class="alb7 new7" style="display:grid;place-items:center;width:11px;height:11px">${alIco7(v)}</span>` : ""}${ico7("full", 9)}</span>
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
      <span style="position:absolute;right:5%;bottom:calc(16% + 5px);display:flex;gap:5px;align-items:center">${on ? `<span class="vsb7 new7" style="display:grid;place-items:center;width:11px;height:11px">${vsIco7(v)}</span>` : ""}${ico7("full", 9)}</span>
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
  box.innerHTML = device("port", watch7(`<span class="vfg7" style="position:absolute;right:3px;top:3px;display:flex;gap:3px">${ico7("cc", 8)}${ico7("gear", 8)}</span>`));
  const dev = box.querySelector(".dev"), f = box.querySelector("#scFinger"), pl = dev.querySelector(".plv7");
  pl.style.transition = "filter .3s";
  const row = (ic, t, val = "", cls = "") => `<div class="${cls}" style="display:flex;gap:5px;align-items:center;padding:2px 0;line-height:1.15">${ic}<span style="flex:1;min-width:0">${t}</span><span style="color:#aaa;font-size:6px">${val}</span></div>`;
  const menu = `<div class="vfm7" style="position:absolute;left:0;right:0;bottom:0;z-index:5;animation:sheetup .25s var(--ease)"><div style="background:#212121;border-radius:7px 7px 0 0;padding:4px 6px 6px;font-size:7px;display:grid">
    ${on ? row(VFX_ICO, "Video effect", "", "vfi7 new7") + `<i style="height:1px;background:#3a3a3a;margin:2px 0"></i>` : ""}${row(ico7("tune"), "Quality", "Auto (1080p)")}${row(ico7("cc"), "Captions", "Off")}${row(ico7("speed"), "Playback speed", "Normal")}${row(ico7("timer"), "Sleep timer", "Off")}${row(ico7("lock"), "Lock screen")}${row(ico7("gear"), "Additional settings")}</div></div>`;
  at(0, KEEP);
  ghTap(dev, f, () => dev.querySelectorAll(".vfg7 svg")[1], 500, () => dev.insertAdjacentHTML("beforeend", `<div class="vfd7" style="position:absolute;inset:0;background:rgba(0,0,0,.5);z-index:4;animation:ghostin .25s var(--ease)"></div>` + menu));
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
  box.innerHTML = device("port", pageRows(player7(3, `<span class="dlb7" style="position:absolute;right:4px;top:4px;display:grid;place-items:center;width:11px;height:11px;border-radius:50%;background:rgba(0,0,0,.55)">${ico7("dl", 7)}</span>`) + `<b style="font-size:7px">Building a tiny cabin</b>` + row7(2, "Up next · Night train") + row7(4, "Up next · Lo-fi beats")));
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
// Exports, and window access to this file's names as when it was a classic script (the checks and the
// console use them, web/js/env.js). Generated by tools/esm/convert.js.
expose({ TR_LINES: () => TR_LINES, trTime: () => trTime, trPanel7: () => trPanel7, clip7: () => clip7,
  copyTr7: () => copyTr7, AL_ICON: () => AL_ICON, alIco7: () => alIco7, AL_NEXT: () => AL_NEXT, AL_H: () => AL_H,
  alTop: () => alTop, alPage7: () => alPage7, VS_ICON: () => VS_ICON, vsIco7: () => vsIco7, VS_NEXT: () => VS_NEXT,
  vsScale: () => vsScale, VFX_CSS: () => VFX_CSS, VFX_RES: () => VFX_RES, vfxShader: () => vfxShader,
  vfxDraw: () => vfxDraw, VFX_ICO: () => VFX_ICO, VFX_LIST: () => VFX_LIST, TRASH7: () => TRASH7 },
  { copyTr7: v => (copyTr7 = v), alPage7: v => (alPage7 = v), vfxShader: v => (vfxShader = v),
  vfxDraw: v => (vfxDraw = v) });
