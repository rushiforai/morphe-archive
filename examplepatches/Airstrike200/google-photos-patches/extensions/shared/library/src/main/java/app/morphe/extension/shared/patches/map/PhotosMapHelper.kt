package app.morphe.extension.shared.patches.map

import android.content.Context
import android.location.Location
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.Utils
import app.morphe.extension.shared.patches.GmsCoreSupportPatch

/**
 * Makes Photos' maps work on microG: guards the info-panel map when microG lacks map styles, keeps
 * the Places grid from jumping, and serves the "my location" button from the device's own location.
 */
object PhotosMapHelper {
    private const val MAP_POLL_ATTEMPTS = 8
    private const val MAP_POLL_INTERVAL_MILLIS = 300L

    private val styleAssets =
        listOf(
            "style-microg-normal-mapbox.json",
            "style-microg-normal-openfreemap.json",
            "style-microg-normal-stadia.json",
        )

    private val symbols: BoundSymbols by lazy {
        BoundSymbols(
            mixinFields =
                MixinFieldNames(
                    context = getBoundMixinContextField().ifEmpty { null },
                    fab = getBoundMixinFabField().ifEmpty { null },
                    focused = getBoundMixinFocusedField().ifEmpty { null },
                    pending = getBoundMixinPendingField().ifEmpty { null },
                    map = getBoundMixinMapField().ifEmpty { null },
                ),
            tintMethod = getBoundMixinTintMethod().ifEmpty { null },
            setMyLocationMethod = getBoundMapSetMyLocationMethod().ifEmpty { null },
            cameraFactory = cameraFactoryName(),
        )
    }

    @Volatile private var hasMapStyle: Boolean? = null
    @Volatile private var binding: MixinBinding? = null

    /** Whether microG ships a map style; without one its map crashes Photos (#67). */
    @JvmStatic
    fun isMapStyleAvailable(context: Context?): Boolean =
        hasMapStyle ?: checkMapStyle(context ?: Utils.getContext())

    @JvmStatic
    fun isInfoPanelMapKillswitched(originalValue: Boolean): Boolean {
        if (originalValue) return true
        val isMissing = !isMapStyleAvailable(Utils.getContext())
        if (isMissing) {
            Logger.printInfo {
                "MicroG GmsCore lacks Mapbox style assets: killswitching Info Panel map to prevent crash (#67)"
            }
        }
        return isMissing
    }

    @JvmStatic fun adjustScrollPosition(pos: Int): Int = scrollPosition(pos)

    @JvmStatic fun adjustScrollOffset(pos: Int, offset: Int): Int = scrollOffset(pos, offset)

    @JvmStatic fun adjustScrollTargetPosition(pos: Int): Int = scrollPosition(pos)

    @JvmStatic
    fun clearMarkerSelection() {
        // Photos manages marker selection itself.
    }

    @JvmStatic
    fun getSafeLastKnownLocation(context: Context?): Location? =
        DeviceLocation.lastKnown(context) ?: MapSession.lastLocation

    /** Photos untints the location button from its click handler when its own lookup fails. */
    @JvmStatic
    @Suppress("FunctionMaxLength") // the name the patch calls
    fun onCurrentLocationMixinTintUpdated(mixinObj: Any?, active: Boolean) {
        if (active) return
        val isFromClick = Thread.currentThread().stackTrace.any { it.methodName == "onClick" }
        if (isFromClick) {
            Logger.printDebug { "Location button untinted from onClick: locating ourselves" }
            handleCurrentLocation(mixinObj)
        }
    }

    /** The map screen opened: forget the previous map and attach to the new one once it exists. */
    @JvmStatic
    fun initMapLocation(mixinObj: Any?) {
        if (mixinObj == null) return
        runCatching {
                MapSession.reset()
                DeviceLocation.lastKnown(null)?.let { MapSession.lastLocation = it }
                pollForMap(mixinObj, attempt = 0)
            }
            .onFailure { Logger.printException({ "initMapLocation failed" }, it) }
    }

    /** Replaces the body of the location button's handler. */
    @JvmStatic
    fun handleCurrentLocation(currentLocMixinObj: Any?) {
        if (currentLocMixinObj == null) return
        runCatching {
                MapLocator.locate(currentLocMixinObj, bindingFor(currentLocMixinObj), symbols)
            }
            .onFailure { Logger.printException({ "handleCurrentLocation failed" }, it) }
    }

    private fun checkMapStyle(context: Context?): Boolean {
        if (context == null) return false
        return runCatching {
                val gms =
                    context.createPackageContext(
                        GmsCoreSupportPatch.gmsCorePackage(),
                        Context.CONTEXT_INCLUDE_CODE or Context.CONTEXT_IGNORE_SECURITY,
                    )
                styleAssets.any { asset ->
                    runCatching { gms.assets.open(asset).close() }.isSuccess
                }
            }
            .onFailure { Logger.printException({ "isMapStyleAvailable check failed" }, it) }
            .getOrDefault(false)
            .also { hasMapStyle = it }
    }

    private fun pollForMap(mixin: Any, attempt: Int) {
        runCatching {
                val map = bindingFor(mixin).findMap(mixin)
                if (map != null) {
                    Logger.printDebug { "initMapLocation: map found on attempt $attempt" }
                    MapSession.attach(map)
                } else if (attempt < MAP_POLL_ATTEMPTS) {
                    Utils.runOnMainThreadDelayed(
                        { pollForMap(mixin, attempt + 1) },
                        MAP_POLL_INTERVAL_MILLIS,
                    )
                }
            }
            .onFailure { Logger.printException({ "initMapLocation error in poll" }, it) }
    }

    private fun bindingFor(mixin: Any): MixinBinding =
        binding?.takeIf { it.mixinClass == mixin.javaClass }
            ?: MixinBinding.bind(mixin.javaClass, symbols).also { binding = it }

    private fun cameraFactoryName(): CameraFactoryName? {
        val className = getBoundCameraUpdateFactoryClass()
        val method = getBoundCameraUpdateZoomMethod()
        return if (className.isEmpty() || method.isEmpty()) {
            null
        } else {
            CameraFactoryName(className, method)
        }
    }

    // The getters below are rewritten by GmsCoreMaps (returnEarly) with names found at patch time;
    // an empty name means not found. They must stay methods of this class.

    @JvmStatic
    @Suppress("FunctionOnlyReturningConstant")
    private fun getBoundMixinContextField(): String = ""

    @JvmStatic
    @Suppress("FunctionOnlyReturningConstant")
    private fun getBoundMixinFabField(): String = "m"

    @JvmStatic
    @Suppress("FunctionOnlyReturningConstant")
    private fun getBoundMixinFocusedField(): String = "h"

    @JvmStatic
    @Suppress("FunctionOnlyReturningConstant")
    private fun getBoundMixinPendingField(): String = "j"

    @JvmStatic
    @Suppress("FunctionOnlyReturningConstant")
    private fun getBoundMixinMapField(): String = ""

    @JvmStatic
    @Suppress("FunctionOnlyReturningConstant")
    private fun getBoundMixinTintMethod(): String = "b"

    @JvmStatic
    @Suppress("FunctionOnlyReturningConstant")
    private fun getBoundMapSetMyLocationMethod(): String = "f"

    @JvmStatic
    @Suppress("FunctionOnlyReturningConstant", "FunctionMaxLength")
    private fun getBoundCameraUpdateFactoryClass(): String = ""

    @JvmStatic
    @Suppress("FunctionOnlyReturningConstant")
    private fun getBoundCameraUpdateZoomMethod(): String = ""
}
