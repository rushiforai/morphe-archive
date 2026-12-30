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
 * Gboard's own Japanese engine run beside Mozkey, for its candidates and for its typing correction
 * on romaji. Both are off at first; it is loaded once for the two. It reads only what is typed,
 * learns nothing, and its data are the ones Gboard itself downloads.
 *
 * Its candidates ({@link Settings#GBOARD_CANDIDATES}) are asked for in the native code (mozcjni.cc,
 * ShowStockRow) with each key; without the data the bar stays Mozkey's.
 *
 * The typing correction is experimental: the switch and the delay are added to Gboard's
 * auto-correction screen by MozkeySettingsResourcePatch; Backspace takes a correction back as
 * Gboard's own setting there says. Without its model nothing is corrected.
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

    private static boolean loaded, measuring;
    private static boolean candidates, typing;  // what it was started for
    private static int failures;
    private static volatile SharedPreferences gboard;

    private StockEngine() {}

    // Registered by Gboard's library (nativeInit hands it this class).
    static native byte[] evalCommand(byte[] command);

    static native boolean onPostLoad(String profileDir, String dataPath);

    static native String getDataVersion();

    private static native boolean nativeInit();

    private static native boolean nativeStart(String modelDir, boolean typing);

    private static native byte[] nativeCorrect(boolean undo, boolean pause);

    private static native byte[] nativeBeats();

    private static native byte[] nativeProbe(byte[] lines);

    /**
     * The correction for the open sentence: "letters typed TAB corrected reading", "" for none,
     * "\u0018" when a key cancelled it; "? TAB" and that with its changed words for one only to be
     * offered. Without Gboard's engine, by the taps alone (Settings.TYPO_TAPS). [pause]: the user
     * stopped typing; else only what a mark ended is looked at. Worker thread.
     */
    static synchronized String correct(Context context, boolean pause) {
        if (!start(context, true) && !Settings.bool(context, Settings.TYPO_TAPS, false)) return "";
        try {
            byte[] r = nativeCorrect(gboardPref(context, PREF_UNDO, false), pause);
            return r == null ? "" : new String(r, StandardCharsets.UTF_8);
        } catch (Throwable t) {
            MozkeyBridge.trace("typo correction failed: " + t);
            if (++failures >= 3) typing = false;
            return "";
        }
    }

    /**
     * The judgement after each beat (Settings.TYPO_BEATS): the correction to make as from correct,
     * or "", and a line break; "" alone when it could not be judged now.
     * On the strip's thread for it.
     */
    static String beats() {
        try {
            byte[] r = MozkeyBridge.isBound() ? nativeBeats() : null;
            return r == null ? "" : new String(r, StandardCharsets.UTF_8);
        } catch (Throwable t) {
            MozkeyBridge.trace("typo beats failed: " + t);
            return "";
        }
    }

    /** Whether the sentence is judged after each beat. */
    static boolean beatsOn(Context context) {
        return on(context) && Settings.bool(context, Settings.TYPO_TAPS, false)
            && Settings.bool(context, Settings.TYPO_BEATS, false);
    }

    /** Gboard's settings: the default preferences of device-protected storage. */
    static SharedPreferences gboard(Context context) {
        if (gboard == null) {  // getSharedPreferences gives every caller the same object
            Context c = context.isDeviceProtectedStorage() ? context : context.createDeviceProtectedStorageContext();
            gboard = c.getSharedPreferences(context.getPackageName() + "_preferences", Context.MODE_PRIVATE);
        }
        return gboard;
    }

    static boolean gboardPref(Context context, String key, boolean def) {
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

    /** With the setting on, the engine is made ready for its candidates. */
    static void startForCandidates(Context context) {
        if (!MozkeyBridge.isBound() || !Settings.bool(context, Settings.GBOARD_CANDIDATES, false)) return;
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        new Thread(() -> start(app, false), "stock-engine").start();
    }

    /**
     * Starts the engine, once; [forTyping]: also its typing correction. False when it or what it
     * needs is not there (looked for again next time).
     */
    private static synchronized boolean start(Context context, boolean forTyping) {
        if (forTyping ? typing : candidates) return true;
        if (failures >= 3) return false;
        File[] found = find(context);
        File data = found[0], model = found[1];
        if (data == null || (forTyping && model == null)) {
            MozkeyBridge.trace("stock engine: not downloaded yet, data=" + data + " model=" + model);
            return false;
        }
        try {
            long t0 = System.nanoTime();
            if (!loaded) {
                System.loadLibrary("integrated_shared_object");
                File profile = new File(context.getNoBackupFilesDir(), "stock_mozc_profile");
                profile.mkdirs();
                measure("library");
                loaded = nativeInit() && onPostLoad(profile.getPath(), data.getPath());
                measure("dictionary");
            }
            if (loaded && nativeStart(model == null ? "" : model.getParent(), forTyping)) {
                candidates = true;
                typing |= forTyping;
            }
            measure("model");
            MozkeyBridge.trace("stock engine candidates=" + candidates + " typing=" + typing
                + " ms=" + (System.nanoTime() - t0) / 1000000);
        } catch (Throwable t) {
            MozkeyBridge.trace("stock engine failed: " + t);
        }
        if (forTyping ? typing : candidates) return true;
        failures++;
        return false;
    }

    private static void measure(String step) {
        if (measuring) MozkeyBridge.trace("stock engine memory after " + step + ": pss_kb " + Debug.getPss());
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
                    byte[] lines = read(ask);
                    measuring = true;
                    // The candidates alone, then the typing correction with them.
                    for (boolean forTyping : new boolean[] {false, true}) {
                        long before = Debug.getPss();
                        boolean had = forTyping ? typing : candidates;
                        if (start(context, forTyping)) {
                            byte[] answer = nativeProbe(lines);
                            if (answer != null) report.append(new String(answer, StandardCharsets.UTF_8));
                        }
                        report.append("# typing=").append(forTyping).append(had ? " (was on)" : "")
                            .append(" pss_kb ").append(before).append(" -> ").append(Debug.getPss()).append('\n');
                    }
                    measuring = false;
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
