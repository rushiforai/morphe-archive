package app.morphe.extension.shared.patches.map

import android.location.Location
import android.os.Handler
import android.os.IBinder
import android.os.IInterface
import android.os.Looper
import app.morphe.extension.shared.Logger
import java.util.Collections
import java.util.WeakHashMap

/** The map our location source is attached to, and the source itself. */
private sealed interface Attachment {
    data object Detached : Attachment

    data class Attached(val map: Any, val source: LocationSourceBinder) : Attachment
}

/** State of the map screen currently shown: attachment, last fix, pending fix request. */
internal object MapSession {
    private const val CAMERA_IDLE_DELAY_MILLIS = 600L

    private val cameraIdleHandler = Handler(Looper.getMainLooper())
    private val fireCameraIdle = Runnable { mapDelegate?.let { CameraUpdates.fireCameraIdle(it) } }
    private val seenMaps: MutableSet<Any> = Collections.newSetFromMap(WeakHashMap())

    @Volatile var lastLocation: Location? = null
    @Volatile private var attachment: Attachment = Attachment.Detached
    @Volatile private var mapDelegate: IInterface? = null
    @Volatile private var fixRequest: FixRequest? = null

    /** A new map screen: drops the previous map, its delegate and any pending request. */
    fun reset() {
        cancelFixRequest()
        attachment = Attachment.Detached
        mapDelegate = null
        cameraIdleHandler.removeCallbacks(fireCameraIdle)
    }

    fun lastOrKnownLocation(): Location? =
        lastLocation ?: DeviceLocation.lastKnown(null)?.also { lastLocation = it }

    /**
     * Attaches our location source to [map] unless it already feeds it, and returns the map's
     * binder, or null when none was found.
     */
    fun attach(map: Any): IBinder? {
        captureDelegate(map)
        val binder = MapBinders.mapBinder(map) ?: return null
        val current = attachment
        val source = (current as? Attachment.Attached)?.source ?: LocationSourceBinder()
        val isFeeding = current is Attachment.Attached && current.map === map && source.hasListener
        if (!isFeeding) {
            attachment = Attachment.Attached(map, source)
            MapBinders.setLocationSource(binder, source)
        }
        return binder
    }

    fun push(location: Location) {
        (attachment as? Attachment.Attached)?.source?.push(location)
    }

    fun scheduleCameraIdle() {
        cameraIdleHandler.removeCallbacks(fireCameraIdle)
        cameraIdleHandler.postDelayed(fireCameraIdle, CAMERA_IDLE_DELAY_MILLIS)
    }

    fun hasFixRequest(): Boolean = fixRequest != null

    fun startFixRequest(request: FixRequest, providers: List<Provider>) {
        cancelFixRequest()
        fixRequest = request
        request.start(providers)
    }

    fun cancelFixRequest() {
        fixRequest?.cancel()
        fixRequest = null
    }

    /** Stops [request] if it is still the pending one (a fix arrived or it timed out). */
    fun finishFixRequest(request: FixRequest) {
        request.cancel()
        if (fixRequest === request) fixRequest = null
    }

    private fun captureDelegate(map: Any) {
        if (!seenMaps.add(map)) return
        MapBinders.mapDelegate(map)?.let { delegate ->
            mapDelegate = delegate
            Logger.printDebug { "Captured map delegate: ${delegate.javaClass.name}" }
        }
    }
}
