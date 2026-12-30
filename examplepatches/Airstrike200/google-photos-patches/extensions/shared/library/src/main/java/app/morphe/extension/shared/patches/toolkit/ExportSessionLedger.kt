package app.morphe.extension.shared.patches.toolkit

import android.content.Context
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.toolkit.ItemStateMachine.Event
import app.morphe.extension.shared.patches.toolkit.ItemStateMachine.Kind
import app.morphe.extension.shared.patches.toolkit.ItemStateMachine.State
import app.morphe.extension.shared.requests.ExportSafety
import java.io.File
import java.security.MessageDigest
import java.util.Locale
import org.json.JSONArray
import org.json.JSONException

private const val BYTES_PER_MB = 1024L * 1024L
private const val LARGE_FILE_BYTES = 50L * BYTES_PER_MB
private const val UNKNOWN_VIDEO_BYTES = 200L * BYTES_PER_MB
private const val UNKNOWN_PHOTO_BYTES = 5L * BYTES_PER_MB
private const val SAVE_INTERVAL_MS = 3000L
private const val MIN_SPEED_MBS = 0.05
private const val BYTE_MASK = 0xFF

/**
 * Persistent export session and queue, keyed by item key. It survives foreground service restarts,
 * OS timeouts and network drops, and each item's place in its lifecycle is its
 * [ItemStateMachine.State].
 */
// One synchronized aggregate: its public methods are the queue's operations, which Java callers use
// directly.
@Suppress("TooManyFunctions")
internal class ExportSessionLedger(context: Context) {

    enum class SessionState {
        IDLE,
        RUNNING,
        PAUSED,
        COMPLETED,
        CANCELLED,
    }

