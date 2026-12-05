package app.template.patches.peptiq

import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_PEPTIQ
import org.w3c.dom.Element

/**
 * Disables PeptIQ's Expo OTA updates so the app keeps the patched embedded
 * bundle instead of downloading a fresh one from the server.
 *
 * PeptIQ ships as an Expo app that checks for OTA updates on every launch and
 * swaps in the server bundle, which would undo any bundle patch. This patch
 * rewrites the manifest so the update check never runs and the update URL is
 * unreachable.
 */
@Suppress("unused")
val peptiqDisableUpdatesPatch = resourcePatch(
    name = "PeptIQ Disable OTA Updates",
    description = "Disables Expo OTA updates so PeptIQ keeps the patched embedded bundle.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PEPTIQ)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            val metaData = manifest.getElementsByTagName("meta-data")
            for (i in 0 until metaData.length) {
                val element = metaData.item(i) as? Element ?: continue
                when (element.getAttribute("android:name")) {
                    "expo.modules.updates.EXPO_UPDATES_CHECK_ON_LAUNCH" ->
                        element.setAttribute("android:value", "NEVER")
                    "expo.modules.updates.EXPO_UPDATE_URL" ->
                        element.setAttribute("android:value", "http://127.0.0.1/")
                }
            }
        }
    }
}
