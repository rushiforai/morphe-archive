package app.template.patches.runna.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.getReference
import app.template.patches.runna.shared.Constants.COMPATIBILITY_RUNNA
import app.template.patches.shared.patchLog
import app.template.patches.shared.sha256Hex
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Configurable API-response rewrites.
 *
 * Almost everything interesting in Runna — the plan weeks and their lock flags,
 * the subscription state, the share catalogue's availability, the plan's
 * workouts — comes from the backend, so it cannot be changed by editing the app
 * bundle. The one local lever is the response body itself: Expo SDK 57 installs
 * `expo/fetch` as the global fetch, so every response is decoded by Expo's text
 * callback, and that is where this patch rewrites the body before the app sees
 * it.
 *
 * Rewrites are supplied through the `runnaResponseRewrites` Morphe string option
 * as a semicolon-separated list of `from|to` pairs:
 *
 * ```
 * "isLocked":true|"isLocked":false;"lockedType":"FREE_TRIAL_LOCKED"|"lockedType":"NOT_LOCKED"
 * ```
 *
 * A pair whose `from` is not present in a response simply does nothing, so the
 * same list can cover many endpoints. The rewrite is applied to every response
 * body; it never changes the HTTP status, headers or length checks of the
 * upstream (the body is the same length only if the replacements are).
 *
 * Off by default; explicitly enabling it with an empty option fails loudly.
 */
internal fun parseResponseRewriteSpec(raw: String): List<Pair<String, String>> =
    raw.split(";")
        .map { it.trim() }
        .filter { it.isNotEmpty() && it.contains("|") }
        .map { entry ->
            val separator = entry.indexOf('|')
            entry.substring(0, separator) to entry.substring(separator + 1)
        }
        .filter { (from, to) -> from.isNotEmpty() && from != to }

@Suppress("unused")
val runnaResponseRewritesPatch = bytecodePatch(
    name = "Custom API response rewrites",
    description = "Rewrites fields in the API responses the app receives (plan locks, " +
        "subscription state, catalogue flags) using `from|to` pairs supplied in the " +
        "runnaResponseRewrites option.",
    default = false,
) {
    category("Customisation")
    compatibleWith(COMPATIBILITY_RUNNA)

    val rewritesOption by stringOption(
        key = "runnaResponseRewrites",
        default = null,
        title = "API response rewrites",
        description = "Semicolon-separated `from|to` pairs applied to every Expo fetch " +
            "text response body. Empty = patch cannot be applied.",
        required = false,
    )

    execute {
        val raw = rewritesOption?.trim().orEmpty()
        if (raw.isEmpty()) {
            throw PatchException(
                "Custom API response rewrites is enabled but runnaResponseRewrites is " +
                    "empty. Supply semicolon-separated `from|to` pairs or disable the patch.",
            )
        }

        val pairs = parseResponseRewriteSpec(raw)
        if (pairs.isEmpty()) {
            throw PatchException(
                "runnaResponseRewrites contains no usable `from|to` pairs.",
            )
        }

        patchLog(
            "Response rewrites: ${pairs.size} pair(s), " +
                "inputSha256=${raw.toByteArray(Charsets.UTF_8).sha256Hex()}",
        )
        pairs.forEach { (from, to) ->
            patchLog("Response rewrites: '$from' -> '$to'")
        }

        val textCallback = ExpoFetchTextResponseFingerprint.method
        val decodeIndex = textCallback.implementation!!.instructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.INVOKE_DIRECT &&
                instruction.getReference<MethodReference>()?.let { reference ->
                    reference.definingClass == "Ljava/lang/String;" &&
                        reference.name == "<init>" &&
                        reference.parameterTypes == listOf("[B", "Ljava/nio/charset/Charset;")
                } == true
        }
        if (decodeIndex < 0) {
            throw PatchException("Could not find the Expo fetch UTF-8 body decode.")
        }

        val decode = textCallback.getInstruction<FiveRegisterInstruction>(decodeIndex)
        val bodyRegister = decode.getRegisterC()
        val bytesRegister = decode.getRegisterD()
        val charsetRegister = decode.getRegisterE()
        if (setOf(bodyRegister, bytesRegister, charsetRegister).size != 3) {
            throw PatchException("Expo fetch text decode uses overlapping registers.")
        }

        val body = smaliRegisterName(textCallback, bodyRegister)
        val scratchA = smaliRegisterName(textCallback, bytesRegister)
        val scratchB = smaliRegisterName(textCallback, charsetRegister)

        val instructions = buildString {
            pairs.forEach { (from, to) ->
                appendLine("const-string $scratchA, \"${from.escapeForSmali()}\"")
                appendLine("const-string $scratchB, \"${to.escapeForSmali()}\"")
                appendLine(
                    "invoke-virtual {$body, $scratchA, $scratchB}, " +
                        "Ljava/lang/String;->replace(Ljava/lang/CharSequence;" +
                        "Ljava/lang/CharSequence;)Ljava/lang/String;",
                )
                appendLine("move-result-object $body")
            }
        }

        textCallback.addInstructions(decodeIndex + 1, instructions.trimIndent())
    }
}

/** Escapes a user-supplied string for a smali const-string literal. */
private fun String.escapeForSmali(): String =
    replace("\\", "\\\\").replace("\"", "\\\"")
