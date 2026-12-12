// patches/src/test/kotlin/app/zaxor/patches/locket/privacy/ChatGhostModePatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for ChatGhostModePatch

package app.zaxor.patches.locket.privacy

import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.hermes.HermesPatcher
import java.io.File
import java.security.MessageDigest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ChatGhostModePatchTest {
    @Test
    fun `patch metadata, default enabled state, and dependencies are configured properly`() {
        assertEquals(null, chatGhostModePatch.name)
        assertTrue(chatGhostModePatch.default)
        assertEquals("com.locket.Locket", chatGhostModePatch.compatibility?.single()?.packageName)
        assertTrue(spoofFirebaseCertPatch in chatGhostModePatch.dependencies)
        assertTrue(locketSettingsMenuPatch in chatGhostModePatch.dependencies)
        assertEquals(null, chatGhostModePatch.description)
        assertEquals(null, chatGhostModePatch.description)
    }

    @Test
    fun `real bundle GuardChatReadReceipts applies standalone and composes cleanly with GhostMomentManualView in both orders`() {
        val bundlePath = System.getenv("LOCKET_BUNDLE_PATH") ?: return
        val bundleFile = File(bundlePath)
        if (!bundleFile.isFile) return

        val rawBundle = bundleFile.readBytes()

        // Standalone Chat ghost mode: 9 sites (shared dispatcher + 8 chat sites including DM local badge clearing).
        val chatOnly = HermesPatcher.patch(rawBundle, HermesMutation.GuardChatReadReceipts())
        assertEquals(9, chatOnly.appliedSites.size)
        val chatSuffixes = chatOnly.appliedSites.map { it.label.substringAfterLast(':') }.toSet()
        assertEquals(
            setOf(
                "ghostActionDispatcher",
                "dmMarkAsRead",
                "dmModifyConversations",
                "groupMarkAsRead",
                "groupTrackReadAction",
                "chatHeaderRight",
                "dmConversationHeader",
                "dmBaseHeader",
                "existingGroupHeader",
            ),
            chatSuffixes,
        )

        // Composed in both orders: shared dispatcher installed once, total 13 distinct sites.
        val ghostThenChat = HermesPatcher.patch(
            rawBundle,
            listOf(HermesMutation.GhostMomentManualView(), HermesMutation.GuardChatReadReceipts()),
        )
        assertEquals(13, ghostThenChat.appliedSites.size)
        assertEquals(1, ghostThenChat.appliedSites.count { it.label.endsWith(":ghostActionDispatcher") })

        val chatThenGhost = HermesPatcher.patch(
            rawBundle,
            listOf(HermesMutation.GuardChatReadReceipts(), HermesMutation.GhostMomentManualView()),
        )
        assertEquals(13, chatThenGhost.appliedSites.size)
        assertEquals(1, chatThenGhost.appliedSites.count { it.label.endsWith(":ghostActionDispatcher") })

        // Verify commutative composition with AntiUnsend on shared modifyConversations closure in both orders.
        val antiThenChat = HermesPatcher.patch(
            rawBundle,
            listOf(HermesMutation.AntiUnsend("deletedMessageUids", showBadge = true), HermesMutation.GuardChatReadReceipts()),
        )
        assertEquals(1, antiThenChat.appliedSites.count { it.label.contains("GuardChatReadReceipts") && it.label.endsWith(":dmModifyConversations") })
        assertEquals(1, antiThenChat.appliedSites.count { it.label.contains("AntiUnsend") && it.label.endsWith(":dmModifyConversations") })

        val chatThenAnti = HermesPatcher.patch(
            rawBundle,
            listOf(HermesMutation.GuardChatReadReceipts(), HermesMutation.AntiUnsend("deletedMessageUids", showBadge = true)),
        )
        assertEquals(1, chatThenAnti.appliedSites.count { it.label.contains("GuardChatReadReceipts") && it.label.endsWith(":dmModifyConversations") })
        assertEquals(1, chatThenAnti.appliedSites.count { it.label.contains("AntiUnsend") && it.label.endsWith(":dmModifyConversations") })

        val expectedSha1 = MessageDigest.getInstance("SHA-1").digest(ghostThenChat.bytes.copyOf(ghostThenChat.bytes.size - 20))
        assertTrue(expectedSha1.contentEquals(ghostThenChat.bytes.copyOfRange(ghostThenChat.bytes.size - 20, ghostThenChat.bytes.size)))
    }
}
