package app.purepatches.pure.promotions

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.purepatches.pure.settings.patchesSettingsPatch
import app.purepatches.pure.shared.Constants.COMPATIBILITY_PURE
import app.purepatches.pure.shared.PREFS_CLASS

internal const val GIFT_PROMO_VARIANT_CLASS =
    "Lapp/pure/core/experimens/GiftPromoHeadFrequencyExperimentConfig\$Variant;"

@Suppress("unused")
val hidePromotionsPatch = patch(
    name = "Hide promotions",
    description = "Hides promotional cards in the feed, banners above the chat list, " +
        "gift and call suggestions, and promotional pop-ups.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PURE)

    dependsOn(patchesSettingsPatch)

    execute {
        FeedPromoPositionFingerprint.method.addInstructions(
            0,
            """
                invoke-static { }, $PREFS_CLASS->promotions()Z
                move-result t0
                if-eqz t0, :vs_off
                const/4 p1, -0x1
                const/4 p2, -0x1
                :vs_off
            """
        )

        GiftPromoFrequencyFingerprint.method.addInstructions(
            0,
            """
                invoke-static { }, $PREFS_CLASS->promotions()Z
                move-result t0
                if-eqz t0, :vs_off
                const-string p1, "Removed"
                invoke-static { p1 }, $GIFT_PROMO_VARIANT_CLASS->valueOf(Ljava/lang/String;)$GIFT_PROMO_VARIANT_CLASS
                move-result-object p1
                :vs_off
            """
        )

        PopupPromoFingerprint.method.addInstructions(
            0,
            """
                invoke-static { }, $PREFS_CLASS->promotions()Z
                move-result t0
                if-eqz t0, :vs_off
                const/4 v0, 0x0
                return-object v0
                :vs_off
            """
        )

        ChatListBannersFingerprint.method.addInstructions(
            0,
            """
                invoke-static { }, $PREFS_CLASS->promotions()Z
                move-result t0
                if-eqz t0, :vs_off
                invoke-static { }, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object v0
                return-object v0
                :vs_off
            """
        )

        CallPromoFingerprint.method.addInstructions(
            0,
            """
                invoke-static { }, $PREFS_CLASS->promotions()Z
                move-result t0
                if-eqz t0, :vs_off
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
                :vs_off
            """
        )
    }
}
