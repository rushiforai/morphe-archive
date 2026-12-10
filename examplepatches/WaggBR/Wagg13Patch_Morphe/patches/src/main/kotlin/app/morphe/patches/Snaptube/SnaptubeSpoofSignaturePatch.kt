/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * O Snaptube confere a própria assinatura pelas APIs normais do Android
 * (PackageManager/PackageInfo) e exibe a tela "Por favor instale o Oficial
 * Snaptube" quando o resultado não bate com o certificado embutido no código
 * (ver NavigationManager.exitForCrack / CipherUtil.notifyCrackNative). Reaproveita
 * a extensão genérica e o encaixe que o repo já usa no Telegraph e no Video
 * Downloader (Telegraph/SpoofSignatureSupport.kt e VideoDownloader/
 * VideoDownloaderSpoofSignaturePatch.kt):
 *  - a extensão é a Lapp/morphe/extension/telegraph/SpoofSignature; (genérica:
 *    só tem os placeholders <package-name> e <certificate> no <clinit>);
 *  - o certificado original vem do próprio APK de entrada (packageMetadata),
 *    então não precisa de opção manual nem do app instalado.
 *
 * Verificado no 7.63.0.76330810 (certificado CN=wandoujia, confirmado como a
 * versão oficial distribuída pela APKPure): o AndroidManifest declara
 * com.snaptube.premium.app.PhoenixApplication e a cadeia é PhoenixApplication ->
 * BaseApplication -> DyApplication -> android.app.Application; a raiz
 * (DyApplication) é quem passa a estender o SpoofSignature.
 */
package app.morphe.patches.snaptube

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

private const val APPLICATION_CLASS = "Lcom/snaptube/premium/app/PhoenixApplication;"
private const val HOST_CLASS = "Lapp/morphe/extension/telegraph/SpoofSignature;"
private const val ANDROID_APPLICATION_CLASS = "Landroid/app/Application;"
private const val PACKAGE_NAME_PLACEHOLDER = "<package-name>"
private const val CERTIFICATE_PLACEHOLDER = "<certificate>"

// SHA-256 do certificado original (CN=wandoujia, OU=wandoujia, O=wandoulabs, L=beijing,
// C=CN), lido direto do APK 7.63.0.76330810 (APKPure, listado como "Official"). Se o APK de
// entrada já foi reassinado (por exemplo, um build corrigido antes), o patch para aqui com
// uma mensagem clara em vez de gerar um app que falha no aparelho.
private const val SNAPTUBE_CERTIFICATE_SHA256 =
    "1bb6854e6a5dac4c08afde8167ac513bc994d9e7775a795c8b882fded334fe9e"

private fun PackageMetadata.stockSigningCertificate(): X509Certificate {
    val certificate = signingCertificates.values.flatten().firstOrNull()
        ?: throw PatchException("The app being patched is not signed")

    val sha256 = MessageDigest.getInstance("SHA-256").digest(certificate.encoded)
        .joinToString("") { "%02x".format(it) }
    if (sha256 != SNAPTUBE_CERTIFICATE_SHA256) {
        throw PatchException(
            "The app being patched is not signed with the expected Snaptube developer " +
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
// seleção; os patches visíveis fazem dependsOn nele (AGENTS.md, "Patch selection").
@Suppress("unused")
val snaptubeSpoofSignaturePatch = bytecodePatch {
    compatibleWith(SNAPTUBE_COMPATIBILITY)

    dependsOn(snaptubeSpoofOfficialPatch)
    dependsOn(snaptubeDisableCrackScreenPatch)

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
