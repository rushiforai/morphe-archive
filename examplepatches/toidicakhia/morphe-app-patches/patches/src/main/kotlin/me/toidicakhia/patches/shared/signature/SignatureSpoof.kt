/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package me.toidicakhia.patches.shared.signature

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.util.getEndEntityCertificate
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import java.security.MessageDigest
import java.security.cert.X509Certificate
import java.util.Base64

internal const val SIGNATURE_SPOOF_CLASS =
    "Lme/toidicakhia/extension/shared/signature/SignatureSpoof;"

/** The app's `Application.attachBaseContext(Context)`, where the spoof is installed. */
internal fun attachBaseContextFingerprint(applicationClass: String) = Fingerprint(
    definingClass = applicationClass,
    name = "attachBaseContext",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * Replaces a stub method of an extension class with a new body.
 *
 * Extension code cannot reference obfuscated app classes, or values only known at patch time,
 * so it declares a stub, and the patch fills it in with smali. The new method keeps the stub's
 * signature and access flags.
 */
private fun replaceExtensionStub(classType: String, methodName: String, registers: Int, smali: String) {
    mutableClassDefBy(classType).apply {
        val stub = methods.single { it.name == methodName }
        methods.remove(stub)
        methods.add(
            ImmutableMethod(
                type,
                stub.name,
                stub.parameters,
                stub.returnType,
                stub.accessFlags,
                null,
                null,
                MutableMethodImplementation(registers),
            ).toMutable().apply { addInstructions(0, smali) },
        )
    }
}

/**
 * The certificate the app was published with, read from the APK being patched.
 *
 * Refuses an APK that is not signed with one of the compatibility's declared certificates:
 * spoofing the certificate of a re-signed APK would spoof the wrong one.
 */
private fun stockCertificate(compatibility: Compatibility): X509Certificate {
    val certificate = getEndEntityCertificate(packageMetadata.signingCertificates)
    val sha256 = MessageDigest.getInstance("SHA-256").digest(certificate.encoded)
        .joinToString("") { "%02x".format(it) }
    val declared = compatibility.signatures.orEmpty()
    if (declared.isNotEmpty() && sha256 !in declared) {
        throw PatchException(
            "This ${compatibility.name} APK is signed with $sha256, not the developer certificate. " +
                "Patch the original APK instead.",
        )
    }
    return certificate
}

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
