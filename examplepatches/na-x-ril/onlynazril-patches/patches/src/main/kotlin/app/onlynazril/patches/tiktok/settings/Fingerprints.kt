package app.onlynazril.patches.tiktok.settings

import app.morphe.patcher.Fingerprint

/**
 * The activity the Tweaks screen is hosted in. Both anchors name it exactly, so the patcher's class
 * map answers without walking the bundle; the method names and signatures are the framework's own.
 */
private const val AD_PERSONALIZATION_ACTIVITY =
    "Lcom/bytedance/ies/ugc/aweme/commercialize/compliance/personalization/AdPersonalizationActivity;"

internal val AdPersonalizationActivityOnCreateFingerprint = Fingerprint(
    definingClass = AD_PERSONALIZATION_ACTIVITY,
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

internal val AdPersonalizationActivityOnBackPressedFingerprint = Fingerprint(
    definingClass = AD_PERSONALIZATION_ACTIVITY,
    name = "onBackPressed",
    parameters = emptyList(),
    returnType = "V",
)
