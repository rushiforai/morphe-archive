package app.hushmessenger.extension;

import android.annotation.TargetApi;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;

/**
 * #194 See-through tab bar. Messenger paints its floating tab bar's pill solid. With this on, the pill's fill, its
 * hairline and its shadow come back with part of their alpha, by the level picked under the switch, so the chats that
 * scroll under the pill show through it. The shadow goes down with the fill, since a full shadow would show as a dark
 * smudge through a see-through pill. The selected tab's highlight and the icons keep theirs. The pill's paint calls
 * color() with each of the three as it reads them back. Public, since the call comes from Messenger's own package.
 *
 * <p>Frosted also blurs what's behind the pill (#277), the way Translucent chat bars blur the messages behind a chat's
 * bars. The paint hands over the pill's view as it sets the shadow. The pill is a view group whose fill a child draws,
 * with no background of its own, so the blur goes in as that background, cut to the pill's rounded outline, and the
 * see-through fill lands on top of it.
 */
public final class SeeThroughTabBar {
    static final String KEY = "see_through_tab_bar";
    /** The level picked, one of [LEVELS]. Nothing saved means [STANDARD]. */
    static final String LEVEL = "see_through_tab_bar_level";
    /** The levels, the most solid first. */
    static final String[] LEVELS = {"frosted", "standard", "light", "clear"};
    /** How much of each color's own alpha a level keeps, in percent, by [LEVELS]. */
    static final int[] KEEPS = {85, 70, 50, 30};
    static final String STANDARD = "standard";
    static final String FROSTED = "frosted";
    /** What Frosted keeps over its blur: about the tint Translucent chat bars put over theirs. */
    static final int FROST_KEEP = 75;
    /** Whether this phone can blur without the CPU. Tests answer for themselves. */
    static BooleanSupplier blurs = () -> Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;

    /** The pills already listened to, so one view gets one set of listeners. */
    private static final Set<View> watched = Collections.newSetFromMap(new WeakHashMap<>());

    private SeeThroughTabBar() {}

    /** One of the pill's colors, as Messenger read it back to paint it. */
    public static int color(int color) {
        try {
            if (!Settings.enabled(KEY)) return color;
            return withAlpha(color, keeps(picked()));
        } catch (RuntimeException | LinkageError error) {
            Settings.hookFailed(KEY, "Can't make the tab bar see-through", error);
            return color;
        }
    }

    /**
     * The pill's view, as its paint sets the shadow. With Frosted picked on a phone that blurs, the chats behind it show
     * through blurred. Any other level, the switch off, Pause or safe mode takes a blur this put in back out.
     */
    public static void pill(View view) {
        try {
            if (view == null) return;
            Drawable now = view.getBackground();
            // The blur's render node needs Android 12; blurs says the same, but a test can swap blurs out.
            if (!frosts() || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                if (now instanceof Frost) view.setBackground(null);
                return;
            }
            if (now instanceof Frost) return;
            if (now != null) throw new IllegalStateException("the tab bar draws a background of its own");
            Frost frost = new Frost(view);
            view.setBackground(frost);
            watch(view);
            View behind = frost.behind();
            Log.i("HushMessenger", KEY + ": frosted over " + (behind == null ? "nothing yet" : behind.getClass().getName()));
        } catch (RuntimeException | LinkageError error) {
            Settings.hookFailed(KEY, "Can't blur behind the tab bar", error);
        }
    }

    /** Whether the pill gets the blur now: Frosted picked, the switch in use and a phone that blurs. */
    static boolean frosts() {
        return Settings.enabled(KEY) && FROSTED.equals(picked()) && blurs.getAsBoolean();
    }

    /** The color with [percent] of its own alpha, rounded, and its red, green and blue as they were. */
    static int withAlpha(int color, int percent) {
        int alpha = Math.round((color >>> 24) * percent / 100f);
        return (alpha << 24) | (color & 0x00FFFFFF);
    }

    /** The saved level, or [STANDARD] when nothing or something unknown is saved. */
    static String picked() {
        String saved = Settings.preferences == null ? null : Settings.preferences.getString(LEVEL, null);
        for (String level : LEVELS) if (level.equals(saved)) return level;
        return STANDARD;
    }

    /** A level's share of each color's alpha. Frosted lets a little more through where its blur is under it. */
    static int keeps(String level) {
        if (FROSTED.equals(level) && blurs.getAsBoolean()) return FROST_KEEP;
        for (int i = 0; i < LEVELS.length; i++) if (LEVELS[i].equals(level)) return KEEPS[i];
        return keeps(STANDARD);
    }

    /** The pill draws again whenever what's behind it scrolls or moves, so its blur keeps up with the chats. */
    private static void watch(View pill) {
        if (!watched.add(pill)) return;
        ViewTreeObserver.OnScrollChangedListener onScroll = () -> redraw(pill);
        ViewTreeObserver.OnGlobalLayoutListener onLayout = () -> redraw(pill);
        pill.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View attached) {
                attached.getViewTreeObserver().addOnScrollChangedListener(onScroll);
                attached.getViewTreeObserver().addOnGlobalLayoutListener(onLayout);
            }

