/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.subreddit

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/** Lets a post screen own the views shown over its posts, so they hide and close along with it. */
internal val postsFramePatch = patch {
    dependsOn(sharedExtensionPatch)

    execute {
        PostsViewFingerprint.method.apply {
            val returned = implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            val root = getInstruction<OneRegisterInstruction>(returned).registerA
            addInstructions(
                returned,
                """
                    invoke-static { v$root }, Lapp/mix/extension/syncforreddit/subreddit/PostsFrame;->wrap(Landroid/view/View;)Landroid/view/View;
                    move-result-object v$root
                """,
            )
        }
    }
}
