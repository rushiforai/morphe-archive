// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/ChatGhostModePatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for ChatGhostModePatch

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ChatGhostModePatchTest {
    @Test
    fun `patch metadata, default enabled state, and dependencies are configured properly`() {
        assertEquals("Chat ghost mode", chatGhostModePatch.name)
        assertTrue(chatGhostModePatch.default)
        assertEquals("com.locket.Locket", chatGhostModePatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in chatGhostModePatch.dependencies)
        assertTrue(locketSettingsMenuPatch in chatGhostModePatch.dependencies)
        assertTrue(chatGhostModePatch.description?.contains("defaults OFF") == true)
    }
}
