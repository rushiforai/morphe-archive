# AGENTS.md — Simon Morphe Patches

Engineering contract for anyone changing this repository. Read it before you
touch code. When a statement here clashes with the code, the code is right and
this document should be corrected in the same change.

This is not a Gradle project. There is no test suite and no CI. The build is a
set of Windows PowerShell scripts that call `kotlinc`, `javac`, Android `d8` and
the Morphe CLI. "It works" means the bundle builds and the patched apps behave
correctly on an Android TV device.

---

## 1. What this repository ships

One Morphe bundle (`SimonMorphe-<version>.mpp`) that targets two apps:

| App | Package | Version | versionCode | Tile colour |
| --- | --- | --- | --- | --- |
| KICK: Live Streaming | `com.kick.mobile` | `1.9.0` | `208` | `#53FC18` |
| Twitch (Android TV) | `tv.twitch.android.app` | `13.0.0.2` | `1100000018` | `#9146FF` |

The publication chain is:

1. `patches-list.json` — patch metadata consumed by Morphe Manager.
2. `patches-bundle.json` — manifest holding the `.mpp` download URL.
3. `SimonMorphe-<version>.mpp` — the bundle itself, tracked at the repo root.
4. `patches-bundle.png` — source icon, must sit beside the manifest.
5. `CHANGELOG.md` — release notes that Morphe Manager reads.
6. `README.md` — public overview, patch catalog and build instructions.

Two runtimes live in the same archive:

- **Patch classes** (Kotlin under `patches/`) execute at patch time on a desktop
  or inside Morphe Manager. They find methods with fingerprints and inject smali.
- **Extension code** (Java under `extension/src/`, generated Java from
  `extension/js/`) executes inside the patched APK as per-feature `.mpe` DEXes.

The GitHub repository for this project is `nawszym/simon-morphe`.

---

## 2. Ground rules

1. **Never edit generated output.** Do not hand-change `patches-list.json`,
   `extension/generated/**`, `extension/classes/**`, `extension/dex/**`,
   `patch-classes/**`, `patch-dex/**`, `build/**`, `dist/**`, `remote/**`.
   Change the generator (`scripts/*.ps1`, `extension/src/**`, `extension/js/**`)
   and rebuild instead.
2. **Every feature patch must** declare `compatibleWith(KICK_TV|TWITCH_TV)`,
   `dependsOn(settingsPatch)` and `extendWith("extensions/<App><Feature>.mpe")`.
   `Simon's Patch Settings` is the base patch for both apps.
3. **Patch names are frozen user-visible strings**: `Simon's Patch Settings`,
   `EMOTES`, `CHAT SIZE`, `CHAT TEXT SIZE`, `EXPAND CHAT`, `HIDE PINNED`,
   `SKIP 18+ WARNING`, `AMOLED`, `AD BLOCK`. They appear in the patch list and
   in changelog scopes.
4. **Descriptions end with the dependency sentence**
   `"Requires the Simon's Patch Settings patch."` The sentence must be byte-for-byte
   identical in the Kotlin patch and in `scripts/generate-patches-list.ps1`.
5. **Fingerprints are tied to the exact app versions in section 1.** The
   obfuscated names were derived from the APKs with `tools/jadx`, `apktool.jar`
   and `tools/morphe-data/`; never guess or "improve" them. Re-derive every
   anchor when a supported app version changes.
6. **Keep third-party attribution.** `extension/js/twitch-adblock.js` is adapted
   from CeladonTV/TwitchAdSolutions (MIT); its header stays. See `LICENSE` (GPLv3).
7. **Extension Java stays Java 8 compatible.** `build-extension.ps1` uses
   `javac --release 8`: no `var`, records, text blocks or switch expressions.
8. **Generated JSON stays ASCII.** The scripts deliberately pass `-Encoding ASCII`
   to avoid the UTF-8 BOM that Windows PowerShell 5 otherwise writes and that
   breaks consumers. Emoji and non-ASCII text belong in `CHANGELOG.md` only.
