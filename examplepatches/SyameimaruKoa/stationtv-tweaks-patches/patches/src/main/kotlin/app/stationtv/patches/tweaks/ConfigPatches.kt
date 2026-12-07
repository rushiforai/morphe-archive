package app.stationtv.patches.tweaks

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringsOption
import app.morphe.patcher.util.returnEarly
import app.stationtv.patches.shared.Constants.COMPATIBILITY_STATIONTV
import app.stationtv.patches.shared.LoggerIsLoggableFingerprint
import app.stationtv.patches.shared.ConfigEditor

val shortenReceptionRefreshPatch = patch(
    name = "Shorten reception refresh",
    description = "Shortens reception level refresh intervals.",
    default = true
) {
    compatibleWith(COMPATIBILITY_STATIONTV)
    execute {
        ConfigEditor.edit(
            "RECEPTION_REFRESH_PERIOD_IN_MILLIS" to "1000",
            "RECEPTION_REFRESH_PERIOD_IN_MILLIS_FOR_SERVICE" to "1000"
        )
    }
}

val relaxBatteryMemoryAndTunerTimeoutsPatch = patch(
    name = "Relax shutdown limits",
    description = "Relaxes battery, memory and tuner timeout limits.",
    default = false
) {
    compatibleWith(COMPATIBILITY_STATIONTV)
    execute {
        ConfigEditor.edit(
            "APP_FINISH_BATTERY_LEVEL_THRESHOLD" to "-1",
            "APP_START_DATA_MEMORY_THRESHOLD" to "0",
            "TUNER_SERVICE_MONITORING_TIMEOUT_MSEC" to "60000"
        )
    }
}

val enableDebugDisplaysPatch = patch(
    name = "Enable debug displays",
    description = "Shows the antenna intensity debug display.",
    default = true
) {
    compatibleWith(COMPATIBILITY_STATIONTV)
    execute {
        ConfigEditor.edit(
            "ANTENNA_INTENSITY_DEBUG_MODE" to "1"
        )
    }
}

val disableWebBrowserPatch = patch(
    name = "Disable web browser",
    description = "Disables the built-in web browser (button, settings and split view).",
    default = true
) {
    compatibleWith(COMPATIBILITY_STATIONTV)
    execute { ConfigEditor.edit("ENABLE_WEB_BROWSER" to "false") }
}

val enableFileLoggingPatch = patch(
    name = "Enable file logging",
    description = "Forces app logging on and writes logs to files/Logger.",
    default = false
) {
    compatibleWith(COMPATIBILITY_STATIONTV)

    execute {
        ConfigEditor.edit("IS_LOGING_TO_FILE" to "true")
        LoggerIsLoggableFingerprint.method.returnEarly(true)
    }
}
