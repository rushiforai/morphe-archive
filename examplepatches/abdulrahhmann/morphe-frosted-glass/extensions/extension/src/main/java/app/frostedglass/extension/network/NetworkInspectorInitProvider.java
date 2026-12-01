package app.frostedglass.extension.network;

import android.app.Application;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

@SuppressWarnings("unused")
public final class NetworkInspectorInitProvider extends ContentProvider {

    @Override
    public boolean onCreate() {
        try {
            Context ctx = getContext();
            if (ctx != null && ctx.getApplicationContext() instanceof Application) {
                NetworkInspectorManager.install((Application) ctx.getApplicationContext());
            }
        } catch (Throwable ignored) {
        }
        return true;
    }

    @Override public Cursor query(Uri u, String[] p, String s, String[] sa, String so) { return null; }
    @Override public String getType(Uri u) { return null; }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] sa) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] sa) { return 0; }
}
