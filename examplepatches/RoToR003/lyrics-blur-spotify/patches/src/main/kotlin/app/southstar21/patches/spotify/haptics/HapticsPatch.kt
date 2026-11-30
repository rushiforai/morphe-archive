package app.southstar21.patches.spotify.haptics

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.southstar21.patches.spotify.shared.Constants.COMPATIBILITY_SPOTIFY

private const val EXTENSION_CLASS =
    "Lapp/southstar21/extension/spotify/haptics/HapticsExtension;"

private const val VIEW_FIELD = "Landroid/view/View;"

/**
 * Spotify's two LocalHapticFeedback implementations (Compose). Both receive one internal
 * semantic code and translate it into View.performHapticFeedback / a predefined VibrationEffect.
 * Obfuscated in 9.2.4.2644; the patch is tied to this one build (verified AppTarget only), so
 * the names below are expected to match exactly.
 *
 * Lp/d2z;->a(I)V  — pure performHapticFeedback mapping, ignores the system haptics setting.
 * Lp/zdq1;->a(I)V — honors Settings.System haptic_feedback_enabled; one branch uses
 *                   Vibrator.vibrate(createPredefined(EFFECT_CLICK)).
 *
 * Both hold the anchor view in field "a" (Landroid/view/View;), which is what the injected call
 * hands to the extension.
 */
private object ViewHandlerNoSettingFingerprint : Fingerprint(
    definingClass = "Lp/d2z;",
    name = "a",
    returnType = "V",
    parameters = listOf("I"),
)

private object ViewHandlerSystemSettingFingerprint : Fingerprint(
    definingClass = "Lp/zdq1;",
    name = "a",
    returnType = "V",
    parameters = listOf("I"),
)

/** Extension option-bake targets; the patch rewrites their bodies with `return <const>`. */
private object ExtensionStyleFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "style",
    returnType = "I",
    parameters = listOf(),
)

private object ExtensionIntensityFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "intensity",
    returnType = "I",
    parameters = listOf(),
)

/**
 * Tactile feedback: every tap plays a short, rich, amplitude-shaped vibration pattern instead
 * of Spotify's faint stock tick. Uniform across the whole app (the pattern does not depend on
 * what was tapped — only on the chosen options), and designed for modern LRA motors
 * (amplitude-controllable): firm attack, firm body, quick decay.
 *
 * Respects the system-wide "Touch feedback" setting: when it is off, this patch stays silent.
 */
@Suppress("unused")
val spotifyTactileFeedbackPatch = bytecodePatch(
    name = "Tactile feedback",
    description = "Replaces Spotify's faint stock haptics with a strong, pleasant, uniform " +
        "vibration on every button press. Designed for amplitude-controllable linear motors " +
        "(e.g. the AAC ESA1016 family). Respects the system 'Touch feedback' setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)

    // Self-contained: bundles this repo's haptics extension (extensions/spotify) only.
    extendWith("extensions/spotify.mpe")

    val style by stringOption(
        key = "style",
        default = "tactile",
        // Morphe stringOption: keys are the human-readable names shown by the Manager,
        // values are the ids stored as the option value (see upstream intOption examples).
        values = mapOf(
            "Tactile (crisp, default)" to "tactile",
            "Bloom (rising swell)" to "bloom",
            "Double tap (two pulses)" to "double",
        ),
        title = "Haptic pattern",
        description = "The vibration shape played on every tap. 'Tactile' is a crisp attack with a " +
            "firm body and short decay; 'Bloom' rises into a thump with a soft tail; 'Double tap' " +
            "plays two distinct pulses.",
        required = true,
    )

    val intensity by stringOption(
        key = "intensity",
        default = "standard",
        values = mapOf(
            "Soft" to "soft",
            "Standard (recommended)" to "standard",
            "Strong" to "strong",
        ),
        title = "Vibration strength",
        description = "Amplitude of the pattern. 'Standard' is already firmly felt; 'Strong' is the " +
            "most pronounced but may be too much in quiet environments. On motors without amplitude " +
            "control every pattern plays at full strength.",
        required = true,
    )

    execute {
        // Unknown values (e.g. a future Manager passing labels instead of ids) fall back to
        // the defaults instead of aborting the whole patch at apply time.
        val styleIndex = when (style) {
            "bloom" -> 0
            "tactile" -> 1
            "double" -> 2
            else -> 1
        }
        val intensityIndex = when (intensity) {
            "soft" -> 0
            "standard" -> 1
            "strong" -> 2
            else -> 1
        }
        ExtensionStyleFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, $styleIndex
                return v0
            """,
        )
        ExtensionIntensityFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, $intensityIndex
                return v0
            """,
        )

        // Behaviour replacement: play our pattern instead of the stock mapping. The original
        // body stays behind an early return as dead code — nothing can reach it.
        listOf(
            "d2z" to ViewHandlerNoSettingFingerprint,
            "zdq1" to ViewHandlerSystemSettingFingerprint,
        ).forEach { (tag, fingerprint) ->
            val method = runCatching { fingerprint.method }.getOrElse {
                error("Tactile feedback: $tag fingerprint not found — Spotify's code changed ($it)")
            }
            // Instance method a(I)V: p0 = this, p1 = the semantic code; field "a" holds the View.
            method.addInstructions(
                0,
                """
                    iget-object v0, p0, Lp/$tag;->a:$VIEW_FIELD
                    invoke-static { v0, p1 }, $EXTENSION_CLASS->play(${VIEW_FIELD}I)V
                    return-void
                """,
            )
        }
    }
}
