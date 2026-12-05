package me.toidicakhia.patches.locket.chat

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.hexToByteArray
import me.toidicakhia.patches.util.uniqueOffset

/**
 * `Date.now() - 86400000` inside the message action sheet:
 *
 *   LoadConstInt r3, 86400000
 *   Sub r3, r7, r3
 *   LoadFromEnvironment r7, r6, 23
 *   GetById r7, r7, 5, "androidUnsendMessageEnabled"
 *
 * The comparison keeps only messages newer than 24 hours. Replacing `Sub`
 * with `Div` leaves the constant in place but turns the threshold into
 * `Date.now() / 86400000`, a number around 20,000. Every real message
 * timestamp is larger than that, so the age gate no longer hides Undo Send.
 */
private val UNSEND_24H_CHECK =
    "6f03005c26051d0307032e070617".hexToByteArray()

/** Offset of the `Sub` opcode inside [UNSEND_24H_CHECK]. */
private const val UNSEND_24H_OPERATOR_OFFSET = 6

private val HERMES_SUB = 0x1D.toByte()
private val HERMES_DIV = 0x1A.toByte()

/**
 * Removes Locket's 24-hour check from the message action sheet. The sender,
 * message-uid and Extra-switch checks remain untouched, so this only widens
 * the set of the user's own messages that can offer Undo Send.
 */
@Suppress("unused")
val locketUnsendAnyMessagePatch = resourcePatch(
    name = "Unsend any message",
    description = "Shows Undo Send for your own chat messages even after Locket's 24-hour window. " +
        "This is a build-time change, so pausing Locket Extra does not restore the 24-hour limit. " +
        "Experimental: the server may still refuse older messages.",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CHAT)
    dependsOn(locketUnsendMessagePatch)

    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        val checkOffset = bytecode.uniqueOffset(
            UNSEND_24H_CHECK,
            "Locket's 24-hour unsend window"
        )
        val operatorOffset = checkOffset + UNSEND_24H_OPERATOR_OFFSET
        if (bytecode[operatorOffset] != HERMES_SUB) {
            throw PatchException(
                "Unexpected Hermes opcode 0x${bytecode[operatorOffset].toUByte().toString(16)} " +
                    "in Locket's 24-hour unsend window."
            )
        }

        bytecode[operatorOffset] = HERMES_DIV
        bytecode.rehashHermes()
        bundle.writeBytes(bytecode)
    }
}
