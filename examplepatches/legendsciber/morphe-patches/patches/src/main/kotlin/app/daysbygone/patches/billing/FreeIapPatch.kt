package app.daysbygone.patches.billing

import app.daysbygone.patches.license.daysBygoneRemovePairIpPatch
import app.daysbygone.patches.shared.Constants.COMPATIBILITY_DAYSBYGONE
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch

private class NativePatchSite(
    val label: String,
    val fileOffset: Int,
    val original: ByteArray,
    val patched: ByteArray,
)

// StorePurchase.ohv() is the store item button handler. It validates the goods
// with yw.odb() and then tail-calls StoreIAPCost.nzq(), which normally asks
// StoreIAP.ohd(productID) to launch the Unity IAP / Google Play purchase flow.
//
// Replace StoreIAPCost.nzq() with a direct tail call to StorePurchase.OnPurchase():
//   ldr  x0, [x0, #0x38]   ; this.vvv (StorePurchase)
//   cbz  x0, ret
//   mov  x1, xzr
//   b    StorePurchase.OnPurchase
// StorePurchase.OnPurchase() calls cost.OnPurchase() (true for StoreIAPCost), then
// invokes OnPurchase() on every configured yw goods component, and finally calls
// cost.nzt() to update the purchase state. This is the game's own post-payment
// grant path, so every IAP product is delivered instantly without billing.
private val STORE_IAP_PURCHASE_GRANT = NativePatchSite(
    label = "StoreIAPCost.nzq -> StorePurchase.OnPurchase",
    fileOffset = 0x1564374, // RVA 0x1568374
    original = byteArrayOf(
        0xFE.toByte(), 0x57, 0xBE.toByte(), 0xA9.toByte(),
        0xF4.toByte(), 0x4F, 0x01, 0xA9.toByte(),
        0x55, 0xC7.toByte(), 0x00, 0x90.toByte(),
        0xF4.toByte(), 0xB6.toByte(), 0x00, 0xF0.toByte(),
        0xA8.toByte(), 0x8A.toByte(), 0x56, 0x39,
    ),
    patched = byteArrayOf(
        0x00, 0x1C, 0x40, 0xF9.toByte(),        // ldr x0, [x0, #0x38]
        0x60, 0x00, 0x00, 0xB4.toByte(),        // cbz x0, +0x0c (ret)
        0xE1.toByte(), 0x03, 0x1F, 0xAA.toByte(), // mov x1, xzr
        0x24, 0x56, 0x00, 0x14,                 // b StorePurchase.OnPurchase (0x157DC10)
        0xC0.toByte(), 0x03, 0x5F, 0xD6.toByte(), // ret
    ),
)

// StoreIAPCost.oac(Product) updates the item price and then calls
// Button.set_interactable(product.availableToPurchase). When Unity IAP has no
// loaded Product (for example without Google Play or offline), the button is
// disabled before nzq() can run. Keep the price/state update logic but force the
// interactable argument to true on both the null-product path and the normal path.
private val STORE_IAP_BUTTON_ENABLED_NULL_PRODUCT = NativePatchSite(
    label = "StoreIAPCost.oac null-product button enable",
    fileOffset = 0x1563CE4, // RVA 0x1567CE4
    original = byteArrayOf(0xE1.toByte(), 0x03, 0x1F, 0x2A),
    patched = byteArrayOf(0x21, 0x00, 0x80.toByte(), 0x52),
)

private val STORE_IAP_BUTTON_ENABLED_PRODUCT = NativePatchSite(
    label = "StoreIAPCost.oac product button enable",
    fileOffset = 0x1563D4C, // RVA 0x1567D4C
    original = byteArrayOf(0xE1.toByte(), 0x07, 0x9F.toByte(), 0x1A),
    patched = byteArrayOf(0x21, 0x00, 0x80.toByte(), 0x52),
)

private val NATIVE_SITES = listOf(
    STORE_IAP_PURCHASE_GRANT,
    STORE_IAP_BUTTON_ENABLED_NULL_PRODUCT,
    STORE_IAP_BUTTON_ENABLED_PRODUCT,
)

@Suppress("unused")
val daysBygoneFreeIapPatch = rawResourcePatch(
    name = "Days Bygone Free IAP",
    description = "Every in-app purchase is granted instantly and free without Google Play billing: ruby packs, hero and weapon bundles, skins, monthly packs, No Ads, 2x Speed and other paid store items use the game's own purchase grant path. Purchase buttons stay enabled even without loaded Play Store products.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DAYSBYGONE)
    dependsOn(daysBygoneRemovePairIpPatch)

    execute {
        val soFile = get("lib/arm64-v8a/libil2cpp.so", true)
        val bytes = soFile.readBytes()

        for (site in NATIVE_SITES) {
            val end = site.fileOffset + site.original.size
            if (site.original.size != site.patched.size) {
                throw PatchException("${site.label} patch length mismatch")
            }
            if (site.fileOffset < 0 || end > bytes.size) {
                throw PatchException("${site.label} site is out of bounds")
            }
            for (i in site.original.indices) {
                if (bytes[site.fileOffset + i] != site.original[i]) {
                    throw PatchException("${site.label} instructions do not match the target binary")
                }
            }
            site.patched.copyInto(bytes, site.fileOffset)
        }

        soFile.writeBytes(bytes)
    }
}
