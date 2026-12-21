// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("BlockedMessages")

package app.bliola.extension.discord.chat

import app.bliola.extension.discord.settings.Switch
import app.reseam.discord.phoenix.Messages
import app.reseam.discord.phoenix.discord.RelationshipType
import app.reseam.discord.phoenix.gateway.Gateway
import app.reseam.discord.phoenix.gateway.Ready
import app.reseam.discord.phoenix.gateway.RelationshipAdd
import app.reseam.discord.phoenix.gateway.RelationshipRemove
import app.reseam.discord.phoenix.gateway.RelationshipUpdate
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.view
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean
import org.json.JSONObject

// Discord collapses a run of blocked messages to a row holding one pressable label, outside any message, until its
// own press opens it.
private val COLLAPSED = view {
    on("press")
    childCount(1)
    child(TEXT)
    only()
    has({ it.messageRow }, null)
    within(MESSAGE_LIST)
}

// Hide blocked messages' switch. Show blocked messages yields to it, as hidden messages leave no row to open.
@Volatile
private var hiding: Switch? = null

fun hideBlockedMessages(switch: Switch) {
    hiding = switch
    BlockedUsers.follow()
    switch.gated { Messages.hide { it.author.id in BlockedUsers } }
}

/** Whether Hide blocked messages hides [author]'s messages now. */
internal fun hidesMessagesOf(author: String) = hiding?.enabled == true && author in BlockedUsers

fun showBlockedMessages(switch: Switch) {
    BlockedUsers.follow()
    switch.gated {
        val opened = ConcurrentHashMap.newKeySet<Int>()
        Views.edit(COLLAPSED) {
            if (hiding?.enabled != true && BlockedUsers.any && opened.add(id)) Views.send(this, "press")
        }
    }
}

// Users the account blocked or ignored, followed while both switches are off too, so turning one on applies at once.
private object BlockedUsers {
    // Blocking and ignoring are separate facts of a relationship. A user is kept only while one of them is true.
    private class Facts(val blocked: Boolean, val ignored: Boolean)

    // Ready swaps in a whole new map, so a reader never sees it half filled.
    @Volatile
    private var users = ConcurrentHashMap<String, Facts>()
    private val following = AtomicBoolean()

    val any get() = users.isNotEmpty()

    operator fun contains(user: String) = users.containsKey(user)

    // A throw here would undo the other features' edits of the event, so every field is read as optional.
    fun follow() {
        if (!following.compareAndSet(false, true)) return
        Gateway.on(Ready) { ready ->
            ready.json.optJSONArray("relationships")?.let { relationships ->
                val known = ConcurrentHashMap<String, Facts>()
                relationships.objects().forEach { known.track(it) }
                val hadAny = any
                users = known
                // Rows Discord drew before any block was known were left closed.
                if (!hadAny && any) Views.refresh()
            }
            true
        }
        Gateway.on(RelationshipAdd) { users.track(it.json); true }
        Gateway.on(RelationshipUpdate) { users.track(it.json); true }
        Gateway.on(RelationshipRemove) { relationship ->
            (relationship.json.opt("id") as? String)?.let(users::remove)
            true
        }
    }

    // An update carries only the fields that changed, so each fact changes only when its field is present.
    private fun ConcurrentHashMap<String, Facts>.track(relationship: JSONObject) {
        val id = relationship.opt("id") as? String ?: return
        val type = (relationship.opt("type") as? Number)?.toLong()
        val ignored = relationship.opt("user_ignored") as? Boolean
        compute(id) { _, known ->
            Facts(
                blocked = type?.let { RelationshipType(it) == RelationshipType.BLOCKED } ?: known?.blocked ?: false,
                ignored = ignored ?: known?.ignored ?: false
            ).takeIf { it.blocked || it.ignored }
        }
    }
}
