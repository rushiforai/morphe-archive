package com.blackdex.crunchyroll.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.removeClasses

object Constants {
    const val LG_HELPERS_PATH = "extensions/lg_helpers_dec20.mpe"
    const val COMPOSE_EXTRAS_PATH = "extensions/compose_extras.mpe"

    const val HELPER_MAIN = "Lcom/crunchyroll/player/presentation/controls/LiquidGlassHelper;"

    const val CATEGORY_PLAYER = "Video Player"
    const val CATEGORY_UI = "Liquid Glass UI"
    const val CATEGORY_NAV = "Navigation"
    const val CATEGORY_BROWSE = "Browse & Discovery"

    val COMPATIBILITY_CRUNCHYROLL = Compatibility(
        name = "Crunchyroll",
        packageName = "com.crunchyroll.crunchyroid",
        description = "Crunchyroll Android app with full Liquid Glass UI redesign and custom player features.",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xF47521,
        targets = listOf(
            AppTarget(
                version = "3.132.1",
                description = "Exact verified target for all Dec 20 Liquid Glass hooks, Compose redesigns, gestures, Downloads tab, and fixes."
            )
        )
    )
}

/**
 * Creates a hidden pre-dependency patch that removes target classes from the
 * input APK BEFORE Morphe's `mergeExtension` runs on the dependent patch.
 *
 * This guarantees Morphe calls `patchClasses.addClass(newClassDef)` directly
 * instead of `ClassMerger.merge` (avoiding stale Dec 16 method bodies / inner
 * classes and avoiding any `MutableClass` lazy-view desync!).
 */
internal fun removeBeforeExtend(vararg classTypes: String): Patch = patch {
    execute {
        removeClasses(classTypes.toList())
    }
}
