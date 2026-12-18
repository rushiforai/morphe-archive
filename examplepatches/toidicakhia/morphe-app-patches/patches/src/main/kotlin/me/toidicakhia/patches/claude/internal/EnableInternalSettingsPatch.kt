/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package me.toidicakhia.patches.claude.internal

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import me.toidicakhia.patches.claude.network.InternalSettingsFlagValueFingerprint
import me.toidicakhia.patches.claude.network.forceInternalFlagSmali
import me.toidicakhia.patches.shared.Constants.CLAUDE_COMPATIBILITY

/**
 * This build ships the full internal-settings screens (GrowthBook override
 * editor, endpoint selection, network/usage simulation, push settings).
 * Visibility is gated by the GrowthBook flag
 * `internal_settings_bubble_enabled` (property index 8 in the holder's
 * delegate array), which the server only enables for employee accounts.
 * Forcing that flag on makes the floating shortcut appear; the screens
 * then let you override any GrowthBook feature flag locally (persisted in
 * the internal-settings preferences).
 *
 * The override screens also contain server-backed tools (endpoint
 * switching, usage simulation). The server may reject those for regular
 * accounts; flag overrides only change client-side behaviour.
 */
@Suppress("unused")
val claudeEnableInternalSettingsPatch = bytecodePatch(
    name = "Enable internal settings",
    description = "Shows the internal settings bubble, unlocking the built-in " +
            "GrowthBook override editor, endpoint selection and debug toggles. " +
            "Server-backed tools may still require an employee account.",
    default = false
) {
    compatibleWith(CLAUDE_COMPATIBILITY)

    execute {
        InternalSettingsFlagValueFingerprint.match().method.addInstructions(
            0,
            forceInternalFlagSmali(8, "bubble")
        )
    }
}
