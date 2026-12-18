/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/filemanager/shared/FileManagerConstants.kt

package app.zaxor.patches.filemanager.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object FileManagerConstants {
    const val PACKAGE_NAME = "com.alphainventor.filemanager"
    const val CLONE_PACKAGE_NAME = "com.alphainventor.filemanager.x0r"
    const val EXTENSION_FILE = "extensions/filemanager.mpe"
    const val EXTENSION_PREFIX = "Lapp/zaxor/extension/filemanager/"
    const val HOOKS_CLASS = "${EXTENSION_PREFIX}FileManagerHooks;"
    const val SETTINGS_ACTIVITY_CLASS = "app.zaxor.extension.filemanager.FileManagerSettingsActivity"

    const val CATEGORY_ORGANIZER = "00 · Organizer Mode & Hub"
    const val CATEGORY_DISPLAY = "01 · Display & Comfort"
    const val CATEGORY_PRIVACY = "02 · Privacy & Setup"

    val COMPATIBILITY = Compatibility(
        name = "File Manager Plus",
        packageName = PACKAGE_NAME,
        description = "File Manager Plus with KazeXor clean-room Organizer Mode (70/30 split sorter, pinned folder rail, single-tap multi-select, drag-and-drop move, double-tap preview, permanent top-bar Undo/Redo & silent conflict auto-rename) plus 120Hz/Keep Awake/Privacy Shield. Pure productivity features only — zero ad or IAP bypass.",
        appIconColor = 0x6366F1,
        targets = listOf(
            AppTarget(version = null, minSdk = 26),
        ),
    )
}

internal object FileManagerFeatureId {
    const val ORGANIZER_MODE_STUDIO = "fm_organizer_mode"
    const val SILENT_CONFLICT_RENAME = "fm_silent_rename"
    const val REFRESH_120HZ = "fm_refresh_120hz"
    const val KEEP_SCREEN_AWAKE = "fm_keep_awake"
    const val NIGHT_DIMMER = "fm_night_dimmer"
    const val DOUBLE_BACK_EXIT = "fm_double_back_exit"
    const val RECENTS_PRIVACY_VEIL = "fm_recents_veil"
    const val CLONE_PACKAGE = "fm_clone_package"
}
