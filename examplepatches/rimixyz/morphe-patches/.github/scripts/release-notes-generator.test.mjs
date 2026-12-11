import assert from "node:assert/strict";
import test from "node:test";
import {
  formatVersionPill,
  generateNotes,
  normalizeRepositoryUrl,
} from "./release-notes-generator.mjs";

const BASE_CONTEXT = {
  options: {
    repositoryUrl: "https://github.com/rimixyz/morphe-patches.git",
  },
  lastRelease: {
    version: "1.12.0",
    gitTag: "v1.12.0",
  },
  nextRelease: {
    version: "1.13.0",
    gitTag: "v1.13.0",
  },
};

test("generates standardized multi-section release notes from scoped commits", async () => {
  const notes = await generateNotes(
    { now: "2026-12-10T12:00:00Z" },
    {
      ...BASE_CONTEXT,
      commits: [
        { subject: "feat(retro-bowl): v1.6.54 — Unlock Full Version & Free Coaching Credits" },
        { subject: "feat(easy-voice-recorder): 3.1.0 - Unlock Pro." },
        { subject: "bump(new-star-soccer): v4.34 -> v4.35 — Verified & updated all 11 patches" },
        { subject: "perf(repo): Standardized shared patch utilities" },
        { subject: "perf(mytherapy): unified privacy/tracking patches" },
        { subject: "fix(mytherapy): fixed local backup restore validation" },
        { subject: "chore: Release v1.13.0-dev.1 [skip ci]" },
        { subject: "docs: update README" },
      ],
    }
  );

  assert.equal(
    notes,
    [
      "# 🚀 v1.13.0 (2026-12-10)",
      "",
      "## ✨ New Features",
      "",
      "- 🎙️ **Easy Voice Recorder** `v3.1.0` — Unlock Pro",
      "- 🏈 **Retro Bowl** `v1.6.54` — Unlock Full Version & Free Coaching Credits",
      "",
      "## 🎯 Updated App Support",
      "",
      "- ⚽ **New Star Soccer** `v4.34` → `v4.35` — Verified & updated all 11 patches",
      "",
      "## 🔧 Improvements",
      "",
      "- 💊 **MyTherapy** — Unified privacy/tracking patches",
      "- 🛠️ **Repository** — Standardized shared patch utilities",
      "",
      "## 🐛 Bug Fixes",
      "",
      "- 💊 **MyTherapy** — Fixed local backup restore validation",
      "",
      "---",
      "",
      "🔗 **Full Changelog:** [`v1.12.0...v1.13.0`](https://github.com/rimixyz/morphe-patches/compare/v1.12.0...v1.13.0)",
    ].join("\n")
  );
});

test("handles non-numeric version tags like POCO Launcher RELEASE strings", async () => {
  const notes = await generateNotes(
    { now: "2026-12-10T00:00:00Z" },
    {
      ...BASE_CONTEXT,
      commits: [
        {
          subject:
            "feat(poco-launcher): RELEASE-7.50.06.2599-10091027 — Enable rootless non-Xiaomi Android 14+ compatibility",
        },
      ],
    }
  );

  assert.match(
    notes,
    /- 🏠 \*\*POCO Launcher\*\* `RELEASE-7\.50\.06\.2599-10091027` — Enable rootless non-Xiaomi Android 14\+ compatibility/
  );
});

test("handles unscoped commits mentioning known apps and versions", async () => {
  const notes = await generateNotes(
    { now: "2026-12-10T00:00:00Z" },
    {
      ...BASE_CONTEXT,
      commits: [
        { subject: "feat: add Daylio support with unlock premium for 1.72.0" },
        { subject: "feat: add Auto Clicker (for Games) 1.4.9 support with remove ads" },
      ],
    }
  );

  assert.match(notes, /- 🕹️ \*\*Auto Clicker \(for Games\)\*\* `v1\.4\.9` — Remove ads/);
  assert.match(notes, /- 📓 \*\*Daylio\*\* `v1\.72\.0` — Unlock premium/);
});

test("handles initial release without lastRelease.gitTag and fallback maintenance release", async () => {
  const notes = await generateNotes(
    { now: "2026-11-16T00:00:00Z" },
    {
      options: { repositoryUrl: "git@github.com:rimixyz/morphe-patches.git" },
      lastRelease: {},
      nextRelease: { version: "1.0.0", gitTag: "v1.0.0" },
      commits: [{ subject: "build(Needs bump): trigger patch release" }],
    }
  );

  assert.equal(
    notes,
    [
      "# 🚀 v1.0.0 (2026-11-16)",
      "",
      "## 🔧 Improvements",
      "",
      "- 🛠️ **Repository** — Maintenance release & dependency updates",
      "",
      "---",
      "",
      "🎉 **Initial Release:** [`v1.0.0`](https://github.com/rimixyz/morphe-patches/commits/v1.0.0)",
    ].join("\n")
  );
});

test("generated version headers match Morphe Manager ChangelogParser regex", async () => {
  const morpheHeadingRe =
    /^#{1,3}\s+(?:\S+\s+)?(?:\[([^\]]+)\]\([^)]*\)|([^\s[(]+))\s+\((\d{4}-\d{2}-\d{2})\)/i;

  const stable = await generateNotes(
    { now: "2026-12-10T00:00:00Z" },
    {
      ...BASE_CONTEXT,
      commits: [{ subject: "feat(daylio): v1.72.0 — Unlock premium" }],
    }
  );
  const prerelease = await generateNotes(
    { now: "2026-12-10T00:00:00Z" },
    {
      ...BASE_CONTEXT,
      nextRelease: { version: "1.14.0-dev.1", gitTag: "v1.14.0-dev.1" },
      commits: [{ subject: "feat(daylio): v1.72.0 — Unlock premium" }],
    }
  );

  const stableMatch = stable.split("\n")[0].match(morpheHeadingRe);
  assert.ok(stableMatch);
  assert.equal(stableMatch[1] || stableMatch[2], "v1.13.0");
  assert.equal(stableMatch[3], "2026-12-10");

  const preMatch = prerelease.split("\n")[0].match(morpheHeadingRe);
  assert.ok(preMatch);
  assert.equal(preMatch[1] || preMatch[2], "v1.14.0-dev.1");
  assert.equal(preMatch[3], "2026-12-10");
});

test("normalizes repository URLs and version pills", () => {
  assert.equal(
    normalizeRepositoryUrl("https://x-access-token:secret@github.com/rimixyz/morphe-patches.git"),
    "https://github.com/rimixyz/morphe-patches"
  );
  assert.equal(
    normalizeRepositoryUrl("git+https://github.com/rimixyz/morphe-patches.git"),
    "https://github.com/rimixyz/morphe-patches"
  );
  assert.equal(formatVersionPill("4.35"), "`v4.35`");
  assert.equal(formatVersionPill("v4.35"), "`v4.35`");
  assert.equal(
    formatVersionPill("RELEASE-7.50.06.2599-10091027"),
    "`RELEASE-7.50.06.2599-10091027`"
  );
});
