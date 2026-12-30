package app.template.patches.camscanner.telemetry

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.camscanner.misc.signature.resignedBuildPatch
import app.template.patches.shared.Constants.COMPATIBILITY_CAMSCANNER

/**
 * LogAgent is CamScanner's own telemetry/log agent. All three Init overloads return 0 (already
 * initialised), so the agent is never created and no event, page view or remote log is sent.
 *
 * With the agent never created, `LogAgent.record(JSONObject)` (the one sink behind action, pageView
 * and trace) throws "call Init() before logging" on every event. Most callers catch it, but the
 * "What's New" dialog path on the main looper does not, and the app crashed right after launch
 * (issue #204, CamScanner 7.29.6, log shows CustomExceptionHandler after
 * NewFeaturesRemindControl -> LogAgent.pageView). record() therefore returns early too.
 */
@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off CamScanner's own usage reports.",
) {
    compatibleWith(COMPATIBILITY_CAMSCANNER)
    dependsOn(resignedBuildPatch)

    execute {
        val logAgent = mutableClassDefBy("Lcom/intsig/logagent/LogAgent;")
        logAgent.methods
            .filter { it.name == "Init" && it.returnType == "I" && it.implementation != null }
            .ifEmpty { throw PatchException("LogAgent has no Init(...)I") }
            .forEach { it.returnEarly(0) }

        // Drop the events instead of throwing; the throw is the only thing record() does without an agent.
        logAgent.methods
            .single {
                it.name == "record" && it.returnType == "V" &&
                    it.parameterTypes.map { p -> p.toString() } == listOf("Lorg/json/JSONObject;")
            }
            .returnEarly()
    }
}
