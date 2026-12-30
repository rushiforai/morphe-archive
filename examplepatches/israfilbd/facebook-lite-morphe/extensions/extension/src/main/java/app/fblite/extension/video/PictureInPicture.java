package app.fblite.extension.video;

import android.app.Activity;
import android.app.PendingIntent;
import android.app.PictureInPictureParams;
import android.app.RemoteAction;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.SystemClock;
import android.util.Rational;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.MediaController;

import java.util.ArrayList;
import java.util.List;

import app.fblite.extension.settings.MorpheSettings;

/**
 * Picture in picture for a playing video, on Android 12 and newer. MainActivity and the video views are in the
 * compressed secondary dex, which cannot be patched, so all of it is done from outside: while a video plays, Android is
 * told to enter picture in picture by itself when the app is left. Facebook Lite is one activity, so the whole app goes
 * into the small window: its content is held at the full screen size, so it is not laid out again, and is scaled and
 * moved until the video's picture fills the window. The app pauses its videos when it is paused, so the video in the
 * window is started again.
 */
public final class PictureInPicture {
    private static final long FIT_INTERVAL_MS = 100;
    /** A pause that has not turned into the small window by now was for something else. */
    private static final long ENTER_TIMEOUT_MS = 1500;

    /** The video that goes into the small window if the app is left now. */
    private static View candidate;
    private static final String ACTION_PREVIOUS = "app.morphe.fblite.PICTURE_IN_PICTURE_PREVIOUS";
    private static final String ACTION_PLAY_PAUSE = "app.morphe.fblite.PICTURE_IN_PICTURE_PLAY_PAUSE";
    private static final String ACTION_NEXT = "app.morphe.fblite.PICTURE_IN_PICTURE_NEXT";
    private static boolean receiving;
    /** The last parameters given to Android, to give them only when they change. */
    private static String armed = "";

    private static Activity activity;
    private static View video;
    private static ViewGroup content;
    private static int savedWidth;
    private static int savedHeight;
    private static boolean wasPlaying;
    private static boolean entered;
    private static boolean stopped;
    private static boolean userPaused;
    private static boolean reelButtons;
    private static long pausedAt;

    private PictureInPicture() {
    }

