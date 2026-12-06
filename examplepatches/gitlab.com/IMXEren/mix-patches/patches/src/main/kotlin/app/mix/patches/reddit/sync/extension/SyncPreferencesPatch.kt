/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.extension

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

private const val PREFERENCES_CLASS = "Lapp/mix/extension/syncforreddit/settings/SyncPreferences;"

private object PreferenceNameFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    custom = { _, classDef -> classDef.sourceFile == "PreferencesHelper.java" },
)

internal val syncPreferencesPatch = patch {
    dependsOn(sharedExtensionPatch)
    execute {
        val nameMethod = PreferenceNameFingerprint.method
        mutableClassDefBy(PREFERENCES_CLASS).methods.single {
            it.name == "preferenceName" && it.parameterTypes.isEmpty()
        }.addInstructions(
            0,
            """
            invoke-static {}, ${nameMethod.definingClass}->${nameMethod.name}()Ljava/lang/String;
            move-result-object t0
            return-object t0
            """,
        )
    }
}
