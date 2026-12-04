package app.template.patches.runna.shared

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.runna.shared.Constants.COMPATIBILITY_RUNNA
import org.w3c.dom.Element



/**
 * Flips `android:extractNativeLibs` to true on the application element.
 *
 * Runna ships `extractNativeLibs="false"` and ARM-only native libraries (the
 * APKCUBE container has no x86_64 split). On a real arm64 device SoLoader loads
 * the DSOs straight out of the APK and everything works. On an x86_64 emulator
 * with ARM translation the installer picks arm64 as `primaryCpuAbi`, but
 * SoLoader's `DirectApkSoSource` probes `base.apk!/lib/x86_64` first and the
 * extracted `lib/arm64` directory is empty because nothing was ever extracted —
 * the app dies at React startup with "couldn't find DSO to load:
 * libreactnative.so".
 *
 * With extraction enabled the installer unpacks the arm64 libraries to the app's
 * native lib dir, where SoLoader's `ApplicationSoSource` finds them and the
 * ARM translation layer loads them. Costs ~60 MB of disk on real devices, which
 * is why this is an expert-only patch.
 */
@Suppress("unused")
val extractNativeLibsPatch = patch(
    name = "Extract native libraries (emulator support)",
    description = "Flips android:extractNativeLibs to true so the ARM-only libraries are " +
        "unpacked to disk. Required to run Runna on x86_64 emulators with ARM " +
        "translation (otherwise it dies at React startup with 'couldn't find DSO to " +
        "load: libreactnative.so'). On real devices it only costs disk space.",
    default = false,
) {
    category("Misc")
    compatibleWith(COMPATIBILITY_RUNNA)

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
