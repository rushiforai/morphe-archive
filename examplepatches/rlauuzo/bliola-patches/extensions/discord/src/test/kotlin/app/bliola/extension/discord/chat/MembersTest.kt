// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.chat

import app.bliola.extension.discord.phoenix.FakeDiscord
import app.bliola.extension.discord.phoenix.OwnCalls
import app.bliola.extension.discord.phoenix.onShareThread
import app.reseam.discord.phoenix.Phoenix
import app.reseam.discord.phoenix.host.Host
import app.reseam.discord.phoenix.host.WebSocket
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.json.JSONObject
import org.junit.BeforeClass

class MembersTest {
    // Role 1 is colored and low, 2 uncolored and high, 3 colored and in between. 4 kicks, 5 is an administrator, and
    // 6 moderates members, a permission past 32 bits. The server's id is its @everyone role's.
    private val roles = ServerRoles(
        JSONObject(
            """{"id":"10","owner_id":"99","roles":[
            {"id":"10","permissions":"0"},
            {"id":"1","color":255,"position":1,"permissions":"0"},
            {"id":"2","color":0,"position":9,"permissions":"0"},
            {"id":"3","color":65280,"position":5,"permissions":"0"},
            {"id":"4","position":2,"permissions":"2"},
            {"id":"5","position":3,"permissions":"8"},
            {"id":"6","position":4,"permissions":"1099511627776"}]}"""
        )
    )

    private fun member(vararg roles: String) = Member(roles.toList(), null)

    @Test
    fun `colors a name with its highest colored role`() {
        assertEquals(65280, roles.color(listOf("1", "2", "3")))
        assertEquals(255, roles.color(listOf("1", "2", "missing")))
        assertNull(roles.color(listOf("2", "4")))
    }

    @Test
    fun `tags the owner, then the highest staff rank a member's roles give`() {
        assertEquals(StaffTag.OWNER, staffTag(roles, "99", member()))
        assertEquals(StaffTag.ADMIN, staffTag(roles, "7", member("4", "5")))
        assertEquals(StaffTag.MOD, staffTag(roles, "7", member("6")))
        assertEquals(StaffTag.MOD, staffTag(roles, "7", member("4")))
        assertNull(staffTag(roles, "7", member("1", "2")))
    }

    @Test
    fun `counts the permissions of the @everyone role`() {
        val everyoneKicks = ServerRoles(JSONObject("""{"id":"10","roles":[{"id":"10","permissions":"2"}]}"""))
        assertEquals(StaffTag.MOD, staffTag(everyoneKicks, "7", member()))
    }

    @Test
    fun `reads members from Ready's supplement in the order of its servers`() {
        FakeDiscord.received(
            "READY_SUPPLEMENTAL",
            """{"guilds":[{"id":"20"},{"id":"21"}],"merged_members":[[{"user_id":"7","roles":["1"]}],[{"user_id":"7","roles":["2"],"nick":"Seven"}]]}"""
        )
        assertEquals(listOf("1"), Members.memberOf("20", "7")?.roles)
        assertEquals("Seven", Members.memberOf("21", "7")?.nick)
    }

    // A message's members name no user: the author's is the author, a mention's the user mentioned.
    @Test
    fun `reads the members a message carries and its users`() {
        FakeDiscord.received(
            "MESSAGE_CREATE",
            """{"id":"30","channel_id":"9","guild_id":"22","author":{"id":"7"},"member":{"roles":["3"]},"content":"hi <@8>",
            "mentions":[{"id":"8","username":"eight","global_name":"Eight","member":{"roles":["4"],"nick":"Ocho"}}]}"""
        )
        assertEquals(listOf("3"), Members.memberOf("22", "7")?.roles)
        assertEquals("Ocho", Members.memberOf("22", "8")?.nick)
        val users = Members.usersOf("30")
        assertEquals("7", users?.author)
        assertEquals(listOf("Eight"), users?.mentions?.map { it.globalName })
    }

    @Test
    fun `gives a bot's message no author`() {
        FakeDiscord.received("MESSAGE_CREATE", """{"id":"31","channel_id":"9","guild_id":"22","author":{"id":"5","bot":true},"member":{"roles":["5"]}}""")
        assertNull(Members.usersOf("31")?.author)
        assertNull(Members.memberOf("22", "5"))
    }

