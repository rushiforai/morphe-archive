package io.github.sabopura.violatv.core;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Pattern;

/**
 * The new version notice (core.update_notice): when the top of ViolaTV's settings shows, at most once a day, it reads
 * the version of the public bundle file (the one Morphe Manager and the README read) and keeps it, so the settings can
 * say quietly that a newer ViolaTV is out. No notification, no pop-up, no work while the settings are closed. The
 * request carries no identifier: a fixed user agent instead of Android's, which names the phone. The answer is cut at
 * [MOST] bytes and [TIMEOUT_MILLIS] in all, and an answer that isn't whole JSON with a version number is dropped.
 */
public final class Update {
    static final String FILE = "violatv_update";
    static final String CHECKED = "checked_at";
    static final String LATEST = "latest";
    static final String BUNDLE = "https://raw.githubusercontent.com/sabopura/violatv-morphe-patches/main/patches-bundle.json";
    /** What's new: the newest release's notes. */
    public static final String RELEASES = "https://github.com/sabopura/violatv-morphe-patches/releases/latest";
    static final long DAY_MILLIS = 24L * 60 * 60 * 1000;
    static final int TIMEOUT_MILLIS = 10_000;
    static final int MOST = 16 * 1024;
    private static final Pattern NUMBER = Pattern.compile("\\d{1,6}(\\.\\d{1,6}){0,3}");
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    /** The open settings screen that wants to hear when a check ends; null while none does, so no screen is kept. */
    private static volatile Runnable listener;

    private Update() {
    }

    /** A version newer than this bundle's that a check found, or null (also while the notice is off). */
    public static String newer(Context context) {
        if (!Settings.working(Features.CORE_UPDATE_NOTICE)) return null;
        String latest = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(LATEST, null);
        return newer(latest, Features.VERSION) ? latest : null;
    }

    /** [heard] runs on the main thread when a check ends; null stops it (the screen left). */
    public static void listen(Runnable heard) {
        listener = heard;
    }

    /**
     * When the top of the settings shows: starts a check on its own thread unless one started in the last day. The
     * time is kept first, so a check that fails or is cut short waits for tomorrow too. A check that ends after the
     * screen closed still keeps what it found, for the next time the settings open, and tells no one.
     */
    public static void check(Context context) {
        if (!Settings.working(Features.CORE_UPDATE_NOTICE)) return;
        SharedPreferences stored = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
        long now = System.currentTimeMillis();
        long last = stored.getLong(CHECKED, 0);
        // A clock set back before the last check doesn't hold the next one off.
        if (now >= last && now - last < DAY_MILLIS) return;
        stored.edit().putLong(CHECKED, now).apply();
        start(() -> run(stored, BUNDLE), "ViolaTV new version check");
    }

    /** One check of [address]: a version number in the answer is kept; offline or any other answer changes nothing. */
    static void run(SharedPreferences stored, String address) {
        try {
            String latest = version(fetch(address, TIMEOUT_MILLIS));
            if (latest != null) stored.edit().putString(LATEST, latest).apply();
        } catch (IOException | RuntimeException unreachable) {
            // Offline, or the answer was no bundle file: the next check is tomorrow.
        }
        Runnable heard = listener;
        if (heard != null) MAIN.post(heard);
    }

    /**
     * The body of [address], at most [MOST] bytes, within [millis] in all; only a plain 200 counts. Each wait of the
     * connection has its own timeout, which alone would let a slow answer go on for several of them, so the reading
     * happens on a thread of its own and this waits for it until the deadline only.
     */
    static String fetch(String address, int millis) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        long deadline = System.currentTimeMillis() + millis;
        FutureTask<String> answer = new FutureTask<>(() -> read(connection, millis, deadline));
        start(answer, "ViolaTV new version check reading");
        try {
            return answer.get(millis, TimeUnit.MILLISECONDS);
        } catch (TimeoutException late) {
            // Closing the connection ends the read at once on Android; elsewhere at its next timeout or byte. From a
            // thread of its own, as it may have to wait for the read, and in a task, which keeps any error it throws.
            start(new FutureTask<>(connection::disconnect, null), "ViolaTV new version check closing");
            throw new IOException("too slow");
        } catch (ExecutionException failed) {
            throw new IOException(failed.getCause());
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
            throw new IOException("stopped");
        }
    }

    private static void start(Runnable work, String name) {
        Thread thread = new Thread(work, name);
        thread.setDaemon(true);
        thread.start();
    }

    /** The reading of [fetch]: it gives up once [deadline] passed too, so a slow answer that still drips in ends soon. */
    private static String read(HttpURLConnection connection, int millis, long deadline) throws IOException {
        try {
            connection.setConnectTimeout(millis);
            connection.setReadTimeout(millis);
            connection.setInstanceFollowRedirects(false);
            connection.setUseCaches(false);
            connection.setRequestProperty("User-Agent", "ViolaTV");
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) throw new IOException("answered " + connection.getResponseCode());
            try (InputStream in = connection.getInputStream()) {
                byte[] body = new byte[MOST];
                int length = 0;
                for (int read; length < MOST && (read = in.read(body, length, MOST - length)) >= 0; length += read) {
                    if (System.currentTimeMillis() > deadline) throw new IOException("too slow");
                }
                if (length == MOST && in.read() >= 0) throw new IOException("more than " + MOST + " bytes");
                return new String(body, 0, length, StandardCharsets.UTF_8);
            }
        } finally {
            connection.disconnect();
        }
    }

    /** The bundle file's version, when the file reads as JSON and its version is a plain version number; else null. */
    static String version(String bundle) {
        try {
            Object version = new JSONObject(bundle).opt("version");
            return version instanceof String && NUMBER.matcher((String) version).matches() ? (String) version : null;
        } catch (JSONException broken) {
            // Cut short or no bundle file at all: nothing in it is taken.
            return null;
        }
    }

    /** Whether version [latest] comes after [current]; false when either is no version number. */
    static boolean newer(String latest, String current) {
        if (latest == null || !NUMBER.matcher(latest).matches() || !NUMBER.matcher(current).matches()) return false;
        String[] a = latest.split("\\.");
        String[] b = current.split("\\.");
        for (int i = 0; i < Math.max(a.length, b.length); i++) {
            int x = i < a.length ? Integer.parseInt(a[i]) : 0;
            int y = i < b.length ? Integer.parseInt(b[i]) : 0;
            if (x != y) return x > y;
        }
        return false;
    }
}
