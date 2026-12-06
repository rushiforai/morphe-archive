package me.toidicakhia.patches.locket.friends

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.hexToByteArray
import me.toidicakhia.patches.util.uniqueOffset

/**
 * `AddFriendFromContact` only renders the username when the result has no
 * mutual friends. This branch makes the username row unconditional, so every
 * search result / suggestion shows the handle used to add that person.
 */
private val USERNAME_GUARD =
    "11111403081711920711131714169209170b19180b1719922d17".hexToByteArray()

@Suppress("unused")
val locketUsernameInFriendListsPatch = resourcePatch(
    name = "Show usernames in friend lists",
    description = "Shows a person's username under their name in search results and " +
        "friend suggestions, so the right account is easier to pick.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.FRIENDS)

    // Runs in finalize so the Gold badge patch sees the untouched bundle.
    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        val offset = bytecode.uniqueOffset(
            USERNAME_GUARD,
            "AddFriendFromContact username guard"
        )
        if (bytecode[offset + 7] != 0x92.toByte() ||
            bytecode[offset + 8] != 0x07.toByte() ||
            bytecode[offset + 9] != 0x11.toByte()
        ) {
            throw PatchException("Unexpected AddFriendFromContact username guard.")
        }
        // The original 3-byte JmpFalse is replaced by a 2-byte Jmp plus a
        // one-byte Unreachable filler. Jmp +10 from body 0x43f lands at 0x449,
        // where the username text is built. Keeping the instruction width
        // avoids shifting the rest of the function and crashing Hermes.
        bytecode[offset + 7] = 0x8E.toByte() // Jmp
        bytecode[offset + 8] = 0x0A.toByte() // -> body 0x449
        bytecode[offset + 9] = 0x00.toByte() // Unreachable filler
        bytecode.rehashHermes()
        bundle.writeBytes(bytecode)
    }
}
