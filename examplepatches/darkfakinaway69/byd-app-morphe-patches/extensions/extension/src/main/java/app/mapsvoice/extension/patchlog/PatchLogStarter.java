package app.mapsvoice.extension.patchlog;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;

/**
 * Added to the app's manifest by the "Patch log" patch. Android creates it when the app starts (before the app's own
 * start-up code), so recording begins early enough to catch start-up problems. It holds no data.
 */
public final class PatchLogStarter extends ContentProvider {
    @Override
    public boolean onCreate() {
        try {
            if (getContext() != null) PatchLog.start(getContext());
        } catch (Throwable error) {
            Log.w(PatchLog.TAG, "start failed", error);
        }
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        return null;
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }
}
