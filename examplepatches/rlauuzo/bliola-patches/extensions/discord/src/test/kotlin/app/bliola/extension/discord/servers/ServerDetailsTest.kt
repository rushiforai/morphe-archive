// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.servers

import app.bliola.extension.discord.phoenix.FakeDiscord
import app.bliola.extension.discord.phoenix.Node
import app.bliola.extension.discord.phoenix.OwnCalls
import app.bliola.extension.discord.phoenix.node
import app.bliola.extension.discord.phoenix.render
import app.bliola.extension.discord.settings.Applies
import app.bliola.extension.discord.settings.Switch
import app.bliola.extension.discord.settings.SwitchBoard
import app.reseam.discord.phoenix.Phoenix
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.host.Host
import app.reseam.discord.phoenix.host.Networking
import app.reseam.discord.phoenix.host.event.Http
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilityLabel
import app.reseam.discord.phoenix.ui.role
import app.reseam.discord.phoenix.ui.view
import app.reseam.discord.phoenix.wire
import java.util.Locale
import java.util.TimeZone
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.json.JSONObject
import org.junit.BeforeClass

class ServerDetailsTest {
    private val locale = Locale.getDefault()
    private val zone = TimeZone.getDefault()
    private val requests = mutableListOf<Networking.Request>()
    private val queued = ArrayDeque<ByteArray>()

    @BeforeTest
    fun start() {
        Locale.setDefault(Locale.US)
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        board.set(switch, true)
        // Rest sends nothing before Discord's own first request.
        FakeDiscord.request("GET", "$API/users/@me")
        newSession()
    }

    /** Starts a session, which forgets every server, and collects the requests sent from then on. */
    private fun newSession() {
        FakeDiscord.received("READY", "{}")
        Phoenix.connect(enqueue = { queued += it }, call = { requests += OwnCalls.request(it) })
    }

    @AfterTest
    fun stop() {
        board.set(switch, false)
        Locale.setDefault(locale)
        TimeZone.setDefault(zone)
    }

    private fun switchRow(title: String, subtitle: String?, vararg props: Pair<String, WireValue>) = node(
        "view", "role" to wire("switch"), *props,
        children = listOf(
            node("view", children = listOfNotNull(node("text", "text" to wire(title)), subtitle?.let { node("text", "text" to wire(it)) })),
            node("view", "accessibilityId" to wire("switch:$title"))
        )
    )

    // Discord separates a group's rows by a view between them, or by each row's bottom border.
    private fun switchGroup(separated: Boolean): List<Node> {
        val muted = switchRow("Hide Muted Channels", null, "radiusTopLeft" to wire(8.0), *(if (separated) emptyArray() else arrayOf("borderWidth" to wire(1.0))))
        val all = switchRow("Show All Channels", "Shows every channel", "accessibilityChecked" to wire(true), "radiusBottomLeft" to wire(8.0))
        return if (separated) listOf(muted, node("view"), all) else listOf(muted, all)
    }

    private fun sheet(separated: Boolean = true) = node(
        "view",
        children = listOf(
            node("view", "accessibilityId" to wire("navigation.server:$OPEN"), "accessibilitySelected" to wire(true)),
            node("sheet", children = listOf(
                node("view", "accessibilityId" to wire("tab-notifications")),
                node("view", children = listOf(node("view", children = switchGroup(separated))))
            ))
        )
    )

    /** Opens the rail menu of [holder], and presses its More Options. */
    private fun pressMoreOptions(holder: String) {
        val moreOptions = node(
            "view", "accessibilityId" to wire("menu-row-more-options"), "role" to wire("button"),
            children = listOf(node("image", "uri" to wire("res://ic_mana_settings")), node("text", "text" to wire("More Options")))
        )
        render(node("list", children = listOf(
            node("view", "accessibilityId" to wire("navigation.server:$OPEN")),
            node("view", "accessibilityId" to wire(holder), children = listOf(node("popover", children = listOf(moreOptions))))
        )))
        lateinit var frame: ByteArray
        Views.connect { frame = it }
        Views.send(Views.all(view { accessibilityId("menu-row-more-options") }).single(), "press", WireValue.Record())
        Views.dispatch(frame)
    }

    /** The servers asked for so far, by their requests for the server itself and for the membership. */
    private fun asked() = requests.map { it.url.substringAfter("/guilds/").substringBefore("?").replace("/member", " member") }

    /** Answers every request sent so far, the membership's with [member] and the server's with [guild], as Discord gets the answers. */
    private fun answer(member: Int = 200, guild: Int = 200) {
        requests.toList().forEach { request ->
            val (status, body) = if ("/member" in request.url) member to """{"joined_at":"2021-03-04T05:06:07+00:00"}""" else guild to """{"roles":[{}]}"""
            Host.send(Http(id = request.id, status = status, payload = body.toByteArray()))
        }
        requests.clear()
        while (queued.isNotEmpty()) FakeDiscord.deliver(queued.removeFirst())
    }

