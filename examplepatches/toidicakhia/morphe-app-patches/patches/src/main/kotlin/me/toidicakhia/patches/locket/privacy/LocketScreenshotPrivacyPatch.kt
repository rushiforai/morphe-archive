/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Screenshot privacy.

package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainActivityOnResumeFingerprint
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketSentryAttachScreenshotFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val SCREENSHOT_PRIVACY =
    "Lme/toidicakhia/extension/locket/privacy/LocketScreenshotPrivacy;"

@Suppress("unused")
val locketScreenshotPrivacyPatch = bytecodePatch(
    name = "Screenshot privacy",
    description = "Lets you screenshot and screen-record Locket. Clears FLAG_SECURE " +
            "and disables Sentry screenshot capture. Live switch.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 🐉 screenshot-privacy-patch-575206
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markScreenshotPrivacyPatchApplied()V")
        }

        LocketMainActivityOnResumeFingerprint.matchSingle().method.apply {
            addInstruction(
                1,
                "invoke-static {p0}, $SCREENSHOT_PRIVACY->apply(Landroid/app/Activity;)V"
            )
        }

        LocketSentryAttachScreenshotFingerprint.matchSingle().method.apply {
            removeInstructions(0, instructions.count())
            addInstructions(0, "return-void")
        }
    }
}
