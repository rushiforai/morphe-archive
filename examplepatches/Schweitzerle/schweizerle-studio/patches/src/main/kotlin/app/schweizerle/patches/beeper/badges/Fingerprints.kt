package app.schweizerle.patches.beeper.badges

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall

private const val BADGE_SIZE_DP_BITS = 1101004800L // 20f
private const val MONO_DISC_DP_BITS = 1098907648L // 16f

/**
 * The messenger logo at the corner of an avatar: (logo drawable, changed flags, composer,
 * colored). A 20 dp box with a disc in a theme color sits at the bottom end; colored logos are
 * drawn straight on it, monochrome ones on a 16 dp inner disc in another theme color.
 */
internal object NetworkBadgeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I", "I", "L", "Z"),
    filters = listOf(
        literal(BADGE_SIZE_DP_BITS),
        methodCall(definingClass = "Landroidx/compose/foundation/layout/b;", name = "o"),
        literal(MONO_DISC_DP_BITS),
    ),
)
