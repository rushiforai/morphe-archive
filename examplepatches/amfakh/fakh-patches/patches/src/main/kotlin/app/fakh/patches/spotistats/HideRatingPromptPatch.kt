/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.spotistats

import app.fakh.patches.spotistats.shared.Constants.COMPATIBILITY_SPOTISTATS
import app.fakh.patches.spotistats.shared.DartAot
import app.fakh.patches.spotistats.shared.exact
import app.fakh.patches.spotistats.shared.free
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch

/** `add x0, x22, #0x30`: loads `false` (x22 holds Dart's null, and `false` sits 0x30 after it). */
private const val LOAD_FALSE = 0x9100C2C0.toInt()

/**
 * `if (remoteConfig.getBool('app_review_enabled'))`: the main screen checks it every few launches and the Top screen
 * when the list type changes, each before opening its "Are you enjoying the app?" dialog.
 */
private val APP_REVIEW_ENABLED = listOf(
    exact("9140f362"), // add x2, PP, #0x3c, lsl #12
    exact("f946d042"), // ldr x2, [x2, #0xda0]: "app_review_enabled"
    free("97e364bc", 0xFC000000), // RevenewRemoteConfigService.getBool
    free("37200dc0", 0xFFF8001F), // tbnz w0, #4: skip the dialog when false
)

private const val GET_BOOL = 2
private const val EXPECTED_SITES = 2

@Suppress("unused")
val spotistatsHideRatingPromptPatch = patch(
    name = "Hide rating prompt",
    description = "Removes the \"Are you enjoying the app?\" dialog that asks to rate the app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTISTATS)
    category("Feature")

    execute {
        DartAot.edit { library ->
            val sites = library.find(APP_REVIEW_ENABLED)
            if (sites.size != EXPECTED_SITES) {
                throw PatchException("Expected $EXPECTED_SITES rating prompt checks in libapp.so, found ${sites.size}")
            }
            sites.forEach { library.write(it + GET_BOOL * 4, LOAD_FALSE) }
        }
    }
}
