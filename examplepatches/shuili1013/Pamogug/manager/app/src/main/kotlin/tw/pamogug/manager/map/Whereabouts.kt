package tw.pamogug.manager.map

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.location.LocationRequest
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import tw.pamogug.manager.report.Fix
import tw.pamogug.manager.ui.openAppInfo

/** Where the phone is, only between [start] and [stop]. Nothing of it is kept or sent. */
class Whereabouts(private val context: Context) {
    private val manager = context.getSystemService(LocationManager::class.java)
    var fix by mutableStateOf<Fix?>(null)
        private set
    /** Whether the user lets this app know, and whether the phone finds out at all. */
    var allowed by mutableStateOf(asked())
        private set
    var on by mutableStateOf(manager.isLocationEnabled)
        private set
    private val listener = object : LocationListener {
        override fun onLocationChanged(at: Location) { fix = Fix(at.latitude, at.longitude, at.accuracy.roundToInt()) }
        override fun onProviderEnabled(provider: String) { on = manager.isLocationEnabled }
        override fun onProviderDisabled(provider: String) { on = manager.isLocationEnabled }
    }

    private fun asked() = PERMISSIONS.any { context.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }

    @SuppressLint("MissingPermission") // asked by [allowed]
    fun start() {
        stop()
        allowed = asked()
        on = manager.isLocationEnabled
        if (!allowed) return
        val provider = listOf(LocationManager.FUSED_PROVIDER, LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER).firstOrNull { it in manager.allProviders } ?: return
        val request = LocationRequest.Builder(1000).setQuality(LocationRequest.QUALITY_HIGH_ACCURACY).build()
        try {
            manager.requestLocationUpdates(provider, request, context.mainExecutor, listener)
        } catch (_: SecurityException) {
            // Only the rough position was allowed, and this provider does not give that.
        }
    }

    fun stop() = manager.removeUpdates(listener)

    companion object {
        val PERMISSIONS = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
    }
}

/** Metres. Further off, the user has to look where it put the pin. */
private const val POOR = 30

/** How finding the phone goes. */
enum class Locating { DENIED, OFF, SEARCHING, LOST, POOR, FOUND }

/** [lost]: it has taken too long. */
fun locating(allowed: Boolean, on: Boolean, fix: Fix?, lost: Boolean) = when {
    !allowed -> Locating.DENIED
    !on -> Locating.OFF
    fix != null -> if (fix.accuracy > POOR) Locating.POOR else Locating.FOUND
    lost -> Locating.LOST
    else -> Locating.SEARCHING
}

/** Where the phone is for as long as this is on the screen, and how to ask the user for leave to know. */
@Composable
fun rememberWhereabouts(): Pair<Whereabouts, () -> Unit> {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val where = remember { Whereabouts(context.applicationContext) }
    val ask = rememberLauncherForActivityResult(RequestMultiplePermissions()) {
        where.start()
        // Android no longer asks after the second refusal.
        if (!where.allowed && activity?.shouldShowRequestPermissionRationale(Whereabouts.PERMISSIONS[0]) == false) context.openAppInfo(context.packageName)
    }
    LifecycleResumeEffect(Unit) {
        where.start()
        onPauseOrDispose { where.stop() }
    }
    return where to { ask.launch(Whereabouts.PERMISSIONS) }
}

private const val EARTH = 6_371_000.0

fun metres(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
    fun half(degrees: Double) = sin(degrees * PI / 360).pow(2)
    return 2 * EARTH * asin(sqrt(half(lat2 - lat1) + cos(lat1 * PI / 180) * cos(lat2 * PI / 180) * half(lng2 - lng1)))
}

/** Which of the eight winds, north first and then with the clock. */
fun wind(degrees: Int) = Math.floorMod((degrees / 45.0).roundToInt(), 8)
