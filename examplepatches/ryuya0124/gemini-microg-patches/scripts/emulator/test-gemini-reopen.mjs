import assert from "node:assert/strict";
import { args, bard, clone, makeADB, opened, pause } from "./support.mjs";

const { serial, avd, sdk } = args(["serial", "avd", "sdk"]);
const adb = makeADB({ serial, adb: process.env.ADB || "adb" }, avd, sdk);
function shell(...cmd) {
  const result = adb("shell", ...cmd);
  assert.equal(result.status, 0, cmd[0] + " failed");
  return result.stdout;
}
const component = shell("cmd", "package", "resolve-activity", "--brief",
  "-a", "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER", bard).trim().split("\n").at(-1);
assert.ok(component.startsWith(bard + "/"));
const host = clone + "/com.google.android.apps.search.assistant.surfaces.voice.robin.main.MainActivity";

async function foreground() {
  for (let attempt = 0; attempt < 40; attempt++) {
    const line = shell("dumpsys", "activity", "activities").split("\n")
      .find(row => /(?:topResumedActivity|mResumedActivity)/.test(row) && row.includes(host));
    const task = line?.match(/ t(\d+)\b/);
    if (task) return task[1];
    await pause(250);
  }
  assert.fail("Gemini conversation activity did not resume");
}

for (const pkg of [bard, clone]) shell("am", "force-stop", pkg);
let firstTask;
let duplicates = 0;
for (let i = 0; i < 4; i++) {
  shell("input", "keyevent", "HOME");
  await pause(850);
  assert.ok(!shell("dumpsys", "activity", "activities").split("\n")
    .some(row => /(?:topResumedActivity|mResumedActivity)/.test(row) && row.includes(host)), "HOME failed");
  assert.ok(opened(adb("shell", "am", "start", "-W", "-a", "android.intent.action.MAIN",
    "-c", "android.intent.category.LAUNCHER", "-f", "0x10200000", "-n", component)));
  await pause(1500);
  const task = await foreground();
  firstTask ??= task;
  assert.equal(task, firstTask, "Reopening created a new conversation task");
  const recents = shell("dumpsys", "activity", "recents").split(/\* Recent #\d+:/).slice(1);
  const visible = recents.filter(record => {
    const flags = record.match(/intent=\{[^\n]*flg=(0x[\da-f]+)/i);
    return flags && !(Number(flags[1]) & 0x00800000); // FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
  });
  assert.ok(visible.some(record => record.split("\n")[0].includes("#" + task + " ") &&
    record.includes(host)), "Conversation missing from Recents");
  const extra = visible.filter(record => record.split("\n")[0].includes(component)).length;
  console.log(serial, i ? "reopen " + i : "cold", "host task", task, "extra launchers", extra);
  duplicates += extra;
}
assert.equal(duplicates, 0, "Empty launcher task in Recents");
