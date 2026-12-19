package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.dp;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewAnimationUtils;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.List;

/** Animates the search overlay and its handoff to Reddit. */
final class ChatSearchMotion {
    // The speed of every search transition is set here (interaction contract I04, I05, I08, I09). Exits are faster
    // than enters, and nothing that blocks the user may take longer than 300 ms. The push into a chat may settle for
    // longer because the chat can be used from its first frame.
    private static final int GLOBAL_OPEN_MS = 160;
    private static final int GLOBAL_CLOSE_MS = 120;
    private static final int ROOM_OPEN_MS = 180;
    private static final int ROOM_CLOSE_MS = 140;
    private static final int BAR_IN_MS = 160;
    private static final int BAR_OUT_MS = 110;
    private static final int PUSH_MS = 360;
    private static final int PUSH_FADE_MS = 80;
    private static final float PUSH_FROM = 0.24f;
    // Count from the first held frame, even if restoring the results took a long time.
    private static final long CAPTURE_HOLD_MS = 120L;

    /** Smooth ease-out curve that starts cleanly and settles without sub-pixel chatter on 90/120 Hz panels. */
    private static final Interpolator SLIDE_OUT = new PathInterpolator(0.22f, 1f, 0.36f, 1f);
    private static final Interpolator EMPHASIZED = new PathInterpolator(0.2f, 0f, 0f, 1f);
    private static final Interpolator ACCELERATE = new PathInterpolator(0.3f, 0f, 0.8f, 0.15f);
    /** Most of the distance early, then a long soft landing. */
    private static final Interpolator SETTLE = new PathInterpolator(0.05f, 0.7f, 0.1f, 1f);
    private final Activity activity;
    private final Handler ui;
    private Animator reveal;
    private ViewGroup pushLayer;
    private ValueAnimator pageAnimator;
    private final boolean redditZoom;
    /** Reddit's own views while they slide in. They always go back to their place. */
    private final List<View> incoming = new ArrayList<>();
    private FrameLayout popLayer;
    private ChatRoomCapture capture;
    private ViewGroup zoomedResults;
    private Bitmap captured;
    private ViewTreeObserver.OnPreDrawListener holdListener;
    private View holdTarget;
    private Runnable holdTimeout;
    private boolean disposed;

    ChatSearchMotion(Activity activity, Handler ui) {
        this.activity = activity;
        this.ui = ui;
        redditZoom = !ExtraFeatures.enabled(activity, ExtraFeatures.SLIDE_CHATS);
    }

    static boolean enabled() {
        return ValueAnimator.areAnimatorsEnabled();
    }

    private static int direction(View view) {
        return view.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL ? -1 : 1;
    }

    private int widthOf(View view) {
        int w = view.getWidth();
        return w > 0 ? w : activity.getResources().getDisplayMetrics().widthPixels;
    }

    void openGlobal(ViewGroup root, View header, View panel, Runnable onEnd) {
        cancel(root, header, panel, null);
        if (!enabled()) {
            root.setAlpha(1f);
            root.setTranslationY(0f);
            if (onEnd != null) onEnd.run();
            return;
        }
        root.setAlpha(0f);
        root.setTranslationY(dp(activity, 14));
        root.animate().alpha(1f).translationY(0f).setDuration(GLOBAL_OPEN_MS).setInterpolator(SLIDE_OUT)
                .withEndAction(() -> { if (!disposed && onEnd != null) onEnd.run(); }).start();
    }

    void closeGlobal(ViewGroup root, View header, View panel, Runnable onEnd) {
        cancel(root, header, panel, null);
        if (!enabled()) {
            if (onEnd != null) onEnd.run();
            return;
        }
        root.animate().alpha(0f).translationY(dp(activity, 12)).setDuration(GLOBAL_CLOSE_MS)
                .setInterpolator(ACCELERATE)
                .withEndAction(() -> { if (!disposed && onEnd != null) onEnd.run(); }).start();
    }

