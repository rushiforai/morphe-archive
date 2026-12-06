// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/ChatGhostModePatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for ChatGhostModePatch

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import java.io.File
import java.security.MessageDigest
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
        assertTrue(chatGhostModePatch.description?.contains("mark-as-read") == true)
    }

    @Test
    fun `real bundle GuardChatReadReceipts applies standalone and composes cleanly with GhostMomentManualView in both orders`() {
        val bundlePath = System.getenv("LOCKET_BUNDLE_PATH") ?: return
        val bundleFile = File(bundlePath)
        if (!bundleFile.isFile) return

        val rawBundle = bundleFile.readBytes()

        // Standalone Chat ghost mode: 8 sites (shared dispatcher + 7 chat sites).
        val chatOnly = HermesPatcher.patch(rawBundle, HermesMutation.GuardChatReadReceipts())
        assertEquals(8, chatOnly.appliedSites.size)
        val chatSuffixes = chatOnly.appliedSites.map { it.label.substringAfterLast(':') }.toSet()
        assertEquals(
            setOf(
                "ghostActionDispatcher",
                "dmMarkAsRead",
                "groupMarkAsRead",
                "groupTrackReadAction",
                "chatHeaderRight",
                "dmConversationHeader",
                "dmBaseHeader",
                "existingGroupHeader",
            ),
            chatSuffixes,
        )

        // Composed in both orders: shared dispatcher installed once, total 12 distinct sites.
        val ghostThenChat = HermesPatcher.patch(
            rawBundle,
            listOf(HermesMutation.GhostMomentManualView(), HermesMutation.GuardChatReadReceipts()),
        )
        assertEquals(12, ghostThenChat.appliedSites.size)
        assertEquals(1, ghostThenChat.appliedSites.count { it.label.endsWith(":ghostActionDispatcher") })

        val chatThenGhost = HermesPatcher.patch(
            rawBundle,
            listOf(HermesMutation.GuardChatReadReceipts(), HermesMutation.GhostMomentManualView()),
        )
        assertEquals(12, chatThenGhost.appliedSites.size)
        assertEquals(1, chatThenGhost.appliedSites.count { it.label.endsWith(":ghostActionDispatcher") })

        val expectedSha1 = MessageDigest.getInstance("SHA-1").digest(ghostThenChat.bytes.copyOf(ghostThenChat.bytes.size - 20))
        assertTrue(expectedSha1.contentEquals(ghostThenChat.bytes.copyOfRange(ghostThenChat.bytes.size - 20, ghostThenChat.bytes.size)))
    }
}
