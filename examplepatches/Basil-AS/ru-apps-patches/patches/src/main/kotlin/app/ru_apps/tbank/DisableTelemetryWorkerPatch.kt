// Reuse BaseTelemetryWorker's existing terminal skip-result construction.
// Result class names and even the constructor owner change under R8: checking
// whether an old obfuscated class happens to exist is insufficient evidence.
package app.ru_apps.tbank

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.privacy.patches.analytics.jl4ctuk.disableAnalyticsDependency
import app.ru_apps.tbank.Constants.COMPATIBILITY_TBANK
import com.android.tools.smali.dexlib2.AccessFlags

private const val BASE_TELEMETRY_WORKER = "Lru/tinkoff/core/components/telemetry/services/android/work/BaseTelemetryWorker;"

private object TelemetryWorkerDoWorkFingerprint : Fingerprint(
    definingClass = BASE_TELEMETRY_WORKER,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lkotlin/coroutines/Continuation;"),
)

@Suppress("unused")
val disableTelemetryWorkerPatch = bytecodePatch(
    name = "Disable telemetry worker",
    description = "Stops T-Bank's BaseTelemetryWorker-derived background jobs (disk-buffered OpenTelemetry upload) from doing any work.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TBANK)

    dependsOn(disableAnalyticsDependency)

    execute {
        val method = TelemetryWorkerDoWorkFingerprint.methodOrNull
            ?: throw PatchException("Disable telemetry worker: BaseTelemetryWorker.doWork() not found.")

        val skipResult = findTelemetrySkipResult(method.instructionsOrNull?.toList().orEmpty())
        if (mutableClassDefByOrNull(skipResult.type) == null) {
            throw PatchException("Disable telemetry worker: stock skip result ${skipResult.type} has no class definition.")
        }

        method.addInstructions(
            0,
            """
                new-instance v0, ${skipResult.type}
                invoke-direct {v0}, ${skipResult.constructorOwner}-><init>()V
                return-object v0
            """,
        )

        println("Disable telemetry worker: patched BaseTelemetryWorker.doWork().")
    }
}
