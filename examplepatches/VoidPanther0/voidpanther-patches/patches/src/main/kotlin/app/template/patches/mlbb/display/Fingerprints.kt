package app.template.patches.mlbb.display

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/*
 * AndroidUtile.setDisplayMode selects a supported display mode for the FPS cap
 * the game requests. The class is the game's own Unity plugin and is not
 * obfuscated, so the defining class and signature pin the method.
 */
object DisplayModeFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/AndroidUtile;",
    name = "setDisplayMode",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "F"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/view/Display;",
            name = "getSupportedModes",
            returnType = "[Landroid/view/Display\$Mode;",
        ),
    ),
)
