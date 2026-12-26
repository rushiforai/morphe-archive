package dev.androidtv.patches.whatsapp.orientation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * Finds `VoipActivityV2.A0W()`, which requests the call screen orientation.
 *
 * The method computes the orientation with `LX/2Hx;->A00(I)I` and passes it to
 * `Activity.setRequestedOrientation(I)`. On a TV the large-screen check returns false, so the
 * computed value is `SCREEN_ORIENTATION_PORTRAIT` (1).
 */
object VoipActivityOrientationFingerprint : Fingerprint(
    definingClass = "Lcom/whatsapp/calling/ui/VoipActivityV2;",
    name = "A0W",
    isStatic = false,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(smali = "LX/2Hx;->A00(I)I"),
        methodCall(smali = "Landroid/app/Activity;->setRequestedOrientation(I)V"),
        string("VoipActivityV2/applyRequestedOrientation setRequestedOrientation failed"),
    ),
)
