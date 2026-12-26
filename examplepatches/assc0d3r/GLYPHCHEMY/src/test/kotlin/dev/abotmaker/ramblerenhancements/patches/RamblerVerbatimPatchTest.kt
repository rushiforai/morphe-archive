package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderSparseSwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import dev.jason.gboardpatches.patches.gboard.registry.GboardPublishedPatchCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory

class RamblerVerbatimPatchTest {
    @Test
    fun compatibilityTargets_onlyExpose18_8_3ReleaseNonExperimental() {
        assertEquals(1, TARGET_VERSIONS.size)
        val target = TARGET_VERSIONS.single()
        assertEquals("18.8.3.1022711984-release-arm64-v8a", target.version)
        assertEquals(false, target.isExperimental)
        assertEquals("com.google.android.inputmethod.latin", COMPATIBILITY_GBOARD_18_8_3_RELEASE.packageName)
        assertTrue(verbatimModePatch.dependencies.contains(fullTranscriptChipPatch))
        assertTrue(verbatimModePatch.dependencies.contains(verbatimModeResourcesPatch))
        assertTrue(GboardPublishedPatchCatalog.morpheRegistrations.contains(fullTranscriptChipPatch))
        assertTrue(GboardPublishedPatchCatalog.morpheRegistrations.contains(verbatimModePatch))
    }

    @Test
    fun sessionBundleHook_preservesBranchToReturnObject() {
        val method = ImmutableMethod(
            "Lfiu;",
            "u",
            emptyList(),
            "Landroid/os/Bundle;",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(4),
        ).toMutable()

        method.addInstructionsWithLabels(
            0,
            """
            const/4 v0, 0x1
            const/4 v1, 0x0
            if-nez v0, :empty_ret
            const/4 v2, 0x2
            :empty_ret
            return-object v1
            """.trimIndent(),
        )

        applySessionBundleReturnHook(method)

        val insns = method.implementation!!.instructions.toList()
        val ifNezIdx = insns.indexOfFirst { it.opcode == Opcode.IF_NEZ }
        assertTrue(ifNezIdx >= 0)
        var cu = 0
        val offsetByIdx = IntArray(insns.size)
        val idxByOffset = HashMap<Int, Int>()
        insns.forEachIndexed { idx, insn ->
            offsetByIdx[idx] = cu
            idxByOffset[cu] = idx
            cu += insn.codeUnits
        }
        val oi = insns[ifNezIdx] as OffsetInstruction
        val targetIdx = idxByOffset[offsetByIdx[ifNezIdx] + oi.codeOffset]!!
        val targetRef = (insns[targetIdx] as ReferenceInstruction).reference.toString()
        assertTrue(
            "Branch to empty_ret must land on applyVerbatimSessionPreferences, got $targetRef",
            targetRef.contains("applyVerbatimSessionPreferences"),
        )
        assertEquals(Opcode.MOVE_RESULT_OBJECT, insns[targetIdx + 1].opcode)
        assertEquals(Opcode.RETURN_OBJECT, insns[targetIdx + 2].opcode)
    }

    @Test
    fun deadRegisterScanner_detectsDeadAndLiveAndFailsOnSwitch() {
        val deadMethod = ImmutableMethod(
            "Ljmi;",
            "accept",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(5),
        ).toMutable()
        deadMethod.addInstructionsWithLabels(
            0,
            """
            const/4 v0, 0x1
            const/4 v1, 0x0
            if-nez v0, :apply
            return-void
            :apply
            const/4 v2, 0x2
            return-void
            """.trimIndent(),
        )
        val deadInsns = deadMethod.implementation!!.instructions.toList()
        val guardIdx = deadInsns.indexOfFirst { it.opcode == Opcode.IF_NEZ }
        val foundDead = findDeadLowRegister(deadInsns, guardIdx, 4, excludedRegisters = setOf(0, 1))
        assertNotNull(foundDead)
        assertTrue(foundDead!! in setOf(2, 3, 4))

        // When all low registers v0..v1 are read on reachable paths -> returns null
        val liveMethod = ImmutableMethod(
            "Ljmi;",
            "acceptLive",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            MutableMethodImplementation(2),
        ).toMutable()
        liveMethod.addInstructionsWithLabels(
            0,
            """
            const/4 v0, 0x1
            const/4 v1, 0x0
            if-nez v0, :ok
            return-void
            :ok
            if-eqz v1, :exit
            return-void
            :exit
            return-void
            """.trimIndent(),
        )
        val liveInsns = liveMethod.implementation!!.instructions.toList()
        val liveGuard = liveInsns.indexOfFirst { it.opcode == Opcode.IF_NEZ }
        assertNull(findDeadLowRegister(liveInsns, liveGuard, 1))

        // Switch instruction fails loud
        val switchInsns = liveInsns + BuilderSparseSwitchPayload(emptyList())
        var threw = false
        try {
            findDeadLowRegister(switchInsns, 0, 1, failOnSwitch = true)
        } catch (_: PatchException) {
            threw = true
        }
        assertTrue("Expected PatchException when switch payload is present", threw)
    }

    @Test
    fun preferenceXmlInjection_placesSwitchCorrectlyAndIsIdempotent() {
        val ramblerXml = """
            <PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android">
                <androidx.preference.PreferenceCategory>
                    <SwitchPreferenceCompat android:key="existing_switch" />
                    <Preference android:key="other" />
                </androidx.preference.PreferenceCategory>
            </PreferenceScreen>
        """.trimIndent()
        val ramblerDoc = parseXml(ramblerXml)
        insertVerbatimInRamblerVoiceTypingXml(ramblerDoc, "@drawable/drawable_0x7f080411")
        insertVerbatimInRamblerVoiceTypingXml(ramblerDoc, null)
        val cat = ramblerDoc.documentElement.childElements().first()
        val catChildren = cat.childElements()
        assertEquals(3, catChildren.size)
        assertEquals(VF_VERBATIM_MODE_KEY, catChildren[1].getAttributeNS(ANDROID_NS, "key"))
        assertEquals("@drawable/drawable_0x7f080411", catChildren[1].getAttributeNS(ANDROID_NS, "icon"))

        val jetsonXml = """
            <PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android">
                <Preference android:key="clear_all" />
                <androidx.preference.PreferenceCategory>
                    <Preference android:key="help" />
                </androidx.preference.PreferenceCategory>
            </PreferenceScreen>
        """.trimIndent()
        val jetsonDoc = parseXml(jetsonXml)
        insertVerbatimInJetsonVoiceXml(jetsonDoc, null)
        insertVerbatimInJetsonVoiceXml(jetsonDoc, "@drawable/should_not_duplicate")
        val rootChildren = jetsonDoc.documentElement.childElements()
        assertEquals(3, rootChildren.size)
        assertEquals(VF_VERBATIM_MODE_KEY, rootChildren[1].getAttributeNS(ANDROID_NS, "key"))
        assertEquals("", rootChildren[1].getAttributeNS(ANDROID_NS, "icon"))
    }

    private fun parseXml(xml: String) = DocumentBuilderFactory.newInstance().apply {
        isNamespaceAware = true
    }.newDocumentBuilder().parse(ByteArrayInputStream(xml.toByteArray(Charsets.UTF_8)))
}
