// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("Privacy")

package app.bliola.extension.discord.privacy

import app.bliola.extension.discord.chat.objects
import app.bliola.extension.discord.settings.Switch
import app.reseam.discord.phoenix.discord.StatusType
import app.reseam.discord.phoenix.gateway.Gateway
import app.reseam.discord.phoenix.gateway.Ready
import app.reseam.discord.phoenix.host.Host
import app.reseam.discord.phoenix.host.Networking
import app.reseam.discord.phoenix.host.WebSocket
import app.reseam.discord.phoenix.host.respond
import app.reseam.discord.phoenix.rest.AcknowledgeGuild
import app.reseam.discord.phoenix.rest.AcknowledgeGuildFeature
import app.reseam.discord.phoenix.rest.AcknowledgeMessage
import app.reseam.discord.phoenix.rest.AcknowledgePinnedMessages
import app.reseam.discord.phoenix.rest.AcknowledgeUserFeature
import app.reseam.discord.phoenix.rest.BulkUpdateReadStates
import app.reseam.discord.phoenix.rest.CreateMessage
import app.reseam.discord.phoenix.rest.CreateThread
import app.reseam.discord.phoenix.rest.EditMessage
import app.reseam.discord.phoenix.rest.Rest
import app.reseam.discord.phoenix.rest.TriggerTypingIndicator
import java.net.URI
import org.json.JSONObject

private const val PRESENCE_UPDATE = 3

@Volatile
private var pickedStatus = StatusType.ONLINE

@Volatile
private var analyticsSwitch: Switch? = null

fun blockAnalytics(switch: Switch) {
    analyticsSwitch = switch
    switch.gated {
        // Discord's docs leave the analytics and client metrics routes out.
        Host.on(Networking.Request) { request ->
            val analytics = request.method == "POST" && isAnalyticsUrl(request.url)
            if (analytics) request.respond(204)
            !analytics
        }
    }
}

/**
 * The patch asks this as Discord starts AppsFlyer, which reports each launch through connections of its own. That can
 * come before Phoenix's features, so it is true until the switch is known.
 */
fun blocksAnalytics(): Boolean = analyticsSwitch?.enabled ?: true

@Volatile
private var crashReportsBlocked = true

// An early feature, as crash reporting starts before Phoenix does.
fun blockCrashReports(switch: Switch) {
    crashReportsBlocked = switch.enabled
}

/** The patch passes the DSN of Sentry and Phoenix through this. Sentry treats an empty one as disabled. */
fun filterCrashDsn(dsn: String?): String? = if (crashReportsBlocked) "" else dsn

fun cleanOutgoingLinks(switch: Switch) = switch.gated {
    Rest.edit(CreateMessage) { it.body.json.cleanContent() }
    Rest.edit(EditMessage) { it.body.json.cleanContent() }
    // A forum post carries its first message.
    Rest.edit(CreateThread) { it.body.message?.json?.cleanContent() }
    // Discord's docs leave this route out.
    Host.edit(Networking.Request) { request ->
        if ("/users/@me/scheduled-messages" !in request.url) return@edit
        val message = JSONObject(request.payload.decodeToString().ifEmpty { return@edit })
        message.cleanContent()
        request.payload = message.toString().toByteArray()
    }
}

/** Cleans the links in a message's text. A message without text, such as a sticker, has none or a JSON null. */
private fun JSONObject.cleanContent() {
    (opt("content") as? String)?.let { put("content", cleanLinks(it)) }
}

// Keeps the status the user picked, which may be Idle itself, when Discord turns idle in the background. The
// presence's `afk` stays, as the server sends push notifications only while it is set. The picked status is tracked
// while the switch is off too, so turning it on mid-session keeps it.
fun disableIdleStatus(switch: Switch) {
    // A throw here would undo the other features' Ready edits, so every field is read as optional. Not every Ready
    // lists the sessions, and one without them keeps the last known status.
    Gateway.on(Ready) { ready ->
        val id = ready.json.opt("session_id") as? String
        val sessions = ready.json.optJSONArray("sessions")
        if (id != null && sessions != null) {
            val session = sessions.objects().find { it.opt("session_id") == id }
            (session?.opt("status") as? String)?.let { pickedStatus = StatusType(it) }
        }
        true
    }
    Host.edit(WebSocket.SendText) { message ->
        val text = message.payload.decodeToString()
        if (!text.startsWith("{") || "\"status\"" !in text) return@edit
        val frame = JSONObject(text)
        // Voice sockets send their heartbeat as op 3 too, without a status.
        val presence = frame.optJSONObject("d")?.takeIf { frame.optInt("op") == PRESENCE_UPDATE } ?: return@edit
        val status = StatusType(presence.opt("status") as? String ?: return@edit)
        if (status != StatusType.IDLE || presence.optLong("since") == 0L) {
            pickedStatus = status
        } else if (switch.enabled) {
            presence.put("status", pickedStatus.value).put("since", 0)
            message.payload = frame.toString().toByteArray()
        }
    }
}

fun hideTypingIndicator(switch: Switch) = switch.gated {
    Rest.answer(TriggerTypingIndicator) { it.request.respond(204) }
}

fun localReadState(switch: Switch) = switch.gated {
    Rest.answer(AcknowledgeMessage) { it.respond { token = null } }
    Rest.answer(AcknowledgeGuildFeature) { it.respond { token = null } }
    Rest.answer(AcknowledgeUserFeature) { it.respond { token = null } }
    Rest.answer(BulkUpdateReadStates) { it.request.respond(204) }
    Rest.answer(AcknowledgeGuild) { it.request.respond(204) }
    Rest.answer(AcknowledgePinnedMessages) { it.request.respond(204) }
}

internal fun isAnalyticsUrl(url: String): Boolean =
    runCatching {
        val path = URI(url).path?.trimEnd('/') ?: return@runCatching false
        // The last one reports how sending the first went.
        listOf("/science", "/metrics/v2", "/beaker").any(path::endsWith)
    }.getOrDefault(false)
