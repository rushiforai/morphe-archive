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
import app.morphe.patcher.methodCall
import app.morphe.patches.shared.misc.debugging.ExperimentFlagUtilFingerprint
import com.android.tools.smali.dexlib2.iface.Method

/**
 * Flag lookups all copy the flag into a [Long] key. Wrappers around the lookups, such as the
 * thin hot and indexed accessors, do not, so hooking the lookups covers every read once.
 */
private val flagKeyLookup = methodCall(smali = "Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;")

/**
 * Lookups take the flag after an optional leading config or index parameter (YT Music 6.20-9.50),
 * and an optional default value of the returned type after it (hot accessors have none).
 */
internal fun Method.isFlagLookup(defaultType: String): Boolean {
    val types = parameterTypes.map { it.toString() }
    val flagIndex = types.indexOf("J")
    if (flagIndex !in 0..1) return false

    val leading = types.take(flagIndex)
    if (leading.any { it != "I" && !it.startsWith("L") }) return false

    val trailing = types.drop(flagIndex + 1)

    return trailing.isEmpty() || trailing == listOf(defaultType)
}

internal object MusicBooleanFeatureFlagFingerprint : Fingerprint(
    classFingerprint = ExperimentFlagUtilFingerprint,
    returnType = "Z",
    filters = listOf(flagKeyLookup),
    custom = { method, _ -> method.isFlagLookup("Z") }
)

internal object MusicLongFeatureFlagFingerprint : Fingerprint(
    classFingerprint = ExperimentFlagUtilFingerprint,
    returnType = "J",
    filters = listOf(flagKeyLookup),
    custom = { method, _ -> method.isFlagLookup("J") }
)

internal object MusicDoubleFeatureFlagFingerprint : Fingerprint(
    classFingerprint = ExperimentFlagUtilFingerprint,
    returnType = "D",
    filters = listOf(flagKeyLookup),
    custom = { method, _ -> method.isFlagLookup("D") }
)
