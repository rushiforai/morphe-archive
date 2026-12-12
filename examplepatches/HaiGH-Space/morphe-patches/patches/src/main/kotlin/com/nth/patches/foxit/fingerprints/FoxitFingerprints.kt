package com.nth.patches.foxit.fingerprints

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

internal object AppFoxitAccountIsSubscribedFingerprint : Fingerprint(
    definingClass = "Lcom/fx/module/account/AppFoxitAccount;",
    name = "f2",
    returnType = "Z",
    parameters = emptyList(),
)

internal object AppFoxitAccountIsFreeFingerprint : Fingerprint(
    definingClass = "Lcom/fx/module/account/AppFoxitAccount;",
    name = "q2",
    returnType = "Z",
    parameters = emptyList(),
)

internal object AppFoxitAccountIsProFingerprint : Fingerprint(
    definingClass = "Lcom/fx/module/account/AppFoxitAccount;",
    name = "s2",
    returnType = "Z",
    parameters = emptyList(),
)

internal object UserInfoTagFingerprint : Fingerprint(
    definingClass = "Ly1/a;",
    name = "u",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

