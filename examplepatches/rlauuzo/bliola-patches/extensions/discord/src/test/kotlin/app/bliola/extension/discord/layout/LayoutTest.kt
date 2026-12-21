// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.layout

import app.bliola.extension.discord.phoenix.FakeDiscord
import app.bliola.extension.discord.settings.Applies
import app.bliola.extension.discord.settings.Switch
import app.bliola.extension.discord.settings.SwitchBoard
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.json.JSONObject
import org.junit.BeforeClass

class LayoutTest {
    /** The message Phoenix gets when the server sends [fields]. */
    private fun received(fields: String) = FakeDiscord.received("MESSAGE_CREATE", """{"id":"1",$fields}""")

    @Test
    fun `removes the reactions of a message and keeps the rest`() {
        val message = received(""""content":"hello","reactions":[{"count":1}]""")

        assertNull(message.optJSONArray("reactions"))
        assertEquals("hello", message.getString("content"))
    }

    // Messages Phoenix loaded before the switch turned off keep theirs removed until Discord restarts.
    @Test
    fun `keeps removing reactions after their switch turns off`() {
        board.set(reactionsSwitch, false)
        try {
            assertNull(received(""""reactions":[{"count":1}]""").optJSONArray("reactions"))
        } finally {
            board.set(reactionsSwitch, true)
        }
    }

    @Test
    fun `drops reactions added later, alone or many at once`() {
        assertNull(FakeDiscord.deliver(FakeDiscord.gatewayFrame("""{"t":"MESSAGE_REACTION_ADD","s":2,"op":0,"d":{}}""")))
        assertNull(FakeDiscord.deliver(FakeDiscord.gatewayFrame("""{"t":"MESSAGE_REACTION_ADD_MANY","s":3,"op":0,"d":{}}""")))
    }

    @Test
    fun `removes link cards and keeps those of emoji and stickers`() {
        val emoji = "https://cdn.discordapp.com/emojis/1.webp"
        val previews = listOf("link", "article", "image", "video", "gifv").joinToString(",") { """{"type":"$it","url":"https://example.com/$it"}""" }

        val embeds = received(""""embeds":[$previews,{"type":"image","url":"$emoji"}]""").getJSONArray("embeds")

        assertEquals(listOf(emoji), (0 until embeds.length()).map { embeds.getJSONObject(it).getString("url") })
    }

    @Test
    fun `keeps the cards of bots, polls and Discord's notices`() {
        val embeds = received(
            """"embeds":[{"type":"rich","title":"Now playing","url":"https://example.com/song"},{"type":"poll_result"},{"type":"auto_moderation_message"}]"""
        ).getJSONArray("embeds")

        assertEquals(listOf("rich", "poll_result", "auto_moderation_message"), (0 until embeds.length()).map { embeds.getJSONObject(it).getString("type") })
    }

    @Test
    fun `turns a reply into a plain message`() {
        val reply = received(""""type":19,"message_reference":{"message_id":"2"},"referenced_message":{"id":"2"}""")

        assertEquals(0, reply.getInt("type"))
        assertNull(reply.optJSONObject("message_reference"))
        assertNull(reply.optJSONObject("referenced_message"))
    }

    // A forwarded message also has a reference, which holds what it shows.
    @Test
    fun `keeps the reference of a message that is not a reply`() {
        assertNotNull(received(""""type":0,"message_reference":{"type":1,"message_id":"2"}""").optJSONObject("message_reference"))
    }

    @Test
    fun `removes activity invites`() {
        val message = received(""""activity":{"type":1},"application":{"id":"3"}""")

        assertNull(message.optJSONObject("activity"))
        assertNull(message.optJSONObject("application"))
    }

    /** The quests Phoenix gets when the server lists one. */
    private fun quests() =
        FakeDiscord.response("https://discord.com/api/v9/quests/@me", """{"quests":[{"id":"1"}]}""").getJSONArray("quests")

    @Test
    fun `empties the list of quests`() {
        assertEquals(0, quests().length())
    }

    // Quests Phoenix loaded stay as they were until Discord restarts.
    @Test
    fun `keeps emptying quests after their switch turns off`() {
        board.set(questsSwitch, false)
        try {
            assertEquals(0, quests().length())
        } finally {
            board.set(questsSwitch, true)
        }
    }

    @Test
    fun `answers a server's top emoji with an empty list without asking Discord`() {
        val (forwarded, reply) = FakeDiscord.request("GET", "https://discord.com/api/v9/guilds/1/top-emojis")
        assertFalse(forwarded)
        assertEquals(0, JSONObject(assertNotNull(reply).payload.decodeToString()).getJSONArray("items").length())
    }

    @Test
    fun `passes on other events and frames Discord left compressed`() {
        val typing = FakeDiscord.gatewayFrame("""{"t":"TYPING_START","s":4,"op":0,"d":{}}""")
        assertContentEquals(typing, FakeDiscord.deliver(typing))

        val compressed = FakeDiscord.gatewayFrame("""{"t":"MESSAGE_REACTION_ADD","s":5,"op":0,"d":{}}""", rawLength = null)
        assertContentEquals(compressed, FakeDiscord.deliver(compressed))
    }

    companion object {
        private val board = SwitchBoard(read = { null }, write = { _, _ -> }, refresh = { })
        private lateinit var reactionsSwitch: Switch
        private lateinit var questsSwitch: Switch

        private fun switch(key: String, applies: Applies) = board.add(key, "Test", key, "", default = true, applies)

        @BeforeClass
        @JvmStatic
        fun install() {
            FakeDiscord.install()
            reactionsSwitch = switch("hideReactions", Applies.AFTER_RESTART).also(::hideReactions)
            hideLinkCards(switch("hideLinkCards", Applies.AFTER_RESTART))
            hideReplyPreviews(switch("hideReplyPreviews", Applies.AFTER_RESTART))
            hideActivityInvites(switch("hideActivityInvites", Applies.AFTER_RESTART))
            questsSwitch = switch("hideQuests", Applies.AFTER_RESTART).also(::hideQuests)
            hideTopServerEmoji(switch("hideTopServerEmoji", Applies.AFTER_RESTART))
        }
    }
}
