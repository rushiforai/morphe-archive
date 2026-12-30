package app.showshin.patches.chesscom.arcade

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
import app.showshin.patches.chesscom.misc.settings.settingsPatch
import app.showshin.patches.chesscom.shared.Constants
import app.showshin.patches.chesscom.shared.markFeaturePatched
import app.showshin.patches.chesscom.shared.returnString
import app.showshin.patches.chesscom.shared.toBinaryName
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val ARCADE = "${Constants.EXTENSION_PACKAGE}/arcade/Arcade;"
private const val CHESS_BOARD_VIEW = "Lcom/chess/chessboard/view/ChessBoardView;"
private const val PIECE_VIEW = "Lcom/chess/chessboard/view/viewlayers/PieceView;"
private const val ANIMATED_PIECE = "Lcom/chess/chessboard/view/viewlayers/AnimatedPiece;"
private const val PIECE_ANIMATION = "Lcom/chess/chessboard/view/viewlayers/PieceView\$b;"
private const val SQUARE = "Lcom/chess/chessboard/t;"
private const val BOARD = "Lcom/chess/chessboard/a;"
private const val PAINTER_DRAW = "(Landroid/graphics/Canvas;ZFFLcom/chess/chessboard/a;Lcom/chess/chessboard/v2/a0;)V"
private const val FUNCTION0 = "Lkotlin/jvm/functions/Function0;"
private const val PROVIDER = "Ljavax/inject/Provider;"
private const val ANIMATIONS_TYPE = "Lcom/chess/entities/PieceAnimationsType;"
private const val BOARD_SETTINGS_PACKAGE = "Lcom/chess/chessboard/settings/"
private const val DRAG_CANCEL_LAMBDA = "Lcom/chess/chessboard/view/viewlayers/AnimatedPiece\$animateDragCancel\$1;"

private fun Instruction.typeReference() = ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type

/** Indices of R8-inlined DYNAMIC reads compared against board settings' animation type. */
private fun List<Instruction>.dynamicReads() = indices.filter { index ->
    index >= 4 && this[index].opcode == Opcode.SGET_OBJECT &&
        this[index].fieldReference()?.let { it.definingClass == ANIMATIONS_TYPE && it.name == "DYNAMIC" } == true &&
        this[index - 2].methodReference()?.let { it.definingClass == FUNCTION0 && it.name == "invoke" } == true &&
        this[index - 4].methodReference()?.let { it.definingClass.startsWith(BOARD_SETTINGS_PACKAGE) && it.returnType == FUNCTION0 } == true
}

private fun Method.parameters() = parameterTypes.map { it.toString() }

private fun Method.calls(predicate: (MethodReference) -> Boolean) = implementation?.instructions?.any {
    (it as? ReferenceInstruction)?.reference.let { ref -> ref is MethodReference && predicate(ref) }
} == true

private fun Instruction.methodReference() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.fieldReference() = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun ClassDef.method(description: String, predicate: (Method) -> Boolean): Method =
    methods.filter(predicate).singleOrNull()
        ?: throw PatchException("Expected one $description in $type, found ${methods.count(predicate)}")

/** Register number of p0 (parameters sit at the top of the frame). */
private fun MutableMethod.thisRegister() =
    implementation!!.registerCount - parameterTypes.sumOf { if (it == "J" || it == "D") 2L else 1L }.toInt() - 1

/** First field of [type] this method reads from its own object. */
private fun MutableMethod.firstFieldRead(type: String): FieldReference =
    instructions.firstNotNullOfOrNull { instruction ->
        instruction.fieldReference()?.takeIf { instruction.opcode == Opcode.IGET_OBJECT && it.type == type }
    } ?: throw PatchException("No $type field read in $definingClass->$name")

/** Replaces the method's first parameter with Arcade.animations(it). */
private fun MutableMethod.wrapAnimationsParameter(type: String) = addInstructions(
    0,
    """
        invoke-static/range { p1 .. p1 }, $ARCADE->animations(Ljava/lang/Object;)Ljava/lang/Object;
        move-result-object p1
        check-cast p1, $type
    """,
)

private fun MutableMethod.beforeEveryReturn(smali: String) {
    instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
        .reversed().forEach { addInstructions(it, smali) }
}

