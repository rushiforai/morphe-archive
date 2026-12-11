/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/RemoveBackupMediaLimitPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor ZaloPolicyKernel backup age-limit binder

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
