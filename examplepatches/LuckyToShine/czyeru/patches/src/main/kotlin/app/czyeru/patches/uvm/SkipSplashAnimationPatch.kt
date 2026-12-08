package app.czyeru.patches.uvm

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.czyeru.patches.shared.Constants.COMPATIBILITY_UVM
import java.util.logging.Logger

/** The Lottie animation of the splash screen. Only `SplashScreen` uses it. */
private const val SPLASH = "res/raw/loading_uvm.json"

/** The composition header of version 1.0.63: 60 frames at 25 fps, 2.4 seconds. */
private const val HEADER = "\"fr\":25,\"ip\":0,\"op\":60,"
private const val SHORT_HEADER = "\"fr\":25,\"ip\":0,\"op\":1,"

/**
 * The splash screen plays its animation once and only goes on when the animation ends. Ending the
 * composition after its first frame removes the 2.4 second wait. The layers are left alone.
 */
@Suppress("unused")
val skipSplashAnimationPatch = resourcePatch(
    name = "Skip splash animation",
    description = "Ends the logo animation at start-up after its first frame instead of 2.4 seconds. " +
        "The app still checks your session before it opens.",
    default = true
) {
    compatibleWith(COMPATIBILITY_UVM)

    execute {
        val file = get(SPLASH, true)
        if (!file.isFile) throw PatchException("$SPLASH was not found")
        val text = file.readText()
        // The composition's own keys come before its assets. Layers further down have their own "op".
        val header = text.substringBefore("\"assets\"")
        if (header.length == text.length || header.indexOf(HEADER) < 0 || header.indexOf(HEADER) != header.lastIndexOf(HEADER)) {
            throw PatchException("The splash animation is not the expected one. This patch only supports Conexión Lince UVM 1.0.63.")
        }
        file.writeText(header.replace(HEADER, SHORT_HEADER) + text.substring(header.length))

        Logger.getLogger("UvmSplash").info("Splash animation shortened to one frame")
    }
}
