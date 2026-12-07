package app.morphe.patches.yahoofantasy.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.yahoofantasy.misc.settings.settingsPatch
import app.morphe.patches.yahoofantasy.shared.Constants.COMPATIBILITY_YAHOO_FANTASY
import app.morphe.util.setExtensionIsPatchIncluded

private const val EXTENSION_CLASS = "Lapp/morphe/extension/yahoofantasy/patches/HideAdsPatch;"

/**
 * The app's ad policy: true when ads must not be shown, which the app sets for its top
 * subscription tier. Every ad slot, the ads SDK, video ads and ad-free article links ask it.
 * Its no-argument variant calls this one, so changing this one covers both.
 */
internal object AdsDisabledFingerprint : Fingerprint(
    definingClass = "Lcom/yahoo/mobile/client/android/fantasyfootball/ads/FantasyAdPolicy;",
    returnType = "Z",
    parameters = listOf("L"),
)

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Hides ads, including video ads. Can be turned off.",
) {
    compatibleWith(COMPATIBILITY_YAHOO_FANTASY)

    dependsOn(settingsPatch)

    execute {
        AdsDisabledFingerprint.method.apply {
            val locals = implementation!!.registerCount - parameterTypes.size - 1
            check(locals >= 1) { "No free register in the ad policy" }

            addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $EXTENSION_CLASS->hideAds()Z
                    move-result v0
                    if-eqz v0, :original
                    return v0
                    :original
                    nop
                """
            )
        }

        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}
