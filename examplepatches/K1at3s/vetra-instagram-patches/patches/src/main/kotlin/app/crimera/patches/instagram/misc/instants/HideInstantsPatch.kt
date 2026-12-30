/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.instagram.misc.instants

import app.crimera.patches.instagram.misc.settings.settingsPatch
import app.crimera.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.crimera.patches.instagram.utils.Constants.PATCHES_DESCRIPTOR
import app.crimera.patches.instagram.utils.Constants.USER_SESSION_CLASS
import app.crimera.patches.instagram.utils.enableSettings
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel

private const val HIDE_INSTANTS = "$PATCHES_DESCRIPTOR/instants/HideInstants;->hide()Z"

// Instagram 459.1.0.56.68 (386514750): the two rollout flags its Instants check reads.
private const val INSTANTS_FLAG = 0x810558000018c6L
private const val INSTANTS_SECOND_FLAG = 0x810bf900004470L

/**
 * Instagram's one (UserSession, boolean) check answering a boolean that reads both flags. On 459.1 it
 * is an instance method (LX/04hW;->A0Z), so the fingerprint does not require static.
 */
private object InstantsGate : Fingerprint(
    parameters = listOf(USER_SESSION_CLASS, "Z"),
    returnType = "Z",
    filters = listOf(
        literal(INSTANTS_FLAG),
        literal(INSTANTS_SECOND_FLAG),
    ),
)

@Suppress("unused")
val hideInstantsPatch = patch(
    name = "Hide Instants",
    description = "Takes the stack of Instants out of your messages and the camera's Instants mode. " +
        "Starts off. Turn it on in Vetra settings > Instants.",
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    dependsOn(settingsPatch)

    execute {
        val method = InstantsGate.match().method
        // The check answers no at once while the switch is on, the answer an account without Instants gets.
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $HIDE_INSTANTS
                move-result v0
                if-eqz v0, :ask
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("ask", method.getInstruction(0)),
        )
        enableSettings("hideInstants")
    }
}
