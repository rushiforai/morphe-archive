package app.morphe.extension.shared.patches.map

import android.location.Location
import android.os.IBinder
import android.os.IInterface
import android.os.Parcel
import app.morphe.extension.shared.Logger
import dalvik.system.DexFile
import java.lang.reflect.Method
import java.lang.reflect.Modifier

/** A CameraUpdate factory class, and its `(LatLng, float)` method once known. */
private data class CameraFactory(val type: Class<*>, val zoomMethod: Method?)

/**
 * Moves the map's camera to a fix, through Photos' obfuscated copy of CameraUpdateFactory, and
 * tells the map's listeners when the camera has settled.
 */
internal object CameraUpdates {
    private const val LAT_LNG = "com.google.android.gms.maps.model.LatLng"
    private const val ANIMATION_MILLIS = 500
    private const val CAMERA_IDLE_TRANSACTION = 1

    // Obfuscated names of CameraUpdateFactory in Photos releases, then the SDK name.
    private val knownFactoryClasses =
        listOf("bqyk", "bqll", "bqbb", "bprq", "brwd").flatMap { listOf(it, "defpackage.$it") } +
            "com.google.android.gms.maps.CameraUpdateFactory"

    @Volatile private var factory: CameraFactory? = null

    /** Animates [map] to [location]. */
    fun center(map: Any, location: Location, camera: CameraRequest) {
        runCatching {
                val latLng =
                    Class.forName(LAT_LNG, true, camera.loader)
                        .getConstructor(
                            Double::class.javaPrimitiveType,
                            Double::class.javaPrimitiveType,
                        )
                        .newInstance(location.latitude, location.longitude)
                val update =
                    cameraUpdate(CameraTarget(latLng, camera.zoom, camera.loader), camera.bound)
                if (update != null) animate(map, update)
            }
            .onFailure { Logger.printInfo { "Camera animation failed: $it" } }
    }

    /** Fires the map's camera-idle listener so Photos reloads the photos for the new viewport. */
    fun fireCameraIdle(delegate: IInterface) {
        runCatching {
                val server = delegate.asBinder()
                val isFired =
                    server != null && fireIdleListener(server) ||
                        delegate !== server && fireIdleListener(delegate) ||
                        server != null && callOnCameraIdle(server)
                if (!isFired) Logger.printInfo { "Could not fire the camera-idle event" }
            }
            .onFailure { Logger.printException({ "Firing camera idle failed" }, it) }
    }

    private fun cameraUpdate(target: CameraTarget, bound: CameraFactoryName?): Any? =
        sequenceOf(
                { factory?.zoomMethod?.let { invokeStatic(it, target.latLng, target.zoom) } },
                { bound?.let { fromBound(it, target) } },
                { factory?.let { fromFactory(it.type, target) } },
                { knownFactoryClasses.firstNotNullOfOrNull { fromClassName(it, target) } },
                { scanDex(target) },
            )
            .firstNotNullOfOrNull { it() }

    private fun fromBound(bound: CameraFactoryName, target: CameraTarget): Any? =
        runCatching {
                val type = loadClass(bound.className, target.loader)
                val method =
                    type
                        .getMethod(
                            bound.method,
                            target.latLng.javaClass,
                            Float::class.javaPrimitiveType,
                        )
                        .opened()
                method.invoke(null, target.latLng, target.zoom)?.also {
                    factory = CameraFactory(type, method)
                }
            }
            .getOrNull()

    private fun fromClassName(className: String, target: CameraTarget): Any? {
        val type =
            runCatching { Class.forName(className) }.getOrNull()
                ?: target.loader?.let { runCatching { it.loadClass(className) }.getOrNull() }
                ?: return null
        return fromFactory(type, target)?.also { factory = CameraFactory(type, null) }
    }

    @Suppress("DEPRECATION") // DexFile is the only way to list the app's own classes
    private fun scanDex(target: CameraTarget): Any? {
        val loader = target.loader ?: return null
        return runCatching {
                val pathList = pathListOf(loader) ?: return null
                val elements =
                    pathList.javaClass.getDeclaredField("dexElements").opened().get(pathList)
                        as Array<*>
                elements
                    .asSequence()
                    .filterNotNull()
                    .mapNotNull {
                        it.javaClass.getDeclaredField("dexFile").opened().get(it) as? DexFile
                    }
                    .flatMap { it.entries().asSequence() }
                    .filter { isCameraFactoryCandidate(it) }
                    .firstNotNullOfOrNull { name -> fromDexClass(name, target, loader) }
            }
            .onFailure { Logger.printInfo { "Dynamic CameraUpdateFactory scan failed: $it" } }
            .getOrNull()
    }

    private fun pathListOf(loader: ClassLoader): Any? =
        classChain(loader.javaClass)
            .firstNotNullOfOrNull { type ->
                runCatching { type.getDeclaredField("pathList") }.getOrNull()
            }
            ?.opened()
            ?.get(loader)

