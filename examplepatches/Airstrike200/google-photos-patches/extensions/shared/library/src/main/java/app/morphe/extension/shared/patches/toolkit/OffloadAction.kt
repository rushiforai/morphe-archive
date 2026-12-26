package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem
import app.morphe.extension.shared.patches.toolkit.source.Source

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
        fun found(items: List<MediaItem>): String =
            if (items.isEmpty()) {
                "Nothing here uses storage"
            } else {
                "${items.size} items, ${ExportText.formatBytes(ExportPreflight.totalBytes(items))}, " +
                    "largest first"
            }
    }
}
