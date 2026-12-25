/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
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
// Notification privacy shield.

package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.LocketWidgetPushHandlerFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.requireLocalRegisters
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Notification privacy shield (switch in Locket Extra, off by default):
 * while on, incoming push payloads are dropped at the
 * `WidgetPushService` handler, so no sender/message previews are shown.
 * Widget live updates pause too while the shield is on. Takes effect
 * immediately.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketNotificationShieldPatch = patch(
    name = "Notification privacy shield",
    description = "Silences push notifications (no sender or message previews) " +
        "while on; widget updates pause too. Controlled by a Locket Extra " +
        "switch (off by default).",
    default = false,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // 🐉 notification-shield-patch-49ded6
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markNotificationShieldPatchApplied()V")
        }

        LocketWidgetPushHandlerFingerprint.matchSingle().method.apply {
            requireLocalRegisters(this, 1, "WidgetPushService.d")
            addInstructions(
                0,
                """
                    invoke-static {}, $SETTINGS->isNotificationShieldActive()Z
                    move-result v0
                    if-eqz v0, :shield_off
                    return-void
                    :shield_off
                    nop
                """.trimIndent(),
            )
        }
    }
}
