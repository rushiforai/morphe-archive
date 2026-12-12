package app.morphe.extension.shared.patches.toolkit

import java.lang.reflect.Field
import java.lang.reflect.Method
import java.util.concurrent.ConcurrentHashMap

/**
 * Remembers the Photos classes, methods and fields the toolkit looks up by name, so bulk scans and
 * per-chunk task runs do not repeat the lookups. Each map holds at most one entry per symbol the
 * toolkit names, a fixed set.
 */
internal object ReflectionCache {
    private val classes = ConcurrentHashMap<String, Class<*>>()
    private val methods = ConcurrentHashMap<String, Method>()
    private val fields = ConcurrentHashMap<String, Field>()

    fun findClass(name: String): Class<*> = classes.getOrPut(name) { Class.forName(name) }

    fun findClassOrNull(name: String): Class<*>? = runCatching { findClass(name) }.getOrNull()

    /** The first of [names] that loads. */
    fun firstClass(names: List<String>): Class<*>? = names.firstNotNullOfOrNull(::findClassOrNull)

    fun getMethod(owner: Class<*>, name: String, vararg parameters: Class<*>): Method =
        methods.getOrPut("${owner.name}#$name${parameters.contentToString()}") {
            owner.getMethod(name, *parameters).apply { isAccessible = true }
        }

    fun getMethodOrNull(owner: Class<*>, name: String, vararg parameters: Class<*>): Method? =
        runCatching { getMethod(owner, name, *parameters) }.getOrNull()

    fun getDeclaredField(owner: Class<*>, name: String): Field =
        fields.getOrPut("${owner.name}#$name") {
            owner.getDeclaredField(name).apply { isAccessible = true }
        }
}

internal const val ACTION_WRAPPER = "com.google.android.apps.photos.actionqueue.ActionWrapper"
internal val INT: Class<Int> = Integer.TYPE
internal val LONG: Class<Long> = java.lang.Long.TYPE
