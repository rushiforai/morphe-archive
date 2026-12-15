package app.dan.patches.chotot.performance

import app.dan.patches.chotot.ads.hideAdsPatch
import app.dan.patches.chotot.shared.Constants.COMPATIBILITY_CHOTOT
import app.dan.patches.chotot.shared.setManifestMetaData
import app.dan.patches.chotot.settings.SETTINGS_CLASS
import app.dan.patches.chotot.settings.settingsPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val disableFirebasePerformancePatch = resourcePatch(
    name = "Disable Firebase Performance Monitoring",
    description = "Turns off Firebase Performance traces (network request and screen frame " +
        "instrumentation) and its logcat output, which is enabled in the release build.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CHOTOT)

    execute {
        setManifestMetaData(
            // Official runtime switch: https://firebase.google.com/docs/perf-mon/disable-sdk
            "firebase_performance_collection_deactivated" to "true",
            "firebase_performance_logcat_enabled" to "false",
        )
    }
}

@Suppress("unused")
val skipAdsSdkInitPatch = bytecodePatch(
    name = "Skip Google Ads SDK initialization",
    description = "Does not initialize the Google Mobile Ads SDK while ads are hidden. " +
        "Can be switched off in the 'Cài đặt patch' shortcut.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CHOTOT)
    dependsOn(hideAdsPatch)

    execute {
        // Both are static void with 2 free locals.
        listOf(MobileAdsInitializeFingerprint, MobileAdsInitializeWithListenerFingerprint).forEach {
            it.method.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $SETTINGS_CLASS->skipAdsInit()Z
                    move-result v0
                    if-eqz v0, :original
                    return-void
                """,
                ExternalLabel("original", it.method.getInstruction(0)),
            )
        }
    }
}

@Suppress("unused")
val disableFeedVideoAutoplayPatch = bytecodePatch(
    name = "Disable home feed video autoplay",
    description = "Stops video/GIF previews from auto-playing while scrolling the home feed. " +
        "Videos still play when a listing is opened. Can be switched off in 'Cài đặt patch'.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CHOTOT)

    dependsOn(settingsPatch)

    execute {
        // isAdHasVideo(I)Z has no free register, so the scroll listener is hooked instead
        // (8 registers, 6 locals). Without it no preview position is ever selected.
        TryUpdatingFirstVisibleItemPositionFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $SETTINGS_CLASS->disableFeedAutoplay()Z
                move-result v0
                if-eqz v0, :original
                return-void
            """,
            ExternalLabel("original", TryUpdatingFirstVisibleItemPositionFingerprint.method.getInstruction(0)),
        )
    }
}