    @Test
    fun `reads members from every event that carries them`() {
        FakeDiscord.received("READY", """{"guilds":[{"id":"40"}],"merged_members":[[{"user_id":"7","roles":["1"]}]]}""")
        FakeDiscord.received("GUILD_MEMBERS_CHUNK", """{"guild_id":"41","members":[{"user":{"id":"7"},"roles":["2"]}]}""")
        FakeDiscord.received("PASSIVE_UPDATE_V2", """{"guild_id":"42","updated_members":[{"user":{"id":"7"},"roles":["3"]}]}""")
        FakeDiscord.received("GUILD_MEMBER_UPDATE", """{"guild_id":"43","user":{"id":"7"},"roles":["4"],"nick":null}""")
        FakeDiscord.received("VOICE_STATE_UPDATE", """{"guild_id":"44","user_id":"7","member":{"user":{"id":"7"},"roles":["5"]}}""")
        FakeDiscord.received(
            "GUILD_MEMBER_LIST_UPDATE",
            """{"guild_id":"45","ops":[{"op":"SYNC","items":[{"group":{"id":"online"}},{"member":{"user":{"id":"7"},"roles":["6"]}}]},
            {"op":"UPDATE","item":{"member":{"user":{"id":"8"},"roles":["7"]}}}]}"""
        )
        assertEquals(
            listOf(listOf("1"), listOf("2"), listOf("3"), listOf("4"), listOf("5"), listOf("6")),
            (40..45).map { Members.memberOf("$it", "7")?.roles }
        )
        assertEquals(listOf("7"), Members.memberOf("45", "8")?.roles)
    }

    @Test
    fun `keeps what an update leaves out and clears what it sets to null`() {
        FakeDiscord.received("GUILD_MEMBERS_CHUNK", """{"guild_id":"46","members":[{"user":{"id":"7"},"roles":["1"],"nick":"Seven"}]}""")
        FakeDiscord.received("PASSIVE_UPDATE_V2", """{"guild_id":"46","updated_members":[{"user":{"id":"7"},"roles":["2"]}]}""")
        assertEquals(Member(listOf("2"), "Seven"), Members.memberOf("46", "7"))
        FakeDiscord.received("GUILD_MEMBER_UPDATE", """{"guild_id":"46","user":{"id":"7"},"nick":null}""")
        assertEquals(Member(listOf("2"), null), Members.memberOf("46", "7"))
    }

    @Test
    fun `keeps the members of the chats when the share page starts a session of its own`() {
        FakeDiscord.received("GUILD_MEMBERS_CHUNK", """{"guild_id":"49","members":[{"user":{"id":"7"},"roles":["1"]}]}""")
        onShareThread { FakeDiscord.received("READY", "{}") }
        assertEquals(listOf("1"), Members.memberOf("49", "7")?.roles)
    }

    @Test
    fun `gives a webhook's message no author, and a message whose webhook is null its author`() {
        FakeDiscord.received("MESSAGE_CREATE", """{"id":"32","channel_id":"9","guild_id":"22","author":{"id":"5"},"webhook_id":"6"}""")
        FakeDiscord.received("MESSAGE_CREATE", """{"id":"33","channel_id":"9","guild_id":"22","author":{"id":"7"},"webhook_id":null}""")
        assertNull(Members.usersOf("32")?.author)
        assertEquals("7", Members.usersOf("33")?.author)
    }

    // The members are wanted before Discord opens its gateway connection, and member 8 of server 47 comes meanwhile,
    // as Discord's own request brings it, so it is not asked for again. Every frame is made before the calls are
    // collected, since making one connects the fake's own collector.
    @Test
    fun `asks the gateway Discord opens for the members views wait for, a server at a time`() {
        val opening = FakeDiscord.phoenixCall(WebSocket.SendText, WebSocket.SendText(3, """{"op":2,"d":{}}""".toByteArray()))
        val closing = FakeDiscord.phoenixCall(WebSocket.Close, WebSocket.Close(3, 1000))
        val shareOpening = FakeDiscord.phoenixCall(WebSocket.SendText, WebSocket.SendText(9, """{"op":2,"d":{}}""".toByteArray()))
        val chunk = FakeDiscord.gatewayFrame("""{"t":"GUILD_MEMBERS_CHUNK","s":1,"op":0,"d":{"guild_id":"47","members":[{"user":{"id":"8"},"roles":[]}]}}""")
        val calls = LinkedBlockingQueue<ByteArray>()
        Phoenix.connect(enqueue = { }, call = { calls += it })
        Members.inServer("47", "7")
        Members.inServer("47", "8")
        Members.inServer("48", "7")
        FakeDiscord.deliver(chunk)
        // Past the second a request waits for more members, so the first try finds no connection.
        Thread.sleep(1500)
        Host.invoke(opening)
        onShareThread { Host.invoke(shareOpening) }
        val sent = generateSequence { calls.poll(3, TimeUnit.SECONDS) }.mapNotNull(OwnCalls::sendText).take(2).toList()
        Host.invoke(closing)
        assertEquals(listOf(3, 3), sent.map { it.id })
        val requests = sent.map { JSONObject(it.payload.decodeToString()) }
        assertEquals(listOf(8, 8), requests.map { it.getInt("op") })
        assertEquals(
            listOf("[\"47\"] [\"7\"] false", "[\"48\"] [\"7\"] false"),
            requests.map { it.getJSONObject("d").run { "${getJSONArray("guild_id")} ${getJSONArray("user_ids")} ${getBoolean("presences")}" } }
        )
    }

    companion object {
        @JvmStatic
        @BeforeClass
        fun install() {
            FakeDiscord.install()
            Members.follow()
        }
    }
}
