package app.template.patches.strava.upsell


import app.template.patches.shared.patchLog
import app.morphe.patcher.patch.BytecodePatchContext
import app.template.patches.strava.shared.*

/**
 * Dedicated upsell screens are not delivered through the modular dispatcher,
 * so each activity gets its own finish-after-super gate.
 */
internal fun BytecodePatchContext.applyStravaUpsellScreenGates() {
    for (activityClass in listOf(
        "Lcom/strava/subscriptionsyearinsport/upsell/YearInSportUpsellActivity;",
        "Lcom/strava/subscriptionsdatapeek/BestEffortsDataPeekUpsellActivity;",
        "Lcom/strava/subscriptionsdeviceconnect/DeviceConnectUpsellActivity;",
    )) {
        mutableClassDefBy(activityClass)
            .methods
            .first { it.name == "onCreate" && it.parameters.size == 1 }
            .addActivityFinishPrefGateAfterSuper("morphe.hide.upsell_screens")
    }

    patchLog("Morphe settings: upsell screen gates wired (3 activities)")
}
