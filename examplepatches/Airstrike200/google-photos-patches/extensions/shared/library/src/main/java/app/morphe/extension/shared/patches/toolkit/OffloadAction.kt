package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem
import app.morphe.extension.shared.patches.toolkit.source.FilterText
import app.morphe.extension.shared.patches.toolkit.source.ItemOrder
import app.morphe.extension.shared.patches.toolkit.source.Source
import java.time.Instant
import java.time.ZoneOffset

/** What the Free up storage page can do with its source's items. */
internal enum class OffloadAction(val title: String) {
    FREE_UP("Free up storage"),
    SAVE_COPIES("Save copies to this phone");

    fun summary(source: Source): String =
        when (this) {
            FREE_UP ->
                if (source is Source.Folder) {
                    "Re-upload a copy of each file free, put it in the same folder, then trash the " +
                        "cloud original that used storage"
                } else {
                    "Keep a copy on this phone, re-upload it free, then trash the original " +
                        "that used storage"
                }
            SAVE_COPIES ->
                "Download the originals to Pictures/GooglePhotos_Export. Nothing is deleted."
        }

    companion object {
        /** A phone folder's files are already on the phone, so there is nothing to save. */
        @JvmStatic
        fun forSource(source: Source): List<OffloadAction> =
            when (source) {
                Source.Everything,
                is Source.Album -> listOf(FREE_UP, SAVE_COPIES)
                is Source.Folder -> listOf(FREE_UP)
            }

        /** The result line: how many items use storage, and how much they total. */
        @JvmStatic
        @JvmOverloads
        fun found(items: List<MediaItem>, order: ItemOrder = ItemOrder.LARGEST): String =
            if (items.isEmpty()) {
                "Nothing here uses storage"
            } else {
                "${items.size} items, ${ExportText.formatBytes(ExportPreflight.totalBytes(items))}, " +
                    FilterText.order(order).replaceFirstChar(Char::lowercase)
            }

        /** One item on a line: its name, size and the day it was taken. */
        fun line(item: MediaItem): String {
            // The stored time is wall-clock time written as UTC, so reading it as UTC shows it.
            val taken =
                item.captureTimestamp
                    .takeIf { it > 0L }
                    ?.let { Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate() }
                    ?.let(FilterText::day)
            return listOfNotNull(item.filename, FilterText.bytes(item.sizeBytes), taken)
                .joinToString(" • ")
        }
    }
}
