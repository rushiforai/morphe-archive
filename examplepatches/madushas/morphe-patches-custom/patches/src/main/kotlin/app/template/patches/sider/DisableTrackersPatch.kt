package app.template.patches.sider

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.SIDER_COMPATIBILITY
import app.template.patches.shared.clearBody
import app.template.patches.shared.conditionalReturnVoid
import app.template.patches.shared.ensureRegisters
import app.template.patches.shared.getFreeRegisterProvider
import app.template.patches.shared.enablePhaseAiStatus
import app.template.patches.shared.optionalSingleMatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod


private fun Fingerprint.optionalMethodCompat(what: String): MutableMethod? =
    optionalSingleMatch(matchAllOrNull(), what)?.method

/** Prepends the runtime telemetry gate; the original body runs when telemetry is kept. */
internal fun app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.guardWithTelemetry() {
    conditionalReturnVoid(
        "Lapp/template/extension/phaseai/sider/SiderHooks;",
        "telemetryDisabled",
    )
}

/** Prepends the Firebase Analytics gate; the original body runs when kept.
 *
 *  In 4.2.1 the Scion runner is Lsfh;.a(Lmfh;)V: `.locals 0` with both slots
 *  used (this=p0, task=p1), so no register can be proven free. Widening the
 *  frame moves the parameters to the top (this=v1, task=v2), which invalidates
 *  the original body's absolute register references, so the body is rewritten
 *  in full with the new mapping: the gate takes the new local register and the
 *  executor dispatch is re-emitted unchanged against v1/v2. */
internal fun app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.guardWithFirebase() {
    clearBody()
    ensureRegisters(3)
    addInstructions(
        0,
        """
        invoke-static {}, Lapp/template/extension/phaseai/sider/SiderHooks;->firebaseAnalyticsDisabled()Z
        move-result v0
        if-eqz v0, :morphe_original_firebase
        return-void
        :morphe_original_firebase
        iget-object v0, v1, ${definingClass}->a:Ljava/util/concurrent/ExecutorService;
        invoke-interface {v0, v2}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V
        return-void
        """.trimIndent(),
    )
}

/** Prepends the direct upgrade-intent gate; returns a no-op Intent when prompts are suppressed. */
internal fun app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.guardWithSuppressedUpgradeIntent() {
    val resultRegister = getFreeRegisterProvider(0, 1).getFreeRegister()
    addInstructions(
        0,
        """
        invoke-static {}, Lapp/template/extension/phaseai/sider/SiderHooks;->promotionsSuppressed()Z
        move-result v$resultRegister
        if-eqz v$resultRegister, :morphe_original_promotions_intent
        invoke-static {p0}, Lapp/template/extension/phaseai/sider/SiderHooks;->suppressedUpgradeIntent(Landroid/content/Context;)Landroid/content/Intent;
        move-result-object v$resultRegister
        return-object v$resultRegister
        :morphe_original_promotions_intent
        """.trimIndent(),
    )
}

/** Prepends the AppsFlyer init gate; returns this when disabled so callers keep the API shape. */
internal fun app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.guardWithTelemetryReturnSelf() {
    val resultRegister = runCatching {
        getFreeRegisterProvider(0, 1).getFreeRegister()
    }.getOrElse {
        clearBody()
        addInstructions(0, "return-object p0")
        return
    }
    addInstructions(
        0,
        """
        invoke-static {}, Lapp/template/extension/phaseai/sider/SiderHooks;->telemetryDisabled()Z
        move-result v$resultRegister
        if-eqz v$resultRegister, :morphe_original_telemetry_self
        return-object p0
        :morphe_original_telemetry_self
        """.trimIndent(),
    )
}

/** Prepends the AWS Clickstream gate; the original body runs when kept. */
internal fun app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.guardWithAws() {
    conditionalReturnVoid(
        "Lapp/template/extension/phaseai/sider/SiderHooks;",
        "awsAnalyticsDisabled",
    )
}

/** Prepends the upgrade-prompt gate; the original body runs when kept. */
internal fun app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.guardWithPromotions() {
    conditionalReturnVoid(
        "Lapp/template/extension/phaseai/sider/SiderHooks;",
        "promotionsSuppressed",
    )
}

/**
 * Disables Sider's AppsFlyer attribution and event telemetry without touching chat,
 * sign-in or push: gates SDK init and the SDK event chokepoints, so login/registration
 * events on other analytics pipelines (Firebase/Amplify) are not dropped as a side
 * effect. Switchable from Morphe settings at runtime (restart after re-enabling the
 * startup init). Crashlytics crash reporting stays enabled for stability.
 */

@Suppress("unused")
val siderDisableTrackersPatch = patch(
    name = "Disable trackers",
    description = "Stops Sider's AppsFlyer attribution: blocks SDK initialization and its " +
        "event uploads without affecting other analytics pipelines; switchable from Morphe " +
        "settings at runtime (restart after re-enabling). Chat, sign-in, push notifications " +
        "and Crashlytics crash reporting are preserved.",
    default = true,
) {
    compatibleWith(SIDER_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus("Lapp/template/extension/phaseai/sider/SiderSettingsStatus;", "telemetry")
        siderAppsFlyerStart.method.guardWithTelemetry()
        siderAppsFlyerStartWithListener.optionalMethodCompat("Sider AppsFlyer start(listener)")?.guardWithTelemetry()
        siderAppsFlyerInit.method.guardWithTelemetryReturnSelf()
        siderAppsFlyerLogEvent.method.guardWithTelemetry()
        siderAppsFlyerLogEventWithListener.method.guardWithTelemetry()
    }
}