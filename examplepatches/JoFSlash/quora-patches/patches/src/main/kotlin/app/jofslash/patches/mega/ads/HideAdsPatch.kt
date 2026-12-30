package app.jofslash.patches.mega.ads

import app.jofslash.patches.mega.shared.Constants.COMPATIBILITY_MEGA
import app.jofslash.patches.shared.blockNextGenGoogleAds
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

// toString() of the state behind the "Continue after the ad" dialog, shown before a file from a shared
// link opens. Its fields: showDialog, isAdLoading, isFeatureFlagEnabled, isGoogleConsentLoaded,
// canRequestAds, isAdsAllowedForScreen, currentAttemptCount, skipAdEvent.
internal object RewardedAdGateUiStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("RewardedAdGateUiState(showDialog="),
)

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Stops Google's ads from loading, also the ones you watch for a reward, and opens files from " +
            "shared links without asking you to watch an ad first. Paid features stay as they are.",
    default = true
) {
    category("Ads")
    compatibleWith(COMPATIBILITY_MEGA)

    execute {
        blockNextGenGoogleAds()

        // The dialog only shows while isFeatureFlagEnabled is set; without it the file opens straight away.
        val constructor = RewardedAdGateUiStateToStringFingerprint.classDef.methods.singleOrNull {
            it.name == "<init>" && it.parameterTypes.size == 8 && it.parameterTypes[2].toString() == "Z"
        } ?: throw PatchException("Couldn't find the rewarded ad gate's state constructor")
        constructor.addInstruction(0, "const/4 p3, 0x0")
    }
}
