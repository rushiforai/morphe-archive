package app.template

import org.junit.Assert.assertTrue
import org.junit.Test

class ExtensionDexTest {
    @Test
    fun `shared GmsCore runtime is present in the built extension DEX`() {
        val type = "Lapp/template/extension/extension/GmsCoreSupportPatch;"

        val methods = ExtensionDex.classDef(type).methods.map { it.name to it.returnType }

        assertTrue(methods.contains("checkGmsCore" to "V"))
        assertTrue(methods.contains("getGmsCoreVendorGroupId" to "Ljava/lang/String;"))
        assertTrue(methods.contains("getGmsCorePackageName" to "Ljava/lang/String;"))
        assertTrue(methods.contains("getExtendedAccessPermission" to "Ljava/lang/String;"))
        assertTrue(methods.contains("getOriginalPackageName" to "Ljava/lang/String;"))
    }
}
