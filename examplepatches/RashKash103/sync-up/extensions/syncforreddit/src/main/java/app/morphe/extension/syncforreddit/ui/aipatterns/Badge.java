package app.morphe.extension.syncforreddit.ui.aipatterns;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.util.Map;

import app.morphe.extension.syncforreddit.ui.Ids;
import app.morphe.extension.syncforreddit.ui.ScreenMap;

/**
 * The pill in the corner of a picture: *Checking…* while a check someone asked for runs, then
 * *Likely AI Generated* or *No AI pattern found*.
 *
 * <p>It never simply pops up. It arrives as a circle holding its icon, springs to full size, and
 * then widens to the right to let its words in; changing what it says fades the words out,
 * reshapes the pill to the new width, and fades the new words in. A *No AI pattern found* goes
 * away by itself after a moment, since there is nothing to come back to.
 */
final class Badge {

    /** What the pill says when a pattern is found. */
    static final String FOUND = "Likely AI Generated";

    private static final long POP = 260, WIDEN = 320, SWAP = 120, LINGER = 2200, FADE = 260;
    private static final PathInterpolator EASE = new PathInterpolator(0.2f, 0f, 0f, 1f);

    private static final Map<View, Badge> badges = new ScreenMap<>();

    private final TextView pill;
    private final float density;
    private final Spinner spinner;
    private final Drawable info, sparkle;
    /** What turns while it works: the arc, or Expressive's morphing loading indicator. */
    private Drawable working;
    /** Expressive's wavy progress along the bottom, where that style is chosen. */
    private Drawable wave;
    /** The color of the words and icons. */
    private int inkColor = Color.WHITE;
    private Boolean expressive;
    private ValueAnimator running;
    /** The words and the first icon the pill is showing, or is on its way to showing. */
    private String latest;
    private Drawable target;
    private final Runnable leave = this::leave;

    private Badge(TextView pill) {
        this.pill = pill;
        Context context = pill.getContext();
        density = context.getResources().getDisplayMetrics().density;
        int side = Math.round(16 * density);
        spinner = new Spinner(density);
        spinner.setBounds(0, 0, side, side);
        info = icon(context, "outline_info_24", side);
        sparkle = icon(context, "sync_up_ai_sparkle", side);
        working = spinner;
        dress();
    }

    /**
     * Dresses the pill in the style chosen: a dark scrim with white words, or in Expressive its
     * tonal primary container, its shape-morphing loading indicator, and its wavy progress.
     * Only between uses, so a pill is never changed under the reader's eyes.
     */
    private void dress() {
        boolean wanted = app.morphe.extension.syncforreddit.ui.expressive.ExpressivePill.on();
        if (expressive != null && expressive == wanted) return;
        expressive = wanted;
        int side = Math.round(16 * density);
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(100 * density);
        if (wanted) {
            shape.setColor(app.morphe.extension.syncforreddit.ui.expressive.ExpressivePill
                    .container());
            inkColor = app.morphe.extension.syncforreddit.ui.expressive.ExpressivePill.ink();
            wave = app.morphe.extension.syncforreddit.ui.expressive.ExpressivePill
                    .wave(density);
            pill.setBackground(new android.graphics.drawable.LayerDrawable(
                    new Drawable[]{shape, wave}));
            working = app.morphe.extension.syncforreddit.ui.expressive.ExpressivePill.loader();
            working.setBounds(0, 0, side, side);
        } else {
            shape.setColor(0xB3000000);
            inkColor = Color.WHITE;
            // Material's plain linear progress, where Expressive draws its wavy one.
            wave = new Line(density, Color.WHITE, 0x4DFFFFFF);
            pill.setBackground(new android.graphics.drawable.LayerDrawable(
                    new Drawable[]{shape, wave}));
            working = spinner;
        }
        if (info != null) info.setTint(inkColor);
        if (sparkle != null) sparkle.setTint(inkColor);
        spinner.ink(inkColor);
    }

