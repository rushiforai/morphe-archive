package app.template.patches.mydialog.trackers


import app.template.patches.shared.patchLog
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.mydialog.HOOKS
import app.template.patches.mydialog.MyDialogKeys
import app.template.patches.mydialog.insertBooleanGate
import app.template.patches.mydialog.isRebuiltNative
import app.template.patches.mydialog.markMyDialogStatus
import app.template.patches.mydialog.settings.myDialogSettingsPatch
import app.template.patches.shared.Constants.MYDIALOG_COMPATIBILITY
import app.template.patches.shared.Constants.MYDIALOG_COMPATIBILITY_PROD

/**
 * Residual beacon traffic the init-level tracker patches cannot reach (proven
 * by decrypted MITM flows on the patched 18.6.5 build):
 *
 *  - Facebook `POST /v16.0/<app-id>/activities` and `POST /v16.0/app` — the FB
 *    SDK's AppEvents flush path. `FacebookInitProvider` must stay alive (RN's
 *    Facebook module needs an initialized SDK — removing it crashed RN startup
 *    in v0.1.0), so the SDK lives but must never send. `AppEventQueue.h(..)` is
 *    the single enqueue point for every app event: with it a no-op the queue
 *    stays permanently empty and the flush path fires with nothing to send.
 *  - Facebook `GET /v16.0/app/mobile_sdk_gk` — the SDK's remote config fetch
 *    (`FetchedAppSettingsManager.i(..)`); a pure phone-home with no feature
 *    value, no-op'd.
 *
 * 18.7.0 (rebuilt): the entire Facebook app-event uploader was stripped
 * upstream — `com.facebook.appevents` no longer exists in any dex and the
 * Hermes bundle carries no `/activities` or `mobile_sdk_gk` strings. Both
 * targets are verified absent before the patch skips, so a future build that
 * re-adds the classes is still caught.
 *
 * CleverTap's residual beacons are handled in DisableCleverTapPatch.
 */
@Suppress("unused")
val myDialogHardenBeaconsPatch = bytecodePatch(
    name = "Kill residual beacon traffic",
    description = "Silences the Facebook SDK's remaining phone-home: app-event " +
        "uploads (/activities, /app) and the SDK config fetch (mobile_sdk_gk). " +
        "The SDK class init stays alive (required by RN); only transmission dies.",
    default = true,
) {
    category("Privacy")
    compatibleWith(MYDIALOG_COMPATIBILITY, MYDIALOG_COMPATIBILITY_PROD)
    dependsOn(myDialogSettingsPatch)

    execute {
        markMyDialogStatus(MyDialogKeys.BEACONS)
        if (isRebuiltNative()) {
            // 18.7.0: verify the uploader is really gone, then nothing to do.
            val present = FB_EVENT_CLASSES.filter { mutableClassDefByOrNull(it) != null }
            check(present.isEmpty()) {
                "MyDialog 18.7.0 re-added Facebook event classes: $present — extend this patch"
            }
            patchLog("[HardenBeacons] 18.7.0: Facebook app-event uploader absent upstream — nothing to neuter")
        } else {
            // 18.6.5.
            FbAppEventQueue.method.insertBooleanGate(
                "$HOOKS->hardenBeacons()Z",
                "return-void",
            )
            FbFetchedAppSettingsManager.method.insertBooleanGate(
                "$HOOKS->hardenBeacons()Z",
                "return-void",
            )
        }
    }
}
