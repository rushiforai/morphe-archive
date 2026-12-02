package app.morphe.patches.youtube.layout

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.keepViewHidden
import app.morphe.util.returnEarly

@Suppress("unused")
val hideTutorialClingsPatch = patch(
    name = "Hide tutorial clings",
    description = "Hides first-run coach marks and tutorial popups (`ClingTutorialView`, `ClingView`).",
    default = true,
) {
    category("Layout")
    compatibleWith(*AppCompatibilities.youtube())

    execute {
        ClingTutorialViewCtorFingerprint.classDef.keepViewHidden()
        ClingViewCtorFingerprint.classDef.keepViewHidden()
    }
}

@Suppress("unused")
val hideScrubPreviewPatch = patch(
    name = "Hide scrub preview thumbnails",
    description = "Hides the storyboard preview shown while dragging the seek bar (main player and Shorts).",
    default = false,
) {
    category("Player")
    compatibleWith(*AppCompatibilities.youtube())

    execute {
        YoutubeScrubbedPreviewCtorFingerprint.classDef.keepViewHidden()
        ReelScrubbedPreviewCtorFingerprint.classDef.keepViewHidden()
    }
}

@Suppress("unused")
val hideOfflineArrowPatch = patch(
    name = "Hide offline download arrows",
    description = "Hides the download availability arrow (`OfflineArrowView`) on video thumbnails.",
    default = false,
) {
    category("Layout")
    compatibleWith(*AppCompatibilities.youtube())

    execute {
        OfflineArrowViewCtorFingerprint.classDef.keepViewHidden()
    }
}

@Suppress("unused")
val disableStartupSplashAnimationPatch = patch(
    name = "Disable startup splash animation",
    description = "Skips YouTube's in-app Rive/Lottie launch splash animation so cold start opens " +
        "directly into the UI without risking a blank screen.",
    default = true,
) {
    category("Layout")
    compatibleWith(*AppCompatibilities.youtube())

    execute {
        StartupSplashAnimationFingerprint.method.returnEarly()
    }
}
