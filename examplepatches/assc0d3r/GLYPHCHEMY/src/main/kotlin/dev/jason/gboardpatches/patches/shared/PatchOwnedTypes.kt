package dev.jason.gboardpatches.patches.shared

/**
 * Type descriptors of the code this project merges into the APK's dex through an extension carrier.
 *
 * A whole-dex shape scan sees those classes sitting next to Gboard's, and several patches fail
 * closed when a shape matches more than once, so one of our helpers that happens to have the shape
 * takes the patch down with it. Per-app profiles hit exactly that: paired with Frosted Glass, which
 * pulls the carrier, its incognito scan reported `AtMentionSafety.isSensitiveOrIncognitoField` and
 * `GboardManualIncognitoPolicy.stockRequested` as further predicates, and the patch refused to run.
 *
 * Every resolution that answers "which Gboard class is this?" therefore has to ignore these
 * packages. Ours is never the right answer to that question.
 */
internal val PATCH_OWNED_PACKAGES = listOf(
    "Ldev/jason/gboardpatches/",
    "Ldev/custom/gboardpatches/",
    "Ldev/srwi/gintype/",
)

internal fun isPatchOwned(type: String): Boolean = PATCH_OWNED_PACKAGES.any(type::startsWith)
