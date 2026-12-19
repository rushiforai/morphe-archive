package dev.mozkey.bridge;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Debug;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Gboard's own Japanese engine run beside Mozkey for its typing correction
 * on romaji. Experimental and off at first: the switch and the delay are added to Gboard's
 * auto-correction screen by MozkeySettingsResourcePatch; Backspace takes a correction back as
 * Gboard's own setting there says. It reads only the letters typed, learns nothing, and its model is
 * the one Gboard itself downloads; without it nothing is corrected.
 *
 * Measuring (test build): lines of letters in typo_probe.txt (the app's external files folder) are answered
 * in typo_probe_out.txt when the engine is bound.
 */
final class StockEngine {
    /** Ours, as in MozkeySettingsResourcePatch; Gboard's own switch is for its other languages. */
    private static final String PREF_ON = "panta_typo_correction";
    private static final String PREF_UNDO = "pref_key_latin_enable_ac_revert";
    /** Same key as in MozkeySettingsResourcePatch; milliseconds, as text. */
    private static final String PREF_DELAY = "panta_typo_correction_delay";
    private static final String DEFAULT_DELAY = "500";

    private static boolean tried, ready, measuring;
    private static int failures;
    private static volatile SharedPreferences gboard;

    private StockEngine() {}

    // Registered by Gboard's library (nativeInit hands it this class).
    static native byte[] evalCommand(byte[] command);

    static native boolean onPostLoad(String profileDir, String dataPath);

    static native String getDataVersion();

    private static native boolean nativeInit();

    private static native boolean nativeStart(String modelDir);

    private static native byte[] nativeCorrect(boolean undo);

    private static native byte[] nativeProbe(byte[] lines);

    /**
     * The correction for the open sentence: "letters typed TAB corrected reading", "" for none,
     * "\u0018" when a key cancelled it. Worker thread.
     */
    static synchronized String correct(Context context) {
        if (!start(context)) return "";
        try {
            byte[] r = nativeCorrect(gboardPref(context, PREF_UNDO, false));
            return r == null ? "" : new String(r, StandardCharsets.UTF_8);
        } catch (Throwable t) {
            MozkeyBridge.trace("typo correction failed: " + t);
            if (++failures >= 3) ready = false;
            return "";
        }
    }

    /** Gboard's settings: the default preferences of device-protected storage. */
    private static SharedPreferences gboard(Context context) {
        if (gboard == null) {  // getSharedPreferences gives every caller the same object
            Context c = context.isDeviceProtectedStorage() ? context : context.createDeviceProtectedStorageContext();
            gboard = c.getSharedPreferences(context.getPackageName() + "_preferences", Context.MODE_PRIVATE);
        }
        return gboard;
    }

    private static boolean gboardPref(Context context, String key, boolean def) {
        Object v = gboard(context).getAll().get(key);
        return v == null ? def : Boolean.parseBoolean(v.toString());
    }

    /** Whether typos are to be corrected; off unless the user turns it on (it takes memory). */
    static boolean on(Context context) {
        return gboardPref(context, PREF_ON, false);
    }

    /** How long after the last key. */
    static long delayMs(Context context) {
        Object v = gboard(context).getAll().get(PREF_DELAY);
        try {
            return Math.max(0, Math.min(5000, Long.parseLong(v == null ? DEFAULT_DELAY : v.toString())));
        } catch (NumberFormatException e) {
            return Long.parseLong(DEFAULT_DELAY);
        }
    }

    /** The slider shows its first step while nothing is stored: the default is stored once. */
    static void storeDefaults(Context context) {
        SharedPreferences p = gboard(context);
        if (!p.contains(PREF_DELAY)) p.edit().putString(PREF_DELAY, DEFAULT_DELAY).apply();
        MozkeyBridge.trace("typo settings on=" + on(context) + " undo=" + gboardPref(context, PREF_UNDO, false)
            + " stored=" + p.contains(PREF_ON) + " delay=" + delayMs(context));
    }

    /** Whether Gboard has downloaded what the correction needs. */
    static boolean downloaded(Context context) {
        File[] f = find(context);
        return f[0] != null && f[1] != null;
    }

    /** Gboard's newest {Mozc data, spelling model}; null for what is not there. */
    private static File[] find(Context context) {
        File packs = new File(context.getFilesDir(), "datadownload/shared/public");
        File data = null, model = null;
        File[] dirs = packs.listFiles();
        if (dirs != null) {
            for (File d : dirs) {
                File[] files = d.listFiles();
                if (files == null) continue;
                for (File f : files) {
                    String name = f.getName();
                    if (name.startsWith("mozcdata") && name.endsWith(".data") && newer(f, data)) data = f;
                    if (name.equals("composition_spellchecker.model") && newer(f, model)) model = f;
                }
            }
        }
        return new File[] {data, model};
    }

    /** Starts the engine, once; false when it or its model is not there. */
    private static boolean start(Context context) {
        if (tried) return ready;
        File[] found = find(context);
        File data = found[0], model = found[1];
        if (data == null || model == null) {  // not downloaded yet: looked for again next time
            MozkeyBridge.trace("typo engine: no model yet, data=" + data + " model=" + model);
            return false;
        }
        tried = true;
        try {
            long t0 = System.nanoTime();
            System.loadLibrary("integrated_shared_object");
            File profile = new File(context.getNoBackupFilesDir(), "stock_mozc_profile");
            profile.mkdirs();
            measure("library");
            boolean ok = nativeInit() && onPostLoad(profile.getPath(), data.getPath());
            measure("dictionary");
            ready = ok && nativeStart(model.getParent());
            measure("model");
            MozkeyBridge.trace("typo engine ready=" + ready + " ms=" + (System.nanoTime() - t0) / 1000000);
        } catch (Throwable t) {
            MozkeyBridge.trace("typo engine failed: " + t);
        }
        if (!ready && ++failures < 3) tried = false;  // tried again at the next check
        return ready;
    }

    private static void measure(String step) {
        if (measuring) MozkeyBridge.trace("typo memory after " + step + ": pss_kb " + Debug.getPss());
    }

    static void probeIfAsked(Context context) {
        File dir = MozkeyBridge.traceDir();
        if (dir == null) return;
        File ask = new File(dir, "typo_probe.txt");
        if (!ask.isFile()) return;
        new Thread(() -> {
            StringBuilder report = new StringBuilder();
            synchronized (StockEngine.class) {
                try {
                    Thread.sleep(8000);  // Mozkey's own loading first, not to be counted
                    long before = Debug.getPss();
                    measuring = true;
                    if (start(context)) {
                        byte[] answer = nativeProbe(read(ask));
                        if (answer != null) report.append(new String(answer, StandardCharsets.UTF_8));
                    }
                    measuring = false;
                    report.append("# ready=").append(ready).append(" pss_kb ").append(before)
                        .append(" -> ").append(Debug.getPss()).append('\n');
                } catch (Throwable t) {
                    report.append("! ").append(t).append('\n');
                }
            }
            ask.delete();
            try (FileOutputStream out = new FileOutputStream(new File(dir, "typo_probe_out.txt"))) {
                out.write(report.toString().getBytes(StandardCharsets.UTF_8));
            } catch (Exception e) {
                MozkeyBridge.trace("typo probe: " + e);
            }
            MozkeyBridge.trace("typo probe done");
        }, "stock-typo-probe").start();
    }

    private static boolean newer(File f, File than) {
        return than == null || f.lastModified() > than.lastModified();
    }

    private static byte[] read(File f) throws Exception {
        try (InputStream in = new FileInputStream(f)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return out.toByteArray();
        }
    }
}
