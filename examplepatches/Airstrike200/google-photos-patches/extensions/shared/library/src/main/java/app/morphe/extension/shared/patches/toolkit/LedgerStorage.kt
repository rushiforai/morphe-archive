package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.Entry
import java.io.File
import java.io.IOException
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/** Reads and writes the queue file, and maps one saved item to and from an [Entry]. */
internal object LedgerStorage {
    private const val TMP_NAME = "export_session.json.tmp"
    private const val ACCOUNT_ID = "accountId"
    private const val ACCOUNT_NAME = "accountName"
    private const val ACCOUNT_DB_PATH = "accountDbPath"
    private const val ACCOUNT_GAIA_ID = "accountGaiaId"
    private const val DELETE_FROM_CLOUD_AFTER = "deleteFromCloudAfter"
    private const val STATE = "state"
    private const val PAUSE_REASON = "pauseReason"

    // Older builds read these defaults for a missing field, and wrote them for "no account".
    private const val NO_ACCOUNT_ID = -1
    private const val ERROR = "error"
    private const val USED_THUMB_FALLBACK = "usedThumbFallback"
    private const val DEDUP_TAGGED = "dedupTagged"
    private const val NEW_DEDUP_KEY = "newDedupKey"
    private const val STATUS = "status"
    private const val VERIFYING = "verifying"
    private const val IS_TRASHED = "isTrashed"

    // Newer than the fields above; older builds ignore it.
    private const val OUTCOME = "outcome"
    private const val COPY_PATH = "copyPath"
    private const val ORIGINAL_LOCAL_DIR = "originalLocalDir"
    private const val ORIGINAL_LOCAL_FILE = "originalLocalFile"
    private const val ORIGINAL_LOCAL_BYTES = "originalLocalBytes"
    private const val TRASHED_KEY = "trashedKey"
    private const val CARRY_FAVOURITE = "carryFavourite"
    private const val CARRY_ARCHIVED = "carryArchived"
    private const val CARRY_ALBUMS = "carryAlbums"
    private const val CARRY_ATTEMPTS = "carryAttempts"

    // The outcome field's names; older builds read none of them as an outcome.
    private const val TRASHING = "TRASHING"
    private const val ORIGINAL_GONE = "ORIGINAL_GONE"
    private const val COPY_DELETED = "COPY_DELETED"
    private const val BOTH_GONE = "BOTH_GONE"
    private const val CARRYING = "CARRYING"
    private const val NOT_CARRIED = "NOT_CARRIED"

    /** The session-wide part of the saved queue. */
    data class SavedSession(
        val account: StorageScanner.AccountInfo?,
        val mode: ExportMode,
        val phase: SessionPhase,
    )

    fun sessionFrom(root: JSONObject): SavedSession {
        val account = accountFrom(root)
        return SavedSession(
            account,
            ExportMode.forSession(root.optBoolean(DELETE_FROM_CLOUD_AFTER, false), account),
            SessionPhase.restored(
                root.optString(STATE, ExportSessionLedger.SessionState.IDLE.name),
                root.optString(PAUSE_REASON, ""),
            ),
        )
    }

    /**
     * The session fields as JSON. Fields with nothing to say are left out, and older builds read
     * the left-out fields as "no account" and "no reason".
     */
    fun sessionToJson(session: SavedSession): JSONObject {
        val root = JSONObject()
        session.account?.let {
            root.put(ACCOUNT_ID, it.accountId)
            root.put(ACCOUNT_NAME, it.accountName)
            root.put(ACCOUNT_DB_PATH, it.dbPath)
            root.put(ACCOUNT_GAIA_ID, it.gaiaId)
        }
        root.put(DELETE_FROM_CLOUD_AFTER, session.mode == ExportMode.SAFE_OFFLOAD)
        root.put(STATE, session.phase.state.name)
        (session.phase as? SessionPhase.Paused)?.let { root.put(PAUSE_REASON, it.reason) }
        return root
    }

    private fun accountFrom(root: JSONObject): StorageScanner.AccountInfo? {
        val id = root.optInt(ACCOUNT_ID, NO_ACCOUNT_ID)
        val name = root.optString(ACCOUNT_NAME, "")
        if (id < 0 && name.isEmpty()) {
            return null
        }
        return StorageScanner.AccountInfo(
            id,
            name,
            root.optString(ACCOUNT_DB_PATH, ""),
            root.optString(ACCOUNT_GAIA_ID, ""),
        )
    }

