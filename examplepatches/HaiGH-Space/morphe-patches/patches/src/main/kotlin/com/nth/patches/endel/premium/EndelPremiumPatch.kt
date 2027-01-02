package com.nth.patches.endel.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.nth.patches.endel.shared.EndelConstants.COMPATIBILITY_ENDEL
import com.nth.patches.shared.misc.pairip.vmintegrity.bypassPairipIntegrityPatch

@Suppress("unused")
val endelPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks Premium features in Endel.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ENDEL)
    dependsOn(bypassPairipIntegrityPatch)

    execute {
        // 1. Root API mapper: Force Models_ApiKt.licenseState(ResponseV4SubscriptionInfo) to construct a LicenseState
        EndelModelsApiLicenseStateFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Lcom/endel/endel/models/LicenseState;
                invoke-direct {v0}, Lcom/endel/endel/models/LicenseState;-><init>()V
                return-object v0
            """.trimIndent()
        )

        // 2. Root API mapper enum resolver: Force Models_ApiKt.getLicenseType(TypeEnum) to return LicenseType.active
        EndelModelsApiGetLicenseTypeFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/endel/endel/models/LicenseType;->active:Lcom/endel/endel/models/LicenseType;
                return-object v0
            """.trimIndent()
        )

        // 3. Root User getter: Force User.getLicenseState() to return a LicenseState
        EndelUserGetLicenseStateFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Lcom/endel/endel/models/LicenseState;
                invoke-direct {v0}, Lcom/endel/endel/models/LicenseState;-><init>()V
                return-object v0
            """.trimIndent()
        )

        // 4. Force LicenseState.getType() to return LicenseType.active
        EndelLicenseStateGetTypeFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/endel/endel/models/LicenseType;->active:Lcom/endel/endel/models/LicenseType;
                return-object v0
            """.trimIndent()
        )

        // 5. Force LicenseState.getStore() to return LicenseStore.playStore
        EndelLicenseStateGetStoreFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/endel/endel/models/LicenseStore;->playStore:Lcom/endel/endel/models/LicenseStore;
                return-object v0
            """.trimIndent()
        )

        // 6. Force LicenseState.getValidUntilMs() to return expiration timestamp (Year 2100)
        EndelLicenseStateGetValidUntilMsFingerprint.method.addInstructions(
            0,
            """
                const-wide v0, 0x3bb43e10000L
                invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
                move-result-object v0
                return-object v0
            """.trimIndent()
        )

        // 7. Force LicenseStateKt.isSubscribed(LicenseState) to return true
        EndelLicenseStateIsSubscribedFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )

        // 8. Force LicenseStateKt.isPaid(LicenseState) to return true
        EndelLicenseStateIsPaidFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )

        // 9. Force RevenueCat EntitlementInfo.isActive() to return true
        EndelRevenueCatEntitlementInfoIsActiveFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )
    }
}
