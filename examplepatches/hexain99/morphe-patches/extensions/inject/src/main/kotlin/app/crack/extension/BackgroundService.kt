package app.crack.extension

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import com.facebook.react.ReactApplication
import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.ReactContext
import com.facebook.react.jstasks.HeadlessJsTaskConfig
import com.facebook.react.jstasks.HeadlessJsTaskContext

/**
 * Keeps the app running while a script's task does, also after the user leaves the app.
 *
 * Android freezes an app's process soon after it leaves the foreground, which cuts off the requests
 * a script waits on, such as a model call. While any task holds it, this foreground service keeps
 * the process running and the CPU awake, and Android shows its notification, with one more for
 * each other task that says what it is doing. It also runs the
 * headless JS task `PalaceKeepRunning`, which Palace registers: React Native pauses
 * JavaScript timers when the app leaves the foreground unless a headless task runs. [BackgroundFrames]
 * runs them where Android sends the app no frames. A script holds it with
 * `holdBackground(id, title)`, which answers whether Android let the service start,
 * says what it is doing and which page a tap opens with `setBackgroundProgress` and `setBackgroundLink`,
 * and lets go with `releaseBackground(id)`. Android lets an app start it only while the
 * app is in the foreground, so a task holds it when it starts.
 *
 * The patch declares the service with the `dataSync` type. From Android 15 on, Android allows
 * such a service six hours a day; after that it stops, and a task still going is frozen as before.
 */
class BackgroundService : Service() {
    private var wakeLock: PowerManager.WakeLock? = null
    private var lastStartId = 0

