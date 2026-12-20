package io.github.sabopura.violatv.playback;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import java.lang.ref.WeakReference;
import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import io.github.sabopura.violatv.core.App;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Trace;

/**
 * Feature D20. While the switch is on and one of its ticked moments holds (the network is metered, the phone lies face
 * down with its proximity sensor covered) and the player on the stream screen can be seen, that player plays its
 * stream's audio-only rendition, so no video is fetched or decoded. It goes back to what played before (a quality, or
 * auto) once none holds and the player can be seen. This is what Twitch's own React Native player does in the
 * background (AudioOnlyRenditionIntent), through IVS's public API, so Twitch's saved quality is never written: a
 * quality the viewer picks meanwhile stays, and is not undone.
 *
 * With the screen off or the app out of sight, Twitch itself already plays only the audio, in its background playback
 * service (measured on 32.2.0, live and videos: 0.4 to 0.7 Mbps against 8 for 1080p60), so those moments are left to
 * it: a second switch there only lengthens the silence Twitch's own takes. A dropped player waits for that time out of
 * sight and comes back once it can be seen.
 *
 * A moment's start drops the video once, without clearing IVS's buffer, so the sound plays on; the way back clears it,
 * so the video shows at once (a smooth way back kept the picture still for seconds). A new load of the player while a
 * moment holds drops it again once it plays, since Twitch then puts its own quality back. The face-down sensors listen
 * only while that moment is ticked and the player can be seen.
 */
final class AudioOnly {
    private static final int FEATURE = Features.PLAYBACK_AUDIO_ONLY;
    static final String AUDIO_ONLY = "audio_only";
    static final String AUTO = "auto";
    static final String MOBILE = "the network is metered";
    static final String MANUAL = "chosen by the viewer";
    /** How often, and how many times, a load is looked at until it plays. */
    static final long LOAD_POLL_MILLIS = 500;
    static final int LOAD_POLLS = 40;
    /** The phone counts as face down once it has lain so (screen to the table, the sensor covered) this long. */
    static final long FACE_DOWN_NANOS = 1_000_000_000L;
    /** Gravity along the screen's axis, in m/s², past which the screen faces down (9.8 when flat), and back up. */
    static final float DOWN = -8f;
    static final float UP = -5f;
    /** Whether IVS switches without clearing its buffer: on the way to audio only (no silence), and on the way back to video. */
    static final boolean SMOOTH_DROP = true;
    static final boolean SMOOTH_RESTORE = false;
    private static final Runnable POLL = AudioOnly::poll;

    /** The IVS player whose video this feature dropped, and what it played before (a quality's name, or auto). */
    private static WeakReference<Object> dropped = new WeakReference<>(null);
    private static String before;
    /** Manual 1-tap audio-only override bound to the current stream's presenter, and whether IVS reached audio yet. */
    private static WeakReference<Object> manualPresenter = new WeakReference<>(null);
    private static boolean manualSeenAudio;
    /** Automatic rule suppression bound to the current stream's presenter when the viewer taps Off while auto holds. */
    private static WeakReference<Object> suppressedPresenter = new WeakReference<>(null);
    /** Whether a moment held at the last look, and whether its drop still waits for the player to know its qualities. */
    private static boolean wanted;
    private static boolean pending;
    private static boolean watching;
    private static boolean hasLifecycle;
    /** The app's started screens (identity hashes), so the app is out of sight when there are none. */
    private static final Set<Integer> STARTED = new HashSet<>();
    private static SensorManager sensors;
    private static boolean sensing;
    /** Since when (sensor time) the phone lies face down, or 0; and whether the proximity sensor is covered. */
    private static long downSince;
    private static boolean down;
    private static boolean near;
    private static long last;
    private static int polls;

    private AudioOnly() {
    }

