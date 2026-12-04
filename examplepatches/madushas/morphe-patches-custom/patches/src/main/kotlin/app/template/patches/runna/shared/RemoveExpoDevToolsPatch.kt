package app.template.patches.runna.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.runna.shared.Constants.COMPATIBILITY_RUNNA
import org.w3c.dom.Element



private const val MANIFEST = "AndroidManifest.xml"

/**
 * `expo-development-client` deep links the production MainActivity still
 * declares (verified in the 8.63.0 manifest: one `expo-development-client`
 * host with the `com.runbuddy.staging`, `com.runbuddy.dev` and
 * `com.runbuddy.prod` schemes).
 *
 * These are leftover Expo dev-client wiring: they make the production app a
 * handler for development-client URIs and pair with the devmenu/devlauncher
 * modules still present in the dex. Removing the data elements takes the app
 * out of that surface without touching the launcher intent filter.
 */
@Suppress("unused")
val removeExpoDevToolsPatch = patch(
    name = "Remove Expo dev tools",
    description = "Strips the leftover expo-development-client deep links (staging/dev/" +
        "prod schemes) from the production app, so it no longer advertises itself as " +
        "an Expo development client.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RUNNA)
    category("Tools")

    execute {
        var removed = 0
        document(MANIFEST).use { doc ->
            val datas = doc.getElementsByTagName("data")
            // Collect first: removing while iterating a live NodeList skips nodes.
            val victims = (0 until datas.length)
                .mapNotNull { datas.item(it) as? Element }
                .filter { it.getAttribute("android:host") == "expo-development-client" }
            for (data in victims) {
                (data.parentNode as? Element ?: continue).removeChild(data)
                removed++
            }
        }
        if (removed != 3) {
            throw PatchException(
                "Expo dev tools: expected 3 expo-development-client data elements, " +
                    "found and removed $removed — manifest layout changed, re-audit."
            )
        }
    }
}
