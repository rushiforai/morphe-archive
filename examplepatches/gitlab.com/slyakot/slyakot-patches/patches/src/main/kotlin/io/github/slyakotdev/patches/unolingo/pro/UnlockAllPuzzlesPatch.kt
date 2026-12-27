package io.github.slyakotdev.patches.unolingo.pro

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import io.github.slyakotdev.patches.unolingo.misc.EXT
import io.github.slyakotdev.patches.unolingo.misc.runtimePatch
import io.github.slyakotdev.patches.unolingo.shared.Constants.COMPATIBILITY_UNOLINGO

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

    dependsOn(runtimePatch)

    execute {
        // Verify the schema, then let the app finish seeding the intro pack normally.
        // Opening the helper here handles new, existing, and upgraded databases once.
        check(DatabaseOnCreateFingerprint.matchOrNull() != null) { "Unknown Unolingo database schema" }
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
                invoke-static {v0}, ${EXT}Puzzles;->ensureCatalog(Landroid/database/sqlite/SQLiteDatabase;)V
            """,
        )
    }
}
