/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4149
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.patches.youtube.general.autocaptions

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.youtube.utils.playertype.PlayerTypeEnumFingerprint
import app.morphe.patches.youtube.utils.playertype.playerTypeHookPatch
import app.morphe.patches.youtube.utils.playservice.is_21_10_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_15_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_41_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.patches.youtube.video.format.hookAdaptiveFormat
import app.morphe.patches.youtube.video.format.videoFormatPatch
import app.morphe.patches.youtube.video.videoid.hookVideoId
import app.morphe.patches.youtube.video.videoid.videoIdPatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/CaptionViewportPatch;"

internal val captionViewportPatch = bytecodePatch(
    description = "Keeps fullscreen captions proportional to the fitted video on near-square screens.",
) {
    dependsOn(versionCheckPatch, videoFormatPatch, videoIdPatch, playerTypeHookPatch)

    execute {
        if (!is_21_10_or_greater) {
            return@execute
        }

        if (is_21_15_or_greater) {
            val name = CaptionsOverlayNameFingerprint.originalMethod.name
            val state = PlayerOverlayStateToStringFingerprint.classDef.type
            val playerType = PlayerTypeEnumFingerprint.classDef.type

            // A visibility call can overwrite its layout argument. Keep both in a local bridge and
            // leave every register and branch target of the caller unchanged.
            fun hookVisibility(fingerprint: Fingerprint, hasState: Boolean) {
                fingerprint.matchAll().forEach { match ->
                    val call = match.instructionMatches[if (hasState) 1 else 0]
                    val args = call.getInstruction<FiveRegisterInstruction>()
                    val receiver = args.registerC
                    val input = args.registerD
                    val layout = if (hasState) {
                        val init = match.instructionMatches.first().getInstruction<FiveRegisterInstruction>()
                        check(init.registerCount == 5 && init.registerC == input)
                        init.registerD
                    } else input
                    val target = call.methodReference
                    val overlay = target.definingClass
                    val owner = mutableClassDefBy(match.method.definingClass)
                    val bridge = if (hasState) "patch_overlayStateVisible" else "patch_overlayTypeVisible"
                    val parameters = listOf(overlay, if (hasState) state else playerType, "Ljava/lang/Enum;")
                    val hide = "$EXTENSION_CLASS->hideDuringDrag(Ljava/lang/Enum;)Z"
                    if (owner.methods.none { it.name == bridge }) {
                        owner.addHelperMethod(
                            bridge, "Z", parameters, isStatic = true,
                            smali = """
                                invoke-interface { p0, p1 }, $target
                                move-result v0
                                if-eqz v0, :done
                                invoke-static { p2 }, $hide
                                move-result p2
                                if-eqz p2, :done
                                invoke-interface { p0 }, $overlay->$name()Ljava/lang/String;
                                move-result-object p0
                                const-string p1, "player_overlay_caption"
                                invoke-virtual { p1, p0 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                                move-result v0
                                xor-int/lit8 v0, v0, 0x1
                                :done
                                return v0
                            """
                        )
                    }
                    val signature = parameters.joinToString("")
                    match.method.replaceInstruction(
                        call.index,
                        "invoke-static { v$receiver, v$input, v$layout }, ${owner.type}->$bridge($signature)Z"
                    )
                }
            }
            // 21.39 can still ask the overlay directly with the player type instead of a state object.
            if (!is_21_41_or_greater) hookVisibility(getPlayerTypeOverlayVisibilityFingerprint(playerType), false)
            hookVisibility(getPlayerOverlayVisibilityFingerprint(state), true)
        }
        hookVideoId("$EXTENSION_CLASS->onVideoId(Ljava/lang/String;)V")
        hookAdaptiveFormat("$EXTENSION_CLASS->onFormats")

        // Font size is calculated from the overlay size. Use the height of the fitted video instead.
        CaptionFontSizeFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p3 }, $EXTENSION_CLASS->normalizeHeight(Landroid/view/View;FII)I
                move-result p3
            """
        )

        // All native font paths end at this setter, including overrides of the base formula.
        CaptionWindowFontSizeFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->scaleFontSize(F)F
                move-result p1
            """
        )
    }
}
