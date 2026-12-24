package app.morphe.extension.shared.patches.creations

import java.lang.reflect.Field

/** Field access on Photos' obfuscated models, whose collections are untyped. */
internal object Reflection {
    fun declaredValue(target: Any, name: String): Any? {
        val field = target.javaClass.getDeclaredField(name)
        field.isAccessible = true
        return field.get(target)
    }

    fun firstListField(holder: Any): Field? =
        holder.javaClass.declaredFields
            .firstOrNull { List::class.java.isAssignableFrom(it.type) }
            ?.also { it.isAccessible = true }

    @Suppress("SpreadOperator") // reflective constructor arguments
    fun construct(type: Class<*>, args: List<Any?>): Any? =
        type.constructors
            .firstOrNull { it.parameterTypes.size == args.size }
            ?.also { it.isAccessible = true }
            ?.newInstance(*args.toTypedArray())

    @Suppress("UNCHECKED_CAST") // Photos' maps are untyped; keys and values are only passed through
    fun asMutableMap(value: Any?): MutableMap<Any?, Any?>? = value as? MutableMap<Any?, Any?>

    @Suppress("UNCHECKED_CAST") // as above, for sets
    fun asMutableSet(value: Any?): MutableSet<Any?>? = value as? MutableSet<Any?>
}

/** Reads and writes Photos' obfuscated MutableStateFlow, by bound names or Kotlin's own. */
internal class StateFlowAccess(private val methods: FlowMethods) {
    fun find(owner: Any, boundField: String): Any? =
        runCatching { Reflection.declaredValue(owner, boundField) }.getOrNull()
            ?: owner.javaClass.declaredFields.firstNotNullOfOrNull { field ->
                runCatching {
                        field.isAccessible = true
                        field.get(owner)
                    }
                    .getOrNull()
                    ?.takeIf(::isFlow)
            }

    fun read(flow: Any): Any? =
        runCatching { flow.javaClass.getMethod(methods.getter).invoke(flow) }
            .recoverCatching { flow.javaClass.getMethod(KOTLIN_GETTER).invoke(flow) }
            .getOrNull()

    fun write(flow: Any, value: Any): Boolean =
        runCatching {
                flow.javaClass.getMethod(methods.setter, Any::class.java).invoke(flow, value)
            }
            .recoverCatching {
                flow.javaClass.getMethod(KOTLIN_SETTER, Any::class.java).invoke(flow, value)
            }
            .isSuccess

    private fun isFlow(value: Any): Boolean =
        hasAccessors(value.javaClass, methods.getter, methods.setter) ||
            hasAccessors(value.javaClass, KOTLIN_GETTER, KOTLIN_SETTER)

    private fun hasAccessors(type: Class<*>, getter: String, setter: String): Boolean =
        runCatching {
                type.getMethod(getter)
                type.getMethod(setter, Any::class.java)
            }
            .isSuccess

    private companion object {
        const val KOTLIN_GETTER = "getValue"
        const val KOTLIN_SETTER = "setValue"
    }
}
