/*
 * Copyright 2026 humzakh, IMXEren.
 * https://github.com/humzakh/HK-Morphe-Patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.upstream.humzakh.fix.redditvideolink

import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS_DESCRIPTOR = "Lapp/mix/extension/syncforreddit/media/video/RedditVideoLinkExtension;"

val redditVideoLinkPatch = patch(
    name = "Fix Reddit Video Links",
    description = "Fixes reddit video links (reddit.com/link/.../video) so they open in the native video player.",
    default = true,
) {
    dependsOn(sharedExtensionPatch)
    compatibleWith(COMPATIBILITY_SYNC)

    execute {
        val videoId = mutableClassDefBy(classDefBy { definition ->
            definition.sourceFile == "LinkHandler.java" && definition.methods.any { method ->
                method.implementation?.instructions?.any { instruction ->
                    ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "/DASH_9_6_M"
                } == true
            }
        }.type).methods.single { method -> method.instructions.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "/DASH_9_6_M"
        } }
        videoId.addInstructions(0, """
            invoke-static/range {p0 .. p0}, $EXTENSION_CLASS_DESCRIPTOR->assetPath(Ljava/lang/String;)Ljava/lang/String;
            move-result-object t0
            if-eqz t0, :original_video_id
            return-object t0
        """.trimIndent(), ExternalLabel("original_video_id", videoId.getInstruction(0)))

        LinkHandlerOpenLinkFingerprint.method.addInstructions(
            0,
            """
                # p3 holds the URL string in the LinkHelper.openLink method
                invoke-static { p3 }, $EXTENSION_CLASS_DESCRIPTOR->fixVideoLink(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p3
            """
        )
    }
}
