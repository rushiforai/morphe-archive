package app.morphe.extension.shared.patches.toolkit

/** Where Photos is with re-uploading one stamped copy, as read from its upload tables. */
enum class UploadState {
    UNCHECKED,
    NOT_QUEUED,
    REQUESTED,
    QUEUED,
    FAILED,
    UPLOADED;

    companion object {
        private const val BACKUP_ITEM_FINISHED = 1
        private const val BACKUP_ITEM_FAILED = 3

        /** Maps a backup_item_status.state value; every other value is a pending upload. */
        @JvmStatic
        fun ofBackupItemState(state: Int): UploadState =
            when (state) {
                BACKUP_ITEM_FINISHED -> UPLOADED
                BACKUP_ITEM_FAILED -> FAILED
                else -> QUEUED
            }
    }
}
