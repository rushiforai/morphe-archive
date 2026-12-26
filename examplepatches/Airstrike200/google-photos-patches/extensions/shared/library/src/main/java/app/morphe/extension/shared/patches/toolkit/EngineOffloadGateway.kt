package app.morphe.extension.shared.patches.toolkit

import android.content.Context
import android.net.Uri
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.Entry
import java.io.File
import java.io.FileNotFoundException
import java.util.function.BooleanSupplier

/** The real [OffloadGateway]: Photos' database and upload scheduler, and the export ledger. */
internal class EngineOffloadGateway(
    private val context: Context,
    private val ledger: ExportSessionLedger,
    private val stopped: BooleanSupplier,
) : OffloadGateway {
    override fun entries(): List<Entry> = ledger.getAllEntriesCopy()

    override fun uploadStates(keys: Collection<String>): Map<String, UploadState> =
        ledger.account?.let { BackupFolderEnforcer.uploadStates(it, keys) }.orEmpty()

    override fun verifiedWithoutQuota(keys: Collection<String>): Set<String> =
        ledger.account?.let { BackupFolderEnforcer.verifiedWithoutQuota(it, keys) }.orEmpty()

    override fun startUploads(keys: Collection<String>) {
        ledger.account?.let { ManualBackup.start(context, it.accountId, keys) }
    }

    override fun carryOver(target: OffloadTarget, missing: LibraryState): Boolean =
        ledger.account?.let { LibraryCarry.apply(context, it.accountId, target.copy, missing) }
            ?: false

    override fun withdrawUploads(keys: Collection<String>) {
        ledger.account?.let { ManualBackup.cancel(context, it.accountId, keys) }
    }

    override fun uploadsAllowed(): WifiOnly.Uploads {
        val prefs = OffloadPrefs(context)
        return WifiOnly.uploads(prefs.wifiOnly(), WifiGuard.link(context)).also {
            if (it != WifiOnly.Uploads.GO) {
                // Saved, so they are asked for on Wi-Fi even when Photos is closed in between.
                prefs.setHeldForWifi(true)
            }
        }
    }

    override fun online(): Boolean = WifiGuard.link(context) != Link.NONE

    override fun rescanFolder() {
        BackupFolderEnforcer.rescanFolder(context, BackupFolderEnforcer.exportFolder())
    }

    override fun uploadDetail(entries: List<Entry>): List<String> =
        ledger.account?.let { UploadDiagnosis.describe(context, it, entries) }.orEmpty()

    override fun restoreToLocalFolder(entry: Entry): File? =
        LocalFolderRestore.moveIfNeeded(
            context,
            entry.target().file,
            entry.origin,
            entry.isVideo,
        )

    override fun trashLocalOriginal(entry: Entry) {
        val origin = entry.origin as? LocalOrigin.LocalFolder
        val location = origin?.originalLocation
        val enabled = OffloadPrefs(context).trashLocalOriginals()
        val copyAt = entry.copyPath()
        val decision =
            LocalOriginalTrashPolicy.decide(
                enabled = enabled,
                originalLocation = location,
                expectedBytes = origin?.originalBytes ?: 0L,
                copyOnDevice = copyAt != null && File(copyAt).exists(),
                currentBytes =
                    location
                        ?.takeIf { enabled }
                        ?.let { LocalOriginalTrash.currentBytes(context, it) },
            )
        val name = entry.sanitizedFilename
        when {
            decision == LocalOriginalTrashPolicy.Decision.OFF -> Unit
            decision != LocalOriginalTrashPolicy.Decision.TRASH ->
                Logger.printInfo { "Local original of $name kept: ${decision.reason}" }
            location != null -> {
                val outcome = LocalOriginalTrash.trash(context, location)
                Logger.printInfo { "Local original of $name: $outcome" }
            }
        }
    }

    override fun localOriginalSummary(entries: List<Entry>): String {
        val located =
            entries
                .mapNotNull { entry ->
                    (entry.origin as? LocalOrigin.LocalFolder)?.originalLocation?.let {
                        entry to it
                    }
                }
                .sortedBy { it.first.sanitizedFilename }
        if (located.isEmpty()) {
            return ""
        }
        val standing =
            located.map { (entry, location) ->
                entry to LocalOriginalTrash.standing(context, location)
            }
        fun names(which: LocalOriginalTrash.Standing): String {
            val named = standing.filter { it.second == which }.map { it.first.sanitizedFilename }
            val more = if (named.size > LOGGED_NAMES) ", +${named.size - LOGGED_NAMES} more" else ""
            return named.take(LOGGED_NAMES).joinToString(prefix = "[", postfix = "$more]")
        }
        val onDevice = standing.count { it.second == LocalOriginalTrash.Standing.ON_DEVICE }
        return "Local originals: $onDevice of ${standing.size} still on the phone, " +
            "in Android's trash ${names(LocalOriginalTrash.Standing.IN_ANDROID_TRASH)}, " +
            "gone ${names(LocalOriginalTrash.Standing.GONE)}"
    }

    // Reflection into Photos' own classes can fail in any way, and a failed batch is simply
    // retried.
    @Suppress("TooGenericExceptionCaught")
    override fun trash(items: List<StorageScanner.MediaItem>): Map<String, OriginalRow> {
        val account = ledger.account ?: return emptyMap()
        return try {
            StorageScanner.trashOriginals(context, account.accountId, items).also {
                if (it.size < items.size) {
                    Logger.printInfo {
                        "Photos accepted ${it.size} of the trash batch of ${items.size}, will retry"
                    }
                }
            }
        } catch (t: Throwable) {
            Logger.printException({ "Incremental Safe Offload batch error, will retry" }, t)
            emptyMap()
        }
    }

    // A target whose original cannot be checked is left out, as if the database were unreadable.
    override fun observe(
        targets: Collection<OffloadTarget>,
    ): Map<OffloadTarget, TargetObservation> {
        val carried = OffloadPrefs(context).carried()
        return ledger.account
            ?.let { BackupFolderEnforcer.readCloud(it, targets) }
            .orEmpty()
            .mapNotNull { (target, cloud) ->
                original(cloud.original)?.let {
                    target to
                        TargetObservation(
                            it,
                            cloud.copy,
                            onDevice(target.file),
                            cloud.library.only(carried),
                        )
                }
            }
            .toMap()
    }

    // Photos keeps a local row after its file is deleted, until it rescans; only the file counts.
    private fun original(record: OriginalRecord): OriginalPresence? =
        when (record) {
            OriginalRecord.InCloud -> OriginalPresence.PRESENT
            OriginalRecord.Trashed -> OriginalPresence.TRASHED
            OriginalRecord.Missing -> OriginalPresence.GONE
            is OriginalRecord.LocalFile -> localFile(File(record.path))
            is OriginalRecord.LocalContent -> contentExists(Uri.parse(record.uri))
        }

    private fun localFile(file: File): OriginalPresence =
        if (file.exists()) OriginalPresence.PRESENT else OriginalPresence.GONE

    private fun contentExists(uri: Uri): OriginalPresence? =
        try {
            context.contentResolver.openInputStream(uri)?.use { OriginalPresence.PRESENT }
        } catch (expected: FileNotFoundException) {
            OriginalPresence.GONE
        } catch (denied: SecurityException) {
            Logger.printException({ "Could not check $uri" }, denied)
            null
        }

    private fun exists(file: File): Presence =
        if (file.exists()) Presence.PRESENT else Presence.GONE

    // A copy saved before its path was recorded is never taken for deleted.
    private fun onDevice(file: CopyFile): Presence =
        when (file) {
            is CopyFile.At -> exists(File(file.path))
            CopyFile.Unrecorded -> Presence.PRESENT
        }

    override fun syncNow() {
        ledger.account?.let { StorageScanner.triggerOnlineSync(context, it.accountId) }
    }

    override fun ledgerChanged() {
        ledger.markDirty()
        ledger.save(true)
    }

    override fun stopRequested(): Boolean = stopped.asBoolean

    override fun phase(): SessionPhase = ledger.phase

    override fun scheduleRecheck(delayMs: Long, deadlineMs: Long) {
        SafeOffloadJobService.schedule(context, delayMs, deadlineMs)
    }

    override fun recheckOnWifi() {
        SafeOffloadJobService.scheduleOnWifi(context)
    }

    override fun cancelRecheck() {
        SafeOffloadJobService.cancel(context)
    }

    private companion object {
        const val LOGGED_NAMES = 8
    }
}
