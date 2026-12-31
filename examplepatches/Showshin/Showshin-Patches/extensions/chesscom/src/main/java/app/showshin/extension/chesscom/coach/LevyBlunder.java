package app.showshin.extension.chesscom.coach;

import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.PathInterpolator;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import app.showshin.extension.chesscom.Utils;

/**
 * Smoothly crossfades Coach Levy's animated Rive avatar to the HD blunder stare on blunder
 * reactions ("shocked" / "angry") and back on any other expression, and seats the coach avatar
 * flush against the top edge of the chessboard on board screens.
 */
public final class LevyBlunder {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final long FADE_MS = 280L;
    private static final TimeInterpolator EASE = new PathInterpolator(0.4f, 0f, 0.2f, 1f);
    private static final float BOARD_AVATAR_OFFSET_Y_DP = 10f;

    /** Board screens where the Coach header sits directly above the chessboard. */
    private static final Set<String> BOARD_SCREENS = new HashSet<>(Arrays.asList(
        "com.chess.gamereview.v2.GameReviewActivity",
        "com.chess.features.puzzles.rated.RatedPuzzlesGameActivity",
        "com.chess.features.puzzles.daily.NewDailyPuzzleActivity",
        "com.chess.features.puzzles.learning.game.LearningPuzzlesGameActivity",
        "com.chess.features.puzzles.review.ReviewPuzzlesActivity",
        "com.chess.features.guidedcoachgame.GuidedCoachGameActivity",
        "com.chess.features.versusbots.game.BotGameActivityV2"
    ));

    private static Object state;
    private static Method getValue, setValue;

    private static volatile boolean targetBlunder;
    private static volatile float progress;
    private static volatile WeakReference<Activity> blunderActivity = new WeakReference<>(null);
    private static ValueAnimator animator;
    private static boolean drawingOverlay;
    private static int cachedDrawableId;

    private LevyBlunder() {}

    public static boolean needsState() {
        return state == null;
    }

    /** Keeps our Compose MutableState<Int> so LayeredCoachAvatar recomposes across fade frames. */
    public static void bind(Object created) {
        if (created == null) return;
        try {
            Method getter = null, setter = null;
            Deque<Class<?>> types = new ArrayDeque<>();
            for (Class<?> type = created.getClass(); type != null; type = type.getSuperclass()) {
                for (Class<?> iface : type.getInterfaces()) types.add(iface);
            }
            while (!types.isEmpty()) {
                Class<?> type = types.poll();
                Method[] methods = type.getDeclaredMethods();
                if (methods.length == 1 && methods[0].getParameterTypes().length == 0
                    && methods[0].getReturnType() == Object.class) {
                    getter = methods[0];
                }
                for (Method method : methods) {
                    Class<?>[] params = method.getParameterTypes();
                    if (params.length == 1 && params[0] == Object.class && method.getReturnType() == void.class) {
                        setter = method;
                    }
                }
                for (Class<?> parent : type.getInterfaces()) types.add(parent);
            }
            if (getter != null && setter != null) {
                getValue = getter;
                setValue = setter;
                state = created;
            }
        } catch (Throwable throwable) {
            Utils.logError("LevyBlunder state bind failed", throwable);
        }
    }

    /** Vertical offset (dp) to seat the Coach avatar flush against the chessboard on board screens. */
    public static float avatarOffsetYDp() {
        Activity top = Utils.topActivity();
        if (top == null) return 0f;
        return BOARD_SCREENS.contains(top.getClass().getName()) ? BOARD_AVATAR_OFFSET_Y_DP : 0f;
    }

