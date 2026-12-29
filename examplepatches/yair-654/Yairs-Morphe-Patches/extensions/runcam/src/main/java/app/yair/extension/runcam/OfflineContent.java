package app.yair.extension.runcam;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Fills the app's image cache with RunCam photos that are already inside the app.
 *
 * The app's unfinished "works / comments" screens load placeholder pictures from picsum.photos.
 * The patch changes those addresses to point at the phone itself (127.0.0.1), so they can never go online.
 * This class puts a built-in RunCam photo into the image cache for each of those addresses, so the
 * screens show pictures instead of empty boxes. The image library checks its cache first, finds the
 * photo and never tries the address.
 *
 * The cache format is the one of the flutter_cache_manager library the app uses (database version 3).
 */
@SuppressWarnings("unused")
public final class OfflineContent {
    private static final String CACHE_KEY = "libCachedImageData";

    /** Valid until 2200-01-01, so the library never thinks a picture is out of date. */
    private static final long VALID_TILL = 7258118400000L;

    private static final String PREFIX = "http://127.0.0.1:1/pp/";
    private static final String ASSETS = "flutter_assets/assets/images/home/top/";

    /** Patched address -> built-in RunCam photo. */
    private static final String[][] PICTURES = {
            {PREFIX + "200", ASSETS + "Helmetcam2.jpg"},
            {PREFIX + "40", ASSETS + "Latest_Products_02p.jpg"},
            {PREFIX + "53", ASSETS + "Latest_Products_06-.jpg"},
            {PREFIX + "400/500", ASSETS + "800_1000.jpg"},
            {PREFIX + "401/500", ASSETS + "Latest_Products_03p.jpg"},
            {PREFIX + "402/500", ASSETS + "Latest_Products_05-.jpg"},
            {PREFIX + "403/500", ASSETS + "ScopeCam_2S_2.png"},
    };

    private OfflineContent() {
    }

    /** Called at the start of MainActivity.onCreate(). Safe to call on every launch. */
    public static void prepare(Context context) {
        SQLiteDatabase db = null;
        try {
            File folder = new File(context.getCacheDir(), CACHE_KEY);
            if (!folder.isDirectory() && !folder.mkdirs()) return;

            File dbFile = context.getDatabasePath(CACHE_KEY + ".db");
            File dbFolder = dbFile.getParentFile();
            if (dbFolder != null && !dbFolder.isDirectory() && !dbFolder.mkdirs()) return;

            db = SQLiteDatabase.openOrCreateDatabase(dbFile, null);
            int version = db.getVersion();
            if (version == 0) {
                // Same schema the library creates itself.
                db.execSQL("create table cacheObject ( _id integer primary key, url text, key text, "
                        + "relativePath text, eTag text, validTill integer, touched integer, length integer )");
                db.execSQL("create unique index cacheObjectkey ON cacheObject (key)");
                db.setVersion(3);
            } else if (version != 3) {
                return; // Unknown format: leave it to the library.
            }

            long now = System.currentTimeMillis();
            for (int i = 0; i < PICTURES.length; i++) {
                String url = PICTURES[i][0];
                String asset = PICTURES[i][1];
                String extension = asset.substring(asset.lastIndexOf('.'));
                String relativePath = "builtin_" + i + extension;

                File file = new File(folder, relativePath);
                if (!file.isFile() || file.length() == 0) copyAsset(context, asset, file);

                ContentValues values = new ContentValues();
                values.put("url", url);
                values.put("key", url);
                values.put("relativePath", relativePath);
                values.putNull("eTag");
                values.put("validTill", VALID_TILL);
                values.put("touched", now);
                values.put("length", file.length());
                db.insertWithOnConflict("cacheObject", null, values, SQLiteDatabase.CONFLICT_REPLACE);
            }
        } catch (Throwable ignored) {
            // Worst case the demo screens show empty boxes.
        } finally {
            if (db != null) db.close();
        }
    }

    private static void copyAsset(Context context, String asset, File target) throws Exception {
        try (InputStream in = context.getAssets().open(asset);
             OutputStream out = new FileOutputStream(target)) {
            byte[] buffer = new byte[64 * 1024];
            int read;
            while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
        }
    }
}
