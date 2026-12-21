// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("ModeratorBadges")

package app.bliola.extension.discord.chat

import app.bliola.extension.discord.settings.Switch
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.discord.BitwisePermissionFlags
import app.reseam.discord.phoenix.discord.BitwisePermissionFlags.Companion.ADMINISTRATOR
import app.reseam.discord.phoenix.discord.BitwisePermissionFlags.Companion.BAN_MEMBERS
import app.reseam.discord.phoenix.discord.BitwisePermissionFlags.Companion.KICK_MEMBERS
import app.reseam.discord.phoenix.discord.BitwisePermissionFlags.Companion.MANAGE_CHANNELS
import app.reseam.discord.phoenix.discord.BitwisePermissionFlags.Companion.MANAGE_GUILD
import app.reseam.discord.phoenix.discord.BitwisePermissionFlags.Companion.MANAGE_MESSAGES
import app.reseam.discord.phoenix.discord.BitwisePermissionFlags.Companion.MANAGE_ROLES
import app.reseam.discord.phoenix.discord.BitwisePermissionFlags.Companion.MODERATE_MEMBERS
import app.reseam.discord.phoenix.opaque
import app.reseam.discord.phoenix.ui.Copy
import app.reseam.discord.phoenix.ui.KeyedIds
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilityLabel
import app.reseam.discord.phoenix.ui.background
import app.reseam.discord.phoenix.ui.color
import app.reseam.discord.phoenix.ui.copy
import app.reseam.discord.phoenix.ui.fontWeight
import app.reseam.discord.phoenix.ui.margin
import app.reseam.discord.phoenix.ui.padding
import app.reseam.discord.phoenix.ui.radius
import app.reseam.discord.phoenix.ui.text

// The row of a message's names, Discord's badges such as APP after them, beside the message's timestamp.
private val MESSAGE_HEADER = KeyedIds("message.author:").holder()

private val BADGE_PADDING = WireValue.Rect(4f, 0f, 4f, 0f)
private val NO_MARGIN = WireValue.Rect(0f, 0f, 0f, 0f)

/** The badge a member earns with any of [permissions], the owner's by owning the server. */
internal enum class StaffTag(val color: Int, val permissions: List<BitwisePermissionFlags>) {
    OWNER(0xF0B232, emptyList()),
    ADMIN(0xE5484D, listOf(ADMINISTRATOR)),
    MANAGER(0x2FA36B, listOf(MANAGE_GUILD, MANAGE_ROLES, MANAGE_CHANNELS)),
    MOD(0x5865F2, listOf(MANAGE_MESSAGES, KICK_MEMBERS, BAN_MEMBERS, MODERATE_MEMBERS))
}

// After an author's name in chat, the staff tag their permissions in the open server earn. The members are
// followed in a session this or Colored names launched on.
fun moderatorBadges(switch: Switch) = switch.gated {
    Members.follow()
    Views.append(MESSAGE_HEADER) { header, message ->
        val server = OpenServer.id ?: return@append null
        val author = Members.usersOf(message)?.author ?: return@append null
        val (roles, member) = Members.inServer(server, author) ?: return@append null
        staffTag(roles, author, member)?.let { header.badge(it) }
    }
}

/** The tag [user] earns as [member] of the server with [roles]: the owner's, else the first whose permissions they hold. */
internal fun staffTag(roles: ServerRoles, user: String, member: Member): StaffTag? {
    if (user == roles.owner) return StaffTag.OWNER
    val held = roles.permissions(member.roles)
    return StaffTag.entries.firstOrNull { tag -> tag.permissions.any { it in held } }
}

// A badge in the style of Discord's own, such as APP, made from the timestamp's text without the margin that sets it
// on the names' baseline.
private fun View.badge(tag: StaffTag): Copy? {
    val time = parent?.find(MessageTimestamp.match) ?: return null
    return copy(time) {
        edit(time) {
            accessibilityLabel = tag.name
            text = tag.name
            color = opaque(0xFFFFFF)
            background = opaque(tag.color)
            radius = 4f
            padding = BADGE_PADDING
            margin = NO_MARGIN
            fontWeight = 600
        }
    }
}
