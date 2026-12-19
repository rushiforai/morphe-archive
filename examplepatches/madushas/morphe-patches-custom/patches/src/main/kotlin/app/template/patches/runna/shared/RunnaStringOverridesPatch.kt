package app.template.patches.runna.shared

import app.morphe.patcher.patch.patch
import app.template.patches.runna.shared.Constants.COMPATIBILITY_RUNNA
import app.template.patches.shared.HERMES_BUNDLE_PATH
import app.template.patches.shared.hermesApply
import java.io.File

/**
 * Generic string-override hook for the Hermes bundle.
 *
 * Every literal in the bundle lives in the Hermes string table, so any hardcoded
 * string (a URL, a label, a feature flag, an asset name) can be swapped with a
 * same-length replacement. The helper fails loudly when a pattern is missing or
 * ambiguous, so a typo can never silently corrupt the bundle.
 *
 * The overrides are read from a plain-text file whose path is given in the
 * RUNNA_STRING_OVERRIDES environment variable — one replacement per line,
 * `from|to`, with `#` starting a comment:
 *
 * ```
 * # the JS event tracker endpoint
 * https://www.runna.com/events|https://127.0.0.1.invalid/xx
 * RUNNA_LABEL_OLD|RUNNA_LABEL_NEW
 * ```
 *
 * Both strings must have the same byte length (the Hermes string table stores
 * lengths inline; changing one would shift every following offset).
 *
 * With the variable unset the patch does nothing — it is safe to ship enabled.
 */
private const val OVERRIDES_ENV = "RUNNA_STRING_OVERRIDES"

@Suppress("unused")
val runnaStringOverridesPatch = patch(
    name = "Custom string overrides",
    description = "Swaps hardcoded strings in the Hermes bundle using a list of " +
        "same-length replacements (`from|to` per line), read from the file named by " +
        "the $OVERRIDES_ENV environment variable. Unset → the patch does nothing.",
    default = true,
) {
    category("Customisation")
    compatibleWith(COMPATIBILITY_RUNNA)

    execute {
        val path = System.getenv(OVERRIDES_ENV)?.trim()
        if (path.isNullOrEmpty()) return@execute

        val file = File(path)
        if (!file.isFile) {
            throw app.morphe.patcher.patch.PatchException(
                "$OVERRIDES_ENV points at a missing file: $path",
            )
        }
        val overrides = file.readLines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") && it.contains("|") }
            .map { line ->
                val separator = line.indexOf('|')
                line.substring(0, separator) to line.substring(separator + 1)
            }
            .filter { (from, to) -> from.isNotEmpty() && from != to }
            .toSet()

        if (overrides.isEmpty()) return@execute

        hermesApply(
            overrides.map { (from, to) ->
                from.toByteArray(Charsets.UTF_8) to to.toByteArray(Charsets.UTF_8)
            }.toSet(),
            "$HERMES_BUNDLE_PATH (string overrides from $path)",
        )
    }
}
