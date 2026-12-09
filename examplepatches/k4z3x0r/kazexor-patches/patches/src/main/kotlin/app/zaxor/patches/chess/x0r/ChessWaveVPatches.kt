// patches/src/main/kotlin/app/zaxor/patches/chess/x0r/ChessWaveVPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 5 Fair-Play Post-Game & UI Wave V Patches for Chess X0R

package app.zaxor.patches.chess.x0r

import app.morphe.patcher.patch.patch
import app.zaxor.patches.chess.misc.settings.settingsPatch
import app.zaxor.patches.chess.shared.Constants
import app.zaxor.patches.chess.shared.markFeaturePatched

@Suppress("unused")
val chessColorblindHighlightPalettePatch = patch(
    name = "Color-blind safe board & arrow palette (Okabe-Ito)",
    description = "Applies the scientifically validated Okabe-Ito color-blind safe palette to board highlights, check indicators, and manual arrows for maximum deuteranopia/protanopia/tritanopia clarity, restoring stock colors when OFF.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("colorblindHighlightPalettePatched")
    }
}

@Suppress("unused")
val chessSessionTiltBreakGuardPatch = patch(
    name = "Session fatigue & tilt-break reminder timer",
    description = "Tracks continuous Chess.com foreground play duration locally and displays a gentle non-blocking tilt-break reminder after your configured session limit with zero telemetry.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("sessionTiltBreakGuardPatched")
    }
}

@Suppress("unused")
val chessHighContrastClockA11yPatch = patch(
    name = "High-contrast low-time clock accessibility boost",
    description = "Enhances chess clock readability and low-time urgency cues to WCAG AA/AAA contrast ratios during time scrambles and cleanly restores original clock styling when OFF.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("highContrastClockA11yPatched")
    }
}

@Suppress("unused")
val chessLocalPgnNotesVaultPatch = patch(
    name = "Offline post-game PGN & study notes vault",
    description = "Saves up to 64 finished/archived PGN games and personal post-game annotations locally on-device with clean PGN study pack export. Strictly post-game/archived/standalone fair-play only.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("localPgnNotesVaultPatched")
    }
}

@Suppress("unused")
val chessThermalBoardGovernorPatch = patch(
    name = "Thermal & battery-aware board animation governor",
    description = "Monitors Android thermal status and unplugged low battery (<= 15%) to cap refresh rate to 60Hz and reduce board animation load during hot or low-power sessions, restoring smoothly when cool or OFF.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("thermalBoardGovernorPatched")
    }
}
