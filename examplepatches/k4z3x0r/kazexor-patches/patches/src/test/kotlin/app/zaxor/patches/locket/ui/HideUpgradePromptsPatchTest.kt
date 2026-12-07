// patches/src/test/kotlin/app/zaxor/patches/locket/ui/HideUpgradePromptsPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for HideUpgradePromptsPatch

package app.zaxor.patches.locket.ui

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HideUpgradePromptsPatchTest {
    @Test
    fun `patch metadata, default enabled state, and spoof dependency are configured properly`() {
        assertEquals("Hide upgrade and invite prompts", hideUpgradePromptsPatch.name)
        assertTrue(hideUpgradePromptsPatch.default)
        assertEquals(1, hideUpgradePromptsPatch.compatibility?.size)
        assertEquals("com.locket.Locket", hideUpgradePromptsPatch.compatibility?.single()?.packageName)
        assertTrue(spoofFirebaseCertPatch in hideUpgradePromptsPatch.dependencies)
    }
}
