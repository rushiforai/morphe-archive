package app.crack.extension

import android.util.Log
import androidx.sqlite.SQLITE_DATA_BLOB
import androidx.sqlite.SQLITE_DATA_FLOAT
import androidx.sqlite.SQLITE_DATA_INTEGER
import androidx.sqlite.SQLITE_DATA_NULL
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.driver.bundled.SQLITE_OPEN_CREATE
import androidx.sqlite.driver.bundled.SQLITE_OPEN_READWRITE
import java.io.File
import java.util.concurrent.Callable
import java.util.concurrent.ExecutionException
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.regex.Pattern
import kotlin.math.abs

/**
 * One SQLite database per plugin, at `files/crack-inject/<id>/data.db`, behind [Bridge]'s
 * methods:
 *
 * - `dbQuery(id, sql, args, transaction)`: what a query returns, as
 *   `{ columns, rows }`, each row an array of values in the order of the columns.
 * - `dbExecute(id, statements, transaction)`: runs `{ sql, args }` statements in one
 *   transaction, all or none, and answers how many rows they changed. Given a transaction, they
 *   are part of it.
 * - `dbBegin(id)`, which answers the transaction's number, and
 *   `dbCommit(id, transaction)`, `dbRollback(id, transaction)`: a transaction
 *   that spans calls, each of which passes its number. Outside one, the number is 0.
 *
 * Transactions are this object's alone: a statement that begins, ends, or marks one (BEGIN, COMMIT,
 * SAVEPOINT, and so on) is refused, so no plugin can commit part of a transaction.
 * The databases run on AndroidX Bundled SQLite, a SQLite of its own that the Palace patch adds to the
 * APK, so plugins get the same, recent SQLite on every Android version. Crack's own databases stay
 * on Android's SQLite; no file is opened by both.
 *
 * Arguments bind as SQLite values: a whole number as an integer, another number as a real, a boolean
 * as 1 or 0, a `ByteArray` as a blob. Numbers come back as doubles and blobs as `ByteArray`.
 *
 * A connection is used by one thread at a time, so each database has one thread of its own that runs
 * all its work, and a transaction stays on it across calls. A call that fails inside an open
 * transaction dooms it: the calls after it fail, and commit rolls it back and fails, so the plugin
 * never commits half of what it meant to. Palace makes the plugin's other calls wait while its
 * transaction is open.
 */
internal object DatabaseMethods {
    private const val TAG = "CrackInject"
    private val ID = Pattern.compile("[a-z0-9][a-z0-9-]{0,63}")

    /** The first keyword of a statement that controls transactions, after any spaces and comments. */
    private val TRANSACTION_CONTROL = Pattern.compile(
        "(?:\\s|--[^\\n]*|/\\*.*?(?:\\*/|$))*(?:BEGIN|COMMIT|END|ROLLBACK|SAVEPOINT|RELEASE)\\b",
        Pattern.CASE_INSENSITIVE or Pattern.DOTALL,
    )

    /** 2^53: the whole numbers below it are the ones a JavaScript number holds exactly. */
    private const val MAX_SAFE_INTEGER = 9007199254740992.0

    private val open = HashMap<String, Database>()
    private var driver: BundledSQLiteDriver? = null

