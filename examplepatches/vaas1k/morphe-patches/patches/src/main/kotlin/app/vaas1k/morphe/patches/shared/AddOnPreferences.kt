package app.vaas1k.morphe.patches.shared

import app.morphe.patcher.patch.resourceFile

private const val ADD_ON_PREFS_PATH = "morphe_addon_prefs.xml"
private const val EMPTY_ADD_ON_PREFS = "<morphe-add-on-preferences>\n</morphe-add-on-preferences>\n"

/**
 * Appends a `<screen ...>` preference block into `morphe_addon_prefs.xml` so the official
 * Morphe settings patch merges it into Morphe settings.
 */
internal fun appendAddOnPreferences(screenXml: String) {
    val prefs = resourceFile(ADD_ON_PREFS_PATH)
    val declarations = if (prefs.exists()) prefs.readText() else EMPTY_ADD_ON_PREFS
    val trimmed = screenXml.trim()
    prefs.writeText(
        declarations.replace(
            "</morphe-add-on-preferences>",
            "    $trimmed\n</morphe-add-on-preferences>"
        )
    )
}
