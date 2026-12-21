// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.chat

import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.int
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.field
import app.reseam.discord.phoenix.ui.src
import app.reseam.discord.phoenix.ui.uri
import app.reseam.discord.phoenix.ui.view
import org.json.JSONObject

private const val MAX_MEDIA = 1000

// A row's header comes first, as a reply also shows the text of the message it answers.
private val MESSAGE_IDS = listOf(MessageTimestamp, MessageAuthor, MessageAvatar, MessageContent)

/**
 * The message a chat row shows. Pass each message Phoenix gets to [index], then ask [messageOf] about a row. Both run
 * on the guest's thread.
 */
internal object ChatRows {
    private val byMedia = latest<String, Set<String>>(MAX_MEDIA)

    fun index(message: JSONObject) {
        val id = message.opt("id") as? String ?: return
        media(message).forEach { byMedia[it] = byMedia[it].orEmpty() + id }
    }

    /**
     * The id of [row]'s message. A row that continues its author's messages with media alone carries no message id, so
     * it is known by its media, or null when several messages show the same.
     */
    fun messageOf(row: View): String? =
        carriedId(row) ?: row.findAll(view { }).firstNotNullOfOrNull { shown -> (shown.src ?: shown.uri)?.let { byMedia[path(it)] }?.singleOrNull() }

    /** The message named by the row that [list]'s row event [row] is about, or null as in [carriedId]. */
    fun messageAt(list: View, row: WireValue): String? = row.field("index")?.int()?.let(list::row)?.let(::carriedId)

    /** The message [row] names itself, or null for a row that shows media alone, which another message may show too. */
    fun carriedId(row: View): String? = MESSAGE_IDS.firstNotNullOfOrNull { ids -> row.find(ids.match)?.let(ids::keyOf) }

    private fun media(message: JSONObject): List<String> {
        val embedded = message.optJSONArray("embeds").objects()
            .flatMap { embed -> listOf("image", "thumbnail", "video").mapNotNull(embed::optJSONObject) }
        val served = (message.optJSONArray("attachments").objects() + embedded)
            .flatMap { listOfNotNull(it.opt("url") as? String, it.opt("proxy_url") as? String) }
        return served.map(::path) + message.optJSONArray("sticker_items").objects().map { "stickers/${it.opt("id")}" }
    }

    // Discord serves the same media from several hosts, in several sizes and formats, at one path.
    private fun path(uri: String) = uri.substringAfter("://").substringAfter('/').substringBefore('?').substringBeforeLast('.')
}
