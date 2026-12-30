package app.morphe.extension.syncforreddit.ui.video;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.app.PendingIntent;
import android.app.PictureInPictureParams;
import android.app.RemoteAction;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.util.Rational;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * Keeps a video playing in a small window when the reader leaves the viewer.
 *
 * <p>Sync's viewers are given {@code onUserLeaveHint} and {@code onPictureInPictureModeChanged}
 * by the patch, both of which land here. Leaving while a video plays puts the viewer into
 * picture-in-picture, shaped to the video. While it is small, everything but the video is
 * hidden, and Android draws a play and pause button. Closing the small window closes the viewer.
 *
 * <p>Nothing about the player has to change: the viewer only stops a video when it is stopped,
 * and a window in picture-in-picture is paused, not stopped.
 *
 * @noinspection unused
 */
public final class PictureInPicture {
    /** The switch, off until the reader turns it on. */
    static final String ON = "sync_up_picture_in_picture";

    private static final String TOGGLE = "app.morphe.syncforreddit.PIP_PLAY_PAUSE";

    /** What was hidden while small, per viewer, to be shown again afterwards. */
    private static final Map<Activity, List<View>> hidden = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    private static final Map<Activity, BroadcastReceiver> buttons = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    /** A viewer that has just left picture-in-picture, until it is either resumed or stopped. */
    private static final Map<Activity, Boolean> justLeft = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    private static boolean watching;
    /** What each resumed viewer last told Android about going small by itself. */
    private static final Map<Activity, Boolean> autoEnter = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    /** How often a resumed viewer checks whether its video is playing. */
    private static final long EVERY_MS = 500;

    private PictureInPicture() {}

    /** Overridden by the patch. */
    public static boolean isPatchIncluded() {
        return false;
    }

    /**
     * From the viewer's {@code onResume}.
     *
     * <p>From Android 12 the home gesture takes the app off the screen before the viewer is told
     * it is being left, so asking for picture-in-picture then is too late and nothing happens.
     * Android goes into it by itself instead where the window has said beforehand that it may,
     * so while the viewer is on the screen it says so whenever a video is playing, and stops
     * saying so when it is paused. {@link #leaving} still covers the Home key and older versions.
     */
    public static void resumed(Activity viewer) {
        try {
            if (!isPatchIncluded() || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return;
            watch(viewer.getApplication());
            final WeakReference<Activity> held = new WeakReference<>(viewer);
            final View root = viewer.getWindow().getDecorView();
            root.removeCallbacks(TICKS.get(viewer));
            Runnable tick = new Runnable() {
                @Override
                public void run() {
                    Activity it = held.get();
                    if (it == null || it.isFinishing() || TICKS.get(it) != this) return;
                    boolean on = SyncUpSettings.flag(ON, false);
                    // Off, the window is only told so where it was told otherwise before. The
                    // switch is on another screen, and coming back from it starts this again.
                    if (on || Boolean.TRUE.equals(autoEnter.get(it))) keepAutoEnter(it);
                    if (on) root.postDelayed(this, EVERY_MS);
                }
            };
            TICKS.put(viewer, tick);
            root.post(tick);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "pip: could not watch the video: " + ex);
        }
    }

    private static final Map<Activity, Runnable> TICKS = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    @SuppressLint("NewApi")
    private static void keepAutoEnter(Activity viewer) {
        try {
            if (viewer.isInPictureInPictureMode()) return;
            View player = playerIn(viewer.getWindow().getDecorView());
            boolean want = player != null && SyncUpSettings.flag(ON, false) && playing(player);
            Boolean was = autoEnter.get(viewer);
            if (was != null && was == want && !want) return;
            PictureInPictureParams.Builder builder = player == null
                    ? new PictureInPictureParams.Builder()
                    : builderFor(viewer, player, true);
            // Kept up to date while it plays, since the video's shape is known only once it has
            // started and Android uses whatever it was last told.
            viewer.setPictureInPictureParams(builder.setAutoEnterEnabled(want)
                    .setSeamlessResizeEnabled(false).build());
            if (was == null || was != want) {
                autoEnter.put(viewer, want);
                Logger.printInfo(() -> "pip: going small by itself " + (want ? "on" : "off"));
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "pip: could not keep the window ready: " + ex);
        }
    }

