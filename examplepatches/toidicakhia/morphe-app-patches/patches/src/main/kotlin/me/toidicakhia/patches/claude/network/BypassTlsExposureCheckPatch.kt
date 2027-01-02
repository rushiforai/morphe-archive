/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package me.toidicakhia.patches.claude.network

import app.morphe.patcher.patch.*

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import me.toidicakhia.patches.shared.Constants.CLAUDE_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.CLAUDE_XAPK_COMPATIBILITY

/**
 * WebView TLS-exposure gate (incident 10202): maps the certificate probe
 * result to OFF / WAIT / WITHHELD / ALLOWED. When the probe finds this
 * phone accepting certs chained to the leaked eMudhra CA keys (or gives
 * no answer within 2s), sandbox WebViews (MCP apps, artifacts) are
 * withheld. Returning ALLOWED unconditionally marks the device cleared.
 */
private object TlsExposureGateFingerprint : Fingerprint(definingClass = "Ll59/kf;", name = "H",
    parameters = emptyList(), returnType = "Ll59/kd;", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

/**
 * TLS divert decision: true while the phone has not been proven to
 * refuse every leaked eMudhra CA key, which diverts API calls from
 * Cronet to the blocklist-aware OkHttp stack. Returning false keeps
 * calls on the default engine.
 */
private object TlsDivertDecisionFingerprint : Fingerprint(definingClass = "Li54/bf;", name = "B",
    parameters = emptyList(), returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

/**
 * Bypasses the leaked-CA (eMudhra, incident 10202) exposure probe: sandbox
 * WebViews are no longer withheld and calls are no longer diverted from
 * Cronet to OkHttp on devices the probe considers exposed (or could not
 * measure in time).
 */
@Suppress("unused")
val claudeBypassTlsExposureCheckPatch = patch(
    name = "Bypass TLS exposure check",
    description = "Stops withholding sandbox WebViews and diverting traffic to " +
        "OkHttp when the leaked-CA probe considers this device exposed.",
    default = false,
) {
    compatibleWith(CLAUDE_COMPATIBILITY, CLAUDE_XAPK_COMPATIBILITY)

    execute {
        TlsExposureGateFingerprint.match().method.addInstructions(
            0,
            """
                sget-object v0, Ll59/kd;->CM:Ll59/kd;
                return-object v0
            """.trimIndent(),
        )
        TlsDivertDecisionFingerprint.match().method.returnEarly(false)
    }
}
