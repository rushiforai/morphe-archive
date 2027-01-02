/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.shared.misc.installer

import app.morphe.patcher.patch.BytecodePatchBuilder
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.all.misc.installer.MethodCall
import app.morphe.patches.all.misc.installer.installerPackageNameOptionRuns
import app.morphe.patches.all.misc.transformation.filterMapInstruction35c
import app.morphe.patches.all.misc.transformation.transformInstructions

private const val OPTION_CLASS = "Lapp/morphe/extension/shared/patches/InstallerPackageNameOption;"

/**
 * The runtime switch of "Change installer package name", for apps with RVX settings.
 * The queries stay real calls, made by the extension while the switch is off.
 */
internal fun installerPackageNameOptionPatch(
    title: String,
    summary: String,
    block: BytecodePatchBuilder.() -> Unit,
    executeBlock: BytecodePatchContext.() -> Unit,
) = bytecodePatch(title, summary) {
    block()

    execute {
        installerPackageNameOptionRuns.add(this)

        transformInstructions(
            filterMap = { classDef, _, instruction, instructionIndex ->
                filterMapInstruction35c<MethodCall>(
                    "Lapp/morphe/extension",
                    classDef,
                    instruction,
                    instructionIndex,
                )
            },
            transform = { method, entry ->
                val (methodCall, instruction, instructionIndex) = entry
                methodCall.replaceInvokeVirtualWithExtension(
                    OPTION_CLASS,
                    method,
                    instruction,
                    instructionIndex,
                )
            },
        )

        executeBlock()
    }
}
