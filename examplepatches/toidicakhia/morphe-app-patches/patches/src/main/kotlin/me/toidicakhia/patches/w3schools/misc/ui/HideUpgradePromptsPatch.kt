// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/ui/HideUpgradePromptsPatch.kt
package me.toidicakhia.patches.w3schools.misc.ui

import app.morphe.patcher.patch.rawResourcePatch
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.AkiraRuntime
import me.toidicakhia.patches.w3schools.shared.AkiraToggleSpec
import me.toidicakhia.patches.w3schools.shared.ChunkRule
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_INTERFACE
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.Constants.IDENT
import me.toidicakhia.patches.w3schools.shared.JsChunkWorkspace
import me.toidicakhia.patches.w3schools.shared.jsChunkWorkspacePatch

private val STREAK_FREEZE_UPSELL_REGEX = Regex(
    """(,)((?:!?$IDENT(?:\|\||&&))*!?$IDENT)(\?null:\(0,$IDENT\.jsx\)\($IDENT,\{freezesAvailable:$IDENT\.freezeAvailable\}\))""",
)

private val DUEL_GO_UNLIMITED_REGEX = Regex(
    """(,)($IDENT)(&&\(0,$IDENT\.jsx\)\("button",\{type:"button",onClick:$IDENT,className:"[^"]*",children:"Go unlimited"\}\))""",
)

private val DAILY_QUESTS_UPSELL_REGEX = Regex(
    """(\(0,$IDENT\.jsx\)\("button",\{type:"button",onClick:$IDENT,className:"[^"]*",children:"Unlock quests"\}\))""",
)

private val SETTINGS_BILLING_BUTTON_REGEX = Regex(
    """(\(0,($IDENT)\.jsxs\)\("button",\{type:"button",onClick:\(\)=>\{\(0,$IDENT\.redirectWebToPathfinderBilling\)\(\)\|\|$IDENT\.push\("/billing/"\)\},className:$IDENT,style:$IDENT,children:\[\(0,\2\.jsx\)\("span",\{className:$IDENT,children:"Billing"\}\),\(0,\2\.jsx\)\($IDENT\.ChevronRightIcon,\{\}\)\]\}\))""",
)

internal val HIDE_UPGRADE_PROMPTS_TOGGLE = AkiraToggleSpec(
    key = AkiraRuntime.KEY_HIDE_UPGRADE_PROMPTS,
    title = "Hide upgrade prompts",
    description = "Hide Explore plans, Go unlimited, Unlock quests, and Settings Billing prompts",
    category = CATEGORY_INTERFACE,
    defaultEnabled = true,
)

internal fun hideUpgradePromptsRules(): List<ChunkRule> {
    val enabledCheck = AkiraRuntime.enabledExpr(
        HIDE_UPGRADE_PROMPTS_TOGGLE.key,
        HIDE_UPGRADE_PROMPTS_TOGGLE.defaultEnabled,
    )
    return listOf(
        ChunkRule(
            id = "HideUpgradePrompts.streakFreezeUpsell",
            prefilter = { it.contains("StreakDayCounter") && it.contains("freezeAvailable") },
            regex = STREAK_FREEZE_UPSELL_REGEX,
            transform = { match ->
                "${match.groupValues[1]}($enabledCheck||${match.groupValues[2]})${match.groupValues[3]}"
            },
        ),
        ChunkRule(
            id = "HideUpgradePrompts.duelGoUnlimited",
            prefilter = { it.contains("Go unlimited") },
            regex = DUEL_GO_UNLIMITED_REGEX,
            transform = { match ->
                "${match.groupValues[1]}!$enabledCheck&&${match.groupValues[2]}${match.groupValues[3]}"
            },
        ),
        ChunkRule(
            id = "HideUpgradePrompts.dailyQuestsUpsell",
            prefilter = { it.contains("Unlock quests") },
            regex = DAILY_QUESTS_UPSELL_REGEX,
            transform = { match ->
                "!$enabledCheck&&${match.groupValues[1]}"
            },
        ),
        ChunkRule(
            id = "HideUpgradePrompts.settingsBillingButton",
            prefilter = {
                it.contains("redirectWebToPathfinderBilling") &&
                    it.contains("ChevronRightIcon") &&
                    it.contains("\"Billing\"")
            },
            regex = SETTINGS_BILLING_BUTTON_REGEX,
            transform = { match ->
                // No outer parens so AkiraPatchesSettingsPatch's post-processor can append the sibling menu row directly after it.
                "!$enabledCheck&&${match.groupValues[1]}"
            },
        ),
    )
}

@Suppress("unused")
val hideUpgradePromptsPatch = rawResourcePatch(
    name = "Hide upgrade prompts",
    description = "Hides the Explore plans upsell card on Streak, Go unlimited in Code Duel, Unlock quests in Daily Quests, and the Billing row in Settings. Can be toggled on/off in Settings -> W3Schools patches.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_INTERFACE)

    dependsOn(pairipLicenseBypassPatch, jsChunkWorkspacePatch)

    execute {
        JsChunkWorkspace.registerToggle(HIDE_UPGRADE_PROMPTS_TOGGLE)
        JsChunkWorkspace.registerRules("Hide upgrade prompts", hideUpgradePromptsRules())
    }
}