    /** The saved queue, or null when there is none or it cannot be read. */
    fun read(file: File): JSONObject? {
        if (!file.exists() || file.length() == 0L) {
            return null
        }
        return try {
            file.readText().takeIf { it.isNotBlank() }?.let { JSONObject(it) }
        } catch (e: IOException) {
            Logger.printException({ "Failed to read export session ledger" }, e)
            null
        } catch (e: JSONException) {
            Logger.printException({ "Failed to parse export session ledger" }, e)
            null
        }
    }

    /** Writes through a temporary file so a crash never leaves a half-written queue. */
    fun write(file: File, text: String) {
        try {
            val parent = file.parentFile
            parent?.mkdirs()
            val tmp = File(parent, TMP_NAME)
            tmp.writeText(text)
            if (!tmp.renameTo(file)) {
                file.delete()
                tmp.renameTo(file)
            }
        } catch (e: IOException) {
            Logger.printException({ "Failed writing export ledger" }, e)
        }
    }

    fun entryFrom(o: JSONObject): Entry {
        val item =
            StorageScanner.MediaItem(
                o.optString("dedupKey", ""),
                o.optString("mediaKey", ""),
                o.optString("filename", "Unknown"),
                o.optLong("sizeBytes", 0L),
                o.optLong("quotaBytes", 0L),
                o.optLong("captureTimestamp", 0L),
                o.optString("remoteUrl", ""),
                0L,
                0,
                0,
                o.optLong("duration", 0L),
                false,
                false,
                false,
                o.optString("mimeType", ""),
                0.0,
                0.0,
                "",
            )
        // Older builds kept these flags on every item; they only mean something once published.
        val copy =
            when {
                o.optBoolean(USED_THUMB_FALLBACK, false) -> PublishedCopy.Thumbnail
                !o.optBoolean(DEDUP_TAGGED, true) -> PublishedCopy.Untagged
                else -> PublishedCopy.Original(o.optString(NEW_DEDUP_KEY, null))
            }
        val saved =
            SavedTarget(
                status = enumOf(o.optString(STATUS, "")) ?: SavedStatus.PENDING,
                view =
                    OldBuildView.fromFlags(
                        verifying = o.optBoolean(VERIFYING, Entry.awaitsReupload(item, copy)),
                        trashed = o.optBoolean(IS_TRASHED, false),
                    ),
                outcome = outcomeFrom(o),
                progress =
                    Progress(
                        o.optLong("bytesDownloaded", 0L).coerceAtLeast(0L),
                        o.optLong("expectedBytes", item.sizeBytes).takeIf { it > 0L },
                    ),
                retries = o.optInt("retryCount", 0),
                message = o.optString(ERROR, "").ifEmpty { null },
                copy = copy,
                file =
                    o.optString(COPY_PATH, "").ifEmpty { null }?.let(CopyFile::At)
                        ?: CopyFile.Unrecorded,
                row =
                    o.optString(TRASHED_KEY, "").ifEmpty { null }?.let(OriginalRow::Server)
                        ?: OriginalRow.ByDedupKey,
                origin =
                    LocalOrigin.fromRaw(o.optString(ORIGINAL_LOCAL_DIR, ""))
                        .withOriginal(
                            o.optString(ORIGINAL_LOCAL_FILE, "").ifEmpty { null },
                            o.optLong(ORIGINAL_LOCAL_BYTES, 0L),
                        ),
            )
        val state = TargetPersistence.restore(saved, item.dedupKey)
        return Entry(item, o.optString("itemKey", ExportSessionLedger.buildItemKey(item)), state)
    }

