package app.template.patches.yousee.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_YOUSEE
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PATCH = "Turn off next episode autoplay"

/**
 * Where the reducer of the banner's [state] class handles "the video ended": `state.copy(auto = !cancelled, cancelled = cancelled)`.
 * That is the xor that makes `auto` out of `cancelled`, followed by the copy call it is the first value of.
 */
internal fun Method.endOfVideoIndex(state: String): Int? {
    val code = implementation?.instructions?.toList() ?: return null
    fun Instruction.isCopy() = opcode == Opcode.INVOKE_STATIC_RANGE &&
        ((this as ReferenceInstruction).reference as MethodReference).let { it.definingClass == state && it.returnType == state }
    return code.indices.filter { code[it].opcode == Opcode.XOR_INT_LIT8 && (code[it] as NarrowLiteralInstruction).narrowLiteral == 1 }
        .singleOrNull { xor ->
            val copy = (xor until code.size).firstOrNull { code[it].isCopy() } ?: return@singleOrNull false
            (xor until copy).none { code[it].opcode.name.let { op -> op.startsWith("if-") || op.startsWith("goto") || op.startsWith("return") } } &&
                (code[copy] as RegisterRangeInstruction).startRegister + 1 == (code[xor] as OneRegisterInstruction).registerA
        }
}

/**
 * At the end of an episode the banner's state becomes `auto` (the next episode starts by itself), or `cancelled` when
 * there is none or the banner was dismissed (the player closes). `auto` is now always false there: the banner stays on the
 * last picture and its button still starts the next episode. Without a next episode the player still closes.
 */
@Suppress("unused")
val turnOffNextEpisodeAutoplayPatch = bytecodePatch(
    name = PATCH,
    description = "The next episode starts when you tap it, not when the countdown ends.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUSEE)

    execute {
        val state = BingeViewStateFingerprint.classDef.type
        val reducers = Fingerprint(
            custom = { method, _ -> method.returnType != "V" && method.endOfVideoIndex(state) != null },
        ).matchAllOrNull().orEmpty()
        if (reducers.size != 1) {
            throw PatchException("$PATCH: expected one reducer of $state, found ${reducers.map { "${it.method.definingClass}->${it.method.name}" }}")
        }
        reducers.single().method.apply {
            val xor = endOfVideoIndex(state)!!
            val auto = (implementation!!.instructions.toList()[xor] as OneRegisterInstruction).registerA
            requireNoBranchTargetAt(xor + 1, PATCH)
            addInstructionChecked(xor + 1, "const/4 v$auto, 0x0")
        }
    }
}
