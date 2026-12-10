/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.linkedin.tracking

import app.fakh.patches.linkedin.shared.Constants.BLOCK_FINGERPRINTING
import app.fakh.patches.linkedin.shared.Constants.COMPATIBILITY_LINKEDIN
import app.fakh.patches.linkedin.shared.Constants.EXTENSION_PACKAGE
import app.fakh.patches.linkedin.shared.settingsPatch
import app.fakh.patches.shared.register
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel

private const val FRAUD_PROTECTION = "Lcom/microsoft/fraudprotection/androidsdk/FraudProtection;"

/** FraudProtection.createInstance(Context, String, String): starts the Microsoft SDK and its config download. */
private object CreateInstanceFingerprint : Fingerprint(
    definingClass = FRAUD_PROTECTION,
    name = "createInstance",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/lang/String;"),
)

/** FraudProtection.send(String, FPCompletionHandler): collects the fingerprint, uploads it and hands it back. */
private object SendFingerprint : Fingerprint(
    definingClass = FRAUD_PROTECTION,
    name = "send",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lcom/microsoft/fraudprotection/androidsdk/FPCompletionHandler;"),
)

/**
 * PreLoginFingerprintingHeaderWebView.createWebView(): a hidden page that fingerprints the device before sign-in.
 * It returns void before 4.1.1282 and the WebView from then on, which its only caller ignores.
 */
private object PreLoginFingerprintFingerprint : Fingerprint(
    definingClass = "Lcom/linkedin/android/antiabuse/preLoginFingerprinting/PreLoginFingerprintingHeaderWebView;",
    name = "createWebView",
)

@Suppress("unused")
val blockFingerprintingPatch = patch(
    name = "Block device fingerprinting",
    description = "Stops the Microsoft Fraud Protection SDK and the hidden pre-sign-in page from collecting and sending a " +
        "device fingerprint.",
    default = true
) {
    compatibleWith(COMPATIBILITY_LINKEDIN)
    category("Chat & privacy")
    dependsOn(settingsPatch)

    execute {
        register(BLOCK_FINGERPRINTING)

        // Both are static and have a free local at entry, so v0 is scratch. createInstance has no handler to answer.
        CreateInstanceFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    const/4 v0, 0x0
                    invoke-static { v0 }, $EXTENSION_PACKAGE/TrackingPatch;->blockFingerprint(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :create
                    return-void
                """,
                ExternalLabel("create", getInstruction(0))
            )
        }
        // Without the page no fingerprint header is saved, and sign-in requests go out without it.
        PreLoginFingerprintFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    const/4 v0, 0x0
                    invoke-static { v0 }, $EXTENSION_PACKAGE/TrackingPatch;->blockFingerprint(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :load
                    ${if (returnType == "V") "return-void" else "const/4 v0, 0x0\n                    return-object v0"}
                """,
                ExternalLabel("load", getInstruction(0))
            )
        }
        SendFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { p1 }, $EXTENSION_PACKAGE/TrackingPatch;->blockFingerprint(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :send
                    return-void
                """,
                ExternalLabel("send", getInstruction(0))
            )
        }
    }
}
