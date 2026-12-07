package app.morphe.patches.mfp.ad

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import app.morphe.patches.mfp.misc.flag.featureFlagHookPatch
import app.morphe.patches.mfp.misc.settings.settingsPatch
import app.morphe.patches.mfp.shared.Constants.COMPATIBILITY_MFP
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.AccessFlags

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/mfp/patches/HideAdsPatch;"

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Adds an option to hide ads."
) {
    compatibleWith(COMPATIBILITY_MFP)

    // Ad related remote feature flags are turned off by the flag hook.
    dependsOn(settingsPatch, featureFlagHookPatch)

    execute {
        // Drop Google Mobile Ads banner requests.
        // AdView and AdManagerAdView share an obfuscated base class (BaseAdView).
        val baseAdViewType = classDefBy("Lcom/google/android/gms/ads/AdView;").superclass!!

        Fingerprint(
            definingClass = baseAdViewType,
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            returnType = "V",
            parameters = listOf("L"),
            filters = listOf(
                string("#008 Must be called on the main UI thread.")
            )
        ).method.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $EXTENSION_CLASS->blockBannerAd()Z
                move-result v0
                if-eqz v0, :load
                return-void
                :load
                nop
            """
        )

        // Remove the Today screen ad cards (top and bottom). The card is only removed
        // for ad-free subscribers, otherwise it keeps its space even when no ad loads.
        // Its visibility check returns if the user is not ad free. The method has no free
        // registers, so override the "has AdFree entitlement" result in place.
        Fingerprint(
            definingClass = "Lcom/myfitnesspal/feature/managemyday/",
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            returnType = "Ljava/lang/Object;",
            parameters = listOf("L"),
            filters = listOf(
                fieldAccess(
                    opcode = Opcode.SGET_OBJECT,
                    definingClass = "Lcom/myfitnesspal/queryenvoy/domain/model/subscriptions/entitlements/Feature;",
                    name = "AdFree"
                ),
                opcode(Opcode.INVOKE_INTERFACE, location = MatchAfterImmediately()),
                opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
            )
        ).let {
            it.method.apply {
                val index = it.instructionMatches.last().index
                val register = getInstruction<OneRegisterInstruction>(index).registerA

                addInstructions(
                    index + 1,
                    """
                        invoke-static { v$register }, $EXTENSION_CLASS->hideTodayAdCard(Z)Z
                        move-result v$register
                    """
                )
            }
        }

        // Remove the ad slot in the full diary screen. The slot configuration is only built
        // when the "diary v2 milestone 1" flag is on. That flag also controls non ad features,
        // so override its result only here, where the ad custom parameters are read.
        Fingerprint(
            returnType = "Ljava/lang/Object;",
            filters = listOf(
                fieldAccess(
                    opcode = Opcode.SGET_OBJECT,
                    definingClass = "Lcom/myfitnesspal/platform/featureflag/FeatureFlag;",
                    name = "TODAY_DIARY_V2_M1"
                ),
                methodCall(
                    opcode = Opcode.INVOKE_VIRTUAL,
                    name = "d",
                    returnType = "Z",
                    location = MatchAfterWithin(4)
                ),
                opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
                methodCall(name = "getCustomParameters"),
            )
        ).let {
            it.method.apply {
                val index = it.instructionMatches[2].index
                val register = getInstruction<OneRegisterInstruction>(index).registerA

                addInstructions(
                    index + 1,
                    """
                        invoke-static { v$register }, $EXTENSION_CLASS->showDiaryAdSlot(Z)Z
                        move-result v$register
                    """
                )
            }
        }

        // The View based ad footer of older screens, such as Measurements, is collapsed by
        // AdContainerHider, registered from the feature flag hook at app start.

        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}
