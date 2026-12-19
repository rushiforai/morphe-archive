/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package me.toidicakhia.patches.claude.network

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import me.toidicakhia.patches.shared.Constants.CLAUDE_COMPATIBILITY

/**
 * The delegated-property reader behind Claude's internal-settings holder.
 * Every internal flag is read through `B(owner, property)`; when the
 * holder's provider reports "not internal", the constructor default is
 * returned instead of the GrowthBook value. Patches that force one of
 * these flags match on the property-ref identity in `i84.h.V` instead of
 * reading the flag value from the server.
 */
internal object InternalSettingsFlagValueFingerprint : Fingerprint(
    definingClass = "Li84/g;",
    name = "B",
    parameters = listOf(
        "Ljava/lang/Object;",
        "Lq11/h;",
    ),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * Builds the early-return check that forces one internal flag to true.
 * The `V` array order is fixed by the holder constructor:
 * 0 verboseHttpLogging, 1 overrideCountryCode, 2 slowNetworkSimulationEnabled,
 * 3 uploadFailureRate, 4 requestFailureRate, 5 requestLatencyMs,
 * 6 forceOkHttp, 7 jankOverlayEnabled, 8 internalSettingsBubbleEnabled, …
 * Callers pass the very same array entries as the property argument
 * (e.g. `i59.g.V[6]`), so an identity comparison is exact.
 */
internal fun forceInternalFlagSmali(propertyIndex: Int, label: String): String =
    """
        sget-object v0, Li84/h;->V:[Lq11/h;
        const/16 v1, 0x${propertyIndex.toString(16)}
        aget-object v0, v0, v1
        if-ne v0, p2, :not_forced_$label
        sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
        return-object v0
        :not_forced_$label
    """.trimIndent()

/**
 * Claude uses Cronet (Play Services) by default and only falls back to
 * OkHttp when the internal GrowthBook flag `internal_force_okhttp` is on
 * ("Cronet initialization skipped: forceOkHttp is enabled"). Forcing the
 * flag makes all traffic go through OkHttp, which honours the network
 * security config patched by "Trust user certificates".
 */
@Suppress("unused")
val claudeForceOkHttpPatch = bytecodePatch(
    name = "Force OkHttp engine",
    description = "Skips the Cronet engine and uses OkHttp for all traffic, so user " +
            "certificates from the network security config are honoured. Trade-off: " +
            "no QUIC/Cronet benefits on connections that used it.",
    default = false
) {
    compatibleWith(CLAUDE_COMPATIBILITY)

    execute {
        InternalSettingsFlagValueFingerprint.match().method.addInstructions(
            0,
            forceInternalFlagSmali(6, "okhttp")
        )
    }
}
