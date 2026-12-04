package app.morphe.patches.music.ads.general

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.getReference
import app.morphe.patches.music.navigation.components.navigationBarComponentsPatch
import app.morphe.patches.music.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.morphe.patches.music.utils.extension.Constants.ADS_PATH
import app.morphe.patches.music.utils.extension.Constants.COMPONENTS_PATH
import app.morphe.patches.music.utils.mainactivity.mainActivityResolvePatch
import app.morphe.patches.music.utils.navigation.navigationBarHookPatch
import app.morphe.patches.music.utils.patch.PatchList.HIDE_ADS
import app.morphe.patches.music.utils.playservice.is_7_28_or_greater
import app.morphe.patches.music.utils.playservice.versionCheckPatch
import app.morphe.patches.music.utils.proto.hookElement
import app.morphe.patches.music.utils.proto.hookElementProtoParser
import app.morphe.patches.music.utils.resourceid.buttonContainer
import app.morphe.patches.music.utils.resourceid.floatingLayout
import app.morphe.patches.music.utils.resourceid.privacyTosFooter
import app.morphe.patches.music.utils.resourceid.sharedResourceIdPatch
import app.morphe.patches.music.utils.settings.CategoryType
import app.morphe.patches.music.utils.settings.ResourceUtils.updatePatchStatus
import app.morphe.patches.music.utils.settings.addSwitchPreference
import app.morphe.patches.music.utils.settings.settingsPatch
import app.morphe.patches.shared.mapping.ResourceType
import app.morphe.patches.shared.mapping.hasResourceId
import app.morphe.patches.shared.mapping.resourceMappingPatch
import app.morphe.patches.shared.ads.adsPatch
import app.morphe.patches.shared.misc.fix.proto.fixProtoLibraryPatch
import app.morphe.patches.shared.litho.addLithoFilter
import app.morphe.patches.shared.litho.lithoFilterPatch
import app.morphe.patches.shared.mainactivity.onStartMethod
import app.morphe.patches.shared.mainactivity.onStopMethod
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.findFreeRegister
import app.morphe.util.getWalkerMethod
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstLiteralInstructionOrThrow
import app.morphe.util.Utils.printWarn
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ADS_FILTER_CLASS_DESCRIPTOR =
    "$COMPONENTS_PATH/AdsFilter;"

private const val MUSIC_ADS_CLASS_DESCRIPTOR =
    "$ADS_PATH/MusicAdsPatch;"

private const val PREMIUM_PROMOTION_POP_UP_CLASS_DESCRIPTOR =
    "$ADS_PATH/PremiumPromotionPatch;"

private const val PREMIUM_PROMOTION_BANNER_CLASS_DESCRIPTOR =
    "$ADS_PATH/PremiumRenewalPatch;"

private const val PREMIUM_MENU_PROMOTION_HOOK =
    "$ADS_PATH/PremiumMenuPromotionPatch;->hideMenuItemPremiumPromo([B)[B"

