package app.template.patches.fishingpoints.misc.gms

import app.morphe.patcher.Fingerprint

// The launch activity (MAIN/LAUNCHER in the manifest). The class name is kept by R8 because the
// manifest declares it; onCreate(Bundle) is a framework override.
internal object WelcomeActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/gregacucnik/fishingpoints/onboarding/WelcomeActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)
