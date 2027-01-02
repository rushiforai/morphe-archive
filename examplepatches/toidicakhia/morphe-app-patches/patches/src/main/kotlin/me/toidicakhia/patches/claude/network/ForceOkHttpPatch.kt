/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package me.toidicakhia.patches.claude.network

import app.morphe.patcher.patch.*

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.AccessFlags
import me.toidicakhia.patches.shared.Constants.CLAUDE_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.CLAUDE_XAPK_COMPATIBILITY

/**
 * The delegated-property reader behind Claude's internal-settings holder.
 *
 * Every internal flag is its own `Li96/f` delegate stored in a field on
 * `Li96/g`, and reads through `B(owner)`; when the holder's provider
 * reports "not internal", the constructor default is returned instead of
 * the GrowthBook value. The delegate holds a synthetic back-reference to
 * the holder in `Li96/f;->L`, so comparing the receiver against the
 * holder field is an exact identity check.
 */
internal object InternalSettingsFlagValueFingerprint : Fingerprint(definingClass = "Li96/f;", name = "B",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

private fun forceInternalFlagSmali(delegateField: String, label: String): String =
    """
        iget-object v0, p0, Li96/f;->L:Li96/g;
        iget-object v0, v0, Li96/g;->$delegateField:Li96/f;
        if-ne p0, v0, :not_forced_$label
        sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
        return-object v0
        :not_forced_$label
    """.trimIndent()

/**
 * Builds and injects the early-return check that forces one internal flag
 * to true.
 *
 * [delegateField] is the holder field owning that flag's delegate
 * (`N` forceOkHttp, `Q` internalSettingsBubbleEnabled, etc.).
 */
internal fun forceInternalFlag(delegateField: String, label: String) {
    InternalSettingsFlagValueFingerprint.match().method.addInstructions(0, forceInternalFlagSmali(delegateField, label))
}

/**
 * Claude uses Cronet (Play Services) by default and only falls back to
 * OkHttp when the internal GrowthBook flag `internal_force_okhttp` is on
 * ("Cronet initialization skipped: forceOkHttp is enabled"). Forcing the
 * flag makes all traffic go through OkHttp, which honours the network
 * security config patched by "Trust user certificates".
 */
@Suppress("unused")
val claudeForceOkHttpPatch = patch(
    name = "Force OkHttp engine",
    description = "Skips the Cronet engine and uses OkHttp for all traffic, so user " +
            "certificates from the network security config are honoured. Trade-off: " +
            "no QUIC/Cronet benefits on connections that used it.",
    default = false
) {
    compatibleWith(CLAUDE_COMPATIBILITY, CLAUDE_XAPK_COMPATIBILITY)

    execute {
        forceInternalFlag(delegateField = "N", label = "okhttp")
    }
}
