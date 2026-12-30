#!/usr/bin/env node
// The way through the installed app that no desktop check sees: Morphe's settings show the editor's row, the row opens the
// editor, a switch tapped there is in Morphe's own file and still set after YouTube starts again. About a minute, adb on
// the computer, Node 22. It taps real settings and stops YouTube, so it runs on an emulator only, never on a phone; the
// settings are left as they were, also when it fails. How to put a build on the emulator: README.md.
//
//   node tools/device/saved.js <emulator serial>
"use strict";
const cp = require("child_process"), fs = require("fs"), os = require("os"), path = require("path");
const serial = process.argv[2];
if (!/^emulator-\d+$/.test(serial || "")) { console.log("usage: saved.js <emulator serial, such as emulator-5554>"); process.exit(1); }
const connect = require("./connect.js");
const PKG = "app.morphe.android.youtube", PREFS = `/data/data/${PKG}/shared_prefs/morphe_prefs.xml`, KEEP = "/data/local/tmp/saved-js-prefs.xml", ON = "morphe_visual_editor_enabled";
const run = (...a) => cp.execFileSync("adb", ["-s", serial, ...a], { maxBuffer: 1 << 28 }), sh = cmd => run("shell", cmd).toString();
const sleep = ms => new Promise(r => setTimeout(r, ms));
const until = async (what, f, s = 20) => { for (const end = Date.now() + s * 1000; Date.now() < end; await sleep(300)) { const v = await f(); if (v) return v; } throw new Error(what); };
const tap = (x, y) => sh(`input tap ${Math.round(x)} ${Math.round(y)}`);
// the line Morphe's file has for a setting; "" for one at its default, which Morphe leaves out; kept: as it was before the test
const line = (key, file = PREFS) => sh(`cat ${file}`).split("\n").find(l => l.includes(`name="${key}"`))?.trim() || "";
const kept = key => line(key, KEEP);
const isOn = () => /value="true"/.test(line(ON));

