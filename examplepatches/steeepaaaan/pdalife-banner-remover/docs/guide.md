# Guide: Creating a PDALIFE banner/toast patch for a new app

This guide walks you through adding support for a new pdalife-modded app to the
**PDALIFE Banner Remover** patch. You do not need to reimplement the patch logic
— you only need to find the hook-installer offsets in that app's `libPDALIFE.so`
and add them to the offset table.

## Prerequisites

- The modded APK from pdalife.com (APK-A) that contains PDALIFE injection
- A rooted device or emulator with `adb` access (to confirm the app runs patched)
- A disassembler (e.g. Ghidra, IDA, or `objdump`/`readelf`) to inspect `libPDALIFE.so`
- This repo checked out, with Gradle and Android SDK configured

## Overview of the patch strategy

The patch NOPs (replaces with ARM64 `ret`, bytes `c0 03 5f d6`) the entry of each
**mprotect-based hook-installer function** inside `lib/arm64-v8a/libPDALIFE.so`.
Those installers attach the AArch64 inline hooks (`A64HookFunction`) that display
or schedule the PDALIFE banner and toast. With them NOP'd, no hooks are installed,
so no banner or toast appears.

Safeguards built into the patch:
- **`JNI_OnLoad` is left intact** — `RegisterNatives` registers all native methods
  (including `com.android.support.Main.tst()`), so the app does not crash with
  `UnsatisfiedLinkError`.
- **`assets/PDALIFE.conf` and `assets/PDALIFE.bin` are left intact** — valid config
  keeps the PDALIFE background thread from crashing with JNI errors.
- **The `.so` is kept** — `System.loadLibrary("PDALIFE")` still resolves.
- **Fingerprinting** — the patch refuses to run unless `libPDALIFE.so` exports
  `JNI_OnLoad` and imports `A64HookFunction`, and both config assets are present.
  Clean APKs and apps without PDALIFE injection fail loudly.

## Step 1: Verify PDALIFE injection

Confirm the app actually uses the PDALIFE injector (not a different branding
mechanism). Check the modded APK for:

| Artifact | Path in APK | What to look for |
|----------|-------------|------------------|
| Injector library | `lib/arm64-v8a/libPDALIFE.so` | Exports `JNI_OnLoad`, imports `A64HookFunction` / `A64HookFunctionV` |
| Config asset | `assets/PDALIFE.conf` | Encrypted config (~104 KB, byte-identical across games) |
| Blob asset | `assets/PDALIFE.bin` | Per-game encrypted blob (192–448 bytes) |
| Trigger | `AndroidManifest.xml` | `<application android:name="com.pdalife.PdaApplication">` (may be present) |

Quick check from a decoded APK or directly from the APK zip:

```bash
unzip -l modded.apk | grep -i pdalife
unzip -p modded.apk lib/arm64-v8a/libPDALIFE.so | strings | grep -E "JNI_OnLoad|A64HookFunction"
```

If all three artifacts (`libPDALIFE.so`, `PDALIFE.conf`, `PDALIFE.bin`) are present,
the app uses the same injection as the 4 confirmed games and this patch strategy
will work.

## Step 2: Find hook-installer offsets in `libPDALIFE.so`

You need the virtual address (== file offset, since PT_LOAD maps 0x0 → 0x0) of each
hook-installer function entry. These are the functions that call `mprotect` +
`memcpy` to install `A64HookFunction` inline hooks.

### Method A: Disassemble and find `mprotect`+`memcpy` callers

1. Extract `lib/arm64-v8a/libPDALIFE.so` from the modded APK.
2. Disassemble it (e.g. `objdump -d -a libPDALIFE.so` or Ghidra).
3. Find functions that call `mprotect` and `memcpy` (PLT entries).
4. The callers of those are the hook-installers. Note their entry addresses.
5. Verify each entry starts with a standard ARM64 prologue:
   `sub sp, sp, #imm` (encoding `0xD1000000` with mask `0xFFC003FF`).

### Method B: Find `A64HookFunction` call sites

1. In the disassembly, find calls to `A64HookFunction` / `A64HookFunctionV`.
2. Trace back to the function that sets up the hook (calls `mprotect`+`memcpy`
   then branches to the trampoline).
3. That function's entry address is a hook-installer offset.

### Verify each offset

