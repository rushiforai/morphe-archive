# Dev, Release & Repository Spec (SwiftKey Reborn)

## 1. Repository & Branch Layout

- **Active branches:** keep only `main` (stable SwiftKey `9.13.21.4`) and `beta` (SwiftKey Beta `9.13.22.5`). Delete temporary/feature branches once merged.
- **Clean root:** keep only core project files (`.editorconfig`, `.gitignore`, `README.md`, `CHANGELOG.md`, `LICENSE`, Gradle files, and single `patches-bundle.json` + `patches-list.json`). Do not keep old `patches-bundle-*.json`, release drafts, unused screenshots, duplicate icon trees, or `.apk` binaries.
- **GitHub infrastructure (`.github/`):**
  - `workflows/build.yml` with Gradle and `~/.m2/repository` (Robolectric) caches; `main` CI must stay green.
  - `FUNDING.yml` (Sponsor button -> Boosty), `ISSUE_TEMPLATE/` (`bug_report.yml`, `feature_request.yml`, `config.yml`), `PULL_REQUEST_TEMPLATE.md`, `CONTRIBUTING.md`, `SECURITY.md`.
- **Docs & showcase:**
  - `README.md` (default English) + `docs/README.ru.md` (Russian switcher in header), live shields.io badges, and a Mermaid architecture diagram.
  - GitHub About block: up-to-date description, Website (`https://t.me/swiftkey_reborn`), relevant topics, empty `Projects` tab disabled.
- **Tags & Releases:** never delete published GitHub Releases or their tags (keeps version history, `.mpp` download links, and total download count).

## 2. Release & Prebuilt APK Standards

- **Patch selection:** build prebuilt APKs with `--exclusive --enable <list>` covering all working patches (22 for standard, 23 for clone), excluding optional `iOS emoji`, `iOS key sounds`, `GigaAM Ukrainian`, and `Debug: export mod screens for ADB`. Always validate with `--validate --bytecode-mode FULL`.
- **Compact APK structure (~100–105 MB, strictly < 115 MB):**
  - `arm64-v8a` only (no `armeabi-v7a` / `x86`), `assets/ggml-small-q4_1.bin` stripped.
  - `lib/arm64-v8a/*.so` compressed (`DEFLATED`) with `android:extractNativeLibs="true"`.
  - `resources.arsc` and `res/raw/fx_*` stored uncompressed (`STORED`) so Sound & vibration works.
  - On `beta`, strip extra `res/raw-*/lp.zip` except `res/raw/lp.zip`, `ru`, and `en`.
- **GitHub Releases:** attach `.mpp` bundles only (never `.apk`). Write bilingual release notes (Russian block, `---`, English block, no spoilers) in plain user-friendly language with a feature table.
- **Yandex Disk layout (`Актуальные версии` static folder):**
  - Root: only the 2 current release APKs (`arm64-signed.apk`, `clone-arm64-signed.apk`) + `READ.docx`.
  - `Бeta/`: only the 2 current beta APKs (standard and clone).
  - `Патчи Morphe/`: current release and beta `.mpp` bundles (matching GitHub Releases, verified by SHA-256).
  - `Архив/`: move previous release builds here on version bumps; remove old archives only with explicit owner approval.
  - `READ.docx`: update on every release in plain Russian without em dashes (`—`), keeping styles intact and verifying SHA-256.

## 3. Direct Mod Screen Intents (ADB)

`GigaAmSettingsActivity` (already exported) supports routing directly to any mod settings screen via `--es mod_screen <name>`:

| `mod_screen` value | Target screen |
|---|---|
| *(omitted)* | Голосовой ввод GigaAM (`GigaAmSettingsActivity`) |
| `mods` | Настройки мода (`ModsSettingsScreen`) |
| `appearance` | Внешний вид (`ModsSettingsScreen.appearanceIntent`) |
| `typing` | Ввод (`ModsSettingsScreen.typingIntent`) |
| `backup` | Бэкап и сброс (`ModsSettingsScreen.backupIntent`) |
| `theme_studio` | Студия тем (`ThemeStudioScreen`) |

Example:
```powershell
adb shell am start -n com.touchtype.swiftkey/hooman.morphe.extension.swiftkey.gigaam.GigaAmSettingsActivity --es mod_screen theme_studio
```

## 4. One-Command UI Smoke Test

Captures screenshots of all key mod screens, checks `logcat` for fatal exceptions, and cleans up temporary files on the device:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\ui_smoke.ps1 -Package com.touchtype.swiftkey -OutDir ..\..\shots\smoke
```

Optional parameters:
- `-Device <adb-serial>` — explicit ADB device (auto-detected if omitted)
- `-Screens mods,typing,theme_studio` — subset of screens to capture
