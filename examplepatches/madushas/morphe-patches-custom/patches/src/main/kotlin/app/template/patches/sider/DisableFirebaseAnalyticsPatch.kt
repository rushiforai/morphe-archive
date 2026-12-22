package app.template.patches.sider

import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.SIDER_COMPATIBILITY
import app.template.patches.shared.conditionalReturnVoid
import app.template.patches.shared.enablePhaseAiStatus

/**
 * Disables Sider's Firebase Analytics without touching chat, sign-in, push
 * notifications or crash reporting. Every Firebase Analytics call in the app —
 * event logging, user properties, screen views — is dispatched through the
 * Scion frontend task runner (`zch.a(Ltch;)V`), so one entry gate suppresses
 * the whole surface. Switchable from Morphe settings at runtime; the original
 * body runs when the switch is off.
 */

@Suppress("unused")
val siderDisableFirebaseAnalyticsPatch = patch(
    name = "Disable Firebase analytics",
    description = "Stops Sider's Firebase Analytics event, user-property and " +
        "screen-view reporting at the SDK dispatch point; switchable from Morphe " +
        "settings at runtime. Chat, sign-in, push notifications and Crashlytics " +
        "crash reporting are preserved.",
    default = true,
) {
    compatibleWith(SIDER_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus("Lapp/template/extension/phaseai/sider/SiderSettingsStatus;", "firebaseAnalytics")
        siderFirebaseDispatch.method.guardWithFirebase()
    }
}