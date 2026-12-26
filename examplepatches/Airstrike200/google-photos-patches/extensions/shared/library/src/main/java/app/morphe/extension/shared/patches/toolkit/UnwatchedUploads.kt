package app.morphe.extension.shared.patches.toolkit

import android.content.Context
import app.morphe.extension.shared.Logger

/** Uploads of a queue that is being replaced or cleared. */
internal object UnwatchedUploads {
    /** Takes back those of [keys] Photos has not finished; their copies stay on the phone. */
    fun drop(context: Context, account: StorageScanner.AccountInfo, keys: List<String>) {
        val states = BackupFolderEnforcer.uploadStates(account, keys)
        val open = SafeOffloadPolicy.uploadPlan(states, 0).withdraw
        if (open.isNotEmpty()) {
            Logger.printInfo { "Wi-Fi only: took back ${open.size} uploads of the old queue" }
            ManualBackup.cancel(context, account.accountId, open)
        }
    }
}
