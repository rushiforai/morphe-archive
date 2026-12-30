package app.southstar21.extension.shared.settings;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsAnimation;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

/**
 * The menu's bottom sheet, for the settings menu and the studios alike: a rounded card
 * floating a little above the bottom edge. It slides up while what's behind dims,
 * follows a finger dragging it down, and closes when dragged far enough, on a tap outside or on
 * back. It's a window of its own, over whatever opened it.
 * <p>
 * The frame is drawn here, the same for every sheet: the card, its thin rim and its rounded
 * corners, and the grabber at its top in the kit's colors. {@link #card}, {@link #title},
 * {@link #note} and {@link #buttons} build a sheet's usual parts.
 */
public final class BottomSheet {
    /**
     * Live previews in the windows under a sheet, which can stop drawing while a sheet hides them
     * completely (Instagram's bar previews). Set once by the app; null when it has none.
     */
    public interface Stages {
        /** Stops what {@code card} covers completely; returns what to hand to {@link #uncover}. */
        Object cover(View card);

        void uncover(Object covered);
    }

    public static Stages stages;

    /** A view that takes vertical drags itself (a wheel picker), so a drag on it never moves the sheet. */
    public interface DragsVertically {
    }

    /** Fast at first, a soft landing, and never past where it rests. */
    private static final android.animation.TimeInterpolator LAND =
            new android.view.animation.PathInterpolator(0.25f, 1f, 0.35f, 1f);
    /** How far the card floats from the screen's sides and bottom. */
    private static final int INSET_DP = 8;
    private static final float RADIUS_DP = 32;

    private BottomSheet() {
    }

    /**
     * Shows {@code content} as a sheet. Its background is replaced by the sheet's card, and a
     * grabber (a 36 by 5 dp plain view at the top) takes the kit's color.
     *
     * @param typing    the content opens to type in: the keyboard comes up with the sheet if a
     *                  field has focus (from Android 11 the sheet rides up above it either way)
     * @param onDismiss runs once the sheet is gone, however it closed; null for nothing
     * @return closes the sheet with its slide down
     */
    public static Runnable present(Activity activity, View content, float dimAmount, boolean dark,
                                   boolean typing, Runnable onDismiss) {
        return present(activity, content, dimAmount, dark, typing, onDismiss, null);
    }

