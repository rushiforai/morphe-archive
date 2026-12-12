package semicoloncolonel.mobilestream.patches.shared.misc

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Shared by the "Respect rotation lock" patches. Video players ask for sensor
// orientations (SCREEN_ORIENTATION_SENSOR_LANDSCAPE and the like), which
// follow the phone's position even when auto-rotate is off. Every
// Activity.setRequestedOrientation and Activity.getRequestedOrientation call
// in the app is routed through the RotationLock extension, which swaps each
// sensor orientation for the matching user orientation and reports the
// original request back to the app. User orientations turn the screen only
// when auto-rotate is on.

private const val EXTENSION_PACKAGE = "Lsemicoloncolonel/mobilestream/extension/"
private const val ROTATION_LOCK = "Lsemicoloncolonel/mobilestream/extension/shared/misc/RotationLock;"

/** The Activity method each call goes to, and the helper that replaces it. */
internal enum class OrientationCall(val parameters: List<String>, val returnType: String, val helper: String) {
    SET(listOf("I"), "V", "$ROTATION_LOCK->setRequestedOrientation(Landroid/app/Activity;I)V"),
    GET(emptyList(), "I", "$ROTATION_LOCK->getRequestedOrientation(Landroid/app/Activity;)I"),
}

private const val ACTIVITY = "Landroid/app/Activity;"

private fun BytecodePatchContext.isActivitySubclass(type: String): Boolean {
    var current: String? = type
    repeat(32) {
        if (current == ACTIVITY) return true
        current = classDefByOrNull(current ?: return false)?.superclass ?: return false
    }
    return false
}

private fun BytecodePatchContext.orientationCall(instruction: Instruction, includeSubclasses: Boolean): OrientationCall? {
    if (instruction.opcode != Opcode.INVOKE_VIRTUAL && instruction.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return null
    val reference = (instruction as ReferenceInstruction).reference as? MethodReference ?: return null
    if (reference.definingClass != ACTIVITY &&
        !(includeSubclasses && isActivitySubclass(reference.definingClass))
    ) {
        return null
    }
    val call = when (reference.name) {
        "setRequestedOrientation" -> OrientationCall.SET
        "getRequestedOrientation" -> OrientationCall.GET
        else -> return null
    }
    return call.takeIf {
        reference.returnType == it.returnType && reference.parameterTypes.map { type -> type.toString() } == it.parameters
    }
}

/**
 * Routes every Activity.set/getRequestedOrientation call outside the extension through
 * RotationLock and returns how many calls of each kind were replaced. The helper takes the
 * activity as its first parameter, so the registers stay. Throws if a kind in [required] has
 * no calls. With [includeSubclasses], calls that name an Activity subclass (an app calling
 * setRequestedOrientation on its own activity type) are routed too. [helperClass] names
 * another extension class with the same two static methods (FixedRotationLock).
 */
internal fun BytecodePatchContext.routeOrientationCalls(
    required: Set<OrientationCall> = setOf(OrientationCall.SET),
    includeSubclasses: Boolean = false,
    helperClass: String = ROTATION_LOCK,
): Map<OrientationCall, Int> {
    // Collect first, mutate after: mutableClassDefBy swaps the class map
    // entry, which must not happen mid-iteration.
    val targets = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith(EXTENSION_PACKAGE)) return@classDefForEach
        if (classDef.methods.any { method ->
                method.implementation?.instructions?.any { orientationCall(it, includeSubclasses) != null } == true
            }
        ) {
            targets += classDef.type
        }
    }

    val replaced = mutableMapOf<OrientationCall, Int>()
    targets.forEach { type ->
        mutableClassDefBy(type).methods.forEach { method ->
            // Snapshot: replaceInstruction mutates the live list.
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            instructions.forEachIndexed { index, instruction ->
                val call = orientationCall(instruction, includeSubclasses) ?: return@forEachIndexed
                val helper = call.helper.replace(ROTATION_LOCK, helperClass)
                val smali = when (instruction) {
                    is FiveRegisterInstruction -> {
                        val registers = listOf(
                            instruction.registerC, instruction.registerD,
                        ).take(instruction.registerCount)
                        "invoke-static {${registers.joinToString { "v$it" }}}, $helper"
                    }
                    is RegisterRangeInstruction ->
                        "invoke-static/range { v${instruction.startRegister} .. " +
                            "v${instruction.startRegister + instruction.registerCount - 1} }, $helper"
                    else -> throw PatchException("Unexpected ${call.name} orientation call in $type")
                }
                method.replaceInstruction(index, smali)
                replaced.merge(call, 1, Int::plus)
            }
        }
    }
    required.forEach { call ->
        if (replaced[call] == null) throw PatchException("No ${call.name} orientation calls found")
    }
    return replaced
}
