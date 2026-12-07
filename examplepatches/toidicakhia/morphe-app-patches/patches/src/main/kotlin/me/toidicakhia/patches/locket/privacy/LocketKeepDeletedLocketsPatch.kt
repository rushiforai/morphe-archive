package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import me.toidicakhia.patches.locket.HERMES_BUNDLE_PATH
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.rehashHermes
import me.toidicakhia.patches.locket.requireHermes96
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.hexToByteArray

/**
 * The two `addDeletedMoments` / `setDeletedMoments` mutators in the History
 * reducer. Both take the state and the moment UID, add the UID to the local
 * `deletedMoments` set and splice it out of every list.
 */
private const val DELETE_MUTATOR_A_OFFSET = 0x007F3403
private const val DELETE_MUTATOR_B_OFFSET = 0x007F3552
private const val DELETE_MUTATOR_SIZE = 192
private val DELETE_MUTATOR_PREFIX = "32006c04012a000004290100".hexToByteArray()
private val NO_OP = "76005c00".hexToByteArray()

/**
 * Stops History from dropping a cached Moment when the server reports it as
 * deleted. The moment stays in its cached lists and the `deletedMoments` set
 * is never updated, so History keeps showing it.
 *
 * shortcut: it does not add a "(deleted)" badge, and media already removed
 * server-side may no longer load.
 */
@Suppress("unused")
val locketKeepDeletedLocketsPatch = resourcePatch(
    name = "Keep deleted Lockets",
    description = "Keeps Moments that are already cached in History after they are deleted. " +
        "Deleted media that was not cached may not load.",
    default = false
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)

    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        bytecode.stubDeleteMutator(DELETE_MUTATOR_A_OFFSET)
        bytecode.stubDeleteMutator(DELETE_MUTATOR_B_OFFSET)
        bytecode.rehashHermes()
        bundle.writeBytes(bytecode)
    }
}

private fun ByteArray.stubDeleteMutator(offset: Int) {
    if (!copyOfRange(offset, offset + DELETE_MUTATOR_PREFIX.size)
            .contentEquals(DELETE_MUTATOR_PREFIX)
    ) {
        throw PatchException("Unexpected deleted-Moment mutator in $HERMES_BUNDLE_PATH.")
    }
    NO_OP.copyInto(this, offset)
    fill(0x00, offset + NO_OP.size, offset + DELETE_MUTATOR_SIZE)
}
