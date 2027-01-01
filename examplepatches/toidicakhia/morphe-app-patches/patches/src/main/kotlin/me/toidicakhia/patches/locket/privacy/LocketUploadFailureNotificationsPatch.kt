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
// Upload failure notifications.

package me.toidicakhia.patches.locket.privacy

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.camera.locketUploadStagePatch
import me.toidicakhia.patches.locket.locketConfigTogglePatch

/**
 * Lets Locket post a notification when a moment upload fails by publishing
 * `android_upload_failure_notification_enabled`. Applies after restart.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketUploadFailureNotificationsPatch = locketConfigTogglePatch(name = "Upload failure notifications",
    description = "Notifies you when a moment upload fails and records every upload stage " +
        "(uploading, published, failed) in the Locket Extra log. Applies after restart.",
    category = LocketCategories.PRIVACY, markMethod = "markUploadFailureNotificationsPatchApplied",
    extraDependencies = listOf(locketUploadStagePatch))
