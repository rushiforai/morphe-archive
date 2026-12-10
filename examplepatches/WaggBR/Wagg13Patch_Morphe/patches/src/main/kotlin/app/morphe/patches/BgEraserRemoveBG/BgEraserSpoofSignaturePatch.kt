/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Mesma mecânica do VideoDownloaderSpoofSignaturePatch (trocar PackageInfo.CREATOR por um proxy
 * que devolve o certificado original; origem: L-JINBIN/ApkSignatureKillerEx), reaproveitando a
 * extensão genérica Lapp/morphe/extension/telegraph/SpoofSignature; (só tem os placeholders
 * <package-name> e <certificate> no <clinit>). O certificado original vem do próprio APK de
 * entrada (packageMetadata), então não precisa de opção manual nem do app instalado.
 *
 * Por que este app PRECISA disso (2.381.110): ele tem uma checagem anti-adulteração espalhada:
 *  - ~25 métodos "c(Context)V" (Lqx4, Laz4, Lfy4, Lgy4...) e ~25 cópias INLINED dentro de
 *    onCreate/o0/W de Activities e Fragments (MainActivity, ImageCutoutActivity, Lae2...);
 *    todas leem PackageInfo.signatures[0].toCharsString(), pegam 31 caracteres hexadecimais em um
 *    deslocamento fixo e comparam com uma constante; se não bate, lançam RuntimeException.
 *    As inlined não dá para neutralizar por método, só deixando a assinatura "original".
 *  - Nativas: libchk.so (getPackageInfo + SHA-1 da assinatura) e libtk.so (checkSignature,
 *    app_signature_hash_code_release; carregada por a/bd/jniutils/TokenUtils) também verificam a
 *    assinatura; o que cada uma faz com o resultado NÃO foi analisado a fundo (só strings). Como
 *    leem pela API Java do PackageManager, o mesmo spoof as cobre.
 * Conferido: as constantes do app ('e236b368db2d70f81a601b11448d63f' em [2606,2637) e
 * '90042d305e034c61591ba7e4276f01e' em [1404,1435) do hex do certificado) batem com o certificado
 * abaixo, ou seja, o APK de entrada é o build original assinado pelo desenvolvedor.
 *
 * O app também recusa um IPackageManager "proxyficado" (vy4.b: Proxy.isProxyClass(mPM) devolve
 * assinatura vazia). O caminho normal da extensão (troca do CREATOR) não mexe em mPM; só o
 * fallback por binder mexe. Se no aparelho o app abrir e crashar logo depois da splash, é por
 * aí; veja o logcat por "System.exit returned normally".
 *
 * Verificado: o AndroidManifest declara
 * com.camerasideas.collagemaker.activity.CollageMakerApplication, que estende direto
 * android.app.Application; ela própria é a raiz que passa a estender o SpoofSignature (o nome
 * simples "CollageMakerApplication" continua na cadeia, que é o que vy4.b procura).
 */
package app.morphe.patches.bgeraserremovebg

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

private const val APPLICATION_CLASS = "Lcom/camerasideas/collagemaker/activity/CollageMakerApplication;"
private const val HOST_CLASS = "Lapp/morphe/extension/telegraph/SpoofSignature;"
private const val ANDROID_APPLICATION_CLASS = "Landroid/app/Application;"
private const val PACKAGE_NAME_PLACEHOLDER = "<package-name>"
private const val CERTIFICATE_PLACEHOLDER = "<certificate>"

// SHA-256 do certificado original (C=US, ST=California, L=Mountain View, O=Google Inc.,
// OU=Android, CN=Android; válido 2020-11-27 a 2050-11-27), lido do bloco de assinatura v2/v3 do
// base.apk e do config.arm64_v8a.apk do xapk 2.381.110 (SHA-1
// 0f5a977468895571556dd3eb596e52b967e6d6a8). Se o APK de entrada já foi reassinado (por exemplo,
// um build corrigido antes), o patch para aqui com uma mensagem clara em vez de gerar um app que
// falha no aparelho.
private const val BGERASER_CERTIFICATE_SHA256 =
    "c4e8271659bc7b8461df0db8a8649557f11cf79a82d644d478c095a0f62a401b"

private fun PackageMetadata.stockSigningCertificate(): X509Certificate {
    val certificate = signingCertificates.values.flatten().firstOrNull()
        ?: throw PatchException("The app being patched is not signed")

    val sha256 = MessageDigest.getInstance("SHA-256").digest(certificate.encoded)
        .joinToString("") { "%02x".format(it) }
    if (sha256 != BGERASER_CERTIFICATE_SHA256) {
        throw PatchException(
            "The app being patched is not signed with the expected Background Eraser developer " +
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
val bgEraserSpoofSignaturePatch = bytecodePatch(
    description = "Fixes the crash on launch",
    default = true,
) {
    compatibleWith(BGERASER_COMPATIBILITY)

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
