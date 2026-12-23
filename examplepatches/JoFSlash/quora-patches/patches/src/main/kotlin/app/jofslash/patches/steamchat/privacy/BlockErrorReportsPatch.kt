package app.jofslash.patches.steamchat.privacy

import app.jofslash.patches.steamchat.shared.Constants.COMPATIBILITY_STEAM_CHAT
import app.jofslash.patches.shared.editBundle
import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val blockErrorReportsPatch = resourcePatch(
    name = "Block error reports",
    description = "Stops the app from sending reports about its own errors to Valve.",
    default = true
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_STEAM_CHAT)

    execute {
        // Every report goes through here to ClientMetrics.ReportClientError. It returns nothing anyway.
        editBundle { returnEarly("SendErrorReports") }
    }
}
