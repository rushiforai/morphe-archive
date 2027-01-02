package tw.pamogug.manager.settings

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import tw.pamogug.core.DetoursContract
import tw.pamogug.core.Packages
import tw.pamogug.core.PointsContract
import tw.pamogug.core.SettingsContract
import tw.pamogug.core.TapsContract
import tw.pamogug.core.VehicleClass
import tw.pamogug.manager.detour.Detour
import tw.pamogug.manager.detour.DetourNotification
import tw.pamogug.manager.graph
import tw.pamogug.manager.points.PointFile
import tw.pamogug.manager.points.PointUpdateJob
import tw.pamogug.manager.taps.Tap
import tw.pamogug.manager.taps.TapJob
import androidx.core.net.toUri
import java.io.FileNotFoundException
import java.io.IOException

/** Exported, and read-only but for what the patched Maps has to tell: [SettingsContract], [TapsContract] and [DetoursContract] describe what it gets and gives. */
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

    /** Null if it is not kept, which Maps need not know the reason of. */
    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        if (callingPackage != Packages.PATCHED_MAPS) readOnly()
        if (uri.path == DetoursContract.URI.toUri().path) return detour(uri, values)
        if (uri.path != TapsContract.URI.toUri().path) readOnly()
        val graph = context!!.graph
        if (values == null || !graph.settings.settings.value.roadReports) return null
        val tap = Tap.of(
            values.getAsString(TapsContract.ANSWER), values.getAsString(TapsContract.POINT), values.getAsDouble(TapsContract.LAT),
            values.getAsDouble(TapsContract.LNG), values.getAsInteger(TapsContract.HEADING), values.getAsString(TapsContract.KIND),
        )
        if (tap == null || !graph.taps.put(tap)) return null
        TapJob.schedule(context!!)
        return uri
    }

    private fun detour(uri: Uri, values: ContentValues?): Uri? {
        if (values == null || context!!.graph.settings.settings.value.vehicle != VehicleClass.LARGE) return null
        val detour = Detour.of(
            values.getAsString(DetoursContract.ROADS), values.getAsString(DetoursContract.HOW),
            values.getAsInteger(DetoursContract.SECONDS), values.getAsInteger(DetoursContract.METRES),
        ) ?: return null
        DetourNotification.show(context!!, detour)
        return uri
    }

    override fun update(uri: Uri, values: ContentValues?, selection: String?, args: Array<String>?): Int = readOnly()
    override fun delete(uri: Uri, selection: String?, args: Array<String>?): Int = readOnly()

    private fun readOnly(): Nothing = throw SecurityException("Settings can only be changed in the app itself")
}
