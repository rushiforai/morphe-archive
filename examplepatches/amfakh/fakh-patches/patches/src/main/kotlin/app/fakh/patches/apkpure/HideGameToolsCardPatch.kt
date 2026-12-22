/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.apkpure

import app.fakh.patches.apkpure.shared.hideAppCardOnBind
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch

/**
 * The "tool display" card, which holds the Game Booster card with its Boost button on game pages. The card around it
 * has to go too, or a list keeps its height free.
 */
private val toolsCardBindFingerprint = Fingerprint(
    definingClass = "Lcom/apkpure/aegon/app/newcard/impl/toolkitcard/ToolKitCard;",
    name = "g",
)

/** The Game Booster guide card that sends the user to the Boost card. */
private val boosterGuideBindFingerprint = Fingerprint(
    definingClass = "Lcom/apkpure/aegon/app/newcard/impl/GameBoostBaseGuideCard;",
    name = "g",
)

internal val hideGameToolsCardPatch = bytecodePatch {
    execute {
        hideAppCardOnBind(toolsCardBindFingerprint, collapse = true)
        hideAppCardOnBind(boosterGuideBindFingerprint)
    }
}
