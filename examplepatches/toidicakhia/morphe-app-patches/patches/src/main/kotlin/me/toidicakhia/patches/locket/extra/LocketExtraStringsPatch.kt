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
// Handles extra menu patch for Locket.

package me.toidicakhia.patches.locket.extra

import app.morphe.patcher.patch.*
import app.morphe.patcher.patch.PatchException
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

// Resource marker to anchor classpath lookups in the patches bundle.
private object LocketExtraStringsMarker

/**
 * Ships the Locket Extra string tables inside the app at
 * `locket/i18n/strings_en.properties` (and the
 * Vietnamese file) so the extension's
 * `LocketStrings` classpath lookup finds them on device.
 *
 * The Morphe extension bundle (.mpe) is dex-only: entries under the extension
 * project's `src/main/resources` never reach the patched APK. The .properties
 * files therefore live in `patches/src/main/resources/locket/i18n`, ride inside
 * this bundle, and this patch writes them into the APK at the path the
 * extension loads from.
 */
@Suppress("unused")
internal val locketExtraStringsPatch = patch(
    description = "Ships the Locket Extra string tables inside the app so its " +
        "screens can load their localized text on device.",
) {
    compatibleWith(LOCKET_COMPATIBILITY)

    execute {
        for (name in listOf(
            "locket/i18n/strings_en.properties",
            "locket/i18n/strings_vi.properties",
            "locket/unread/i18n/strings_en.properties",
            "locket/unread/i18n/strings_vi.properties",
        )) {
            val stream = LocketExtraStringsMarker::class.java.getResourceAsStream("/$name")
                ?: throw PatchException("Missing bundled resource: /$name")
            val target = resourceFile(name, copy = false)
            target.parentFile?.mkdirs()
            stream.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
        }
    }
}