    /**
     * One item of the queue. Its whole lifecycle is one [State], which only [ItemStateMachine.next]
     * changes; the progress, failure, note and copy below are read from it.
     */
    class Entry
    internal constructor(
        @JvmField val item: StorageScanner.MediaItem,
        @JvmField val itemKey: String,
        initial: State,
    ) {
        @JvmField val sanitizedFilename: String
        @JvmField val resolvedMime: String
        @JvmField val isVideo: Boolean
        @JvmField val isLarge: Boolean
        @JvmField val stageFilename: String

        @Volatile private var state: State = initial

        init {
            var rawName = item.filename.trim()
            if (rawName.isEmpty()) {
                rawName = "photo_${item.captureTimestamp}"
            }
            val video = ExportSafety.isVideo(rawName, item.mimeType, item.duration)
            if (!rawName.contains('.')) {
                rawName += if (video) ".mp4" else ".jpg"
            }
            sanitizedFilename = ExportSafety.filename(rawName)
            isVideo = video || ExportSafety.isVideo(sanitizedFilename, item.mimeType, item.duration)
            resolvedMime = ExportSafety.resolveMimeType(sanitizedFilename, item.mimeType)
            isLarge = item.sizeBytes >= LARGE_FILE_BYTES || isVideo && item.sizeBytes <= 0L
            stageFilename = sha256Hex(itemKey) + ".part"
        }

        val progress: Progress
            get() = ItemStateMachine.progressOf(state)

        val retryCount: Int
            get() = ItemStateMachine.retriesOf(state)

        val bytesDownloaded: Long
            get() = progress.downloaded

        /** The item's size, or null while it is not known. */
        val expectedBytes: Long?
            get() = progress.expected

        /** Why the item failed, while it is failed. */
        val failure: String?
            get() = (state as? State.Failed)?.reason

        /** A remark on an item that has not failed, such as a pending retry. */
        val note: String?
            get() =
                when (val current = state) {
                    is State.Pending -> current.note
                    is State.Downloading,
                    is State.Failed -> null
                    is State.Trashing -> current.reupload.export.note ?: NOT_TRASHED_NOTE
                    is State.Saved,
                    is State.AwaitingUpload,
                    is State.Confirmed,
                    is State.CarryingOver,
                    is State.Cleared,
                    is State.OriginalTrashed,
                    is State.OriginalGone,
                    is State.CopyDeleted,
                    is State.BothGone,
                    is State.NotCarried ->
                        exportNote(checkNotNull(ItemStateMachine.exportOf(current)))
                }

        /** The failure, or else the note. */
        val message: String?
            get() = failure ?: note

        /** What was published, once the item is exported. */
        val copy: PublishedCopy?
            get() = ItemStateMachine.exportOf(state)?.copy

        /** Where a local copy lived before export, or [LocalOrigin.CloudOnly]. */
        val origin: LocalOrigin
            get() = ItemStateMachine.exportOf(state)?.origin ?: LocalOrigin.CloudOnly

        /** What the copy still lacks of the original, while it is carried over or gave up. */
        val missing: LibraryState
            get() =
                when (val current = state) {
                    is State.CarryingOver -> current.missing
                    is State.NotCarried -> current.missing
                    is State.Pending,
                    is State.Downloading,
                    is State.Failed,
                    is State.Saved,
                    is State.AwaitingUpload,
                    is State.Confirmed,
                    is State.Cleared,
                    is State.Trashing,
                    is State.OriginalTrashed,
                    is State.OriginalGone,
                    is State.CopyDeleted,
                    is State.BothGone -> LibraryState.NONE
                }

        /** Photos' last-read upload state while the item waits on its re-upload. */
        val uploadState: UploadState
            get() = (state as? State.AwaitingUpload)?.upload ?: UploadState.UNCHECKED

        /** A new item waiting to be downloaded. */
        constructor(
            item: StorageScanner.MediaItem,
            itemKey: String,
        ) : this(item, itemKey, ItemStateMachine.pending(item.sizeBytes))

        fun state(): State = state

        fun kind(): Kind = ItemStateMachine.kind(state)

        /** The re-upload key of a published original, when Safe Offload took one. */
        fun reuploadKey(): String? = (copy as? PublishedCopy.Original)?.reuploadKey

        /**
         * True when the stamped copy has a key of its own to re-upload before the original may be
         * trashed.
         */
        fun awaitsReupload(): Boolean = awaitsReupload(item, copy)

        /** What is read about the item while its copy re-uploads, or its original is trashed. */
        fun target(): OffloadTarget {
            val current = state
            val reupload = checkNotNull(ItemStateMachine.reuploadOf(current)) { itemKey }
            return OffloadTarget(
                item.dedupKey,
                ItemStateMachine.originalRowOf(current),
                reupload.key,
                reupload.export.file,
            )
        }

        /** Where the exported copy is on the device, when that was recorded. */
        fun copyPath(): String? = (ItemStateMachine.exportOf(state)?.file as? CopyFile.At)?.path

        fun estimatedBytes(): Long =
            progress.expected ?: if (isVideo) UNKNOWN_VIDEO_BYTES else UNKNOWN_PHOTO_BYTES

        fun start() = move(Event.Start)

        fun progressed(bytes: Long) = move(Event.Progressed(bytes))

        fun sizeKnown(bytes: Long) = move(Event.SizeKnown(bytes))

        /** Back to pending after a stop, keeping [savedBytes] of the stage file. */
        @JvmOverloads
        fun requeue(savedBytes: Long = progress.downloaded) = move(Event.Requeue(savedBytes))

        fun waitForConnection(cause: String) = move(Event.WaitForConnection(cause))

        fun retryAfter(cause: String, maxRetries: Int) = move(Event.RetryAfter(cause, maxRetries))

        fun fail(cause: String) = move(Event.Fail(cause))

        fun retryFailed() = move(Event.RetryFailed)

        /** The item's copy is saved as [file]. */
        @JvmOverloads
        fun published(
            published: PublishedCopy,
            committedBytes: Long,
            file: File,
            origin: LocalOrigin = LocalOrigin.CloudOnly,
        ) = move(Event.Downloaded(published, CopyFile.At(file.path), committedBytes, origin))

        fun awaitReupload() =
            move(Event.AwaitReupload(checkNotNull(reuploadKey()) { "No re-upload key: $itemKey" }))

        fun reuploadConfirmed() = move(Event.Verified)

        /** Records Photos' upload state for an item waiting on its re-upload. */
        fun uploadChecked(seen: UploadState) = move(Event.UploadSeen(seen))

        /** Applies what Photos' database says about the original and the copy. */
        fun observed(observation: TargetObservation) = move(Event.Observed(observation))

        /** Photos is about to be asked, at most [limit] times, to apply what the copy lacks. */
        fun carryTried(limit: Int) = move(Event.CarryTried(limit))

        /** Photos accepted the original for its trash, by [row]. */
        fun trashAccepted(row: OriginalRow) = move(Event.TrashAccepted(row))

        fun trashRejected() = move(Event.TrashRejected)

        fun trashUnconfirmed() = move(Event.TrashUnconfirmed)

        /** Updates the tracked copy path after moving it back to its original local folder. */
        fun copyMoved(file: File) = move(Event.CopyMoved(CopyFile.At(file.path)))

        /** A remark on an exported item, such as a re-upload that did not start. */
        fun remark(text: String) = move(Event.Remark(text))

        @Synchronized
        private fun move(event: Event) {
            state = ItemStateMachine.next(state, event)
        }

        private fun exportNote(export: Export): String? =
            export.note ?: UNTAGGED_NOTE.takeIf { export.copy == PublishedCopy.Untagged }

        companion object {
            const val UNTAGGED_NOTE =
                "Exported safely (cloud trash skipped: unsupported dedup format)"
            const val NOT_TRASHED_NOTE = "Photos has not moved this original to the trash yet"

            @JvmStatic
            fun awaitsReupload(item: StorageScanner.MediaItem, copy: PublishedCopy?): Boolean {
                val key = (copy as? PublishedCopy.Original)?.reuploadKey
                return key != null && key != item.dedupKey
            }
        }
    }

