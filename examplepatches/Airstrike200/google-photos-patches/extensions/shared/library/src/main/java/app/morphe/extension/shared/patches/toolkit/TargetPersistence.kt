package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.patches.toolkit.ItemStateMachine.State

/** The saved queue's status field, which every build reads. */
internal enum class SavedStatus {
    PENDING,
    ACTIVE,
    FAILED,
    PUBLISHED,
}

/** What older builds make of an item, saved as their verifying and isTrashed flags. */
internal enum class OldBuildView(val verifying: Boolean, val trashed: Boolean) {
    PLAIN(false, false),
    VERIFYING(true, false),
    TRASHED(false, true);

    companion object {
        fun fromFlags(verifying: Boolean, trashed: Boolean): OldBuildView =
            when {
                trashed -> TRASHED
                verifying -> VERIFYING
                else -> PLAIN
            }
    }
}

/**
 * Where an exported item ended up when older builds cannot say: settled without a trash, which they
 * show as a plain saved copy; accepted for the trash, which they check again; or carrying its
 * favourite, archive and albums over to the copy, which they check again from the re-upload.
 */
internal sealed interface SavedOutcome {
    data object Trashing : SavedOutcome

    data object OriginalGone : SavedOutcome

    data object CopyDeleted : SavedOutcome

    data object BothGone : SavedOutcome

    data class Carrying(val missing: LibraryState, val attempts: Int) : SavedOutcome

    data class NotCarried(val missing: LibraryState) : SavedOutcome
}

/** An item's state as the saved queue holds it. */
internal data class SavedTarget(
    val status: SavedStatus,
    val view: OldBuildView,
    val outcome: SavedOutcome?,
    val progress: Progress,
    val retries: Int,
    val message: String?,
    val copy: PublishedCopy,
    val file: CopyFile,
    val row: OriginalRow,
    val origin: LocalOrigin = LocalOrigin.CloudOnly,
)

/** Maps a [State] to and from the saved queue's fields; the only place that does. */
internal object TargetPersistence {
    private const val UNKNOWN_FAILURE = "Unknown error"

    // Older builds saved every item with these copy flags; they mean something once exported.
    private val NOT_EXPORTED = PublishedCopy.Original(null)

    /** The saved fields for [state]; [message] is what the item shows, kept for older builds. */
    fun save(state: State, message: String?): SavedTarget =
        when (state) {
            is State.Pending -> unexported(SavedStatus.PENDING, state, message)
            is State.Downloading -> unexported(SavedStatus.ACTIVE, state, message)
            is State.Failed -> unexported(SavedStatus.FAILED, state, message)
            is State.Saved -> published(state.export, message, OldBuildView.PLAIN, null)
            is State.CarryingOver ->
                published(
                    state.reupload.export,
                    message,
                    OldBuildView.VERIFYING,
                    SavedOutcome.Carrying(state.missing, state.attempts),
                )
            is State.AwaitingUpload,
            is State.Confirmed,
            is State.Cleared ->
                published(
                    checkNotNull(ItemStateMachine.exportOf(state)),
                    message,
                    OldBuildView.VERIFYING,
                    null,
                )
            is State.Trashing ->
                published(
                    state.reupload.export,
                    message,
                    OldBuildView.VERIFYING,
                    SavedOutcome.Trashing,
                    state.row,
                )
            is State.OriginalTrashed ->
                published(state.reupload.export, message, OldBuildView.TRASHED, null, state.row)
            is State.OriginalGone ->
                published(state.export, message, OldBuildView.PLAIN, SavedOutcome.OriginalGone)
            is State.CopyDeleted ->
                published(state.export, message, OldBuildView.PLAIN, SavedOutcome.CopyDeleted)
            is State.BothGone ->
                published(state.export, message, OldBuildView.PLAIN, SavedOutcome.BothGone)
            is State.NotCarried ->
                published(
                    state.export,
                    message,
                    OldBuildView.PLAIN,
                    SavedOutcome.NotCarried(state.missing),
                )
        }

    /**
     * The state a saved item resumes in. An interrupted download restarts; an item that was waiting
     * on its re-upload checks again from the re-upload, so nothing is trashed on a check made
     * before the restart.
     */
    fun restore(saved: SavedTarget, originalKey: String): State =
        when (saved.status) {
            SavedStatus.PENDING,
            SavedStatus.ACTIVE -> State.Pending(saved.progress, saved.retries, saved.message)
            SavedStatus.FAILED ->
                State.Failed(saved.progress, saved.retries, saved.message ?: UNKNOWN_FAILURE)
            SavedStatus.PUBLISHED -> exported(saved, originalKey)
        }

    private fun unexported(status: SavedStatus, state: State, message: String?): SavedTarget =
        SavedTarget(
            status,
            OldBuildView.PLAIN,
            null,
            ItemStateMachine.progressOf(state),
            ItemStateMachine.retriesOf(state),
            message,
            NOT_EXPORTED,
            CopyFile.Unrecorded,
            OriginalRow.ByDedupKey,
        )

    private fun published(
        export: Export,
        message: String?,
        view: OldBuildView,
        outcome: SavedOutcome?,
        row: OriginalRow = OriginalRow.ByDedupKey,
    ): SavedTarget =
        SavedTarget(
            SavedStatus.PUBLISHED,
            view,
            outcome,
            export.progress,
            0,
            message,
            export.copy,
            export.file,
            row,
            export.origin,
        )

    private fun exported(saved: SavedTarget, originalKey: String): State {
        // The notes an item shows for its copy or its trash are read from its state, not saved.
        val note =
            saved.message?.takeUnless {
                it == ExportSessionLedger.Entry.UNTAGGED_NOTE ||
                    it == ExportSessionLedger.Entry.NOT_TRASHED_NOTE
            }
        val export = Export(saved.copy, saved.file, saved.progress, note, saved.origin)
        val reupload =
            (saved.copy as? PublishedCopy.Original)
                ?.reuploadKey
                ?.takeIf { it != originalKey }
                ?.let { Reupload(export, it) }
        // Safe Offload only trashes an original whose copy has a key of its own.
        return when {
            reupload == null -> State.Saved(export)
            saved.view == OldBuildView.TRASHED -> State.OriginalTrashed(reupload, saved.row)
            else -> resumed(saved, export, reupload)
        }
    }

    private fun resumed(saved: SavedTarget, export: Export, reupload: Reupload): State =
        when (saved.outcome) {
            SavedOutcome.Trashing -> State.Trashing(reupload, saved.row)
            SavedOutcome.OriginalGone -> State.OriginalGone(export)
            SavedOutcome.CopyDeleted -> State.CopyDeleted(export)
            SavedOutcome.BothGone -> State.BothGone(export)
            is SavedOutcome.Carrying ->
                State.CarryingOver(reupload, saved.outcome.missing, saved.outcome.attempts)
            is SavedOutcome.NotCarried -> State.NotCarried(export, saved.outcome.missing)
            null ->
                when (saved.view) {
                    OldBuildView.VERIFYING -> State.AwaitingUpload(reupload, UploadState.UNCHECKED)
                    OldBuildView.PLAIN,
                    OldBuildView.TRASHED -> State.Saved(export)
                }
        }
}
