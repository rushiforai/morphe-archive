package app.template.patches.hamropatro.manifest

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_HAMRO_PATRO

@Suppress("unused")
val unexportLiveActivityPatch = patch(
    name = "Unexport live activity",
    description = "Sets LiveActivitySingle exported to false. It has no intent filter, so " +
        "same-app explicit intents still reach it.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMRO_PATRO)

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("application").single().elementByAttribute(
                "android:name",
                "com.hamropatro.hamrolivekit.live_stream.activity.LiveActivitySingle",
            ).setAttribute("android:exported", "false")
        }
    }
}
