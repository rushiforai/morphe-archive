/*
 * Copyright 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 *
 * Ported from the atvTools signature-check targets in hxreborn/morphe-patches
 * (GPL-3.0-only), re-resolved for 2.0.0 build 66.
 */

package dev.hyzor.patches.atvtools.signature

import dev.hyzor.patches.util.AbiTarget
import dev.hyzor.patches.util.NativeCheck

/**
 * Native anti-tamper checks inside atvTools's `liba.so`.
 *
 * The library is obfuscated with control-flow flattening, so each check is matched by the
 * instruction bytes at its decision point rather than a symbol. All patterns are unique in
 * the build 66 library:
 *
 * - `certificateComparison`: the certificate comparison against the embedded signing-cert
 *   constant. The call is replaced so the comparison returns equal (`mov w0,#0` on ARM64,
 *   `xor eax,eax` on x86_64, `movs r0,#0` on ARM32).
 * - `runtimeIntegrityCheck`: the entry point of the runtime check that calls
 *   `steady_clock::now`; its prologue is replaced with a return.
 */
internal object AtvToolsSignatureCheckTarget {
    private const val ARM32_LIBRARY = "lib/armeabi-v7a/liba.so"
    private const val ARM64_LIBRARY = "lib/arm64-v8a/liba.so"
    private const val X86_64_LIBRARY = "lib/x86_64/liba.so"

    val ARM32 = AbiTarget(
        ARM32_LIBRARY,
        listOf(
            NativeCheck(
                "certificateComparison",
                "40 46 08 bf 50 1c a8 f0 ba e5",
                "40 46 08 bf 50 1c 00 20 00 bf",
            ),
            NativeCheck(
                "runtimeIntegrityCheck",
                "f0 b5 03 af 2d e9 00 0f db b0 d6 48 6e 46 d6 4d",
                "70 47 03 af 2d e9 00 0f db b0 d6 48 6e 46 d6 4d",
            ),
        ),
    )

    val ARM64 = AbiTarget(
        ARM64_LIBRARY,
        listOf(
            NativeCheck(
                "certificateComparison",
                "3f 03 00 71 80 16 95 9a 5d 3a 13 94 68 c7 4a f9",
                "3f 03 00 71 80 16 95 9a 00 00 80 52 68 c7 4a f9",
            ),
            NativeCheck(
                "runtimeIntegrityCheck",
                "fd 7b bb a9 fc 0b 00 f9 f8 5f 02 a9 " +
                    "f6 57 03 a9 f4 4f 04 a9 fd 03 00 91 ff c3 0c d1 " +
                    "09 2b 00 90",
                "c0 03 5f d6 fc 0b 00 f9 f8 5f 02 a9 " +
                    "f6 57 03 a9 f4 4f 04 a9 fd 03 00 91 ff c3 0c d1 " +
                    "09 2b 00 90",
            ),
        ),
    )

    val X86_64 = AbiTarget(
        X86_64_LIBRARY,
        listOf(
            NativeCheck(
                "certificateComparison",
                "48 0f 45 fb 48 8d 35 2b 83 62 00 e8 66 e0 57 00",
                "48 0f 45 fb 48 8d 35 2b 83 62 00 31 c0 0f 1f 00",
            ),
            NativeCheck(
                "runtimeIntegrityCheck",
                "48 81 ec f8 01 00 00 48 8d 05 b2 9a 62 00 " +
                    "48 89 84 24 f0 01 00 00",
                "c3 81 ec f8 01 00 00 48 8d 05 b2 9a 62 00 " +
                    "48 89 84 24 f0 01 00 00",
            ),
        ),
    )

    val targetsByVersionCode = mapOf(
        "66" to listOf(ARM32, ARM64, X86_64),
    )

    val targets = targetsByVersionCode.values.flatten()
}
