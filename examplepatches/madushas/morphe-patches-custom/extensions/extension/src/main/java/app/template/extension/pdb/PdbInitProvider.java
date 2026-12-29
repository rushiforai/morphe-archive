package app.template.extension.pdb;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;

import app.template.extension.shared.settings.MorpheShortcut;

/**
 * Earliest startup hook: applies Pdb's mirrored preferences and publishes the
 * launcher long-press "Morphe settings" shortcut. No floating menu controller
 * or FAB is registered for Pdb.
 */
public final class PdbInitProvider extends ContentProvider {

    @Override
    public boolean onCreate() {
        PdbStartup.applyDefaults(getContext());
        try {
            MorpheShortcut.ensure(getContext(), PdbSettingsActivity.class);
        } catch (Throwable ignored) {
        }
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection,
                        String[] selectionArgs, String sortOrder) {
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
