package app.morphe.extension.shared.patches

import java.util.Locale

private const val KB = 1024.0
private const val MB = KB * 1024
private const val GB = MB * 1024

// Budget SoCs (codenames and part numbers) whose Gralloc cannot allocate format 56.
private val LOW_TIER_SOC_KEYWORDS =
    listOf(
        "sm6225",
        "sm6125",
        "sm6115",
        "sm4250",
        "sm4350",
        "bengal",
        "khaje",
        "trinket",
        "monaco",
        "sapphire",
        "sapphiren",
        "spes",
        "spesn",
        "topaz",
        "tapas",
    )

private val GROUP_TITLES =
    listOf(
        listOf("magic", "eraser", "inpaint", "buttercup", "udon") to "Magic Eraser & Camouflage",
        listOf("portrait", "face", "relight", "segmenter") to "Portrait Relight & Blur",
        listOf("sky", "color_pop") to "Sky Suggestions & Color Pop",
        listOf("cinematic", "depth", "3d") to "Cinematic 3D Depth",
        listOf("unblur", "mochi", "psyduck") to "Photo Unblur & Fix",
        listOf("cubelut", "grainy", "light_leak", "tonefix") to "Real Film & Texture Looks",
        listOf("template", "collage") to "Collage & Layout Engine",
    )

/** Whether the seeder downloads missing models at app start. */
internal enum class AutoDownload {
    ON,
    PAUSED,
}

/** How one model group's files look on disk. */
internal data class GroupStatus(
    val name: String,
    val total: Int,
    val installed: Int,
    val empty: Int,
) {
    val isComplete: Boolean
        get() = total > 0 && installed == total && empty == 0
}

/** The model manager's view of the models on disk. */
internal data class ModelSnapshot(
    val expected: Int,
    val installed: Int,
    val hasEmptyFiles: Boolean,
    val cachedBytes: Long,
    val autoDownload: AutoDownload,
    val groups: List<GroupStatus>,
)

internal fun lowTierSocKeyword(identifiers: List<String>): String? =
    LOW_TIER_SOC_KEYWORDS.firstOrNull { keyword ->
        identifiers.any { it.contains(keyword) }
    }

internal fun formatStorageBytes(bytes: Long): String =
    when {
        bytes <= 0L -> "0 B"
        bytes < MB -> String.format(Locale.US, "%.1f KB", bytes / KB)
        bytes < GB -> String.format(Locale.US, "%.1f MB", bytes / MB)
        else -> String.format(Locale.US, "%.2f GB", bytes / GB)
    }

/** A readable name for an MDD group, by the feature it serves. */
internal fun groupTitle(name: String): String {
    val lower = name.lowercase(Locale.ROOT)
    return GROUP_TITLES.firstOrNull { (keywords, _) -> keywords.any(lower::contains) }?.second
        ?: name.replace("_", " ")
}

internal fun groupSummary(group: GroupStatus): String =
    when {
        group.empty > 0 ->
            "${group.empty} empty file(s), ${group.installed} of ${group.total} installed. " +
                "Tap to repair."
        group.isComplete -> "All ${group.total} files installed"
        else -> "${group.installed} of ${group.total} files installed. Tap to download."
    }

internal fun statusText(snapshot: ModelSnapshot): String {
    val expected = snapshot.expected
    val installed = snapshot.installed
    val allInstalled = expected > 0 && installed >= expected
    val status =
        when {
            allInstalled && !snapshot.hasEmptyFiles -> "$installed of $expected models installed"
            snapshot.hasEmptyFiles -> "Some model files are empty or truncated"
            snapshot.autoDownload == AutoDownload.PAUSED && installed == 0 ->
                "No models cached. Auto-download is paused."
            else -> "$installed of $expected models cached (incomplete)"
        }
    val storage =
        if (snapshot.cachedBytes > 0L) {
            "${formatStorageBytes(snapshot.cachedBytes)} on this device"
        } else {
            "No model files on this device"
        }
    return "$status\n$storage"
}
