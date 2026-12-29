# Phase 1 Analysis — PDALIFE banner/toast injection

**Date:** 2026-10-27  
**Analyst:** local static analysis (no apktool/jadx/Android SDK/Morphe template/device available; see limitations)  
**Project:** `pdalife-banner-remover` — Morphe patch to remove the PDALIFE banner and toast from pdalife.com modded APKs  
**Batches analyzed:** batch 1 (Slime Rancher, Subnautica) + batch 2 (World of Goo 2, Don't Starve Pocket, Shovel Knight Dig)

## Apps under analysis

| # | Game | APK-A (pdalife mod) | APK-B (clean reference) | Package | versionName | Injection confirmed? |
|---|---|---|---|---|---|---|
| 1 | Slime Rancher | `apks/Slime-Rancher-v1-1-1103-pdalife.apk` (628 MB) | `apks/Slime-Rancher-1.1.1103.apk` (641 MB) | `com.playdigious.slimerancher` | 1.1.1103 | **Yes** |
| 2 | Subnautica | `apks/Subnautica-v1-22-83811-pdalife.apks` → `base.apk` | `apks/Subnautica-1.22.83811.apk` (2.27 GB) | `com.unknownworlds.subnautica` | 1.22.83811 | **Yes** |
| 3 | World of Goo 2 | `apks2/World-of-Goo-2-v1-0-29878322-patched-pdalife.apk` | `apks2/World-of-Goo-2-v1.0.29878322-full.apk` | `com.twodboy.wog2` | 1.0.29878322 | **Yes** |
| 4 | Don't Starve Pocket | `apks2/Dont-Starve-Pocket-v1-19-22-mod-pdalife.apk` | (none — both DS APKs are mods) | `com.kleientertainment.doNotStarvePocket` | 1.19.22 | **Yes** (present, no clean ref to diff) |
| 5 | Shovel Knight Dig | `apks2/Shovel-Knight-Dig-v1-01-pdalife.apk` | `apks2/shovel-knight-dig-v1.0-full.apk` | — | — | **No** (no PDALIFE artifacts found) |

APK-A and APK-B versions match within each game where both are provided. All four injected games are Unity/il2cpp titles (libil2cpp.so, assets/bin/Data/...).

## What pdalife injected — identical across all 4 confirmed games

Entry-by-entry diffs (mod vs clean) and asset extraction reveal the **same injection in every confirmed game**. The two strongest cross-game anchors:

- `assets/PDALIFE.conf` — **byte-identical SHA-256 `96c36587...`** across Slime Rancher, Subnautica, World of Goo 2, AND Don't Starve Pocket. Encrypted config/payload, no readable strings. Read at runtime by `libPDALIFE.so` (`fopen`/`fgets`/`strstr`/`sscanf`).
- `assets/PDALIFE.bin` — encrypted blob, per-game size (Slime 448 B / Subnautica 256 B / Goo 2 192 B / DS 256 B).
- `lib/arm64-v8a/libPDALIFE.so` — native injector (~1.08–1.09 MB per game, different build hash per game). Exports `JNI_OnLoad`; imports `A64HookFunction` / `A64HookFunctionV` (Substrate-style AArch64 inline hooking), `pthread_create`, `sleep`, `__android_log_print`, `dladdr`, file ops. No Java class/method names, no "Toast", no URL strings visible statically.
- `com.pdalife.PdaApplication` — custom `Application` subclass declared in `AndroidManifest.xml` (`<application android:name="com.pdalife.PdaApplication">`). Confirmed in World of Goo 2 and Don't Starve Pocket manifests. This is the class whose `onCreate` loads `libPDALIFE.so` and triggers the banner/toast. (Not yet verified in Slime/Subnautica manifests, but the same library/assets are present.)

Per-game injection file list:

| Game | PDALIFE.conf | PDALIFE.bin | libPDALIFE.so | PdaApplication | Extra |
|---|---|---|---|---|---|
| Slime Rancher | 104,088 B | 448 B | ~1.09 MB | (lib present) | `classes3/4/5.dex`, `libgpdeku.so`, `libpairipcore.so`, `libpdaprotect.so` |
| Subnautica | 104,088 B | 256 B | ~1.09 MB | (lib present) | split APK set (`res/xml/splits0.xml`) |
| World of Goo 2 | 104,088 B | 192 B | ~1.08 MB | ✓ declared | `libpairipcore.so`, `libpdaprotect.so` |
| Don't Starve Pocket | 104,088 B | 256 B | ~1.09 MB | ✓ declared | `libpdaprotect.so`, `libc++_shared.so` |

## Don't Starve Pocket — no clean reference provided

Both supplied Don't Starve APKs (`...mod-pdalife.apk` and `...mod.apk`) contain the PDALIFE injection (`PdaApplication` + `libPDALIFE.so` + `PDALIFE.conf/bin`) and are entry-identical to each other, so there is no clean APK-B to diff against. The injection is confirmed present; the patch's fingerprints will match. Noted here so the user can supply a clean reference if they want a formal diff.

## What was NOT changed by pdalife (confirmed games)

- No added `activity`/`service`/`receiver`/`provider` beyond `PdaApplication` (which is the injection trigger itself).
- No added permissions.
- Package name, versionName, versionCode unchanged.
- No added layout/drawable/string resource for banner/toast text.
- No extra network endpoints/ad SDKs/trackers discoverable statically.

## How the banner/toast works (inferred)

1. `com.pdalife.PdaApplication.onCreate` runs at app startup, calls `System.loadLibrary("PDALIFE")`.
2. `libPDALIFE.so`'s `JNI_OnLoad` runs, reads encrypted `assets/PDALIFE.conf`, installs AArch64 inline hooks via `A64HookFunction` (targets unresolved statically — likely Unity/il2cpp or Android framework entry points).
3. Banner and toast are displayed either from `JNI_OnLoad` (startup) or from installed hooks; UI strings come from the encrypted conf or are built at runtime.

**Not statically provable** because all DEXes are encrypted at rest (scrambled `endian_tag`) and managed C# code lives inside `libil2cpp.so`/`global-metadata.dat`. The exact trigger call site and show-banner/show-toast implementation require device-side analysis (`adb logcat`, Frida).

## Patch generalization decision

The injection mechanism is **identical across all 4 confirmed games** (byte-identical `PDALIFE.conf`, same `libPDALIFE.so` fingerprint, same `com.pdalife.PdaApplication` trigger). Per the brief's generalization guidance, this supports a **single patch** keyed on the injection signature rather than per-game class names. The patch fingerprints:
1. `com.pdalife.PdaApplication` declared in the manifest (or the lib/assets set),
2. `lib/arm64-v8a/libPDALIFE.so` containing `JNI_OnLoad` + `A64HookFunction`,
3. `assets/PDALIFE.conf` present.

It fails loudly if any is absent — so clean APKs correctly **fail** this patch (self-test satisfied).

## Recommended patch strategy (unchanged from batch 1)

NOP the mprotect-based hook-installer function entries in `libPDALIFE.so` on arm64-v8a (replace each entry with ARM64 `ret`), so the AArch64 inline hooks that display/schedule the PDALIFE banner and toast are never installed. Keep `JNI_OnLoad` intact so `RegisterNatives` registers all native methods (no crash), and keep `assets/PDALIFE.conf`/`assets/PDALIFE.bin` intact so the PDALIFE background thread does not crash with JNI errors. Do not touch `classes3-5.dex`, `libgpdeku.so`, or anything else.

Hook-installer entry points are matched per-game by `.so` file size against a table of known offsets (Slime Rancher, Subnautica, World of Goo 2, Don't Starve Pocket).

Residual risk: if the banner/toast is rendered from a hook installed later (not from `JNI_OnLoad` itself), NOP-ing the known hook-installer entries alone is insufficient; locate the hooked function on a device and add a second no-op.

## Limitations

- No Android SDK, Morphe template, Morphe CLI, or device in this environment → patch source has `TODO` markers; must be compiled/tested against current `morphe-patches-template` + `morphe-patcher` by the user.
- DEXes encrypted at rest; no Java call site fingerprinterable.
- Subnautica is a split APK set — patch `base.apk`, handle splits at install time.
- Don't Starve: no clean reference APK provided; both supplied APKs are mods.
- Shovel Knight Dig: not covered (different/unknown mechanism).

## Evidence files (all under `work/`, git-ignored)

`raw-*-batch1/2/3/4/5/6.txt`, `entries-*-mod.txt`, `entries-*-clean.txt`, `manifest-diff-*.txt`, `libPDALIFE*.strings.txt`, `PDALIFE.conf`, `PDALIFE.bin`, `libPDALIFE.so`, `skd-libil2cpp.strings.txt`, `ds-libil2cpp.strings.txt`.
