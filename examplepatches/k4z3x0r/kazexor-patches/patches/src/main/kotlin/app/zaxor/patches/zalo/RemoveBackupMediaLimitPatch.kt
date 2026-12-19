/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/RemoveBackupMediaLimitPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / KazeXor ZaloPolicyKernel backup age-limit binder

package app.zaxor.patches.zalo

import app.morphe.patcher.patch.patch

private const val BACKUP_MEDIA_LIMIT_KEY = "BACKUP_MEDIA_LIMIT_TIME_DAY"

internal val removeBackupMediaLimitPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.REMOVE_MEDIA_BACKUP_AGE_LIMIT)
        val patchedMethods = ZaloPolicyKernel.zeroStaticIntConfigReaders(
            key = BACKUP_MEDIA_LIMIT_KEY,
            minExpected = 2,
        )
        registerHooks(PatchId.REMOVE_MEDIA_BACKUP_AGE_LIMIT, *patchedMethods.toTypedArray())
    }
}
