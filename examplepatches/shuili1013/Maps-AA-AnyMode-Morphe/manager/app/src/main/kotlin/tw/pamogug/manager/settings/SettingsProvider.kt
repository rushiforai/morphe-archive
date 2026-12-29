package tw.pamogug.manager.settings

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import tw.pamogug.core.Packages
import tw.pamogug.core.PointsContract
import tw.pamogug.core.SettingsContract
import tw.pamogug.manager.graph
import tw.pamogug.manager.points.PointFile
import tw.pamogug.manager.points.PointUpdateJob
import androidx.core.net.toUri
import java.io.FileNotFoundException
import java.io.IOException

/** Read-only and exported: [SettingsContract] describes what the patched Maps gets from it. */
class SettingsProvider : ContentProvider() {
    override fun onCreate() = true

    /** Always every row with all columns; the arguments cannot select anything. */
    override fun query(uri: Uri, projection: Array<String>?, selection: String?, args: Array<String>?, sort: String?): Cursor? {
        val contract = SettingsContract.URI.toUri()
        if (uri.path == PointsContract.URI.toUri().path) return points(uri)
        if (uri.path != contract.path) return null
        val rows = context!!.graph.settings.settings.value.rows()
        return MatrixCursor(arrayOf(SettingsContract.COLUMN_KEY, SettingsContract.COLUMN_VALUE), rows.size).apply {
            rows.forEach { (key, value) -> addRow(arrayOf(key, value)) }
            setNotificationUri(context!!.contentResolver, contract)
        }
    }

    private fun points(uri: Uri): Cursor? {
        val store = context!!.graph.points
        val held = store.held() ?: return null
        // The others only look.
        if (callingPackage == Packages.PATCHED_MAPS) store.taken(uri.getQueryParameter(PointsContract.HAVE).orEmpty())
        PointUpdateJob.schedule(context!!)
        return MatrixCursor(
            arrayOf(
                PointsContract.COLUMN_LAYER, PointsContract.COLUMN_VERSION, PointsContract.COLUMN_MADE,
                PointsContract.COLUMN_HASH, PointsContract.COLUMN_BYTES, PointsContract.COLUMN_COUNT,
            ),
            2,
        ).apply {
            for ((layer, file) in listOf(PointsContract.LAYER_OFFICIAL to held, PointsContract.LAYER_COMMUNITY to store.community)) {
                if (file != null) addRow(arrayOf<Any>(layer, PointFile.VERSION, file.made, file.hash, file.bytes.size, file.count))
            }
            setNotificationUri(context!!.contentResolver, PointsContract.URI.toUri())
        }
    }

    /**
     * The file of a layer. Everything in these two is public, so whoever asks gets it. A layer with the user's
     * own points must not be served like this: its check belongs here and in [points], and has to compare the signing
     * certificate of [getCallingPackage] with the one Maps was patched with, since any app can take that name.
     */
    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        if (mode != "r") readOnly()
        val held = when (uri.path) {
            "${PointsContract.URI.toUri().path}/${PointsContract.LAYER_OFFICIAL}" -> context!!.graph.points.held()
            "${PointsContract.URI.toUri().path}/${PointsContract.LAYER_COMMUNITY}" -> context!!.graph.points.community
            else -> null
        }
        if (held == null) throw FileNotFoundException(uri.path)
        return openPipeHelper(uri, "application/octet-stream", null, held.bytes) { out, _, _, _, bytes ->
            // A reader that has had enough closes its end.
            try {
                ParcelFileDescriptor.AutoCloseOutputStream(out).use { it.write(bytes) }
            } catch (_: IOException) {
            }
        }
    }

    override fun getType(uri: Uri): String = "vnd.android.cursor.dir/vnd.${SettingsContract.AUTHORITY}"

    override fun insert(uri: Uri, values: ContentValues?): Uri = readOnly()
    override fun update(uri: Uri, values: ContentValues?, selection: String?, args: Array<String>?): Int = readOnly()
    override fun delete(uri: Uri, selection: String?, args: Array<String>?): Int = readOnly()

    private fun readOnly(): Nothing = throw SecurityException("Settings can only be changed in the app itself")
}
