package app.morphe.patches.googlephotos.misc.bento

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal

/**
 * Dynamically constructs the Bento account-menu model builder fingerprint using the APK's
 * resolved `og_ai_tier_label_format` string resource ID (avoiding hardcoded hex IDs that
 * shift across Google Photos releases).
 */
internal fun bentoModelBuilderFingerprint(aiTierLabelResId: Long) = Fingerprint(
    filters = listOf(
        literal(aiTierLabelResId),
    ),
)
