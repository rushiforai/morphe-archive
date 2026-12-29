package app.spotifybyd.extension.cluster;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Process;
import android.os.SystemClock;
import android.util.Log;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * The car's instrument cluster, by reflection (from the test app that first showed a song on it, as BydDevice there).
 * <p>
 * It uses set(ids, value) with BYD's INSTRUMENT_MUSIC_* signals, as BYD's own MediaController does and as was seen to
 * work on a BYD Destroyer 05 (firmware 13.1.32.2608010.1). Not BYD's sendMusicName() and its sisters, which the
 * the first versions used: they first ask MediaStateDelegate.isFocusOwner(), which is always false in that
 * firmware, so they send nothing and still answer 0. An answer of 0 therefore proves nothing.
 */
final class CarCluster {
    private static final String LIBRARY = "android.hardware.bydauto.";
    private static final String CLUSTER = LIBRARY + "instrument.BYDAutoInstrumentDevice";
    /** A BYD system app that carries the library, for head units whose Android doesn't have it. */
    private static final String CARRIER = "com.byd.data.collect";
    /** The signal takes 247 bytes; an even number keeps UTF-16 letters whole. */
    private static final int TITLE_BYTES = 246;
    private static final long TRY_AGAIN_MS = 30_000L;

    private final Context app;
    private final int source;
    private final Handler sender;

    // The rest is used on the sender's thread only.
    private final Map<String, Integer> numbers = new HashMap<>();
    private final Map<String, String> lastAnswers = new HashMap<>();
    private Class<?> type;
    private Object cluster;
    private ClassLoader library;
    private long notBefore;
    private boolean refused;

    CarCluster(Context app, int source) {
        this.app = app;
        this.source = source;
        HandlerThread thread = new HandlerThread("BydCluster", Process.THREAD_PRIORITY_BACKGROUND);
        thread.start();
        sender = new Handler(thread.getLooper());
    }

    /** True when this isn't a BYD head unit. */
    static boolean missing(Context app) {
        try {
            app.getClassLoader().loadClass(CLUSTER);
            return false;
        } catch (ClassNotFoundException | LinkageError notInAndroid) {
            return carrier(app) == null;
        }
    }

    private static ApplicationInfo carrier(Context app) {
        try {
            return app.getPackageManager().getApplicationInfo(CARRIER, 0);
        } catch (PackageManager.NameNotFoundException none) {
            return null;
        }
    }

    /** Shows [song]. Only the newest is worth sending, so one that still waits is dropped. */
    void show(Song song) {
        instead(() -> {
            // The order and the values that showed the song in the car.
            send("INSTRUMENT_MUSIC_SOURCE_SET", source);
            send("INSTRUMENT_MUSIC_INFO_SET", bytes(song.title));
            send("INSTRUMENT_RADIO_STATE_SET", 2);
            send("INSTRUMENT_MUSIC_STATE_SET", song.state);
            send("INSTRUMENT_MUSIC_PLAYBACK_PROGRESS_SET", song.percent);
        });
    }

    /** Takes the song away. */
    void clear() {
        instead(() -> {
            send("INSTRUMENT_MUSIC_INFO_SET", bytes(" "));
            send("INSTRUMENT_MUSIC_STATE_SET", Song.STOPPED);
        });
    }

    private void instead(Runnable signals) {
        sender.removeCallbacksAndMessages(null);
        sender.post(() -> {
            if (opened()) signals.run();
        });
    }

    /** UTF-16LE without a mark, as BYD sends it. A title that is too long never ends in half a character. */
    private static byte[] bytes(String title) {
        int end = Math.min(title.length(), TITLE_BYTES / 2);
        if (end < title.length() && Character.isHighSurrogate(title.charAt(end - 1))) end--;
        return title.substring(0, end).getBytes(StandardCharsets.UTF_16LE);
    }

