# Verification — 2026-12-21

Private input: Termux Play Store base.apk, com.termux, googleplay.2026.10.09, code 142.
SHA-256: aa0e788f5666b91ff1d40c936ca8d19fbb7ac5c280c36b8d53c8619cb6d7085a.

- Morphe Gradle buildAndroid: SUCCESS.
- Load MPP via Morphe Patcher 2.9.0, execute patch and compile DEX: SUCCESS.
- Patcher reported 1 of 996 classes changed. Output: classes.dex and classes2.dex.
- Independent DEX parsing: 996 classes retained, dispatcher present once.
- Dispatcher: 107 original instructions / 150 after patch; original opcode sequence preserved as suffix, 22 registers unchanged.
- Inspected instructions confirm native buffer extraction and clipboard callback, and bypass to original dispatcher for all other keys.
- Inspected ExtraKeysView.onExtraKeyButtonClick: non-macro key strings are passed directly into dispatcher.

Not tested: Android runtime and ART verification, clipboard UI behavior, split repackaging, signature migration, backup/restore, future versions. The original APK was not changed and is not included.

## 0.2.0
- Morphe Gradle buildAndroid + full patcher smoke test on same original input: SUCCESS.
- Patcher reported two of 996 classes changed. Independent DEX parsing: 996 classes retained.
- Inspected generated methods: completeClipboardKeys, makeClipboardButton; checked insertion algorithm, uppercase label code and .85 text scale, and revised eight-column default layout.
- 0.1.0 tested by user on actual Pixel 10a: copy 50 Cyrillic lines and a 200-digit wrapped line succeeded; first 100-number test contained some stray spaces/newlines; issue not reproduced subsequently.
- 0.2.0 device runtime, actual spacing, auto insertion for custom layouts and patch update installation remain to be tested.

## 0.3.0
- Morphe Gradle buildAndroid + full patcher smoke test on same original input: SUCCESS.
- Patcher reported three of 996 classes changed. Independent DEX parsing: 996 classes retained.
- Inspected generated OSC 133 dispatch, scroll hook, resize/reset/clear/alternate-screen invalidation, new per-instance fields and native Clipboard dispatcher.
- Bash integration tested in a Linux PTY: C before compound command output, D after stdout and stderr, D status 1 for a failing group. Runtime on Android, screen-coordinate extraction, scroll edge cases, and installation remain untested.
- Visual layout from 0.2.0 unchanged; LAST requires adding the key and the persistent shell hook.

## 0.4.0
- 0.3.0 runtime confirmed by user on Pixel 10a: explicit OSC 133, automatic Bash group output, 100 scrollback rows, no trailing newline, and new session integration.
- Morphe Gradle buildAndroid + full patcher smoke test on same original input: SUCCESS.
- Patcher reported four of 996 classes changed. Independent DEX parsing: 996 classes retained.
- Inspected seven-column default layout, custom LAST insertion, session constructor hook, embedded Bash source (byte-for-byte identical to source), exact guarded shell source line, and DEX exception handler protecting session start from installation errors.
- Device test (2026-12-21, ivanniks-sudo, Pixel 10a, Android 17): PASS. Installed 0.4.0 over the existing patched app; backed up and removed the explicit extra-keys setting, manual script, and the two Bash startup hooks. After all sessions were closed and Termux reopened, the default buttons were present, the script was recreated (905 bytes), and the guarded source line was restored in both .bashrc and .bash_profile. The properties file still contained no explicit extra-keys setting. LAST returned all eight expected lines of a compound command, including Cyrillic, five numbered stdout lines and the stderr line, with no prompt or command invocation.
- No uninstall or app-data wipe was performed. A completely clean install and exceptional startup arrangements (symlinks, early returns, non-Bash shells, conflicting script names) remain untested.
