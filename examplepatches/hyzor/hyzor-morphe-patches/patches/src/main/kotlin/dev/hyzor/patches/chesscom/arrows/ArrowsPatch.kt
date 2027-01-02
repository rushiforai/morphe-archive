/*
 * Copyright 2026 Showshin
 * https://github.com/Showshin/Showshin-Patches
 *
 * Ported into hyzor's chess.com patches (GPL-3.0).
 */

package dev.hyzor.patches.chesscom.arrows

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import dev.hyzor.patches.chesscom.arcade.StandardAnimationsToStringFingerprint
import dev.hyzor.patches.chesscom.misc.settings.settingsPatch
import dev.hyzor.patches.chesscom.shared.Constants
import dev.hyzor.patches.chesscom.shared.markFeaturePatched
import dev.hyzor.patches.chesscom.shared.mutableStateFactory
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ARROWS = "${Constants.EXTENSION_PACKAGE}/arrows/Arrows;"
private const val ARROWS_BAR = "${Constants.EXTENSION_PACKAGE}/arrows/ArrowsBar;"
private const val BOARD_VIEWS = "${Constants.EXTENSION_PACKAGE}/board/BoardViews;"
private const val BOARD = "Lcom/chess/chessboard/view/ChessBoardView;"
private const val V2_BOARD = "Lcom/chess/chessboard/v2/ChessBoardView;"

private const val BUTTON_CLASS = "dev.hyzor.extension.chesscom.arrows.ArrowsButton"

/** Compose game and puzzle packages whose BottomActionsBar gets native Arrows and Clear buttons. */
private val COMPOSE_GAME_PACKAGES = listOf(
    "Lcom/chess/features/versusbots/ui/game/",
    "Lcom/chess/features/puzzles/rated/ui/",
    "Lcom/chess/passandplay/",
)
private val JUMPS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)

/**
 * Game and puzzle control bars and the two buttons Arrows goes between. The older XML bars still
 * used in 4.10.42 (live, daily, puzzles and Puzzle Rush); pass-and-play moved to Compose.
 */
private val CONTROL_BARS = mapOf(
    "live_game_control_view" to ("chatControlView" to "analyzeControlViewContainer"),
    "daily_game_control_view" to ("chatControlView" to "analyzeControlViewContainer"),
    "view_puzzle_control" to ("exitBtn" to "hintControlView"),
    "view_puzzle_battle_control" to ("exitBtn" to "backBtn"),
    "activity_puzzles_rush_game" to ("exitBtn" to "backControlView"),
)

private fun Document.elementWithId(id: String): Element {
    val all = getElementsByTagName("*")
    for (i in 0 until all.length) {
        val element = all.item(i) as Element
        if (element.getAttribute("android:id").substringAfter('/') == id) return element
    }
    throw PatchException("$id was not found")
}

private fun Document.addString(name: String, value: String) {
    val resources = documentElement
    val strings = resources.getElementsByTagName("string")
    if ((0 until strings.length).any { (strings.item(it) as Element).getAttribute("name") == name }) return
    resources.appendChild(
        createElement("string").apply {
            setAttribute("name", name)
            textContent = value
        },
    )
}

