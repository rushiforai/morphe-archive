package app.diegiwg.patches.original2048.undo

import app.diegiwg.patches.original2048.shared.BOARD_CLASS
import app.diegiwg.patches.original2048.shared.Constants.COMPATIBILITY_ORIGINAL2048
import app.diegiwg.patches.original2048.shared.EXTENSION_CLASS
import app.diegiwg.patches.original2048.shared.GAME_ENGINE_CLASS
import app.diegiwg.patches.original2048.shared.MainActivityLoadSavedGameFingerprint
import app.diegiwg.patches.original2048.shared.MainActivityOnCreateFingerprint
import app.diegiwg.patches.original2048.shared.NewGameFingerprint
import app.diegiwg.patches.original2048.shared.TOUCH_LISTENER_CLASS
import app.diegiwg.patches.original2048.shared.UNDO_SNAPSHOT_CLASS
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.addMethod
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

/**
 * Matches the two places in the game engine's move method that save the previous state
 * (`j` score and `k` game state) after a successful move.
 */
private val PushUndoFingerprint = Fingerprint(
    definingClass = GAME_ENGINE_CLASS,
    name = "f",
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IPUT,
            definingClass = "this",
            name = "k",
            type = "I",
        ),
    ),
)

/**
 * Matches the undo button handler in both touch-listener branches (square and rectangular boards).
 * Each branch clears the single undo slot and copies the backup board back.
 */
private val UndoClickFingerprint = Fingerprint(
    definingClass = TOUCH_LISTENER_CLASS,
    name = "onTouch",
    returnType = "Z",
    parameters = listOf("Landroid/view/View;", "Landroid/view/MotionEvent;"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IPUT_BOOLEAN,
            definingClass = GAME_ENGINE_CLASS,
            name = "g",
            type = "Z",
        ),
    ),
)

private const val DEFAULT_UNDO_LIMIT = 50

val addMultiStepUndoPatch = patch(
    name = "Multi-step undo",
    description = "Adds an undo history so multiple moves can be undone instead of only the last move.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ORIGINAL2048)

    extendWith("extensions/original2048.mpe")

    val undoLimit by intOption(
        key = "Undo history limit",
        default = DEFAULT_UNDO_LIMIT,
        title = "Undo history limit",
        description = "Maximum number of moves that can be undone. Defaults to 50.",
        validator = { it != null && it in 1..200 },
    )

    execute {
        val limit = undoLimit ?: DEFAULT_UNDO_LIMIT

        addUndoEngineMethods()

        // Configure the history limit in the extension.
        MainActivityOnCreateFingerprint.method.addInstructions(
            0,
            """
                const/16 t0, 0x${limit.toString(16)}
                invoke-static { t0 }, $EXTENSION_CLASS->setLimit(I)V
            """,
        )

        // Loading a saved game replaces the board and the single undo slot, so drop stale history.
        MainActivityLoadSavedGameFingerprint.method.addInstructions(
            0,
            """
                iget t0, p0, Lcom/androbaby/original2048/MainActivity;->L:I
                iget-object t1, p0, Lcom/androbaby/original2048/MainActivity;->t0:Landroid/view/View;
                if-eqz t0, :is_square_board
                check-cast t1, Lmq;
                iget-object t1, t1, Lmq;->w:Lkq;
                goto :clear_undo_history
                :is_square_board
                check-cast t1, Llq;
                iget-object t1, t1, Llq;->w:Lkq;
                :clear_undo_history
                invoke-static { t1 }, $EXTENSION_CLASS->clear(Ljava/lang/Object;)V
            """,
        )

        // Starting a new game resets the history. The original one-step undo of a restart still works
        // through the fallback in patch_undo() until the next move.
        NewGameFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS->clear(Ljava/lang/Object;)V",
        )

        // Save a snapshot of the previous board after every successful move.
        PushUndoFingerprint.matchAllMethodIndicesForEach { index ->
            addInstructions(
                index + 1,
                "invoke-virtual { p0 }, $GAME_ENGINE_CLASS->patch_pushUndo()V",
            )
        }

        // Replace the single-slot undo logic with the history-aware helper.
        UndoClickFingerprint.matchAllMethodIndicesForEach { index ->
            val engineRegister = getInstruction<TwoRegisterInstruction>(index).registerB

            // From `iput-boolean ... Lkq;->g:Z` through `iput ... Lkq;->f:I`:
            //   kq.g = false;
            //   kq.c.c();
            //   kq.b.q();
            //   kq.h = kq.j;
            //   kq.f = kq.k;
            // The helper also clears the animation in kq.c.
            // The block starts at a branch target (the jump over the analytics call), so the new
            // call must be placed before the branch label; otherwise the branch skips the undo.
            removeInstructions(index, 9)
            addInstructionsAtControlFlowLabel(
                index,
                "invoke-virtual { v$engineRegister }, $GAME_ENGINE_CLASS->patch_undo()V",
            )
        }
    }
}

/**
 * Adds helper methods to the game engine class.
 *
 * The board and engine classes are obfuscated, so the helpers live in the obfuscated class and
 * only pass primitive data and extension objects across the boundary.
 */
