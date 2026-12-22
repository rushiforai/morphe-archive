package com.nth.patches.foxit.bypasssecurity

import app.morphe.patcher.Fingerprint

internal object FoxitSecurityCheckFingerprint : Fingerprint(
    definingClass = "Lx1/b;",
    name = "a",
    returnType = "V",
    parameters = emptyList(),
)

internal object IntuneCheckSignaturesFingerprint : Fingerprint(
    definingClass = "Lcom/microsoft/intune/mam/client/app/Signatures;",
    name = "checkSignatures",
    returnType = "Z",
)
