// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/notifications/DisablePushPromptsPatch.kt
package me.toidicakhia.patches.w3schools.misc.notifications

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.util.addMetaData
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.*
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_PRIVACY
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.Constants.IDENT

private const val ANDROID_MANIFEST = "AndroidManifest.xml"

private val PUSH_PERMISSION_EFFECT_REGEX = Regex(
    """(\(0,$IDENT\.useEffect\)\(\(\)=>\{)(if\(!$IDENT\|\|!$IDENT\.Capacitor\.isNativePlatform\(\)\|\|$IDENT\)return;)""" +
        """(?=let $IDENT=!1;return\(async\(\)=>\{\(0,$IDENT\.w3sConsoleLog\)\("Requesting push notification permissions"\))""",
)

private val LOCAL_REMINDERS_SYNC_REGEX = Regex(
    """(!($IDENT)\.Capacitor\.isNativePlatform\(\)\)return;let\{userId:($IDENT)\}=$IDENT;if\()(!\3)(\)return void await ($IDENT)\(\);)""",
)

/**
 * Native Capacitor PushNotifications bridge method that asks Firebase for an
 * FCM token. The web-only permission guard above never runs it, but keeping the
 * bridge inert guarantees token registration stays blocked even if called.
 */
internal object PushNotificationsRegisterFingerprint : Fingerprint(
    definingClass = "Lcom/capacitorjs/plugins/pushnotifications/PushNotificationsPlugin;",
    name = "register",
    parameters = listOf("Lcom/getcapacitor/PluginCall;"),
    returnType = "V",
)

internal object PushNotificationsOnNewTokenFingerprint : Fingerprint(
    definingClass = "Lcom/capacitorjs/plugins/pushnotifications/PushNotificationsPlugin;",
    name = "onNewToken",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
)

internal object PushNotificationsSendRemoteMessageFingerprint : Fingerprint(
    definingClass = "Lcom/capacitorjs/plugins/pushnotifications/PushNotificationsPlugin;",
    name = "sendRemoteMessage",
    parameters = listOf("Lxa/s;"),
    returnType = "V",
)

internal val DISABLE_PUSH_PROMPTS_TOGGLE = AkiraToggleSpec(key = AkiraRuntime.KEY_DISABLE_PUSH_PROMPTS,
    title = "Disable push & reminders",
    description = "Suppress startup push prompts, token uploads, and local reminder nags", category = CATEGORY_PRIVACY,
    defaultEnabled = true, requiresReload = true)

internal fun disablePushPromptsRules(): List<ChunkRule> {
    val enabledCheck = AkiraRuntime.enabledExpr(DISABLE_PUSH_PROMPTS_TOGGLE.key,
        DISABLE_PUSH_PROMPTS_TOGGLE.defaultEnabled)
    return listOf(
        ChunkRule(
            id = "DisablePushPrompts.pushPermissionEffect",
            prefilter = { it.contains("Requesting push notification permissions") },
            regex = PUSH_PERMISSION_EFFECT_REGEX,
            transform = { match ->
                "${match.groupValues[1]}if($enabledCheck)return;${match.groupValues[2]}"
            },
        ),
        ChunkRule(
            id = "DisablePushPrompts.localRemindersSync",
            prefilter = { it.contains("syncReminders") && it.contains("cancelLocalNotifications") },
            regex = LOCAL_REMINDERS_SYNC_REGEX,
            transform = { match ->
                "${match.groupValues[1]}$enabledCheck||${match.groupValues[4]}${match.groupValues[5]}"
            },
        ),
    )
}

@Suppress("unused")
val disablePushPromptsPatch = patch(
    name = "Disable push notification prompts",
    description = "Prevents startup push notification permission prompts, native FCM device-token registration, and local streak/energy reminder nags on sideloaded builds. Trade-off: push and local reminders will not be received. The native token block is applied at APK build time; prompt and reminder suppression can be toggled in Settings -> W3Schools patches.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_PRIVACY)

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        // Firebase Messaging auto-initializes at process start and registers an
        // FCM token before any JavaScript runs. Disable that default in the
        // manifest so a fresh install never creates a device token.
        document(ANDROID_MANIFEST).use { manifest ->
            manifest.addMetaData("firebase_messaging_auto_init_enabled", "false")
        }

        // Keep the Capacitor bridge inert for token registration and incoming
        // push callbacks, resolving register() so JS callers do not hang.
        PushNotificationsRegisterFingerprint.matchSingle().method.addInstructions(
            0,
            """
            invoke-virtual {p1}, Lcom/getcapacitor/PluginCall;->resolve()V
            return-void
            """.trimIndent(),
        )
        PushNotificationsOnNewTokenFingerprint.matchSingle().method.returnEarly()
        PushNotificationsSendRemoteMessageFingerprint.matchSingle().method.returnEarly()

        JsChunkWorkspace.registerToggle(DISABLE_PUSH_PROMPTS_TOGGLE)
        JsChunkWorkspace.registerRules("Disable push notification prompts", disablePushPromptsRules())
    }
}
