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
            composable("SettingsUpgradeBanner", 6),
            composable("LibraryUpgradeBanner", 7),
            composable("ImageGenInlineUpsellFooter", 7),
            composable("CollegePlanPromotion", 11),
            composable("DotsUpgradeDialog", 7),
        )

        // "Upgrade to ChatGPT Plus" row in Settings and Account: j30.d() builds it (the only j30 method returning pr51).
        val upgradeRow = try {
            mutableClassDefBy("Lj30;").methods.filter { it.returnType == "Lpr51;" && it.parameterTypes.isEmpty() }
        } catch (e: Exception) { emptyList() }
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
