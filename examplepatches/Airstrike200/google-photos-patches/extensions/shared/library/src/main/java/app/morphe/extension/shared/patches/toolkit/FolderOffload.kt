package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.toolkit.StorageScanner.AccountInfo
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem
import app.morphe.extension.shared.patches.toolkit.source.Purpose
import app.morphe.extension.shared.patches.toolkit.source.Sources
import java.io.File
import java.io.IOException

/**
 * The cloud items behind a phone folder's files, ready for the same Safe Offload run an album
 * gets. The files are read here because Photos' own list of a folder can lag behind it. Nothing in
 * the folder is changed: Photos does not take up a file that is rewritten in place.
 */
internal object FolderOffload {
    private const val LOGGED_FILES = 20

    class Result(
        /** Items that use storage; each one's source is the file in the folder, not a download. */
        val items: List<MediaItem>,
        /** Upload requests of an older version to withdraw once the new run starts. */
        val leftoverKeys: Set<String>,
        val alreadyFreeCount: Int,
    )

    /** Reads every file of [folder], so call it off the main thread. */
    @Throws(IOException::class)
    fun find(account: AccountInfo, folder: File, progress: (String) -> Unit): Result {
        val listed = folder.listFiles() ?: throw IOException("Not a readable folder: $folder")
        val files = listed.filter { it.isFile && FolderPlan.isCandidate(it.name) }
        val read =
            files.mapIndexedNotNull { index, file ->
                progress("Reading ${index + 1} of ${files.size} files in ${folder.name}…")
                read(file)
            }
        val keys = read.flatMapTo(LinkedHashSet()) { listOfNotNull(it.key, it.keyBeforeStamp) }
        val charged =
            Sources.itemsWithKeys(account, keys, Purpose.OFFLOAD)
                ?: throw IOException("Photos' library could not be read")
        val plan =
            FolderPlan.of(
                read,
                charged.mapTo(LinkedHashSet()) { it.dedupKey },
                BackupFolderEnforcer.verifiedWithoutQuota(account, read.map(FolderFile::key)),
            )
        log(folder, read, plan)
        val items =
            charged.mapNotNull { item -> plan.sources[item.dedupKey]?.let { fromFile(item, it) } }
        return Result(items, plan.leftoverKeys, plan.alreadyFree.size)
    }

    private fun read(file: File): FolderFile? =
        runCatching {
                FolderFile(
                    file,
                    BackupFolderEnforcer.dedupKeyOf(file),
                    InPlaceStamp.originalKeyOf(file),
                )
            }
            .onFailure { Logger.printException({ "Folder source could not read $file" }, it) }
            .getOrNull()

    // A local path as the item's source makes the pipeline copy that file instead of downloading.
    private fun fromFile(item: MediaItem, file: File): MediaItem =
        MediaItem(
            item.dedupKey,
            item.mediaKey,
            file.name,
            item.sizeBytes,
            item.quotaBytes,
            item.captureTimestamp,
            file.absolutePath,
            item.trashTimestamp,
            item.width,
            item.height,
            item.duration,
            item.isArchived,
            item.isFavorite,
            item.isMicroVideo,
            item.mimeType,
            item.latitude,
            item.longitude,
            item.caption,
        )

    private fun log(folder: File, read: List<FolderFile>, plan: FolderPlan) {
        Logger.printInfo {
            "Folder source ${folder.name}: ${read.size} files, ${plan.sources.size} with a cloud " +
                "original using storage, ${plan.leftoverKeys.size} changed in place by an older " +
                "version, ${plan.alreadyFree.size} already re-uploaded free"
        }
        plan.unmatched.take(LOGGED_FILES).forEach {
            Logger.printInfo {
                "Folder source skipped ${it.name}: no active cloud original using storage has " +
                    "its content"
            }
        }
        plan.alreadyFree.take(LOGGED_FILES).forEach {
            Logger.printInfo {
                "Folder source skipped ${it.name}: already uploaded free, but its cloud original " +
                    "still uses storage"
            }
        }
    }
}
