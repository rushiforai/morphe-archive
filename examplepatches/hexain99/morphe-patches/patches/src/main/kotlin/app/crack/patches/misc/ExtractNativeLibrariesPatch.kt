package app.crack.patches.misc

import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

/**
 * Crack loads its native libraries straight from the APK. On an x86_64 emulator that translates arm64,
 * SoLoader then looks under `lib/x86_64` in the APK and the app dies at launch with
 * "couldn't find DSO to load: libreactnative.so". With extraction on, Android unpacks the arm64
 * libraries into the app's native library directory, where SoLoader finds them.
 */
@Suppress("unused")
val extractNativeLibrariesPatch = patch(
    name = "Extract native libraries",
    description = "Unpacks native libraries at install for arm64-translating x86_64 emulators.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CRACK)
    category("Developer")

    dependsOn(palacePatch)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            application.setAttribute("android:extractNativeLibs", "true")
        }
    }
}
