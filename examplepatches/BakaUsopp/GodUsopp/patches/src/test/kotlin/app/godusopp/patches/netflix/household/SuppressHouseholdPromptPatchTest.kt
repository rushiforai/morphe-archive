package app.godusopp.patches.netflix.household

import app.godusopp.patches.netflix.shared.Constants
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SuppressHouseholdPromptPatchTest {

    @Test
    fun patchMetadataMatchesNetflixMobileTarget() {
        assertEquals("Suppress Household Prompt", suppressHouseholdPromptPatch.name)
        assertTrue(suppressHouseholdPromptPatch.default)

        val compat = suppressHouseholdPromptPatch.compatibility.orEmpty()
        assertEquals(1, compat.size)

        val netflixCompat = compat.single()
        assertEquals(Constants.COMPATIBILITY_NETFLIX_MOBILE.packageName, netflixCompat.packageName)
        assertEquals("com.netflix.mediaclient", netflixCompat.packageName)
        assertEquals(ApkFileType.APKM, netflixCompat.apkFileType)
        assertEquals(FormFactor.MOBILE, netflixCompat.formFactor)
        assertTrue(
            netflixCompat.targets.any {
                it.version == "9.96.0 build 14 74904" && it.minSdk == 28
            },
        )
    }

    @Test
    fun allNineHouseholdFingerprintsAreDefinedAndDistinct() {
        val fingerprints = listOf(
            ClcsLolomoFetchFingerprint,
            ClcsPlaybackV2FetchFingerprint,
            ClcsPlaybackErrorFetchFingerprint,
            ClcsProfileGateFetchFingerprint,
            ClcsPresentScreenFingerprint,
            LegacyUmaParseFingerprint,
            UmaUtilsEligibilityFingerprint,
            RefreshUserMessageRequestFingerprint,
            PlayerUmaShowFingerprint,
        )

        assertEquals(9, fingerprints.distinct().size)
        fingerprints.forEach { fp ->
            assertNotNull(fp)
            assertFalse("Fingerprint class name should not be blank", fp.javaClass.simpleName.isBlank())
        }
    }

    @Test
    fun filterResumedCheckCastParamPreservesTargetRegisterType() {
        val targetType = ImmutableTypeReference("Lo/evx;")
        val method = MutableMethod(
            ImmutableMethod(
                "Lo/nlg;",
                "e",
                listOf(ImmutableMethodParameter("Ljava/lang/Object;", null, null)),
                "Ljava/lang/Object;",
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                null,
                null,
                ImmutableMethodImplementation(
                    3,
                    listOf(
                        ImmutableInstruction21c(Opcode.CHECK_CAST, 2, targetType),
                        ImmutableInstruction10x(Opcode.RETURN_VOID),
                    ),
                    null,
                    null,
                ),
            ),
        )

        filterResumedCheckCastParam(method)

        val insns = method.implementation!!.instructions
        assertEquals(Opcode.CHECK_CAST, insns[0].opcode)
        assertEquals(Opcode.INVOKE_STATIC, insns[1].opcode)
        assertEquals(Opcode.MOVE_RESULT_OBJECT, insns[2].opcode)
        assertEquals(Opcode.CHECK_CAST, insns[3].opcode)
        assertEquals(2, (insns[3] as OneRegisterInstruction).registerA)
        assertEquals("Lo/evx;", (insns[3] as ReferenceInstruction).reference.toString())
    }
}
