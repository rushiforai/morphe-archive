package dev.zioyre.ramblercustomendpoint.patches

import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import dev.zioyre.ramblercustomendpoint.patches.DexTestSupport.instructionDump
import dev.zioyre.ramblercustomendpoint.patches.DexTestSupport.signature
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.BeforeClass
import org.junit.Test
import java.io.File

/**
 * Runs the production resolver + hooks against the real Gboard 18.5.4 base APK when it is
 * available locally (`.test-assets/` is gitignored, so CI skips this test).
 */
class RealApkVerificationTest {
    companion object {
        private var classes: List<ClassDef>? = null

        private fun apk(): File? = listOfNotNull(
            System.getenv("RCE_GBOARD_APK"),
            "../.test-assets/xapk-extracted/com.google.android.inputmethod.latin.apk",
            ".test-assets/xapk-extracted/com.google.android.inputmethod.latin.apk",
        ).map(::File).firstOrNull { it.isFile }

        @BeforeClass
        @JvmStatic
        fun load() {
            val f = apk() ?: return
            val container = DexFileFactory.loadDexContainer(f, Opcodes.forApi(26))
            classes = container.dexEntryNames.flatMap { container.getEntry(it)!!.dexFile.classes }
        }
    }

    @Test
    fun resolverMatchesTheReal18_5_4BuildExactly() {
        val all = classes
        assumeTrue("Gboard 18.5.4 APK not present in .test-assets", all != null)
        val t = DynamicResolver.resolveAll(ListClassIndex(all!!))
        assertEquals("Lfhv;", t.agentic.extensionClass.type)
        assertEquals("C()Z", t.agentic.triggerMethod.signature())
        assertEquals("I(Landroid/view/inputmethod/EditorInfo;)V", t.agentic.activateMethod.signature())
        assertEquals("hj()V", t.agentic.deactivateMethod?.signature())
        assertEquals("b", t.agentic.contextField)
        assertEquals("c", t.agentic.uiManagerField)
        assertEquals("h", t.agentic.uiStateGetter)
        with(t.inputConnection) {
            assertEquals("Lpcn;", pcnType)
            assertEquals("Lpcg;", wrapperImplType)
            assertEquals("u", providerMethod)
            assertEquals("q", commitText)
            assertEquals("E", setComposingText)
            assertEquals("u", finishComposingText)
            assertEquals("L", textBeforeCursor)
            assertEquals("K", textAfterCursor)
            assertEquals("J", selectedText)
            assertEquals("k", editorInfo)
        }
        assertEquals("I()V", t.preference.performClickMethod.signature())
        assertEquals("j", t.preference.contextField)
        assertEquals("s", t.preference.intentField)
        with(t.nativeUi!!) {
            assertEquals("Lfkj;", uiManagerType)
            assertEquals("Lfkw;", stateEnumType)
            assertEquals("x", setStateMethod)
            assertEquals("w", speechLevelMethod)
            assertEquals("x()V", abortMethod?.signature())
        }

        // The Java defaults in CustomEndpointConfig must equal the real 18.5.4 bindings.
        val v = Hooks.configValues(t)
        assertEquals(
            mapOf(
                "AGENTIC_CLASS" to "fhv", "AGENTIC_TRIGGER_METHOD" to "C", "AGENTIC_CONTEXT_FIELD" to "b",
                "AGENTIC_PCN_PROVIDER_METHOD" to "u", "AGENTIC_UI_MANAGER_FIELD" to "c",
                "UI_MANAGER_GET_STATE_METHOD" to "h", "PCN_CLASS" to "pcn", "PCN_COMMIT_TEXT_METHOD" to "q",
                "PCN_SET_COMPOSING_TEXT_METHOD" to "E", "PCN_FINISH_COMPOSING_METHOD" to "u",
                "PCN_TEXT_BEFORE_CURSOR_METHOD" to "L", "PCN_TEXT_AFTER_CURSOR_METHOD" to "K",
                "PCN_SELECTED_TEXT_METHOD" to "J", "PCN_GET_EDITOR_INFO_METHOD" to "k",
                "PREF_CONTEXT_FIELD" to "j", "PREF_INTENT_FIELD" to "s",
                "UI_STATE_CLASS" to "fkw", "UI_MANAGER_SET_STATE_METHOD" to "x",
                "UI_MANAGER_SPEECH_LEVEL_METHOD" to "w", "AGENTIC_ABORT_METHOD" to "x",
            ),
            v,
        )
    }

    @Test
    fun hooksApplyToRealClassesTouchingOnlyIntendedMethods() {
        val all = classes
        assumeTrue("Gboard 18.5.4 APK not present in .test-assets", all != null)
        val index = ListClassIndex(all!!)
        val watched = listOf(
            "Lfhv;", "Landroidx/preference/Preference;", "Loki;", "Lkrm;", "Lktd;",
            // Native Rambler UI classes: called, never modified (RE hooks fkt/fkl, not these).
            "Lfkj;", "Lflj;", "Lfku;", "Lfln;", "Lflb;", "Lfkw;",
        )
        val before = watched.associateWith { type ->
            index.classByType(type)!!.methods.associate { it.signature() to it.instructionDump() }
        }
        val t = DynamicResolver.resolveAll(index)
        applyHooks(t)
        val changed = watched.flatMap { type ->
            val now = index.classByType(type)!!.methods.associate { it.signature() to it.instructionDump() }
            assertEquals("methods added/removed on $type", before.getValue(type).keys, now.keys)
            now.keys.filter { now[it] != before.getValue(type)[it] }.map { "$type->$it" }
        }.toSet()
        assertEquals(
            setOf(
                "Lfhv;->C()Z",
                "Lfhv;->I(Landroid/view/inputmethod/EditorInfo;)V",
                "Lfhv;->hj()V",
                "Lfhv;->x()V",
                "Landroidx/preference/Preference;->I()V",
            ),
            changed,
        )
        // GboardWu-fingerprinted methods are untouched.
        GBOARDWU_PROTECTED_METHODS.forEach { ref ->
            assertEquals(ref, true, changed.none { it.startsWith("$ref(") })
        }
        DexTestSupport.assertBranchesValid(DexTestSupport.roundTrip(t.agentic.extensionClass))
        DexTestSupport.assertBranchesValid(DexTestSupport.roundTrip(index.mutable(DynamicResolver.ANDROIDX_PREFERENCE_TYPE)))
    }
}
