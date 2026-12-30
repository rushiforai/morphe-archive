package app.template.patches.fishingpoints.menu

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_FISHINGPOINTS
import org.w3c.dom.Element
import org.w3c.dom.Node

private const val PATCH = "Hide menu entries"
internal const val FISHINGPOINTS_DRAWER = "fragment_navigation_drawer3.xml"

/** A side menu entry "Hide menu entries" can remove: its view id and its option. Map and Settings always stay. */
private class HideableEntry(val id: String, key: String, title: String, default: Boolean = false, val forecast: Boolean = false) {
    val option = booleanOption(
        key = key,
        default = default,
        title = "Hide $title",
        description = "Removes $title from the side menu.",
        required = true,
    )
}

private val HIDEABLE_ENTRIES = listOf(
    HideableEntry("divLocations", "hideLocations", "Locations"),
    HideableEntry("divCatches", "hideCatches", "Catches"),
    HideableEntry("divFishActivity", "hideFishActivity", "Fish activity", forecast = true),
    HideableEntry("divMarine", "hideMarine", "Marine", forecast = true),
    HideableEntry("divTides", "hideTides", "Tides", forecast = true),
    HideableEntry("divWeather", "hideWeather", "Weather", forecast = true),
    HideableEntry("divSolunar", "hideSolunar", "Solunar", forecast = true),
    HideableEntry("divAbout", "hideAbout", "About", default = true),
)

private fun Element.previousElement(): Element? =
    generateSequence(previousSibling) { node: Node -> node.previousSibling }.filterIsInstance<Element>().firstOrNull()

// 2026-12-23, 4.8.3: the entries stay in the layout, only gone. The drawer looks each one up and uses it, and its code
// changes the visibility of the debug and river data entries only.
@Suppress("unused")
val hideMenuEntriesPatch = resourcePatch(
    name = PATCH,
    description = "Hides the entries you choose from the side menu.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FISHINGPOINTS)
    HIDEABLE_ENTRIES.forEach { it.option() }

    execute {
        val hidden = HIDEABLE_ENTRIES.filter { it.option.value == true }
        if (hidden.isEmpty()) {
            throw PatchException("$PATCH: no entry is chosen; turn on at least one option or leave the patch off")
        }
        document("res/layout/$FISHINGPOINTS_DRAWER").use { xml ->
            val views = xml.getElementsByTagName("*").let { list -> (0 until list.length).map { list.item(it) as Element } }
            fun entry(id: String) = views.singleOrNull { it.getAttribute("android:id").substringAfter('/') == id }
                ?: throw PatchException("$PATCH: expected one $id in $FISHINGPOINTS_DRAWER")
            val gone = hidden.map { entry(it.id) }.toMutableList()
            // With every forecast gone, their title and the line above it would stand alone.
            if (HIDEABLE_ENTRIES.filter { it.forecast }.all { it in hidden }) {
                val title = entry("divFishActivity").previousElement()
                val line = title?.previousElement()
                if (title?.tagName != "TextView" || line?.tagName != "View") {
                    throw PatchException("$PATCH: the forecast title and its line were not found in $FISHINGPOINTS_DRAWER")
                }
                gone += listOf(title, line)
            }
            gone.forEach { it.setAttribute("android:visibility", "gone") }
        }
    }
}
