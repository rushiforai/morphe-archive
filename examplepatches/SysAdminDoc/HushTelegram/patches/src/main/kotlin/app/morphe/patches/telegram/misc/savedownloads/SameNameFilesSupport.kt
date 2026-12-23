/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.savedownloads

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.downloadspeed.LOAD_OPERATION
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlMembers
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgMutableClassDefByOrNull
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val SAME_NAME_FILES = "$EXTENSION_PACKAGE/misc/SameNameFiles;"
internal const val SAME_NAME_EXISTS = "$SAME_NAME_FILES->exists(Ljava/io/File;Ljava/lang/Object;)Z"
internal const val PATH_DATABASE = "Lorg/telegram/messenger/FilePathDatabase;"
internal const val PATH_QUEUE = "Lorg/telegram/messenger/DispatchQueue;"
internal const val PATH_SQLITE = "Lorg/telegram/SQLite/SQLiteDatabase;"
internal const val PATH_CURSOR = "Lorg/telegram/SQLite/SQLiteCursor;"
/** Telegram's own question before it deletes a file of the wrong size: does another document have this path? */
internal const val PATH_OWNER_QUERY = "SELECT document_id FROM paths WHERE path = ?"
/** The classes the same-name check reads besides the file loader's own, for a test to load. */
internal val SAME_NAME_TYPES = setOf(PATH_DATABASE, PATH_QUEUE, PATH_SQLITE, PATH_CURSOR)

private const val FILE_EXISTS = "Ljava/io/File;->exists()Z"
private const val PATH_DATA = "Lorg/telegram/messenger/FilePathDatabase\$PathData;"
private const val PATH_SAVE_DATA = "$LOAD_OPERATION->pathSaveData:$PATH_DATA"
private const val LOAD_UNGZIP = "$LOAD_OPERATION->ungzip:Z"
private const val LOAD_TOTAL = "$LOAD_OPERATION->totalBytesCount:J"
private const val LOADER_INSTANCE = "$FILE_LOADER->getInstance(I)$FILE_LOADER"
private const val LOADER_PATHS = "$FILE_LOADER->filePathDatabase:$PATH_DATABASE"

/**
 * Where FileLoadOperation.start asks whether the file it would download is there already, or
 * [missing], why two documents with one name and size keep sharing a file. [file] and [operation]
 * are the registers the File and the operation are in at [at].
 */
internal class SameNamePlan(val method: MutableMethod?, val at: Int, val file: Int, val operation: Int, val missing: String?) {
    /** The call is swapped for one of the same length that also gets the operation, so nothing after it moves. */
    fun apply(into: (MutableMethod) -> MutableMethod = { it }) {
        into(method!!).replaceInstruction(at, "invoke-static {v$file, v$operation}, $SAME_NAME_EXISTS")
    }

    /** The same swap on a copy, so a smali problem refuses before the app is touched. */
    fun rehearse() = apply { MutableMethod(ImmutableMethod.of(it)) }

    companion object {
        fun missing(why: String) = SameNamePlan(null, -1, -1, -1, why)
    }
}

/** The runtime the swap calls and the stubs it reads Telegram's objects with. A change there refuses the whole patch. */
internal fun BytecodePatchContext.requireSameNameRuntime() {
    requireStatusMethod("sameNameFiles")
    controlHook(SAME_NAME_FILES, "exists", listOf("Ljava/io/File;", "Ljava/lang/Object;"), "Z")
    controlHook(SAME_NAME_FILES, "account", listOf("Ljava/lang/Object;"), "I")
    controlHook(SAME_NAME_FILES, "expected", listOf("Ljava/lang/Object;"), "J")
    controlHook(SAME_NAME_FILES, "keepAs", listOf("Ljava/lang/Object;", "Ljava/io/File;"), "V")
    controlHook(SAME_NAME_FILES, "queue", listOf("I"), "Ljava/lang/Thread;")
    controlHook(SAME_NAME_FILES, "post", listOf("Ljava/lang/Thread;", "Ljava/lang/Runnable;"), "V")
    controlHook(SAME_NAME_FILES, "recorded", listOf("I", "Ljava/lang/String;"), "Z")
}

/**
 * start keeps the File it settled on in cacheFileFinal, asks whether it exists and keeps that
 * answer in the operation before it branches on it, the only exists() it stores. Every way there
 * has just written that same File to cacheFileFinal. The answer comes from the account's list of
 * saved files, whose table and lookup Telegram's own code still has to hold. When a download that
 * saves its path ends, Telegram looks for a free "name (n).ext" itself, so nothing is hooked there.
 */
