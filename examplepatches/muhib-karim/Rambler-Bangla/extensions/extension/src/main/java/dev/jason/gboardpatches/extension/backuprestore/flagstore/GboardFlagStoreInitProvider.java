package dev.jason.gboardpatches.extension.backuprestore.flagstore;

import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;

/** Applies a pending replacement before Gboard's application onCreate body. */
public final class GboardFlagStoreInitProvider extends ContentProvider {
    private static final String TAG = "GboardPatches";

    @Override public boolean onCreate() {
        Context context = getContext();
        if (context == null) return false;
        try { GboardFlagStoreColdStartInitializer.initialize(context); }
        catch (Throwable failure) { Log.w(TAG, "Flag-store cold-start initialization failed", failure); }
        return true;
    }

    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) { throw new UnsupportedOperationException("Flag-store initializer has no query surface"); }
    @Override public String getType(Uri u) { return null; }
    @Override public Uri insert(Uri u, ContentValues v) { throw new UnsupportedOperationException("Flag-store initializer has no insert surface"); }
    @Override public int delete(Uri u, String s, String[] a) { throw new UnsupportedOperationException("Flag-store initializer has no delete surface"); }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { throw new UnsupportedOperationException("Flag-store initializer has no update surface"); }
}
