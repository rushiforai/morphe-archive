package app.dka.extension.bridge;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;

/**
 * Entry point of the bridge. The patch declares this provider in the patched app's manifest;
 * Android creates it when the app's process starts (before Application.onCreate), which is the
 * moment the bridge registers its video id listener. It stores and serves no data.
 */
public final class DkaBridgeProvider extends ContentProvider {

    @Override
    public boolean onCreate() {
        try {
            DkaBridge.register(getContext());
        } catch (Throwable t) {
            // Never break the host app.
            Log.w(DkaBridge.TAG, "DKA-Kizzy bridge could not start", t);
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
