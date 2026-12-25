package app.morphe.extension.shared.patches.privacy

import android.content.ContentProvider
import android.content.ContentResolver
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.Binder
import android.os.ParcelFileDescriptor
import android.provider.MediaStore.MediaColumns
import android.provider.OpenableColumns
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.Utils
import java.io.File
import java.io.FileNotFoundException

/**
 * Hands apps the clean copy behind a [CleanShareUri]. It is not exported: an app can only open the
 * addresses a share gave it. When a copy cannot be made the read fails, because sending the photo
 * as it is would give away what the user asked to keep.
 */
class CleanShareProvider : ContentProvider() {
    private val copies by lazy { CleanCopies(File(context!!.cacheDir, CleanCopies.DIRECTORY)) }

    override fun onCreate(): Boolean = true

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        val address = CleanShareUri.parse(uri)
        if (mode != "r" || address == null) throw FileNotFoundException()
        return asPhotos { resolver ->
            val copy =
                try {
                    copyOf(resolver, address)
                } catch (@Suppress("TooGenericExceptionCaught") failure: Exception) {
                    refuse(failure)
                }
            if (copy != null) {
                ParcelFileDescriptor.open(copy, ParcelFileDescriptor.MODE_READ_ONLY)
            } else {
                resolver.openFileDescriptor(address.original, "r") ?: throw FileNotFoundException()
            }
        }
    }

    override fun getType(uri: Uri): String? =
        CleanShareUri.parse(uri)?.let { address -> asPhotos { it.getType(address.original) } }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor? {
        val address = CleanShareUri.parse(uri) ?: return null
        val columns =
            projection?.takeIf { it.isNotEmpty() }
                ?: arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)
        return asPhotos { resolver ->
            val row = columns.map { column ->
                when (column) {
                    // The size of what will be read, which is not the original's.
                    OpenableColumns.SIZE ->
                        runCatching { copyOf(resolver, address)?.length() }
                            .map { it ?: original(resolver, address, column)?.toLongOrNull() }
                            .getOrNull()
                    // Any other column could name the original's place or path.
                    in TOLD -> original(resolver, address, column)
                    else -> null
                }
            }
            MatrixCursor(columns, 1).apply { addRow(row) }
        }
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri =
        throw UnsupportedOperationException()

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?,
    ): Int = throw UnsupportedOperationException()

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException()

    private fun copyOf(resolver: ContentResolver, address: CleanShareUri): File? =
        copies.copyOf(
            address.share,
            address.original.toString(),
            resolver.getType(address.original),
        ) {
            resolver.openInputStream(address.original) ?: throw FileNotFoundException()
        }

    private fun original(resolver: ContentResolver, address: CleanShareUri, column: String) =
        runCatching {
                resolver.query(address.original, arrayOf(column), null, null, null)?.use {
                    if (it.moveToFirst()) it.getString(0) else null
                }
            }
            .getOrNull()

    private fun refuse(failure: Exception): Nothing {
        Logger.printException({ "Share privacy: a photo could not be cleaned, not sent" }, failure)
        Utils.showToastLong(
            "Not sent: this photo's details could not be removed. To send it as it is, turn off " +
                "Share privacy in Morphe Settings."
        )
        throw FileNotFoundException("Could not remove the photo's details")
    }

    /** Runs [body] with Photos' own access: the calling app has none to the original. */
    private fun <T> asPhotos(body: (ContentResolver) -> T): T {
        val caller = Binder.clearCallingIdentity()
        try {
            return body(context!!.contentResolver)
        } finally {
            Binder.restoreCallingIdentity(caller)
        }
    }

    private companion object {
        val TOLD =
            setOf(
                OpenableColumns.DISPLAY_NAME,
                MediaColumns.MIME_TYPE,
                MediaColumns.WIDTH,
                MediaColumns.HEIGHT,
                "orientation",
                "duration",
            )
    }
}
