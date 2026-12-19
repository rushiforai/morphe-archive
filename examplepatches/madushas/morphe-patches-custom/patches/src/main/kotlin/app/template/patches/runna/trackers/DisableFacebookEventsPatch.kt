package app.template.patches.runna.trackers

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.template.patches.runna.RunnaKeys
import app.template.patches.runna.settings.RUNNA_HOOKS
import app.template.patches.runna.settings.markRunnaStatus
import app.template.patches.runna.settings.runnaSettingsPatch
import app.template.patches.runna.settings.wrapWithGate
import app.template.patches.runna.shared.Constants.COMPATIBILITY_RUNNA

/**
 * Facebook's app-events bridge (react-native-fbsdk-next). `AutoLogAppEventsEnabled`
 * only stops automatic events; the JavaScript layer explicitly logs purchases,
 * product items, push-notification opens and profile data through these methods.
 *
 * All five are fire-and-forget (no promise), so the wrapper just returns early.
 * Facebook initialization and login stay untouched — removing those hangs the app
 * at the splash (verified on-device, see docs/runna.md).
 */
private const val CLASS_NAME = "Lcom/facebook/reactnative/androidsdk/FBAppEventsLoggerModule;"

private val VOID_METHODS = mapOf(
    "logEvent" to listOf(
        "Ljava/lang/String;", "D", "Lcom/facebook/react/bridge/ReadableMap;",
    ),
    "logProductItem" to listOf(
        "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;",
        "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;",
        "Ljava/lang/String;", "D", "Ljava/lang/String;", "Ljava/lang/String;",
        "Ljava/lang/String;", "Ljava/lang/String;", "Lcom/facebook/react/bridge/ReadableMap;",
    ),
    "logPurchase" to listOf(
        "D", "Ljava/lang/String;", "Lcom/facebook/react/bridge/ReadableMap;",
    ),
    "logPushNotificationOpen" to listOf("Lcom/facebook/react/bridge/ReadableMap;"),
    "setUserData" to listOf("Lcom/facebook/react/bridge/ReadableMap;"),
)

@Suppress("unused")
val disableFacebookEventsPatch = bytecodePatch(
    name = "Disable Facebook app events",
    description = "Drops the purchase, product, push-open and profile events that " +
        "Runna's JavaScript logs through the Facebook bridge; login keeps working. " +
        "On by default. Turn it off in Morphe settings > Privacy.",
    default = true,
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_RUNNA)
    dependsOn(runnaSettingsPatch)

    execute {
        val cls = mutableClassDefBy(CLASS_NAME)
        for ((name, params) in VOID_METHODS) {
            cls.wrapWithGate(name, params, "$RUNNA_HOOKS->disableFacebookEvents()Z", "return-void")
        }
        markRunnaStatus(RunnaKeys.FACEBOOK_EVENTS)
    }
}
