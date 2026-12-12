package app.morphe.extension.shared.patches.toolkit

import android.app.Activity
import android.content.Context
import app.morphe.extension.shared.Logger

/**
 * The toolkit's view of Photos: its per-account databases and its obfuscated task and loader
 * classes. Each job lives in its own slice; this object keeps the names Java, Kotlin and the
 * patches call.
 */
object StorageScanner {
    class AccountInfo
    @JvmOverloads
    constructor(
        @JvmField val accountId: Int,
        @JvmField val accountName: String,
        @JvmField val dbPath: String,
        gaiaId: String? = "",
    ) {
        @JvmField val gaiaId: String = gaiaId.orEmpty()

        override fun toString(): String = accountName
    }

    /** One media row. Built positionally by Java and Kotlin callers, so the order is fixed. */
    // Eighteen columns of one row; callers pass them positionally.
    @Suppress("LongParameterList")
    class MediaItem(
        dedupKey: String?,
        @JvmField val mediaKey: String?,
        filename: String?,
        @JvmField val sizeBytes: Long,
        @JvmField val quotaBytes: Long,
        @JvmField val captureTimestamp: Long,
        remoteUrl: String?,
        @JvmField val trashTimestamp: Long,
        @JvmField val width: Int,
        @JvmField val height: Int,
        @JvmField val duration: Long,
        @JvmField val isArchived: Boolean,
        @JvmField val isFavorite: Boolean,
        @JvmField val isMicroVideo: Boolean,
        mimeType: String?,
        @JvmField val latitude: Double,
        @JvmField val longitude: Double,
        caption: String?,
    ) {
        @JvmField val dedupKey: String = dedupKey.orEmpty()
        @JvmField val filename: String = filename ?: "Unknown"
        @JvmField val remoteUrl: String = remoteUrl.orEmpty()
        @JvmField val mimeType: String = internMime(mimeType)
        @JvmField val caption: String = caption.orEmpty()

        fun isTrashed(): Boolean = trashTimestamp > 0
    }

    @JvmStatic
    fun getActiveAccount(context: Context): AccountInfo? = AccountDiscovery.active(context)

    @JvmStatic
    fun runTaskSync(context: Context?, task: Any?): Any? = PhotosTasks.runSync(context, task)

    @JvmStatic fun getTaskStatusCode(result: Any?): Int? = PhotosTasks.statusCode(result)

    @JvmStatic
    fun getServiceLocator(context: Context?, serviceClass: Class<*>?): Any? =
        PhotosTasks.service(context, serviceClass)

    @JvmStatic
    fun triggerOnlineSync(context: Context?, accountId: Int) =
        PhotosTasks.triggerOnlineSync(context, accountId)

    /**
     * Moves [items] to the server trash; each item Photos accepted, by dedup key, with the cloud
     * row the request went by.
     */
    @JvmStatic
    internal fun trashOriginals(
        context: Context,
        accountId: Int,
        items: List<MediaItem>,
    ): Map<String, OriginalRow> {
        val keys = RemoteKeys.resolve(context, accountId, items)
        return OnlineTrash.trash(context, accountId, items).trashedItems.associate { item ->
            item.dedupKey to (keys[item]?.let(OriginalRow::Server) ?: OriginalRow.ByDedupKey)
        }
    }

    @JvmStatic
    fun resolveLocalFilePath(account: AccountInfo?, dedupKey: String?): String? =
        LocalMediaPath.resolve(account, dedupKey)

    /**
     * Hooked into Photos' Locked Folder grid by the GmsCore Mars patch. Nothing queues a Locked
     * Folder unlock any more, so there is nothing to do here.
     */
    // The patch passes the activity; the hook must keep this signature.
    @Suppress("UnusedParameter")
    @JvmStatic
    fun onMarsGridActivityCreated(activity: Activity?) {
        Logger.printDebug { "Locked Folder opened; no unlock queued" }
    }
}

private val COMMON_MIME_TYPES =
    listOf(
        "image/jpeg",
        "image/png",
        "image/heic",
        "image/webp",
        "video/mp4",
        "video/quicktime",
    )

// Scans hold tens of thousands of items; share one String per MIME type.
private fun internMime(mime: String?): String =
    if (mime.isNullOrEmpty()) {
        ""
    } else {
        COMMON_MIME_TYPES.firstOrNull { it.equals(mime, ignoreCase = true) } ?: mime.intern()
    }
