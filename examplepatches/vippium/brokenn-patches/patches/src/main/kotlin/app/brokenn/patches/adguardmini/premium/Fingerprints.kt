package app.brokenn.patches.adguardmini.premium

import app.morphe.patcher.Fingerprint

internal object LicenceModelCtorFingerprint : Fingerprint(
    definingClass = "LB/e;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "LB/d;", "LB/b;", "Ljava/lang/String;", "Ljava/lang/String;", "LB/c;",
        "I", "I", "Z", "Z", "Ljava/lang/String;", "Ljava/util/Date;", "LB/h;", "Lz/u1;"
    )
)
