package app.template.patches.sider

import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.SIDER_COMPATIBILITY
import app.template.patches.shared.conditionalReturnVoid
import app.template.patches.shared.enablePhaseAiStatus

/**
 * Disables Sider's AWS Amplify Clickstream analytics. The app initializes the
 * Clickstream plugin at startup and records events through the analytics
 * category; both recordEvent overloads and the identify/global-property/flush
 * methods are separate methods, and the plugin also auto-records lifecycle
 * events, so the init entry point and all category methods are gated.
 * Switchable from Morphe settings at runtime (restart after re-enabling the
 * startup init to configure Clickstream again).
 */

@Suppress("unused")
val siderDisableAwsAnalyticsPatch = patch(
    name = "Disable AWS analytics",
    description = "Stops Sider's AWS Amplify Clickstream analytics: skips Clickstream " +
        "initialization and drops event recording, identity, global properties and " +
        "flushes at the category; switchable from Morphe settings at runtime (restart " +
        "after re-enabling). Chat, sign-in, push notifications and crash reporting are " +
        "preserved.",
    default = true,
) {
    compatibleWith(SIDER_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus("Lapp/template/extension/phaseai/sider/SiderSettingsStatus;", "awsAnalytics")
        siderAmplifyInit.method.guardWithAws()
        siderAmplifyRecordEvent.method.guardWithAws()
        siderAmplifyRecordEventBehavior.method.guardWithAws()
        siderAmplifyIdentifyUser.method.guardWithAws()
        siderAmplifyRegisterGlobalProperties.method.guardWithAws()
        siderAmplifyFlushEvents.method.guardWithAws()
    }
}