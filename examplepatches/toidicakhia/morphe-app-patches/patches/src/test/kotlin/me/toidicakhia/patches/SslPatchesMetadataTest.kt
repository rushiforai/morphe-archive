package me.toidicakhia.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import me.toidicakhia.patches.cloudflare.warp.WarpCertificatePinnerCheckOkHttpFingerprint
import me.toidicakhia.patches.cloudflare.warp.disableSslPinningPatch
import me.toidicakhia.patches.ezviz.ezvizRemoveAdsPatch
import me.toidicakhia.patches.ezviz.ezvizSslUnpinningPatch
import me.toidicakhia.patches.ezviz.injectLegacySslBeforeBuild
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class SslPatchesMetadataTest {
    @Suppress("UNCHECKED_CAST")
    private fun <T> app.morphe.patcher.Fingerprint.internalGetter(name: String): T =
        javaClass.getMethod(name).invoke(this) as T

    @Test
    fun `warp SSL unpinning stubs OkHttp 4 checkOkHttp and includes user-CA resource patch`() {
        assertTrue(disableSslPinningPatch.dependencies.isNotEmpty(), "Expected user-CA resource dependency")
        assertEquals(
            "Lokhttp3/CertificatePinner;",
            WarpCertificatePinnerCheckOkHttpFingerprint.internalGetter<String?>("getDefiningClass\$morphe_patcher"),
        )
        assertEquals(
            "check\$okhttp",
            WarpCertificatePinnerCheckOkHttpFingerprint.internalGetter<String?>("getName\$morphe_patcher"),
        )
        assertEquals(
            listOf("Ljava/lang/String;", "Lkotlin/jvm/functions/Function0;"),
            WarpCertificatePinnerCheckOkHttpFingerprint.internalGetter<List<String>?>("getParameters\$morphe_patcher"),
        )
        assertEquals(
            "V",
            WarpCertificatePinnerCheckOkHttpFingerprint.internalGetter<String?>("getReturnType\$morphe_patcher"),
        )
    }

    @Test
    fun `ezviz legacy SSL injection targets builder register before build() using free scratch registers`() {
        val method = ImmutableMethod(
            "Lcom/videogo/http/core/client/EzvizHttpClient;",
            "<init>",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
            null,
            null,
            MutableMethodImplementation(7),
        ).toMutable().apply {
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

        method.injectLegacySslBeforeBuild()

        val insns = method.instructions.toList()
        fun indexOfCall(owner: String, name: String): Int = insns.indexOfFirst {
            it is ReferenceInstruction &&
                (it.reference as? MethodReference)?.let { ref ->
                    ref.definingClass == owner && ref.name == name
                } == true
        }

        val initIdx = indexOfCall("Lokhttp3/OkHttpClient\$Builder;", "<init>")
        val sslIdx = indexOfCall("Lokhttp3/OkHttpClient\$Builder;", "sslSocketFactory")
        val hvIdx = indexOfCall("Lokhttp3/OkHttpClient\$Builder;", "hostnameVerifier")
        val buildIdx = indexOfCall("Lokhttp3/OkHttpClient\$Builder;", "build")

        assertTrue(initIdx >= 0 && sslIdx > initIdx && hvIdx > sslIdx && buildIdx > hvIdx)

        val sslCall = insns[sslIdx] as FiveRegisterInstruction
        val hvCall = insns[hvIdx] as FiveRegisterInstruction
        assertEquals(3, sslCall.registerC, "sslSocketFactory must invoke on actual builderReg (v3)")
        assertEquals(3, hvCall.registerC, "hostnameVerifier must invoke on actual builderReg (v3)")

        val liveOrBuilder = setOf(0, 1, 2, 3)
        assertFalse(sslCall.registerD in liveOrBuilder, "sslReg (${sslCall.registerD}) must not clobber live/builder regs")
        assertFalse(sslCall.registerE in liveOrBuilder, "trustManagerReg (${sslCall.registerE}) must not clobber live/builder regs")
        assertFalse(hvCall.registerD in liveOrBuilder, "hostnameVerifier reg (${hvCall.registerD}) must not clobber live/builder regs")
        assertNotEquals(sslCall.registerD, sslCall.registerE, "sslReg and trustManagerReg must be distinct")
    }

    @Test
    fun `ezviz legacy SSL injection throws when build() call is missing`() {
        val method = ImmutableMethod(
            "Lcom/videogo/http/core/client/EzvizHttpClient;",
            "<init>",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.CONSTRUCTOR.value,
            null,
            null,
            MutableMethodImplementation(2),
        ).toMutable().apply {
            addInstructions(0, "return-void")
        }

        assertFailsWith<PatchException> {
            method.injectLegacySslBeforeBuild()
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
