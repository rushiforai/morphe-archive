package app.strava.patches.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.strava.patches.shared.Constants.COMPATIBILITY_STRAVA
import org.w3c.dom.Element

@Suppress("unused")
val customAppNamePatch = resourcePatch(
    name = "Custom app name",
    description = "Renames Strava on the home screen and in the app drawer.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_STRAVA)

    val appName by stringOption(
        key = "appName",
        default = "Strava",
        title = "App name",
        description = "Name shown in the launcher and app drawer.",
        required = true,
    ) { !it.isNullOrBlank() }

    execute {
        document("res/values/strings.xml").use { doc ->
            val strings = doc.getElementsByTagName("string")
            val element = (0 until strings.length).map { strings.item(it) as Element }
                .firstOrNull { it.getAttribute("name") == "app_name" }
                ?: throw PatchException("app_name not found in res/values/strings.xml")
            element.textContent = appName!!.trim()
        }
    }
}

// Real arm64 phones load the libraries straight out of the APK. On an x86_64 emulator with ARM
// translation SoLoader probes lib/x86_64 first and dies with "couldn't find DSO to load".
@Suppress("unused")
val extractNativeLibsPatch = resourcePatch(
    name = "Extract native libraries",
    description = "Unpacks the ARM libraries to disk so Strava starts on x86_64 emulators with " +
        "ARM translation. Not needed on a phone; it only costs storage there.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_STRAVA)

    execute {
        document("AndroidManifest.xml").use { doc ->
            (doc.getElementsByTagName("application").item(0) as Element).setAttribute("android:extractNativeLibs", "true")
        }
    }
}
