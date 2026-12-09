/*
 * Copyright (C) 2026 brosssh / Jellyfinsta <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.patches.instagram.misc.signatures

import app.jellyfinsta.patches.instagram.misc.originalsigners.originalSignersPatch
import app.jellyfinsta.patches.instagram.utils.Constants.COMPATIBILITY_INSTAGRAM
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch

private object IsValidSignatureClassFingerprint : Fingerprint(
    strings = listOf("The provider for uri '", "' is not trusted: "),
)

private object IsValidSignatureMethodFingerprint : Fingerprint(
    classFingerprint = IsValidSignatureClassFingerprint,
    parameters = listOf("L", "Z"),
    returnType = "Z",
    filters = listOf(
        methodCall(name = "keySet"),
    ),
)

@Suppress("unused")
val bypassSignatureCheckPatch =
    patch(
        name = "Bypass signature check",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_INSTAGRAM)
        dependsOn(originalSignersPatch)

        execute {
            IsValidSignatureMethodFingerprint.method.addInstructions(
                0,
                """
                const/4 v0, 0x1
                return v0
                """.trimIndent(),
            )
        }
    }
