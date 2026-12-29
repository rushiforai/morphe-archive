package app.template.patches.jooble

import app.morphe.patcher.patch.ApkFileType
import app.template.patches.shared.Constants.JOOBLE_COMPATIBILITY
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JoobleTargetsTest {
    @Test
    fun `compatibility targets the analyzed Jooble builds`() {
        assertEquals("jooble.org", JOOBLE_COMPATIBILITY.packageName)
        assertEquals(ApkFileType.APKS, JOOBLE_COMPATIBILITY.apkFileType)
        val targets = JOOBLE_COMPATIBILITY.targets.associateBy { it.version }
        assertEquals(setOf("1.47.0", "1.49.0", "1.51.0"), targets.keys)
        val target = targets.getValue("1.51.0")
        assertTrue(target.versionCodes.orEmpty().containsValue(295879))
        assertEquals(24, target.minSdk)
        assertEquals(
            "b04f1f3ee9399ec2a19a4d5dfe2d9bfe708726d1a0ad20ab3dd8464d0d66fd5f",
            JOOBLE_COMPATIBILITY.signatures.orEmpty().single(),
        )
        assertTrue(targets.getValue("1.49.0").versionCodes.orEmpty().containsValue(264064))
        assertTrue(targets.getValue("1.47.0").versionCodes.orEmpty().containsValue(247611))
    }
}
