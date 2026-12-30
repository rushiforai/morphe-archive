package app.southstar21.extension.instagram.look;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.Resources;
import android.content.res.loader.ResourcesLoader;
import android.content.res.loader.ResourcesProvider;
import android.os.Build;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.util.Log;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Lays the look table over Instagram's resources. The shared hook and the menu call in here.
 */
public final class LookEngine {
    private static final String TAG = "southstar21/Look";

    private LookEngine() {
    }

    /** The loader every Resources gets; set once by install. */
    private static volatile ResourcesLoader loader;
    private static volatile ParcelFileDescriptor tableFd;
    private static volatile String status = "not installed";
    /** True once install has run in this process, whatever it found. */
    private static volatile boolean installDone;
    private static final int CODES_MAGIC = 0x4c434331;
    /** Held while a table is built or checked, so install and prepare never build one at once. */
    private static final Object TABLE_LOCK = new Object();
    /** Resources that already have the loader, so each gets it once. */
    private static final Map<Resources, Boolean> added = Collections.synchronizedMap(new WeakHashMap<>());

    /** Android 11 added resource loaders; below that Look stays hidden. */
    public static boolean supported() {
        return android.os.Build.VERSION.SDK_INT >= 30;
    }

    /**
     * As early as Instagram lets us, before its first screen: loads the table for the stored
     * settings (building it only if none is cached) and adds it to the app's resources and to
     * each activity's as it is created. Does nothing when Look is off, not supported or stock.
     * Never throws.
     */
    public static void install(Application app) {
        if (!supported() || loader != null) return;
        // The code colors follow the table loaded here; with none loaded they stay Instagram's.
        int[][] codes = null;
        try {
            long start = SystemClock.elapsedRealtime();
            LookSettings.Values values = LookSettings.read(app);
            if (values.isStock()) {
                status = "off (stock settings)";
                return;
            }
            File file;
            long built;
            // Held until the loader is in place, so prepare sees either no loader and no scan
            // running, or the loader.
            synchronized (TABLE_LOCK) {
                // No loader is in this process yet, so a live scan reads Instagram's own values.
                file = ensureTableLocked(app, values, true);
                built = SystemClock.elapsedRealtime();
                if (file == null) {
                    status = "failed: no table";
                    return;
                }
                File codesFile = codeColorsFile(app, values);
                codes = codesFile == null ? null : readCodeColors(codesFile);
                if (file.length() == 0) {
                    status = "on, key " + values.key() + ", no overrides";
                    return;
                }
                ParcelFileDescriptor fd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
                ResourcesLoader l = new ResourcesLoader();
                try {
                    l.addProvider(ResourcesProvider.loadFromTable(fd, null));
                } catch (Throwable t) {
                    // A table Android won't load is not kept, so the next start builds it again.
                    try {
                        fd.close();
                    } catch (Throwable ignored) {
                        // Nothing else to do.
                    }
                    file.delete();
                    if (codesFile != null) codesFile.delete();
                    codes = null;
                    throw t;
                }
                tableFd = fd;
                loader = l;
                addTo(app.getResources());
            }
            app.registerActivityLifecycleCallbacks(new Callbacks());
            status = "on, key " + values.key() + ", table " + file.length() + " bytes";
            Log.d(TAG, "installed in " + (SystemClock.elapsedRealtime() - start) + " ms (table ready after "
                    + (built - start) + " ms, load " + (SystemClock.elapsedRealtime() - built) + " ms)");
        } catch (Throwable t) {
            status = "failed: " + t;
            codes = null;
            Log.e(TAG, "install failed", t);
        } finally {
            LookCodeColors.installed(codes);
            installDone = true;
        }
    }

    /**
     * From Application.onCreate: installs just before the process's first activity is created, when
     * that isn't the main activity (whose constructor installs otherwise), as when a share or a link
     * opens Instagram on another screen. Never throws.
     */
    public static void installBeforeFirstActivity(Application app) {
        if (!supported() || installDone) return;
        try {
            app.registerActivityLifecycleCallbacks(new FirstActivity(app));
        } catch (Throwable t) {
            Log.w(TAG, "could not watch for the first activity", t);
        }
    }

