// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.layout

import app.bliola.extension.discord.settings.Switch
import app.reseam.discord.phoenix.Phoenix
import app.reseam.discord.phoenix.ui.CloneEdit
import app.reseam.discord.phoenix.ui.Copy
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.ViewProps.FloatOrString
import app.reseam.discord.phoenix.ui.ViewMatch
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilityId
import app.reseam.discord.phoenix.ui.borderColor
import app.reseam.discord.phoenix.ui.borderSides
import app.reseam.discord.phoenix.ui.borderWidth
import app.reseam.discord.phoenix.ui.copy
import app.reseam.discord.phoenix.ui.height
import app.reseam.discord.phoenix.ui.hidden
import app.reseam.discord.phoenix.ui.radius
import app.reseam.discord.phoenix.ui.radiusBottomLeft
import app.reseam.discord.phoenix.ui.radiusBottomRight
import app.reseam.discord.phoenix.ui.radiusTopLeft
import app.reseam.discord.phoenix.ui.radiusTopRight
import app.reseam.discord.phoenix.ui.role
import app.reseam.discord.phoenix.ui.uri
import app.reseam.discord.phoenix.ui.view

// Discord's grouped lists, in settings, sheets and menus. A row has a role, and rows are separated by a view one
// point high between them or by their bottom border.
internal val ROW = view { has(View::role, "button") }

private val SEPARATOR = view { has(View::height, FloatOrString.Float(1f)); has(View::role, null) }

internal fun iconUri(name: String) = "res://$name"

internal fun icon(name: String) = view { has(View::uri, iconUri(name)) }

/** Whether this row is in Discord's settings and shows [icon], since a row's id there is its translated label. */
internal fun View.isSettingsRow(icon: ViewMatch) = isInSettings() && find(icon) != null

internal fun View.isInSettings() = ancestors.any { it.accessibilityId == "settings-phone" }

private class HiddenRow(private val switch: Switch?, val matches: (View) -> Boolean) {
    val on get() = switch?.enabled != false
}

private val hiddenRows = mutableListOf<HiddenRow>()

private fun View.isHiddenRow() = role == "button" && hiddenRows.any { it.on && it.matches(this) }

/** Whether every row from [first] on is hidden. */
private fun hidesRowsFrom(first: View?) = generateSequence(first) { it.next }.filter { it.role == "button" || it.role == "switch" }.all { it.isHiddenRow() }

/**
 * Hides the row that [isRow] knows among Discord's buttons, while [switch] is on when given, with the separator after
 * it. The separator before it goes once every row after it is hidden, and a list left without rows goes with its header.
 */
internal fun hideRow(switch: Switch? = null, isRow: (View) -> Boolean) {
    // One set of rules serves every hidden row, since phoenix-runtime tests each rule on every changed view and its ancestors.
    if (hiddenRows.isEmpty()) Phoenix.gated({ hiddenRows.any { it.on } }, ::hideRows)
    hiddenRows += HiddenRow(switch, isRow)
}

private fun hideRows() {
    val row = view { has(View::isHiddenRow, true) }
    val list = view { child(row) }
    val header = view { kind("text"); precedes(list) }
    Views.hide(row)
    Views.hide(view { matching(SEPARATOR); follows(row) })
    Views.edit(view { matching(SEPARATOR); precedes(row) }) { if (hidesRowsFrom(next)) hidden = true }
    Views.edit(list) { if (hidesRowsFrom(children.firstOrNull())) hidden = true }
    Views.edit(view { childCount(2); child(header) }) { if (hidesRowsFrom(children.last().children.firstOrNull())) hidden = true }
}

/** Styles this row as its list's last, after another: square top corners, no separator, and the list's rounded bottom corners. */
internal fun View.lastRow() {
    radiusTopLeft = 0f
    radiusTopRight = 0f
    borderWidth = 0f
    val corner = ancestors.firstNotNullOfOrNull { it.radius } ?: return
    radiusBottomLeft = corner
    radiusBottomRight = corner
}

/** Styles this row as one with another after it: [like]'s separator, and square bottom corners. */
internal fun View.innerRow(like: View) {
    borderSides = like.borderSides
    borderColor = like.borderColor
    borderWidth = like.borderWidth
    radiusBottomLeft = 0f
    radiusBottomRight = 0f
}

/**
 * A copy of [source]'s group for [Views.append], with a row for each of [items] instead of its own, or null without
 * items. Each row is a copy of [source] that [content] fills in. The rows are separated and rounded as the group's
 * are, and show even when what they copy is hidden.
 */
internal fun <T> copyGroup(source: View, items: List<T>, content: CloneEdit.(T) -> Unit): Copy? {
    if (items.isEmpty()) return null
    val group = source.parent ?: return null
    // The group's first row has its top corners, and in a group without separators the border that separates it.
    val first = group.children.first { it.role == source.role }
    val separator = group.children.firstOrNull { it.role == null && it.previous?.role == source.role }
    val rows = items.flatMapIndexed { index, item ->
        val row = copy(source) {
            edit(source) {
                hidden = false
                if (index == items.lastIndex) lastRow() else innerRow(first)
                radiusTopLeft = if (index == 0) first.radiusTopLeft else 0f
                radiusTopRight = if (index == 0) first.radiusTopRight else 0f
            }
            content(item)
        }
        listOfNotNull(separator?.takeIf { index > 0 }?.let { copy(it) { edit(it) { hidden = false } } }, row)
    }
    return copy(group, rows) { edit(group) { hidden = false } }
}
