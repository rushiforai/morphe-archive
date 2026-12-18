/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * O Tradutor só traduz online com a assinatura original embutida nas leituras de
 * PackageManager: qualquer APK reassinado (inclusive repack sem patch nenhum, e o original
 * reassinado com chave debug — ambos testados no aparelho) recebe HTTP 400 do servidor e
 * os avisos "GTR_Languages: shortName=null" no init, ou seja, a busca de metadados de idioma
 * e a tradução são amarradas ao certificado de assinatura.
 *
 * Reaproveita a extensão genérica e o encaixe que o repo já usa no Snaptube/Telegraph
 * (SnaptubeSpoofSignaturePatch.kt):
 *  - a extensão é a Lapp/morphe/extension/telegraph/SpoofSignature; (genérica: só tem os
 *    placeholders <package-name> e <certificate> no <clinit>); ela troca o
 *    PackageInfo.CREATOR (e, se preciso, faz wrap do binder do PackageManager) para devolver
 *    o certificado original em toda leitura de assinatura no processo — inclusive o Cronet
 *    via Play Services, que roda dentro do processo do app;
 *  - o certificado original vem do próprio APK de entrada (packageMetadata), então não
 *    precisa de opção manual nem do app instalado.
 *
 * Verificado no 10.47.83 (versionCode 701187762): o AndroidManifest declara
 * com.google.android.apps.translate.TranslateApplication e a cadeia dela é resolvida em
 * tempo de patch até a raiz que estende android.app.Application (Lhwq; e cia.).
 */
package app.morphe.patches.googletranslate

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.PackageMetadata
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.security.MessageDigest
import java.security.cert.X509Certificate
import java.util.Base64

private const val APPLICATION_CLASS = "Lcom/google/android/apps/translate/TranslateApplication;"
private const val HOST_CLASS = "Lapp/morphe/extension/telegraph/SpoofSignature;"
private const val ANDROID_APPLICATION_CLASS = "Landroid/app/Application;"
private const val PACKAGE_NAME_PLACEHOLDER = "<package-name>"
private const val CERTIFICATE_PLACEHOLDER = "<certificate>"

// SHA-256 do certificado de assinatura do APK oficial 10.47.83 (CN=Unknown,
// OU="Google, Inc", O="Google, Inc"), lido com apksigner no APK da APKMirror usado no
// desenvolvimento. Se o APK de entrada já foi reassinado, o patch para aqui com uma
// mensagem clara em vez de gerar um app que falha no servidor.
private const val GOOGLE_TRANSLATE_CERTIFICATE_SHA256 =
    "3d7a1223019aa39d9ea0e3436ab7c0896bfb4fb679f4de5fe7c23f326c8f994a"

// SHA-1 do mesmo certificado no formato que o supplier do app produz (PackageManagerUtils:
// base16 MAIÚSCULO, sem separador — alfabeto 'A'-'F' direto, sem lower-case).
private const val GOOGLE_TRANSLATE_CERTIFICATE_SHA1 =
    "24BB24C05E47E0AEFA68A58A766179D9B613A600"

// Interceptor Retrofit do Tradutor (com.google.android.libraries.translate.translation.rest):
// adiciona X-Goog-Api-Key (beehive_int, restrita a pacote+certificado), X-Android-Package e
// X-Android-Cert (hash vindo do supplier zkn) a cada request. Com o APK reassinado o hash é
// o do Morphe e o servidor rejeita com HTTP 400. Sobrescrever o registrador do valor logo
// antes da chamada que aplica o header faz o servidor aceitar a chave beehive.
private val certHeaderInterceptorFingerprint = Fingerprint(
    definingClass = "Ltwm;",
    name = "a",
    returnType = "Labsf;",
    parameters = listOf("Labup;"),
    strings = listOf("X-Android-Cert"),
)

private fun PackageMetadata.stockSigningCertificate(): X509Certificate {
    val certificates = signingCertificates.values.flatten()
    if (certificates.isEmpty()) throw PatchException("The app being patched is not signed")

    fun sha256(certificate: X509Certificate): String =
        MessageDigest.getInstance("SHA-256").digest(certificate.encoded)
            .joinToString("") { "%02x".format(it) }

    return certificates.firstOrNull { sha256(it) == GOOGLE_TRANSLATE_CERTIFICATE_SHA256 }
        ?: throw PatchException(
            "The app being patched is not signed with the expected Google Translate " +
                "certificate. Patch the stock APK instead.",
        )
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

// Sem `name`: dependência interna essencial (sem ela a tradução online quebra com qualquer
// reassinatura). O loader só lista patches com nome, então este some da seleção; o patch
// visível faz dependsOn nele (AGENTS.md, "Patch selection").
@Suppress("unused")
val googleTranslateSpoofSignaturePatch = bytecodePatch {
    compatibleWith(GoogleTranslateCompatibility.GOOGLE_TRANSLATE)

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

        // O spoof de PackageInfo acima não basta: o interceptor do Retrofit monta o header
        // X-Android-Cert a partir do supplier, e é esse hash que a chave beehive valida no
        // servidor. Sobrescrever o registrador do valor com o SHA-1 do certificado Google
        // logo antes da chamada que aplica o header no request.
        certHeaderInterceptorFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            var lastString: String? = null
            var insertAt = -1
            var valueRegister = -1
            instructions.forEachIndexed { index, instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference
                if (instruction.opcode == Opcode.CONST_STRING) {
                    lastString = (ref as? StringReference)?.string
                }
                if (insertAt < 0 && ref is MethodReference && ref.definingClass == "Labrv;" &&
                    ref.name == "c" && lastString == "X-Android-Cert"
                ) {
                    insertAt = index
                    valueRegister = (instruction as Instruction35c).registerE
                }
            }
            if (insertAt < 0) {
                throw PatchException("Google Translate: uso do header X-Android-Cert não encontrado em Ltwm;.a")
            }
            addInstructions(
                insertAt,
                "const-string v$valueRegister, \"$GOOGLE_TRANSLATE_CERTIFICATE_SHA1\"",
            )
        }
    }
}
