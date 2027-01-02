/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.todaii

import app.fakh.patches.todaii.shared.Constants.COMPATIBILITY_TODAII
import app.fakh.patches.shared.returnTrue
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch

private const val SIGN_IN_RESULT = "Lmobi/eup/jpnews/model/userprofile/SignInResult\$Result;"

/** PrefHelper.isUserPremiumStandard: false when signed out, so the SignInResult getter alone is not enough. R8 renames it every release, so it is found by the getter it calls. */
private object PrefStandardPremiumFingerprint : Fingerprint(
    custom = { _, cls -> cls.sourceFile == "PrefHelper.kt" },
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(methodCall(definingClass = SIGN_IN_RESULT, name = "isUserPremiumStandard")),
)

/** PrefHelper.isUserPremiumAi, found the same way. */
private object PrefAiPremiumFingerprint : Fingerprint(
    custom = { _, cls -> cls.sourceFile == "PrefHelper.kt" },
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(methodCall(definingClass = SIGN_IN_RESULT, name = "isUserPremiumAi")),
)

/** SignInResult.Result.isUserPremiumStandard: also read directly by MainActivity. */
private object ResultStandardPremiumFingerprint : Fingerprint(
    definingClass = "Lmobi/eup/jpnews/model/userprofile/SignInResult\$Result;",
    name = "isUserPremiumStandard",
    returnType = "Z",
    parameters = listOf(),
)

/** SignInResult.Result.isUserPremiumAi. */
private object ResultAiPremiumFingerprint : Fingerprint(
    definingClass = "Lmobi/eup/jpnews/model/userprofile/SignInResult\$Result;",
    name = "isUserPremiumAi",
    returnType = "Z",
    parameters = listOf(),
)

/** The navigation listener closes the app when the account is signed out. */
private object NavigationAccountGuardFingerprint : Fingerprint(
    returnType = "Z",
    strings = listOf("This is a crash"),
)

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Premium unlock",
    description = "Unlocks the client-side Premium and Premium AI checks and removes ads, the Premium upsell sheet and the marketing popup.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TODAII)
    category("Premium")
    dependsOn(hideAdsPatch)

    execute {
        listOf(
            PrefStandardPremiumFingerprint,
            PrefAiPremiumFingerprint,
            ResultStandardPremiumFingerprint,
            ResultAiPremiumFingerprint,
        ).forEach { it.method.returnTrue() }
        val guard = NavigationAccountGuardFingerprint.method
        val finish = guard.instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "finishAffinity"
        }
        if (finish < 4 || guard.instructions[finish - 1].opcode != Opcode.THROW) {
            throw PatchException("Todaii: account guard not found.")
        }
        // Keep the navigation listener running without throwing or closing the activity.
        (finish - 4..finish).forEach { guard.replaceInstruction(it, "nop") }
    }
}
