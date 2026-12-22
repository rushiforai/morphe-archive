package me.toidicakhia.patches.tdtu.fixes

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.shared.Constants.TDTU_COMPATIBILITY
import me.toidicakhia.patches.shared.option.textOption
import me.toidicakhia.patches.tdtu.TDTU_BIT_NOTIFICATION_FIX
import me.toidicakhia.patches.tdtu.hasDirectChildWithAndroidName
import me.toidicakhia.patches.tdtu.requireApplicationElement
import me.toidicakhia.patches.tdtu.setAndroidAttr
import me.toidicakhia.patches.tdtu.setTdtuAppliedPatchBit
import me.toidicakhia.patches.tdtu.setTdtuConfigString
import me.toidicakhia.patches.tdtu.tdtuNotificationHookPatch
import me.toidicakhia.patches.util.addMetaData
import me.toidicakhia.patches.util.removePermissions
import org.w3c.dom.Document

private const val DEFAULT_CHANNEL_NAME = "TDTU Notifications"
private const val DEFAULT_CHANNEL_DESCRIPTION = "Notifications from TDTU Student"
private const val FCM_DEFAULT_CHANNEL_META = "com.google.firebase.messaging.default_notification_channel_id"
private const val HARDCODED_DART_CHANNEL_ID = "your channel id"

private const val SCHEDULED_NOTIFICATION_RECEIVER =
    "com.dexterous.flutterlocalnotifications.ScheduledNotificationReceiver"
private const val SCHEDULED_NOTIFICATION_BOOT_RECEIVER =
    "com.dexterous.flutterlocalnotifications.ScheduledNotificationBootReceiver"
private const val ACTION_BROADCAST_RECEIVER =
    "com.dexterous.flutterlocalnotifications.ActionBroadcastReceiver"

private val BOOT_RECEIVER_ACTIONS = listOf(
    "android.intent.action.BOOT_COMPLETED",
    "android.intent.action.MY_PACKAGE_REPLACED",
    "android.intent.action.QUICKBOOT_POWERON",
    "com.htc.intent.action.QUICKBOOT_POWERON",
)

private object NotificationFixSession {
    private val lock = Any()

    @Volatile
    private var _registerReceivers: Boolean = true

    @Volatile
    private var _shouldApplyManifest: Boolean = false

    fun configure(registerReceivers: Boolean) = synchronized(lock) {
        _registerReceivers = registerReceivers
        _shouldApplyManifest = true
    }

    fun consumeRegisterReceivers(): Boolean? = synchronized(lock) {
        if (!_shouldApplyManifest) null else _registerReceivers
    }

    fun reset() = synchronized(lock) {
        _registerReceivers = true
        _shouldApplyManifest = false
    }
}

internal fun applyNotificationManifestFixes(doc: Document, registerReceivers: Boolean) {
    doc.addMetaData(FCM_DEFAULT_CHANNEL_META, HARDCODED_DART_CHANNEL_ID)

    val application = doc.requireApplicationElement()

    if (registerReceivers) {
        if (!application.hasDirectChildWithAndroidName("receiver", SCHEDULED_NOTIFICATION_RECEIVER)) {
            val receiver = doc.createElement("receiver").apply {
                setAndroidAttr("name", SCHEDULED_NOTIFICATION_RECEIVER)
                setAndroidAttr("exported", "false")
            }
            application.appendChild(receiver)
        }

        if (!application.hasDirectChildWithAndroidName("receiver", SCHEDULED_NOTIFICATION_BOOT_RECEIVER)) {
            val bootReceiver = doc.createElement("receiver").apply {
                setAndroidAttr("name", SCHEDULED_NOTIFICATION_BOOT_RECEIVER)
                setAndroidAttr("exported", "false")
            }
            val intentFilter = doc.createElement("intent-filter")
            for (actionName in BOOT_RECEIVER_ACTIONS) {
                val action = doc.createElement("action").apply {
                    setAndroidAttr("name", actionName)
                }
                intentFilter.appendChild(action)
            }
            bootReceiver.appendChild(intentFilter)
            application.appendChild(bootReceiver)
        }

        if (!application.hasDirectChildWithAndroidName("receiver", ACTION_BROADCAST_RECEIVER)) {
            val actionReceiver = doc.createElement("receiver").apply {
                setAndroidAttr("name", ACTION_BROADCAST_RECEIVER)
                setAndroidAttr("exported", "false")
            }
            application.appendChild(actionReceiver)
        }
    } else {
        doc.removePermissions(setOf("android.permission.SCHEDULE_EXACT_ALARM"))
    }
}

internal val tdtuNotificationManifestPatch = patch {
    compatibleWith(TDTU_COMPATIBILITY)

    execute {
        NotificationFixSession.reset()
    }

    finalize {
        try {
            val registerReceivers = NotificationFixSession.consumeRegisterReceivers() ?: return@finalize
            document("AndroidManifest.xml").use { doc ->
                applyNotificationManifestFixes(doc, registerReceivers)
            }
        } finally {
            NotificationFixSession.reset()
        }
    }
}

@Suppress("unused")
val tdtuNotificationFixPatch = patch(
    name = "Fix notification channels",
    description = "Replaces placeholder notification channel names/descriptions, routes FCM notifications to the sanitized channel, and registers missing flutter_local_notifications receivers.",
    default = true,
) {
    compatibleWith(TDTU_COMPATIBILITY)
    dependsOn(tdtuNotificationManifestPatch, tdtuNotificationHookPatch)

    val channelName by textOption(
        key = "channelName",
        default = DEFAULT_CHANNEL_NAME,
        title = "Notification channel name",
        description = "Display name replacing the placeholder 'your channel name' notification channel.",
        fallback = DEFAULT_CHANNEL_NAME,
        validator = { !it.isNullOrBlank() },
    )

    val channelDescription by textOption(
        key = "channelDescription",
        default = DEFAULT_CHANNEL_DESCRIPTION,
        title = "Notification channel description",
        description = "Description replacing the placeholder 'your channel description' notification channel.",
        fallback = DEFAULT_CHANNEL_DESCRIPTION,
        validator = { !it.isNullOrBlank() },
    )

    val registerScheduledReceivers by booleanOption(
        key = "registerScheduledReceivers",
        default = true,
        title = "Register missing scheduled notification receivers",
        description = "Registers ScheduledNotificationReceiver, ScheduledNotificationBootReceiver, and ActionBroadcastReceiver; disables SCHEDULE_EXACT_ALARM when off.",
    )

    execute {
        setTdtuConfigString("notificationChannelName", channelName)
        setTdtuConfigString("notificationChannelDescription", channelDescription)
        setTdtuAppliedPatchBit(TDTU_BIT_NOTIFICATION_FIX)
        NotificationFixSession.configure(registerReceivers = registerScheduledReceivers == true)
    }
}
