package app.mapsvoice.extension.maps.speed;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Process;
import android.util.Log;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import app.mapsvoice.extension.settings.RestartPrompt;
import app.mapsvoice.extension.settings.SettingsPage;

/**
 * Faster Maps (owner, 2026-12-29), see FasterMapsPatch.
 * <p>
 * Drawing: on the emulator (Android 10, 1920 x 1080) the SurfaceView took about 80% less processor time than the
 * TextureView, at the same number of frames.
 * <p>
 * Compiling: Android 10 compiles an installed app fully only while the device is idle and charging, which a car hardly
 * ever is. An app may ask for it itself there ("cmd package compile"). Once for each install, a while after the map
 * opened, at most {@link #TRIES} times; it helps from Maps' next start. Newer Androids may refuse: then nothing changes.
 * Logcat tag {@code FasterMaps}.
 */
@SuppressWarnings("unused")
public final class FasterMaps {
    private static final String TAG = "FasterMaps";
    public static final String TITLE = "Performance";
    private static final String PREFS = "byd_faster_maps";
    private static final String KEY_SURFACE = "lighter_drawing";
    /** Of Maps itself and of our Compose cards (loaded apart from it): the install compiled, tries for it, the last answer. */
    private static final String MAPS = "maps", CARDS = "cards";
    private static final long WAIT_MS = 45_000;
    private static final int TRIES = 3;
    private static final Object ONE_AT_A_TIME = new Object();
    private static boolean mapsAsked, cardsAsked;

    private FasterMaps() {
    }

    /** Turned on by the patch: its row in BYD Settings. */
    public static boolean patched() {
        return false;
    }

    /** Injection point: Maps' answer whether to draw its map in a SurfaceView. */
    public static boolean surface(boolean maps) {
        try {
            Context c = context();
            if (c == null) return maps;
            boolean lighter = isLighter(c);
            Log.i(TAG, "map drawing: " + (maps || lighter ? "lighter (SurfaceView)" : "Maps' own (TextureView)"));
            compileMaps(c);
            return maps || lighter;
        } catch (Throwable t) {
            Log.w(TAG, "map drawing left to Maps", t);
            return maps;
        }
    }

    private static synchronized void compileMaps(Context c) {
        if (mapsAsked) return;
        mapsAsked = true;
        later(c, MAPS, "cmd package compile -m speed -f " + c.getPackageName());
    }

    /** Our cards' own code was loaded: Android knows it from now on, and compiles it with "--secondary-dex" only. */
    public static synchronized void cardsLoaded(Context c) {
        if (cardsAsked || !patched()) return;
        cardsAsked = true;
        later(c, CARDS, "cmd package compile -m speed -f --secondary-dex " + c.getPackageName());
    }

    private static void later(Context c, String what, String command) {
        if (!c.getPackageName().equals(Application.getProcessName())) return;
        Thread thread = new Thread(() -> {
            Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
            try {
                long install = install(c);
                SharedPreferences p = prefs(c);
                boolean same = p.getLong(what + "_install", 0) == install;
                int tries = same ? p.getInt(what + "_tries", 0) : 0;
                if (same && (p.getBoolean(what + "_done", false) || tries >= TRIES)) return;
                Thread.sleep(WAIT_MS);
                synchronized (ONE_AT_A_TIME) {
                    p.edit().putLong(what + "_install", install).putInt(what + "_tries", tries + 1)
                            .putBoolean(what + "_done", false).commit();
                    long start = System.currentTimeMillis();
                    String said = run(command);
                    boolean done = said.contains("Success");
                    p.edit().putBoolean(what + "_done", done).commit();
                    Log.i(TAG, "compiling " + what + ": " + said + " (" + (System.currentTimeMillis() - start) + " ms)");
                }
            } catch (Throwable t) {
                Log.w(TAG, "compiling " + what + " failed", t);
            }
        }, TAG);
        thread.setDaemon(true);
        thread.start();
    }

    private static String run(String command) throws Exception {
        java.lang.Process process = new ProcessBuilder(command.split(" ")).redirectErrorStream(true).start();
        process.getOutputStream().close();
        StringBuilder said = new StringBuilder();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            for (String line; (line = in.readLine()) != null; ) if (said.length() < 300) said.append(line).append(' ');
        }
        return "exit " + process.waitFor() + ", " + said.toString().trim();
    }

    private static long install(Context c) throws Exception {
        return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).lastUpdateTime;
    }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static boolean isLighter(Context c) {
        return prefs(c).getBoolean(KEY_SURFACE, true);
    }

    /** Maps' Application, without a hook of its own. */
    private static Context context() throws Exception {
        return (Context) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
    }

    public static String summary(Context c) {
        return isLighter(c) ? "Lighter map drawing: on" : "Lighter map drawing: off";
    }

    private static String compiled(Context c) {
        try {
            SharedPreferences p = prefs(c);
            if (p.getLong(MAPS + "_install", 0) == install(c)) {
                if (p.getBoolean(MAPS + "_done", false)) return "Done. Maps opens faster from its next start";
                if (p.getInt(MAPS + "_tries", 0) >= TRIES) return "This head unit doesn't allow it. Maps works as before";
            }
        } catch (Throwable ignored) {
        }
        return "Not yet. It starts by itself soon after the map opens";
    }

    public static void openPage(Activity host) {
        SettingsPage.open(host, null, TITLE, () -> {
            List<SettingsPage.Row> rows = new ArrayList<>();
            rows.add(SettingsPage.Row.toggle("Lighter map drawing", "Less work for the processor. Turn it off if the map flashes black",
                    isLighter(host), on -> {
                        prefs(host).edit().putBoolean(KEY_SURFACE, on).commit();
                        RestartPrompt.ask(host, "Lighter map drawing", "It changes after Maps restarts.");
                    }));
            rows.add(SettingsPage.Row.info("Prepared for this head unit", compiled(host)));
            rows.add(SettingsPage.Row.note("The first starts after an install or update are slow. Maps opens faster once it is prepared."));
            return rows;
        });
    }
}
