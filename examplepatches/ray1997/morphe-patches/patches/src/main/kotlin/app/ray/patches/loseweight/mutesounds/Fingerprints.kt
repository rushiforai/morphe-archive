package app.ray.patches.loseweight.mutesounds

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

/**
 * The method that plays the app's short SoundPool cues. In 2.4.37 it is `LTd/v.dV(I)V`. The
 * obfuscated name can change, so match the framework call instead.
 */
internal object SoundPoolPlayFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            name = "play",
            definingClass = "Landroid/media/SoundPool;",
            parameters = listOf("I", "F", "F", "I", "I", "F"),
            returnType = "I",
            opcodes = listOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE),
        ),
    ),
)
