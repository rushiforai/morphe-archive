package app.lowmist.patches.telegramx.updates

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.instanceOf
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * The class that finds and installs updates of the app. This method is called by the Play Store.
 */
private object UpdateInstallStateFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("Google Play update failed", StringComparisonType.STARTS_WITH)
    )
)

/**
 * Called when the device connects to another network. Checks for updates if it is Wi-Fi:
 *
 *     if (type instanceof TdApi.NetworkTypeWiFi) {
 *         telegramChannelTdlib.listeners().unsubscribeFromConnectivityUpdates(this);
 *         checkForUpdates();
 *     }
 *
 * The method that checks for updates has nothing that identifies it, but it is the last one this calls.
 */
internal object NetworkTypeChangedFingerprint : Fingerprint(
    classFingerprint = UpdateInstallStateFingerprint,
    returnType = "V",
    parameters = listOf($$"Lorg/drinkless/tdlib/TdApi$NetworkType;"),
    filters = listOf(
        instanceOf($$"Lorg/drinkless/tdlib/TdApi$NetworkTypeWiFi;"),
        methodCall(
            definingClass = "this",
            returnType = "V",
            parameters = listOf()
        )
    )
)
