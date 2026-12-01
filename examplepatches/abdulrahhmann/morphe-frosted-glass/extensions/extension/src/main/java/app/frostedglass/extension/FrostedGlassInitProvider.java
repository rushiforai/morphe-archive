package app.frostedglass.extension;

import android.app.Application;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

/**
 * Automatically initialized by Android before Application.onCreate(), allowing
 * the universal frosted glass patch to attach to any app without app-specific hooks.
 */
@SuppressWarnings("unused")
public final class FrostedGlassInitProvider extends ContentProvider {

    @Override
    public boolean onCreate() {
        try {
            Context context = getContext();
            if (context != null) {
                Context appContext = context.getApplicationContext();
                if (appContext instanceof Application) {
                    FrostedGlassManager.install((Application) appContext);
                }
            }
        } catch (Throwable ignored) {
            // Never crash the host app on initialization.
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
