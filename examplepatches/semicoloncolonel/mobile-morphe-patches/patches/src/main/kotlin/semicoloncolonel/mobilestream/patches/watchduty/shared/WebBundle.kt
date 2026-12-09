package semicoloncolonel.mobilestream.patches.watchduty.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext

// Watch Duty is a Capacitor app: the interface, its analytics, and its pop-ups
// are one Vite bundle, assets/public/assets/index-<hash>.js. The hash changes
// with every release, so the bundle is found by its prefix. A source map ships
// beside it and is left alone.

private const val ASSETS_DIR = "assets/public/assets"

/**
 * Applies [edits] to the app's main JavaScript bundle. Each edit is a regex and
 * its replacement, and each must match at least [Edit.minMatches] times, so a
 * release that renames the code fails the patch instead of shipping unchanged.
 */
internal fun ResourcePatchContext.editWebBundle(vararg edits: Edit) {
    val dir = get(ASSETS_DIR)
    val bundles = dir.listFiles { file -> file.name.startsWith("index-") && file.name.endsWith(".js") }
        ?.filter { it.readText().contains("capacitor") }
        .orEmpty()
    val bundle = bundles.singleOrNull()
        ?: throw PatchException("Watch Duty: expected one index-*.js app bundle in $ASSETS_DIR, found ${bundles.size}")

    var text = bundle.readText()
    edits.forEach { edit ->
        val count = edit.pattern.findAll(text).count()
        if (count < edit.minMatches) {
            throw PatchException("Watch Duty: ${edit.label} matched $count times in ${bundle.name}, expected ${edit.minMatches}")
        }
        text = edit.pattern.replace(text, edit.replacement)
    }
    bundle.writeText(text)
}

internal class Edit(
    val label: String,
    pattern: String,
    val replacement: String,
    val minMatches: Int = 1,
) {
    val pattern = Regex(pattern)
}
