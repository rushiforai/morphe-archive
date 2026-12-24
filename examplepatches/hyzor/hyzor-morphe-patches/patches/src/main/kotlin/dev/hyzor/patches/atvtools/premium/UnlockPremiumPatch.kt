/*
 * Copyright 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 *
 * Ported from the atvTools patches in hxreborn/morphe-patches (GPL-3.0-only),
 * re-resolved for 2.0.0 build 66.
 */

package dev.hyzor.patches.atvtools.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.atvtools.shared.Constants.ATVTOOLS
import dev.hyzor.patches.atvtools.shared.Constants.PREMIUM_ACTIVITY
import dev.hyzor.patches.atvtools.signature.disableSignatureCheckPatch
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch

/**
 * atvTools stores premium entitlement as a non-empty `purchases` `StateFlow` produced by its
 * Play Billing helper (`LN8/e;` in build 66). The constructor seeds that flow with an empty
 * list; injecting a singleton list holding a synthetic `Purchase` (JSON `{}`) makes every
 * consumer — the feature gates, the restore snackbar and the premium screen — read a valid
 * purchase without ever contacting Play Billing.
 *
 * The upsell screen (`PremiumActivity`) is finished right after `super.onCreate`, so a
 * locked feature that opens it falls straight back instead of rendering the purchase UI.
 * Both native anti-tamper checks in `liba.so` are disabled and the `X-Android-Cert` header
 * is spoofed because re-signing the APK breaks the app's own signature checks.
 */
@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks all features and removes the ads.",
) {
    compatibleWith(ATVTOOLS)
    dependsOn(disableSignatureCheckPatch, spoofCertificateHeaderPatch)

    execute {
        val purchaseType = PurchaseToStringFingerprint.match().classDef.type

        BillingHelperConstructorFingerprint.match().apply {
            val purchasesFlowStore = instructionMatches.last()
            val purchasesFlowField = purchasesFlowStore.fieldReference

            method.apply {
                val index = purchasesFlowStore.index + 1
                addInstructions(
                    index,
                    """
                        new-instance t0, $purchaseType
                        const-string t1, "{}"
                        const-string t2, "morphe"
                        invoke-direct { t0, t1, t2 }, $purchaseType-><init>(Ljava/lang/String;Ljava/lang/String;)V
                        invoke-static { t0 }, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;
                        move-result-object t1
                        invoke-static { t1 }, Lkotlinx/coroutines/flow/StateFlowKt;->MutableStateFlow(Ljava/lang/Object;)Lkotlinx/coroutines/flow/MutableStateFlow;
                        move-result-object t1
                        iput-object t1, p0, $purchasesFlowField
                    """.trimIndent(),
                )
            }
        }

        PremiumActivityOnCreateFingerprint.match().apply {
            val superOnCreate = instructionMatches.single()
            method.addInstructions(
                superOnCreate.index + 1,
                """
                    invoke-virtual { p0 }, $PREMIUM_ACTIVITY->finish()V
                    return-void
                """.trimIndent(),
            )
        }
    }
}
