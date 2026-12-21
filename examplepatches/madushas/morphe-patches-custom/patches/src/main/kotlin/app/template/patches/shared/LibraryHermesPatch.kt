package app.template.patches.shared

import app.morphe.patcher.patch.rawResourcePatch

/**
 * Hermes bytecode patch — compatibility wrapper for the former streaming variant.
 *
 * This used to have its own Boyer-Moore loop with no version whitelist, no footer
 * verification, no uniqueness enforcement and no post-write check. It now routes
 * through the same hardened [hermesApply] helper as every other Hermes-editing
 * patch: magic/length/version checks, existing SHA-1 footer verification,
 * unique-match enforcement, post-write re-read assertion, and optional validator.
 *
 * Kept under the old name so callers that import `hermesPatchStreaming` keep
 * compiling; use [hermesPatch] for new code.
 */
@Suppress("unused")
fun hermesPatchStreaming(supplier: () -> Set<Pair<String, String>>) =
    rawResourcePatch {
        execute {
            hermesApply(
                supplier().map { (from, to) ->
                    from.hexToHermesBytes() to to.hexToHermesBytes()
                }.toSet(),
                "$HERMES_BUNDLE_PATH (streaming)",
            )
        }
    }

private fun String.hexToHermesBytes(): ByteArray =
    trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        .map { it.toInt(16).toByte() }.toByteArray()
