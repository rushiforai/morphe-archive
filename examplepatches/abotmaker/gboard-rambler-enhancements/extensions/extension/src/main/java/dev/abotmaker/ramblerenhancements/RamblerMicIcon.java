package dev.abotmaker.ramblerenhancements;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Shows on the keyboard's mic which engine a dictation will use. Google Rambler keeps Gboard's own
 * icon; the other two swap its sparkle for a small "A" (Automatic) or a small phone (On this phone).
 */
public final class RamblerMicIcon {
    private static final String TAG = "RamblerMicIcon";
    /** Gboard's mark for the mic that starts Rambler. Its other mics are plain voice typing. */
    static final int FLAG_RAMBLER_MIC = 0x40;
    /** Icons are compared at this many pixels a side. */
    private static final int PICTURE_SIZE = 48;

    /** One mic on the toolbar: Gboard's icon, and ours while it is shown instead. */
    private static final class Shown {
        /** Gboard's Rambler icon, or null while the view shows some other icon. */
        Drawable original;
        MicDrawable ours;
        /** The last icon that was not Rambler's, so it is compared once and not on every frame. */
        Drawable other;
        WeakReference<View> key;
        boolean described;
        Watcher watcher;
    }

    /**
     * Gboard sometimes puts its own icon back on the same mic without saying so, such as when the
     * next app's text box is opened. This notices before the frame with it is drawn. It goes on
     * watching while the view shows another icon, because Rambler's can come back just as quietly.
     */
    private static final class Watcher
            implements ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener {
        private final WeakReference<ImageView> iconRef;
        private ViewTreeObserver observer;

        Watcher(ImageView icon) {
            iconRef = new WeakReference<ImageView>(icon);
            icon.addOnAttachStateChangeListener(this);
            if (icon.isAttachedToWindow()) {
                onViewAttachedToWindow(icon);
            }
        }

        @Override
        public void onViewAttachedToWindow(View view) {
            stopObserving();
            observer = view.getViewTreeObserver();
            observer.addOnPreDrawListener(this);
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            stopObserving();
        }

        @Override
        public boolean onPreDraw() {
            ImageView icon = iconRef.get();
            Shown shown = icon == null ? null : SHOWN.get(icon);
            if (shown != null && isReplaced(icon, shown)) {
                try {
                    follow(icon, shown,
                            RamblerEnhancementsSettings.readVoiceEngine(icon.getContext()));
                } catch (Throwable t) {
                    forget(icon);
                    RamblerLog.w(TAG, "Mic icon left as it is", t);
                }
            }
            return true;
        }

        private void stopObserving() {
            if (observer != null && observer.isAlive()) {
                observer.removeOnPreDrawListener(this);
            }
            observer = null;
        }

        void stop() {
            stopObserving();
            ImageView icon = iconRef.get();
            if (icon != null) {
                icon.removeOnAttachStateChangeListener(this);
            }
        }
    }

    // Main thread only.
    private static final Map<ImageView, Shown> SHOWN = new WeakHashMap<ImageView, Shown>();
    /** Order from top (swipe up) to bottom (swipe down): Google Rambler, Automatic, On this phone. */
    private static final String[] ENGINE_ORDER = {
            RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER,
            RamblerEnhancementsSettings.VOICE_ENGINE_AUTO,
            RamblerEnhancementsSettings.VOICE_ENGINE_LOCAL
    };
    private static final float SWIPE_SLOP_DP = 8f;
    private static final float SWIPE_THRESHOLD_DP = 24f;
    private static final float SWIPE_VERTICAL_RATIO = 1.2f;
    private static final float DRAG_PULL_MAX_DP = 6.5f;
    private static final float ROLL_IN_OFFSET_DP = 16f;
    private static final long ICON_JUMP_MS = 300L;
    private static final long ICON_FADE_MS = 95L;
    private static final long ICON_SETTLE_MS = 200L;
    /** Holding still on the mic this long hands ACTION_DOWN to Gboard for hold-to-talk. */
    static final long HOLD_PASSTHROUGH_MS = 200L;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final OvershootInterpolator ICON_JUMP_SPRING = new OvershootInterpolator(2.8f);
    private static final OvershootInterpolator ICON_SETTLE_SPRING = new OvershootInterpolator(2.0f);
    private static final DecelerateInterpolator EASE_OUT = new DecelerateInterpolator(2.0f);
    private static final Runnable HOLD_PASSTHROUGH_TASK = RamblerMicIcon::passHoldToStock;

