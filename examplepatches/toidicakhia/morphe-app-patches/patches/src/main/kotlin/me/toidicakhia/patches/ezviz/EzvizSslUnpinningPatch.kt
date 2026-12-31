package me.toidicakhia.patches.ezviz

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import me.toidicakhia.patches.shared.Constants.EZVIZ_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.EZVIZ_XAPK_COMPATIBILITY
import me.toidicakhia.patches.util.addUserTrustAnchors

private const val PATCH = "Bypass SSL pinning"
private const val NETWORK_SECURITY_CONFIG = "res/xml/network_security_config.xml"
private const val LEGACY_HTTPS_UTILS = "Lcom/videogo/util/HttpsUtils;"
private const val LEGACY_SSL_PARAMS = "Lcom/videogo/util/HttpsUtils\$SSLParams;"
private const val SSL_SOCKET_FACTORY = "Ljavax/net/ssl/SSLSocketFactory;"
private const val X509_TRUST_MANAGER = "Ljavax/net/ssl/X509TrustManager;"

internal data class LegacySslFields(
    val socketFactoryField: String,
    val trustManagerField: String,
    val trustManagerInSslParams: Boolean,
)

internal fun resolveLegacySslFields(httpsUtils: ClassDef, sslParams: ClassDef): LegacySslFields {
    val socketFactoryField = sslParams.fields.singleOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == SSL_SOCKET_FACTORY
    }?.name ?: throw PatchException("$PATCH: $LEGACY_SSL_PARAMS has no SSLSocketFactory field")

    val trustManagerParamField = sslParams.fields.singleOrNull {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == X509_TRUST_MANAGER
    }
    val trustManagerField = trustManagerParamField?.name ?: run {
        httpsUtils.fields.firstOrNull {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.type == X509_TRUST_MANAGER
        }?.name ?: throw PatchException("$PATCH: no X509TrustManager field found on HttpsUtils")
    }

    return LegacySslFields(
        socketFactoryField = socketFactoryField,
        trustManagerField = trustManagerField,
        trustManagerInSslParams = trustManagerParamField != null,
    )
}

private val trustUserCertificatesPatch = patch(description = "Trust user-added certificates") {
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

internal fun MutableMethod.injectLegacySslBeforeBuild(fields: LegacySslFields) {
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
    val trustManagerLoad = if (fields.trustManagerInSslParams) {
        "iget-object v$trustManagerReg, v$sslReg, $LEGACY_SSL_PARAMS->${fields.trustManagerField}:$X509_TRUST_MANAGER"
    } else {
        "sget-object v$trustManagerReg, $LEGACY_HTTPS_UTILS->${fields.trustManagerField}:$X509_TRUST_MANAGER"
    }

    addInstructions(
        buildIndex,
        """
            invoke-static {}, $LEGACY_HTTPS_UTILS->a()$LEGACY_SSL_PARAMS
            move-result-object v$sslReg
            $trustManagerLoad
            iget-object v$sslReg, v$sslReg, $LEGACY_SSL_PARAMS->${fields.socketFactoryField}:$SSL_SOCKET_FACTORY
            invoke-virtual {v$builderReg, v$sslReg, v$trustManagerReg}, Lokhttp3/OkHttpClient${'$'}Builder;->sslSocketFactory($SSL_SOCKET_FACTORY$X509_TRUST_MANAGER)Lokhttp3/OkHttpClient${'$'}Builder;
        """.trimIndent(),
    )
}

@Suppress("unused")
val ezvizSslUnpinningPatch = patch(name = PATCH,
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

        val legacySslFields = resolveLegacySslFields(
            httpsUtils = classDefBy(LEGACY_HTTPS_UTILS),
            sslParams = classDefBy(LEGACY_SSL_PARAMS),
        )
        EzvizLegacyHttpClientConstructorFingerprint.match().method.injectLegacySslBeforeBuild(legacySslFields)
    }
}
