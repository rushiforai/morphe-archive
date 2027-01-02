package tw.pamogug.manager.update

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tw.pamogug.manager.MainActivity
import tw.pamogug.manager.R
import tw.pamogug.manager.graph

/** Says that Maps still has the patches of an earlier version of this app. Without the right to notify nothing is shown. */
object PatchAgainNotification {
    const val CHANNEL = "updates"
    const val ID = 42

    fun show(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL, context.getString(R.string.outdated_channel), NotificationManager.IMPORTANCE_DEFAULT))
        val text = context.getString(R.string.outdated_text)
        val app = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        manager.notify(
            ID,
            Notification.Builder(context, CHANNEL).setSmallIcon(R.drawable.ic_patch).setContentTitle(context.getString(R.string.outdated_notification))
                .setContentText(text).setStyle(Notification.BigTextStyle().bigText(text)).setAutoCancel(true)
                .setContentIntent(PendingIntent.getActivity(context, ID, app, PendingIntent.FLAG_IMMUTABLE))
                .build(),
        )
    }

    /** The app itself says it where it is open. */
    fun hide(context: Context) = context.getSystemService(NotificationManager::class.java).cancel(ID)
}

/** Runs in the new version as soon as it has been installed over an earlier one, also if nobody opens it. */
class UpdatedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val graph = context.graph
        val pending = goAsync()
        graph.scope.launch {
            try {
                if (withContext(Dispatchers.IO) { graph.patchedWithOthers() }) PatchAgainNotification.show(context)
            } finally {
                pending.finish()
            }
        }
    }
}
