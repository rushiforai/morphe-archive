package app.template.patches.mydialog.trackers


import app.template.patches.shared.patchLog
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.MYDIALOG_COMPATIBILITY
import app.template.patches.shared.Constants.MYDIALOG_COMPATIBILITY_PROD

/**
 * Removes the over-reaching advertising/attribution permissions from the manifest.
 *
 * Conservative by design — this is a privacy hard-removal at patch time, while the
 * four tracker features themselves remain runtime switches in Morphe settings
 * (installed-status, saved preference, effective-paused remain distinguishable):
 *
 *  - AD_ID, the four ACCESS_ADSERVICES_* Privacy Sandbox permissions and the Play
 *    install-referrer binding permission.
 *  - `firebase_analytics_collection_enabled=false` is added — the official switch
 *    for Firebase Analytics auto-init; FCM/messaging is unaffected.
 *
 * Feature permissions (SMS/OTP, phone state, calendar, location, FCM) stay: the
 * app raises those dialogs for real features, not telemetry. Everything is
 * fail-closed on manifest drift (re-audit rather than half-strip).
 */
@Suppress("unused")
val myDialogRemoveTelemetryPermissionsPatch = resourcePatch(
    name = "Remove unnecessary permissions",
    description = "Removes the advertising id and Privacy Sandbox attribution " +
        "permissions from the manifest (AD_ID, ACCESS_ADSERVICES_*, install-referrer " +
        "binding) and disables Firebase Analytics auto-init. Feature permissions are " +
        "kept; the trackers themselves stay switchable at runtime.",
    default = true,
) {
    category("Privacy")
    compatibleWith(MYDIALOG_COMPATIBILITY, MYDIALOG_COMPATIBILITY_PROD)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val removed = MyDialogTelemetryPermissions.remove(doc)
            MyDialogTelemetryPermissions.disableAnalyticsCollection(doc)
            patchLog("Remove unnecessary permissions: removed ${removed.size} — $removed")
        }
    }
}