    fun entryToJson(e: Entry): JSONObject {
        val o = JSONObject()
        o.put("itemKey", e.itemKey)
        o.put("dedupKey", e.item.dedupKey ?: "")
        o.put("mediaKey", e.item.mediaKey ?: "")
        o.put("filename", e.item.filename ?: "")
        o.put("sizeBytes", e.item.sizeBytes)
        o.put("quotaBytes", e.item.quotaBytes)
        o.put("captureTimestamp", e.item.captureTimestamp)
        o.put("remoteUrl", e.item.remoteUrl ?: "")
        o.put("duration", e.item.duration)
        o.put("mimeType", e.item.mimeType ?: "")
        val saved = TargetPersistence.save(e.state(), e.message)
        o.put(STATUS, saved.status.name)
        o.put(VERIFYING, saved.view.verifying)
        saved.outcome?.let { putOutcome(o, it) }
        // Older builds read 0 as "size unknown" and "" as "no error".
        o.put("expectedBytes", saved.progress.expected ?: 0L)
        o.put("bytesDownloaded", saved.progress.downloaded)
        o.put("retryCount", saved.retries)
        o.put(ERROR, saved.message.orEmpty())
        o.put(IS_TRASHED, saved.view.trashed)
        o.put(USED_THUMB_FALLBACK, saved.copy == PublishedCopy.Thumbnail)
        o.put(DEDUP_TAGGED, saved.copy != PublishedCopy.Untagged)
        o.put(NEW_DEDUP_KEY, (saved.copy as? PublishedCopy.Original)?.reuploadKey)
        when (val file = saved.file) {
            is CopyFile.At -> o.put(COPY_PATH, file.path)
            CopyFile.Unrecorded -> Unit
        }
        when (val origin = saved.origin) {
            is LocalOrigin.LocalFolder -> {
                o.put(ORIGINAL_LOCAL_DIR, origin.dirPath)
                origin.originalLocation?.let {
                    o.put(ORIGINAL_LOCAL_FILE, it)
                    o.put(ORIGINAL_LOCAL_BYTES, origin.originalBytes)
                }
            }
            LocalOrigin.CloudOnly -> Unit
        }
        when (val row = saved.row) {
            is OriginalRow.Server -> o.put(TRASHED_KEY, row.key)
            OriginalRow.ByDedupKey -> Unit
        }
        return o
    }

    private fun outcomeFrom(o: JSONObject): SavedOutcome? =
        when (o.optString(OUTCOME, "")) {
            TRASHING -> SavedOutcome.Trashing
            ORIGINAL_GONE -> SavedOutcome.OriginalGone
            COPY_DELETED -> SavedOutcome.CopyDeleted
            BOTH_GONE -> SavedOutcome.BothGone
            CARRYING -> SavedOutcome.Carrying(carryFrom(o), o.optInt(CARRY_ATTEMPTS, 0))
            NOT_CARRIED -> SavedOutcome.NotCarried(carryFrom(o))
            else -> null
        }

    private fun carryFrom(o: JSONObject): LibraryState {
        val albums = o.optJSONArray(CARRY_ALBUMS) ?: JSONArray()
        return LibraryState(
            o.optBoolean(CARRY_FAVOURITE, false),
            o.optBoolean(CARRY_ARCHIVED, false),
            (0 until albums.length())
                .mapNotNull { albums.optString(it).ifEmpty { null }?.let(::AlbumKey) }
                .toSet(),
        )
    }

    private fun putOutcome(o: JSONObject, outcome: SavedOutcome) {
        when (outcome) {
            SavedOutcome.Trashing -> o.put(OUTCOME, TRASHING)
            SavedOutcome.OriginalGone -> o.put(OUTCOME, ORIGINAL_GONE)
            SavedOutcome.CopyDeleted -> o.put(OUTCOME, COPY_DELETED)
            SavedOutcome.BothGone -> o.put(OUTCOME, BOTH_GONE)
            is SavedOutcome.Carrying ->
                putCarry(o, outcome.missing)
                    .put(CARRY_ATTEMPTS, outcome.attempts)
                    .put(OUTCOME, CARRYING)
            is SavedOutcome.NotCarried -> putCarry(o, outcome.missing).put(OUTCOME, NOT_CARRIED)
        }
    }

    private fun putCarry(o: JSONObject, missing: LibraryState): JSONObject =
        o.put(CARRY_FAVOURITE, missing.favourite)
            .put(CARRY_ARCHIVED, missing.archived)
            .put(CARRY_ALBUMS, JSONArray().apply { missing.albums.forEach { put(it.key) } })

    private inline fun <reified T : Enum<T>> enumOf(name: String): T? =
        enumValues<T>().firstOrNull { it.name == name }
}