    /** From the viewer's {@code onUserLeaveHint}. */
    public static void leaving(Activity viewer) {
        try {
            if (!isPatchIncluded() || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
            if (!SyncUpSettings.flag(ON, false) || viewer.isInPictureInPictureMode()) return;
            View player = playerIn(viewer.getWindow().getDecorView());
            if (player == null || !playing(player)) return;

            watch(viewer.getApplication());
            boolean entered = viewer.enterPictureInPictureMode(params(viewer, player, true));
            Logger.printInfo(() -> "pip: entered " + entered);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "pip: could not enter: " + ex);
        }
    }

    /** From the viewer's {@code onPictureInPictureModeChanged}. */
    public static void changed(Activity viewer, boolean small) {
        try {
            if (!isPatchIncluded() || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
            View player = playerIn(viewer.getWindow().getDecorView());
            if (small) {
                if (player != null) hideAllBut(viewer, player);
                listenForButton(viewer);
            } else {
                List<View> views = hidden.remove(viewer);
                if (views != null) {
                    for (View view : views) view.setVisibility(View.VISIBLE);
                }
                BroadcastReceiver receiver = buttons.remove(viewer);
                if (receiver != null) viewer.unregisterReceiver(receiver);
                justLeft.put(viewer, true);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "pip: could not change: " + ex);
        }
    }

    /**
     * From the viewer's {@code onConfigurationChanged}.
     *
     * <p>The viewers used to be built again whenever the screen turned or a foldable opened, and
     * a picture came back fitted to the new screen. They now handle that themselves, so that going
     * into picture-in-picture does not throw the video away, and a zoomed picture would keep the
     * zoom of the shape it was in. Each one is fitted again instead, as it would have been.
     */
    public static void configured(Activity viewer, android.content.res.Configuration config) {
        try {
            if (!isPatchIncluded()) return;
            // The window is still laid out at its old size when this is called, which is what
            // tells a rotation or a fold from a change of theme.
            View root = viewer.getWindow().getDecorView();
            float density = viewer.getResources().getDisplayMetrics().density;
            int wasWide = Math.round(root.getWidth() / density);
            if (root.getWidth() == 0 || Math.abs(wasWide - config.screenWidthDp) < 48) return;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                    && (viewer.isInPictureInPictureMode() || hidden.containsKey(viewer))) {
                return;
            }
            root.post(() -> refit(root));
        } catch (Throwable ex) {
            Logger.printInfo(() -> "pip: could not refit: " + ex);
        }
    }

