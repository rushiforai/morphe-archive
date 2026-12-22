/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.patches.pinedrama.interaction.feedbookmark

import app.morphe.patcher.Fingerprint
import app.morphe.util.addInstruction
import app.morphe.util.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val VIDEO_FAVORITE_ASSEM_DESCRIPTOR =
    "Lcom/ss/android/ugc/aweme/feed/favorite/VideoFavoriteAssem;"
private const val FEATURE_CONTROLS_DESCRIPTOR =
    "Lapp/morphe/extension/pinedrama/featurecontrols/FeatureControls;"

private fun MethodReference.isFavoriteRootVisibilityCall() =
    parameterTypes == listOf("I", "Landroid/widget/LinearLayout;") && returnType == "V"

private object FeedFavoriteStateFingerprint : Fingerprint(
    definingClass = VIDEO_FAVORITE_ASSEM_DESCRIPTOR,
    returnType = "V",
    strings = listOf("VideoFavoriteAssem showFavoriteState "),
    custom = { method, _ ->
        method.parameterTypes.size == 1 &&
            method.implementation?.instructions?.any { instruction ->
                instruction.opcode == Opcode.INVOKE_STATIC &&
                    instruction.getReference<MethodReference>()?.isFavoriteRootVisibilityCall() == true
            } == true
    },
)

@Suppress("unused")
val hideFeedSaveButtonPatch = bytecodePatch(
    name = "Hide feed save button",
    description = "Removes the save button from the right side of the feed, for a cleaner " +
        "screen. Starts off. Turn it on in HushPine settings > Feed screen.",
    default = true,
) {
    category("Feed")
    dependsOn(settingsPatch, sharedExtensionPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, " +
                "Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableHideFeedSaveButton()V",
        )

        val method = FeedFavoriteStateFingerprint.method
        val visibilityCallIndices = method.implementation!!.instructions
            .withIndex()
            .filter { (_, instruction) ->
                instruction.opcode == Opcode.INVOKE_STATIC &&
                    instruction.getReference<MethodReference>()?.isFavoriteRootVisibilityCall() == true
            }
            .map { it.index }
        // 48.3.3 splits VideoFavoriteAssem's visibility write across cached-view and findViewById
        // branches, so every root-visibility call in the method is intercepted in reverse order.
        visibilityCallIndices.asReversed().forEach { visibilityCallIndex ->
            val visibilityRegister = method
                .getInstruction<FiveRegisterInstruction>(visibilityCallIndex)
                .registerC

            method.addInstructions(
                visibilityCallIndex,
                """
                    invoke-static/range {v$visibilityRegister .. v$visibilityRegister}, $FEATURE_CONTROLS_DESCRIPTOR->hideFeedSaveButtonVisibility(I)I
                    move-result v$visibilityRegister
                """,
            )
        }
    }
}