    /** Called on each scan of the video screens while MainActivity is in front. */
    static void update(Activity front) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return;
        try {
            arm(front);
        } catch (Throwable t) {
            VideoFeatures.log("Could not prepare picture in picture", t);
        }
    }

    private static void arm(Activity front) throws Exception {
        View playing = null;
        View picture = null;
        if (MorpheSettings.isEnabled(front, MorpheSettings.PICTURE_IN_PICTURE)
                && front.getPackageManager().hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)) {
            playing = VideoFeatures.playingVideo(front);
        }
        if (playing != null) {
            picture = pictureOf(playing);
            View root = front.findViewById(android.R.id.content);
            // Small previews are not worth a window.
            if (picture.getHeight() <= 0 || root == null || !isInside(picture, root)
                    || picture.getWidth() < root.getWidth() / 2) {
                playing = null;
            }
        }
        candidate = playing;
        if (playing == null) {
            if (armed.isEmpty()) return;
            armed = "";
            front.setPictureInPictureParams(new PictureInPictureParams.Builder().setAutoEnterEnabled(false).build());
            return;
        }
        int width = picture.getWidth();
        int height = picture.getHeight();
        int[] location = new int[2];
        picture.getLocationInWindow(location);
        Rect source = new Rect(location[0], location[1], location[0] + width, location[1] + height);
        boolean reel = AutoNextReel.isReel(playing);
        String wanted = System.identityHashCode(front) + " " + source.flattenToString() + " " + reel;
        if (wanted.equals(armed)) return;
        front.setPictureInPictureParams(new PictureInPictureParams.Builder()
                .setAspectRatio(ratio(width, height))
                .setSourceRectHint(source)
                .setActions(actions(front, reel, true))
                .setAutoEnterEnabled(true)
                .build());
        armed = wanted;
        reelButtons = reel;
    }

    /**
     * The buttons in the small window: previous, play or pause, next. A video that is not a reel has only play or pause.
     * Android sends a tap back to the app as a broadcast.
     */
    private static List<RemoteAction> actions(Activity front, boolean reel, boolean playing) {
        Context app = front.getApplicationContext();
        if (!receiving) {
            IntentFilter filter = new IntentFilter(ACTION_PREVIOUS);
            filter.addAction(ACTION_PLAY_PAUSE);
            filter.addAction(ACTION_NEXT);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                app.registerReceiver(BUTTONS, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                app.registerReceiver(BUTTONS, filter);
            }
            receiving = true;
        }
        List<RemoteAction> actions = new ArrayList<>();
        if (reel) actions.add(action(app, ACTION_PREVIOUS, "Previous", previousIcon()));
        actions.add(action(app, ACTION_PLAY_PAUSE, playing ? "Pause" : "Play", playing ? pauseIcon() : playIcon()));
        if (reel) actions.add(action(app, ACTION_NEXT, "Next", nextIcon()));
        return actions;
    }

    private static RemoteAction action(Context app, String name, String title, Icon icon) {
        PendingIntent intent = PendingIntent.getBroadcast(app, 0, new Intent(name).setPackage(app.getPackageName()),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        return new RemoteAction(icon, title, title, intent);
    }

    /** Shows the pause or the play button, to match what the video is doing. */
    private static void showActions() {
        if (activity == null) return;
        activity.setPictureInPictureParams(new PictureInPictureParams.Builder()
                .setActions(actions(activity, reelButtons, !userPaused))
                .build());
        // Given again on the next scan, with the pause button.
        armed = "";
    }

    // Icons are drawn in code, on a 24 unit grid: the extension cannot add drawables to the app.

    private static Icon previousIcon() {
        Path path = triangle(18, 18, 9.5f, 12, 18, 6);
        path.addRect(6, 6, 8, 18, Path.Direction.CW);
        return icon(path);
    }

    private static Icon nextIcon() {
        Path path = triangle(6, 18, 14.5f, 12, 6, 6);
        path.addRect(16, 6, 18, 18, Path.Direction.CW);
        return icon(path);
    }

    private static Icon playIcon() {
        return icon(triangle(8, 5, 19, 12, 8, 19));
    }

    private static Icon pauseIcon() {
        Path path = new Path();
        path.addRect(6, 5, 10, 19, Path.Direction.CW);
        path.addRect(14, 5, 18, 19, Path.Direction.CW);
        return icon(path);
    }

    private static Path triangle(float x1, float y1, float x2, float y2, float x3, float y3) {
        Path path = new Path();
        path.moveTo(x1, y1);
        path.lineTo(x2, y2);
        path.lineTo(x3, y3);
        path.close();
        return path;
    }

    private static Icon icon(Path path) {
        Bitmap bitmap = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.scale(4, 4);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        canvas.drawPath(path, paint);
        return Icon.createWithBitmap(bitmap);
    }

    private static final BroadcastReceiver BUTTONS = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (!isShowing() || stopped || video == null) return;
            try {
                String name = intent.getAction();
                VideoFeatures.log("Picture in picture: button " + name, null);
                if (ACTION_PLAY_PAUSE.equals(name)) {
                    playOrPause();
                } else {
                    AutoNextReel.move(video, ACTION_NEXT.equals(name) ? 1 : -1);
                }
            } catch (Throwable t) {
                VideoFeatures.log("Picture in picture button failed", t);
            }
        }
    };

    private static void playOrPause() {
        MediaController.MediaPlayerControl player = player();
        if (player == null) return;
        if (!userPaused && player.isPlaying()) {
            userPaused = true;
            player.pause();
        } else {
            userPaused = false;
            wasPlaying = true;
            player.start();
        }
        showActions();
    }

    /** MainActivity is being paused. This runs before the app's own pause code, so the video still plays. */
    static void onPause(Activity leaving) {
        if (activity != null || candidate == null || armed.isEmpty() || leaving.isFinishing()) return;
        try {
            ViewGroup root = leaving.findViewById(android.R.id.content);
            if (root == null) return;
            activity = leaving;
            video = candidate;
            content = root;
            MediaController.MediaPlayerControl player = player();
            wasPlaying = player != null && player.isPlaying();
            entered = false;
            stopped = false;
            userPaused = false;
            pausedAt = SystemClock.uptimeMillis();
            ViewGroup.LayoutParams layout = root.getLayoutParams();
            savedWidth = layout.width;
            savedHeight = layout.height;
            layout.width = root.getWidth();
            layout.height = root.getHeight();
            root.setLayoutParams(layout);
            VideoFeatures.MAIN.removeCallbacks(FIT);
            VideoFeatures.MAIN.post(FIT);
        } catch (Throwable t) {
            restore();
            VideoFeatures.log("Could not start picture in picture", t);
        }
    }

    /** Android accepts window shapes between 1:2.39 and 2.39:1. */
    private static Rational ratio(int width, int height) {
        if (width * 100L > height * 239L) return new Rational(239, 100);
        if (height * 100L > width * 239L) return new Rational(100, 239);
        return new Rational(width, height);
    }

    private static final Runnable FIT = new Runnable() {
        @Override
        public void run() {
            if (activity == null) return;
            try {
                if (activity.isInPictureInPictureMode()) {
                    entered = true;
                    follow();
                    fit();
                    keepPlaying();
                    autoNext();
                } else if (!entered && SystemClock.uptimeMillis() - pausedAt > ENTER_TIMEOUT_MS) {
                    restore();
                    return;
                }
            } catch (Throwable t) {
                VideoFeatures.log("Could not fit the video into the small window", t);
            }
            VideoFeatures.MAIN.postDelayed(this, FIT_INTERVAL_MS);
        }
    };

    /** Moves to the video now on screen once the one in the window has been scrolled away. */
    private static void follow() throws Exception {
        if (!wasPlaying || stopped || (video.isShown() && mostlyInside(video, content))) return;
        for (View next : VideoFeatures.videos(activity)) {
            if (next == video || !next.isShown() || next.getWidth() < content.getWidth() / 2
                    || !mostlyInside(next, content)) continue;
            pause(player());
            video = next;
            VideoFeatures.log("Picture in picture: moved to another video", null);
            if (userPaused) {
                // Moving to another reel plays it.
                userPaused = false;
                showActions();
            }
            return;
        }
    }

    /** The scan, which drives auto next reel, stops while the app is paused, so the window's video is watched here. */
    private static void autoNext() {
        if (wasPlaying && !stopped && !userPaused && MorpheSettings.isEnabled(activity, MorpheSettings.AUTO_NEXT_REEL)) {
            AutoNextReel.watch(video);
        }
    }

    /** True while a video is in the small window. */
    static boolean isShowing() {
        return activity != null && entered;
    }

    /**
     * True when more than half of the view lies inside the root, by layout position. The visible rect cannot be used,
     * because the content is scaled into a window much smaller than itself.
     */
    static boolean mostlyInside(View view, View root) {
        float x = 0;
        float y = 0;
        for (View current = view; current != root; current = (View) current.getParent()) {
            if (!(current.getParent() instanceof View)) return false;
            View parent = (View) current.getParent();
            x += current.getLeft() + current.getTranslationX() - parent.getScrollX();
            y += current.getTop() + current.getTranslationY() - parent.getScrollY();
        }
        float width = Math.min(x + view.getWidth(), root.getWidth()) - Math.max(x, 0);
        float height = Math.min(y + view.getHeight(), root.getHeight()) - Math.max(y, 0);
        return width > view.getWidth() * 0.6f && height > view.getHeight() * 0.6f;
    }

    private static void keepPlaying() {
        if (!wasPlaying || stopped || userPaused) return;
        // The app pauses the video right after this window is opened. A pause with the window's button is kept.
        MediaController.MediaPlayerControl player = player();
        if (player != null && !player.isPlaying()) player.start();
    }

    private static void fit() {
        View window = activity.getWindow().getDecorView();
        View picture = pictureOf(video);
        int width = picture.getWidth();
        int height = picture.getHeight();
        if (width <= 0 || height <= 0 || !isInside(picture, content)) return;

        // The picture's place inside the content, and the content's place inside the window, without our own transform.
        float x = 0;
        float y = 0;
        for (View view = picture; view != content; view = (View) view.getParent()) {
            View parent = (View) view.getParent();
            x += view.getLeft() + view.getTranslationX() - parent.getScrollX();
            y += view.getTop() + view.getTranslationY() - parent.getScrollY();
        }
        float left = 0;
        float top = 0;
        for (View view = content; view != window && view.getParent() instanceof View; view = (View) view.getParent()) {
            left += view.getLeft();
            top += view.getTop();
        }

        float scale = Math.min(window.getWidth() / (float) width, window.getHeight() / (float) height);
        content.setPivotX(0);
        content.setPivotY(0);
        content.setScaleX(scale);
        content.setScaleY(scale);
        content.setTranslationX((window.getWidth() - width * scale) / 2f - left - x * scale);
        content.setTranslationY((window.getHeight() - height * scale) / 2f - top - y * scale);
    }

    /** The surface the video is drawn on, which can be smaller than the video view when the video is letterboxed. */
    private static View pictureOf(View view) {
        View found = surfaceIn(view);
        return found != null ? found : view;
    }

    private static View surfaceIn(View view) {
        if (view.getVisibility() != View.VISIBLE) return null;
        if (view instanceof TextureView || view instanceof SurfaceView) return view;
        View best = null;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = surfaceIn(group.getChildAt(i));
                if (found != null && (best == null
                        || found.getWidth() * found.getHeight() > best.getWidth() * best.getHeight())) {
                    best = found;
                }
            }
        }
        return best;
    }

    private static boolean isInside(View view, View root) {
        while (view != root) {
            if (!(view.getParent() instanceof View)) return false;
            view = (View) view.getParent();
        }
        return true;
    }

    /** The small window was closed, or the screen turned off. */
    static void onStop(Activity changed) {
        if (activity != changed) return;
        stopped = true;
        VideoFeatures.MAIN.removeCallbacks(FIT);
        AutoNextReel.stop();
        pause(player());
    }

    private static void pause(MediaController.MediaPlayerControl player) {
        try {
            if (player != null && player.isPlaying()) player.pause();
        } catch (Throwable t) {
            VideoFeatures.log("Could not pause the video", t);
        }
    }

    /** The screen came back on with the small window still there. */
    static void onStart(Activity changed) {
        if (activity != changed || !stopped || !changed.isInPictureInPictureMode()) return;
        stopped = false;
        VideoFeatures.MAIN.post(FIT);
    }

    /** Back to full screen. */
    static void onResume(Activity changed) {
        if (activity != changed) return;
        final MediaController.MediaPlayerControl player = player();
        int reached = 0;
        try {
            if (player != null) reached = player.getCurrentPosition();
        } catch (Throwable ignored) {
            // The player was released.
        }
        final boolean keepPaused = userPaused;
        restore();
        // The app's own resume can move the video back to where the window started.
        final int position = reached;
        VideoFeatures.MAIN.postDelayed(() -> {
            try {
                if (player != null && player.isPlaying() && player.getCurrentPosition() < position - 3000
                        && position < player.getDuration() - 3000) {
                    player.seekTo(position);
                }
                // Paused in the small window stays paused.
                if (keepPaused && player != null && player.isPlaying()) player.pause();
            } catch (Throwable ignored) {
                // The player was released.
            }
            pauseOffScreen(changed);
        }, 300);
    }

    /** The app's resume also restarts the video it paused, which auto next reel may have scrolled away since. */
    private static void pauseOffScreen(Activity front) {
        try {
            View root = front.findViewById(android.R.id.content);
            if (root == null) return;
            for (View view : VideoFeatures.videos(front)) {
                if (mostlyInside(view, root)) continue;
                Object player = VideoFeatures.playerOf(view);
                if (player instanceof MediaController.MediaPlayerControl) {
                    pause((MediaController.MediaPlayerControl) player);
                }
            }
        } catch (Throwable t) {
            VideoFeatures.log("Could not stop off screen videos", t);
        }
    }

    static void forget(Activity destroyed) {
        if (activity == destroyed) restore();
    }

    private static MediaController.MediaPlayerControl player() {
        Object player = video == null ? null : VideoFeatures.playerOf(video);
        return player instanceof MediaController.MediaPlayerControl ? (MediaController.MediaPlayerControl) player : null;
    }

    private static void restore() {
        VideoFeatures.MAIN.removeCallbacks(FIT);
        if (activity != null) AutoNextReel.stop();
        if (content != null) {
            content.setScaleX(1);
            content.setScaleY(1);
            content.setTranslationX(0);
            content.setTranslationY(0);
            ViewGroup.LayoutParams layout = content.getLayoutParams();
            layout.width = savedWidth;
            layout.height = savedHeight;
            content.setLayoutParams(layout);
        }
        activity = null;
        video = null;
        content = null;
        entered = false;
        stopped = false;
        userPaused = false;
    }
}