9. **No binaries in git.** `*.apk`, `*.apkm`, `*.keystore`, `dist/`, `tools/`,
   `remote/` and `build/` are ignored. The versioned `.mpp` at the repo root and
   the two JSON manifests are intentionally tracked.
10. **Injected code must never throw into the app.** Every entry point
    (`attach`, `inject`, section builders, preference reads) catches `Throwable`
    and fails silently. A tweak must never crash a patched app.

---

## 3. Build chain

```
patches/src/main/kotlin/**/*.kt
        │ kotlinc -jvm-target 17 -classpath tools/morphe-desktop.jar
        ▼
patch-classes/**/*.class ──d8──► patch-dex/all/classes.dex
                                        │
extension/js/*.js ──New-JsSource──► extension/generated/**/*.java
extension/src/**/*.java ─────────► javac --release 8
                                   (android.jar + kotlin-stdlib + base classes)
                                        │ d8 --min-api 26
                                        ▼
                             extension/dex/<module>/classes.dex
                                        │
                                        ▼
        dist/SimonMorphe-<version>.mpp  =  META-INF/MANIFEST.MF   (first entry)
                                       + META-INF/main.kotlin_module
                                       + classes.dex              (manager)
                                       + extensions/<App><Feature>.mpe
                                       + every .class file        (desktop)
```

`tools/morphe-desktop.jar` drives the CLI. `d8` receives class paths through an
`@file` argument list (`patch-dex/d8-classes.txt`) because of the Windows command
line limit; keep those paths relative to the repo root.

---

## 4. Contents of the bundle

KICK contributes 11 patches:

`Simon's Patch Settings`, `EMOTES`, `CHAT SIZE`, `CHAT TEXT SIZE`, `EXPAND CHAT`,
`HIDE PINNED`, `SKIP 18+ WARNING`, `STOP ON MINIMIZE`, `DEFAULT HOME DESTINATION`,
`CHAT BACKGROUND`, `DEFAULT SPLIT VIEW`.

Twitch contributes 8 patches:

`Simon's Patch Settings`, `AMOLED`, `AD BLOCK`, `EMOTES`, `EXPAND CHAT`,
`HIDE PINNED`, `SKIP 18+ WARNING`, `DEFAULT HOME TAB`.

The KICK CHAT SIZE implementation lives in `kicktv/chat/` in the extension but
in `kicktv/chatsize/` among the patches. That mismatch is intentional; changing
it means updating `build-extension.ps1` too.

---

## 5. How the settings dialog works

Both apps draw the tweak dialog with plain Android views, never the host app's
Compose or React UI. Each app has its own `MorpheTheme` copy. The neutral surfaces are shared:
`COLOR_BG 0xFF140C0C`, `COLOR_TEXT 0xFFF6F0F0`, `COLOR_MUTED 0xFFB79B9B`.
The accent follows the host app's tile colour:

| App | `COLOR_ACCENT` | `COLOR_FOCUS` | `COLOR_ACCENT_DARK` |
| --- | --- | --- | --- |
| KICK | `0xFF53FC18` | `0xFF17330A` | `0xFF2B7A0D` |
| Twitch | `0xFF9146FF` | `0xFF2A0E4A` | `0xFF4B1D8F` |

The Twitch settings-row gear uses the same purple (`#9146FF`) in the injected
script. Keep the gear and the dialog accent in sync when changing the palette.

Feature sections are found by reflection. The base dialog walks a hard-coded
`SECTION_CLASSES` array and instantiates whatever exists, so a section vanishes
quietly when its `.mpe` was not merged. Each section declares `category()`, and
the base dialog groups cards under two shared headings: **Chat & Appearance**
and **Playback & Navigation**.

