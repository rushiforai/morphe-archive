package app.fyfix.patches.bitlife.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.fyfix.patches.bitlife.shared.Constants.COMPATIBILITY_BIT_LIFE

/**
 * Stops BitLife's analytics / attribution SDKs from reporting.
 *
 * `FlurryAgent.onStartSession` opens the Flurry session (and `logEvent` is its
 * event sink), while AppsFlyer's concrete `start` implementation is what hands
 * the install over to AppsFlyer. Both return `void`, so stubbing them with
 * `return-void` cannot break verification. Every lookup is guarded, so an SDK
 * that is missing from a given build is simply skipped.
 */
@Suppress("unused")
val bitLifeDisableTrackingPatch = bytecodePatch(
    name = "BitLife Disable Tracking",
    description = "Stops Flurry from opening a session and logging events, and " +
        "stops AppsFlyer from reporting the install and its attribution. " +
        "SDKs not bundled in the app are skipped safely.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BIT_LIFE)

    execute {
        val voidEntrypoints = mapOf(
            // Flurry.
            "Lcom/flurry/android/FlurryAgent;" to setOf("onStartSession", "logEvent"),
            // AppsFlyer (concrete implementation class).
            "Lcom/appsflyer/internal/AFa1ySDK;" to setOf("start")
        )

        voidEntrypoints.forEach { (classDescriptor, methodNames) ->
            runCatching {
                mutableClassDefBy(classDescriptor).methods
                    .filter { it.name in methodNames && it.returnType == "V" }
                    .forEach { it.addInstructions(0, "return-void") }
            }
        }
    }
}
