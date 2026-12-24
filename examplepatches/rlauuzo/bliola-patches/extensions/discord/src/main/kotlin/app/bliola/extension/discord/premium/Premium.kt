// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("Premium")

package app.bliola.extension.discord.premium

import app.bliola.extension.discord.chat.IMAGE
import app.bliola.extension.discord.layout.icon
import app.bliola.extension.discord.media.BANNER_CANCEL
import app.bliola.extension.discord.phoenix.BackPress
import app.bliola.extension.discord.phoenix.onForgetViews
import app.bliola.extension.discord.settings.Switch
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.int
import app.reseam.discord.phoenix.ui.KeyedIds
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.ViewMatch
import app.reseam.discord.phoenix.ui.ViewProps
import app.reseam.discord.phoenix.ui.ViewProps.FloatOrString
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.absolute
import app.reseam.discord.phoenix.ui.accessibilityChecked
import app.reseam.discord.phoenix.ui.accessibilityDisabled
import app.reseam.discord.phoenix.ui.accessibilityExpanded
import app.reseam.discord.phoenix.ui.accessibilityId
import app.reseam.discord.phoenix.ui.accessibilityLabel
import app.reseam.discord.phoenix.ui.enabled
import app.reseam.discord.phoenix.ui.field
import app.reseam.discord.phoenix.ui.height
import app.reseam.discord.phoenix.ui.opacity
import app.reseam.discord.phoenix.ui.pointerEvents
import app.reseam.discord.phoenix.ui.record
import app.reseam.discord.phoenix.ui.role
import app.reseam.discord.phoenix.ui.uri
import app.reseam.discord.phoenix.ui.value
import app.reseam.discord.phoenix.ui.view
import app.reseam.discord.phoenix.ui.with
import app.reseam.discord.phoenix.wire
import java.net.URLEncoder

private val COMPOSER = view { accessibilityId("composer") }
private val SEND = view { accessibilityId("send") }
// Turns the mention of a reply's author on and off, in the banner above the message. The banner of an edit lacks it.
private val REPLY_MENTION = view { accessibilityId("composer.reply_mention") }
// Behind the picker while it covers the chat. A press shrinks the picker.
private val FULL_PICKER_BACKDROP = view { accessibilityId("xp-backdrop-button") }
private val OPEN_PICKER_BUTTON = view { accessibilityId("composer.expressions"); has(View::accessibilityExpanded, true) }
// The composer's picker. The one for reactions has the same cells in a sheet, but no message to put a link in.
private val IN_COMPOSER_PICKER = view { within(view { accessibilityId("xp-layer") }) }
private val CustomEmoji = KeyedIds("expression.emoji:custom:").where(IN_COMPOSER_PICKER)
private val Sticker = KeyedIds("expression.sticker:").where(IN_COMPOSER_PICKER)
// Above the message while typing, for the word at the cursor.
private val SUGGESTED_LOCKED_EMOJI = view { accessibilityId("emoji-suggestion-locked") }
private val EMOJI_IMAGE = Regex("/emojis/(\\d+)\\.")
private val GET_NITRO = view { accessibilityId("premium-upsell-get-nitro") }
// Discord may ask its server before it opens the offer. One that opens later was asked for by something else.
private const val OFFER_DELAY_NS = 3_000_000_000L
private const val STICKER_IMAGES = "https://media.discordapp.net/stickers/"
private val STICKER_IMAGE = view { has({ it.uri?.startsWith(STICKER_IMAGES) }, true) }
private val LOCK = icon("ic_mana_lock")
// Lies over an emoji or a sticker, and on the icon of a server in the bar below them.
private val LOCK_COVER = view { has(View::absolute, true); child(LOCK) }
private val EMOJI_CATEGORY = view { accessibilityIdStartingWith("expression.category:") }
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

