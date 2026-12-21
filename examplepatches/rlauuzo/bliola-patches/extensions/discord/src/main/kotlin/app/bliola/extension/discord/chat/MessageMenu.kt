// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.chat

import app.bliola.extension.discord.layout.ROW
import app.bliola.extension.discord.layout.copyGroup
import app.bliola.extension.discord.layout.iconUri
import app.reseam.discord.phoenix.ui.Copy
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilityId
import app.reseam.discord.phoenix.ui.accessibilityLabel
import app.reseam.discord.phoenix.ui.text
import app.reseam.discord.phoenix.ui.uri
import app.reseam.discord.phoenix.ui.view

// A long press opens its menu at once, so one that opens later was asked for by something else.
private const val MENU_DELAY_NS = 3_000_000_000L

// A message without text has no Copy Text, but still a Copy Message Link beside where it would be.
private val SOURCE_IDS = setOf("message.actions.copy_text", "message.actions.copy_link")
private val SOURCE = view { matching(ROW); has({ it.accessibilityId in SOURCE_IDS }, true) }
private val GROUP = view { child(SOURCE) }
private val GROUPS = view { child(GROUP) }
private val MENU = view { kind("sheet"); contains(SOURCE) }

/** A row for the message menu, left out for a message [label] gives null for. A press closes the menu after [press]. */
internal class MenuRow(val id: String, val icon: String, val label: (message: String) -> String?, val press: (message: String) -> Unit)

/**
 * Adds [rows] to the message menu, in a group of their own after Discord's. Call it inside a feature's `switch.gated`.
 * A chat row that shows media alone gets none, since the same media may be another message's, in another chat.
 */
internal fun addToMessageMenu(rows: List<MenuRow>) {
    val opened = OpenedMenu<String>()
    // The menu itself does not say whose it is, so the long press that opens it does. A long press on anything
    // else, such as a channel, makes that no message.
    Views.on(view { on("rowLongPress") }, "rowLongPress") { list, row ->
        opened.longPressed(ChatRows.messageAt(list, row))
        true
    }
    Views.on(view { on("longPress") }, "longPress") { pressed, _ ->
        opened.longPressed(pressed.messageRow?.let(ChatRows::carriedId))
        true
    }
    Views.append(GROUPS) { groups ->
        opened.subjectOf(groups)?.let { message -> group(groups, rows.mapNotNull { row -> row.label(message)?.let { row to it } }) }
    }
    rows.forEach { row ->
        Views.on(view { accessibilityId(row.id) }, "press") { pressed, _ ->
            opened.subjectOf(pressed)?.let(row.press)
            Views.all(MENU).forEach { Views.send(it, "dismiss") }
            Views.refresh()
            false
        }
    }
}

/** What the open message menu is about, such as a message or one of its files. It is used on the guest's thread alone. */
internal class OpenedMenu<T : Any> {
    private var subject: T? = null
    private var pressedAt = 0L
    private var menu: Int? = null

    fun longPressed(subject: T?) {
        this.subject = subject
        pressedAt = System.nanoTime()
        menu = null
    }

    /** What was long-pressed to open the menu [view] is in, or null for a menu that no such press opened. */
    fun subjectOf(view: View): T? {
        val shown = view.ancestors.firstOrNull { it.kind == "sheet" }?.id ?: return null
        if (menu == null && System.nanoTime() - pressedAt < MENU_DELAY_NS) menu = shown
        return subject.takeIf { menu == shown }
    }
}

private fun group(groups: View, rows: List<Pair<MenuRow, String>>): Copy? {
    val source = groups.find(SOURCE) ?: return null
    return copyGroup(source, rows) { (row, label) ->
        edit(source) {
            accessibilityId = row.id
            accessibilityLabel = label
        }
        edit(IMAGE) { uri = iconUri(row.icon) }
        edit(TEXT) { text = label }
    }
}
