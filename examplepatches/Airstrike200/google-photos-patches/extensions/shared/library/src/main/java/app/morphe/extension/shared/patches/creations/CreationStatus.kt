package app.morphe.extension.shared.patches.creations

import android.os.Parcelable
import app.morphe.extension.shared.Logger

/** Photos' creation status objects: Parcelable singletons implementing one status interface. */
internal class CreationStatus(private val bindings: CreationBindings) {
    private val loader: ClassLoader? = CreationStatus::class.java.classLoader

    private val statusInterface: Class<*>? by lazy {
        bindings.statusInterfaceClasses.firstNotNullOfOrNull { name ->
            runCatching { Class.forName(name, true, loader) }.getOrNull()
        }
    }

    fun resolve(kind: StatusKind): Any? {
        val symbol =
            when (kind) {
                StatusKind.SAVED -> bindings.savedStatus
                StatusKind.SAVING -> bindings.savingStatus
            }
        return symbol.classes.firstNotNullOfOrNull { name ->
            runCatching { singleton(Class.forName(name, true, loader), symbol.field) }.getOrNull()
        }
    }

    fun isStatus(value: Any?): Boolean =
        value is Parcelable && statusInterface?.isInstance(value) != false

    /** A copy of a Made-For-You state map holding only real status values. */
    fun statusMapOf(current: Any?): HashMap<Any?, Any?> {
        val copy = HashMap<Any?, Any?>()
        (current as? Map<*, *>)?.forEach { (key, value) ->
            if (isStatus(value)) {
                copy[key] = value
            }
        }
        return copy
    }

    /**
     * Guards the Create tab's status update against a non-status value (a Flogger logger) being
     * cast to the status interface: falls back to the tile's current status, which makes Photos see
     * no change.
     */
    fun safeStatus(candidate: Any?, tile: Any?): Any? =
        when {
            candidate == null -> null
            isStatus(candidate) -> candidate
            else -> tile?.let(::currentStatus)
        }

    private fun currentStatus(tile: Any): Any? =
        runCatching {
                tile.javaClass.declaredFields
                    .asSequence()
                    .filter { field ->
                        field.name == bindings.tileStatusField ||
                            Parcelable::class.java.isAssignableFrom(field.type)
                    }
                    .map { field ->
                        field.isAccessible = true
                        field.get(tile)
                    }
                    .firstOrNull(::isStatus)
            }
            .onFailure { Logger.printInfo { "safeSlm fallback error: ${it.message}" } }
            .getOrNull()

    private fun singleton(type: Class<*>, field: String): Any? {
        val iface = statusInterface
        if (
            !Parcelable::class.java.isAssignableFrom(type) || iface?.isAssignableFrom(type) == false
        ) {
            return null
        }
        val declared = type.getDeclaredField(field)
        declared.isAccessible = true
        return declared.get(null)
    }
}
