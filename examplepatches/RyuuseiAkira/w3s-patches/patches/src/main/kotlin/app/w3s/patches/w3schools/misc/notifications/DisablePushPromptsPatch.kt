// patches/src/main/kotlin/app/w3s/patches/w3schools/misc/notifications/DisablePushPromptsPatch.kt
package app.w3s.patches.w3schools.misc.notifications

import app.morphe.patcher.patch.patch
import app.w3s.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import app.w3s.patches.w3schools.shared.AkiraRuntime
import app.w3s.patches.w3schools.shared.AkiraToggleSpec
import app.w3s.patches.w3schools.shared.ChunkRule
import app.w3s.patches.w3schools.shared.Constants.CATEGORY_PRIVACY
import app.w3s.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import app.w3s.patches.w3schools.shared.Constants.IDENT
import app.w3s.patches.w3schools.shared.JsChunkWorkspace
import app.w3s.patches.w3schools.shared.jsChunkWorkspacePatch

private val PUSH_PERMISSION_EFFECT_REGEX = Regex(
    """(\(0,$IDENT\.useEffect\)\(\(\)=>\{)(if\(!$IDENT\|\|!$IDENT\.Capacitor\.isNativePlatform\(\)\|\|$IDENT\)return;)""" +
        """(?=let $IDENT=!1;return\(async\(\)=>\{\(0,$IDENT\.w3sConsoleLog\)\("Requesting push notification permissions"\))""",
)

private val LOCAL_REMINDERS_SYNC_REGEX = Regex(
    """(!($IDENT)\.Capacitor\.isNativePlatform\(\)\)return;let\{userId:($IDENT)\}=$IDENT;if\()(!\3)(\)return void await ($IDENT)\(\);)""",
)

internal val DISABLE_PUSH_PROMPTS_TOGGLE = AkiraToggleSpec(
    key = AkiraRuntime.KEY_DISABLE_PUSH_PROMPTS,
    title = "Disable push & reminders",
    description = "Suppress startup push prompts, token uploads, and local reminder nags",
    category = CATEGORY_PRIVACY,
    defaultEnabled = true,
    requiresReload = true,
)

internal fun disablePushPromptsRules(): List<ChunkRule> {
    val enabledCheck = AkiraRuntime.enabledExpr(
        DISABLE_PUSH_PROMPTS_TOGGLE.key,
        DISABLE_PUSH_PROMPTS_TOGGLE.defaultEnabled,
    )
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
    description = "Prevents startup push notification permission prompts, device-token registration, and local streak/energy reminder nags on sideloaded builds. Trade-off: push and local reminders will not be received. Can be toggled on/off in Settings -> Akira patches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_PRIVACY)

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        JsChunkWorkspace.registerToggle(DISABLE_PUSH_PROMPTS_TOGGLE)
        JsChunkWorkspace.registerRules("Disable push notification prompts", disablePushPromptsRules())
    }
}
