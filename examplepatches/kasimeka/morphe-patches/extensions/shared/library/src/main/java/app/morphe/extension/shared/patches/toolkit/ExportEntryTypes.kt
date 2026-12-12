package app.morphe.extension.shared.patches.toolkit

/** Whether a session only copies, or also re-uploads each copy and trashes its cloud original. */
internal enum class ExportMode {
    COPY,
    SAFE_OFFLOAD;

    companion object {
        /** Safe Offload re-uploads through an account, so without one a session only copies. */
        @JvmStatic
        fun forSession(safeOffload: Boolean, account: StorageScanner.AccountInfo?): ExportMode =
            if (safeOffload && account != null) SAFE_OFFLOAD else COPY
    }
}

/** Which bytes went into an item's stage file. */
internal enum class StagedCopy {
    ORIGINAL,
    THUMBNAIL,
}

/** What was published for an item, as far as Safe Offload cares. */
internal sealed interface PublishedCopy {
    /** A full-size thumbnail stood in for the original; it is never re-uploaded. */
    data object Thumbnail : PublishedCopy

    /**
     * The original's bytes, in a format that could not take the tag that keeps a re-upload apart.
     */
    data object Untagged : PublishedCopy

    /**
     * The original's bytes; [reuploadKey] is the copy's own dedup key when Safe Offload took one.
     */
    data class Original(val reuploadKey: String?) : PublishedCopy
}

/** How far an item's download is; [expected] is null until the size is known. */
internal data class Progress(val downloaded: Long, val expected: Long?) {
    init {
        require(downloaded >= 0L) { "Negative progress: $downloaded" }
        require(expected == null || expected > 0L) { "Non-positive size: $expected" }
    }

    /** The size to show against [downloaded]: the expected size, or what has arrived so far. */
    val total: Long
        get() = expected ?: downloaded

    companion object {
        @JvmStatic fun ofSize(bytes: Long): Progress = Progress(0L, bytes.takeIf { it > 0L })
    }
}
