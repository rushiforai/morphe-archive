package app.fyfix.patches.grindr.tracking

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.fyfix.patches.grindr.shared.Constants.COMPATIBILITY_GRINDR

/**
 * Stops Grindr's attribution SDK from reporting.
 *
 * AppsFlyer's concrete `start` implementation is what hands the install over to
 * AppsFlyer; `Lcom/appsflyer/AppsFlyerLib;` itself is an abstract class with no
 * code, so the implementation class is the only seam that works. All three
 * overloads return `void`, so stubbing them with `return-void` cannot break
 * verification. The lookup is guarded, so a build without AppsFlyer is skipped.
 */
@Suppress("unused")
val grindrDisableTrackingPatch = bytecodePatch(
    name = "Grindr Disable Tracking",
    description = "Stops AppsFlyer from reporting the install and its " +
        "attribution. SDKs not bundled in the app are skipped safely.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GRINDR)

    execute {
        runCatching {
            mutableClassDefBy("Lcom/appsflyer/internal/AFa1uSDK;").methods
                .filter { it.name == "start" && it.returnType == "V" }
                .forEach { it.addInstructions(0, "return-void") }
        }
    }
}