    /**
     * As above, and {@code onDestroyed} runs instead of {@code onDismiss} when the sheet went with
     * its activity (a theme or font change): it must not touch the activity or its views, only put
     * back what the sheet had changed live, e.g. a setting.
     */
    public static Runnable present(Activity activity, View content, float dimAmount, boolean dark,
                                   boolean typing, Runnable onDismiss, Runnable onDestroyed) {
        float density = activity.getResources().getDisplayMetrics().density;
        Fluid.Palette p = new Fluid.Palette(dark);
        boolean[] closing = {false};
        Runnable[] close = new Runnable[1];
        // While the sheet rests, the live bar previews it hides completely in the windows below
        // stop drawing (see {@link #stages}); they go on as it moves.
        Object[] covered = {null};
        Runnable[] cover = new Runnable[1];
        Runnable uncover = () -> {
            if (covered[0] == null) return;
            if (stages != null) stages.uncover(covered[0]);
            covered[0] = null;
        };
        Dialog sheet = new Dialog(activity, dark
                ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar) {
            @Override
            public void onBackPressed() {
                close[0].run();
            }
        };
        FrameLayout frame = new FrameLayout(activity);
        View dim = new View(activity);
        // A cool, slightly blue dim in light mode, as on the pages; black in dark.
        dim.setBackgroundColor(dark ? Color.BLACK : 0xFF0A0C18);
        dim.setAlpha(0f);
        frame.addView(dim, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        dress(activity, content, p);
        capHeight(activity, content);

        int inset = Dims.dp(density, INSET_DP);
        FrameLayout.LayoutParams liftLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        liftLp.leftMargin = liftLp.rightMargin = liftLp.bottomMargin = inset;
        // Holds the sheet and rides up with the keyboard, apart from the sheet's own slide and drag.
        // It also takes a drag down that starts on a row or a list, once the list can't scroll up
        // any more, so the sheet comes down from anywhere on it, not only from its empty parts.
        int slop = android.view.ViewConfiguration.get(activity).getScaledTouchSlop();
        float[] down = new float[2];
        // The sheet's own drag, started on a part of it that takes no touch of its own.
        boolean[] direct = {false};
        View.OnTouchListener[] drag = new View.OnTouchListener[1];
        FrameLayout lift = new FrameLayout(activity) {
            @Override
            public boolean onInterceptTouchEvent(MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        down[0] = e.getRawX();
                        down[1] = e.getRawY();
                        direct[0] = false;
                        return false;
                    case MotionEvent.ACTION_MOVE: {
                        if (direct[0] || drag[0] == null) return false;
                        float dx = e.getRawX() - down[0], dy = e.getRawY() - down[1];
                        if (dy <= slop || dy < Math.abs(dx) * 1.5f
                                || claimsVertical(content, down[0], down[1])) return false;
                        // From here the drag is the sheet's: what was pressed under it lets go.
                        MotionEvent start = MotionEvent.obtain(e);
                        start.setAction(MotionEvent.ACTION_DOWN);
                        drag[0].onTouch(content, start);
                        start.recycle();
                        return true;
                    }
                    default:
                        return false;
                }
            }
        };
        // The sheet slides and is dragged inside it: never cut it off at the holder's edges.
        lift.setClipChildren(false);
        frame.setClipChildren(false);
        lift.addView(content, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        frame.addView(lift, liftLp);
        // From Android 11 the keyboard's own animation moves the sheet, frame by frame, without
        // laying it out again; before, the sheet's margin makes room for the keyboard at once.
        boolean follow = Build.VERSION.SDK_INT >= 30;
        boolean[] keyboardMoving = {false};
        frame.setOnApplyWindowInsetsListener((v, insets) -> {
            int bar, left, right;
            if (follow) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                bar = bars.bottom;
                left = bars.left;
                right = bars.right;
            } else {
                bar = insets.getSystemWindowInsetBottom();
                left = insets.getSystemWindowInsetLeft();
                right = insets.getSystemWindowInsetRight();
            }
            if (liftLp.bottomMargin != inset + bar || liftLp.leftMargin != inset + left
                    || liftLp.rightMargin != inset + right) {
                liftLp.bottomMargin = inset + bar;
                liftLp.leftMargin = inset + left;
                liftLp.rightMargin = inset + right;
                lift.setLayoutParams(liftLp);
            }
            if (follow && !keyboardMoving[0]) lift.setTranslationY(-keyboardAbove(insets));
            return insets;
        });
        if (follow) {
            frame.setWindowInsetsAnimationCallback(new WindowInsetsAnimation.Callback(
                    WindowInsetsAnimation.Callback.DISPATCH_MODE_STOP) {
                @Override
                public void onPrepare(WindowInsetsAnimation animation) {
                    if ((animation.getTypeMask() & WindowInsets.Type.ime()) != 0) {
                        keyboardMoving[0] = true;
                        uncover.run();
                    }
                }

                @Override
                public WindowInsets onProgress(WindowInsets insets, List<WindowInsetsAnimation> running) {
                    lift.setTranslationY(-keyboardAbove(insets));
                    return insets;
                }

                @Override
                public void onEnd(WindowInsetsAnimation animation) {
                    if ((animation.getTypeMask() & WindowInsets.Type.ime()) == 0) return;
                    keyboardMoving[0] = false;
                    WindowInsets now = frame.getRootWindowInsets();
                    if (now != null) lift.setTranslationY(-keyboardAbove(now));
                    if (cover[0] != null) cover[0].run();
                }
            });
        }

        close[0] = () -> {
            if (closing[0]) return;
            closing[0] = true;
            uncover.run();
            // The keyboard goes down with the sheet, not after it.
            android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                    activity.getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(frame.getWindowToken(), 0);
            dim.animate().alpha(0f).setDuration(240).start();
            content.animate().translationY(away(content, lift, liftLp, density)).setDuration(Motion.STANDARD)
                    .setInterpolator(Motion.EASE).withEndAction(sheet::dismiss).start();
        };
        cover[0] = () -> {
            if (closing[0] || covered[0] != null || keyboardMoving[0] || !sheet.isShowing()
                    || content.getTranslationY() != 0f) return;
            covered[0] = stages == null ? null : stages.cover(content);
        };
        dim.setOnClickListener(v -> close[0].run());
        // TalkBack: the dimmed screen is a way to close the sheet.
        dim.setContentDescription(Tr.t("Close"));
        sheet.setOnDismissListener(d -> {
            uncover.run();
            // Not when it went with its activity (see dismissWithActivity): nothing ran then before.
            if (activity.isDestroyed()) {
                if (onDestroyed != null) onDestroyed.run();
            } else if (onDismiss != null) {
                onDismiss.run();
            }
        });

        // Dragging the sheet down: it follows the finger, the dim fades with it.
        float[] startY = new float[1];
        VelocityTracker[] tracker = new VelocityTracker[1];
        drag[0] = (v, event) -> {
            // On its way out it can't be caught again: a touch would stop the slide, whose end takes
            // the sheet off the screen, and it would stay there half way for good.
            if (closing[0]) {
                if (tracker[0] != null) {
                    tracker[0].recycle();
                    tracker[0] = null;
                }
                return true;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    direct[0] = v == content;
                    uncover.run();
                    content.animate().cancel();
                    startY[0] = event.getRawY() - content.getTranslationY();
                    tracker[0] = VelocityTracker.obtain();
                    tracker[0].addMovement(event);
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    if (tracker[0] != null) tracker[0].addMovement(event);
                    float dy = event.getRawY() - startY[0];
                    // Up, it only gives a little, and less the further it's pulled.
                    float y = dy > 0 ? dy : -Math.min(inset, -dy / 6f);
                    content.setTranslationY(y);
                    dim.setAlpha(dimAmount * Math.max(0f, 1f - Math.max(0f, y) / Math.max(1, content.getHeight())));
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    float velocity = 0f;
                    if (tracker[0] != null) {
                        tracker[0].addMovement(event);
                        tracker[0].computeCurrentVelocity(1000);
                        velocity = tracker[0].getYVelocity();
                        tracker[0].recycle();
                        tracker[0] = null;
                    }
                    float y = content.getTranslationY();
                    if (y > content.getHeight() * 0.3f || (y > 24 * density && velocity > 1200 * density / 3f)) {
                        close[0].run();
                    } else {
                        content.animate().translationY(0f).setDuration(Motion.LONG).setInterpolator(LAND)
                                .withEndAction(cover[0]).start();
                        dim.animate().alpha(dimAmount).setDuration(200).start();
                    }
                    return true;
                }
                default:
                    return true;
            }
        };
        content.setOnTouchListener(drag[0]);
        // Once it has taken a drag over from a row or a list, the rest of it comes here.
        lift.setOnTouchListener(drag[0]);

