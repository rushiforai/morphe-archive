package app.adish.patches.music.lehra

import app.adish.patches.shared.Constants.COMPATIBILITY_LEHRA_PRO
import app.adish.patches.shared.Constants.COMPATIBILITY_LEHRA_SARANGI
import app.adish.patches.shared.Constants.COMPATIBILITY_LEHRA_ULTIMATE
import app.adish.patches.shared.createGmsCoreSupportPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

private const val PREFS_CLASS = "Lau/com/lehrastudio/utils/PreferencesManager;"

private object IsProUnlockedFingerprint : Fingerprint(
    definingClass = PREFS_CLASS,
    name = "isProUnlocked",
    returnType = "Z",
    parameters = listOf(),
)

private object IsStudioUnlockedFingerprint : Fingerprint(
    definingClass = PREFS_CLASS,
    name = "isStudioUnlocked",
    returnType = "Z",
    parameters = listOf(),
)

private object IsSubscriptionFingerprint : Fingerprint(
    definingClass = PREFS_CLASS,
    name = "isSubscription",
    returnType = "Z",
    parameters = listOf(),
)

private object IsUpgradedFingerprint : Fingerprint(
    definingClass = PREFS_CLASS,
    name = "isUpgraded",
    returnType = "Z",
    parameters = listOf(),
)

private fun createLehraUnlockPatch(compatibility: Compatibility) = patch(
    name = "Unlock Premium",
    description = "Forces Lehra Studio Pro/Studio/Subscription/Upgraded flags to true.",
    default = true,
) {
    compatibleWith(compatibility)

    execute {
        IsProUnlockedFingerprint.method.returnEarly(true)
        runCatching { IsStudioUnlockedFingerprint.method }.getOrNull()?.returnEarly(true)
        runCatching { IsSubscriptionFingerprint.method }.getOrNull()?.returnEarly(true)
        runCatching { IsUpgradedFingerprint.method }.getOrNull()?.returnEarly(true)
    }
}

@Suppress("unused")
val lehraProUnlockPatch = createLehraUnlockPatch(COMPATIBILITY_LEHRA_PRO)

@Suppress("unused")
val lehraSarangiUnlockPatch = createLehraUnlockPatch(COMPATIBILITY_LEHRA_SARANGI)

@Suppress("unused")
val lehraUltimateUnlockPatch = createLehraUnlockPatch(COMPATIBILITY_LEHRA_ULTIMATE)

@Suppress("unused")
val lehraProGmsCorePatch = createGmsCoreSupportPatch(
    compatibility = COMPATIBILITY_LEHRA_PRO,
    spoofedSignatureSha1 = "c51f45182848e1ba1091e8e9ee51d2baf69d86f7",
)

@Suppress("unused")
val lehraSarangiGmsCorePatch = createGmsCoreSupportPatch(
    compatibility = COMPATIBILITY_LEHRA_SARANGI,
    spoofedSignatureSha1 = "a319473616302455a57aa3a5037e2679be9bbf4b",
)

@Suppress("unused")
val lehraUltimateGmsCorePatch = createGmsCoreSupportPatch(
    compatibility = COMPATIBILITY_LEHRA_ULTIMATE,
    spoofedSignatureSha1 = "10aa10f0025380ea5f423f432e5ca1ae83ba5942",
)
