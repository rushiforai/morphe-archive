package app.kyurem39.extension;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

public final class MorpheAutoFill {
    private static final int START_FILE = 6;
    private static final int END_FILE = 7;
    private static final int FILE_LOADED = 8;
    private static final int SEEK = 20;
    private static final int PLAYBACK_RESTART = 21;
    private static final long STARTUP_TIMEOUT_MS = 1000;
    private static final long RETRY_MS = 32;
    private static final int HEIGHT_TOLERANCE_PX = 2;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    // The observer invalidates old work immediately. The attempt and aspect guard live on the UI thread.
    private static volatile int fileGeneration;
    private static FileStart pending;
    private static boolean applying;

    private MorpheAutoFill() {}

    public static void onPlayerEvent(Object observer, int eventId) {
        switch (eventId) {
            case START_FILE:
            case END_FILE:
                fileGeneration++;
                MAIN.post(() -> pending = null);
                break;
            case FILE_LOADED:
                int generation = ++fileGeneration;
                long deadline = SystemClock.uptimeMillis() + STARTUP_TIMEOUT_MS;
                MAIN.post(() -> {
                    if (generation != fileGeneration) return;
                    pending = null;
                    try {
                        Field field = observer.getClass().getDeclaredField("activity");
                        field.setAccessible(true);
                        Activity activity = (Activity) field.get(observer);
                        if (MorphePrefs.isAutoFillEnabled(activity)) {
                            pending = new FileStart(activity, generation, deadline);
                            FileStart file = pending;
                            MAIN.postAtTime(() -> finish(file), deadline);
                        }
                    } catch (ReflectiveOperationException e) {
                        Log.w("MorpheAutoFill", "Could not resolve the player activity", e);
                    }
                });
                break;
            case PLAYBACK_RESTART:
                MAIN.post(() -> {
                    FileStart file = pending;
                    if (file == null) return;
                    if (file.playbackStarted) {
                        finish(file);
                        return;
                    }
                    file.playbackStarted = true;
                    if (file.viewModel != null) checkHeight(file);
                });
                break;
            case SEEK:
                MAIN.post(() -> {
                    if (pending != null && pending.playbackStarted) finish(pending);
                });
                break;
            default:
                break;
        }
    }

    public static void onAspectRestored(Object viewModel, Object aspect) {
        FileStart file = pending;
        if (file == null) return;
        if (!"Fit".equals(((Enum<?>) aspect).name())) {
            finish(file);
            return;
        }
        file.fit = (Enum<?>) aspect;
        file.viewModel = viewModel;
        if (file.playbackStarted) checkHeight(file);
    }

    public static void onAspectChange(boolean showUpdate) {
        if (showUpdate && !applying && pending != null && Looper.myLooper() == Looper.getMainLooper()) {
            finish(pending);
        }
    }

    public static boolean isApplying() {
        return applying && Looper.myLooper() == Looper.getMainLooper();
    }

    private static void checkHeight(FileStart file) {
        if (pending != file) return;
        if (fileGeneration != file.generation || SystemClock.uptimeMillis() >= file.deadline
            || file.activity.isFinishing() || file.activity.isDestroyed()
            || file.activity.isInPictureInPictureMode()) {
            finish(file);
            return;
        }

        try {
            Class<?> mpv = Class.forName("is.xyz.mpv.MPVLib");
            Object instance = mpv.getField("INSTANCE").get(null);
            Object osd = mpv.getMethod("getPropertyNode", String.class).invoke(instance, "osd-dimensions");
            if (osd == null) {
                retry(file);
                return;
            }
            Class<?> node = Class.forName("is.xyz.mpv.MPVNode");
            Map<?, ?> dimensions = (Map<?, ?>) node.getMethod("asMap").invoke(osd);
            Method asInt = node.getMethod("asInt");
            Long width = readDimension(dimensions, asInt, "w");
            Long height = readDimension(dimensions, asInt, "h");
            if (width == null || height == null || width <= 0 || height <= 0) {
                retry(file);
                return;
            }

            // Once a valid surface is seen, a rotation or resize invalidates this startup attempt.
            if (width <= height || (file.width > 0 && (width != file.width || height != file.height))) {
                finish(file);
                return;
            }
            file.width = width;
            file.height = height;

            Method getInt = mpv.getMethod("getPropertyInt", String.class);
            Integer videoWidth = (Integer) getInt.invoke(instance, "video-out-params/dw");
            Integer videoHeight = (Integer) getInt.invoke(instance, "video-out-params/dh");
            Long top = readDimension(dimensions, asInt, "mt");
            Long bottom = readDimension(dimensions, asInt, "mb");
            if (videoWidth == null || videoHeight == null || videoWidth <= 0 || videoHeight <= 0
                || top == null || bottom == null || height - top - bottom <= 0) {
                retry(file);
                return;
            }

            finish(file);
            if (fileGeneration != file.generation || height - top - bottom >= height - HEIGHT_TOLERANCE_PX) {
                return;
            }
            Method getDouble = mpv.getMethod("getPropertyDouble", String.class);
            Double panscan = (Double) getDouble.invoke(instance, "panscan");
            Double override = (Double) getDouble.invoke(instance, "video-aspect-override");
            if (panscan == null || override == null || panscan != 0.0 || override != -1.0) return;

            Class<?> aspectType = file.fit.getDeclaringClass();
            Object choice = aspectType.getField(file.stretch ? "Stretch" : "Crop").get(null);
            Method setter = file.viewModel.getClass().getMethod("changeVideoAspect", aspectType, boolean.class);
            if (fileGeneration != file.generation) return;
            applying = true;
            try {
                setter.invoke(file.viewModel, choice, true);
            } finally {
                applying = false;
            }
        } catch (ReflectiveOperationException e) {
            finish(file);
            Log.w("MorpheAutoFill", "Could not check or change the player aspect", e);
        }
    }

    private static Long readDimension(Map<?, ?> dimensions, Method asInt, String name)
        throws ReflectiveOperationException {
        Object value = dimensions == null ? null : dimensions.get(name);
        return value == null ? null : (Long) asInt.invoke(value);
    }

    private static void retry(FileStart file) {
        MAIN.postDelayed(() -> checkHeight(file), RETRY_MS);
    }

    private static void finish(FileStart file) {
        if (pending == file) pending = null;
    }

    private static final class FileStart {
        final Activity activity;
        final int generation;
        final long deadline;
        final boolean stretch;
        boolean playbackStarted;
        Object viewModel;
        Enum<?> fit;
        long width;
        long height;

        FileStart(Activity activity, int generation, long deadline) {
            this.activity = activity;
            this.generation = generation;
            this.deadline = deadline;
            this.stretch = MorphePrefs.isAutoFillStretch(activity);
        }
    }
}
