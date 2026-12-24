package dev.hyzor.patches.chesscom.timecontrol

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import dev.hyzor.patches.chesscom.shared.Constants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** GameTime.toCompactLabel(context): "3+2", "10 min", "0:30". */
internal object CompactLabelFingerprint : Fingerprint(
    definingClass = "Lcom/chess/entities/GameTimeKt;",
    name = "toCompactLabel",
    returnType = "Ljava/lang/String;",
)

/**
 * The minutes setter: Math.max(stop, 1) followed by GameTime.copy$default(...). It lives in a
 * shared synthetic lambda in an obfuscated class, so the copy$default call is the indexed
 * filter and the custom check pins both calls.
 */
internal object MinutesSetterFingerprint : Fingerprint(
    filters = listOf(
        methodCall(definingClass = Constants.GAME_TIME, name = "copy\$default"),
    ),
    custom = { method, _ ->
        val instructions = method.implementation?.instructions
        instructions != null &&
            instructions.any {
                it.opcode == Opcode.INVOKE_STATIC && (it as? ReferenceInstruction)?.reference.let { reference ->
                    reference is MethodReference && reference.definingClass == Constants.JAVA_MATH && reference.name == "max"
                }
            } && instructions.any {
                (it as? ReferenceInstruction)?.reference.let { reference ->
                    reference is MethodReference && reference.definingClass == Constants.GAME_TIME &&
                        reference.name == "copy\$default"
                }
            }
    },
)
