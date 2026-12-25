package app.morphe.extension.shared.requests

import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.system.ErrnoException
import android.system.Os
import android.system.OsConstants
import android.util.Base64
import app.morphe.extension.shared.Logger
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream
import java.security.SecureRandom

/**
 * Publishes complete files without exposing partial downloads or overwriting files, and returns the
 * file each one was saved as.
 */
object MediaExport {
    private const val EXPORT_FOLDER = "GooglePhotos_Export"
    private const val RELATIVE_PATH = "Pictures/$EXPORT_FOLDER"
    private const val UNIQUE_ID_BYTES = 6
    private const val MAX_NAME_ATTEMPTS = 10_000
    private const val MILLIS_PER_SECOND = 1000L
    private const val OWNER_READ_WRITE = 0b110_000_000 // rw-------
    private val UNIQUE_ID_RANDOM = SecureRandom()

    fun interface StreamWriter {
        @Throws(Exception::class) fun writeTo(out: OutputStream)
    }

    @JvmStatic
    @Throws(Exception::class)
    fun publish(
        context: Context,
        source: File,
        name: String?,
        mime: String?,
        captureMillis: Long,
    ): File =
        publishStream(context, name, mime, captureMillis) { out ->
            source.inputStream().use { it.copyTo(out) }
        }

