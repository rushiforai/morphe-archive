package app.template.patches.sider

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.SIDER_COMPATIBILITY
import app.template.patches.shared.conditionalReturnVoid
import app.template.patches.shared.enablePhaseAiStatus
import org.w3c.dom.Element

/**
 * Suppresses Sider's upgrade prompts.
 *
 * Every screen that opens the upgrade/pricing flow posts an UpgradeRequest on
 * the app's navigation bus (chat-settings, claw membership, exhausted claw
 * quota, sidekick settings). Both bus posts are void, fire-and-forget calls,
 * so a runtime gate that returns before the post drops the navigation: the
 * prompt simply never appears, and everything else the bus carries is
 * untouched.
 *
 * Scope: prompt suppression only — the Play purchase and restore flow opened
 * from the account screen is not part of this patch.
 */

@Suppress("unused")
val siderSuppressUpgradePromptsPatch = patch(
    name = "Suppress upgrade prompts",
    description = "Blocks the navigation events and direct intents that open Sider's " +
        "upgrade/pricing screen (chat-settings, claw-membership, exhausted-quota, sidekick " +
        "and direct upgrade-launch prompts); switchable from Morphe settings at runtime " +
        "(AUTO/ON suppress, OFF allows). The Play purchase/restore flow on the account " +
        "screen is untouched.",
    default = true,
) {
    compatibleWith(SIDER_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus("Lapp/template/extension/phaseai/sider/SiderSettingsStatus;", "promotions")
        siderUpgradeNavBus.method.guardWithPromotions()
        siderUpgradeNavBusDirect.method.guardWithPromotions()
        siderUpgradeIntentFactory.method.guardWithSuppressedUpgradeIntent()
        document("AndroidManifest.xml").use(::applySiderPromotionsManifest)
    }
}

private const val NOOP_PROMOTIONS_ACTIVITY =
    "app.template.extension.phaseai.sider.SiderNoopActivity"

internal fun applySiderPromotionsManifest(document: org.w3c.dom.Document) {
    val application = document.getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("Suppress upgrade prompts: manifest has no application element")
    val exists = (0 until document.getElementsByTagName("activity").length)
        .map { document.getElementsByTagName("activity").item(it) }
        .any { it is Element && it.getAttribute("android:name") == NOOP_PROMOTIONS_ACTIVITY }
    if (exists) return
    val activity = document.createElement("activity")
    activity.setAttribute("android:name", NOOP_PROMOTIONS_ACTIVITY)
    activity.setAttribute("android:exported", "false")
    activity.setAttribute("android:excludeFromRecents", "true")
    activity.setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
    application.appendChild(activity)
}