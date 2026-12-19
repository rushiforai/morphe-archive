package app.template.patches.runna.shared

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.template.patches.runna.shared.Constants.COMPATIBILITY_RUNNA
import java.io.File

/**
 * Runna's share-screen overlays (the gradients, the Parkrun gradient and the
 * Global Running Day logo) are React-Native-Skia SVGs bundled in the APK:
 *
 *   res/raw/assets_skiasvgs_shareyourrun_gradient.skiasvg
 *   res/raw/assets_skiasvgs_shareyourrun_parkrun_gradient.skiasvg
 *   res/raw/assets_skiasvgs_shareyourrun_global_running_day_logo.skiasvg
 *   res/raw/assets_skiasvgs_shareyourrun_global_running_day_logo_monochrome.skiasvg
 *
 * They are plain files in the APK, so they can be swapped for custom artwork
 * without touching a single line of app code.
 *
 * The replacement files are chosen at patch time through environment variables
 * (absolute paths):
 *
 *   RUNNA_SHARE_GRADIENT      → the "gradient" overlay
 *   RUNNA_SHARE_PARKRUN       → the Parkrun gradient overlay
 *   RUNNA_SHARE_LOGO          → the Global Running Day logo
 *   RUNNA_SHARE_LOGO_MONO     → the monochrome variant of that logo
 *
 * Unset variables leave the stock overlay in place, so the patch is a no-op by
 * default. The replacement must be a valid Skia SVG (same role as the stock
 * file: same viewBox semantics, same colour usage).
 */
@Suppress("unused")
val runnaShareOverlayPatch = patch(
    name = "Custom share-screen overlays",
    description = "Swaps the share-screen SVG overlays (gradient, Parkrun gradient, " +
        "Running Day logo) for custom artwork. The files are picked at patch time " +
        "with the RUNNA_SHARE_GRADIENT / RUNNA_SHARE_PARKRUN / RUNNA_SHARE_LOGO / " +
        "RUNNA_SHARE_LOGO_MONO environment variables; unset variables keep the stock " +
        "overlay, so the patch does nothing on its own.",
    default = true,
) {
    category("Customisation")
    compatibleWith(COMPATIBILITY_RUNNA)

    execute {
        val replacements = mapOf(
            "RUNNA_SHARE_GRADIENT" to
                "res/raw/assets_skiasvgs_shareyourrun_gradient.skiasvg",
            "RUNNA_SHARE_PARKRUN" to
                "res/raw/assets_skiasvgs_shareyourrun_parkrun_gradient.skiasvg",
            "RUNNA_SHARE_LOGO" to
                "res/raw/assets_skiasvgs_shareyourrun_global_running_day_logo.skiasvg",
            "RUNNA_SHARE_LOGO_MONO" to
                "res/raw/assets_skiasvgs_shareyourrun_global_running_day_logo_monochrome.skiasvg",
        )

        var replaced = 0
        replacements.forEach { (variable, resourcePath) ->
            val source = System.getenv(variable)?.trim()
            if (source.isNullOrEmpty()) return@forEach
            val file = File(source)
            if (!file.isFile) {
                throw app.morphe.patcher.patch.PatchException(
                    "$variable points at a missing file: $source",
                )
            }
            val target = resourceFile(resourcePath, true)
            target.writeBytes(file.readBytes())
            replaced++
        }
        if (replaced == 0) {
            // Nothing configured — leave the stock overlays alone.
        }
    }
}