        Fluid.mirrorText(frame);
        sheet.setContentView(Dims.inMenuDirection(frame));
        Window window = sheet.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setWindowAnimations(0);
            window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
            // The sheet places itself by the insets, the keyboard's included.
            if (Build.VERSION.SDK_INT >= 30) window.setDecorFitsSystemWindows(false);
            // From Android 11 the sheet rides up with the keyboard by itself, for any field in it:
            // the window mustn't also pan to the field, or the sheet moves twice.
            int state = typing ? WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE : 0;
            if (follow) {
                window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING | state);
            } else if (typing) {
                window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE | state);
            }
        }
        content.setVisibility(View.INVISIBLE);
        dismissWithActivity(activity, sheet);
        sheet.show();
        content.post(() -> {
            content.setTranslationY(away(content, lift, liftLp, density));
            content.setVisibility(View.VISIBLE);
            content.animate().translationY(0f).setDuration(420).setInterpolator(LAND)
                    .withEndAction(cover[0]).start();
            dim.animate().alpha(dimAmount).setDuration(300).start();
        });
        return close[0];
    }

    /**
     * Dismisses {@code dialog}, a window over {@code activity}, when the activity is destroyed
     * (recreated when the system theme or the font size changes): left up, the system takes its
     * window away and logs it as leaked. Call it just before showing the dialog; it stops
     * watching once the dialog's window is gone. Its dismiss listener runs after the activity
     * is destroyed: check {@link Activity#isDestroyed} there before touching the activity.
     */
    public static void dismissWithActivity(Activity activity, Dialog dialog) {
        Application app = activity.getApplication();
        Window window = dialog.getWindow();
        if (app == null || window == null) return;
        Application.ActivityLifecycleCallbacks watch = new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityDestroyed(Activity destroyed) {
                if (destroyed != activity) return;
                app.unregisterActivityLifecycleCallbacks(this);
                try {
                    if (dialog.isShowing()) dialog.dismiss();
                } catch (Throwable ignored) {
                    // Already taken off the screen.
                }
            }

            @Override
            public void onActivityCreated(Activity a, android.os.Bundle state) {
            }

            @Override
            public void onActivityStarted(Activity a) {
            }

            @Override
            public void onActivityResumed(Activity a) {
            }

            @Override
            public void onActivityPaused(Activity a) {
            }

            @Override
            public void onActivityStopped(Activity a) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity a, android.os.Bundle state) {
            }
        };
        app.registerActivityLifecycleCallbacks(watch);
        window.getDecorView().addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                v.removeOnAttachStateChangeListener(this);
                app.unregisterActivityLifecycleCallbacks(watch);
            }
        });
    }

    /**
     * Whether something under the point wants the vertical drag itself: a list that can still
     * scroll up, a text field with more lines above, or a wheel picker.
     */
    private static boolean claimsVertical(View v, float rawX, float rawY) {
        if (v.getVisibility() != View.VISIBLE) return false;
        int[] at = new int[2];
        v.getLocationOnScreen(at);
        if (rawX < at[0] || rawY < at[1] || rawX >= at[0] + v.getWidth() || rawY >= at[1] + v.getHeight()) {
            return false;
        }
        if (v.canScrollVertically(-1) || v instanceof DragsVertically) return true;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = g.getChildCount() - 1; i >= 0; i--) {
                if (claimsVertical(g.getChildAt(i), rawX, rawY)) return true;
            }
        }
        return false;
    }

    /**
     * Keeps a tall sheet on the screen: what's in it scrolls once it is taller than most of the
     * screen (landscape, a foldable's cover screen, a big font), instead of running off its ends.
     * A sheet that fits is laid out as before.
     */
    private static void capHeight(Context context, View content) {
        if (!(content instanceof LinearLayout) || ((LinearLayout) content).getOrientation() != LinearLayout.VERTICAL) {
            return;
        }
        LinearLayout card = (LinearLayout) content;
        int count = card.getChildCount();
        if (count == 0) return;
        int max = Math.round(context.getResources().getDisplayMetrics().heightPixels * 0.86f)
                - card.getPaddingTop() - card.getPaddingBottom();
        LinearLayout inner = new LinearLayout(context);
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setGravity(card.getGravity());
        for (int i = 0; i < count; i++) {
            View child = card.getChildAt(0);
            ViewGroup.LayoutParams lp = child.getLayoutParams();
            card.removeViewAt(0);
            inner.addView(child, lp);
        }
        CappedScroll scroll = new CappedScroll(context, max);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setFillViewport(false);
        scroll.addView(inner, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        card.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    /** A scroller as tall as what it holds, up to {@code max}; it takes no touch while there's nothing to scroll. */
    private static final class CappedScroll extends android.widget.ScrollView {
        private final int max;

        CappedScroll(Context context, int max) {
            super(context);
            this.max = max;
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            int size = MeasureSpec.getSize(heightSpec);
            int cap = MeasureSpec.getMode(heightSpec) == MeasureSpec.UNSPECIFIED ? max : Math.min(size, max);
            super.onMeasure(widthSpec, MeasureSpec.makeMeasureSpec(cap, MeasureSpec.AT_MOST));
        }

        private boolean scrolls() {
            View child = getChildAt(0);
            return child != null && child.getHeight() > getHeight();
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent e) {
            return scrolls() && super.onInterceptTouchEvent(e);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            return scrolls() && super.onTouchEvent(e);
        }
    }

    /** Far enough down that the card, and the gap under it, are off the screen. */
    private static float away(View content, View lift, FrameLayout.LayoutParams liftLp, float density) {
        return content.getHeight() + liftLp.bottomMargin - lift.getTranslationY() + 24 * density;
    }

    /**
     * Puts the sheet's frame on {@code content}: the kit's card with its rim, rounded all round
     * (what's inside is cut to it), and the grabber, if it has one, in the kit's color.
     */
    private static void dress(Context context, View content, Fluid.Palette p) {
        content.setBackground(Fluid.card(context, p, RADIUS_DP));
        content.setClipToOutline(true);
        if (!(content instanceof ViewGroup) || ((ViewGroup) content).getChildCount() == 0) return;
        View first = ((ViewGroup) content).getChildAt(0);
        ViewGroup.LayoutParams lp = first.getLayoutParams();
        int w = Fluid.dp(context, 36), h = Fluid.dp(context, 5);
        if (first.getClass() == View.class && lp != null && Math.abs(lp.width - w) <= 1 && Math.abs(lp.height - h) <= 1) {
            first.setBackground(Fluid.pill(p.off));
        }
    }

    // region A sheet's parts

    /**
     * An empty sheet to fill: a vertical card with the grabber at its top. Add a {@link #title},
     * maybe a {@link #note}, what the sheet is for, then {@link #buttons}.
     */
    public static LinearLayout card(Context context, Fluid.Palette p) {
        LinearLayout sheet = new LinearLayout(context);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setPadding(0, Fluid.dp(context, 10), 0, Fluid.dp(context, 18));
        View grabber = new View(context);
        grabber.setBackground(Fluid.pill(p.off));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Fluid.dp(context, 36), Fluid.dp(context, 5));
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        sheet.addView(grabber, lp);
        return sheet;
    }

    /** The sheet's title: big, bold and centered under the grabber. */
    public static TextView title(Context context, Fluid.Palette p, CharSequence s) {
        TextView t = Fluid.text(context, s, 21, p.text, Fluid.BOLD);
        t.setGravity(Gravity.CENTER);
        t.setPadding(Fluid.dp(context, 20), Fluid.dp(context, 16), Fluid.dp(context, 20), 0);
        return t;
    }

    /** A short line under the title, small and grey. */
    public static TextView note(Context context, Fluid.Palette p, CharSequence s) {
        TextView t = Fluid.text(context, s, 13, p.sub, Typeface.DEFAULT);
        t.setGravity(Gravity.CENTER);
        t.setLineSpacing(0, 1.2f);
        t.setPadding(Fluid.dp(context, 30), Fluid.dp(context, 6), Fluid.dp(context, 30), 0);
        return t;
    }

    /**
     * A small card under the title: a grey note and, under it, a link in the accent colour. The
     * whole card is one tap target; {@code url} opens in the browser. Both lines are translated.
     */
    public static View linkCard(Context context, Fluid.Palette p, String text, String link, String url) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = Fluid.dp(context, 14);
        card.setPadding(pad, Fluid.dp(context, 12), pad, Fluid.dp(context, 12));
        card.setBackground(Fluid.card(context, p, Fluid.CARD_RADIUS));
        card.setForeground(Fluid.pressWash(context, p, false));
        card.setClipToOutline(true);
        TextView body = Fluid.text(context, Tr.t(text), 13, p.sub, Typeface.DEFAULT);
        body.setLineSpacing(0, 1.2f);
        card.addView(body);
        TextView more = Fluid.text(context, Tr.t(link), 14, p.accent, Typeface.DEFAULT_BOLD);
        more.setPadding(0, Fluid.dp(context, 6), 0, 0);
        card.addView(more);
        card.setOnClickListener(v -> {
            try {
                context.startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,
                        android.net.Uri.parse(url)).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK));
            } catch (RuntimeException ignored) {
                // No browser: nothing to open it in.
            }
        });
        LinearLayout box = new LinearLayout(context);
        box.setPadding(Fluid.dp(context, 16), Fluid.dp(context, 14), Fluid.dp(context, 16), 0);
        box.addView(card, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return box;
    }

    /**
     * The sheet's buttons side by side at its bottom, like Cancel and Done: pills of the same
     * size, made with {@link Fluid#button} or {@link #plain}, the main one last. When a label
     * doesn't fit in its half, they stack instead, full width, the main one on top.
     */
    public static ViewGroup buttons(Context context, View... buttons) {
        ButtonRow row = new ButtonRow(context);
        row.setPadding(Fluid.dp(context, 16), Fluid.dp(context, 16), Fluid.dp(context, 16), 0);
        for (View button : buttons) row.addView(button);
        return row;
    }

    /** Pills of the same size side by side, or stacked when a label wouldn't fit beside the others. */
    private static final class ButtonRow extends ViewGroup {
        private final int height, gap;
        private boolean stacked;

        ButtonRow(Context context) {
            super(context);
            height = Fluid.dp(context, 52);
            gap = Fluid.dp(context, 10);
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            int width = MeasureSpec.getSize(widthSpec);
            int inner = width - getPaddingLeft() - getPaddingRight();
            int count = getChildCount();
            int each = count > 0 ? (inner - gap * (count - 1)) / count : inner;
            stacked = false;
            for (int i = 0; i < count && count > 1; i++) {
                View child = getChildAt(i);
                if (!(child instanceof TextView)) continue;
                TextView label = (TextView) child;
                float needed = label.getPaint().measureText(String.valueOf(label.getText()))
                        + label.getPaddingLeft() + label.getPaddingRight();
                if (needed > each) stacked = true;
            }
            int childWidth = stacked ? inner : each;
            for (int i = 0; i < count; i++) {
                getChildAt(i).measure(MeasureSpec.makeMeasureSpec(Math.max(0, childWidth), MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
            }
            int rows = stacked ? count : Math.min(1, count);
            setMeasuredDimension(width, getPaddingTop() + getPaddingBottom() + rows * height + Math.max(0, rows - 1) * gap);
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int count = getChildCount();
            int x = getPaddingStart(), y = getPaddingTop();
            boolean rtl = Dims.isRtl(this);
            int width = r - l;
            for (int i = 0; i < count; i++) {
                // Stacked, the main button (the last) goes on top.
                View child = getChildAt(stacked ? count - 1 - i : i);
                // Laid out from the start, so right to left the first button is on the right.
                int from = rtl ? width - x - child.getMeasuredWidth() : x;
                child.layout(from, y, from + child.getMeasuredWidth(), y + child.getMeasuredHeight());
                if (stacked) y += child.getMeasuredHeight() + gap;
                else x += child.getMeasuredWidth() + gap;
            }
        }
    }

    /** A sheet's quiet button, like Cancel: a soft grey pill. */
    public static TextView plain(Context context, Fluid.Palette p, CharSequence label, Runnable action) {
        TextView b = Fluid.button(context, p, label, false, action);
        b.setBackground(Fluid.pill(p.dark ? SystemColors.TRACK_DARK : SystemColors.TRACK_LIGHT));
        return b;
    }

    // endregion

    /** How far the keyboard reaches above the navigation bar, which the sheet already clears. */
    @android.annotation.TargetApi(30)
    private static int keyboardAbove(WindowInsets insets) {
        int keyboard = insets.getInsets(WindowInsets.Type.ime()).bottom;
        int bar = insets.getInsets(WindowInsets.Type.systemBars()).bottom;
        return Math.max(0, keyboard - bar);
    }
}
