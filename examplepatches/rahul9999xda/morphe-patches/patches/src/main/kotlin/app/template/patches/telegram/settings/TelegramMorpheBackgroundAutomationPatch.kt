package app.template.patches.telegram.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val NOTIFICATIONS_SERVICE = "org.telegram.messenger.NotificationsService"
private const val REMOTE_MESSAGING_PERMISSION = "android.permission.FOREGROUND_SERVICE_REMOTE_MESSAGING"
private const val REMOTE_MESSAGING_TYPE = "remoteMessaging"
private const val REMOTE_MESSAGING_FLAG = 0x200
private const val KEEP_ALIVE_BRIDGE = "Lapp/template/extension/telegram/MorpheTelegramKeepAlive;"

// Telegram Android 13.4.4 build 74071 obfuscates ApplicationLoader's
// startPushService() as s()V; Telegram Web 13.4.4 build 74079 uses w()V.
// Keep the profiles separate: the Android APK does not contain a matching w()V
// method on ApplicationLoader, which made the previous shared fingerprint fail.
private val telegram1344StartPushServiceAndroidFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/a;",
    name = "s",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/content/Context;",
            name = "startService",
            returnType = "Landroid/content/ComponentName;",
        ),
    ),
)

private val telegram1344StartPushServiceWebFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/a;",
    name = "w",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/content/Context;",
            name = "startService",
            returnType = "Landroid/content/ComponentName;",
        ),
    ),
)

private val telegramNotificationsServiceOnStartCommandFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/NotificationsService;",
    name = "onStartCommand",
    returnType = "I",
    parameters = listOf("Landroid/content/Intent;", "I", "I"),
)

/** Add Android's messaging-connection FGS type without removing Telegram's existing types. */
private val morpheTelegramRemoteMessagingManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val services = doc.getElementsByTagName("service")
            val matches = (0 until services.length).map { services.item(it) as Element }
                .filter { it.getAttribute("android:name") == NOTIFICATIONS_SERVICE }
            if (matches.size != 1) {
                throw PatchException("Expected one Telegram NotificationsService manifest entry, found ${matches.size}")
            }
            val applications = doc.getElementsByTagName("application")
            if (applications.length != 1) {
                throw PatchException("Expected one application element in Telegram manifest")
            }

            val service = matches.single()
            val currentTypes = service.getAttribute("android:foregroundServiceType")
            service.setAttribute("android:foregroundServiceType", withRemoteMessaging(currentTypes))

            val permissions = doc.getElementsByTagName("uses-permission")
            val hasPermission = (0 until permissions.length).any {
                (permissions.item(it) as Element).getAttribute("android:name") == REMOTE_MESSAGING_PERMISSION
            }
            if (!hasPermission) {
                val permission = doc.createElement("uses-permission") as Element
                permission.setAttribute("android:name", REMOTE_MESSAGING_PERMISSION)
                doc.documentElement.insertBefore(permission, applications.item(0))
            }
        }
    }
}

private fun withRemoteMessaging(types: String): String {
    val parts = types.split('|').map { it.trim() }.filter { it.isNotEmpty() }
    if (parts.isEmpty()) return REMOTE_MESSAGING_TYPE
    if (REMOTE_MESSAGING_TYPE in parts) return types
    val numeric = parts.map {
        if (it.startsWith("0x", ignoreCase = true)) it.substring(2).toIntOrNull(16) else it.toIntOrNull()
    }
    if (numeric.all { it != null }) {
        val flags = numeric.fold(0) { value, part -> value or part!! }
        return "0x%08x".format(flags or REMOTE_MESSAGING_FLAG)
    }
    return "$types|$REMOTE_MESSAGING_TYPE"
}

/**
 * Telegram's own NotificationsService owns the socket. The Morphe listener service alone only
 * keeps the process eligible to run; this hook promotes the real Telegram connection service.
 */
@Suppress("unused")
val telegramMorpheBackgroundAutomationPatch = bytecodePatch(
    name = "Morphe background automation connection",
    description = "Keeps Telegram's own connection service alive with Android remote-messaging foreground-service support.",
    default = true,
) {
    compatibleWith(TELEGRAM_COMPATIBILITY, TELEGRAM_WEB_COMPATIBILITY)
    dependsOn(morpheTelegramRemoteMessagingManifestPatch)

    execute {
        val startMethod = telegram1344StartPushServiceAndroidFingerprint.methodOrNull
            ?: telegram1344StartPushServiceWebFingerprint.methodOrNull
            ?: throw PatchException("Telegram 13.4.4 ApplicationLoader startPushService method was not found (Android s()V / Web w()V)")
        val serviceMethod = telegramNotificationsServiceOnStartCommandFingerprint.methodOrNull
            ?: throw PatchException("Telegram NotificationsService.onStartCommand(Intent, int, int) was not found")

        val startInstructions = startMethod.implementation?.instructions?.toList()
            ?: throw PatchException("Telegram startPushService method has no implementation")
        val startCalls = startInstructions.indices.filter { index ->
            val reference = (startInstructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == "Landroid/content/Context;" &&
                reference.name == "startService" &&
                reference.parameterTypes.map { it.toString() } == listOf("Landroid/content/Intent;") &&
                reference.returnType.toString() == "Landroid/content/ComponentName;"
        }
        if (startCalls.size != 1) {
            throw PatchException("Expected one Context.startService call in Telegram startPushService, found ${startCalls.size}")
        }

        val callIndex = startCalls.single()
        val call = startInstructions[callIndex] as? FiveRegisterInstruction
            ?: throw PatchException("Telegram startPushService startService call has no 35c register layout")
        if (call.registerCount != 2 || call.registerC !in 0..15 || call.registerD !in 0..15) {
            throw PatchException("Unexpected Telegram startService register layout: count=${call.registerCount}, context=v${call.registerC}, intent=v${call.registerD}")
        }

        startMethod.replaceInstruction(
            callIndex,
            "invoke-static {v${call.registerC}, v${call.registerD}}, ${KEEP_ALIVE_BRIDGE}->start(Landroid/content/Context;Landroid/content/Intent;)Landroid/content/ComponentName;",
        )
        serviceMethod.addInstructions(
            0,
            "invoke-static {p0, p1}, ${KEEP_ALIVE_BRIDGE}->started(Landroid/app/Service;Landroid/content/Intent;)V",
        )
    }
}
