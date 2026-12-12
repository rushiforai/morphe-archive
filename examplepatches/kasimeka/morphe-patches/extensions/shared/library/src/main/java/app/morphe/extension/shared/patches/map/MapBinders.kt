package app.morphe.extension.shared.patches.map

import android.location.Location
import android.os.Binder
import android.os.DeadObjectException
import android.os.IBinder
import android.os.IInterface
import android.os.Parcel
import android.os.SystemClock
import app.morphe.extension.shared.Logger
import java.lang.reflect.AccessibleObject

/**
 * Talks to microG's map over Binder: the map's IGoogleMapDelegate, and a location source of ours
 * that feeds it fixes. Transaction codes are microG's AIDL method numbers.
 */
internal object MapBinders {
    private const val MAP_DELEGATE = "com.google.android.gms.maps.internal.IGoogleMapDelegate"
    private const val SET_MY_LOCATION_ENABLED = 22
    private const val SET_LOCATION_SOURCE = 24

    /**
     * The map's IGoogleMapDelegate binder, searched in the map wrapper's fields, their `mRemote`,
     * and their own fields; else the first binder that is not a map sub-interface.
     */
    fun mapBinder(map: Any): IBinder? {
        val candidates = fieldValues(map).flatMap { bindersIn(it) }
        return candidates.firstOrNull { isMapDelegateDescriptor(descriptorOf(it)) }
            ?: candidates.firstOrNull { !isRejectedBinderDescriptor(descriptorOf(it)) }
    }

    /** The map wrapper's field that holds the IGoogleMapDelegate interface itself. */
    fun mapDelegate(map: Any): IInterface? =
        fieldValues(map).filterIsInstance<IInterface>().firstOrNull {
            isMapDelegateDescriptor(descriptorOf(it.asBinder()))
        }

    fun setMyLocationEnabled(mapBinder: IBinder) {
        transact(mapBinder, SET_MY_LOCATION_ENABLED) { it.writeInt(1) }
    }

    /** Sets [source] on the map over Binder, then directly on an in-process map implementation. */
    fun setLocationSource(mapBinder: IBinder, source: IBinder) {
        transact(mapBinder, SET_LOCATION_SOURCE) { it.writeStrongBinder(source) }
        runCatching { setLocationSourceDirectly(mapBinder, source) }
            .onFailure { Logger.printInfo { "Direct setLocationSource reflection failed: $it" } }
    }

    private fun setLocationSourceDirectly(target: IBinder, source: IBinder) {
        val targetClass = target.javaClass
        targetClass.methods
            .firstOrNull { it.name == "setLocationSource" && it.parameterTypes.size == 1 }
            ?.opened()
            ?.invoke(target, source)
        // microG's map keeps the engine it was built with in defaultLocationEngine; point it at the
        // source engine setLocationSource installed.
        val fields = classChain(targetClass).flatMap { it.declaredFields.asSequence() }.toList()
        val default = fields.lastOrNull { it.name == "defaultLocationEngine" }?.opened()
        val current = fields.lastOrNull { it.name == "locationEngine" }?.opened()
        val engine = current?.get(target)
        if (default != null && engine != null) {
            default.set(target, engine)
            Logger.printDebug { "Replaced defaultLocationEngine on ${targetClass.simpleName}" }
        }
    }

    private fun transact(binder: IBinder, code: Int, write: (Parcel) -> Unit) {
        val data = Parcel.obtain()
        val reply = Parcel.obtain()
        runCatching {
                data.writeInterfaceToken(MAP_DELEGATE)
                write(data)
                if (binder.transact(code, data, reply, 0)) {
                    reply.readException()
                    Logger.printDebug { "Map transaction $code succeeded" }
                } else {
                    Logger.printInfo { "Map transaction $code was not handled" }
                }
            }
            .onFailure { Logger.printInfo { "Map transaction $code failed: $it" } }
        data.recycle()
        reply.recycle()
    }

    private fun bindersIn(value: Any): Sequence<IBinder> =
        when (value) {
            is IInterface -> listOfNotNull(value.asBinder()).asSequence()
            is IBinder -> sequenceOf(value)
            else ->
                listOfNotNull(remoteOf(value)).asSequence() +
                    value.javaClass.declaredFields.asSequence().mapNotNull { field ->
                        binderOf(runCatching { field.opened().get(value) }.getOrNull())
                    }
        }

    private fun remoteOf(value: Any): IBinder? =
        runCatching { value.javaClass.getDeclaredField("mRemote").opened().get(value) as? IBinder }
            .getOrNull()
}

/**
 * Our ILocationSourceDelegate: microG activates it with its location listener, and [push] hands
 * that listener our fixes.
 */
internal class LocationSourceBinder : Binder(), IInterface {
    @Volatile private var listener: IBinder? = null

