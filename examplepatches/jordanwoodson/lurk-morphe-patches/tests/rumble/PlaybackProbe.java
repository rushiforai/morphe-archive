import android.content.Context;
import android.content.res.Configuration;
import android.os.Looper;
import android.view.View;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Fill screen, Skip interval and Sleep timer: measures Media3's real AspectRatioFrameLayout (with the patched
 * onMeasure) in landscape and portrait, runs the seek interval, and the pause the sleep timer reaches through
 * the player service listener, with the settings on and off.
 */
public final class PlaybackProbe {
    private static final String PLAYER_EXT = "io.github.jordanwoodson.extension.shared.rumble.RumblePlayer";
    private static final String SERVICE = "com.rumble.videoplayer.player.RumblePlayerService";

    public static void main(String[] args) {
        ProbeSupport.run("fill screen measure, seek interval and the sleep timer's pause", PlaybackProbe::run);
    }

    private static void run() throws Exception {
        if (Looper.myLooper() == null) Looper.prepareMainLooper();
        Class<?> activityThread = Class.forName("android.app.ActivityThread");
        Object thread = activityThread.getMethod("systemMain").invoke(null);
        Context system = (Context) activityThread.getMethod("getSystemContext").invoke(thread);
        // Without an application, Lurk settings read their registry defaults (ProbeSupport.setting).
        ProbeSupport.set(thread, "mInitialApplication", null);
        fillScreen(system);
        seekInterval();
        sleepTimer();
    }

    private static void fillScreen(Context system) throws Exception {
        Context landscape = withOrientation(system, Configuration.ORIENTATION_LANDSCAPE);
        Context portrait = withOrientation(system, Configuration.ORIENTATION_PORTRAIT);
        // A square video in a 1000 x 500 frame: FIT measures 500 x 500, ZOOM 1000 x 1000.
        ProbeSupport.check(measure(landscape)[0] == 500, "off (the default): FIT in landscape");
        ProbeSupport.setting("fill_screen", "true");
        int[] zoomed = measure(landscape);
        ProbeSupport.check(zoomed[0] == 1000 && zoomed[1] == 1000, "on: ZOOM in landscape, got " + zoomed[0] + "x" + zoomed[1]);
        ProbeSupport.check(measure(portrait)[0] == 500, "on: FIT in portrait");
        Method resize = Class.forName(PLAYER_EXT).getMethod("resizeMode", View.class, int.class);
        ProbeSupport.check((int) resize.invoke(null, new View(landscape), 1) == 1, "on: other modes stay");
        ProbeSupport.setting("fill_screen", "false");
    }

    private static Context withOrientation(Context base, int orientation) {
        Configuration configuration = new Configuration(base.getResources().getConfiguration());
        configuration.orientation = orientation;
        return base.createConfigurationContext(configuration);
    }

    private static int[] measure(Context context) throws Exception {
        Class<?> frameType = Class.forName("androidx.media3.ui.AspectRatioFrameLayout");
        View frame = (View) frameType.getConstructor(Context.class).newInstance(context);
        frameType.getMethod("setResizeMode", int.class).invoke(frame, 0);
        frameType.getMethod("setAspectRatio", float.class).invoke(frame, 1f);
        frame.measure(View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(500, View.MeasureSpec.EXACTLY));
        return new int[]{frame.getMeasuredWidth(), frame.getMeasuredHeight()};
    }

    private static void seekInterval() throws Exception {
        Method seek = Class.forName(PLAYER_EXT).getMethod("seekMillis", int.class);
        ProbeSupport.check((int) seek.invoke(null, 15000) == 15000, "Rumble's 15 s by default");
        ProbeSupport.setting("seek_seconds", "30");
        ProbeSupport.check((int) seek.invoke(null, 15000) == 30000, "30 s while chosen");
        ProbeSupport.setting("seek_seconds", "0");
    }

    private static void sleepTimer() throws Exception {
        Class<?> listenerType = ProbeSupport.type("rumble.sleep_timer.listener");
        Method pause = listenerType.getMethod("lurkPause", Object.class);
        Method rumblePause = ProbeSupport.method("rumble.sleep_timer.player_pause");
        Object listener = ProbeSupport.allocate(listenerType);
        ProbeSupport.check(Boolean.FALSE.equals(pause.invoke(null, new Object())), "not a listener: nothing paused");
        ProbeSupport.check(Boolean.FALSE.equals(pause.invoke(null, listener)), "no service: nothing paused");

        Class<?> serviceType = Class.forName(SERVICE);
        Object service = ProbeSupport.allocate(serviceType);
        for (Field f : listenerType.getDeclaredFields()) {
            if (f.getType() == serviceType) {
                f.setAccessible(true);
                f.set(listener, service);
            }
        }
        ProbeSupport.check(Boolean.FALSE.equals(pause.invoke(null, listener)), "no player: nothing paused");

        // With a player (whose own fields are empty here), the listener reaches Rumble's pause: the one the
        // media session's pause() calls. It fails inside that method, which shows where the call went.
        Object player = ProbeSupport.allocate(rumblePause.getDeclaringClass());
        for (Field f : serviceType.getDeclaredFields()) {
            if (f.getType() == rumblePause.getDeclaringClass()) {
                f.setAccessible(true);
                f.set(service, player);
            }
        }
        Object outcome = ProbeSupport.outcome(pause, null, listener);
        boolean reached = false;
        if (outcome instanceof Throwable) {
            for (StackTraceElement frame : ((Throwable) outcome).getStackTrace()) {
                reached |= frame.getClassName().equals(rumblePause.getDeclaringClass().getName())
                        && frame.getMethodName().equals(rumblePause.getName());
            }
        }
        ProbeSupport.check(Boolean.TRUE.equals(outcome) || reached,
                "the listener's pause reaches " + rumblePause.getDeclaringClass().getName() + "." + rumblePause.getName()
                        + ", got " + outcome);
        playWhenReady(listenerType, listener, service, serviceType, player);
    }

