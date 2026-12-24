package app.template.patches.hamropatro.manifest

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_HAMRO_PATRO

@Suppress("unused")
val unexportSplashActivityPatch = patch(
    name = "Unexport splash activity",
    description = "Sets SplashActivity exported to false. It has no intent filter, so " +
        "same-app explicit intents still reach it.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMRO_PATRO)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("application").single()
                .elementByAttribute("android:name", "com.hamropatro.activities.SplashActivity")
                .setAttribute("android:exported", "false")
        }
    }
}
