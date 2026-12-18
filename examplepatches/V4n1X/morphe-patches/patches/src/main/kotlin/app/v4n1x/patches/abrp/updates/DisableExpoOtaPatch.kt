package app.v4n1x.patches.abrp.updates

import app.morphe.patcher.patch.resourcePatch
import app.v4n1x.patches.abrp.shared.Constants.COMPATIBILITY_ABRP
import app.v4n1x.patches.abrp.shared.requireMetaDataElement
import app.v4n1x.patches.abrp.shared.setAndroidAttribute

private const val EXPO_UPDATES_ENABLED = "expo.modules.updates.ENABLED"

/**
 * ABRP ships its JavaScript application in `assets/index.android.bundle` and uses
 * expo-updates to download a newer bundle from update.abetterrouteplanner.com on launch.
 * Without disabling expo-updates, any bundle-level patch would be replaced by an OTA
 * bundle on the next start.
 */
@Suppress("unused")
val disableExpoOtaPatch = resourcePatch(
    name = "Disable expo-updates",
    description = "Stops ABRP from downloading OTA JavaScript bundles over the embedded one. " +
        "Required for patches that change assets/index.android.bundle.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ABRP)

    execute {
        document("AndroidManifest.xml").use { document ->
            document.requireMetaDataElement(EXPO_UPDATES_ENABLED)
                .setAndroidAttribute("value", "false")
        }
    }
}
