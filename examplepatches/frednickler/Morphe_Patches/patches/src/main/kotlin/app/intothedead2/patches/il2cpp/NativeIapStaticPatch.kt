package app.intothedead2.patches.il2cpp

import app.intothedead2.patches.shared.Constants.COMPATIBILITY_INTO_THE_DEAD_2
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patches.all.misc.hex.HexPatchBuilder
import app.morphe.patches.all.misc.hex.hexPatch

/**
 * **Into the Dead 2 — Static Native IAP & VIP Patch (`lib/arm64-v8a/libil2cpp.so`)**
 *
 * Rewrites 12 ARM64 decision points directly inside `libil2cpp.so` at APK patch time — no
 * runtime helper `.so` or Frida hook is required, and VIP/IAP bypasses are active from frame 0.
 *
 * ### Patched Sites (ARM64 file offsets for v1.89.0, `libil2cpp.so` = 72,465,488 bytes)
 * | Site | File Offset | Original Instruction(s) | Replacement | Effect |
 * |------|-------------|-------------------------|-------------|--------|
 * | `verdict` | `0x1D76420` | `tbz w8, #0, ...` (`36000448`) | `nop` | Accept purchase verdict unconditionally |
 * | `rcptst-dr2` | `0x1D76440` | `str w8, [x20, #0x18]` (`B9001A88`) | `str wzr, [x20, #0x18]` | Store receipt status `0` (valid) in DR2 manager |
 * | `rcptst-base` | `0x202832C` | `str w8, [x20, #0x18]` (`B9001A88`) | `str wzr, [x20, #0x18]` | Store receipt status `0` (valid) in base manager |
 * | `complete-gate` | `0x2028BC8` | `ldr w8, [x8, #0x18]` (`B9401908`) | `mov w8, #0` | Pass receipt-complete gate |
 * | `subs-verdict` | `0x202B5F4` | `tbz w0, #0, ...` (`36000520`) | `nop` | Accept subscription verdict unconditionally |
 * | `vip-gate-0/1` | `0x1DC4910` | function prologue | `mov w0, #1 ; ret` | Always report VIP membership active |
 * | `no-expiry` | `0x1DC1C10` | function prologue | `ret` | Prevent VIP expiry sweep from revoking status |
 * | `subs-rewards-0/1` | `0x1DC2930` | function prologue | `mov w0, #1 ; ret` | Unlock subscription reward claims |
 * | `busy-0/1` | `0x20297A0` | function prologue | `mov w0, #0 ; ret` | Never stall store with "busy" state |
 *
 * ### Updating for a New Game Version
 * Run `python3 scripts/verify-anchors.py intothedead2 <path-to-xapk-or-libil2cpp.so>` first.
 * Each 12–24 byte anchor must match **exactly once** (`count == 1`). If an anchor breaks,
 * re-derive its RVA via Il2CppDumper and update both [INTO_THE_DEAD_2_NATIVE_ANCHORS] and the
 * `apps/intothedead2/README.md` offset table.
 */
internal const val INTO_THE_DEAD_2_NATIVE_LIB = "lib/arm64-v8a/libil2cpp.so"

/**
 * Single source of truth for the 12 native ARM64 hex patches, shared by both Morphe's
 * [nativeIapStaticPatch] and the local split-APK [app.intothedead2.PatchRunner].
 */
