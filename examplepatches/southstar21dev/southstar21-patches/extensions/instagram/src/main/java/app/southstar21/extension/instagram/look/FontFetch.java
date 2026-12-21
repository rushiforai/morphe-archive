package app.southstar21.extension.instagram.look;

import app.southstar21.extension.instagram.Background;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.content.pm.Signature;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.util.Base64;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Gets the Google Fonts files through the font provider of Google Play services, the way any app
 * downloads a font, and keeps them in the app's files folder. Nothing else here uses the network.
 */
final class FontFetch {
    private static final String TAG = "southstar21/Look";
    private static final String AUTHORITY = "com.google.android.gms.fonts";
    /** Regular, medium, semibold and bold. Italics are slanted by Android. */
    static final int[] WEIGHTS = {400, 500, 600, 700};
    /** What the studio's previews draw with: regular and bold. The other two come with Apply. */
    static final int[] PREVIEW_WEIGHTS = {400, 700};
    private static final int MAX_FILE_BYTES = 20 * 1024 * 1024;

    private FontFetch() {
    }

    static File dir(Context context) {
        File dir = new File(context.getApplicationContext().getFilesDir(), "look_fonts");
        if (!dir.isDirectory()) dir.mkdirs();
        return dir;
    }

    static File file(Context context, int font, int weight) {
        return new File(dir(context), "f" + font + "_" + weight + ".ttf");
    }

    /** Variation settings the provider asked for, kept beside the font file. */
    static File variationFile(Context context, int font, int weight) {
        return new File(dir(context), "f" + font + "_" + weight + ".var");
    }

    static boolean hasAll(Context context, int font) {
        return has(context, font, WEIGHTS);
    }

    static boolean has(Context context, int font, int[] weights) {
        for (int w : weights) {
            File f = file(context, font, w);
            if (!f.isFile() || f.length() == 0) return false;
        }
        return true;
    }

    /**
     * Fetches and deletes take turns, so the startup fetch and a studio preview of the same font
     * never write the same file at once.
     */
    static final Object LOCK = new Object();

    /** Downloads what is missing of [font]'s weights. Blocks: never on the main thread. True when all are there. */
    static boolean fetchAll(Context context, int font) {
        return fetch(context, font, WEIGHTS);
    }

    /** Downloads what is missing of [font]'s [weights]. Blocks: never on the main thread. True when all are there. */
    static boolean fetch(Context context, int font, int[] weights) {
        synchronized (LOCK) {
            return fetchLocked(context, font, weights);
        }
    }

    /** Whether Instagram can download Google fonts on this phone: the provider is there and trusted. Blocks briefly. */
    static boolean providerUsable(Context context) {
        try {
            return providerTrusted(context);
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean fetchLocked(Context context, int font, int[] weights) {
        if (has(context, font, weights)) return true;
        try {
            String name = LookSettings.FONT_NAMES[font];
            if (!providerTrusted(context)) {
                Log.w(TAG, "Fonts: the Google font provider is missing or not trusted");
                return false;
            }
            for (int w : weights) {
                File target = file(context, font, w);
                if (target.isFile() && target.length() > 0) continue;
                if (!fetchOne(context, name, w, target, variationFile(context, font, w))) return false;
                // The copy with Instagram's line height is made here, off the main thread, so the
                // start that first uses the font doesn't read and write whole files.
                FontMetrics.lined(target);
            }
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "Fonts: fetching " + LookSettings.FONT_NAMES[font] + " failed: " + t);
            return false;
        }
    }

    /**
     * Removes [font]'s files, so the next start fetches them again. On its own thread, since a
     * fetch may hold the lock.
     */
    static void deleteAll(Context context, int font) {
        Context app = context.getApplicationContext();
        Background.runLong(() -> {
            synchronized (LOCK) {
                for (int w : WEIGHTS) {
                    file(app, font, w).delete();
                    FontMetrics.copyOf(file(app, font, w)).delete();
                    variationFile(app, font, w).delete();
                }
            }
        });
    }

    private static boolean fetchOne(Context context, String name, int weight, File target, File varFile)
            throws IOException {
        ContentResolver resolver = context.getContentResolver();
        Uri base = new Uri.Builder().scheme("content").authority(AUTHORITY).build();
        Uri fileBase = new Uri.Builder().scheme("content").authority(AUTHORITY).appendPath("file").build();
        String query = "name=" + name + "&weight=" + weight + "&italic=0&width=100&besteffort=false";
        String[] projection = {"_id", "file_id", "font_ttc_index", "font_variation_settings", "font_weight",
                "font_italic", "result_code"};
        Uri fileUri = null;
        String variation = null;
        try (Cursor c = resolver.query(base, projection, "query = ?", new String[]{query}, null)) {
            if (c == null) {
                Log.w(TAG, "Fonts: the provider gave no answer for " + name + " " + weight);
                return false;
            }
            int idCol = c.getColumnIndex("_id");
            int fileCol = c.getColumnIndex("file_id");
            int resultCol = c.getColumnIndex("result_code");
            int varCol = c.getColumnIndex("font_variation_settings");
            while (c.moveToNext()) {
                int result = resultCol >= 0 && !c.isNull(resultCol) ? c.getInt(resultCol) : 0;
                // The file's own id when the provider gives one, else the row's id.
                boolean hasFile = fileCol >= 0 && !c.isNull(fileCol);
                if (result != 0 || (!hasFile && (idCol < 0 || c.isNull(idCol)))) {
                    Log.w(TAG, "Fonts: the provider answered " + result + " for " + name + " " + weight);
                    continue;
                }
                fileUri = hasFile ? ContentUris.withAppendedId(fileBase, c.getLong(fileCol))
                        : ContentUris.withAppendedId(base, c.getLong(idCol));
                variation = varCol >= 0 && !c.isNull(varCol) ? c.getString(varCol) : null;
                break;
            }
        }
        if (fileUri == null) {
            Log.w(TAG, "Fonts: the provider has no file for " + name + " " + weight);
            return false;
        }
        File tmp = File.createTempFile(target.getName(), ".part", target.getParentFile());
        try {
            try (ParcelFileDescriptor fd = resolver.openFileDescriptor(fileUri, "r");
                 InputStream in = new FileInputStream(fd.getFileDescriptor());
                 FileOutputStream out = new FileOutputStream(tmp)) {
                byte[] buf = new byte[32 * 1024];
                long total = 0;
                int n;
                while ((n = in.read(buf)) > 0) {
                    total += n;
                    if (total > MAX_FILE_BYTES) throw new IOException("font file too large");
                    out.write(buf, 0, n);
                }
                out.getFD().sync();
            }
            if (!looksLikeFont(tmp)) return false;
            if (variation != null && !variation.isEmpty()) {
                writeSynced(varFile, variation.getBytes("UTF-8"));
            } else {
                varFile.delete();
            }
            return tmp.renameTo(target);
        } finally {
            tmp.delete();
        }
    }

    /** Writes [bytes] to a temporary file beside [target], syncs it and renames it over [target]. */
    static void writeSynced(File target, byte[] bytes) throws IOException {
        File tmp = File.createTempFile(target.getName(), ".part", target.getParentFile());
        try {
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(bytes);
                out.getFD().sync();
            }
            if (!tmp.renameTo(target)) throw new IOException("could not rename " + tmp);
        } finally {
            tmp.delete();
        }
    }

