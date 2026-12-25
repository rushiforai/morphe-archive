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
// High-quality JPEG thumbnails.

package me.toidicakhia.patches.locket.camera

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketConfigTogglePatch

/**
 * Uploads JPEG thumbnails at 1440px / 92% quality instead of the stock
 * WebP conversion, by publishing `android_upload_use_webp_thumbnail`,
 * `android_upload_thumbnail_image_size` and
 * `android_upload_thumbnail_image_quality`. Applies after restart.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketHqThumbnailsPatch = locketConfigTogglePatch(
    name = "High-quality JPEG thumbnails",
    description = "Uploads 1440px JPEG thumbnails at 92% quality instead of WebP. " + "Applies after restart.",
    category = LocketCategories.CAMERA,
    markMethod = "markHqThumbnailsPatchApplied",
)
