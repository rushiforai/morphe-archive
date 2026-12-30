package app.quetta.patches.splash

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.quetta.patches.shared.Constants.COMPATIBILITY_QUETTA
import java.util.Base64
import java.util.logging.Logger

/**
 * Quetta 2.2.8 styles `0x7f1504bd` (values-v31 / values-v33, inherited by the launcher theme
 * `0x7f1504b7`) set `android:windowSplashScreenAnimatedIcon` to drawable `0x7f0903c9`.
 * That drawable has exactly two files:
 *   - res/BBG (xhdpi, 384x384)  -> let's call it the xhdpi density file
 *   - res/gP8 (xxhdpi, 576x576)
 * Both are the red Quetta "Q" logo. Replacing them with fully transparent lossless WebP images
 * of the same size removes the logo from the system splash screen on Android 12+.
 */
private const val SPLASH_ICON_XHDPI = "res/BBG"
private const val SPLASH_ICON_XXHDPI = "res/gP8"

// 384x384 fully transparent lossless WebP (34 bytes).
private const val TRANSPARENT_384_WEBP = "UklGRhoAAABXRUJQVlA4TA0AAAAvf8FfEAcQERGIiP4HAA=="
// 576x576 fully transparent lossless WebP (58 bytes).
private const val TRANSPARENT_576_WEBP = "UklGRjIAAABXRUJQVlA4TCUAAAAvP8KPEAcQERFQ0LYNU/7wu+OI/mf4z3/+85///Oc///nP/yIAAA=="

private val logger = Logger.getLogger("QuettaPatches")

@Suppress("unused")
val removeSplashLogoPatch = patch(
    name = "Remove splash logo",
    description = "Replaces the Quetta logo shown by the Android 12+ splash screen on launch with a fully transparent image."
) {
    compatibleWith(COMPATIBILITY_QUETTA)

    execute {
        val apkEntries = listApkEntries("res/").toSet()
        check(SPLASH_ICON_XHDPI in apkEntries && SPLASH_ICON_XXHDPI in apkEntries) {
            "Unexpected Quetta version: splash icon files ($SPLASH_ICON_XHDPI, $SPLASH_ICON_XXHDPI) were not found."
        }

        listOf(
            SPLASH_ICON_XHDPI to TRANSPARENT_384_WEBP,
            SPLASH_ICON_XXHDPI to TRANSPARENT_576_WEBP,
        ).forEach { (path, base64) ->
            val transparent = Base64.getDecoder().decode(base64)
            val file = resourceFile(path, false)
            file.writeBytes(transparent)
            if (file.length().toInt() != transparent.size) {
                throw PatchException("Failed to replace $path with a transparent image.")
            }
        }

        logger.info("Splash logo files replaced with transparent WebP images.")
    }
}
