package me.toidicakhia.patches.locket.chat

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import me.toidicakhia.patches.locket.HERMES_BUNDLE_PATH
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.rehashHermes
import me.toidicakhia.patches.locket.requireHermes96
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.hexToByteArray

/** `applyMessageDeleted(existing, deletedAt, ...)` in the untouched bundle. */
private const val APPLY_MESSAGE_DELETED_OFFSET = 0x0072CD52
private const val APPLY_MESSAGE_DELETED_SIZE = 151
private val APPLY_MESSAGE_DELETED_PREFIX = "6c0001".hexToByteArray()

/** The `messageDeleted` case inside group-chat `transformServerUpdate`. */
private const val GROUP_DELETE_BRANCH_OFFSET = 0x008095E4 + 0xC7
private const val GROUP_DELETE_BRANCH_SIZE = 0xE9 - 0xC7
private val GROUP_DELETE_BRANCH_PREFIX =
    "03023f0204d23f02038b3704".hexToByteArray()

/**
 * Returns the existing record unchanged instead of stamping `deletedAt`.
 * Locket already merges deletions into a tombstone; keeping the old record is
 * enough for the text to stay in the local SQLite cache.
 */
private val KEEP_EXISTING_MESSAGE = "6c00015c00".hexToByteArray()
private val DROP_GROUP_DELETE_UPDATE = "76005c00".hexToByteArray()

/**
 * The recipient-side deletion handlers. Ignoring the update keeps the message
 * body already cached in SQLite. The sender's own client still unsends locally,
 * so this only preserves the copy on the receiving device.
 *
 * shortcut: the message renders normally instead of a blurred "unsent" card;
 * add a preserved flag once MessageContent exposes one.
 */
@Suppress("unused")
val locketKeepUnsentMessagesPatch = resourcePatch(
    name = "Keep unsent messages",
    description = "Keeps the cached text of a chat message after the sender unsends it. " +
        "The sender still sees the message removed.",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CHAT)

    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        bytecode.stubChecked(
            offset = APPLY_MESSAGE_DELETED_OFFSET,
            size = APPLY_MESSAGE_DELETED_SIZE,
            prefix = APPLY_MESSAGE_DELETED_PREFIX,
            replacement = KEEP_EXISTING_MESSAGE,
            label = "applyMessageDeleted()"
        )
        bytecode.stubChecked(
            offset = GROUP_DELETE_BRANCH_OFFSET,
            size = GROUP_DELETE_BRANCH_SIZE,
            prefix = GROUP_DELETE_BRANCH_PREFIX,
            replacement = DROP_GROUP_DELETE_UPDATE,
            label = "the group-chat messageDeleted case"
        )
        bytecode.rehashHermes()
        bundle.writeBytes(bytecode)
    }
}

private fun ByteArray.stubChecked(
    offset: Int,
    size: Int,
    prefix: ByteArray,
    replacement: ByteArray,
    label: String
) {
    if (offset < 0 || offset + size > this.size) {
        throw PatchException("$label is outside $HERMES_BUNDLE_PATH.")
    }
    if (!copyOfRange(offset, offset + prefix.size).contentEquals(prefix)) {
        throw PatchException("Unexpected $label body in $HERMES_BUNDLE_PATH.")
    }
    replacement.copyInto(this, offset)
    fill(0x00, offset + replacement.size, offset + size)
}