    private fun fromDexClass(className: String, target: CameraTarget, loader: ClassLoader): Any? =
        runCatching {
                val type = loader.loadClass(className)
                fromFactory(type, target)?.also {
                    factory = CameraFactory(type, null)
                    Logger.printDebug { "Discovered CameraUpdateFactory dynamically: $className" }
                }
            }
            .getOrNull()

    private fun fromFactory(type: Class<*>, target: CameraTarget): Any? =
        runCatching {
                val statics = type.methods.filter { Modifier.isStatic(it.modifiers) }
                val latLngClass = target.latLng.javaClass
                statics
                    .filter { takesLatLngAndZoom(it, latLngClass) }
                    .firstNotNullOfOrNull { invokeStatic(it, target.latLng, target.zoom) }
                    ?: statics
                        .filter { it.parameterTypes.singleOrNull() == latLngClass }
                        .firstNotNullOfOrNull { it.opened().invoke(null, target.latLng) }
            }
            .getOrNull()

    private fun takesLatLngAndZoom(method: Method, latLngClass: Class<*>): Boolean {
        val types = method.parameterTypes
        return types.size == 2 &&
            types[0] == latLngClass &&
            (types[1] == Float::class.javaPrimitiveType || types[1] == Float::class.javaObjectType)
    }

    private fun invokeStatic(method: Method, latLng: Any, zoom: Float): Any? =
        runCatching { method.opened().invoke(null, latLng, zoom) }.getOrNull()

    private fun loadClass(name: String, loader: ClassLoader?): Class<*> =
        loader?.loadClass(name) ?: Class.forName(name)

    private fun animate(map: Any, update: Any) {
        val methods = map.javaClass.methods
        val updateClass = update.javaClass
        val isAnimated =
            methods
                .filter { takesUpdateAndDuration(it, updateClass) }
                .any { method -> tryInvoke(method) { it.invoke(map, update, ANIMATION_MILLIS) } } ||
                methods
                    .filter {
                        it.parameterTypes.size == 1 &&
                            isUpdateType(it.parameterTypes[0], updateClass)
                    }
                    .any { method -> tryInvoke(method) { it.invoke(map, update) } }
        if (!isAnimated) Logger.printInfo { "No map method took the camera update" }
    }

    private fun takesUpdateAndDuration(method: Method, updateClass: Class<*>): Boolean {
        val types = method.parameterTypes
        return types.size == 2 &&
            isUpdateType(types[0], updateClass) &&
            (types[1] == Int::class.javaPrimitiveType || types[1] == Int::class.javaObjectType)
    }

    private fun isUpdateType(type: Class<*>, updateClass: Class<*>): Boolean =
        type.isAssignableFrom(updateClass) || updateClass.isAssignableFrom(type)

    private fun tryInvoke(method: Method, call: (Method) -> Any?): Boolean =
        runCatching { call(method.opened()) }
            .onSuccess { Logger.printDebug { "Invoked map.${method.name} with the camera update" } }
            .onFailure { Logger.printInfo { "Failed invoking ${method.name}: $it" } }
            .isSuccess

    private fun fireIdleListener(owner: Any): Boolean =
        fieldValues(owner).any { value ->
            binderOf(value)?.let { binder -> fireIfCameraIdle(value, binder) } == true
        }

    private fun fireIfCameraIdle(listener: Any, binder: IBinder): Boolean {
        val descriptor = descriptorOf(binder)
        if (descriptor == null || !isCameraIdleDescriptor(descriptor)) return false
        Logger.printDebug { "Found camera-idle listener $descriptor" }
        val isInvoked =
            runCatching { listener.javaClass.getMethod("onCameraIdle").invoke(listener) }.isSuccess
        return isInvoked || transactCameraIdle(binder, descriptor)
    }

    private fun transactCameraIdle(binder: IBinder, descriptor: String): Boolean {
        val data = Parcel.obtain()
        val reply = Parcel.obtain()
        val isSent =
            runCatching {
                    data.writeInterfaceToken(descriptor)
                    binder.transact(CAMERA_IDLE_TRANSACTION, data, reply, 0)
                    reply.readException()
                }
                .onFailure { Logger.printInfo { "Camera-idle transact failed: $it" } }
                .isSuccess
        data.recycle()
        reply.recycle()
        return isSent
    }

    private fun callOnCameraIdle(server: IBinder): Boolean {
        val method =
            classChain(server.javaClass)
                .flatMap { it.declaredMethods.asSequence() }
                .firstOrNull { it.name == "onCameraIdle" && it.parameterTypes.isEmpty() }
                ?: return false
        method.opened().invoke(server)
        Logger.printDebug { "Called onCameraIdle() on ${method.declaringClass.simpleName}" }
        return true
    }
}

/** Where to point the camera from, and how to find Photos' CameraUpdateFactory. */
internal data class CameraRequest(
    val zoom: Float,
    val bound: CameraFactoryName?,
    val loader: ClassLoader?,
)

private data class CameraTarget(val latLng: Any, val zoom: Float, val loader: ClassLoader?)
