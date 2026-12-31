package app.mapsvoice.extension;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;

/**
 * Part of the extension that Android starts with the app, before any of the app's own code: Android creates an app's content
 * providers first. It has no data to give, unless one says so itself.
 */
public abstract class StartsWithApp extends ContentProvider {
    @Override
    public final boolean onCreate() {
        started();
        return true;
    }

    /** The app is starting. */
    protected abstract void started();

    @Override
    public Cursor query(Uri from, String[] columns, String where, String[] values, String order) {
        return null;
    }

    @Override
    public String getType(Uri of) {
        return null;
    }

    @Override
    public final Uri insert(Uri into, ContentValues row) {
        return null;
    }

    @Override
    public final int update(Uri in, ContentValues row, String where, String[] values) {
        return 0;
    }

    @Override
    public final int delete(Uri from, String where, String[] values) {
        return 0;
    }
}
