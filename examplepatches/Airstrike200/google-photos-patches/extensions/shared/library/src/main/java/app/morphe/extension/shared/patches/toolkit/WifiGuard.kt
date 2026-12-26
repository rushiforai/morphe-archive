package app.morphe.extension.shared.patches.toolkit

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.SystemClock
import app.morphe.extension.shared.Logger
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Carries out "Wi-Fi only": knows what the phone is connected through, and takes the free-up's
 * uploads back from Photos when that is no longer Wi-Fi. It starts with the app, because Photos
 * goes on with uploads it was asked for after a restart.
 */
internal object WifiGuard {
    private const val FRESH_MS = 1_000L

    // Photos has to finish starting before it is asked for anything.
    private const val START_DELAY_MS = 5_000L

    // An upload asked for just as the connection changed shows up a moment later.
    private const val SECOND_LOOK_MS = 10_000L

    // Wi-Fi can come and go a few times while the phone connects.
    private const val SETTLE_MS = 3_000L

    private class Reading(val link: Link, val atMs: Long)

    @Volatile private var reading: Reading? = null
    private val started = AtomicBoolean()

    // One step at a time, and none of them waits: a later change must not queue behind a pause.
    private val worker by lazy {
        Executors.newSingleThreadScheduledExecutor { task ->
            Thread(task, "MorpheWifiGuard").apply { isDaemon = true }
        }
    }

    // When Photos has had its time to start; 0 until the guard did.
    @Volatile private var readyAtMs = 0L

    @SuppressLint("MissingPermission")
    @JvmStatic
    fun start(context: Context) {
        // Empty when the free-up is not part of this build.
        if (ToolkitBindings.getManualBackupSchedulerClass().isEmpty()) return
        val app = context.applicationContext ?: context
        // Photos runs a few helper processes; the queue and the uploads live in the main one.
        if (':' in Application.getProcessName()) return
        if (!started.compareAndSet(false, true)) return
        readyAtMs = SystemClock.elapsedRealtime() + START_DELAY_MS
        runCatching { connectivity(app)?.registerDefaultNetworkCallback(Watcher(app)) }
            .onFailure { Logger.printException({ "Could not watch the connection" }, it) }
    }

    /** What the phone is connected through now. */
    @JvmStatic
    fun link(context: Context): Link {
        val known = reading
        val now = SystemClock.elapsedRealtime()
        return if (known != null && now - known.atMs < FRESH_MS) {
            known.link
        } else {
            read(context).also { reading = Reading(it, now) }
        }
    }

    /** The switch was changed: hold or let go what is waiting, without a change of connection. */
    @JvmStatic
    fun settingChanged(context: Context) {
        val app = context.applicationContext
        later(0L) {
            // Whatever the old setting held is asked for again if the new one allows it.
            OffloadPrefs(app).setHeldForWifi(true)
            react(app)
        }
    }

    private fun later(delayMs: Long, step: () -> Unit) {
        worker.schedule(
            {
                runCatching(step)
                    .onFailure { Logger.printException({ "Wi-Fi only could not react" }, it) }
            },
            delayMs,
            TimeUnit.MILLISECONDS,
        )
    }

    // Each step looks at the connection again, so one that a later change overtook does nothing
    // wrong.
    private fun react(app: Context) {
        when (allowed(app)) {
            WifiOnly.Uploads.GO ->
                if (OffloadPrefs(app).heldForWifi()) later(SETTLE_MS) { letGo(app) }
            WifiOnly.Uploads.WAIT -> hold(app, takeBack = false)
            WifiOnly.Uploads.TAKE_BACK -> {
                hold(app, takeBack = true)
                later(SECOND_LOOK_MS) {
                    if (allowed(app) == WifiOnly.Uploads.TAKE_BACK) hold(app, takeBack = true)
                }
            }
        }
    }

    private fun allowed(app: Context): WifiOnly.Uploads =
        WifiOnly.uploads(OffloadPrefs(app).wifiOnly(), link(app))

    private fun hold(app: Context, takeBack: Boolean) {
        if (MediaExportEngine.getInstance(app).connectionHeld(takeBack)) {
            OffloadPrefs(app).setHeldForWifi(true)
        }
    }

    private fun letGo(app: Context) {
        val prefs = OffloadPrefs(app)
        if (prefs.heldForWifi() && allowed(app) == WifiOnly.Uploads.GO) {
            prefs.setHeldForWifi(false)
            MediaExportEngine.getInstance(app).connectionFree()
        }
    }

    private fun connectivity(context: Context): ConnectivityManager? =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    @SuppressLint("MissingPermission")
    private fun read(context: Context): Link =
        runCatching {
                val manager = connectivity(context)
                linkOf(manager, manager?.activeNetwork?.let(manager::getNetworkCapabilities))
            }
            .onFailure { Logger.printException({ "Could not read the connection" }, it) }
            // Not known to be Wi-Fi, so nothing is spent on it.
            .getOrDefault(Link.NONE)

    private fun linkOf(manager: ConnectivityManager?, active: NetworkCapabilities?): Link {
        val metered = active?.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) != true
        return WifiOnly.link(
            connected = active?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true,
            // A VPN also names what it runs over.
            mobile = active?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true,
            metered = metered && !(vpnOverWifi(active) && freeWifi(manager)),
        )
    }

    private fun vpnOverWifi(active: NetworkCapabilities?): Boolean =
        active?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true &&
            active.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)

    // Android calls a VPN metered unless its app says otherwise, whatever the Wi-Fi under it is.
    @Suppress("DEPRECATION") // The replacement reports changes only, and this asks about now.
    @SuppressLint("MissingPermission")
    private fun freeWifi(manager: ConnectivityManager?): Boolean =
        manager?.allNetworks.orEmpty().any { network ->
            val wifi = manager?.getNetworkCapabilities(network)
            wifi?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true &&
                !wifi.hasTransport(NetworkCapabilities.TRANSPORT_VPN) &&
                wifi.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
        }

    /** Follows the phone's default network, the one Photos and the downloads use. */
    private class Watcher(private val app: Context) : ConnectivityManager.NetworkCallback() {
        private var last: Link? = null

        override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) =
            seen(runCatching { linkOf(connectivity(app), capabilities) }.getOrDefault(Link.NONE))

        // Only when no other network took over.
        override fun onLost(network: Network) = seen(Link.NONE)

        private fun seen(link: Link) {
            reading = Reading(link, SystemClock.elapsedRealtime())
            if (link == last) return
            last = link
            later(maxOf(0L, readyAtMs - SystemClock.elapsedRealtime())) { react(app) }
        }
    }
}