            @Override public void onViewDetachedFromWindow(View detached) {
                detached.getViewTreeObserver().removeOnScrollChangedListener(onScroll);
                detached.getViewTreeObserver().removeOnGlobalLayoutListener(onLayout);
            }
        });
        if (pill.isAttachedToWindow()) {
            pill.getViewTreeObserver().addOnScrollChangedListener(onScroll);
            pill.getViewTreeObserver().addOnGlobalLayoutListener(onLayout);
        }
    }

    private static void redraw(View pill) {
        if (pill.getBackground() instanceof Frost) pill.invalidate();
    }

    /**
     * The view drawn under [pill] where it sits: walking out from the pill, the nearest view drawn before it that holds
     * the pill's middle and has views inside it, so the chats' page wins over a bare backdrop at any depth. A bare view
     * is used only when nothing with views inside is under the pill. Null when nothing is under it yet.
     */
    static View behindOf(View pill) {
        int[] at = new int[2];
        pill.getLocationOnScreen(at);
        int x = at[0] + pill.getWidth() / 2, y = at[1] + pill.getHeight() / 2;
        View child = pill;
        View plain = null;
        for (ViewParent parent = pill.getParent(); parent instanceof ViewGroup; child = (View) parent, parent = parent.getParent()) {
            ViewGroup group = (ViewGroup) parent;
            for (int i = group.indexOfChild(child) - 1; i >= 0; i--) {
                View below = group.getChildAt(i);
                if (below.getVisibility() != View.VISIBLE || !holds(below, x, y)) continue;
                if (below instanceof ViewGroup && ((ViewGroup) below).getChildCount() > 0) return below;
                // 591 sits its pill alone in the bar's own holder: a bare view behind the bar there blurred to solid gray (#296).
                if (plain == null) plain = below;
            }
        }
        return plain;
    }

    private static boolean holds(View view, int x, int y) {
        if (view.getWidth() <= 0 || view.getHeight() <= 0) return false;
        int[] at = new int[2];
        view.getLocationOnScreen(at);
        return x >= at[0] && x < at[0] + view.getWidth() && y >= at[1] && y < at[1] + view.getHeight();
    }

    /**
     * The pill's background with Frosted on: the view behind it, blurred, inside the pill's own rounded outline, so the
     * corners stay clear and the fill Messenger draws on top tints it. Another tab's page under the pill gets a blur of
     * its own.
     */
    @TargetApi(Build.VERSION_CODES.S)
    static final class Frost extends Drawable {
        private final WeakReference<View> pill;
        private WeakReference<View> behind = new WeakReference<>(null);
        private Drawable backdrop;
        private final Outline outline = new Outline();
        private final Rect box = new Rect();
        private final Path shape = new Path();

        Frost(View pill) {
            this.pill = new WeakReference<>(pill);
        }

        /** The view behind the pill, looked up on every draw, with a new blur when it's another view than last time. */
        View behind() {
            View view = pill.get();
            if (view == null) return null;
            View source = behindOf(view);
            if (source != null && source == behind.get() && backdrop != null) return source;
            if (source != behind.get()) {
                // On 591 the S22 showed an opaque bar after "frosted over nothing yet" (#296): say what it found later.
                Log.i("HushMessenger", KEY + ": now frosted over " + (source == null ? "nothing" : source.getClass().getName()
                    + " " + source.getWidth() + "x" + source.getHeight()));
            }
            behind = new WeakReference<>(source);
            backdrop = source == null ? null
                : new IosBars.Backdrop(source, view, view.getResources().getDisplayMetrics().density * IosBars.RADIUS_DP, null);
            return source;
        }

        @Override public void draw(Canvas canvas) {
            View view = pill.get();
            ViewOutlineProvider provider = view == null ? null : view.getOutlineProvider();
            if (provider == null || behind() == null || backdrop == null) return;
            try {
                outline.setEmpty();
                provider.getOutline(view, outline);
                if (!outline.getRect(box) || box.isEmpty()) return;
                float radius = Math.max(0f, outline.getRadius());
                shape.reset();
                shape.addRoundRect(box.left, box.top, box.right, box.bottom, radius, radius, Path.Direction.CW);
                int saved = canvas.save();
                try {
                    canvas.clipPath(shape);
                    backdrop.setBounds(getBounds());
                    backdrop.draw(canvas);
                } finally {
                    canvas.restoreToCount(saved);
                }
            } catch (RuntimeException error) {
                Settings.hookFailedPrivately(KEY, "Can't blur behind the tab bar", error);
            }
        }

        @Override public void setAlpha(int alpha) { }

        @Override public void setColorFilter(android.graphics.ColorFilter filter) { }

        @Override public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }
}
