/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/history/KeepDeletedLocketsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor keep deleted History moments policy

package app.zaxor.patches.locket.history

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketPolicyKernel
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.guardObjectReturnAtStringMatch

private const val SQL_HISTORY_DELETE_EXISTS =
    "SELECT EXISTS(SELECT 1 FROM history_actions WHERE kind = 'delete' AND moment = ?)"

private const val SQL_HISTORY_DELETED_LIST =
    "SELECT moment FROM history_actions WHERE kind = 'delete'"

private val historyDeleteExistsFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf(SQL_HISTORY_DELETE_EXISTS),
)

private val historyDeletedListFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf(SQL_HISTORY_DELETED_LIST),
)

/**
 * Registers the `KEEP_DELETED_LOCKETS` policy so locally cached History moments remain accessible
 * even after the original sender deletes them.
 */
internal val keepDeletedLocketsPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        LocketPolicyKernel.bindFeaturePolicy(PatchFeatureId.KEEP_DELETED_LOCKETS)

        // Native 2.2.3+ Room DB anti-delete hooks for `history_actions` (zero hardcoded obfuscated IDs).
        // Guard strictly at each SQL `const-string` site rather than method index 0, because R8 merges
        // Room SQLite Function1 lambdas with unrelated Compose/ViewModel lambdas via `switch (this.a)` (#155).
        historyDeleteExistsFingerprint.methodOrNull?.let { m ->
            mutableClassDefBy(m.definingClass).methods
                .firstOrNull { it.name == m.name && it.parameterTypes == m.parameterTypes }
                ?.guardObjectReturnAtStringMatch(
                    PatchFeatureId.KEEP_DELETED_LOCKETS,
                    SQL_HISTORY_DELETE_EXISTS,
                    "Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;",
                )
        }
        historyDeletedListFingerprint.methodOrNull?.let { m ->
            mutableClassDefBy(m.definingClass).methods
                .firstOrNull { it.name == m.name && it.parameterTypes == m.parameterTypes }
                ?.guardObjectReturnAtStringMatch(
                    PatchFeatureId.KEEP_DELETED_LOCKETS,
                    SQL_HISTORY_DELETED_LIST,
                    null,
                )
        }
    }
}