    @JvmStatic
    @Throws(Exception::class)
    fun publishStream(
        context: Context,
        name: String?,
        mime: String?,
        captureMillis: Long,
        writer: StreamWriter,
    ): File {
        val uniqueName = withUniqueId(ExportSafety.filename(name))
        val resolvedMime = ExportSafety.resolveMimeType(uniqueName, mime)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            publishToMediaStore(
                context,
                ExportTarget(uniqueName, resolvedMime, captureMillis),
                writer,
            )
        } else {
            publishToPictures(uniqueName, captureMillis, writer)
        }
    }

    private data class ExportTarget(val name: String, val mime: String, val captureMillis: Long)

    private fun withUniqueId(name: String): String {
        val dot = name.lastIndexOf('.')
        val base = if (dot > 0) name.substring(0, dot) else name
        val extension = if (dot > 0) name.substring(dot) else ""
        val id = ByteArray(UNIQUE_ID_BYTES).also(UNIQUE_ID_RANDOM::nextBytes)
        val flags = Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP
        return base + "_" + Base64.encodeToString(id, flags) + extension
    }

    private fun publishToMediaStore(
        context: Context,
        target: ExportTarget,
        writer: StreamWriter,
    ): File {
        val resolver = context.contentResolver
        val collection =
            if (target.mime.startsWith("video/")) {
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            } else {
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            }
        val uri: Uri =
            resolver.insert(collection, pendingValues(target))
                ?: throw IOException("EXPORT_CREATE_FAILED")
        runCatching { writeAndCommit(resolver, uri, target, writer) }
            .onFailure { resolver.delete(uri, null, null) }
            .getOrThrow()
        // The unique id keeps the name free, but MediaStore still changes one whose extension it
        // does not match to the type, and a copy looked for at the wrong path counts as deleted.
        val file =
            storedFile(resolver, uri) ?: File(picturesDirectory(), "$EXPORT_FOLDER/${target.name}")
        restoreCaptureDate(resolver, uri, file, target.captureMillis)
        return file
    }

    @Suppress("DEPRECATION")
    private fun storedFile(resolver: ContentResolver, uri: Uri): File? =
        runCatching {
                resolver.query(uri, arrayOf(MediaStore.MediaColumns.DATA), null, null, null)?.use {
                    if (it.moveToFirst()) it.getString(0) else null
                }
            }
            .getOrNull()
            ?.takeIf { it.isNotEmpty() }
            ?.let(::File)

    private fun writeAndCommit(
        resolver: ContentResolver,
        uri: Uri,
        target: ExportTarget,
        writer: StreamWriter,
    ) {
        (resolver.openOutputStream(uri) ?: throw IOException("EXPORT_WRITE_FAILED")).use {
            writer.writeTo(it)
            it.flush()
        }
        // The dates go in with the commit: the file was only just written, so MediaStore would
        // otherwise date it with the moment of writing as it scans the committed file.
        val committed =
            ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
                putCaptureDates(this, target.captureMillis)
            }
        if (resolver.update(uri, committed, null, null) != 1) {
            throw IOException("EXPORT_COMMIT_FAILED")
        }
    }

    /**
     * Puts the capture date on the committed file itself and on its MediaStore row once more. The
     * file was written just now, so its modified time is now, and Photos dates a file with no
     * embedded date by that. Best effort: the export is already saved, so a failure here must not
     * discard it.
     */
    private fun restoreCaptureDate(
        resolver: ContentResolver,
        uri: Uri,
        file: File,
        captureMillis: Long,
    ) {
        if (captureMillis <= 0L) return
        val fileDated = runCatching { file.setLastModified(captureMillis) }.getOrDefault(false)
        val rowDated =
            runCatching {
                    val dates = ContentValues().also { putCaptureDates(it, captureMillis) }
                    resolver.update(uri, dates, null, null) == 1
                }
                .getOrDefault(false)
        Logger.printInfo { "Export date restored: file=$fileDated, mediaStore=$rowDated" }
    }

    private fun putCaptureDates(values: ContentValues, captureMillis: Long) {
        if (captureMillis <= 0L) return
        values.put(MediaStore.MediaColumns.DATE_TAKEN, captureMillis)
        values.put(MediaStore.MediaColumns.DATE_MODIFIED, captureMillis / MILLIS_PER_SECOND)
        values.put(MediaStore.MediaColumns.DATE_ADDED, captureMillis / MILLIS_PER_SECOND)
    }

    private fun pendingValues(target: ExportTarget) =
        ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, target.name)
            put(MediaStore.MediaColumns.MIME_TYPE, target.mime)
            put(MediaStore.MediaColumns.RELATIVE_PATH, RELATIVE_PATH)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
            putCaptureDates(this, target.captureMillis)
        }

    private fun publishToPictures(name: String, captureMillis: Long, writer: StreamWriter): File {
        val dir = exportDirectory()
        val (target, fd) =
            (0 until MAX_NAME_ATTEMPTS).firstNotNullOfOrNull { attempt ->
                val file = File(dir, if (attempt == 0) name else "${attempt}_$name")
                createExclusive(file)?.let { file to it }
            } ?: throw IOException("EXPORT_NAME_EXHAUSTED")
        runCatching {
                FileOutputStream(fd).use {
                    writer.writeTo(it)
                    it.flush()
                }
            }
            .onFailure { target.delete() }
            .getOrThrow()
        // Before Android 10 there is no MediaStore row to date; the file time is all Photos has.
        if (captureMillis > 0L) {
            target.setLastModified(captureMillis)
        }
        return target
    }

    private fun exportDirectory(): File {
        val pictures = picturesDirectory()
        val dir = File(pictures, EXPORT_FOLDER)
        if (!dir.mkdirs() && !dir.isDirectory) throw IOException("EXPORT_CREATE_FAILED")
        if (dir.canonicalFile.parentFile != pictures) throw IOException("EXPORT_PATH_BLOCKED")
        return dir
    }

    private fun picturesDirectory(): File =
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).canonicalFile

    // Null when the name is taken; O_EXCL makes the check and the create one step.
    private fun createExclusive(file: File) =
        try {
            Os.open(
                file.path,
                OsConstants.O_WRONLY or
                    OsConstants.O_CREAT or
                    OsConstants.O_EXCL or
                    OsConstants.O_NOFOLLOW,
                OWNER_READ_WRITE,
            )
        } catch (e: ErrnoException) {
            if (e.errno != OsConstants.EEXIST) throw e
            null
        }
}
