package app.morphe.extension.shared.patches.toolkit

/** Where an item lived on this device before export. */
internal sealed interface LocalOrigin {
    /** No local copy existed before export; keep exported copies in the export folder. */
    data object CloudOnly : LocalOrigin

    /**
     * A local copy lived in [dirPath] (normalized, never inside the export folder). When the
     * exported copy was made from that local file, [originalLocation] (a path or content URI) and
     * [originalBytes] say which file and how big it was, so it can be found again afterwards.
     */
    @ConsistentCopyVisibility
    data class LocalFolder
    private constructor(
        val dirPath: String,
        val originalLocation: String? = null,
        val originalBytes: Long = 0L,
    ) : LocalOrigin {
        /** This origin that also remembers the local file the copy was made from. */
        fun withOriginal(location: String?, bytes: Long): LocalFolder {
            val trimmed = location?.trim().orEmpty()
            return if (trimmed.isEmpty() || bytes <= 0L) {
                this
            } else {
                copy(originalLocation = trimmed, originalBytes = bytes)
            }
        }

        companion object {
            fun parse(rawDir: String?): LocalFolder? {
                val normalized =
                    rawDir?.trim()?.trimEnd('/')?.takeIf { it.isNotEmpty() } ?: return null
                return if (ItemPipelinePolicy.isExportOutputPath("$normalized/")) {
                    null
                } else {
                    LocalFolder(normalized)
                }
            }
        }
    }

    companion object {
        fun fromRaw(rawDir: String?): LocalOrigin = LocalFolder.parse(rawDir) ?: CloudOnly
    }
}

/** [this] with the local file the copy was made from, when it has a local folder to be in. */
internal fun LocalOrigin.withOriginal(location: String?, bytes: Long): LocalOrigin =
    (this as? LocalOrigin.LocalFolder)?.withOriginal(location, bytes) ?: this
