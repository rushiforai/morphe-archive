// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.features.ultra

import app.edbfi.behaviour.syncforreddit.app.UltraMembers
import app.edbfi.extension.syncforreddit.bindings.SettingsSearch
import app.edbfi.patches.shared.target
import app.reseam.patch.after
import app.reseam.patch.before
import app.reseam.patch.points
import app.reseam.patch.redirectTo

/** Leaves the retired rows, and rows hidden on their screen or in a hidden category, out of Settings Search. */
internal fun filterSettingsSearch() {
    // `if (indexable(row.getKey()))`, once for each row of the screen and once for each row of a category.
    val checks = UltraMembers.INDEX_SCREEN.target().points("Check a row before indexing it") { calls(UltraMembers.IS_SEARCHABLE.target()) }.all
    check(checks.size == 2) { "Expected two Settings Search filter calls, found ${checks.size}" }
    val getKey = UltraMembers.GET_KEY.target()
    val keys = checks.map { site ->
        val key = site.previous { calls(getKey) }
        check(key.index == site.index - 2) { "Expected Settings Search to check a row's key right after reading it" }
        key
    }
    // Search reads each screen's layout without the screen's own code, so only the layout's visibility counts.
    keys.forEach { it.redirectTo(SettingsSearch.key) }
    SettingsSearch.rowKey.implement { returnValue(param(0).cast(getKey.owner).call(getKey)) }
    val isVisible = UltraMembers.IS_VISIBLE.target()
    SettingsSearch.isShown.implement {
        val row = param(0).cast(isVisible.owner)
        whenFalse(row.call(isVisible)) { returnFalse() }
        val group = row.call(UltraMembers.GET_GROUP.target())
        whenNotNull(group) { returnValue(group.call(isVisible)) }
        returnTrue()
    }
}
