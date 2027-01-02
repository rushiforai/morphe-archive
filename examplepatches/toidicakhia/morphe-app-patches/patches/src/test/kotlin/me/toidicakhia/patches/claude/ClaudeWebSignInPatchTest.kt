package me.toidicakhia.patches.claude

import kotlin.test.*
import me.toidicakhia.patches.claude.system.claudeWebSignInPatch

class ClaudeWebSignInPatchTest {

    @Test
    fun `patch metadata targets Claude and is enabled by default`() {
        assertEquals("Web sign-in", claudeWebSignInPatch.name)
        assertTrue(claudeWebSignInPatch.default)
        val description = claudeWebSignInPatch.description
        assertNotNull(description)
        assertTrue(description.contains("single Sign in button"))
        assertTrue(description.contains("header"))
        val compat = claudeWebSignInPatch.compatibility
        assertNotNull(compat)
        assertTrue(compat.any { it.packageName == "com.anthropic.claude" })
    }
}
