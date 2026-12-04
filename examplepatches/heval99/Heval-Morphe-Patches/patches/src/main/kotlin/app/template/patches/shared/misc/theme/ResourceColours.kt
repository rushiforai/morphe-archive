package app.template.patches.shared.misc.theme

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import org.w3c.dom.Element

// Helpers shared by the build-time colour patches ("Accent colours", "Material You backgrounds"): they may
// both add files under the same qualifier (values-v31, values-night-v31), in either order, so a file one of them
// wrote is appended to by the other instead of failing.

private const val XML_HEAD = "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n"

/**
 * Checks (and optionally replaces) `<color>` values of [path]. [values] maps a name to (expected stock value,
 * new value; null only checks the stock value). A different stock value or a missing name fails the patch.
 */
internal fun ResourcePatchContext.recolourFile(path: String, values: Map<String, Pair<String, String?>>) {
    decode(path)
    val remaining = values.keys.toMutableSet()
    document(path).use { doc ->
        val nodes = doc.getElementsByTagName("color")
        for (index in 0 until nodes.length) {
            val node = nodes.item(index) as? Element ?: continue
            val name = node.getAttribute("name")
            val (stock, replacement) = values[name] ?: continue
            val current = node.textContent?.trim()
            if (current == null || current.opaqueColor() != stock.opaqueColor()) {
                throw PatchException("$path: $name is $current, expected $stock")
            }
            if (replacement != null) node.textContent = replacement
            remaining -= name
        }
    }
    if (remaining.isNotEmpty()) throw PatchException("$path: missing colors $remaining")
}

/** Creates [path] with [text]; never overwrites a file the app has or another patch wrote. */
internal fun ResourcePatchContext.writeNewResource(path: String, text: String) {
    // The decoded copy may not exist on disk yet, so ask the APK too.
    if (listDecodableFiles(path).isNotEmpty()) throw PatchException("$path already exists in the app")
    val file = get(path)
    if (file.exists()) throw PatchException("$path already exists")
    file.parentFile?.mkdirs()
    file.writeText(XML_HEAD + text)
}

/**
 * Adds `<color>` entries to [path]: appended when the file exists, either in the app (it does for values-v31, with
 * its m3 palette) or on disk because the other colour patch wrote it first, else created.
 */
internal fun ResourcePatchContext.addColours(path: String, colours: Map<String, String>) {
    if (colours.isEmpty()) return
    val onDisk = get(path).exists()
    if (!onDisk && listDecodableFiles(path).isEmpty()) {
        writeNewResource(path, colours.entries.joinToString("\n", "<resources>\n", "\n</resources>\n") {
            "    <color name=\"${it.key}\">${it.value}</color>"
        })
        return
    }
    if (!onDisk) decode(path)
    document(path).use { doc ->
        val root = doc.documentElement ?: throw PatchException("$path has no root element")
        val present = doc.getElementsByTagName("color").let { nodes ->
            (0 until nodes.length).map { (nodes.item(it) as Element).getAttribute("name") }.toSet()
        }
        colours.forEach { (name, value) ->
            if (name in present) throw PatchException("$path: $name already has a value")
            root.appendChild(doc.createElement("color").apply {
                setAttribute("name", name)
                textContent = value
            })
        }
    }
}
