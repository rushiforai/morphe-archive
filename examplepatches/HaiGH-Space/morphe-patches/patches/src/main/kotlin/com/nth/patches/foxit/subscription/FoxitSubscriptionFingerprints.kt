package com.nth.patches.foxit.subscription

import app.morphe.patcher.Fingerprint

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
