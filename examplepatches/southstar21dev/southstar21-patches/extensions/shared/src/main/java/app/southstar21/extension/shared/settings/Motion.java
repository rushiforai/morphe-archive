package app.southstar21.extension.shared.settings;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.view.ViewTreeObserver;

import java.util.ArrayList;
import java.util.List;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;

/** Small animation helpers for the menu, all on plain views. */
public final class Motion {
    /** Fast out, long settle: pages, folds and fades. */
    public static final TimeInterpolator EASE = new PathInterpolator(0.2f, 0.9f, 0.3f, 1f);
    /** Eases in and settles at its size, never past it: things that pop in. */
    public static final TimeInterpolator SPRING = new PathInterpolator(0.25f, 1f, 0.35f, 1f);

    /** The settle for sheets and pages closing: a touch shorter than {@link #EASE}. */
    public static final TimeInterpolator CLOSE = new PathInterpolator(0.3f, 0.8f, 0.3f, 1f);

    /** Hides and quick fades. */
    public static final int FAST = 120;
    /** Fades in and out, small pops away. */
    public static final int SHORT = 180;
    /** Chips, tabs, small moves. */
    public static final int BASE = 220;
    /** The usual move or fade. */
    public static final int STANDARD = 260;
    /** Larger folds and sheets. */
    public static final int LONG = 320;
    /** Pages that come in with a settle. */
    public static final int SLOW = 360;

    private Motion() {
    }

    /** Unfolds {@code view} to its natural height, fading it in. */
    public static void expand(View view) {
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
        animator.setDuration(LONG);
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
    public static void collapse(View view) {
        collapse(view, 1.6f);
    }

    /**
     * Folds {@code view} away; {@code fade} is how much faster than the fold it fades: 1 keeps
     * what's inside readable as the fold clips it, higher clears it first.
     */
    public static void collapse(View view, float fade) {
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
            view.setAlpha(startAlpha * Math.max(0f, 1f - f * fade));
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
    public static void pop(View view, boolean show) {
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

    /** How far apart the rows of a page arrive. */
    public static final int CASCADE_STEP_MS = 30;
    /** How long each row takes to settle. */
    public static final int CASCADE_ROW_MS = 380;
    /** How far below its place a row starts, and how blurred, in dp. */
    private static final float CASCADE_RISE_DP = 14, CASCADE_BLUR_DP = 6;
    /** The blur clears in the first part of a row's settle, so few rows are blurred at once. */
    private static final float CASCADE_BLUR_PART = 0.55f;
    /** However many rows a tall screen shows, the last one starts this soon (the step shrinks). */
    private static final int CASCADE_MAX_SPREAD_MS = 420;

    /**
     * Lets a page's rows arrive one by one after the page itself: each rises {@value #CASCADE_RISE_DP}
     * dp out of a light blur, {@value #CASCADE_STEP_MS} ms after the one above it. A card's own
     * background fades in with its turn while the rows in it keep arriving one by one. Only what's on
     * screen takes part; the rest is simply there. Does nothing when animations are turned off.
     *
     * <p>Made to stay smooth on any phone: each row is drawn once into a layer while it moves, so a
     * frame only fades, moves (and blurs) pictures; the clock starts after the page's first, heavy
     * frame, so that frame never eats the start; the blur is left out on phones that would struggle
     * with it (before Android 12, low memory, few cores, battery saver), and on rows that hold
     * something with a shadow, which a layer would cut off.
     *
     * @param list    the page's column of blocks (title, cards, headings)
     * @param delayMs how long after the page's first frame the first row starts
     */
    public static void cascade(ViewGroup list, long delayMs) {
        if (Build.VERSION.SDK_INT >= 26 && !ValueAnimator.areAnimatorsEnabled()) return;
        // Hidden until the first frame is laid out, so the rows never show in place first.
        list.setAlpha(0f);
        list.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                if (list.getViewTreeObserver().isAlive()) list.getViewTreeObserver().removeOnPreDrawListener(this);
                list.setAlpha(1f);
                Cascade cascade = Cascade.prepare(list);
                // The clock starts on the frame after this one: this one builds the whole page.
                if (cascade != null) {
                    // Leaving the screen before or while it plays: the rows go straight to their places.
                    list.addOnAttachStateChangeListener(cascade);
                    list.postOnAnimation(() -> {
                        if (list.isAttachedToWindow()) cascade.start(delayMs);
                        else cascade.end();
                    });
                }
                return true;
            }
        });
    }