    /** The sfnt, OpenType or collection signature at the start of a font file. */
    static boolean looksLikeFont(File file) {
        try (InputStream in = new FileInputStream(file)) {
            byte[] head = new byte[4];
            if (in.read(head) != 4) return false;
            int tag = ((head[0] & 0xFF) << 24) | ((head[1] & 0xFF) << 16) | ((head[2] & 0xFF) << 8) | (head[3] & 0xFF);
            return tag == 0x00010000 || tag == 0x4F54544F || tag == 0x74727565 || tag == 0x74746366;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * The provider must be a system app signed by one of the certificates Instagram ships for it
     * (the same check Android's downloadable fonts make).
     */
    private static boolean providerTrusted(Context context) throws Exception {
        PackageManager pm = context.getPackageManager();
        ProviderInfo provider = pm.resolveContentProvider(AUTHORITY, 0);
        if (provider == null) {
            Log.w(TAG, "Fonts: the font provider is not visible to Instagram");
            return false;
        }
        if ((provider.applicationInfo.flags & android.content.pm.ApplicationInfo.FLAG_SYSTEM) == 0) {
            Log.w(TAG, "Fonts: the font provider is not a system app");
            return false;
        }
        PackageInfo info = pm.getPackageInfo(provider.packageName, PackageManager.GET_SIGNING_CERTIFICATES);
        Signature[] signers = info.signingInfo == null ? null : info.signingInfo.getApkContentsSigners();
        if (signers == null || signers.length == 0) {
            Log.w(TAG, "Fonts: the font provider has no signers");
            return false;
        }
        // The current signers, and each older signer when the app's key was rotated (what
        // PackageInfo.signatures answered before key rotation existed).
        List<List<byte[]>> candidates = new ArrayList<>();
        List<byte[]> current = new ArrayList<>();
        for (Signature s : signers) current.add(s.toByteArray());
        candidates.add(current);
        Signature[] history = info.signingInfo.hasMultipleSigners() ? null
                : info.signingInfo.getSigningCertificateHistory();
        if (history != null) {
            for (Signature s : history) {
                List<byte[]> one = new ArrayList<>();
                one.add(s.toByteArray());
                candidates.add(one);
            }
        }
        for (List<byte[]> c : candidates) c.sort(FontFetch::compare);
        Resources res = context.getResources();
        int id = res.getIdentifier("com_google_android_gms_fonts_certs", "array", context.getPackageName());
        if (id == 0) {
            Log.w(TAG, "Fonts: Instagram has no certificate list for the font provider");
            return false;
        }
        TypedArray sets = res.obtainTypedArray(id);
        try {
            for (int i = 0; i < sets.length(); i++) {
                int setId = sets.getResourceId(i, 0);
                if (setId == 0) continue;
                String[] encoded = res.getStringArray(setId);
                List<byte[]> expected = new ArrayList<>();
                for (String e : encoded) expected.add(Base64.decode(e, Base64.DEFAULT));
                expected.sort(FontFetch::compare);
                for (List<byte[]> actual : candidates) {
                    if (expected.size() != actual.size()) continue;
                    boolean same = true;
                    for (int k = 0; k < expected.size() && same; k++) {
                        same = Arrays.equals(expected.get(k), actual.get(k));
                    }
                    if (same) return true;
                }
            }
        } finally {
            sets.recycle();
        }
        Log.w(TAG, "Fonts: the font provider's certificate is not a known one");
        return false;
    }

    private static int compare(byte[] a, byte[] b) {
        if (a.length != b.length) return a.length - b.length;
        for (int i = 0; i < a.length; i++) {
            if (a[i] != b[i]) return a[i] - b[i];
        }
        return 0;
    }
}
