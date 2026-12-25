package app.morphe.extension.shared.patches.toolkit

/** Whether one side of an offload target still exists. */
internal enum class Presence {
    PRESENT,
    GONE,
}

/** Where an original stands: in the library, in Photos' trash, or neither. */
internal enum class OriginalPresence {
    PRESENT,
    TRASHED,
    GONE,
}

/**
 * Which cloud row is the original: the one with the server media key a trash request went by, or,
 * before one was sent or when it went by local row, any row with the original's dedup key.
 */
internal sealed interface OriginalRow {
    data class Server(val key: String) : OriginalRow

    data object ByDedupKey : OriginalRow
}

/** Where the saved copy is on the device. Older builds did not record it. */
internal sealed interface CopyFile {
    data class At(val path: String) : CopyFile

    data object Unrecorded : CopyFile
}

/**
 * An offload target: the cloud original's dedup key and its row, and the stamped copy's dedup key
 * and file.
 */
internal data class OffloadTarget(
    val original: String,
    val row: OriginalRow,
    val copy: String,
    val file: CopyFile,
)

/**
 * Where Photos' database places an original. A local row can outlive its file until Photos rescans,
 * so a local original is only a path to check on disk.
 */
internal sealed interface OriginalRecord {
    /** An active cloud row: not trashed, not deleted. */
    data object InCloud : OriginalRecord

    /** The original's own row is in Photos' trash and no active row remains. */
    data object Trashed : OriginalRecord

    data class LocalFile(val path: String) : OriginalRecord

    data class LocalContent(val uri: String) : OriginalRecord

    /** Neither an active nor a trashed cloud row, and no local path. */
    data object Missing : OriginalRecord
}

/** What Photos' database says about an offload target's original and its copy in the cloud. */
internal data class CloudReading(
    val original: OriginalRecord,
    val copy: Presence,
    val library: LibraryReading,
)

/**
 * What is known about an offload target, read at the edge: the original and the cloud copy from
 * Photos' database, and the copy on the device from the export folder itself, since Photos may not
 * have indexed a fresh copy yet. A copy not yet uploaded only exists on the device.
 */
internal data class TargetObservation(
    val original: OriginalPresence,
    val copyInCloud: Presence,
    val copyOnDevice: Presence,
    val library: LibraryReading,
)

/**
 * A published copy, its file and the bytes it took; [note] is a remark such as an upload that did
 * not start.
 */
internal data class Export(
    val copy: PublishedCopy,
    val file: CopyFile,
    val progress: Progress,
    val note: String?,
    val origin: LocalOrigin = LocalOrigin.CloudOnly,
)

/** An export whose copy re-uploads under its own dedup [key]. */
internal data class Reupload(val export: Export, val key: String)

/**
 * Lifecycle of one offload target: an item's cloud original and its exported copy. [next] is the
 * only writer of a [State]; each state carries only the data that state has.
 */
// One transition table and the readers of its states.
@Suppress("TooManyFunctions")
internal object ItemStateMachine {
    sealed interface State {
        /** Waiting for a download slot; [progress] holds what an earlier attempt staged. */
        data class Pending(val progress: Progress, val retries: Int, val note: String?) : State

        data class Downloading(val progress: Progress, val retries: Int) : State

        data class Failed(val progress: Progress, val retries: Int, val reason: String) : State

        data class Saved(val export: Export) : State

        data class AwaitingUpload(val reupload: Reupload, val upload: UploadState) : State

        /** Photos shows the copy uploaded with no storage charged. */
        data class Confirmed(val reupload: Reupload) : State

        /**
         * The copy lacks part of the original's favourite, archive or albums ([missing]); Photos
         * was asked to apply it [attempts] times.
         */
        data class CarryingOver(
            val reupload: Reupload,
            val missing: LibraryState,
            val attempts: Int,
        ) : State

        /**
         * Photos' database showed both the original and the copy just now, the copy with all the
         * original had: only this may be trashed.
         */
        data class Cleared(val reupload: Reupload, val carried: Carried) : State

        /** Photos accepted the original's [row] for its trash; waiting to see it there. */
        data class Trashing(val reupload: Reupload, val row: OriginalRow) : State

        /**
         * Photos' database showed the original's [row] trashed; re-checked, as it can come back.
         */
        data class OriginalTrashed(val reupload: Reupload, val row: OriginalRow) : State

