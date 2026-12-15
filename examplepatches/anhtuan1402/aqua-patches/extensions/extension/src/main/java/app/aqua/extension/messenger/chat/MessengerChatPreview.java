package app.aqua.extension.messenger.chat;

import android.graphics.Outline;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import app.aqua.extension.messenger.settings.MessengerPrefs;

/**
 * Long-press chat preview hooks for Messenger (HushMessenger-style native preview layout).
 *
 * <p>Messenger's native {@code InboxThreadPreviewDialogFragment} stacks the live chat view over its
 * native scrollable menu inside a {@code LinearLayout} capped at ~88% of screen height. By default,
 * Messenger restricts the chat to 45% (max 380dp) on tall screens / 30% on short screens and lets
 * it shrink down to 160dp for long menus.
 *
 * <p>With Bigger chat preview enabled:
 * <ul>
 *   <li>The chat receives {@link #SHARE} (65%) of the preview height cap (never smaller than stock).</li>
 *   <li>The chat never shrinks for a long menu — the menu scrolls smoothly inside its existing
 *       {@code ScrollView} in the remaining space.</li>
 *   <li>The transparent tap overlay ({@code preview_tap}) forwards drags past touch-slop down to
 *       the chat view underneath so users can scroll messages directly inside the preview, while a
 *       normal tap still opens the conversation.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class MessengerChatPreview {
    /** The chat's share of the preview stack's maximum height cap. */
    private static final float SHARE = 0.65f;

    private MessengerChatPreview() { }

    public static boolean previewOnLongPressEnabled() {
        return MessengerPrefs.bool(
            MessengerPrefs.PREVIEW_CHAT_ON_LONG_PRESS,
            MessengerPrefs.DEFAULT_PREVIEW_CHAT_ON_LONG_PRESS
        );
    }

    public static boolean biggerPreviewEnabled() {
        return MessengerPrefs.bool(
            MessengerPrefs.BIGGER_CHAT_PREVIEW,
            MessengerPrefs.DEFAULT_BIGGER_CHAT_PREVIEW
        );
    }

    /** Overrides Messenger's MobileConfig preview enable gates (normal + E2EE). */
    public static boolean overridePreviewGate(boolean original) {
        return previewOnLongPressEnabled() || original;
    }

    /** Overrides Messenger's cold-start preview suppression gates so preview works immediately. */
    public static boolean overridePreviewBlockGate(boolean original) {
        return !previewOnLongPressEnabled() && original;
    }

    /**
     * Overrides the preview eligibility disallow reason enum returned by Messenger's static check
     * (e.g. MESSAGE_REQUEST_OR_SPAM, RESTRICTED, DISAPPEARING_MESSAGES, AI_THREAD).
     * Returning {@code null} tells Messenger the thread is eligible for long-press preview.
     */
    public static Object overrideDisallowedReason(Object original) {
        return previewOnLongPressEnabled() ? null : original;
    }

    /**
     * Chat height in the preview: Messenger's stock height, or {@link #SHARE} of the preview cap
     * ({@code most}) whenever that is taller and Bigger chat preview is enabled.
     */
    public static int height(int stock, int most) {
        try {
            if (most <= 0 || !biggerPreviewEnabled()) return stock;
            return Math.max(stock, Math.round(most * SHARE));
        } catch (Throwable ignored) {
            return stock;
        }
    }

    /**
     * Minimum height the chat may shrink to when the menu is long: Messenger's stock value, or no
     * shrinking at all ({@code height}) when Bigger chat preview is enabled.
     */
    public static int least(int stock, int height) {
        try {
            return biggerPreviewEnabled() ? height : stock;
        } catch (Throwable ignored) {
            return stock;
        }
    }

    /**
     * Replaces {@code preview_tap}'s open-chat click blocker with an interactive iPhone-style
     * Haptic Touch controller:
     * <ul>
     *   <li>Forwards taps, long-presses, and scrolling directly to the live chat view underneath
     *       so users can interact with messages/media without leaving preview.</li>
     *   <li>Pulling down when the chat is at the top stretches the preview card with rubber-band
     *       spring physics, snapping back with an iOS bounce or dismissing past the threshold.</li>
     *   <li>Triggers the iOS spring pop-in animation + live frosted background blur (Android 12+)
     *       when the preview window actually becomes visible (not wasted during prewarm).</li>
     * </ul>
     */
    public static void tapLayer(View layer) {
        try {
            if (layer == null) return;
            if (!biggerPreviewEnabled() && !previewOnLongPressEnabled()) return;
            int slop = ViewConfiguration.get(layer.getContext()).getScaledTouchSlop();
            InteractivePreviewTouch touch = new InteractivePreviewTouch(slop);
            installInteractiveTouch(layer, touch);
            layer.post(() -> installInteractiveTouch(layer, touch));

            final boolean[] popPlayed = new boolean[]{false};
            final ViewTreeObserver.OnWindowFocusChangeListener focusListener = hasFocus -> {
                if (hasFocus && !popPlayed[0] && layer.isAttachedToWindow()) {
                    popPlayed[0] = true;
                    installInteractiveTouch(layer, touch);
                    applyIosRoundedCorners(layer);
                    layer.postDelayed(() -> applyIosPreviewEffect(layer), 50L);
                }
            };

            layer.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    installInteractiveTouch(v, touch);
                    applyIosRoundedCorners(v);
                    v.post(() -> {
                        installInteractiveTouch(v, touch);
                        applyIosRoundedCorners(v);
                    });
                    try {
                        v.getViewTreeObserver().addOnWindowFocusChangeListener(focusListener);
                    } catch (Throwable ignored) { }
                    if (v.hasWindowFocus() && !popPlayed[0]) {
                        popPlayed[0] = true;
                        v.postDelayed(() -> applyIosPreviewEffect(v), 50L);
                    }
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    popPlayed[0] = false;
                    try {
                        v.getViewTreeObserver().removeOnWindowFocusChangeListener(focusListener);
                    } catch (Throwable ignored) { }
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static void installInteractiveTouch(View layer, InteractivePreviewTouch touch) {
        if (layer == null) return;
        layer.setVisibility(View.VISIBLE);
        layer.setClickable(false);
        layer.setOnClickListener(null);
        layer.setOnTouchListener(touch);
    }

    /** Applies crisp iOS-style rounded corners (22dp card, 18dp menu) to the preview stack. */
    private static void applyIosRoundedCorners(View layer) {
        try {
            float density = layer.getResources().getDisplayMetrics().density;
            ViewParent cardParent = layer.getParent();
            if (!(cardParent instanceof View)) return;
            View previewCard = (View) cardParent;
            applyRoundClip(previewCard, 22f * density);

            ViewParent stackParent = previewCard.getParent();
            if (stackParent instanceof ViewGroup) {
                ViewGroup stack = (ViewGroup) stackParent;
                stack.setClipChildren(false);
                stack.setClipToPadding(false);
                int cardIdx = stack.indexOfChild(previewCard);
                for (int i = cardIdx + 1; i < stack.getChildCount(); i++) {
                    View menu = stack.getChildAt(i);
                    if (menu != null) {
                        applyRoundClip(menu, 18f * density);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyRoundClip(View view, float radiusPx) {
        view.setClipToOutline(true);
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View v, Outline outline) {
                outline.setRoundRect(0, 0, v.getWidth(), v.getHeight(), radiusPx);
            }
        });
        view.invalidateOutline();
    }

    /**
     * Applies iOS Haptic Touch pop-in spring on the child views ({@code previewCard} and menu)
     * without touching or cancelling the parent {@code stack}'s native {@code ViewPropertyAnimator}
     * (which Messenger's {@code A0J} uses to fade {@code stack} from alpha 0 -> 1 and invoke its
     * end-action callback).
     */
    private static void applyIosPreviewEffect(View layer) {
        try {
            if (!layer.isAttachedToWindow()) return;
            float density = layer.getResources().getDisplayMetrics().density;
            applyIosRoundedCorners(layer);

            ViewParent cardParent = layer.getParent();
            if (!(cardParent instanceof View)) return;
            View previewCard = (View) cardParent;

            previewCard.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            previewCard.animate().cancel();
            if (previewCard.getWidth() > 0 && previewCard.getHeight() > 0) {
                previewCard.setPivotX(previewCard.getWidth() * 0.5f);
                previewCard.setPivotY(previewCard.getHeight() * 0.5f);
            }
            previewCard.setAlpha(1f);
            previewCard.setScaleX(0.84f);
            previewCard.setScaleY(0.84f);
            previewCard.setTranslationY(24f * density);
            previewCard.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .translationY(0f)
                .setDuration(360L)
                .setInterpolator(new OvershootInterpolator(1.5f))
                .start();

            ViewParent stackParent = previewCard.getParent();
            if (stackParent instanceof ViewGroup) {
                ViewGroup stack = (ViewGroup) stackParent;
                int cardIdx = stack.indexOfChild(previewCard);
                for (int i = cardIdx + 1; i < stack.getChildCount(); i++) {
                    View menu = stack.getChildAt(i);
                    if (menu == null || menu.getVisibility() != View.VISIBLE) continue;
                    menu.animate().cancel();
                    menu.setAlpha(1f);
                    menu.setScaleX(0.92f);
                    menu.setScaleY(0.92f);
                    menu.setTranslationY(20f * density);
                    menu.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .alpha(1f)
                        .translationY(0f)
                        .setStartDelay(45L)
                        .setDuration(260L)
                        .setInterpolator(new DecelerateInterpolator(2f))
                        .start();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Smart pass-through + iPhone rubber-band pull-down spring controller on {@code preview_tap}:
     * <ul>
     *   <li>Forwards normal taps, long-presses, and chat scrolling directly to the chat view.</li>
     *   <li>When pulling down at the top of the chat, applies rubber-band stretch + scale to the
     *       preview stack, springing back with overshoot or dismissing when pulled past threshold.</li>
     * </ul>
     */
    private static final class InteractivePreviewTouch implements View.OnTouchListener {
        private final int slop;
        private View target;
        private View stackView;
        private float downLocalY;
        private float downRawX;
        private float downRawY;
        private boolean pullingDown;
        private boolean decidedScroll;

        InteractivePreviewTouch(int slop) {
            this.slop = slop;
        }

        @Override
        public boolean onTouch(View layer, MotionEvent event) {
            try {
                return handle(layer, event);
            } catch (Throwable ignored) {
                reset();
                return false;
            }
        }

        private boolean handle(View layer, MotionEvent event) {
            float density = layer.getResources().getDisplayMetrics().density;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN: {
                    reset();
                    target = chatUnder(layer, event);
                    stackView = findStackView(layer);
                    downLocalY = event.getY();
                    downRawX = event.getRawX();
                    downRawY = event.getRawY();
                    if (target != null) {
                        forward(layer, target, event);
                    }
                    return true;
                }
                case MotionEvent.ACTION_MOVE: {
                    float dx = event.getRawX() - downRawX;
                    float dy = event.getRawY() - downRawY;
                    if (!pullingDown && !decidedScroll && Math.hypot(dx, dy) > slop) {
                        boolean inHeaderZone = downLocalY <= 64f * density;
                        boolean verticalPull = Math.abs(dy) > Math.abs(dx) * 1.15f;
                        if (verticalPull && stackView != null
                            && (inHeaderZone || (dy > 0f && !canAnyChildScrollUp(target)))) {
                            pullingDown = true;
                            if (target != null) {
                                MotionEvent cancel = MotionEvent.obtain(event);
                                cancel.setAction(MotionEvent.ACTION_CANCEL);
                                try {
                                    forward(layer, target, cancel);
                                } finally {
                                    cancel.recycle();
                                }
                            }
                            ViewParent p = layer.getParent();
                            if (p != null) p.requestDisallowInterceptTouchEvent(true);
                        } else {
                            decidedScroll = true;
                        }
                    }
                    if (pullingDown && stackView != null) {
                        float damped;
                        if (dy >= 0f) {
                            damped = (float) (dy * 0.72f / (1.0 + dy / (480f * density)));
                        } else {
                            damped = (float) (dy * 0.28f / (1.0 + Math.abs(dy) / (260f * density)));
                        }
                        float scale = Math.max(0.86f, 1f - Math.max(0f, dy) / (1500f * density));
                        stackView.setTranslationY(damped);
                        stackView.setScaleX(scale);
                        stackView.setScaleY(scale);
                        return true;
                    }
                    if (target != null) {
                        forward(layer, target, event);
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    if (pullingDown && stackView != null) {
                        float dy = event.getRawY() - downRawY;
                        boolean dismiss = event.getActionMasked() == MotionEvent.ACTION_UP
                            && dy > 95f * density;
                        final View sv = stackView;
                        if (dismiss) {
                            sv.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                            sv.animate()
                                .translationY(180f * density)
                                .scaleX(0.82f)
                                .scaleY(0.82f)
                                .alpha(0f)
                                .setDuration(180L)
                                .setInterpolator(new DecelerateInterpolator(1.6f))
                                .withEndAction(() -> dismissViaBackdrop(sv))
                                .start();
                        } else {
                            sv.animate()
                                .translationY(0f)
                                .scaleX(1f)
                                .scaleY(1f)
                                .alpha(1f)
                                .setDuration(360L)
                                .setInterpolator(new OvershootInterpolator(1.8f))
                                .start();
                        }
                        reset();
                        return true;
                    }
                    if (target != null) {
                        forward(layer, target, event);
                    }
                    reset();
                    return true;
                }
                default: {
                    if (!pullingDown && target != null) {
                        forward(layer, target, event);
                    }
                    return true;
                }
            }
        }

        private static View findStackView(View layer) {
            ViewParent p1 = layer.getParent();
            if (!(p1 instanceof View)) return null;
            ViewParent p2 = p1.getParent();
            return p2 instanceof View ? (View) p2 : (View) p1;
        }

        private static void dismissViaBackdrop(View stackView) {
            try {
                ViewParent p = stackView.getParent();
                if (p instanceof View) {
                    ((View) p).performClick();
                }
            } catch (Throwable ignored) {
            }
        }

        private static boolean canAnyChildScrollUp(View v) {
            if (v == null || v.getVisibility() != View.VISIBLE) return false;
            if (v.canScrollVertically(-1)) return true;
            if (v instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) v;
                for (int i = 0; i < g.getChildCount(); i++) {
                    if (canAnyChildScrollUp(g.getChildAt(i))) return true;
                }
            }
            return false;
        }

        private static View chatUnder(View layer, MotionEvent press) {
            if (!(layer.getParent() instanceof ViewGroup)) return null;
            ViewGroup parent = (ViewGroup) layer.getParent();
            for (int i = parent.indexOfChild(layer) - 1; i >= 0; i--) {
                View below = parent.getChildAt(i);
                if (below == null || below.getVisibility() != View.VISIBLE) continue;
                float x = press.getX() + layer.getX() - below.getX();
                float y = press.getY() + layer.getY() - below.getY();
                if (x >= 0 && y >= 0 && x < below.getWidth() && y < below.getHeight()) {
                    return below;
                }
            }
            return null;
        }

        private static void forward(View layer, View target, MotionEvent event) {
            MotionEvent copy = MotionEvent.obtain(event);
            copy.offsetLocation(layer.getX() - target.getX(), layer.getY() - target.getY());
            try {
                target.dispatchTouchEvent(copy);
            } finally {
                copy.recycle();
            }
        }

        private void reset() {
            target = null;
            stackView = null;
            pullingDown = false;
            decidedScroll = false;
        }
    }
}
