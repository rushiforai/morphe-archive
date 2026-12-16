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
// Covers email address and phone number on the stock settings screen.

package me.toidicakhia.patches.locket.privacy

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketActivityHookPatch

@Suppress("unused")
val locketHideAccountDetailsPatch = locketActivityHookPatch(
    name = "[Indev] Hide email & phone in settings",
    description = "[Indev] Covers your email address and phone number on the stock settings " +
        "screen with opaque overlays. Best effort via the semantics tree; controlled by a " +
        "Locket Extra switch (off by default).",
    category = LocketCategories.PRIVACY,
    markMethod = "markHideAccountDetailsPatchApplied",
    helperClass = "Lme/toidicakhia/extension/locket/privacy/LocketAccountPrivacy;",
)
