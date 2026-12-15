package app.dan.patches.chotot.feed

import app.dan.patches.chotot.settings.EXTENSION_PACKAGE
import app.dan.patches.chotot.settings.settingsPatch
import app.dan.patches.chotot.shared.Constants.COMPATIBILITY_CHOTOT
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val VIEWED_ADS = "$EXTENSION_PACKAGE/ViewedAds;"

@Suppress("unused")
val hideViewedAdsPatch = bytecodePatch(
    name = "Hide viewed ads",
    description = "Stops the home 'Dành cho bạn' feed from recommending ads you already opened. " +
        "Viewed ids are sent as exclude_list_ids (the app's own parameter) and filtered on the client. " +
        "Switchable, with a 'clear history' button, in 'Cài đặt patch'.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CHOTOT)
    dependsOn(settingsPatch)

    execute {
        // Record: static call on parameters only, so it is valid before super.<init>().
        AdViewParamsConstructorFingerprint.method.addInstructions(
            0,
            "invoke-static {p1, p4}, $VIEWED_ADS->onAdOpened(Ljava/lang/String;Ljava/lang/Long;)V",
        )

        // Goods, vehicle and other ads opened through the legacy detail pager.
        UpdateCurrentDisplayingAdFingerprint.method.addInstructions(
            0,
            "invoke-static {p2}, $VIEWED_ADS->onAdDisplayed(Ljava/lang/Object;)V",
        )

        // Server side: add viewed ids to exclude_list_ids.
        FetchRecommendationAdsFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range {p3 .. p3}, $VIEWED_ADS->excludeIds(Ljava/util/List;)Ljava/util/List;
                move-result-object p3
            """,
        )

        // Client side: drop stragglers before the page is appended.
        PersonalizedPageAppendFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1, p2}, $VIEWED_ADS->filterPage(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;
                move-result-object p2
            """,
        )

        // Optional "seen in feed" recording.
        PersonalizedAdapterBindFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p0 .. p2}, $VIEWED_ADS->onFeedItemBound(Ljava/lang/Object;Ljava/lang/Object;I)V",
        )
    }
}
