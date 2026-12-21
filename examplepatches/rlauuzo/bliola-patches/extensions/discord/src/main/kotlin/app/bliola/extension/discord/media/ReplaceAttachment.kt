// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("ReplaceAttachment")

package app.bliola.extension.discord.media

import app.bliola.extension.discord.chat.IMAGE
import app.bliola.extension.discord.chat.OpenedMenu
import app.bliola.extension.discord.chat.TEXT
import app.bliola.extension.discord.chat.messageRow
import app.bliola.extension.discord.layout.ROW
import app.bliola.extension.discord.layout.icon
import app.bliola.extension.discord.layout.iconUri
import app.bliola.extension.discord.phoenix.RowOrder
import app.bliola.extension.discord.settings.Switch
import app.reseam.discord.phoenix.discord.Attachment
import app.reseam.discord.phoenix.int
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilityId
import app.reseam.discord.phoenix.ui.accessibilityLabel
import app.reseam.discord.phoenix.ui.copy
import app.reseam.discord.phoenix.ui.field
import app.reseam.discord.phoenix.ui.radiusTopLeft
import app.reseam.discord.phoenix.ui.radiusTopRight
import app.reseam.discord.phoenix.ui.role
import app.reseam.discord.phoenix.ui.src
import app.reseam.discord.phoenix.ui.text
import app.reseam.discord.phoenix.ui.uri
import app.reseam.discord.phoenix.ui.view

private const val REPLACE_ID = "bliola.message.replace_attachment"
private const val LABEL = "Replace Attachment"
private const val SEPARATOR_ID = "$REPLACE_ID.separator"

// Only your own messages have Edit Message. Modify Attachment comes after it with the same pencil, under an id that is
// its translated label.
private val GROUP = view { child(EDIT_MESSAGE_ROW) }
private val PENCIL_ROW = view { matching(ROW); contains(icon("ic_mana_pencil")) }

// A photo or video of a message shows by its link, or by its picked copy when it was sent in this session.
private val ATTACHMENT_LINK = Regex("""/attachments/\d+/(\d+)/""")
private val MEDIA = view { has({ node: View -> node.mediaUri != null }, true) }

private val View.mediaUri get() = (uri ?: src)?.takeIf { it.startsWith("picked://") || it.contains(ATTACHMENT_LINK) }

/** Adds Replace Attachment to the menu of a photo or video you sent. It swaps it for one file from Discord's own picker. */
fun replaceAttachment(switch: Switch) {
    followEdits()
    val opened = OpenedMenu<PressedFile>()

    // A message with several files leaves open which one is meant when the press hits none of them.
    fun pressed(view: View?, row: View?) {
        val shown = row?.media().orEmpty()
        opened.longPressed((view?.media()?.singleOrNull() ?: shown.singleOrNull())?.let { PressedFile(it, shown) })
    }

    switch.gated {
        Views.on(view { on("longPress") }, "longPress") { view, _ ->
            pressed(view, view.messageRow)
            true
        }
        Views.on(view { on("rowLongPress") }, "rowLongPress") { list, row ->
            pressed(null, row.field("index")?.int()?.let(list::row))
            true
        }
        // Where views separate the rows, the new one needs its own.
        Views.append(GROUP) { group ->
            opened.subjectOf(group) ?: return@append null
            val separator = group.findAll(PENCIL_ROW).lastOrNull()?.next?.takeIf { it.role == null } ?: return@append null
            copy(separator) { edit(separator) { accessibilityId = SEPARATOR_ID } }
        }
        Views.append(GROUP) { group ->
            opened.subjectOf(group) ?: return@append null
            val row = group.findAll(PENCIL_ROW).lastOrNull() ?: return@append null
            RowOrder.moveAfter(row, SEPARATOR_ID, REPLACE_ID)
            copy(row) {
                edit(row) {
                    accessibilityId = REPLACE_ID
                    accessibilityLabel = LABEL
                    radiusTopLeft = 0f
                    radiusTopRight = 0f
                }
                edit(IMAGE) { uri = iconUri("ic_mana_arrows_left_right") }
                edit(TEXT) { text = LABEL }
            }
        }
        Views.on(view { accessibilityId(REPLACE_ID) }, "press") { row, _ ->
            opened.subjectOf(row)?.let(EditedMessage::onReplace)
            false
        }
    }
}

/** The photos and videos in this view, each once. */
private fun View.media() = (listOf(this) + findAll(MEDIA)).mapNotNull { it.mediaUri }.distinct()

/** The file that shows as [uri] in a message whose photos and videos show as [shown]. */
internal class PressedFile(private val uri: String, private val shown: List<String>) {
    /** This file among its message's [files], or null when that is not certain. */
    fun among(files: List<Attachment>): Attachment? {
        val link = ATTACHMENT_LINK.find(uri)
        return when {
            link != null -> files.firstOrNull { it.id == link.groupValues[1] }
            files.size == 1 -> files.single()
            // A picked copy has no id. Its position tells the file only when the message shows each of its files.
            files.size == shown.size -> files.getOrNull(shown.indexOf(uri))
            else -> null
        }
    }
}
