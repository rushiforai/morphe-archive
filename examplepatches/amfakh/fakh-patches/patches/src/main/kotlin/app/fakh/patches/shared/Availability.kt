/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.shared

import app.morphe.patcher.patch.AvailabilityResolver
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability

/**
 * Off by default on a mount install, on everywhere else. For patches that only undo what the patched app's own
 * signature breaks: a mount install keeps the original signature, so the app works there without them.
 */
internal val offOnMount = AvailabilityResolver { installer, _ ->
    if (installer == InstallerType.MOUNT) PatchAvailability.DISABLED else PatchAvailability.ENABLED
}
