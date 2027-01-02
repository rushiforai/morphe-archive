package dev.hyzor.patches.chesscom.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    const val CHESSCOM_PACKAGE = "com.chess"

    // The supported target (versionCode 280205).
    const val CHESSCOM_VERSION = "4.10.42-googleplay"

    val COMPATIBILITY = Compatibility(
        packageName = CHESSCOM_PACKAGE,
        name = "Chess.com",
        targets = listOf(AppTarget(version = CHESSCOM_VERSION, minSdk = 28)),
    )


    const val EXTENSION_FILE = "extensions/chesscom.mpe"
    const val EXTENSION_PACKAGE = "Ldev/hyzor/extension/chesscom"

    const val UTILS = "$EXTENSION_PACKAGE/Utils;"
    const val FEATURES = "$EXTENSION_PACKAGE/Features;"
    const val SETTINGS_ACTIVITY = "dev.hyzor.extension.chesscom.settings.MorpheSettingsActivity"
    const val UPSELLS = "$EXTENSION_PACKAGE/upsell/Upsells;"

    const val GAME_TIME = "Lcom/chess/entities/GameTime;"
    const val JAVA_MATH = "Ljava/lang/Math;"

    /** The framework calls that can set FLAG_SECURE, shared by the matcher and the rewrite hook. */
    internal data class FlagSecureHook(
        val definingClass: String,
        val name: String,
        val parameters: List<String>,
        val optional: Boolean = false,
    )

    internal val FLAG_SECURE_HOOKS = listOf(
        FlagSecureHook("Landroid/view/Window;", "setFlags", listOf("I", "I")),
        FlagSecureHook("Landroid/view/Window;", "addFlags", listOf("I")),
        FlagSecureHook("Landroid/view/SurfaceView;", "setSecure", listOf("Z"), optional = true),
    )
}
