package app.stationtv.patches.tweaks

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.stationtv.patches.shared.Constants.COMPATIBILITY_STATIONTV
import app.stationtv.patches.shared.SendLogToEventHubSendFingerprint
import app.stationtv.patches.shared.ViewingPointClientRequestFingerprint
import app.stationtv.patches.shared.ViewingPointRequestFingerprint

val blockPixelaTelemetryPatch = patch(
    name = "Block PIXELA transmissions",
    description = "Stops viewing ranking and syslog transmissions to PIXELA servers.",
    default = true
) {
    compatibleWith(COMPATIBILITY_STATIONTV)

    execute {
        SendLogToEventHubSendFingerprint.method.returnEarly()
        ViewingPointRequestFingerprint.method.returnEarly(null)
        ViewingPointClientRequestFingerprint.method.returnEarly(false)
    }
}
