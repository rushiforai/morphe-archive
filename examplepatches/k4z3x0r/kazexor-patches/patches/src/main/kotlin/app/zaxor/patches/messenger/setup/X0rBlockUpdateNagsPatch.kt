/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/setup/X0rBlockUpdateNagsPatch.kt
// Kotlin / Morphe Patcher 2.7 / Clean-room Play Core & InAppUpdater nag blocker

package app.zaxor.patches.messenger.setup

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_SETUP
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.WAVE7_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags

private const val IN_APP_UPDATER = "Lcom/facebook/messenger/app/update/InAppUpdater;"

@Suppress("unused")
val x0rBlockUpdateNagsPatch = bytecodePatch(
    name = "Silence Messenger in-app update prompts",
    description = "Suppresses Messenger's in-app Play Core update prompts so your patched installation runs without update nags. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_SETUP)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_BLOCK_UPDATE_NAGS)

        val updaterCls = mutableClassDefByOrNull(IN_APP_UPDATER)
            ?: throw PatchException("X0R Block update nags: missing $IN_APP_UPDATER")

        var hooks = 0
        updaterCls.methods.filter { m ->
            !AccessFlags.CONSTRUCTOR.isSet(m.accessFlags) &&
                m.implementation != null &&
                (m.returnType == "V" || m.returnType == "Z")
        }.forEach { m ->
            if (m.returnType == "V") {
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $WAVE7_CLASS->shouldBlockInAppUpdates()Z
                        move-result v0
                        if-eqz v0, :zaxor_allow_upd
                        return-void
                        :zaxor_allow_upd
                        nop
                    """.trimIndent(),
                )
            } else {
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $WAVE7_CLASS->shouldBlockInAppUpdates()Z
                        move-result v0
                        if-eqz v0, :zaxor_allow_upd_b
                        const/4 v0, 0x0
                        return v0
                        :zaxor_allow_upd_b
                        nop
                    """.trimIndent(),
                )
            }
            hooks++
        }

        if (hooks == 0) {
            throw PatchException("X0R Block update nags: no hookable methods found in $IN_APP_UPDATER")
        }
    }
}
