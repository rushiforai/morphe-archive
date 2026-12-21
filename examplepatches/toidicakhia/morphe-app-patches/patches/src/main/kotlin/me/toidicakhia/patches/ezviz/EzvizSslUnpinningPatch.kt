package me.toidicakhia.patches.ezviz

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import me.toidicakhia.patches.shared.Constants.EZVIZ_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.EZVIZ_XAPK_COMPATIBILITY
import me.toidicakhia.patches.util.addUserTrustAnchors

private const val PATCH = "Bypass SSL pinning"
private const val NETWORK_SECURITY_CONFIG = "res/xml/network_security_config.xml"

private val trustUserCertificatesPatch = resourcePatch(description = "Trust user-added certificates") {
    execute {
        document(NETWORK_SECURITY_CONFIG).use { config ->
            config.addUserTrustAnchors(createIfMissing = false)
        }
    }
}

private fun ReferenceInstruction.isCallTo(owner: String, name: String): Boolean {
    val reference = reference as? MethodReference ?: return false
    return reference.definingClass == owner && reference.name == name
}

internal fun MutableMethod.injectLegacySslBeforeBuild() {
    val buildIndex = instructions.indexOfFirst {
        it is ReferenceInstruction && it.isCallTo("Lokhttp3/OkHttpClient\$Builder;", "build")
    }
    if (buildIndex == -1) {
        throw PatchException("$PATCH: $definingClass-><init> never calls OkHttpClient.Builder.build()")
    }
    val builderReg = (instructions[buildIndex] as? FiveRegisterInstruction)?.registerC
        ?: throw PatchException(
            "$PATCH: $definingClass-><init> OkHttpClient.Builder.build() is not a FiveRegisterInstruction",
        )
    val registerProvider = getFreeRegisterProvider(buildIndex, 2, builderReg)
    val sslReg = registerProvider.getFreeRegister4Bit()
    val trustManagerReg = registerProvider.getFreeRegister4Bit()

    addInstructions(
        buildIndex,
        """
            invoke-static {}, Lcom/videogo/util/HttpsUtils;->a()Lcom/videogo/util/HttpsUtils${'$'}SSLParams;
            move-result-object v$sslReg
            iget-object v$sslReg, v$sslReg, Lcom/videogo/util/HttpsUtils${'$'}SSLParams;->a:Ljavax/net/ssl/SSLSocketFactory;
            sget-object v$trustManagerReg, Lcom/videogo/util/HttpsUtils;->a:Ljavax/net/ssl/X509TrustManager;
            invoke-virtual {v$builderReg, v$sslReg, v$trustManagerReg}, Lokhttp3/OkHttpClient${'$'}Builder;->sslSocketFactory(Ljavax/net/ssl/SSLSocketFactory;Ljavax/net/ssl/X509TrustManager;)Lokhttp3/OkHttpClient${'$'}Builder;
            sget-object v$sslReg, Lcom/videogo/util/HttpsUtils;->b:Ljavax/net/ssl/HostnameVerifier;
            invoke-virtual {v$builderReg, v$sslReg}, Lokhttp3/OkHttpClient${'$'}Builder;->hostnameVerifier(Ljavax/net/ssl/HostnameVerifier;)Lokhttp3/OkHttpClient${'$'}Builder;
        """.trimIndent(),
    )
}

@Suppress("unused")
val ezvizSslUnpinningPatch = bytecodePatch(name = PATCH,
    description = "Bypasses certificate pinning and trusts user-installed certificates for TLS inspection.",
    default = false) {
    compatibleWith(EZVIZ_COMPATIBILITY, EZVIZ_XAPK_COMPATIBILITY)
    dependsOn(ezvizSignatureCheckPatch)
    dependsOn(trustUserCertificatesPatch)

    execute {
        EzvizSslParamsFingerprint.match().method.addInstructions(
            0,
            """
                invoke-static {}, Lcom/ezplayer/http/core/client/HttpsUtils;->getSslSocketFactory()Lcom/ezplayer/http/core/client/HttpsUtils${'$'}SSLParams;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        EzvizHostnameVerifierFingerprint.match().method.returnEarly(true)
        EzvizStreamTlsVerifierFingerprint.match().method.returnEarly(0)
        EzvizVideoTalkTlsVerifierFingerprint.match().method.returnEarly(0)
        OkHttpCertificatePinnerCheckFingerprint.match().method.returnEarly()

        EzvizLegacyHttpClientConstructorFingerprint.match().method.injectLegacySslBeforeBuild()
    }
}
