/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Mesma mecânica do VideoDownloader/VideoDownloaderSpoofSignaturePatch.kt e do Telegraph
 * (troca PackageInfo.CREATOR por um proxy que devolve o certificado original; origem:
 * L-JINBIN/ApkSignatureKillerEx), reaproveitando a extensão genérica
 * Lapp/morphe/extension/telegraph/SpoofSignature; (só tem os placeholders <package-name> e
 * <certificate> no <clinit>). O certificado original vem do próprio APK de entrada.
 *
 * Por que o StickerMaker precisa disso (1.30.80):
 *  - Java: ProOffActivity.onCreate lê PackageInfo.signatures[0].toCharsString(), pega
 *    substring(1967, 1998) e compara com "ebb02313fc1219fb3a0bca948b4475b"; se difere chama
 *    Lpb6;->a() e lança exceção (o app fecha).
 *  - Nativo: libmyapp.so (DeUtils.decryptFile / decrypt) chama checkSignature() e só
 *    descriptografa os assets do app se o hash do certificado bater
 *    (app_signature_hash_code_release_gp); libchk.so também lê PackageInfo.signatures.
 * Todas essas leituras passam por PackageManager.getPackageInfo (inclusive via JNI), então
 * trocar o CREATOR cobre Java e nativo.
 *
 * Verificado no 1.30.80: StickerApplication (manifest) estende android.app.Application
 * diretamente, então ela mesma passa a estender o SpoofSignature.
 */
package app.morphe.patches.stickermaker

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

private const val APPLICATION_CLASS =
    "Lcustomstickermaker/whatsappstickers/personalstickersforwhatsapp/base/StickerApplication;"
private const val HOST_CLASS = "Lapp/morphe/extension/telegraph/SpoofSignature;"
private const val ANDROID_APPLICATION_CLASS = "Landroid/app/Application;"
private const val PACKAGE_NAME_PLACEHOLDER = "<package-name>"
private const val CERTIFICATE_PLACEHOLDER = "<certificate>"

// SHA-256 do certificado original (C=US, ST=California, L=Mountain View, O=Google Inc.,
// OU=Android, CN=Android; SHA-1 ce2dc829029789189411c9ac70a5113a4fbbf443), lido do bloco de
// assinatura v2/v3 do base.apk e do config.xxhdpi.apk do xapk 1.30.80. Se o APK de entrada
// já foi reassinado, o patch para aqui com uma mensagem clara em vez de gerar um app que
// falha no aparelho.
private const val STICKERMAKER_CERTIFICATE_SHA256 =
    "f1063b95e46ade03c234dffb93b484dbcd62594c6a3c50d87ae4c6b385e0d4ea"

private fun PackageMetadata.stockSigningCertificate(): X509Certificate {
    val certificate = signingCertificates.values.flatten().firstOrNull()
        ?: throw PatchException("The app being patched is not signed")

    val sha256 = MessageDigest.getInstance("SHA-256").digest(certificate.encoded)
        .joinToString("") { "%02x".format(it) }
    if (sha256 != STICKERMAKER_CERTIFICATE_SHA256) {
        throw PatchException(
            "The app being patched is not signed with the expected StickerMaker developer " +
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

// Sem `name`: dependência interna. O loader só lista patches com nome, então este some da
// seleção; "Unlock Pro" e "Remove Ads" fazem dependsOn nele (AGENTS.md, "Patch selection").
@Suppress("unused")
val stickerMakerSpoofSignaturePatch = bytecodePatch {
    compatibleWith(STICKERMAKER_COMPATIBILITY)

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
