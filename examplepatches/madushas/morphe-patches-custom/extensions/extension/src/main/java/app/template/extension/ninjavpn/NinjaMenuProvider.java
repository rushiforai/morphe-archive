package app.template.extension.ninjavpn;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import app.template.extension.shared.settings.MorpheMenuController;
import app.template.extension.shared.settings.MorpheShortcut;

/**
 * Startup provider for Ninja VPN: publishes the launcher long-press shortcut and installs
 * the lifecycle controller that attaches the Morphe "M" FAB to the app's settings screens.
 */
public final class NinjaMenuProvider extends ContentProvider {

    @Override
    public boolean onCreate() {
        Context context = getContext();
        if (context == null) return true;
        String target = NinjaSettingsActivity.class.getName();
        try {
            MorpheShortcut.ensure(context, target);
        } catch (Throwable ignored) {
        }
        try {
            MorpheMenuController.install(context, target);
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
