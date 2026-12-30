package io.gitlab.resurfacegroup.patches.ninegag

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags

/*
 * The feed and the post screen draw the same bar of buttons under a post. A parameter chooses whether
 * the downvote button has its count, and only the post screen turns it on.
 */

private object PostButtonsDataFingerprint : Fingerprint(
    name = "toString",
    strings = listOf("PostActionButtonDataModel(upvoteCount="),
)

/** Draws the buttons. The first boolean is whether to show the downvote count. */
private object PostButtonsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = {
        listOf("L", PostButtonsDataFingerprint.classDef.type, "Z", "L", "L", "Z", "Z", "L", "L", "L", "I", "I")
    },
)

@Suppress("unused")
val showDownvoteCountPatch = patch(
    name = "Show downvote count",
    description = "Shows the number of downvotes in the feed, not only after opening a post.",
) {
    compatibleWith(NINEGAG)

    execute {
        PostButtonsFingerprint.method.addInstruction(0, "const/16 p2, 0x1")
    }
}
