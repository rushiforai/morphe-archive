package app.template.patches.camscanner.misc.gms

import app.morphe.patcher.Fingerprint

// The launcher activity (MAIN/LAUNCHER in the manifest, so R8 cannot rename it);
// onCreate(Bundle) is a framework override.
internal object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/intsig/camscanner/mainmenu/mainactivity/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)
