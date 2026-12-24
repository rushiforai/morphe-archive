// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.premium

import android.util.Log
import app.bliola.extension.discord.chat.TEXT
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.host.AppIcon
import app.reseam.discord.phoenix.host.Host
import app.reseam.discord.phoenix.host.event.AppIcon as AppIconResult
import app.reseam.discord.phoenix.string
import app.reseam.discord.phoenix.ui.KeyedIds
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilitySelected
import app.reseam.discord.phoenix.ui.copy
import app.reseam.discord.phoenix.ui.hidden
import app.reseam.discord.phoenix.ui.role
import app.reseam.discord.phoenix.ui.view
import app.reseam.discord.phoenix.wire

internal const val DEFAULT_ICON = "AppIcon"

private val AppIconRow = KeyedIds("app-icon-")

/**
 * Every icon sets itself through Discord's own AppIcon module, with no Nitro check. Phoenix believes
 * the default is set, so the radio follows the icon set here instead of Phoenix's.
 */
internal object AppIcons {
    @Volatile
    internal var chosen: String? = null

    @Volatile
    internal var confirmed: String? = null

    private var latestRequest = 0
    private var confirmedToken = 0
    private val pending = LinkedHashMap<Int, String>()
    private val label = view { child(TEXT) }
    // phoenix-runtime tests these on every changed view and its ancestors, and the row's role rules out most of them cheaply.
    private val content = AppIconRow.part(view { has({ it.parent?.role }, "radio"); child(label) })
    private val radio = AppIconRow.part(view { has({ it.parent?.parent?.role }, "radio"); follows(label) })

    fun install() {
        Views.hide(view { kind("stack"); child(view { accessibilityId("app-icons-nitro-upsell") }) })
        Views.on(AppIconRow, "press") { _, id, _ ->
            select(id, onError = { Log.w("Bliola", "app icon: $it") }) { onResult ->
                Host.request(AppIcon.Set, AppIconResult, AppIconResult::id, { request -> AppIcon.Set(id, request) }) { result ->
                    onResult(result.error)
                }
            }
            false
        }
        // Phoenix puts back a Nitro icon it finds set, so it is only ever told of the default.
        Host.onReply(AppIcon.Current) { _, reply -> onCurrentReply(reply["id"]) { reply["id"] = it } }
        Views.edit(AppIconRow) { icon -> chosen?.let { accessibilitySelected = icon == it } }
        Views.edit(radio) { icon -> chosen?.let { hidden = icon != it } }
        Views.append(content) { content, icon ->
            if (icon != chosen || content.findAll(radio.match).any { !it.copied }) return@append null
            Views.all(radio.match).firstOrNull { !it.copied }?.let { template -> copy(template) { edit(template) { hidden = false } } }
        }
    }

    internal fun select(
        id: String,
        onError: (String) -> Unit = {},
        refresh: () -> Unit = Views::refresh,
        apply: ((String?) -> Unit) -> Unit
    ) {
        val token = ++latestRequest
        pending[token] = id
        chosen = id
        refresh()
        apply { error ->
            pending.remove(token)
            if (error == null) {
                if (token >= confirmedToken) {
                    confirmedToken = token
                    confirmed = id
                }
            } else {
                onError(error)
            }
            val newestPending = pending.entries.lastOrNull()?.takeIf { it.key > confirmedToken }?.value
            val next = newestPending ?: confirmed
            if (chosen != next) {
                chosen = next
                refresh()
            }
        }
    }

    internal fun onCurrentReply(currentId: WireValue?, setId: (WireValue) -> Unit) {
        val current = (currentId as? WireValue.Bytes)?.string() ?: return
        pending.clear()
        confirmedToken = latestRequest
        chosen = current
        confirmed = current
        setId(wire(DEFAULT_ICON))
    }
}
