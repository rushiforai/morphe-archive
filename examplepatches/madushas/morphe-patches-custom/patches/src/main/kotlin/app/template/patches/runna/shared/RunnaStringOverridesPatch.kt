package app.template.patches.runna.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.template.patches.runna.shared.Constants.COMPATIBILITY_RUNNA
import app.template.patches.shared.HERMES_BUNDLE_PATH
import app.template.patches.shared.hermesApply
import app.template.patches.shared.patchLog
import app.template.patches.shared.sha256Hex

/**
 * Generic string-override hook for the Hermes bundle.
 *
 * Every literal in the bundle lives in the Hermes string table, so any hardcoded
 * string (a URL, a label, a feature flag, an asset name) can be swapped with a
 * same-length replacement. The helper fails loudly when a pattern is missing or
 * ambiguous, so a typo can never silently corrupt the bundle.
 *
 * Overrides are supplied through the `runnaStringOverrides` Morphe string
 * option — one replacement per line, `from|to`, with `#` starting a comment:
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
 * The patch is off by default; when explicitly enabled it refuses an empty
 * option instead of silently doing nothing.
 */
internal fun parseStringOverrideSpec(raw: String): Set<Pair<String, String>> =
    raw.lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.startsWith("#") && it.contains("|") }
        .map { line ->
            val separator = line.indexOf('|')
            line.substring(0, separator) to line.substring(separator + 1)
        }
        .filter { (from, to) -> from.isNotEmpty() && from != to }
        .toSet()

@Suppress("unused")
val runnaStringOverridesPatch = patch(
    name = "Custom string overrides",
    description = "Swaps hardcoded strings in the Hermes bundle using a list of " +
        "same-length replacements (`from|to` per line) supplied in the " +
        "runnaStringOverrides option.",
    default = false,
) {
    category("Customisation")
    compatibleWith(COMPATIBILITY_RUNNA)

    val overridesOption by stringOption(
        key = "runnaStringOverrides",
        default = null,
        title = "String overrides",
        description = "One `from|to` same-length replacement per line; lines starting " +
            "with # are comments. Empty = patch cannot be applied.",
        required = false,
    )

    execute {
        val raw = overridesOption?.trim().orEmpty()
        if (raw.isEmpty()) {
            throw PatchException(
                "Custom string overrides is enabled but runnaStringOverrides is empty. " +
                    "Supply `from|to` lines or disable the patch.",
            )
        }

        val overrides = parseStringOverrideSpec(raw)
        if (overrides.isEmpty()) {
            throw PatchException(
                "runnaStringOverrides contains no usable `from|to` replacements.",
            )
        }

        patchLog(
            "String overrides: ${overrides.size} replacement(s), " +
                "inputSha256=${raw.toByteArray(Charsets.UTF_8).sha256Hex()}",
        )
        overrides.forEach { (from, to) ->
            patchLog("String overrides: '$from' -> '$to'")
        }

        hermesApply(
            overrides.map { (from, to) ->
                from.toByteArray(Charsets.UTF_8) to to.toByteArray(Charsets.UTF_8)
            }.toSet(),
            "$HERMES_BUNDLE_PATH (string overrides, inputSha256=" +
                "${raw.toByteArray(Charsets.UTF_8).sha256Hex()})",
        )
    }
}
