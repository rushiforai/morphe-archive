package app.template.patches.strava.upsell


import app.template.patches.shared.patchLog
import app.morphe.patcher.patch.BytecodePatchContext
import app.template.patches.strava.shared.*

/**
 * Subscription bottom-sheet upsells use one chokepoint that maps an upsell
 * location to a dialog fragment. Gating that method removes the whole family
 * without touching every call site.
 */
internal fun BytecodePatchContext.applyStravaUpsellSheetGate() {
    mutableStravaMethod(
        resolveStravaMethod("Strava subscription upsell bottom sheet", StravaTargets.upsellSheet),
    ).apply {
        addVoidReturnPrefGate("morphe.hide.upsell_sheets")
    }

    patchLog("Morphe settings: subscription bottom-sheet upsell gate wired")
}