    // A value type mirroring the snapshot, built in one place and read by field from Java and the
    // queue.
    @Suppress("LongParameterList")
    data class SessionSnapshot(
        @JvmField val state: SessionState,
        @JvmField val deleteFromCloudAfter: Boolean,
        @JvmField val statusNote: String,
        @JvmField val totalCount: Int,
        @JvmField val pendingCount: Int,
        @JvmField val activeCount: Int,
        @JvmField val doneCount: Int,
        @JvmField val failedCount: Int,
        @JvmField val trashedCount: Int,
        @JvmField val downloadedBytes: Long,
        @JvmField val totalEstimatedBytes: Long,
        @JvmField val speedMBs: Double,
        @JvmField val etaSeconds: Long,
        @JvmField val activeEntries: List<EntrySnapshot>,
        /** Copies done but for a favourite, archive or album, which Retry tries again. */
        @JvmField val notCarriedCount: Int,
    )

    class EntrySnapshot(e: Entry) {
        @JvmField val itemKey: String = e.itemKey
        @JvmField val filename: String = e.sanitizedFilename
        @JvmField val kind: Kind = e.kind()
        @JvmField val bytesDownloaded: Long = e.bytesDownloaded
        @JvmField val totalBytes: Long = e.progress.total
        @JvmField val retryCount: Int = e.retryCount
        @JvmField val message: String? = e.message
        @JvmField val isLarge: Boolean = e.isLarge
        @JvmField val uploadState: UploadState = e.uploadState
        @JvmField val missing: LibraryState = e.missing
    }

    private val ledgerFile: File
    private val stageDir: File
    private val lock = Any()

    // Taken before [lock], never while holding it.
    private val fileLock = Any()
    private val entries = ArrayList<Entry>()
    private val entryMap = LinkedHashMap<String, Entry>()

    @Volatile
    var account: StorageScanner.AccountInfo? = null
        private set

    /** SAFE_OFFLOAD only ever comes with an [account]. */
    @Volatile
    var mode: ExportMode = ExportMode.COPY
        private set

    /** Written by the engine as the run moves on; saved with the queue. */
    @Volatile var phase: SessionPhase = SessionPhase.Idle

    val state: SessionState
        get() = phase.state

    @Volatile private var dirty = false
    @Volatile private var lastSaveMs = 0L

