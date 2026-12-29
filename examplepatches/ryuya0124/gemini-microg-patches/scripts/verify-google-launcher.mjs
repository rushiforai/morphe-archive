// Check APKs built with the Google icon visibility setting (Gemini haptic feedback setting).
import assert from "node:assert/strict";
import { execFileSync } from "node:child_process";

const google = "com.google.android.googlequicksearchbox";
const search = google + ".SearchActivity";
const alias = "app.geminipatch.extension.GoogleLauncher";
const [mode, ...files] = process.argv.slice(2);
assert.ok(["original", "clone"].includes(mode) && files.length,
  "Usage: node scripts/verify-google-launcher.mjs original|clone APK...");
const clone = mode === "clone";

for (const file of files) {
  const xml = execFileSync(process.env.AAPT2 || "aapt2",
    ["dump", "xmltree", "--file", "AndroidManifest.xml", file],
    { encoding: "utf8", maxBuffer: 32 << 20, stdio: ["ignore", "pipe", "ignore"] });
  assert.equal(xml.match(/A: package="([^"]+)"/)?.[1], google + (clone ? ".morphe" : ""), file);
  const launchers = [];
  const info = [];
  for (const component of xml.split(/^\s*E: (?=activity(?:-alias)? )/m).slice(1)) {
    const attrs = component.split(/^\s*E: /m, 1)[0];
    const name = attrs.match(/android:name\(.*?\)="([^"]+)"/)?.[1];
    for (const filter of component.split(/^\s*E: intent-filter /m).slice(1)) {
      if (!filter.includes('"android.intent.action.MAIN"')) continue;
      if (filter.includes('"android.intent.category.INFO"')) info.push(name);
      if (!filter.includes('"android.intent.category.LAUNCHER"')) continue;
      const disabled = /android:enabled\(.*?\)=false/.test(attrs);
      if (disabled && name !== alias) continue; // e.g. Google's disabled Robin entry point
      assert.match(attrs, /android:exported\(.*?\)=true/, file);
      assert.ok(attrs.includes('"com.google.android.apps.search.googleapp.activity.GoogleAppActivity"'), file);
      if (name === alias) assert.ok(disabled, file + " must respect the clone visibility switch");
      if (!disabled || clone) launchers.push(name);
    }
  }
  assert.ok(info.includes(search), file + " lost the Manager entry");
  assert.deepEqual(launchers, [clone ? alias : search], file + " launcher");
  console.log(mode, file, "OK");
}
