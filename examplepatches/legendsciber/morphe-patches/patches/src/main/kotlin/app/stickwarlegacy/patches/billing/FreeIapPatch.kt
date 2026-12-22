package app.stickwarlegacy.patches.billing

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.stickwarlegacy.patches.license.stickWarRemoveGooglePlayRequirementPatch
import app.stickwarlegacy.patches.shared.Constants.COMPATIBILITY_STICK_WAR

// InAppBilling.Purchase(string productId, string analyticsEventName):
//   0xEFACB4  bl IsNonConsumableAlreadyOwned(string)
//   0xEFACB8  tbz w0, #0, normal_billing_path
//   0xEFACBC  ... already-owned path: GetPurchaseDataBySku -> GiveItemsForPurchase -> RaisePurchaseEnded(true)
// Removing the conditional makes every purchase take the game's own instant-grant path
// without launching Google Play billing. The libil2cpp.so text is PairIP-encrypted in
// the APK and is restored by stickWarRemoveGooglePlayRequirementPatch first.
private const val PURCHASE_DISPATCH_SITE = 0xEF6CB8
private val PURCHASE_DISPATCH_ORIGINAL = byteArrayOf(0x00, 0x08, 0x00, 0x36)
private val PURCHASE_DISPATCH_PATCHED = byteArrayOf(0x1F, 0x20, 0x03, 0xD5.toByte())

@Suppress("unused")
val stickWarFreeIapPatch = rawResourcePatch(
    name = "Stick War: Legacy Free IAP",
    description = "Every in-app purchase is granted instantly and free without Google Play billing: gem packs, chests, item packs, disable ads, the Infinity Fan Pack, starter packs and skin bundles are delivered through the game's own purchase grant path.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_STICK_WAR)
    dependsOn(stickWarRemoveGooglePlayRequirementPatch)

    execute {
        val soFile = get("lib/arm64-v8a/libil2cpp.so", true)
        val bytes = soFile.readBytes()
        val end = PURCHASE_DISPATCH_SITE + PURCHASE_DISPATCH_ORIGINAL.size
        if (end > bytes.size) {
            throw PatchException("libil2cpp.so purchase dispatch site is out of bounds")
        }
        for (i in PURCHASE_DISPATCH_ORIGINAL.indices) {
            if (bytes[PURCHASE_DISPATCH_SITE + i] != PURCHASE_DISPATCH_ORIGINAL[i]) {
                throw PatchException("Unexpected libil2cpp.so purchase dispatch instructions")
            }
        }
        PURCHASE_DISPATCH_PATCHED.copyInto(bytes, PURCHASE_DISPATCH_SITE)
        soFile.writeBytes(bytes)
    }
}
