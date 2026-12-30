package app.template.patches.simpleradio.misc.rating

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_SIMPLERADIO

internal val SIMPLERADIO_RATER = listOf("app_rate_rate_intent_date", "app_rate_show")

// Every prompt (after play, stop, a favourite or a tune-in) is decided and shown here (z8.a.k); the argument names the trigger.
internal object ShowRaterFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    strings = SIMPLERADIO_RATER,
)

@Suppress("unused")
val disableRatingPromptsPatch = bytecodePatch(
    name = "Disable rating prompts",
    description = "Disables the prompts to rate the app.",
) {
    compatibleWith(COMPATIBILITY_SIMPLERADIO)

    execute { ShowRaterFingerprint.method.returnEarly() }
}
