package app.morphe.extension.shared.diagnostics

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Saving, sharing and copying finished reports. The file functions block: run them off-thread. */
internal object ReportActions {
    private const val DOWNLOADS_SUBDIR = "Morphe"
    private val SHARE_FILE_MAX_AGE_MS = TimeUnit.DAYS.toMillis(1)

    /** Writes [text] to Downloads/Morphe and returns the path shown to the user. */
    fun saveToDownloads(
        context: Context,
        fileName: String,
        format: ReportFormat,
        text: String,
    ): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            saveWithMediaStore(context, fileName, format, text)
        } else {
            saveToPublicDirectory(fileName, text)
        }
        return "Downloads/$DOWNLOADS_SUBDIR/$fileName"
    }

    /** Writes [text] to a fresh share file and returns its content URI for [DiagnosticProvider]. */
    fun writeShareFile(context: Context, format: ReportFormat, text: String): Uri {
        val dir = File(context.cacheDir, ShareReports.DIRECTORY).apply { mkdirs() }
        val cutoff = System.currentTimeMillis() - SHARE_FILE_MAX_AGE_MS
        dir.listFiles().orEmpty().filter { it.lastModified() < cutoff }.forEach { it.delete() }
        val file = File.createTempFile(ShareReports.PREFIX, format.extension, dir)
        file.writeText(text)
        return Uri.Builder()
            .scheme("content")
            .authority(context.packageName + ShareReports.AUTHORITY_SUFFIX)
            .appendPath(file.name)
            .build()
    }

    fun shareIntent(uri: Uri, format: ReportFormat, subject: String): Intent {
        val send =
            Intent(Intent.ACTION_SEND).apply {
                type = format.mimeType
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        return Intent.createChooser(send, "Share diagnostics")
    }

    fun copy(context: Context, text: String) {
        val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText("Morphe diagnostics", text))
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun saveWithMediaStore(
        context: Context,
        fileName: String,
        format: ReportFormat,
        text: String,
    ) {
        val values =
            ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, format.mimeType)
                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DOWNLOADS + "/" + DOWNLOADS_SUBDIR,
                )
            }
        val resolver = context.contentResolver
        val uri =
            resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: throw IOException("Downloads refused the file")
        val stream = resolver.openOutputStream(uri) ?: throw IOException("Cannot open $fileName")
        stream.use { it.write(text.toByteArray()) }
    }

    @Suppress("DEPRECATION") // the public Downloads directory is how API < 29 saves there
    private fun saveToPublicDirectory(fileName: String, text: String) {
        val downloads =
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val dir = File(downloads, DOWNLOADS_SUBDIR).apply { mkdirs() }
        File(dir, fileName).writeText(text)
    }
}