    /** When the notification last changed, and whether a change waits to show. Guarded by [lock]. */
    private var shownAt = 0L
    private var showPending = false

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        synchronized(lock) {
            starting = false
            lastStartId = startId
            // Android requires the foreground even when every task let go before the service started.
            try {
                val notification = notification(lead(), NOTIFICATION_ID)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
                } else {
                    startForeground(NOTIFICATION_ID, notification)
                }
            } catch (e: RuntimeException) {
                Log.e(TAG, "Cannot keep the app running", e)
                stopSelf(startId)
                return START_NOT_STICKY
            }
            running = this
            // When the process dies, Android removes only the service's own notification, not the other tasks'.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
                for (left in manager.activeNotifications) {
                    if (left.id != NOTIFICATION_ID && left.notification.channelId == CHANNEL) manager.cancel(left.id)
                }
            }
            val power = getSystemService(POWER_SERVICE) as PowerManager
            wakeLock = power.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "CrackInject:background").apply {
                setReferenceCounted(false)
                acquire(WAKE_LOCK_TIMEOUT_MS)
            }
            if (tasks.isEmpty()) finish() else show()
        }
        // An app that Android killed has no tasks left to run.
        return START_NOT_STICKY
    }

    /** Called by Android 15 and later when the day's time for the service is up. */
    override fun onTimeout(startId: Int, fgsType: Int) {
        Log.w(TAG, "Android stopped keeping the app running: the day's time is up")
        synchronized(lock) { finish() }
    }

    override fun onDestroy() {
        synchronized(lock) {
            if (running === this) running = null
            releaseWakeLock()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    /** Leaves the foreground and stops, unless a newer start is on its way. Called with [lock] held. */
    private fun finish() {
        if (running === this) running = null
        for (task in tasks.values) {
            if (task.posted) cancel(task)
        }
        releaseWakeLock()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelfResult(lastStartId)
    }

    private fun releaseWakeLock() {
        val held = wakeLock ?: return
        if (held.isHeld) held.release()
        wakeLock = null
    }

    /**
     * Shows the tasks holding the service now: the lead task in the service's own notification, and
     * every other task that says what it is doing in a notification of its own. A task that says
     * nothing, such as a model call a task makes, shows only while it leads. Called with [lock]
     * held. Crack's manifest asks for POST_NOTIFICATIONS; without it Android still runs the service
     * and only hides its notifications.
     */
    @SuppressLint("NotificationPermission")
    private fun show() {
        if (showPending) return
        val wait = shownAt + UPDATE_INTERVAL_MS - SystemClock.elapsedRealtime()
        if (wait > 0) {
            // The change shows once the interval is up, with whatever changed in between.
            showPending = true
            main.postDelayed({
                synchronized(lock) {
                    showPending = false
                    if (running === this) show()
                }
            }, wait)
            return
        }
        shownAt = SystemClock.elapsedRealtime()
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val lead = lead()
        manager.notify(NOTIFICATION_ID, notification(lead, NOTIFICATION_ID))
        for (task in tasks.values) {
            val apart = task !== lead && task.text != null
            if (apart) {
                manager.notify(task.notificationId, notification(task, task.notificationId))
            } else if (task.posted) {
                manager.cancel(task.notificationId)
            }
            task.posted = apart
        }
    }

    /** Removes a task's own notification. Called with [lock] held. */
    private fun cancel(task: Task) {
        task.posted = false
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).cancel(task.notificationId)
    }

    /**
     * Shows a task: its title, what it is doing, a bar when it counts its steps, and a tap opens its
     * page, which Crack opens as it opens a link to it. Called with [lock] held.
     */
    private fun notification(task: Task, id: Int): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(NotificationChannel(CHANNEL, "백그라운드 작업", NotificationManager.IMPORTANCE_LOW))
            Notification.Builder(this, CHANNEL)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this).setPriority(Notification.PRIORITY_LOW)
        }
        builder.setSmallIcon(android.R.drawable.stat_notify_sync)
            .setContentTitle(task.title)
            .setContentText(task.text ?: "앱을 나가도 계속 진행됩니다")
            .setOngoing(true)
            .setOnlyAlertOnce(true)
        if (task.total > 0) builder.setProgress(task.total, minOf(task.done, task.total), false)
        openIntent(task.link)?.let { open ->
            builder.setContentIntent(PendingIntent.getActivity(this, id, open, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
        }
        return builder.build()
    }

    /** What a tap opens: the link in Crack's own activity that takes such links, or else the app as the user left it. */
    private fun openIntent(link: String?): Intent? {
        if (link != null) {
            val view = Intent(Intent.ACTION_VIEW, Uri.parse(link)).setPackage(packageName).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (view.resolveActivity(packageManager) != null) return view
        }
        return packageManager.getLaunchIntentForPackage(packageName)
    }

    /** What a task holding the service shows. Guarded by [lock]. */
    private class Task(val title: String) {
        /** The ID of the task's own notification, while it is not the one the service shows. */
        val notificationId = nextNotificationId++

        /** Whether the task's own notification is posted. */
        var posted = false

        /** What the task is doing now, or null. */
        var text: String? = null

        /** How far it is, when it counts its steps: [done] of [total], or 0 of 0. */
        var done = 0
        var total = 0

        /** The page a tap on the notification opens, or null for the app as the user left it. */
        var link: String? = null
    }

    internal companion object {
        private const val TAG = "CrackInject"
        private const val CHANNEL = "crack_inject_background"
        private const val NOTIFICATION_ID = 0x7a1ace

        /** A wake lock that is never released by mistake still ends. */
        private const val WAKE_LOCK_TIMEOUT_MS = 6 * 60 * 60 * 1000L

        /** Android drops a notification's updates beyond a few a second, which could lose the last one. */
        private const val UPDATE_INTERVAL_MS = 1000L

        private const val HEADLESS_TASK = "PalaceKeepRunning"

        /** Guards the tasks and the service's state, in the companion and in the service itself. */
        private val lock = Any()

        /** The ID the next task's own notification takes. Guarded by [lock]. */
        private var nextNotificationId = NOTIFICATION_ID + 1

        /** What the service shows once every task let go, until it stops. */
        private val FINISHING = Task("작업 마무리 중")

        /** The tasks holding the service, by ID. Guarded by [lock]. */
        private val tasks = LinkedHashMap<String, Task>()

        /** The service while it is in the foreground. Guarded by [lock]. */
        private var running: BackgroundService? = null

        /** Whether the service was asked to start and has not run its start command yet. Guarded by [lock]. */
        private var starting = false

        private val main = Handler(Looper.getMainLooper())

        /** The running headless task and the context it runs in. Touched only on the main thread. */
        private var headless: HeadlessJsTaskContext? = null
        private var headlessTask = 0

        fun hold(id: String, title: String): Boolean = synchronized(lock) {
            val replaced = tasks.put(id, Task(title))
            syncHeadlessTask()
            running?.let {
                if (replaced != null && replaced.posted) it.cancel(replaced)
                it.show()
                return true
            }
            if (starting) return true
            val context = ScriptLoader.context
            val intent = Intent(context, BackgroundService::class.java)
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent) else context.startService(intent)
            } catch (e: RuntimeException) {
                // Android refuses while the app is in the background (ForegroundServiceStartNotAllowedException).
                Log.w(TAG, "Cannot keep the app running for $id", e)
                tasks.remove(id)
                return false
            }
            starting = true
            true
        }

        /** What a task is doing now, and how far it is when it counts its steps: [done] of [total], or 0 of 0. */
        fun setProgress(id: String, text: String, done: Int, total: Int): Unit = synchronized(lock) {
            val task = tasks[id] ?: return
            task.text = text
            task.done = done
            task.total = total
            running?.show()
        }

        /** The page a tap on a task's notification opens. */
        fun setLink(id: String, link: String): Unit = synchronized(lock) {
            val task = tasks[id] ?: return
            task.link = link
            running?.show()
        }

        /** The task the service's own notification shows: the oldest that says what it is doing, or else the oldest. Called with [lock] held. */
        private fun lead(): Task {
            var oldest: Task? = null
            for (task in tasks.values) {
                if (task.text != null) return task
                if (oldest == null) oldest = task
            }
            return oldest ?: FINISHING
        }

        fun release(id: String): Unit = synchronized(lock) {
            val task = tasks.remove(id) ?: return
            syncHeadlessTask()
            val service = running ?: return
            if (task.posted) service.cancel(task)
            if (tasks.isEmpty()) service.finish() else service.show()
        }

        /**
         * Whether Android exempts the app from battery optimization. Without the exemption, Doze and the
         * phone maker's own battery savers may still stop the app while the service runs.
         */
        fun ignoresBatteryOptimizations(): Boolean {
            val context = ScriptLoader.context
            val power = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            return power.isIgnoringBatteryOptimizations(context.packageName)
        }

        /**
         * Opens Android's dialog that asks the user to exempt the app, which needs the permission
         * REQUEST_IGNORE_BATTERY_OPTIMIZATIONS the patch declares. A phone without that dialog gets the
         * list of exempt apps, and one without either the app's own settings.
         */
        @SuppressLint("BatteryLife")
        fun requestIgnoreBatteryOptimizations() {
            val context = ScriptLoader.context
            val app = Uri.parse("package:${context.packageName}")
            val intents = arrayOf(
                Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, app),
                Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, app),
            )
            for ((i, intent) in intents.withIndex()) {
                try {
                    context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    return
                } catch (e: ActivityNotFoundException) {
                    if (i == intents.lastIndex) throw e
                }
            }
        }

        /** Runs the headless task while any task holds the service, on the main thread as React Native requires. */
        private fun syncHeadlessTask() {
            main.post {
                val wanted = synchronized(lock) { tasks.isNotEmpty() }
                val current = headless
                if (wanted == (current != null)) return@post
                try {
                    if (current == null) {
                        val context = HeadlessJsTaskContext.getInstance(reactContext())
                        headlessTask = context.startTask(HeadlessJsTaskConfig(HEADLESS_TASK, Arguments.createMap(), 0, true))
                        headless = context
                        BackgroundFrames.keepRunning(true)
                    } else {
                        headless = null
                        BackgroundFrames.keepRunning(false)
                        current.finishTask(headlessTask)
                    }
                } catch (t: Throwable) {
                    Log.w(TAG, "Cannot keep JavaScript timers running", t)
                }
            }
        }

        /** The React context the app runs in now, from its React host. */
        private fun reactContext(): ReactContext =
            (ScriptLoader.context as ReactApplication).reactHost?.currentReactContext ?: throw IllegalStateException("React has not started")
    }
}
