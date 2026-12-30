package app.template.patches.easylauncher.font

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_EASYLAUNCHER
import org.w3c.dom.Element

private const val PATCH = "Larger font sizes"
private const val ARRAYS = "res/values/arrays.xml"
internal const val EASYLAUNCHER_FONT_LABELS = "font_scale_override_entries"
internal const val EASYLAUNCHER_FONT_VALUES = "font_scale_override_entry_values"

/** The added choices: label to scale. Stock ends at "Largest (+30%)", 1.3. */
internal val EASYLAUNCHER_FONT_SIZES = listOf("Extra large (+50%)" to "1.5", "Maximum (+75%)" to "1.75")

// 2026-12-24, 1.10.37: the Font size setting is a list preference over these two arrays. The app parses the stored value
// with parseFloat and multiplies it with the system's own font scale, without a limit. Labels exist in English only.
@Suppress("unused")
val largerFontSizesPatch = resourcePatch(
    name = PATCH,
    description = "Adds two larger choices to the font size setting.",
) {
    compatibleWith(COMPATIBILITY_EASYLAUNCHER)

    execute {
        document(ARRAYS).use { doc ->
            val all = doc.getElementsByTagName("*").let { list -> (0 until list.length).map { list.item(it) as Element } }
            fun items(name: String): Pair<Element, List<Element>> {
                val array = all.singleOrNull { it.getAttribute("name") == name }
                    ?: throw PatchException("$PATCH: expected one array $name in $ARRAYS")
                return array to all.filter { it.parentNode == array && it.tagName == "item" }
            }

            val (labels, stockLabels) = items(EASYLAUNCHER_FONT_LABELS)
            val (values, stockValues) = items(EASYLAUNCHER_FONT_VALUES)
            // The decoder may write a text that looks like a number in quotes or behind an escape; the new ones copy that.
            val number = Regex("""\d+(\.\d+)?""")
            val scales = stockValues.map { number.find(it.textContent)?.value?.toFloatOrNull() }
            // A label and its value share their position, and the new sizes must be the largest.
            if (scales.isEmpty() || stockLabels.size != scales.size || scales.any { it == null || it >= EASYLAUNCHER_FONT_SIZES.first().second.toFloat() }) {
                throw PatchException("$PATCH: ${stockLabels.size} labels for the sizes ${stockValues.map { it.textContent }} in $ARRAYS")
            }
            val written = stockValues.last().textContent
            for ((label, value) in EASYLAUNCHER_FONT_SIZES) {
                labels.appendChild(doc.createElement("item").apply { textContent = label })
                values.appendChild(doc.createElement("item").apply { textContent = number.replace(written, value) })
            }
        }
    }
}
