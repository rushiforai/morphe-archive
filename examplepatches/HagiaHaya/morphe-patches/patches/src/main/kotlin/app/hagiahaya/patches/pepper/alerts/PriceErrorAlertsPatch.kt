package app.hagiahaya.patches.pepper.alerts

import app.hagiahaya.patches.pepper.api.pepperApiPatch
import app.hagiahaya.patches.pepper.settings.PepperApplicationOnCreateFingerprint
import app.hagiahaya.patches.pepper.settings.addPatchedFeature
import app.hagiahaya.patches.pepper.settings.settingsPatch
import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_PEPPER_SITES
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/pepper/PriceErrorAlertsPatch;"

private const val ALARM_RECEIVER = "app.hagiahaya.extension.pepper.PriceErrorAlarmReceiver"

/**
 * Adds the receiver of the alarm that wakes the app up to check for price errors in the background.
 */
private val priceErrorAlertsResourcePatch = patch {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("application").single().appendChild("receiver") {
                setAttribute("android:name", ALARM_RECEIVER)
                setAttribute("android:exported", "false")
            }
        }
    }
}

@Suppress("unused")
val priceErrorAlertsPatch = patch(
    name = "Price error alerts",
    description = "Adds a setting to get a notification of new deals with a discount of at least 70 to 95%, " +
        "such as price errors. Checks every 10 minutes, also in the background.",
    default = true
) {
    compatibleWith(*COMPATIBILITY_PEPPER_SITES)

    dependsOn(settingsPatch, pepperApiPatch, priceErrorAlertsResourcePatch)

    extendWith("extensions/extension.mpe")

    execute {
        requireExtensionMethods(EXTENSION_CLASS, "initialize")

        addPatchedFeature("priceErrorAlerts")

        PepperApplicationOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->initialize(Landroid/app/Application;)V"
        )
    }
}
