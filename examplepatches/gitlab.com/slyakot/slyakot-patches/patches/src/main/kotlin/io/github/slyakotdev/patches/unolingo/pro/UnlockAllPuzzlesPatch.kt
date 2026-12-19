package io.github.slyakotdev.patches.unolingo.pro

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import io.github.slyakotdev.patches.unolingo.shared.Constants.COMPATIBILITY_UNOLINGO

// Marks every pack in the shop catalog as purchased.
private const val MARK_ALL_PACKS_PURCHASED = "UPDATE packs SET purchased='Y'"

// Copies every puzzle in the bundled catalog into the playable puzzles table.
// INSERT OR IGNORE leaves existing rows (and their progress) untouched. The
// column order/defaults mirror UnolingoDatabase.addPuzzle: levelId is
// puzzle_id / 1000, state 0 (new), time -5000 (unset sentinel).
private const val INSERT_ALL_PUZZLES =
    "INSERT OR IGNORE INTO puzzles (_id,data,levelId,creationDate,lastUpdated,state,time,lastPlayed,moves,audited,hints,audits,resets,note) " +
        "SELECT puzzle_id,date,puzzle_id/1000,created,updated,0,-5000,0,NULL,NULL,0,0,0,NULL FROM packs_puzzles"

@Suppress("unused")
val unlockAllPuzzlesPatch = patch(
    name = "Unlock all puzzles",
    description = "Unlocks all 1,472 puzzles in Unolingo 1.9.8 (Series 1-9 and the bonus puzzles). " +
        "The app already bundles every puzzle in its internal catalog but only copies a pack into the " +
        "playable puzzle list after it is bought, so this marks every pack as purchased and makes every " +
        "catalog puzzle playable. Existing puzzle progress is kept.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_UNOLINGO)

    execute {
        // 1. Fresh installs: after UnolingoDatabase.onCreate has seeded the full
        //    packs / packs_puzzles catalog (createStoreTables for the intro pack
        //    and Series 1, then loadStoreTables for Series 2-9), mark all packs
        //    purchased and copy every catalog puzzle into the puzzles table.
        //    The original code then still calls addPackPurchase("U0001"), which
        //    finds nothing left to insert and returns harmlessly.
        //    p1 is the SQLiteDatabase parameter; v0 is dead at this point because
        //    the next instruction overwrites it with the isAmazonBuild flag.
        val databaseOnCreate = DatabaseOnCreateFingerprint.matchOrNull()?.method
            ?: error("Could not locate UnolingoDatabase.onCreate in this Unolingo version")

        val databaseInstructions = databaseOnCreate.implementation!!.instructions
        val lastLoadIndex = databaseInstructions.indexOfLast { instruction ->
            (instruction as? ReferenceInstruction)?.reference?.toString()
                ?.contains("loadStoreTables") == true
        }
        check(lastLoadIndex >= 0) {
            "Could not locate the loadStoreTables seeding in UnolingoDatabase.onCreate"
        }

        databaseOnCreate.addInstructions(
            lastLoadIndex + 1,
            """
                const-string v0, "$MARK_ALL_PACKS_PURCHASED"
                invoke-virtual {p1, v0}, Landroid/database/sqlite/SQLiteDatabase;->execSQL(Ljava/lang/String;)V
                const-string v0, "$INSERT_ALL_PUZZLES"
                invoke-virtual {p1, v0}, Landroid/database/sqlite/SQLiteDatabase;->execSQL(Ljava/lang/String;)V
            """,
        )

        // 2. Existing installs: run the same unlock whenever the content
        //    provider is created (i.e. on every app launch). getWritableDatabase
        //    creates the database (and therefore runs step 1) first if needed.
        //    v0/v1 are the method's only locals and are dead here: the original
        //    code overwrites v0 with `const/4 v0, 0x1` right after the insertion
        //    point to return true.
        val providerOnCreate = ProviderOnCreateFingerprint.matchOrNull()?.method
            ?: error("Could not locate UnolingoProvider.onCreate in this Unolingo version")

        val providerInstructions = providerOnCreate.implementation!!.instructions
        val returnIndex = providerInstructions.indexOfLast { it.opcode == Opcode.RETURN }
        check(returnIndex > 0) {
            "Could not locate the return in UnolingoProvider.onCreate"
        }

        providerOnCreate.addInstructions(
            returnIndex - 1,
            """
                sget-object v0, Lcom/equazi/provider/UnolingoProvider;->mOpenHelper:Lcom/equazi/provider/UnolingoDatabase;
                invoke-virtual {v0}, Lcom/equazi/provider/UnolingoDatabase;->getWritableDatabase()Landroid/database/sqlite/SQLiteDatabase;
                move-result-object v0
                const-string v1, "$MARK_ALL_PACKS_PURCHASED"
                invoke-virtual {v0, v1}, Landroid/database/sqlite/SQLiteDatabase;->execSQL(Ljava/lang/String;)V
                const-string v1, "$INSERT_ALL_PUZZLES"
                invoke-virtual {v0, v1}, Landroid/database/sqlite/SQLiteDatabase;->execSQL(Ljava/lang/String;)V
            """,
        )
    }
}
