package app.crack.extension

import android.content.ComponentName
import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.IOException
import java.io.OutputStream

/**
 * Saves what a script made where the user finds it: the device's Download
 * folder, which the Files app shows. It is what a download is to a script in a browser.
 */
internal object DownloadMethods {
    /** A saved file: where it is, for showing to the user, and its content URI, which other apps can be let read. */
    class Saved(val place: String, val uri: Uri)

    /** Saves text as a UTF-8 file, as [save] does. */
    fun saveText(name: String, text: String, mimeType: String): Saved {
        val bytes = text.encodeToByteArray()
        return save(name, mimeType) { it.write(bytes) }
    }

    /** Saves a copy of [source], as [save] does, and then deletes it. */
    fun moveFile(source: File, name: String, mimeType: String): Saved {
        val saved = source.inputStream().use { input -> save(name, mimeType) { input.copyTo(it) } }
        source.delete()
        return saved
    }

    /**
     * Opens a file in an app for its type, which Android asks for when there are several. Android's own
     * HTML Viewer is not among them: it runs no JavaScript, which the pages plugins save need.
     */
    fun open(uri: Uri, mimeType: String) {
        val view = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, mimeType)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        val htmlViewer = ComponentName("com.android.htmlviewer", "com.android.htmlviewer.HTMLViewerActivity")
        start(Intent.createChooser(view, null).putExtra(Intent.EXTRA_EXCLUDE_COMPONENTS, arrayOf(htmlViewer)))
    }

    /** Opens Android's share sheet with a file. */
    fun share(uri: Uri, mimeType: String) {
        val send = Intent(Intent.ACTION_SEND)
            .setType(mimeType)
            .putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        start(Intent.createChooser(send, null))
    }

    private fun start(intent: Intent) = ScriptLoader.context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))

    /**
     * Saves what [write] writes as a file named [name].
     * The MIME type must match the name's extension: MediaStore adds the type's extension to a name
     * whose own does not match it, so "pack.json" saved as text/plain becomes "pack.json.txt".
     *
     * From Android 10 on the file goes to the shared Download folder through MediaStore, which
     * needs no permission and gives a file another name when its name is taken. Older versions need
     * a storage permission for that folder, so there the file goes to the app's own Download
     * folder on shared storage, replacing a file of the same name.
     */
    private fun save(name: String, mimeType: String, write: (OutputStream) -> Unit): Saved {
        val context = ScriptLoader.context

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            val directory = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                ?: throw IOException("Shared storage is not available")
            val file = File(directory, name)
            file.outputStream().use(write)
            return Saved(file.path, sharedStorageUri(file))
        }

        val resolver = context.contentResolver
        val values = ContentValues()
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, name)
        values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
        // Pending hides the file from other apps until it is whole.
        values.put(MediaStore.MediaColumns.IS_PENDING, 1)
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: throw IOException("Cannot create $name in the Download folder")
        try {
            (resolver.openOutputStream(uri) ?: throw IOException("Cannot write $name")).use(write)
            values.clear()
            values.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            throw e
        }

        val savedName = resolver.query(uri, arrayOf(MediaStore.MediaColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
        return Saved("${Environment.DIRECTORY_DOWNLOADS}/${savedName ?: name}", uri)
    }

    /**
     * The URI of a file on shared storage in the FileProvider of Crack's react-native-webview, whose
     * path "shared" is all of that storage. Built by hand, since Crack's FileProvider class is renamed.
     */
    private fun sharedStorageUri(file: File): Uri {
        @Suppress("DEPRECATION")
        val path = file.relativeTo(Environment.getExternalStorageDirectory()).path
        return Uri.Builder()
            .scheme("content")
            .authority("${ScriptLoader.context.packageName}.fileprovider")
            .appendPath("shared")
            .appendEncodedPath(Uri.encode(path, "/"))
            .build()
    }
}