Each offset must:
- Be 4-byte aligned
- Start with `sub sp, sp, #imm` prologue (mask `0xFFC003FF` == `0xD1000000`)
- Be inside `libPDALIFE.so` (offset + 4 <= file size)

## Step 3: Get the `.so` file size

The offset table is keyed by `libPDALIFE.so` file size (unique per game/build):

```bash
unzip -p modded.apk lib/arm64-v8a/libPDALIFE.so | wc -c
```

Record the exact byte count.

## Step 4: Add the entry to the offset table

Open `patches/src/main/kotlin/app/morphe/patches/pdalife/RemovePdalifeBrandingPatch.kt`
and add a new entry to `HOOK_INSTALLER_OFFSETS`:

```kotlin
private val HOOK_INSTALLER_OFFSETS: Map<Int, List<Int>> = mapOf(
    // ... existing entries ...
    // NewGame 1.2.3 — libPDALIFE.so = 1234567 bytes
    1234567 to listOf(0x8xxxxx, 0x8yyyyy),
)
```

Replace `1234567` with the actual file size and `0x8xxxxx, 0x8yyyyy` with the
hook-installer entry addresses you found (one per hook-installer function).

## Step 5: Add `compatibleWith` declaration (optional but recommended)

If you want Morphe Manager to offer the patch for this app, add a
`compatibleWith` block inside the `resourcePatch { ... }` in the same file:

```kotlin
compatibleWith(
    Compatibility(
        name = "New Game",
        packageName = "com.example.newgame",
        apkFileType = ApkFileType.APK,
        targets = listOf(AppTarget(version = "1.2.3"))
    )
)
```

Without `compatibleWith`, the patch is universal (shown for any app) but will
fail loudly at patch time if the `.so` file size isn't in the table.

## Step 6: Build and test

```bash
./gradlew :patches:buildAndroid
```

This produces `patches/build/libs/patches-<version>.mpp`.

Test with the Morphe desktop tool or Morphe Manager:

1. Patch the modded APK with the `.mpp`
2. Install on device (uninstall existing copy first — signature changes)
3. Launch, wait for cold start (~40s for Unity games)
4. Confirm: no banner, no toast, no crash, app stable 60+ seconds
5. Check `adb logcat` for `AndroidRuntime`, `FATAL`, `VerifyError`,
   `ClassNotFoundException`, `UnsatisfiedLinkError` — should be none
6. Background/resume: app should resume without crash

## Confirmed games (offset table reference)

| Game | Version | `.so` size | Hook-installer offsets |
|------|---------|------------|------------------------|
| Slime Rancher | 1.1.1103 | 1,087,480 | `0x8bb9c`, `0x8bfbc` |
| Don't Starve Pocket | 1.19.22 | 1,087,528 | `0x8bbd4`, `0x8bff4`, `0x8d0a0` |
| World of Goo 2 | 1.0.29878322 | 1,081,448 | `0x8b624` |
| Subnautica | 1.22.83811 | 1,088,744 | `0x8c09c`, `0x8c4bc`, `0x8d568` |

## If the patch fails loudly

The patch throws `PatchException` with a clear message if:

| Message | Cause |
|---------|-------|
| `Missing lib/arm64-v8a/libPDALIFE.so — not a PDALIFE-modded APK` | App doesn't have the injector library |
| `libPDALIFE.so does not export JNI_OnLoad` | Wrong/incomplete `.so` |
| `libPDALIFE.so does not import A64HookFunction` | Not the PDALIFE injector |
| `Missing assets/PDALIFE.conf` or `Missing assets/PDALIFE.bin` | Config assets absent |
| `Unknown .so size NNNNN — cannot determine hook installer offsets` | `.so` size not in table — add it per Steps 2–4 |
| `Hook installer at 0xNNNNNN is not a function prologue — offset mismatch` | Wrong offset — re-verify with disassembly |

These are intentional: the patch never silently modifies an app it doesn't understand.

## Related files

- `patches/src/main/kotlin/app/morphe/patches/pdalife/RemovePdalifeBrandingPatch.kt` — patch source + offset table
- `docs/analysis.md` — Phase 1 analysis of PDALIFE injection across confirmed games
- `docs/findings.md` — findings report (what was injected, what was neutralized)
- `scripts/verify-release.sh` — end-to-end release verification script
- `README.md` — user guide for applying the patch in Morphe Manager
