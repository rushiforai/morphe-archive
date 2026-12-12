# Notes for agents working on Leoo0x1 Patches

**Facts live in the code, not here.** Discord version: `AppTarget` in `DiscordPatches.kt`, `DISCORD_VERSION` in
`bootstrap.js` and the top of `README.md` (keep all three equal). Hashes, constants and string IDs: `HbcPrelude.kt`,
`HbcPrivacy.kt`. Module IDs: `bootstrap.js`, `scripts/hbc/port_check.py`. Never copy them into this file.

## Never reply on GitHub

Never comment, review, close, label or react on a pull request or issue unless the user asks in this conversation.
Writing a pull request's own title and description is fine.

## Changelog (`CHANGELOG.md`)

Morphe Manager parses it into cards, so every release uses exactly this shape (`scripts/release_notes.py --check`
and `scripts/build.py` enforce it):

```markdown
## [1.6.1](https://github.com/Leoo0x1/morphe-patches/compare/v1.6.0...v1.6.1) (2026-10-11)

### 🚀 Updated App Support

* **Discord:** Add support for `348.10 - Stable`

### ✨ New Features

* **Discord:** Add `Patch name` patch

### 🐛 Bug Fixes

* **Discord - Message tap gestures:** Fixed tapping your own message three times opening the editor instead of deleting it ([#12](https://github.com/Leoo0x1/morphe-patches/issues/12))

### 🔧 Improvements

* **Discord - Leoo0x1 settings:** Tons of UI changes across every settings page, including a theme gallery

### ⚡ Performance Improvements

* **Discord - Hidden Channels:** Do less work while turned off
```

- Newest first, UTC date, nothing above the first heading. Only these five sections, in this order, empty ones left out.
- Bullets: `**Discord:**` or `**Discord - <Morphe patch name>:**`, one line, sentence case, no full stop, ~5–22 words.
- Bug fixes start with `Fixed` and say what went wrong. Link an issue only if one exists.
- All UI polish goes in **one** 🔧 bullet naming 3–4 highlights. New abilities get ✨; removed options and privacy
  additions go in 🔧; startup/runtime speedups in ⚡ (each backed by a Hermes measurement).
- Never include install/update notes, checksums, test results, module IDs or "settings carry over".
- New feature → minor version; otherwise patch version.
- **Write from `git diff vX.Y.Z HEAD` against the last release, not from the PR.** Confirm every `Fixed` bullet with
  `git show vX.Y.Z:<file>`. Bugs introduced and fixed within the range (including port breakage) are not fixes.

## Releasing

1. Bump `version`, `releaseTag`, `releaseAsset` in `gradle.properties` and `const revision` in `bootstrap.js`.
2. Add the changelog entry.
3. `python3 scripts/build.py`, then `python3 scripts/build.py --metadata-only` (writes `patches-bundle.json`; its
   `description` is the changelog sections, never a sentence).
4. Update `README.md` if a feature or setting changed.

The tag workflow publishes the release. By hand:
`python3 scripts/release_notes.py X.Y.Z > /tmp/notes.md && gh release create vX.Y.Z patches/build/libs/patches-X.Y.Z.mpp --title X.Y.Z --notes-file /tmp/notes.md`.
The body is only the changelog entry. If you edit an entry, also `gh release edit vX.Y.Z --notes-file`.

## How the runtime gets in

Discord runs React Native Bridgeless; never load a second bundle. `scripts/build.py` compacts `bootstrap.js` (Terser,
no mangling) and proves it compiles to HBC98. At patch time `HbcPrelude.kt` fills `/*__FEATURES__*/` and injects the
script at the top of global function `#0`. `HbcPrivacy.kt`/`PrivacyPatches.kt` stub tracking functions in HBC and DEX.
`PrivacyTest.kt` and `HbcPreludeTest.kt` enforce the safety rules; read their comments before touching either.

## Porting to a new Discord version

```bash
sh scripts/hbc/setup.sh Discord-NEW.apkm
python3 scripts/hbc/port_check.py                  # constants, moved modules, privacy targets
python3 scripts/hbc/privacy_targets.py work/new/assets/index.android.bundle --locate
LEOO0X1_ORIGINAL_APK=work/new/base.apk python3 scripts/build.py
sh scripts/verify_apk.sh Discord-NEW.apkm          # REUSE=1 to re-check the last patched APK
sh tests/bench/cold_boot.sh <old bootstrap.js>
```

Update constants (global `#0` needs `flags == 0x12` and frame ≥ 4), confirm every `[MOVED/CHECK]` module with
`scripts/hbc/hbc.py` and run `port_check.py --map`, regenerate privacy targets and stub ID sets (`HbcPrivacy.kt`,
`PrivacyTest.kt`), fix moved DEX hooks (`scripts/hbc/DexInspect.kt`), bump the version string, then test every
feature in the patched app.

## Seeing the UI

Screenshot before and after every UI change. `tests/ui` renders the real `bootstrap.js` in Chromium with Discord's
icons, font and colors.

