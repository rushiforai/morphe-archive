package app.zaxor.patches.capcut.pro

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import org.w3c.dom.Element

internal fun MutableMethod.replaceWithReturnBoolean(value: Boolean) {
    val v = if (value) 1 else 0
    addInstructions(
        0,
        """
            const/4 v0, 0x$v
            return v0
        """.trimIndent(),
    )
}

internal fun Element.stripPermissionsWhere(predicate: (String) -> Boolean): List<String> {
    val removed = mutableListOf<String>()
    val nodes = getElementsByTagName("uses-permission")
    for (i in nodes.length - 1 downTo 0) {
        val el = nodes.item(i) as? Element ?: continue
        val name = el.getAttribute("android:name")
        if (predicate(name)) {
            el.parentNode?.removeChild(el)
            removed.add(name)
        }
    }
    return removed
}

internal fun Element.disableComponentsByName(vararg names: String): Int {
    val targetSet = names.toSet()
    var count = 0
    for (tag in listOf("activity", "service", "receiver", "provider")) {
        val nodes = getElementsByTagName(tag)
        for (i in 0 until nodes.length) {
            val el = nodes.item(i) as? Element ?: continue
            val name = el.getAttribute("android:name")
            if (name in targetSet) {
                el.setAttribute("android:enabled", "false")
                count++
            }
        }
    }
    return count
}

internal object LocaleUtils {
    fun parseTargetLocales(input: String?, defaultLocales: Set<String>): Set<String> {
        if (input.isNullOrBlank()) return defaultLocales
        val parsed = input.split(',', ';', ' ')
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
            .toSet()
        return if (parsed.isEmpty()) defaultLocales else parsed
    }

    fun isLocaleMatch(fileNameWithoutExt: String, selectedLocales: Set<String>): Boolean {
        val norm = fileNameWithoutExt.lowercase().replace('_', '-')
        if (norm in selectedLocales) return true
        val base = norm.substringBefore('-')
        return base in selectedLocales
    }

    fun formatBytes(bytes: Long): String {
        if (bytes < 1024) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024) return "%.1f KB".format(kb)
        val mb = kb / 1024.0
        return "%.2f MB".format(mb)
    }
}