@Suppress("unused")
val adsPatch = adsPatch(
    block = {
        compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

        dependsOn(
            settingsPatch,
            fixProtoLibraryPatch,
            lithoFilterPatch,
            navigationBarComponentsPatch, // for 'Hide upgrade button' setting
            navigationBarHookPatch,
            sharedResourceIdPatch,
            resourceMappingPatch,
            versionCheckPatch,
            mainActivityResolvePatch,
        )
    },
    classDescriptor = MUSIC_ADS_CLASS_DESCRIPTOR,
    methodDescriptor = "hideMusicAds",
    executeBlock = {
        // Hide the ad overlay drawn over the player while an ad plays on a cast device.
        if (hasResourceId(ResourceType.LAYOUT, "default_ad_overlay")
            && hasResourceId(ResourceType.ID, "skip_ad_button")
        ) {
            AdOverlayInflateFingerprint.matchOrNull()?.let {
                val findViewByIdIndex = it.instructionMatches.last().index
                val overlayRootRegister =
                    it.method.getInstruction<FiveRegisterInstruction>(findViewByIdIndex).registerC

                it.method.addInstruction(
                    findViewByIdIndex,
                    "invoke-static { v$overlayRootRegister }, $MUSIC_ADS_CLASS_DESCRIPTOR->" +
                            "hideAdOverlay(Landroid/view/ViewGroup;)V"
                )
            }
        }

        // region patch for hide premium promotion popup

        // get premium bottom sheet
        floatingLayoutFingerprint.method.apply {
            val targetIndex = indexOfFirstLiteralInstructionOrThrow(floatingLayout) + 2
            val targetRegister = getInstruction<OneRegisterInstruction>(targetIndex).registerA

            addInstruction(
                targetIndex + 1,
                "invoke-static {v$targetRegister}, ${PREMIUM_PROMOTION_POP_UP_CLASS_DESCRIPTOR}->hidePremiumPromotionBottomSheet(Landroid/view/View;)V"
            )
        }

        // get premium dialog in player
        if (is_7_28_or_greater) {
            mapOf(
                onStartMethod to "onAppForegrounded",
                onStopMethod to "onAppBackgrounded"
            ).forEach { (method, name) ->
                method.addInstruction(
                    0,
                    "invoke-static {}, ${PREMIUM_PROMOTION_POP_UP_CLASS_DESCRIPTOR}->$name()V"
                )
            }

            getPremiumDialogFingerprint.method
                .apply {
                    val setContentViewIndex = indexOfSetContentViewInstruction(this)
                    val dialogInstruction =
                        getInstruction<FiveRegisterInstruction>(setContentViewIndex)
                    val dialogRegister = dialogInstruction.registerC
                    val viewRegister = dialogInstruction.registerD

                    replaceInstruction(
                        setContentViewIndex,
                        "invoke-static {v$dialogRegister, v$viewRegister}, " +
                                " ${PREMIUM_PROMOTION_POP_UP_CLASS_DESCRIPTOR}->hidePremiumPromotionDialog(Landroid/app/Dialog;Landroid/view/View;)V"
                    )
                }
        }

        // endregion

        // region patch for hide premium renewal banner

        notifierShelfFingerprint.method.apply {
            val linearLayoutIndex =
                indexOfFirstLiteralInstructionOrThrow(buttonContainer) + 3
            val linearLayoutRegister =
                getInstruction<OneRegisterInstruction>(linearLayoutIndex).registerA

            addInstruction(
                linearLayoutIndex + 1,
                "invoke-static {v$linearLayoutRegister}, ${PREMIUM_PROMOTION_BANNER_CLASS_DESCRIPTOR}->hidePremiumRenewal(Landroid/widget/LinearLayout;)V"
            )
        }

        // endregion

        // region patch for hide get premium

        // get premium button at the top of the account switching menu
        // 9.40: `const/16` instead of `const/4` in the matched sequence; same hook point (the iget-boolean).
        (getPremiumTextViewFingerprint.matchOrNull() ?: getPremiumTextViewV940Fingerprint.match()).let {
            it.method.apply {
                val insertIndex = it.instructionMatches.first().index
                val register = getInstruction<TwoRegisterInstruction>(insertIndex).registerA

                addInstruction(
                    insertIndex + 1,
                    "const/4 v$register, 0x0"
                )
            }
        }

        // get premium button at the bottom of the account switching menu
        accountMenuFooterFingerprint.method.apply {
            val constIndex =
                indexOfFirstLiteralInstructionOrThrow(privacyTosFooter)
            val walkerIndex =
                indexOfFirstInstructionOrThrow(constIndex + 2, Opcode.INVOKE_VIRTUAL)
            val viewIndex = indexOfFirstInstructionOrThrow(constIndex, Opcode.IGET_OBJECT)
            val viewReference =
                getInstruction<ReferenceInstruction>(viewIndex).reference.toString()

            val walkerMethod = getWalkerMethod(walkerIndex)
            walkerMethod.apply {
                val panelReadIndex = indexOfFirstInstructionOrThrow {
                    opcode == Opcode.IGET_OBJECT &&
                        getReference<FieldReference>()?.toString() == viewReference
                }
                val panelRegister = getInstruction<TwoRegisterInstruction>(panelReadIndex).registerA
                val visibilityIndex = indexOfFirstInstructionOrThrow(panelReadIndex + 1) {
                    val method = getReference<MethodReference>()
                    method?.definingClass == "Landroid/view/View;" &&
                        method.name == "setVisibility" &&
                        method.parameterTypes == listOf("I") &&
                        method.returnType == "V" &&
                        (this as? FiveRegisterInstruction)?.registerC == panelRegister
                }
                val visibilityRegister = getInstruction<FiveRegisterInstruction>(visibilityIndex).registerD
                val resultRegister = findFreeRegister(visibilityIndex, panelRegister, visibilityRegister)
                val visibilityHook =
                    "$ADS_PATH/MusicAdsPatch;->getPremiumLabelVisibility(Landroid/view/View;I)I"

                // Preserve the stock visibility register: it can be reused by later menu components.
                replaceInstruction(
                    visibilityIndex,
                    "invoke-virtual {v$panelRegister, v$resultRegister}, " +
                        "Landroid/view/View;->setVisibility(I)V"
                )
                // Stock branches can jump directly to setVisibility; route those through the helper too.
                addInstructionsAtControlFlowLabel(
                    visibilityIndex,
                    """
                        invoke-static {v$panelRegister, v$visibilityRegister}, $visibilityHook
                        move-result v$resultRegister
                    """
                )
            }
        }

        // region patch for hide premium offer under menu items

        // The Download item of a menu offers Premium under its title. The menu is a Litho element, so the offer is
        // removed from the bytes of the element before the app reads them.
        val premiumMenuPromotionHidden = hookElementProtoParser()
        if (premiumMenuPromotionHidden) {
            hookElement(PREMIUM_MENU_PROMOTION_HOOK)
        } else {
            printWarn("Hide Premium offer in menus: skipped, this version has no element proto parser.")
        }

        // endregion

        addLithoFilter(ADS_FILTER_CLASS_DESCRIPTOR)

        // endregion

        addSwitchPreference(
            CategoryType.ADS,
            "revanced_hide_fullscreen_ads",
            "false"
        )
        addSwitchPreference(
            CategoryType.ADS,
            "revanced_hide_general_ads",
            "true"
        )
        addSwitchPreference(
            CategoryType.ADS,
            "morphe_music_hide_get_premium_label",
            "true"
        )
        addSwitchPreference(
            CategoryType.ADS,
            "revanced_hide_music_ads",
            "true"
        )
        addSwitchPreference(
            CategoryType.ADS,
            "revanced_hide_paid_promotion_label",
            "true"
        )
        if (premiumMenuPromotionHidden) {
            addSwitchPreference(
                CategoryType.ADS,
                "revanced_hide_premium_menu_promotion",
                "true"
            )
        }
        addSwitchPreference(
            CategoryType.ADS,
            "revanced_hide_premium_promotion",
            "true"
        )
        addSwitchPreference(
            CategoryType.ADS,
            "revanced_hide_premium_renewal",
            "true"
        )
        addSwitchPreference(
            CategoryType.ADS,
            "revanced_hide_promotion_alert_banner",
            "true"
        )

        updatePatchStatus(HIDE_ADS)
    }
)
