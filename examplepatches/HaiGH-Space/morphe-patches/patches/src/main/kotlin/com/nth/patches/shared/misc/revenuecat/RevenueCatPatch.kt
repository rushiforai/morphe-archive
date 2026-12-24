package com.nth.patches.shared.misc.revenuecat

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.nth.patches.shared.misc.pairip.licensecheck.removePairipProtectionPatch

/**
 * Reusable shared factory function for RevenueCat-based in-app purchase & entitlement unlock patches.
 *
 * @param compatibility Target application compatibility definition.
 * @param entitlementKeys Custom entitlement/subscription product keys to unlock (defaults to pro, premium, full_access, default).
 * @param removePairip Whether to automatically include PairIP protection removal (defaults to true).
 * @param patchName Display name of the patch.
 * @param patchDescription Description of the patch.
 */
fun revenueCatUnlockPatch(
    compatibility: Compatibility,
    entitlementKeys: List<String> = listOf("pro", "premium", "full_access", "default"),
    removePairip: Boolean = false,
    patchName: String = "Unlock Premium",
    patchDescription: String = "Unlocks premium subscription features and entitlements via RevenueCat."
) = patch(
    name = patchName,
    description = patchDescription,
    default = true
) {
    compatibleWith(compatibility)
    if (removePairip) {
        dependsOn(removePairipProtectionPatch)
    }

    execute {
        // 1. Force EntitlementInfo.isActive() to return true
        RevenueCatEntitlementIsActiveFingerprint.method.returnEarly(true)

        // 2. Force EntitlementInfos.getActive() to return all entitlements map
        RevenueCatEntitlementInfosGetActiveFingerprint.method.addInstructions(
            0,
            """
                iget-object t0, p0, Lcom/revenuecat/purchases/EntitlementInfos;->all:Ljava/util/Map;
                return-object t0
            """.trimIndent()
        )

        // 3. Populate CustomerInfo.getActiveSubscriptions() and getAllPurchasedProductIds()
        val setSmali = buildString {
            appendLine("new-instance t0, Ljava/util/HashSet;")
            appendLine("invoke-direct {t0}, Ljava/util/HashSet;-><init>()V")
            for (key in entitlementKeys.distinct()) {
                appendLine("const-string t1, \"$key\"")
                appendLine("invoke-virtual {t0, t1}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z")
            }
            appendLine("return-object t0")
        }

        RevenueCatCustomerInfoGetActiveSubscriptionsFingerprint.method.addInstructions(0, setSmali)
        RevenueCatCustomerInfoGetAllPurchasedProductIdsFingerprint.method.addInstructions(0, setSmali)

        // 4. Inject mock active entitlements in EntitlementInfosMapperKt.map for React Native / Flutter hybrid bridge
        val mapperSmali = buildString {
            appendLine("new-instance t0, Ljava/util/HashMap;")
            appendLine("invoke-direct {t0}, Ljava/util/HashMap;-><init>()V")

            appendLine("const-string t1, \"identifier\"")
            appendLine("const-string t2, \"pro\"")
            appendLine("invoke-virtual {t0, t1, t2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")

            appendLine("const-string t1, \"isActive\"")
            appendLine("sget-object t2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;")
            appendLine("invoke-virtual {t0, t1, t2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")

            appendLine("const-string t1, \"willRenew\"")
            appendLine("sget-object t2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;")
            appendLine("invoke-virtual {t0, t1, t2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")

            appendLine("const-string t1, \"periodType\"")
            appendLine("const-string t2, \"NORMAL\"")
            appendLine("invoke-virtual {t0, t1, t2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")

            appendLine("const-string t1, \"latestPurchaseDate\"")
            appendLine("const-string t2, \"2026-01-01T00:00:00Z\"")
            appendLine("invoke-virtual {t0, t1, t2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")

            appendLine("const-string t1, \"originalPurchaseDate\"")
            appendLine("const-string t2, \"2026-01-01T00:00:00Z\"")
            appendLine("invoke-virtual {t0, t1, t2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")

            appendLine("const-string t1, \"store\"")
            appendLine("const-string t2, \"PLAY_STORE\"")
            appendLine("invoke-virtual {t0, t1, t2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")

            appendLine("const-string t1, \"productIdentifier\"")
            appendLine("const-string t2, \"pro\"")
            appendLine("invoke-virtual {t0, t1, t2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")

            appendLine("const-string t1, \"isSandbox\"")
            appendLine("sget-object t2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;")
            appendLine("invoke-virtual {t0, t1, t2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")

            appendLine("const-string t1, \"ownershipType\"")
            appendLine("const-string t2, \"PURCHASED\"")
            appendLine("invoke-virtual {t0, t1, t2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")

            appendLine("const-string t1, \"verification\"")
            appendLine("const-string t2, \"NOT_REQUESTED\"")
            appendLine("invoke-virtual {t0, t1, t2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")

            appendLine("new-instance t1, Ljava/util/HashMap;")
            appendLine("invoke-direct {t1}, Ljava/util/HashMap;-><init>()V")

            for (key in entitlementKeys.distinct()) {
                appendLine("const-string t2, \"$key\"")
                appendLine("invoke-virtual {t1, t2, t0}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")
            }

            appendLine("new-instance t2, Ljava/util/HashMap;")
            appendLine("invoke-direct {t2}, Ljava/util/HashMap;-><init>()V")

            appendLine("const-string t3, \"active\"")
            appendLine("invoke-virtual {t2, t3, t1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")

            appendLine("const-string t3, \"all\"")
            appendLine("invoke-virtual {t2, t3, t1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")

            appendLine("const-string t1, \"verification\"")
            appendLine("const-string t3, \"NOT_REQUESTED\"")
            appendLine("invoke-virtual {t2, t1, t3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;")

            appendLine("return-object t2")
        }

        RevenueCatEntitlementInfosMapperMapFingerprint.method.addInstructions(0, mapperSmali)
    }
}
