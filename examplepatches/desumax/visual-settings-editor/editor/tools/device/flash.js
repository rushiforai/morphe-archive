#!/usr/bin/env node
// Films short actions in the installed editor and looks for flashes: a picture that comes for one to three frames and goes
// again. The device needs a WebView open to DevTools (an emulator always, a phone in a debug run: README.md) with the
// editor on its screen, and adb and ffmpeg on the computer. Node 22 or newer.
//
//   node tools/device/flash.js <adb serial> <out folder> [bands|search|popup|all] [runs] [try] [wait]   try: a .css or .js file
//   to put on the page; wait: ms after each tap on a section (1100)
//   node tools/device/flash.js <emulator serial> <out folder> popup [runs] [try]            a pop-up riding up with the keyboard and
//   closed with OK: pictures that blink, the page's height while it is open, its slowest frames (an emulator only: it types)
//   node tools/device/flash.js scan <folder>                                                films made earlier, looked at again
"use strict";
const cp = require("child_process"), fs = require("fs"), path = require("path");
const [serial, out, what = "all", runs = "3", trial = "", wait = "1100"] = process.argv.slice(2);
if (!serial || !out) { console.log("usage: flash.js <adb serial> <out folder> [bands|search|all] [runs] [try] [wait] | flash.js scan <folder>"); process.exit(1); }
const adb = (...a) => cp.execFileSync("adb", ["-s", serial, ...a], { maxBuffer: 1 << 28 }).toString();
const sleep = ms => new Promise(r => setTimeout(r, ms));
fs.mkdirSync(out, { recursive: true });

async function page() {
  const sock = [...adb("shell", "cat /proc/net/unix").matchAll(/@(webview_devtools_remote_\d+)/g)].map(m => m[1]);
  for (const s of new Set(sock)) {
    const port = adb("forward", "tcp:0", "localabstract:" + s).trim();
    const list = await fetch(`http://127.0.0.1:${port}/json`, { signal: AbortSignal.timeout(2000) }).then(r => r.json()).catch(() => []);
    for (const t of list) {
      const ws = new WebSocket(t.webSocketDebuggerUrl); await new Promise((y, n) => { ws.onopen = y; ws.onerror = n; });
      let id = 0; const waits = new Map();
      ws.onmessage = e => { const m = JSON.parse(e.data); waits.get(m.id)?.(m); waits.delete(m.id); };
      const ev = code => new Promise(y => { const n = ++id; waits.set(n, m => y(m.result?.exceptionDetails ? "ERR " + JSON.stringify(m.result.exceptionDetails.exception?.description) : m.result?.result?.value)); ws.send(JSON.stringify({ id: n, method: "Runtime.evaluate", params: { expression: code, returnByValue: true, awaitPromise: true } })); });
      if (await ev("typeof quickSection") === "function") return { ev, close: () => ws.close() };
      ws.close();
    }
  }
  throw new Error("the editor is not open on " + serial);
}
// every frame of a film, small and grey, with its time
const W = 180;
function frames(mp4) {
  const probe = JSON.parse(cp.execFileSync("ffprobe", ["-v", "error", "-select_streams", "v", "-show_entries", "stream=width,height:frame=pts_time", "-of", "json", mp4], { maxBuffer: 1 << 28 }));
  const H = 2 * Math.round(W * probe.streams[0].height / probe.streams[0].width / 2);
  const raw = cp.execFileSync("ffmpeg", ["-v", "error", "-i", mp4, "-vf", `scale=${W}:${H}`, "-fps_mode", "passthrough", "-f", "rawvideo", "-pix_fmt", "gray", "-"], { maxBuffer: 1 << 30 });
  const n = Math.floor(raw.length / (W * H));
  return { H, list: Array.from({ length: n }, (_, i) => ({ t: +probe.frames[i]?.pts_time || 0, px: raw.subarray(i * W * H, (i + 1) * W * H) })) };
}
// which 6 x 6 blocks of a frame have something drawn in them (words, a switch), and which are plain
const B = 6;
function detail(px, H) {
  const w = W / B, out = new Uint8Array(w * Math.floor(H / B));
  for (let i = 0; i < out.length; i++) {
    const x0 = i % w * B, y0 = Math.floor(i / w) * B; let lo = 255, hi = 0;
    for (let y = y0; y < y0 + B; y++) for (let x = x0; x < x0 + B; x++) { const v = px[y * W + x]; if (v < lo) lo = v; if (v > hi) hi = v; }
    out[i] = hi - lo > 30 ? 2 : hi - lo < 14 ? 0 : 1;
  }
  return out;
}
// A flash: blocks drawn in frame i and again in frame i+n+1 (in place or a block up or down: the list may move), plain in
// the 1 to 3 frames between. A list that slides loses up to about 80 blocks this way (Dec 23, 24 films), a blank 150 or
// more; a single word that goes is under the limit and only seen by eye.
const LOST = 100;
function flashes({ H, list }) {
  const w = W / B, d = list.map(f => detail(f.px, H)), hits = [];
  for (let i = 0; i < d.length; i++) for (let n = 1; n <= 3 && i + n + 1 < d.length; n++) {
    let lost = 0; const after = d[i + n + 1];
    for (let b = w; b < d[i].length - w; b++) {
      if (d[i][b] !== 2 || !(after[b] === 2 || after[b - w] === 2 || after[b + w] === 2)) continue;
      let plain = true; for (let j = 1; j <= n && plain; j++) plain = d[i + j][b] === 0 && d[i + j][b - w] !== 2 && d[i + j][b + w] !== 2;
      if (plain) lost++;
    }
    if (lost >= LOST) { hits.push({ at: i + 1, n, t: +list[i + 1].t.toFixed(2), blocks: lost }); i += n; break; }
  }
  return hits;
}
function report(name, mp4) {
  const f = frames(mp4), hits = flashes(f), keep = new Set(hits.slice(0, 4).flatMap(h => [h.at - 1, h.at, h.at + h.n]));
  if (keep.size) cp.execFileSync("ffmpeg", ["-v", "error", "-y", "-i", mp4, "-vf", `select='${[...keep].map(k => `eq(n,${k})`).join("+")}'`, "-fps_mode", "passthrough", path.join(path.dirname(mp4), name + "_flash_%02d.png")]);
  console.log(`${name}: ${f.list.length} frames, ${hits.length} flash(es) ${JSON.stringify(hits)}`);
  return { ...f, hits };
}
async function film(name, act) {
  const on = `/sdcard/flash_${name}.mp4`, mp4 = path.join(out, name + ".mp4");
  const rec = cp.spawn("adb", ["-s", serial, "shell", "screenrecord", "--bit-rate", "20000000", "--time-limit", "10", on]);
  await sleep(1200); await act(); await sleep(900);
  adb("shell", "pkill -INT screenrecord || true"); await new Promise(r => rec.on("exit", r)); await sleep(400);
  adb("pull", on, mp4); adb("shell", "rm", on);
  return report(name, mp4);
}

