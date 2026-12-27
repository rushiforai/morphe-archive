package com.turboready.service

import com.turboready.core.Labels
import com.turboready.share.StatePublisher
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.bluetooth.BluetoothAdapter
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.turboready.R
import com.turboready.core.ConnStatus
import com.turboready.core.CooldownState
import com.turboready.core.EngineEvent
import com.turboready.core.LiveState
import com.turboready.data.DiagLog
import com.turboready.data.Prefs
import com.turboready.engine.TurboEngine
import com.turboready.engine.UiVisibility
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import com.turboready.overlay.OverlayController
import com.turboready.ui.MainActivity
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date
import kotlin.math.roundToInt

/** Foreground služba: drží TurboEngine, bublinu a trvalú notifikáciu. */
class MonitorService : Service() {

    companion object {
        private const val CHANNEL = "turboready_status"
        private const val NID = 42
        const val ACTION_STOP = "com.turboready.STOP"
        const val ACTION_SHOW = "com.turboready.SHOW"
        const val ACTION_HIDE = "com.turboready.HIDE"

        private val _running = MutableStateFlow(false)
        val running: StateFlow<Boolean> = _running

        /**
         * Plain startService() when allowed (app in foreground) – no 5-second startForeground() deadline,
         * which a busy head unit at boot could miss. Falls back to startForegroundService() from background.
         */
        fun start(ctx: Context) {
            val i = Intent(ctx, MonitorService::class.java)
            try {
                ctx.startService(i)
            } catch (e: IllegalStateException) {
                ContextCompat.startForegroundService(ctx, i)
            }
        }

        fun stop(ctx: Context) {
            ctx.stopService(Intent(ctx, MonitorService::class.java))
        }

        fun send(ctx: Context, action: String) {
            if (_running.value) ctx.startService(Intent(ctx, MonitorService::class.java).setAction(action))
        }
    }

    private val scope = MainScope()
    private lateinit var overlay: OverlayController
    private var wakeLock: PowerManager.WakeLock? = null
    private var lastNotif = ""
    private var hiddenUntil = 0L

    private val btReceiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) {
            if (i.getIntExtra(BluetoothAdapter.EXTRA_STATE, -1) == BluetoothAdapter.STATE_ON) {
                DiagLog.i("BT", "Bluetooth on – reconnecting")
                TurboEngine.reconnect()
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
        startInForeground(buildNotification(LiveState()))
        _running.value = true
        TurboEngine.start(this)
        overlay = OverlayController(this) { until ->
            hiddenUntil = until
            updateNotification(TurboEngine.state.value, force = true)
        }
        scope.launch { Prefs.flow.collect { overlay.applySettings(it) } }
        // live state for the YT Music patch (broadcast + ContentProvider)
        StatePublisher.start(this, scope, TurboEngine.state)
        scope.launch {
            combine(UiVisibility.dashboardVisible, Prefs.flow.map { it.hideBadgeOnDashboard }) { vis, hide -> vis && hide }
                .distinctUntilChanged()
                .collect { overlay.setSuppressed(it) }
        }
        scope.launch {
            TurboEngine.state.collect { st ->
                overlay.render(st)
                updateNotification(st)
                updateWakeLock(st)
            }
        }
        scope.launch {
            TurboEngine.events.collect {
                if (it is EngineEvent.CooldownFinished) {
                    overlay.onCooldownFinished()
                    Alerts.play(this@MonitorService, Prefs.current)
                }
            }
        }
        ContextCompat.registerReceiver(
            this, btReceiver, IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED), ContextCompat.RECEIVER_NOT_EXPORTED,
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                Prefs.update { it.copy(serviceEnabled = false) }
                stopSelf()
            }
            ACTION_SHOW -> overlay.unhide()
            ACTION_HIDE -> overlay.hideFor(OverlayController.HIDE_MS)
        }
        return START_STICKY
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        overlay.onScreenChanged()
    }

    override fun onDestroy() {
        scope.cancel()
        StatePublisher.stop(this)
        overlay.destroy()
        TurboEngine.stop()
        runCatching { unregisterReceiver(btReceiver) }
        wakeLock?.let { if (it.isHeld) it.release() }
        _running.value = false
        super.onDestroy()
    }

    // ------------------------------------------------------------ foreground

    private fun startInForeground(n: Notification) {
        val type = when {
            Build.VERSION.SDK_INT >= 34 ->
                if (TurboEngine.hasBtPermission(this)) ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE
                else ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            Build.VERSION.SDK_INT >= 29 -> ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE
            else -> 0
        }
        try {
            ServiceCompat.startForeground(this, NID, n, type)
        } catch (e: Exception) {
            DiagLog.i("SERVICE", "startForeground($type) failed: ${e.message}")
            val fallback = if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0
            ServiceCompat.startForeground(this, NID, n, fallback)
        }
    }

    private fun createChannel() {
        val nm = getSystemService(NotificationManager::class.java)
        val ch = NotificationChannel(CHANNEL, "Engine status", NotificationManager.IMPORTANCE_LOW).apply {
            description = "Persistent TurboReady status"
            setShowBadge(false)
        }
        nm.createNotificationChannel(ch)
    }

    private fun text(st: LiveState): String {
        val cd = st.cooldown
        val t = st.displayTemp
        val main = when {
            cd is CooldownState.Running -> "Turbo cooling: ${cd.remainingSec} s"
            cd is CooldownState.Done -> Labels.done(Prefs.current.lang)
            t != null -> "${st.source?.short ?: ""} ${t.roundToInt()} °C · ${Labels.level(st.level, Prefs.current.lang)}"
            else -> st.statusText
        }
        val hid = if (hiddenUntil > 0) " · bubble hidden until ${DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(hiddenUntil))}" else ""
        return main + hid
    }

    private fun pi(action: String, req: Int) = PendingIntent.getService(
        this, req, Intent(this, MonitorService::class.java).setAction(action),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private fun buildNotification(st: LiveState): Notification {
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
        )
        val sub = if (st.status == ConnStatus.CONNECTED || st.status == ConnStatus.DEMO) st.statusText else null
        return NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_turbo)
            .setContentTitle("TurboReady")
            .setContentText(text(st))
            .setSubText(sub)
            .setOngoing(true)
            .setColor(0xFFE1251B.toInt())
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setContentIntent(open)
            .addAction(0, if (hiddenUntil > 0) "Show bubble" else "Hide 10 min",
                if (hiddenUntil > 0) pi(ACTION_SHOW, 1) else pi(ACTION_HIDE, 2))
            .addAction(0, "Stop", pi(ACTION_STOP, 3))
            .build()
    }

    private fun updateNotification(st: LiveState, force: Boolean = false) {
        val key = text(st) + st.status
        if (!force && key == lastNotif) return
        lastNotif = key
        runCatching { getSystemService(NotificationManager::class.java).notify(NID, buildNotification(st)) }
    }

    private fun updateWakeLock(st: LiveState) {
        val want = st.status == ConnStatus.CONNECTED
        val wl = wakeLock ?: (getSystemService(Context.POWER_SERVICE) as PowerManager)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "TurboReady:obd").also {
                it.setReferenceCounted(false); wakeLock = it
            }
        if (want && !wl.isHeld) wl.acquire(6 * 60 * 60 * 1000L)
        if (!want && wl.isHeld) wl.release()
    }
}