        /** The user deleted or trashed the original outside Morphe; nothing was trashed. */
        data class OriginalGone(val export: Export) : State

        /** The user deleted the copy; the original is kept and never trashed. */
        data class CopyDeleted(val export: Export) : State

        /** The user deleted both outside Morphe. */
        data class BothGone(val export: Export) : State

        /** The copy never showed [missing]; the original is kept and never trashed. */
        data class NotCarried(val export: Export, val missing: LibraryState) : State
    }

    /** Each [State] variant's name, for filters, counts and the saved queue. */
    enum class Kind {
        PENDING,
        ACTIVE,
        FAILED,
        PUBLISHED,
        VERIFYING,
        CONFIRMED,
        CARRYING,
        CLEARED,
        TRASHING,
        TRASHED,
        ORIGINAL_GONE,
        COPY_DELETED,
        BOTH_GONE,
        NOT_CARRIED,
    }

    sealed interface Event {
        data object Start : Event

        data class Progressed(val bytes: Long) : Event

        data class SizeKnown(val bytes: Long) : Event

        data class Downloaded(
            val copy: PublishedCopy,
            val file: CopyFile,
            val bytes: Long,
            val origin: LocalOrigin = LocalOrigin.CloudOnly,
        ) : Event

        data class Fail(val reason: String) : Event

        /** Back to pending after a stop, keeping [savedBytes] of the stage file. */
        data class Requeue(val savedBytes: Long) : Event

        data class WaitForConnection(val cause: String) : Event

        data class RetryAfter(val cause: String, val maxRetries: Int) : Event

        data object RetryFailed : Event

        data class AwaitReupload(val key: String) : Event

        data class UploadSeen(val upload: UploadState) : Event

        data object Verified : Event

        data class Observed(val observation: TargetObservation) : Event

        /** Photos is about to be asked to apply what the copy lacks, at most [limit] times. */
        data class CarryTried(val limit: Int) : Event

        data class TrashAccepted(val row: OriginalRow) : Event

        data object TrashRejected : Event

        /** The settle time passed without Photos showing the original trashed. */
        data object TrashUnconfirmed : Event

        /** The exported copy was moved back into the original item's local folder. */
        data class CopyMoved(val file: CopyFile.At) : Event

        data class Remark(val text: String) : Event
    }

    @JvmStatic
    fun pending(sizeBytes: Long): State = State.Pending(Progress.ofSize(sizeBytes), 0, null)

    /** The state after [event]; an event the state cannot take is an error. */
    @JvmStatic
    fun next(state: State, event: Event): State =
        when (event) {
            Event.Start -> start(state, event)
            is Event.Progressed -> withProgress(state, event) { it.copy(downloaded = event.bytes) }
            is Event.SizeKnown -> withProgress(state, event) { it.copy(expected = event.bytes) }
            is Event.Downloaded -> downloaded(state, event)
            is Event.Fail -> fail(state, event)
            is Event.Requeue ->
                requeue(state, event) {
                    State.Pending(it.progress.copy(downloaded = event.savedBytes), it.retries, null)
                }
            is Event.WaitForConnection ->
                requeue(state, event) {
                    State.Pending(it.progress, it.retries, "Waiting on connection: ${event.cause}")
                }
            is Event.RetryAfter ->
                requeue(state, event) {
                    val retries = it.retries + 1
                    State.Pending(
                        it.progress,
                        retries,
                        "Retry $retries/${event.maxRetries}: ${event.cause}",
                    )
                }
            Event.RetryFailed -> retryFailed(state, event)
            is Event.AwaitReupload -> awaitReupload(state, event)
            is Event.UploadSeen -> uploadSeen(state, event)
            Event.Verified -> verified(state, event)
            is Event.Observed -> observed(state, event)
            is Event.CarryTried -> carryTried(state, event)
            is Event.TrashAccepted -> trashAccepted(state, event)
            Event.TrashRejected -> trashRejected(state, event)
            Event.TrashUnconfirmed -> trashUnconfirmed(state, event)
            is Event.CopyMoved -> copyMoved(state, event)
            is Event.Remark -> remark(state, event)
        }

