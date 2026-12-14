package app.template.patches.mp3tagger.misc.signature

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_MP3TAGGER
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val AUTH = "Lhelpers/Auth;"
private const val IS_ORIGINAL = "isOriginal"
private const val CONTEXT = "Landroid/content/Context;"

// helpers.Auth.isOriginal(Context) is native, so the shared "Spoof signature" patch (which rewrites
// PackageManager.getPackageInfo call sites) cannot make it answer true. The app calls it from
// exactly one place, the startup coroutine's state machine; replacing that call with a true result
// clears the "not an original version" dialog without touching the native library or its load.
@Suppress("unused")
val disableSignatureCheckPatch = bytecodePatch(
    name = "Disable signature check",
    description = "Stops the \"not an original version\" launch block.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MP3TAGGER)

    execute {
        val auth = classDefBy(AUTH)
        val nativeCheck = auth.methods.singleOrNull {
            it.name == IS_ORIGINAL && it.returnType == "Z" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(CONTEXT)
        } ?: throw PatchException("$AUTH has no $IS_ORIGINAL($CONTEXT)Z")
        if (!AccessFlags.NATIVE.isSet(nativeCheck.accessFlags)) {
            throw PatchException(
                "$AUTH->$IS_ORIGINAL is no longer native; use the shared Spoof signature patch instead",
            )
        }

        // Collect first: mutable classes cannot be mutated while they are being iterated.
        val calls = mutableListOf<Pair<String, Method>>()
        classDefForEach { classDef ->
            for (method in classDef.methods) {
                val implementation = method.implementation ?: continue
                if (implementation.instructions.any { it.isOriginalityCall() }) {
                    calls += classDef.type to method
                }
            }
        }
        if (calls.size != 1) {
            throw PatchException(
                "expected exactly one $AUTH->$IS_ORIGINAL call, found ${calls.size}" +
                    calls.joinToString("") { " ${it.first}->${it.second.name}" },
            )
        }

        val (owner, stockMethod) = calls.single()
        val method = mutableClassDefBy(owner).methods.singleOrNull {
            it.name == stockMethod.name && it.returnType == stockMethod.returnType &&
                it.parameterTypes.map(CharSequence::toString) ==
                stockMethod.parameterTypes.map(CharSequence::toString)
        } ?: throw PatchException("$owner->${stockMethod.name} disappeared")

        val instructions = method.implementation?.instructions?.toList()
            ?: throw PatchException("$owner->${method.name} has no code")
        val callSites = instructions.withIndex().filter { (_, instruction) -> instruction.isOriginalityCall() }
        if (callSites.size != 1) {
            throw PatchException("$owner->${method.name} has ${callSites.size} $IS_ORIGINAL calls, expected one")
        }
        val at = callSites.single().index
        val next = instructions.getOrNull(at + 1)
        if (next?.opcode != Opcode.MOVE_RESULT) {
            throw PatchException("$owner->${method.name}: the $IS_ORIGINAL call is not followed by move-result")
        }
        val result = (next as OneRegisterInstruction).registerA
        if (result > 255) {
            throw PatchException("$owner->${method.name}: result register v$result is too high")
        }
        method.replaceInstruction(at, if (result < 16) "const/4 v$result, 0x1" else "const/16 v$result, 0x1")
        method.replaceInstruction(at + 1, "nop")
    }
}

private fun Instruction.isOriginalityCall(): Boolean {
    val call = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return (opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE) &&
        call.definingClass == AUTH && call.name == IS_ORIGINAL && call.returnType == "Z" &&
        call.parameterTypes.map(CharSequence::toString) == listOf(CONTEXT)
}
