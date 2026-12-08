package app.morphe.patches.soundcloud.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.compat.AppCompatibilities

internal object GetCurrentTierFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/configuration/features/DefaultFeatureOperations;",
    name = "getCurrentTier",
    returnType = "Lcom/soundcloud/android/configuration/plans/Tier;",
)

internal object GetCurrentConsumerPlanFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/configuration/features/DefaultFeatureOperations;",
    name = "getCurrentConsumerPlan",
    returnType = "Lcom/soundcloud/android/configuration/plans/ConsumerPlan;",
)

internal object IsOfflineContentEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/configuration/features/DefaultFeatureOperations;",
    name = "isOfflineContentEnabled",
    returnType = "Z",
)

internal object IsHighQualityAudioEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/configuration/features/DefaultFeatureOperations;",
    name = "isHighQualityAudioEnabled",
    returnType = "Z",
)

internal object GetUpsellHighTierFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/configuration/features/DefaultFeatureOperations;",
    name = "getUpsellHighTier",
    returnType = "Z",
)

internal object GetUpsellBothTiersFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/configuration/features/DefaultFeatureOperations;",
    name = "getUpsellBothTiers",
    returnType = "Z",
)

internal object GetUpsellHighQualityAudioFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/configuration/features/DefaultFeatureOperations;",
    name = "getUpsellHighQualityAudio",
    returnType = "Z",
)

internal object GetUpsellOfflineContentFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/configuration/features/DefaultFeatureOperations;",
    name = "getUpsellOfflineContent",
    returnType = "Z",
)

internal object GetUpsellRemoveAudioAdsFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/configuration/features/DefaultFeatureOperations;",
    name = "getUpsellRemoveAudioAds",
    returnType = "Z",
)

internal object TierChangeDetectorBFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/configuration/DefaultTierChangeDetector;",
    name = "b",
    returnType = "V",
    parameters = listOf("Lcom/soundcloud/android/configuration/plans/Tier;", "Ljava/lang/String;"),
)

internal object IsFreeUserFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/configuration/plans/FeatureOperationsKt;",
    name = "isFreeUser",
    returnType = "Z",
    parameters = listOf("Lcom/soundcloud/android/configuration/plans/FeatureOperations;"),
)

internal object GetCurrentConsumerPlanTitleFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/configuration/features/DefaultFeatureOperations;",
    name = "getCurrentConsumerPlanTitle",
    returnType = "Ljava/lang/String;",
)

internal object NavbarUpsellVisibilityFingerprint : Fingerprint(
    definingClass = "Lcom/soundcloud/android/upsell/RemoteUpsellVisibilityController;",
    name = "navbarUpsellVisibility",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lkotlin/coroutines/Continuation;"),
)

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Unlocks SoundCloud Go+ premium features including offline downloads and high quality audio.",
) {
    compatibleWith(AppCompatibilities.SOUNDCLOUD)

    execute {
        // Force getCurrentTier() to return Tier.HIGH (Go+ subscriber)
        GetCurrentTierFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/soundcloud/android/configuration/plans/Tier;->HIGH:Lcom/soundcloud/android/configuration/plans/Tier;
                return-object v0
            """
        )

        // Force getCurrentConsumerPlan() to return ConsumerPlan.GO_PLUS
        GetCurrentConsumerPlanFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/soundcloud/android/configuration/plans/ConsumerPlan;->GO_PLUS:Lcom/soundcloud/android/configuration/plans/ConsumerPlan;
                return-object v0
            """
        )

        // Force isOfflineContentEnabled() to return true (enables downloads)
        IsOfflineContentEnabledFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )

        // Force isHighQualityAudioEnabled() to return true
        IsHighQualityAudioEnabledFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )

        // Force getUpsellHighTier() to return false (hides upgrade button)
        GetUpsellHighTierFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )

        // Force getUpsellBothTiers() to return false
        GetUpsellBothTiersFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )

        // Force getUpsellHighQualityAudio() to return false
        GetUpsellHighQualityAudioFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )

        // Force getUpsellOfflineContent() to return false
        GetUpsellOfflineContentFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )

        // Force getUpsellRemoveAudioAds() to return false
        GetUpsellRemoveAudioAdsFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )

        // Force isFreeUser() to return false (belt-and-suspenders)
        IsFreeUserFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )

        // Prevent tier change detection (avoids GoOffboardingActivity)
        TierChangeDetectorBFingerprint.method.addInstructions(
            0,
            """
                return-void
            """
        )

        // Force getCurrentConsumerPlanTitle() to return "Soundcloud Go+" (settings display)
        GetCurrentConsumerPlanTitleFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "Soundcloud Go+"
                return-object v0
            """
        )

        // Force navbarUpsellVisibility() to return UpsellType.None (removes Go+ tab from bottom bar)
        NavbarUpsellVisibilityFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/soundcloud/android/upsell/UpsellType${"$"}None;->INSTANCE:Lcom/soundcloud/android/upsell/UpsellType${"$"}None;
                return-object v0
            """
        )
    }
}
