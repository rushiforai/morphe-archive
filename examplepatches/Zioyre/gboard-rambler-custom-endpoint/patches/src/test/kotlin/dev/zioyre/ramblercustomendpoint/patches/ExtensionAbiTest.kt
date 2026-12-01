package dev.zioyre.ramblercustomendpoint.patches

import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcodes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

/**
 * Cross-checks the smali the patch injects against the compiled extension (.rve) so a renamed
 * Java method can never produce a NoSuchMethodError inside Gboard.
 */
class ExtensionAbiTest {
    private fun extensionDex(): File? =
        System.getProperty("rce.extensionDex")?.let(::File)?.takeIf { it.isFile }

    @Test
    fun hookEntryPointsAndConfigFieldsExistWithExactSignatures() {
        val dex = extensionDex()
        assumeTrue("extension .rve not built", dex != null)
        val classes = DexFileFactory.loadDexFile(dex!!, Opcodes.forApi(26)).classes.associateBy { it.type }

        fun assertStatic(type: String, name: String, params: List<String>, ret: String) {
            val cls = assertNotNullReturn(classes[type], "missing $type")
            val m = cls.methods.singleOrNull {
                it.name == name && it.parameterTypes.map { p -> p.toString() } == params && it.returnType == ret
            }
            assertNotNull("missing $type->$name", m)
            assertTrue(AccessFlags.STATIC.isSet(m!!.accessFlags) && AccessFlags.PUBLIC.isSet(m.accessFlags))
        }
        assertStatic(RUNTIME_TYPE, "interceptTrigger", listOf("Ljava/lang/Object;"), "Z")
        assertStatic(RUNTIME_TYPE, "onActivate", listOf("Ljava/lang/Object;", "Landroid/view/inputmethod/EditorInfo;"), "V")
        assertStatic(RUNTIME_TYPE, "onDeactivate", listOf("Ljava/lang/Object;"), "V")
        assertStatic(RUNTIME_TYPE, "onAbortVoiceSession", listOf("Ljava/lang/Object;"), "Z")
        assertStatic(PREF_LAUNCHER_TYPE, "maybeLaunch", listOf("Ljava/lang/Object;"), "Z")

        val config = classes.getValue(CONFIG_TYPE)
        val fields = config.staticFields.associate { it.name to it.type }
        val expected = Hooks.configValues(SyntheticTargetsHolder.placeholder).keys
        expected.forEach { key -> assertEquals("config field $key", "Ljava/lang/String;", fields[key]) }
        assertEquals("Z", fields["PATCHED"])
        config.staticFields.forEach { f ->
            assertTrue("${f.name} must be non-final", !AccessFlags.FINAL.isSet(f.accessFlags))
        }

        val activity = classes["Ldev/zioyre/ramblercustomendpoint/CustomEndpointSettingsActivity;"]
        assertEquals("Landroid/app/Activity;", activity?.superclass)
        assertTrue(classes.keys.none { it.startsWith("Landroidx/") || it.startsWith("Lokhttp3/") || it.startsWith("Lkotlin/") })
    }

    private fun <T> assertNotNullReturn(v: T?, msg: String): T {
        assertNotNull(msg, v)
        return v!!
    }
}
