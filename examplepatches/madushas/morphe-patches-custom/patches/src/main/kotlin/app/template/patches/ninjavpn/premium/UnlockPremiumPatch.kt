package app.template.patches.ninjavpn.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.ninjavpn.requireUniqueMethod
import app.template.patches.shared.Constants.NINJAVPN_COMPATIBILITY
import app.template.patches.shared.clearBody

/*
 * Ninja VPN 1.4.8 client-side premium anchors.
 *
 * The community rushiranpise patch for 1.4.7 uses three edits:
 *   A) core/c.f()Z (isPremium check) -> true, so Dashboard sets h.r = PREMIUM
 *   B) Premium$Mode.get(Purchase) -> PREMIUM
 *   C) k0.a(k0)Z (upgrade-sheet gate) -> false
 *
 * 1.4.8 renamed the R8-mangled isPremium and gate classes:
 *   A) Le6;->g()Z is the premium-token presence check (C != null); Dashboard.y()
 *      sets h.r = Premium$Mode.PREMIUM when it returns true.
 *   B) Lapp/ninjavpn/android/app/revenue/subscription/Premium$Mode;->get(Ltw0;)
 *      is unchanged and still reads the "purchaseState" field.
 *   C) Lapp/ninjavpn/android/app/h;->f()Z is the upgrade/connect gate that opens
 *      SheetUpgrade when the state is not PREMIUM.
 *
 * All three are fail-closed fingerprints and the upstream tier (Play Billing token
 * and server-flagged premium datacenters) is untouched.
 */
internal val NinjaIsPremium = Fingerprint(
    definingClass = "Le6;",
    name = "g",
    returnType = "Z",
    parameters = emptyList(),
)

internal val NinjaPremiumModeGet = Fingerprint(
    definingClass = "Lapp/ninjavpn/android/app/revenue/subscription/Premium\$Mode;",
    name = "get",
    returnType = "Lapp/ninjavpn/android/app/revenue/subscription/Premium\$Mode;",
    parameters = listOf("Ltw0;"),
)

internal val NinjaUpgradeGate = Fingerprint(
    definingClass = "Lapp/ninjavpn/android/app/h;",
    name = "f",
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * Shows Ninja VPN's local subscription/active UI state, adapted from the community
 * 1.4.7 pattern to the 1.4.8 R8 renames.
 *
 * This is cosmetic: it only changes local UI state (isPremium, billing mode and the
 * upgrade gate). It does not unlock a paid subscription or paid datacenters. The
 * purchase token sent to the Ninja edge, the server-flagged datacenters and the Play
 * Integrity protect exchange remain server-side; no entitlement is forged.
 */
@Suppress("unused")
val ninjaSubscriptionUiPatch = patch(
    name = "Subscription UI only (cosmetic)",
    description = "Shows Ninja VPN's local Subscription/Active UI state only: isPremium " +
        "returns true, Premium\$Mode.get resolves to PREMIUM and the upgrade-sheet gate " +
        "is suppressed. This does not unlock a paid subscription: Play Billing tokens, " +
        "server-gated paid datacenters and the Play Integrity protect exchange stay " +
        "server-side.",
    default = true,
) {
    compatibleWith(NINJAVPN_COMPATIBILITY)

    execute {
        NinjaIsPremium.requireUniqueMethod("e6.g() isPremium").apply {
            clearBody()
            addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        }

        NinjaPremiumModeGet.requireUniqueMethod("Premium\$Mode.get(Purchase)").apply {
            clearBody()
            addInstructions(
                0,
                "sget-object v0, Lapp/ninjavpn/android/app/revenue/subscription/" +
                    "Premium\$Mode;->PREMIUM:Lapp/ninjavpn/android/app/revenue/subscription/" +
                    "Premium\$Mode;\nreturn-object v0",
            )
        }

        NinjaUpgradeGate.requireUniqueMethod("h.f() upgrade gate").apply {
            clearBody()
            addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        }
    }
}
