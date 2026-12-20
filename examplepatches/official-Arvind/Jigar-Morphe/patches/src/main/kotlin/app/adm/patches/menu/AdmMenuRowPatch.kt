/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.adm.patches.menu

import app.jigar.patches.universal.addOptionsMenuRow
import app.jigar.patches.universal.menuPatch
import app.morphe.patcher.patch.bytecodePatch

/**
 * A "Jigar Morphe" row in ADM's own menu. `com.dv.get.Main` is the launcher activity, declared in the manifest, and
 * builds its toolbar menu through the framework's `onCreateOptionsMenu`, so the row is added there and its tap is
 * answered in `onOptionsItemSelected`. Neither name can be changed by the obfuscator.
 */
internal val admMenuRowPatch = bytecodePatch {
    dependsOn(menuPatch)

    execute {
        addOptionsMenuRow("Lcom/dv/get/Main;", "ADM")
    }
}