private fun addUndoEngineMethods() {
    val engine = mutableClassDefBy(GAME_ENGINE_CLASS)

    // `patch_pushUndo` and `patch_undo` are public because they are called with invoke-virtual
    // from `kq.f` and from `pm`, which the ART verifier only accepts for non-private methods.
    engine.addMethod(
        name = "patch_pushUndo",
        accessFlags = listOf(AccessFlags.PUBLIC),
        returnType = "V",
        smali = """
            iget-object v0, p0, Lkq;->b:Lmb2;
            iget-object v0, v0, Lmb2;->r:Ljava/lang/Object;
            check-cast v0, [[Lt20;
            array-length v1, v0
            const/4 v2, 0x0
            aget-object v3, v0, v2
            array-length v2, v3
            mul-int v3, v1, v2
            new-array v4, v3, [I
            const/4 v5, 0x0
            const/4 v6, 0x0
            :loop_i
            if-ge v5, v1, :done_i
            aget-object v7, v0, v5
            const/4 v8, 0x0
            :loop_j
            if-ge v8, v2, :next_row
            aget-object v9, v7, v8
            if-eqz v9, :skip_cell
            iget v10, v9, Lt20;->c:I
            aput v10, v4, v6
            :skip_cell
            add-int/lit8 v6, v6, 0x1
            add-int/lit8 v8, v8, 0x1
            goto :loop_j
            :next_row
            add-int/lit8 v5, v5, 0x1
            goto :loop_i
            :done_i
            iget-wide v10, p0, Lkq;->j:J
            iget v12, p0, Lkq;->k:I
            move-object/from16 v6, p0
            move v7, v1
            move v8, v2
            move-object v9, v4
            invoke-static/range {v6 .. v12}, $EXTENSION_CLASS->push(Ljava/lang/Object;II[IJI)V
            return-void
        """,
    )

    engine.addMethod(
        name = "patch_fillGrid",
        accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
        returnType = "V",
        parameters = listOf(BOARD_CLASS, UNDO_SNAPSHOT_CLASS, "Z"),
        smali = """
            iget v0, p1, $UNDO_SNAPSHOT_CLASS->rows:I
            iget v1, p1, $UNDO_SNAPSHOT_CLASS->cols:I
            iget-object v2, p1, $UNDO_SNAPSHOT_CLASS->grid:[I
            iget-object v3, p0, Lmb2;->q:Ljava/lang/Object;
            if-eqz p2, :got_grid
            iget-object v3, p0, Lmb2;->r:Ljava/lang/Object;
            :got_grid
            check-cast v3, [[Lt20;
            const/4 v4, 0x0
            const/4 v5, 0x0
            :loop_i
            if-ge v4, v0, :done
            aget-object v6, v3, v4
            const/4 v7, 0x0
            :loop_j
            if-ge v7, v1, :next_row
            aget v8, v2, v5
            if-eqz v8, :empty_cell
            new-instance v9, Lt20;
            invoke-direct {v9, v4, v7, v8}, Lt20;-><init>(III)V
            aput-object v9, v6, v7
            goto :next_cell
            :empty_cell
            const/4 v9, 0x0
            aput-object v9, v6, v7
            :next_cell
            add-int/lit8 v5, v5, 0x1
            add-int/lit8 v7, v7, 0x1
            goto :loop_j
            :next_row
            add-int/lit8 v4, v4, 0x1
            goto :loop_i
            :done
            return-void
        """,
    )

    engine.addMethod(
        name = "patch_undo",
        accessFlags = listOf(AccessFlags.PUBLIC),
        returnType = "V",
        smali = """
            invoke-static { p0 }, $EXTENSION_CLASS->pop(Ljava/lang/Object;)$UNDO_SNAPSHOT_CLASS
            move-result-object v0
            if-eqz v0, :fallback
            iget-object v1, p0, Lkq;->c:Lv0;
            invoke-virtual { v1 }, Lv0;->c()V
            iget-object v1, p0, Lkq;->b:Lmb2;
            const/4 v2, 0x0
            invoke-static { v1, v0, v2 }, Lkq;->patch_fillGrid(Lmb2;Lapp/diegiwg/extension/original2048/UndoSnapshot;Z)V
            iget-wide v3, v0, $UNDO_SNAPSHOT_CLASS->score:J
            iput-wide v3, p0, Lkq;->h:J
            iget v3, v0, $UNDO_SNAPSHOT_CLASS->gameState:I
            iput v3, p0, Lkq;->f:I
            invoke-static { p0 }, $EXTENSION_CLASS->peek(Ljava/lang/Object;)$UNDO_SNAPSHOT_CLASS
            move-result-object v0
            if-eqz v0, :no_more
            const/4 v3, 0x1
            iput-boolean v3, p0, Lkq;->g:Z
            iget-object v1, p0, Lkq;->b:Lmb2;
            invoke-static { v1, v0, v3 }, Lkq;->patch_fillGrid(Lmb2;Lapp/diegiwg/extension/original2048/UndoSnapshot;Z)V
            iget-wide v3, v0, $UNDO_SNAPSHOT_CLASS->score:J
            iput-wide v3, p0, Lkq;->j:J
            iget v3, v0, $UNDO_SNAPSHOT_CLASS->gameState:I
            iput v3, p0, Lkq;->k:I
            return-void
            :no_more
            const/4 v3, 0x0
            iput-boolean v3, p0, Lkq;->g:Z
            return-void
            :fallback
            const/4 v1, 0x0
            iput-boolean v1, p0, Lkq;->g:Z
            iget-object v1, p0, Lkq;->c:Lv0;
            invoke-virtual { v1 }, Lv0;->c()V
            iget-object v1, p0, Lkq;->b:Lmb2;
            invoke-virtual { v1 }, Lmb2;->q()V
            iget-wide v1, p0, Lkq;->j:J
            iput-wide v1, p0, Lkq;->h:J
            iget v1, p0, Lkq;->k:I
            iput v1, p0, Lkq;->f:I
            return-void
        """,
    )
}