Both apps ship the same `SettingsUi.java` helper (one copy per package). It owns
the entire visual language: category labels, rounded surface cards, toggle rows,
choice rows, action rows, typography, spacing and the accent focus ring. Feature
sections only supply text and callbacks — never raw view boilerplate. Each row
shows a human title, a muted patch-name tag, a one-sentence description and a
state sentence. Keep the two copies of `SettingsUi.java` byte-identical apart
from the package line, so the only visible difference between apps is
`MorpheTheme`.

- KICK: `extension/src/.../kicktv/base/MorpheSettings.java`, interface
  `MorpheSection`, section package `kicktv/<feature>/`.
- Twitch: `extension/src/.../twitch/base/SimonSettings.java`, interface
  `SimonSettingsSection`, section package `twitch/<feature>/`.

Persistent switches use `SharedPreferences`:

| App | File | Example keys |
| --- | --- | --- |
| KICK | `morphe_kicktv` | `emotes_enabled`, `emote_size_twitch`, `chat_resize_enabled`, `chat_size_percent`, `chat_text_size_sp`, `chat_expand_enabled`, `hide_pinned_enabled`, `mature_auto_accept_enabled`, `chat_amoled_enabled`, `chat_split_default_enabled` |
| Twitch | `morphe_twitchtv` | `emotes_enabled`, `amoled_enabled`, `adblock_enabled`, `expand_chat_enabled`, `hide_pinned_enabled`, `mature_auto_accept_enabled` |

Do not rename these preference files or keys: doing so would discard saved user
choices.

---

## 6. Twitch is a WebView app

Every Twitch feature is JavaScript injected into the remote Next.js ("Starshot")
UI:

- `SimonSettingsInjector.attach(WebView)` registers the bridge with
  `addJavascriptInterface` from the WebView client constructor, before the first
  page load.
- `SimonSettingsInjector.inject(WebView)` calls `evaluateJavascript(...)` from
  `onPageStarted` and/or `onPageFinished`.
- Bridge globals: `simonSettingsNative`, `simonSettingsAmoled`,
  `simonSettingsAds`, `simonSettingsEmotes`, `simonSettingsChatExpand`,
  `simonSettingsPinned`, `simonSettingsMature`, `simonSettingsHomeTab`.
- JavaScript must be idempotent: guard with a `window.__simonSettings*Booted`
  style flag, re-apply on `popstate` and an interval, and swallow all errors.
- The existing `a[href*="cookie-preferences"]` row is relabelled
  **Simon's Patch Settings** and its click goes through the native bridge. This
  avoids inserting a DOM node into a virtualised React list the D-pad cannot reach.

Bridge names and `window.__*` names must be changed in the Java injector *and*
the matching JS source together; a one-sided rename fails silently at runtime.

---

## 7. Fingerprint anchors (valid only for the versions in section 1)

### Twitch (`tv.twitch.android.app` 13.0.0.2)

| Purpose | Anchor |
| --- | --- |
| WebView client constructor | `Ls4/k;` → `<init>(J, Landroid/webkit/WebView;, Ls4/d;, Lio/sentry/android/replay/capture/h;)V`. The WebView is `p3`, because `J` occupies `p1`/`p2`. |
| Early page hook | `Ls4/k;` → `onPageStarted(WebView, String, Bitmap)V` — WebView is `p1`. |
| Late page hook | `Ls4/k;` → `onPageFinished(WebView, String)V` — WebView is `p1`. |

All Twitch patches reuse that constructor. `attach` is inserted at index 0 of
`<init>`, `inject` at index 0 of the page callback.

### KICK (`com.kick.mobile` 1.9.0)

