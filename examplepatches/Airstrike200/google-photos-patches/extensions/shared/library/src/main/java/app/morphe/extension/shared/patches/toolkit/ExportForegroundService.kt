package app.morphe.extension.shared.patches.toolkit

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import app.morphe.extension.shared.Logger
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * The `dataSync` foreground service that runs an export or Safe Offload with no screen open, and
 * shows its progress, Pause, Resume and Cancel as a notification.
 */
class ExportForegroundService : Service() {
    private val coordinator = Executors.newSingleThreadExecutor { task ->
        Thread(task, "MorpheExportServiceCoordinator").apply { priority = Thread.NORM_PRIORITY - 1 }
    }
    private val exportActive = AtomicBoolean()

    // A start that came while an earlier run was still winding down.
    private val startAgain = AtomicBoolean()
    private var notifications: NotificationManager? = null

    override fun onCreate() {
        super.onCreate()
        notifications = getSystemService(NotificationManager::class.java)
        ensureChannel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val engine = MediaExportEngine.getInstance(this)
        when (QueueControls.fromAction(intent?.action)) {
            null -> {
                promoteForeground(progressNotification(engine.snapshot))
                startExportJob(engine)
            }
            QueueControl.PAUSE -> {
                engine.control(QueueControl.PAUSE)
                postPaused(engine.snapshot)
                stopIfIdle(removeNotification = false)
            }
            QueueControl.RESUME -> {
                // Started as a foreground service, so it must go to the foreground either way.
                promoteForeground(progressNotification(engine.snapshot))
                if (engine.control(QueueControl.RESUME)) {
                    startExportJob(engine)
                } else {
                    stopIfIdle(removeNotification = true)
                }
            }
            QueueControl.CANCEL -> {
                engine.control(QueueControl.CANCEL)
                runCatching { notifications?.cancel(NOTIFICATION_ID) }
                stopIfIdle(removeNotification = true)
            }
        }
        return START_NOT_STICKY
    }

    override fun onTimeout(startId: Int, fgsType: Int) {
        // Android 15's dataSync time limit: checkpoint and pause instead of being killed.
        val engine = MediaExportEngine.getInstance(this)
        engine.pauseSession("Paused after the system time limit. Tap Resume.")
        postPaused(engine.snapshot)
        stopForeground(STOP_FOREGROUND_DETACH)
        stopSelf()
    }

    override fun onDestroy() {
        super.onDestroy()
        coordinator.shutdownNow()
    }

    private fun startExportJob(engine: MediaExportEngine) {
        if (!exportActive.compareAndSet(false, true)) {
            startAgain.set(true)
            return
        }
        coordinator.execute {
            val listener =
                object : MediaExportEngine.EngineListener {
                    override fun onProgressUpdated(snapshot: ExportSessionLedger.SessionSnapshot) {
                        if (snapshot.state == ExportSessionLedger.SessionState.RUNNING) {
                            runCatching {
                                notifications?.notify(
                                    NOTIFICATION_ID,
                                    progressNotification(snapshot),
                                )
                            }
                        }
                    }

                    override fun onSessionFinished(snapshot: ExportSessionLedger.SessionSnapshot) =
                        Unit
                }
            val wakeLock =
                runCatching {
                        getSystemService(PowerManager::class.java)
                            .newWakeLock(
                                PowerManager.PARTIAL_WAKE_LOCK,
                                "Morphe:ToolkitExportWakeLock",
                            )
                            .apply { acquire() }
                    }
                    .getOrNull()
            val wifiLock =
                runCatching {
                        applicationContext
                            .getSystemService(WifiManager::class.java)
                            .createWifiLock(
                                WifiManager.WIFI_MODE_FULL_HIGH_PERF,
                                "Morphe:ToolkitExportWifiLock",
                            )
                            .apply { acquire() }
                    }
                    .getOrNull()
            try {
                engine.addListener(listener)
                postFinished(engine.executeBlocking())
            } finally {
                engine.removeListener(listener)
                wakeLock?.takeIf { it.isHeld }?.let { runCatching { it.release() } }
                wifiLock?.takeIf { it.isHeld }?.let { runCatching { it.release() } }
                exportActive.set(false)
                if (startAgain.getAndSet(false)) {
                    startExportJob(engine)
                } else {
                    stopIfIdle(
                        removeNotification =
                            engine.ledger.state == ExportSessionLedger.SessionState.CANCELLED
                    )
                }
            }
        }
    }

