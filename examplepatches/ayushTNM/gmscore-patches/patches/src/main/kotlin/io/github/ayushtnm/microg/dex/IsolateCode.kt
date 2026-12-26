package io.github.ayushtnm.microg.dex

import app.morphe.patcher.patch.patch
import io.github.ayushtnm.microg.core.validateResources
import io.github.ayushtnm.microg.core.writeResources

/**
 * Applies the reviewed code edits of the frozen code ledger to the verified standard input: the exact
 * identity renames and the single split, the three route maps (History and Sharing terminal cuts and the
 * composed client of Page, View and Filters), the private Settings entry and canceled external prompts, W and the GCM lookup stop.
 * Every precondition is checked on a read-only view of the input before the first write.
 */
internal val isolateCode =
    patch {
        dependsOn(validateResources)

        execute { isolateCode(observeCode()) }
    }

/**
 * Checks [view] completely, then edits. A failed check throws before any class is made mutable.
 *
 * @throws app.morphe.patcher.patch.PatchException The first failed precondition, see [checkCode].
 */
internal fun isolateCode(view: CodeObservation) {
    // Even base-only runs pin the original broker and service filters before the first resource write.
    checkCode(view)
    writeResources()
    editCode(view)
}
