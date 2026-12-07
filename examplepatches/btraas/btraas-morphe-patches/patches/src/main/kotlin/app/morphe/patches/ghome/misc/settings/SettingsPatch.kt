package app.morphe.patches.ghome.misc.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.all.misc.resources.AppLocale
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.all.misc.resources.setAddResourceLocale
import app.morphe.patches.ghome.misc.extension.sharedExtensionPatch
import org.w3c.dom.Element

private const val SETTINGS_ACTIVITY = "app.morphe.extension.ghome.settings.MorpheSettingsActivity"

/** The camera settings screen. Its Video History page gets a Morphe entry. */
internal object CloudDeviceSettingsOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/chromecast/app/settings/device/CloudDeviceSettingsActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/** The newer camera settings screen (also home settings). Its Video History page gets the entry too. */
internal object HomeSettingsOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/chromecast/app/homemanagement/settings/HomeSettingsActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/** Declares the Morphe settings screen. */
private val settingsResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            application.appendChild(document.createElement("activity").apply {
                setAttribute("android:name", SETTINGS_ACTIVITY)
                setAttribute("android:exported", "false")
                setAttribute("android:label", "Saved on this device")
                setAttribute("android:theme", "@android:style/Theme.DeviceDefault.DayNight")
            })
        }
    }
}

/**
 * Morphe settings, per camera: a "Saved on this device (Morphe)" entry on each camera's
 * Video History settings page opens that camera's settings.
 */
val settingsPatch = bytecodePatch {
    dependsOn(sharedExtensionPatch, addResourcesPatch, settingsResourcePatch)

    execute {
        // English only so far. Strings: addresources/values/ghome/strings.xml.
        setAddResourceLocale(listOf(AppLocale("", "")))
        addAppResources("ghome")

        // At the start: onCreate reuses the "this" register later. The extension waits until
        // the screen is set up.
        // A range invoke: in a method with many registers, p0 is past v15.
        listOf(CloudDeviceSettingsOnCreateFingerprint, HomeSettingsOnCreateFingerprint).forEach {
            it.method.addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, Lapp/morphe/extension/ghome/settings/VideoHistoryEntry;->onCreate(Landroid/app/Activity;)V"
            )
        }
    }
}
