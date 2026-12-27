package io.github.slyakotdev.patches.unolingo.pro

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * `UnolingoDatabase.onCreate(SQLiteDatabase)` in 1.9.8.
 *
 * Validate the original schema before using its catalog from the provider.
 */
object DatabaseOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/equazi/provider/UnolingoDatabase;",
    name = "onCreate",
    isStatic = false,
    parameters = listOf("Landroid/database/sqlite/SQLiteDatabase;"),
    returnType = "V",
    filters = listOf(
        string("CREATE TABLE levels (_id INTEGER PRIMARY KEY,level TEXT);"),
    ),
)

/**
 * `UnolingoProvider.onCreate()Z` in 1.9.8.
 *
 * The content provider creates the database helper here. Running the unlock
 * SQL at the end of this method (via `getWritableDatabase()`, which creates
 * the database first if needed) covers installs whose database was already
 * created by the original app: `INSERT OR IGNORE` adds any missing puzzles
 * without touching existing progress, and the packs are marked purchased so
 * the Shop no longer offers them for sale.
 */
object ProviderOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/equazi/provider/UnolingoProvider;",
    name = "onCreate",
    isStatic = false,
    parameters = listOf(),
    returnType = "Z",
)
