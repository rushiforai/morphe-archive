package app.mcpengu.extension.sbrextensions;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Boots the extension reconcile loop before Samsung Internet creates its first activity. */
public final class SbxInitProvider extends ContentProvider {
    static final ExecutorService BOOT_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "sbx-init-watchers");
        t.setDaemon(true);
        return t;
    });

    @Override
    public boolean onCreate() {
        if (getContext() != null) {
            Context context = getContext().getApplicationContext();
            // Must run before the browser process starts: the profile's preference file is
            // written once at startup and Chromium overwrites it on shutdown.
            SbxPrefs.applyBootPending(
                    context,
                    SbxUserScripts.pendingGrants(context),
                    SbxExtSettings.pendingSettings(context));
            SbxManager.reconcile(context);
            SbxShortcuts.install(context);
            BOOT_EXECUTOR.execute(() -> {
                if (SbxPageBridge.devMode(context)) SbxDevTools.Errors.watch(context);
                // Native webstore downloads need the completer running from process start:
                // a download can finish before any store page is (re)loaded to arm it.
                if (SbxWebStore.nativeInstallRouting(context)) SbxNativeCompleter.startOnce(context);
            });
        }
        return true;
    }

    @Override public Cursor query(Uri uri, String[] projection, String selection,
                                  String[] selectionArgs, String sortOrder) { return null; }
    @Override public String getType(Uri uri) { return null; }
    @Override public Uri insert(Uri uri, ContentValues values) { return null; }
    @Override public int delete(Uri uri, String selection, String[] selectionArgs) { return 0; }
    @Override public int update(Uri uri, ContentValues values, String selection,
                                String[] selectionArgs) { return 0; }
}
