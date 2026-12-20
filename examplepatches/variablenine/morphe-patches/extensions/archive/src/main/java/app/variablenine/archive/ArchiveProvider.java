package app.variablenine.archive;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;

import app.variablenine.archive.core.Notice;
import app.variablenine.archive.core.Own;
import app.variablenine.archive.core.Switches;

/**
 * Serves no data. Android creates every provider of an app when the app starts and
 * hands it the app's context, and that context is all this is here for: without one, no
 * message can be put on the screen, and the accounts that are signed in cannot be told
 * from other people's.
 */
public final class ArchiveProvider extends ContentProvider {

    @Override
    public boolean onCreate() {
        try {
            Notice.attach(getContext());
            Own.attach(getContext());
            Switches.attach(getContext());
        } catch (Throwable ignored) {
            // Whatever goes wrong here, the host app must still start.
        }
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs,
                        String sortOrder) {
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
