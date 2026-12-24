package app.tweakbox.patches.shared

import app.morphe.patcher.patch.packageMetadata

/**
 * True for the Reddit build whose screens still have the older bytecode shape these patches keep a `*LegacyFingerprint`
 * for. Newer targets use the main fingerprint. The gate is an explicit version, never a probe of the bytecode.
 */
internal val isLegacyRedditBuild: Boolean
    get() = packageMetadata.versionName == LEGACY_REDDIT_VERSION

private const val LEGACY_REDDIT_VERSION = "2026.49.0"
