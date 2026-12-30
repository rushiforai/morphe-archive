package app.flip.patches.voice

import app.flip.patches.voice.Constants.COMPATIBILITY_GOOGLE_VOICE
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

private const val RELAY_PKG = "app.flip.emergency"
private const val RELAY_CLASS = "Lapp/flip/emergency/StockVoiceRelay;"
private const val VOIP_CONNECTION_SERVICE =
    "Lcom/google/android/apps/voice/voip/telephony/connectionservice/selfmanaged/VoipConnectionService;"

/**
 * Replaces battery-draining MicroG polling/overlays with a zero-polling Stock Google Voice relay:
 * piggybacks on stock Google Voice (com.google.android.apps.googlevoice) via NotificationListenerService.
 *
 *  - Incoming calls: hides stock Voice's notification immediately, wakes Patched Voice + nudges
 *    Morphe MicroG 8 so Patched Voice rings natively (preserving Call Recording). If Patched Voice
 *    does not start ringing within the configured wait window (default 2s), rings via a looping
 *    CallStyle notification + full-screen lockscreen UI forwarding Answer/Decline to stock Voice.
 *  - Texts, voicemails & missed calls: hides stock Voice immediately and mirrors at 0ms as native
 *    Patched Voice notifications, auto-removing mirrors if Patched Voice posts a native match.
 */
@Suppress("unused")
val stockVoiceRelayPatch = patch(
    name = "Stock Voice relay",
    description = "Zero-polling incoming call and notification relay piggybacking on stock Google Voice " +
        "(com.google.android.apps.googlevoice). Auto-activates when stock Voice is installed and Notification " +
        "Access is granted. Wakes Patched Voice + Morphe MicroG 8 first (so Call Recording still works) and " +
        "falls back to a full-screen CallStyle ring after 2s (configurable) so calls never miss.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GOOGLE_VOICE)

    dependsOn(gmsCoreSupportPatch, shizukuSupportPatch)

    execute {
        // Passive push signal: extends an active fallback countdown once by +1500ms if a push
        // arrives just before timeout so Patched Voice finishes starting its VoIP call cleanly.
        FirebaseMessagingHandleIntentFingerprint.method.apply {
            val intentRegister = implementation!!.registerCount - 1
            addInstruction(
                0,
                "invoke-static/range { v$intentRegister .. v$intentRegister }, " +
                    "$RELAY_CLASS->onPatchedPushReceived(Landroid/content/Intent;)V",
            )
        }

        // Passive native incoming-call signal: cancels any pending/active fallback immediately.
        // Guarded so experimental Voice builds without this exact class still patch cleanly.
        if (classDefByOrNull(VOIP_CONNECTION_SERVICE) != null) {
            mutableClassDefByOrNull(VOIP_CONNECTION_SERVICE)?.methods
                ?.firstOrNull { it.name == "onCreateIncomingConnection" }
                ?.addInstruction(0, "invoke-static {}, $RELAY_CLASS->onPatchedIncomingCallStarted()V")
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            val root = manifest.root
            val application = manifest.elements("application").first()

            val existingPerms = manifest.elements("uses-permission")
                .mapNotNull { it.attribute("android:name") }
                .toSet()
            listOf(
                "android.permission.WAKE_LOCK",
                "android.permission.POST_NOTIFICATIONS",
                "android.permission.USE_FULL_SCREEN_INTENT",
                "android.permission.VIBRATE",
            ).filterNot { it in existingPerms }.forEach { perm ->
                root.insertChild(application.index, "uses-permission") {
                    setAttribute("android:name", perm)
                }
            }

            val queries = root.children("queries").firstOrNull()
                ?: root.insertChild(application.index, "queries")
            val hasStockVoiceQuery = queries.children("package")
                .any { it.attribute("android:name") == VOICE_PACKAGE }
            if (!hasStockVoiceQuery) {
                queries.appendChild("package") {
                    setAttribute("android:name", VOICE_PACKAGE)
                }
            }

            application.appendChild("meta-data") {
                setAttribute("android:name", "app.flip.relay.ENABLED")
                setAttribute("android:value", "true")
            }
            application.appendChild("meta-data") {
                setAttribute("android:name", "app.flip.relay.GMS_PACKAGE")
                setAttribute("android:value", GMS_PACKAGE)
            }

            val serviceName = "$RELAY_PKG.StockVoiceRelayService"
            val hasService = manifest.elements("service")
                .any { it.attribute("android:name") == serviceName }
            if (!hasService) {
                application.appendChild("service") {
                    setAttribute("android:name", serviceName)
                    setAttribute("android:label", "Voice Stock Relay")
                    setAttribute("android:permission", "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE")
                    setAttribute("android:exported", "true")
                    appendChild("intent-filter") {
                        appendChild("action") {
                            setAttribute("android:name", "android.service.notification.NotificationListenerService")
                        }
                    }
                }
            }

            val activityName = "$RELAY_PKG.RelayIncomingCallActivity"
            val hasActivity = manifest.elements("activity")
                .any { it.attribute("android:name") == activityName }
            if (!hasActivity) {
                application.appendChild("activity") {
                    setAttribute("android:name", activityName)
                    setAttribute("android:exported", "false")
                    setAttribute("android:launchMode", "singleTop")
                    setAttribute("android:excludeFromRecents", "true")
                    setAttribute("android:showWhenLocked", "true")
                    setAttribute("android:turnScreenOn", "true")
                    setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
                }
            }

            val answerActivityName = "$RELAY_PKG.RelayAnswerActivity"
            val hasAnswerActivity = manifest.elements("activity")
                .any { it.attribute("android:name") == answerActivityName }
            if (!hasAnswerActivity) {
                application.appendChild("activity") {
                    setAttribute("android:name", answerActivityName)
                    setAttribute("android:exported", "false")
                    setAttribute("android:launchMode", "singleTop")
                    setAttribute("android:taskAffinity", "")
                    setAttribute("android:excludeFromRecents", "true")
                    setAttribute("android:showWhenLocked", "true")
                    setAttribute("android:turnScreenOn", "true")
                    setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
                }
            }

            val receiverName = "$RELAY_PKG.StockVoiceRelayActionReceiver"
            val hasReceiver = manifest.elements("receiver")
                .any { it.attribute("android:name") == receiverName }
            if (!hasReceiver) {
                application.appendChild("receiver") {
                    setAttribute("android:name", receiverName)
                    setAttribute("android:exported", "false")
                }
            }
        }
    }
}
