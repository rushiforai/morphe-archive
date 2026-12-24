// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.chat

import app.reseam.discord.phoenix.Messages
import app.reseam.discord.phoenix.Phoenix
import app.reseam.discord.phoenix.ui.KeyedIds
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilityId
import app.reseam.discord.phoenix.ui.accessibilitySelected
import app.reseam.discord.phoenix.ui.view
import java.util.concurrent.atomic.AtomicBoolean

private const val MAX_MESSAGES = 5000

/** A server in Discord's server rail, keyed by its id. */
internal val ServerItem = KeyedIds("navigation.server:")

/** The open server, as Discord's server rail shows it. Call [follow] when a feature registers, then read [id]. */
internal object OpenServer {
    @Volatile
    private var selected: String? = null
    private val following = AtomicBoolean()

    /** Null in direct messages. */
    val id: String? get() = selected

    fun follow() {
        if (!following.compareAndSet(false, true)) return
        Phoenix.ungated {
            Views.edit(ServerItem) { shown -> if (accessibilitySelected == true) selected = shown else if (selected == shown) selected = null }
            Views.edit(view { accessibilityId("navigation.messages") }) { if (accessibilitySelected == true) selected = null }
        }
    }
}

/**
 * The channel of a chat, told by the messages it shows, since Discord's lists don't have a row for every chat. Call
 * [follow] when a feature registers, then ask [of] about a view.
 */
internal object ChatChannel {
    private val channels = latest<String, String>(MAX_MESSAGES)
    private val following = AtomicBoolean()

    fun follow() {
        if (!following.compareAndSet(false, true)) return
        Phoenix.ungated {
            Messages.edit { message -> (message.json.opt("channel_id") as? String)?.let { channels[message.id] = it } }
        }
    }

    /** The channel of the chat [view] is in, or null when its messages don't tell, as in an empty chat. */
    fun of(view: View): String? {
        val chat = view.ancestors.firstOrNull { it.accessibilityId == "chat-body" } ?: return null
        return chat.findAll(MESSAGE_ROW).mapNotNull { row -> ChatRows.carriedId(row)?.let(channels::get) }.distinct().singleOrNull()
    }
}
