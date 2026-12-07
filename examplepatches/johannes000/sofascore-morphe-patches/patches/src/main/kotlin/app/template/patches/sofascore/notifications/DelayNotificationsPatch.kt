package app.template.patches.sofascore.notifications

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val EXTENSION_CLASS = "Lapp/template/extension/sofascore/DelayedNotifications;"
private const val RECEIVER_CLASS = "app.template.extension.sofascore.DelayedNotificationReceiver"
private const val EXACT_ALARM_PERMISSION = "android.permission.SCHEDULE_EXACT_ALARM"

// The FCM service is declared in the manifest, so R8 keeps its name.
private const val FCM_SERVICE = "Lcom/sofascore/results/firebase/push/FCMListenerService;"

/** NotificationManager.notify(int, Notification) inside the FCM service. */
internal object PushNotifyFingerprint : Fingerprint(
    definingClass = FCM_SERVICE,
    name = "onMessageReceived",
    filters = listOf(
        methodCall(
            definingClass = "Landroid/app/NotificationManager;",
            name = "notify",
            parameters = listOf("I", "Landroid/app/Notification;"),
            returnType = "V",
        ),
    ),
)

/** Context.startForegroundService(Intent) inside the FCM service (text-to-speech announcement). */
internal object PushTextToSpeechFingerprint : Fingerprint(
    definingClass = FCM_SERVICE,
    name = "onMessageReceived",
    filters = listOf(
        methodCall(
            name = "startForegroundService",
            parameters = listOf("Landroid/content/Intent;"),
            returnType = "Landroid/content/ComponentName;",
        ),
    ),
)

/** Declares the alarm receiver and asks for exact alarms, so the delay is accurate. */
private val delayNotificationsManifestPatch = patch {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            if (root.children("uses-permission").none { it.attribute("android:name") == EXACT_ALARM_PERMISSION }) {
                root.appendChild("uses-permission") {
                    setAttribute("android:name", EXACT_ALARM_PERMISSION)
                }
            }

            val application = manifest.elements("application").first()
            if (application.children("receiver").none { it.attribute("android:name") == RECEIVER_CLASS }) {
                application.appendChild("receiver") {
                    setAttribute("android:name", RECEIVER_CLASS)
                    setAttribute("android:exported", "false")
                }
            }
        }
    }
}

@Suppress("unused")
val delayNotificationsPatch = patch(
    name = "Delay notifications",
    description = "Shows push notifications (goals, cards, results) and their text-to-speech " +
        "announcement after a delay, so they do not spoil what you are watching on TV.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    dependsOn(delayNotificationsManifestPatch)

    extendWith("extensions/extension.mpe")

    val delaySeconds by intOption(
        key = "delaySeconds",
        default = 60,
        values = mapOf(
            "30 seconds" to 30,
            "1 minute" to 60,
            "2 minutes" to 120,
            "5 minutes" to 300,
        ),
        title = "Delay",
        description = "Seconds to wait before a notification is shown.",
        required = true,
    ) { it != null && it in 1..3600 }

    execute {
        Fingerprint(
            definingClass = EXTENSION_CLASS,
            name = "delayMillis",
        ).method.returnEarly(delaySeconds!! * 1000L)

        // Route the calls through the extension. The receiver/instance register becomes the
        // first parameter of the static method, so the registers stay the same.
        fun replaceCall(fingerprint: Fingerprint, staticMethod: String, requireMatches: Boolean) {
            fingerprint.matchAllMethodIndicesForEach(requireMatches) { index ->
                val instruction = getInstruction(index)
                val registers = instruction.registersUsed
                val call = if (instruction is RegisterRangeInstruction) {
                    "invoke-static/range { v${registers.first()} .. v${registers.last()} }"
                } else {
                    "invoke-static { ${registers.joinToString { "v$it" }} }"
                }
                replaceInstruction(index, "$call, $EXTENSION_CLASS->$staticMethod")
            }
        }

        replaceCall(
            PushNotifyFingerprint,
            "notify(Landroid/app/NotificationManager;ILandroid/app/Notification;)V",
            requireMatches = true,
        )
        replaceCall(
            PushTextToSpeechFingerprint,
            "startForegroundService(Landroid/content/Context;Landroid/content/Intent;)Landroid/content/ComponentName;",
            requireMatches = false,
        )
    }
}
