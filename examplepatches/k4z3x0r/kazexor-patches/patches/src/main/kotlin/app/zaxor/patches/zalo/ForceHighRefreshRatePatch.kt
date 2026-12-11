/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

internal val forceHighRefreshRatePatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.FORCE_HIGH_REFRESH_RATE, selfReportedHook = true)
        val attach = mainApplicationAttachBaseContext()
        var insertIndex = attachBaseContextSuperIndex(attach) + 1
        if ((attach.implementation!!.instructions.getOrNull(insertIndex) as? ReferenceInstruction)
                ?.reference?.toString() == "$ZAXOR_LOG->install(Landroid/content/Context;)V") {
            insertIndex++
        }
        attach.addInstructions(
            insertIndex,
            "invoke-static {p0}, $HIGH_REFRESH_RATE->install(Landroid/content/Context;)V",
        )
        registerTouched(PatchId.FORCE_HIGH_REFRESH_RATE, attach)
        attachZaxorSettings("attachForceHighRefreshRate")
    }
}
