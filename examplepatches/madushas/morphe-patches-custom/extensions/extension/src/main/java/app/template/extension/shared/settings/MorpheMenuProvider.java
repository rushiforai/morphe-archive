package app.template.extension.shared.settings;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

/**
 * Startup content provider injected by the generic per-app "Morphe settings"
 * patches. It publishes the launcher long-press shortcut and installs the lifecycle
 * controller that attaches the Morphe "M" FAB only on host native settings activities
 * or explicit route-gated settings surfaces, never on main/home screens.
 */
public final class MorpheMenuProvider extends ContentProvider {

    @Override
    public boolean onCreate() {
        Context context = getContext();
        if (context == null) return true;
        String target = HostMorpheSettingsActivity.class.getName();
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
