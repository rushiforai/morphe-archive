package app.hagiahaya.patches.jakdojade.game

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

/**
 * onCreate() of the launcher activity, which calls the onCreate() of the activity it extends first.
 * The shortcut is published after that call.
 */
internal object SplashScreenOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/citynav/jakdojade/pl/android/SplashScreenActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(
            name = "onCreate",
            parameters = listOf("Landroid/os/Bundle;"),
            returnType = "V",
            opcodes = listOf(Opcode.INVOKE_SUPER, Opcode.INVOKE_SUPER_RANGE),
        ),
    ),
)
