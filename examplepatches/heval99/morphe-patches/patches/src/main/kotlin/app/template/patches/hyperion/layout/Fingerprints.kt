package app.template.patches.hyperion.layout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.string

// Kotlin's IntProgression(first, last, step) constructor. R8 inlines IntRange(first, last) into
// a direct call of this super constructor, so every slider range in the settings pages is built
// with it. Its "Step must be non-zero." check is Kotlin stdlib text and unique in the app.
internal object IntProgressionInitFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf("I", "I", "I"),
    strings = listOf("Step must be non-zero."),
)

// The Grid settings page builder: a static one-argument page factory whose page key is "grid".
// Its drawer row height slider (70..130) comes before the key, which the two other "grid"
// readers do not have.
internal object GridSettingsPageFingerprint : Fingerprint(
    isStatic = true,
    filters = listOf(
        literal(70),
        literal(130),
        string("grid"),
    ),
    custom = { method, _ -> method.parameterTypes.size == 1 && method.returnType.startsWith("L") },
)
