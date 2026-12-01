package app.adish.patches.music.pianoperfect

import app.adish.patches.shared.Constants.COMPATIBILITY_PIANO_PERFECT
import app.adish.patches.shared.createGmsCoreSupportPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags

private const val SPOOFED_SIGNATURE_SHA1 = "424e69146b3f2f074020fa187b350f46236b3960"

private object PianoPerfectIsVipFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("managed_remove_ad"),
)

@Suppress("unused")
val unlockPianoPerfectPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks VIP / ad-free mode in Perfect Piano.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIANO_PERFECT)

    execute {
        PianoPerfectIsVipFingerprint.method.returnEarly(true)
    }
}

@Suppress("unused")
val pianoPerfectGmsCorePatch = createGmsCoreSupportPatch(
    compatibility = COMPATIBILITY_PIANO_PERFECT,
    spoofedSignatureSha1 = SPOOFED_SIGNATURE_SHA1,
)
