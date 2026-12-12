package app.morphe.extension.shared.patches.toolkit.source

import app.morphe.extension.shared.patches.DeviceFolder
import java.io.File

/** What a page works on: the whole library, one album, or the photos of one phone folder. */
internal sealed interface Source {
    data object Everything : Source

    data class Album(val album: PhotosAlbum) : Source

    data class Folder(val folder: PhoneFolder) : Source
}

/** One of the account's albums, own or shared. */
internal data class PhotosAlbum(val key: String, val title: String, val itemCount: Int)

/** A folder on this phone that holds photos or videos: its MediaStore bucket and its directory. */
internal data class PhoneFolder(
    val bucketId: String,
    val name: String,
    val dir: File,
    val itemCount: Int,
) {
    companion object {
        private const val SD_CARD_MARK = "[SD Card]"

        /**
         * The folder at [listed]'s path on the volume whose root is [primaryRoot]; null for SD card
         * folders, whose volume the listing does not name.
         */
        fun from(listed: DeviceFolder, primaryRoot: File): PhoneFolder? {
            val path = listed.relativePath
            val dir =
                when {
                    path.isEmpty() || path.startsWith(SD_CARD_MARK) -> null
                    path.startsWith("/") -> File(path)
                    else -> File(primaryRoot, path)
                }
            return dir?.let {
                PhoneFolder(listed.bucketId, listed.displayName, it, listed.itemCount)
            }
        }
    }
}

/** Which of a source's items a page wants; either way the largest come first. */
internal enum class Purpose {
    /** Items that count against the account's storage. */
    OFFLOAD,

    /** Photos, which a similarity scan can compare. */
    DEDUP,
}

/** How a page names the three kinds of source in its picker and on its source row. */
internal class SourceLabels(val everything: String, val album: String, val folder: String) {
    fun describe(source: Source): String =
        when (source) {
            Source.Everything -> everything
            is Source.Album -> source.album.title
            is Source.Folder -> source.folder.name
        }
}
