// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("MessageHistory")

package app.bliola.extension.discord.chat

import app.bliola.extension.discord.settings.Switch
import app.bliola.extension.discord.settings.application
import app.reseam.discord.phoenix.Messages
import app.reseam.discord.phoenix.discord.Message
import app.reseam.discord.phoenix.discord.MessageFlags
import app.reseam.discord.phoenix.gateway.Gateway
import app.reseam.discord.phoenix.gateway.MessageDelete
import app.reseam.discord.phoenix.gateway.MessageDeleteBulk
import app.reseam.discord.phoenix.gateway.MessageUpdate
import app.reseam.discord.phoenix.host.Host
import app.reseam.discord.phoenix.host.event.Http
import app.reseam.discord.phoenix.rest.DeleteMessage
import app.reseam.discord.phoenix.rest.ListMessages
import app.reseam.discord.phoenix.rest.Logout1
import app.reseam.discord.phoenix.rest.Rest
import app.reseam.discord.phoenix.ui.Copy
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.ViewProps
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilityLabel
import app.reseam.discord.phoenix.ui.background
import app.reseam.discord.phoenix.ui.copy
import app.reseam.discord.phoenix.ui.paragraphs
import app.reseam.discord.phoenix.ui.record
import app.reseam.discord.phoenix.ui.spans
import app.reseam.discord.phoenix.ui.view
import app.reseam.discord.phoenix.wire
import java.io.File
import org.json.JSONArray
import org.json.JSONObject

private const val MAX_MESSAGES = 1000
private const val DELETED_BACKGROUND = 0x33F23F43L
private const val QUOTE_BAR_WIDTH = 4.0
private const val QUOTE_GAP = 8.0
private const val QUOTE_BAR_ALPHA = 0x66000000L

// Discord's page size when a request names none.
private const val DEFAULT_LIMIT = 50L

// A chat row's header and content, over the view that flashes the row on a jump to it.
private val ROW_BODY = view { follows(view { accessibilityId("jump-flash") }); within(MESSAGE_ROW) }

private val archive by lazy { MessageArchive(File(application.filesDir, "bliola/message-history.json")).also(::clearOnLogout) }

/**
 * Call this before a feature deletes a message itself, since its own requests skip the hooks below. It lets the
 * message go and returns whether Discord still has it, so whether to send the delete.
 */
internal var deletingHere: (channel: String, message: String) -> Boolean = { _, _ -> true }
    private set

// Both features take the archive outside their switch, so a logout clears it while they are off too. They apply after
// a restart because they read every message Discord's gateway sends, which costs nothing in a session they are off in.
fun keepDeletedMessages(switch: Switch) = keepDeletedMessages(switch, archive)

fun localEditHistory(switch: Switch) = localEditHistory(switch, archive)

internal fun clearOnLogout(archive: MessageArchive) = Rest.edit(Logout1) { archive.clear() }

/**
 * Keeps a message someone else deletes from Phoenix's view of the gateway, so it stays in the chat with a red
 * background, and puts it back into the history Discord answers with. One deleted on this phone goes as usual.
 */
