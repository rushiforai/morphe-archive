package app.morphe.extension.shared.patches.toolkit

import android.annotation.TargetApi
import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import app.morphe.extension.shared.Logger

/**
 * Moves a local original into Android's own trash (kept about 30 days, restorable from the
 * gallery), never deletes it. Android lets an app trash files it did not create with All files
 * access, or through a request that Media management access answers without asking.
 */
internal object LocalOriginalTrash {
    sealed interface Outcome {
        data object Trashed : Outcome

        data object AlreadyTrashed : Outcome

        /** No MediaStore row: the file is gone, or was never a media file. */
        data object NotFound : Outcome

        data object NeedsPermission : Outcome

        data object Unsupported : Outcome

        data class Failed(val reason: String) : Outcome
    }

    /** Where a local original stands, as MediaStore records it. */
    enum class Standing {
        ON_DEVICE,
        IN_ANDROID_TRASH,
        GONE,
    }

    private class Row(val uri: Uri, val bytes: Long, val trashed: Boolean)

    @TargetApi(Build.VERSION_CODES.R)
    @Suppress("DEPRECATION")
    private fun projection(): Array<String> =
        arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.IS_TRASHED,
            MediaStore.MediaColumns.DATA,
        )

    /** True when this app holds the "Media management apps" access (Android 12 and later). */
    @TargetApi(Build.VERSION_CODES.S)
    private fun canManage(context: Context): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            runCatching { MediaStore.canManageMedia(context) }.getOrDefault(false)

    /** True when a local original can be trashed: the dialogs promise it only then. */
    fun allowed(context: Context): Boolean = hasAllFilesAccess() || canManage(context)

    private fun hasAllFilesAccess(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && Environment.isExternalStorageManager()

    /** The size of the live local file, or null when MediaStore has no live row for it. */
    fun currentBytes(context: Context, location: String): Long? =
        find(context, location)?.takeIf { !it.trashed }?.bytes

    fun standing(context: Context, location: String): Standing {
        val row = find(context, location) ?: return Standing.GONE
        return if (row.trashed) Standing.IN_ANDROID_TRASH else Standing.ON_DEVICE
    }

    fun trash(context: Context, location: String): Outcome {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            return Outcome.Unsupported
        }
        val row = find(context, location) ?: return Outcome.NotFound
        if (row.trashed) {
            return Outcome.AlreadyTrashed
        }
        // Without either access the dialogs said the file stays, so it does.
        if (!allowed(context)) {
            return Outcome.NeedsPermission
        }
        val direct = trashDirectly(context, row.uri)
        if (direct == null) {
            return confirmed(context, row.uri, "update")
        }
        Logger.printInfo { "Direct trash of a local original refused: $direct" }
        if (!canManage(context)) {
            return Outcome.NeedsPermission
        }
        val requested = trashByRequest(context, row.uri)
        return if (requested == null) {
            confirmed(context, row.uri, "trash request")
        } else {
            Outcome.Failed("update refused ($direct); trash request failed ($requested)")
        }
    }

    // Null on success, otherwise why not.
    @TargetApi(Build.VERSION_CODES.R)
    @Suppress("TooGenericExceptionCaught")
    private fun trashDirectly(context: Context, uri: Uri): String? =
        try {
            val values = ContentValues().apply { put(MediaStore.MediaColumns.IS_TRASHED, 1) }
            val rows = context.contentResolver.update(uri, values, null, null)
            if (rows == 1) null else "update changed $rows rows"
        } catch (t: Throwable) {
            "${t.javaClass.simpleName}: ${t.message}"
        }

    @TargetApi(Build.VERSION_CODES.R)
    @Suppress("TooGenericExceptionCaught")
    private fun trashByRequest(context: Context, uri: Uri): String? =
        try {
            MediaStore.createTrashRequest(context.contentResolver, listOf(uri), true)
                .send()
            null
        } catch (t: Throwable) {
            "${t.javaClass.simpleName}: ${t.message}"
        }

    // Asked for by row, which keeps its id: Android renames the file as it trashes it. A request is
    // carried out by another process, a moment after it is sent.
    private fun seenTrashed(context: Context, row: Uri): Boolean {
        repeat(CONFIRM_TRIES) {
            if (find(context, row.toString())?.trashed == true) return true
            Thread.sleep(CONFIRM_POLL_MS)
        }
        return find(context, row.toString())?.trashed == true
    }

    // A call that returns is not proof: the row is read again.
    private fun confirmed(context: Context, row: Uri, how: String): Outcome =
        if (seenTrashed(context, row)) {
            Outcome.Trashed
        } else {
            Outcome.Failed("the $how returned but the file is still not in Android's trash")
        }

    @TargetApi(Build.VERSION_CODES.R)
    @Suppress("TooGenericExceptionCaught")
    private fun find(context: Context, location: String): Row? =
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) null else lookUp(context, location)

    @TargetApi(Build.VERSION_CODES.R)
    @Suppress("TooGenericExceptionCaught")
    private fun lookUp(context: Context, location: String): Row? =
        try {
            if (location.startsWith(CONTENT_SCHEME)) {
                query(context, Uri.parse(location), null, null) { true }
            } else {
                byPath(context, "=", location) { it == location }
                    ?: byPath(context, "LIKE", LocalOriginalTrashPolicy.trashedPattern(location)) {
                        LocalOriginalTrashPolicy.isTrashedNameOf(location, it)
                    }
            }
        } catch (t: Throwable) {
            Logger.printException({ "Could not look up a local original" }, t)
            null
        }

    @TargetApi(Build.VERSION_CODES.R)
    @Suppress("DEPRECATION")
    private fun byPath(
        context: Context,
        operator: String,
        path: String,
        accept: (String) -> Boolean,
    ): Row? =
        query(
            context,
            MediaStore.Files.getContentUri("external"),
            "${MediaStore.MediaColumns.DATA} $operator ?",
            arrayOf(path),
            accept,
        )

    // The first row whose path [accept] takes.
    @TargetApi(Build.VERSION_CODES.R)
    private fun query(
        context: Context,
        uri: Uri,
        selection: String?,
        args: Array<String>?,
        accept: (String) -> Boolean,
    ): Row? {
        val extras =
            Bundle().apply {
                putInt(MediaStore.QUERY_ARG_MATCH_TRASHED, MediaStore.MATCH_INCLUDE)
                if (selection != null) {
                    putString(ContentResolver.QUERY_ARG_SQL_SELECTION, selection)
                    putStringArray(
                        ContentResolver.QUERY_ARG_SQL_SELECTION_ARGS,
                        args,
                    )
                }
            }
        return context.contentResolver.query(uri, projection(), extras, null)?.use { c ->
            var row: Row? = null
            while (row == null && c.moveToNext()) {
                if (accept(c.getString(PATH_COLUMN).orEmpty())) {
                    val rowUri =
                        if (selection == null) uri
                        else ContentUris.withAppendedId(uri, c.getLong(0))
                    row = Row(rowUri, c.getLong(1), c.getInt(2) == 1)
                }
            }
            row
        }
    }

    private const val CONTENT_SCHEME = "content://"
    private const val PATH_COLUMN = 3
    private const val CONFIRM_TRIES = 10
    private const val CONFIRM_POLL_MS = 300L
}