    private static WeakReference<ViewGroup> swipeHost;
    private static WeakReference<ImageView> swipeIcon;
    private static int swipePointerId = MotionEvent.INVALID_POINTER_ID;
    private static float swipeStartX;
    private static float swipeStartY;
    private static MotionEvent savedDownEvent;
    private static boolean swipeActive;
    /** True once vertical intent passed slop, so the gesture will never replay as a tap. */
    private static boolean swipeLocked;
    /** True once the vertical swipe crossed threshold and stepped the engine. */
    private static boolean swipeStepped;
    private static boolean replayingToStock;
    private static Animator activeIconAnimator;

    private RamblerMicIcon() {
    }

    static void resetForTesting() {
        for (Shown shown : new ArrayList<Shown>(SHOWN.values())) {
            if (shown.watcher != null) {
                shown.watcher.stop();
                shown.watcher = null;
            }
        }
        SHOWN.clear();
        cancelIconAnimation();
        resetSwipe();
        replayingToStock = false;
    }

    /**
     * Handles circular vertical swipes on the toolbar's Rambler mic key to cycle between Google
     * Rambler, Automatic, and On this phone in either direction. Buffers {@code ACTION_DOWN} while
     * checking for a vertical swipe so neither Gboard nor GboardWu's header swipe-down-to-dismiss
     * hook can start recording or minimize the keyboard on a swipe; normal taps replay
     * {@code DOWN} + {@code UP} directly to the host view on finger lift.
     */
    public static boolean dispatchTouchEvent(View hostView, MotionEvent event) {
        if (!(hostView instanceof ViewGroup keyboardView) || event == null || replayingToStock) {
            return false;
        }
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            resetSwipe();
            if (!canSwipe(keyboardView.getContext())) {
                return false;
            }
            Map.Entry<ImageView, Shown> hit = findHitRamblerMic(
                    keyboardView, event.getX(0), event.getY(0));
            if (hit == null) {
                return false;
            }
            RamblerPostDictationUndoChip.rememberKeyboardView(keyboardView);
            swipeHost = new WeakReference<ViewGroup>(keyboardView);
            swipeIcon = new WeakReference<ImageView>(hit.getKey());
            swipePointerId = event.getPointerId(0);
            swipeStartX = event.getX(0);
            swipeStartY = event.getY(0);
            savedDownEvent = MotionEvent.obtain(event);
            swipeActive = true;
            swipeLocked = false;
            swipeStepped = false;
            // Prevent parent toolbar/keyboard containers from intercepting a downward swipe
            // on the mic key to minimize the keyboard.
            requestParentDisallowIntercept(keyboardView, true);
            MAIN.postDelayed(HOLD_PASSTHROUGH_TASK, HOLD_PASSTHROUGH_MS);
            return true;
        }

        if (!swipeActive || swipeHost == null || swipeHost.get() != keyboardView) {
            return false;
        }

        if (action == MotionEvent.ACTION_MOVE) {
            if (swipeStepped) {
                return true;
            }
            int index = event.findPointerIndex(swipePointerId);
            if (index < 0) {
                settleIcon(false);
                resetSwipe();
                return true;
            }
            Context context = keyboardView.getContext();
            if (!canSwipe(context)) {
                settleIcon(false);
                resetSwipe();
                return true;
            }
            float dx = event.getX(index) - swipeStartX;
            float dy = event.getY(index) - swipeStartY;
            float slop = dpToPx(context, SWIPE_SLOP_DP);
            float threshold = dpToPx(context, SWIPE_THRESHOLD_DP);
            float absDx = Math.abs(dx);
            float absDy = Math.abs(dy);
            if (!swipeLocked) {
                if (absDx >= slop && absDx > absDy) {
                    // Horizontal drag: release parent lock and hand the touch sequence to Gboard.
                    requestParentDisallowIntercept(keyboardView, false);
                    MotionEvent down = takeSavedDown();
                    resetSwipe();
                    replayToStock(keyboardView, down, event);
                    return true;
                }
                if (absDy < slop || absDy < absDx * SWIPE_VERTICAL_RATIO) {
                    return true;
                }
                MAIN.removeCallbacks(HOLD_PASSTHROUGH_TASK);
                swipeLocked = true;
            }
            if (absDy >= threshold) {
                swipeStepped = true;
                stepEngine(context, dy < 0f ? -1 : 1);
            } else {
                applyDragPull(context, dy, slop, threshold);
            }
            return true;
        }

