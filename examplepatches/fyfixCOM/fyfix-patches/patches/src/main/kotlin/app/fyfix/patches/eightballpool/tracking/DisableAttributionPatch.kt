package app.fyfix.patches.eightballpool.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.fyfix.patches.eightballpool.shared.Constants.COMPATIBILITY_EIGHT_BALL_POOL

/**
 * Stops AppsFlyer from reporting the install and its attribution.
 *
 * `AppsFlyerLib.start` is the single entry point the app calls to hand the
 * install over to AppsFlyer; it returns `void`, so stubbing it with
 * `return-void` cannot break verification.
 */
@Suppress("unused")
val eightBallPoolDisableAttributionPatch = bytecodePatch(
    name = "8 Ball Pool Disable Attribution",
    description = "Stops AppsFlyer from reporting the install and its " +
        "attribution, so the app cannot attribute the install to an ad network.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_EIGHT_BALL_POOL)

    execute {
        runCatching {
            mutableClassDefBy("Lcom/appsflyer/AppsFlyerLib;").methods
                .filter { it.name == "start" && it.returnType == "V" }
                .forEach { it.addInstructions(0, "return-void") }
        }
    }
}
