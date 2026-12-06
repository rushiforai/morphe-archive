/*
 * Copyright 2026 wchill, IMXEren.
 * https://github.com/wchill/patcheddit
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.upstream.wchill.annoyances.startup

import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.patch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC

@Suppress("unused")
val disableSyncForLemmyBottomSheetPatch = patch(
    name = "Disable Sync for Lemmy bottom sheet",
    description = "Disables the bottom sheet at the startup that asks you to signup to \"Sync for Lemmy\".",
    default = true
) {
    compatibleWith(COMPATIBILITY_SYNC)

    execute {
        MainActivityOnCreateFingerprint.method.apply {
            val showBottomSheetIndex = implementation!!.instructions.lastIndex - 1

            removeInstruction(showBottomSheetIndex)
        }
    }
}
