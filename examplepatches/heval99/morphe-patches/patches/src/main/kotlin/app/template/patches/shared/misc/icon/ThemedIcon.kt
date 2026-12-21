package app.template.patches.shared.misc.icon

import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch

/**
 * "Themed icon" (2026-12-19 pilot): adds a `<monochrome>` layer to the app's adaptive launcher icons, so the
 * icon follows Android 13+ themed icons instead of staying in colour. The layer reuses the icon's own
 * foreground drawable, which only works when that foreground is a vector drawn in one colour on transparency
 * (the launcher uses the layer as an alpha mask): a coloured badge or a two-colour logo would become a solid
 * blob. So an icon is changed only when its foreground is a vector with a single fill colour, no gradients and
 * no strokes, and the patch fails when no icon qualifies (never a silent no-op). Icons that already have a
 * monochrome layer are left alone. Build-time only; without themed icons turned on, nothing looks different.
 */
internal fun themedIconPatch(compatibility: Compatibility) = resourcePatch(
    name = "Themed icon",
    description = "Lets the app icon follow Android's themed icons.",
) {
    compatibleWith(compatibility)

    execute {
        val added = addMonochromeLayers()
        if (added == 0) throw PatchException("No adaptive launcher icon with a one-colour vector foreground to theme")
    }
}

private val FOREGROUND = Regex("""<foreground\b[^>]*?android:drawable="@(drawable|mipmap)/([\w.]+)"""")
private val FILL = Regex("""android:fillColor="([^"]+)"""")

/** Adds the monochrome layers; returns how many icon files were changed. */
internal fun ResourcePatchContext.addMonochromeLayers(): Int {
    // Resources are decoded on request: only the anydpi icon folders are listed and read.
    val icons = (listDecodableFiles("res/mipmap-anydpi*/*.xml") + listDecodableFiles("res/drawable-anydpi*/*.xml")).distinct()
    var added = 0
    for (path in icons) {
        val text = get(path).readText()
        if (!text.contains("<adaptive-icon") || text.contains("<monochrome")) continue
        val match = FOREGROUND.find(text) ?: continue
        val (type, name) = match.destructured
        if (!isOneColourVector(type, name)) continue
        document(path).use { doc ->
            val root = doc.documentElement ?: throw PatchException("$path has no root element")
            root.appendChild(doc.createElement("monochrome").apply { setAttribute("android:drawable", "@$type/$name") })
        }
        added++
    }
    return added
}

/** True when every decoded XML of @[type]/[name] is a `<vector>` filled in one colour, without gradients or strokes. */
private fun ResourcePatchContext.isOneColourVector(type: String, name: String): Boolean {
    val sources = listDecodableFiles("res/$type*/$name.xml")
    if (sources.isEmpty()) return false
    val colours = mutableSetOf<String>()
    for (source in sources) {
        val vector = get(source).readText()
        if (!vector.contains("<vector") || vector.contains("<gradient") || vector.contains("strokeColor")) return false
        val fills = FILL.findAll(vector).map { it.groupValues[1].lowercase() }.toList()
        if (fills.isEmpty()) return false
        colours += fills
    }
    return colours.size == 1
}