    /** A player took its view on the stream screen (the player's shared hooks): the watch starts with the first. */
    static void attached(View shown) {
        try {
            syncManual(OnScreen.last(), OnScreen.media(OnScreen.last()));
            if (!on() && !manualHolding()) return;
            Context context = shown.getContext();
            Activity activity = activity(context);
            if (activity != null && shown.getWindowVisibility() == View.VISIBLE) STARTED.add(System.identityHashCode(activity));
            watch(context.getApplicationContext());
            look();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** The player on screen ticks in [shown] (every two seconds while it is in the window): the switch may have changed. */
    static void tick(View shown) {
        if (watching) look();
        else attached(shown);
    }

    /** The native player is about to load: while a moment holds, its video is dropped again once it plays. */
    static void loading(Object player) {
        try {
            if (!wanted || (!on() && !manualHolding())) return;
            Object media = PlayerEvents.mediaOf(player);
            if (media != null && media == OnScreen.media(OnScreen.last())) follow();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /**
     * Watches the player for [LOAD_POLLS] looks: Twitch puts its own quality back once a load plays, and when the app
     * shows again after its own audio-only time in the background, so the video is dropped again then.
     */
    static void follow() {
        polls = LOAD_POLLS;
        OnScreen.main().removeCallbacks(POLL);
        OnScreen.main().postDelayed(POLL, LOAD_POLL_MILLIS);
    }

    static void poll() {
        try {
            Object media = OnScreen.media(OnScreen.last());
            if (!wanted || (!on() && !manualHolding()) || media == null || polls-- <= 0) {
                polls = 0;
                return;
            }
            if ("PLAYING".equals(String.valueOf(PlayerEvents.stateOf(media))) && !onAudio(media)) {
                polls = 0;
                drop(media, "Twitch played video again");
            } else {
                OnScreen.main().postDelayed(POLL, LOAD_POLL_MILLIS);
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** Registers the watchers once, on the app's context [app]. Twitch's manifest asks for ACCESS_NETWORK_STATE (32.2.0). */
    @SuppressLint("MissingPermission")
    static void watch(Context app) {
        if (watching) return;
        watching = true;
        if (app instanceof Application) {
            ((Application) app).registerActivityLifecycleCallbacks(new Screens());
            hasLifecycle = true;
        }
        ConnectivityManager connectivity = (ConnectivityManager) app.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivity != null) connectivity.registerDefaultNetworkCallback(new Networks());
        sensors = (SensorManager) app.getSystemService(Context.SENSOR_SERVICE);
    }

    /** Looks at the moments and the player: drops the video when a moment starts, puts it back once none holds and it can be seen. */
    static void look() {
        try {
            boolean on = on();
            Object current = OnScreen.last();
            Object media = OnScreen.media(current);
            syncManual(current, media);
            boolean manual = manualHolding();
            // A screen of the app is started while it shows: not with the screen off or locked, nor out of sight.
            View shownView = OnScreen.view();
            boolean seen = hasLifecycle ? !STARTED.isEmpty() : (shownView != null && shownView.getWindowVisibility() == View.VISIBLE);
            sense(on && !STARTED.isEmpty() && Settings.checked(Features.CHECK_PLAYBACK_AUDIO_ONLY_FACE_DOWN) && OnScreen.presenter() != null);
            String autoWhy = !on ? null
                    : Settings.checked(Features.CHECK_PLAYBACK_AUDIO_ONLY_MOBILE) && DefaultQuality.metered() ? MOBILE
                    : faceDown() ? "the phone is face down"
                    : null;
            if (seen && autoWhy == null) suppressedPresenter = new WeakReference<>(null);
            String why = !seen ? null
                    : manual ? MANUAL
                    : suppressedHolding() ? null
                    : autoWhy;
            boolean want = why != null;
            if (want) {
                if (!wanted || pending || (manual && media != null && dropped.get() != media && !onAudio(media))) {
                    boolean waited = pending;
                    // Already on audio only as the app shows again: Twitch's own, which it ends by playing video.
                    if (!wanted && media != null && onAudio(media)) follow();
                    pending = !drop(media, why);
                    if (pending && !waited) Trace.note(FEATURE, why + ", but the player isn't ready yet");
                }
            } else {
                pending = false;
                if (dropped.get() != null && (seen || (!on && !manual))) restore();
            }
            wanted = want;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /**
     * Plays [media]'s audio-only rendition, keeping what it played to put back; false while it can't yet (no player, or
     * its qualities still unknown). A player already on audio only is left as it is, and later left there too, unless
     * this feature dropped it (a new load, which played video again until now).
     */
    static boolean drop(Object media, String why) {
        if (media == null) return false;
        Collection<?> qualities = qualities(media);
        if (qualities == null || qualities.isEmpty()) return false;
        Object audio = audioOf(qualities);
        if (audio == null) {
            Trace.note(FEATURE, "no audio-only version among " + qualities.size() + " qualities");
            return true;
        }
        if (onAudio(media)) return true;
        Object playing = autoQuality(media) ? null : quality(media);
        before = playing == null ? AUTO : name(playing);
        dropped = new WeakReference<>(media);
        setAutoQuality(media, false);
        setQuality(media, audio, SMOOTH_DROP);
        manualSeenAudio = onAudio(media);
        note("audio only, as " + why + " (it played " + before + ")");
        // The picture stands still meanwhile: on mobile data the viewer is told why, and how to get it back.
        Context context = App.context();
        if (MOBILE.equals(why) && context != null) {
            Notice.show(context, "Audio only on mobile data. Pick a quality in the player for video.",
                    "モバイル通信のため音だけにしました。映像はプレイヤーで画質を選ぶと戻ります。");
        }
        return true;
    }

    /**
     * Puts back what the dropped player played, unless it plays something else by now (the viewer picked, or a new
     * load), or is no longer the player on screen (closed meanwhile: a released IVS player is never touched).
     */
    static void restore() {
        Object media = dropped.get();
        dropped = new WeakReference<>(null);
        boolean reached = manualSeenAudio;
        manualSeenAudio = false;
        polls = 0;
        OnScreen.main().removeCallbacks(POLL);
        if (media != OnScreen.media(OnScreen.last()) || (!onAudio(media) && (reached || autoQuality(media)))) return;
        Collection<?> qualities = qualities(media);
        // The list can be gone for a moment (a reload): then auto brings the picture back rather than nothing.
        Object back = AUTO.equals(before) || qualities == null ? null : named(qualities, before);
        if (back == null) setAutoQuality(media, true);
        else setQuality(media, back, SMOOTH_RESTORE);
        note("video again (" + (back == null ? AUTO : before) + ")");
    }

    /** Whether [media] plays its audio-only rendition (picked, not by auto). */
    static boolean onAudio(Object media) {
        Collection<?> qualities = qualities(media);
        Object audio = qualities == null ? null : audioOf(qualities);
        Object playing = audio == null || autoQuality(media) ? null : quality(media);
        return playing != null && Objects.equals(name(audio), name(playing));
    }

    /** The audio-only rendition among [qualities] (IVS gives it no size), or null. */
    static Object audioOf(Collection<?> qualities) {
        for (Object quality : qualities) {
            if (quality == null) continue;
            if (AUDIO_ONLY.equals(name(quality))
                    || (width(quality) == 0 && height(quality) == 0)) return quality;
        }
        return null;
    }

    static Object named(Collection<?> qualities, String name) {
        for (Object quality : qualities) {
            if (quality != null && name.equals(name(quality))) return quality;
        }
        return null;
    }

    /** Listens to the motion and proximity sensors while [needed], and stops as soon as it isn't (battery). */
    static void sense(boolean needed) {
        if (needed == sensing || sensors == null) return;
        Sensor motion = sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        if (motion == null) return;
        sensing = needed;
        downSince = 0;
        down = false;
        near = false;
        if (!needed) {
            sensors.unregisterListener(Motion.LISTENER);
            return;
        }
        Sensor proximity = sensors.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        // Without a proximity sensor, lying flat face down is enough.
        near = proximity == null;
        sensors.registerListener(Motion.LISTENER, motion, SensorManager.SENSOR_DELAY_NORMAL);
        if (proximity != null) sensors.registerListener(Motion.LISTENER, proximity, SensorManager.SENSOR_DELAY_NORMAL);
    }

    /** Whether the phone has lain face down, its proximity sensor covered, for [FACE_DOWN_NANOS] by the last reading. */
    static boolean faceDown() {
        return sensing && down && near && downSince != 0 && last - downSince >= FACE_DOWN_NANOS;
    }

    /** A reading of [type] ([value]: gravity along the screen's axis, or the distance; [range]: the sensor's) at [time]. */
    static void sensed(int type, float value, float range, long time) {
        boolean was = faceDown();
        if (type == Sensor.TYPE_PROXIMITY) near = value < range;
        else down = down ? value < UP : value < DOWN;
        if (!down || !near) downSince = 0;
        else if (downSince == 0) downSince = time;
        last = time;
        if (faceDown() != was) look();
    }

    /** The screen [context] belongs to, or null. */
    static Activity activity(Context context) {
        for (Context at = context; at instanceof android.content.ContextWrapper; at = ((android.content.ContextWrapper) at).getBaseContext()) {
            if (at instanceof Activity) return (Activity) at;
        }
        return null;
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    static boolean manualAllowed() {
        return !Settings.paused() && !Guard.failed(FEATURE);
    }

    /** Whether one of this feature's moments or a viewer's manual toggle holds now (another feature leaves it so). */
    static boolean holding() {
        return wanted && (on() || manualHolding());
    }

    private static boolean manualHolding() {
        Object held = manualPresenter.get();
        return held != null && held == OnScreen.last() && manualAllowed();
    }

    private static boolean suppressedHolding() {
        Object held = suppressedPresenter.get();
        return held != null && held == OnScreen.last() && manualAllowed();
    }

    private static void clearManual() {
        manualPresenter = new WeakReference<>(null);
    }

    private static void syncManual(Object presenter, Object media) {
        if (!manualAllowed()) {
            clearManual();
            suppressedPresenter = new WeakReference<>(null);
            return;
        }
        Object suppressed = suppressedPresenter.get();
        if (suppressed != null && presenter != suppressed) {
            suppressedPresenter = new WeakReference<>(null);
        }
        if (media != null && dropped.get() == media && onAudio(media)) {
            manualSeenAudio = true;
        }
        Object held = manualPresenter.get();
        if (held == null) return;
        if (presenter == null || presenter != held) {
            clearManual();
            if (!on()) {
                dropped = new WeakReference<>(null);
                wanted = false;
                pending = false;
            }
            return;
        }
        if (media == null) return;
        Collection<?> qualities = qualities(media);
        if (qualities == null || qualities.isEmpty()) return;
        if (audioOf(qualities) == null) {
            clearManual();
        } else if (onAudio(media)) {
            manualSeenAudio = true;
        } else if (dropped.get() == media && manualSeenAudio && wanted && !pending && polls <= 0) {
            clearManual();
            dropped = new WeakReference<>(null);
            wanted = false;
        }
    }

    /** Whether the player menu and Clear Stage can offer the 1-tap audio-only toggle on the active stream. */
    static boolean menuShown() {
        try {
            if (!manualAllowed()) return false;
            Object media = OnScreen.media(OnScreen.presenter());
            if (media == null) return false;
            Collection<?> qualities = qualities(media);
            return qualities == null || qualities.isEmpty() || audioOf(qualities) != null;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    /** Whether the player on screen is currently in audio-only mode (manual toggle, automatic rule, or IVS rendition). */
    static boolean active() {
        try {
            if (!manualAllowed()) return false;
            Object presenter = OnScreen.presenter();
            Object media = OnScreen.media(presenter);
            if (media == null) return false;
            syncManual(presenter, media);
            return holding() || manualHolding() || onAudio(media);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    static String menuLabel() {
        return active()
                ? Notice.text("Audio only: On", "音声のみ：オン")
                : Notice.text("Audio only: Off", "音声のみ：オフ");
    }

    /** Flips 1-tap manual audio-only mode on the current stream's player, even when automatic mobile/face-down is off. */
    static void manualToggle() {
        try {
            if (!manualAllowed()) return;
            Object presenter = OnScreen.presenter();
            Object media = OnScreen.media(presenter);
            if (presenter == null || media == null) return;
            View shown = OnScreen.view();
            if (shown != null) {
                Context context = shown.getContext();
                Activity activity = activity(context);
                if (activity != null && shown.getWindowVisibility() == View.VISIBLE) {
                    STARTED.add(System.identityHashCode(activity));
                }
                watch(context.getApplicationContext());
            }
            syncManual(presenter, media);
            if (manualHolding()) {
                clearManual();
                look();
                if (wanted) {
                    suppressedPresenter = new WeakReference<>(presenter);
                    look();
                }
            } else if (wanted) {
                suppressedPresenter = new WeakReference<>(presenter);
                look();
            } else if (onAudio(media)) {
                suppressedPresenter = new WeakReference<>(null);
                setAutoQuality(media, true);
            } else {
                boolean wasSuppressed = suppressedHolding();
                suppressedPresenter = new WeakReference<>(null);
                if (wasSuppressed) look();
                if (!wanted) {
                    manualPresenter = new WeakReference<>(presenter);
                    manualSeenAudio = false;
                    dropped = new WeakReference<>(null);
                    look();
                }
            }
            PlayerMenu.refresh();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    private static void note(String message) {
        Log.i(Guard.TAG, message);
        Trace.note(FEATURE, message);
    }

    /** A bridge: the patch fills this with a call of IVS's Player.getQualities(). */
    static Set<?> qualities(Object media) {
        return null;
    }

    /** A bridge: the patch fills this with a call of IVS's Player.getQuality(). */
    static Object quality(Object media) {
        return null;
    }

    /** A bridge: the patch fills this with a call of IVS's Player.isAutoQualityMode(). */
    static boolean autoQuality(Object media) {
        return false;
    }

    /** A bridge: the patch fills this with a call of IVS's Player.setAutoQualityMode(boolean). */
    static void setAutoQuality(Object media, boolean on) {
    }

    /** A bridge: the patch fills this with a call of IVS's Player.setQuality(Quality, boolean). */
    static void setQuality(Object media, Object quality, boolean smooth) {
    }

    /** A bridge: the patch fills this with a call of IVS's Quality.getName(). */
    static String name(Object quality) {
        return null;
    }

    /** A bridge: the patch fills this with a call of IVS's Quality.getWidth(). */
    static int width(Object quality) {
        return 0;
    }

    /** A bridge: the patch fills this with a call of IVS's Quality.getHeight(). */
    static int height(Object quality) {
        return 0;
    }

    /** The app's screens starting and stopping: the app is out of sight while none is started. */
    static final class Screens implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityStarted(Activity activity) {
            STARTED.add(System.identityHashCode(activity));
            look();
        }

        @Override
        public void onActivityStopped(Activity activity) {
            if (STARTED.remove(System.identityHashCode(activity))) look();
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            if (STARTED.remove(System.identityHashCode(activity))) look();
        }

        @Override
        public void onActivityCreated(Activity activity, Bundle saved) {
        }

        @Override
        public void onActivityResumed(Activity activity) {
        }

        @Override
        public void onActivityPaused(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle out) {
        }
    }

    /** The default network changing (Wi-Fi and mobile data), on the system's thread: looked at on the main one. */
    static final class Networks extends ConnectivityManager.NetworkCallback {
        @Override
        public void onCapabilitiesChanged(Network network, NetworkCapabilities capabilities) {
            OnScreen.main().post(AudioOnly::look);
        }

        @Override
        public void onLost(Network network) {
            OnScreen.main().post(AudioOnly::look);
        }
    }

    /** The motion and proximity sensors, on the main thread. */
    static final class Motion implements SensorEventListener {
        static final Motion LISTENER = new Motion();

        @Override
        public void onSensorChanged(SensorEvent event) {
            try {
                int type = event.sensor.getType();
                sensed(type, type == Sensor.TYPE_PROXIMITY ? event.values[0] : event.values[2], event.sensor.getMaximumRange(), event.timestamp);
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int accuracy) {
        }
    }
}
