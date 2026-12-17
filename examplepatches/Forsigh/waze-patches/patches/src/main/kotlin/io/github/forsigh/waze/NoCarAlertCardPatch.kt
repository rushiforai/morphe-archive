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
 * Marked experimental on purpose: the row encodes a trade-off (no Waze alert card anywhere) that has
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
 *
 * Only Waze's own alerts are stopped. The mod's radar card and the driving assistant's notices go
 * through the same API but are not a duplicate of anything (Waze draws no radar countdown of its
 * own), so `CarCard.isOwnAlert` lets them through: without it the radar alert would vanish from the
 * car screen entirely.
 */
@Suppress("unused")
val noCarAlertCardPatch = bytecodePatch(
    name = "No duplicate car alerts",
    description = "Keeps alerts on the map only, without the extra car alert card.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WAZE_529)
    dependsOn(featureFlagPatch("no_car_alert_card"))
    category("Android Auto")

    // The row reads its own switch at runtime, so the settings extension has to be in the APK.
    dependsOn(forsighSettingsPatch)

    execute {
    markPresent("no-duplicate-car-alerts")
        val appManager = mutableClassDefBy("Landroidx/car/app/AppManager;")
        val showAlert: MutableMethod = appManager.methods.firstOrNull {
            it.name == "showAlert" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroidx/car/app/model/Alert;")
        } ?: throw PatchException(
            "noCarAlertCardPatch: androidx/car/app/AppManager;->showAlert(Alert) is missing - " +
                "refusing to leave the duplicate in place without saying so"
        )
        // Off means the stock path runs untouched; on returns before Waze ever asks the host for a
        // card. The switch is read on every call, so it flips without a restart.
        //
        // The radar wrap rides in this same block on purpose: two patches inserting at index 0 of one
        // method leave the first block's label pointing into the middle of the second block, and the
        // car class then fails verification. One insertion, one label.
        if (showAlert.implementation == null || showAlert.implementation!!.registerCount < 2) {
            throw PatchException(
                "noCarAlertCardPatch: showAlert has no room for a local register - refusing to gate it"
            )
        }
        val alreadyWrapped = showAlert.implementation!!.instructions.any { instruction ->
            (instruction as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference?.toString()?.contains("CarCard;->alertShown") == true
        }
        val wrap = if (alreadyWrapped) {
            ""
        } else {
            """
                invoke-static {p1}, Lio/github/forsigh/waze/extension/audioapps/radars/CarCard;->alertShown(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p1
                check-cast p1, Landroidx/car/app/model/Alert;
            """.trimIndent()
        }
        showAlert.addInstructions(
            0,
            """
                invoke-static {}, Lio/github/forsigh/waze/extension/audioapps/settings/ForsighSettings;->noCarAlertCardEnabled()Z
                move-result v0
                if-eqz v0, :keep
                invoke-static {p1}, Lio/github/forsigh/waze/extension/audioapps/radars/CarCard;->isOwnAlert(Ljava/lang/Object;)Z
                move-result v0
                if-nez v0, :keep
                return-void
                :keep
                $wrap
            """.trimIndent(),
        )
                println(
            "noCarAlertCardPatch: car alert card gated on the Forsigh Waze Settings switch " +
                "(default off, applies without a restart)"
        )
    }
}
