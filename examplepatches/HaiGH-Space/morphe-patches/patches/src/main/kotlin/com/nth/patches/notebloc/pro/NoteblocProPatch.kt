/*
 * Copyright (C) 2026 HaiGH-Space
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.nth.patches.notebloc.pro

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.nth.patches.notebloc.shared.NoteblocConstants.COMPATIBILITY_NOTEBLOC
import com.nth.patches.shared.misc.pairip.vmintegrity.bypassPairipIntegrityPatch

@Suppress("unused")
val noteblocProPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks Pro features and bypasses PairIP integrity and virtualization in Notebloc.",
    default = true
) {
    compatibleWith(COMPATIBILITY_NOTEBLOC)
    dependsOn(bypassPairipIntegrityPatch)

    execute {
        NoteblocIsProVersionFingerprint.method.returnEarly(true)
    }
}