(async () => {
  if (serial === "scan") { for (const f of fs.readdirSync(out).filter(x => x.endsWith(".mp4")).sort()) report(f.slice(0, -4), path.join(out, f)); return; }
  const { ev, close } = await page();
  // where the page's top left corner is on the screen: a tap is noted by the page and compared
  const dpr = await ev("devicePixelRatio");
  const [, sw, sh] = /(\d+)x(\d+)\s*$/.exec(adb("shell", "wm size").trim()).map(Number);
  const tap = (x, y) => adb("shell", "input", "tap", String(Math.round(x)), String(Math.round(y)));
  await ev(`setTheme("glass"); setGlassForce(2); setDesign("clean"); applyTheme(); renderAll(); setPicker(false); quickSection("player"); window.__at = null; addEventListener("pointerdown", e => { __at = [e.clientX, e.clientY]; e.stopPropagation(); }, { capture: true, once: true }); 1`);
  if (trial) {
    const text = fs.readFileSync(trial, "utf8");
    const r = await ev(trial.endsWith(".js") ? text + "\n;1" : `{ const s = document.createElement("style"); s.textContent = ${JSON.stringify(text)}; document.head.append(s); } 1`);
    if (r !== 1) throw new Error("the trial did not run: " + r);
    console.log("with " + trial + " (it stays until the editor is opened again)");
  }
  await sleep(1500); tap(sw / 2, sh * .2); await sleep(400);
  const at = await ev("__at"); if (!at) throw new Error("the tap did not reach the page");
  const ox = Math.round(sw / 2) - at[0] * dpr, oy = Math.round(sh * .2) - at[1] * dpr;
  const press = async code => { const p = await ev(`(() => { const r = (${code}).getBoundingClientRect(); return [r.left + r.width / 2, r.top + r.height / 2]; })()`); if (!Array.isArray(p)) throw new Error("nothing to tap: " + code + " " + p); tap(ox + p[0] * dpr, oy + p[1] * dpr); };
  // the pop-up's own part of each picture: a blink is a picture unlike the one before it and the one after it, which are alike
  async function popups() {
    if (!/^emulator-/.test(serial)) throw new Error("popup runs on an emulator only");
    adb("shell", "settings", "put", "secure", "show_ime_with_hard_keyboard", "1");
    const pops = { text: [`textDialog("morphe_custom_music_package_name")`, "#dText"], colour: [`colorPop(Object.keys(PREF).find(k => inVersion(k) && /^#[0-9A-F]{6,8}$/i.test(String(PREF[k].default)) && SCENES[sectionOf(k)]))`, "#cpHex"],
      long: [`choicesDialog({ title: "T", searchHint: "Find", choices: Array.from({ length: 40 }, (_, i) => ({ value: "v" + i, label: "Choice " + i })), picked: [] }, () => {})`, "#chQ"] };
    for (const [name, [open, field]] of Object.entries(pops)) for (let i = 0; i < +runs; i++) {
      await ev(`closeDialog(); setCardTap({ el: [...document.querySelectorAll("#list .row")].find(e => e.getBoundingClientRect().top > 350), t: performance.now() }); ${open}; 1`); await sleep(900);
      await ev(`window.__log = []; __on = true; { let was = performance.now(); (function s(t) { if (!__on) return; const n = performance.now(), d = $("dlg"), r = $("dlgBox").getBoundingClientRect(); __log.push([Math.round(n), Math.round(n - was), innerHeight, d.classList.contains("kbglide") && d.classList.contains("open") ? "glide" : d.classList.contains("closing") ? "close" : d.classList.contains("open") ? "open" : "", Math.round(r.top), Math.round(r.bottom)]); was = n; requestAnimationFrame(s); })(); } 1`);
      const film1 = await film(name + "_" + i, async () => { await press(`document.querySelector("${field}")`); await sleep(2200); await press(`[...$("dlgBox").querySelectorAll("button")].find(b => /^(OK|Save)$/.test(b.innerText.trim()))`); await sleep(900); });
      const log = await ev(`__on = false; __log`), rest = log.filter(l => l[3] === "open").at(-1), k = W / (sw / dpr), top = Math.ceil((rest[4] + oy / dpr) * k) + 2, end = Math.floor((rest[5] + oy / dpr) * k) - 2;
      const unlike = (a, b) => { let n = 0; for (let y = top; y < end; y++) for (let x = 24; x < W - 24; x++) n += Math.abs(a[y * W + x] - b[y * W + x]); return n / (end - top) / (W - 48); };
      const f = film1.list, blinks = []; for (let j = 1; j + 1 < f.length; j++) { const a = unlike(f[j].px, f[j - 1].px), b = unlike(f[j].px, f[j + 1].px), c = unlike(f[j - 1].px, f[j + 1].px); if (a > 1.5 && b > 1.5 && c < Math.min(a, b) / 2) blinks.push([+f[j].t.toFixed(2), +a.toFixed(1)]); }
      const worst = kind => Math.max(0, ...log.filter(l => l[3] === kind).map(l => l[1])), glideEnd = log.findLastIndex(l => l[3] === "glide");
      console.log(`  ${name} ${i}: blinks ${JSON.stringify(blinks)}; page heights ${[...new Set(log.map(l => l[2]))]}; slowest frame ms: gliding ${worst("glide")}, the 0.6 s after it ${Math.max(0, ...log.filter((l, j) => j > glideEnd && l[0] < log[glideEnd]?.[0] + 600).map(l => l[1]))}, closing ${worst("close")} (${log.filter(l => l[3] === "close").length} frames)`);
    }
  }
  console.log(`page at ${ox.toFixed(0)},${oy.toFixed(0)}, ${dpr} px per px`);
  if (what === "popup") { await popups(); close(); return; }
  if (what !== "search") for (const area of ["Bottom area", "Top area"]) for (const y of [330, 520]) for (let i = 0; i < +runs; i++) {
    const band = `[...document.querySelectorAll("#list .band")].find(x => x.textContent.trim() === "${area}")`;
    await ev(`quickSection("player"); 1`); await sleep(900);
    await ev(`$("scroller").scrollTop += ${band}.getBoundingClientRect().top - ${y}; 1`); await sleep(500);
    const shut = [];
    await film(`${area[0]}${y}_${i}`, async () => { for (let k = 0; k < 2; k++) { await press(`${band}.querySelector(".bandbtn")`); await sleep(+wait); shut.push(await ev(`${band}.classList.contains("bandshut")`)); } });
    if (String(shut) !== "true,false") console.log("  NOT VALID: the band did not fold and unfold: " + shut);
  }
  if (what !== "bands") for (let i = 0; i < +runs; i++) {
    await ev(`setPicker(true); 1`); await sleep(1200);
    const f = await film(`search_${i}`, async () => { await press(`document.querySelector("#btnSearch, [data-search]")`); await sleep(1500); });
    // an empty block: rows of the lower half all one light colour that the frame before and the last frame do not have
    const empty = px => { let n = 0; for (let y = f.H >> 1; y < f.H; y++) { let lo = 255, hi = 0; for (let x = 0; x < W; x++) { const v = px[y * W + x]; if (v < lo) lo = v; if (v > hi) hi = v; } if (lo > 235 && hi - lo < 6) n++; } return Math.round(n / (f.H >> 1) * 100); };
    console.log("  lower half empty, % of its rows: " + f.list.map(x => `${x.t.toFixed(2)}s ${empty(x.px)}`).join(", "));
    adb("shell", "input", "keyevent", "4"); await sleep(700); adb("shell", "input", "keyevent", "4"); await sleep(900);
  }
  close();
})().catch(e => { console.log("FAILED " + e.message); process.exit(1); });
