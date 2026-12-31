package me.toidicakhia.patches

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import kotlin.test.*
import me.toidicakhia.patches.cloudflare.warp.WarpCertificatePinnerCheckOkHttpFingerprint
import me.toidicakhia.patches.cloudflare.warp.disableSslPinningPatch
import me.toidicakhia.patches.ezviz.LegacySslFields
import me.toidicakhia.patches.ezviz.ezvizRemoveAdsPatch
import me.toidicakhia.patches.ezviz.ezvizSslUnpinningPatch
import me.toidicakhia.patches.ezviz.injectLegacySslBeforeBuild
import me.toidicakhia.patches.ezviz.resolveLegacySslFields

class SslPatchesMetadataTest {
    @Suppress("UNCHECKED_CAST")
    private fun <T> app.morphe.patcher.Fingerprint.internalGetter(name: String): T =
        javaClass.getMethod(name).invoke(this) as T

    @Test
    fun `warp SSL unpinning stubs OkHttp 4 checkOkHttp and includes user-CA resource patch`() {
        assertTrue(disableSslPinningPatch.dependencies.isNotEmpty(), "Expected user-CA resource dependency")
        assertEquals("Lokhttp3/CertificatePinner;",
            WarpCertificatePinnerCheckOkHttpFingerprint.internalGetter<String?>("getDefiningClass\$morphe_patcher"))
        assertEquals("check\$okhttp",
            WarpCertificatePinnerCheckOkHttpFingerprint.internalGetter<String?>("getName\$morphe_patcher"))
        assertEquals(listOf("Ljava/lang/String;", "Lkotlin/jvm/functions/Function0;"),
            WarpCertificatePinnerCheckOkHttpFingerprint.internalGetter<List<String>?>("getParameters\$morphe_patcher"))
        assertEquals("V",
            WarpCertificatePinnerCheckOkHttpFingerprint.internalGetter<String?>("getReturnType\$morphe_patcher"))
    }

    private val sslParamsClass = "Lcom/videogo/util/HttpsUtils\$SSLParams;"
    private val httpsUtilsClass = "Lcom/videogo/util/HttpsUtils;"
    private val sslSocketFactoryType = "Ljavax/net/ssl/SSLSocketFactory;"
    private val x509TrustManagerType = "Ljavax/net/ssl/X509TrustManager;"

