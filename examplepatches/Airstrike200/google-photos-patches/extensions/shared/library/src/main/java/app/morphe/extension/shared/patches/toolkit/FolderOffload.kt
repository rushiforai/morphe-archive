package app.morphe.extension.shared.patches.toolkit

import android.content.Context
import app.morphe.extension.shared.Logger
import java.io.File
import java.io.IOException

/**
 * Safe Offload for files already in a folder: stamps each one whose cloud original still uses
 * storage and hands it to the verifier, which requests its re-upload within its upload window and
 * trashes the original once the re-upload is confirmed free.
 */
internal class FolderOffload(
    private val context: Context,
    private val ledger: ExportSessionLedger,
    private val verifier: SafeOffloadVerifier,
    private val busy: () -> Boolean,
    private val begin: () -> Unit,
    private val requestSync: (StorageScanner.AccountInfo) -> Unit,
) {
    @Throws(IOException::class)
    fun offload(
        account: StorageScanner.AccountInfo,
        folder: File,
        progress: (String) -> Unit,
    ): Int {
        check(!busy()) { "Finish the current export before offloading a folder" }
        val files = folder.listFiles() ?: throw IOException("Not a readable folder: $folder")
        val byKey = files.filter(File::isFile).associateBy(BackupFolderEnforcer::dedupKeyOf)
        val originals =
            BackupFolderEnforcer.cloudOriginals(account, byKey.keys, byKey.mapValues { it.value.name })
        Logger.printInfo {
            "Folder offload of ${folder.name}: ${byKey.size} files, ${originals.size} with a " +
                "cloud original using storage"
        }
        byKey
            .filterKeys { it !in originals }
            .values
            .take(LOGGED_FILES)
            .forEach {
                Logger.printInfo {
                    "Folder offload skipped ${it.name}: no active cloud original using storage " +
                        "has its content"
                }
            }
        begin()
        ledger.attachAccount(account)
        BackupFolderEnforcer.keepOutOfAutoBackup(context)
        var offloaded = 0
        val stamped = ArrayList<File>()
        for ((key, item) in originals) {
            val file = byKey[key]
            val entry = file?.let { stampForReupload(account, it, item) }
            if (entry != null && file != null) {
                stamped.add(file)
                offloaded++
                Logger.printInfo { "Folder offload queued ${entry.sanitizedFilename}" }
                if (verifier.enqueue(entry)) {
                    ledger.save(true)
                    progress("Queued $offloaded of ${originals.size}...")
                }
            }
        }
        ledger.save(true)
        // Only the files that changed; every verify pass scans the ones Photos has not picked up.
        BackupFolderEnforcer.rescanFiles(context, stamped, force = true)
        Logger.printInfo { "Folder offload queued $offloaded of ${originals.size}" }
        progress("Queued $offloaded of ${originals.size}. Waiting for re-uploads to verify...")
        verifier.finish()
        return offloaded
    }

    private fun stampForReupload(
        account: StorageScanner.AccountInfo,
        file: File,
        item: StorageScanner.MediaItem,
    ): ExportSessionLedger.Entry? {
        // Copies exported by older builds were dated with their download time; give them back the
        // date Photos shows before they are re-uploaded: its modified time is set, and an embedded
        // date is written when the file has none. A file with an embedded date keeps its bytes.
        if (item.captureTimestamp > 0L) {
            val capture =
                CaptureTimeReader.read(account.dbPath, item.dedupKey, item.captureTimestamp)
            MediaDateStamper.stampIfMissing(
                file,
                item.mimeType,
                capture.utcMillis,
                capture.offsetMillis,
            )
        }
        // Null when the file cannot be stamped, or stamping left its key unchanged.
        val stamped = ExportStamp.stampFile(file, "${ItemPipeline.STAMP_PREFIX}${item.dedupKey}")
        val reuploadKey = if (stamped) BackupFolderEnforcer.dedupKeyOf(file) else item.dedupKey
        if (reuploadKey == item.dedupKey) {
            Logger.printInfo {
                "Folder offload skipped ${file.name}: " +
                    if (stamped) "stamping left its content unchanged" else "its type cannot be stamped"
            }
            return null
        }
        val entry = ExportSessionLedger.Entry(item, item.dedupKey)
        entry.start()
        entry.published(PublishedCopy.Original(reuploadKey), file.length(), file)
        ledger.addEntries(listOf(entry))
        requestSync(account)
        return entry
    }

    private companion object {
        const val LOGGED_FILES = 20
    }
}