    @JvmStatic
    fun kind(state: State): Kind =
        when (state) {
            is State.Pending -> Kind.PENDING
            is State.Downloading -> Kind.ACTIVE
            is State.Failed -> Kind.FAILED
            is State.Saved -> Kind.PUBLISHED
            is State.AwaitingUpload -> Kind.VERIFYING
            is State.Confirmed -> Kind.CONFIRMED
            is State.CarryingOver -> Kind.CARRYING
            is State.Cleared -> Kind.CLEARED
            is State.Trashing -> Kind.TRASHING
            is State.OriginalTrashed -> Kind.TRASHED
            is State.OriginalGone -> Kind.ORIGINAL_GONE
            is State.CopyDeleted -> Kind.COPY_DELETED
            is State.BothGone -> Kind.BOTH_GONE
            is State.NotCarried -> Kind.NOT_CARRIED
        }

    /** The published copy, once there is one. */
    @JvmStatic
    fun exportOf(state: State): Export? =
        when (state) {
            is State.Pending,
            is State.Downloading,
            is State.Failed -> null
            is State.Saved -> state.export
            is State.AwaitingUpload -> state.reupload.export
            is State.Confirmed -> state.reupload.export
            is State.CarryingOver -> state.reupload.export
            is State.Cleared -> state.reupload.export
            is State.Trashing -> state.reupload.export
            is State.OriginalTrashed -> state.reupload.export
            is State.OriginalGone -> state.export
            is State.CopyDeleted -> state.export
            is State.BothGone -> state.export
            is State.NotCarried -> state.export
        }

    /** The copy's re-upload, from the upload request through the original's trash. */
    @JvmStatic
    fun reuploadOf(state: State): Reupload? =
        when (state) {
            is State.AwaitingUpload -> state.reupload
            is State.Confirmed -> state.reupload
            is State.CarryingOver -> state.reupload
            is State.Cleared -> state.reupload
            is State.Trashing -> state.reupload
            is State.OriginalTrashed -> state.reupload
            is State.Pending,
            is State.Downloading,
            is State.Failed,
            is State.Saved,
            is State.OriginalGone,
            is State.CopyDeleted,
            is State.BothGone,
            is State.NotCarried -> null
        }

    /** The cloud row that is the original, as far as the state knows. */
    @JvmStatic
    fun originalRowOf(state: State): OriginalRow =
        when (state) {
            is State.Trashing -> state.row
            is State.OriginalTrashed -> state.row
            is State.Pending,
            is State.Downloading,
            is State.Failed,
            is State.Saved,
            is State.AwaitingUpload,
            is State.Confirmed,
            is State.CarryingOver,
            is State.Cleared,
            is State.OriginalGone,
            is State.CopyDeleted,
            is State.BothGone,
            is State.NotCarried -> OriginalRow.ByDedupKey
        }

    @JvmStatic
    fun progressOf(state: State): Progress =
        when (state) {
            is State.Pending -> state.progress
            is State.Downloading -> state.progress
            is State.Failed -> state.progress
            is State.Saved,
            is State.AwaitingUpload,
            is State.Confirmed,
            is State.CarryingOver,
            is State.Cleared,
            is State.Trashing,
            is State.OriginalTrashed,
            is State.OriginalGone,
            is State.CopyDeleted,
            is State.BothGone,
            is State.NotCarried ->
                checkNotNull(exportOf(state)).progress // exported states have one
        }

    @JvmStatic
    fun retriesOf(state: State): Int =
        when (state) {
            is State.Pending -> state.retries
            is State.Downloading -> state.retries
            is State.Failed -> state.retries
            is State.Saved,
            is State.AwaitingUpload,
            is State.Confirmed,
            is State.CarryingOver,
            is State.Cleared,
            is State.Trashing,
            is State.OriginalTrashed,
            is State.OriginalGone,
            is State.CopyDeleted,
            is State.BothGone,
            is State.NotCarried -> 0
        }

    /** True once the file is in the export folder, whatever happens to its original afterwards. */
    @JvmStatic fun exported(state: State): Boolean = exportOf(state) != null

    private fun illegal(state: State, event: Event): Nothing =
        error("No transition from ${kind(state)} on $event")