    init {
        val appContext = context.applicationContext
        val root = File(appContext.filesDir, "morphe_toolkit")
        root.mkdirs()
        ledgerFile = File(root, "export_session.json")
        stageDir = File(appContext.cacheDir, "morphe_export_stage")
        stageDir.mkdirs()
    }

    fun getStageDir(): File {
        stageDir.mkdirs()
        return stageDir
    }

    fun getStageFile(e: Entry): File = File(getStageDir(), e.stageFilename)

    fun resetNewSession(
        account: StorageScanner.AccountInfo?,
        items: List<StorageScanner.MediaItem?>?,
        mode: ExportMode,
    ) {
        require(mode == ExportMode.COPY || account != null) { "Safe Offload needs an account" }
        synchronized(lock) {
            entries.clear()
            entryMap.clear()
            this.account = account
            this.mode = mode
            phase = SessionPhase.Running
            items.orEmpty().filterNotNull().distinctBy(::buildItemKey).forEach {
                val entry = Entry(it, buildItemKey(it))
                entries.add(entry)
                entryMap[entry.itemKey] = entry
            }
            dirty = true
        }
        sweepUnusedStageFiles()
        save(true)
    }

    fun loadFromDisk(): Boolean {
        val root = LedgerStorage.read(ledgerFile) ?: return false
        synchronized(lock) {
            val session = LedgerStorage.sessionFrom(root)
            account = session.account
            mode = session.mode
            phase = session.phase
            entries.clear()
            entryMap.clear()
            val array = root.optJSONArray("entries")
            for (i in 0 until (array?.length() ?: 0)) {
                val saved = array?.optJSONObject(i) ?: continue
                restoreStagedBytes(LedgerStorage.entryFrom(saved))
            }
            dirty = false
            return entries.isNotEmpty()
        }
    }

    private fun restoreStagedBytes(entry: Entry) {
        if (entry.kind() == Kind.PENDING) {
            entry.progressed(stagedBytes(entry))
        }
        entries.add(entry)
        entryMap[entry.itemKey] = entry
    }

    fun getAllEntriesCopy(): List<Entry> = synchronized(lock) { ArrayList(entries) }

    /** Takes the entries [remove] picks out of the queue, and returns how many went. */
    fun removeEntries(remove: (Entry) -> Boolean): Int =
        synchronized(lock) {
            val gone = entries.filter(remove)
            if (gone.isNotEmpty()) {
                entries.removeAll(gone.toSet())
                gone.forEach { entryMap.remove(it.itemKey) }
                dirty = true
            }
            gone.size
        }

    fun getPublishedItemKeys(): Set<String> =
        synchronized(lock) {
            entries
                .filter { ItemStateMachine.exported(it.state()) && it.itemKey.isNotEmpty() }
                .map { it.itemKey }
                .toSet()
        }

    fun getSnapshots(): List<EntrySnapshot> = synchronized(lock) { entries.map(::EntrySnapshot) }

    fun buildSnapshot(statusNote: String, speedMBs: Double): SessionSnapshot =
        synchronized(lock) {
            var pending = 0
            var active = 0
            var done = 0
            var failed = 0
            var downloaded = 0L
            var estimatedTotal = 0L
            val activeList = ArrayList<EntrySnapshot>()
            for (e in entries) {
                val estimate = e.estimatedBytes()
                estimatedTotal += estimate
                when (e.kind()) {
                    Kind.PUBLISHED,
                    Kind.TRASHED,
                    Kind.ORIGINAL_GONE,
                    Kind.COPY_DELETED,
                    Kind.BOTH_GONE,
                    Kind.NOT_CARRIED -> {
                        done++
                        downloaded += maxOf(e.bytesDownloaded, estimate)
                    }
                    Kind.VERIFYING,
                    Kind.CONFIRMED,
                    Kind.CARRYING,
                    Kind.CLEARED,
                    Kind.TRASHING -> {
                        active++
                        downloaded += maxOf(e.bytesDownloaded, estimate)
                    }
                    Kind.ACTIVE -> {
                        active++
                        downloaded += minOf(e.bytesDownloaded, maxOf(estimate, e.bytesDownloaded))
                        activeList.add(EntrySnapshot(e))
                    }
                    Kind.FAILED -> {
                        failed++
                    }
                    Kind.PENDING -> {
                        pending++
                        if (e.bytesDownloaded > 0L) {
                            downloaded += minOf(e.bytesDownloaded, estimate)
                        }
                    }
                }
            }
            val denominator = maxOf(1L, estimatedTotal, downloaded)
            val etaSeconds =
                if (speedMBs > MIN_SPEED_MBS) {
                    ((denominator - downloaded).coerceAtLeast(0L) / (BYTES_PER_MB * speedMBs))
                        .toLong()
                } else {
                    0L
                }
            SessionSnapshot(
                state,
                mode == ExportMode.SAFE_OFFLOAD,
                statusNote,
                entries.size,
                pending,
                active,
                done,
                failed,
                entries.count { it.kind() == Kind.TRASHED },
                downloaded,
                denominator,
                speedMBs,
                etaSeconds,
                activeList,
                entries.count { it.kind() == Kind.NOT_CARRIED },
            )
        }

