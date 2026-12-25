// Compare an unpatched APK with an Original build with empty custom names.
import { execFileSync } from "node:child_process";
import assert from "node:assert/strict";

const [original, patched] = process.argv.slice(2);
assert(original && patched, "Usage: node scripts/verify-original-labels.mjs ORIGINAL.apk PATCHED.apk");

function labels(apk) {
  const xml = execFileSync("aapt2", ["dump", "xmltree", "--file", "AndroidManifest.xml", apk], {
    encoding: "utf8", maxBuffer: 32 * 1024 * 1024, stdio: ["ignore", "pipe", "ignore"],
  });
  const result = new Map();
  for (const element of xml.split(/^[ \t]*E: /m)) {
    if (!/^(application|activity|activity-alias) /.test(element)) continue;
    const name = element.startsWith("application ") ? "app" : element.match(/android:name\(.*?\)="([^"]+)"/)?.[1];
    assert(name, "Missing component name");
    // Retain resource IDs and distinguish an inherited label from an explicit string.
    result.set(name, element.match(/android:label\(.*?\)=(.+)/)?.[1] ?? null);
  }
  assert(result.has("app") && result.size > 1, "No application or activities found");
  return result;
}

const before = labels(original);
const after = labels(patched);
for (const [key, value] of before) assert.equal(after.get(key), value, key);
const search = "com.google.android.googlequicksearchbox.SearchActivity";
if (before.has(search)) {
  assert.equal(after.get("app.geminipatch.extension.GoogleLauncher"), before.get(search), "Google launcher");
}
console.log("Matched " + before.size + " manifest entries");
