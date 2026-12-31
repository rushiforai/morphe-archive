package app.showshin.patches.chesscom.board

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.showshin.patches.chesscom.arcade.LastMovePainterFingerprint
import app.showshin.patches.chesscom.shared.Constants
import app.showshin.patches.chesscom.shared.returnString
import app.showshin.patches.chesscom.shared.toBinaryName
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val MOVE_HIGHLIGHTS = "${Constants.EXTENSION_PACKAGE}/board/MoveHighlights;"
private const val FUNCTION0 = "Lkotlin/jvm/functions/Function0;"
private const val PROVIDER = "Ljavax/inject/Provider;"

private fun Instruction.fieldReference() = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun Instruction.methodReference() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.typeReference() = ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type

private fun Instruction.stringReference() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun MutableMethod.firstFieldRead(type: String): FieldReference =
    instructions.firstNotNullOfOrNull { instruction ->
        instruction.fieldReference()?.takeIf { instruction.opcode == Opcode.IGET_OBJECT && it.type == type }
    } ?: throw PatchException("No $type field read in $definingClass->$name")

/**
 * Shared board highlight hooks for v1 (LastMovePainter + MovesInput selected square) and v2
 * (SquareHighlightsView), used by both Arcade animations and Custom move highlights so either
 * patch works on its own and Arcade always takes priority when enabled.
 */