internal fun BytecodePatchContext.resolveSameNameFiles(): SameNamePlan {
    val owner = tgMutableClassDefByOrNull(LOAD_OPERATION) ?: return SameNamePlan.missing("FileLoadOperation is missing")
    val sites = owner.methods.filter { it.origName == "start" }.flatMap { method ->
        val body = method.controlBody()
        (0 until body.size - 3).filter { at ->
            body[at].opcode == Opcode.INVOKE_VIRTUAL && body[at].controlRef() == FILE_EXISTS &&
                body[at + 1].opcode == Opcode.MOVE_RESULT && body[at + 2].opcode == Opcode.IPUT_BOOLEAN &&
                body[at + 2].namedRegisters().first() == body[at + 1].namedRegisters().single() &&
                body[at + 2].controlRef()!!.startsWith("$LOAD_OPERATION->") &&
                body[at + 3].opcode == Opcode.IF_EQZ && body[at + 3].namedRegisters() == body[at + 1].namedRegisters()
        }.map { method to it }
    }
    val (method, at) = sites.singleOrNull()
        ?: return SameNamePlan.missing("Telegram's check for a downloaded file changed (${sites.size} places)")
    val body = method.controlBody()
    val file = body[at].namedRegisters().single()
    val operation = body[at + 2].namedRegisters()[1]
    if (file > 15 || operation > 15) return SameNamePlan.missing("Telegram's check for a downloaded file uses other registers")
    // Each way in ends in `cacheFileFinal = file`, with at most a goto in between.
    val flow = ControlFlow.of(method)
    fun from(target: Int) = flow.normal.indices.filter { target in flow.normal[it] }
    val writes = from(at).flatMap { if (body[it].opcode in GOTOS) from(it) else listOf(it) }
    if (writes.isEmpty() || writes.any {
            body[it].opcode != Opcode.IPUT_OBJECT || body[it].controlRef() != STORAGE_CACHE_FINAL ||
                body[it].namedRegisters() != listOf(file, operation)
        }) return SameNamePlan.missing("Telegram checks another file than the one it keeps")
    try {
        controlMembers(LOAD_OPERATION, "pathSaveData:$PATH_DATA", "ungzip:Z", "totalBytesCount:J", "currentAccount:I",
            "cacheFileFinal:Ljava/io/File;")
        controlMembers(FILE_LOADER, "static getInstance(I)$FILE_LOADER", "filePathDatabase:$PATH_DATABASE")
        controlMembers(PATH_DATABASE, "ensureQueueExist()V", "ensureDatabaseCreated()V", "dispatchQueue:$PATH_QUEUE",
            "database:$PATH_SQLITE")
        controlMembers(PATH_CURSOR, "next()Z", "dispose()V")
    } catch (changed: PatchException) {
        return SameNamePlan.missing(changed.message ?: "Telegram's list of saved files changed")
    }
    val table = tgMutableClassDefByOrNull(PATH_DATABASE)!!.methods.flatMap { it.controlBody() }.mapNotNull { it.controlString() }
        .filter { it.startsWith("CREATE TABLE paths(") }
    if (table.size != 1 || !table[0].contains("(document_id ") || !table[0].contains(" path TEXT,")) {
        return SameNamePlan.missing("Telegram's list of saved files changed")
    }
    return SameNamePlan(method, at, file, operation, null)
}

private val GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)

/** What SameNameFiles reads from a download, and the account's list of saved files, asked on the thread that owns it. */
internal fun BytecodePatchContext.writeSameNameStubs() {
    writeStub(SAME_NAME_FILES, "account", 2, """
        check-cast p0, $LOAD_OPERATION
        iget v0, p0, $LOAD_ACCOUNT
        return v0
    """)
    writeStub(SAME_NAME_FILES, "expected", 3, """
        check-cast p0, $LOAD_OPERATION
        iget-object v0, p0, $PATH_SAVE_DATA
        if-eqz v0, :hush_none
        iget-boolean v0, p0, $LOAD_UNGZIP
        if-nez v0, :hush_none
        iget-wide v0, p0, $LOAD_TOTAL
        return-wide v0
        :hush_none
        const-wide/16 v0, 0x0
        return-wide v0
    """)
    writeStub(SAME_NAME_FILES, "keepAs", 2, """
        check-cast p0, $LOAD_OPERATION
        iput-object p1, p0, $STORAGE_CACHE_FINAL
        return-void
    """)
    writeStub(SAME_NAME_FILES, "queue", 2, """
        invoke-static {p0}, $LOADER_INSTANCE
        move-result-object v0
        iget-object v0, v0, $LOADER_PATHS
        invoke-virtual {v0}, $PATH_DATABASE->ensureQueueExist()V
        iget-object v0, v0, $PATH_DATABASE->dispatchQueue:$PATH_QUEUE
        return-object v0
    """)
    writeStub(SAME_NAME_FILES, "post", 2, """
        check-cast p0, $PATH_QUEUE
        invoke-virtual {p0, p1}, $PATH_QUEUE->postRunnable(Ljava/lang/Runnable;)Z
        return-void
    """)
    writeStub(SAME_NAME_FILES, "recorded", 6, """
        invoke-static {p0}, $LOADER_INSTANCE
        move-result-object v0
        iget-object v0, v0, $LOADER_PATHS
        invoke-virtual {v0}, $PATH_DATABASE->ensureDatabaseCreated()V
        iget-object v0, v0, $PATH_DATABASE->database:$PATH_SQLITE
        const-string v1, "$PATH_OWNER_QUERY"
        const/4 v2, 0x1
        new-array v2, v2, [Ljava/lang/Object;
        const/4 v3, 0x0
        aput-object p1, v2, v3
        invoke-virtual {v0, v1, v2}, $PATH_SQLITE->queryFinalized(Ljava/lang/String;[Ljava/lang/Object;)$PATH_CURSOR
        move-result-object v0
        invoke-virtual {v0}, $PATH_CURSOR->next()Z
        move-result v1
        invoke-virtual {v0}, $PATH_CURSOR->dispose()V
        return v1
    """)
}
