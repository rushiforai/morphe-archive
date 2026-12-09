package dev.zioyre.ramblercustomendpoint.patches

import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import dev.zioyre.ramblercustomendpoint.patches.DexTestSupport.instructionDump
import dev.zioyre.ramblercustomendpoint.patches.DexTestSupport.signature
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

/**
 * Runs the production resolver + hooks against the real Gboard base APKs when they are available
 * locally (`.test-assets/` is gitignored, so CI skips these tests). Each supported build has its
 * own pinned expectations so a silent mis-resolution on either one fails loudly.
 */
class RealApkVerificationTest {
    private class Expect(
        val dir: String,
        val ext: String,
        val trigger: String,
        val activate: String,
        val deactivate: String,
        val abort: String,
        val pcn: String,
        val pcnImpl: String,
        val uiManager: String,
        val uiState: String,
        /** Native UI classes that must stay byte-identical (called, never modified). */
        val untouched: List<String>,
        val config: Map<String, String>,
    )

    companion object {
        private val E_18_5_4 = Expect(
            dir = "xapk-extracted", ext = "fhv", trigger = "C", activate = "I", deactivate = "hj", abort = "x",
            pcn = "pcn", pcnImpl = "pcg", uiManager = "fkj", uiState = "fkw",
            untouched = listOf("Loki;", "Lkrm;", "Lktd;", "Lfkj;", "Lflj;", "Lfku;", "Lfln;", "Lflb;", "Lfkw;"),
            config = mapOf(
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
        )

        private val E_18_8_3 = Expect(
            dir = "xapk-1883", ext = "fiu", trigger = "C", activate = "L", deactivate = "hp", abort = "y",
            pcn = "pfg", pcnImpl = "pez", uiManager = "flt", uiState = "fmg",
            untouched = listOf("Lflt;", "Lfmg;"),
            config = mapOf(
                "AGENTIC_CLASS" to "fiu", "AGENTIC_TRIGGER_METHOD" to "C", "AGENTIC_CONTEXT_FIELD" to "b",
                "AGENTIC_PCN_PROVIDER_METHOD" to "w", "AGENTIC_UI_MANAGER_FIELD" to "c",
                "UI_MANAGER_GET_STATE_METHOD" to "h", "PCN_CLASS" to "pfg", "PCN_COMMIT_TEXT_METHOD" to "r",
                "PCN_SET_COMPOSING_TEXT_METHOD" to "E", "PCN_FINISH_COMPOSING_METHOD" to "b",
                "PCN_TEXT_BEFORE_CURSOR_METHOD" to "L", "PCN_TEXT_AFTER_CURSOR_METHOD" to "K",
                "PCN_SELECTED_TEXT_METHOD" to "J", "PCN_GET_EDITOR_INFO_METHOD" to "l",
                "PREF_CONTEXT_FIELD" to "j", "PREF_INTENT_FIELD" to "s",
                "UI_STATE_CLASS" to "fmg", "UI_MANAGER_SET_STATE_METHOD" to "A",
                "UI_MANAGER_SPEECH_LEVEL_METHOD" to "z", "AGENTIC_ABORT_METHOD" to "y",
            ),
        )

        private val cache = HashMap<String, List<ClassDef>?>()

        private fun load(e: Expect): List<ClassDef>? = cache.getOrPut(e.dir) {
            val f = listOf("../.test-assets/${e.dir}", ".test-assets/${e.dir}")
                .map { File(it, "com.google.android.inputmethod.latin.apk") }
                .firstOrNull { it.isFile } ?: return@getOrPut null
            val container = DexFileFactory.loadDexContainer(f, Opcodes.forApi(26))
            container.dexEntryNames.flatMap { container.getEntry(it)!!.dexFile.classes }
        }
    }

    @Test fun resolver_18_5_4() = checkResolver(E_18_5_4)

    @Test fun resolver_18_8_3() = checkResolver(E_18_8_3)

    @Test fun hooks_18_5_4() = checkHooks(E_18_5_4)

    @Test fun hooks_18_8_3() = checkHooks(E_18_8_3)

    private fun checkResolver(e: Expect) {
        val all = load(e)
        assumeTrue("Gboard APK not present in .test-assets/${e.dir}", all != null)
        val t = DynamicResolver.resolveAll(ListClassIndex(all!!))
        assertEquals("L${e.ext};", t.agentic.extensionClass.type)
        assertEquals("${e.trigger}()Z", t.agentic.triggerMethod.signature())
        assertEquals("${e.activate}(Landroid/view/inputmethod/EditorInfo;)V", t.agentic.activateMethod.signature())
        assertEquals("${e.deactivate}()V", t.agentic.deactivateMethod?.signature())
        assertEquals("L${e.pcn};", t.inputConnection.pcnType)
        assertEquals("L${e.pcnImpl};", t.inputConnection.wrapperImplType)
        assertEquals("I()V", t.preference.performClickMethod.signature())
        assertEquals(true, t.imeConstructor != null)
        with(t.nativeUi!!) {
            assertEquals("L${e.uiManager};", uiManagerType)
            assertEquals("L${e.uiState};", stateEnumType)
            assertEquals("${e.abort}()V", abortMethod?.signature())
        }
        // Every reflective name the extension uses at runtime.
        assertEquals(e.config, Hooks.configValues(t))
    }

    private fun checkHooks(e: Expect) {
        val all = load(e)
        assumeTrue("Gboard APK not present in .test-assets/${e.dir}", all != null)
        val index = ListClassIndex(all!!)
        val ext = "L${e.ext};"
        val watched = listOf(ext, "Landroidx/preference/Preference;") + e.untouched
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
                "$ext->${e.trigger}()Z",
                "$ext->${e.activate}(Landroid/view/inputmethod/EditorInfo;)V",
                "$ext->${e.deactivate}()V",
                "$ext->${e.abort}()V",
                "Landroidx/preference/Preference;->I()V",
            ),
            changed,
        )
        if (e === E_18_5_4) {
            // GboardWu v4.5.0-fingerprinted methods are untouched.
            GBOARDWU_PROTECTED_METHODS.forEach { ref ->
                assertEquals(ref, true, changed.none { it.startsWith("$ref(") })
            }
        }
        DexTestSupport.assertBranchesValid(DexTestSupport.roundTrip(t.agentic.extensionClass))
        DexTestSupport.assertBranchesValid(DexTestSupport.roundTrip(index.mutable(DynamicResolver.ANDROIDX_PREFERENCE_TYPE)))
    }
}
