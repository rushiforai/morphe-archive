# AGENTS.md

Guidelines for AI coding agents working in `rimixyz/morphe-patches`.

## Repository Overview

- Personal collection of Android app & game patches for use with [Morphe](https://morphe.software), written in Kotlin (patches) and Java (extensions).
- **Branches:** develop and test changes on `dev` (pre-releases), then promote to `main` (stable releases) only after verifying on a real device.
- **Verification before finishing code changes:**
  - `./gradlew :patches:buildAndroid :patches:test --no-daemon`
  - `node --test .github/scripts/release-notes-generator.test.mjs` (when touching release tooling)
  - `python3 -m unittest discover -s .github/scripts -p "test_*.py" -v` (when touching README/PATCHES tooling)
- **Generated files:** Do **not** manually edit `CHANGELOG.md`, `PATCHES.md`, `patches-list.json`, `patches-bundle.json`, or `gradle.properties` in feature/fix PRs — `semantic-release` regenerates them automatically on release.
- **Git & merge safety:** Never force-push over `semantic-release` commits or tags. When merging `dev` → `main`, resolve any conflicts on generated files (`CHANGELOG.md`, `PATCHES.md`, `README.md`, `patches-list.json`, `patches-bundle.json`, `gradle.properties`) by keeping `main`'s versions so CI regenerates them cleanly.

---

## OpSec, Privacy & Hygiene (Strict)

**Nothing personal, identifying, sensitive, or proprietary may ever leak** into code, comments, KDoc, commit messages, git metadata, PRs, issues, `README.md`, or `PATCHES.md`:

- **Zero PII & location leaks:** never include real names, personal email addresses (always use the GitHub noreply address in git config), usernames/handles other than `rimixyz`, phone numbers, IP addresses, location/country/timezone references or badges, or non-English text in tracked files or commits.
- **Zero machine & device leaks:** never commit or mention local filesystem paths (`C:\Users\...`, `/home/...`, `/Users/...`), hostnames, SSH host aliases, personal phone/device models, ADB serial numbers, or raw logcat dumps.
- **Zero secrets & credentials:** never commit signing keys (`morphe-signing.key`, `*.jks`, `*.keystore`, `*.p12`, `*.pem`), GitHub PATs/tokens, API keys, `.env` files, or `local.properties`.
- **Zero APKs & vendor content dumps:** never commit APKs/XAPKs/APKMs, `.dex`/`.so`/ELF binaries, `resources.arsc`, `jadx`/smali dumps, or large copied blocks of proprietary app bytecode/assets — commit only minimal patch code, fingerprints, and clean Java extensions.
- **Zero scratch & AI residue:** never commit scratch folders, temp outputs, `.claude/`/`.cursor/`/`.gemini/` configs, "AI-crafted"/"AI-generated" copy, or AI `Co-Authored-By:` trailers in README, patch descriptions, comments, or commits.
- **Always review before committing:** inspect `git status` and `git diff --staged` before every commit and push to verify no sensitive data, untracked artifacts, or unintended changes are included.

---

## README, `PATCHES.md` & Osaka Theme

- Documentation is **English-only** (`README.md` + `PATCHES.md`).
- **App maintenance tiers** live in `.github/apps-metadata.json`:
  - Package names listed under `"maintained"` appear in **⭐ Actively Maintained** in `README.md`.
  - Every other app automatically appears in **📦 One-off / As-is** (with no extra config required when adding a new app).
  - App icons are fetched from `https://publicmetadata.co.uk/<packageName>`; add an entry under `"iconOverrides"` only if an app lacks a Play Store icon.
- **Regenerating `README.md` & `PATCHES.md` locally:**
  ```bash
  python3 .github/scripts/generate_patches_readme.py rimixyz/morphe-patches main patches-list.json README.md PATCHES.md
  ```
- **Osaka banner theme:** `.github/assets/banner-dark.svg` and `.github/assets/banner-light.svg` are generated from `.github/assets/osaka-banner.png`. To swap the mascot artwork, replace `osaka-banner.png` with any transparent PNG and run:
  ```bash
  python3 .github/scripts/generate_banner.py
  ```
- Follow `NOTICE` Section 7c in branding: inside Morphe Manager the bundle name is **`RimiPatches`** (`patches/build.gradle.kts`), and in the README banner it is **`rimixyz's patches`** (*for use with Morphe*) — never brand it as an official Morphe product.

---

## Patch Conventions & New App Checklist

- **Isolate app changes:** when adding or updating patches for an app, never silently modify unrelated apps' patches, fingerprints, or compatibility entries — avoid unverified regressions in other apps.
- **Shared utilities:** always declare app targets in `patches/src/main/kotlin/app/rimixyz/patches/shared/Constants.kt` (`COMPATIBILITY_*`) and reuse the shared helpers (`TargetGuard.kt` / `verifyTarget`, `ManifestUtils.kt`, `PatchUtils.kt`) instead of duplicating boilerplate.
- **User-facing names & descriptions** (shown directly in Morphe Manager and `PATCHES.md`):
  - Use **English**, sentence case, and imperative verbs for patch names (`Unlock premium`, `Unlock Pro`, `Disable ads`, `Disable ads and tracking`, `Disable analytics and tracking`, `Disable PairIP license check`, `Hide <UI element>`). Never put internal SDK names in patch names.
  - Keep descriptions user-focused and concise (1–2 short sentences, ideally ≤ 140 characters). Put SDK/class/reverse-engineering details in Kotlin KDoc comments, not user-facing descriptions.
  - Do not repeat the app name inside the description, and never mention personal device models in known issues.
  - End descriptions with a period, use the Oxford comma (`A, B, and C`), keep `advertising ID` lowercase and `Pro` capitalized, and explicitly note `Experimental:` patches or mutually exclusive patches.
- **Bundle integrity:** `PatchBundleIntegrityTest.kt` validates the compiled patch bundle — always run `./gradlew :patches:buildAndroid :patches:test --no-daemon` before finishing.
- **Checklist when adding a new app:**
  1. Add `COMPATIBILITY_*` in `Constants.kt` and the app's patches under `patches/src/main/kotlin/app/rimixyz/patches/<app>/`.
  2. Register the canonical app name, scope, and emoji in `.github/scripts/release-notes-generator.mjs` (`APP_REGISTRY`) and in the registry table below.
  3. *(Optional)* Add its `packageName` to `"maintained"` in `.github/apps-metadata.json` only if it should appear under **⭐ Actively Maintained** (otherwise it defaults to **📦 One-off / As-is**).
  4. Verify Gradle build/tests (`./gradlew :patches:buildAndroid :patches:test --no-daemon`) and script tests (`node --test`, `python3 -m unittest`).
  5. Commit all patches for the app as a **single unified commit** on `dev` using `feat(<scope>): v<ver> — <Summary>`, test on a real device, then promote to `main`.

---

## Release & Changelog Standard

All releases — **GitHub Releases**, **`CHANGELOG.md`**, and **`patches-bundle.json`** (shown in Morphe Manager) — **must** follow one strict, uniform format generated by `.github/scripts/release-notes-generator.mjs` (configured in `.releaserc`).

### Template

```markdown
# 🚀 vX.Y.Z (YYYY-MM-DD)

## ✨ New Features

- 🎙️ **Easy Voice Recorder** `v3.1.0` — Unlock Pro
- 🏈 **Retro Bowl** `v1.6.54` — Unlock Full Version & Free Coaching Credits

## 🎯 Updated App Support

- ⚽ **New Star Soccer** `v4.34` → `v4.35` — Verified & updated all 11 patches

## 🔧 Improvements

- 💊 **MyTherapy** — Unified privacy/tracking patches
- 🛠️ **Repository** — Standardized shared patch utilities

## 🐛 Bug Fixes

- 💊 **MyTherapy** — Fixed local backup restore validation & legacy database auto-migration

---

🔗 **Full Changelog:** [`vPREV...vX.Y.Z`](https://github.com/rimixyz/morphe-patches/compare/vPREV...vX.Y.Z)
```

### Mandatory Formatting Rules

1. **Language:** Always **English** — write all release-triggering commits and GitHub Release bodies in English.
2. **Header:** `# 🚀 vX.Y.Z (YYYY-MM-DD)` (exact UTC date in parentheses — required by Morphe Manager's `ChangelogParser` to display full version history).
3. **Sections (canonical order; omit empty sections):**
   1. `## ✨ New Features` — New app support or brand-new patches (`feat`).
   2. `## 🎯 Updated App Support` — Target version bumps for existing apps (`bump`).
   3. `## 🔧 Improvements` — Patch consolidations, default changes, refactors affecting behavior, tooling (`perf`).
   4. `## 🐛 Bug Fixes` — User-facing fixes for already-released patches (`fix`).
4. **Bullets:**
   - Format: `- <emoji> **<Canonical App Name>** \`vX.Y.Z\` — <Concise description>`
   - Version pills:
     - Numeric versions always use a `v` prefix inside backticks: `` `v3.1.0` ``, `` `v4.35` ``.
     - Version bumps use an arrow between pills: `` `v4.34` → `v4.35` ``.
     - Non-numeric target strings keep their exact tag: `` `RELEASE-7.50.06.2599-10091027` ``.
     - Omit the version pill for improvements/fixes that don't change the supported version.
   - Description after ` — `:
     - Always start with a **capital letter**.
     - **No trailing periods.**
     - Use `&` before the final item in compact feature lists (`Unlock premium, hide trial banner & disable PairIP license check`).
     - Group multiple patches for the same app into one scannable bullet instead of repeating one bullet per commit.
     - **No raw commit hashes** on bullets and **no internal `dev`-iteration bugfix noise** for a brand-new app introduced in the same stable release.
   - Sort bullets alphabetically by app name within each section, with `🛠️ **Repository**` last.
5. **Footer:**
   - Blank line, `---`, blank line, then:
     `🔗 **Full Changelog:** [\`vPREV...vCURR\`](https://github.com/rimixyz/morphe-patches/compare/vPREV...vCURR)`
   - Always use Unix LF (`\n`) line endings.
6. **Never leave a release empty:** Every release must have at least one section and bullet accurately describing what shipped.

---

## Commit Message Conventions (for Automatic Release Notes)

`.github/scripts/release-notes-generator.mjs` reads Conventional Commits directly to build `CHANGELOG.md`, `patches-bundle.json`, and GitHub Release notes. Write release-triggering commits using this exact pattern:

| Release Section | Commit Pattern | Example |
|---|---|---|
| `✨ New Features` | `feat(<scope>): v<ver> — <Summary>` | `feat(retro-bowl): v1.6.54 — Unlock Full Version & Free Coaching Credits` |
| `🎯 Updated App Support` | `bump(<scope>): v<old> -> v<new> — <Summary>` | `bump(new-star-soccer): v4.34 -> v4.35 — Verified & updated all 11 patches` |
| `🔧 Improvements` | `perf(<scope>): <Summary>` | `perf(mytherapy): Unified privacy/tracking patches` |
| `🐛 Bug Fixes` | `fix(<scope>): <Summary>` | `fix(mytherapy): Fixed local backup restore validation` |
| *(Hidden from notes)* | `chore:`, `docs:`, `refactor:`, `test:`, `ci:` | `docs: update README badges` |

- Always write release-triggering commit subjects (`feat`, `bump`, `perf`, `fix`) in **English**.
- **Unify multiple commits into one:** `.github/scripts/release-notes-generator.mjs` emits one bullet per commit, so **never** push multiple release-triggering commits (`feat`, `bump`, `perf`, `fix`) for the same app in the same push/PR/release. Always squash or amend them into a **single unified commit** with one combined summary (e.g. `feat(<scope>): v<ver> — Unlock VIP, remove ads & free gems`) instead of posting separate commits that produce duplicate bullets for the same app.
- When iterating on a brand-new app on `dev` before promoting to `main`, squash or keep follow-up tweaks clean so internal dev-branch iterations don't pollute the stable release notes.
- If a release note on GitHub is ever edited manually afterward, keep it 100% aligned with the template above.

---

## Canonical App Name & Emoji Registry

Always use the exact canonical name, scope, and emoji below. **When adding support for a new app**, register it in both `.github/scripts/release-notes-generator.mjs` (`APP_REGISTRY`) and this table.

| Emoji | Canonical Name | Scope |
| :---: | --- | --- |
| 📦 | 17TRACK | `17track` |
| 🔋 | AmpereFlow | `ampereflow` |
| 📱 | Action Notch | `action-notch` |
| 👆 | Auto Clicker | `auto-clicker` |
| 🕹️ | Auto Clicker (for Games) | `auto-clicker-for-games` |
| 🧹 | CleanX | `cleanx` |
| 📓 | Daylio | `daylio` |
| 🎙️ | Easy Voice Recorder | `easy-voice-recorder` |
| ✅ | HabitNow | `habitnow` |
| ⚖️ | Libra Weight Manager | `libra` |
| 🍭 | Lollipop Screen Recorder | `lollipop-screen-recorder` |
| 💊 | MyTherapy | `mytherapy` |
| ⚽ | New Star Soccer | `new-star-soccer` |
| 🔔 | Notisave | `notisave` |
| 🩸 | Period Calendar | `period-calendar` |
| 🏠 | POCO Launcher | `poco-launcher` |
| 📚 | Readest | `readest` |
| 💬 | Recover Deleted Messages | `recover-deleted-messages` |
| 🏈 | Retro Bowl | `retro-bowl` |
| 🌙 | Sleep Cycle | `sleep-cycle` |
| 🏹 | The Catapult 2 | `the-catapult-2` |
| 🏹 | The Catapult | `the-catapult` |
| 💑 | The Couple (Days in Love) | `the-couple` |
| 🗓️ | The Day Before | `the-day-before` |
| 🏝️ | TheNotch | `thenotch` |
| 📥 | TDM | `tdm` |
| ⬇️ | Video Downloader | `video-downloader` |
| 🤼 | Wrestling Revolution | `wrestling-revolution` |
| 🎥 | XRecorder | `xrecorder` |
| 🎮 | YourLife Simulator | `yourlife-simulator` |
| 🌐 | Universal | `universal` |
| 🛠️ | Repository | `repo` |
