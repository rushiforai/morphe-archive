package app.template.patches.weathermaster

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_WEATHERMASTER
import app.template.patches.shared.Constants.COMPATIBILITY_WEATHERMASTER_PLAY
import app.template.patches.shared.addComponent
import app.template.patches.shared.allowPackageVisibility

private const val EXTENSION = "Lapp/template/extension/weathermaster/WeatherMasterBridge;"

// Shared with the Niagara patch through the extension (BridgeConstants.java).
private const val SERVICE_CLASS = "app.template.extension.weathermaster.WeatherBridgeService"
private const val ACTION_BIND = "app.template.extension.bridge.action.WEATHER_BRIDGE"
private const val NIAGARA_PACKAGE = "bitpit.launcher"

@Suppress("unused")
val weatherMasterBroadcastPatch = patch(
    name = "WeatherMaster weather broadcast",
    description = "Shares the default location's weather with the patched Niagara Launcher. " +
        "After every refresh (background updates and in-app) a broadcast tells Niagara there " +
        "is new data, and Niagara pulls it over an AIDL service. Requires the " +
        "\"WeatherMaster weather source\" patch applied to Niagara Launcher.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEATHERMASTER, COMPATIBILITY_WEATHERMASTER_PLAY)

    extendWith("extensions/extension.mpe")

    execute {
        // AIDL service Niagara binds to, and visibility of Niagara so the service can check
        // who is calling it and the broadcast can reach it.
        document("AndroidManifest.xml").use { manifest ->
            manifest.addComponent(
                tag = "service",
                className = SERVICE_CLASS,
                exported = true,
                actions = listOf(ACTION_BIND),
            )
            manifest.allowPackageVisibility(NIAGARA_PACKAGE)
        }

        // DIAGNOSTICS: log why and when the update worker reports a failure.
        UpdateFailedNotificationFingerprint.method.addInstructions(
            0,
            "invoke-static { p1, p2 }, $EXTENSION->onUpdateFailed(Ljava/lang/String;Landroid/content/Context;)V"
        )

        // Runs for every refresh of the default location. The extension builds the payload
        // off the calling thread and never throws.
        WidgetUpdateFingerprint.method.addInstructions(
            0,
            "invoke-static { p1, p2 }, $EXTENSION->onWeatherUpdated(Landroid/content/Context;Ljava/lang/Object;)V"
        )
    }
}
