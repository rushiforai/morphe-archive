package me.toidicakhia.patches.locket.friends

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22t
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

/**
 * The friend-row subtitle in 2.2.0 (`ef3.i`) shows the mutual-friends line
 * whenever the mutual count is at least 1 and only falls back to the username
 * when there are no mutual friends. Replacing the `<` branch with an
 * always-taken equality branch on the same registers sends every row to the
 * username branch, so search results and friend suggestions always show the
 * handle used to add that person.
 */
@Suppress("unused")
val locketUsernameInFriendListsPatch = bytecodePatch(
    name = "Show usernames in friend lists",
    description = "Shows a person's username under their name in search results and " +
        "friend suggestions, so the right account is easier to pick.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.FRIENDS)

    execute {
        val method = LocketFriendRowSubtitleFingerprint.matchSingle().method
        val implementation = method.implementation
            ?: throw PatchException("Friend-row composable has no mutable implementation.")
        val body = implementation.instructions.toList()

        // The mutual-friends subtitle is the only text followed by the
        // sparkle suffix; the branch guarding it is the nearest `if-lt`
        // above that string constant.
        val sparkleIndex = body.indexOfFirst { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)
                ?.string
                ?.contains("\u2728") == true
        }
        if (sparkleIndex < 0) {
            throw PatchException("Could not locate the mutual-friends subtitle.")
        }
        val branchIndex = (sparkleIndex - 1 downTo 0).firstOrNull { index ->
            body[index].opcode == Opcode.IF_LT
        } ?: throw PatchException("Could not locate the mutual-friends branch.")

        val branch = body[branchIndex] as? BuilderInstruction22t
            ?: throw PatchException("The mutual-friends branch is not a two-register branch.")
        implementation.replaceInstruction(
            branchIndex,
            BuilderInstruction22t(
                Opcode.IF_EQ,
                branch.registerA,
                branch.registerA,
                branch.target
            )
        )
    }
}
