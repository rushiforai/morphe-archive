/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.literal
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private object ComposerMaxCharLimitFingerprint : Fingerprint(
    returnType = "I",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        string("features@messages@max_char"),
        literal(10000),
    ),
)

internal val sendLongTextAsFilePatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)
    dependsOn(nativeSignaturePatch, bugLogPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.SEND_LONG_TEXT_AS_FILE)
        check(ComposerMaxCharLimitFingerprint.matchAll(1..1).size == 1)
        val method = ComposerMaxCharLimitFingerprint.method
        val insns = method.implementation!!.instructions.toList()
        val returnIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN }.asReversed()
        check(returnIndices.isNotEmpty()) { "ComposerMaxCharLimitFingerprint has no RETURN" }
        for (retIdx in returnIndices) {
            val reg = (insns[retIdx] as OneRegisterInstruction).registerA
            method.addInstructions(
                retIdx,
                """
                    invoke-static/range {v$reg .. v$reg}, $LONG_TEXT_FILE_SENDER->maxComposerChars(I)I
                    move-result v$reg
                """.trimIndent(),
            )
        }
        registerHooks(PatchId.SEND_LONG_TEXT_AS_FILE, method)
        attachZaxorSettings("attachSendLongTextAsFile")
    }
}
