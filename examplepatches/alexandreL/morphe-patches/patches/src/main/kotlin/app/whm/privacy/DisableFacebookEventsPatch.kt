package app.whm.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.whm.shared.Constants.COMPATIBILITY_WHM

/**
 * `facebook_app_events` journalise des events applicatifs côté SDK Facebook
 * (`AppEventsLogger`). Les meta-data du manifest coupent l'auto-log et l'IDFA, mais pas les
 * appels explicites : on neutralise donc les méthodes publiques d'envoi.
 *
 * Chaque surcharge a une signature distincte (et donc un fingerprint unique).
 */
object FbLogEventString : Fingerprint(
    definingClass = "Lcom/facebook/appevents/AppEventsLogger;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;")
)

object FbLogEventStringDouble : Fingerprint(
    definingClass = "Lcom/facebook/appevents/AppEventsLogger;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "D")
)

object FbLogEventStringBundle : Fingerprint(
    definingClass = "Lcom/facebook/appevents/AppEventsLogger;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;")
)

object FbLogEventStringDoubleBundle : Fingerprint(
    definingClass = "Lcom/facebook/appevents/AppEventsLogger;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "D", "Landroid/os/Bundle;")
)

object FbLogPurchase : Fingerprint(
    definingClass = "Lcom/facebook/appevents/AppEventsLogger;",
    name = "logPurchase",
    returnType = "V",
    parameters = listOf("Ljava/math/BigDecimal;", "Ljava/util/Currency;")
)

object FbLogPurchaseBundle : Fingerprint(
    definingClass = "Lcom/facebook/appevents/AppEventsLogger;",
    name = "logPurchase",
    returnType = "V",
    parameters = listOf("Ljava/math/BigDecimal;", "Ljava/util/Currency;", "Landroid/os/Bundle;")
)

object FbLogPushNotification : Fingerprint(
    definingClass = "Lcom/facebook/appevents/AppEventsLogger;",
    name = "logPushNotificationOpen",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;")
)

object FbLogPushNotificationAction : Fingerprint(
    definingClass = "Lcom/facebook/appevents/AppEventsLogger;",
    name = "logPushNotificationOpen",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;", "Ljava/lang/String;")
)

@Suppress("unused")
val disableFacebookEventsPatch = patch(
    name = "Disable Facebook app events",
    description = "Neutralise l'envoi des events applicatifs vers le SDK Facebook.",
    default = true
) {
    compatibleWith(COMPATIBILITY_WHM)

    execute {
        listOf(
            FbLogEventString,
            FbLogEventStringDouble,
            FbLogEventStringBundle,
            FbLogEventStringDoubleBundle,
            FbLogPurchase,
            FbLogPurchaseBundle,
            FbLogPushNotification,
            FbLogPushNotificationAction
        ).forEach { it.method.returnEarly() }
    }
}
