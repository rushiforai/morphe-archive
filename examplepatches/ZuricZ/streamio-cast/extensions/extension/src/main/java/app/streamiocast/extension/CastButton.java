package app.streamiocast.extension;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;

/**
 * The cast button in Stremio's player control bar, next to its "external player" button. The patch
 * adds a call to {@link #compose(Object)} after Stremio draws that button, and this draws one more
 * with Stremio's own icon-button function (named in {@link CastConfig#barButton()}), so it looks
 * and hides like the others and covers nothing. A tap ({@link CastClick}) pauses the player and
 * opens {@link CastActivity} at the player's position, with its subtitle; when that closes, the
 * player is moved to where casting stopped.
 */
public final class CastButton {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static boolean registered;
    private static Application application;
    private static WeakReference<Activity> resumed = new WeakReference<>(null);

    private static Uri streamUri;
    private static PlayerAdapter player;

    private static Method barButton;
    private static boolean barButtonFailed;
    private static int iconId;

    private CastButton() {
    }

    /** From the start of the app's Application.onCreate. */
    public static void onApplicationCreate(Application application) {
        try {
            CastHook.onCreateIntent(application);
            if (registered) return;
            registered = true;
            CastButton.application = application;
            application.registerActivityLifecycleCallbacks(new Callbacks());
        } catch (Throwable t) {
            Log.e(CastHook.TAG, "Cast button setup failed", t);
        }
    }

    static void onStream(Uri uri, PlayerAdapter adapter) {
        MAIN.post(() -> {
            Log.i(CastHook.TAG, "Player stream " + uri);
            streamUri = uri;
            player = adapter;
        });
    }

    /** @param owner The player object that stopped, or null for any. */
    static void onStreamEnded(Object owner) {
        MAIN.post(() -> {
            if (player != null && owner != null && !player.owns(owner)) return;
            endStream();
        });
    }

    private static void endStream() {
        streamUri = null;
        player = null;
    }

    /** From {@link CastActivity} when it was opened by the button and closes. */
    static void onCastClosed(long positionMs, boolean stillCasting) {
        MAIN.post(() -> {
            PlayerAdapter p = player;
            if (p == null || p.isReleased() || positionMs <= 0) return;
            // While the Chromecast plays, the phone stays paused at the cast position; otherwise it
            // plays on from where casting stopped.
            p.seekTo(positionMs);
            if (stillCasting) p.pause();
            else p.play();
        });
    }

    /**
     * Called by the patch in Stremio's control bar, during composition, right after its external
     * player button: draws the cast button with the same function and arguments.
     */
    public static void compose(Object composer) {
        if (barButtonFailed || composer == null) return;
        try {
            if (barButton == null) {
                String[] spec = CastConfig.barButton().split("->");
                Class<?> owner = Class.forName(spec[0], false, CastButton.class.getClassLoader());
                for (Method m : owner.getDeclaredMethods()) {
                    if (m.getName().equals(spec[1]) && m.getParameterTypes().length == 9) barButton = m;
                }
                if (barButton == null) throw new NoSuchMethodException(CastConfig.barButton());
                barButton.setAccessible(true);
            }
            // (modifier, icon, description, tint, enabled, onClick, composer, changed, defaults):
            // the defaults mask 25 lets the button use its default modifier, tint and enabled state,
            // as Stremio's own call does.
            barButton.invoke(null, null, icon(), "Cast", null, false, CastClick.INSTANCE, composer, 0, 25);
        } catch (Throwable t) {
            // Never again in this process: a broken call must not break Stremio's player.
            barButtonFailed = true;
            Log.e(CastHook.TAG, "Cast button in the control bar failed", t);
        }
    }

    /** The cast icon the patch adds, or Stremio's TV icon if it is missing. */
    private static int icon() {
        if (iconId != 0 || application == null) return iconId;
        String pkg = application.getPackageName();
        iconId = application.getResources().getIdentifier("streamiocast_cast", "drawable", pkg);
        if (iconId == 0) iconId = application.getResources().getIdentifier("tv", "drawable", pkg);
        return iconId;
    }

    /** A tap on the cast button. */
    static void onClick() {
        Activity activity = resumed.get();
        if (activity == null) return;
        if (streamUri == null) {
            Toast.makeText(activity, "Start the video first, then cast it.", Toast.LENGTH_SHORT).show();
            return;
        }
        onClick(activity);
    }

    private static void onClick(Activity activity) {
        Uri uri = streamUri;
        PlayerAdapter p = player;
        if (uri == null) return;
        long position = p == null ? -1 : p.positionMs();
        if (p != null) p.pause();
        Log.i(CastHook.TAG, "Cast button: " + uri + " at " + position + " ms");
        Intent intent = new Intent(activity, CastActivity.class)
                .setData(uri)
                .putExtra(CastHook.EXTRA_POSITION_MS, Math.max(0, position))
                .putExtra(CastHook.EXTRA_FROM_PLAYER, true);
        StremioPlayer.Subtitle subtitle = p == null ? null : p.subtitle();
        if (subtitle != null) {
            intent.putExtra(CastHook.EXTRA_SUBTITLE_URL, subtitle.url)
                    .putExtra(CastHook.EXTRA_SUBTITLE_LABEL, subtitle.label)
                    .putExtra(CastHook.EXTRA_SUBTITLE_LANGUAGE, subtitle.language)
                    .putExtra(CastHook.EXTRA_SUBTITLE_DELAY_MS, subtitle.delayMs);
        }
        activity.startActivity(intent);
    }

    private static final class Callbacks implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityResumed(Activity activity) {
            resumed = new WeakReference<>(activity);
        }

        @Override
        public void onActivityPaused(Activity activity) {
            if (resumed.get() == activity) resumed = new WeakReference<>(null);
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
        }

        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        }

        @Override
        public void onActivityStarted(Activity activity) {
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }
    }
}
