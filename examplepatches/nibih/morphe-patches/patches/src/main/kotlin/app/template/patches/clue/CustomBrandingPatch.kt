package app.template.patches.clue

import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.template.patches.shared.Constants.CLUE_COMPATIBILITY
import org.w3c.dom.Element

/**
 * Replaces Clue's launcher/application label with a custom (e.g. discreet) name.
 */
@Suppress("unused")
val clueCustomBrandingPatch = resourcePatch(
    name = "Custom app name",
    description = "Changes Clue's launcher and app name (e.g. to a discreet label like Journal or Notes).",
    default = false,
) {
    compatibleWith(CLUE_COMPATIBILITY)

    val appName by stringOption(
        key = "appName",
        default = "Journal",
        title = "App name",
        description = "Custom name displayed in the launcher and app list.",
        required = true,
    ) { !it.isNullOrBlank() }

    execute {
        val label = appName?.trim()?.takeIf { it.isNotEmpty() } ?: return@execute

        document("AndroidManifest.xml").use { doc ->
            val appNode = doc.getElementsByTagName("application").item(0) as? Element
            appNode?.setAttribute("android:label", label)

            val activities = doc.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val act = activities.item(i) as? Element ?: continue
                val name = act.getAttribute("android:name")
                if (name == "com.helloclue.ui.MainActivity" || name == ".ui.MainActivity") {
                    act.setAttribute("android:label", label)
                }
            }
        }
    }
}
