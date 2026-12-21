package app.template.patches.runna.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import app.template.patches.runna.shared.Constants.COMPATIBILITY_RUNNA
import app.template.patches.shared.patchLog
import app.template.patches.shared.sha256Hex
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
 * Replacement files are selected at patch time through Morphe string options
 * (so the patch also works from Morphe Manager on a phone):
 *
 *   shareGradient   → the "gradient" overlay
 *   shareParkrun    → the Parkrun gradient overlay
 *   shareLogo       → the Global Running Day logo
 *   shareLogoMono   → the monochrome variant of that logo
 *
 * Empty options keep the stock overlay. The patch is off by default because it
 * is a user-customisation hook; if it is explicitly enabled with no option set
 * it fails loudly instead of silently doing nothing. Each effective input path
 * and its SHA-256 are logged for reproducibility.
 */
internal val RUNNA_SHARE_OVERLAY_OPTIONS = linkedMapOf(
    "shareGradient" to "res/raw/assets_skiasvgs_shareyourrun_gradient.skiasvg",
    "shareParkrun" to "res/raw/assets_skiasvgs_shareyourrun_parkrun_gradient.skiasvg",
    "shareLogo" to "res/raw/assets_skiasvgs_shareyourrun_global_running_day_logo.skiasvg",
    "shareLogoMono" to
        "res/raw/assets_skiasvgs_shareyourrun_global_running_day_logo_monochrome.skiasvg",
)

@Suppress("unused")
val runnaShareOverlayPatch = patch(
    name = "Custom share-screen overlays",
    description = "Swaps the share-screen SVG overlays (gradient, Parkrun gradient, " +
        "Running Day logo) for custom artwork. Set any of the shareGradient / " +
        "shareParkrun / shareLogo / shareLogoMono options to a local file path; unset " +
        "options keep the stock overlay.",
    default = false,
) {
    category("Customisation")
    compatibleWith(COMPATIBILITY_RUNNA)

    val shareGradient by stringOption(
        key = "shareGradient",
        default = null,
        title = "Gradient overlay file",
        description = "Local path to a .skiasvg replacing the share-screen gradient.",
        required = false,
    )
    val shareParkrun by stringOption(
        key = "shareParkrun",
        default = null,
        title = "Parkrun gradient overlay file",
        description = "Local path to a .skiasvg replacing the Parkrun gradient.",
        required = false,
    )
    val shareLogo by stringOption(
        key = "shareLogo",
        default = null,
        title = "Running Day logo file",
        description = "Local path to a .skiasvg replacing the Global Running Day logo.",
        required = false,
    )
    val shareLogoMono by stringOption(
        key = "shareLogoMono",
        default = null,
        title = "Monochrome Running Day logo file",
        description = "Local path to a .skiasvg replacing the monochrome Global Running Day logo.",
        required = false,
    )

    execute {
        val selected = mapOf(
            "shareGradient" to shareGradient,
            "shareParkrun" to shareParkrun,
            "shareLogo" to shareLogo,
            "shareLogoMono" to shareLogoMono,
        )
        var replaced = 0
        selected.forEach { (option, rawPath) ->
            val source = rawPath?.trim().orEmpty()
            if (source.isEmpty()) return@forEach
            val file = File(source)
            if (!file.isFile) {
                throw PatchException("$option points at a missing file: $source")
            }
            val bytes = file.readBytes()
            val resourcePath = RUNNA_SHARE_OVERLAY_OPTIONS.getValue(option)
            val target = resourceFile(resourcePath, true)
            target.writeBytes(bytes)
            patchLog(
                "Share overlay $option -> $resourcePath " +
                    "(input=$source sha256=${bytes.sha256Hex()} bytes=${bytes.size})",
            )
            replaced++
        }
        if (replaced == 0) {
            throw PatchException(
                "Custom share-screen overlays is enabled but none of shareGradient, " +
                    "shareParkrun, shareLogo or shareLogoMono is set. Set an input path " +
                    "or disable the patch.",
            )
        }
    }
}
