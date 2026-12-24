// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.chat

import app.bliola.extension.discord.phoenix.viewIdSet
import app.reseam.discord.phoenix.ui.KeyedIds
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.ViewMatch
import app.reseam.discord.phoenix.ui.ViewProps
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilityId
import app.reseam.discord.phoenix.ui.color
import app.reseam.discord.phoenix.ui.view

// Discord's components, keyed by what they show.
internal val MessageContent = KeyedIds("message.content:")
internal val MessageAuthor = KeyedIds("message.author:")
internal val MessageAvatar = KeyedIds("message.avatar:")
internal val MessageTimestamp = KeyedIds("message.timestamp:")
internal val SearchResult = KeyedIds("search.result:")
private val AlertAction = KeyedIds("alert-action:")

internal val TEXT = view { kind("text") }
internal val IMAGE = view { kind("image") }

internal const val MESSAGE_ROW_ID = "message-row"
internal val MESSAGE_ROW = view { accessibilityId(MESSAGE_ROW_ID) }

/** The chat row this view is in, or null outside of one. */
internal val View.messageRow get() = ancestors.firstOrNull { it.accessibilityId == MESSAGE_ROW_ID }

// The first action of an alert is its primary one.
internal val ALERT = view { kind("modal"); contains(AlertAction.match) }

internal val CONFIRMATION = view { matching(ALERT); contains(view { accessibilityId("alert-message-preview") }) }

/**
 * Follows the color of Discord's timestamps, from a feature's gated install. The returned function gives the muted
 * color for a message's text, which is the last timestamp's color, or the text's own before a timestamp is drawn.
 */
internal fun followTimestampColor(): (View) -> Long? {
    // Views.render both sets and reads it, under its lock.
    var timestamp: Long? = null
    Views.edit(MessageTimestamp) { timestamp = color ?: timestamp }
    return { text -> timestamp ?: text.color }
}

internal fun textSpan(text: String, color: Long?) = ViewProps.Span().also { it.text = text; it.color = color?.toDouble() }

/**
 * Presses the primary action of each alert [match] finds and [take] wants, once [ready] shows inside it. The alert
 * stays as Discord draws it, so an alert that is never pressed can still be answered by hand.
 */
internal fun acceptAlerts(match: ViewMatch, ready: ViewMatch? = null, take: () -> Boolean = { true }) {
    val accepted = viewIdSet()
    val pressed = viewIdSet()
    fun View.accept() {
        if (pressed.add(id)) find(AlertAction.match)?.let { Views.emit(it, "press") }
    }
    Views.edit(match) {
        if (id !in accepted) {
            if (!take()) return@edit
            accepted += id
        }
        // The ready view may come in the same batch, before or after the alert itself, or in a later one.
        if (ready == null || find(ready) != null) accept()
    }
    if (ready != null) Views.edit(view { matching(ready); within(match) }) { ancestors.firstOrNull { it.id in accepted }?.accept() }
}