    private static void refit(View view) {
        if (view.getClass().getSimpleName().equals("SubsamplingScaleImageView")) {
            try {
                view.getClass().getMethod("resetScaleAndCenter").invoke(view);
            } catch (Throwable ex) {
                Logger.printInfo(() -> "pip: could not refit a picture: " + ex);
            }
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) refit(group.getChildAt(i));
        }
    }

    /** @return The window's shape and its button, which says play or pause as it should. */
    @SuppressLint("NewApi")
    private static PictureInPictureParams params(Activity viewer, View player, boolean isPlaying) {
        PictureInPictureParams.Builder builder = builderFor(viewer, player, isPlaying);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // The button must not leave the window going small by itself once it is back.
            builder.setAutoEnterEnabled(Boolean.TRUE.equals(autoEnter.get(viewer)));
        }
        return builder.build();
    }

    @SuppressLint("NewApi")
    private static PictureInPictureParams.Builder builderFor(Activity viewer, View player,
                                                             boolean isPlaying) {
        PictureInPictureParams.Builder builder = new PictureInPictureParams.Builder()
                .setAspectRatio(shapeOf(player));
        Intent toggle = new Intent(TOGGLE).setPackage(viewer.getPackageName());
        PendingIntent pressed = PendingIntent.getBroadcast(viewer, 0, toggle,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        int icon = isPlaying ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play;
        String says = isPlaying ? "Pause" : "Play";
        builder.setActions(Collections.singletonList(new RemoteAction(
                Icon.createWithResource(viewer, icon), says, says, pressed)));
        return builder;
    }

    @SuppressLint({"NewApi", "UnspecifiedRegisterReceiverFlag"})
    private static void listenForButton(Activity viewer) {
        if (buttons.containsKey(viewer)) return;
        final WeakReference<Activity> held = new WeakReference<>(viewer);
        BroadcastReceiver receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                Activity it = held.get();
                if (it == null) return;
                View player = playerIn(it.getWindow().getDecorView());
                if (player == null) return;
                boolean wasPlaying = playing(player);
                call(player, wasPlaying ? "pause" : "resume");
                it.setPictureInPictureParams(params(it, player, !wasPlaying));
            }
        };
        IntentFilter filter = new IntentFilter(TOGGLE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            viewer.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            viewer.registerReceiver(receiver, filter);
        }
        buttons.put(viewer, receiver);
    }

    /** Closing the small window stops the viewer without resuming it, so it is closed too. */
    private static void watch(Application application) {
        if (watching) return;
        watching = true;
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(Activity activity) {
                justLeft.remove(activity);
            }
            @Override public void onActivityStopped(Activity activity) {
                // Closing the small window stops the viewer, and Android may say so either
                // before or after it says the viewer has left picture-in-picture. A screen
                // switched off stops it too, and that must not close anything.
                boolean closed = justLeft.remove(activity) != null
                        || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                        && activity.isInPictureInPictureMode() && screenOn(activity));
                if (closed && !activity.isFinishing()) {
                    Logger.printInfo(() -> "pip: the window was closed, closing the viewer");
                    activity.finish();
                }
            }
            @Override public void onActivityCreated(Activity a, @Nullable Bundle b) {}
            @Override public void onActivityStarted(Activity a) {}
            @Override public void onActivityPaused(Activity a) {
                // The last word stays with Android, which reads it as the viewer is paused.
                TICKS.remove(a);
            }
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            @Override public void onActivityDestroyed(Activity a) {}
        });
    }

    private static boolean screenOn(Context context) {
        android.os.PowerManager power =
                (android.os.PowerManager) context.getSystemService(Context.POWER_SERVICE);
        return power == null || power.isInteractive();
    }

    /** Hides every view that is not the player or holding it, remembering which. */
    private static void hideAllBut(Activity viewer, View player) {
        List<View> views = new ArrayList<>();
        View child = player;
        while (child.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) child.getParent();
            for (int i = 0; i < parent.getChildCount(); i++) {
                View sibling = parent.getChildAt(i);
                if (sibling != child && sibling.getVisibility() == View.VISIBLE) {
                    sibling.setVisibility(View.INVISIBLE);
                    views.add(sibling);
                }
            }
            child = parent;
        }
        // The player's own overlays, such as a progress circle, apart from what draws the video.
        if (player instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) player;
            for (int i = 0; i < group.getChildCount(); i++) {
                View inside = group.getChildAt(i);
                if (!(inside instanceof android.view.TextureView)
                        && !(inside instanceof android.view.SurfaceView)
                        && inside.getVisibility() == View.VISIBLE) {
                    inside.setVisibility(View.INVISIBLE);
                    views.add(inside);
                }
            }
        }
        hidden.put(viewer, views);
    }

    /** @return The video's shape, kept within what Android allows a small window to be. */
    static Rational shapeOf(View player) {
        int width = 16, height = 9;
        try {
            Object exo = exoIn(player);
            Object size = exo == null ? null : exo.getClass().getMethod("getVideoSize").invoke(exo);
            if (size != null) {
                int w = size.getClass().getField("width").getInt(size);
                int h = size.getClass().getField("height").getInt(size);
                if (w > 0 && h > 0) {
                    width = w;
                    height = h;
                }
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "pip: the video's size is not known: " + ex);
        }
        return clamp(width, height);
    }

    /** Android refuses a small window wider than 2.39:1 or taller than 1:2.39. */
    static Rational clamp(int width, int height) {
        double ratio = (double) width / height;
        if (ratio > 2.39) return new Rational(239, 100);
        if (ratio < 1 / 2.39) return new Rational(100, 239);
        return new Rational(width, height);
    }

    @Nullable
    private static View playerIn(View view) {
        if (view.getClass().getSimpleName().equals("CustomExoPlayerView")
                && view.getVisibility() == View.VISIBLE) {
            return view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = playerIn(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    /**
     * Asks ExoPlayer itself. Sync's own {@code isVideoPlaying} only says whether there is a
     * player at all, so it answers yes for a paused video.
     */
    private static boolean playing(View player) {
        Object exo = exoIn(player);
        if (exo == null) return false;
        try {
            Object answer = exo.getClass().getMethod("isPlaying").invoke(exo);
            return answer instanceof Boolean && (Boolean) answer;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "pip: could not ask whether it plays: " + ex);
            return false;
        }
    }

    @Nullable
    private static Object exoIn(View player) {
        try {
            Field field = player.getClass().getDeclaredField("mPlayer");
            field.setAccessible(true);
            return field.get(player);
        } catch (Throwable ex) {
            return null;
        }
    }

    @Nullable
    private static Object call(View player, String named) {
        try {
            Method method = player.getClass().getMethod(named);
            return method.invoke(player);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "pip: could not ask the player " + named + ": " + ex);
            return null;
        }
    }
}
