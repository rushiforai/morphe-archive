/*
 * Copyright 2026 Morphe.
 * Copyright (C) 2026 lavinhoque33
 * Modified by lavinhoque33, 2026-11-14.
 * Modified by lavin33, 2026-12-04
 * https://github.com/MorpheApp/morphe-patches/pull/2638
 * https://github.com/MorpheApp/morphe-patches/pull/4416
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.morphe.patches.youtube.misc.debugging

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.shared.misc.debugging.DOUBLE_HOOK
import app.morphe.patches.shared.misc.debugging.LONG_HOOK
import app.morphe.patches.shared.misc.debugging.hookBootstrapFeatureFlags
import app.morphe.patches.shared.misc.debugging.hookFlag
import app.morphe.patches.shared.misc.debugging.overrideBooleanFeatureValue
import app.morphe.patches.shared.misc.debugging.overrideStringFeatureValue
import app.morphe.patches.shared.misc.debugging.overrideWideFeatureValue
import app.morphe.patches.youtube.utils.playservice.is_21_35_or_greater
import app.morphe.patches.youtube.utils.playservice.is_21_41_or_greater

context(_: BytecodePatchContext)
internal fun hookFeatureFlags(): Boolean {
    val booleanHooked = hookFlag("boolean", ExperimentalBooleanFeatureFlagFingerprint) {
        overrideBooleanFeatureValue(it)
    }
    if (is_21_41_or_greater) {
        hookFlag("indexed boolean", ExperimentalIndexedBooleanFeatureFlagFingerprint) {
            overrideBooleanFeatureValue(it)
        }
    }

    hookFlag("double", ExperimentalDoubleFeatureFlagFingerprint) { overrideWideFeatureValue(it, DOUBLE_HOOK) }
    hookFlag("long", ExperimentalLongFeatureFlagFingerprint) { overrideWideFeatureValue(it, LONG_HOOK) }
    hookFlag("string", ExperimentalStringFeatureFlagFingerprint) { overrideStringFeatureValue(it) }

    if (is_21_35_or_greater) {
        hookFlag("hot boolean", ExperimentalHotBooleanFeatureFlagFingerprint) { overrideBooleanFeatureValue(it) }
        hookFlag("hot double", ExperimentalHotDoubleFeatureFlagFingerprint) {
            overrideWideFeatureValue(it, DOUBLE_HOOK, hasDefaultParameter = false)
        }
        hookFlag("hot long", ExperimentalHotLongFeatureFlagFingerprint) {
            overrideWideFeatureValue(it, LONG_HOOK, hasDefaultParameter = false)
        }
        hookFlag("hot string", ExperimentalHotStringFeatureFlagFingerprint) {
            overrideStringFeatureValue(it, hasDefaultParameter = false)
        }
    }

    hookBootstrapFeatureFlags()

    return booleanHooked
}