    private fun start(state: State, event: Event): State =
        when (state) {
            is State.Pending -> State.Downloading(state.progress, state.retries)
            is State.Downloading,
            is State.Failed,
            is State.Saved,
            is State.AwaitingUpload,
            is State.Confirmed,
            is State.CarryingOver,
            is State.Cleared,
            is State.Trashing,
            is State.OriginalTrashed,
            is State.OriginalGone,
            is State.CopyDeleted,
            is State.BothGone,
            is State.NotCarried -> illegal(state, event)
        }

    private fun withProgress(state: State, event: Event, change: (Progress) -> Progress): State =
        when (state) {
            is State.Pending -> state.copy(progress = change(state.progress))
            is State.Downloading -> state.copy(progress = change(state.progress))
            is State.Failed,
            is State.Saved,
            is State.AwaitingUpload,
            is State.Confirmed,
            is State.CarryingOver,
            is State.Cleared,
            is State.Trashing,
            is State.OriginalTrashed,
            is State.OriginalGone,
            is State.CopyDeleted,
            is State.BothGone,
            is State.NotCarried -> illegal(state, event)
        }

    private fun downloaded(state: State, event: Event.Downloaded): State =
        when (state) {
            is State.Downloading -> saved(state.progress, event)
            is State.Pending,
            is State.Failed,
            is State.Saved,
            is State.AwaitingUpload,
            is State.Confirmed,
            is State.CarryingOver,
            is State.Cleared,
            is State.Trashing,
            is State.OriginalTrashed,
            is State.OriginalGone,
            is State.CopyDeleted,
            is State.BothGone,
            is State.NotCarried -> illegal(state, event)
        }

    private fun saved(progress: Progress, event: Event.Downloaded): State {
        val expected = progress.expected ?: event.bytes.takeIf { it > 0L }
        return State.Saved(
            Export(event.copy, event.file, Progress(event.bytes, expected), null, event.origin),
        )
    }

    private fun fail(state: State, event: Event.Fail): State =
        when (state) {
            is State.Downloading -> State.Failed(state.progress, state.retries, event.reason)
            is State.Pending,
            is State.Failed,
            is State.Saved,
            is State.AwaitingUpload,
            is State.Confirmed,
            is State.CarryingOver,
            is State.Cleared,
            is State.Trashing,
            is State.OriginalTrashed,
            is State.OriginalGone,
            is State.CopyDeleted,
            is State.BothGone,
            is State.NotCarried -> illegal(state, event)
        }

    private fun requeue(state: State, event: Event, pending: (State.Downloading) -> State): State =
        when (state) {
            is State.Downloading -> pending(state)
            is State.Pending,
            is State.Failed,
            is State.Saved,
            is State.AwaitingUpload,
            is State.Confirmed,
            is State.CarryingOver,
            is State.Cleared,
            is State.Trashing,
            is State.OriginalTrashed,
            is State.OriginalGone,
            is State.CopyDeleted,
            is State.BothGone,
            is State.NotCarried -> illegal(state, event)
        }

    private fun retryFailed(state: State, event: Event): State =
        when (state) {
            is State.Failed -> State.Pending(state.progress, 0, null)
            // The copy is uploaded already: only what it lacks is tried again, from the first try.
            is State.NotCarried -> {
                val key = (state.export.copy as? PublishedCopy.Original)?.reuploadKey
                if (key == null) {
                    illegal(state, event)
                } else {
                    State.CarryingOver(Reupload(state.export, key), state.missing, 0)
                }
            }
            is State.Pending,
            is State.Downloading,
            is State.Saved,
            is State.AwaitingUpload,
            is State.Confirmed,
            is State.CarryingOver,
            is State.Cleared,
            is State.Trashing,
            is State.OriginalTrashed,
            is State.OriginalGone,
            is State.CopyDeleted,
            is State.BothGone -> illegal(state, event)
        }

    private fun awaitReupload(state: State, event: Event.AwaitReupload): State =
        when (state) {
            is State.Saved ->
                State.AwaitingUpload(Reupload(state.export, event.key), UploadState.UNCHECKED)
            is State.Pending,
            is State.Downloading,
            is State.Failed,
            is State.AwaitingUpload,
            is State.Confirmed,
            is State.CarryingOver,
            is State.Cleared,
            is State.Trashing,
            is State.OriginalTrashed,
            is State.OriginalGone,
            is State.CopyDeleted,
            is State.BothGone,
            is State.NotCarried -> illegal(state, event)
        }

