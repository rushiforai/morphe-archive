package app.mmukhil.patches.reddit.swipe

import app.mmukhil.patches.shared.Constants.COMPATIBILITY_REDDIT
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

/**
 * When a post opens, Reddit decides once if the screen may load more posts later.
 * With more than 5 posts after the opened one it never does, so swiping stops at the last of those posts
 * although the feed has more pages loaded.
 *
 * The check is always passed instead. The next page is still only loaded near the last post,
 * and only if there is one.
 */
@Suppress("unused")
val keepSwipingPatch = patch(
    name = "Keep swiping between posts",
    description = "Fixes swiping between opened posts stopping early although the feed has loaded more posts.",
    default = true
) {
    compatibleWith(COMPATIBILITY_REDDIT)

    execute {
        LoadPagerPostsFingerprint.let {
            val checkMatch = it.instructionMatches[1]
            val register = checkMatch.getInstruction<TwoRegisterInstruction>().registerA

            it.method.addInstructions(checkMatch.index + 1, "const/4 v$register, 0x1")
        }
    }
}
