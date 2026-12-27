package com.turboready.share

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import com.turboready.core.TurboStateContract

/**
 * Read-only, one-row view of the current state: content://com.turboready.state/current.
 * Guarded by the READ_STATE permission (manifest). Returns an empty cursor when nothing was published yet
 * (e.g. the service is not running) – the consumer then leaves the music metadata alone.
 */
class StateProvider : ContentProvider() {
    override fun onCreate() = true

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?, args: Array<out String>?, sort: String?): Cursor {
        val c = MatrixCursor(TurboStateContract.COLUMNS)
        val p = StatePublisher.latest ?: return c
        val m = p.toMap()
        c.addRow(TurboStateContract.COLUMNS.map { m[it] })
        c.setNotificationUri(context!!.contentResolver, uri)
        return c
    }

    override fun getType(uri: Uri) = "vnd.android.cursor.item/vnd.${TurboStateContract.AUTHORITY}.state"
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, args: Array<out String>?) = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, args: Array<out String>?) = 0
}
