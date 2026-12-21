package io.github.wunderwungiel.patches.eduvulcan

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

/** Tells the Messages helper which Activity is on screen. */
internal object StartupEdits {
    const val activityType = "Lpl/edu/vulcan/MainActivity;"

    fun hook(lookup: (String) -> MutableClass) {
        val activity = lookup(activityType)
        if (activity.type != activityType) throw failure()
        val method = activity.methods.singleOrNull {
            it.name == "onFlutterUiDisplayed" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.accessFlags == 1
        } ?: throw failure()
        val body = method.implementation ?: throw failure()
        val instructions = body.instructions.toList()
        if (body.registerCount != 3 || body.tryBlocks.isNotEmpty() || instructions.map { it.opcode } != listOf(
                Opcode.SGET, Opcode.CONST_16, Opcode.IF_LT, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID,
            )) throw failure()
        val sdk = instructions[0] as OneRegisterInstruction
        val literal = instructions[1] as OneRegisterInstruction
        val branch = instructions[2] as TwoRegisterInstruction
        val report = instructions[3] as FiveRegisterInstruction
        if (sdk.registerA != 0 || (sdk as ReferenceInstruction).reference.toString() != "Landroid/os/Build\$VERSION;->SDK_INT:I" ||
            literal.registerA != 1 || (literal as NarrowLiteralInstruction).narrowLiteral != 100 ||
            branch.registerA != 0 || branch.registerB != 1 || (branch as OffsetInstruction).codeOffset != 5 ||
            report.registerCount != 1 || report.registerC != 2 || (report as ReferenceInstruction).reference.toString() !=
                "Landroid/app/Activity;->reportFullyDrawn()V") throw failure()
        body.addInstruction(0, BuilderInstruction35c(Opcode.INVOKE_STATIC, 1, 2, 0, 0, 0, 0,
            ImmutableMethodReference(BridgeEdits.helperType, "start", listOf("Landroid/app/Activity;"), "V")))
    }

    private fun failure() = PatchException("Unexpected eduVULCAN MainActivity.onFlutterUiDisplayed body.")
}
