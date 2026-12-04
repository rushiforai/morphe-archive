package app.template.patches.flashscore.premium

import app.morphe.patcher.Fingerprint

// The DataStore key enum of the subscription flag (R8-renamed, fyn in 26.12.1): the only class
// whose static initialiser names "HAS_ACTIVE_SUBSCRIPTION" (enum names survive R8).
internal object SubscriptionKeyEnumFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    strings = listOf("HAS_ACTIVE_SUBSCRIPTION"),
)