    /**
     * How far a long check has got, from 0 to 1, or below 0 where it is not that sort of check,
     * drawn as a line along the bottom of the pill: Expressive's wavy one, or a plain one.
     */
    void progress(float done) {
        if (wave == null) return;
        boolean shown = done >= 0;
        wave.setLevel(shown ? Math.max(1, Math.round(done * 10000)) : 0);
        int bottom = Math.round((shown ? 11 : 6) * density);
        if (pill.getPaddingBottom() != bottom) {
            pill.setPaddingRelative(pill.getPaddingStart(), pill.getPaddingTop(),
                    pill.getPaddingEnd(), bottom);
        }
    }

    /** One of the app's drawings, white and the size of the others, or null. */
    private static Drawable icon(Context context, String name, int side) {
        int id = Ids.drawable(name);
        Drawable icon = id == 0 ? null : context.getDrawable(id);
        if (icon == null) return null;
        icon = icon.mutate();
        icon.setBounds(0, 0, side, side);
        icon.setTint(Color.WHITE);
        return icon;
    }

    /** The picture's pill, made and put on its page the first time. */
    static Badge of(View picture) {
        Badge badge = badges.get(picture);
        ViewGroup page = pageOf(picture);
        if (page == null) return null;
        if (badge != null && badge.pill.getParent() == page) {
            if (badge.pill.getVisibility() != View.VISIBLE) badge.dress();
            return badge;
        }
        TextView pill = make(picture.getContext());
        if (page instanceof RelativeLayout) {
            RelativeLayout.LayoutParams at = new RelativeLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            at.addRule(RelativeLayout.ALIGN_PARENT_TOP);
            at.addRule(RelativeLayout.ALIGN_PARENT_START);
            page.addView(pill, at);
        } else {
            page.addView(pill, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.START));
        }
        badge = new Badge(pill);
        badges.put(picture, badge);
        follow(pill);
        return badge;
    }

    /** The picture's pill if it has one, without making one. */
    static Badge existing(View picture) {
        return badges.get(picture);
    }

    // ---------------------------------------------------------------------------------------
    // What it says

    void checking() {
        busy("Checking…");
    }

    /**
     * Working, saying `words` beside a spinner. Once it is up, only the words change, so a
     * count going up does not set the pill moving each time.
     */
    void busy(String words) {
        // Already showing, or on its way to showing, the spinner: only the words change, even
        // in the middle of an animation, which picks up the latest words where it ends.
        // Restarting the change for every new percentage made the words flash, and left the
        // pill at a width from part of the way through, too narrow for the wider numbers.
        if (pill.getVisibility() == View.VISIBLE && target == working) {
            latest = words;
            pill.setText(words);
            pill.setContentDescription(words);
            if (running == null || !running.isRunning()) {
                ViewGroup.LayoutParams params = pill.getLayoutParams();
                if (params.width != ViewGroup.LayoutParams.WRAP_CONTENT) {
                    params.width = ViewGroup.LayoutParams.WRAP_CONTENT;
                    pill.requestLayout();
                }
            }
            return;
        }
        show(words, working, null, null);
    }

    /** Says `words` for a moment and goes. */
    void says(String words) {
        show(words, null, null, null);
        pill.postDelayed(leave, LINGER);
    }

    /** The sparkle that has come to mean AI leads, and the i at the end says it can be tapped. */
    void found(View.OnClickListener tapped) {
        show(FOUND, sparkle != null ? sparkle : info, sparkle != null ? info : null, tapped);
        pill.post(() -> reachThroughTheToolbar(pill));
        pill.setContentDescription(FOUND + ". Tap for more.");
    }

    void nothing() {
        show("No AI pattern found", null, null, null);
        pill.postDelayed(leave, LINGER);
    }

    void failed() {
        show("Could not check this picture", null, null, null);
        pill.postDelayed(leave, LINGER);
    }

    /** Gone at once, for a new picture. */
    void hide() {
        stop();
        target = null;
        progress(-1);
        pill.removeCallbacks(leave);
        spinner.spin(false);
        pill.setVisibility(View.GONE);
    }

    // ---------------------------------------------------------------------------------------
    // How it moves

    private void show(String words, Drawable icon, Drawable end, View.OnClickListener tapped) {
        latest = words;
        target = icon;
        pill.removeCallbacks(leave);
        pill.setOnClickListener(tapped);
        pill.setClickable(tapped != null);
        pill.setContentDescription(words);
        spinner.spin(icon == spinner);
        if (pill.getVisibility() != View.VISIBLE || pill.getAlpha() < 0.05f) {
            arrive(words, icon, end);
        } else {
            change(words, icon, end);
        }
    }

    /** A circle holding the icon springs in, then widens to let the words in. */
    private void arrive(String words, Drawable icon, Drawable end) {
        stop();
        set(words, icon, end);
        int[] size = measure();
        int circle = size[1];
        // The icon at the end joins as the pill widens: in the circle it would sit on the first.
        if (icon != null) set(words, icon, null);
        width(icon == null ? size[0] : circle);
        ink(icon == null ? 1 : 0);
        pill.setVisibility(View.VISIBLE);
        pill.setPivotX(circle / 2f);
        pill.setPivotY(circle / 2f);
        pill.setScaleX(0.4f);
        pill.setScaleY(0.4f);
        pill.setAlpha(0);
        ValueAnimator pop = ValueAnimator.ofFloat(0, 1);
        pop.setDuration(POP);
        pop.setInterpolator(new OvershootInterpolator(2.2f));
        pop.addUpdateListener(a -> {
            float f = (float) a.getAnimatedValue();
            float scale = 0.4f + 0.6f * f;
            pill.setScaleX(scale);
            pill.setScaleY(scale);
            pill.setAlpha(Math.min(1, f * 1.6f));
        });
        pop.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                pill.setScaleX(1);
                pill.setScaleY(1);
                pill.setAlpha(1);
                if (running != animation || icon == null) return;
                set(latest, icon, end);
                ink(0);
                grow(circle, size[0], 0, 1);
            }
        });
        start(pop);
    }

    /** The words fade out, the pill takes its new width, and the new words fade in. */
    private void change(String words, Drawable icon, Drawable end) {
        stop();
        int from = pill.getWidth() > 0 ? pill.getWidth() : measure()[0];
        ValueAnimator out = ValueAnimator.ofFloat(1, 0);
        out.setDuration(SWAP);
        out.addUpdateListener(a -> ink((float) a.getAnimatedValue()));
        out.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (running != animation) return;
                set(latest, icon, end);
                ink(0);
                grow(from, measure()[0], 0, 1);
            }
        });
        start(out);
    }

    private void grow(int from, int to, float inkFrom, float inkTo) {
        ValueAnimator widen = ValueAnimator.ofFloat(0, 1);
        widen.setDuration(WIDEN);
        widen.setInterpolator(EASE);
        widen.addUpdateListener(a -> {
            float f = (float) a.getAnimatedValue();
            width(Math.round(from + (to - from) * f));
            // The words come in over the second half, once there is room for them.
            ink(inkFrom + (inkTo - inkFrom) * Math.max(0, (f - 0.35f) / 0.65f));
        });
        widen.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (running != animation) return;
                pill.getLayoutParams().width = ViewGroup.LayoutParams.WRAP_CONTENT;
                pill.requestLayout();
                ink(inkTo);
            }
        });
        start(widen);
    }

    private void leave() {
        stop();
        ValueAnimator away = ValueAnimator.ofFloat(1, 0);
        away.setDuration(FADE);
        away.addUpdateListener(a -> {
            float f = (float) a.getAnimatedValue();
            pill.setAlpha(f);
            pill.setTranslationX(margin() - (1 - f) * 8 * density);
        });
        away.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (running != animation) return;
                pill.setVisibility(View.GONE);
                pill.setAlpha(1);
                pill.setTranslationX(margin());
            }
        });
        start(away);
    }

    private void start(ValueAnimator animator) {
        running = animator;
        animator.start();
    }

    private void stop() {
        ValueAnimator was = running;
        running = null;
        if (was != null) was.cancel();
    }

    private void set(String words, Drawable icon, Drawable end) {
        pill.setText(words);
        pill.setCompoundDrawablesRelative(icon, null, end, null);
        // Past an icon at the end the pill closes in by as much as it opens before the first.
        int start = pill.getPaddingStart();
        pill.setPaddingRelative(start, pill.getPaddingTop(),
                end != null ? start + Math.round(2 * density) : Math.round(12 * density),
                pill.getPaddingBottom());
    }

    /** [width, height] the pill wants for what it now says. */
    private int[] measure() {
        int any = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
        ViewGroup.LayoutParams params = pill.getLayoutParams();
        int was = params.width;
        params.width = ViewGroup.LayoutParams.WRAP_CONTENT;
        pill.measure(any, any);
        params.width = was;
        return new int[]{pill.getMeasuredWidth(), pill.getMeasuredHeight()};
    }

    private void width(int width) {
        pill.getLayoutParams().width = width;
        pill.requestLayout();
    }

    /** The words' opacity, and the end icon's; the first icon stays as it is. */
    private void ink(float alpha) {
        int a = Math.round(255 * Math.max(0, Math.min(1, alpha)));
        pill.setTextColor((inkColor & 0x00FFFFFF) | (a << 24));
        // The icon at the end comes and goes with the words, so it never sits on the first
        // while the pill is still too narrow for both.
        Drawable end = pill.getCompoundDrawablesRelative()[2];
        if (end != null) end.setAlpha(a);
    }

    private float margin() {
        return 12 * density;
    }

    // ---------------------------------------------------------------------------------------
    // Making it and keeping it in place

    private static TextView make(Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        TextView pill = new TextView(context);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        pill.setTextColor(Color.WHITE);
        pill.setSingleLine(true);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        // The icon sits in the middle of the circle the pill starts as: the circle is as wide
        // as the pill is tall, about 30dp, and the icon is 16dp.
        pill.setPaddingRelative(Math.round(7 * density), Math.round(6 * density),
                Math.round(12 * density), Math.round(6 * density));
        pill.setCompoundDrawablePadding(Math.round(6 * density));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(0xB3000000);
        shape.setCornerRadius(100 * density);
        pill.setBackground(shape);
        pill.setFocusable(true);
        pill.setVisibility(View.GONE);
        return pill;
    }

    /** The page the picture is drawn on: Sync's `image_content`, or the view's parent. */
    static ViewGroup pageOf(View view) {
        int content = Ids.id("image_content");
        for (View at = view; at != null; ) {
            if (at.getId() == content && content != 0 && at instanceof ViewGroup) {
                return (ViewGroup) at;
            }
            Object parent = at.getParent();
            at = parent instanceof View ? (View) parent : null;
        }
        return view.getParent() instanceof ViewGroup ? (ViewGroup) view.getParent() : null;
    }

    /**
     * Keeps the pill in the top corner of the picture's page, just below the status bar. It
     * does not follow the album's toolbar down: that put it a toolbar's height lower in albums
     * than everywhere else, where the corner is what was wanted.
     */
    private static void follow(TextView pill) {
        float density = pill.getResources().getDisplayMetrics().density;
        int margin = Math.round(12 * density);
        int[] here = new int[2];
        ViewTreeObserver.OnPreDrawListener listener = () -> {
            View page = (View) pill.getParent();
            if (page == null || pill.getVisibility() != View.VISIBLE) return true;
            page.getLocationInWindow(here);
            android.view.WindowInsets insets = pill.getRootWindowInsets();
            int status = insets == null ? 0 : insets.getSystemWindowInsetTop();
            float top = Math.max(0, status - here[1]) + margin;
            if (pill.getTranslationX() == 0) pill.setTranslationX(margin);
            if (Math.abs(pill.getTranslationY() - top) > 0.5f) pill.setTranslationY(top);
            return true;
        };
        pill.getViewTreeObserver().addOnPreDrawListener(listener);
        pill.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {}

            @Override
            public void onViewDetachedFromWindow(View v) {
                v.getViewTreeObserver().removeOnPreDrawListener(listener);
            }
        });
    }

    /** Album toolbars that already hand on a touch meant for a pill beneath them. */
    private static final Map<View, Boolean> handedOn = new ScreenMap<>();

    /**
     * Has an album's toolbar hand a touch on a pill to the pill. The toolbar is clear and lies
     * across the top of every page, over the corner the pill sits in, and a toolbar keeps every
     * touch on it, so the pill could be seen there and not tapped. The toolbar's own buttons are
     * asked first and answer as they always have.
     */
    @android.annotation.SuppressLint("ClickableViewAccessibility")
    private static void reachThroughTheToolbar(View pill) {
        int id = Ids.id("toolbar");
        View toolbar = id == 0 ? null : pill.getRootView().findViewById(id);
        if (toolbar == null || handedOn.put(toolbar, Boolean.TRUE) != null) return;
        toolbar.setOnTouchListener(new View.OnTouchListener() {
            private View touched;

            @Override
            public boolean onTouch(View bar, android.view.MotionEvent event) {
                if (event.getActionMasked() == android.view.MotionEvent.ACTION_DOWN) {
                    touched = pillAt(bar, event);
                }
                View pill = touched;
                if (pill == null) return false;
                int[] from = new int[2];
                int[] to = new int[2];
                bar.getLocationInWindow(from);
                pill.getLocationInWindow(to);
                android.view.MotionEvent theirs = android.view.MotionEvent.obtain(event);
                theirs.offsetLocation(from[0] - to[0], from[1] - to[1]);
                pill.dispatchTouchEvent(theirs);
                theirs.recycle();
                int action = event.getActionMasked();
                if (action == android.view.MotionEvent.ACTION_UP
                        || action == android.view.MotionEvent.ACTION_CANCEL) {
                    touched = null;
                }
                return true;
            }
        });
    }

    /** The pill that can be tapped under this touch on the toolbar, on the page being shown. */
    private static View pillAt(View bar, android.view.MotionEvent event) {
        int[] at = new int[2];
        bar.getLocationInWindow(at);
        float x = at[0] + event.getX();
        float y = at[1] + event.getY();
        for (Badge badge : badges.values()) {
            View pill = badge.pill;
            if (!pill.isClickable() || !pill.isShown() || pill.getRootView() != bar.getRootView()) {
                continue;
            }
            pill.getLocationInWindow(at);
            if (x >= at[0] && x < at[0] + pill.getWidth()
                    && y >= at[1] && y < at[1] + pill.getHeight()) {
                return pill;
            }
        }
        return null;
    }

    /**
     * A plain progress line along the bottom of the pill, inset by its rounded ends: the part
     * done in the ink, then the rest as a fainter track a gap after it. Set the share done with
     * {@link Drawable#setLevel} from 0 to 10000; nothing is drawn at 0.
     */
    private static final class Line extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;
        private final int active, track;

        Line(float density, int active, int track) {
            this.density = density;
            this.active = active;
            this.track = track;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeWidth(2.5f * density);
        }

        @Override
        public void draw(Canvas canvas) {
            float done = getLevel() / 10000f;
            if (done <= 0) return;
            android.graphics.Rect bounds = getBounds();
            float inset = bounds.height() / 2f;
            float left = bounds.left + inset, right = bounds.right - inset;
            if (right <= left) return;
            float y = bounds.bottom - 8 * density;
            float end = left + (right - left) * Math.min(1, done);
            paint.setColor(active);
            canvas.drawLine(left, y, end, y, paint);
            float gap = 4 * density;
            if (end + gap < right) {
                paint.setColor(track);
                canvas.drawLine(end + gap, y, right, y, paint);
            }
        }

        @Override
        protected boolean onLevelChange(int level) {
            invalidateSelf();
            return true;
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** A white arc going round, the size of the icon it stands in for. */
    private static final class Spinner extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF oval = new RectF();
        private final ValueAnimator turning = ValueAnimator.ofFloat(0, 360);
        private float angle;

        Spinner(float density) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * density);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(Color.WHITE);
            turning.setDuration(900);
            turning.setRepeatCount(ValueAnimator.INFINITE);
            turning.setInterpolator(new LinearInterpolator());
            turning.addUpdateListener(a -> {
                angle = (float) a.getAnimatedValue();
                invalidateSelf();
            });
        }

        void ink(int color) {
            paint.setColor(color);
        }

        void spin(boolean on) {
            if (on && !turning.isStarted()) turning.start();
            if (!on && turning.isStarted()) turning.cancel();
        }

        @Override
        public void draw(Canvas canvas) {
            float inset = paint.getStrokeWidth();
            oval.set(getBounds());
            oval.inset(inset, inset);
            // The arc breathes as it turns, so it reads as working rather than as a still ring.
            float sweep = 90 + 150 * (float) Math.abs(Math.sin(Math.toRadians(angle)));
            canvas.drawArc(oval, angle * 2 - 90, sweep, false, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