    /**
     * The timer tells a stream that buffers from one that was paused by the player's playWhenReady, read through
     * lurkPlayWhenReady, which the patch adds to the listener: listener, service, Rumble's player, the ExoPlayer the
     * service put the listener on, Media3's getPlayWhenReady. Then the extension's use of it with the real listener.
     */
    private static void playWhenReady(Class<?> listenerType, Object listener, Object service, Class<?> serviceType,
            Object player) throws Exception {
        Method ready = listenerType.getMethod("lurkPlayWhenReady", Object.class);
        Method getter = ProbeSupport.method("rumble.sleep_timer.play_when_ready");
        Method listened = ProbeSupport.method("rumble.sleep_timer.listened_player");
        ProbeSupport.check(Boolean.FALSE.equals(ready.invoke(null, new Object())), "not a listener: not set to play");
        ProbeSupport.check(Boolean.FALSE.equals(ready.invoke(null, ProbeSupport.allocate(listenerType))), "no service: not set to play");
        ProbeSupport.check(Boolean.FALSE.equals(ready.invoke(null, listener)), "a player without an ExoPlayer: not set to play");

        // An ExoPlayer that only answers getPlayWhenReady, in every ExoPlayer field of Rumble's player.
        Class<?> exoPlayer = listened.getReturnType();
        boolean[] set = {true};
        int[] asked = {0};
        Object exo = java.lang.reflect.Proxy.newProxyInstance(exoPlayer.getClassLoader(), new Class<?>[]{exoPlayer}, (proxy, method, args) -> {
            if (method.getName().equals(getter.getName()) && method.getParameterCount() == 0) {
                asked[0]++;
                return set[0];
            }
            Class<?> type = method.getReturnType();
            return type == boolean.class ? (Object) false : type == int.class ? (Object) 0 : type == long.class ? (Object) 0L
                    : type == float.class ? (Object) 0f : null;
        });
        for (Field f : player.getClass().getDeclaredFields()) {
            if (f.getType() == exoPlayer) {
                f.setAccessible(true);
                f.set(player, exo);
            }
        }
        ProbeSupport.check(listened.invoke(player) == exo, "the listened-to ExoPlayer is the player's own");
        ProbeSupport.check(Boolean.TRUE.equals(ready.invoke(null, listener)) && asked[0] == 1, "set to play, asked of Media3's getPlayWhenReady");
        set[0] = false;
        ProbeSupport.check(Boolean.FALSE.equals(ready.invoke(null, listener)), "paused: not set to play");

        // The extension: a stall (not playing, still set to play) keeps the listener started; a pause stops it.
        Class<?> playback = Class.forName("io.github.jordanwoodson.extension.shared.rumble.RumblePlayback");
        Method changed = playback.getMethod("onPlayingChanged", Object.class, boolean.class);
        Method started = Class.forName("io.github.jordanwoodson.extension.shared.SleepTimer").getMethod("started");
        ProbeSupport.setting("sleep_timer", "30");
        set[0] = true;
        changed.invoke(null, listener, true);
        ProbeSupport.check(((java.util.List<?>) started.invoke(null)).contains(listener), "playing: started");
        changed.invoke(null, listener, false);
        ProbeSupport.check(((java.util.List<?>) started.invoke(null)).contains(listener), "buffering: still started, the timer keeps its time");
        changed.invoke(null, listener, true);
        set[0] = false;
        changed.invoke(null, listener, false);
        ProbeSupport.check(!((java.util.List<?>) started.invoke(null)).contains(listener), "paused: stopped");
        cast(playback, started, player);
        ProbeSupport.setting("sleep_timer", "0");
    }

    /**
     * Casting: what Rumble's player hears of the TV reaches the timer, and the bridges ask Rumble's cast manager. No
     * device is connected here, so the manager answers that nothing is cast to and there is no TV to pause.
     */
    private static void cast(Class<?> playback, Method started, Object player) throws Exception {
        Method ready = playback.getDeclaredMethod("castSetToPlay");
        ready.setAccessible(true);
        ProbeSupport.check(Boolean.FALSE.equals(ready.invoke(null)), "no cast: not set to play");
        Method pause = playback.getDeclaredMethod("pauseCast");
        pause.setAccessible(true);
        ProbeSupport.check(Boolean.FALSE.equals(pause.invoke(null)), "no cast: no TV to pause");
        // Rumble's own method, whose player is empty here: it fails after the hook at its start.
        ProbeSupport.outcome(ProbeSupport.method("rumble.sleep_timer.cast_playing"), player, true);
        ProbeSupport.check(((java.util.List<?>) started.invoke(null)).size() == 1, "the TV plays: started");
        ProbeSupport.outcome(ProbeSupport.method("rumble.sleep_timer.cast_playing"), player, false);
        ProbeSupport.check(((java.util.List<?>) started.invoke(null)).isEmpty(), "the TV stopped: nothing started");
    }
}