    val hasListener: Boolean
        get() = listener != null

    init {
        attachInterface(this, SOURCE_DESCRIPTOR)
    }

    override fun asBinder(): IBinder = this

    override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean =
        when (code) {
            INTERFACE_TRANSACTION -> {
                reply?.writeString(SOURCE_DESCRIPTOR)
                true
            }
            ACTIVATE,
            ACTIVATE_ALT -> {
                data.enforceInterface(SOURCE_DESCRIPTOR)
                listener = data.readStrongBinder()
                Logger.printDebug { "LocationSourceBinder: activated (code $code)" }
                MapSession.lastOrKnownLocation()?.let { push(it) }
                reply?.writeNoException()
                true
            }
            DEACTIVATE -> {
                data.enforceInterface(SOURCE_DESCRIPTOR)
                listener = null
                Logger.printDebug { "LocationSourceBinder: deactivated" }
                reply?.writeNoException()
                true
            }
            else -> {
                super.onTransact(code, data, reply, flags)
            }
        }

    /** Sends [location] to the activated listener; forgets the listener once it has died. */
    fun push(location: Location) {
        val target = listener ?: return
        if (!target.isBinderAlive || !target.pingBinder()) {
            listener = null
            return
        }
        val fix = completed(location)
        val delivery =
            LISTENER_CODES.asSequence()
                .map { deliver(target, it, fix) }
                .firstOrNull { it != Delivery.NOT_HANDLED }
        if (delivery == Delivery.DEAD) listener = null
    }

    private fun deliver(target: IBinder, code: Int, fix: Location): Delivery {
        if (!target.isBinderAlive) return Delivery.DEAD
        val data = Parcel.obtain()
        val reply = Parcel.obtain()
        val delivery =
            runCatching {
                    data.writeInterfaceToken(LISTENER_DESCRIPTOR)
                    data.writeInt(1) // the Location parcelable follows
                    fix.writeToParcel(data, 0)
                    if (target.transact(code, data, reply, 0)) {
                        reply.readException()
                        Logger.printDebug {
                            "Location pushed via transact $code: ${fix.latitude}, ${fix.longitude} " +
                                "(acc=${fix.accuracy}m)"
                        }
                        Delivery.SENT
                    } else {
                        Delivery.NOT_HANDLED
                    }
                }
                .getOrElse { error ->
                    if (error is DeadObjectException || !target.isBinderAlive) {
                        Delivery.DEAD
                    } else {
                        Delivery.NOT_HANDLED
                    }
                }
        data.recycle()
        reply.recycle()
        return delivery
    }

    private fun completed(location: Location): Location {
        // microG drops fixes without a provider, time, elapsed time or accuracy.
        val fix = Location(location)
        if (fix.provider.isNullOrEmpty()) fix.provider = Provider.FUSED.id
        if (fix.time == 0L) fix.time = System.currentTimeMillis()
        if (fix.elapsedRealtimeNanos == 0L) {
            fix.elapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos()
        }
        if (!fix.hasAccuracy() || fix.accuracy <= 0f) fix.accuracy = DEFAULT_ACCURACY_METERS
        return fix
    }

    private enum class Delivery {
        SENT,
        NOT_HANDLED,
        DEAD,
    }

    private companion object {
        const val SOURCE_DESCRIPTOR = "com.google.android.gms.maps.internal.ILocationSourceDelegate"
        const val LISTENER_DESCRIPTOR =
            "com.google.android.gms.maps.internal.IOnLocationChangeListener"
        const val ACTIVATE = 1
        // activate() is accepted under 0 as well as its AIDL number.
        const val ACTIVATE_ALT = 0
        const val DEACTIVATE = 2
        // onLocationChanged is 1 or 2 depending on the microG build; the first one handled wins.
        val LISTENER_CODES = listOf(1, 2)
        const val DEFAULT_ACCURACY_METERS = 15f
    }
}

/** [type] and its superclasses below Object. */
internal fun classChain(type: Class<*>): Sequence<Class<*>> =
    generateSequence(type) { it.superclass }.takeWhile { it != Any::class.java }

/** The non-null values of every field [owner] declares across its class chain. */
internal fun fieldValues(owner: Any): Sequence<Any> =
    classChain(owner.javaClass)
        .flatMap { it.declaredFields.asSequence() }
        .mapNotNull { runCatching { it.opened().get(owner) }.getOrNull() }

internal fun binderOf(value: Any?): IBinder? =
    when (value) {
        is IBinder -> value
        is IInterface -> value.asBinder()
        else -> null
    }

internal fun descriptorOf(binder: IBinder): String? =
    runCatching { binder.interfaceDescriptor }.getOrNull()

internal fun <T : AccessibleObject> T.opened(): T {
    isAccessible = true
    return this
}
