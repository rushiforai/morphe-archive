package io.github.kvmy666.gboardplus.patches

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import io.github.kvmy666.gboardplus.patches.shared.Constants
import io.github.kvmy666.gboardplus.patches.shared.GBP_SETTINGS_TARGET_PACKAGE
import io.github.kvmy666.gboardplus.patches.shared.SETTINGS_MODE_CATEGORY
import io.github.kvmy666.gboardplus.patches.shared.SETTINGS_MODE_LEGACY
import io.github.kvmy666.gboardplus.patches.shared.addActivity
import io.github.kvmy666.gboardplus.patches.shared.addHeaderPreference

/** The Activity a full install declares and the Gboard+ entry opens there. */
const val ACTIVITY_CLASS = "io.github.kvmy666.gboardplus.extension.settings.GbpSettingsActivity"

/**
 * Adds a Gboard+ entry to Gboard's settings and declares the full-install Activity.
 *
 * The entry is the FIRST row above every stock section in both settings resources (the category
 * layout and the legacy flat layout), carries the Gboard+ launcher icon, and targets the existing
 * `SettingsActivity` with the host action, so mount mode works without a manifest component.
 * The full-install Activity is still declared for installs where the manifest addition is
 * visible. Every step is idempotent: an existing Activity name or `gboardplus_settings` key makes
 * that step a no-op, so re-patching an already patched APK does not duplicate anything.
 */
val p1SettingsPatch: Patch = patch(
    name = null,
    description = "Adds the Gboard+ entry as the first row of Gboard's current and legacy settings " +
        "screens, with the Gboard+ icon, opening the mount-safe SettingsActivity host. Also " +
        "declares GbpSettingsActivity for full installs.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(p0ExtensionPatch, p0SignatureBypassPatch, p1SettingsHostPatch, p2IconsPatch)

    execute {
        document("AndroidManifest.xml").use { manifest ->
            addActivity(manifest, ACTIVITY_CLASS, GBP_SETTINGS_TARGET_PACKAGE)
        }

        document("res/xml/settings.xml").use { settings ->
            addHeaderPreference(settings, SETTINGS_MODE_CATEGORY)
        }

        document("res/xml/settings_legacy.xml").use { legacySettings ->
            addHeaderPreference(legacySettings, SETTINGS_MODE_LEGACY)
        }
    }
}
