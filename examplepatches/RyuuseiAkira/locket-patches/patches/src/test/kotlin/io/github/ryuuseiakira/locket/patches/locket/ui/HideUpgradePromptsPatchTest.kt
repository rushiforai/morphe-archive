// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/ui/HideUpgradePromptsPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for HideUpgradePromptsPatch

package io.github.ryuuseiakira.locket.patches.locket.ui

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HideUpgradePromptsPatchTest {
    @Test
    fun `patch metadata, opt-in default, and spoof dependency are configured properly`() {
        assertEquals("Hide upgrade and invite prompts", hideUpgradePromptsPatch.name)
        assertFalse(hideUpgradePromptsPatch.default)
        assertEquals(1, hideUpgradePromptsPatch.compatibility?.size)
        assertEquals("com.locket.Locket", hideUpgradePromptsPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in hideUpgradePromptsPatch.dependencies)
    }
}
