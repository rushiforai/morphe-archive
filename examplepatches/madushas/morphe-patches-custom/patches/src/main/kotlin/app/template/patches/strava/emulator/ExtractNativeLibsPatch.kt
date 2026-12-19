package app.template.patches.strava.emulator

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element
import app.template.patches.strava.shared.COMPATIBILITY_STRAVA
import app.template.patches.strava.shared.*

/**
 * Flips `android:extractNativeLibs` to true on the application element.
 *
 * Strava ships `extractNativeLibs="false"` with ARM-only libraries. Real arm64
 * devices load the DSOs straight out of the APK; on an x86_64 emulator with ARM
 * translation the installer picks arm64 as `primaryCpuAbi`, but SoLoader probes
 * `base.apk!/lib/x86_64` first and the extracted `lib/arm64` directory stays
 * empty — the app dies at startup with "couldn't find DSO to load". Extraction
 * makes the installer unpack the arm64 libraries where SoLoader looks. On real
 * devices it only costs disk space, hence expert-only.
 */
@Suppress("unused")
val stravaExtractNativeLibsPatch = resourcePatch(
    name = "Extract native libraries (emulator support)",
    description = "Flips android:extractNativeLibs to true so the ARM-only libraries are " +
        "unpacked to disk. Required to run Strava on x86_64 emulators with ARM " +
        "translation (otherwise it dies at startup with 'couldn't find DSO to load'). " +
        "On real devices it only costs disk space.",
    default = false,
) {
    category("Misc")
    compatibleWith(COMPATIBILITY_STRAVA)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as Element
            val attr = application.attributes?.getNamedItem("android:extractNativeLibs")
            if (attr == null) {
                application.setAttribute("android:extractNativeLibs", "true")
            } else {
                attr.nodeValue = "true"
            }
        }
    }
}
