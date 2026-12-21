// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("Premium")

package app.bliola.extension.discord.premium

import app.bliola.extension.discord.chat.IMAGE
import app.bliola.extension.discord.layout.icon
import app.bliola.extension.discord.settings.Switch
import app.reseam.discord.phoenix.ui.KeyedIds
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilityChecked
import app.reseam.discord.phoenix.ui.accessibilityDisabled
import app.reseam.discord.phoenix.ui.accessibilityId
import app.reseam.discord.phoenix.ui.accessibilityLabel
import app.reseam.discord.phoenix.ui.enabled
import app.reseam.discord.phoenix.ui.opacity
import app.reseam.discord.phoenix.ui.pointerEvents
import app.reseam.discord.phoenix.ui.record
import app.reseam.discord.phoenix.ui.role
import app.reseam.discord.phoenix.ui.scale
import app.reseam.discord.phoenix.ui.uri
import app.reseam.discord.phoenix.ui.view
import app.reseam.discord.phoenix.wire
import java.net.URLEncoder

private val COMPOSER = view { accessibilityId("composer") }
private val LOCKED = icon("ic_mana_lock")
private val CustomEmoji = KeyedIds("expression.emoji:custom:")
private val Sticker = KeyedIds("expression.sticker:")
private val LockedEmoji = CustomEmoji.where(view { contains(LOCKED) })
private val LockedSticker = Sticker.where(view { contains(LOCKED) })
private val STICKER_IMAGE = Regex("^(https://media\\.discordapp\\.net/stickers/\\d+\\.(?:png|gif|webp))\\?")
private val MARKDOWN_LABEL_SPECIAL = Regex("""([\\\[\]*_~])""")
private val THEME_ROWS = setOf("settings.appearance.theme", "settings.appearance.light_theme", "settings.appearance.dark_theme")
// Appearance's Theme card puts "Same as Device Theme" above the theme row(s) and "Sync across clients" as the next
// switch below them.
private fun belowThemeRow(row: View) =
    generateSequence(row.previous, View::previous).takeWhile { it.role != "switch" }.any { it.accessibilityId in THEME_ROWS }
private val THEME_SYNC = view { has(View::role, "switch"); has(::belowThemeRow, true) }

private const val INCLUDED_WITH_NITRO = "Included with your Nitro subscription."

// Discord's servers drop a Nitro theme that an account without Nitro syncs to them, so the theme stays on this phone
// by keeping "Sync across clients" off.
fun localThemes(switch: Switch) {
    LocalNitro.enableFor(switch, LocalNitro.CLIENT_THEMES)
    switch.unavailableReason = { if (LocalNitro.hasRealClientThemes()) INCLUDED_WITH_NITRO else null }
    var pressedRow: Int? = null
    switch.gated {
        Views.edit(THEME_SYNC) {
            if (!LocalNitro.hasKnownPerks() || LocalNitro.hasRealClientThemes()) return@edit
            if (accessibilityChecked == true) {
                // Each press flips sync, so press a row once for each time Discord shows it on.
                if (pressedRow != id) Views.send(this, "press")
                pressedRow = id
            } else {
                pressedRow = null
            }
            opacity = 0.5f
            enabled = false
            accessibilityDisabled = true
            pointerEvents = "none"
        }
    }
}

fun premiumAppIcons(switch: Switch) {
    LocalNitro.ensureTracking()
    // Keep AppIcons active via switch.gated even on Nitro accounts so AppIcon.Current before READY cannot desync.
    switch.gated { AppIcons.install() }
    switch.unavailableReason = { if (LocalNitro.hasNitroOrBasic()) INCLUDED_WITH_NITRO else null }
}

fun betterStreamQuality(switch: Switch) {
    LocalNitro.enableFor(switch, LocalNitro.STREAM_MID_QUALITY, LocalNitro.STREAM_HIGH_QUALITY)
    switch.unavailableReason = {
        val serverGranted = LocalNitro.hasServerPerk(LocalNitro.STREAM_MID_QUALITY) &&
                LocalNitro.hasServerPerk(LocalNitro.STREAM_HIGH_QUALITY)
        if (serverGranted || LocalNitro.hasFullNitro()) INCLUDED_WITH_NITRO else null
    }
}

// A locked emoji goes into the message as a link to its image, pasted the way Discord takes pasted text.
fun freemoji(switch: Switch) {
    LocalNitro.ensureTracking()
    switch.gated {
        Views.on(LockedEmoji, "press") { cell, id, _ ->
            val name = cell.accessibilityLabel ?: return@on true
            val animated = cell.find(IMAGE)?.uri?.contains("animated=true") == true
            paste(formatFreemoji(id, name, animated))
            false
        }
    }
    switch.unavailableReason = { if (LocalNitro.hasAnyNitro()) INCLUDED_WITH_NITRO else null }
}

// A locked sticker goes into the message as a link to its image; Lottie stickers have none and stay locked.
fun stickerLinks(switch: Switch) {
    LocalNitro.ensureTracking()
    switch.gated {
        Views.on(LockedSticker, "press") { cell, _, _ ->
            val label = cell.accessibilityLabel ?: return@on true
            val image = cell.find(view { matching(IMAGE); has(View::scale, "fit") })?.uri
            val link = formatStickerLink(label, image) ?: return@on true
            paste(link)
            false
        }
    }
    switch.unavailableReason = { if (LocalNitro.hasNitroOrBasic()) INCLUDED_WITH_NITRO else null }
}

internal fun formatFreemoji(id: String, name: String, animated: Boolean): String {
    val encoded = URLEncoder.encode(name, "UTF-8")
    val url = "https://cdn.discordapp.com/emojis/$id.webp?size=48&name=$encoded" +
            if (animated) "&animated=true" else ""
    return maskedLink(name, url)
}

internal fun formatStickerLink(label: String, imageUri: String?): String? {
    val url = imageUri?.let(STICKER_IMAGE::find)?.groupValues?.get(1) ?: return null
    return maskedLink(label, "$url?size=256")
}

private fun maskedLink(label: String, url: String) = "[${MARKDOWN_LABEL_SPECIAL.replace(label) { """\${it.value}""" }}]($url)"

// Into the composer the way Discord takes pasted text, at its cursor.
private fun paste(text: String) = Views.all(COMPOSER).forEach { Views.send(it, "pasteText", record("text" to wire(text))) }
