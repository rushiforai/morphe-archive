package app.showshin.patches.chesscom.board

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.showshin.patches.chesscom.arcade.LegalMovesPainterFingerprint
import app.showshin.patches.chesscom.shared.Constants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MOVE_DOTS = "${Constants.EXTENSION_PACKAGE}/board/MoveDots;"
private const val BOARD = "Lcom/chess/chessboard/a;"
private const val FUNCTION0 = "Lkotlin/jvm/functions/Function0;"
private const val PROVIDER = "Ljavax/inject/Provider;"

private fun Instruction.methodReference() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.fieldReference() = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun MutableMethod.firstFieldRead(type: String): FieldReference =
    instructions.firstNotNullOfOrNull { instruction ->
        instruction.fieldReference()?.takeIf { instruction.opcode == Opcode.IGET_OBJECT && it.type == type }
    } ?: throw PatchException("No $type field read in $definingClass->$name")

/**
 * Shared legal-move hint hooks for v1 (LegalMovesPainter) and v2 (PossibleMovesHighlights view),
 * used by both Arcade animations and Custom move dots so either patch works on its own.
 */
internal val legalMovesCorePatch = bytecodePatch(
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        mutableClassDefBy(LegalMovesPainterFingerprint.originalClassDef).methods.single { method ->
            method.returnType == "V" && method.parameterTypes.size == 6 &&
                method.parameterTypes[0].toString() == "Landroid/graphics/Canvas;" &&
                method.parameterTypes[1].toString() == "Z" &&
                method.parameterTypes[2].toString() == "F" &&
                method.parameterTypes[3].toString() == "F" &&
                method.parameterTypes[4].toString() == BOARD
        }.apply {
            val shown = firstFieldRead(FUNCTION0)
            val moves = firstFieldRead(PROVIDER)
            val hintsOf = instructions.firstNotNullOfOrNull { instruction ->
                instruction.methodReference()?.takeIf {
                    instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                        it.parameterTypes.map(CharSequence::toString) == listOf(BOARD) &&
                        it.returnType == "Ljava/util/Set;"
                }
            }
            if (hintsOf != null) {
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $MOVE_DOTS->hasCustomHints()Z
                        move-result v0
                        if-eqz v0, :morphe_hints
                        move-object/from16 v0, p0
                        iget-object v0, v0, $shown
                        invoke-interface { v0 }, $FUNCTION0->invoke()Ljava/lang/Object;
                        move-result-object v0
                        move-object/from16 v1, p0
                        iget-object v1, v1, $moves
                        invoke-interface { v1 }, $PROVIDER->get()Ljava/lang/Object;
                        move-result-object v1
                        check-cast v1, ${hintsOf.definingClass}
                        move-object/from16 v6, p5
                        invoke-virtual { v1, v6 }, $hintsOf
                        move-result-object v1
                        move-object/from16 v2, p1
                        move/from16 v3, p2
                        move/from16 v4, p4
                        move-object/from16 v5, p6
                        invoke-static/range { v0 .. v5 }, $MOVE_DOTS->drawHints(Ljava/lang/Object;Ljava/lang/Object;Landroid/graphics/Canvas;ZFLjava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :morphe_hints
                        return-void
                    """,
                    ExternalLabel("morphe_hints", getInstruction(0)),
                )
            } else {
                // 4.10.23+ R8 inlined hint collection into a LinkedHashSet field looped via Iterable.iterator().
                val cached = instructions.indexOfFirst {
                    it.opcode == Opcode.IGET_OBJECT && it.fieldReference()?.type == "Ljava/util/LinkedHashSet;"
                }
                if (cached < 0) throw PatchException("The move hints were not found")
                val hints = getInstruction<TwoRegisterInstruction>(cached).registerA
                val loop = (cached + 1 until instructions.size).firstOrNull { index ->
                    instructions[index].methodReference()?.let {
                        it.definingClass == "Ljava/lang/Iterable;" && it.name == "iterator"
                    } == true && (instructions[index] as? FiveRegisterInstruction)?.registerC == hints
                } ?: throw PatchException("The move hints loop was not found")
                replaceInstruction(loop, "invoke-static/range { v$hints .. v$hints }, $MOVE_DOTS->hints(Ljava/lang/Object;)Ljava/lang/Object;")
                addInstructions(
                    loop + 1,
                    """
                        move-result-object v$hints
                        check-cast v$hints, Ljava/lang/Iterable;
                        invoke-interface/range { v$hints .. v$hints }, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;
                    """,
                )
                addInstruction(0, "invoke-static/range { p0 .. p4 }, $MOVE_DOTS->hintsFrame(Ljava/lang/Object;Landroid/graphics/Canvas;ZFF)V")
            }
        }

        // v2 board legal-move view (used by Rated Puzzles, Bot v2): draw Arcade or Custom move dots.
        classDefByOrNull { classDef ->
            classDef.type.startsWith("Lcom/chess/chessboard/v2/") &&
                classDef.superclass == "Landroid/view/View;" &&
                classDef.methods.any {
                    it.name == "getPossibleMovesHighlights" && it.parameterTypes.isEmpty() &&
                        it.returnType == "Ljava/util/Set;"
                }
        }?.let { v2HintsClass ->
            val flipGetter = v2HintsClass.methods.singleOrNull {
                it.parameterTypes.isEmpty() && it.returnType == "Z"
            } ?: return@let
            mutableClassDefBy(v2HintsClass).methods.single {
                it.name == "onDraw" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/graphics/Canvas;") && it.returnType == "V"
            }.apply {
                val type = v2HintsClass.type
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $MOVE_DOTS->hasCustomHints()Z
                        move-result v0
                        if-eqz v0, :morphe_v2_hints
                        move-object/from16 v0, p0
                        move-object/from16 v1, p1
                        invoke-virtual { v0 }, $type->${flipGetter.name}()Z
                        move-result v2
                        invoke-virtual { v0 }, $type->getSquareSize()F
                        move-result v3
                        invoke-virtual { v0 }, $type->getPossibleMovesHighlights()Ljava/util/Set;
                        move-result-object v4
                        invoke-static/range { v0 .. v4 }, $MOVE_DOTS->drawV2Hints(Landroid/view/View;Landroid/graphics/Canvas;ZFLjava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :morphe_v2_hints
                        return-void
                    """,
                    ExternalLabel("morphe_v2_hints", getInstruction(0)),
                )
            }
        }
    }
}