internal val highlightsCorePatch = bytecodePatch(
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        // 1. v1 LastMovePainter: routes to Arcade (priority) or Custom move highlights.
        mutableClassDefBy(LastMovePainterFingerprint.originalClassDef).methods.single { method ->
            method.returnType == "V" && method.parameterTypes.size == 6 &&
                method.parameterTypes[0].toString() == "Landroid/graphics/Canvas;" &&
                method.parameterTypes[1].toString() == "Z" &&
                method.parameterTypes[2].toString() == "F" &&
                method.parameterTypes[3].toString() == "F" &&
                method.parameterTypes[4].toString() == "Lcom/chess/chessboard/a;"
        }.apply {
            val shown = firstFieldRead(FUNCTION0)
            val squares = firstFieldRead(PROVIDER)
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $MOVE_HIGHLIGHTS->hasCustomV1()Z
                    move-result v0
                    if-eqz v0, :morphe_highlights
                    invoke-static { }, $MOVE_HIGHLIGHTS->beginV1Squares()V
                    move-object/from16 v0, p0
                    iget-object v0, v0, $shown
                    invoke-interface { v0 }, $FUNCTION0->invoke()Ljava/lang/Object;
                    move-result-object v0
                    move-object/from16 v1, p0
                    iget-object v1, v1, $squares
                    invoke-interface { v1 }, $PROVIDER->get()Ljava/lang/Object;
                    move-result-object v1
                    move-object/from16 v2, p1
                    move/from16 v3, p2
                    move/from16 v4, p4
                    move-object/from16 v5, p5
                    move-object/from16 v6, p6
                    invoke-static/range { v0 .. v6 }, $MOVE_HIGHLIGHTS->drawV1(Ljava/lang/Object;Ljava/lang/Object;Landroid/graphics/Canvas;ZFLjava/lang/Object;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :morphe_highlights
                    return-void
                """,
                ExternalLabel("morphe_highlights", getInstruction(0)),
            )
        }

        // 2. v1 MovesInput selected square capture: reports selectedSquareToMoveFrom during z3().
        classDefByOrNull { classDef ->
            classDef.type.startsWith("Lcom/chess/chessboard/vm/movesinput/") &&
                classDef.methods.any { m ->
                    m.name == "<clinit>" && m.implementation?.instructions?.any {
                        it.stringReference() == "selectedSquareToMoveFrom"
                    } == true
                }
        }?.let { movesInputClass ->
            val highlightsMethod = mutableClassDefBy(movesInputClass).methods.singleOrNull {
                it.parameterTypes.isEmpty() && it.returnType == "Ljava/util/ArrayList;"
            } ?: return@let
            val selectedField = highlightsMethod.instructions.firstNotNullOfOrNull { ins ->
                ins.fieldReference()?.takeIf {
                    ins.opcode == Opcode.IGET_OBJECT &&
                        it.definingClass == movesInputClass.type &&
                        it.type.startsWith("Lcom/chess/chessboard/")
                }
            } ?: return@let
            if (highlightsMethod.implementation!!.registerCount >= 2) {
                highlightsMethod.addInstructions(
                    0,
                    """
                        move-object/from16 v0, p0
                        iget-object v0, v0, $selectedField
                        invoke-static/range { v0 .. v0 }, $MOVE_HIGHLIGHTS->onV1Selected(Ljava/lang/Object;)V
                    """,
                )
            }
        }

        // 3. v2 SquareHighlightsView (Rated/Lichess Puzzles, Bot v2, Daily, Analysis v2).
        classDefByOrNull { classDef ->
            classDef.type.startsWith("Lcom/chess/chessboard/v2/") &&
                classDef.superclass == "Landroid/view/View;" &&
                classDef.methods.any {
                    it.name == "getSquareHighlights" && it.parameterTypes.isEmpty() &&
                        it.returnType == "Ljava/util/List;"
                } &&
                classDef.methods.any {
                    it.name == "getHighlightLastMove" && it.parameterTypes.isEmpty() &&
                        it.returnType == "Z"
                }
        }?.let { v2HlClass ->
            val ctxType = v2HlClass.methods.singleOrNull {
                it.name == "getChessBoardViewContext" && it.parameterTypes.isEmpty()
            }?.returnType ?: return@let
            val ctxClass = classDefByOrNull { it.type == ctxType } ?: return@let
            val flipMethod = ctxClass.methods.singleOrNull {
                it.parameterTypes.isEmpty() && it.returnType == "Z"
            }?.name ?: return@let

            val onDraw = mutableClassDefBy(v2HlClass).methods.single {
                it.name == "onDraw" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/graphics/Canvas;") &&
                    it.returnType == "V"
            }

            // Locate the draw lambda (x0) constructed inside onDraw and read the highlight subtype classes.
            val lambdaType = onDraw.instructions.firstNotNullOfOrNull {
                if (it.opcode == Opcode.NEW_INSTANCE) it.typeReference() else null
            } ?: return@let
            val lambdaClass = classDefByOrNull { it.type == lambdaType } ?: return@let
            val invokeMethod = lambdaClass.methods.singleOrNull {
                it.name == "invoke" && it.parameterTypes.size == 1
            } ?: return@let
            val insns = invokeMethod.implementation?.instructions?.toList() ?: return@let
            val hlAnchor = insns.indexOfFirst {
                it.methodReference()?.let { m ->
                    m.definingClass == v2HlClass.type && m.name == "getHighlightLastMove"
                } == true
            }
            if (hlAnchor < 0) return@let

            // Order in x0 after getHighlightLastMove(): LastMove, then after getTheme():
            // LastMove -> moveHighlightColor, Selected -> moveHighlightColor,
            // Premove -> premoveHighlightColor, Hint -> hintHighlightColor, Custom (instance-of).
            val tail = insns.subList(hlAnchor, minOf(insns.size, hlAnchor + 65))
            val lastMoveType = tail.firstNotNullOfOrNull { ins ->
                if (ins.opcode == Opcode.SGET_OBJECT) ins.fieldReference()?.definingClass else null
            } ?: return@let
            val customType = tail.firstNotNullOfOrNull { ins ->
                if (ins.opcode == Opcode.INSTANCE_OF) ins.typeReference() else null
            } ?: return@let
            val themeAnchor = tail.indexOfFirst {
                it.methodReference()?.name == "getTheme"
            }
            if (themeAnchor < 0) return@let
            val afterTheme = tail.subList(themeAnchor, tail.size)
            val distinctTypes = linkedSetOf<String>()
            for (ins in afterTheme) {
                if (ins.opcode == Opcode.SGET_OBJECT) {
                    val cls = ins.fieldReference()?.definingClass ?: continue
                    if (cls.startsWith("Lcom/chess/chessboard/v2/")) distinctTypes += cls
                }
            }
            // Also confirm Selected from ChessboardStateHolder$selectedSquareHighlightsFlow if present.
            val selectedFromFlow = classDefByOrNull {
                it.type.contains("selectedSquareHighlightsFlow")
            }?.methods?.firstNotNullOfOrNull { m ->
                m.implementation?.instructions?.firstNotNullOfOrNull { ins ->
                    if (ins.opcode == Opcode.SGET_OBJECT) {
                        ins.fieldReference()?.definingClass?.takeIf { c -> c in distinctTypes }
                    } else null
                }
            }
            val ordered = distinctTypes.toList()
            if (ordered.size < 4) return@let
            val selectedType = selectedFromFlow ?: ordered[1]
            val remaining = ordered.filter { it != lastMoveType && it != selectedType }
            if (remaining.size < 2) return@let
            val premoveType = remaining[0]
            val hintType = remaining[1]

            mutableClassDefBy(MOVE_HIGHLIGHTS).methods.apply {
                first { it.name == "v2FlipMethod" }.returnString(flipMethod)
                first { it.name == "v2LastMoveClass" }.returnString(lastMoveType.toBinaryName())
                first { it.name == "v2SelectedClass" }.returnString(selectedType.toBinaryName())
                first { it.name == "v2PremoveClass" }.returnString(premoveType.toBinaryName())
                first { it.name == "v2HintClass" }.returnString(hintType.toBinaryName())
                first { it.name == "v2CustomClass" }.returnString(customType.toBinaryName())
            }

            onDraw.addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $MOVE_HIGHLIGHTS->hasCustomV2()Z
                    move-result v0
                    if-eqz v0, :morphe_v2_hl
                    invoke-static/range { p0 .. p1 }, $MOVE_HIGHLIGHTS->drawV2(Landroid/view/View;Landroid/graphics/Canvas;)Z
                    move-result v0
                    if-eqz v0, :morphe_v2_hl
                    return-void
                """,
                ExternalLabel("morphe_v2_hl", onDraw.getInstruction(0)),
            )
        }
    }
}