internal fun keepDeletedMessages(switch: Switch, archive: MessageArchive) = switch.gated {
    val seen = latest<String, JSONObject>(MAX_MESSAGES)
    val deletedHere = HashSet<String>()

    // A throw in these handlers would undo the other features' edits, so every field an event may lack is optional.
    fun keep(id: Any?, server: Any?): Boolean {
        if (id !is String || id in deletedHere) return false
        val message = seen[id]?.takeUnless { it.isEphemeral() } ?: return false
        // Discord names the server in gateway events, but not in the history it answers with.
        archive.keep(message.putOpt("guild_id", server))
        Views.refresh()
        return true
    }

    // Messages that Hide blocked messages hides never get here, so their deletes pass.
    Messages.edit { message ->
        val known = seen[message.id]
        if (message is MessageUpdate) {
            // An update may carry only what changed.
            known ?: return@edit
            message.json.keys().forEach { known.put(it, message.json.get(it)) }
        } else {
            seen[message.id] = message.json
        }
        ChatRows.index(message.json)
    }
    Gateway.on(MessageDelete) { delete -> !keep(delete.json.opt("id"), delete.json.opt("guild_id")) }
    Gateway.on(MessageDeleteBulk) { delete ->
        val ids = delete.json.optJSONArray("ids") ?: return@on true
        val gone = (0 until ids.length()).map(ids::opt).filterNot { keep(it, delete.json.opt("guild_id")) }
        delete.json.put("ids", JSONArray(gone))
        gone.isNotEmpty()
    }
    // Marked before the request leaves, so it does not matter whether its answer or the gateway's delete comes first.
    deletingHere = { channel, message ->
        deletedHere += message
        val kept = archive.forget(message)
        // Discord no longer has a kept message, so this delete is for Phoenix alone.
        if (kept != null) {
            val delete = JSONObject().put("id", message).put("channel_id", channel).putOpt("guild_id", kept.opt("guild_id"))
            Gateway.dispatch(MessageDelete, MessageDelete(delete))
        }
        kept == null
    }
    Rest.on(DeleteMessage) { request ->
        deletingHere(request.channelId, request.messageId).also { send -> if (!send) request.respond(204) }
    }

    // Hide blocked messages may shorten a page before the handler below sees it, so the page's length is read from
    // Discord's own answer, which takers get first.
    var answer: Http? = null
    Host.take(Http) {
        answer = it
        false
    }
    Rest.onResponse(ListMessages) { request, history ->
        // Hide blocked messages has passed over this page already, and a kept message's author may be blocked since.
        val kept = archive.kept(request.channelId).filterNot { hidesMessagesOf(it.optJSONObject("author")?.optString("id").orEmpty()) }
            .ifEmpty { return@onResponse }
        kept.forEach(ChatRows::index)
        val limit = runCatching { request.limit }.getOrDefault(DEFAULT_LIMIT).toInt()
        val full = JSONArray(answer!!.payload.decodeToString()).length() >= limit
        val page = pageWith(kept.map(::Message), history.body, request, limit, full)
        history.body.clear()
        history.body.addAll(page)
    }
    Views.edit(ROW_BODY) { if (parent?.let(ChatRows::messageOf)?.let(archive::isKept) == true) background = DELETED_BACKGROUND }
}

/**
 * The [history] Discord would answer [request] with if it still had the [kept] messages, newest first. A [full] page
 * reaches only as far as its last message, and a shorter one to the end of the channel.
 */
private fun pageWith(kept: List<Message>, history: List<Message>, request: ListMessages, limit: Int, full: Boolean): List<Message> {
    val ids = history.mapTo(HashSet()) { it.id.toLong() }
    val oldest = ids.minOrNull() ?: Long.MAX_VALUE
    val newest = ids.maxOrNull() ?: Long.MIN_VALUE
    val after = request.after?.toLong()
    val covered = when {
        request.around != null -> oldest..newest
        after != null -> (after + 1)..(if (full) newest else Long.MAX_VALUE)
        else -> (if (full) oldest else Long.MIN_VALUE)..(request.before?.toLong() ?: Long.MAX_VALUE) - 1
    }
    val page = (history + kept.filter { it.id.toLong() in covered && it.id.toLong() !in ids }).sortedByDescending { it.id.toLong() }
    // What no longer fits comes with the next page, which starts where this one ends.
    return when {
        request.around != null -> page
        after != null -> page.takeLast(limit)
        else -> page.take(limit)
    }
}

// Discord drops an ephemeral message from the chat by itself, and Draft preview shows drafts as one.
internal fun JSONObject.isEphemeral() = MessageFlags.EPHEMERAL in MessageFlags(optLong("flags"))

/** Shows the last versions of an edited message this phone saw under its text, newest first, as Discord draws a quote. */
internal fun localEditHistory(switch: Switch, archive: MessageArchive) = switch.gated {
    val shown = latest<String, String>(MAX_MESSAGES)
    Messages.edit { message ->
        if (message.json.isEphemeral()) return@edit
        val content = message.json.opt("content") as? String ?: return@edit
        val before = shown.put(message.id, content)
        if (before.isNullOrBlank() || before == content) return@edit
        archive.addEdit(message.id, before)
        Views.refresh()
    }
    Views.append(MessageContent) { content, message ->
        archive.edits(message).ifEmpty { null }?.let { quote(content, it.asReversed().joinToString("\n")) }
    }
}

// A copy of the message's text, in the muted color of Discord's timestamps.
private fun quote(content: View, quoted: String): Copy? {
    val text = content.find(TEXT) ?: return null
    val muted = mutedColor(text) ?: return null
    return copy(text) {
        edit(text) {
            accessibilityLabel = quoted
            spans = listOf(textSpan(quoted, muted))
            paragraphs = listOf(
                ViewProps.Paragraph(
                    record(
                        "kind" to wire("quote"),
                        "start" to wire(0),
                        "end" to wire(quoted.length),
                        "color" to wire(muted and 0xFFFFFFL or QUOTE_BAR_ALPHA),
                        "width" to wire(QUOTE_BAR_WIDTH),
                        "gap" to wire(QUOTE_GAP)
                    )
                )
            )
        }
    }
}