// A locked emoji goes into the message as a link to its image.
fun freemoji(switch: Switch) {
    LocalNitro.ensureTracking()
    LockedPress.follow()
    switch.gated {
        Views.on(CustomEmoji, "press") { cell, id, _ ->
            LockedPress.emoji(cell.accessibilityLabel?.let { formatFreemoji(id, it) })
            true
        }
        Views.on(SUGGESTED_LOCKED_EMOJI, "press") { button, _ ->
            val id = button.find(IMAGE)?.uri?.let(EMOJI_IMAGE::find)?.groupValues?.get(1)
            val name = button.accessibilityLabel
            LockedPress.suggestedEmoji(if (id != null && name != null) formatFreemoji(id, name) else null)
            true
        }
        Views.hide(CustomEmoji.part(LOCK_COVER).match)
        Views.hide(view { matching(LOCK_COVER); within(SUGGESTED_LOCKED_EMOJI) })
        hidePickerLocks("expression.emoji:", view { contains(EMOJI_CATEGORY) })
    }
    switch.unavailableReason = { if (LocalNitro.hasAnyNitro()) INCLUDED_WITH_NITRO else null }
}

// A locked sticker is sent as a link to its image; Lottie stickers have none and stay locked.
fun stickerLinks(switch: Switch) {
    LocalNitro.ensureTracking()
    LockedPress.follow()
    switch.gated {
        Views.on(Sticker, "press") { cell, id, _ ->
            LockedPress.sticker(cell.accessibilityLabel?.takeIf { cell.find(STICKER_IMAGE) != null }?.let { formatStickerLink(id, it) })
            true
        }
        val cover = view { matching(LOCK_COVER); within(view { matching(Sticker.match); contains(STICKER_IMAGE) }) }
        Views.hide(cover)
        // Discord also dims a sticker under a lock.
        Views.edit(view { has({ it.opacity != null }, true); precedes(cover) }) { opacity = 1f }
        hidePickerLocks("expression.sticker:", view { lacks(EMOJI_CATEGORY) })
    }
    switch.unavailableReason = { if (LocalNitro.hasNitroOrBasic()) INCLUDED_WITH_NITRO else null }
}

/**
 * Hides what marks a part of the composer's picker as locked, in the tab whose cells have ids that start with [cells]:
 * the lines around that part, the color behind it, and the locks on the servers in the [bar] below.
 */
private fun hidePickerLocks(cells: String, bar: ViewMatch) {
    val anyCell = view { accessibilityIdStartingWith("expression.") }
    val list = view { kind("list"); has({ it.find(anyCell)?.accessibilityId?.startsWith(cells) }, true); matching(IN_COMPOSER_PICKER) }
    val line = view { has(View::height, FloatOrString.Float(1f)) }
    // Most rows of cells have no height of their own, so testing it first saves a look inside them.
    Views.hide(view { has({ it.height != null }, true); has({ it.parent?.kind }, "list"); child(view { child(line) }); within(list) })
    Views.hide(view { has(View::opacity, 0.1f); has(View::absolute, true); within(list) })
    Views.hide(view { matching(LOCK_COVER); within(view { kind("hscroll"); matching(bar); matching(IN_COMPOSER_PICKER) }) })
}

/**
 * Uses the link of a pressed emoji or sticker when Discord answers the press with its Nitro offer, and closes the
 * offer. The picker marks most locked ones only with a line above all of them, which may be scrolled away.
 *
 * As with an unlocked one, an emoji goes into the message and shrinks the picker, a suggested emoji goes after the typed
 * word, and a sticker is sent at once, along with what the message already says, and closes the picker. While editing, a
 * sticker only goes into the message, since sending would save the edit.
 *
 * Call [follow] before a feature calls [emoji], [suggestedEmoji] or [sticker] from a press.
 */
internal object LockedPress {
    private enum class Kind { EMOJI, SUGGESTED_EMOJI, STICKER }

    private class Link(val text: String, val kind: Kind, val pressedAt: Long)

    var now: () -> Long = System::nanoTime

    /** What the last press uses if it opens the offer. */
    private var link: Link? = null

    /** A pasted sticker link to send once the message shows it. */
    private var sending: String? = null

    // The start and end of the selection in each composer, by view id.
    private val selections = HashMap<Int, WireValue>()

