package app.mfietz.sensate.patches

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches `SubscriptionManager.isSubscribed(Context): Boolean`.
 *
 * The app gates premium soundscapes behind this method. Returning `true` early
 * makes the app treat the user as a Sensate Plus subscriber.
 */
internal object SubscriptionManagerIsSubscribedFingerprint : Fingerprint(
    definingClass = "Lcom/bioself/sensatepebble/firebaseManagers/SubscriptionManager;",
    name = "isSubscribed",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)
