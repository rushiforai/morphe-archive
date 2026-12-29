package app.template

import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExtensionDexTest {
    @Test
    fun `shared GmsCore runtime is present in the built extension DEX`() {
        val type = "Lapp/template/extension/extension/GmsCoreSupportPatch;"

        val methods = ExtensionDex.classDef(type).methods.map { it.name to it.returnType }

        assertTrue(methods.contains("checkGmsCore" to "V"))
        assertTrue(methods.contains("onProcessStart" to "V"))
        assertTrue(methods.contains("shouldShowLocationPermissionNotice" to "Z"))
        assertTrue(methods.contains("isStockGmsPackage" to "Z"))
        assertTrue(methods.contains("getGmsCoreVendorGroupId" to "Ljava/lang/String;"))
        assertTrue(methods.contains("getGmsCorePackageName" to "Ljava/lang/String;"))
        assertTrue(methods.contains("getExtendedAccessPermission" to "Ljava/lang/String;"))
        assertTrue(methods.contains("getOriginalPackageName" to "Ljava/lang/String;"))

        val provider = ExtensionDex.classDef(
            "Lapp/template/extension/extension/GmsCoreInitProvider;",
        )
        assertTrue(provider.methods.any { it.name == "onCreate" })
    }

    @Test
    fun `GmsCore runtime has no stock GMS literal for the DEX rewrite to corrupt`() {
        val classDef = ExtensionDex.classDef("Lapp/template/extension/extension/GmsCoreSupportPatch;")
        val literals = classDef.methods.flatMap { method ->
            val implementation = method.implementation ?: return@flatMap emptyList<String>()
            implementation.instructions.mapNotNull { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference
                (reference as? StringReference)?.string
            }
        }
        assertFalse(literals.any { it.contains("com.google") })
    }
}
