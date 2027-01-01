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
// Bypass reCAPTCHA gates.

package me.toidicakhia.patches.locket.privacy

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketConfigTogglePatch

/**
 * Skips client-side reCAPTCHA gates for the supported account and social flows.
 * Native 2.4.1 uses the `android_recaptcha_disabled_actions` JSON action list
 * rather than the old Hermes per-flow flags. Server-side verification may still
 * apply. Applies after restart.
 *
 * Adapted from RyuuseiAkira/locket-patches.
 */
@Suppress("unused")
val locketBypassRecaptchaGatesPatch = locketConfigTogglePatch(
    name = "Bypass reCAPTCHA gates",
    description = "Skips client-side reCAPTCHA for signup, group membership, username actions " +
        "and account export. Friend requests keep reCAPTCHA because Locket 2.6.2 only uses the " +
        "reCAPTCHA-backed sendFriendRequestV2 callable when it has a token; skipping it falls " +
        "back to the App Check-gated sendFriendRequest callable. Server-side verification may " +
        "still apply. Applies after restart.",
    category = LocketCategories.PRIVACY,
    markMethod = "markBypassRecaptchaPatchApplied",
)
