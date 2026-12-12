package app.morphe.extension.shared.patches

import kotlin.math.max

/** A device folder that holds photos or videos, as listed in the folder picker. */
internal data class DeviceFolder(
    val bucketId: String,
    val displayName: String,
    val relativePath: String,
    val itemCount: Int,
    val isCamera: Boolean,
)

private const val CAMERA_NAME = "Camera"
private const val CAMERA_PATH = "DCIM/Camera"
private const val EMULATED_ROOT = "/storage/emulated/"
private const val STORAGE_ROOT = "/storage/"
private const val SDCARD_ROOT = "/sdcard/"

private val trashNames = setOf("trash", "bin", "recycle bin")
private val trashNameParts = listOf(".trash", "lost+found")
private val trashPathParts = listOf(".trash", "/trash", "lost+found")

/** Camera is always listed, even before any of its media is indexed. */
internal val cameraFolder =
    DeviceFolder(
        bucketId = TimelineSqlRewriter.DEFAULT_CAMERA_BUCKET_ID,
        displayName = CAMERA_NAME,
        relativePath = CAMERA_PATH,
        itemCount = 0,
        isCamera = true,
    )

/** Camera first, then by name, then by path, ignoring case. */
internal val folderOrder: Comparator<DeviceFolder> =
    compareBy<DeviceFolder> { !it.isCamera }
        .thenBy(String.CASE_INSENSITIVE_ORDER) { it.displayName }
        .thenBy(String.CASE_INSENSITIVE_ORDER) { it.relativePath }

/**
 * The folder part of a media file path, relative to its storage volume, so folders with the same
 * name under different parents can be told apart. SD card folders are marked as such.
 */
internal fun relativeFolderPath(fullPath: String?): String {
    if (fullPath.isNullOrEmpty()) return ""
    val lastSlash = fullPath.lastIndexOf('/')
    if (lastSlash <= 0) return fullPath
    val dir = fullPath.substring(0, lastSlash)
    return when {
        dir.startsWith(EMULATED_ROOT) -> pathAfterVolume(dir, EMULATED_ROOT) ?: dir
        dir.startsWith(STORAGE_ROOT) ->
            pathAfterVolume(dir, STORAGE_ROOT)?.let { "[SD Card] $it" } ?: dir
        dir.startsWith(SDCARD_ROOT) -> dir.removePrefix(SDCARD_ROOT)
        else -> dir
    }
}

internal fun isTrashFolder(relativePath: String?, name: String?): Boolean {
    val lowerName = name?.lowercase()
    val lowerPath = relativePath?.lowercase()
    val isTrashName =
        lowerName != null && (lowerName in trashNames || trashNameParts.any { it in lowerName })
    return isTrashName || lowerPath != null && trashPathParts.any { it in lowerPath }
}

/** The picker entry for one bucket, or null for a trash folder (Camera is never trash). */
internal fun deviceFolder(
    bucketId: String,
    name: String?,
    path: String?,
    itemCount: Int,
): DeviceFolder? {
    val isCamera =
        bucketId == TimelineSqlRewriter.DEFAULT_CAMERA_BUCKET_ID ||
            name.equals("camera", ignoreCase = true)
    val relativePath = relativeFolderPath(path).ifEmpty { if (isCamera) CAMERA_PATH else "" }
    if (!isCamera && isTrashFolder(relativePath, name)) return null
    return DeviceFolder(
        bucketId = bucketId,
        displayName =
            name.takeUnless { it.isNullOrEmpty() } ?: if (isCamera) CAMERA_NAME else relativePath,
        relativePath = relativePath,
        itemCount = itemCount,
        isCamera = isCamera,
    )
}

/**
 * Adds what MediaStore knows about a bucket to what Photos' database said: the larger count and a
 * path if there was none. Photos' name and Camera flag win.
 */
internal fun mergeFolder(known: DeviceFolder?, found: DeviceFolder): DeviceFolder =
    known?.copy(
        relativePath = known.relativePath.ifEmpty { found.relativePath },
        itemCount = max(known.itemCount, found.itemCount),
    ) ?: found

private fun pathAfterVolume(dir: String, root: String): String? {
    // "/storage/emulated/0/DCIM/Camera" -> "DCIM/Camera": drops the volume segment after the root.
    val nextSlash = dir.indexOf('/', root.length)
    return if (nextSlash != -1 && nextSlash < dir.length - 1) dir.substring(nextSlash + 1) else null
}
