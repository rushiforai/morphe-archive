/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Substitui o "Spoof App Signature" do FTL-Patches (repositório removido do GitHub), que o
 * Video Downloader precisava para abrir sem o erro de integridade comprometida.
 * A mecânica é a mesma do FTL (trocar PackageInfo.CREATOR por um proxy que devolve o
 * certificado original; origem: L-JINBIN/ApkSignatureKillerEx), mas aqui reaproveita a
 * extensão e o encaixe que o repo já usa no Telegraph (Telegraph/SpoofSignatureSupport.kt):
 *  - a extensão é a Lapp/morphe/extension/telegraph/SpoofSignature; (genérica: só tem os
 *    placeholders <package-name> e <certificate> no <clinit>);
 *  - o certificado original vem do próprio APK de entrada (packageMetadata), então não
 *    precisa de opção manual nem do app instalado.
 * O helper do Telegraph tem o SHA-256 fixo dele, por isso esta é uma cópia adaptada (só muda
 * a constante e a mensagem). Se quiser, dá para generalizar o helper original depois.
 *
 * Verificado no 2.7.9: o AndroidManifest declara video.downloader.videodownloader.app.BrowserApp
 * e a cadeia é BrowserApp -> aw0 -> android.app.Application; a raiz (aw0) é quem passa a
 * estender o SpoofSignature.
 */
package app.morphe.patches.videodownloader

import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.security.MessageDigest
import java.security.cert.X509Certificate
import java.util.Base64

private const val APPLICATION_CLASS = "Lvideo/downloader/videodownloader/app/BrowserApp;"
private const val HOST_CLASS = "Lapp/morphe/extension/telegraph/SpoofSignature;"
private const val ANDROID_APPLICATION_CLASS = "Landroid/app/Application;"
private const val PACKAGE_NAME_PLACEHOLDER = "<package-name>"
private const val CERTIFICATE_PLACEHOLDER = "<certificate>"

// SHA-256 do certificado original (C=CN, ST=Henan, O=abishkking, CN=abishkking), lido do
// bloco de assinatura v2 do base.apk do xapk 2.7.9 (SHA-1 953a31b908c5b0eba4e4d366f621f68a9bbd438e). Se o APK de
// entrada já foi reassinado (por exemplo, um build corrigido antes), o patch para aqui com
// uma mensagem clara em vez de gerar um app que falha no aparelho.
private const val VIDEODOWNLOADER_CERTIFICATE_SHA256 =
    "b36e49eccb4c4cb75ce1001a591a79a4a6db77948d9c9cb052cde66389509bda"

private fun PackageMetadata.stockSigningCertificate(): X509Certificate {
    val certificate = signingCertificates.values.flatten().firstOrNull()
        ?: throw PatchException("The app being patched is not signed")

    val sha256 = MessageDigest.getInstance("SHA-256").digest(certificate.encoded)
        .joinToString("") { "%02x".format(it) }
    if (sha256 != VIDEODOWNLOADER_CERTIFICATE_SHA256) {
        throw PatchException(
            "The app being patched is not signed with the expected Video Downloader developer " +
                "certificate ($sha256). Patch the stock APK instead.",
        )
    }
    return certificate
}

private fun MutableMethod.replaceString(placeholder: String, value: String) {
    val index = implementation!!.instructions.indexOfFirst { instruction ->
        instruction.opcode == Opcode.CONST_STRING &&
            ((instruction as ReferenceInstruction).reference as? StringReference)?.string == placeholder
    }
    if (index < 0) throw PatchException("No const-string \"$placeholder\" found in ${definingClass}-><clinit>()V")

    val register = getInstruction<OneRegisterInstruction>(index).registerA
    replaceInstruction(index, "const-string v$register, \"$value\"")
}

private fun BytecodePatchContext.applicationRoot(): MutableClass {
    var classDef = mutableClassDefBy(APPLICATION_CLASS)
    val walked = mutableSetOf(classDef.type)

    while (classDef.superclass != ANDROID_APPLICATION_CLASS) {
        val superclass = classDef.superclass
            ?: throw PatchException("Application hierarchy ended before android.app.Application")
        if (!walked.add(superclass)) throw PatchException("Application hierarchy loops at $superclass")
        classDef = mutableClassDefBy(superclass)
    }
    if (classDef.type == HOST_CLASS) throw PatchException("Application hierarchy already extends $HOST_CLASS")
    return classDef
}

@Suppress("unused")
val videoDownloaderSpoofSignaturePatch = bytecodePatch(
    description = "Fixes the \"integrity compromised\" error on launch by making the app see its original signing certificate after being re-signed.",
    default = true,
) {
    compatibleWith(VIDEODOWNLOADER_COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {
        val certificate = packageMetadata.stockSigningCertificate()

        mutableClassDefBy(HOST_CLASS)
            .methods.single { it.name == "<clinit>" }
            .apply {
                replaceString(PACKAGE_NAME_PLACEHOLDER, packageMetadata.packageName)
                replaceString(CERTIFICATE_PLACEHOLDER, Base64.getEncoder().encodeToString(certificate.encoded))
            }

        applicationRoot().setSuperClass(HOST_CLASS)
    }
}
