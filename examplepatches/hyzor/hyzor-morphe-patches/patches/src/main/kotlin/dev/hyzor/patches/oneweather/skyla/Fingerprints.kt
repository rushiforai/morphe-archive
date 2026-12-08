/*
 * Copyright 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 *
 * Ported from the 1Weather patches in hxreborn/morphe-patches (GPL-3.0-only),
 * re-resolved for 13.2.0.
 */

package dev.hyzor.patches.oneweather.skyla

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import dev.hyzor.patches.oneweather.shared.Constants.SKYLA_REMOTE_CONFIG

/**
 * `SkylaRemoteConfig.isSkylaFeatureEnabled()Z`.
 *
 * The remote-config switch the assistant reads; forcing it to false hides Skyla, its
 * prompt suggestions and the Summarize buttons. The class ships unobfuscated in 13.2.0.
 */
internal object SkylaFeatureEnabledFingerprint : Fingerprint(
    definingClass = SKYLA_REMOTE_CONFIG,
    name = "isSkylaFeatureEnabled",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)
