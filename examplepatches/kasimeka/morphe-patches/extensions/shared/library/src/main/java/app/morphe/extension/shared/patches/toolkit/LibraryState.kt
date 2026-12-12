package app.morphe.extension.shared.patches.toolkit

/** One of the account's own albums, by its media key. */
internal data class AlbumKey(val key: String)

/**
 * What a library item carries beyond its bytes, as Photos' database shows it: whether it is a
 * favourite, whether it is archived, and the own albums it is in.
 */
internal data class LibraryState(
    val favourite: Boolean,
    val archived: Boolean,
    val albums: Set<AlbumKey>,
) {
    val isEmpty: Boolean
        get() = !favourite && !archived && albums.isEmpty()

    companion object {
        @JvmField val NONE = LibraryState(favourite = false, archived = false, albums = emptySet())
    }
}

/** A part of an original's library state that Safe Offload can give its copy. */
internal enum class CarryPart(val title: String, val summary: String) {
    FAVOURITE("Favourite", "Favourite the copy when the original is a favourite"),
    ARCHIVE("Archive", "Archive the copy when the original is archived"),
    ALBUMS("Albums", "Add the copy to the original's albums"),
}

/** Only the [parts] of this state; a part left out reads as absent, so it is never carried. */
internal fun LibraryState.only(parts: Set<CarryPart>): LibraryState =
    LibraryState(
        favourite && CarryPart.FAVOURITE in parts,
        archived && CarryPart.ARCHIVE in parts,
        if (CarryPart.ALBUMS in parts) albums else emptySet(),
    )

internal fun LibraryReading.only(parts: Set<CarryPart>): LibraryReading =
    LibraryReading(original.only(parts), copy.only(parts))

/** Comparing and naming [LibraryState]s. */
internal object LibraryStates {
    /** What [copy] lacks of [original]: the favourite, the archive and the albums to apply. */
    @JvmStatic
    fun missing(original: LibraryState, copy: LibraryState): LibraryState =
        LibraryState(
            original.favourite && !copy.favourite,
            original.archived && !copy.archived,
            original.albums - copy.albums,
        )

    /** The parts set, as a queue row names them: "favourite, archive and 2 albums". */
    @JvmStatic
    fun describe(state: LibraryState): String {
        val parts =
            listOfNotNull(
                "favourite".takeIf { state.favourite },
                "archive".takeIf { state.archived },
                when (state.albums.size) {
                    0 -> null
                    1 -> "1 album"
                    else -> "${state.albums.size} albums"
                },
            )
        return if (parts.size <= 1) {
            parts.joinToString()
        } else {
            parts.dropLast(1).joinToString(", ") + " and " + parts.last()
        }
    }
}

/** What Photos' database shows of an offload target's original and its copy in the library. */
internal data class LibraryReading(val original: LibraryState, val copy: LibraryState)

/**
 * Proof that a copy shows everything its original had; only [ifCarried] makes one, so an original
 * can only be cleared for the trash once its state has been carried over.
 */
internal class Carried private constructor(val state: LibraryState) {
    override fun equals(other: Any?): Boolean = other is Carried && other.state == state

    override fun hashCode(): Int = state.hashCode()

    override fun toString(): String = "Carried($state)"

    companion object {
        /** Null while the copy lacks part of what the original has. */
        @JvmStatic
        fun ifCarried(reading: LibraryReading): Carried? =
            Carried(reading.original).takeIf {
                LibraryStates.missing(reading.original, reading.copy).isEmpty
            }
    }
}
