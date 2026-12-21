package app.template.patches.strava.settings


import app.template.patches.shared.patchLog
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.strava.shared.COMPATIBILITY_STRAVA
import org.w3c.dom.Element

/**
 * The resource half of the feature-switch panel: declares the screen.
 *
 * The panel itself needs no bytecode hook. Every switch it edits is written into
 * the Morphe namespace of the app's own preferences, which the read wrapper
 * installed by its own dependency consults before the app's value —
 * so an override is authoritative and Strava's server sync cannot undo it.
 * That is also why this patch depends on the internal-tools one.
 *
 * The activity is declared `exported=false`: it is opened from Morphe Settings
 * like every other Morphe screen, and there is nothing an outside app should
 * poke at.
 */
@Suppress("unused")
val featureSwitchPanelPatch = resourcePatch(
    name = "Feature switches (Morphe settings)",
    description = "Lists Strava's own feature switches with their shipped names and " +
        "descriptions. Turn one on to expose a feature the app ships behind a server " +
        "flag, or turn one off to remove one, in Morphe Settings. Overrides win over " +
        "anything the server sends.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_STRAVA)
    dependsOn(featureSwitchOverridesPatch)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as Element
            val activity = doc.createElement("activity")
            activity.setAttribute(
                "android:name",
                "app.template.extension.extension.StravaFeatureSwitchActivity",
            )
            activity.setAttribute("android:label", "Feature switches")
            activity.setAttribute("android:exported", "false")
            application.appendChild(activity)
            patchLog("Feature switches: panel activity declared")
        }
    }
}