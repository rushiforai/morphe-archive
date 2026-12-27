@file:Suppress("unused")

package io.github.slyakotdev.patches.unolingo.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import io.github.slyakotdev.patches.unolingo.shared.Constants.COMPATIBILITY_UNOLINGO

val fixNextPuzzlePatch = patch(
    name = "Fix next puzzle navigation",
    description = "Wraps around to unfinished puzzles, preferring the same difficulty before moving to another level.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_UNOLINGO)
    dependsOn(runtimePatch)
    execute {
        mutableClassDefBy("${UI}UnolingoPlayActivity;").methods.single { it.name == "startNextPuzzle" }
            .addInstructions(0, """
                invoke-static {p0}, ${EXT}Puzzles;->next(Landroid/app/Activity;)V
                return-void
            """)
    }
}

val randomPuzzlePatch = patch(
    name = "Random puzzle",
    description = "Adds a random unfinished puzzle picker to the difficulty list. Choose any difficulty or a specific star rating.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_UNOLINGO)
    dependsOn(runtimePatch)
    execute {
        mutableClassDefBy("${UI}DifficultyListActivity;").methods.single { it.name == "onCreate" }
            .afterLayout("Puzzles;->addRandom")
    }
}

val puzzleFiltersPatch = patch(
    name = "Puzzle filters",
    description = "Filters the puzzle list by series, introductory or bonus pack, and progress including completed puzzles.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_UNOLINGO)
    dependsOn(runtimePatch)
    execute {
        val list = mutableClassDefBy("${UI}PuzzleListActivity;")
        list.methods.single { it.name == "onCreate" }.afterLayout("Puzzles;->addFilters")
        val resume = list.methods.single { it.name == "onResume" }
        val query = resume.referenceIndex("->startQuery(")
        // Receiver, token, cookie, URI, projection, selection, args, order.
        val call = resume.implementation!!.instructions[query] as RegisterRangeInstruction
        check(call.registerCount == 8)
        val selection = "v${call.startRegister + 5}"
        resume.addInstructions(query, """
            invoke-static {p0, $selection}, ${EXT}Puzzles;->filter(Landroid/app/Activity;Ljava/lang/String;)Ljava/lang/String;
            move-result-object $selection
        """)
    }
}

val skipConfirmationsPatch = patch(
    name = "Skip confirmation dialogs",
    description = "Applies Hint and Audit immediately. Their normal time penalties still apply. Reset and other confirmations are unchanged.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_UNOLINGO)
    execute {
        mutableClassDefBy("${UI}UnolingoPlayActivity;").methods.single { it.name == "showAlertDialog" }
            .addInstructions(0, """
                const/4 v0, 0x4
                if-eq p1, v0, :apply
                const/4 v0, 0x5
                if-ne p1, v0, :normal
                :apply
                invoke-virtual {p0, p1}, ${UI}UnolingoPlayActivity;->onAlertPositive(I)V
                return-void
                :normal
                nop
            """)
    }
}

// Both features observe the same mutations. Hints also call setValue.
internal val gameEditsPatch = patch(description = "Observe Unolingo game edits.") {
    dependsOn(runtimePatch)
    execute {
        val game = mutableClassDefBy(GAME)
        for (name in listOf("setValue", "setAudit", "reset")) {
            game.methods.single { it.name == name }.beforeReturns(
                "invoke-static {p0}, ${EXT}Moves;->changed(Ljava/lang/Object;)V",
            )
        }
    }
}

val autosavePatch = patch(
    name = "Autosave progress",
    description = "Saves each move, deletion, hint and audit, including replay progress, without waiting for the game to close.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_UNOLINGO)
    dependsOn(gameEditsPatch)
    execute {
        mutableClassDefBy("Lcom/equazi/unolingo/UnolingoApp;").methods.single { it.name == "onCreate" }
            .addInstructions(0, "invoke-static {}, ${EXT}Moves;->enableAutosave()V")
    }
}

val undoRedoPatch = patch(
    name = "Undo and redo",
    description = "Adds Undo and Redo above the board for the current play session. Hint and audit penalties are retained.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_UNOLINGO)
    dependsOn(gameEditsPatch)
    execute {
        val resume = mutableClassDefBy("${UI}UnolingoPlayActivity;").methods.single { it.name == "onResume" }
        resume.addInstructions(
            resume.referenceIndex("->onResume()V") + 1,
            "invoke-static {p0}, ${EXT}Moves;->attach(Landroid/app/Activity;)V",
        )
    }
}

val backupPatch = patch(
    name = "Backup and restore progress",
    description = "Adds export and restore to Settings. Save puzzle progress and replay history as a local JSON file using the Android file picker.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_UNOLINGO)
    dependsOn(runtimePatch)
    execute {
        mutableClassDefBy("${UI}SettingsActivity;").methods.single { it.name == "onCreate" }
            .afterLayout("Progress;->install")
    }
}
