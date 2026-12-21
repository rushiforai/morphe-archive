package app.southstar21.extension.instagram.look;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import android.util.TypedValue;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Instagram's own values of one resource type (color or dimen), read at runtime in day and in
 * night mode, before any Look table is added. Palette and Shapes read its fields, and tests build
 * one by hand.
 */
public final class ResourceScan {
    /** "color" or "dimen". */
    public final String type;
    public final String[] names;
    public final int[] ids;
    /** Colors: ARGB. Dimens: the raw complex value (TypedValue data), the same day and night. */
    public final int[] day;
    public final int[] night;

    public ResourceScan(String type, String[] names, int[] ids, int[] day, int[] night) {
        this.type = type;
        this.names = names;
        this.ids = ids;
        this.day = day;
        this.night = night;
    }

    public int size() {
        return names.length;
    }

    /** Index of {@code name}, or -1. */
    public int indexOf(String name) {
        for (int i = 0; i < names.length; i++) if (names[i].equals(name)) return i;
        return -1;
    }

    private static final String TAG = "southstar21/Look";
    private static final int MAGIC = 0x4c534331;
    /**
     * Entry ids are dense, with gaps; this many misses in a row means the type is over. The
     * largest gap in Instagram 457 is 39 colors and 4 dimens; each miss costs an exception.
     */
    private static final int MISS_LIMIT = 256;
    /** Fewer entries than this means the scan went wrong; it is neither saved nor used for a table. */
    static final int MIN_ENTRIES = 100;
    /** Goes up whenever the scan, the table or how they are computed changes, so old files are dropped. */
    static final int FORMAT = 2;
    /** A temp file this old is from a write that never finished. */
    private static final long STALE_TMP_MS = 10 * 60 * 1000L;

    private static volatile String cacheTag;

    /** True when the scan has enough entries to be trusted. */
    public boolean plausible() {
        return size() >= MIN_ENTRIES;
    }

