package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY

@Suppress("unused")
val wifiKeySpoofPurchasePatch = patch(
    name = "Spoof purchase success",
    description = "Reports a successful purchase to the WebView pay page without going through Google Play billing. The entitlement is verified by the app's server, so VIP access may not persist between launches.",
    default = true,
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Report success immediately instead of starting Play billing and
        // server token verification. Both PurchaseListener implementations
        // (the WebView bridge and the pay test activity) ignore the
        // PurchaseInfo, so passing null is safe.
        WiFiKeyPurchaseFingerprint.matchSingle().method.addInstructions(
            0,
            wrapEarlyReturnBlock(
                "spoofPurchase",
                """
                if-eqz p4, :wifikey_skip_success
                const/4 v0, 0x0
                invoke-interface {p4, v0}, Lcom/wifi/wkpay/listener/PurchaseListener;->success(Lcom/wifi/wkpay/bean/PurchaseInfo;)V
                :wifikey_skip_success
                return-void
                """.trimIndent(),
                "wifikey_extra_purchase_continue",
            ),
        )
    }
}