// the parts Android has on the screen whose description holds a text, with their places
const parts = text => (sh("uiautomator dump /sdcard/saved-js.xml >/dev/null 2>&1; cat /sdcard/saved-js.xml; rm -f /sdcard/saved-js.xml").match(/<node [^>]*>/g) || []).filter(n => n.includes(text))
  .map(node => { const [l, t, r, b] = /bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"/.exec(node).slice(1).map(Number); return { l, t, r, b, y: (t + b) / 2, node }; });
// The row in Morphe's own list: its title and its switch, null while it is not on the screen.
function row() {
  const title = parts('text="Visual settings editor"')[0];
  if (!title) return null;
  const sw = parts('resource-id="android:id/switch_widget"').sort((a, b) => Math.abs(a.y - title.y) - Math.abs(b.y - title.y))[0];
  return { title, sw };
}
// The middle of the words themselves: the title's box also holds its room above and below, so the box says nothing.
function wordsY({ l, t, r, b }) {
  const raw = run("exec-out", "screencap"), w = raw.readUInt32LE(0), head = raw.length - w * raw.readUInt32LE(4) * 4, px = (x, y) => raw[head + (y * w + x) * 4 + 1];
  const back = px(l, t), rows = [];
  for (let y = t; y < b; y++) for (let x = l; x < r; x++) if (Math.abs(px(x, y) - back) > 90) { rows.push(y); break; }
  return (rows[0] + rows.at(-1) + 1) / 2;
}

let ed;
const ok = s => console.log("ok    " + s);
// The editor is there once Android shows it and it has grown in: its page is drawn a moment before, small and unseen, and a
// tap then lands beside the button, or on Morphe's list underneath.
const editor = what => until(what, async () => {
  ed ||= await connect(serial).catch(() => null);
  if (!ed || !await ed.ev(`!!document.querySelector("#pickGrid > *") && getComputedStyle(app).opacity === "1" && !app.getAnimations().length`).catch(() => false)) return false;
  const web = parts('class="android.webkit.WebView"')[0];
  return web && (corner = [web.l, web.t, await ed.ev("devicePixelRatio")]);
});
let corner;
// a finger on the first part of the page that sel names, fit(part) in the page takes and a finger can reach, once it stands still
async function press(sel, fit = "e => true") {
  let last;
  const p = await until("nothing to tap: " + sel, async () => {
    const now = await ed.ev(`(() => { for (const e of document.querySelectorAll(${JSON.stringify(sel)})) { const r = e.getBoundingClientRect(), x = r.left + r.width / 2, y = r.top + r.height / 2; if (r.width && (${fit})(e) && y > 0 && y < innerHeight - 40 && e.contains(document.elementFromPoint(x, y))) return [x, y, e.dataset.sw || ""]; }
      const below = [...document.querySelectorAll(${JSON.stringify(sel)})].find(e => e.closest("#list") && (${fit})(e)); // (further down the list: scrolled to, clear of the lower edge)
      if (below) { below.style.scrollMarginBottom = "80px"; below.scrollIntoView({ block: "end" }); } return null; })()`);
    const still = now && String(now) === last; last = String(now); return still && now;
  });
  tap(corner[0] + p[0] * corner[2], corner[1] + p[1] * corner[2]);
  return p[2];
}
const settings = () => sh(`am start -W -a android.intent.action.MAIN -d morphe_settings_intent -n ${PKG}/com.google.android.gms.common.api.GoogleApiActivity`);
const restart = async () => {
  ed?.close(); ed = null; sh(`am force-stop ${PKG}`);
  sh(`am start -W -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -p ${PKG}`); await until("YouTube did not start", () => sh(`pidof ${PKG} || true`).trim()); await sleep(3000); settings();
};
const disable = async () => { await press("[data-editor-off]"); await press("[data-dlg-ok]"); ed.close(); ed = null; await until("Disable did not switch the editor off", () => !isOn(), 5); };

(async () => {
  run("root"); run("wait-for-device");
  const since = sh("date '+%m-%d %H:%M:%S.000'").trim();
  sh(`am force-stop ${PKG}; cp ${PREFS} ${KEEP}`);
  const wasOn = isOn();
  try {
    await restart();
    if (wasOn) { await editor("Morphe's settings opened without the editor, which is switched on"); ok("Morphe's settings open in the editor"); await disable(); ok("Disable leads back to Morphe's own list"); }

    const r = await until("the row Visual settings editor is missing from Morphe's list", row, 15);
    if (!r.sw) throw new Error("the row has no switch");
    if (r.sw.node.includes('checked="true"')) throw new Error("the row's switch is on while the editor is off");
    // 5 dp: the words of a right row stand 2.3 low, for the tail of the g; those of 0.1.48, which were wrong, 11.4
    await sleep(800); // (the list comes in with a motion: the words are measured on a still picture)
    const now = row(), off = (wordsY(now.title) - now.sw.y) / (sh("wm density").match(/\d+/g).at(-1) / 160);
    if (!(Math.abs(off) <= 5)) throw new Error(`the row's title sits ${Math.abs(off).toFixed(1)} dp ${off > 0 ? "below" : "above"} the middle of its switch`);
    ok(`the row is in Morphe's list, its title centered beside its switch (${off.toFixed(1)} dp off)`);
    tap(now.title.l + 40, now.title.y); await editor("a tap on the row did not open the editor");
    await until("the row did not switch the editor on", isOn, 5); ok("a tap on the row opens the editor");

    const feed = () => press("#pickGrid [data-group=g_feed]");
    await feed();
    // (a setting Morphe asks about is saved only once its card is left and the question answered: not one of those)
    const shownBefore = JSON.parse(await ed.ev("JSON.stringify(state)"));
    const own = await press("#list [data-sw]", "e => { const k = e.dataset.sw; return !PREF[k]?.dialog && parentsOk(k); }"), key = await ed.ev(`ext.morpheKey("${own}")`), before = kept(key), value = () => ed.ev(`String(state["${own}"])`), was = String(shownBefore[own]);
    await until(`${key} was switched, but Morphe's file did not change`, () => line(key) !== before, 5);
    await sleep(1000); const changed = line(key), shown = await value();
    if (shown === was) throw new Error(`${key} is saved, and the editor's switch went back to ${was}`);
    ok(`a tap on ${key} is saved: ${before || "(default)"} -> ${changed || "(default)"}`);
    await restart(); await editor("the editor did not open by itself after a restart");
    if (line(key) !== changed) throw new Error(`${key} did not survive a restart: ${line(key) || "(default)"}`);
    if (await value() !== shown) throw new Error(`${key} is ${await value()} in the editor after a restart, and was ${shown}`);
    ok(`after YouTube started again the editor still shows it ${shown}`);
    await feed(); await press(`#list [data-sw="${own}"]`);
    await until(`${key} was switched back, but Morphe's file did not follow`, () => line(key) === before, 5); await sleep(1000);
    if (await value() !== was) throw new Error(`${key} is saved, and the editor's switch went back to ${shown}`); ok("a second tap puts it back");
    if (!wasOn) { await press("#btnBack"); await disable(); }

    // what the editor itself reported on the way: it never throws, it logs and lets Morphe's own list go on
    const faults = sh(`logcat -d -T '${since}' '*:E'`).split("\n").filter(l => /visual editor/i.test(l));
    if (faults.length) throw new Error("the editor logged errors:\n" + faults.slice(0, 5).join("\n"));
    ok("the editor logged no errors");
  } catch (e) {
    const shot = path.join(os.tmpdir(), "saved-js.png"); fs.writeFileSync(shot, run("exec-out", "screencap", "-p"));
    console.log(`FAILED ${e.message}\n       the screen at that moment: ${shot}`);
    const faults = sh(`logcat -d -T '${since}' '*:E'`).split("\n").filter(l => /visual editor/i.test(l)); if (faults.length) console.log("       logged: " + faults.slice(0, 5).join("\n               "));
    process.exitCode = 1;
    sh(`am force-stop ${PKG}; cat ${KEEP} > ${PREFS}; rm -f ${PREFS}.bak`);
  }
  sh(`rm -f ${KEEP}`); ed?.close();
})().catch(e => { console.log("FAILED " + e.message); process.exit(1); });
