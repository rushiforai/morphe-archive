package app.hagiahaya.patches.pepper.settings

import app.hagiahaya.patches.shared.requireExtensionMethods
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.returnEarly

private const val SETTINGS_CLASS = "Lapp/hagiahaya/extension/pepper/settings/Settings;"

private const val PATCHED_FEATURES_CLASS = "Lapp/hagiahaya/extension/pepper/settings/PatchedFeatures;"

private const val SETTINGS_ACTIVITY = "app.hagiahaya.extension.pepper.settings.SettingsActivity"

private const val SETTINGS_ICON = "hagiahaya_ic_settings"

private val settingsResourcePatch = patch {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("application").single().appendChild("activity") {
                setAttribute("android:name", SETTINGS_ACTIVITY)
                setAttribute("android:exported", "false")
            }
        }

        // The settings tint the icons of their own entries only, so tint a copy of the icon alike.
        resourceFile("res/drawable/ic_settings.xml").copyTo(resourceFile("res/drawable/$SETTINGS_ICON.xml"), overwrite = true)
        resourceXml("res/drawable/$SETTINGS_ICON.xml").use { icon ->
            icon.root.setAttribute("android:tint", "@color/graphic_translucent_secondary")
        }

        // The settings list the screen of each preferences file, so this adds an entry
        // below "Customize experience", which opens the settings of the patches.
        resourceXml("res/xml/preferences_application.xml").use { preferences ->
            preferences.root.appendChild("androidx.preference.Preference") {
                setAttribute("android:key", "hagiahaya_patches")
                setAttribute("android:title", "HagiaHaya Patches")
                setAttribute("android:icon", "@drawable/$SETTINGS_ICON")
                appendChild("intent") {
                    setAttribute("android:targetPackage", packageMetadata.packageName)
                    setAttribute("android:targetClass", SETTINGS_ACTIVITY)
                }
            }
        }
    }
}

/**
 * Adds the settings of the patches to the settings of Pepper.
 * Patches with settings depend on it and call [addPatchedFeature].
 */
internal val settingsPatch = patch {
    dependsOn(settingsResourcePatch)

    extendWith("extensions/extension.mpe")

    execute {
        requireExtensionMethods(SETTINGS_CLASS, "initialize")

        PepperApplicationOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $SETTINGS_CLASS->initialize(Landroid/content/Context;)V"
        )
    }
}

/**
 * Shows the settings of a patch on the settings screen.
 *
 * @param name The name of the method of PatchedFeatures for the patch.
 */
internal fun addPatchedFeature(name: String) {
    requireExtensionMethods(PATCHED_FEATURES_CLASS, name)

    Fingerprint(
        definingClass = PATCHED_FEATURES_CLASS,
        name = name,
    ).method.returnEarly(true)
}