    /**
     * Names this install of Instagram on this Android version for every cached file: version code,
     * install or update time (so a re-patch of the same version starts over), SDK and file format.
     * Null when the package can't be read. None of these change while the process runs.
     */
    static String cacheTag(Context context) {
        String tag = cacheTag;
        if (tag != null) return tag;
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            tag = info.getLongVersionCode() + "-" + info.lastUpdateTime + "-" + Build.VERSION.SDK_INT + "-f" + FORMAT;
            cacheTag = tag;
            return tag;
        } catch (Throwable t) {
            return null;
        }
    }

    /** files/look, where the scans and tables live. */
    static File dir(Context context) {
        return new File(context.getFilesDir(), "look");
    }

    /** A temp file next to {@code file}, unique to this write. */
    static File tempFor(File file) throws java.io.IOException {
        return File.createTempFile(file.getName() + ".", ".tmp", file.getParentFile());
    }

    /**
     * Removes files starting with {@code prefix} other than {@code keep}. Temp files are left to
     * whoever is writing them, unless they are old enough to be from a write that died.
     */
    static void deleteOthers(File keep, String prefix) {
        File[] all = keep.getParentFile().listFiles();
        if (all == null) return;
        long now = System.currentTimeMillis();
        for (File f : all) {
            String name = f.getName();
            if (!name.startsWith(prefix) || f.equals(keep)) continue;
            if (name.endsWith(".tmp") && now - f.lastModified() < STALE_TMP_MS) continue;
            f.delete();
        }
    }

    /** Reads every entry of {@code type} in Instagram's package. Never null; empty on failure. */
    public static ResourceScan read(Context context, String type) {
        try {
            ResourceScan cached = readCached(context, type);
            if (cached != null) return cached;
            long start = SystemClock.elapsedRealtime();
            ResourceScan scan = scan(context, type);
            Log.d(TAG, "scanned " + type + ": " + scan.size() + " entries in " + (SystemClock.elapsedRealtime() - start) + " ms");
            // A short scan is kept out of the cache, so the next start tries again.
            if (scan.plausible()) store(context, scan);
            return scan;
        } catch (Throwable t) {
            Log.w(TAG, "scan of " + type + " failed", t);
            return new ResourceScan(type, new String[0], new int[0], new int[0], new int[0]);
        }
    }

    /** The scan saved for this Instagram and Android version, or null if there is none. */
    public static ResourceScan readCached(Context context, String type) {
        File file = cacheFile(context, type);
        if (file == null || !file.isFile()) return null;
        long start = SystemClock.elapsedRealtime();
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(file), 1 << 16))) {
            if (in.readInt() != MAGIC || !type.equals(in.readUTF())) throw new java.io.IOException("not a " + type + " scan");
            int n = in.readInt();
            if (n < MIN_ENTRIES || n > 200000) throw new java.io.IOException("bad entry count " + n);
            String[] names = new String[n];
            int[] ids = new int[n], day = new int[n], night = new int[n];
            for (int i = 0; i < n; i++) {
                names[i] = in.readUTF();
                ids[i] = in.readInt();
                day[i] = in.readInt();
                night[i] = in.readInt();
            }
            Log.d(TAG, "loaded cached " + type + " scan: " + n + " entries in " + (SystemClock.elapsedRealtime() - start) + " ms");
            return new ResourceScan(type, names, ids, day, night);
        } catch (Throwable t) {
            Log.w(TAG, "cached " + type + " scan unreadable", t);
            file.delete();
            return null;
        }
    }

    private static File cacheFile(Context context, String type) {
        String tag = cacheTag(context);
        return tag == null ? null : new File(dir(context), "scan-" + type + "-" + tag + ".bin");
    }

    private static void store(Context context, ResourceScan scan) {
        File file = cacheFile(context, scan.type);
        if (file == null) return;
        File tmp = null;
        try {
            file.getParentFile().mkdirs();
            tmp = tempFor(file);
            try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(tmp), 1 << 16))) {
                out.writeInt(MAGIC);
                out.writeUTF(scan.type);
                out.writeInt(scan.size());
                for (int i = 0; i < scan.size(); i++) {
                    out.writeUTF(scan.names[i]);
                    out.writeInt(scan.ids[i]);
                    out.writeInt(scan.day[i]);
                    out.writeInt(scan.night[i]);
                }
            }
            if (!tmp.renameTo(file)) {
                tmp.delete();
                return;
            }
            deleteOthers(file, "scan-" + scan.type + "-");
        } catch (Throwable t) {
            Log.w(TAG, "could not save " + scan.type + " scan", t);
            if (tmp != null) tmp.delete();
        }
    }

    private static Context withNight(Context context, int night) {
        Configuration config = new Configuration(context.getResources().getConfiguration());
        config.uiMode = (config.uiMode & ~Configuration.UI_MODE_NIGHT_MASK) | night;
        return context.createConfigurationContext(config);
    }

    private static ResourceScan scan(Context context, String type) {
        ResourceScan none = new ResourceScan(type, new String[0], new int[0], new int[0], new int[0]);
        String pkg = context.getPackageName();
        // Ids are walked on a plain Resources for the app: Instagram's own Resources class sends
        // every missing id through its error reporting, which costs milliseconds per miss.
        Resources base = plainResources(context);
        String probe = "color".equals(type) ? "igds_prism_blue_05" : "igds_chip_radius";
        int known = base.getIdentifier(probe, type, pkg);
        if (known == 0) {
            Log.w(TAG, "no " + type + " type id: " + probe + " not found");
            return none;
        }
        int typeBits = known & 0x00ff0000;
        Resources dayRes = withNight(context, Configuration.UI_MODE_NIGHT_NO).getResources();
        Resources nightRes = withNight(context, Configuration.UI_MODE_NIGHT_YES).getResources();
        boolean color = "color".equals(type);

        // Names first, then every day value, then every night value. Instagram's Resources share
        // one AssetManager, so going back and forth between the two configurations per entry
        // reconfigures it each time (seconds in dark mode instead of milliseconds).
        ArrayList<String> found = new ArrayList<>(4096);
        int[] foundIds = new int[4096];
        int n = 0;
        int misses = 0;
        for (int entry = 0; entry <= 0xffff && misses < MISS_LIMIT; entry++) {
            int id = 0x7f000000 | typeBits | entry;
            String name;
            try {
                name = base.getResourceEntryName(id);
            } catch (Resources.NotFoundException e) {
                misses++;
                continue;
            }
            misses = 0;
            if (n == foundIds.length) foundIds = Arrays.copyOf(foundIds, n * 2);
            found.add(name);
            foundIds[n++] = id;
        }
        int[] dayData = new int[n], nightData = new int[n];
        boolean[] ok = new boolean[n];
        TypedValue tv = new TypedValue();
        for (int i = 0; i < n; i++) {
            try {
                dayRes.getValue(foundIds[i], tv, true);
            } catch (Resources.NotFoundException e) {
                continue;
            }
            ok[i] = usable(tv.type, color);
            dayData[i] = tv.data;
        }
        for (int i = 0; i < n; i++) {
            if (!ok[i]) continue;
            if (!color) {
                nightData[i] = dayData[i];
                continue;
            }
            try {
                nightRes.getValue(foundIds[i], tv, true);
            } catch (Resources.NotFoundException e) {
                ok[i] = false;
                continue;
            }
            ok[i] = usable(tv.type, true);
            nightData[i] = tv.data;
        }
        ArrayList<String> names = new ArrayList<>(n);
        int[] ids = new int[n], day = new int[n], night = new int[n];
        int count = 0;
        for (int i = 0; i < n; i++) {
            if (!ok[i]) continue;
            names.add(found.get(i));
            ids[count] = foundIds[i];
            day[count] = dayData[i];
            night[count] = nightData[i];
            count++;
        }
        return new ResourceScan(type, names.toArray(new String[0]), Arrays.copyOf(ids, count),
                Arrays.copyOf(day, count), Arrays.copyOf(night, count));
    }

    private static Resources plainResources(Context context) {
        try {
            Resources plain = context.getPackageManager().getResourcesForApplication(context.getApplicationInfo());
            if (plain != null) return plain;
        } catch (Throwable ignored) {
            // Falls back to the app's own.
        }
        return context.getResources();
    }

    /** Colors as ints, dimens as dimensions; files (selector lists) are left out. */
    private static boolean usable(int valueType, boolean color) {
        if (color) return valueType >= TypedValue.TYPE_FIRST_COLOR_INT && valueType <= TypedValue.TYPE_LAST_COLOR_INT;
        return valueType == TypedValue.TYPE_DIMENSION;
    }
}