| Purpose | Anchor |
| --- | --- |
| Activity handoff | `Lcom/kick/tv/MainActivity;` → `onCreate(Landroid/os/Bundle;)V` |
| Early context and prefs | `Lcom/kick/tv/KickApplication;` → `onCreate()V` |
| Settings row | `Lhh7;` → `f(LL;LL;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function1;L;I)V`, filtered by `tv_settings_open_source_licenses` + `tv_settings_licensing_information` |
| Chat panel | `La79;` → `a(...)` (pinned card), `b(...)` (message LazyColumn), `c()V` (panel width) |
| Player sidebar | `Lbn2;` (openSidebar, literal `0.7f`) and `Lmb;` (toggle, `0.7f`) |
| Emote text pipeline | `Lvz3;` → `d(String)` and `a(...)`; URL builder `Lj40;` → `i(...)` with `chat_emotes_url` |
| Emote image sizes | `Lvz3.a`: `20.0f` / `12.0f` for third-party and `const/16 0x14` / `0xc` for KICK native emotes in the `z3` branch; `Lj40.i` has its own `20.0f` CDN width |
| Chat background | `La79.d`: two `sget-wide ..., Lng4;->f:J` reads (split and overlay); overlay anchored by `sget-object ..., La57;->H:Lnh3;` |
| Default chat mode | `Lwc9`: `fieldAccess("Lhw0;", "B", "Lhw0;")` in `<init>(Lbo1;Lvu7;Lyu7;)V` and `a(Log1;)Ljava/lang/Object;`; `hw0.B` = OVERLAY_HALF, `hw0.D` = SIDE_PANEL. `sc9.h(Object, Continuation)` also falls back to `hw0.B`. |
| TextStyle | `Lvi4;<clinit>` writes field `m`; sizes come from `Ldh7;->m(I)J`; the weight `Ly23;->G:Ly23;` (600) sits in the `Lfv8;-><init>` call immediately before the `m` write and is redirected to `y23.E` (400) for Twitch-like |
| Username weight | `Lhp1;->I(Lhn;Lei5;Ljava/util/Map;JLfv8;ILkotlin/jvm/functions/Function1;Lp73;I)V` draws a chat line; the name is an `rb8` SpanStyle in `hn.A` with a null weight, set to `y23.G` by `boldUsernames(Object)` |
| Mature dialog | `Lsz6;` → `i(...)` |
| Splash route | `Ldn0;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;`, filtered by `const-string "home"` and `Lxs5;->b(String, Function1)` |

### Smali lessons from this codebase

- Prepending with `addInstructions(0, ...)` keeps existing instruction indexes stable.
- When replacing a single instruction, keep its register and call form
  (`invoke-static` versus `invoke-static/range`). See
  `kicktv/chattext/ChatTextPatch.kt::replaceSpCall`.
- `p0` means `this` only in instance methods. In `KickApplication.onCreate()` the
  instance is `v(registerCount - 1)`, built with `BuilderInstruction3rc`.
- Methods with many locals (for example `vz3.a`, 24 locals) cannot use a 35c
  invoke with `pN`; use `invoke-static/range {p0 .. p0}`.
- `instructionMatches[i].index` follows **filter order**, not source order.
- For the KICK settings row, removing the label takes three instructions
  (`const` + `ai7.i(...)` + `move-result-object`); run subtitle before title,
  highest index first, because indexes shift.
- The row's click callback is `p2`; `p3` is the focus callback. Install
  `OpenSettings` on `p2`, otherwise the menu opens on hover.
- Compose packs a Color as ARGB shifted left 32 bits (`gca.f(long)` does `j << 32`);
  returning an unshifted ARGB yields alpha 0 (transparent).
- When scaling a `const/high16` whose register previously held another type,
  insert the helper *after* the const. Replacing the const with
  `invoke-static {vX}` makes the dex verifier reject the class.
- KICK native emotes use int dp constants (`const/16 0x14` / `0xc` → `dh7.m(I)J`)
  in the `z3` branch; third-party emotes use float constants. Both paths must be
  patched for a size option to cover every image emote.
- Injected helper calls must reference a class present in the merged `.mpe`.
  A typo fails at runtime, not at build time.
