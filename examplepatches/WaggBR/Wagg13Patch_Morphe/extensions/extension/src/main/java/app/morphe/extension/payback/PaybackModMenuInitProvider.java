package app.morphe.extension.payback;

import android.app.Application;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;

import dev.xzyyysh.an0nmods.mod.NativeBridge;

/**
 * Manifest-registered ContentProvider (added by PaybackModMenuResourcesPatch) that boots the mod
 * menu overlay before the game Activity starts. No app (obfuscated) classes are referenced.
 */
public final class PaybackModMenuInitProvider extends ContentProvider {
    private static final String TAG = "PaybackModMenu";

    @Override
    public boolean onCreate() {
        Context context = getContext();
        if (context == null) {
            return false;
        }
        Context application = context.getApplicationContext();
        if (!(application instanceof Application)) {
            return false;
        }
        try {
            NativeBridge.load();
            PaybackModMenuController.install((Application) application);
        } catch (Throwable t) {
            Log.e(TAG, "provider init failed", t);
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
