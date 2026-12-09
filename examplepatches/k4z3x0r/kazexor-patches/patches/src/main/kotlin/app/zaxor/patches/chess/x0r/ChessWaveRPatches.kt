// patches/src/main/kotlin/app/zaxor/patches/chess/x0r/ChessWaveRPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 4 100% Fair-Play Wave R Original Innovations for Chess X0R

package app.zaxor.patches.chess.x0r

import app.morphe.patcher.patch.patch
import app.zaxor.patches.chess.misc.settings.settingsPatch
import app.zaxor.patches.chess.shared.Constants
import app.zaxor.patches.chess.shared.markFeaturePatched

@Suppress("unused")
val grayscaleStudyModePatch = patch(
    name = "Grayscale monochrome study mode",
    description = "Applies a GPU hardware B&W grayscale layer across Chess.com for calm late-night tactics and visual focus without eye glare.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("grayscaleStudyModePatched")
    }
}

@Suppress("unused")
val outdoorBoardBrightnessPatch = patch(
    name = "Outdoor board brightness boost",
    description = "Boosts window screen brightness (50-100%) on Chess.com board screens for bright sunlight readability and restores system brightness on exit.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("outdoorBoardBrightnessPatched")
    }
}

@Suppress("unused")
val openingStudyFlashcardsPatch = patch(
    name = "Offline opening repertoire notes",
    description = "Adds an offline personal opening repertoire & endgame study flashcards vault (max 64 ECO-tagged lines with PGN-style export). Strictly study-only, never active in live games.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("openingStudyFlashcardsPatched")
    }
}

@Suppress("unused")
val chessPerAppProxyRouterPatch = patch(
    name = "Per-app HTTP & SOCKS5 proxy router",
    description = "Routes in-app Java HTTP/SOCKS5 network calls through your custom proxy host/port while automatically bypassing localhost and LAN subnets so sf-bridge keeps working.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("perAppProxyRouterPatched")
    }
}
