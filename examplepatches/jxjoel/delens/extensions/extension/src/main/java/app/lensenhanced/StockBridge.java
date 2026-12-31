// SPDX-License-Identifier: GPL-3.0-only
package app.lensenhanced;

import android.app.Activity;
import android.content.*;
import android.content.pm.*;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.provider.OpenableColumns;
import android.net.Uri;
import android.os.*;
import java.io.*;
import java.util.Arrays;
import java.util.UUID;

/** Private one-session pipe. No original URI, file path, or caller extras enter stock Lens. */
public final class StockBridge extends ContentProvider {
    private static final String GOOGLE = "com.google.android.googlequicksearchbox";
    private static final long TTL = 60000;
    private static byte[] payload;
    private static String nonce;
    private static long expires;

    static synchronized void clear() {
        if (payload != null) Arrays.fill(payload, (byte) 0);
        nonce = null;
        payload = null;
    }

    // A package-scoped Android image share. Do not call the stock camera or a generic chooser.
    static synchronized void share(Activity host, byte[] jpeg) {
        clear();
        payload = jpeg;
        String key = nonce = UUID.randomUUID().toString();
        expires = SystemClock.elapsedRealtime() + TTL;
        try {
            Intent intent = new Intent(Intent.ACTION_SEND).setType("image/jpeg").setPackage(GOOGLE);
            ActivityInfo receiver = null;
            int matches = 0;
            for (ResolveInfo r : host.getPackageManager().queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)) {
                ActivityInfo ai = r.activityInfo;
                if (ai == null || !ai.exported || !GOOGLE.equals(ai.packageName) || ai.name == null) continue;
                receiver = ai;
                matches++;
                if (ai.name.toLowerCase(java.util.Locale.ROOT).contains("lens")) {
                    matches = 1;
                    break;
                }
            }
            if (matches != 1) throw new ActivityNotFoundException();
            Uri item = uri(host);
            intent.setClassName(GOOGLE, receiver.name).putExtra(Intent.EXTRA_STREAM, item)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.setClipData(ClipData.newRawUri("JPEG", item));
            new Handler(Looper.getMainLooper()).postDelayed(() -> expire(key), TTL);
            host.startActivity(intent);
        } catch (RuntimeException unavailable) {
            clear();
            throw unavailable;
        }
    }

    private static synchronized void expire(String key) {
        if (key.equals(nonce)) clear();
    }

    static String authority(Context context) {
        return context.getPackageName() + ".lensenhanced";
    }

    private static Uri uri(Context context) {
        return new Uri.Builder().scheme("content").authority(authority(context)).appendPath(nonce).build();
    }

    // Only the non-strict variant retains this launcher. Its onCreate hook
    // always discards the incoming intent. Google sharing uses share() above.
    public static void prepare(Activity activity) {
        activity.setIntent(new Intent(Intent.ACTION_MAIN));
        activity.finish();
    }

    @Override public synchronized ParcelFileDescriptor openFile(Uri value, String mode) throws FileNotFoundException {
        final byte[] copy;
        synchronized (StockBridge.class) {
            if (!"r".equals(mode) || payload == null || SystemClock.elapsedRealtime() >= expires ||
                    !uri(getContext()).equals(value)) throw new FileNotFoundException();
            copy = payload.clone();
        }
        return openPipeHelper(value, "image/jpeg", null, copy, (fd, u, mime, opts, data) -> {
            try (OutputStream stream = new ParcelFileDescriptor.AutoCloseOutputStream(fd)) {
                stream.write(data);
            } catch (IOException ignored) {
                // The reader may close early.
            } finally {
                Arrays.fill(data, (byte) 0);
            }
        });
    }
    @Override public boolean onCreate() { return true; }
    @Override public String getType(Uri u) { return "image/jpeg"; }
    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) {
        synchronized (StockBridge.class) {
            if (payload == null || SystemClock.elapsedRealtime() >= expires || !uri(getContext()).equals(u)) return null;
            if (p == null) p = new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
            MatrixCursor result = new MatrixCursor(p, 1);
            MatrixCursor.RowBuilder row = result.newRow();
            for (String column : p) {
                if (OpenableColumns.DISPLAY_NAME.equals(column)) row.add("crop.jpg");
                else if (OpenableColumns.SIZE.equals(column)) row.add(payload.length);
                else row.add(null);
            }
            return result;
        }
    }
    @Override public Uri insert(Uri u, ContentValues v) { throw new UnsupportedOperationException(); }
    @Override public int delete(Uri u, String s, String[] a) { throw new UnsupportedOperationException(); }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { throw new UnsupportedOperationException(); }
}