    fun prepareRetryFailed(): Int {
        var count = 0
        synchronized(lock) {
            for (e in entries) {
                if (e.kind() == Kind.FAILED || e.kind() == Kind.NOT_CARRIED) {
                    e.retryFailed()
                    count++
                }
            }
            if (count > 0) {
                phase = SessionPhase.Running
                dirty = true
            }
        }
        if (count > 0) save(true)
        return count
    }

    fun resetActiveToPendingForPause() {
        synchronized(lock) {
            for (e in entries) {
                if (e.kind() == Kind.ACTIVE) {
                    e.requeue(stagedBytes(e))
                }
            }
            dirty = true
        }
    }

    private fun stagedBytes(e: Entry): Long =
        getStageFile(e).let { if (it.exists()) it.length() else 0L }

    fun markDirty() {
        dirty = true
    }

    // One save at a time. Two at once shared the temporary file: the later one found it gone and
    // deleted the queue file, or an older state was written over a newer one.
    fun save(force: Boolean) =
        synchronized(fileLock) {
            val now = System.currentTimeMillis()
            val due = force || dirty && now - lastSaveMs >= SAVE_INTERVAL_MS
            val text = if (due) serialized(now) else null
            if (text != null) {
                LedgerStorage.write(ledgerFile, text)
            }
        }

    private fun serialized(now: Long): String? =
        synchronized(lock) {
            try {
                val root =
                    LedgerStorage.sessionToJson(LedgerStorage.SavedSession(account, mode, phase))
                val array = JSONArray()
                entries.forEach { array.put(LedgerStorage.entryToJson(it)) }
                root.put("entries", array)
                dirty = false
                lastSaveMs = now
                root.toString()
            } catch (e: JSONException) {
                Logger.printException({ "Failed serializing export ledger" }, e)
                null
            }
        }

    fun sweepUnusedStageFiles() {
        val files = getStageDir().listFiles()
        if (files.isNullOrEmpty()) return
        val keep =
            synchronized(lock) {
                if (state == SessionState.RUNNING || state == SessionState.PAUSED) {
                    entries
                        .filter { it.kind() == Kind.PENDING || it.kind() == Kind.ACTIVE }
                        .map { it.stageFilename }
                        .toSet()
                } else {
                    emptySet()
                }
            }
        files.filter { it.isFile && it.name !in keep }.forEach { it.delete() }
    }

    companion object {
        @JvmStatic
        fun buildItemKey(item: StorageScanner.MediaItem?): String {
            if (item == null) return ""
            return when {
                !item.dedupKey.isNullOrEmpty() -> item.dedupKey
                !item.mediaKey.isNullOrEmpty() -> item.mediaKey
                !item.remoteUrl.isNullOrEmpty() -> item.remoteUrl
                else -> "${item.filename ?: "media"}:${item.captureTimestamp}:${item.sizeBytes}"
            }
        }

        private fun sha256Hex(input: String): String =
            MessageDigest.getInstance("SHA-256")
                .digest(input.toByteArray(Charsets.UTF_8))
                .joinToString("") {
                    String.format(Locale.US, "%02x", it.toInt() and BYTE_MASK)
                }
    }
}
