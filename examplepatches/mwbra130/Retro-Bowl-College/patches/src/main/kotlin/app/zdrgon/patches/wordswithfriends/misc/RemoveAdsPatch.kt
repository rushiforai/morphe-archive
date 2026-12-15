package app.zdrgon.patches.wordswithfriends.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.wordswithfriends.shared.Constants.COMPATIBILITY_WORDS_WITH_FRIENDS

@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes ads: full-screen, rewarded, banner, in-game and house-promo ads are never loaded or shown. The banner area stays empty. This does not grant the paid ads-free package or any rewarded-ad rewards.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WORDS_WITH_FRIENDS)

    execute {
        val returnVoid = """
            return-void
        """.trimIndent()

        InterstitialLoadFingerprint.method.addInstructions(0, returnVoid)
        InterstitialShowFingerprint.method.addInstructions(0, returnVoid)
        InterstitialShowWithFlagFingerprint.method.addInstructions(0, returnVoid)
        InterstitialShowFlagFirstFingerprint.method.addInstructions(0, returnVoid)
        InterstitialShowActivityFingerprint.method.addInstructions(0, returnVoid)
        ParallelInterstitialShowFingerprint.method.addInstructions(0, returnVoid)
        ParallelInterstitialShowWithFlagFingerprint.method.addInstructions(0, returnVoid)
        ParallelInterstitialShowFlagFirstFingerprint.method.addInstructions(0, returnVoid)
        ParallelInterstitialPrecacheFingerprint.method.addInstructions(0, returnVoid)
        PrestitialPrecacheFingerprint.method.addInstructions(0, returnVoid)
        PrestitialShowIfAvailableFingerprint.method.addInstructions(0, returnVoid)

        PrestitialShouldShowAdFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent()
        )

        BannerLoadFingerprint.method.addInstructions(0, returnVoid)
        InGameLoadFingerprint.method.addInstructions(0, returnVoid)
        InGameLoadNextFingerprint.method.addInstructions(0, returnVoid)
        CustomContentLoadFingerprint.method.addInstructions(0, returnVoid)

        MaxInterstitialLoadFingerprint.method.addInstructions(0, returnVoid)
        MaxRewardedLoadFingerprint.method.addInstructions(0, returnVoid)
        MaxBannerLoadFingerprint.method.addInstructions(0, returnVoid)
        MaxAppOpenLoadFingerprint.method.addInstructions(0, returnVoid)

        AdMobInterstitialLoadFingerprint.method.addInstructions(0, returnVoid)
        AdMobRewardedLoadFingerprint.method.addInstructions(0, returnVoid)
        AdMobRewardedManagerLoadFingerprint.method.addInstructions(0, returnVoid)
        AdMobBannerLoadFingerprint.method.addInstructions(0, returnVoid)
    }
}
