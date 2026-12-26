package app.morphe.extension.shared.patches

import android.content.Context
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.Utils
import java.util.Locale

/**
 * "Upload photos only": appends a video exclusion to the automatic backup queue query, so folder,
 * quality and master backup settings apply unchanged and only videos stay local. Manual single-item
 * backup does not use this query.
 */
@Suppress("FunctionOnlyReturningConstant") // isPatchIncluded and getDefaultEnabled are patched
object PhotosOnlyBackupFilter {
    private const val PREFS = "morphe_settings"
    private const val ENABLED_KEY = "morphe_upload_photos_only"

    // Media type values in the local media tables (Photos 7.99): IMAGE 1, VIDEO 2, PHOTOSPHERE 3,
    // ANIMATION 4. Only videos are excluded; photospheres and animations are photos.
    private const val MEDIA_TYPE_VIDEO = 2

    // The backup queue's table mapping enum constants and their media-type columns.
    private val TYPE_COLUMNS =
        mapOf(
            "LOCAL_MEDIA" to "local_media.type",
            "LOCAL_PRIVATE_MEDIA" to "local_private_media.type",
            "LOCKED_FOLDER" to "account_local_locked_media.type",
        )

    @Volatile private var enabled: Boolean? = null

    // Set when a queue query starts building on this thread and taken when it returns, so
    // queries for different tables never mix columns.
    private val pendingTypeColumn = ThreadLocal<String>()

    @JvmStatic fun isPatchIncluded(): Boolean = false

    /** The setting's value until the user changes it, chosen at patch time. */
    @JvmStatic fun getDefaultEnabled(): Boolean = false

    @JvmStatic
    fun isEnabled(): Boolean =
        enabled
            ?: Utils.getContextOrNull()?.let { context ->
                runCatching {
                        context
                            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                            .getBoolean(ENABLED_KEY, getDefaultEnabled())
                    }
                    .getOrNull()
                    ?.also { enabled = it }
            }
            ?: getDefaultEnabled()

    @JvmStatic
    fun setEnabled(context: Context?, isEnabled: Boolean) {
        enabled = isEnabled
        if (context == null) return
        runCatching {
                context
                    .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(ENABLED_KEY, isEnabled)
                    .commit()
            }
            .onFailure { Logger.printException({ "Error saving upload photos only setting" }, it) }
    }

    /** Injection point: entry of the queue WHERE-clause builder, with its table mapping enum. */
    @JvmStatic
    fun onBackupQueryStart(tableMapping: Any?) {
        val column =
            runCatching { (tableMapping as? Enum<*>)?.name?.let(TYPE_COLUMNS::get) }
                .getOrNull()
                ?.takeIf { isEnabled() }
        if (column == null) pendingTypeColumn.remove() else pendingTypeColumn.set(column)
    }

    /** Injection point: the finished WHERE clause, just before the builder returns it. */
    @JvmStatic
    fun applyPhotosOnlyFilter(whereClause: String?): String? {
        val column = pendingTypeColumn.get()
        pendingTypeColumn.remove()
        if (whereClause == null || column == null || !isEnabled()) return whereClause
        val filtered = BackupQuery.excluding(whereClause, "$column != $MEDIA_TYPE_VIDEO")
        val shape = if (filtered.grouped) "grouped" else "plain"
        Logger.printInfo {
            "Upload photos only: excluding videos from backup queue query ($shape)"
        }
        return filtered.sql
    }
}

/** Adds a condition to a finished backup query. */
internal object BackupQuery {
    /** [grouped] tells whether what was there had to be put in brackets first. */
    data class Result(val sql: String, val grouped: Boolean)

    private const val WHERE = "WHERE"
    private const val OR = "OR"

    /**
     * [sql] with [condition] holding for every row. AND binds tighter than OR: added to "a OR b" as
     * it is, the condition would hold for b alone, so such alternatives are put in brackets. A
     * query without any at its outer level only gets the condition behind it.
     */
    fun excluding(sql: String, condition: String): Result {
        val words = outerWords(sql)
        val where = words.lastOrNull { it.second == WHERE }
        val from = where?.let { it.first + WHERE.length } ?: 0
        val alternatives = words.any { it.second == OR && it.first >= from }
        // Photos may put more behind it and count on the space it ended with.
        val end = if (sql.lastOrNull()?.isWhitespace() == true) " " else ""
        return if (alternatives) {
            val rest = sql.substring(from).trim()
            Result("${sql.substring(0, from)} ($rest) AND $condition$end".trimStart(), true)
        } else {
            Result("${sql.trimEnd()} AND $condition$end", false)
        }
    }

    /** The words outside brackets and quotes, in capitals, with where each starts. */
    private fun outerWords(sql: String): List<Pair<Int, String>> {
        val words = ArrayList<Pair<Int, String>>()
        var depth = 0
        var quote: Char? = null
        var start = -1
        sql.forEachIndexed { index, char ->
            val inWord = quote == null && depth == 0 && (char.isLetterOrDigit() || char in "_.")
            if (inWord && start < 0) start = index
            if (!inWord && start >= 0) {
                words.add(start to sql.substring(start, index).uppercase(Locale.ROOT))
                start = -1
            }
            when {
                quote != null -> if (char == quote) quote = null
                char == '\'' || char == '"' || char == '`' -> quote = char
                char == '(' -> depth++
                char == ')' -> depth--
            }
        }
        if (start >= 0) words.add(start to sql.substring(start).uppercase(Locale.ROOT))
        return words
    }
}
