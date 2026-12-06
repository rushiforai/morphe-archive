package app.southstar21.extension.instagram.settings;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Small animation helpers for the menu, all on plain views. */
final class Motion {
    /** Fast out, long settle: pages, folds and fades. */
    static final TimeInterpolator EASE = new PathInterpolator(0.2f, 0.9f, 0.3f, 1f);
    /** Eases in and settles at its size, never past it: things that pop in. */
    static final TimeInterpolator SPRING = new PathInterpolator(0.25f, 1f, 0.35f, 1f);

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

    /** Pops {@code view} in from nothing, or shrinks it away. */
    static void pop(View view, boolean show) {
        view.animate().cancel();
        if (show) {
            if (view.getVisibility() == View.VISIBLE && view.getAlpha() == 1f) return;
            view.setVisibility(View.VISIBLE);
            view.setScaleX(0f);
            view.setScaleY(0f);
            view.setAlpha(1f);
            view.animate().scaleX(1f).scaleY(1f).setDuration(300).setInterpolator(SPRING).start();
        } else {
            if (view.getVisibility() != View.VISIBLE) return;
            view.animate().scaleX(0f).scaleY(0f).alpha(0f).setDuration(180).setInterpolator(EASE)
                    .withEndAction(() -> view.setVisibility(View.GONE)).start();
        }
    }

    /** The stored values of some settings, to put them back after a reset. */
    static final class Snapshot {
        private final Map<String, Object> values = new HashMap<>();

        Snapshot(List<Setting> settings) {
            Map<String, ?> all = Settings.preferences().getAll();
            for (Setting setting : settings) values.put(setting.key, all.get(setting.key));
        }

        @SuppressWarnings("unchecked")
        void restore() {
            SharedPreferences.Editor editor = Settings.preferences().edit();
            for (Map.Entry<String, Object> entry : values.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();
                if (value == null) editor.remove(key);
                else if (value instanceof Boolean) editor.putBoolean(key, (Boolean) value);
                else if (value instanceof Integer) editor.putInt(key, (Integer) value);
                else if (value instanceof Long) editor.putLong(key, (Long) value);
                else if (value instanceof Float) editor.putFloat(key, (Float) value);
                else if (value instanceof String) editor.putString(key, (String) value);
                else if (value instanceof Set) editor.putStringSet(key, (Set<String>) value);
            }
            editor.apply();
        }
    }
}