private val arrowsResourcePatch = patch(
    description = "Adds the Arrows and Clear buttons to the game and puzzle control bars.",
) {
    execute {
        document("res/values/strings.xml").use { document ->
            document.addString("morphe_arrows", "Arrows")
            document.addString("morphe_clear_arrows", "Clear")
        }

        CONTROL_BARS.forEach { (layout, neighbours) ->
            document("res/layout/$layout.xml").use { document ->
                val (beforeId, afterId) = neighbours
                val before = document.elementWithId(beforeId)
                val after = document.elementWithId(afterId)

                // ... before, Arrows, Clear, after ... (the bar is a packed chain).
                fun button(id: String, tag: String, icon: String, text: String, start: String, end: String) = document.createElement(BUTTON_CLASS).apply {
                    setAttribute("android:id", "@+id/$id")
                    setAttribute("android:tag", tag)
                    setAttribute("android:layout_width", "0dp")
                    setAttribute("android:layout_height", "wrap_content")
                    setAttribute("android:contentDescription", "@string/$text")
                    setAttribute("app:icon", "@drawable/$icon")
                    setAttribute("app:text", "@string/$text")
                    setAttribute("app:layout_constraintTop_toTopOf", "parent")
                    setAttribute("app:layout_constraintBottom_toBottomOf", "parent")
                    setAttribute("app:layout_constraintStart_toEndOf", start)
                    setAttribute("app:layout_constraintEnd_toStartOf", end)
                    setAttribute("app:layout_constraintWidth_max", "@dimen/bottom_button_max_width")
                }

                val draw = button(
                    "morpheArrowsControlView",
                    "draw",
                    "glyph_arrow_line_diagonal_top_right",
                    "morphe_arrows",
                    "@+id/$beforeId",
                    "@+id/morpheClearArrowsControlView",
                )
                val clear = button(
                    "morpheClearArrowsControlView",
                    "clear",
                    "glyph_board_simple_badge_cross",
                    "morphe_clear_arrows",
                    "@+id/morpheArrowsControlView",
                    "@+id/$afterId",
                )
                before.setAttribute("app:layout_constraintEnd_toStartOf", "@+id/morpheArrowsControlView")
                after.setAttribute("app:layout_constraintStart_toEndOf", "@+id/morpheClearArrowsControlView")
                after.parentNode.insertBefore(draw, after)
                after.parentNode.insertBefore(clear, after)
            }
        }
    }
}

/**
 * The board side of both arrows patches: touches go to the drawing first, and the marks layers are
 * added once a board has built its pieces. Separate from the buttons so games and reviews can be
 * selected independently with one board implementation.
 */
internal val arrowsCorePatch = patch(
    description = "Hooks both chess boards for Arrows drawing, marks and all-square coordinates.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        // The boards' touches go to the drawing first while Arrows is on (both boards: the older
        // one and the newer v2 one some screens use).
        listOf(BOARD, V2_BOARD).forEach { board ->
            mutableClassDefBy(board).methods.single {
                it.name == "onTouchEvent" && it.parameterTypes.map { type -> type.toString() } == listOf("Landroid/view/MotionEvent;")
            }.apply {
                addInstructions(
                    0,
                    """
                        invoke-static/range { p0 .. p1 }, $ARROWS->onTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z
                        move-result v0
                        if-eqz v0, :morphe_board_touch
                        return v0
                    """,
                    ExternalLabel("morphe_board_touch", getInstruction(0)),
                )
            }
        }

        // The v2 board: the marks layers once it has built its piece view, and its orientation,
        // which it reports only through this setter (its getter is obfuscated).
        // The piece layer is an obfuscated ViewGroup with setPiecesGraphics.
        val v2Pieces = classDefByOrNull { classDef ->
            classDef.type.startsWith("Lcom/chess/chessboard/v2/") &&
                classDef.superclass == "Landroid/view/ViewGroup;" &&
                classDef.methods.any { method -> method.name == "setPiecesGraphics" }
        }?.type ?: throw PatchException("The v2 piece layer was not found")
        mutableClassDefBy(V2_BOARD).methods.apply {
            val constructors = filter {
                it.name == "<init>" &&
                    (
                        it.implementation?.instructions?.any { instruction ->
                            ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
                                reference.name == "<init>" && reference.definingClass == v2Pieces
                            } == true
                        } == true
                        )
            }
            if (constructors.size != 1) throw PatchException("Expected one v2 board constructor building its pieces, found ${constructors.size}")
            constructors.single().apply {
                instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
                    .reversed().forEach {
                        addInstructions(it, "invoke-static/range { p0 .. p0 }, $ARROWS->attachBoard(Landroid/view/ViewGroup;)V")
                    }
            }
            single { it.name == "setBoardFlipped" && it.parameterTypes.map { type -> type.toString() } == listOf("Z") }
                .addInstructions(0, "invoke-static { p0, p1 }, $BOARD_VIEWS->onFlipped(Landroid/view/View;Z)V")
        }

        // The older board: marks and coordinates follow its flip too.
        val flipBoard = mutableClassDefBy(BOARD).methods.singleOrNull {
            it.name == "setFlipBoard" && it.parameterTypes.map { type -> type.toString() } == listOf("Z")
        } ?: throw PatchException("$BOARD->setFlipBoard(Z) was not found")
        flipBoard.apply {
            instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
                .reversed().forEach {
                    addInstructions(it, "invoke-static { p0, p1 }, $BOARD_VIEWS->onFlipped(Landroid/view/View;Z)V")
                }
        }

        // Once a board's piece layer has built its children, add the arrow layers:
        // PieceView.init(standardAnimations, dragSettings).
        val standardAnimations = StandardAnimationsToStringFingerprint.originalClassDef.type
        mutableClassDefBy("Lcom/chess/chessboard/view/viewlayers/PieceView;").methods.single {
            it.returnType == "V" && it.parameterTypes.size == 2 && it.parameterTypes.first().toString() == standardAnimations
        }.apply {
            instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
                .reversed().forEach {
                    addInstructions(it, "invoke-static/range { p0 .. p0 }, $ARROWS->attach(Landroid/view/ViewGroup;)V")
                }
        }
    }
}

