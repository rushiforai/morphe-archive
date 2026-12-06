package io.github.forsigh.waze

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE_529

/**
 * No car alert card (opt-in, default off).
 *
 * Waze shows an alert twice on AARE: it draws the alert on its own map surface, and it also raises a
 * Car App Library alert (`androidx.car.app.AppManager.showAlert(Alert)`), which the host renders as a
 * card of its own. AARE adds a third presentation of the same alert when the app's screen is not the
 * one on display (`CarRuntime.alertChanged` lifts it to a heads-up notice for `com.waze`), which is
 * the one that covers the screen while driving from the dashboard.
 *
 * Marked experimental on purpose: the row encodes a trade-off (no alert card anywhere) that has
 * been verified in the dex but not yet on the road.
 *
 * This row removes the second one at its source: `showAlert` returns immediately, so the app never
 * asks the host for an alert card. The alert drawn by Waze on the map is untouched, because it is
 * drawn by Waze itself and never goes through this API.
 *
 * Cost, stated plainly: on Google's Android Auto the alert card/banner is gone too, so an alert that
 * arrives while Waze is not on screen only lives in Waze's own UI (the map bubble). That is why this
 * is opt-in and off by default: it is the right trade on AARE, a worse one on a head unit where the
 * banner is the only thing the driver sees from another app.
 */
@Suppress("unused")
val noCarAlertCardPatch = bytecodePatch(
    name = "No duplicate car alerts",
    description = "Keeps alerts on the map only, without the car alert card.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WAZE_529)
    category("Android Auto")

    execute {
        val appManager = mutableClassDefBy("Landroidx/car/app/AppManager;")
        val showAlert: MutableMethod = appManager.methods.firstOrNull {
            it.name == "showAlert" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroidx/car/app/model/Alert;")
        } ?: throw PatchException(
            "noCarAlertCardPatch: androidx/car/app/AppManager;->showAlert(Alert) is missing - " +
                "refusing to leave the duplicate in place without saying so"
        )
        showAlert.addInstructions(0, "return-void")
        println("noCarAlertCardPatch: car alert card suppressed; only the alert Waze draws on its map remains")
    }
}
