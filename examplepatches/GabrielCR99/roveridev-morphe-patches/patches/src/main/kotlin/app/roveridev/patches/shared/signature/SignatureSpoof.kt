/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.patches.shared.signature

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.Compatibility
import app.roveridev.patches.shared.replaceExtensionStub
import java.util.Base64

internal const val SIGNATURE_SPOOF_CLASS = "Lapp/roveridev/extension/shared/signature/SignatureSpoof;"

/** The app's `Application.attachBaseContext(Context)`, where the spoof is installed. */
internal fun attachBaseContextFingerprint(applicationClass: String) = Fingerprint(
    definingClass = applicationClass,
    name = "attachBaseContext",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * Installs the extension's SignatureSpoof as the first thing the app does,
 * reporting the original certificate of [compatibility].
 */
internal fun installSignatureSpoof(compatibility: Compatibility, applicationClass: String) {
    val certificate = Base64.getEncoder().encodeToString(stockCertificate(compatibility).encoded)

    replaceExtensionStub(
        SIGNATURE_SPOOF_CLASS,
        "originalCertificate",
        registers = 1,
        smali = """
            const-string v0, "$certificate"
            return-object v0
        """,
    )

    attachBaseContextFingerprint(applicationClass).method.addInstruction(
        0,
        "invoke-static { p1 }, $SIGNATURE_SPOOF_CLASS->install(Landroid/content/Context;)V",
    )
}