    /** A plugin's database and the one thread that uses it. Its properties are touched on that thread only. */
    private class Database(val id: String) {
        val thread: ExecutorService = Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "PalaceDb-$id").apply { isDaemon = true }
        }
        lateinit var connection: SQLiteConnection
        val isOpen get() = ::connection.isInitialized

        /** The open transaction's number, or 0 when none is open. */
        var transaction = 0L

        /** The number of the last transaction begun. */
        var lastTransaction = 0L

        /** Whether a call failed in the open transaction, which can then only roll back. */
        var failed = false
    }

    /** Answers the column names, an `Array<String>`, then the rows, an `Array<Array<Any?>>`. */
    fun query(id: String, sql: String, args: Array<Any?>, transaction: Long): Array<Any> =
        on(id) { database -> part(database, transaction) { query(database.connection, sql, args) } }

    /** Runs each statement of [sql] with the arguments at its index in [args]. */
    fun execute(id: String, sql: Array<String>, args: Array<Array<Any?>>, transaction: Long): Double = on(id) { database ->
        part(database, transaction) {
            if (transaction == 0L) execute(database.connection, sql, args) else run(database.connection, sql, args)
        }
    }

    fun begin(id: String): Double = on(id) { database -> begin(database) }

    fun commit(id: String, transaction: Long) = on(id) { database -> commit(database, transaction) }

    fun rollback(id: String, transaction: Long) = on(id) { database -> rollback(database, transaction) }

    @Synchronized
    private fun database(id: String): Database {
        require(ID.matcher(id).matches()) { "Bad plugin ID: $id" }
        return open.getOrPut(id) { Database(id) }
    }

    /** Loads libsqliteJni.so, which the Palace patch adds to the APK's lib/<abi>/. */
    @Synchronized
    private fun driver(): BundledSQLiteDriver = driver ?: BundledSQLiteDriver().also { driver = it }

    /** Runs the work on the database's thread, opening the database there the first time. */
    private inline fun <T> on(id: String, crossinline work: (Database) -> T): T {
        val database = database(id)
        val result = database.thread.submit(
            Callable {
                if (!database.isOpen) {
                    val file = File(ScriptLoader.context.filesDir, "crack-inject/${database.id}/data.db")
                    file.parentFile?.mkdirs()
                    database.connection = driver().open(file.path, SQLITE_OPEN_READWRITE or SQLITE_OPEN_CREATE)
                }
                work(database)
            },
        )
        try {
            return result.get()
        } catch (e: ExecutionException) {
            throw e.cause as? Exception ?: e
        }
    }

    private fun exec(connection: SQLiteConnection, sql: String) {
        connection.prepare(sql).use { it.step() }
    }

    /** Ends the open transaction without keeping it. SQLite may already have rolled it back, as after a full disk. */
    private fun endWithoutCommit(database: Database) {
        database.transaction = 0
        database.failed = false
        if (database.connection.inTransaction()) exec(database.connection, "ROLLBACK")
    }

    /**
     * Runs a call that is part of [transaction], or of none when it is 0. A call that fails in a
     * transaction dooms it.
     */
    private inline fun <T> part(database: Database, transaction: Long, work: () -> T): T {
        if (transaction == 0L) {
            // Palace holds a plugin's other calls while its transaction is open, so one still open
            // here was left by a JavaScript runtime that is gone, such as before a reload.
            abandon(database)
            return work()
        }
        check(transaction == database.transaction) { "The transaction has ended" }
        // SQLite ends a transaction itself on some errors, such as INSERT OR ROLLBACK or a full disk,
        // and a later call would then run and be kept on its own.
        if (database.failed || !database.connection.inTransaction()) {
            database.failed = true
            throw IllegalStateException("A call in the transaction failed, so it can only roll back")
        }
        try {
            return work()
        } catch (e: Exception) {
            database.failed = true
            throw e
        }
    }

    /** Rolls back a transaction left open by a JavaScript runtime that is gone. */
    private fun abandon(database: Database) {
        if (database.transaction == 0L) return
        Log.w(TAG, "Rolling back a transaction left open in ${database.id}")
        endWithoutCommit(database)
    }

    private fun begin(database: Database): Double {
        abandon(database)
        exec(database.connection, "BEGIN IMMEDIATE")
        database.transaction = ++database.lastTransaction
        database.failed = false
        return database.transaction.toDouble()
    }

    private fun commit(database: Database, transaction: Long) {
        check(transaction != 0L && transaction == database.transaction) { "The transaction has ended" }
        if (database.failed) {
            endWithoutCommit(database)
            throw IllegalStateException("The transaction was rolled back: a call in it failed")
        }
        try {
            exec(database.connection, "COMMIT")
        } finally {
            if (database.connection.inTransaction()) exec(database.connection, "ROLLBACK")
            database.transaction = 0
        }
    }

    private fun rollback(database: Database, transaction: Long) {
        // A transaction that has ended, such as one rolled back after a reload, has nothing to undo.
        if (transaction != 0L && transaction == database.transaction) endWithoutCommit(database)
    }

    /** Compiles a statement of the plugin's, which may not control transactions. */
    private fun prepare(connection: SQLiteConnection, sql: String): SQLiteStatement {
        require(!TRANSACTION_CONTROL.matcher(sql).lookingAt()) { "Use the database's transaction methods instead of ${sql.trim()}" }
        return connection.prepare(sql)
    }

    private fun query(connection: SQLiteConnection, sql: String, params: Array<Any?>): Array<Any> =
        prepare(connection, sql).use { statement ->
            bind(statement, params)
            val columns = Array(statement.getColumnCount()) { statement.getColumnName(it) }
            val rows = ArrayList<Array<Any?>>()
            while (statement.step()) rows.add(Array(columns.size) { value(statement, it) })
            arrayOf(columns, rows.toTypedArray())
        }

    /** Runs the statements in a transaction of their own. */
    private fun execute(connection: SQLiteConnection, sql: Array<String>, args: Array<Array<Any?>>): Double {
        exec(connection, "BEGIN IMMEDIATE")
        var committed = false
        try {
            val changes = run(connection, sql, args)
            exec(connection, "COMMIT")
            committed = true
            return changes
        } finally {
            if (!committed && connection.inTransaction()) exec(connection, "ROLLBACK")
        }
    }

    private fun run(connection: SQLiteConnection, sql: Array<String>, args: Array<Array<Any?>>): Double {
        val before = totalChanges(connection)
        for (i in sql.indices) {
            prepare(connection, sql[i]).use { compiled ->
                bind(compiled, args[i])
                @Suppress("ControlFlowWithEmptyBody")
                while (compiled.step()) {
                    // A statement that returns rows, such as a PRAGMA, runs to its end.
                }
            }
        }
        return (totalChanges(connection) - before).toDouble()
    }

    private fun totalChanges(connection: SQLiteConnection): Long = connection.prepare("SELECT total_changes()").use { statement ->
        statement.step()
        statement.getLong(0)
    }

    private fun bind(statement: SQLiteStatement, params: Array<Any?>) {
        params.forEachIndexed { i, param ->
            val index = i + 1
            when (param) {
                null -> statement.bindNull(index)
                is Boolean -> statement.bindLong(index, if (param) 1 else 0)
                is Number -> {
                    val number = param.toDouble()
                    if (number == Math.rint(number) && abs(number) < MAX_SAFE_INTEGER) {
                        statement.bindLong(index, number.toLong())
                    } else {
                        statement.bindDouble(index, number)
                    }
                }
                is String -> statement.bindText(index, param)
                is ByteArray -> statement.bindBlob(index, param)
                else -> throw IllegalArgumentException("Cannot bind ${param.javaClass.simpleName} to parameter $index")
            }
        }
    }

    private fun value(statement: SQLiteStatement, column: Int): Any? = when (statement.getColumnType(column)) {
        SQLITE_DATA_NULL -> null
        // JavaScript's numbers are doubles.
        SQLITE_DATA_INTEGER -> statement.getLong(column).toDouble()
        SQLITE_DATA_FLOAT -> statement.getDouble(column)
        SQLITE_DATA_BLOB -> statement.getBlob(column)
        else -> statement.getText(column)
    }
}
