// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.features.ultra

import app.edbfi.extension.syncforreddit.bindings.SettingsSearch
import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.before
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.dex.Opcode
import app.reseam.patch.field
import app.reseam.patch.klass
import app.reseam.patch.methods
import app.reseam.patch.points
import app.reseam.patch.redirectTo

private const val PREFERENCE_GROUP = "androidx.preference.PreferenceGroup"

private val settingsSearch = klass("Settings search") {
    sourceFile("SearchPreferencesFragment.java")
    hasInstanceField("java.util.ArrayList")
    strings("ultra_disabled")
}

/** Whether Search lists the row with this key: with Ultra, every key but the `ultra_disabled` promotions. */
private val indexablePreference = methods("Check whether a preference belongs in Settings Search") {
    inClass(settingsSearch)
    strings("ultra_", "ultra_disabled")
    flags(AccessFlags.PRIVATE)
    params(Type.String)
    returns(Type.Boolean)
}.single()

/** Reads one settings screen into Search: each row of the screen and of its categories, whether shown or not. */
private val indexPreferences = methods("Index settings from a preference layout") {
    inClass(settingsSearch)
    params(Type.Int, "java.util.ArrayList")
    returns(Type.Void)
    calls(indexablePreference)
}.single()

private val preference = klass(PREFERENCE)

/** `Preference.getParent()`, renamed by R8. */
private val parentGroup = preference.methods("Get a preference's group") {
    flags(AccessFlags.PUBLIC)
    params()
    returns(PREFERENCE_GROUP)
}.single()

/** Leaves the retired rows, and rows hidden on their screen or in a hidden category, out of Settings Search. */
internal fun filterSettingsSearch() {
    // `Preference.isVisible()`, renamed by R8: the getter of the flag that setVisible, from the Ultra page, writes.
    val visibleFlag = setPreferenceVisible.field("A preference's visibility flag") {
        owner(PREFERENCE)
        type(Type.Boolean)
    }
    val getters = preference.methods("Read a boolean flag of a preference") {
        flags(AccessFlags.PUBLIC)
        params()
        returns(Type.Boolean)
        opcodeSequence(Opcode.IGET_BOOLEAN, Opcode.RETURN)
    }.all.filter { getter ->
        getter.method.instructions.size == 2 && getter.field { owner(PREFERENCE); type(Type.Boolean) }.ref == visibleFlag.ref
    }
    val isVisible = checkNotNull(getters.singleOrNull()) { "Expected one getter of a preference's visibility, found ${getters.size}" }

    // `if (indexable(row.getKey()))`, once for each row of the screen and once for each row of a category.
    val checks = indexPreferences.points("Check a row before indexing it") { calls(indexablePreference) }.all
    check(checks.size == 2) { "Expected two Settings Search filter calls, found ${checks.size}" }
    val keys = checks.map { site ->
        val key = site.previous { invokeVirtual { owner(PREFERENCE); params(); returns(Type.String) } }
        check(key.index == site.index - 2) { "Expected Settings Search to check a row's key right after reading it" }
        key
    }
    val getKey = keys.first().callee("Get a preference's key")
    check(keys.all { it.callee().descriptor == getKey.descriptor }) { "Expected Settings Search to read each row's key alike" }

    // Search reads each screen's layout without the screen's own code, so only the layout's visibility counts.
    keys.forEach { it.redirectTo(SettingsSearch.key) }
    SettingsSearch.rowKey.implement { returnValue(param(0).cast(PREFERENCE).call(getKey)) }
    SettingsSearch.isShown.implement {
        val row = param(0).cast(PREFERENCE)
        whenFalse(row.call(isVisible)) { returnFalse() }
        val group = row.call(parentGroup)
        whenNotNull(group) { returnValue(group.call(isVisible)) }
        returnTrue()
    }
}