- A `pN` register above `v15` needs `invoke-static/range {pN .. pN}`; the short
  `invoke-static {pN}` form is rejected during patching.

---

## 8. Adding a feature

### Twitch (WebView + JS)

1. Add `extension/js/twitch-<feature>.js`: IIFE, `'use strict'`, one boot guard,
   state via `window.simonSettings<Feature>.isEnabled()`, optional `report(...)`,
   re-apply on interval and navigation, never throw.
2. Add `<Feature>Bridge.java` with `@JavascriptInterface isEnabled()`,
   `setEnabled(boolean)` and optional `report(String)`; hop to the UI thread via
   `Handler(Looper.getMainLooper())` when opening native UI.
3. Add `<Feature>Prefs.java` using `morphe_twitchtv`, key `<feature>_enabled`,
   a default, `init(Context)` and cached reads/writes.
4. Add `<Feature>Injector.java` with `BRIDGE_NAME = "simonSettings<Feature>"`,
   `attach(WebView)` and `inject(WebView)`, plus a setter that pushes changes
   into the page.
5. Add `<Feature>Section.java implements SimonSettingsSection` using plain views,
   `MorpheTheme`, a focusable checkbox and status/hint text.
6. Register its fully qualified name in
   `twitch/base/SimonSettings.java::SECTION_CLASSES`.
7. In `build-extension.ps1`, add the `New-JsSource` call and a `Build-Module`
   call with `-SourceDir @($twitchFeatureSrc, $featureGeneratedRoot)`.
8. In `build-patch.ps1`, add `extensions/Twitch<Feature>.mpe` to `$extensions`.
9. Add `patches/.../twitch/<feature>/<Feature>Patch.kt` with both page hooks as
   needed, then the three mandatory patch declarations.
10. Add the entry to `generate-patches-list.ps1` with identical name and text.
11. Regenerate `CHANGELOG.md` notes in a fresh, concise style.
12. Build and verify on a real device.

### KICK (native)

Same outline, but no JavaScript: write `<Feature>Prefs.java` and
`<Feature>Section.java implements MorpheSection`, register the section in
`kicktv/base/MorpheSettings.java::SECTION_CLASSES`, add a `Build-Module` call
with `-DexDir $dexRoot\kick-<feature> -BaseClasses $kickBaseClasses`, add the
`.mpe` to `build-patch.ps1`, and write the Kotlin patch with fingerprints from
the KICK APK. Call `<Feature>Prefs.init(...)` from `MainActivity.onCreate()` or
`KickApplication.onCreate()` so preferences are ready before Compose runs.

---

## 9. Build, release, verification

Prerequisites: JDK 21 (`tools/jdk21/` or `java` on `PATH`), bare `javac` on
`PATH`, Android SDK with `platforms/*/android.jar` and `build-tools/*` (`d8`,
`apksigner`, `zipalign`), `kotlinc` plus `kotlin-stdlib.jar`,
`tools/morphe-desktop.jar`, and `git` for the publish scripts.

