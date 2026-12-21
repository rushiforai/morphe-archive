// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("QuickActions")

package app.bliola.extension.discord.chat

import android.os.Handler
import android.os.Looper
import android.util.Log
import app.bliola.extension.discord.settings.Switch
import app.reseam.discord.phoenix.Messages
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.discord.MessageType
import app.reseam.discord.phoenix.gateway.Gateway
import app.reseam.discord.phoenix.gateway.Ready
import app.reseam.discord.phoenix.rest.DeleteMessage
import app.reseam.discord.phoenix.rest.Rest
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.on
import app.reseam.discord.phoenix.ui.view

private const val MAX_MESSAGES = 1000
private const val THIRD_TAP_WAIT_MS = 650L

// The message's sheet opens at once, so a Reply row that shows later was asked for by the user.
private const val SHEET_WAIT_MS = 1_000L

private val CHAT = view { matching(MESSAGE_LIST); on("rowLongPress") }
private val REPLY = view { accessibilityId("message.actions.reply") }
private val WRITTEN = setOf(MessageType.DEFAULT, MessageType.REPLY)

/** What a double tap needs of a message. Discord's own messages about a user, such as a join, are not [written]. */
private class Sent(val channel: String, val author: String, val written: Boolean)

private enum class Stage { TAPPED, RELEASED, DELETED }

private class DoubleTap(val channel: String, val message: String) {
    var stage = Stage.TAPPED
}

// Applies after a restart because it reads every message Discord's gateway sends, which costs nothing in a session it
// is off in.
fun quickReplyAndDelete(switch: Switch) = quickReplyAndDelete(switch, ::onThisThread)

/**
 * A double tap on a message of the signed-in account replies to it, and a third tap deletes it instead. Other messages
 * keep Discord's own double tap. [after] runs a task once the given milliseconds pass, on the guest's thread, which all
 * of this state stays on.
 */
internal fun quickReplyAndDelete(switch: Switch, after: (delayMs: Long, task: () -> Unit) -> Unit) = switch.gated {
    val sent = latest<String, Sent>(MAX_MESSAGES)
    // Messages load before Ready names the account, so authors are compared at the tap.
    var me: String? = null
    var current: DoubleTap? = null
    var replying: DoubleTap? = null

    Gateway.edit(Ready) { ready -> me = ready.json.optJSONObject("user")?.opt("id") as? String }
    Messages.edit { message ->
        val json = message.json
        val author = json.optJSONObject("author")?.opt("id") as? String ?: return@edit
        val channel = json.opt("channel_id") as? String ?: return@edit
        sent[message.id] = Sent(channel, author, MessageType(json.optLong("type", -1)) in WRITTEN && !json.isEphemeral())
    }

    // Opens the message's sheet as a long press does and presses its Reply.
    fun reply(tap: DoubleTap, list: View, row: WireValue) {
        replying = tap
        after(SHEET_WAIT_MS) { if (replying === tap) replying = null }
        Views.emit(list, "rowLongPress", row)
    }
    Views.edit(REPLY) {
        if (replying != null) {
            replying = null
            Views.emit(this, "press")
        }
    }

    // Android reports double taps only for a list that asks, as Discord's does while its Double tap to react is on.
    Views.edit(CHAT) { if ("rowDoubleTap" !in on.orEmpty()) on = on.orEmpty() + "rowDoubleTap" }
    Views.on(CHAT, "rowDoubleTap") { list, row ->
        // A fourth tap makes a double tap with the third, by now perhaps on the message that took the deleted one's place.
        if (current?.stage == Stage.DELETED) return@on false
        val id = ChatRows.messageAt(list, row)
        val message = sent[id]
        if (id == null || message == null || message.author != me) return@on "rowDoubleTap" in list.on.orEmpty()
        if (message.written) {
            val tap = DoubleTap(message.channel, id)
            current = tap
            after(THIRD_TAP_WAIT_MS) {
                if (current !== tap) return@after
                current = null
                if (tap.stage != Stage.DELETED && ChatRows.messageAt(list, row) == id) reply(tap, list, row)
            }
        }
        false
    }
    Views.on(CHAT, "rowPress") { list, row ->
        val tap = current
        when {
            tap == null || tap.stage == Stage.DELETED -> Unit
            ChatRows.messageAt(list, row) != tap.message -> current = null
            // The double tap's own release arrives as a press after it.
            tap.stage == Stage.TAPPED -> tap.stage = Stage.RELEASED
            else -> {
                tap.stage = Stage.DELETED
                delete(tap.channel, tap.message)
            }
        }
        true
    }
}

// Asks Discord itself, whose gateway then takes the message out of the chat. No sheet or confirmation opens, so nothing
// can be answered for another message.
private fun delete(channel: String, message: String) {
    if (!deletingHere(channel, message)) return
    Rest.send(DeleteMessage, channel, message).whenComplete { _, error ->
        if (error != null) Log.w("Bliola", "cannot delete a message", error)
    }
}

private fun onThisThread(delayMs: Long, task: () -> Unit) {
    Handler(Looper.myLooper()!!).postDelayed(task, delayMs)
}
