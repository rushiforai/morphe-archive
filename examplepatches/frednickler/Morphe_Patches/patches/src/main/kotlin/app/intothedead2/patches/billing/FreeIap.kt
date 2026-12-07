package app.intothedead2.patches.billing

import app.intothedead2.patches.shared.Constants.COMPATIBILITY_INTO_THE_DEAD_2
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.util.returnEarly

/**
 * **Into the Dead 2 — Java-Layer Free IAP Unlock**
 *
 * Intercepts all four Java billing gates in `com.pikpok.AndroidStore`:
 *
 * 1. **`PurchaseUIThread(productId, isSubscription)`**: Replaces Google Play's billing dialog
 *    with a fabricated Google Play receipt JSON containing the live `productId` (`p1`) and invokes
 *    `PurchaseSuccess(json, "morphe-signature")`, which routes through Unity's standard
 *    `UnitySendMessage("RequestPurchaseSuccess")` path.
 *    *(Register budget: `.registers 5` — locals `v0..v1`, params `p0=this, p1=productId, p2=isSub`.)*
 * 2. **`ConsumeUIThread(token, productId, extra)`**: Immediately calls `ConsumeSuccess(p1, p2, p3)`
 *    so consumables are granted without Google Play rejecting `"morphe-token"`.
 * 3. **`AcknowledgeUIThread(token, productId, extra)`**: Immediately calls
 *    `AcknowledgeSuccess(p1, p2, p3)` so non-consumables and subscriptions complete locally.
 * 4. **`Verify(purchaseData, signature, key)`**: Returns `true` early so Java-side `SHA1withRSA`
 *    signature checks accept `"morphe-signature"`.
 *
 * Works together with [app.intothedead2.patches.il2cpp.nativeIapStaticPatch] (which bypasses the
 * native `libil2cpp.so` receipt validation and VIP entitlement checks).
 */
@Suppress("unused")
val intoTheDead2FreeIapPatch = bytecodePatch(
    name = "Full IAP Unlock",
    description = "Unlocks every purchase in the game for free. Tap buy and it is yours — no Google Play payment screen appears and you are never charged. Subscriptions like VIP membership show as pre-owned, so just open them, no purchase needed.",
    default = true
) {
    compatibleWith(COMPATIBILITY_INTO_THE_DEAD_2)

    execute {
        // 1. Fabricate Play receipt JSON with the tapped productId (p1) and invoke PurchaseSuccess.
        PurchaseUIThreadFingerprint.method.addInstructions(
            0, """
            new-instance v0, Ljava/lang/StringBuilder;
            invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V
            const-string v1, "{\"orderId\":\"GPA.morphe\",\"packageName\":\"com.pikpok.dr2.play\",\"productId\":\""
            invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            const-string v1, "\",\"purchaseState\":0,\"purchaseToken\":\"morphe-token\",\"purchaseTime\":0,\"acknowledged\":false}"
            invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
            invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
            move-result-object v0
            const-string v1, "morphe-signature"
            invoke-direct {p0, v0, v1}, Lcom/pikpok/AndroidStore;->PurchaseSuccess(Ljava/lang/String;Ljava/lang/String;)V
            return-void
            """.trimIndent()
        )

        // 2. Consume bypass: report fake token consumption as succeeded without calling Google Play.
        ConsumeUIThreadFingerprint.method.addInstructions(
            0, """
            invoke-direct {p0, p1, p2, p3}, Lcom/pikpok/AndroidStore;->ConsumeSuccess(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
            return-void
            """.trimIndent()
        )

        // 3. Acknowledge bypass: report durable/subscription acknowledgment as succeeded locally.
        AcknowledgeUIThreadFingerprint.method.addInstructions(
            0, """
            invoke-direct {p0, p1, p2, p3}, Lcom/pikpok/AndroidStore;->AcknowledgeSuccess(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
            return-void
            """.trimIndent()
        )

        // 4. Receipt signature verification bypass: always accept fabricated signature.
        VerifyFingerprint.method.returnEarly(true)
    }
}
