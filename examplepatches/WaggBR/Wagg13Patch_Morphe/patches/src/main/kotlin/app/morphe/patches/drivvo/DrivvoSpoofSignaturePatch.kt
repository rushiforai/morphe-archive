package app.morphe.patches.drivvo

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

/*
 * Mesma mecânica do StickerMakerSpoofSignaturePatch e do Telegraph deste repo
 * 99d0f41e): troca PackageInfo.CREATOR por um proxy que devolve o certificado
 * Lapp/morphe/extension/telegraph/SpoofSignature; (placeholders <package-name>
 * e <certificate> no <clinit>). O certificado original vem do APK de entrada.
 *
 * Por que o Drivvo 14.3 precisa: o PairIP valida o certificado em três lugares
 * — VM nativa (libpairipcore.so, via StartupLauncher.launch() no <clinit> do
 * AppApplication), SignatureCheck.verifyIntegrity (Java, attachBaseContext) e
 * o servidor (validaAssinaturaPirata). Sem spoof, o APK reassinado pelo Morphe
 * falha nos três. Trocar o CREATOR cobre as leituras via PackageManager,
 * inclusive as feitas via JNI pelo código nativo (mesmo caso do StickerMaker).
 *
 * Hierarquia no 14.3 (manifest): com.pairip.application.Application ->
 * br.com.ctncardoso.ctncar.inc.AppApplication -> android.app.Application.
 * A raiz (AppApplication) passa a estender o SpoofSignature; o <clinit> dele
 * roda antes do StartupLauncher.launch() do próprio AppApplication e instala
 * o proxy antes de qualquer leitura de assinatura.
 *
 * Testado no Moto G6 Play (2026-12-11): o spoof SOZINHO não basta — o VM
 * nativo lê o certificado direto do APK e morre com o mesmo SIGSEGV. Ele só
 * entra combinado com o DrivvoDisablePairipPatch (não iniciar o VM + noop em
 * checkLicense), que cobre o lado Java/servidor. Ver docs/drivvo-notes.md.
 */

private const val APPLICATION_CLASS = "Lcom/pairip/application/Application;"
private const val HOST_CLASS = "Lapp/morphe/extension/telegraph/SpoofSignature;"
private const val ANDROID_APPLICATION_CLASS = "Landroid/app/Application;"
private const val PACKAGE_NAME_PLACEHOLDER = "<package-name>"
private const val CERTIFICATE_PLACEHOLDER = "<certificate>"

// SHA-256 do certificado original (CN=Cristian Cardoso, OU=CTNCardoso), lido do
// apksigner --print-certs do base.apk 14.3 e do expectedSignature do
// com.pairip.SignatureCheck (Base64 do mesmo digest). Se o APK de entrada já
// foi reassinado, o patch para aqui com mensagem clara.
private const val DRIVVO_CERTIFICATE_SHA256 =
    "0c398f86c23b93a48012f499edd93642820b163121863f1be8954f59386de1d3"

private fun PackageMetadata.stockSigningCertificate(): X509Certificate {
    val certificate = signingCertificates.values.flatten().firstOrNull()
        ?: throw PatchException("The app being patched is not signed")

    val sha256 = MessageDigest.getInstance("SHA-256").digest(certificate.encoded)
        .joinToString("") { "%02x".format(it) }
    if (sha256 != DRIVVO_CERTIFICATE_SHA256) {
        throw PatchException(
            "The app being patched is not signed with the expected Drivvo developer " +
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
// seleção; "Unlock premium" faz dependsOn nele (AGENTS.md, "Patch selection").
@Suppress("unused")
val drivvoSpoofSignaturePatch = bytecodePatch {
    compatibleWith(DrivvoCompatibility.DRIVVO)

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
