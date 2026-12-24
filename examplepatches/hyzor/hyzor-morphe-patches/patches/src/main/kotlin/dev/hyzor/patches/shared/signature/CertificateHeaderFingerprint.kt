/*
 * Copyright 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 *
 * Ported from the shared signature patches in hxreborn/morphe-patches
 * (GPL-3.0-only).
 */

package dev.hyzor.patches.shared.signature

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

private const val CERTIFICATE_HASH_CALL_GAP = 2

/**
 * The request builder that sets the `X-Android-Cert` header from the app's own signing
 * certificate (Firebase Installations in atvTools; every HTTP client that reports the cert
 * uses the same literal plus an `addRequestProperty`/`setRequestProperty` call).
 */
internal object CertificateHeaderFingerprint : Fingerprint(
    filters = listOf(
        string("X-Android-Cert"),
        anyInstruction(
            methodCall(name = "addRequestProperty"),
            methodCall(name = "setRequestProperty"),
            location = MatchAfterWithin(CERTIFICATE_HASH_CALL_GAP),
        ),
    ),
)
