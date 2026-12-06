/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.shared

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.settings.FRAGMENT
import app.mix.patches.reddit.sync.settings.define
import app.mix.patches.reddit.sync.settings.references

import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags

private const val FRAGMENTS = "Lapp/mix/extension/syncforreddit/Fragments;"
private const val FRAGMENT_ACTIVITY = "Landroidx/fragment/app/FragmentActivity;"

/** Lets extension code reach the activity showing one of Sync's screens. */
internal val fragmentActivityPatch = patch {
    dependsOn(sharedExtensionPatch)

    execute {
        // The getter, not the one that throws when detached and calls it.
        val activity = classDefBy(FRAGMENT).methods.single {
            it.parameterTypes.isEmpty() && it.returnType == FRAGMENT_ACTIVITY &&
                it.references().none { ref -> ref.definingClass == FRAGMENT && ref.returnType == FRAGMENT_ACTIVITY }
        }
        mutableClassDefBy(FRAGMENTS).define("activity", listOf("Ljava/lang/Object;"), "Landroid/app/Activity;", """
            check-cast p0, $FRAGMENT
            invoke-virtual {p0}, $FRAGMENT->${activity.name}()$FRAGMENT_ACTIVITY
            move-result-object p0
            return-object p0
        """.trimIndent(), AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)
    }
}
