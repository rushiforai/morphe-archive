/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.apkpure

import app.fakh.patches.apkpure.shared.Constants.COMPATIBILITY_APKPURE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

/** The Me page method that starts the junk scan whenever the page opens (it logs "scanDisk： hasScanned="). */
private val startJunkScanFingerprint = Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(string("scanDisk： hasScanned=")),
)

@Suppress("unused")
val disableAutoScanPatch = patch(
    name = "Disable auto scan",
    description = "Stops the Me page from scanning the storage for junk files every time it opens.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APKPURE)
    category("Privacy")

    execute {
        // Before scanning, the method checks the storage permission and, without it, shows the idle card and returns.
        // Answering "no permission" takes that path and leaves the scan, and the "Scanning..." card, out.
        val method = startJunkScanFingerprint.method
        val check = method.instructions.indexOfFirst {
            it is ReferenceInstruction && it.reference.toString().endsWith("->hasPermissions(Landroid/content/Context;)Z")
        }
        if (check < 0) throw PatchException("APKPure: the junk scan permission check was not found.")
        val result = (method.instructions[check + 1] as OneRegisterInstruction).registerA
        method.addInstructions(check + 2, "const/4 v$result, 0x0")
    }
}
