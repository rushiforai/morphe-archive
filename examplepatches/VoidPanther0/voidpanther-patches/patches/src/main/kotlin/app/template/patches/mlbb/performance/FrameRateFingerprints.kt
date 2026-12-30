package app.template.patches.mlbb.performance

import app.morphe.patcher.Fingerprint

object MobaGameUnityActivitySetFrameRateFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/MobaGameUnityActivity;",
    name = "setFrameRate",
    returnType = "V",
    parameters = listOf("F"),
)