    private boolean opened() {
        if (cluster != null) return true;
        if (refused || SystemClock.elapsedRealtime() < notBefore) return false;
        notBefore = SystemClock.elapsedRealtime() + TRY_AGAIN_MS;
        try {
            type = clusterClass();
            library = type.getClassLoader();
            cluster = type.getMethod("getInstance", Context.class).invoke(null, new Allowed(app));
            answer("cluster", cluster == null ? "not there" : "connected, music source " + source);
        } catch (Exception | LinkageError e) {
            problem("cluster", e);
        }
        return cluster != null;
    }

    private Class<?> clusterClass() throws Exception {
        try {
            return Class.forName(CLUSTER, true, app.getClassLoader());
        } catch (ClassNotFoundException notInAndroid) {
            ApplicationInfo carrier = carrier(app);
            // Code of another app runs in this one here, so it must be one that came with the car.
            boolean system = carrier != null && (carrier.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
            if (!system) throw notInAndroid;
            int withCode = Context.CONTEXT_IGNORE_SECURITY | Context.CONTEXT_INCLUDE_CODE;
            return Class.forName(CLUSTER, true, app.createPackageContext(CARRIER, withCode).getClassLoader());
        }
    }

    /** Sends one signal, a whole number or bytes. One the car doesn't have, or doesn't take, doesn't stop the others. */
    private void send(String signal, Object value) {
        if (cluster == null) return;
        try {
            Integer number = numbers.get(signal);
            if (number == null) {
                // The numbers differ between cars, so they are only ever read from this car's own list.
                number = Class.forName(LIBRARY + "BYDAutoFeatureIds$Instrument", true, library).getField(signal).getInt(null);
                numbers.put(signal, number);
            }
            Class<?> holder = Class.forName(LIBRARY + "BYDAutoEventValue", true, library);
            Object event = holder.getConstructor().newInstance();
            holder.getField(value instanceof byte[] ? "bufferDataValue" : "intValue").set(event, value);
            Object said = type.getMethod("set", int[].class, holder).invoke(cluster, new int[]{number}, event);
            answer(signal, "0x" + Integer.toHexString(number) + " = " + said);
        } catch (Exception | LinkageError e) {
            problem(signal, e);
        }
    }

    private void problem(String what, Throwable e) {
        Throwable root = e;
        for (Throwable next = e; next != null; next = next.getCause()) root = next;
        answer(what, "! " + root);
        if (root instanceof SecurityException) {
            // The car said no for good: it isn't asked again.
            refused = true;
            cluster = null;
        }
    }

    /** Logs the car's answer when it is another one than last time. */
    private void answer(String what, String text) {
        String last = lastAnswers.put(what, text);
        if (!text.equals(last)) Log.i(ClusterRelay.TAG, what + " " + text);
    }

    /**
     * BYD's library checks the instrument permissions on the Context it is given before it talks to the car's service.
     * Only those checks pass here; the service still does its own.
     */
    private static final class Allowed extends ContextWrapper {
        private static final int YES = PackageManager.PERMISSION_GRANTED;

        Allowed(Context app) { super(app); }

        private static boolean ours(String p) { return p != null && p.startsWith("android.permission.BYDAUTO_INSTRUMENT_"); }

        @Override public int checkSelfPermission(String p) { return ours(p) ? YES : super.checkSelfPermission(p); }
        @Override public int checkCallingPermission(String p) { return ours(p) ? YES : super.checkCallingPermission(p); }
        @Override public int checkCallingOrSelfPermission(String p) { return ours(p) ? YES : super.checkCallingOrSelfPermission(p); }
        @Override public int checkPermission(String p, int pid, int uid) { return ours(p) ? YES : super.checkPermission(p, pid, uid); }
        @Override public void enforceCallingPermission(String p, String m) { if (!ours(p)) super.enforceCallingPermission(p, m); }
        @Override public void enforceCallingOrSelfPermission(String p, String m) { if (!ours(p)) super.enforceCallingOrSelfPermission(p, m); }
        @Override public void enforcePermission(String p, int pid, int uid, String m) { if (!ours(p)) super.enforcePermission(p, pid, uid, m); }
    }
}