    private fun builderClientMethod(): MutableMethod =
        ImmutableMethod("Lcom/videogo/http/core/client/EzvizHttpClient;", "<init>", emptyList(), "V",
            AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value, null,
            null, MutableMethodImplementation(7)).toMutable().apply {
            // Keep v0, v1, v2 live across build(); hold OkHttpClient.Builder in v3.
            addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    const/4 v1, 0x2
                    const/4 v2, 0x3
                    new-instance v3, Lokhttp3/OkHttpClient${'$'}Builder;
                    invoke-direct {v3}, Lokhttp3/OkHttpClient${'$'}Builder;-><init>()V
                    invoke-virtual {v3}, Lokhttp3/OkHttpClient${'$'}Builder;->build()Lokhttp3/OkHttpClient;
                    move-result-object v3
                    add-int/2addr v0, v1
                    add-int/2addr v0, v2
                    return-void
                """.trimIndent(),
            )
        }

    private fun immutableField(
        owner: String,
        name: String,
        type: String,
        static: Boolean = false,
    ) = ImmutableField(
        owner,
        name,
        type,
        AccessFlags.PUBLIC.value or (if (static) AccessFlags.STATIC.value else 0),
        null,
        null,
        null,
    )

    private fun immutableClass(type: String, fields: List<ImmutableField>) = ImmutableClassDef(
        type,
        AccessFlags.PUBLIC.value,
        null,
        emptyList(),
        null,
        emptyList(),
        fields,
        emptyList(),
    )

    private fun fieldRefs(method: MutableMethod): List<FieldReference> = method.instructions
        .filterIsInstance<ReferenceInstruction>()
        .mapNotNull { it.reference as? FieldReference }

    @Test
    fun `ezviz legacy SSL injection targets builder register before build() using free scratch registers`() {
        val method = builderClientMethod()

        method.injectLegacySslBeforeBuild(LegacySslFields("a", "b", trustManagerInSslParams = true))

        val insns = method.instructions.toList()
        fun indexOfCall(owner: String, name: String): Int = insns.indexOfFirst {
            it is ReferenceInstruction &&
                (it.reference as? MethodReference)?.let { ref ->
                    ref.definingClass == owner && ref.name == name
                } == true
        }

        val initIdx = indexOfCall("Lokhttp3/OkHttpClient\$Builder;", "<init>")
        val sslIdx = indexOfCall("Lokhttp3/OkHttpClient\$Builder;", "sslSocketFactory")
        val buildIdx = indexOfCall("Lokhttp3/OkHttpClient\$Builder;", "build")

        assertTrue(initIdx >= 0 && sslIdx > initIdx && buildIdx > sslIdx)
        assertEquals(-1, indexOfCall("Lokhttp3/OkHttpClient\$Builder;", "hostnameVerifier"),
            "7.6.11+ HttpsUtils has no HostnameVerifier field to install")

        val sslCall = insns[sslIdx] as FiveRegisterInstruction
        assertEquals(3, sslCall.registerC, "sslSocketFactory must invoke on actual builderReg (v3)")

        val liveOrBuilder = setOf(0, 1, 2, 3)
        assertFalse(sslCall.registerD in liveOrBuilder,
            "sslReg (${sslCall.registerD}) must not clobber live/builder regs")
        assertFalse(sslCall.registerE in liveOrBuilder,
            "trustManagerReg (${sslCall.registerE}) must not clobber live/builder regs")
        assertNotEquals(sslCall.registerD, sslCall.registerE, "sslReg and trustManagerReg must be distinct")

        val refs = fieldRefs(method)
        assertTrue(refs.any {
            it.definingClass == sslParamsClass && it.name == "b" && it.type == x509TrustManagerType
        }, "trust manager must come from HttpsUtils\$SSLParams.b")
        assertTrue(refs.any {
            it.definingClass == sslParamsClass && it.name == "a" && it.type == sslSocketFactoryType
        }, "socket factory must come from HttpsUtils\$SSLParams.a")
        assertFalse(refs.any { it.definingClass == httpsUtilsClass && it.type == x509TrustManagerType },
            "must not read the static HttpsUtils trust managers when SSLParams carries one")
    }

    @Test
    fun `ezviz legacy SSL injection falls back to a static HttpsUtils trust manager`() {
        val method = builderClientMethod()

        method.injectLegacySslBeforeBuild(LegacySslFields("a", "a", trustManagerInSslParams = false))

        val refs = fieldRefs(method)
        assertTrue(refs.any {
            it.definingClass == httpsUtilsClass && it.name == "a" && it.type == x509TrustManagerType
        }, "fallback trust manager must be read from HttpsUtils.a")
    }

    @Test
    fun `ezviz legacy SSL field resolution prefers SSLParams fields and falls back to static trust manager`() {
        val httpsUtils = immutableClass(
            httpsUtilsClass,
            listOf(
                immutableField(httpsUtilsClass, "a", sslParamsClass, static = true),
                immutableField(httpsUtilsClass, "b", x509TrustManagerType, static = true),
                immutableField(httpsUtilsClass, "c", x509TrustManagerType, static = true),
            ),
        )
        val sslParamsWithTrustManager = immutableClass(
            sslParamsClass,
            listOf(
                immutableField(sslParamsClass, "a", sslSocketFactoryType),
                immutableField(sslParamsClass, "b", x509TrustManagerType),
            ),
        )
        assertEquals(
            LegacySslFields("a", "b", trustManagerInSslParams = true),
            resolveLegacySslFields(httpsUtils, sslParamsWithTrustManager),
        )

        val sslParamsWithoutTrustManager = immutableClass(
            sslParamsClass,
            listOf(immutableField(sslParamsClass, "a", sslSocketFactoryType)),
        )
        assertEquals(
            LegacySslFields("a", "b", trustManagerInSslParams = false),
            resolveLegacySslFields(httpsUtils, sslParamsWithoutTrustManager),
        )
    }

    @Test
    fun `ezviz legacy SSL injection throws when build() call is missing`() {
        val method = ImmutableMethod("Lcom/videogo/http/core/client/EzvizHttpClient;", "<init>", emptyList(), "V",
            AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value, null,
            null, MutableMethodImplementation(2)).toMutable().apply {
            addInstructions(0, "return-void")
        }

        assertFailsWith<PatchException> {
            method.injectLegacySslBeforeBuild(LegacySslFields("a", "b", trustManagerInSslParams = true))
        }
    }

    @Test
    fun `warp and ezviz patches preserve public metadata contracts`() {
        assertEquals("Disable SSL pinning", disableSslPinningPatch.name)
        assertFalse(disableSslPinningPatch.default)
        assertEquals("Bypass SSL pinning", ezvizSslUnpinningPatch.name)
        assertFalse(ezvizSslUnpinningPatch.default)
        assertEquals("Remove ads", ezvizRemoveAdsPatch.name)
        assertTrue(ezvizRemoveAdsPatch.default)
    }
}