    /** Renders [sheet] and returns the views of the details group Phoenix adds to it. */
    private fun details(sheet: Node = sheet()): List<View> {
        render(sheet)
        val groups = Views.all(view { kind("sheet") }).single().children.last()
        return groups.children.drop(1).singleOrNull()?.children.orEmpty()
    }

    // A row by its label, a separator as "-", and a copied switch row as "switch".
    private fun List<View>.labels() = map { it.accessibilityLabel ?: it.role ?: "-" }

    @Test
    fun `adds the open server's details, separated as Discord separates its rows`() {
        details()
        assertEquals(listOf(OPEN, "$OPEN member"), asked().sorted())
        answer()
        assertEquals(listOf("Created, January 1, 2015", "-", "Joined, March 4, 2021", "-", "Roles, 1"), details().labels())
    }

    @Test
    fun `gives the details the borders of Discord's rows when no view separates them`() {
        details(sheet(separated = false))
        answer()
        val rows = details(sheet(separated = false))
        assertEquals(listOf("Created, January 1, 2015", "Joined, March 4, 2021", "Roles, 1"), rows.labels())
        assertEquals(listOf(wire(1.0), wire(1.0), wire(0.0)), rows.map { it.props["borderWidth"] })
        assertEquals(listOf(wire(8.0), wire(0.0), wire(0.0)), rows.map { it.props["radiusTopLeft"] })
        assertEquals(listOf(wire(0.0), wire(0.0), wire(8.0)), rows.map { it.props["radiusBottomLeft"] })
    }

    @Test
    fun `shows the details as text, not as switches`() {
        details()
        answer()
        details().filter { it.role != null }.forEach {
            assertEquals("text", it.role)
            assertEquals(WireValue.Null, it.props["accessibilityChecked"] ?: WireValue.Null)
        }
    }

    @Test
    fun `shows the details of a server the user only previews without Joined`() {
        details()
        answer(member = 404)
        assertEquals(listOf("Created, January 1, 2015", "-", "Roles, 1"), details().labels())
    }

    @Test
    fun `asks again for a server it could not load`() {
        details()
        answer(guild = 500)
        assertEquals(emptyList(), details())
        assertEquals(listOf(OPEN), asked())
    }

    @Test
    fun `asks again after a new session, which may be another account's`() {
        details()
        answer()
        newSession()
        assertEquals(emptyList(), details())
        assertEquals(listOf(OPEN, "$OPEN member"), asked().sorted())
    }

    @Test
    fun `shows the details of the server whose rail menu opened the sheet`() {
        pressMoreOptions("navigation.server:$OTHER")
        details()
        assertEquals(listOf(OTHER, "$OTHER member"), asked().sorted())
    }

    @Test
    fun `shows no details when the rail menu that opened the sheet is not a server's`() {
        pressMoreOptions("navigation.folder:1")
        assertEquals(emptyList(), details())
        assertTrue(requests.isEmpty())
    }

    @Test
    fun `reads each detail from the server and the membership`() {
        val guild = JSONObject(
            """{"approximate_member_count":12345,"roles":[{},{},{}],"premium_subscription_count":7,"premium_tier":2,"verification_level":4}"""
        )
        val member = JSONObject("""{"joined_at":"2021-03-04T05:06:07.000000+00:00"}""")

        assertEquals(
            listOf(
                "Created" to "January 1, 2015",
                "Joined" to "March 4, 2021",
                "Members" to "12,345",
                "Roles" to "3",
                "Boosts" to "7 (level 2)",
                "Verification" to "Highest"
            ),
            detailRows(SERVER, guild, member)
        )
    }

    @Test
    fun `reads the microseconds of a join time as a fraction of a second`() {
        val member = JSONObject("""{"joined_at":"2021-03-04T23:59:30.999999+00:00"}""")

        assertEquals("March 4, 2021", detailRows(SERVER, JSONObject(), member).toMap()["Joined"])
    }

    @Test
    fun `leaves out what Discord did not send or does not know`() {
        val guild = JSONObject("""{"verification_level":9}""")
        val member = JSONObject("""{"joined_at":"yesterday"}""")

        assertEquals(listOf("Created"), detailRows(SERVER, guild, member).map { it.first })
    }

    companion object {
        // The first snowflake id, made at Discord's epoch, so every server here was created on its first day.
        private const val SERVER = "0"
        private const val OPEN = "0"
        private const val OTHER = "1"
        private const val API = "https://discord.com/api/v9"
        private val board = SwitchBoard(read = { null }, write = { _, _ -> }, refresh = { })
        private lateinit var switch: Switch

        @BeforeClass
        @JvmStatic
        fun install() {
            FakeDiscord.install()
            switch = board.add("serverDetails", "Test", "Server details", "", default = false, Applies.AT_ONCE)
            serverDetails(switch)
        }
    }
}