From the repository root:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\build-patch.ps1 -Version 1.1
powershell -ExecutionPolicy Bypass -File scripts\build-kick-apk.ps1 -Version 1.1
powershell -ExecutionPolicy Bypass -File scripts\build-twitch-apk.ps1 -Version 1.1
powershell -ExecutionPolicy Bypass -File scripts\generate-patches-list.ps1 -Version 1.1
powershell -ExecutionPolicy Bypass -File scripts\prepare-remote.ps1 -Owner nawszym -Repo simon-morphe -Version 1.1
powershell -ExecutionPolicy Bypass -File scripts\publish-remote.ps1 -Owner nawszym -Repo simon-morphe -Version 1.1
powershell -ExecutionPolicy Bypass -File scripts\publish-release.ps1 -Owner nawszym -Repo simon-morphe -Version 1.1
```

APK builders sign with a generated keystore (`alias morphe`, password
`morphe123`) and then run `apksigner verify --print-certs` plus
`zipalign -c -p 4`. A patched APK cannot update a store install; uninstall the
original first.

Definition of done for a code change:

1. `build-patch.ps1` exits 0 and reports the bundle size.
2. The archive contains exactly the expected `.mpe` entries — none missing, none stale.
3. Runtime changes are confirmed on an Android TV device by the user. An agent
   cannot verify that alone and must say so instead of claiming success.
4. Version and feature set agree across `patches-list.json`,
   `patches-bundle.json`, the root `.mpp`, `CHANGELOG.md` and the patch code.

### Version bump checklist

The version is hard-coded as a script default in six places:
`build-patch.ps1`, `build-kick-apk.ps1`, `build-twitch-apk.ps1`,
`generate-patches-list.ps1`, `prepare-remote.ps1` and `publish-remote.ps1`.

Then, in order:

1. Add a new `## <version> (YYYY-MM-DD)` heading at the top of `CHANGELOG.md`.
2. Update every version reference in the remaining tracked files.
3. Build `dist/SimonMorphe-<version>.mpp`.
4. Copy it to the repo root and remove the previous root `.mpp`.
5. Edit the root `patches-bundle.json` by hand (`version`, `download_url`,
   `created_at`, `description`); `prepare-remote.ps1` only writes the `remote/` copy.
6. Regenerate `patches-list.json`.
7. Stage `remote/` with `prepare-remote.ps1`.
8. Commit the root JSON files, `CHANGELOG.md` and the new `.mpp`.
9. Publish with `publish-remote.ps1`, then `publish-release.ps1`.
10. Confirm that the raw `CHANGELOG.md` URL returns the new heading.

### Changelog format Morphe understands

- One release per heading: `## 1.1 (2026-11-30)`; the date is mandatory.
- Sections use `### ✨ New Features`, `### 🐛 Bug Fixes`, `### ⚡ Performance`,
  `### 📝 Other`.
- One bullet per change, scoped with an app name and an ASCII hyphen, e.g.
  `* **KICK: Live Streaming - HIDE PINNED:** ...`.
- Keep bullets short so they read well on a TV screen.

---

## 10. Consistency traps

1. The `NOTE` inside `patches-list.json` mentions semantic-release automation.
   There is no `.github/` directory here; all publication is manual PowerShell.
   Keep that text for schema compatibility and ignore its claim.
2. The root `patches-bundle.json` is hand-maintained; only `remote/` gets a
   generated copy.
3. The root `.mpp` copy is manual. `publish-release.ps1` prefers the root file
   and falls back to `dist/`; `publish-remote.ps1` only reads `remote/`.
4. `MANIFEST.MF` declares `Patcher-Version: 2.3.0` while the checked-in
   `morphe-desktop.jar` reports v2.1.1. Verify before publishing; do not change
   it silently.
5. `build-patch.ps1` always runs `build-extension.ps1` first, so an extension
   error blocks bundle builds even when only Kotlin changed.
6. `javac`, `kotlinc` and `d8` are resolved differently from `java`/`keytool`; a
   machine with only the bundled JDK cannot build.
7. `patch-dex/d8-classes.txt` exists to work around the Windows command limit;
   keep repo-relative paths in it.
8. `remote/` and `dist/` are ignored even though the release checklist talks
   about committing artefacts — the root copies are the tracked ones.
9. `tools/` is not versioned. A fresh clone has no patcher JAR, JDK, jadx, APK
   inputs or keystores. Missing inputs are a setup problem, not a code bug.
10. The `.apkm` files at the root are version-locked test inputs and ignored; a
    newer one needs fresh fingerprints.

---

## 11. Style guide