        if (action == MotionEvent.ACTION_UP) {
            boolean locked = swipeLocked;
            boolean stepped = swipeStepped;
            MotionEvent down = takeSavedDown();
            if (locked && !stepped) {
                settleIcon(true);
            }
            resetSwipe();
            if (!locked && down != null) {
                RamblerLog.i(TAG, "mic tap replayed");
                replayToStock(keyboardView, down, event);
            } else if (down != null) {
                down.recycle();
            }
            return true;
        }

        if (action == MotionEvent.ACTION_CANCEL) {
            if (swipeLocked && !swipeStepped) {
                settleIcon(false);
            }
            resetSwipe();
            return true;
        }

        if (action == MotionEvent.ACTION_POINTER_UP) {
            int liftedId = event.getPointerId(event.getActionIndex());
            if (liftedId == swipePointerId) {
                boolean locked = swipeLocked;
                boolean stepped = swipeStepped;
                MotionEvent down = takeSavedDown();
                if (locked && !stepped) {
                    settleIcon(true);
                }
                resetSwipe();
                if (!locked && down != null) {
                    replayToStock(keyboardView, down, event);
                } else if (down != null) {
                    down.recycle();
                }
            }
            return true;
        }
        return true;
    }

    private static boolean canSwipe(Context context) {
        return context != null
                && !SHOWN.isEmpty()
                && RamblerDynamicConfig.FEATURE_LOCAL_TINYASR
                && RamblerDynamicConfig.MIC_ICON_HOOKED
                && RamblerEnhancementsSettings.readLocalAsrMicSwipeEnabled(context)
                && !RamblerTinyAsrRuntime.isActive()
                && !RamblerPauseResumeRuntime.isPausedOrPausing()
                && !RamblerSpacebarTrigger.isActiveAgenticBusy();
    }

    private static Map.Entry<ImageView, Shown> findHitRamblerMic(
            ViewGroup root, float x, float y) {
        for (Map.Entry<ImageView, Shown> entry : SHOWN.entrySet()) {
            Shown shown = entry.getValue();
            if (entry.getKey() == null || shown == null
                    || shown.original == null || shown.key == null) {
                continue;
            }
            View key = shown.key.get();
            if (hitsKey(root, key, x, y)) {
                return entry;
            }
        }
        return null;
    }

    private static boolean hitsKey(ViewGroup root, View key, float x, float y) {
        if (key == null || !key.isShown() || key.getWidth() <= 0 || key.getHeight() <= 0) {
            return false;
        }
        float left = 0f;
        float top = 0f;
        View current = key;
        while (current != null && current != root) {
            left += current.getLeft() + current.getTranslationX();
            top += current.getTop() + current.getTranslationY();
            ViewParent parent = current.getParent();
            if (!(parent instanceof View parentView)) {
                return false;
            }
            left -= parentView.getScrollX();
            top -= parentView.getScrollY();
            current = parentView;
        }
        if (current != root) {
            return false;
        }
        return x >= left && x < left + key.getWidth()
                && y >= top && y < top + key.getHeight();
    }

    private static float dpToPx(Context context, float dp) {
        float density = (context != null
                && context.getResources() != null
                && context.getResources().getDisplayMetrics() != null)
                ? Math.max(1f, context.getResources().getDisplayMetrics().density)
                : 3f;
        return dp * density;
    }

    private static void requestParentDisallowIntercept(ViewGroup keyboardView, boolean disallow) {
        ViewParent parent = keyboardView.getParent();
        if (parent != null) {
            parent.requestDisallowInterceptTouchEvent(disallow);
        }
    }

    private static void passHoldToStock() {
        if (!swipeActive || swipeLocked) {
            return;
        }
        ViewGroup host = swipeHost == null ? null : swipeHost.get();
        MotionEvent down = takeSavedDown();
        resetSwipe();
        if (host == null || down == null) {
            if (down != null) {
                down.recycle();
            }
            return;
        }
        requestParentDisallowIntercept(host, false);
        RamblerLog.i(TAG, "mic hold passed to Gboard");
        replayToStock(host, down, null);
    }

    private static MotionEvent takeSavedDown() {
        MotionEvent down = savedDownEvent;
        savedDownEvent = null;
        return down;
    }

    private static void replayToStock(
            ViewGroup keyboardView, MotionEvent down, MotionEvent followUp) {
        replayingToStock = true;
        try {
            if (down != null) {
                keyboardView.dispatchTouchEvent(down);
            }
            if (followUp != null) {
                keyboardView.dispatchTouchEvent(followUp);
            }
        } catch (Throwable t) {
            RamblerLog.w(TAG, "Failed to replay mic touch", t);
        } finally {
            replayingToStock = false;
            if (down != null) {
                down.recycle();
            }
        }
    }

    private static void stepEngine(Context context, int delta) {
        String current = RamblerEnhancementsSettings.readVoiceEngine(context);
        int index = engineIndex(current);
        int nextIndex = (index + delta + ENGINE_ORDER.length) % ENGINE_ORDER.length;
        String target = ENGINE_ORDER[nextIndex];

        boolean hasModel = RamblerTinyAsrModels.hasAnyReadyModel(context);
        if (!RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER.equals(target) && !hasModel) {
            if (!RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER.equals(current)) {
                // Never trap someone in offline/auto if they deleted their last language pack.
                target = RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER;
            } else {
                settleIcon(true);
                RamblerLog.i(TAG, "mic swipe blocked: no offline language downloaded");
                RamblerKeyboardMessage.show(
                        context,
                        RamblerText.get(context, R.string.rambler_local_asr_toast_mic_swipe_need_pack));
                return;
            }
        }

        if (!RamblerEnhancementsSettings.writeVoiceEngine(context, target)) {
            settleIcon(false);
            return;
        }
        RamblerLog.i(TAG, "mic swipe: " + current + " -> " + target);
        refresh(context);
        animateIconJumpIn(context, delta);
        RamblerDictationHaptics.playDetentCue(context);
    }

    /** Subtle squash-and-pull on the mic icon while the finger drags toward the switch threshold. */
    private static void applyDragPull(Context context, float dy, float slop, float threshold) {
        ImageView icon = swipeIcon == null ? null : swipeIcon.get();
        if (icon == null) {
            return;
        }
        float span = Math.max(1f, threshold - slop);
        float progress = Math.max(0f, Math.min(1f, (Math.abs(dy) - slop) / span));
        float eased = 1f - (1f - progress) * (1f - progress);
        float pullPx = (dy < 0f ? -1f : 1f) * dpToPx(context, DRAG_PULL_MAX_DP) * eased;
        cancelIconAnimation();
        icon.setTranslationY(pullPx);
        icon.setScaleX(1f + 0.06f * eased);
        icon.setScaleY(1f - 0.14f * eased);
    }

    /** Springs the mic icon back to rest when a partial drag does not reach the switch threshold. */
    private static void settleIcon(boolean animated) {
        ImageView icon = swipeIcon == null ? null : swipeIcon.get();
        if (icon == null) {
            return;
        }
        cancelIconAnimation();
        if (!animated) {
            resetIconTransform(icon);
            return;
        }
        AnimatorSet set = new AnimatorSet();
        set.playTogether(
                ObjectAnimator.ofFloat(icon, View.TRANSLATION_Y, icon.getTranslationY(), 0f),
                ObjectAnimator.ofFloat(icon, View.SCALE_X, icon.getScaleX(), 1f),
                ObjectAnimator.ofFloat(icon, View.SCALE_Y, icon.getScaleY(), 1f),
                ObjectAnimator.ofFloat(icon, View.ALPHA, icon.getAlpha(), 1f));
        set.setDuration(ICON_SETTLE_MS);
        set.setInterpolator(ICON_SETTLE_SPRING);
        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                resetIconTransform(icon);
                if (activeIconAnimator == animation) {
                    activeIconAnimator = null;
                }
            }
        });
        activeIconAnimator = set;
        set.start();
    }

    /**
     * Playful, jumpy slot-reel spring: swiping down launches the incoming icon from above (and
     * swiping up from below) with a crisp fade-in and bouncy overshoot pop.
     */
    private static void animateIconJumpIn(Context context, int delta) {
        ImageView icon = swipeIcon == null ? null : swipeIcon.get();
        if (icon == null) {
            return;
        }
        cancelIconAnimation();
        float startY = (delta > 0 ? -1f : 1f) * dpToPx(context, ROLL_IN_OFFSET_DP);
        icon.setTranslationY(startY);
        icon.setScaleX(0.62f);
        icon.setScaleY(1.18f);
        icon.setAlpha(0.10f);

        ObjectAnimator moveY = ObjectAnimator.ofFloat(icon, View.TRANSLATION_Y, startY, 0f);
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(icon, View.SCALE_X, 0.62f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(icon, View.SCALE_Y, 1.18f, 1f);
        moveY.setDuration(ICON_JUMP_MS);
        scaleX.setDuration(ICON_JUMP_MS);
        scaleY.setDuration(ICON_JUMP_MS);
        moveY.setInterpolator(ICON_JUMP_SPRING);
        scaleX.setInterpolator(ICON_JUMP_SPRING);
        scaleY.setInterpolator(ICON_JUMP_SPRING);

        ObjectAnimator fade = ObjectAnimator.ofFloat(icon, View.ALPHA, 0.10f, 1f);
        fade.setDuration(ICON_FADE_MS);
        fade.setInterpolator(EASE_OUT);

        AnimatorSet set = new AnimatorSet();
        set.playTogether(moveY, scaleX, scaleY, fade);
        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                resetIconTransform(icon);
                if (activeIconAnimator == animation) {
                    activeIconAnimator = null;
                }
            }
        });
        activeIconAnimator = set;
        set.start();
    }

    private static void cancelIconAnimation() {
        Animator prev = activeIconAnimator;
        activeIconAnimator = null;
        if (prev != null) {
            prev.cancel();
        }
    }

    private static void resetIconTransform(ImageView icon) {
        icon.setTranslationY(0f);
        icon.setScaleX(1f);
        icon.setScaleY(1f);
        icon.setAlpha(1f);
    }

    private static int engineIndex(String engine) {
        for (int i = 0; i < ENGINE_ORDER.length; i++) {
            if (ENGINE_ORDER[i].equals(engine)) {
                return i;
            }
        }
        return 0;
    }

    private static void resetSwipe() {
        MAIN.removeCallbacks(HOLD_PASSTHROUGH_TASK);
        swipeHost = null;
        swipeIcon = null;
        swipePointerId = MotionEvent.INVALID_POINTER_ID;
        swipeStartX = 0f;
        swipeStartY = 0f;
        if (savedDownEvent != null) {
            savedDownEvent.recycle();
            savedDownEvent = null;
        }
        swipeActive = false;
        swipeLocked = false;
        swipeStepped = false;
    }

    /** Called by Gboard's voice button each time its view is bound. */
    public static void onMicShown(View key, Object provider) {
        try {
            RamblerToolbarMicSwap.syncFromView(key);
            ImageView icon = key == null ? null : findIcon(key);
            if (icon == null) {
                return;
            }
            Shown shown = SHOWN.get(icon);
            if (shown == null) {
                shown = new Shown();
                SHOWN.put(icon, shown);
                shown.watcher = new Watcher(icon);
            }
            shown.key = new WeakReference<View>(key);
            Drawable current = icon.getDrawable();
            if (current != shown.ours) {
                // Gboard's flag can still be off here while its Rambler icon is already back.
                take(icon, shown, current, startsRambler(provider));
            }
            if (shown.original != null) {
                apply(icon, shown, RamblerEnhancementsSettings.readVoiceEngine(key.getContext()));
            }
        } catch (Throwable t) {
            RamblerLog.w(TAG, "Mic icon left as it is", t);
        }
    }

    /** Remembers the icon Gboard just set, as Rambler's or as another one that is left alone. */
    private static void take(ImageView icon, Shown shown, Drawable current, boolean flagged) {
        boolean rambler = isRamblerIcon(current, shown, flagged);
        shown.ours = null;
        shown.original = rambler ? current : null;
        shown.other = rambler ? null : current;
        if (!rambler) {
            describe(icon, shown, 0);
        }
    }

    private static boolean isRamblerIcon(Drawable current, Shown shown, boolean flagged) {
        return flagged
                || looksLike(current, new MicDrawable(
                        RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER, Color.BLACK, 1, 1))
                || shown.original != null && looksLike(current, shown.original);
    }

    /** Follows a change of the engine setting on the mics that are still on the toolbar. */
    static void refresh(Context context) {
        if (context == null || SHOWN.isEmpty()) {
            return;
        }
        try {
            String engine = RamblerEnhancementsSettings.readVoiceEngine(context);
            for (Map.Entry<ImageView, Shown> entry
                    : new ArrayList<Map.Entry<ImageView, Shown>>(SHOWN.entrySet())) {
                if (entry.getKey() != null) {
                    follow(entry.getKey(), entry.getValue(), engine);
                }
            }
        } catch (Throwable t) {
            RamblerLog.w(TAG, "Mic icon not refreshed", t);
        }
    }

    private static void forget(ImageView icon) {
        Shown shown = SHOWN.remove(icon);
        if (shown != null && shown.watcher != null) {
            shown.watcher.stop();
            shown.watcher = null;
        }
    }

    private static boolean isReplaced(ImageView icon, Shown shown) {
        Drawable current = icon.getDrawable();
        // Gboard empties the view for a moment before it sets the next icon.
        return current != null && current != shown.other
                && current != (shown.ours != null ? shown.ours : shown.original);
    }

    private static void follow(ImageView icon, Shown shown, String engine) {
        if (icon.getDrawable() == null) {
            return;
        }
        if (isReplaced(icon, shown)) {
            take(icon, shown, icon.getDrawable(), false);
        }
        if (shown.original != null) {
            apply(icon, shown, engine);
        }
    }

    private static void apply(ImageView icon, Shown shown, String engine) {
        boolean cloud = RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER.equals(engine);
        if (cloud) {
            if (shown.ours != null) {
                shown.ours = null;
                icon.setImageDrawable(shown.original);
            }
        } else if (shown.ours == null || !engine.equals(shown.ours.engine)) {
            Drawable from = shown.original;
            MicDrawable next = new MicDrawable(
                    engine,
                    colorOf(from, icon),
                    from.getIntrinsicWidth() > 0 ? from.getIntrinsicWidth() : dp(icon, 24),
                    from.getIntrinsicHeight() > 0 ? from.getIntrinsicHeight() : dp(icon, 24));
            shown.ours = next;
            icon.setImageDrawable(next);
        }
        describe(icon, shown, cloud ? 0 : engineName(engine));
    }

    private static void describe(ImageView icon, Shown shown, int nameRes) {
        if (Build.VERSION.SDK_INT < 30 || nameRes == 0 && !shown.described) {
            return;
        }
        View key = shown.key == null ? null : shown.key.get();
        if (key == null) {
            return;
        }
        key.setStateDescription(nameRes == 0 ? null : RamblerText.get(icon.getContext(), nameRes));
        shown.described = nameRes != 0;
    }

    /** The colour Gboard's icon is really drawn in, so ours matches any keyboard theme. */
    private static int colorOf(Drawable drawable, ImageView icon) {
        int best = 0;
        for (int pixel : pixelsOf(drawable)) {
            if (Color.alpha(pixel) > Color.alpha(best)) {
                best = pixel;
            }
        }
        return Color.alpha(best) >= 64
                ? best : RamblerWidgetThemeHelper.resolveControlColor(icon);
    }

    private static int[] pixelsOf(Drawable drawable) {
        int size = PICTURE_SIZE;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Rect bounds = drawable.copyBounds();
        try {
            drawable.setBounds(0, 0, size, size);
            drawable.draw(new Canvas(bitmap));
        } finally {
            drawable.setBounds(bounds);
        }
        int[] pixels = new int[size * size];
        bitmap.getPixels(pixels, 0, size, 0, 0, size, size);
        bitmap.recycle();
        return pixels;
    }

    /**
     * The same picture, in whatever colour and up to a pixel aside, as Gboard rounds the size of
     * its icon. The plain mic has no sparkle and sits further left.
     */
    private static boolean looksLike(Drawable a, Drawable b) {
        int[] first = pixelsOf(a);
        int[] second = pixelsOf(b);
        return unmatched(first, second) + unmatched(second, first) <= first.length / 100;
    }

    private static int unmatched(int[] pixels, int[] others) {
        int count = 0;
        for (int i = 0; i < pixels.length; i++) {
            if (Color.alpha(pixels[i]) >= 64 && !isDrawnNear(others, i)) {
                count++;
            }
        }
        return count;
    }

    private static boolean isDrawnNear(int[] pixels, int index) {
        int column = index % PICTURE_SIZE;
        int row = index / PICTURE_SIZE;
        for (int y = Math.max(0, row - 1); y <= Math.min(PICTURE_SIZE - 1, row + 1); y++) {
            for (int x = Math.max(0, column - 1); x <= Math.min(PICTURE_SIZE - 1, column + 1); x++) {
                if (Color.alpha(pixels[y * PICTURE_SIZE + x]) >= 64) {
                    return true;
                }
            }
        }
        return false;
    }

    private static int engineName(String engine) {
        return RamblerEnhancementsSettings.VOICE_ENGINE_AUTO.equals(engine)
                ? R.string.rambler_local_asr_engine_auto
                : R.string.rambler_local_asr_engine_local;
    }

    private static boolean startsRambler(Object provider) throws ReflectiveOperationException {
        String name = RamblerDynamicConfig.MIC_KEY_FLAGS_FIELD;
        if (provider == null || name == null || name.isEmpty()) {
            return false;
        }
        Field flags = provider.getClass().getDeclaredField(name);
        flags.setAccessible(true);
        return (flags.getInt(provider) & FLAG_RAMBLER_MIC) != 0;
    }

    private static ImageView findIcon(View view) {
        if (view.getVisibility() != View.VISIBLE) {
            return null;
        }
        if (view instanceof ImageView) {
            return ((ImageView) view).getDrawable() != null ? (ImageView) view : null;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                ImageView found = findIcon(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static int dp(View view, int value) {
        return Math.round(value * view.getResources().getDisplayMetrics().density);
    }

    /** The same icon for the settings page. */
    static Drawable forSettings(Context context, String engine, int color) {
        int size = Math.round(24 * context.getResources().getDisplayMetrics().density);
        return new MicDrawable(engine, color, size, size);
    }

    static final float PHONE_WIDTH = 220f;
    static final float PHONE_HEIGHT = 380f;

    /** A small phone, {@link #PHONE_WIDTH} wide. The sign for "your voice stays here". */
    static Path phone(float left, float top) {
        // Thicker above and below the screen, or it reads as a zero.
        Path path = new Path();
        path.setFillType(Path.FillType.EVEN_ODD);
        path.addRoundRect(new RectF(0, 0, PHONE_WIDTH, PHONE_HEIGHT), 48, 48, Path.Direction.CW);
        path.addRect(new RectF(52, 72, 168, 276), Path.Direction.CW);
        path.addRoundRect(new RectF(78, 312, 142, 344), 16, 16, Path.Direction.CW);
        path.offset(left, top);
        return path;
    }

    /** Gboard's mic shape with a mark at the top right that names the engine. */
    static final class MicDrawable extends Drawable {
        private static final float VIEWPORT = 960f;
        /** Gboard shifts its Rambler mic 2 dp to the right so mic and mark look centred. */
        private static final float SHIFT = 80f;

        final String engine;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int width;
        private final int height;
        private final int baseColor;
        private final RectF body = new RectF(240, 120, 480, 600);
        private final RectF cup = new RectF(120, 246, 594, 720);
        private final Path mark;
        private ColorStateList tint;
        private int alpha = 255;

        MicDrawable(String engine, int color, int width, int height) {
            this.engine = engine;
            this.baseColor = color;
            this.width = width;
            this.height = height;
            this.mark = markFor(engine);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        private static Path markFor(String engine) {
            Path path = new Path();
            if (RamblerEnhancementsSettings.VOICE_ENGINE_LOCAL.equals(engine)) {
                return phone(630, 24);
            }
            if (RamblerEnhancementsSettings.VOICE_ENGINE_AUTO.equals(engine)) {
                path.moveTo(622, 368);
                path.lineTo(740, 76);
                path.lineTo(858, 368);
                path.moveTo(664, 272);
                path.lineTo(816, 272);
                return path;
            }
            // Gboard's own sparkle.
            path.moveTo(740, 400);
            path.rQuadTo(-6, 0, -8, -6);
            path.rQuadTo(-16, -61, -60.5f, -105.5f);
            path.rQuadTo(-44.5f, -44.5f, -105.5f, -60.5f);
            path.rQuadTo(-6, -2, -6, -8);
            path.rQuadTo(0, -7, 6, -8);
            path.rQuadTo(61, -16, 105.5f, -60.5f);
            path.rQuadTo(44.5f, -44.5f, 60.5f, -105.5f);
            path.rQuadTo(2, -6, 8, -6);
            path.rQuadTo(7, 0, 8, 6);
            path.rQuadTo(17, 61, 61, 105.5f);
            path.rQuadTo(44, 44.5f, 105, 60.5f);
            path.rQuadTo(6, 1, 6, 8);
            path.rQuadTo(0, 6, -6, 8);
            path.rQuadTo(-61, 16, -105.5f, 60.5f);
            path.rQuadTo(-44.5f, 44.5f, -60.5f, 105.5f);
            path.rQuadTo(-1, 6, -8, 6);
            path.close();
            return path;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float size = Math.min(bounds.width(), bounds.height());
            if (size <= 0f) {
                return;
            }
            int color = tint != null
                    ? tint.getColorForState(getState(), tint.getDefaultColor()) : baseColor;
            paint.setColor(color);
            paint.setAlpha(Math.round((color >>> 24) * (alpha / 255f)));
            int save = canvas.save();
            canvas.translate(bounds.exactCenterX() - size / 2f, bounds.exactCenterY() - size / 2f);
            canvas.scale(size / VIEWPORT, size / VIEWPORT);
            canvas.translate(SHIFT, 0f);

            paint.setStyle(Paint.Style.FILL);
            canvas.drawRoundRect(body, 120, 120, paint);
            // One path, so a see-through colour is not darker where the parts meet.
            Path stand = new Path();
            stand.addArc(cup, 9, 162);
            stand.moveTo(357, 720);
            stand.lineTo(357, 840);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(80);
            canvas.drawPath(stand, paint);

            if (RamblerEnhancementsSettings.VOICE_ENGINE_AUTO.equals(engine)) {
                paint.setStrokeWidth(68);
                canvas.drawPath(mark, paint);
            } else {
                paint.setStyle(Paint.Style.FILL);
                canvas.drawPath(mark, paint);
            }
            canvas.restoreToCount(save);
        }

        @Override
        public int getIntrinsicWidth() {
            return width;
        }

        @Override
        public int getIntrinsicHeight() {
            return height;
        }

        @Override
        public boolean isStateful() {
            return tint != null && tint.isStateful();
        }

        @Override
        protected boolean onStateChange(int[] state) {
            invalidateSelf();
            return isStateful();
        }

        @Override
        public void setTintList(ColorStateList list) {
            tint = list;
            invalidateSelf();
        }

        @Override
        public void setAlpha(int value) {
            alpha = value;
            invalidateSelf();
        }

        @Override
        public int getAlpha() {
            return alpha;
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