    /** Called when LayeredCoachAvatar fires a Rive expression trigger. */
    public static void onTrigger(String trigger) {
        if (trigger == null) return;
        String lower = trigger.toLowerCase(Locale.ROOT);
        boolean next = "shocked".equals(lower) || "angry".equals(lower);
        Activity top = Utils.topActivity();
        boolean changed = next != targetBlunder || (next && blunderActivity.get() != top);
        targetBlunder = next;
        blunderActivity = next ? new WeakReference<>(top) : new WeakReference<>(null);
        if (changed) {
            float target = next ? 1f : 0f;
            if (Looper.myLooper() == Looper.getMainLooper()) startFade(target);
            else MAIN.post(() -> startFade(target));
        }
    }

    private static void startFade(float target) {
        if (animator != null) {
            animator.cancel();
            animator = null;
        }
        float from = progress;
        float delta = Math.abs(target - from);
        if (delta < 0.005f) {
            progress = target;
            pushState();
            return;
        }
        long duration = Math.max(80L, Math.round(FADE_MS * delta));
        ValueAnimator anim = ValueAnimator.ofFloat(from, target);
        anim.setDuration(duration);
        anim.setInterpolator(EASE);
        anim.addUpdateListener(a -> {
            progress = (Float) a.getAnimatedValue();
            pushState();
        });
        animator = anim;
        anim.start();
    }

    private static void pushState() {
        if (state == null) return;
        try {
            Object val = getValue.invoke(state);
            setValue.invoke(state, val instanceof Integer ? (Integer) val + 1 : 0);
        } catch (Throwable throwable) {
            Utils.logError("LevyBlunder state update failed", throwable);
        }
    }

    public static void readState() {
        if (state == null) return;
        try {
            getValue.invoke(state);
        } catch (Throwable ignored) {}
    }

    /** Opacity for the underlying animated Rive avatar (stays 1.0 during first half of fade to avoid dip). */
    public static float riveAlpha(Object coachAvatar) {
        readState();
        float p = currentProgress(coachAvatar);
        if (p <= 0.5f) return 1f;
        return Math.max(0f, (1f - p) * 2f);
    }

    /** Opacity for the HD blunder overlay drawn above Rive (0f = skipped, 1f = full blunder). */
    public static float blunderAlpha(Object coachAvatar) {
        readState();
        return currentProgress(coachAvatar);
    }

    public static void beginOverlay() {
        drawingOverlay = true;
    }

    public static void endOverlay() {
        drawingOverlay = false;
    }

    /** Replaces Coil3 ImageRequest data with R.drawable.morphe_levy_blunder only during our overlay pass. */
    public static Object avatarData(String url) {
        if (!drawingOverlay || !isLevyUrl(url)) return url;
        int id = drawableId();
        return id != 0 ? Integer.valueOf(id) : url;
    }

    private static int drawableId() {
        if (cachedDrawableId == 0) {
            cachedDrawableId = Utils.resourceId("morphe_levy_blunder", "drawable");
        }
        return cachedDrawableId;
    }

    private static float currentProgress(Object coachAvatar) {
        if ((progress <= 0f && !targetBlunder) || coachAvatar == null) return 0f;
        Activity top = Utils.topActivity();
        Activity src = blunderActivity.get();
        if (src != null && top != null && src != top) {
            targetBlunder = false;
            progress = 0f;
            blunderActivity = new WeakReference<>(null);
            MAIN.post(() -> {
                if (animator != null) {
                    animator.cancel();
                    animator = null;
                }
            });
            return 0f;
        }
        if (!isLevyUrl(extractUrl(coachAvatar))) return 0f;
        return Math.max(0f, Math.min(1f, progress));
    }

    private static boolean isLevyUrl(String url) {
        if (url == null) return false;
        String lower = url.toLowerCase(Locale.ROOT);
        return lower.contains("levy") || lower.contains("gotham");
    }

    private static String extractUrl(Object coachAvatar) {
        try {
            for (Field f : coachAvatar.getClass().getDeclaredFields()) {
                if (f.getType() == String.class) {
                    f.setAccessible(true);
                    Object v = f.get(coachAvatar);
                    if (v instanceof String) return (String) v;
                }
            }
        } catch (Throwable ignored) {}
        return String.valueOf(coachAvatar);
    }
}
