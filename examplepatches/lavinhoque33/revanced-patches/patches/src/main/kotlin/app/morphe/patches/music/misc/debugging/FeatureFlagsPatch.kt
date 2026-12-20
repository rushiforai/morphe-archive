/*
 * Copyright 2026 Morphe.
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * https://github.com/MorpheApp/morphe-patches/pull/2638
 * https://github.com/MorpheApp/morphe-patches/pull/4416
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.morphe.patches.music.misc.debugging

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.misc.debugging.DOUBLE_HOOK
import app.morphe.patches.shared.misc.debugging.LONG_HOOK
import app.morphe.patches.shared.misc.debugging.hasDefaultValueParameter
import app.morphe.patches.shared.misc.debugging.hookBootstrapFeatureFlags
import app.morphe.patches.shared.misc.debugging.overrideBooleanFeatureValue
import app.morphe.patches.shared.misc.debugging.overrideWideFeatureValue
import app.morphe.util.Utils.printInfo
import app.morphe.util.Utils.printWarn

/**
 * Hooks every lookup that [fingerprint] matches.
 * Each lookup is resolved before it is changed, so a missing one is harmless.
 *
 * @return If at least one lookup was hooked.
 */
context(_: BytecodePatchContext)
private fun hookLookups(name: String, fingerprint: Fingerprint, hook: (MutableMethod) -> Unit): Boolean {
    val methods = try {
        fingerprint.matchAllOrNull().orEmpty().map { it.method }
    } catch (exception: Exception) {
        printWarn("Feature flags: skipping $name: ${exception.message}")
        return false
    }
    if (methods.isEmpty()) {
        printWarn("Feature flags: skipping $name: no accessor found")
        return false
    }

    methods.forEach { method ->
        hook(method)
        printInfo("Feature flags: $name -> $method")
    }

    return true
}

/**
 * YT Music has no string flag accessor that is worth hooking.
 *
 * @return If the boolean flags, which the manager lists, were hooked.
 */
context(_: BytecodePatchContext)
internal fun hookMusicFeatureFlags(): Boolean {
    val booleanHooked = hookLookups("boolean", MusicBooleanFeatureFlagFingerprint) {
        overrideBooleanFeatureValue(it)
    }

    hookLookups("double", MusicDoubleFeatureFlagFingerprint) {
        overrideWideFeatureValue(it, DOUBLE_HOOK, it.hasDefaultValueParameter())
    }
    hookLookups("long", MusicLongFeatureFlagFingerprint) {
        overrideWideFeatureValue(it, LONG_HOOK, it.hasDefaultValueParameter())
    }

    hookBootstrapFeatureFlags()

    return booleanHooked
}
