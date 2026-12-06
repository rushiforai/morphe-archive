package app.southstar21.extension.youtubemusic.settings;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;


/** Small animation helpers for the menu, all on plain views. */
final class Motion {
    /** Fast out, long settle: pages, folds and fades. */
    static final TimeInterpolator EASE = new PathInterpolator(0.2f, 0.9f, 0.3f, 1f);

    private Motion() {
    }

    /** Unfolds {@code view} to its natural height, fading it in. */
    static void expand(View view) {
        Object running = view.getTag(TAG_ANIMATOR);
        if (running instanceof Animator) ((Animator) running).cancel();
        View parent = (View) view.getParent();
        int width = parent == null ? 0 : parent.getWidth() - parent.getPaddingLeft() - parent.getPaddingRight();
        if (width <= 0 || view.getVisibility() == View.VISIBLE && view.getAlpha() == 1f) {
            view.setVisibility(View.VISIBLE);
            view.setAlpha(1f);
            return;
        }
        view.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int target = view.getMeasuredHeight();
        int start = view.getVisibility() == View.VISIBLE ? view.getHeight() : 0;
        setHeight(view, start);
        view.setVisibility(View.VISIBLE);
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(320);
        animator.setInterpolator(EASE);
        float startAlpha = view.getAlpha() < 1f && start > 0 ? view.getAlpha() : 0f;
        animator.addUpdateListener(a -> {
            float f = (float) a.getAnimatedValue();
            setHeight(view, Math.round(start + (target - start) * f));
            view.setAlpha(startAlpha + (1f - startAlpha) * Math.min(1f, f * 1.4f));
        });
        animator.addListener(new AnimatorListenerAdapter() {
            boolean cancelled;

            @Override
            public void onAnimationCancel(Animator animation) {
                cancelled = true;
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                view.setTag(TAG_ANIMATOR, null);
                if (!cancelled) setHeight(view, ViewGroup.LayoutParams.WRAP_CONTENT);
            }
        });
        view.setTag(TAG_ANIMATOR, animator);
        animator.start();
    }

    /** Folds {@code view} away to nothing, fading it out, then hides it. */
    static void collapse(View view) {
        Object running = view.getTag(TAG_ANIMATOR);
        if (running instanceof Animator) ((Animator) running).cancel();
        if (view.getVisibility() != View.VISIBLE) return;
        int start = view.getHeight();
        if (start == 0) {
            view.setVisibility(View.GONE);
            return;
        }
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(280);
        animator.setInterpolator(EASE);
        float startAlpha = view.getAlpha();
        animator.addUpdateListener(a -> {
            float f = (float) a.getAnimatedValue();
            setHeight(view, Math.round(start * (1f - f)));
            view.setAlpha(startAlpha * Math.max(0f, 1f - f * 1.6f));
        });
        animator.addListener(new AnimatorListenerAdapter() {
            boolean cancelled;

            @Override
            public void onAnimationCancel(Animator animation) {
                cancelled = true;
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                view.setTag(TAG_ANIMATOR, null);
                if (cancelled) return;
                view.setVisibility(View.GONE);
                view.setAlpha(1f);
                setHeight(view, ViewGroup.LayoutParams.WRAP_CONTENT);
            }
        });
        view.setTag(TAG_ANIMATOR, animator);
        animator.start();
    }

    private static void setHeight(View view, int height) {
        ViewGroup.LayoutParams lp = view.getLayoutParams();
        if (lp == null) return;
        lp.height = height;
        view.setLayoutParams(lp);
    }

    /** A key no other code uses, for the running fold animator. */
    private static final int TAG_ANIMATOR = 0x7f5a0001;
}
