package app.bin0culars.extension.reddit;

import android.app.Activity;
import android.app.Application;
import android.app.PictureInPictureParams;
import android.content.Context;
import android.content.Intent;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.util.Rational;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class VideoPipPatch {

    private static final String KEY_PIP = "video_pip";
    private static final String KEY_BACKGROUND = "video_background_play";
    private static final String KEY_SKIP_NSFW = "video_pip_skip_nsfw";
    private static final String CHROME_STATE_CLASS =
            "com.reddit.fullbleedplayer.ui.FullBleedChromeState";
    private static final String VIDEO_METADATA_CLASS = "VideoMetadata";
    private static final String VIDEO_DIMENSIONS_CLASS = "VideoDimensions";
    private static final Pattern DIMENSIONS_PATTERN =
            Pattern.compile("width=(\\d+), height=(\\d+)");
    private static final String ASPECT_RATIO_VIEW_CLASS =
            "androidx.media3.ui.AspectRatioFrameLayout";
    private static final double MIN_ASPECT_RATIO = 1.0 / 2.39;
    private static final double MAX_ASPECT_RATIO = 2.39;

    private static Object playingKey;
    private static WeakReference<VideoPipPlayer> currentPlayer;
    private static WeakReference<Activity> pipActivity;
    private static Context appContext;
    private static boolean currentActive;
    private static boolean inPip;
    private static boolean inBackground;
    private static boolean hidChrome;
    private static boolean pipActivityStopped;
    private static boolean lifecycleRegistered;

    private VideoPipPatch() {}

    public static void onVideoMediaState(Object key, Object state) {
        try {
            if (key == null) {
                return;
            }
            if ("Playing".equals(String.valueOf(state))) {
                playingKey = key;
            } else if (key.equals(playingKey)) {
                playingKey = null;
            }
        } catch (Exception ignored) {
        }
    }

    private static boolean isPlaying() {
        return playingKey != null;
    }

    public static boolean resolveActive(Object vm, boolean active) {
        try {
            VideoPipPlayer current = currentPlayer != null ? currentPlayer.get() : null;
            if (active) {
                if (vm instanceof VideoPipPlayer) {
                    currentPlayer = new WeakReference<>((VideoPipPlayer) vm);
                }
                currentActive = true;
                return true;
            }
            if (vm != null && vm == current) {
                currentActive = false;
                return inPip || inBackground;
            }
        } catch (Exception ignored) {
        }
        return active;
    }

    public static void onUserLeaveHint(Activity activity) {
        try {
            if (activity == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                return;
            }
            boolean pipEnabled = BinocularsMods.isEnabled(KEY_PIP);
            boolean backgroundEnabled = BinocularsMods.isEnabled(KEY_BACKGROUND);
            if (!pipEnabled && !backgroundEnabled) {
                return;
            }
            VideoPipPlayer player = currentPlayer != null ? currentPlayer.get() : null;
            if (player == null || !currentActive || !isPlaying()) {
                return;
            }
            Object currentItem = player.morphe_currentItem();
            if (BinocularsMods.isEnabled(KEY_SKIP_NSFW) && isNsfw(currentItem)) {
                return;
            }
            if (activity.isInPictureInPictureMode() || activity.isFinishing()) {
                return;
            }
            if (pipEnabled && tryEnterPip(activity, player, currentItem)) {
                return;
            }
            if (backgroundEnabled) {
                startBackground(activity);
            }
        } catch (Exception ignored) {
        }
    }

    private static boolean tryEnterPip(
            Activity activity, VideoPipPlayer player, Object currentItem) {
        PictureInPictureParams params = buildPipParams(activity, currentItem);
        pipActivity = new WeakReference<>(activity);
        // Set before entering PiP because pause/active callbacks can run synchronously.
        inPip = true;
        try {
            boolean entered = activity.enterPictureInPictureMode(params);
            if (!entered) {
                inPip = false;
                return false;
            }
            pipActivityStopped = false;
            registerLifecycleCallbacks(activity);
            if (chromeVisible(currentItem)) {
                player.morphe_toggleChrome();
                hidChrome = true;
            }
            return true;
        } catch (IllegalStateException | IllegalArgumentException | SecurityException ignored) {
            inPip = false;
            return false;
        }
    }

    private static void startBackground(Activity activity) {
        Application app = activity.getApplication();
        appContext = app != null ? app : activity.getApplicationContext();
        pipActivity = new WeakReference<>(activity);
        inBackground = true;
        registerLifecycleCallbacks(activity);
        try {
            activity.startForegroundService(new Intent(activity, VideoBackgroundService.class));
        } catch (Exception ignored) {
            inBackground = false;
        }
    }

    private static void registerLifecycleCallbacks(Activity activity) {
        if (lifecycleRegistered) {
            return;
        }
        Application app = activity.getApplication();
        if (app != null) {
            lifecycleRegistered = true;
            app.registerActivityLifecycleCallbacks(new LifecycleCallbacks());
        }
    }

    public static void stopBackground() {
        try {
            if (!inBackground) {
                return;
            }
            inBackground = false;
            VideoPipPlayer current = currentPlayer != null ? currentPlayer.get() : null;
            if (current != null) {
                current.morphe_refreshActive();
            }
            stopBackgroundService();
        } catch (Exception ignored) {
        }
    }

    private static void stopBackgroundService() {
        if (appContext != null) {
            appContext.stopService(new Intent(appContext, VideoBackgroundService.class));
        }
    }

    public static void onPipModeChanged(Activity activity, boolean pip) {
        try {
            inPip = pip;
            if (activity != null) {
                pipActivity = new WeakReference<>(activity);
            }
            if (!pip) {
                VideoPipPlayer current = currentPlayer != null ? currentPlayer.get() : null;
                if (hidChrome) {
                    hidChrome = false;
                    if (current != null) {
                        current.morphe_toggleChrome();
                    }
                }
                if (pipActivityStopped && current != null) {
                    current.morphe_refreshActive();
                }
            }
        } catch (Exception ignored) {
        }
    }

    private static boolean isNsfw(Object item) {
        Object chrome = findFieldValue(item, CHROME_STATE_CLASS, false);
        return chrome != null && String.valueOf(chrome).contains("isNsfw=true");
    }

    private static boolean chromeVisible(Object item) {
        Object chrome = findFieldValue(item, CHROME_STATE_CLASS, false);
        return chrome != null && String.valueOf(chrome).contains("isVisible=true");
    }

    private static Object findFieldValue(Object target, String typeName, boolean simpleName) {
        if (target == null) {
            return null;
        }
        Class<?> cls = target.getClass();
        while (cls != null && cls != Object.class) {
            for (Field field : cls.getDeclaredFields()) {
                String name = simpleName ? field.getType().getSimpleName() : field.getType().getName();
                if (typeName.equals(name)) {
                    try {
                        field.setAccessible(true);
                        return field.get(target);
                    } catch (IllegalAccessException ignored) {
                        return null;
                    }
                }
            }
            cls = cls.getSuperclass();
        }
        return null;
    }

    private static PictureInPictureParams buildPipParams(Activity activity, Object currentItem) {
        int width = 0;
        int height = 0;
        Object metadata = findFieldValue(currentItem, VIDEO_METADATA_CLASS, true);
        Object dimensions = findFieldValue(metadata, VIDEO_DIMENSIONS_CLASS, true);
        if (dimensions != null) {
            Matcher matcher = DIMENSIONS_PATTERN.matcher(String.valueOf(dimensions));
            if (matcher.find()) {
                width = Integer.parseInt(matcher.group(1));
                height = Integer.parseInt(matcher.group(2));
            }
        }

        Rational aspectRatio = new Rational(16, 9);
        if (width > 0 && height > 0) {
            double ratio = (double) width / height;
            if (ratio < MIN_ASPECT_RATIO) {
                aspectRatio = new Rational(100, 239);
            } else if (ratio > MAX_ASPECT_RATIO) {
                aspectRatio = new Rational(239, 100);
            } else {
                aspectRatio = new Rational(width, height);
            }
        }

        Window window = activity.getWindow();
        View decorView = window != null ? window.getDecorView() : null;
        Rect visibleRect = new Rect();
        View videoView = findAspectRatioView(decorView, visibleRect);

        PictureInPictureParams.Builder builder =
                new PictureInPictureParams.Builder().setAspectRatio(aspectRatio);
        if (videoView != null && !visibleRect.isEmpty()) {
            builder.setSourceRectHint(visibleRect);
        }
        return builder.build();
    }

    private static View findAspectRatioView(View root, Rect outVisibleRect) {
        if (root == null) {
            return null;
        }
        if (ASPECT_RATIO_VIEW_CLASS.equals(root.getClass().getName())) {
            Rect rect = new Rect();
            if (root.isShown()
                    && root.getWidth() > 0
                    && root.getHeight() > 0
                    && root.getGlobalVisibleRect(rect)
                    && !rect.isEmpty()) {
                outVisibleRect.set(rect);
                return root;
            }
            return null;
        }
        if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int i = 0; i < group.getChildCount(); i++) {
                View match = findAspectRatioView(group.getChildAt(i), outVisibleRect);
                if (match != null) {
                    return match;
                }
            }
        }
        return null;
    }

    private static final class LifecycleCallbacks implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {}

        @Override
        public void onActivityStarted(Activity activity) {
            try {
                Activity target = pipActivity != null ? pipActivity.get() : null;
                if (target != null && target == activity) {
                    pipActivityStopped = false;
                    if (inBackground) {
                        inBackground = false;
                        stopBackgroundService();
                    }
                }
            } catch (Exception ignored) {
            }
        }

        @Override
        public void onActivityResumed(Activity activity) {}

        @Override
        public void onActivityPaused(Activity activity) {}

        @Override
        public void onActivityStopped(Activity activity) {
            try {
                Activity target = pipActivity != null ? pipActivity.get() : null;
                if (target != null && target != activity) {
                    return;
                }
                if (target == activity) {
                    pipActivityStopped = true;
                }
                if (inPip || inBackground) {
                    return;
                }
                VideoPipPlayer current = currentPlayer != null ? currentPlayer.get() : null;
                if (current != null) {
                    current.morphe_refreshActive();
                }
            } catch (Exception ignored) {
            }
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

        @Override
        public void onActivityDestroyed(Activity activity) {
            try {
                Activity target = pipActivity != null ? pipActivity.get() : null;
                if (target == activity) {
                    if (inBackground) {
                        stopBackground();
                    }
                    pipActivity = null;
                    pipActivityStopped = false;
                }
            } catch (Exception ignored) {
            }
        }
    }
}
