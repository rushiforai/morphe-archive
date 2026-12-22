package app.template.patches.grok

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.template.patches.shared.clearBody
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.GROK_COMPATIBILITY
import app.template.patches.shared.getFreeRegisterProvider
import app.template.patches.shared.kotlinUnitInstanceField

private const val GROK_TELEMETRY_HOOKS = "Lapp/template/extension/phaseai/grok/GrokHooks;"

/** One conditional dispatcher per target; the visible patch only enables status and static cleanup. */
internal val grokTelemetryGuardPatch = patch {
    compatibleWith(GROK_COMPATIBILITY)
    dependsOn(grokRuntimePatch)

    execute {
        val unitField = kotlinUnitInstanceField()
        listOf(
            grokAnalyticsEvent,
            grokAnalyticsUserProperties,
            grokAnalyticsTrackEvent,
            grokAnalyticsTrackEventWithName,
            grokAnalyticsTrack,
            grokAnalyticsTrackList,
            grokAnalyticsEnabled,
            grokAnalyticsRegister,
            grokAnalyticsEventDouble,
            grokAnalyticsEventVoice,
            mixpanelTrack,
            mixpanelTrackAutomatic,
            mixpanelFlush,
            mixpanelSuperProperties,
            mixpanelSuperPropertiesUpdate,
            castleEventQueue,
        ).forEach { it.method.conditionalReturnVoid("telemetryDisabled") }

        listOf(
            grokAnalyticsAsyncEvent,
            grokAnalyticsFlush,
            grokAnalyticsIdentify,
            grokAnalyticsInit,
        ).forEach { it.method.conditionalReturnUnit("telemetryDisabled", unitField) }

        sessionReplayStart.method.conditionalReturnVoid("sessionReplayDisabled")
        sessionReplayEvent.method.guardSessionReplay(unitField)
    }
}

/**
 * The session-replay recording gate returns Object on 1.2.60 (Flow emit) and void on
 * 1.2.66 (start-recording entry). Pick the matching early-return shape so the patched
 * method stays ART-verifiable on both releases.
 */
internal fun MutableMethod.guardSessionReplay(unitField: String) {
    if (returnType == "V") {
        conditionalReturnVoid("sessionReplayDisabled")
    } else {
        conditionalReturnUnit("sessionReplayDisabled", unitField)
    }
}

internal fun MutableMethod.conditionalReturnVoid(disabledHook: String) {
    val resultRegister = runCatching {
        getFreeRegisterProvider(0, 1).getFreeRegister()
    }.getOrElse {
        // Never guess with a live parameter/local register. A method whose liveness cannot
        // be analyzed stays disabled; this is safer than an ART VerifyError.
        clearBody()
        addInstructions(0, "return-void")
        return
    }
    addInstructions(
        0,
        """
        invoke-static {}, $GROK_TELEMETRY_HOOKS->$disabledHook()Z
        move-result v$resultRegister
        if-eqz v$resultRegister, :morphe_original_telemetry
        return-void
        :morphe_original_telemetry
        """.trimIndent(),
    )
}

internal fun MutableMethod.conditionalReturnUnit(disabledHook: String, unitField: String) {
    val resultRegister = runCatching {
        getFreeRegisterProvider(0, 1).getFreeRegister()
    }.getOrElse {
        clearBody()
        addInstructions(
            0,
            """
            sget-object v0, $unitField
            return-object v0
            """.trimIndent(),
        )
        return
    }
    addInstructions(
        0,
        """
        invoke-static {}, $GROK_TELEMETRY_HOOKS->$disabledHook()Z
        move-result v$resultRegister
        if-eqz v$resultRegister, :morphe_original_telemetry
        sget-object v$resultRegister, $unitField
        return-object v$resultRegister
        :morphe_original_telemetry
        """.trimIndent(),
    )
}