    /** Whether this phone gets the blur, worked out once. */
    private static Boolean richCascade;

    private static boolean richCascade(android.content.Context context) {
        if (richCascade != null) return richCascade;
        boolean rich = Build.VERSION.SDK_INT >= 31 && Runtime.getRuntime().availableProcessors() >= 6;
        try {
            android.app.ActivityManager am = (android.app.ActivityManager) context.getSystemService(
                    android.content.Context.ACTIVITY_SERVICE);
            if (am != null && (am.isLowRamDevice() || am.getMemoryClass() < 192)) rich = false;
        } catch (RuntimeException ignored) {
            rich = false;
        }
        richCascade = rich;
        return rich;
    }

    private static boolean powerSaving(android.content.Context context) {
        try {
            android.os.PowerManager pm = (android.os.PowerManager) context.getSystemService(
                    android.content.Context.POWER_SERVICE);
            return pm != null && pm.isPowerSaveMode();
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** Whether anything inside {@code view} casts a shadow (drawn past its bounds). */
    private static boolean castsShadow(View view) {
        if (view.getElevation() > 0f || view.getTranslationZ() > 0f) return true;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) if (castsShadow(group.getChildAt(i))) return true;
        }
        return false;
    }

    /** One page's arriving rows. */
    private static final class Cascade implements View.OnAttachStateChangeListener {
        final List<View> rows = new ArrayList<>();
        /** Per row: may it be drawn into a layer and blurred (nothing in it casts a shadow). */
        final List<Boolean> layered = new ArrayList<>();
        final List<View> cards = new ArrayList<>();
        final List<Integer> cardFirst = new ArrayList<>();
        float[] blurNow;
        boolean[] done;
        /** Each row's and card's own resting alpha (a setting that's off is dimmed), and the last one set. */
        float[] rowAlpha, rowSet, cardAlpha, cardSet;
        ValueAnimator clock;
        float rise, blur;
        long step;

        static Cascade prepare(ViewGroup list) {
            android.content.Context context = list.getContext();
            float density = list.getResources().getDisplayMetrics().density;
            View viewport = list.getParent() instanceof View ? (View) list.getParent() : list;
            int bottom = viewport.getHeight() > 0 ? viewport.getHeight() + viewport.getScrollY()
                    : list.getResources().getDisplayMetrics().heightPixels;
            Cascade c = new Cascade();
            for (int i = 0; i < list.getChildCount(); i++) {
                View block = list.getChildAt(i);
                if (block.getVisibility() != View.VISIBLE || block.getTop() >= bottom) continue;
                if (block instanceof android.widget.LinearLayout && block.getBackground() != null
                        && ((android.widget.LinearLayout) block).getOrientation() == android.widget.LinearLayout.VERTICAL
                        && ((ViewGroup) block).getChildCount() > 1) {
                    // A card: its rows arrive one by one inside it.
                    ViewGroup card = (ViewGroup) block;
                    int first = c.rows.size();
                    for (int j = 0; j < card.getChildCount(); j++) {
                        View row = card.getChildAt(j);
                        if (row.getVisibility() != View.VISIBLE || block.getTop() + row.getTop() >= bottom) continue;
                        if (row.getHeight() <= Math.round(2 * density)) continue; // a divider goes with its row
                        c.rows.add(row);
                    }
                    if (first == c.rows.size()) {
                        c.rows.add(card); // nothing left to stagger
                    } else {
                        c.cards.add(card);
                        c.cardFirst.add(first);
                    }
                } else {
                    c.rows.add(block);
                }
            }
            if (c.rows.isEmpty()) return null;
            boolean blurs = richCascade(context) && !powerSaving(context);
            for (View row : c.rows) c.layered.add(!castsShadow(row));
            c.rise = CASCADE_RISE_DP * density;
            c.blur = blurs ? CASCADE_BLUR_DP * density : 0f;
            c.blurNow = new float[c.rows.size()];
            c.done = new boolean[c.rows.size()];
            c.rowAlpha = new float[c.rows.size()];
            c.rowSet = new float[c.rows.size()];
            c.cardAlpha = new float[c.cards.size()];
            c.cardSet = new float[c.cards.size()];
            c.step = c.rows.size() <= 1 ? CASCADE_STEP_MS
                    : Math.min(CASCADE_STEP_MS, CASCADE_MAX_SPREAD_MS / (c.rows.size() - 1));
            for (int i = 0; i < c.rows.size(); i++) {
                View row = c.rows.get(i);
                c.rowAlpha[i] = row.getAlpha();
                row.setAlpha(0f);
                row.setTranslationY(c.rise);
            }
            for (int i = 0; i < c.cards.size(); i++) {
                c.cardAlpha[i] = c.cards.get(i).getAlpha();
                c.cards.get(i).setAlpha(0f);
            }
            return c;
        }

