// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("Servers")

package app.bliola.extension.discord.servers

import app.bliola.extension.discord.chat.IMAGE
import app.bliola.extension.discord.chat.OpenServer
import app.bliola.extension.discord.chat.TEXT
import app.bliola.extension.discord.layout.ROW
import app.bliola.extension.discord.layout.icon
import app.bliola.extension.discord.layout.iconUri
import app.bliola.extension.discord.layout.innerRow
import app.bliola.extension.discord.layout.lastRow
import app.bliola.extension.discord.settings.Switch
import app.reseam.discord.phoenix.gateway.Gateway
import app.reseam.discord.phoenix.gateway.Ready
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilityId
import app.reseam.discord.phoenix.ui.accessibilityLabel
import app.reseam.discord.phoenix.ui.record
import app.reseam.discord.phoenix.ui.text
import app.reseam.discord.phoenix.ui.uri
import app.reseam.discord.phoenix.ui.view
import app.reseam.discord.phoenix.wire
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

private const val MARK_AS_READ = "mark-as-read"
private const val MARK_ALL = "bliola.mark-all-servers-read"
private const val MARK_ALL_LABEL = "Mark All Servers As Read"

// Each Mark As Read may send Discord its own ack, so a long rail is acked at a steady pace, not in one burst.
private const val ACK_SPACING_MS = 500L

// The menu a long press on a server in the rail opens. Discord may leave out its Mark As Read, or show it disabled,
// for a server with nothing unread, but always shows More Options, its last row.
private val RAIL = view { kind("list"); contains(view { offers(MARK_AS_READ) }) }
private val RAIL_MENU = view { kind("popover"); contains(icon("ic_mana_settings")); contains(view { accessibilityIdStartingWith("menu-row") }) }
internal val RAIL_MORE_OPTIONS = view { matching(ROW); child(icon("ic_mana_settings")); within(RAIL_MENU) }

private val acks by lazy {
    Executors.newSingleThreadExecutor { runnable -> Thread(runnable, "bliola-mark-all-read").apply { isDaemon = true } }
}

// Every server and folder in the rail runs Discord's own Mark As Read, the action its screen reader menu offers.
// One pass runs at a time, and stops once the switch is off. It looks at the rail anew before each mark, as Discord
// takes rows away again when the user scrolls.
fun markAllServersRead(switch: Switch) = switch.gated {
    val marking = AtomicBoolean()
    Views.clone(RAIL_MORE_OPTIONS) { row ->
        edit(row) {
            accessibilityId = MARK_ALL
            accessibilityLabel = MARK_ALL_LABEL
            lastRow()
        }
        edit(IMAGE) { uri = iconUri("ic_mana_double_checkmark") }
        edit(TEXT) { text = MARK_ALL_LABEL }
    }
    // More Options is no longer the last row.
    Views.edit(RAIL_MORE_OPTIONS) { previous?.let { innerRow(it) } }
    Views.on(view { accessibilityId(MARK_ALL) }, "press") { _, _ ->
        if (marking.compareAndSet(false, true)) {
            // Submitted, not executed, so a throw ends in the pass's future instead of ending the app.
            acks.submit {
                try {
                    val marked = mutableSetOf<Any>()
                    while (true) {
                        drawWholeRail()
                        Thread.sleep(ACK_SPACING_MS)
                        if (!switch.enabled) break
                        val item = Views.all(view { offers(MARK_AS_READ); within(RAIL) })
                            .firstOrNull { marked.add(it.accessibilityId ?: it.id) } ?: break
                        Views.perform(item, MARK_AS_READ)
                    }
                } finally {
                    marking.set(false)
                }
            }
        }
        Views.all(RAIL_MENU).forEach { Views.send(it, "dismiss") }
        false
    }
}

/** Discord draws only the rows near the range that Android reports as visible, so this reports all of them. */
private fun drawWholeRail() = Views.all(RAIL).forEach { rail ->
    val count = rail.props["count"] ?: return@forEach
    val epoch = rail.props["epoch"] ?: wire(0)
    Views.send(rail, "range", record("start" to wire(0), "end" to count, "epoch" to epoch, "scrolling" to wire(false)))
}

fun serverDetails(switch: Switch) {
    OpenServer.follow()
    // A new session may be another account's, with other servers and memberships.
    Gateway.edit(Ready) {
        GuildData.clear()
        ServerDetails.clear()
    }
    switch.gated(ServerDetails::register)
}
