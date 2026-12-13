// Run on an English test AVD with Gemini settings open and both launcher icons visible.
import assert from "node:assert/strict";
import { execFileSync } from "node:child_process";

const serial = process.argv[2];
assert.match(serial ?? "", /^emulator-[0-9]+$/, "Specify an emulator serial");
const adb = (...args) => execFileSync("adb", ["-s", serial, ...args], {encoding: "utf8", timeout: 15000});
assert.equal(adb("shell", "getprop", "ro.kernel.qemu").trim(), "1");
const google = "com.google.android.googlequicksearchbox.morphe";
const gemini = "com.google.android.apps.bard.morphe";
const alias = google + "/app.geminipatch.extension.GoogleLauncher";
const icons = pkg => adb("shell", "cmd", "package", "query-activities", "--brief",
  "-a", "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER", "-p", pkg);

function toggle() {
  const xml = adb("exec-out", "uiautomator", "dump", "/dev/tty");
  const nodes = Array.from(xml.matchAll(/<node\b([^>]+)>/g), ([, attrs]) =>
    Object.fromEntries(Array.from(attrs.matchAll(/([\w-]+)="([^"]*)"/g), ([, k, v]) => [k, v]))
  ).filter(n => n.package === google && n.enabled === "true" && n.bounds !== "[0,0][0,0]");
  const row = nodes.filter(n => n.text === "Hide Google (Morphe) icon");
  assert.equal(row.length, 1, "Open the main Gemini settings page in English");
  const bounds = node => node.bounds.match(/-?\d+/g).map(Number);
  const [, top, , bottom] = bounds(row[0]);
  const center = (top + bottom) / 2;
  const hits = nodes.filter(n => {
    if (n.checkable !== "true") return false;
    const [, y1, , y2] = bounds(n);
    return y1 <= center && center < y2;
  });
  assert.equal(hits.length, 1, "Expected one switch on the Google icon row");
  const [l, t, r, b] = bounds(hits[0]);
  return {
    hidden: hits[0].checked === "true",
    tap: () => adb("shell", "input", "tap", String(Math.floor((l + r) / 2)), String(Math.floor((t + b) / 2))),
  };
}

const start = toggle();
assert.equal(start.hidden, false, "Start with hiding switched off");
assert.ok(icons(google).includes(alias));
const launcher = icons(gemini);
assert.ok(launcher.includes(gemini + "/"));
try {
  start.tap();
  assert.equal(toggle().hidden, true);
  assert.ok(!icons(google).includes(alias));
  assert.equal(icons(gemini), launcher);
} finally {
  const current = toggle();
  if (current.hidden) current.tap();
}
assert.equal(toggle().hidden, false);
assert.ok(icons(google).includes(alias));
assert.equal(icons(gemini), launcher);
console.log("PASS Google icon visibility off/on/off and Gemini launcher unchanged");