    // A check that started before another pass moved the item on is stale and changes nothing.
    private fun uploadSeen(state: State, event: Event.UploadSeen): State =
        when (state) {
            is State.AwaitingUpload -> state.copy(upload = event.upload)
            is State.Confirmed,
            is State.CarryingOver,
            is State.Cleared,
            is State.Trashing,
            is State.OriginalTrashed,
            is State.OriginalGone,
            is State.CopyDeleted,
            is State.BothGone,
            is State.NotCarried -> state
            is State.Pending,
            is State.Downloading,
            is State.Failed,
            is State.Saved -> illegal(state, event)
        }

    private fun verified(state: State, event: Event): State =
        when (state) {
            is State.AwaitingUpload -> State.Confirmed(state.reupload)
            is State.Pending,
            is State.Downloading,
            is State.Failed,
            is State.Saved,
            is State.Confirmed,
            is State.CarryingOver,
            is State.Cleared,
            is State.Trashing,
            is State.OriginalTrashed,
            is State.OriginalGone,
            is State.CopyDeleted,
            is State.BothGone,
            is State.NotCarried -> illegal(state, event)
        }

    // Before its upload is confirmed the copy may only be on the device; after, it must be in the
    // cloud, since that is what replaces the original.
    private fun observed(state: State, event: Event.Observed): State {
        val seen = event.observation
        val anywhere =
            when (seen.copyInCloud) {
                Presence.PRESENT -> Presence.PRESENT
                Presence.GONE -> seen.copyOnDevice
            }
        return when (state) {
            is State.AwaitingUpload ->
                settled(state.reupload.export, seen.original, anywhere, state)
            is State.Confirmed -> cleared(state.reupload, seen, 0)
            is State.CarryingOver -> cleared(state.reupload, seen, state.attempts)
            is State.Cleared -> cleared(state.reupload, seen, 0)
            is State.Trashing -> trashingSeen(state, seen)
            is State.OriginalTrashed -> trashedSeen(state, seen)
            is State.Pending,
            is State.Downloading,
            is State.Failed,
            is State.Saved,
            is State.OriginalGone,
            is State.CopyDeleted,
            is State.BothGone,
            is State.NotCarried -> illegal(state, event)
        }
    }

    // An original that left the library after Photos accepted it for the trash is the trash at
    // work; one still there is waited on until the settle time runs out.
    private fun trashingSeen(state: State.Trashing, seen: TargetObservation): State =
        when (seen.original) {
            OriginalPresence.PRESENT -> state
            OriginalPresence.TRASHED,
            OriginalPresence.GONE -> State.OriginalTrashed(state.reupload, state.row)
        }

    // An original back in the library was never trashed after all: it is cleared again, or kept
    // when its copy is gone.
    private fun trashedSeen(state: State.OriginalTrashed, seen: TargetObservation): State =
        when (seen.original) {
            OriginalPresence.PRESENT -> cleared(state.reupload, seen, 0)
            OriginalPresence.TRASHED,
            OriginalPresence.GONE -> state
        }

    // The only way to Cleared: the original and the copy present, and the copy showing all the
    // original's favourite, archive and albums.
    private fun cleared(reupload: Reupload, seen: TargetObservation, attempts: Int): State {
        val carried = Carried.ifCarried(seen.library)
        val bothPresent =
            if (carried != null) {
                State.Cleared(reupload, carried)
            } else {
                val missing = LibraryStates.missing(seen.library.original, seen.library.copy)
                State.CarryingOver(reupload, missing, attempts)
            }
        return settled(reupload.export, seen.original, seen.copyInCloud, bothPresent)
    }

    // Each try counts; past the limit the original is kept for good rather than trashed with its
    // favourite, archive or albums lost.
    private fun carryTried(state: State, event: Event.CarryTried): State =
        when (state) {
            is State.CarryingOver ->
                if (state.attempts < event.limit) {
                    state.copy(attempts = state.attempts + 1)
                } else {
                    State.NotCarried(state.reupload.export, state.missing)
                }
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
            is State.BothGone,
            is State.NotCarried -> illegal(state, event)
        }

