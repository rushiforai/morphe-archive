package app.ayufa.patches.kakaotalk.ad

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.ayufa.patches.kakaotalk.ad.fingerprints.LoadFocusAdFingerprint
import app.ayufa.patches.kakaotalk.shared.Constants.COMPATIBILITY_KAKAO

@Suppress("unused")
val removeFocusAdPatch = patch(
    name = "Remove focus ad",
    description = "Removes the focus ad from the app.",
) {
    compatibleWith(COMPATIBILITY_KAKAO)

    execute {
        LoadFocusAdFingerprint.method.returnEarly(true)
    }
}