package app.template.patches.scores365.premium

import app.morphe.patcher.Fingerprint

// The entitlement data class every premium check reads (isPremium, getAdsFree, getTipster, getPlus,
// getDelayedNotifications, getNotificationSounds). The class name is kept un-obfuscated.
internal object EntitlementStateConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/scores365/billingClient/entitlement/EntitlementState;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Z", "Z", "Z", "Z", "Z", "Ljava/util/Set;", "Ljava/util/List;", "J", "Z"),
)
