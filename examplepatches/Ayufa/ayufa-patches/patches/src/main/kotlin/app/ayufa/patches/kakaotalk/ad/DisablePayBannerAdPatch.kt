package app.ayufa.patches.kakaotalk.ad

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.ayufa.patches.kakaotalk.ad.fingerprints.PayBannerLoadFingerprint
import app.ayufa.patches.kakaotalk.ad.fingerprints.PayBannerRenderFingerprint
import app.ayufa.patches.kakaotalk.shared.Constants.COMPATIBILITY_KAKAO

@Suppress("unused")
val disablePayBannerAdPatch = patch(
    name = "Disable Pay banner ad",
    description = "Disables the KakaoPay banner ad load and render paths.",
) {
    compatibleWith(COMPATIBILITY_KAKAO)

    execute {
        PayBannerLoadFingerprint.method.returnEarly()
        PayBannerRenderFingerprint.method.returnEarly()
    }
}