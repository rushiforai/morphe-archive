package app.template.patches.weathermaster

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_WEATHERMASTER
import app.template.patches.shared.Constants.COMPATIBILITY_WEATHERMASTER_PLAY
import app.template.patches.shared.enableBridgeLog

private const val EXTENSION = "Lapp/template/extension/weathermaster/WeatherMasterBridge;"

@Suppress("unused")
val weatherMasterBridgeDebugLogPatch = patch(
    name = "WeatherMaster weather bridge debug log",
    description = "Writes a timeline of the weather bridge (publishes, binds, refresh requests, " +
        "update worker states and failures) to weather_bridge.log in the app's external files " +
        "folder. For troubleshooting only: leave it off otherwise, the log costs time and " +
        "storage.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WEATHERMASTER, COMPATIBILITY_WEATHERMASTER_PLAY)

    extendWith("extensions/extension.mpe")

    execute {
        enableBridgeLog()

        // Log why and when the update worker reports a failure.
        UpdateFailedNotificationFingerprint.method.addInstructions(
            0,
            "invoke-static { p1, p2 }, $EXTENSION->onUpdateFailed(Ljava/lang/String;Landroid/content/Context;)V"
        )
    }
}
