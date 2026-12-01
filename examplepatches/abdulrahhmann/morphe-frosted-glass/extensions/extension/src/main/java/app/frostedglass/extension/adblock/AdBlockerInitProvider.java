package app.frostedglass.extension.adblock;

import android.app.Application;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

/**
 * Automatically initializes AdBlockerManager before Application.onCreate()
 * so Universal Ad Blocker works independently on any Android app.
 */
@SuppressWarnings("unused")
public final class AdBlockerInitProvider extends ContentProvider {

    @Override
    public boolean onCreate() {
        try {
            Context context = getContext();
            if (context != null) {
                Context appContext = context.getApplicationContext();
                if (appContext instanceof Application) {
                    AdBlockerManager.install((Application) appContext);
                }
            }
        } catch (Throwable ignored) {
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
