package app.morphe.extension.shared.patches

import android.content.Context
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.Utils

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
        Logger.printInfo { "Upload photos only: excluding videos from backup queue query" }
        return "$whereClause AND $column != $MEDIA_TYPE_VIDEO"
    }
}