    init {
        // This comes before the features' own handlers, so only the press that opens the offer counts.
        listOf("press", "longPress").forEach { event ->
            Views.on(view { on(event) }, event) { _, _ ->
                forgetPress()
                true
            }
        }
        onForgetViews {
            forgetPress()
            selections.clear()
        }
        Views.on(COMPOSER, "selectionChange") { composer, selection ->
            selections[composer.id] = selection
            true
        }
        // Phoenix tests this on every render, so it looks for the offer's button and not for a sheet that holds one.
        Views.edit(GET_NITRO) {
            val pressed = link?.takeIf { now() - it.pressedAt < OFFER_DELAY_NS } ?: return@edit
            val offer = ancestors.firstOrNull { it.kind == "sheet" } ?: return@edit
            link = null
            Views.send(offer, "dismiss")
            if (pressed.kind == Kind.SUGGESTED_EMOJI) return@edit pasteAfterWord(pressed.text)
            paste(pressed.text)
            press(FULL_PICKER_BACKDROP)
            if (pressed.kind == Kind.STICKER && !mayBeEditing()) sending = pressed.text
        }
        // The button to send appears with the first text of a message, in the same batch or a later one.
        Views.edit(COMPOSER) { sendSticker() }
        Views.edit(SEND) { sendSticker() }
    }

    fun follow() = Unit

    fun emoji(text: String?) = remember(text, Kind.EMOJI)

    fun suggestedEmoji(text: String?) = remember(text, Kind.SUGGESTED_EMOJI)

    fun sticker(text: String?) = remember(text, Kind.STICKER)

    private fun remember(text: String?, kind: Kind) {
        link = text?.let { Link(it, kind, now()) }
    }

    private fun forgetPress() {
        link = null
        sending = null
    }

    // Edits and replies show the same banner, so a reply counts as one only with its own button.
    private fun mayBeEditing() = Views.all(BANNER_CANCEL).isNotEmpty() && Views.all(REPLY_MENTION).isEmpty()

    private fun sendSticker() {
        val sticker = sending ?: return
        if (Views.all(COMPOSER).none { sticker in it.message } || Views.all(SEND).isEmpty()) return
        sending = null
        press(SEND)
        // Without an open picker, Back would leave the chat. The button itself would open the keyboard.
        if (Views.all(OPEN_PICKER_BUTTON).isNotEmpty()) BackPress.send()
    }

    private fun press(match: ViewMatch) = Views.all(match).forEach { Views.send(it, "press") }

    // Into the composer the way Discord takes pasted text. Without a start and end it pastes before the whole message.
    private fun paste(text: String) = Views.all(COMPOSER).forEach { composer ->
        Views.send(composer, "pasteText", (selections[composer.id] ?: record()).with("text", wire(text)))
    }

    // Where Discord puts an unlocked emoji: after the word at the cursor, between spaces. Unlike Discord, this stays
    // behind punctuation that ends the word, since the word may be a link, which ends in ")".
    private fun pasteAfterWord(text: String) = Views.all(COMPOSER).forEach { composer ->
        val message = composer.message
        val cursor = selections[composer.id]?.field("end")?.int() ?: message.length
        val end = (message.take(cursor) + message.drop(cursor).takeWhile { !it.isWhitespace() }).trimEnd().length
        val spaceAfter = if (end < message.length) "" else " "
        Views.send(composer, "pasteText", record("text" to wire(" $text$spaceAfter"), "start" to wire(end), "end" to wire(end)))
    }

    private val View.message get() = (value as? ViewProps.IntOrString.String)?.value.orEmpty()
}

// With animated=true, Discord's image server still answers with a still picture for an image that doesn't move.
internal fun formatFreemoji(id: String, name: String) =
    maskedLink(name, "https://cdn.discordapp.com/emojis/$id.webp?size=48&name=${URLEncoder.encode(name, "UTF-8")}&animated=true")

internal fun formatStickerLink(id: String, name: String) = maskedLink(name, "$STICKER_IMAGES$id.webp?size=256&animated=true")

private fun maskedLink(label: String, url: String) = "[${MARKDOWN_LABEL_SPECIAL.replace(label) { """\${it.value}""" }}]($url)"
