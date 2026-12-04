package app.template.patches.runna.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.template.patches.runna.shared.Constants.COMPATIBILITY_RUNNA
import org.w3c.dom.Element



/**
 * Renames the launcher label via the `runnaAppName` build-time option.
 *
 * Port of the Strava bundle's "Custom app name": the launcher label comes from
 * `res/values/strings.xml`'s `app_name` string (verified: line 133, "Runna").
 * ARSC table surgery is not needed. Off by default: an empty option changes
 * nothing.
 */
@Suppress("unused")
val runnaBrandingPatch = patch(
    name = "Custom app name",
    description = "Renames the Runna app on your home screen (Settings > Apps) to the " +
        "value of the runnaAppName option. Leave the option empty to keep the " +
        "original name.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_RUNNA)
    category("Tools")

    val appName by stringOption(
        key = "runnaAppName",
        title = "Custom launcher name",
        description = "The app name shown in the launcher and app drawer. Empty = keep \"Runna\".",
        default = "",
    )

    execute {
        val chosen = appName?.trim().orEmpty()
        if (chosen.isEmpty()) {
            println("Branding: runnaAppName empty — keeping the original label")
            return@execute
        }
        var renamed = false
        document("res/values/strings.xml").use { doc ->
            val strings = doc.getElementsByTagName("string")
            for (i in 0 until strings.length) {
                val el = strings.item(i) as? Element ?: continue
                if (el.getAttribute("name") == "app_name") {
                    el.textContent = chosen
                    renamed = true
                    break
                }
            }
        }
        if (!renamed) {
            throw PatchException("Branding: app_name string not found — re-audit res/values/strings.xml")
        }
        println("Branding: app_name -> \"$chosen\"")
    }
}
