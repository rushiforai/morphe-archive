package app.schweizerle.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal const val MODIFIER = "Landroidx/compose/ui/Modifier;"

/** Passes the modifier that the call at this index returns through an extension method. */
internal fun MutableMethod.wrapModifier(call: Int, extension: String) {
    val result = implementation!!.instructions.elementAt(call + 1)
    if (result.opcode != Opcode.MOVE_RESULT_OBJECT) throw PatchException("Unused modifier at $call in $this")
    val modifier = (result as OneRegisterInstruction).registerA
    addInstructions(
        call + 2,
        """
            invoke-static/range { v$modifier .. v$modifier }, $extension(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object v$modifier
            check-cast v$modifier, $MODIFIER
        """,
    )
}
