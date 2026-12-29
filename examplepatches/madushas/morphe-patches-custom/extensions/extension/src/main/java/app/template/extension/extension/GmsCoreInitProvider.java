package app.template.extension.extension;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;

/**
 * Process-start hook injected by the shared GmsCore support patch.
 *
 * Content providers are created before any Activity, so registering the location
 * permission lifecycle callback here does not depend on a transient Splash Activity
 * staying resumed long enough for a delayed handler.
 */
public final class GmsCoreInitProvider extends ContentProvider {

    @Override
    public boolean onCreate() {
        try {
            GmsCoreSupportPatch.onProcessStart(getContext());
        } catch (Throwable ignored) {
            // Never break app startup.
        }
        return true;
    }

    @Override public Cursor query(Uri uri, String[] projection, String selection,
            String[] selectionArgs, String sortOrder) { return null; }
    @Override public String getType(Uri uri) { return null; }
    @Override public Uri insert(Uri uri, ContentValues values) { return null; }
    @Override public int delete(Uri uri, String selection, String[] selectionArgs) { return 0; }
    @Override public int update(Uri uri, ContentValues values, String selection,
            String[] selectionArgs) { return 0; }
}
