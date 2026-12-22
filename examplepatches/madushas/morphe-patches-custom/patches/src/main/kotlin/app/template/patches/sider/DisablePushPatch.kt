package app.template.patches.sider

import app.morphe.patcher.patch.patch
import app.template.patches.shared.conditionalReturnObjectNull
import app.template.patches.shared.Constants.SIDER_COMPATIBILITY
import app.template.patches.shared.enablePhaseAiStatus

/**
 * Stops Sider's push registration: the FCM startup initializer creates the
 * notification channels, fetches the device token and registers it with the
 * server, so an early null return leaves the app without push without touching
 * chat, sign-in or crash reporting. The initializer's object return is discarded
 * by the startup framework, so the early return is invisible to the app.
 *
 * Switchable from Morphe settings at runtime; telemetry gates fail open, so the
 * original push registration runs whenever no free register can be proven.
 */

@Suppress("unused")
val siderDisablePushPatch = patch(
    name = "Disable push notifications",
    description = "Stops Sider's push registration: no FCM device token is fetched or " +
        "registered with the server, and the app's notification channels are not created. " +
        "Chat, sign-in and other features are unaffected. Switchable from Morphe settings " +
        "at runtime.",
    default = true,
) {
    compatibleWith(SIDER_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus("Lapp/template/extension/phaseai/sider/SiderSettingsStatus;", "push")
        siderPushInitializer.method.conditionalReturnObjectNull(
            "Lapp/template/extension/phaseai/sider/SiderHooks;",
            "pushDisabled",
        )
    }
}