// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("DraftPreview")

package app.bliola.extension.discord.chat

import app.bliola.extension.discord.phoenix.onSharePage
import app.bliola.extension.discord.settings.Switch
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.discord.Message
import app.reseam.discord.phoenix.discord.MessageFlags
import app.reseam.discord.phoenix.discord.MessageType
import app.reseam.discord.phoenix.discord.PartialUser
import app.reseam.discord.phoenix.gateway.Gateway
import app.reseam.discord.phoenix.gateway.MessageCreate
import app.reseam.discord.phoenix.gateway.MessageDelete
import app.reseam.discord.phoenix.gateway.Ready
import app.reseam.discord.phoenix.gateway.UserUpdate
import app.reseam.discord.phoenix.host.Host
import app.reseam.discord.phoenix.host.Networking
import app.reseam.discord.phoenix.host.respond
import app.reseam.discord.phoenix.snowflake
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.on
import app.reseam.discord.phoenix.ui.view
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import org.json.JSONObject

private val COMPOSER = view { accessibilityId("composer") }
private val SEND = view { accessibilityId("send") }
private val SENT = Regex("/channels/\\d+/messages$")
private val UNKNOWN_MESSAGE = """{"message":"Unknown Message","code":10008}""".toByteArray()

private class Preview(val id: String, val channel: String, val server: String?)

@Volatile
private var me: JSONObject? = null

@Volatile
private var shown: Preview? = null

// A long press on Send shows the draft as a message only this phone sees, the way Discord shows its own ephemeral
// replies. The preview lives only in Phoenix: a request that names it is answered here as Discord would answer for a
// message it does not know, and it goes when a message is sent or another preview takes its place. The user and the
// channel are followed and a shown preview stays guarded with the switch off too, so it can turn on and off mid-session.
fun draftPreview(switch: Switch) {
    OpenServer.follow()
    ChatChannel.follow()
    // A throw here would undo the other features' Ready edits. The user is copied, since later edits change it in place.
    Gateway.edit(Ready) { ready -> ready.json.optJSONObject("user")?.let { me = JSONObject(it.toString()) } }
    Gateway.edit(UserUpdate) { me = JSONObject(it.json.toString()) }
    Host.on(Networking.Request) { request ->
        val preview = shown
        if (preview != null && (preview.id in request.url || request.payload.contains(preview.id.toByteArray()))) {
            request.respond(404, UNKNOWN_MESSAGE)
            return@on false
        }
        // The preview is in the chats, and what the share page sends leaves it there.
        if (preview != null && request.method == "POST" && SENT.containsMatchIn(request.url) && !onSharePage.get()) remove(preview)
        true
    }
    switch.gated {
        Views.edit(SEND) { if ("longPress" !in on.orEmpty()) on = on.orEmpty() + "longPress" }
        Views.on(SEND, "longPress") { send, _ -> !preview(send) }
    }
}

/** Shows the draft beside the [send] button in its chat, and returns false when there is none to show. */
private fun preview(send: View): Boolean {
    val channel = ChatChannel.of(send) ?: return false
    val author = me ?: return false
    // The box also holds text Discord put there itself, such as a picked emoji or a restored draft.
    val composer = send.ancestors.firstNotNullOfOrNull { it.find(COMPOSER) }
    val text = (composer?.prop("value") as? WireValue.Bytes)?.text?.takeIf(String::isNotBlank) ?: return false
    val server = OpenServer.id
    shown?.let(::remove)
    val now = System.currentTimeMillis()
    val message = Message().apply {
        id = snowflake(now)
        channelId = channel
        this.author = PartialUser(author)
        content = text
        timestamp = isoTime(now)
        editedTimestamp = null
        tts = false
        mentionEveryone = false
        mentions = mutableListOf()
        mentionRoles = mutableListOf()
        attachments = mutableListOf()
        embeds = mutableListOf()
        components = mutableListOf()
        pinned = false
        type = MessageType.DEFAULT
        flags = MessageFlags.EPHEMERAL
    }
    shown = Preview(message.id, channel, server)
    Gateway.dispatch(MessageCreate, MessageCreate(message.json.putOpt("guild_id", server)))
    return true
}

private fun remove(preview: Preview) {
    shown = null
    Gateway.dispatch(MessageDelete, MessageDelete(JSONObject().put("id", preview.id).put("channel_id", preview.channel).putOpt("guild_id", preview.server)))
}

// The id is ASCII digits, so a JSON or form body holds its bytes as they are, and an upload is never decoded.
private fun ByteArray.contains(part: ByteArray): Boolean {
    for (at in 0..size - part.size) {
        var matched = 0
        while (matched < part.size && this[at + matched] == part[matched]) matched++
        if (matched == part.size) return true
    }
    return false
}

private fun isoTime(time: Long): String =
    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ROOT).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date(time))
