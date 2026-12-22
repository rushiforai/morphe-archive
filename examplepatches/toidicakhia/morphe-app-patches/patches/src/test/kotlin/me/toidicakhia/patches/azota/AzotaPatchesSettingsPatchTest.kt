package me.toidicakhia.patches.azota

import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction31c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class AzotaPatchesSettingsPatchTest {
    private companion object {
        const val WEBVIEW_TYPE =
            "Lcom/pichillilorenzo/flutter_inappwebview_android/webview/in_app_webview/InAppWebView;"
        const val UCC_TYPE =
            "Lcom/pichillilorenzo/flutter_inappwebview_android/types/UserContentController;"
        const val PLUGIN_SCRIPT_TYPE =
            "Lcom/pichillilorenzo/flutter_inappwebview_android/types/PluginScript;"
    }

    @Test
    fun `patchMetadataTargetsAzota9_7_3And9_7_2`() {
        assertEquals("Patches settings", azotaPatchesSettingsPatch.name)
        assertTrue(azotaPatchesSettingsPatch.default)
        assertFalse(azotaPatchesSettingsPatch.name!!.contains("Morphe", ignoreCase = true))

        val compat = assertNotNull(azotaPatchesSettingsPatch.compatibility)
            .single { it.packageName == AzotaConstants.PACKAGE_NAME }
        assertTrue(compat.targets.any { it.version == "9.7.3" })
        assertTrue(compat.targets.any { it.version == "9.7.2" })
        assertTrue(azotaPairIpBypassPatch in azotaPatchesSettingsPatch.dependencies)
        assertTrue(azotaSettingsInitPatch in azotaPatchesSettingsPatch.dependencies)
    }

    @Test
    fun `settings builds are marked with or without the optional Firebase flag`() {
        assertEquals(5, azotaSettingsBuildFlags(firebaseSpoofApplied = false))
        assertEquals(7, azotaSettingsBuildFlags(firebaseSpoofApplied = true))
    }

    @Test
    fun `prepareAndAddUserScriptsUses8RegisterHelperAtIndex0BeforeP0Clobber`() {
        val uccFieldRef = ImmutableFieldReference(WEBVIEW_TYPE, "userContentController", UCC_TYPE)
        val initialScriptsFieldRef = ImmutableFieldReference(WEBVIEW_TYPE, "initialUserOnlyScripts", "Ljava/util/List;")

        val classDef = ImmutableClassDef(
            WEBVIEW_TYPE,
            AccessFlags.PUBLIC.value,
            "Landroid/webkit/WebView;",
            null,
            null,
            null,
            listOf(
                ImmutableField(
                    WEBVIEW_TYPE,
                    "userContentController",
                    UCC_TYPE,
                    AccessFlags.PUBLIC.value,
                    null,
                    null,
                    null,
                ),
                ImmutableField(
                    WEBVIEW_TYPE,
                    "initialUserOnlyScripts",
                    "Ljava/util/List;",
                    AccessFlags.PUBLIC.value,
                    null,
                    null,
                    null,
                ),
            ),
            listOf(
                ImmutableMethod(
                    WEBVIEW_TYPE,
                    "prepareAndAddUserScripts",
                    emptyList(),
                    "V",
                    AccessFlags.PUBLIC.value,
                    null,
                    null,
                    ImmutableMethodImplementation(
                        3,
                        listOf(
                            // Simulates real-APK 007e clobbering p0 (v2) with initialUserOnlyScripts.
                            ImmutableInstruction22c(Opcode.IGET_OBJECT, 2, 2, initialScriptsFieldRef),
                            ImmutableInstruction10x(Opcode.RETURN_VOID),
                        ),
                        null,
                        null,
                    ),
                ),
            ),
        )

        val webViewClass = MutableClass(classDef)
        val prepareMethod = webViewClass.methods.single { it.name == "prepareAndAddUserScripts" }

        injectSettingsUserScriptHelper(webViewClass, prepareMethod)

        assertEquals(3, prepareMethod.implementation!!.registerCount)
        val prepareInsns = prepareMethod.implementation!!.instructions
        assertEquals(Opcode.INVOKE_STATIC, prepareInsns[0].opcode)
        val callRef = (prepareInsns[0] as ReferenceInstruction).reference as MethodReference
        assertEquals(WEBVIEW_TYPE, callRef.definingClass)
        assertEquals("azotaAddSettingsScript", callRef.name)
        assertEquals(listOf(WEBVIEW_TYPE), callRef.parameterTypes.map { it.toString() })
        assertEquals("V", callRef.returnType)
        assertEquals(2, (prepareInsns[0] as FiveRegisterInstruction).registerC)
        assertEquals(Opcode.IGET_OBJECT, prepareInsns[1].opcode)

        val helper = webViewClass.methods.single { it.name == "azotaAddSettingsScript" }
        val expectedFlags = AccessFlags.PRIVATE.value or AccessFlags.STATIC.value
        assertEquals(expectedFlags, helper.accessFlags and expectedFlags)
        assertEquals(listOf(WEBVIEW_TYPE), helper.parameterTypes.map { it.toString() })
        assertEquals("V", helper.returnType)
        assertEquals(8, helper.implementation!!.registerCount)

        val helperInsns = helper.implementation!!.instructions
        val uccLoadIdx = helperInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.IGET_OBJECT &&
                ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                    it.definingClass == uccFieldRef.definingClass &&
                        it.name == uccFieldRef.name &&
                        it.type == uccFieldRef.type
                } == true
        }
        val newScriptIdx = helperInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.NEW_INSTANCE &&
                ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type == PLUGIN_SCRIPT_TYPE
        }
        val initRangeIdx = helperInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_DIRECT_RANGE &&
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.definingClass == PLUGIN_SCRIPT_TYPE && it.name == "<init>"
                } == true
        }
        val addScriptIdx = helperInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                    it.definingClass == UCC_TYPE && it.name == "addPluginScript"
                } == true
        }

        assertTrue(uccLoadIdx >= 0, "helper must load userContentController field")
        assertTrue(newScriptIdx > uccLoadIdx, "userContentController must be loaded into p0 (v7) before new-instance PluginScript")
        assertEquals(7, (helperInsns[uccLoadIdx] as OneRegisterInstruction).registerA)
        assertEquals(0, (helperInsns[newScriptIdx] as OneRegisterInstruction).registerA)

        assertTrue(initRangeIdx > newScriptIdx, "helper must call PluginScript.<init> via invoke-direct/range")
        val initRange = helperInsns[initRangeIdx] as RegisterRangeInstruction
        assertEquals(0, initRange.startRegister)
        assertEquals(7, initRange.registerCount)

        assertTrue(addScriptIdx > initRangeIdx, "helper must invoke UserContentController.addPluginScript")
        val addCall = helperInsns[addScriptIdx] as FiveRegisterInstruction
        assertEquals(7, addCall.registerC)
        assertEquals(0, addCall.registerD)

        val originStrings = helperInsns
            .filter { it.opcode == Opcode.CONST_STRING }
            .map { ((it as ReferenceInstruction).reference as StringReference).string }
        assertTrue("https://azota.vn" in originStrings, "helper must restrict PluginScript to apex domain")
        assertTrue("https://*.azota.vn" in originStrings, "helper must restrict PluginScript to azota subdomains")
        val newSetIdx = helperInsns.indexOfFirst { insn ->
            insn.opcode == Opcode.NEW_INSTANCE &&
                ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type == "Ljava/util/HashSet;"
        }
        assertTrue(newSetIdx in (uccLoadIdx + 1) until initRangeIdx, "HashSet origin rules must be created before PluginScript.<init>")
        assertEquals(6, (helperInsns[newSetIdx] as OneRegisterInstruction).registerA)
    }

    @Test
    fun `firebaseCertSpoofDetectionChecksLeadingConstString`() {
        val spoofed = ImmutableMethod(
            "LTestCertHelper;",
            "getSha1",
            emptyList(),
            "[B",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(
                2,
                listOf(
                    ImmutableInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(AzotaConstants.PACKAGE_NAME)),
                    ImmutableInstruction10x(Opcode.RETURN_VOID),
                ),
                null,
                null,
            ),
        )
        val stockSha1 = ImmutableMethod(
            "LTestCertHelper;",
            "getSha1",
            emptyList(),
            "[B",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(
                2,
                listOf(
                    ImmutableInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference("SHA1")),
                    ImmutableInstruction10x(Opcode.RETURN_VOID),
                ),
                null,
                null,
            ),
        )
        val emptyReturn = ImmutableMethod(
            "LTestCertHelper;",
            "getSha1",
            emptyList(),
            "[B",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(
                1,
                listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                null,
                null,
            ),
        )

        val jumboSpoofed = ImmutableMethod(
            "LTestCertHelper;",
            "getSha1",
            emptyList(),
            "[B",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(
                2,
                listOf(
                    ImmutableInstruction31c(Opcode.CONST_STRING_JUMBO, 0, ImmutableStringReference(AzotaConstants.PACKAGE_NAME)),
                    ImmutableInstruction10x(Opcode.RETURN_VOID),
                ),
                null,
                null,
            ),
        )

        assertTrue(isFirebaseCertSpoofPresent(spoofed))
        assertTrue(isFirebaseCertSpoofPresent(jumboSpoofed))
        assertFalse(isFirebaseCertSpoofPresent(stockSha1))
        assertFalse(isFirebaseCertSpoofPresent(emptyReturn))
    }
}
