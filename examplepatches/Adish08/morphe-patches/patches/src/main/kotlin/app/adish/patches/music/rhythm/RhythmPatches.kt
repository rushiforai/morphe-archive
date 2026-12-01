package app.adish.patches.music.rhythm

import app.adish.patches.shared.Constants.COMPATIBILITY_RHYTHM
import app.adish.patches.shared.createGmsCoreSupportPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

private const val SPOOFED_SIGNATURE_SHA1 = "f45f06a25dcc9e17fcd06d4ba8046fa4704971a2"

private object TaalIsPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/psslabs/rhythm/model/Taal;",
    name = "isPremium",
    returnType = "Z",
    parameters = listOf(),
)

private object TaalVariationIsPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/psslabs/rhythm/model/TaalVariation;",
    name = "isPremium",
    returnType = "Z",
    parameters = listOf(),
)

@Suppress("unused")
val unlockRhythmPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks all premium Taals and variations in Rhythm with Tabla & Tanpura.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RHYTHM)

    execute {
        TaalIsPremiumFingerprint.method.returnEarly(false)
        TaalVariationIsPremiumFingerprint.method.returnEarly(false)
    }
}

@Suppress("unused")
val rhythmGmsCorePatch = createGmsCoreSupportPatch(
    compatibility = COMPATIBILITY_RHYTHM,
    spoofedSignatureSha1 = SPOOFED_SIGNATURE_SHA1,
)
