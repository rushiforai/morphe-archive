/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.chatgpt.patches.declutter

import app.chatgpt.patches.extras.settingsRowPatch
import app.chatgpt.patches.shared.Constants.COMPATIBILITY_CHATGPT
import app.chatgpt.patches.shared.composable
import app.chatgpt.patches.shared.hideComposables
import app.chatgpt.patches.shared.hideValdiComponents
import app.jigar.patches.universal.menuFlagPatch
import app.jigar.patches.universal.menuPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideUpgradePromptsPatch = bytecodePatch(
    name = "Hide upgrade prompts (ChatGPT)",
    description = "Hides the Try Plus and free-trial pop-ups, the upgrade banners and invite prompts. Your plan " +
        "does not change.",
    default = true,
) {
    category("Declutter")
    compatibleWith(COMPATIBILITY_CHATGPT)
    dependsOn(menuFlagPatch("app.jigar.menu.promos"))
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
            composable("SettingsUpgradeBanner", 6),
            composable("LibraryUpgradeBanner", 7),
            composable("ImageGenInlineUpsellFooter", 7),
            composable("CollegePlanPromotion", 11),
            composable("DotsUpgradeDialog", 7),
        )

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
                invoke-static {v0}, Lapp/jigar/extension/ChatGPTExtras;->hide(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :jigar_keep
                const/4 v0, 0x0
                return-object v0
            """,
            ExternalLabel("jigar_keep", upgradeRow.single().getInstruction(0)),
        )
    }
}
