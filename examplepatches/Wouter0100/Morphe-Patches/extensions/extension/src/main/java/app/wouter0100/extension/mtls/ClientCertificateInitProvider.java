package app.wouter0100.extension.mtls;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;

/**
 * Empty content provider that the patch adds to the manifest. Android creates providers when
 * the app process starts, before any activity or widget code runs, so this is where the
 * HttpsURLConnection socket factory is installed.
 */
@SuppressWarnings("unused")
public final class ClientCertificateInitProvider extends ContentProvider {
    @Override
    public boolean onCreate() {
        ClientCertificateManager.initialize(getContext());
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
