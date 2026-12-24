# Termux Patches — 0.4.0

Independent Morphe-compatible patch bundle for Termux. Idea, requirements and device testing: ivanniks-sudo. Design, APK analysis and implementation: ChatGPT in collaboration with ivanniks-sudo.

## Copy terminal transcript

Adds the native extra key `COPY_TRANSCRIPT`, handled by the Termux UI rather than the shell. It reads the active session's existing terminal buffer (including retained scrollback), joins soft-wrapped lines using Termux's own text extraction, trims outer whitespace like its built-in transcript sharing, and invokes Termux's native clipboard callback. No Termux:API, shell wrapper, temporary text file, or accessibility service. Above 350,000 UTF-16 code units it shows a message instead of truncating the clipboard. The buffer is not unlimited; content already evicted from it is unavailable.

Target: `com.termux`, Google Play version `googleplay.2026.10.09`, version code 142. Other versions are not declared compatible until checked. The shipped optimized DEX is the reference, not the unoptimized Java source.

## Installation precautions

**Do not uninstall the existing Termux yet.** The Play Store app uses split APKs and its signing certificate will normally differ from a patched APK. Keep all original splits and make a separately verified backup of the full Termux home and prefix (including hidden files, configuration, executable bits and symlinks). A base APK alone does not provide the native arm64 split and is not a suitable installable replacement. Validate the full split handling and restore procedure first. A different signing certificate can also affect add-ons and Shizuku authorization. Retain the patch signing key for updates. No package name change is included.

Version 0.4.0 makes the agreed 7-by-2 layout the default: CLEAR, COPY, LAST, /, HOME, UP, END / TAB, CTRL, ALT, LEFT, DOWN, RIGHT, PASTE. For a custom layout, existing CLEAR, COPY_TRANSCRIPT and COPY_LAST buttons are reused; missing buttons are inserted alongside the existing counterpart. The original properties file is not rewritten, and other keys and popups are preserved. A custom layout may grow wider if a key is missing. An explicitly empty layout is left empty.

For an already installed patched build, patch the **original complete APK or split bundle**, not the previously patched APK. Apply the same patch with Morphe's same signing key, then install as an update. Do not uninstall or clear app data. Version name and application ID of the target stay unchanged. A manual COPY key from 0.1.0 is reused without duplication.

COPY copies current screen *and* scrollback. LAST copies only marked command output. Normal clear does not always erase scrollback on every terminal configuration.

## Copy last completed command (0.3.0, device-tested)

The new `COPY_LAST` extra key copies the last completed command's output from the active session, without its invocation/prompt or older commands. The agreed seven-column default layout is:
```
extra-keys = [[{macro: "clear ENTER", display: "CLEAR"}, {key: "COPY_TRANSCRIPT", display: "COPY"}, {key: "COPY_LAST", display: "LAST"}, "/", "HOME", "UP", "END"], ["TAB", "CTRL", "ALT", "LEFT", "DOWN", "RIGHT", "PASTE"]]
```
It replaces the hyphen button with LAST. The setting persists across updates.

The emulator understands OSC 133 C/D (and A as fallback boundary) in its main screen. It tracks scroll relative to the output start, captures plain text once at completion, and stores the snapshot in the emulator instance only. It refuses to copy if the start has been evicted, the screen is resized or cleared during capture, a different screen is used, or the snapshot is too large (>350,000 UTF-16 code units). An empty result leaves the clipboard unchanged. No raw PTY logging or temporary output files. This is screen text, not an exact byte-for-byte capture of stdout: terminal control sequences, overprinting, wrapping, whitespace handling and full-screen programs have terminal-specific semantics.

Automatic Bash setup (0.4.0): the app installs the embedded `shell/copy-last.bash` in `~/.termux/copy-last.bash` before the shell starts, and appends a guarded source line to `~/.bashrc` and the first existing Bash login startup file (`~/.bash_profile`, `~/.bash_login`, `~/.profile`; creates .bash_profile if none exists). Existing matching script and source lines are reused without duplication. Existing startup files are backed up as *.bak-before-copy-last before appending, unless that backup already exists. It does not replace existing settings or a conflicting file. Symlinks and files over 1 MiB are skipped; unusual shell configuration, another shell, or existing early return may need manual setup. File I/O failures are caught and logged rather than breaking terminal startup.

Device verification (2026-12-21): on Pixel 10a / Android 17, the user updated to 0.4.0, backed up and removed the manual extra-keys setting, script and startup hooks, and restarted Termux. The default buttons and automatic Bash integration were restored; LAST copied a compound command's stdout and stderr. This simulates missing configuration without uninstalling the app; a completely fresh installation has not been tested.

Verify in a new Bash session, with no explicit markers:
```bash
echo "old"
{ echo "first"; echo "second" >&2; }
```
Press LAST; only first and second should be copied. Avoid uninstalling the working build merely to test auto-setup; temporarily back up the integration file and default extra-keys property, open a fresh session and verify recreation.

## Build and verification

JDK 21, Gradle 9.9.4, Morphe Gradle plugin 2.3.1, Morphe Patcher 2.9.0. Build with:
```sh
gradle :patches:buildAndroid
```
The bundle is in `patches/build/libs/patches-0.4.0.mpp`. To test the patching engine against a private original base APK (not included):
```sh
gradle :patches:smokeTest -PtestApk=/absolute/path/base.apk
```
This produces DEX files only, not an installed or signed APK. See VERIFICATION.md for device tests already completed; active-tab isolation, empty transcript, huge buffer and other edge cases still need verification.

No upstream Termux APKs, user data or signing keys are distributed in this source bundle.

## GitHub distribution

After releases have been published, add this repository URL in Morphe Manager → Sources → Add → Remote:
`https://github.com/ivanniks-sudo/TermuxPatches`.

GitHub Actions builds on changes to main and publishes the version in gradle.properties after a successful build. Increase the version for every new release; existing release assets are never overwritten. The workflow can also be run manually with **publish** enabled. The archived 0.1.0–0.4.0 bundles are the actual locally produced artifacts, not rebuilt substitutes. Review VERIFICATION.md before installing.

**Русский:** COPY — весь доступный текст терминала; LAST — вывод последней завершённой команды Bash; CLEAR — обычная очистка экрана. В 0.4.0 ручная настройка панели и Bash в типичной конфигурации не нужна. Перед первой заменой оригинального приложения обязательно создай проверенную резервную копию окружения. Автоматическое восстановление панели и интеграции Bash проверено на Pixel 10a с Android 17: после удаления ручных настроек и перезапуска LAST успешно скопировала stdout и stderr. Полная чистая установка с удалением приложения не проверялась.
