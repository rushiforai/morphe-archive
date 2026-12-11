package com.nth.patches.niagara.fingerprints

import app.morphe.patcher.Fingerprint

/**
 * Fingerprint matching Niagara Launcher's Pro claims status container constructor (b.UxoQ34H8j2wS7703mnh).
 * Intercepts JWT-derived session claims at the root cause level.
 */
object NiagaraProClaimsConstructorFingerprint : Fingerprint(
    definingClass = "Lb/UxoQ34H8j2wS7703mnh;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Z", "Z", "Z")
)

