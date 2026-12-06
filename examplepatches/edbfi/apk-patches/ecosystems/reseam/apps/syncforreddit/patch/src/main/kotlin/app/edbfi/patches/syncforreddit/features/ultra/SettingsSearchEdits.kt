// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.syncforreddit.features.ultra

import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.before
import app.reseam.patch.dex.AccessFlags
import app.reseam.patch.dex.Opcode
import app.reseam.patch.field
import app.reseam.patch.klass
import app.reseam.patch.methods
import app.reseam.patch.points

private const val PREFERENCE_GROUP = "androidx.preference.PreferenceGroup"
private const val STRING_UTILS = "org.apache.commons.lang3.StringUtils"

/**
 * Rows of the cloud backup, Restore comment and purchase that Search lists once Ultra is on, though no screen shows
 * them: the cloud shortcut, the Manage card, the signup card and Restore removed comments. Morphe lists the same keys
 * in its extension's `SettingsSearch.java`: change both.
 */
private val retiredRows = listOf("ultra_cloud", "ultra_manage_preference", "ultra_signup_preference", "ultra_removed")
private const val CLOUD_BACKUP_ROWS = "ultra_backup_"

private val settingsSearch = klass("Settings search") {
    sourceFile("SearchPreferencesFragment.java")
    hasInstanceField("java.util.ArrayList")
    strings("ultra_disabled")
}

/** Whether Search lists the row with this key: with Ultra, every key but the `ultra_disabled` promotions. */
internal val indexablePreference = methods("Check whether a preference belongs in Settings Search") {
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
internal fun resolveSettingsSearchEdits(): () -> Unit {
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
    parentGroup.method

    // `if (indexable(row.getKey()))`, once for each row of the screen and once for each row of a category.
    val checks = indexPreferences.points("Check a row before indexing it") { calls(indexablePreference) }.all
    check(checks.size == 2) { "Expected two Settings Search filter calls, found ${checks.size}" }
    val rows = checks.map { site ->
        site.previous {
            invokeVirtual {
                owner(PREFERENCE)
                params()
                returns(Type.String)
            }
        }.captureArgumentAs("row", 0).next {
            calls(indexablePreference)
            then { opcode(Opcode.MOVE_RESULT) }
        }.captureAs("indexable", Type.Boolean)
    }
    rows.forEach { it.index }
    val startsWith = indexablePreference.points("Compare a key's prefix") {
        invokeStatic {
            owner(STRING_UTILS)
            name("startsWith")
            params("java.lang.CharSequence", "java.lang.CharSequence")
            returns(Type.Boolean)
        }
    }.all.map { it.callee() }.distinctBy { it.descriptor }.single()

    return {
        indexablePreference.before {
            for (key in retiredRows) {
                whenTrue(string(key).callVirtual("java.lang.String", "equals", "(Ljava/lang/Object;)Z", param(0))) {
                    returnFalse()
                }
            }
            whenTrue(call(startsWith, param(0), string(CLOUD_BACKUP_ROWS))) { returnFalse() }
        }
        // Search reads each screen's layout without the screen's own code, so only the layout's visibility counts.
        rows.forEach { row ->
            row.after {
                val indexable = capture("indexable")
                whenTrue(indexable) {
                    val shown = capture("row")
                    whenFalse(shown.call(isVisible)) { indexable.assign(bool(false)) }
                    val group = shown.call(parentGroup)
                    whenNotNull(group) {
                        whenFalse(group.call(isVisible)) { indexable.assign(bool(false)) }
                    }
                }
            }
        }
    }
}
