package app.aapam.patches.coloringlearn.shared

import app.morphe.patcher.Fingerprint

// CoronaRuntime.onWillLoadMain()V — invoked right before main.lua is loaded
internal object CoronaRuntimeWillLoadMainFingerprint : Fingerprint(
    definingClass = "Lcom/ansca/corona/CoronaRuntime;",
    name = "onWillLoadMain",
    returnType = "V",
    parameters = emptyList(),
)
