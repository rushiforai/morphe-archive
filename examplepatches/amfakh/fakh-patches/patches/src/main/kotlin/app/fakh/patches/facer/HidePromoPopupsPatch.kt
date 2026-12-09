/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.facer

import app.fakh.patches.facer.shared.Constants.COMPATIBILITY_FACER_PHONE
import app.fakh.patches.shared.returnTrue
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

/** OneSignal's `InAppMessagesManager.setPaused`; the same class reads `getPaused` before showing a message. */
private val inAppMessagesPausedFingerprint = Fingerprint(
    name = "setPaused",
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("InAppMessagesManager.setPaused(value: "),
)

@Suppress("unused")
val hidePromoPopupsPatch = patch(
    name = "Hide promo popups",
    description = "Removes the full-screen promotion popups, such as seasonal watch face collections.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACER_PHONE)
    category("Home")

    execute {
        mutableClassDefBy(inAppMessagesPausedFingerprint.classDef).methods
            .single { it.name == "getPaused" }
            .returnTrue()
    }
}
