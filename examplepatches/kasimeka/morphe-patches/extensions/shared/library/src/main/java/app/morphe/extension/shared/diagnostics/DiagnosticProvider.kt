package app.morphe.extension.shared.diagnostics

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import java.io.File
import java.io.FileNotFoundException

/** Read-only, URI-granted provider exposing generated reports from one cache directory. */
class DiagnosticProvider : ContentProvider() {
    override fun onCreate(): Boolean = true

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        if (mode != "r") {
            throw FileNotFoundException()
        }
        return ParcelFileDescriptor.open(resolve(uri), ParcelFileDescriptor.MODE_READ_ONLY)
    }

    override fun getType(uri: Uri): String = "text/plain"

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor? =
        runCatching { resolve(uri) }
            .map { file ->
                MatrixCursor(arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)).apply {
                    addRow(arrayOf<Any>(file.name, file.length()))
                }
            }
            .getOrNull()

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

    private fun resolve(uri: Uri): File {
        val name =
            uri.lastPathSegment?.takeIf {
                uri.pathSegments.size == 1 && ShareReports.isReportName(it)
            }
        val cacheDir = context?.cacheDir
        if (name == null || cacheDir == null) {
            throw FileNotFoundException()
        }
        val dir = File(cacheDir, ShareReports.DIRECTORY)
        val file = File(dir, name)
        val insideDir =
            runCatching { file.canonicalFile.parentFile == dir.canonicalFile }.getOrDefault(false)
        if (!insideDir) {
            throw FileNotFoundException()
        }
        return file
    }
}
