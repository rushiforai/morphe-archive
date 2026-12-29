package hooman.morphe.patches.swiftkey.mods

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility

/**
 * Raises the docked keyboard resize ceiling by 50%.
 *
 * SwiftKey clamps the top-edge resize drag to [minHeightConstraint, maxHeightConstraint]
 * (0.6x .. 1.4x of the default row height) from its sizing parameters model in the
 * resize ViewModel constructor. Both 0.6x and 1.4x are read back-to-back from the same
 * double fields of that model and multiplied by the default row height to build the
 * FloatRange-style clamp object. We only multiply the second value (1.4x) by 1.5
 * (giving 2.1x), leaving the minimum, the default height and saved preferences untouched.
 */
@Suppress("unused")
val keyboardHeightLimitPatch = bytecodePatch(
    name = "Keyboard height limit",
    description = "Increases the maximum keyboard height limit by 50% when dragging the top edge to resize (up to 2.1x instead of 1.4x of the default row height). Default keyboard height is unchanged.",
) {
    compatibleWith(swiftKeyCompatibility)

    execute {
        var patched = 0

        classDefForEach { classDef ->
            val targetMethod = classDef.methods.firstOrNull { method ->
                if (method.name != "<init>") return@firstOrNull false
                val ins = method.instructions.toList()
                if (ins.size < 100) return@firstOrNull false
                ins.any { insn ->
                    insn.opcode == Opcode.IGET_WIDE &&
                        ((insn as? ReferenceInstruction)?.reference as? FieldReference)
                            ?.let { it.name == "h" && it.type == "D" } == true
                }
            } ?: return@classDefForEach

            val ins = targetMethod.instructions.toList()
            val maxFieldIndex = ins.indexOfFirst { insn ->
                insn.opcode == Opcode.IGET_WIDE &&
                    ((insn as? ReferenceInstruction)?.reference as? FieldReference)
                        ?.let { it.name == "h" && it.type == "D" } == true
            }
            if (maxFieldIndex < 2) return@classDefForEach

            val maxField = (ins[maxFieldIndex] as ReferenceInstruction).reference as FieldReference
            val minField = (ins[maxFieldIndex - 2] as? ReferenceInstruction)?.reference as? FieldReference
            if (minField?.name != "g" || minField.type != "D" || minField.definingClass != maxField.definingClass) {
                return@classDefForEach
            }

            val modelClass = maxField.definingClass

            // Must be followed shortly by new-instance of a clamp class and its (FF)V constructor.
            val hasRangeInit = ins.subList(maxFieldIndex, minOf(ins.size, maxFieldIndex + 20)).any { insn ->
                insn.opcode == Opcode.INVOKE_DIRECT &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)
                        ?.let { it.name == "<init>" && it.parameterTypes.joinToString("") == "FF" } == true
            }
            if (!hasRangeInit) return@classDefForEach

            // Multiply the result of the very next `mul-double vMax, vMax, vRowPx` by 1.5.
            // That `mul-double` computes maxHeightConstraint * rowHeight into vMax/vMax+1,
            // after which the row-height scratch pair (registerB / registerB+1) is dead.
            val mulIndex = maxFieldIndex + 1
            val mulInsn = ins.getOrNull(mulIndex) as? TwoRegisterInstruction
            if (mulInsn == null || mulInsn.opcode != Opcode.MUL_DOUBLE || mulIndex + 1 >= ins.size) {
                return@classDefForEach
            }
            val hasDoubleToFloat = ins.subList(mulIndex + 1, minOf(ins.size, mulIndex + 6)).any { insn ->
                insn is TwoRegisterInstruction &&
                    insn.opcode == Opcode.DOUBLE_TO_FLOAT &&
                    insn.registerB == mulInsn.registerA
            }
            if (!hasDoubleToFloat) return@classDefForEach
            val targetMutable = mutableClassDefBy(classDef.type).methods.first {
                it.name == "<init>" && it.parameterTypes == targetMethod.parameterTypes
            }
            val maxReg = mulInsn.registerA
            val rowReg = (mulInsn as ThreeRegisterInstruction).registerC
            if (rowReg == maxReg || rowReg == maxReg + 1 || maxReg == rowReg + 1) {
                throw PatchException("Register overlap")
            }
            if (rowReg > 255 || maxReg > 255) throw PatchException("Unexpected register width")

            // Verify the rowHeight register pair is dead from here until its next write
            // (both min*row and max*row products have already been computed by now).
            val writeOnlyOps = setOf(
                Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16,
                Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16,
                Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16,
                Opcode.CONST, Opcode.CONST_HIGH16, Opcode.CONST_4, Opcode.CONST_16,
                Opcode.CONST_WIDE, Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE_HIGH16,
                Opcode.INT_TO_DOUBLE, Opcode.INT_TO_LONG, Opcode.LONG_TO_DOUBLE,
            )
            var deadConfirmed = false
            for (k in (mulIndex + 1) until minOf(ins.size, mulIndex + 60)) {
                val insn = ins[k]
                val op = insn.opcode
                if (op in writeOnlyOps && (insn as? OneRegisterInstruction)?.registerA == rowReg) {
                    deadConfirmed = true
                    break
                }
                val readsRow = when (insn) {
                    is com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction ->
                        insn.registerC in rowReg..(rowReg + 1) ||
                            (op != Opcode.INVOKE_DIRECT_RANGE && (
                                insn.registerD in rowReg..(rowReg + 1) ||
                                    insn.registerE in rowReg..(rowReg + 1) ||
                                    insn.registerF in rowReg..(rowReg + 1) ||
                                    insn.registerG in rowReg..(rowReg + 1)
                            )) ||
                            (op == Opcode.INVOKE_DIRECT_RANGE &&
                                (rowReg in insn.registerC until (insn.registerC + insn.registerCount) ||
                                    (rowReg + 1) in insn.registerC until (insn.registerC + insn.registerCount)))
                    is ThreeRegisterInstruction -> insn.registerB == rowReg || insn.registerC == rowReg
                    is TwoRegisterInstruction -> insn.registerB == rowReg
                    is OneRegisterInstruction -> op != Opcode.NEW_INSTANCE && insn.registerA == rowReg
                    else -> false
                }
                if (readsRow) throw PatchException("Row height register still read by $op at offset $k")
            }
            if (!deadConfirmed) throw PatchException("Row height register is not dead")

            // 1.5 in IEEE-754 double is 0x3FF8000000000000.
            targetMutable.addInstructions(
                mulIndex + 1,
                """
                    const-wide/high16 v$rowReg, 0x3ff8000000000000L
                    mul-double v$maxReg, v$maxReg, v$rowReg
                """.trimIndent(),
            )
            patched++
        }

        if (patched != 1) {
            throw PatchException("Expected to patch exactly 1 resize ViewModel constructor, patched $patched")
        }
    }
}
