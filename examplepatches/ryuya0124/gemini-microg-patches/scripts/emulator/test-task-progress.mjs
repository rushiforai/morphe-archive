// Open a populated Task conversation on an English test AVD first. Do not submit anything.
import assert from "node:assert/strict";
import { clone, makeADB, pause } from "./support.mjs";

const [serial, avd, sdk] = process.argv.slice(2);
assert.ok(serial && avd && sdk, "Usage: node test-task-progress.mjs emulator-PORT AVD_NAME SDK");
const adb = makeADB({ serial, adb: process.env.ADB || "adb" }, avd, sdk);
function screen() {
  const dump = adb("exec-out", "uiautomator", "dump", "/dev/tty");
  assert.equal(dump.status, 0, "UI dump failed");
  return Array.from(dump.stdout.matchAll(/<node\b[^>]*>/g), ([tag]) =>
    Object.fromEntries(Array.from(tag.matchAll(/([\w-]+)="([^"]*)"/g), ([, k, v]) => [k, v]))
  ).filter(n => n.package === clone && n.bounds !== "[0,0][0,0]");
}
function rect(n) {
  const bounds = n.bounds.match(/^\[(\d+),(\d+)\]\[(\d+),(\d+)\]$/);
  assert.ok(bounds, "Unexpected task bounds");
  return bounds.slice(1).map(Number);
}
const actions = screen().filter(n => n["content-desc"] === "Task Progress" && n.enabled === "true");
assert.equal(actions.length, 1, "Open a Task with recorded steps in English");
const [x, y, right, bottom] = rect(actions[0]);
assert.ok(right > x && bottom > y);
assert.equal(adb("shell", "input", "tap", String((x + right) >> 1), String((y + bottom) >> 1)).status, 0);
for (let attempt = 0; attempt < 3; attempt++) {
  await pause(350);
  const nodes = screen();
  const heading = nodes.find(n => n.text === "Progress");
  if (!heading || !nodes.some(n => n["content-desc"] === "Close")) continue;
  const edge = rect(heading)[3];
  const rows = nodes.filter(n => n.class === "android.widget.TextView" && n.text.trim() &&
    rect(n)[1] >= edge && rect(n)[3] > rect(n)[1]);
  if (!rows.length) continue;
  // Keep all labels and conversation content in memory only. Leave the sheet open for visual checks.
  console.log("PASS: Task Progress has visible content below its heading.");
  process.exit(0);
}
assert.fail("Task Progress was missing or contained only the heading");
