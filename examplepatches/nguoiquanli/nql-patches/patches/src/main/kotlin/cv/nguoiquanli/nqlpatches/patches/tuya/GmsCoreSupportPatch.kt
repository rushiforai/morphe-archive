/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package cv.nguoiquanli.nqlpatches.patches.tuya.gms

import cv.nguoiquanli.nqlpatches.patches.tuya.shared.Constants.COMPATIBILITY_TUYA_SMART
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.packageMetadata
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/** SHA-1 of each app's signing certificate, which GmsCore presents to Google in place of the patched app's. */
private val SIGNATURES = mapOf("com.tuya.smart" to "7ef97f90295755b6bde1566394a3f64b00b72324")

/**
 * androidx.credentials' CredentialProviderFrameworkImpl.isAvailableOnDevice (Android 14+): the Android Credential
 * Manager routes the Google sign-in to Google's own Play services, which a GmsCore redirect cannot reach. R8 renames
 * the class, so it is found as the no-argument `isAvailableOnDevice` that compares the SDK level with 34.
 */
private object FrameworkCredentialProviderFingerprint : Fingerprint(
    name = "isAvailableOnDevice",
    returnType = "Z",
    parameters = emptyList(),
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            it.opcode == Opcode.CONST_16 && (it as NarrowLiteralInstruction).narrowLiteral == 34
        } == true &&
            method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == "SDK_INT"
            } == true
    },
)

@Suppress("unused")
val gmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = "Makes \"Sign in with Google\" work by signing in through microG RE (GmsCore) instead of Google Play " +
        "services. Needs microG RE installed and signed in to a Google account.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TUYA_SMART)
    category("Feature")
    extendWith("extensions/extension.mpe")
    dependsOn(gmsCoreSupportResourcePatch(SIGNATURES))

    execute {
        redirectToGmsCore(SIGNATURES.getValue(packageMetadata.packageName))

        // Without the framework provider, Credential Manager falls back to its Play services one, which
        // redirectToGmsCore already points at GmsCore.
        FrameworkCredentialProviderFingerprint.method.addInstructions(
            0,
            """
                invoke-static { }, Lcv/nguoiquanli/nqlpatches/extension/tuya/GmsCore;->require()V
                const/4 v0, 0x0
                return v0
            """,
        )
    }
}

