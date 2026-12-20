/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.gphotos.patches.library

import app.gphotos.patches.menu.photosAccountRowPatch
import app.gphotos.patches.shared.Constants.COMPATIBILITY_GPHOTOS
import app.jigar.patches.universal.menuFlagPatch
import app.jigar.patches.universal.menuPatch
import app.morphe.patcher.patch.resourcePatch

/*
 * Both reports are pages on the Jigar Morphe screen that read Google Photos' own library database
 * (databases/gphotos<account>.db) from inside Photos' process: no Photos code is hooked, so an app update cannot break
 * the reports. The reader is app.jigar.extension.PhotosLibrary; tables and columns are checked at run time and a
 * missing optional column is left out rather than failing the report.
 *
 * Their actions run Photos' own tasks (PhotosInternals): Backup doctor's Retry and Back up now use Photos' "Back up
 * now"; Storage audit's Move to free storage uses it too, plus Photos' "Move to trash" for the old charged copy. The
 * renamed names of those tasks' pieces are found while patching (photosNamesPatch).
 */

@Suppress("unused")
val backupDoctorPatch = resourcePatch(
    name = "Backup doctor (Google Photos)",
    description = "Lists every photo and video on the phone that is not backed up and why, with Retry and Back up now.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GPHOTOS)
    category("Library tools")
    dependsOn(menuPatch, menuFlagPatch("app.jigar.menu.backupdoctor"), photosAccountRowPatch, photosNamesPatch)
}

@Suppress("unused")
val storageAuditPatch = resourcePatch(
    name = "Storage audit (Google Photos)",
    description = "Shows what is free or charged in your library and moves charged items you pick to free storage.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GPHOTOS)
    category("Library tools")
    dependsOn(menuPatch, menuFlagPatch("app.jigar.menu.storageaudit"), photosAccountRowPatch, photosNamesPatch)
}
