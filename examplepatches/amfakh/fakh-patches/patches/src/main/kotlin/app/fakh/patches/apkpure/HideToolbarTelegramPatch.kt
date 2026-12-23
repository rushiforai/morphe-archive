/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.apkpure

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Fills the app detail toolbar once the page has loaded, reading the community button the server sent. R8 merges this
 * callback with unrelated ones into one class, so it is found by that read; the response class itself also reads it.
 */
private val toolbarCommunityFingerprint = Fingerprint(
    name = "run",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(fieldAccess(name = "communityEnter")),
)

internal val hideToolbarTelegramPatch = bytecodePatch {
    execute {
        val method = toolbarCommunityFingerprint.method
        val read = toolbarCommunityFingerprint.instructionMatches.first().index
        val register = (method.getInstruction(read) as OneRegisterInstruction).registerA
        if (register > 15) throw PatchException("APKPure: community button register is too high.")
        // Without a community entry the toolbar keeps its share icon.
        method.addInstructions(read + 1, "const/4 v$register, 0x0")
    }
}