    private fun settled(
        export: Export,
        original: OriginalPresence,
        copy: Presence,
        bothPresent: State,
    ): State =
        // The safety rule: only an original and a copy both present leave bothPresent reachable.
        when (original) {
            OriginalPresence.PRESENT ->
                when (copy) {
                    Presence.PRESENT -> bothPresent
                    Presence.GONE -> State.CopyDeleted(export)
                }
            OriginalPresence.TRASHED,
            OriginalPresence.GONE ->
                when (copy) {
                    Presence.PRESENT -> State.OriginalGone(export)
                    Presence.GONE -> State.BothGone(export)
                }
        }

    private fun trashAccepted(state: State, event: Event.TrashAccepted): State =
        when (state) {
            is State.Cleared -> State.Trashing(state.reupload, event.row)
            is State.Pending,
            is State.Downloading,
            is State.Failed,
            is State.Saved,
            is State.AwaitingUpload,
            is State.Confirmed,
            is State.CarryingOver,
            is State.Trashing,
            is State.OriginalTrashed,
            is State.OriginalGone,
            is State.CopyDeleted,
            is State.BothGone,
            is State.NotCarried -> illegal(state, event)
        }

    // Photos did not take the batch; the item is observed again before the next attempt.
    private fun trashRejected(state: State, event: Event): State =
        when (state) {
            is State.Cleared -> State.Confirmed(state.reupload)
            is State.Pending,
            is State.Downloading,
            is State.Failed,
            is State.Saved,
            is State.AwaitingUpload,
            is State.Confirmed,
            is State.CarryingOver,
            is State.Trashing,
            is State.OriginalTrashed,
            is State.OriginalGone,
            is State.CopyDeleted,
            is State.BothGone,
            is State.NotCarried -> illegal(state, event)
        }

    // Photos took the request but never showed it applied; observed again before another attempt.
    private fun trashUnconfirmed(state: State, event: Event): State =
        when (state) {
            is State.Trashing -> State.Confirmed(state.reupload)
            is State.Pending,
            is State.Downloading,
            is State.Failed,
            is State.Saved,
            is State.AwaitingUpload,
            is State.Confirmed,
            is State.CarryingOver,
            is State.Cleared,
            is State.OriginalTrashed,
            is State.OriginalGone,
            is State.CopyDeleted,
            is State.BothGone,
            is State.NotCarried -> illegal(state, event)
        }

    private fun copyMoved(state: State, event: Event.CopyMoved): State {
        val moved = { reupload: Reupload ->
            reupload.copy(export = reupload.export.copy(file = event.file))
        }
        return when (state) {
            is State.Confirmed -> State.Confirmed(moved(state.reupload))
            is State.Cleared -> state.copy(reupload = moved(state.reupload))
            is State.Trashing -> state.copy(reupload = moved(state.reupload))
            is State.Pending,
            is State.Downloading,
            is State.Failed,
            is State.Saved,
            is State.AwaitingUpload,
            is State.CarryingOver,
            is State.OriginalTrashed,
            is State.OriginalGone,
            is State.CopyDeleted,
            is State.BothGone,
            is State.NotCarried -> illegal(state, event)
        }
    }

    private fun remark(state: State, event: Event.Remark): State {
        val note = { export: Export -> export.copy(note = event.text) }
        val onReupload = { reupload: Reupload -> reupload.copy(export = note(reupload.export)) }
        return when (state) {
            is State.Saved -> State.Saved(note(state.export))
            is State.AwaitingUpload -> state.copy(reupload = onReupload(state.reupload))
            is State.Confirmed -> State.Confirmed(onReupload(state.reupload))
            is State.CarryingOver -> state.copy(reupload = onReupload(state.reupload))
            is State.Cleared -> state.copy(reupload = onReupload(state.reupload))
            is State.Trashing -> state.copy(reupload = onReupload(state.reupload))
            is State.OriginalTrashed -> state.copy(reupload = onReupload(state.reupload))
            is State.OriginalGone -> State.OriginalGone(note(state.export))
            is State.CopyDeleted -> State.CopyDeleted(note(state.export))
            is State.BothGone -> State.BothGone(note(state.export))
            is State.NotCarried -> state.copy(export = note(state.export))
            is State.Pending,
            is State.Downloading,
            is State.Failed -> illegal(state, event)
        }
    }
}