**Kotlin patches.** Four-space indent, trailing commas, named arguments, no
wildcard imports. Fingerprints are `private object ... : Fingerprint(...)` with a
KDoc that explains why the method was chosen. Patch values are
`@Suppress("unused") val ...Patch = patch(...)` with an uppercase name and
`default = true`. Comments describe the host app, not the Kotlin syntax.

**Java extensions.** Java 8, four-space indent, `final` locals where already
used, anonymous `Runnable`/`OnClickListener` rather than lambdas in existing
files, KDoc on public classes, `try/catch (Throwable ignored)` around any app or
WebView access. Use `MorpheTheme` helpers, `dp(...)`, `matchWidth()` and
`makeFocusable(...)`; keep the Close button below a height-capped `ScrollView`.
A section must not assume another feature's classes exist.

**JavaScript.** Header comment for adapted code, IIFE, `'use strict'`, one boot
guard, DOM work inside `try/catch`, feature detection over translated text, and
re-application on navigation. Never `eval`, block the page or throw uncaught.

**PowerShell.** `$ErrorActionPreference = 'Stop'`, dot-source `_common.ps1`,
`Set-Location $script:RepoRoot`, `Write-Host` progress, check `$LASTEXITCODE`
after external tools, `throw` with a clear message, and write ASCII files unless
the file is documentation. Remember that an apostrophe inside a single-quoted
PowerShell string must be doubled.

**Documentation.** Keep prose direct and factual. Do not narrate project
history or renames; describe the current state only.

---

## 12. When you change X, also change Y

| Changed | Also update |
| --- | --- |
| A patch name or description | `generate-patches-list.ps1`, the patch's `name =`, and changelog scopes |
| Added or removed a feature | `build-extension.ps1` module list, `build-patch.ps1` `.mpe` list, `SECTION_CLASSES`, `generate-patches-list.ps1`, `CHANGELOG.md` |
| A preference key or default | Its `*Prefs.java`, the matching section's status text, and any user-visible notes |
| A bridge or `window.__*` name | The matching `*.js`, `*Injector.java` and `*Bridge.java` together |
| A supported app version | `Target.kt`, the compatibility entries in `generate-patches-list.ps1`, and every fingerprint |
| A tile colour | `appIconColor` in both `Target.kt` files and in `generate-patches-list.ps1` |
| The bundle version | Section 9 checklist (six scripts, five tracked artefacts, root `.mpp`) |
| The theme palette | Both apps' dialogs, which keep separate copies |

---

## 13. Troubleshooting

| Symptom | Likely cause |
| --- | --- |
| Android SDK not found | Set `ANDROID_HOME` / `ANDROID_SDK_ROOT`; ensure `platforms/` and `build-tools/` exist |
| No `android.jar` | No SDK platform installed |
| `kotlinc` not found | Install Android Studio or put it on `PATH` |
| `javac` not recognised | JDK `bin` missing from `PATH` |
| `kotlin-stdlib.jar` not found | No Android Studio and no Gradle cache |
| `d8` fails with class paths | Check `patch-dex/d8-classes.txt` paths are repo-relative |
| Extension DEX not found | `build-extension.ps1` did not run or a module name is wrong |
| Patched app crashes at launch | An injected call points at a missing class, or a register is wrong |
| A section is absent from settings | Missing from `SECTION_CLASSES`, wrong package, or `.mpe` not merged |
| A toggle flips but nothing happens | `init(Context)` never called, or the bridge was attached after first page load |
| A Twitch tweak disappears after navigation | No `onPageFinished` re-injection or `popstate` handler |
| `apksigner` / `zipalign` verification fails | Wrong build-tools, or the APK was modified after signing |
| Morphe offers patches for the wrong app | Package/version mismatch in `Target.kt` or the compatibility entries |
| Release notes never appear | Wrong changelog heading or date format, or the source was added as raw JSON |

---

*Last review: bundle version 1.1, Morphe Desktop 2.1.1, KICK 1.9.0, Twitch 13.0.0.2.*
