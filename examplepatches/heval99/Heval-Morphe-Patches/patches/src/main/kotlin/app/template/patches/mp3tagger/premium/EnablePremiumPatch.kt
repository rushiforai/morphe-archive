package app.template.patches.mp3tagger.premium

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_MP3TAGGER
import app.template.patches.shared.addInstructionsWithLabelsChecked

@Suppress("unused")
val enablePremiumPatch = bytecodePatch(
    name = "Enable Premium",
    description = "Unlocks the premium features that are checked on the device.",
) {
    compatibleWith(COMPATIBILITY_MP3TAGGER)

    execute {
        // 1. The purchase-row lookup answers true for every sku except "fingerprint", so ads-free,
        // premium and pro read as bought. "fingerprint" keeps the real lookup: its matching runs on
        // the developer's server, which refuses calls without a real purchase token, so unlocking
        // it would only end in a "not verified" error. v0 is free here (the method has locals).
        PurchaseRowFingerprint.method.addInstructionsWithLabelsChecked(
            0,
            """
                const-string v0, "fingerprint"
                invoke-virtual {v0, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-nez v0, :stock
                const/4 v0, 0x1
                return v0
            """,
            ExternalLabel("stock", PurchaseRowFingerprint.method.getInstruction(0)),
        )

        // 2. The sku gate no longer lets "fingerprint" inherit from ads-free or pro blindly (step 1
        // now reports those as bought). For that sku it reads as bought only when the stored purchase
        // token reader finds a token (fingerprint, pro or adsfree row): the server, which accepts
        // those tokens, still decides. The reader only reads the local database, and it calls the
        // row check that step 1 forces true for pro and adsfree, so a stored pro or adsfree row with
        // a purchaseToken opens the gate even when its orderId is not "GPA". A row without a token,
        // or no row, keeps the gate closed.
        val token = PurchaseTokenFingerprint.method
        SkuGateFingerprint.method.addInstructionsWithLabelsChecked(
            0,
            """
                const-string v0, "fingerprint"
                invoke-virtual {v0, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :stock
                invoke-static {p1}, ${token.definingClass}->${token.name}(Landroid/content/Context;)${token.returnType}
                move-result-object v0
                if-eqz v0, :none
                const/4 v0, 0x1
                return v0
                :none
                const/4 v0, 0x0
                return v0
            """,
            ExternalLabel("stock", SkuGateFingerprint.method.getInstruction(0)),
        )
    }
}