@Suppress("unused")
val arrowsPatch = patch(
    name = "Arrows in games",
    description = "Adds Arrows and Clear buttons to game and puzzle bars (live, daily, bots, coach, " +
        "puzzles and pass and play). While Arrows is on, dragging on the board draws an arrow and " +
        "tapping marks a square, as on the website, and pieces don't move.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch, arrowsResourcePatch, arrowsCorePatch)

    execute {
        markFeaturePatched("arrowsPatched")

        // Bot and coach games, rated and Lichess puzzles, and pass and play use a Compose
        // BottomActionsBar. Inject native Arrows and Clear into the same row.
        val button = BottomButtonFingerprint.originalMethod
        val buttonParams = button.parameterTypes.map(CharSequence::toString)
        if (buttonParams.size != 12 ||
            buttonParams[1] != "I" ||
            buttonParams[2] != "Ljava/lang/String;" ||
            buttonParams[3] != "Landroidx/compose/ui/b;" ||
            buttonParams[4] != "Z" ||
            buttonParams[6] != "Z" ||
            buttonParams[7] != "Lkotlin/jvm/functions/Function1;" ||
            buttonParams[8] != "Lkotlin/jvm/functions/Function0;" ||
            buttonParams[10] != "I" ||
            buttonParams[11] != "I"
        ) {
            throw PatchException("Unexpected BottomButton signature: ${button.definingClass}->${button.name}(${buttonParams.joinToString("")})V")
        }
        val rowType = buttonParams[0]
        val colorType = buttonParams[5]
        val composerType = buttonParams[9]
        val buttonCall = "${button.definingClass}->${button.name}(${buttonParams.joinToString("")})V"

        // Compose Color wrapper: either direct <init>(J)V or static box(J)Color.
        val colorClass = classDefByOrNull { it.type == colorType }
            ?: throw PatchException("$colorType was not found")
        val hasDirectColorCtor = colorClass.methods.any {
            it.name == "<init>" &&
                it.parameterTypes.joinToString("") == "J" &&
                AccessFlags.PUBLIC.isSet(it.accessFlags)
        }
        val colorBoxSmali = if (hasDirectColorCtor) {
            """
                new-instance v5, $colorType
                invoke-direct { v5, v0, v1 }, $colorType-><init>(J)V
            """
        } else {
            val box = colorClass.methods.singleOrNull {
                AccessFlags.STATIC.isSet(it.accessFlags) &&
                    it.returnType == colorType &&
                    it.parameterTypes.joinToString("") == "J"
            } ?: throw PatchException("No colour box constructor/method on $colorType")
            """
                invoke-static { v0, v1 }, $colorType->${box.name}(J)$colorType
                move-result-object v5
            """
        }

        val stateFactory = mutableStateFactory()
            ?: throw PatchException("Compose mutableStateOf was not found")
        val createStateSmali = if (stateFactory.arguments == 1) {
            """
                const/4 v0, 0x0
                invoke-static { v0 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v0
                invoke-static { v0 }, ${stateFactory.call}
            """
        } else {
            """
                const/4 v0, 0x0
                invoke-static { v0 }, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
                move-result-object v0
                const/4 v1, 0x0
                const/4 v2, 0x2
                const/4 v3, 0x0
                invoke-static { v0, v1, v2, v3 }, ${stateFactory.call}
            """
        }

        // Targets: (classDef, method, barStart index of "$this$BottomActionsBar")
        val barTargets = mutableListOf<Triple<ClassDef, Method, Int>>()
        COMPOSE_GAME_PACKAGES.forEach { pkg ->
            val found = mutableListOf<Triple<ClassDef, Method, Int>>()
            classDefForEach { classDef ->
                if (!classDef.type.startsWith(pkg)) return@classDefForEach
                classDef.methods.forEach { method ->
                    val insns = method.implementation?.instructions?.toList() ?: return@forEach
                    val barStart = insns.indexOfFirst {
                        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "\$this\$BottomActionsBar"
                    }
                    if (barStart >= 0) found += Triple(classDef, method, barStart)
                }
            }
            if (found.size != 1) throw PatchException("Expected one BottomActionsBar in $pkg, found ${found.size}")
            barTargets += found.single()
        }

        var sharedStartGroup: String? = null
        var sharedEndGroup: String? = null

        barTargets.forEach { (barClass, barMethod, barStart) ->
            if (AccessFlags.STATIC.isSet(barMethod.accessFlags) ||
                barMethod.parameterTypes.map(CharSequence::toString) !=
                listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;")
            ) {
                throw PatchException(
                    "Unexpected BottomActionsBar lambda in ${barClass.type}->${barMethod.name}: " +
                        "expected an instance (row, composer, changed) method",
                )
            }
            mutableClassDefBy(barClass).methods.single {
                it.name == barMethod.name && it.parameterTypes == barMethod.parameterTypes
            }.apply {
                val localCount = implementation!!.registerCount - parameterTypes.size - 1
                if (localCount < 12) throw PatchException("Too few registers in ${barClass.type}")

                // Locate shouldExecute: composer.<m>(int, boolean) boolean -> move-result -> if-eqz ..., skipTarget
                val shouldExecIdx = (barStart until instructions.size).firstOrNull { idx ->
                    val ref = (instructions[idx] as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null &&
                        ref.definingClass == composerType &&
                        ref.parameterTypes.map(CharSequence::toString) == listOf("I", "Z") &&
                        ref.returnType == "Z"
                } ?: throw PatchException("No shouldExecute in ${barClass.type}")

                val skipBranch = (shouldExecIdx + 1 until minOf(shouldExecIdx + 5, instructions.size))
                    .firstOrNull { instructions[it].opcode == Opcode.IF_EQZ }
                    ?: throw PatchException("No skip branch after shouldExecute in ${barClass.type}")
                val skipTarget = (instructions[skipBranch] as BuilderOffsetInstruction).target.location.index
                val skipCallIdx = if (instructions[skipTarget].opcode == Opcode.MOVE_OBJECT_FROM16) {
                    skipTarget + 1
                } else {
                    skipTarget
                }
                val skipRef = (instructions.getOrNull(skipCallIdx) as? ReferenceInstruction)?.reference as? MethodReference
                if (skipRef == null ||
                    skipRef.definingClass != composerType ||
                    skipRef.parameterTypes.isNotEmpty() ||
                    skipRef.returnType != "V"
                ) {
                    throw PatchException("Unexpected skipToGroupEnd in ${barClass.type}")
                }
                val end = skipCallIdx + 1
                val unitRef = (instructions.getOrNull(end) as? ReferenceInstruction)?.reference as? FieldReference
                if (unitRef?.definingClass != "Lkotlin/Unit;" ||
                    instructions.getOrNull(end + 1)?.opcode != Opcode.RETURN_OBJECT
                ) {
                    throw PatchException("Unexpected BottomActionsBar return in ${barClass.type}")
                }

                // Discover startReplaceGroup(I)V and endReplaceGroup()V (reusing earlier bar's refs when a single-button case has none).
                val startGroup = (barStart until skipTarget).firstNotNullOfOrNull { idx ->
                    ((instructions[idx] as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf { ref ->
                        ref.definingClass == composerType &&
                            ref.parameterTypes.map(CharSequence::toString) == listOf("I") &&
                            ref.returnType == "V"
                    }?.let { "$composerType->${it.name}(I)V" }
                } ?: sharedStartGroup ?: throw PatchException("No startReplaceGroup in ${barClass.type}")
                val endGroup = (barStart until skipTarget).firstNotNullOfOrNull { idx ->
                    ((instructions[idx] as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf { ref ->
                        ref.definingClass == composerType &&
                            ref.parameterTypes.isEmpty() &&
                            ref.returnType == "V" &&
                            ref.name != skipRef.name
                    }?.let { "$composerType->${it.name}()V" }
                } ?: sharedEndGroup ?: throw PatchException("No endReplaceGroup in ${barClass.type}")
                sharedStartGroup = startGroup
                sharedEndGroup = endGroup

                // Every jump inside this BottomActionsBar case targeting `end` finishes a bar state.
                val ways = (barStart until skipTarget).filter { idx ->
                    val insn = instructions[idx]
                    insn.opcode in JUMPS && (insn as? BuilderOffsetInstruction)?.target?.location?.index == end
                }
                if (ways.isEmpty()) throw PatchException("No bar exit jumps in ${barClass.type}")

                ways.sortedDescending().forEach { way ->
                    addInstructions(
                        way,
                        """
                            move-object/from16 v9, p2
                            check-cast v9, $composerType
                            const v10, 0x4e6f616d
                            invoke-interface { v9, v10 }, $startGroup
                            invoke-static { }, $ARROWS_BAR->show()Z
                            move-result v0
                            if-eqz v0, :morphe_arrows_bar

                            invoke-static { }, $ARROWS_BAR->needsState()Z
                            move-result v0
                            if-eqz v0, :morphe_arrows_state
                            $createStateSmali
                            move-result-object v0
                            invoke-static { v0 }, $ARROWS_BAR->bind(Ljava/lang/Object;)V
                            :morphe_arrows_state

                            invoke-static { }, $ARROWS_BAR->arrowsColor()J
                            move-result-wide v0
                            const-wide/16 v2, 0x0
                            cmp-long v4, v0, v2
                            const/4 v5, 0x0
                            if-eqz v4, :morphe_arrows_plain
                            $colorBoxSmali
                            :morphe_arrows_plain
                            move-object/from16 v0, p1
                            check-cast v0, $rowType
                            invoke-static { }, $ARROWS_BAR->arrowsIcon()I
                            move-result v1
                            invoke-static { }, $ARROWS_BAR->arrowsLabel()Ljava/lang/String;
                            move-result-object v2
                            const/4 v3, 0x0
                            const/4 v4, 0x0
                            const/4 v6, 0x0
                            const/4 v7, 0x0
                            invoke-static { }, $ARROWS_BAR->onArrows()Lkotlin/jvm/functions/Function0;
                            move-result-object v8
                            move-object/from16 v9, p2
                            check-cast v9, $composerType
                            const/4 v10, 0x0
                            const/16 v11, 0x6c
                            invoke-static/range { v0 .. v11 }, $buttonCall

                            move-object/from16 v0, p1
                            check-cast v0, $rowType
                            invoke-static { }, $ARROWS_BAR->clearIcon()I
                            move-result v1
                            invoke-static { }, $ARROWS_BAR->clearLabel()Ljava/lang/String;
                            move-result-object v2
                            const/4 v3, 0x0
                            invoke-static { }, $ARROWS_BAR->clearEnabled()Z
                            move-result v4
                            const/4 v5, 0x0
                            const/4 v6, 0x0
                            const/4 v7, 0x0
                            invoke-static { }, $ARROWS_BAR->onClear()Lkotlin/jvm/functions/Function0;
                            move-result-object v8
                            move-object/from16 v9, p2
                            check-cast v9, $composerType
                            const/4 v10, 0x0
                            const/16 v11, 0x74
                            invoke-static/range { v0 .. v11 }, $buttonCall

                            :morphe_arrows_bar
                            move-object/from16 v9, p2
                            check-cast v9, $composerType
                            invoke-interface { v9 }, $endGroup
                        """,
                    )
                }
            }
        }
    }
}
