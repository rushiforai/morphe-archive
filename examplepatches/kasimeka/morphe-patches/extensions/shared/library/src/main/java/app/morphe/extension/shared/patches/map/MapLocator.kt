package app.morphe.extension.shared.patches.map

import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.widget.Toast
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.Utils
import java.util.concurrent.atomic.AtomicReference

/** Whether the device can give the map a location right now, and if not, why. */
private sealed interface Readiness {
    data class Ready(
        val context: Context,
        val manager: LocationManager,
        val providers: List<Provider>,
    ) : Readiness

    data object NoContext : Readiness

    data class NoPermission(val context: Context) : Readiness

    data object NoLocationManager : Readiness

    data class ProvidersOff(val context: Context) : Readiness
}

/**
 * Photos' "my location" button, served by the device's LocationManager instead of Play services:
 * the cached fix centres the map at once, and the first fresh fix centres it if none was cached.
 */
internal object MapLocator {
    fun locate(mixin: Any, binding: MixinBinding, symbols: BoundSymbols) {
        when (val readiness = readiness(binding.context(mixin))) {
            is Readiness.Ready -> {
                start(LocateRequest(mixin, binding, symbols, readiness))
            }
            is Readiness.NoPermission -> {
                DeviceLocation.requestPermission(readiness.context)
            }
            is Readiness.ProvidersOff -> {
                Logger.printInfo { "Location providers are disabled on device" }
                Utils.runOnMainThread {
                    Toast.makeText(
                            readiness.context,
                            "Please enable Location in device settings",
                            Toast.LENGTH_SHORT,
                        )
                        .show()
                }
            }
            Readiness.NoContext -> {
                Logger.printInfo { "Context not found on mixin" }
            }
            Readiness.NoLocationManager -> {
                Logger.printInfo { "LocationManager is null" }
            }
        }
    }

    private fun readiness(context: Context?): Readiness {
        if (context == null) return Readiness.NoContext
        if (!DeviceLocation.hasPermission(context)) return Readiness.NoPermission(context)
        val manager = DeviceLocation.manager(context) ?: return Readiness.NoLocationManager
        val providers = DeviceLocation.enabledProviders(manager)
        return if (providers.isEmpty()) {
            Readiness.ProvidersOff(context)
        } else {
            Readiness.Ready(context, manager, providers)
        }
    }

    private fun start(request: LocateRequest) {
        MapSession.cancelFixRequest()
        request.binding.clearPending(request.mixin)
        request.binding.setFocused(request.mixin, isFocused = false)
        val ready = request.ready
        (DeviceLocation.lastKnown(ready.manager, ready.providers) ?: MapSession.lastLocation)?.let {
            Logger.printDebug { "Found lastKnownLocation" }
            request.show(it)
        }
        Utils.runOnMainThread { request.listenForFix() }
        DeviceLocation.requestCurrent(
            context = ready.context,
            manager = ready.manager,
            providers = ready.providers,
        ) {
            request.show(it)
        }
    }
}

/** One tap of the location button: shows fixes until the first one has centred the camera. */
private class LocateRequest(
    val mixin: Any,
    val binding: MixinBinding,
    private val symbols: BoundSymbols,
    val ready: Readiness.Ready,
) {
    private val phase = AtomicReference(Phase.SEEKING)

    fun show(location: Location) {
        MapSession.lastLocation = location
        Utils.runOnMainThread {
            runCatching { showOnMap(location) }
                .onFailure { Logger.printException({ "Error applying location to map" }, it) }
        }
    }

    /** Main thread. Waits for a fresh fix unless one is pending or the camera already moved. */
    fun listenForFix() {
        if (MapSession.hasFixRequest() || phase.get() == Phase.CENTERED) return
        val request = FixRequest(ready.manager) { show(it) }
        MapSession.startFixRequest(request, ready.providers)
        Utils.runOnMainThreadDelayed({ MapSession.finishFixRequest(request) }, FIX_TIMEOUT_MILLIS)
    }

    private fun showOnMap(location: Location) {
        val map = binding.findMap(mixin)
        if (map == null) {
            Logger.printInfo { "Map object not found on mixin" }
            return
        }
        MapSession.attach(map)?.let { MapBinders.setMyLocationEnabled(it) }
        symbols.setMyLocationMethod?.let { name ->
            runCatching {
                map.javaClass.getMethod(name, Boolean::class.javaPrimitiveType).invoke(map, true)
            }
        }
        MapSession.push(location)
        if (phase.compareAndSet(Phase.SEEKING, Phase.CENTERED)) center(map, location)
    }

    private fun center(map: Any, location: Location) {
        MapSession.cancelFixRequest()
        CameraUpdates.center(
            map,
            location,
            CameraRequest(CAMERA_ZOOM, symbols.cameraFactory, binding.mixinClass.classLoader),
        )
        MapSession.scheduleCameraIdle()
        binding.setFocused(mixin, isFocused = true)
        binding.invokeTint(mixin)
        binding.tintFab(mixin, ACTIVE_FAB_TINT)
    }

    private enum class Phase {
        /** No fix has centred the camera yet. */
        SEEKING,

        /** The camera moved to a fix; later fixes only update the blue dot. */
        CENTERED,
    }

    private companion object {
        const val CAMERA_ZOOM = 15f
        const val FIX_TIMEOUT_MILLIS = 10_000L
        const val ACTIVE_FAB_TINT = 0xFF1A73E8.toInt()
    }
}
