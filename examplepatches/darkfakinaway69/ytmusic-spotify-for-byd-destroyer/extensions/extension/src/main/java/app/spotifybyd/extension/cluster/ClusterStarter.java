package app.spotifybyd.extension.cluster;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

/**
 * Starts the instrument cluster relay when the music app's (Spotify's or YouTube Music's) main process starts (Android creates content providers then).
 * Provides no data.
 */
public final class ClusterStarter extends ContentProvider {
    @Override
    public boolean onCreate() {
        Context context = getContext();
        if (context != null) ClusterRelay.start(context.getApplicationContext());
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
