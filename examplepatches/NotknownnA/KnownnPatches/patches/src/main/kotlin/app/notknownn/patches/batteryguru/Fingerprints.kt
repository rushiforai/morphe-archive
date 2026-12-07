package app.notknownn.patches.batteryguru

import app.morphe.patcher.Fingerprint

object PremiumSetterFingerprint : Fingerprint(
    definingClass = "Lm26;",
    name = "t",
    parameters = listOf("Ljava/lang/Boolean;"),
)

object AdsGateFingerprint : Fingerprint(
    definingClass = "Lhb0;",
    name = "g",
    parameters = listOf("Ljava/lang/String;", "Z"),
)

object SubscriptionStatusFingerprint : Fingerprint(
    definingClass = "Lm26;",
    name = "q",
)

object PremiumScreenFingerprint : Fingerprint(
    definingClass = "Lmq9;",
    name = "n",
    parameters = listOf("Lv15;", "Ld76;", "Lhc3;", "Lrd3;", "I", "I"),
)

object PremiumScreenBodyFingerprint : Fingerprint(
    definingClass = "Lmq9;",
    name = "j",
    parameters = listOf(
        "Lv15;", "Ld76;", "Z", "Lfc3;", "Lhc3;",
        "Lfc3;", "Lfc3;", "Lfc3;", "Lfc3;", "Lfc3;",
        "Lvc3;", "Lrd3;", "I", "I", "I",
    ),
)

object PremiumCtorFingerprint : Fingerprint(
    definingClass = "Lm26;",
    name = "<init>",
    parameters = listOf("Lcu1;", "Lr47;", "Landroid/content/Context;"),
)

object ConsentRequestFingerprint : Fingerprint(
    definingClass = "Lgm6;",
    name = "x",
    parameters = listOf("Landroid/app/Activity;", "Lgm6;"),
)

object DiamondClickFingerprint : Fingerprint(
    definingClass = "Lj22;",
    name = "invoke",
    parameters = emptyList(),
)