internal val INTO_THE_DEAD_2_NATIVE_ANCHORS: List<Pair<String, Pair<String, String>>> = listOf(
    "verdict @ 0x1d76420" to (
        "E8 03 00 2A 60 1A 40 F9 48 04 00 36 40 19 00 B4 34 19 00 B4" to
            "E8 03 00 2A 60 1A 40 F9 1F 20 03 D5 40 19 00 B4 34 19 00 B4"
        ),
    "rcptst-dr2 @ 0x1d76440" to (
        "E8 17 9F 1A 08 79 1F 53 88 1A 00 B9 49 18 00 B4 2A 26 01 B0" to
            "E8 17 9F 1A 08 79 1F 53 9F 1A 00 B9 49 18 00 B4 2A 26 01 B0"
        ),
    "rcptst-base @ 0x202832c" to (
        "E8 17 9F 1A 08 79 1F 53 88 1A 00 B9 69 12 00 B4 8A 10 01 F0" to
            "E8 17 9F 1A 08 79 1F 53 9F 1A 00 B9 69 12 00 B4 8A 10 01 F0"
        ),
    "complete-gate @ 0x2028bc8" to (
        "08 11 40 F9 28 44 00 B4 08 19 40 B9 08 21 00 34 69 12 40 F9" to
            "08 11 40 F9 28 44 00 B4 08 00 80 52 08 21 00 34 69 12 40 F9"
        ),
    "subs-verdict @ 0x202b5f4" to (
        "E1 03 1F AA 6C A4 01 94 20 05 00 36 08 11 01 B0 E1 03 13 AA" to
            "E1 03 1F AA 6C A4 01 94 1F 20 03 D5 08 11 01 B0 E1 03 13 AA"
        ),
    "vip-gate-0 @ 0x1dc4910" to (
        "F8 F8 7C 14 A0 CE F6 97 FE 0F 1E F8" to
            "F8 F8 7C 14 A0 CE F6 97 20 00 80 52"
        ),
    "vip-gate-1 @ 0x1dc491c" to (
        "F4 4F 01 A9 F4 3A 01 F0 F3 03 00 AA 88 12 7C 39" to
            "C0 03 5F D6 F4 3A 01 F0 F3 03 00 AA 88 12 7C 39"
        ),
    "no-expiry @ 0x1dc1c10" to (
        "E3 D9 F6 97 E0 D9 F6 97 FE 57 BE A9 F4 4F 01 A9 15 3B 01 D0" to
            "E3 D9 F6 97 E0 D9 F6 97 C0 03 5F D6 F4 4F 01 A9 15 3B 01 D0"
        ),
    "subs-rewards-0 @ 0x1dc2930" to (
        "00 01 40 F9 F4 4F 42 A9 FE 57 41 A9 FF C3 00 91 C0 03 5F D6 FF 03 01 D1" to
            "00 01 40 F9 F4 4F 42 A9 FE 57 41 A9 FF C3 00 91 C0 03 5F D6 20 00 80 52"
        ),
    "subs-rewards-1 @ 0x1dc2948" to (
        "FE 5F 01 A9 F6 57 02 A9 F4 4F 03 A9 14 3B 01 B0" to
            "C0 03 5F D6 F6 57 02 A9 F4 4F 03 A9 14 3B 01 B0"
        ),
    "busy-0 @ 0x20297a0" to (
        "C0 03 5F D6 FC 3A ED 97 FF 43 01 D1" to
            "C0 03 5F D6 FC 3A ED 97 00 00 80 52"
        ),
    "busy-1 @ 0x20297ac" to (
        "FE 67 01 A9 F8 5F 02 A9 F6 57 03 A9 F4 4F 04 A9 F4 27 01 90" to
            "C0 03 5F D6 F8 5F 02 A9 F6 57 03 A9 F4 4F 04 A9 F4 27 01 90"
        ),
)

private val iapSites: HexPatchBuilder.() -> Unit = {
    for ((_, patterns) in INTO_THE_DEAD_2_NATIVE_ANCHORS) {
        val (findHex, replaceHex) = patterns
        findHex asPatternTo replaceHex inFile INTO_THE_DEAD_2_NATIVE_LIB
    }
}

@Suppress("unused")
val nativeIapStaticPatch = rawResourcePatch(
    name = "Native IAP Patch",
    description = "Patches the game's native code directly so purchases and subscriptions " +
        "(including VIP) are approved on your own device, with no helper library loaded at " +
        "runtime.",
    default = true
) {
    compatibleWith(COMPATIBILITY_INTO_THE_DEAD_2)

    dependsOn(hexPatch(block = iapSites))
}
