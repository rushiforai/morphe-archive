/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.chatgpt.patches.declutter

import app.chatgpt.patches.extras.settingsRowPatch
import app.chatgpt.patches.shared.Constants.COMPATIBILITY_CHATGPT
import app.chatgpt.patches.shared.composable
import app.chatgpt.patches.shared.hideComposables
import app.chatgpt.patches.shared.hideValdiComponents
import app.loki.patches.universal.menuFlagPatch
import app.loki.patches.universal.menuPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method

/**
 * The server's message under an answer (#37). It is not always an offer, so it is not hidden outright: the extension reads
 * the message, the composable's first argument, and only an offer is skipped.
 */
private fun BytecodePatchContext.hideOffersUnderAnswers() {
    val inline = composable("BeaconConversationInline")
    val targets = mutableListOf<Method>()
    classDefForEach { def ->
        if (!def.type.startsWith("Lapp/")) targets += def.methods.filter { inline.matches(it) }
    }
    val target = targets.singleOrNull()
        ?: throw PatchException("ChatGPT: message under answers not found (${targets.size})")
    val method = mutableClassDefBy(target.definingClass).methods.first {
        it.name == target.name && it.parameterTypes.map { type -> type.toString() } ==
            target.parameterTypes.map { type -> type.toString() }
    }
    if (!AccessFlags.STATIC.isSet(method.accessFlags) || !method.parameterTypes[0].toString().startsWith("L")) {
        throw PatchException("ChatGPT: message under answers changed shape")
    }
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static/range {p0 .. p0}, Lapp/loki/extension/ChatGPTOffers;->hideInline(Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :loki_keep
            return-void
        """,
        ExternalLabel("loki_keep", method.getInstruction(0)),
    )
}

@Suppress("unused")
val hideUpgradePromptsPatch = bytecodePatch(
    name = "Hide upgrade prompts (ChatGPT)",
    description = "Hides Try Plus and trial pop-ups, Claim offer, upgrade banners, cards and menu items, Work mode offers " +
        "and invite prompts. Your plan does not change.",
    default = true,
) {
    category("Declutter")
    compatibleWith(COMPATIBILITY_CHATGPT)
    dependsOn(menuFlagPatch("app.loki.menu.promos"))
    dependsOn(menuPatch)
    dependsOn(settingsRowPatch)

    execute {
        hideValdiComponents(
            "chatgpt_promos",
            "PromoTrialIntroSheet",
            "NoPaymentTrialBottomSheetContent",
            "NoPaymentTrialExpiryBottomSheet",
            "UpsellProgressButton",
            "ReferralInviteBottomSheetHost",
        )
        hideComposables(
            "chatgpt_promos",
            composable("SettingsUpgradeBanner"),
            composable("LibraryUpgradeBanner"),
            composable("ImageGenInlineUpsellFooter"),
            composable("CollegePlanPromotion"),
            composable("DotsUpgradeDialog"),
            composable("TopBarUpgradeButton"), // "Claim offer" and "Free upgrade" next to the menu button (#35)
            composable("NoPaymentTrialCountdownPill"),
            composable("PromoTrialIntroSheet"), // a Compose screen from 1.2026.363; a Valdi one before
        )
        hideOffersUnderAnswers()

        // Each of these has its own switch. Left alone on purpose: DefaultUpsellSection is the plans page itself,
        // UpsellButton is also the button of the usage-limit notice, and the Dots and TurboTax offers are whole
        // screens that would open empty.
        hideComposables("chatgpt_promo_sidebar", composable("SidebarUpgradeItem"))
        // For accounts without Work the Chat/Work toggle does nothing but open the offer.
        hideComposables("chatgpt_promo_work", composable("LegacyWorkTabUpsellToggle"))
        hideValdiComponents("chatgpt_promo_work", "WorkModelUpsellBottomSheet", "WorkUpsellBottomSheet")
        hideComposables("chatgpt_promo_cards", composable("InlineUpsellCard", parameters = 4))
        hideComposables("chatgpt_promo_trials", composable("NoPaymentTrialClaimSheet", parameters = 4))
        hideValdiComponents("chatgpt_promo_trials", "NoPaymentTrialStartedBottomSheet")
        hideComposables("chatgpt_promo_library", composable("LibraryUpgradeBottomSheet"))

        // "Upgrade to ChatGPT Plus" row in Settings and Account: j30.d() builds it (the only j30 method returning pr51).
        // Found by shape: ChatGPT renames its classes in every build. The row's class loads "subscription_upsell";
        // its builder is the no-argument method returning that class.
        val rowTypes = mutableSetOf<String>()
        classDefForEach { def ->
            if (def.methods.any { m ->
                    m.implementation?.instructions?.any {
                        ((it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
                            as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string == "subscription_upsell"
                    } == true
                } && def.methods.any { it.name == "getKey" }
            ) rowTypes += def.type
        }
        val rowType = rowTypes.singleOrNull()
            ?: throw PatchException("ChatGPT: upgrade row not found (${rowTypes.size})")
        val builders = mutableListOf<Pair<String, com.android.tools.smali.dexlib2.iface.Method>>()
        classDefForEach { def ->
            def.methods.forEach { if (it.returnType == rowType && it.parameterTypes.isEmpty()) builders += def.type to it }
        }
        val upgradeRow = builders.map { (type, m) ->
            mutableClassDefBy(type).methods.first { it.name == m.name && it.parameterTypes == m.parameterTypes && it.returnType == m.returnType }
        }
        if (upgradeRow.size != 1) throw PatchException("ChatGPT: upgrade row builder not found (${upgradeRow.size})")
        upgradeRow.single().addInstructionsWithLabels(
            0,
            """
                const-string v0, "chatgpt_promos"
                invoke-static {v0}, Lapp/loki/extension/ChatGPTExtras;->hide(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :loki_keep
                const/4 v0, 0x0
                return-object v0
            """,
            ExternalLabel("loki_keep", upgradeRow.single().getInstruction(0)),
        )
    }
}
