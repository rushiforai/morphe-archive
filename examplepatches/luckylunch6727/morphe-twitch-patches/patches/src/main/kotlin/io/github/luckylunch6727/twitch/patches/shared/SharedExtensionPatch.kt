package io.github.luckylunch6727.twitch.patches.shared

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import io.github.luckylunch6727.twitch.patches.shared.Constants.FEATURES_CLASS

/**
 * Merges the extension classes into the app. Every patch of this bundle depends on it.
 */
val sharedExtensionPatch = bytecodePatch {
    extendWith("extensions/twitch.mpe")
}

/**
 * Marks a feature as patched, so the extension shows its settings and runs its code.
 * `Features.<name>()` returns false in the extension and is changed to return true here.
 */
internal fun BytecodePatchContext.enableFeature(name: String) {
    val method = mutableClassDefBy(FEATURES_CLASS).methods.firstOrNull { it.name == name }
        ?: throw PatchException("Feature flag method not found: $name")
    method.returnEarly(true)
}
