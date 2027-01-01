package me.toidicakhia.patches.calc991

import app.morphe.patcher.patch.*
import me.toidicakhia.patches.shared.Constants.CALC991_APKS_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.CALC991_COMPATIBILITY
import org.w3c.dom.Element

private const val PATCH_NAME = "Calc991 Hide rate and feedback rows"
private const val DRAWER_HEADER_LAYOUT = "res/layout/nav_header.xml"

/**
 * Drawer header labels in 7.8.4.99: `@string/cycle_middleware_constant_beautifier`
 * ("Feedback", 0x7f140b13) and `@string/innovator_platform_certifier_converter`
 * ("Rate the app", 0x7f141473). The XML DOM exposes resource references by name;
 * keep the hex IDs as a fallback for raw-ID representations.
 */
private val HIDDEN_ROW_TEXT_MATCHERS = listOf(
    "cycle_middleware_constant_beautifier",
    "innovator_platform_certifier_converter",
    "7f140b13",
    "7f141473",
)

/**
 * `res/layout/nav_header.xml` holds the five-column drawer header row:
 * Upgrade, Sound, Feedback, Share, Rate the app (each a vertical LinearLayout
 * with an icon and a label; the Upgrade column is already hidden for premium
 * accounts). Both hidden views stay in the layout so other screens that bind
 * them via findViewById (the calculation details activity and the rate dialog
 * helper) keep working; only their visibility is set to `gone`.
 */
@Suppress("unused")
val calc991HideDrawerRateFeedbackRowsPatch = patch(
    name = "Hide rate and feedback rows",
    description = "Hides the \"Rate the app\" and \"Feedback\" buttons in the calculator drawer header while keeping " +
        "the views in the layout so other screens that bind them keep working.",
    default = true,
) {
    compatibleWith(CALC991_COMPATIBILITY, CALC991_APKS_COMPATIBILITY)
    dependsOn(pairIpBypassPatch)

    execute {
        document(DRAWER_HEADER_LAYOUT).use { layout ->
            val rows = findHeaderRows(layout.documentElement)
            if (rows.size != 5) {
                throw PatchException("$PATCH_NAME: expected 5 drawer header rows, found ${rows.size}")
            }
            val hidden = mutableListOf<Int>()
            for (row in rows) {
                val text = rowTextValue(row)
                if (HIDDEN_ROW_TEXT_MATCHERS.any { text.contains(it, ignoreCase = true) }) {
                    hideRow(row)
                    hidden.add(rows.indexOf(row))
                }
            }
            if (hidden.size != 2) {
                throw PatchException(
                    "$PATCH_NAME: expected to match 2 Rate/Feedback rows by text, matched $hidden; " +
                        "row texts: ${rows.map { rowTextValue(it) }}",
                )
            }
        }
    }
}

/** Returns the five vertical LinearLayout columns under the drawer header row. */
private fun findHeaderRows(root: Element?): List<Element> {
    val rowContainer = firstChildElement(root, "LinearLayout") ?: return emptyList()
    return directChildElements(rowContainer, "LinearLayout")
}

private fun firstChildElement(parent: Element?, tagName: String): Element? {
    if (parent == null) return null
    for (index in 0 until parent.childNodes.length) {
        val child = parent.childNodes.item(index) as? Element ?: continue
        if (child.tagName == tagName) return child
    }
    return null
}

private fun directChildElements(parent: Element, tagName: String): List<Element> {
    val result = mutableListOf<Element>()
    for (index in 0 until parent.childNodes.length) {
        val child = parent.childNodes.item(index) as? Element ?: continue
        if (child.tagName == tagName) result.add(child)
    }
    return result
}

private fun rowTextValue(row: Element): String {
    for (index in 0 until row.childNodes.length) {
        val child = row.childNodes.item(index) as? Element ?: continue
        if (child.tagName == "com.google.android.material.textview.MaterialTextView") {
            return child.getAttribute("android:text")
        }
    }
    return ""
}

private fun hideRow(row: Element) {
    row.setAttribute("android:visibility", "gone")
}
