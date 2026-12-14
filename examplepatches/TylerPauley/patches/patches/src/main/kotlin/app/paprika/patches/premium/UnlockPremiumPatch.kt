package app.paprika.patches.premium

import app.morphe.patcher.patch.patch
import app.paprika.patches.shared.Constants
import app.paprika.patches.shared.IlKit

/**
 * Paprika 4 keeps every entitlement behind `BasePurchaseManager.Mode`, a property that
 * the app stores as an automatic property. `PremiumGate`, the recipe limit, cloud sync,
 * the paywall checks and the experiment plan name all read it.
 *
 * The getter is rewritten to return `PurchaseMode.Premium` (2). Nothing writes the value
 * anywhere else: `UpdateMode` still sets the backing field, and the getter ignores it, so
 * a Play refresh or an account-status refresh cannot knock the app back down to Free or
 * Standard. Server-side features (family sharing by account, direct messaging between
 * accounts) still depend on the account's own subscription, which is not reachable from
 * the client.
 */
@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Reports the Premium purchase mode so every premium feature is unlocked.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_PAPRIKA4)

    execute {
        IlKit.patchAssemblies(
            listOf(
                IlKit.replaceBody(
                    assembly = Constants.APP_ASSEMBLY,
                    namespace = "Paprika.Shared.Billing",
                    type = "BasePurchaseManager",
                    method = "get_Mode",
                    code = IlKit.returnPremium,
                ),
            ),
        )
    }
}