    private fun promoteForeground(notification: Notification) {
        runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(
                        NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
                    )
                } else {
                    startForeground(NOTIFICATION_ID, notification)
                }
            }
            .onFailure { Logger.printException({ "startForeground failed" }, it) }
    }

    private fun stopIfIdle(removeNotification: Boolean) {
        if (exportActive.get()) {
            return
        }
        runCatching {
            stopForeground(
                if (removeNotification) STOP_FOREGROUND_REMOVE else STOP_FOREGROUND_DETACH
            )
        }
        stopSelf()
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return
        }
        runCatching {
            val channel =
                NotificationChannel(CHANNEL_ID, "Media Export", NotificationManager.IMPORTANCE_LOW)
                    .apply {
                        description = "Shows progress when exporting photos and videos"
                        enableVibration(false)
                        setSound(null, null)
                    }
            notifications?.createNotificationChannel(channel)
        }
    }

    private fun builder(text: NotificationText, icon: Int): Notification.Builder {
        val builder =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Notification.Builder(this, CHANNEL_ID)
            } else {
                @Suppress("DEPRECATION") Notification.Builder(this)
            }
        builder
            .setContentTitle(text.title)
            .setContentText(text.summary)
            .setStyle(Notification.BigTextStyle().bigText(text.expanded))
            .setSmallIcon(icon)
            .setOnlyAlertOnce(true)
        openAppIntent()?.let(builder::setContentIntent)
        return builder
    }

    private fun progressNotification(snap: ExportSessionLedger.SessionSnapshot): Notification {
        val progress =
            minOf(
                PROGRESS_MAX.toLong(),
                snap.downloadedBytes * PROGRESS_MAX / maxOf(1L, snap.totalEstimatedBytes),
            )
        return builder(ExportText.notification(snap), android.R.drawable.stat_sys_download)
            .setOngoing(true)
            .setProgress(PROGRESS_MAX, progress.toInt(), false)
            .withControls(snap)
            .build()
    }

    private fun postPaused(snap: ExportSessionLedger.SessionSnapshot) {
        runCatching {
            val notification =
                builder(ExportText.notification(snap), android.R.drawable.stat_sys_download_done)
                    .setOngoing(false)
                    .withControls(snap)
                    .build()
            notifications?.notify(NOTIFICATION_ID, notification)
        }
    }

    // The queue page's controls, in its order: Pause, Resume, Cancel.
    private fun Notification.Builder.withControls(
        snap: ExportSessionLedger.SessionSnapshot
    ): Notification.Builder {
        val offered = QueueControls.available(snap)
        QueueControl.entries.filter { it in offered }.forEach { addAction(action(it)) }
        return this
    }

    private fun postFinished(snap: ExportSessionLedger.SessionSnapshot) {
        when (snap.state) {
            ExportSessionLedger.SessionState.CANCELLED ->
                runCatching { notifications?.cancel(NOTIFICATION_ID) }
            ExportSessionLedger.SessionState.PAUSED -> postPaused(snap)
            // Replaced by a newer run, which posts its own.
            ExportSessionLedger.SessionState.RUNNING -> Unit
            else ->
                runCatching {
                    val notification =
                        builder(
                                ExportText.finishedNotification(snap),
                                android.R.drawable.stat_sys_download_done,
                            )
                            .setOngoing(false)
                            .setProgress(0, 0, false)
                            .build()
                    notifications?.notify(NOTIFICATION_ID, notification)
                }
        }
    }

    private fun openAppIntent(prompt: QueuePrompt = QueuePrompt.NONE): PendingIntent? =
        runCatching {
                packageManager.getLaunchIntentForPackage(packageName)?.let { open ->
                    open.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    open.putExtra("morphe_action", "open_queue")
                    open.putExtra(QueuePrompt.EXTRA, prompt.name)
                    PendingIntent.getActivity(this, prompt.ordinal, open, PENDING_FLAGS)
                }
            }
            .getOrNull()

    private fun action(control: QueueControl): Notification.Action {
        val intent =
            Intent(this, ExportForegroundService::class.java)
                .setAction(QueueControls.action(control))
        // Resume restarts the export, so it must be allowed to start the service in the
        // foreground; Cancel opens the queue, which asks before cancelling.
        val pending =
            when (control) {
                QueueControl.PAUSE ->
                    PendingIntent.getService(this, control.ordinal, intent, PENDING_FLAGS)
                QueueControl.RESUME ->
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        PendingIntent.getForegroundService(
                            this,
                            control.ordinal,
                            intent,
                            PENDING_FLAGS,
                        )
                    } else {
                        PendingIntent.getService(this, control.ordinal, intent, PENDING_FLAGS)
                    }
                QueueControl.CANCEL -> openAppIntent(QueuePrompt.CONFIRM_CANCEL)
            }
        val (icon, title) =
            when (control) {
                QueueControl.PAUSE -> android.R.drawable.ic_media_pause to "Pause"
                QueueControl.RESUME -> android.R.drawable.ic_media_play to "Resume"
                QueueControl.CANCEL -> android.R.drawable.ic_menu_close_clear_cancel to "Cancel"
            }
        return Notification.Action.Builder(icon, title, pending).build()
    }

    companion object {
        private const val ACTION_START = "app.morphe.toolkit.ACTION_START_EXPORT"
        private const val NOTIFICATION_ID = 0x4D5058
        private const val CHANNEL_ID = "morphe_export"
        private const val PROGRESS_MAX = 1000
        private const val PENDING_FLAGS =
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

        @JvmStatic
        fun startExport(context: Context?) {
            context?.applicationContext?.let { dispatch(it, ACTION_START) }
        }

        /**
         * Applies [control] in the service. Only Resume starts work, so only it starts the service
         * in the foreground; Pause and Cancel come from the app's own screens.
         */
        internal fun control(context: Context?, control: QueueControl) {
            val app = context?.applicationContext ?: return
            val start =
                when (control) {
                    QueueControl.RESUME -> ServiceStart.FOREGROUND
                    QueueControl.PAUSE,
                    QueueControl.CANCEL -> ServiceStart.BACKGROUND
                }
            dispatch(app, QueueControls.action(control), start)
        }

        private fun dispatch(
            app: Context,
            action: String,
            start: ServiceStart = ServiceStart.FOREGROUND,
        ) {
            val intent = Intent(app, ExportForegroundService::class.java).setAction(action)
            runCatching {
                    when (start) {
                        ServiceStart.FOREGROUND ->
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                app.startForegroundService(intent)
                            } else {
                                app.startService(intent)
                            }
                        ServiceStart.BACKGROUND -> app.startService(intent)
                    }
                }
                .onFailure {
                    Logger.printException({ "Could not start the export service: $action" }, it)
                }
        }
    }
}

/** How the service is started: work that runs must start in the foreground. */
private enum class ServiceStart {
    FOREGROUND,
    BACKGROUND,
}