```bash
sh tests/ui/setup.sh                                       # once per sandbox
node tests/ui/shot.cjs name 'page=LEOO0X1_PLUGINS'         # -> work/ui/shots/name.png
node tests/ui/shot.cjs --all before                        # every page; --scenes for Discord scenes
STRICT=1 node tests/ui/shot.cjs --all x theme=light        # fails on errors
python3 tests/ui/sheet.py out.png a.png b.png --scale 0.6  # side by side
sh tests/ui/check.sh                                       # before committing
```

Query params: `page=`, `scene=` (list at the top of `tests/ui/scenes.jsx`; new scenes go in `SCENE_SETTINGS`), `on=`,
`set=<json>`, `fresh=1`, `theme=light|midnight|darker`, `lang=`, `search=`, `tap=`. Env: `DPR=2`, `WIDTH=360`,
`MONET=1`. Check pages on and off, in another theme and in a long language (`de`, `ru`). Missing Discord modules get a
stand-in in `entry.jsx`.

**Design:** everything Leoo0x1 shows must be modern, beautiful and clean. Layout, wording and components are your call;
explain changes in the PR.

## Engineering rules

**Settings**
- Every feature starts off. Removing an option: drop its key from `settings` and `featureFor`, note it under 🔧.
- Add an `acceptedSetting` check for any setting with fixed values. Never put sign-ins, tokens, accounts or kept
  messages in `backupText`.
- Add searchable option names to `featureSearch.rows` / `FEATURE_KEYWORDS`.

**React**
- `ui.colors.X` are tokens: use them only through `createStyles` / `useThemed(name, …)`.
- Helpers called directly from a page render must not change the hook count; create hook-owning parts with `el`.
- Animations respect `motion()`/`reduceMotion` and nothing may depend on one finishing. Haptics via `haptic(kind)`;
  never on `FormSwitch`.

**Translations**
- Every text goes through `tr()`/`pl()` and into every language file (`i18n/index.txt`); remove unused texts from all
  of them and `scripts/i18n_overrides/` (`python3 tests/ui/i18n.py drop|add`).
- Hand-translate and hand-review every string: accurate and natural, matching Discord's UI tone, placeholders and
  product names kept, correct CLDR plurals. No machine translation. Audit whole files, one language at a time, and
  commit each language before the next.

**Account switcher** (#63, #69)
- Never call `emitChange()`, `initialize()`, `asyncPersist()` or `initializeIfNeeded()` on MultiAccountStore before
  `_isInitialized` and Storage `hasLoaded`: it wipes saved accounts.
- Only save the active token under the signed-in id if no other saved account uses it.

**Custom themes / Material You**
- Every raw write in `compileThemeIntoTables` goes through `raw.set`, every token write through `writeSemanticTarget`
  or `touchedSem.add`, so `restoreOriginalColorTables` can undo it. `parseThemeColor` returns frozen cached objects.
- Wallpapers only make `CHAT_WALLPAPER_TOKENS` see-through; never `BACKGROUND_BASE_LOWER` or `PANEL_BG`.
- Legacy alias keys only apply when the theme doesn't set the plain key. `LEGACY_TOKEN_RAWS` stays a plain literal
  (regenerate with `scripts/hbc/legacy_colors.py`). Slot arrays are `[dark, light, midnight, darker]`; `false` keeps
  Discord's color.
- Native views are recolored via the `leoo0x1-monet-v1:map:` table; pure white/black and status colors are never
  remapped. Material You filled controls need ≥ 4.5:1 contrast with white.
- Test theme changes: `python3 scripts/hbc/color_tables.py`, `python3 tests/themes_fetch.py`,
  `node tests/theme_compat.cjs` — no errors, `notRestored`, `chainLeaks` or `falseSlotsChanged`, 100% keys placed,
  no slower install/switch times.

**Keeping in step**
- A feature has the same name in Leoo0x1, the Morphe patch `name` (category **Features**) and the README table.
- Every Metro module `bootstrap.js` uses is in `BOOTSTRAP_MODULES`; run `port_check.py` and `port_check.py --map`.

## Benchmarking (required for optimizations)

Measure on the pinned HBC98 Hermes VM (`sh scripts/hbc/bench_setup.sh`), never Node/V8.

- Startup: `node tests/bench/hermes_bench.cjs --startup work/bench/old.js` plus `sh tests/bench/cold_boot.sh <old> [new]`
  at least twice (must print `HBC98_REAL_RN_ENVIRONMENT_PASS`). Profiling: `load_profile.cjs`, `load_calls.cjs`.
- Hot functions: `tests/bench/scratch/<name>.js` with `bench("old …")` then `bench("new …")` on realistic inputs.
- p10 is the headline; ±5% is noise, not a win. Put the numbers in the commit and PR.
- Delete `tests/bench/scratch/` before merge (the build fails on `main` otherwise).

## Tests

Commit only tests with lasting use: real-APK checks (`PrivacyTest`, `HbcPreludeTest`, `VerifyApk`), the general bench
tools, `tests/ui`, theme tools, `scripts/hbc/` and `tests/test_all.sh`. Never commit per-feature tests or one-off
scripts.

## Workflow

- Run everything: `sh tests/test_all.sh` (`SKIP=`/`ONLY=`, `REUSE=1`; logs in `work/test_all/`).
- Commit and push each fix or optimization on its own, right away. Check bugs against the previous release first.
- CI (`.github/workflows/build.yml`) builds the `.mpp` on every push, PR and tag; prefer its artifact.
