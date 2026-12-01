package app.lchanc3.patches.jptt.privacy

import app.morphe.patcher.Fingerprint

/** The settings the Facebook SDK reads from the manifest, by the key it reads each under. */
internal const val AUTO_LOG_APP_EVENTS = "com.facebook.sdk.AutoLogAppEventsEnabled"
internal const val ADVERTISER_ID_COLLECTION = "com.facebook.sdk.AdvertiserIDCollectionEnabled"
internal const val MONITOR = "com.facebook.sdk.MonitorEnabled"

/**
 * The static initialiser of the Facebook SDK's `UserSettingsManager`, which
 * builds one `UserSetting(defaultValue, key)` per manifest setting. A setting
 * the manifest leaves out keeps that default. The class is obfuscated from
 * 3.9.8 on; the keys are not.
 */
internal object FacebookUserSettingsFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    strings = listOf(AUTO_LOG_APP_EVENTS, ADVERTISER_ID_COLLECTION, MONITOR),
)
