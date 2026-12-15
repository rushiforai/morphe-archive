package app.zdrgon.patches.vidtv.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.vidtv.shared.Constants.COMPATIBILITY_VID_TV
import java.util.logging.Logger

@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes every ad in Vid TV: app-open, full-screen, rewarded, banner and home-feed ads. The ads system never starts, no ad is ever loaded and Google's consent form never appears. Poster taps and trailers keep working. Vid TV has no in-app purchases, so there is nothing else to unlock.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VID_TV)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        AdManagerStartFingerprint.method.addInstructions(0, "return-void")
        AppTrackingRequestConsentThenStartFingerprint.method.addInstructions(0, "return-void")
        RemoteAdConfigInitFingerprint.method.addInstructions(0, "return-void")

        AdManagerPreloadAppOpenFingerprint.method.addInstructions(0, "return-void")
        AdManagerPreloadInterstitialFingerprint.method.addInstructions(0, "return-void")
        AdManagerPreloadRewardedFingerprint.method.addInstructions(0, "return-void")

        AdManagerShowAppOpenIfEligibleFingerprint.method.addInstructions(0, "return-void")

        BannerAdBarFingerprint.method.addInstructions(0, "return-void")
        NativeAdCardFingerprint.method.addInstructions(0, "return-void")

        logger.info("Vid TV ads: AdManager start/preloads/show pinned, consent entry and remote config fetch pinned, banner and native ad composables emptied.")
    }
}