    void openRoom(ViewGroup root, View header, View panel, int iconX, int headerHeight, Runnable onEnd) {
        cancel(root, header, panel, null);
        header.setVisibility(View.VISIBLE);
        panel.setVisibility(View.VISIBLE);
        if (!enabled()) {
            panel.setAlpha(1f);
            panel.setTranslationY(0f);
            if (onEnd != null) onEnd.run();
            return;
        }
        int start = dp(activity, 20);
        float end = (float) Math.hypot(Math.max(iconX, widthOf(root) - iconX), headerHeight);
        reveal = ViewAnimationUtils.createCircularReveal(header, iconX, headerHeight / 2, start, end);
        reveal.setDuration(ROOM_OPEN_MS);
        reveal.setInterpolator(EMPHASIZED);
        reveal.start();
        panel.setAlpha(0f);
        panel.setTranslationY(dp(activity, 18));
        panel.animate().translationY(0f).alpha(1f).setDuration(ROOM_OPEN_MS).setInterpolator(SLIDE_OUT)
                .withEndAction(() -> { if (!disposed && onEnd != null) onEnd.run(); }).start();
    }

    void reopenRoom(ViewGroup root, View header, View panel, View bar, int iconX, int headerHeight, Runnable onEnd) {
        if (bar != null && bar.getVisibility() == View.VISIBLE) {
            bar.animate().cancel();
            if (!enabled()) {
                bar.setVisibility(View.GONE);
                bar.setAlpha(1f);
                bar.setTranslationY(0f);
            } else {
                bar.animate().translationY(dp(activity, 48)).alpha(0f).setDuration(BAR_OUT_MS)
                        .setInterpolator(ACCELERATE).withEndAction(() -> {
                            bar.setVisibility(View.GONE);
                            bar.setAlpha(1f);
                            bar.setTranslationY(0f);
                        }).start();
            }
        }
        openRoom(root, header, panel, iconX, headerHeight, onEnd);
    }

