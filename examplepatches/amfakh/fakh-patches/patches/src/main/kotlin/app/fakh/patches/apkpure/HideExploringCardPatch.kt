/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.apkpure

import app.fakh.patches.apkpure.shared.hideAppCardOnBind
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch

/** Binds the "Choose categories that interests you to start your exploration" card on the Store. */
private val exploringCardBindFingerprint = Fingerprint(
    definingClass = "Lcom/apkpure/aegon/app/newcard/impl/ExplorationEnterCategorySelectCard;",
    name = "g",
)

internal val hideExploringCardPatch = bytecodePatch {
    execute {
        hideAppCardOnBind(exploringCardBindFingerprint, collapse = true)
    }
}
