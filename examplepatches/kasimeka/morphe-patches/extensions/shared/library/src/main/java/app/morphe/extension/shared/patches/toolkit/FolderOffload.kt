package app.morphe.extension.shared.patches.toolkit

import android.content.Context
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
        val originals = BackupFolderEnforcer.cloudOriginals(account, byKey.keys)
        begin()
        ledger.attachAccount(account)
        BackupFolderEnforcer.keepOutOfAutoBackup(context)
        var offloaded = 0
        for ((key, item) in originals) {
            val entry = byKey[key]?.let { stampForReupload(account, it, item) }
            if (entry != null) {
                offloaded++
                if (verifier.enqueue(entry)) {
                    ledger.save(true)
                    progress("Queued $offloaded of ${originals.size}...")
                }
            }
        }
        ledger.save(true)
        BackupFolderEnforcer.rescanFolder(context, folder)
        progress("Queued $offloaded of ${originals.size}. Waiting for re-uploads to verify...")
        verifier.finish()
        return offloaded
    }

    private fun stampForReupload(
        account: StorageScanner.AccountInfo,
        file: File,
        item: StorageScanner.MediaItem,
    ): ExportSessionLedger.Entry? {
        // Null when the file cannot be stamped, or stamping left its key unchanged.
        val stamped = ExportStamp.stampFile(file, "${ItemPipeline.STAMP_PREFIX}${item.dedupKey}")
        val reuploadKey = if (stamped) BackupFolderEnforcer.dedupKeyOf(file) else item.dedupKey
        if (reuploadKey == item.dedupKey) {
            return null
        }
        val entry = ExportSessionLedger.Entry(item, item.dedupKey)
        entry.start()
        entry.published(PublishedCopy.Original(reuploadKey), file.length(), file)
        ledger.addEntries(listOf(entry))
        requestSync(account)
        return entry
    }
}
