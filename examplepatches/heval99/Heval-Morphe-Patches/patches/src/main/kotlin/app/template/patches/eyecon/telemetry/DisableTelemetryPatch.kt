package app.template.patches.eyecon.telemetry

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_EYECON
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

// Singular methods that report a result (every concrete overload answers false) and the ones that
// return nothing (return at once). The class is kept by R8 (com.singular.sdk.Singular).
private val SINGULAR_BOOLEAN = setOf("init", "event", "eventJSON", "revenue", "customRevenue")
private val SINGULAR_VOID = setOf(
    "adRevenue", "setFCMDeviceToken", "setGCMDeviceToken", "setCustomUserId", "setDeviceCustomUserId",
    "onActivityResumed", "onActivityPaused",
)

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_EYECON)

    execute {
        // 1. Firebase Analytics (and the ad ID), Sessions and Performance read as off, as the
        // manifest switches would set them but in the bytecode (no resource re-encode, rule 12).
        // The shared Crashlytics search needs a log line R8 stripped here, so the arbiter's
        // data-collection getter is found by its shape and answers false instead.
        forceFirebaseManifestSwitches(
            app = "Eyecon",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = true,
            crashlyticsGetter = { CrashlyticsDataCollectionFingerprint.method },
        )

        // 2. Singular: init and every event/revenue call report false, the token, user-id and
        // lifecycle hooks return at once, so the SDK never starts.
        val singular = mutableClassDefBy(SINGULAR)
        val concrete = singular.methods.filter { it.implementation != null }
        for (name in SINGULAR_BOOLEAN) {
            val methods = concrete.filter { it.name == name && it.returnType == "Z" }
            if (methods.isEmpty()) throw PatchException("Disable telemetry: no concrete $SINGULAR->$name(...)Z")
            if (name == "init" && methods.size < 2) {
                throw PatchException("Disable telemetry: expected both Singular.init overloads, found ${methods.size}")
            }
            methods.forEach { it.returnEarly(false) }
        }
        for (name in SINGULAR_VOID) {
            val methods = concrete.filter { it.name == name && it.returnType == "V" }
            if (methods.isEmpty()) throw PatchException("Disable telemetry: no concrete $SINGULAR->$name(...)V")
            methods.forEach { it.returnEarly() }
        }

        // 3. Amplitude: the enable check answers false and the session replay start returns.
        AmplitudeEnabledFingerprint.method.returnEarly(false)
        AmplitudeSessionReplayFingerprint.method.returnEarly()

        // 4. Eyecon's call-log upload worker: the scheduler returns, and a run that already is
        // queued reports success without uploading anything.
        AnalyticsWorkerSchedulerFingerprint.method.returnEarly()
        val doWork = mutableClassDefBy(ANALYTICS_WORKER).methods.singleOrNull {
            it.name == "doWork" && it.parameterTypes.isEmpty() && it.implementation != null
        } ?: throw PatchException("Disable telemetry: $ANALYTICS_WORKER has no single concrete doWork()")
        doWork.addInstructionsChecked(
            0,
            """
                invoke-static {}, Landroidx/work/ListenableWorker${'$'}Result;->success()Landroidx/work/ListenableWorker${'$'}Result;
                move-result-object v0
                return-object v0
            """,
        )
    }
}
