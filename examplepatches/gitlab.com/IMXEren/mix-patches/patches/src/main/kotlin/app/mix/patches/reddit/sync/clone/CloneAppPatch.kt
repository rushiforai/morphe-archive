/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.clone

import app.mix.patches.all.misc.clone.cloneAppPatch
import app.mix.patches.all.misc.clone.setOrGetFallbackPackageName
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.string

@Suppress("unused")
val syncCloneAppPatch = patch(
    name = "Clone Sync for Reddit",
    description = "Changes the app package name to allow installing Sync alongside the original. " +
        "By default \".morphe\" is appended to the package name.",
    default = false
) {
    compatibleWith(COMPATIBILITY_SYNC)

    dependsOn(cloneAppPatch)

    execute {
        // Sync's providers and permission clash with the original app's unless renamed too.
        cloneAppPatch.options["updatePermissions"] = true
        cloneAppPatch.options["updateProviders"] = true

        val packageName = packageMetadata.packageName
        val clonePackageName = setOrGetFallbackPackageName("$packageName.morphe")
        // Sync names its own providers in code, so the clone would otherwise reach the original app's.
        val replaced = replaceStrings(
            string("content://$packageName.provider.", StringComparisonType.CONTAINS)
                to "content://$clonePackageName.provider.",
            string("$packageName.provider") to "$clonePackageName.provider",
        )
        check(replaced > 0) { "No provider authorities found" }
    }
}
