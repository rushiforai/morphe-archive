package app.template.patches.niagara

import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_NIAGARA
import app.template.patches.shared.enableBridgeLog

@Suppress("unused")
val niagaraBridgeDebugLogPatch = patch(
    name = "Niagara weather bridge debug log",
    description = "Writes a timeline of the weather bridge (pulls, binds, refreshes, applied " +
        "data) to weather_bridge.log in the app's external files folder. For troubleshooting " +
        "only: leave it off otherwise, the log costs time and storage.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NIAGARA)

    extendWith("extensions/extension.mpe")

    execute {
        enableBridgeLog()
    }
}
