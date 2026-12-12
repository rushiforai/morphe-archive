package app.morphe.extension.shared.patches.creations

import android.net.Uri
import java.lang.reflect.Method

/**
 * Depth-first search of a media item's features for an http(s) URL (MediaDisplayFeature → FifeUrl).
 */
internal object UrlSearch {
    private const val MAX_DEPTH = 4
    private val PLATFORM_PACKAGES = listOf("java.lang.", "android.os.")

    fun find(root: Any): String? = find(root, 0, HashSet())

    private fun find(node: Any?, depth: Int, visited: MutableSet<Any>): String? =
        when {
            node == null || depth > MAX_DEPTH || !visited.add(node) -> null
            node is String -> node.takeIf(MediaText::isHttpUrl)
            node is Uri -> node.toString().takeIf(MediaText::isHttpUrl)
            else -> fifeInText(node) ?: findInChildren(node, depth + 1, visited)
        }

    private fun fifeInText(node: Any): String? =
        runCatching {
                node
                    .toString()
                    .takeIf { it.contains("googleusercontent.com") }
                    ?.let(MediaText::fifeUrlIn)
            }
            .getOrNull()

    private fun findInChildren(node: Any, depth: Int, visited: MutableSet<Any>): String? =
        when {
            node is Iterable<*> -> node.firstNotNullOfOrNull { find(it, depth, visited) }
            node is Map<*, *> -> node.values.firstNotNullOfOrNull { find(it, depth, visited) }
            PLATFORM_PACKAGES.any(node.javaClass.name::startsWith) -> null
            else -> findInGetters(node, depth, visited) ?: findInFields(node, depth, visited)
        }

    private fun findInGetters(node: Any, depth: Int, visited: MutableSet<Any>): String? =
        node.javaClass.methods.asSequence().filter(::isUrlGetter).firstNotNullOfOrNull { method ->
            runCatching { find(method.invoke(node), depth, visited) }.getOrNull()
        }

    private fun findInFields(node: Any, depth: Int, visited: MutableSet<Any>): String? =
        node.javaClass.declaredFields.asSequence().firstNotNullOfOrNull { field ->
            runCatching {
                    field.isAccessible = true
                    find(field.get(node), depth, visited)
                }
                .getOrNull()
        }

    private fun isUrlGetter(method: Method): Boolean =
        method.parameterTypes.isEmpty() &&
            (method.returnType == String::class.java ||
                Uri::class.java.isAssignableFrom(method.returnType)) &&
            MediaText.isUrlGetterName(method.name)
}
