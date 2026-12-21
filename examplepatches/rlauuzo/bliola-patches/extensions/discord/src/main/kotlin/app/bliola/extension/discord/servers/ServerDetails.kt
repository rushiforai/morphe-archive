// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.servers

import android.util.Log
import app.bliola.extension.discord.chat.OpenServer
import app.bliola.extension.discord.chat.ServerItem
import app.bliola.extension.discord.chat.TEXT
import app.bliola.extension.discord.layout.copyGroup
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.snowflakeTime
import app.reseam.discord.phoenix.ui.Copy
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilityLabel
import app.reseam.discord.phoenix.ui.hidden
import app.reseam.discord.phoenix.ui.role
import app.reseam.discord.phoenix.ui.text
import app.reseam.discord.phoenix.ui.view
import java.text.DateFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicReference
import org.json.JSONObject

// A server's sheet: its action tabs, then groups of rows, one of them holding switches. A row holds an optional
// icon, a column of a title and an optional subtitle, then what trails it, such as a switch.
private val SWITCH_ROW = view { has(View::role, "switch") }
private val ROW_TITLE = view { matching(TEXT); first() }
private val ROW_SUBTITLE = view { matching(TEXT); follows(TEXT) }
private val ROW_TRAILING = view { last(); follows(view { child(TEXT) }) }
private val SWITCH_GROUP = view { child(SWITCH_ROW) }
private val SUBTITLED_SWITCH = view { matching(SWITCH_ROW); contains(ROW_SUBTITLE) }
private val SERVER_SHEET = view { kind("sheet"); contains(view { accessibilityId("tab-notifications") }) }
private val SHEET_GROUPS = view { child(SWITCH_GROUP); within(SERVER_SHEET) }
private val VERIFICATION_LEVELS = listOf("None", "Low", "Medium", "High", "Highest")

// More Options opens its server's sheet at once, so a sheet that opens later was opened from elsewhere.
private const val RAIL_SHEET_DELAY_NS = 3_000_000_000L

/** A group of details after the server sheet's own, its rows copied from Discord's subtitled switch rows. */
internal object ServerDetails {
    // The server of the rail menu whose More Options was pressed, null when the menu is not a server's.
    private class Press(val server: String?, val at: Long)

    // The sheet shown last, by the id of its groups, and its server.
    private class Sheet(val id: Int, val server: String?)

    private val pressed = AtomicReference<Press?>()

    @Volatile
    private var sheet: Sheet? = null
    private val details = ConcurrentHashMap<String, List<Pair<String, String>>>()
    private val loading = ConcurrentHashMap.newKeySet<String>()

    /** Call inside the feature's gate. */
    fun register() {
        Views.on(RAIL_MORE_OPTIONS, "press") { row, _ ->
            pressed.set(Press(ServerItem.keyAround(row), System.nanoTime()))
            true
        }
        Views.append(SHEET_GROUPS) { groups -> serverOf(groups)?.let(::detailsOf)?.let { group(groups, it) } }
    }

    /** Forgets every server and sheet, as a new session, maybe another account's, starts. */
    fun clear() {
        pressed.set(null)
        sheet = null
        details.clear()
        loading.clear()
    }

    // From the rail's menu the sheet is that server's, from anywhere else the open server's. View ids start over
    // when Discord restarts, which starts a new session, so only the last sheet is kept.
    private fun serverOf(groups: View): String? {
        sheet?.takeIf { it.id == groups.id }?.let { return it.server }
        val press = pressed.getAndSet(null)?.takeIf { System.nanoTime() - it.at < RAIL_SHEET_DELAY_NS }
        val server = if (press != null) press.server else OpenServer.id
        sheet = Sheet(groups.id, server)
        return server
    }

    // Null until the details are in, which redraws the sheet.
    private fun detailsOf(server: String) = details[server] ?: null.also { load(server) }

    private fun load(server: String) {
        if (!loading.add(server)) return
        // A server the user only previews has no membership, so its details go without Joined.
        val member = GuildData.ownMember(server).handle { member, _ -> member?.json }
        GuildData.guild(server)
            .thenCombine(member) { guild, own -> detailRows(server, guild.json, own) }
            .whenComplete { rows, error ->
                if (rows != null) details[server] = rows
                loading.remove(server)
                if (rows != null) Views.refresh() else Log.w("Bliola", "server details: cannot load $server", error)
            }
    }

    private fun group(groups: View, rows: List<Pair<String, String>>): Copy? {
        val source = groups.find(SWITCH_GROUP)?.find(SUBTITLED_SWITCH) ?: return null
        return copyGroup(source, rows) { (label, value) ->
            edit(source) {
                accessibilityLabel = "$label, $value"
                role = "text"
                set("accessibilityChecked", WireValue.Null)
            }
            edit(ROW_TITLE) { text = label }
            edit(ROW_SUBTITLE) { text = value }
            edit(ROW_TRAILING) { hidden = true }
        }
    }
}

/** The labeled details of [server] from its [guild] object and the user's own [member] object, if any, each field optional. */
internal fun detailRows(server: String, guild: JSONObject, member: JSONObject?): List<Pair<String, String>> {
    val count = NumberFormat.getIntegerInstance()
    return listOfNotNull(
        "Created" to date(snowflakeTime(server)),
        (member?.opt("joined_at") as? String)?.let(::isoTime)?.let { "Joined" to date(it) },
        (guild.opt("approximate_member_count") as? Number)?.let { "Members" to count.format(it.toLong()) },
        guild.optJSONArray("roles")?.let { "Roles" to count.format(it.length().toLong()) },
        (guild.opt("premium_subscription_count") as? Number)?.let { "Boosts" to "${count.format(it.toLong())} (level ${guild.optInt("premium_tier")})" },
        (guild.opt("verification_level") as? Number)?.let { VERIFICATION_LEVELS.getOrNull(it.toInt()) }?.let { "Verification" to it }
    )
}

private fun date(millis: Long) = DateFormat.getDateInstance(DateFormat.LONG).format(Date(millis))

// Discord's times carry microseconds, which SimpleDateFormat would read as milliseconds.
private fun isoTime(time: String): Long? = runCatching {
    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.ROOT).parse(time.replace(Regex("""\.\d+"""), ""))?.time
}.getOrNull()
