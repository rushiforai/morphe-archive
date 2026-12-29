package app.morphe.patches.tiktok.interaction.gesture

import app.morphe.patches.tiktok.shared.discovery.TikTokFingerprint as Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EVENT = "Landroid/view/MotionEvent;"

internal data class GestureTargets(
    val owner: String,
    val doubleTapField: String,
    val doubleTapCall: String,
    val playbackField: String,
    val playbackCall: String,
    val playbackAction: Int,
)

private fun ClassDef.callback(name: String, result: String): Method? = methods.singleOrNull {
    it.name == name && it.returnType == result && it.parameterTypes == listOf(EVENT) &&
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null
}

private fun Method.interfaceCalls() = implementation!!.instructions.mapNotNull { insn ->
    if (insn.opcode == Opcode.INVOKE_INTERFACE || insn.opcode == Opcode.INVOKE_INTERFACE_RANGE) {
        insn.getReference<MethodReference>()
    } else null
}

private fun Method.receiverFields() = implementation!!.instructions.mapNotNull { insn ->
    if (insn.opcode == Opcode.IGET_OBJECT) {
        insn.getReference<FieldReference>()?.takeIf { it.definingClass == definingClass }
    } else null
}

internal fun ClassDef.gestureTargets(): GestureTargets? {
    val single = callback("onSingleTapConfirmed", "Z") ?: return null
    val double = callback("onDoubleTap", "Z") ?: return null
    callback("onLongPress", "V") ?: return null
    val click = double.interfaceCalls().filter {
        it.name == "handleDoubleClick" && it.parameterTypes == listOf(EVENT) && it.returnType == "V"
    }.distinct().singleOrNull() ?: return null
    val clickField = double.receiverFields().filter { it.type == click.definingClass }
        .distinct().singleOrNull() ?: return null
    val readers = single.receiverFields().distinct()
    val player = single.interfaceCalls().filter { ref ->
        ref.parameterTypes == listOf("I") && ref.returnType == "V" &&
            readers.any { it.type == ref.definingClass }
    }.distinct().singleOrNull() ?: return null
    val playerField = readers.singleOrNull { it.type == player.definingClass } ?: return null
    // The single-tap handler passes its native play/pause action as a literal immediately
    // before the call. Reuse that literal instead of assuming action 3 across releases.
    val body = single.implementation!!.instructions.toList()
    val callIndex = body.indices.singleOrNull {
        body[it].opcode == Opcode.INVOKE_INTERFACE && body[it].getReference<MethodReference>() == player
    } ?: return null
    val call = body[callIndex] as FiveRegisterInstruction
    val constant = body.getOrNull(callIndex - 1) ?: return null
    if (constant.opcode !in setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST) ||
        (constant as OneRegisterInstruction).registerA != call.registerD
    ) return null
    return GestureTargets(
        type,
        "$type->${clickField.name}:${clickField.type}",
        "${click.definingClass}->${click.name}($EVENT)V",
        "$type->${playerField.name}:${playerField.type}",
        "${player.definingClass}->${player.name}(I)V",
        (constant as NarrowLiteralInstruction).narrowLiteral,
    )
}

/**
 * The listener and its delegates are minified independently. Resolve the fields and calls
 * together on one concrete class before editing any method, and refuse ambiguous layouts.
 */
internal fun BytecodePatchContext.resolveGestureTargets(): GestureTargets {
    val candidates = mutableListOf<GestureTargets>()
    classDefForEach { owner ->
        owner.gestureTargets()?.let { candidates.add(it) }
    }
    val targets = candidates.singleOrNull() ?: throw PatchException(
        "Gesture remapper: expected one portrait gesture listener, found ${candidates.map { it.owner }}",
    )
    app.morphe.patches.tiktok.shared.discovery.blueItInfo("[BlueITGestureDiscovery] $targets")
    return targets
}

internal object PortraitSingleTapFingerprint : Fingerprint(
    custom = { _, owner -> owner.gestureTargets() != null },
    name = "onSingleTapConfirmed",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
)

internal object PortraitDoubleTapFingerprint : Fingerprint(
    custom = { _, owner -> owner.gestureTargets() != null },
    name = "onDoubleTap",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
)

internal object PortraitLongPressFingerprint : Fingerprint(
    custom = { _, owner -> owner.gestureTargets() != null },
    name = "onLongPress",
    returnType = "V",
    parameters = listOf("Landroid/view/MotionEvent;"),
)
