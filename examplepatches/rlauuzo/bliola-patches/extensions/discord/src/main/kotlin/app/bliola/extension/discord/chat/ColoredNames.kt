// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("ColoredNames")

package app.bliola.extension.discord.chat

import app.bliola.extension.discord.settings.Switch
import app.reseam.discord.phoenix.opaque
import app.reseam.discord.phoenix.ui.KeyedIds
import app.reseam.discord.phoenix.ui.ViewProps
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.color
import app.reseam.discord.phoenix.ui.spans

// Phoenix may wrap a mention, or the name after its @, in bidi isolates.
private val ISOLATES = charArrayOf('\u2068', '\u2069')

private val MESSAGE_TEXT = KeyedIds("message.content:").part(TEXT)

// Mentions take the member's role color in the open server, as Discord gives authors and member lists. The members
// are followed in a session this or Moderator badges launched on.
fun coloredNames(switch: Switch) = switch.gated {
    Members.follow()
    Views.edit(MESSAGE_TEXT) { message ->
        val server = OpenServer.id ?: return@edit
        val mentions = Members.usersOf(message)?.mentions?.takeIf { it.isNotEmpty() } ?: return@edit
        val spans = spans ?: return@edit
        var colored = false
        for (span in spans) {
            val user = span.mentioned(server, mentions) ?: continue
            val color = Members.inServer(server, user)?.let { (roles, member) -> roles.color(member.roles) } ?: continue
            span.color = opaque(color).toDouble()
            colored = true
        }
        if (colored) this.spans = spans
    }
}

// A mention shows @ and the member's server nickname, else the user's display name or username.
private fun ViewProps.Span.mentioned(server: String, mentions: List<Mention>): String? {
    val shown = text?.trim(*ISOLATES)?.takeIf { it.startsWith('@') } ?: return null
    val name = shown.substring(1).trim(*ISOLATES)
    return mentions.firstOrNull { name == Members.memberOf(server, it.id)?.nick || name == it.globalName || name == it.username }?.id
}
