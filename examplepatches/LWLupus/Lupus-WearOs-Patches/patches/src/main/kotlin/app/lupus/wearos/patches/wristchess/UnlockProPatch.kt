package app.lupus.wearos.patches.wristchess

import app.lupus.wearos.patches.shared.Constants.WRIST_CHESS
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks Wrist Chess Pro by treating the \"pro\" entitlement as active. " +
        "Removes the Pro paywall and enables all Pro features.",
    default = true,
) {
    compatibleWith(WRIST_CHESS)

    execute {
        // `cf6.d(CustomerInfo)` computes StoreState.isPro from the RevenueCat "pro" entitlement.
        // The app's Pro state (StoreState.isPro flow -> State.isPro) is derived from this method,
        // so making it always return true unlocks Pro for cached and freshly fetched purchases.
        IsProFingerprint.method.returnEarly(true)
    }
}
