// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches.syncforreddit.features.ultra

import app.edbfi.behaviour.syncforreddit.app.UltraMembers
import app.edbfi.patches.shared.callOf
import app.edbfi.patches.shared.each
import app.edbfi.patches.shared.fillStandIn
import app.edbfi.patches.shared.mutable
import app.edbfi.patches.shared.registers
import app.edbfi.patches.shared.replace
import app.edbfi.patches.shared.smali
import app.edbfi.patches.syncforreddit.facade
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode

private val SETTINGS_SEARCH = facade("SettingsSearch")

/**
 * Makes Settings Search leave out retired rows, and rows hidden in their layout or in a hidden category: the key it checks
 * each row by comes from the extension. It reads each screen's layout without the screen's own code, so only the layout's
 * visibility counts.
 */
internal fun skipRowsInSearch() {
    // `if (searchable(row.getKey()))`, once for each row of the screen and once for each row of a category.
    val method = UltraMembers.INDEX_SCREEN.mutable()
    val reads = method.each(
        callOf(UltraMembers.GET_KEY),
        opcode(Opcode.MOVE_RESULT_OBJECT),
        callOf(UltraMembers.IS_SEARCHABLE),
    )
    if (reads.size != 2) throw PatchException("Expected two Settings Search key checks in ${method.name}, found ${reads.size}")
    for (read in reads) {
        method.replace(read, "invoke-static { v${method.registers(read).first()} }, ${SETTINGS_SEARCH["key"]}")
    }
    fillStandIn(SETTINGS_SEARCH.method("rowKey"), UltraMembers.GET_KEY)
    val isVisible = UltraMembers.IS_VISIBLE.smali()
    fillStandIn(
        SETTINGS_SEARCH.method("isShown"),
        locals = 1,
        """
            check-cast p0, ${UltraMembers.IS_VISIBLE.owner}
            invoke-virtual { p0 }, $isVisible
            move-result v0
            if-eqz v0, :shown
            invoke-virtual { p0 }, ${UltraMembers.GET_GROUP.smali()}
            move-result-object p0
            if-eqz p0, :shown
            invoke-virtual { p0 }, $isVisible
            move-result v0
            :shown
            return v0
        """,
    )
}
