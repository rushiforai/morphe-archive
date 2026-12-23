/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.github

import app.fakh.patches.github.shared.Constants.COMPATIBILITY_GITHUB
import app.fakh.patches.github.shared.Constants.HIDE_AGE_PROMPT
import app.fakh.patches.shared.classesPrinting
import app.fakh.patches.shared.methodsWith
import app.fakh.patches.shared.register
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.newInstance
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * The main screen asks the Play Age Signals library for access to the user's age range, and Google Play answers with
 * its "is requesting your age range" sheet. The app remembers a "Not now" only until its process ends, so the sheet
 * comes back. The library fails the request without asking when it has no connection to the Play Store, and the app
 * then goes on without an age range.
 */
@Suppress("unused")
val hideAgePromptPatch = patch(
    name = "Hide age range prompt",
    description = "Stops GitHub from asking for your age range through Google Play.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Privacy")
    dependsOn(githubSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        register(HIDE_AGE_PROMPT)
        val request = classesPrinting("AgeSignalsAccessRequest{activity=").singleOrNull()?.type
            ?: throw PatchException("GitHub: the age range request not found")
        // The library's method that takes the request, called where the app creates one.
        val send = methodsWith(newInstance(request)).flatMap { (_, method) -> method.instructions.mapNotNull { it.method } }
            .filter { it.name != "<init>" && it.types == listOf(request) }.distinct().singleOrNull()
            ?: throw PatchException("GitHub: the call that sends the age range request not found")
        mutableClassDefBy(send.definingClass).methods.first { it == send }.apply {
            // It starts by loading the connection and fails the request when that is null.
            val check = instructions.indexOfFirst { it.opcode == Opcode.IF_EQZ || it.opcode == Opcode.IF_NEZ }
            val load = instructions.getOrNull(check - 1)?.takeIf { it.opcode == Opcode.IGET_OBJECT }
                ?: throw PatchException("GitHub: the Play Store connection of the age range request not found")
            val register = (load as OneRegisterInstruction).registerA
            val type = ((load as ReferenceInstruction).reference as FieldReference).type
            addInstructions(
                check,
                """
                    invoke-static/range { v$register .. v$register }, Lapp/fakh/extension/github/AgePrompt;->connection(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$register
                    check-cast v$register, $type
                """,
            )
        }
    }
}
