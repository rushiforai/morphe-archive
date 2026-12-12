package app.morphe.extension.shared.patches.map

import android.content.Context
import android.widget.ImageView
import app.morphe.extension.shared.Logger
import java.lang.reflect.Field
import java.lang.reflect.Method

/** Names GmsCoreMaps finds in Photos' obfuscated classes at patch time; null when not found. */
internal data class BoundSymbols(
    val mixinFields: MixinFieldNames,
    val tintMethod: String?,
    val setMyLocationMethod: String?,
    val cameraFactory: CameraFactoryName?,
)

internal data class MixinFieldNames(
    val context: String?,
    val fab: String?,
    val focused: String?,
    val pending: String?,
    val map: String?,
)

/** A static `(LatLng, float)` CameraUpdate factory method. */
internal data class CameraFactoryName(val className: String, val method: String)

internal data class MixinFields(
    val context: Field?,
    val fab: Field?,
    val focused: Field?,
    val pending: Field?,
    val map: Field?,
)

/** CurrentLocationMixin's fields and tint method, resolved once per mixin class. */
internal data class MixinBinding(
    val mixinClass: Class<*>,
    val fields: MixinFields,
    val tint: Method?,
) {
    companion object {
        fun bind(mixinClass: Class<*>, symbols: BoundSymbols): MixinBinding {
            val names = symbols.mixinFields
            val context =
                declaredField(mixinClass, names.context)
                    ?: mixinClass.declaredFields
                        .firstOrNull { Context::class.java.isAssignableFrom(it.type) }
                        ?.opened()
            val fields =
                MixinFields(
                    context = context,
                    fab = declaredField(mixinClass, names.fab),
                    focused = declaredField(mixinClass, names.focused),
                    pending = declaredField(mixinClass, names.pending),
                    map = declaredField(mixinClass, names.map),
                )
            val tint =
                symbols.tintMethod?.let { name ->
                    runCatching {
                            mixinClass
                                .getDeclaredMethod(name, Boolean::class.javaPrimitiveType)
                                .opened()
                        }
                        .getOrNull()
                }
            return MixinBinding(mixinClass, fields, tint)
        }

        private fun declaredField(type: Class<*>, name: String?): Field? = name?.let {
            runCatching { type.getDeclaredField(it).opened() }.getOrNull()
        }
    }
}

internal fun MixinBinding.context(mixin: Any): Context? =
    fields.context?.let { runCatching { it.get(mixin) as? Context }.getOrNull() }

internal fun MixinBinding.setFocused(mixin: Any, isFocused: Boolean) {
    fields.focused?.let { runCatching { it.setBoolean(mixin, isFocused) } }
}

internal fun MixinBinding.clearPending(mixin: Any) {
    fields.pending?.let { runCatching { it.setBoolean(mixin, false) } }
}

internal fun MixinBinding.invokeTint(mixin: Any) {
    val method = tint ?: return
    runCatching { method.invoke(mixin, true) }
        .onSuccess { Logger.printDebug { "Invoked mixin.${method.name}(true)" } }
}

/** Tints the location FAB's icon blue, as Photos does when the map follows the device. */
internal fun MixinBinding.tintFab(mixin: Any, colour: Int) {
    val fab = fields.fab?.let { runCatching { it.get(mixin) }.getOrNull() } as? ImageView
    fab?.drawable?.mutate()?.setTint(colour)
}

/**
 * The mixin's map: the bound field, else the first field (or its no-argument `a()`/`get()`) holding
 * something that looks like a GoogleMap wrapper.
 */
internal fun MixinBinding.findMap(mixin: Any): Any? =
    fields.map?.let { runCatching { it.get(mixin) }.getOrNull() }
        ?: mixinClass.declaredFields
            .asSequence()
            .mapNotNull { runCatching { it.opened().get(mixin) }.getOrNull() }
            .firstNotNullOfOrNull { mapIn(it) }

private fun mapIn(value: Any): Any? =
    if (isMapObject(value)) {
        value
    } else {
        value.javaClass.declaredMethods
            .asSequence()
            .filter { (it.name == "a" || it.name == "get") && it.parameterTypes.isEmpty() }
            .mapNotNull { method -> runCatching { method.opened().invoke(value) }.getOrNull() }
            .firstOrNull { isMapObject(it) }
    }

private fun isMapObject(candidate: Any): Boolean =
    candidate.javaClass.methods.any { method ->
        method.returnType.name.contains("CameraPosition") ||
            method.name == "f" &&
                method.parameterTypes.singleOrNull() == Boolean::class.javaPrimitiveType
    }