    void collapseToBar(ViewGroup root, View header, View panel, View bar, int iconX, int headerHeight,
                       Runnable onCollapsed) {
        cancel(root, header, panel, bar);
        if (!enabled()) {
            panel.setVisibility(View.INVISIBLE);
            header.setVisibility(View.INVISIBLE);
            bar.setVisibility(View.VISIBLE);
            bar.setAlpha(1f);
            bar.setTranslationY(0f);
            if (onCollapsed != null) onCollapsed.run();
            return;
        }
        bar.setVisibility(View.VISIBLE);
        bar.setAlpha(0f);
        bar.setTranslationY(dp(activity, 48));
        bar.animate().translationY(0f).alpha(1f).setDuration(BAR_IN_MS)
                .setInterpolator(SLIDE_OUT).start();

        panel.animate().alpha(0f).translationY(dp(activity, 18)).setDuration(ROOM_CLOSE_MS)
                .setInterpolator(ACCELERATE).start();
        float startRadius = (float) Math.hypot(Math.max(iconX, widthOf(root) - iconX), headerHeight);
        reveal = ViewAnimationUtils.createCircularReveal(header, iconX, headerHeight / 2,
                startRadius, dp(activity, 20));
        reveal.setDuration(ROOM_CLOSE_MS);
        reveal.setInterpolator(ACCELERATE);
        reveal.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) {
                reveal = null;
                if (disposed) return;
                panel.setVisibility(View.INVISIBLE);
                panel.setAlpha(1f);
                panel.setTranslationY(0f);
                header.setVisibility(View.INVISIBLE);
                if (onCollapsed != null) onCollapsed.run();
            }
        });
        reveal.start();
    }

    void closeRoom(ViewGroup root, View header, View panel, View bar, boolean expanded,
                   int iconX, int headerHeight, Runnable onEnd) {
        cancel(root, header, panel, bar);
        if (!enabled()) {
            if (onEnd != null) onEnd.run();
            return;
        }
        if (!expanded) {
            if (bar == null || bar.getVisibility() != View.VISIBLE) {
                if (onEnd != null) onEnd.run();
                return;
            }
            bar.animate().translationY(dp(activity, 48)).alpha(0f).setDuration(BAR_OUT_MS)
                    .setInterpolator(ACCELERATE)
                    .withEndAction(() -> { if (!disposed && onEnd != null) onEnd.run(); }).start();
            return;
        }
        panel.animate().alpha(0f).translationY(dp(activity, 18)).setDuration(ROOM_CLOSE_MS)
                .setInterpolator(ACCELERATE).start();
        float startRadius = (float) Math.hypot(Math.max(iconX, widthOf(root) - iconX), headerHeight);
        reveal = ViewAnimationUtils.createCircularReveal(header, iconX, headerHeight / 2,
                startRadius, dp(activity, 20));
        reveal.setDuration(ROOM_CLOSE_MS);
        reveal.setInterpolator(ACCELERATE);
        reveal.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) {
                reveal = null;
                if (!disposed && onEnd != null) onEnd.run();
            }
        });
        reveal.start();
    }

    /** The destination has loaded and Reddit has finished its own navigation under the overlay. */
    void slideInChat(ViewGroup content, ViewGroup root, View header, View panel, int background, Runnable onEnd) {
        cancel(root, header, panel, null);
        removeTransientLayers(root);
        if (disposed || !enabled() || !root.isAttachedToWindow()) {
            if (onEnd != null) onEnd.run();
            return;
        }
        final int dir = direction(root);
        final float from = dir * widthOf(root) * PUSH_FROM;
        if (!redditZoom) {
            FrameLayout backing = new FrameLayout(activity);
            backing.setClipChildren(false);
            View page = new View(activity);
            page.setBackgroundColor(background);
            backing.addView(page, new FrameLayout.LayoutParams(-1, -1));
            addLeadingEdgeShadow(backing, dir);
            backing.setTranslationX(from);
            backing.setAlpha(0f);
            pushLayer = backing;
            root.setClipChildren(false);
            root.addView(backing, new FrameLayout.LayoutParams(-1, -1));
        }

        for (int i = 0; i < content.getChildCount(); i++) {
            View view = content.getChildAt(i);
            if (view == root || view.getVisibility() != View.VISIBLE || view.getTranslationX() != 0f
                    || view.getAlpha() != 1f || view.getScaleX() != 1f || view.getScaleY() != 1f) {
                continue;
            }
            if (!redditZoom) view.setTranslationX(from);
            view.setAlpha(0f);
            incoming.add(view);
        }
        root.setTranslationZ(-1f);

        if (redditZoom) {
            animatePages(root, true, onEnd);
            return;
        }

        // Frame 0 lays the new layers out. The motion starts on the next one.
        root.postOnAnimation(() -> {
            if (disposed || pushLayer == null) return;
            for (View view : incoming) settle(view);
            settle(pushLayer);
            pushLayer.animate().withEndAction(() -> { if (!disposed && onEnd != null) onEnd.run(); }).start();
        });
    }

    private static void scale(View view, float value) {
        view.setScaleX(value);
        view.setScaleY(value);
    }

    // The captured chat is a sibling, so each page scales about its own centre.
    private void animatePages(ViewGroup root, boolean opening, Runnable onEnd) {
        final float travel = direction(root) * widthOf(root) * ChatRoomMotion.EXIT_WIDTH;
        final ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        pageAnimator = animator;
        animator.setDuration(redditZoom ? ChatRoomMotion.ZOOM_MS : ChatRoomMotion.EXIT_MS);
        animator.setInterpolator(null);
        if (redditZoom) zoomedResults = root;
        animator.addUpdateListener(frame -> {
            final float t = frame.getAnimatedFraction();
            if (!redditZoom) {
                popLayer.setTranslationX(travel * ChatRoomMotion.exitDistance(t));
                popLayer.setAlpha(ChatRoomMotion.exitAlpha(t));
                return;
            }
            final float visible = ChatRoomMotion.visibility(t, opening);
            scale(root, ChatRoomMotion.resultsScale(visible));
            if (opening) {
                for (int i = 0; i < incoming.size(); i++) zoomChat(incoming.get(i), visible);
            } else {
                zoomChat(popLayer, visible);
            }
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) {
                pageAnimator = null;
                removeTransientLayers(root);
                if (!disposed && onEnd != null) onEnd.run();
            }
        });
        animator.start();
    }

    private static void zoomChat(View view, float visible) {
        scale(view, ChatRoomMotion.chatScale(visible));
        view.setAlpha(visible);
    }

    /** Fade in and move home as two motions with their own lengths. Each start only claims its own property. */
    private static void settle(View view) {
        view.animate().alpha(1f).setDuration(PUSH_FADE_MS).setInterpolator(null).start();
        view.animate().translationX(0f).setDuration(PUSH_MS).setInterpolator(SETTLE).start();
    }

    void captureChat(ViewGroup content) {
        if (enabled()) capture = new ChatRoomCapture(activity.getWindow(), content);
    }

    /** Measure the picture with the results. Attaching a GONE image at pre-draw costs a layout and can flash home. */
    void popBackToResults(ViewGroup content, ViewGroup root, View header, View panel,
                          Runnable onPreDrawReady, Runnable onEnd) {
        cancel(root, header, panel, null);
        if (capture != null) {
            popLayer = new FrameLayout(activity);
            popLayer.setTranslationZ(root.getTranslationZ() + 1f);
            popLayer.setClipChildren(false);
            popLayer.forceHasOverlappingRendering(false);
            popLayer.addView(new View(activity) {
                private final Rect bounds = new Rect();
                @Override protected void onDraw(Canvas canvas) {
                    if (captured == null) return;
                    bounds.set(0, 0, getWidth(), getHeight());
                    canvas.drawBitmap(captured, null, bounds, null);
                }
            }, new FrameLayout.LayoutParams(-1, -1));
            if (!redditZoom) addLeadingEdgeShadow(popLayer, direction(content));
            content.addView(popLayer, new FrameLayout.LayoutParams(-1, -1));
        }
        holdTarget = root;
        holdListener = new ViewTreeObserver.OnPreDrawListener() {
            private long started;
            @Override public boolean onPreDraw() {
                if (capture != null && !capture.ready()) {
                    final long now = SystemClock.uptimeMillis();
                    if (started == 0L) {
                        started = now;
                        holdTimeout = root::invalidate;
                        ui.postDelayed(holdTimeout, CAPTURE_HOLD_MS);
                    }
                    if (now - started < CAPTURE_HOLD_MS) return false;
                }
                clearHold();
                if (capture != null) {
                    captured = capture.take();
                    capture = null;
                }
                if (onPreDrawReady != null) onPreDrawReady.run();
                if (captured != null && popLayer != null && enabled()) {
                    animatePages(root, false, onEnd);
                } else {
                    removeTransientLayers(root);
                    if (!disposed && onEnd != null) ui.post(onEnd);
                }
                return true;
            }
        };
        root.getViewTreeObserver().addOnPreDrawListener(holdListener);
    }

    private void addLeadingEdgeShadow(FrameLayout layer, int dir) {
        int shadowW = dp(activity, 12);
        View shadow = new View(activity);
        GradientDrawable.Orientation orientation = dir > 0
                ? GradientDrawable.Orientation.RIGHT_LEFT : GradientDrawable.Orientation.LEFT_RIGHT;
        shadow.setBackground(new GradientDrawable(orientation, new int[]{0x28000000, 0x00000000}));
        FrameLayout.LayoutParams sp = new FrameLayout.LayoutParams(shadowW, -1, Gravity.START);
        shadow.setTranslationX(-dir * shadowW);
        layer.addView(shadow, sp);
    }

    void cancel(View root, View header, View panel, View bar) {
        clearHold();
        if (reveal != null) {
            reveal.removeAllListeners();
            reveal.cancel();
            reveal = null;
        }
        if (root != null) root.animate().cancel();
        if (header != null) header.animate().cancel();
        if (panel != null) panel.animate().cancel();
        if (bar != null) bar.animate().cancel();
        if (pageAnimator != null) {
            pageAnimator.removeAllListeners();
            pageAnimator.cancel();
            pageAnimator = null;
        }
        if (pushLayer != null) pushLayer.animate().cancel();
        if (popLayer != null && root instanceof ViewGroup) removeTransientLayers((ViewGroup) root);
    }

    void dispose(ViewGroup root, View header, View panel, View bar) {
        disposed = true;
        cancel(root, header, panel, bar);
        if (root != null) removeTransientLayers(root);
        if (capture != null) {
            capture.take();
            capture = null;
        }
    }

    private void clearHold() {
        if (holdTimeout != null) {
            ui.removeCallbacks(holdTimeout);
            holdTimeout = null;
        }
        if (holdListener != null && holdTarget != null) {
            ViewTreeObserver observer = holdTarget.getViewTreeObserver();
            if (observer.isAlive()) observer.removeOnPreDrawListener(holdListener);
        }
        holdListener = null;
        holdTarget = null;
    }

    private void removeTransientLayers(ViewGroup root) {
        if (zoomedResults != null) {
            scale(zoomedResults, 1f);
            zoomedResults = null;
        }
        for (View view : incoming) {
            view.animate().cancel();
            if (redditZoom) scale(view, 1f);
            view.setTranslationX(0f);
            view.setAlpha(1f);
        }
        incoming.clear();
        if (pushLayer != null) {
            pushLayer.animate().cancel();
            root.removeView(pushLayer);
            pushLayer = null;
        }
        if (popLayer != null) {
            if (popLayer.getParent() instanceof ViewGroup) ((ViewGroup) popLayer.getParent()).removeView(popLayer);
            popLayer = null;
        }
        // The last display list can still reference this bitmap on the render thread.
        captured = null;
    }
}
