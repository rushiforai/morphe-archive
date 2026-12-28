package app.spotifybyd.extension.cluster;

import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.media.MediaMetadata;
import android.media.browse.MediaBrowser;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * "Song on the BYD instrument cluster": shows the song Spotify or YouTube Music plays, its state and its progress on
 * the BYD instrument cluster. The player part is ported from BYD Multi Patcher's cluster relay (MIT, see NOTICE).
 * <p>
 * Runs in the music app's own process: it connects to the app's own player (Spotify's SpotifyMediaBrowserService,
 * YouTube Music's own media browser service), follows its media session, and sends the title, play / pause / stop and
 * the progress (0-100 %) to BYD's BYDAutoInstrumentDevice. Nothing is sent outside the car.
 * <p>
 * It uses set(ids, value) with BYD's INSTRUMENT_MUSIC_* signals, as BYD's own MediaController does and as was seen to
 * work on a BYD Destroyer 05 (firmware 13.1.32.2608010.1). Not BYD's sendMusicName() and its sisters, which the
 * versions before 1.4.0 used: they first ask MediaStateDelegate.isFocusOwner(), which is always false in that
 * firmware, so they send nothing and still answer 0. An answer of 0 therefore proves nothing.
 * <p>
 * Logcat tag: {@code SpotifyBydCluster}.
 */
public final class ClusterRelay {
    private static final String TAG = "SpotifyBydCluster";
    private static final String SERVICE = "com.spotify.mediabrowserservice.mediabrowserservice.SpotifyMediaBrowserService";
    private static final String BYD_DEVICE = "android.hardware.bydauto.instrument.BYDAutoInstrumentDevice";
    private static final String OEM_PACKAGE = "com.byd.data.collect";
    private static final long CONNECT_RETRY_MS = 3_000L;
    private static final String BYD_IDS = "android.hardware.bydauto.BYDAutoFeatureIds$Instrument";
    private static final String BYD_VALUE = "android.hardware.bydauto.BYDAutoEventValue";
    /** Everything is sent again this often while a song plays: BYD's MediaController may write over it. */
    private static final long SEND_EVERY_MS = 1_500L;
    /** A pause is sent this many times, then the cluster is left to whatever plays next (such as the radio). */
    private static final int PAUSE_SENDS = 2;
    private static final long DEVICE_RETRY_MS = 30_000L;
    private static final int MAX_TITLE_BYTES = 246;
    /** Not one of BYD's states: the player is between songs, so the state sent last stays. */
    private static final int KEEP_STATE = 0;
    private static final int BYD_MUSIC_PLAY = 1, BYD_MUSIC_PAUSE = 2, BYD_MUSIC_STOP = 3;

    private static ClusterRelay instance;

    private final Context context;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private MediaBrowser browser;
    private MediaController controller;
    private int generation;

    // What the cluster shows now, as far as this relay sent it (main thread).
    private boolean showing;
    private int pauseSends;
    private String lastTitle;
    private int lastState;

    // BYD's side: only on the sender thread.
    private final Handler sender;
    private Object device;
    private Method set;
    private Constructor<?> newValue;
    private Field intValue, bufferValue;
    private ClassLoader bydLoader;
    private final Map<String, Integer> ids = new HashMap<>();
    private final Map<String, String> logged = new HashMap<>();
    private long nextDeviceTry;
    private boolean denied;

    private final MediaController.Callback callback = new MediaController.Callback() {
        @Override
        public void onMetadataChanged(MediaMetadata metadata) {
            sync(false);
        }

        @Override
        public void onPlaybackStateChanged(PlaybackState state) {
            sync(false);
        }

        @Override
        public void onSessionDestroyed() {
            stopped();
            reconnectLater();
        }
    };

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            sync(true);
            handler.postDelayed(this, SEND_EVERY_MS);
        }
    };

    private ClusterRelay(Context context) {
        this.context = context;
        HandlerThread thread = new HandlerThread("BydCluster", Process.THREAD_PRIORITY_BACKGROUND);
        thread.start();
        sender = new Handler(thread.getLooper());
    }

    /** Starts the relay once per process (main thread). */
    static void start(Context context) {
        if (instance != null || context == null) return;
        if (!isByd(context)) {
            Log.i(TAG, "Not a BYD head unit: no instrument cluster relay");
            return;
        }
        instance = new ClusterRelay(context);
        instance.handler.post(instance::connect);
    }

    /**
     * Injection point: the start of Spotify's onGetRoot (package, user id). Spotify serves only the apps on its list.
     * Spotify 9.2 gives no player root to itself (com.spotify.music), so Spotify itself (this relay) asks as Waze, a
     * navigation app on the list (as Maps' Live card does), which only reads the song and its state.
     */
    public static String callerName(String name, int uid) {
        return uid == Process.myUid() ? CONNECT_AS : name;
    }

    private static final String CONNECT_AS = "com.waze";

    /**
     * Injection point: the start of Spotify's player caller check (user id, package). True for Spotify itself (this
     * relay): Spotify's list checks its original signature, which a patched app no longer has.
     */
    public static boolean selfCaller(int uid) {
        return uid == Process.myUid();
    }

    /** BYD's instrument API is there (its class, or BYD's data collection app that has it). */
    private static boolean isByd(Context context) {
        try {
            Class.forName(BYD_DEVICE, false, context.getClassLoader());
            return true;
        } catch (Throwable ignored) {
        }
        try {
            context.getPackageManager().getApplicationInfo(OEM_PACKAGE, 0);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Spotify's SpotifyMediaBrowserService, else the app's own media browser service (YouTube Music's). */
    private ComponentName playerService() {
        String self = context.getPackageName();
        try {
            Class.forName(SERVICE, false, context.getClassLoader());
            return new ComponentName(self, SERVICE);
        } catch (Throwable ignored) {
        }
        try {
            Intent intent = new Intent("android.media.browse.MediaBrowserService").setPackage(self);
            List<ResolveInfo> services = context.getPackageManager().queryIntentServices(intent, 0);
            if (services != null) {
                for (ResolveInfo r : services) {
                    if (r.serviceInfo != null) return new ComponentName(self, r.serviceInfo.name);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Could not find the player", t);
        }
        return null;
    }

    /**
     * Injection point (YouTube Music): the start of its player allowlist check. True for the app itself (this relay).
     * [caller]'s toString() is the calling package's name.
     */
    public static boolean allowCaller(Object caller) {
        try {
            ClusterRelay relay = instance;
            return caller != null && relay != null && relay.context.getPackageName().equals(caller.toString());
        } catch (Throwable t) {
            return false;
        }
    }

    private void connect() {
        handler.removeCallbacksAndMessages(null);
        drop();
        final int current = ++generation;
        final MediaBrowser[] holder = new MediaBrowser[1];
        ComponentName service = playerService();
        if (service == null) {
            Log.w(TAG, "No player (media browser service) in " + context.getPackageName());
            return;
        }
        holder[0] = new MediaBrowser(context, service,
                new MediaBrowser.ConnectionCallback() {
                    @Override
                    public void onConnected() {
                        if (current != generation) return;
                        try {
                            controller = new MediaController(context, holder[0].getSessionToken());
                            controller.registerCallback(callback, handler);
                            Log.i(TAG, "Connected to the player");
                            failures = 0;
                            handler.removeCallbacks(tick);
                            handler.post(tick);
                        } catch (Throwable t) {
                            Log.w(TAG, "The player has no session", t);
                            reconnectLater();
                        }
                    }

                    @Override
                    public void onConnectionSuspended() {
                        if (current == generation) reconnectLater();
                    }

                    @Override
                    public void onConnectionFailed() {
                        if (current != generation) return;
                        Log.w(TAG, "The player refused the connection");
                        reconnectLater();
                    }
                }, null);
        browser = holder[0];
        try {
            browser.connect();
        } catch (Throwable t) {
            Log.w(TAG, "Could not connect to the player", t);
            reconnectLater();
        }
    }

    private int failures;

    private void reconnectLater() {
        generation++;
        handler.removeCallbacksAndMessages(null);
        drop();
        // 3 s, then longer after each failure in a row (up to a minute), so a refusing player isn't asked every 3 s.
        long delay = Math.min(CONNECT_RETRY_MS << Math.min(failures, 5), 60_000L);
        failures++;
        handler.postDelayed(this::connect, delay);
    }

    private void drop() {
        MediaController c = controller;
        controller = null;
        if (c != null) {
            try {
                c.unregisterCallback(callback);
            } catch (Throwable ignored) {
            }
        }
        MediaBrowser b = browser;
        browser = null;
        if (b != null) {
            try {
                b.disconnect();
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * Sends what plays now. The players report the same song many times in a row, so a report ([repeat] false) sends
     * only a new title or state; everything else waits for the next repeat.
     */
    private void sync(boolean repeat) {
        MediaController c = controller;
        if (c == null) return;
        MediaMetadata metadata;
        PlaybackState playback;
        try {
            metadata = c.getMetadata();
            playback = c.getPlaybackState();
        } catch (Throwable t) {
            return;
        }
        if (playback == null) return;
        int state = mapState(playback.getState());
        if (state == KEEP_STATE) {
            if (!showing) return;
            state = pauseSends > 0 ? BYD_MUSIC_PAUSE : BYD_MUSIC_PLAY;
        }
        if (state == BYD_MUSIC_STOP) {
            stopped();
            return;
        }
        String title = null;
        if (metadata != null) {
            title = metadata.getString(MediaMetadata.METADATA_KEY_TITLE);
            if (TextUtils.isEmpty(title)) title = metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE);
        }
        if (TextUtils.isEmpty(title)) title = lastTitle;
        if (title == null || (!repeat && title.equals(lastTitle) && state == lastState)) return;
        if (state == BYD_MUSIC_PAUSE) {
            // A song paused before anything played (the app just opened) doesn't take the cluster over.
            if (!showing || pauseSends >= PAUSE_SENDS) return;
            pauseSends++;
        } else {
            showing = true;
            pauseSends = 0;
        }
        int progress = 0;
        if (metadata != null) {
            long duration = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION);
            if (duration > 0L) progress = (int) Math.max(0L, Math.min(100L, position(playback) * 100L / duration));
        }
        lastTitle = title;
        lastState = state;
        final String shown = title;
        final int bydState = state, percent = progress;
        sender.removeCallbacksAndMessages(null);
        sender.post(() -> send(shown, bydState, percent));
    }

    /** The player stopped. After a pause the cluster may already show something else, so it is cleared only from play. */
    private void stopped() {
        if (showing && pauseSends == 0) {
            sender.removeCallbacksAndMessages(null);
            sender.post(this::clear);
        }
        showing = false;
        pauseSends = 0;
        lastTitle = null;
        lastState = 0;
    }

    private static long position(PlaybackState state) {
        long position = Math.max(0L, state.getPosition());
        if (state.getState() == PlaybackState.STATE_PLAYING && state.getPlaybackSpeed() != 0f) {
            long updated = state.getLastPositionUpdateTime();
            if (updated > 0L) {
                position += (long) (Math.max(0L, SystemClock.elapsedRealtime() - updated) * state.getPlaybackSpeed());
            }
        }
        return position;
    }

    private static int mapState(int state) {
        switch (state) {
            case PlaybackState.STATE_PLAYING:
                return BYD_MUSIC_PLAY;
            case PlaybackState.STATE_PAUSED:
                return BYD_MUSIC_PAUSE;
            case PlaybackState.STATE_NONE:
            case PlaybackState.STATE_STOPPED:
            case PlaybackState.STATE_ERROR:
                return BYD_MUSIC_STOP;
            default:
                return KEEP_STATE;
        }
    }

    // ---- BYD's side (sender thread) ----

    /** The order and the values that showed the song in the car. */
    private void send(String title, int state, int progress) {
        if (!device()) return;
        set("INSTRUMENT_MUSIC_SOURCE_SET", musicSource());
        set("INSTRUMENT_MUSIC_INFO_SET", titleBytes(title));
        set("INSTRUMENT_RADIO_STATE_SET", 2);
        set("INSTRUMENT_MUSIC_STATE_SET", state);
        set("INSTRUMENT_MUSIC_PLAYBACK_PROGRESS_SET", progress);
    }

    private void clear() {
        if (!device()) return;
        set("INSTRUMENT_MUSIC_INFO_SET", titleBytes(" "));
        set("INSTRUMENT_MUSIC_STATE_SET", BYD_MUSIC_STOP);
    }

    /** UTF-16LE, cut to what the signal takes without splitting a character in two. */
    private static byte[] titleBytes(String title) {
        int chars = Math.min(title.length(), MAX_TITLE_BYTES / 2);
        if (chars < title.length() && Character.isHighSurrogate(title.charAt(chars - 1))) chars--;
        return title.substring(0, chars).getBytes(StandardCharsets.UTF_16LE);
    }

    private boolean device() {
        if (device != null) return true;
        long now = SystemClock.elapsedRealtime();
        if (denied || now < nextDeviceTry) return false;
        nextDeviceTry = now + DEVICE_RETRY_MS;
        try {
            Class<?> deviceClass = loadBydClass();
            bydLoader = deviceClass.getClassLoader();
            Class<?> value = Class.forName(BYD_VALUE, true, bydLoader);
            newValue = value.getConstructor();
            intValue = value.getField("intValue");
            bufferValue = value.getField("bufferDataValue");
            set = deviceClass.getMethod("set", int[].class, value);
            Object d = deviceClass.getMethod("getInstance", Context.class).invoke(null, new InstrumentContext(context));
            if (d == null) throw new IllegalStateException("no instrument device");
            device = d;
            Log.i(TAG, "BYD instrument cluster connected, music source " + musicSource());
            return true;
        } catch (Throwable t) {
            failed("instrument cluster", t);
            return false;
        }
    }

    private Class<?> loadBydClass() throws Exception {
        try {
            return Class.forName(BYD_DEVICE, true, context.getClassLoader());
        } catch (ClassNotFoundException missing) {
            ApplicationInfo info = context.getPackageManager().getApplicationInfo(OEM_PACKAGE, 0);
            if ((info.flags & (ApplicationInfo.FLAG_SYSTEM | ApplicationInfo.FLAG_UPDATED_SYSTEM_APP)) == 0) {
                throw new SecurityException("BYD's provider package is not a system app");
            }
            Context oem = context.createPackageContext(OEM_PACKAGE,
                    Context.CONTEXT_INCLUDE_CODE | Context.CONTEXT_IGNORE_SECURITY);
            return Class.forName(BYD_DEVICE, true, oem.getClassLoader());
        }
    }

    /**
     * The music source the cluster is told (BYD's MUSIC_SOURCE_* numbers): local music (1), for YouTube Music. For
     * Spotify the patch returns Spotify (18) here. With no source set, or 26, the car showed nothing.
     */
    private static int musicSource() {
        return 1;
    }

    private void set(String signal, Object value) {
        if (device == null) return;
        try {
            Integer id = ids.get(signal);
            if (id == null) {
                // The numbers differ between cars, so they are only ever read from this car's own list.
                id = Class.forName(BYD_IDS, true, bydLoader).getField(signal).getInt(null);
                ids.put(signal, id);
            }
            Object event = newValue.newInstance();
            if (value instanceof byte[]) bufferValue.set(event, value);
            else intValue.setInt(event, (Integer) value);
            Object answer = set.invoke(device, new int[]{id}, event);
            log(signal, "0x" + Integer.toHexString(id) + " answered " + answer);
        } catch (Throwable t) {
            failed(signal, t);
        }
    }

    /** Logs an answer only when it differs from the signal's last one. */
    private void log(String signal, String text) {
        if (!text.equals(logged.put(signal, text))) Log.i(TAG, signal + " " + text);
    }

    private void failed(String what, Throwable t) {
        log(what, "failed: " + describe(t));
        if (unwrap(t) instanceof SecurityException) {
            // Denied for good: stop asking.
            denied = true;
            device = null;
        }
    }

    private static Throwable unwrap(Throwable error) {
        Throwable cause = error;
        while ((cause instanceof InvocationTargetException || cause instanceof ExceptionInInitializerError)
                && cause.getCause() != null) {
            cause = cause.getCause();
        }
        return cause;
    }

    private static String describe(Throwable error) {
        Throwable t = unwrap(error);
        String message = t.getMessage();
        return t.getClass().getSimpleName() + (TextUtils.isEmpty(message) ? "" : ": " + message);
    }

    /**
     * BYD's SDK checks the instrument permissions on the Context given to getInstance(). Only those client-side checks
     * pass here; BYD's service still enforces its own.
     */
    private static final class InstrumentContext extends ContextWrapper {
        InstrumentContext(Context base) {
            super(base);
        }

        private static boolean instrument(String permission) {
            return "android.permission.BYDAUTO_INSTRUMENT_COMMON".equals(permission)
                    || "android.permission.BYDAUTO_INSTRUMENT_GET".equals(permission)
                    || "android.permission.BYDAUTO_INSTRUMENT_SET".equals(permission);
        }

        @Override
        public int checkPermission(String permission, int pid, int uid) {
            return instrument(permission) ? PackageManager.PERMISSION_GRANTED : super.checkPermission(permission, pid, uid);
        }

        @Override
        public int checkCallingPermission(String permission) {
            return instrument(permission) ? PackageManager.PERMISSION_GRANTED : super.checkCallingPermission(permission);
        }

        @Override
        public int checkCallingOrSelfPermission(String permission) {
            return instrument(permission) ? PackageManager.PERMISSION_GRANTED
                    : super.checkCallingOrSelfPermission(permission);
        }

        @Override
        public int checkSelfPermission(String permission) {
            return instrument(permission) ? PackageManager.PERMISSION_GRANTED : super.checkSelfPermission(permission);
        }

        @Override
        public void enforcePermission(String permission, int pid, int uid, String message) {
            if (!instrument(permission)) super.enforcePermission(permission, pid, uid, message);
        }

        @Override
        public void enforceCallingPermission(String permission, String message) {
            if (!instrument(permission)) super.enforceCallingPermission(permission, message);
        }

        @Override
        public void enforceCallingOrSelfPermission(String permission, String message) {
            if (!instrument(permission)) super.enforceCallingOrSelfPermission(permission, message);
        }
    }
}
