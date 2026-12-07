/*
 * Derived from hyzor/hyzor-morphe-patches & ImNoammm/Noams-Morphe-Patches (GPL-3.0),
 * adapted for KazeXor Chess X0R (Morphe Patcher 2.7).
 */
package app.zaxor.patches.chess.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

internal object Constants {
    const val CHESSCOM_PACKAGE = "com.chess"

    /** Latest official Google Play stable release (versionCode 280151, verified SourceStamp). */
    const val CHESSCOM_VERSION = "4.10.33-googleplay"

    /** Verified Chess.com official signing certificate SHA-256 digest. */
    const val CHESSCOM_SIGNATURE_SHA256 =
        "aa8c9ff93efbdc4226a113e49fc9645b2c02092a314305da2d76be6cdf8abfc3"

    const val CATEGORY_SETTINGS = "Settings & Core"
    const val CATEGORY_ANALYSIS = "Analysis & Puzzles"
    const val CATEGORY_BOARD = "Board & Gameplay"
    const val CATEGORY_INTERFACE = "Interface & Themes"
    const val CATEGORY_PRIVACY = "Privacy & System"

    val COMPATIBILITY = Compatibility(
        packageName = CHESSCOM_PACKAGE,
        name = "Chess.com",
        description = "Chess X0R: 100% Non-Root, Fair-Play Chess.com suite with offline Stockfish 19 post-game analysis, Lichess puzzles, manual arrows, Zen Mode, 120Hz, AMOLED/6 dark palettes, bilingual VI/EN Studio UI, and privacy hardening.",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x81B64C,
        formFactor = FormFactor.MOBILE,
        signatures = setOf(CHESSCOM_SIGNATURE_SHA256),
        targets = listOf(
            AppTarget(version = CHESSCOM_VERSION, minSdk = 28),
            AppTarget(version = null, isExperimental = true, minSdk = 28),
        ),
    )

    const val COMPATIBILITY_CHESS_ALIAS = CHESSCOM_PACKAGE
    const val EXTENSION_FILE = "extensions/chess.mpe"
    const val EXTENSION_PACKAGE = "Lapp/zaxor/extension/chess"

    const val UTILS = "$EXTENSION_PACKAGE/Utils;"
    const val FEATURES = "$EXTENSION_PACKAGE/Features;"
    const val SETTINGS_ACTIVITY = "app.zaxor.extension.chess.settings.ChessX0RSettingsActivity"
    const val UPSELLS = "$EXTENSION_PACKAGE/upsell/Upsells;"
}
