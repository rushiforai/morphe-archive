package me.toidicakhia.patches.claude

import app.morphe.patcher.patch.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import me.toidicakhia.patches.shared.Constants.CLAUDE_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.CLAUDE_XAPK_COMPATIBILITY

class ClaudeCompatibilityTest {

    @Test
    fun `compatibility targets Claude 1_261231_19 for APKS and XAPK bundles`() {
        listOf(CLAUDE_COMPATIBILITY, CLAUDE_XAPK_COMPATIBILITY).forEach { compat ->
            assertEquals("Claude", compat.name)
            assertEquals("com.anthropic.claude", compat.packageName)
            assertEquals(
                setOf("305a1e8a432e5ec0c612b2465359c3b88e3c95d6253599ac6088562b818b64a0"),
                compat.signatures,
            )
            val target = compat.targets.single()
            assertEquals("1.261231.19", target.version)
            assertTrue(assertNotNull(target.versionCodes).values.all { it == 26123119 })
            assertEquals(26, target.minSdk)
        }
        assertEquals(ApkFileType.APKS, CLAUDE_COMPATIBILITY.apkFileType)
        assertEquals(ApkFileType.XAPK, CLAUDE_XAPK_COMPATIBILITY.apkFileType)
    }
}
