package io.github.forsigh.waze.extension.audioapps.radars;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.SystemClock;
import android.util.Log;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The "Update" row: this build's version next to the newest one published, and a tap that has Morphe Manager patch
 * and install every app that is behind, Waze and Google Maps alike. Only asked for when the settings are open.
 *
 * Also used in Google Maps (maps/apply.py). No lambdas: see maps/MoreCameras.java.
 */
final class Updates {
    /** Filled in by apply.py: this build, and the file that names the newest one. */
    static final String VERSION = "@VERSION@", POINTER = "@POINTER@";
    private static final String MORPHE = "app.morphe.manager";
    private static final long AGAIN_MS = 10 * 60_000L;

    static volatile String latest;
    /** The versions of the original app the newest one is made for, separated by spaces; empty when not told. */
    static volatile String originals = "";
    private static volatile boolean failed;
    private static long askedAt;

    private Updates() {
    }

    private static String text(String en, String fr) {
        return BlitzerSettings.text(en, fr);
    }

    /** Under the row's name. */
    static String status(Context context) {
        String mine = "";
        try {
            mine = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (Throwable ignored) { // the rest of the row does not need it
        }
        return status(mine);
    }

    static String status(String mine) {
        String now = latest;
        if (now == null) return VERSION + (failed ? text(", newest one unknown (no network?)", ", dernière version inconnue (pas de réseau ?)")
                : text(", checking…", ", vérification…"));
        if (!newer(now, VERSION)) return VERSION + text(", up to date", ", à jour");
        String have = text("New version ", "Nouvelle version ") + now + text(" (you have ", " (tu as la ") + VERSION;
        if (mine != null && !mine.isEmpty() && !originals.isEmpty() && !(" " + originals + " ").contains(" " + mine + " ")) {
            return have + text("). It needs another original file, to download first: ", "). Il lui faut un autre fichier d'origine, à télécharger d'abord : ")
                    + originals.replace(" ", ", ") + ".";
        }
        return have
                + text("). Tap to update.", "). Touche pour mettre à jour.");
    }

    /** "1.0.79" and "1.0.80-dev" are newer than "1.0.78". */
    static boolean newer(String a, String b) {
        String[] x = a.split("\\D+"), y = b.split("\\D+");
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int p = i < x.length && !x[i].isEmpty() ? Integer.parseInt(x[i]) : 0, q = i < y.length && !y[i].isEmpty() ? Integer.parseInt(y[i]) : 0;
            if (p != q) return p > q;
        }
        return false;
    }

    /** Asks for the newest version, at most every ten minutes, then has the row written again. */
    static synchronized void check(final Runnable changed) {
        long now = SystemClock.elapsedRealtime();
        if (askedAt != 0 && now - askedAt < AGAIN_MS) return;
        askedAt = now;
        new Thread("ForsighUpdates") {
            @Override
            public void run() {
                String before = status("");
                try {
                    ask();
                    failed = false;
                } catch (Throwable t) {
                    failed = true;
                    synchronized (Updates.class) {
                        askedAt = SystemClock.elapsedRealtime() - AGAIN_MS + 30_000L; // again in 30 s
                    }
                    Log.w("ForsighUpdates", "newest version unknown: " + t);
                }
                if (!status("").equals(before)) changed.run();
            }
        }.start();
    }

    private static void ask() throws Exception {
        HttpURLConnection h = (HttpURLConnection) new URL(POINTER).openConnection();
        try {
            h.setConnectTimeout(10_000);
            h.setReadTimeout(10_000);
            StringBuilder body = new StringBuilder();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(h.getInputStream(), StandardCharsets.UTF_8))) {
                for (String line; (line = r.readLine()) != null && body.length() < 20_000; ) body.append(line);
            }
            String json = body.toString(), newest = versionIn(json);
            originals = originalsIn(json);
            latest = newest;
        } finally {
            h.disconnect();
        }
    }

    static String versionIn(String json) throws java.io.IOException {
        Matcher m = Pattern.compile("\"version\"\\s*:\\s*\"(\\d+(?:\\.\\d+)*(?:-dev)?)\"").matcher(json);
        if (!m.find()) throw new java.io.IOException("no version");
        return m.group(1);
    }

    static String originalsIn(String json) {
        Matcher m = Pattern.compile("\"app\"\\s*:\\s*\"([0-9. ]*)\"").matcher(json);
        return m.find() ? m.group(1).trim() : "";
    }

    /** The tap: Morphe's own queue of the apps that are behind. It asks before it starts. */
    static void open(Activity activity) {
        try { // for a result: only then can Morphe tell who asks, and offer to always allow it
            activity.startActivityForResult(new Intent(MORPHE + ".action.BATCH_PATCH")
                    .setClassName(MORPHE, MORPHE + ".MainActivity"), 7022);
            Toast.makeText(activity, text("Nothing opens? In Morphe: Settings, Patcher, Allow external triggers.",
                    "Rien ne s'ouvre ? Dans Morphe : Paramètres, Patcheur, Autoriser les déclencheurs externes."), Toast.LENGTH_LONG).show();
        } catch (Throwable t) {
            try {
                activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://morphe.software")));
            } catch (Throwable ignored) { // no Morphe, no browser
            }
        }
    }
}
