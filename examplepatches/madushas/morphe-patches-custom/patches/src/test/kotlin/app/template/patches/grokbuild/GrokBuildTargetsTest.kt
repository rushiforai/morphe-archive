package app.template.patches.grokbuild

import app.template.patches.grokbuild.settings.grokBuildMorpheSettingsPatch
import app.template.patches.shared.Constants.GROK_BUILD_COMPATIBILITY
import app.template.patches.shared.Constants.GROK_COMPATIBILITY
import com.android.tools.smali.dexlib2.AccessFlags
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GrokBuildTargetsTest {
    @Test
    fun `Grok Build is a separate compatibility identity`() {
        assertEquals("Grok Build", GROK_BUILD_COMPATIBILITY.name)
        assertEquals("ai.x.grok.build", GROK_BUILD_COMPATIBILITY.packageName)
        assertNotEquals(GROK_COMPATIBILITY.packageName, GROK_BUILD_COMPATIBILITY.packageName)
        assertEquals(
            setOf("cdcb47a648c4cd50ada612b4ad849cb85feeb4e660b02de95d06e41d88f25829"),
            GROK_BUILD_COMPATIBILITY.signatures,
        )
        val target = GROK_BUILD_COMPATIBILITY.targets.single()
        assertEquals("0.6.0", target.version)
        assertEquals(2751, target.versionCodes.orEmpty().values.single())
        assertEquals(28, target.minSdk)
    }

    @Test
    fun `Morphe settings patch is registered for Grok Build`() {
        assertEquals("Morphe settings", grokBuildMorpheSettingsPatch.name)
        assertEquals(true, grokBuildMorpheSettingsPatch.default)
    }
}
