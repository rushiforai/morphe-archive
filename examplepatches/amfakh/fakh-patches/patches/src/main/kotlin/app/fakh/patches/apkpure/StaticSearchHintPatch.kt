/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.apkpure

import app.fakh.patches.apkpure.shared.Constants.COMPATIBILITY_APKPURE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch

/** Receives the rotating search hints from the server and starts flipping the search box text. */
private val searchHintsFingerprint = Fingerprint(
    definingClass = "Lcom/apkpure/aegon/main/activity/MainTabActivity;",
    returnType = "V",
    parameters = listOf("Ljava/util/List;"),
    filters = listOf(methodCall(definingClass = "Lcom/apkpure/aegon/widgets/search_box/MarqueeView;", name = "setData")),
)

@Suppress("unused")
val staticSearchHintPatch = bytecodePatch(
    name = "Static search hint",
    description = "Keeps the search box on its own \"Search apps & games\" text instead of rotating through server hints.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APKPURE)
    category("Appearance")

    execute {
        searchHintsFingerprint.method.addInstructions(0, "return-void")
    }
}
