package app.morphe.extension.shared.patches.map

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.widget.Toast
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.Utils

/** Android's location providers, in the order a fix is taken from them. */
internal enum class Provider(val id: String, val minSdk: Int) {
    FUSED("fused", 31),
    GPS("gps", 1),
    NETWORK("network", 1),
}

/** The device's own location, read through LocationManager rather than Play services. */
internal object DeviceLocation {
    private const val PERMISSION_REQUEST_CODE = 1001
    private const val MAX_CONTEXT_WRAPPERS = 16

    fun manager(context: Context): LocationManager? =
        context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    fun enabledProviders(manager: LocationManager): List<Provider> =
        Provider.entries.filter { provider ->
            Build.VERSION.SDK_INT >= provider.minSdk &&
                runCatching { manager.isProviderEnabled(provider.id) }.getOrDefault(false)
        }

    /** The newest cached fix of the enabled [providers], then of the passive provider. */
    @SuppressLint("MissingPermission")
    fun lastKnown(manager: LocationManager, providers: List<Provider>): Location? =
        providers.firstNotNullOfOrNull {
            runCatching { manager.getLastKnownLocation(it.id) }.getOrNull()
        }
            ?: runCatching { manager.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER) }
                .getOrNull()

    fun lastKnown(context: Context?): Location? {
        val manager = (context ?: Utils.getContext())?.let { manager(it) } ?: return null
        return lastKnown(manager, enabledProviders(manager))
    }

    fun hasPermission(context: Context): Boolean =
        listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            .any { context.checkCallingOrSelfPermission(it) == PackageManager.PERMISSION_GRANTED }

    /** Asks for location permission from the activity behind [context], if there is one. */
    fun requestPermission(context: Context) {
        Logger.printInfo { "Location permission not granted to Google Photos" }
        val activity = activityOf(context) ?: return
        Utils.runOnMainThread {
            runCatching {
                    Toast.makeText(
                            activity,
                            "Location permission required for map",
                            Toast.LENGTH_SHORT,
                        )
                        .show()
                    activity.requestPermissions(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION,
                        ),
                        PERMISSION_REQUEST_CODE,
                    )
                }
                .onFailure {
                    Logger.printException({ "Failed to request location permissions" }, it)
                }
        }
    }

    private fun activityOf(context: Context): Activity? =
        generateSequence(context) { (it as? ContextWrapper)?.baseContext }
            .take(MAX_CONTEXT_WRAPPERS)
            .filterIsInstance<Activity>()
            .firstOrNull()

    /** One fresh fix from each enabled provider, on Android 11 and later. */
    @SuppressLint("MissingPermission")
    fun requestCurrent(
        context: Context,
        manager: LocationManager,
        providers: List<Provider>,
        onFix: (Location) -> Unit,
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
        providers.forEach { provider ->
            runCatching {
                manager.getCurrentLocation(provider.id, null, context.mainExecutor) { location ->
                    if (location != null) onFix(location)
                }
            }
        }
    }
}

/**
 * Location updates until the first fix: that fix goes to [onFix] and the updates stop. Owned by
 * [MapSession], which cancels it when a new map or a new tap takes over.
 */
internal class FixRequest(
    private val manager: LocationManager,
    private val onFix: (Location) -> Unit,
) : LocationListener {
    @SuppressLint("MissingPermission")
    fun start(providers: List<Provider>) {
        providers.forEach { provider ->
            runCatching {
                manager.requestLocationUpdates(
                    provider.id,
                    INTERVAL_MILLIS,
                    MIN_DISTANCE_METERS,
                    this,
                    Looper.getMainLooper(),
                )
            }
        }
        Logger.printDebug { "Registered single-burst LocationListener for map centering" }
    }

    fun cancel() {
        runCatching { manager.removeUpdates(this) }
    }

    override fun onLocationChanged(location: Location) {
        MapSession.lastLocation = location
        MapSession.push(location)
        onFix(location)
        MapSession.finishFixRequest(this)
        Logger.printDebug { "Fix received; location updates removed" }
    }

    // Abstract below API 30, so all three are implemented.
    @Deprecated("Deprecated in Java")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit

    override fun onProviderEnabled(provider: String) = Unit

    override fun onProviderDisabled(provider: String) = Unit

    private companion object {
        const val INTERVAL_MILLIS = 1_000L
        const val MIN_DISTANCE_METERS = 1f
    }
}
