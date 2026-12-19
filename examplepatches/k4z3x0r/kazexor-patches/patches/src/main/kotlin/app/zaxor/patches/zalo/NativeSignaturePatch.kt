/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/NativeSignaturePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / ELF64 PT_LOAD(PF_X) AArch64 native signer patch

package app.zaxor.patches.zalo

import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.zaxor.patches.shared.AArch64ElfScanner
import java.nio.file.Files

private const val NATIVE_UTILS_SO = "lib/arm64-v8a/libnative_utils.so"

internal val nativeSignaturePatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    execute {
        check(NATIVE_UTILS_SO in listApkEntries("lib/arm64-v8a/")) { "Missing $NATIVE_UTILS_SO" }
        val targetPath = resourceFile(NATIVE_UTILS_SO).toPath()
        val elfBytes = Files.readAllBytes(targetPath)
        AArch64ElfScanner.patchSignerFailureReturnsAdaptiveInPlace(elfBytes)
        Files.write(targetPath, elfBytes)
    }
}
