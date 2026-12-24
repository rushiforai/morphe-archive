package app.morphe.extension.shared.patches

/** Which device folders the main timeline is built from. */
internal enum class TimelineMode {
    /** Only the checked folders appear, besides cloud items. */
    SHOW_SELECTED,

    /** Every folder appears except the checked ones. */
    HIDE_SELECTED,
}

/** What "every folder" means in [TimelineMode.HIDE_SELECTED]. */
internal enum class HideBaseline {
    /** All device folders, including new and unbacked ones. */
    ALL_FOLDERS,

    /** The folders stock Photos shows. */
    STOCK_DEFAULTS,
}

/**
 * The saved timeline folder choice. Each mode keeps its own folder list, so switching modes does
 * not lose the other one.
 */
internal data class TimelineConfig(
    val mode: TimelineMode,
    val hideBaseline: HideBaseline,
    val shownBuckets: Set<String>,
    val hiddenBuckets: Set<String>,
) {
    val isExcludeMode: Boolean
        get() = mode == TimelineMode.HIDE_SELECTED

    val isAutoShowAll: Boolean
        get() = hideBaseline == HideBaseline.ALL_FOLDERS

    /** The bucket ids of the current mode's list. */
    val activeBuckets: Set<String>
        get() =
            when (mode) {
                TimelineMode.SHOW_SELECTED -> shownBuckets
                TimelineMode.HIDE_SELECTED -> hiddenBuckets
            }

    companion object {
        /** Used until settings can be read: exact stock Photos folder visibility. */
        val DEFAULT =
            TimelineConfig(
                mode = TimelineMode.HIDE_SELECTED,
                hideBaseline = HideBaseline.STOCK_DEFAULTS,
                shownBuckets = setOf(TimelineSqlRewriter.DEFAULT_CAMERA_BUCKET_ID),
                hiddenBuckets = emptySet(),
            )
    }
}

/**
 * Builds the configuration from stored values. [shown] is null when the list was never saved; then
 * Camera is shown unless the older "hide camera" setting was on.
 */
internal fun storedTimelineConfig(
    isExcludeMode: Boolean,
    isAutoShowAll: Boolean,
    shown: Set<String>?,
    hidden: Set<String>?,
    isLegacyCameraHidden: Boolean,
): TimelineConfig =
    TimelineConfig(
        mode = if (isExcludeMode) TimelineMode.HIDE_SELECTED else TimelineMode.SHOW_SELECTED,
        hideBaseline = if (isAutoShowAll) HideBaseline.ALL_FOLDERS else HideBaseline.STOCK_DEFAULTS,
        shownBuckets =
            shown
                ?: if (isLegacyCameraHidden) {
                    emptySet()
                } else {
                    setOf(TimelineSqlRewriter.DEFAULT_CAMERA_BUCKET_ID)
                },
        hiddenBuckets = hidden.orEmpty(),
    )

/** Adds [bucketId] to the current mode's list. */
internal fun TimelineConfig.checking(bucketId: String): TimelineConfig =
    withActiveBuckets(activeBuckets + bucketId)

/** Removes [bucketId] from the current mode's list. */
internal fun TimelineConfig.unchecking(bucketId: String): TimelineConfig =
    withActiveBuckets(activeBuckets - bucketId)

/** One line for the settings row, e.g. "Hide selected (all folders) • 2 folders hidden". */
internal fun modeSummary(config: TimelineConfig): String {
    val count = config.activeBuckets.size
    return when (config.mode) {
        TimelineMode.SHOW_SELECTED -> {
            if (count == 0) {
                "Show selected • Cloud only"
            } else {
                "Show selected • ${counted(count, "folder", "folders")}"
            }
        }
        TimelineMode.HIDE_SELECTED -> {
            val baseline =
                when (config.hideBaseline) {
                    HideBaseline.ALL_FOLDERS -> "all folders"
                    HideBaseline.STOCK_DEFAULTS -> "stock defaults"
                }
            val hidden =
                if (count == 0) "None hidden" else counted(count, "folder hidden", "folders hidden")
            "Hide selected ($baseline) • $hidden"
        }
    }
}

/** What the current mode does, shown above the folder list. */
internal fun modeDescription(config: TimelineConfig): String =
    when (config.mode) {
        TimelineMode.SHOW_SELECTED ->
            "Only checked folders appear on your main Photos timeline (new folders stay hidden " +
                "until checked). Uncheck Camera to hide your camera roll:"
        TimelineMode.HIDE_SELECTED ->
            when (config.hideBaseline) {
                HideBaseline.ALL_FOLDERS ->
                    "All device folders (including newly created ones) appear on your main " +
                        "Photos timeline except the checked folders below:"
                HideBaseline.STOCK_DEFAULTS ->
                    "Google Photos keeps its normal default folder visibility and hides any " +
                        "folders checked below:"
            }
    }

/** How many folders are checked, in the words of the current mode. */
internal fun selectionCaption(config: TimelineConfig): String {
    val count = config.activeBuckets.size
    return when (config.mode) {
        TimelineMode.SHOW_SELECTED ->
            if (count == 0) {
                "No local folders checked (cloud-only timeline)"
            } else {
                counted(count, "folder shown on timeline", "folders shown on timeline")
            }
        TimelineMode.HIDE_SELECTED ->
            if (count == 0) {
                "No folders checked to hide"
            } else {
                counted(count, "folder hidden from timeline", "folders hidden from timeline")
            }
    }
}

/** The second line of a folder row: its path, and its item count or Camera's role. */
internal fun folderSummary(folder: DeviceFolder): String =
    when {
        folder.isCamera -> "${folder.relativePath} • Primary camera roll"
        folder.itemCount > 0 ->
            "${folder.relativePath} • ${counted(folder.itemCount, "item", "items")}"
        else -> folder.relativePath
    }

private fun TimelineConfig.withActiveBuckets(active: Set<String>): TimelineConfig =
    when (mode) {
        TimelineMode.SHOW_SELECTED -> copy(shownBuckets = active)
        TimelineMode.HIDE_SELECTED -> copy(hiddenBuckets = active)
    }

private fun counted(count: Int, one: String, many: String): String =
    "$count ${if (count == 1) one else many}"
