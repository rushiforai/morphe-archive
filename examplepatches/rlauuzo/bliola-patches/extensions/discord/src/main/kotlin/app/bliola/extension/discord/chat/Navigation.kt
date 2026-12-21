// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.chat

import app.reseam.discord.phoenix.Phoenix
import app.reseam.discord.phoenix.ui.KeyedIds
import app.reseam.discord.phoenix.ui.ViewMatch
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilitySelected
import app.reseam.discord.phoenix.ui.view
import java.util.concurrent.atomic.AtomicBoolean

/**
 * The item of [items] Discord's navigation shows selected, or null once [none] shows selected. Call [follow] when a
 * feature registers, then read [id].
 */
internal class Selected(private val items: KeyedIds, private val none: ViewMatch? = null) {
    @Volatile
    private var selected: String? = null
    private val following = AtomicBoolean()

    val id: String? get() = selected

    fun follow() {
        if (!following.compareAndSet(false, true)) return
        Phoenix.ungated {
            Views.edit(items) { shown -> if (accessibilitySelected == true) selected = shown else if (selected == shown) selected = null }
            none?.let { Views.edit(it) { if (accessibilitySelected == true) selected = null } }
        }
    }
}

/** A server in Discord's server rail, keyed by its id. */
internal val ServerItem = KeyedIds("navigation.server:")

/** The open server, or null in direct messages. */
internal val OpenServer = Selected(ServerItem, none = view { accessibilityId("navigation.messages") })

internal val OpenChannel = Selected(KeyedIds("navigation.channel:"))
