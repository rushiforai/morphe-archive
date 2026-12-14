/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-13.
 */

package app.morphe.patches.shared.misc.settings

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.util.copyXmlNode

internal fun ResourcePatchContext.copyRuntimeStatusResources() {
    for (directory in listOf("values", "values-es", "values-pt-rBR")) {
        copyXmlNode("shared/settings/runtime", "$directory/strings.xml", "resources")
    }
}
