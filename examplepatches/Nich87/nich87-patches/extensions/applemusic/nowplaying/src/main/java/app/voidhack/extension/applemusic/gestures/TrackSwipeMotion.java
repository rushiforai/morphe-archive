package app.voidhack.extension.applemusic.gestures;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.view.TextureView;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.PathInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.function.BooleanSupplier;

import static app.voidhack.extension.applemusic.gestures.NowPlayingGestures.find;
import static app.voidhack.extension.applemusic.gestures.NowPlayingGestures.opacity;

final class TrackSwipeMotion extends AnimatorListenerAdapter implements ViewTreeObserver.OnPreDrawListener, Runnable {
    private static final PathInterpolator EASE = new PathInterpolator(.2f, .65f, .3f, 1);
    private static final int COVER = 2;
    private final View page, card, video, fullscreen, motion;
    private final TextView title;
    private final ImageView image;
    private final View[] targets;
    private final float[] origins = new float[3], alphas = new float[3];
    private final NowPlayingGesturePolicy policy;
    private final Runnable finished;
    private final int width;
    private float offset, alpha = 1;
    private ValueAnimator animator;
    private BooleanSupplier pending;
    private final ViewTreeObserver observer;
    private CharSequence oldTitle;
    private Drawable oldImage;
    private boolean stopped, waiting;

    TrackSwipeMotion(View page, NowPlayingGesturePolicy policy, Runnable finished) {
        this.page = page;
        this.policy = policy;
        this.finished = finished;
        width = page.getWidth();
        title = (TextView) find(page, "title");
        card = find(page, "fullplayerSongImage");
        video = find(card, "video_surface");
        fullscreen = find(card, "enter_full_screen");
        motion = find(find(page.getRootView(), "player_root"), "motion_switcher");
        image = (ImageView) find(card, "artwork_image");
        targets = new View[]{title, find(page, "subtitle"), showCover() ? find(page, "artwork_container") : null};
        for (int i = 0; i < targets.length; i++) {
            if (targets[i] == null) continue;
            origins[i] = targets[i].getTranslationX();
            alphas[i] = targets[i].getAlpha();
        }
        observer = page.getViewTreeObserver();
        observer.addOnPreDrawListener(this);
    }

    private static float visibleOpacity(View view) {
        return view != null && view.isShown() ? opacity(view) : 0f;
    }

    private boolean showCover() {
        // Hidden switcher children can retain listeners from the previous track.
        return NowPlayingGesturePolicy.staticCover(visibleOpacity(card), visibleOpacity(image),
                visibleOpacity(motion), visibleOpacity(video),
                fullscreen != null && fullscreen.getVisibility() == View.GONE,
                video instanceof TextureView texture && texture.isShown() && texture.getSurfaceTextureListener() != null);
    }

    private static boolean matches(float actual, float expected) {
        return Math.abs(actual - expected) <= .001f;
    }

    private void restore(int i) {
        View view = targets[i];
        if (view == null) return;
        if (matches(view.getTranslationX(), origins[i] + offset)) view.setTranslationX(origins[i]);
        if (matches(view.getAlpha(), alphas[i] * alpha)) view.setAlpha(alphas[i]);
        targets[i] = null;
    }

    private void checkCover() {
        if (targets[COVER] != null && !showCover()) restore(COVER);
    }

    void drag(float x) {
        float dx = policy.dragOffset(x, width);
        apply(dx, NowPlayingGesturePolicy.dragAlpha(dx, width));
    }

    private void apply(float dx, float opacity) {
        checkCover();
        for (int i = 0; i < targets.length; i++) {
            View view = targets[i];
            if (view == null) continue;
            if (!matches(view.getAlpha(), alphas[i] * alpha) || !matches(view.getTranslationX(), origins[i] + offset)) {
                restore(i);
                continue;
            }
            view.setTranslationX(origins[i] + dx);
            view.setAlpha(alphas[i] * opacity);
        }
        offset = dx;
        alpha = opacity;
    }

    void release(BooleanSupplier click) {
        pending = click;
        if (!ValueAnimator.areAnimatorsEnabled()) stop(true);
        else if (click == null) animate(0, 1, 175);
        else animate(policy.exitOffset(width), 0, 110);
    }

    private void animate(float x, float opacity, int duration) {
        float from = offset, startAlpha = alpha;
        animator = ValueAnimator.ofFloat(0, 1).setDuration(duration);
        animator.setInterpolator(EASE);
        animator.addUpdateListener(a -> {
            float t = a.getAnimatedFraction();
            apply(from + (x - from) * t, startAlpha + (opacity - startAlpha) * t);
        });
        animator.addListener(this);
        animator.start();
    }

    @Override public void onAnimationEnd(Animator animation) {
        animator = null;
        BooleanSupplier click = pending;
        pending = null;
        if (click == null) {
            stop(false);
            return;
        }
        oldTitle = title == null ? null : title.getText().toString();
        oldImage = image == null ? null : image.getDrawable();
        if (click.getAsBoolean() && !stopped) {
            waiting = true;
            page.postDelayed(this, 100);
        } else stop(false);
    }

    @Override public boolean onPreDraw() {
        // Native media can change during a stationary drag or while waiting for the next item.
        checkCover();
        if (waiting && (title != null && !TextUtils.equals(oldTitle, title.getText())
                || image != null && oldImage != image.getDrawable())) run();
        return true;
    }

    private void stopWaiting() {
        waiting = false;
        page.removeCallbacks(this);
    }

    @Override public void run() {
        if (!waiting) return;
        stopWaiting();
        apply(policy.enterOffset(width), 0);
        animate(0, 1, 175);
    }

    void stop(boolean commit) {
        if (stopped) return;
        stopped = true;
        if (animator != null) {
            animator.removeAllListeners();
            animator.removeAllUpdateListeners();
            animator.cancel();
        }
        stopWaiting();
        if (observer.isAlive()) observer.removeOnPreDrawListener(this);
        for (int i = 0; i < targets.length; i++) restore(i);
        finished.run();
        if (commit && pending != null) pending.getAsBoolean();
    }
}