        void start(long delayMs) {
            long total = delayMs + (rows.size() - 1) * step + CASCADE_ROW_MS;
            clock = ValueAnimator.ofFloat(0f, 1f);
            clock.setDuration(total);
            clock.setInterpolator(null); // linear time: each row eases on its own
            boolean[] started = new boolean[rows.size()];
            clock.addUpdateListener(a -> {
                float now = a.getAnimatedFraction() * total;
                for (int i = 0; i < rows.size(); i++) {
                    if (done[i]) continue;
                    View row = rows.get(i);
                    float t = (now - delayMs - i * step) / CASCADE_ROW_MS;
                    if (t <= 0f) continue;
                    if (!started[i]) {
                        started[i] = true;
                        // Drawn once while it moves: each frame then only fades and moves a picture.
                        if (layered.get(i)) row.setLayerType(View.LAYER_TYPE_HARDWARE, null);
                    }
                    t = Math.min(1f, t);
                    float e = EASE.getInterpolation(t);
                    setRowAlpha(i, rowAlpha[i] * Math.min(1f, t * 2.2f));
                    row.setTranslationY(rise * (1f - e));
                    if (blur > 0f && layered.get(i)) {
                        float b = t >= CASCADE_BLUR_PART ? 0f : blur * (1f - EASE.getInterpolation(t / CASCADE_BLUR_PART));
                        setBlur(i, Math.round(b)); // whole pixels: a new blur only when it shows
                    }
                    if (t >= 1f) finish(i);
                }
                for (int c = 0; c < cards.size(); c++) {
                    float t = (now - delayMs - cardFirst.get(c) * step) / (CASCADE_ROW_MS * 0.5f);
                    setCardAlpha(c, cardAlpha[c] * Math.max(0f, Math.min(1f, t)));
                }
            });
            clock.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    end();
                }
            });
            clock.start();
        }

        /** Every row in its place at once. */
        void end() {
            for (int i = 0; i < rows.size(); i++) finish(i);
            for (int c = 0; c < cards.size(); c++) setCardAlpha(c, cardAlpha[c]);
        }

        @Override
        public void onViewAttachedToWindow(View v) {
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            v.removeOnAttachStateChangeListener(this);
            if (clock != null) clock.cancel();
            end();
        }

        private void finish(int i) {
            if (done[i]) return;
            done[i] = true;
            View row = rows.get(i);
            setRowAlpha(i, rowAlpha[i]);
            row.setTranslationY(0f);
            setBlur(i, 0);
            if (layered.get(i)) row.setLayerType(View.LAYER_TYPE_NONE, null);
        }

        /**
         * Sets a row's alpha unless something else changed it since the last frame (a setting turned
         * off while it arrives dims it): then that alpha is left alone.
         */
        private void setRowAlpha(int i, float alpha) {
            View row = rows.get(i);
            if (rowSet[i] < 0f) return; // not ours any more
            if (Math.abs(row.getAlpha() - rowSet[i]) > 0.001f) {
                rowSet[i] = -1f;
                return;
            }
            row.setAlpha(alpha);
            rowSet[i] = alpha;
        }

        private void setCardAlpha(int c, float alpha) {
            View card = cards.get(c);
            if (cardSet[c] < 0f) return; // not ours any more
            if (Math.abs(card.getAlpha() - cardSet[c]) > 0.001f) {
                cardSet[c] = -1f;
                return;
            }
            card.setAlpha(alpha);
            cardSet[c] = alpha;
        }

        private void setBlur(int i, int radius) {
            if (Build.VERSION.SDK_INT < 31 || blurNow[i] == radius) return;
            blurNow[i] = radius;
            rows.get(i).setRenderEffect(radius <= 0 ? null
                    : RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.DECAL));
        }
    }
}