    /** True once install has run in this process. */
    static boolean installDone() {
        return installDone;
    }

    /** After Apply, before the restart: builds and caches the table for the stored settings. Never throws. */
    public static void prepare(Context context) {
        try {
            if (!supported()) return;
            Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            LookSettings.Values values = LookSettings.read(app);
            if (values.isStock()) return;
            File file = tableFile(app, values);
            File codes = codeColorsFile(app, values);
            if (file == null || codes == null || (file.isFile() && codes.isFile())) return;
            // A loader in this process changes what getColor answers (new contexts inherit it), so
            // with one loaded only cached scans are used; without them the next start builds the table.
            long start = SystemClock.elapsedRealtime();
            File built;
            synchronized (TABLE_LOCK) {
                built = ensureTableLocked(app, values, loader == null);
            }
            Log.d(TAG, built != null ? "prepared table in " + (SystemClock.elapsedRealtime() - start) + " ms"
                    : "prepare skipped: no usable scan");
        } catch (Throwable t) {
            Log.e(TAG, "prepare failed", t);
        }
    }

    /** One line for diagnostics: on or off, table key, how many colors, any failure. */
    public static String status() {
        return status;
    }

    /**
     * The table for these values: the cached file, or one built now (and the older ones removed).
     * {@code liveScan} allows reading Instagram's resources when no scan is cached; without it only
     * cached scans are used. Null when there is no usable scan or the file can't be written.
     * Callers hold TABLE_LOCK.
     */
    private static File ensureTableLocked(Context context, LookSettings.Values values, boolean liveScan) {
        File file = tableFile(context, values);
        File codesFile = codeColorsFile(context, values);
        if (file == null || codesFile == null) return null;
        // The table and its code colors are written together; one without the other is rebuilt.
        if (file.isFile() && codesFile.isFile()) return file;
        long start = SystemClock.elapsedRealtime();
        ResourceScan colors = liveScan ? ResourceScan.read(context, "color") : ResourceScan.readCached(context, "color");
        ResourceScan dimens = liveScan ? ResourceScan.read(context, "dimen") : ResourceScan.readCached(context, "dimen");
        long scanned = SystemClock.elapsedRealtime();
        // An empty or short scan means something went wrong; nothing is cached so the next start retries.
        if (colors == null || dimens == null || !colors.plausible() || !dimens.plausible()) {
            Log.w(TAG, "no table: scans have " + (colors == null ? "no" : colors.size()) + " colors, "
                    + (dimens == null ? "no" : dimens.size()) + " dimens");
            return null;
        }
        List<Palette.Override> palette = Palette.compute(values, colors);
        List<Shapes.Override> shapes = new ArrayList<>(Shapes.compute(values, dimens));
        shapes.addAll(LayoutDimens.compute(values, dimens));
        int[][] codes = Palette.codeColors(values, colors, palette);
        int sdk = Build.VERSION.SDK_INT;
        TableWriter writer = new TableWriter(context.getPackageName());
        for (Palette.Override o : palette) {
            writer.putOverride(o.id, "color", o.name, TableWriter.TYPE_INT_COLOR_ARGB8, o.day, o.night, sdk);
        }
        for (Shapes.Override o : shapes) {
            writer.putOverride(o.id, "dimen", o.name, TableWriter.TYPE_DIMENSION, o.complex, o.complex, sdk);
        }
        byte[] bytes = writer.isEmpty() ? new byte[0] : writer.write();
        // The code colors first, so a table on disk always has its code colors next to it.
        if (!writeCodeColors(codesFile, codes)) return null;
        File tmp = null;
        try {
            tmp = ResourceScan.tempFor(file);
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(bytes);
            }
            if (!tmp.renameTo(file)) {
                tmp.delete();
                return null;
            }
        } catch (Throwable t) {
            if (tmp != null) tmp.delete();
            Log.e(TAG, "could not write table", t);
            return null;
        }
        // The table in use by this process is open already, so removing its file is safe.
        ResourceScan.deleteOthers(file, "table-");
        ResourceScan.deleteOthers(codesFile, "codes-");
        Log.d(TAG, "built table: " + palette.size() + " colors, " + shapes.size() + " dimens, "
                + codes[0].length + " code colors, " + bytes.length
                + " bytes; scan " + (scanned - start) + " ms, total " + (SystemClock.elapsedRealtime() - start) + " ms");
        return file;
    }

    private static File tableFile(Context context, LookSettings.Values values) {
        String tag = ResourceScan.cacheTag(context);
        if (tag == null) return null;
        File dir = ResourceScan.dir(context);
        dir.mkdirs();
        return new File(dir, "table-" + values.key() + "-" + tag + ".arsc");
    }

    /** The code colors saved with the table for these values, named like it; null when the package can't be read. */
    static File codeColorsFile(Context context, LookSettings.Values values) {
        String tag = ResourceScan.cacheTag(context);
        if (tag == null) return null;
        return new File(ResourceScan.dir(context), "codes-" + values.key() + "-" + tag + ".bin");
    }

    /** {sorted keys, values} from a code colors file, or null if it can't be read. */
    static int[][] readCodeColors(File file) {
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(file)))) {
            if (in.readInt() != CODES_MAGIC) throw new IOException("not a code colors file");
            int n = in.readInt();
            if (n < 0 || n > 4096) throw new IOException("bad count " + n);
            int[] keys = new int[n], values = new int[n];
            for (int i = 0; i < n; i++) {
                keys[i] = in.readInt();
                values[i] = in.readInt();
                if (i > 0 && keys[i] <= keys[i - 1]) throw new IOException("keys out of order");
            }
            return new int[][]{keys, values};
        } catch (Throwable t) {
            Log.w(TAG, "code colors unreadable", t);
            file.delete();
            return null;
        }
    }

    private static boolean writeCodeColors(File file, int[][] codes) {
        File tmp = null;
        try {
            tmp = ResourceScan.tempFor(file);
            try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(tmp)))) {
                out.writeInt(CODES_MAGIC);
                out.writeInt(codes[0].length);
                for (int i = 0; i < codes[0].length; i++) {
                    out.writeInt(codes[0][i]);
                    out.writeInt(codes[1][i]);
                }
            }
            if (tmp.renameTo(file)) return true;
            tmp.delete();
            return false;
        } catch (Throwable t) {
            if (tmp != null) tmp.delete();
            Log.e(TAG, "could not write code colors", t);
            return false;
        }
    }

    private static void addTo(Resources resources) {
        ResourcesLoader l = loader;
        if (l == null || resources == null || added.containsKey(resources)) return;
        try {
            resources.addLoaders(l);
            added.put(resources, Boolean.TRUE);
        } catch (Throwable t) {
            Log.w(TAG, "could not add loader to " + resources.getClass().getName(), t);
        }
    }

    /** Installs before the first activity of the process, then stops listening. */
    private static final class FirstActivity implements Application.ActivityLifecycleCallbacks {
        private final Application app;

        FirstActivity(Application app) {
            this.app = app;
        }

        @Override
        public void onActivityPreCreated(Activity activity, Bundle savedInstanceState) {
            app.unregisterActivityLifecycleCallbacks(this);
            if (installDone || !LookPatch.SETTINGS.isActive()) return;
            install(app);
            // The callbacks install registers start with the next activity.
            addTo(activity.getResources());
        }

        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        }

        @Override
        public void onActivityStarted(Activity activity) {
        }

        @Override
        public void onActivityResumed(Activity activity) {
        }

        @Override
        public void onActivityPaused(Activity activity) {
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
        }
    }

    /** Gives each activity's resources the loader. Runs on lifecycle events only, never while drawing. */
    private static final class Callbacks implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityPreCreated(Activity activity, Bundle savedInstanceState) {
            Resources r = activity.getResources();
            addTo(r);
        }

        @Override
        public void onActivityStarted(Activity activity) {
            // The resources can be swapped after creation (a night mode change); a lookup is all this costs.
            Resources r = activity.getResources();
            if (!added.containsKey(r)) {
                addTo(r);
            }
            TopBarIcons.watch(activity);
        }

        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        }

        @Override
        public void onActivityResumed(Activity activity) {
        }

        @Override
        public void onActivityPaused(Activity activity) {
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
        }
    }
}
