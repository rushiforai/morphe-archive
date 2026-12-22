package app.crack.extension

import android.content.ContentValues
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.IOException

/**
 * Saves what a script made where the user finds it: the device's Download
 * folder, which the Files app shows. It is what a download is to a script in a browser.
 */
internal object DownloadMethods {
    /**
     * Saves text as a UTF-8 file named [name] and returns where it is, for showing to the user.
     * The MIME type must match the name's extension: MediaStore adds the type's extension to a name
     * whose own does not match it, so "pack.json" saved as text/plain becomes "pack.json.txt".
     *
     * From Android 10 on the file goes to the shared Download folder through MediaStore, which
     * needs no permission and gives a file another name when its name is taken. Older versions need
     * a storage permission for that folder, so there the file goes to the app's own Download
     * folder on shared storage, replacing a file of the same name.
     */
    fun saveText(name: String, text: String, mimeType: String): String {
        val bytes = text.encodeToByteArray()
        val context = ScriptLoader.context

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            val directory = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                ?: throw IOException("Shared storage is not available")
            val file = File(directory, name)
            file.writeBytes(bytes)
            return file.path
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
            (resolver.openOutputStream(uri) ?: throw IOException("Cannot write $name")).use { it.write(bytes) }
            values.clear()
            values.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } catch (e: IOException) {
            resolver.delete(uri, null, null)
            throw e
        } catch (e: RuntimeException) {
            resolver.delete(uri, null, null)
            throw e
        }

        val savedName = resolver.query(uri, arrayOf(MediaStore.MediaColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
        return "${Environment.DIRECTORY_DOWNLOADS}/${savedName ?: name}"
    }
}