@Suppress("unused")
val arcadePatch = bytecodePatch(
    name = "Arcade animations",
    description = "Adds the chess.com website's Arcade piece animations to every board: light " +
        "trails, bursts when a piece is picked up, dropped or captured, a flash on check, " +
        "outlined last-move squares and animated move hints. Switch it in Showshin's Patches.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("arcadePatched")

        // The extension builds Arcade's move settings out of these (obfuscated) classes.
        val standardAnimations = StandardAnimationsToStringFingerprint.originalClassDef
        val standardAnimationsType = standardAnimations.type
        val animationsConstructor = mutableClassDefBy(standardAnimations).methods.single {
            it.name == "<init>" && it.parameterTypes.size == 2
        }
        // <init>(move, dragCancel): the field set from the last parameter is dragCancel.
        val registers = animationsConstructor.implementation!!.registerCount
        val dragCancelField = animationsConstructor.implementation!!.instructions.firstNotNullOfOrNull { instruction ->
            instruction.fieldReference()?.takeIf {
                instruction.opcode == Opcode.IPUT_OBJECT &&
                    (instruction as TwoRegisterInstruction).registerA == registers - 1
            }
        } ?: throw PatchException("The drag-cancel animation field was not found")
        // 4.10.23 inlined the getter; capture the value in the constructor instead.
        val dragCancelGetter = standardAnimations.methods.firstOrNull { method ->
            method.parameterTypes.isEmpty() && method.returnType == dragCancelField.type &&
                method.implementation?.instructions?.any { it.fieldReference() == dragCancelField } == true
        }?.name ?: ""
        if (dragCancelGetter.isEmpty()) {
            animationsConstructor.addInstructions(
                0,
                "invoke-static/range { p1 .. p2 }, $ARCADE->onStandardAnimations(Ljava/lang/Object;Ljava/lang/Object;)V",
            )
        }
        mutableClassDefBy(ARCADE).methods.apply {
            first { it.name == "easingCurveClass" }
                .returnString(EasingCurveToStringFingerprint.originalClassDef.type.toBinaryName())
            first { it.name == "fixedDurationClass" }
                .returnString(FixedDurationToStringFingerprint.originalClassDef.type.toBinaryName())
            first { it.name == "dragCancelGetter" }.returnString(dragCancelGetter)
        }
        // Every board takes Arcade's move animation: the board view and its piece layer.
        mutableClassDefBy(CHESS_BOARD_VIEW).methods.single {
            it.name == "setStandardAnimations" && it.parameters() == listOf(standardAnimationsType)
        }.wrapAnimationsParameter(standardAnimationsType)
        val pieceView = mutableClassDefBy(PIECE_VIEW)
        pieceView.methods.single { it.returnType == "V" && it.parameters() == listOf(standardAnimationsType) }
            .wrapAnimationsParameter(standardAnimationsType)
        pieceView.methods.single {
            it.returnType == "V" && it.parameterTypes.size == 2 && it.parameters().first() == standardAnimationsType
        }.apply {
            wrapAnimationsParameter(standardAnimationsType)
            // Once the piece layer has built its children, add the Arcade layers.
            beforeEveryReturn("invoke-static/range { p0 .. p0 }, $ARCADE->attach(Landroid/view/ViewGroup;)V")
        }
        // A move's animations: remember which one is the castling rook.
        pieceView.methods.single {
            it.returnType == "V" && it.parameters().take(2) == listOf(PIECE_ANIMATION, PIECE_ANIMATION)
        }.addInstruction(0, "invoke-static/range { p2 .. p2 }, $ARCADE->onMoves(Ljava/lang/Object;)V")
        // The square under a dragged piece: Arcade outlines it instead of the app's mark.
        // The square type is obfuscated differently per build, so take it from the method.
        val hover = pieceView.methods.single { method ->
            method.returnType == "V" && method.parameters().size == 1 &&
                method.calls { it.name == "getFlipBoard" }
        }
        val squareType = hover.parameterTypes[0].toString()
        hover.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p1 }, $ARCADE->onHover(Landroid/view/ViewGroup;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p1
                check-cast p1, $squareType
            """,
        )

        // 4.10.23 merged AnimatedPiece into an obfuscated view of the same package.
        val animatedPieceType = classDefByOrNull { classDef ->
            classDef.type.startsWith("Lcom/chess/chessboard/view/viewlayers/") &&
                classDef.superclass == "Landroid/view/View;" &&
                classDef.methods.any {
                    it.returnType == "V" &&
                        it.parameterTypes.map { type -> type.toString() } ==
                        listOf(PIECE_ANIMATION, "Landroid/animation/Animator;")
                }
        }?.type ?: ANIMATED_PIECE
        val animatedPiece = mutableClassDefBy(animatedPieceType)

        // A piece starts its move: AnimatedPiece.animate(animData, extra) right before the
        // private move runner, whose last argument says whether the piece was dropped.
        animatedPiece.methods.single { it.returnType == "V" && it.parameters() == listOf(PIECE_ANIMATION, "Landroid/animation/Animator;") }
            .apply {
                val runIndex = instructions.indexOfLast {
                    (it.opcode == Opcode.INVOKE_DIRECT_RANGE || it.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        it.methodReference()?.let { ref ->
                            ref.definingClass == animatedPieceType && ref.parameterTypes.size == 6
                        } == true
                }
                if (runIndex < 0) throw PatchException("The move runner call was not found")
                val run = getInstruction<RegisterRangeInstruction>(runIndex)
                val dropped = run.startRegister + run.registerCount - 1
                val self = thisRegister()
                if (listOf(self, dropped).any { it > 15 }) throw PatchException("Move registers out of range")
                // 4.10.18 passes the animation as the runner's first parameter; 4.10.23's runner
                // takes other arguments, but the animation is this method's first parameter.
                addInstruction(
                    runIndex,
                    "invoke-static { v$self, p1, v$dropped }, " +
                        "$ARCADE->onMove(Landroid/view/View;Ljava/lang/Object;Z)V",
                )
            }
        // The player picks a piece up (dragStart(dragData, magnify)) ...
        animatedPiece.methods.single { it.returnType == "V" && it.parameterTypes.size == 2 && it.parameters()[1] == "Z" }
            .beforeEveryReturn("invoke-static/range { p0 .. p0 }, $ARCADE->onDragStart(Landroid/view/View;)V")

        // ... or lets go of it where it cannot move (the drag-cancel animation).
        if (dragCancelGetter.isNotEmpty()) {
            animatedPiece.methods.single { method ->
                method.returnType == "V" && method.parameterTypes.isEmpty() &&
                    AccessFlags.PUBLIC.isSet(method.accessFlags) &&
                    method.calls { it.definingClass == standardAnimationsType && it.name == dragCancelGetter }
            }.addInstruction(0, "invoke-static/range { p0 .. p0 }, $ARCADE->onDragEnd(Landroid/view/View;)V")
        } else {
            // 4.10.23+ R8 inlined drag-cancel into PieceView's loop over dragged pieces.
            pieceView.methods.firstOrNull { method ->
                method.implementation?.instructions?.any {
                    it.opcode == Opcode.NEW_INSTANCE && it.typeReference() == DRAG_CANCEL_LAMBDA
                } == true
            }?.apply {
                val cast = instructions.indexOfFirst {
                    it.opcode == Opcode.CHECK_CAST && it.typeReference() == animatedPieceType
                }
                if (cast >= 0) {
                    val piece = getInstruction<OneRegisterInstruction>(cast).registerA
                    addInstruction(cast + 1, "invoke-static/range { v$piece .. v$piece }, $ARCADE->onDragEnd(Landroid/view/View;)V")
                }
            }
        }
        // The app's "Dynamic" style checks: off while Arcade draws the effects.
        val dynamicChecks = mutableListOf<Pair<ClassDef, Method>>()
        classDefForEach { classDef ->
            if (!classDef.type.startsWith(BOARD_SETTINGS_PACKAGE)) return@classDefForEach
            classDef.methods.forEach { method ->
                if (AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Z" &&
                    method.parameterTypes.size == 1 &&
                    method.implementation?.instructions?.any {
                        it.opcode == Opcode.SGET_OBJECT &&
                            it.fieldReference()?.let { field ->
                                field.definingClass == ANIMATIONS_TYPE && field.name == "DYNAMIC"
                            } == true
                    } == true
                ) {
                    dynamicChecks += classDef to method
                }
            }
        }
        if (dynamicChecks.isNotEmpty()) {
            dynamicChecks.forEach { (classDef, method) ->
                mutableClassDefBy(classDef).methods.first {
                    it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == "Z"
                }.apply {
                    addInstructionsWithLabels(
                        0,
                        """
                            invoke-static { }, $ARCADE->dynamicAllowed()Z
                            move-result v0
                            if-nez v0, :morphe_dynamic
                            return v0
                        """,
                        ExternalLabel("morphe_dynamic", getInstruction(0)),
                    )
                }
            }
        } else {
            // 4.10.23+ R8 inlined the DYNAMIC comparison where board settings are read.
            val inlinedChecks = mutableListOf<Pair<ClassDef, Method>>()
            classDefForEach { classDef ->
                classDef.methods.forEach { method ->
                    if (method.implementation?.instructions?.toList()?.dynamicReads()?.isNotEmpty() == true) {
                        inlinedChecks += classDef to method
                    }
                }
            }
            inlinedChecks.forEach { (classDef, method) ->
                mutableClassDefBy(classDef).methods.first {
                    it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
                }.apply {
                    instructions.toList().dynamicReads().reversed().forEach { index ->
                        val register = getInstruction<OneRegisterInstruction>(index).registerA
                        addInstructions(
                            index + 1,
                            """
                                invoke-static/range { v$register .. v$register }, $ARCADE->dynamicType(Ljava/lang/Object;)Ljava/lang/Object;
                                move-result-object v$register
                                check-cast v$register, $ANIMATIONS_TYPE
                            """,
                        )
                    }
                }
            }
        }
        // Board painters: last move outlined in the mover's colour, and the website's move hints.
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
            // 4.10.23 keeps the parameters above v15, so copy them into low locals first.
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, $ARCADE->enabled()Z
                    move-result v0
                    if-eqz v0, :morphe_highlights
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
                    invoke-static/range { v0 .. v6 }, $ARCADE->drawLastMove(Ljava/lang/Object;Ljava/lang/Object;Landroid/graphics/Canvas;ZFLjava/lang/Object;Ljava/lang/Object;)V
                    return-void
                """,
                ExternalLabel("morphe_highlights", getInstruction(0)),
            )
        }

        mutableClassDefBy(LegalMovesPainterFingerprint.originalClassDef).methods.single { method ->
            method.returnType == "V" && method.parameterTypes.size == 6 &&
                method.parameterTypes[0].toString() == "Landroid/graphics/Canvas;" &&
                method.parameterTypes[1].toString() == "Z" &&
                method.parameterTypes[2].toString() == "F" &&
                method.parameterTypes[3].toString() == "F" &&
                method.parameterTypes[4].toString() == "Lcom/chess/chessboard/a;"
        }.apply {
            val shown = firstFieldRead(FUNCTION0)
            val moves = firstFieldRead(PROVIDER)
            // The available moves of the position, as the painter itself reads them.
            val hintsOf = instructions.firstNotNullOfOrNull { instruction ->
                instruction.methodReference()?.takeIf {
                    instruction.opcode == Opcode.INVOKE_VIRTUAL && it.parameterTypes.map { type -> type.toString() } == listOf(BOARD) &&
                        it.returnType == "Ljava/util/Set;"
                }
            }
            if (hintsOf != null) {
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $ARCADE->enabled()Z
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
                        invoke-static/range { v0 .. v5 }, $ARCADE->drawHints(Ljava/lang/Object;Ljava/lang/Object;Landroid/graphics/Canvas;ZFLjava/lang/Object;)Z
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
                replaceInstruction(loop, "invoke-static/range { v$hints .. v$hints }, $ARCADE->hints(Ljava/lang/Object;)Ljava/lang/Object;")
                addInstructions(
                    loop + 1,
                    """
                        move-result-object v$hints
                        check-cast v$hints, Ljava/lang/Iterable;
                        invoke-interface/range { v$hints .. v$hints }, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;
                    """,
                )
                addInstruction(0, "invoke-static/range { p0 .. p4 }, $ARCADE->hintsFrame(Ljava/lang/Object;Landroid/graphics/Canvas;ZFF)V")
            }
        }

        // v2 board legal-move view (used by Rated Puzzles): draw the same Arcade move hints.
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
                it.name == "onDraw" && it.parameters() == listOf("Landroid/graphics/Canvas;") && it.returnType == "V"
            }.apply {
                val type = v2HintsClass.type
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $ARCADE->enabled()Z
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
                        invoke-static/range { v0 .. v4 }, $ARCADE->drawV2Hints(Landroid/view/View;Landroid/graphics/Canvas;ZFLjava/lang/Object;)Z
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
