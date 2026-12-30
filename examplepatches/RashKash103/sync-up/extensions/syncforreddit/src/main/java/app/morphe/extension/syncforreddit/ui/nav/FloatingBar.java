package app.morphe.extension.syncforreddit.ui.nav;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.animation.StateListAnimator;
import android.animation.ValueAnimator;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;
import app.morphe.extension.syncforreddit.ui.Ids;
import app.morphe.extension.syncforreddit.ui.navigation.Frost;

/**
 * The bottom bar drawn as a rounded bar floating over the feed, and glass behind it and the
 * floating button.
 *
 * <p>The bar's own view is left the full width of the screen and the height it was, plus the gap
 * under the floating bar, so that Sync's behaviour hides it on a scroll exactly as before: it
 * moves the view down by its own height. What is seen is a rounded shell drawn inside it, behind
 * Material's row of buttons, which is moved in from the sides by margins. The view itself is
 * drawn with nothing behind it and stops taking taps, so a tap beside the floating bar reaches
 * the feed under it.
 *
 * <p>Sync paints the bar in {@code SyncBottomNavigationView.R}, which runs as the bar is built
 * and again whenever the theme or Sync's settings change, and this is called at its end. The
 * color it has just painted is read off the view before anything is taken away, so the floating
 * bar is always the color the bar would have been, chosen theme colors included.
 */
public final class FloatingBar {
    static final String FLOATING = "sync_up_bar_floating";
    static final String GLASS = "sync_up_bar_glass";
    static final String SHAPE = "sync_up_bar_shape";
    static final String BESIDE = "sync_up_bar_beside";
    /** How the button sits with the bar: beside it, or joined into it. Matches the patch. */
    static final String SITS = "sync_up_bar_button";
    static final String JOINED = "joined";
    /** The button in a row of its own above the bar's end, drawn as the bar is. */
    static final String ABOVE = "above";
    /** How tall the floating bar is drawn, as a share of Material's own. Matches the patch. */
    static final String SIZE = "sync_up_bar_size";
    /** How big the floating button is: the bar's height, or a size of its own. */
    static final String BUTTON_SIZE = "sync_up_bar_button_size";

    /** The corners of the rounded shape, where it is not a pill. */
    private static final float ROUNDED_DP = 22;

    /** Glass: none, see-through, or frosted where the phone can blur. Matches the patch. */
    static final String OFF = "off";
    static final String CLEAR = "clear";
    static final String FROSTED = "frosted";

    /** What every one of the settings begins with, which is what is listened for. */
    private static final String PREFIX = "sync_up_bar_";

    /** How far in from each side the floating bar sits. */
    private static final int SIDE_DP = 16;

    /** How far above the bottom of the screen, past the gesture handle's own room. */
    private static final int BELOW_DP = 10;

    /** How wide it may grow on a wide screen, where it is centered. */
    private static final int WIDEST_DP = 560;

    /** The floating button's size where it has not been laid out yet, and the gap beside it. */
    private static final int BUTTON_DP = 56;
    /** The gap between the bar and the button beside it, as Material spaces a toolbar's button. */
    private static final int GAP_DP = 8;
    /** How far the button is inset inside the end of the bar it is joined into. */
    private static final int JOIN_PAD_DP = 6;

    /** How long the floating bar takes to make room for the button or take it back. */
    private static final long ROOM_MS = 220;

    /** How high it floats, for its shadow. */
    private static final float LIFT_DP = 4f;

    /** How much of the bar's color is kept, see-through and over a blur. */
    private static final int SEE_THROUGH = 0xC8;
    private static final int OVER_A_BLUR = 0xA0;

    /** Sync's floating button, found among the bar's neighbours by the name its layout gives it. */
    private static final String THE_BUTTON = "PostsFab";

    /** What the surface of more actions over the floating button is tagged with. */
    private static final String MORE_ACTIONS = "sync-up-fab-actions";

    /** What is remembered about one bar. Only ever read and written on the drawing thread. */
    private static final class Its {
        /** The color Sync last painted the bar. */
        int color;
        /** The color the button beside this bar, and its actions, are filled with. */
        int fill;
        @Nullable
        View shell;
        @Nullable
        GradientDrawable shape;
        /** Whether the bar's own view is being blurred behind, in the ordinary style. */
        boolean blurred;
        boolean watched;
        boolean buttonFound;
        /** Whether the screen has been asked to lay itself out under the gesture handle. */
        boolean underTheHandle;
        /** How far in from the sides the floating bar was last put. */
        int side;
        /** How far the button is inset in the bar's end where the two are joined, or nothing. */
        int pad;
        /** How wide the surface of actions was when the bar last made room for it. */
        int actionsWidth;
        /** Material's own height for the row and its layout's, before the size chosen. */
        int naturalRow;
        /** Whether Material shows a label under each icon. */
        boolean labelled;
        int rowLayoutHeight = Integer.MIN_VALUE;
        /** The row's own gravity in the bar, before it was set to the bottom. */
        int rowGravity = Integer.MIN_VALUE;
        /**
         * How much of the button's room the floating bar is leaving, from nothing to all of it,
         * and how much it is on its way to. Unknown until the button is first seen.
         */
        float room = -1f;
        float roomWanted = -1f;
        @Nullable
        ValueAnimator making;
    }

    private static final Map<View, Its> bars = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** What each see-through button gave up of its height, to be given back. */
    private static final Map<View, Object[]> lifts = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** Whether each floating button seen is blurring behind it. */
    private static final Map<View, Boolean> buttons = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** Which settings are being listened to, since changing account changes the file. */
    @Nullable
    private static SharedPreferences listeningTo;

    private FloatingBar() {}

    /** Called as the bottom bar finishes painting itself. */
    public static void dress(View view) {
        try {
            if (!(view instanceof FrameLayout)) {
                return;
            }
            FrameLayout bar = (FrameLayout) view;
            Its its = bars.get(bar);
            if (its == null) {
                its = new Its();
                bars.put(bar, its);
            }
            Drawable painted = bar.getBackground();
            if (painted instanceof ColorDrawable) {
                its.color = ((ColorDrawable) painted).getColor();
            }
            listen();
            settle(bar, its);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "floating bar: could not dress the bar: " + ex);
        }
    }

    /**
     * The color the last bar on a screen was settled in, for a button on a screen with no bar of
     * its own. A button beside a bar takes that bar's own, from {@link #fills}: this is one value
     * for every bar, and a bar left over from a screen thrown away in dark mode once wrote its
     * dark color here and filled a light screen's button with it (issue #78).
     */
    private static int barColor;

    /** Each button beside a bar, against the fill that bar settled on. */
    private static final Map<View, Integer> fills = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** @return The fill for this button: its own bar's, or the last bar's where it has none. */
    private static int fillFor(View button) {
        Integer own = fills.get(button);
        return own != null ? own : barColor;
    }

    /** How tall the last floating bar's row was, which a button on a screen with no bar takes. */
    private static int rowHeightSeen;
    /** Material's own height for that row, before any size was chosen. */
    private static int naturalRowSeen;

    /**
     * The floating button's size: the bar's own height (less the inset where the button sits
     * inside the bar), or a share of Material's height for the bar where a size of its own is
     * chosen. Joined, it never outgrows the bar holding it, and it is never smaller than its
     * icon with a little room around it.
     */
    private static int buttonSize(int rowHeight, int pad, float density) {
        String chosen = SyncUpSettings.word(BUTTON_SIZE, "bar");
        int size;
        if ("bar".equals(chosen) || naturalRowSeen <= 0) {
            size = rowHeight - 2 * pad;
        } else {
            float share = "smaller".equals(chosen) ? 0.85f : "smallest".equals(chosen) ? 0.72f : 1f;
            size = Math.round(naturalRowSeen * share) - 2 * pad;
            if (pad > 0) size = Math.min(size, rowHeight - 2 * pad);
        }
        int icon = iconSeen > 0 ? iconSeen : Math.round(24 * density);
        return Math.max(size, icon + Math.round(2 * 8 * density));
    }

    /** Each button's own custom size before it was matched to the bar, to be given back. */
    private static final Map<View, Integer> sizes = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * Material's custom size for its floating button. Its setter was removed by the minifier as
     * unused, but the field is there, and its size method answers it wherever it is not nothing,
     * so writing it and asking for a layout is what the setter did.
     */
    @Nullable
    private static java.lang.reflect.Field customSize;
    private static boolean lookedForCustomSize;

    @Nullable
    private static java.lang.reflect.Field customSizeOf(View button) {
        if (lookedForCustomSize) return customSize;
        lookedForCustomSize = true;
        for (Class<?> type = button.getClass(); type != null; type = type.getSuperclass()) {
            if (!type.getName().equals(
                    "com.google.android.material.floatingactionbutton.FloatingActionButton")) {
                continue;
            }
            try {
                java.lang.reflect.Field field = type.getDeclaredField("v");
                if (field.getType() == int.class) {
                    field.setAccessible(true);
                    customSize = field;
                }
            } catch (Throwable ex) {
                Logger.printInfo(() -> "floating bar: no custom size on the button: " + ex);
            }
        }
        return customSize;
    }

    private static void sizeTheButton(View button, int size) {
        java.lang.reflect.Field field = customSizeOf(button);
        if (field == null || size <= 0) return;
        try {
            int now = field.getInt(button);
            if (!sizes.containsKey(button)) sizes.put(button, now);
            if (now != size) {
                field.setInt(button, size);
                button.requestLayout();
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "floating bar: could not size the button: " + ex);
        }
    }

    private static void giveBackTheSize(View button) {
        Integer had = sizes.remove(button);
        java.lang.reflect.Field field = customSize;
        if (had == null || field == null) return;
        try {
            field.setInt(button, had);
            button.requestLayout();
        } catch (Throwable ex) {
            Logger.printInfo(() -> "floating bar: could not give the button its size: " + ex);
        }
    }

    /**
     * Whether a button's actions are laid out along the floating bar, inside it: where the
     * button is joined into a bar it has been lined up with.
     */
    public static boolean holdsTheActions(View button) {
        try {
            return floating() && SyncUpSettings.flag(BESIDE, true) && (joined() || above())
                    && restingAt.containsKey(button);
        } catch (Throwable ex) {
            return false;
        }
    }

    /**
     * Whether a floating button's actions would be laid out along the bar, read from the
     * settings alone, for a settings screen that has no button to ask.
     */
    public static boolean actionsInARow() {
        try {
            return floating() && SyncUpSettings.flag(BESIDE, true) && (joined() || above());
        } catch (Throwable ex) {
            return false;
        }
    }

    private static boolean joined() {
        return JOINED.equals(SyncUpSettings.word(SITS, "beside"));
    }

    /** Whether the button sits in a row of its own above the bar. */
    private static boolean above() {
        return ABOVE.equals(SyncUpSettings.word(SITS, "beside"));
    }

    /**
     * How round a button or its row is: round at both ends, or where it sits above the bar and
     * the bar is rounded rather than a pill, the bar's own corners, so the two are one shape.
     */
    private static float cornerOf(View view) {
        float half = Math.min(view.getWidth(), view.getHeight()) / 2f;
        if (above() && "rounded".equals(SyncUpSettings.word(SHAPE, "pill"))) {
            return Math.min(half, ROUNDED_DP * density(view));
        }
        return half;
    }

    /** Sync's Autohide FAB: whether the button is meant to leave as the feed scrolls. */
    private static boolean autohides() {
        try {
            com.laurencedawson.reddit_sync.singleton.SettingsSingleton.Settings settings =
                    com.laurencedawson.reddit_sync.singleton.SettingsSingleton.x();
            return settings == null || settings.mainFabAutohide;
        } catch (Throwable ex) {
            return true;
        }
    }

    private static void keepShown(View button) {
        if (button.getVisibility() != View.VISIBLE) {
            button.setVisibility(View.VISIBLE);
        }
        if (button.getScaleX() != 1f || button.getScaleY() != 1f) {
            button.setScaleX(1f);
            button.setScaleY(1f);
        }
        // Material fades it as well as shrinking it. Where the surface of actions stands in for
        // the button, the button is kept clear on purpose, so it is left as it is.
        boolean coveredByActions = button.getParent() instanceof ViewGroup
                && ((ViewGroup) button.getParent()).findViewWithTag(MORE_ACTIONS) != null;
        if (!coveredByActions && button.getAlpha() != 1f) {
            button.setAlpha(1f);
        }
        iconAtFullSize(button);
    }

    /**
     * Material shrinks the button's icon as well as the button as it hides it, to 0.4 of its
     * size, by the matrix it draws the icon through. Keeping the button shown puts the button's
     * own size back but not the icon's, and Material then takes the button for shown and never
     * grows the icon again, so the plus was left a fraction of its size in a full-sized button.
     * The matrix is put back to the one Material draws a shown button's icon with: the icon
     * filling the space inside the button's padding.
     */
    private static void iconAtFullSize(View button) {
        if (!(button instanceof android.widget.ImageView)) return;
        android.widget.ImageView image = (android.widget.ImageView) button;
        Drawable icon = image.getDrawable();
        if (icon == null || image.getScaleType() != android.widget.ImageView.ScaleType.MATRIX) {
            return;
        }
        int wide = icon.getIntrinsicWidth();
        int high = icon.getIntrinsicHeight();
        int roomWide = image.getWidth() - image.getPaddingLeft() - image.getPaddingRight();
        int roomHigh = image.getHeight() - image.getPaddingTop() - image.getPaddingBottom();
        if (wide <= 0 || high <= 0 || roomWide <= 0 || roomHigh <= 0) return;
        // Material sizes the padding by halving, so the room can be a pixel or two over the
        // icon it was made for; that is the icon at its own size, as Material draws it.
        float scale = Math.abs(roomWide - wide) <= 2 && Math.abs(roomHigh - high) <= 2
                ? 1f : Math.min(roomWide / (float) wide, roomHigh / (float) high);
        android.graphics.Matrix now = image.getImageMatrix();
        float[] values = new float[9];
        now.getValues(values);
        if (Math.abs(values[android.graphics.Matrix.MSCALE_X] - scale) < 0.001f
                && Math.abs(values[android.graphics.Matrix.MSCALE_Y] - scale) < 0.001f
                && Math.abs(values[android.graphics.Matrix.MTRANS_X]) < 0.5f
                && Math.abs(values[android.graphics.Matrix.MTRANS_Y]) < 0.5f) {
            return;
        }
        android.graphics.Matrix full = new android.graphics.Matrix();
        full.setScale(scale, scale);
        image.setImageMatrix(full);
    }

    /** How big the floating bar draws its icons, once a bar's row has been laid out. */
    private static int iconSeen;

    /**
     * The icon size a floating button's actions should be drawn at to match the bar's icons,
     * or nothing where the button is not dressed as the bar's sibling.
     */
    public static int iconFor(View button) {
        try {
            return button != null && matched(button) ? iconSeen : 0;
        } catch (Throwable ex) {
            return 0;
        }
    }

    /** The first icon laid out in Material's row of buttons. */
    static int iconIn(View view, int depth) {
        if (view instanceof android.widget.ImageView && view.getWidth() > 0
                && view.getVisibility() == View.VISIBLE) {
            return view.getWidth();
        }
        if (view instanceof ViewGroup && depth > 0) {
            ViewGroup group = (ViewGroup) view;
            for (int at = 0; at < group.getChildCount(); at++) {
                int found = iconIn(group.getChildAt(at), depth - 1);
                if (found > 0) return found;
            }
        }
        return 0;
    }

    /** Whether a button is dressed as the bar's sibling: beside a bar, or alone but rounded. */
    private static boolean matched(View button) {
        return floating() && SyncUpSettings.flag(BESIDE, true)
                && (restingAt.containsKey(button) || Boolean.TRUE.equals(roundedAlone.get(button)));
    }

    /**
     * The color the button and its actions are drawn in: the bar's own, so the two read as one
     * material, or where they are joined a disc a little toward the icon's color, so the button
     * still stands out of the bar it sits in.
     */
    private static int matchedFill(View button) {
        // The Expressive style's own color for the button, which stands apart from the bar.
        int expressive = app.morphe.extension.syncforreddit.ui.expressive.Bars.fabFill();
        if (expressive != 0) return expressive;
        int bar = fillFor(button) | 0xFF000000;
        if (!joined()) return bar;
        int icon = Color.BLACK;
        if (button instanceof android.widget.ImageView) {
            ColorStateList tint = ((android.widget.ImageView) button).getImageTintList();
            if (tint != null) icon = tint.getDefaultColor();
        }
        float share = 0.12f;
        int r = Math.round(Color.red(bar) + (Color.red(icon) - Color.red(bar)) * share);
        int g = Math.round(Color.green(bar) + (Color.green(icon) - Color.green(bar)) * share);
        int b = Math.round(Color.blue(bar) + (Color.blue(icon) - Color.blue(bar)) * share);
        return Color.rgb(r, g, b);
    }

    /** What each matched button's icon tint was, to be given back. */
    private static final Map<View, ColorStateList> inks = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * The button's icon and its actions' icons in the bar's own icon color, as its fill is the
     * bar's: in Stock, Sync draws them in its accent, which beside a bar of white icons read as
     * another control. Glass already colors the button this way, before the bar is asked.
     */
    private static void inkLikeTheBar(View button) {
        if (!(button instanceof android.widget.ImageView)) return;
        int ink = app.morphe.extension.syncforreddit.ui.expressive.Bars.fabInk();
        try {
            if (ink == 0) ink = gb.i.D();
        } catch (Throwable ex) {
            return;
        }
        ColorStateList wanted = ColorStateList.valueOf(ink);
        android.widget.ImageView image = (android.widget.ImageView) button;
        ColorStateList now = image.getImageTintList();
        if (!inks.containsKey(button)) inks.put(button, now);
        if (now == null || now.getDefaultColor() != ink) {
            image.clearColorFilter();
            image.setImageTintList(wanted);
        }
        View actions = button.getParent() instanceof ViewGroup
                ? ((ViewGroup) button.getParent()).findViewWithTag(MORE_ACTIONS) : null;
        if (!(actions instanceof ViewGroup)) return;
        ViewGroup parts = (ViewGroup) actions;
        for (int at = 0; at < parts.getChildCount(); at++) {
            View part = parts.getChildAt(at);
            if (!(part instanceof android.widget.ImageView)) continue;
            ColorStateList has = ((android.widget.ImageView) part).getImageTintList();
            if (has == null || has.getDefaultColor() != ink) {
                ((android.widget.ImageView) part).setImageTintList(wanted);
            }
        }
    }

    /** What each matched button's tint and each surface's color were, to be given back. */
    private static final Map<View, ColorStateList> tints = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    private static final Map<View, Integer> surfaceColors = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    public static boolean floating() {
        return SyncUpSettings.flag(FLOATING, false);
    }

    private static String glass() {
        return SyncUpSettings.word(GLASS, OFF);
    }

    /**
     * How much of its color the floating button keeps, as this draws it: see-through where the
     * floating bar is and its glass asks for that, and solid otherwise.
     */
    public static int buttonAlpha() {
        return floating() ? kept() : 0xFF;
    }

    /** @return Whether what is chosen blurs, which it only can from Android 17 QPR2. */
    private static boolean blurs() {
        return FROSTED.equals(glass()) && Frost.can();
    }

    /** @return How much of a color to keep for the glass chosen. */
    private static int kept() {
        String glass = glass();
        int clear = glassStyleKeeps();
        if (FROSTED.equals(glass)) {
            if (!Frost.can()) return clear;
            // Over a blur, a step clearer than the same choice without one.
            return Math.max(0x30, clear - (SEE_THROUGH - OVER_A_BLUR));
        }
        return CLEAR.equals(glass) ? clear : 0xFF;
    }

    /**
     * How much of its color the see-through bar keeps: in the Glass style, what the Glass
     * opacity chosen for the mode the app is in says, so the bar and the button are as clear as
     * the panes around them, and otherwise the bar's own.
     */
    private static int glassStyleKeeps() {
        try {
            if (!app.morphe.extension.syncforreddit.ui.glass.GlassConfig.styled()) {
                return SEE_THROUGH;
            }
            // Wide steps: kept between 60% and 92%, the first version's, every choice read
            // much the same over a feed.
            if (t7.s.e()) {
                switch (SyncUpSettings.word("sync_up_look_dark_opacity", "dim")) {
                    case "dimmest": return 0x40;
                    case "balanced": return 0xB3;
                    case "bright": return 0xE6;
                    default: return 0x80;
                }
            }
            switch (SyncUpSettings.word("sync_up_look_opacity", "medium")) {
                case "light": return 0x40;
                case "strong": return 0xE6;
                default: return 0x99;
            }
        } catch (Throwable ex) {
            return SEE_THROUGH;
        }
    }

    private static int withKept(int color) {
        int alpha = Math.min(Color.alpha(color), kept());
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    /** Draws one bar as the settings say, whichever way it was drawn before. */
    private static void settle(FrameLayout bar, Its its) {
        ViewGroup row = rowOf(bar);
        if (row == null) {
            Logger.printInfo(() -> "floating bar: no row of buttons in " + bar);
            return;
        }
        int toolbar = floating() ? app.morphe.extension.syncforreddit.ui.expressive.Bars.toolbarFill() : 0;
        int color = withKept(toolbar != 0 ? toolbar : its.color);
        its.fill = toolbar != 0 ? toolbar : its.color;
        // A bar no longer in a window belongs to a screen that has gone, and its color may be
        // from before a change of dark mode. One still being built is not in a window yet either,
        // but it has no parent then, and nothing else has set the color.
        if (bar.isAttachedToWindow() || bar.getParent() == null || barColor == 0) {
            barColor = its.fill;
        }
        if (floating()) {
            if (its.blurred) {
                its.blurred = Frost.behind(bar, false);
            }
            GradientDrawable shape = its.shape;
            View shell = its.shell;
            if (shell == null || shape == null) {
                shape = new GradientDrawable();
                shell = new View(bar.getContext());
                shell.setBackground(shape);
                // A tap that lands on the floating bar between buttons stays on it, as it did on
                // the bar before; one beside it goes to the feed.
                shell.setClickable(true);
                shell.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                bar.addView(shell, 0, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 0));
                its.shell = shell;
                its.shape = shape;
            }
            shape.setColor(color);
            float lift = LIFT_DP * density(bar);
            shell.setElevation(lift);
            // Above the shell, or the shell is drawn over the buttons: a child with a height is
            // drawn after one without. The row has no outline, so it casts no shadow of its own.
            row.setTranslationZ(lift + 1);
            Frost.behind(shell, blurs());
            bar.setBackground(null);
            bar.setClickable(false);
            bar.setClipChildren(false);
            place(bar, row, its);
        } else {
            if (its.underTheHandle) {
                its.underTheHandle = false;
                underTheHandle(bar, false);
            }
            if (its.shell != null) {
                bar.removeView(its.shell);
                its.shell = null;
                its.shape = null;
            }
            row.setTranslationZ(0);
            row.setTranslationY(0);
            if (row.getOutlineProvider() instanceof Rounded) {
                row.setClipToOutline(false);
                row.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
            }
            margins(row, 0, 0, 0);
            row.setTranslationX(0);
            ViewGroup.LayoutParams rowParams = row.getLayoutParams();
            if (app.morphe.extension.syncforreddit.ui.expressive.Bars.rowHeight(row) > 0) {
                // The Expressive style's shorter bar, floating or not.
                sized(row, its);
            } else {
                if (rowParams != null && its.rowLayoutHeight != Integer.MIN_VALUE
                        && rowParams.height != its.rowLayoutHeight) {
                    rowParams.height = its.rowLayoutHeight;
                    row.setLayoutParams(rowParams);
                }
                giveBackTheGravity(row, its);
            }
            if (its.making != null) {
                its.making.cancel();
                its.making = null;
            }
            its.room = -1f;
            its.roomWanted = -1f;
            putTheButtonBack(bar);
            bar.setBackgroundColor(color);
            bar.setClickable(true);
            bar.setClipChildren(true);

            boolean blur = blurs();
            if (blur || its.blurred) {
                its.blurred = Frost.behind(bar, blur);
            }
        }
        watch(bar, row, its);
        dressTheButton(bar, its);
    }

    /** Moves the row in from the sides and up, and lays the shell exactly behind it. */
    private static void place(FrameLayout bar, ViewGroup row, Its its) {
        View shell = its.shell;
        GradientDrawable shape = its.shape;
        if (shell == null || shape == null) {
            return;
        }
        float density = density(bar);
        int width = bar.getWidth() > 0
                ? bar.getWidth() : bar.getResources().getDisplayMetrics().widthPixels;
        int side = Math.max(Math.round(SIDE_DP * density),
                (width - Math.round(WIDEST_DP * density)) / 2);
        int below = Math.round(BELOW_DP * density);
        View button = buttonBeside(bar);
        boolean joined = button != null && joined();
        int pad = joined ? Math.round(JOIN_PAD_DP * density) : 0;
        int end = side;
        // The shell is as tall as the button beside it, or as the button and the inset around it
        // where the two are joined, so the two read as one size rather than a pill next to a
        // larger circle. The row of icons is centered in it.
        int rowHeight = sized(row, its);
        int shellHeight = rowHeight;
        if (button != null) {
            // The button is made as tall as the row, or as the row less the inset where it sits
            // inside the bar, so the two are one height rather than a pill beside a smaller
            // circle.
            if (rowHeight > 0) {
                rowHeightSeen = rowHeight;
                if (its.naturalRow > 0) naturalRowSeen = its.naturalRow;
                int icon = iconIn(row, 4);
                if (icon > 0) iconSeen = icon;
                sizeTheButton(button, buttonSize(rowHeight, pad, density));
            }
            int buttonHeight = button.getHeight() > 0
                    ? button.getHeight() : Math.round(BUTTON_DP * density);
            // Joined, the bar holds the button, so it is at least as tall as the button and its
            // inset; beside it, the bar keeps its own height whatever size the button is.
            shellHeight = joined ? Math.max(rowHeight, buttonHeight + 2 * pad) : rowHeight;
        }
        if (button != null && !above()) {
            if (its.room < 0) {
                its.room = showing(button) ? 1f : 0f;
                its.roomWanted = its.room;
            }
            int across = button.getWidth() > 0 ? button.getWidth() : Math.round(BUTTON_DP * density);
            // Where the button carries more actions laid out in a row, the row is what needs
            // the room.
            if (bar.getParent() instanceof ViewGroup) {
                View actions = ((ViewGroup) bar.getParent()).findViewWithTag(MORE_ACTIONS);
                // A column over the button needs no more room than the button: the Expressive
                // style's menu, opened, is as wide as its longest name, and made the bar shrink.
                boolean alongTheBar = actions instanceof android.widget.LinearLayout
                        && ((android.widget.LinearLayout) actions).getOrientation()
                                == android.widget.LinearLayout.HORIZONTAL;
                if (alongTheBar && actions.getWidth() > across) {
                    across = actions.getWidth();
                }
            }
            float beyond = joined ? across + 2 * pad : across + GAP_DP * density;
            end = side + Math.round(beyond * its.room);
        }
        its.side = side;
        its.pad = pad;
        // Material centers the row, and caps how wide each button may be, so the row is often
        // narrower than the room it is given. So both sides are given the same margin, which
        // keeps the row centered in a band as wide as the floating bar, and the band is moved
        // across to where the floating bar goes, row and shell together.
        int each = (side + end) / 2;
        float across = (side - end) / 2f;
        int rowBelow = below + Math.max(0, (shellHeight - rowHeight) / 2);
        margins(row, each, each, rowBelow);
        row.setTranslationX(across);
        // Joined, the shell runs the whole width and holds the button at its end; beside, it
        // runs only as far as the row's band.
        int shellLeft = joined ? side : each;
        int shellRight = joined ? side : each;
        float shellAcross = joined ? 0f : across;
        shell.setTranslationX(shellAcross);

        int height = shellHeight;
        if (rowHeight <= 0) {
            return;
        }
        // The pill is lifted above the gesture handle and can reach past the top of the bar,
        // where nothing of it is drawn, which flattened the top of each round end. It is moved
        // down by as much, as a translation so the layout it is measured from never changes.
        float overhang = Math.max(0, -Math.min(shell.getTop(), row.getTop()));
        if (shell.getTranslationY() != overhang) {
            shell.setTranslationY(overhang);
        }
        if (row.getTranslationY() != overhang) {
            row.setTranslationY(overhang);
        }
        boolean rounded = "rounded".equals(SyncUpSettings.word(SHAPE, "pill"));
        float radius = rounded ? Math.min(height / 2f, ROUNDED_DP * density) : height / 2f;
        shape.setCornerRadius(radius);
        float rowRadius = rounded ? Math.min(rowHeight / 2f, ROUNDED_DP * density)
                : rowHeight / 2f;
        // The row of buttons has a faint square background of its own, which showed as square
        // corners over the pill wherever there was something dark behind it.
        if (!(row.getOutlineProvider() instanceof Rounded)
                || ((Rounded) row.getOutlineProvider()).radius != rowRadius) {
            row.setOutlineProvider(new Rounded(rowRadius));
            row.setClipToOutline(true);
        }
        FrameLayout.LayoutParams wanted = (FrameLayout.LayoutParams) shell.getLayoutParams();
        ViewGroup.LayoutParams rows = row.getLayoutParams();
        int gravity = rows instanceof FrameLayout.LayoutParams
                ? ((FrameLayout.LayoutParams) rows).gravity : wanted.gravity;
        if (wanted.height != height || wanted.leftMargin != shellLeft
                || wanted.rightMargin != shellRight
                || wanted.bottomMargin != below || wanted.gravity != gravity) {
            wanted.height = height;
            wanted.leftMargin = shellLeft;
            wanted.rightMargin = shellRight;
            wanted.bottomMargin = below;
            wanted.gravity = gravity;
            shell.setLayoutParams(wanted);
        }
    }

    /**
     * Makes Material's row of buttons the height the size chosen asks for, a share of the height
     * Material gives it, with its icons kept as they are; the shell and the button beside it
     * follow the row. Material's own height is the one first laid out, and is given back.
     */
    private static int sized(ViewGroup row, Its its) {
        ViewGroup.LayoutParams params = row.getLayoutParams();
        if (params == null) return row.getHeight();
        if (its.rowLayoutHeight == Integer.MIN_VALUE) {
            its.rowLayoutHeight = params.height;
        }
        float share;
        switch (SyncUpSettings.word(SIZE, "regular")) {
            case "smaller": share = 0.85f; break;
            case "smallest": share = 0.72f; break;
            default: share = 1f;
        }
        if (params.height == its.rowLayoutHeight && row.getHeight() > 0) {
            its.naturalRow = row.getHeight();
            its.labelled = labelled(row);
        }
        // The Expressive style's bar is 64dp, labels and all: it centers each item's pill and
        // label in that itself, so a label never lands on its icon.
        int expressive = app.morphe.extension.syncforreddit.ui.expressive.Bars.rowHeight(row);
        if (expressive > 0) {
            if (params instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams framed = (FrameLayout.LayoutParams) params;
                if (its.rowGravity == Integer.MIN_VALUE) its.rowGravity = framed.gravity;
                int across = its.rowGravity == -1 ? Gravity.CENTER_HORIZONTAL
                        : its.rowGravity & Gravity.HORIZONTAL_GRAVITY_MASK;
                framed.gravity = across | Gravity.BOTTOM;
            }
            if (params.height != expressive) {
                params.height = expressive;
                row.setLayoutParams(params);
            }
            return expressive;
        }
        if (share >= 1f || its.naturalRow <= 0) {
            if (params.height != its.rowLayoutHeight) {
                params.height = its.rowLayoutHeight;
                row.setLayoutParams(params);
            }
            giveBackTheGravity(row, its);
            return row.getHeight();
        }
        // Never shorter than an icon and any label shown under it, with a little room around
        // them: with labels shown, a smaller bar put them over the icons.
        // Material keeps a fixed space above each icon and below each label, so a shorter row
        // with labels shown pushed every label up over its icon, however little it was shortened.
        // With labels the row keeps its own height; without them it is never shorter than an
        // icon with a little room around it.
        float density = density(row);
        int icon = iconIn(row, 4);
        int least = its.labelled ? its.naturalRow
                : (icon > 0 ? icon : Math.round(24 * density)) + Math.round(2 * 8 * density);
        int wanted = Math.max(least, Math.round(its.naturalRow * share));
        // Shortened from its top: the row sits at the top of the bar's frame, so a shorter row,
        // and the shell that follows its gravity, rose away from the bottom of the screen.
        if (params instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams framed = (FrameLayout.LayoutParams) params;
            if (its.rowGravity == Integer.MIN_VALUE) its.rowGravity = framed.gravity;
            int across = its.rowGravity == -1 ? Gravity.CENTER_HORIZONTAL
                    : its.rowGravity & Gravity.HORIZONTAL_GRAVITY_MASK;
            int bottom = across | Gravity.BOTTOM;
            if (framed.gravity != bottom) {
                framed.gravity = bottom;
                framed.height = wanted;
                row.setLayoutParams(framed);
            }
        }
        if (params.height != wanted) {
            params.height = wanted;
            row.setLayoutParams(params);
        }
        return wanted;
    }

    private static void giveBackTheGravity(ViewGroup row, Its its) {
        if (its.rowGravity == Integer.MIN_VALUE
                || !(row.getLayoutParams() instanceof FrameLayout.LayoutParams)) {
            return;
        }
        FrameLayout.LayoutParams framed = (FrameLayout.LayoutParams) row.getLayoutParams();
        if (framed.gravity != its.rowGravity) {
            framed.gravity = its.rowGravity;
            row.setLayoutParams(framed);
        }
        its.rowGravity = Integer.MIN_VALUE;
    }

    /** Whether Material shows a label under the icons in its row. */
    private static boolean labelled(ViewGroup row) {
        return lowestLabel(row, 6) > 0;
    }

    /** The foot, in the window, of the lowest label shown inside a view. */
    private static int lowestLabel(View view, int depth) {
        if (view instanceof android.widget.TextView) {
            android.widget.TextView label = (android.widget.TextView) view;
            boolean shown = label.getVisibility() == View.VISIBLE && label.getAlpha() > 0f
                    && label.getText() != null && label.getText().length() > 0;
            if (!shown) return 0;
            int[] at = new int[2];
            label.getLocationInWindow(at);
            return at[1] + label.getHeight();
        }
        int lowest = 0;
        if (view instanceof ViewGroup && depth > 0) {
            ViewGroup group = (ViewGroup) view;
            for (int at = 0; at < group.getChildCount(); at++) {
                lowest = Math.max(lowest, lowestLabel(group.getChildAt(at), depth - 1));
            }
        }
        return lowest;
    }

    private static void margins(View row, int side, int end, int below) {
        ViewGroup.LayoutParams params = row.getLayoutParams();
        if (!(params instanceof ViewGroup.MarginLayoutParams)) {
            return;
        }
        ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
        if (margins.leftMargin != side || margins.rightMargin != end
                || margins.bottomMargin != below) {
            margins.leftMargin = side;
            margins.rightMargin = end;
            margins.bottomMargin = below;
            row.setLayoutParams(margins);
        }
    }

    /**
     * Follows the bar being laid out again — turned, unfolded, or its buttons given labels — so
     * the shell keeps the row's size. Posted, since a layout cannot be asked for in the middle
     * of one.
     */
    private static void watch(FrameLayout bar, ViewGroup row, Its its) {
        if (its.watched) {
            return;
        }
        its.watched = true;
        View.OnLayoutChangeListener again = (v, l, t, r, b, ol, ot, or, ob) -> {
            if (r - l == or - ol && b - t == ob - ot) {
                return;
            }
            bar.post(() -> {
                ViewGroup now = rowOf(bar);
                if (now != null && its.shell != null) {
                    place(bar, now, its);
                }
            });
        };
        bar.addOnLayoutChangeListener(again);
        row.addOnLayoutChangeListener(again);
        // Sync colors the navigation bar again from several places as a screen settles, so it is
        // kept to on every frame while the bar floats. Both checks are a field read.
        bar.getViewTreeObserver().addOnPreDrawListener(new LastEveryFrame(bar, () -> {
            // Only while the bar is there to be seen: Sync builds it in tablet mode as well and
            // takes it away, and where the reader has turned the bottom bar off, and a screen
            // with the rail down its side has nothing to float.
            boolean seen = its.shell != null && bar.getVisibility() == View.VISIBLE;
            if (seen != its.underTheHandle) {
                its.underTheHandle = seen;
                underTheHandle(bar, seen);
            } else if (seen) {
                underTheHandle(bar, true);
            }
            if (seen) {
                lineUpTheButton(bar, its);
            }
            // Sync paints the bar in its constructor, before it has been put beside the button,
            // so the button is looked for again until it has been found.
            if (!its.buttonFound) {
                dressTheButton(bar, its);
            }
        }));
    }

    /**
     * A pre-draw listener that puts itself back at the end of the list each time it runs, so
     * that next frame it is asked after everything else.
     *
     * <p>The button is lined up with the bar by its translation, and Sync sets that translation
     * too, during the same pre-draw pass. On a refresh it was measured doing so after ours had
     * run, putting the button back where Sync keeps it, about the bar's height higher; which of
     * the two came last changed from frame to frame, so the button flickered between the two
     * places. Asked last, ours has the final word on every frame.
     */
    private static final class LastEveryFrame implements ViewTreeObserver.OnPreDrawListener {
        private final View view;
        private final Runnable each;

        LastEveryFrame(View view, Runnable each) {
            this.view = view;
            this.each = each;
        }

        @Override
        public boolean onPreDraw() {
            each.run();
            ViewTreeObserver observer = view.getViewTreeObserver();
            if (observer.isAlive()) {
                observer.removeOnPreDrawListener(this);
                observer.addOnPreDrawListener(this);
            }
            return true;
        }
    }

    /** What the screen asks of the system to lay itself out under the gesture handle. */
    private static final int UNDER_THE_HANDLE =
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE;

    /** The color each window's navigation bar had before it was made clear. */
    private static final Map<Window, Integer> handles = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * Lets the feed run on down behind the gesture handle while the bar floats, as it does beside
     * the bar, rather than stopping at a band of the bar's color the system draws under the
     * handle. Sync does not lay its screens out there, so the screen is asked to, and the band is
     * made clear; Material's bar keeps itself above the handle by itself.
     */
    @SuppressWarnings("deprecation")
    private static void underTheHandle(View bar, boolean under) {
        Activity activity = activityOf(bar);
        if (activity == null) {
            return;
        }
        Window window = activity.getWindow();
        View decor = window.getDecorView();
        int asked = decor.getSystemUiVisibility();
        int wanted = under ? asked | UNDER_THE_HANDLE
                : asked & ~View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
        if (wanted != asked) {
            decor.setSystemUiVisibility(wanted);
        }
        if (under) {
            int band = window.getNavigationBarColor();
            if (band != Color.TRANSPARENT) {
                handles.put(window, band);
                window.setNavigationBarColor(Color.TRANSPARENT);
            }
            if (Build.VERSION.SDK_INT >= 29 && window.isNavigationBarContrastEnforced()) {
                window.setNavigationBarContrastEnforced(false);
            }
        } else {
            Integer band = handles.remove(window);
            if (band != null) {
                window.setNavigationBarColor(band);
            }
        }
    }

    @Nullable
    private static Activity activityOf(View view) {
        Context context = view.getContext();
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) {
                return (Activity) context;
            }
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    /**
     * Gives Sync's floating button the same glass, if it is beside this bar. Kept to on every
     * frame, since the button is given its color again by things that do not dress the bar.
     */
    private static void dressTheButton(FrameLayout bar, Its its) {
        if (!(bar.getParent() instanceof ViewGroup)) {
            return;
        }
        ViewGroup around = (ViewGroup) bar.getParent();
        for (int at = 0; at < around.getChildCount(); at++) {
            View child = around.getChildAt(at);
            if (child != null && Ids.className(child).equals(THE_BUTTON)) {
                its.buttonFound = true;
                fills.put(child, its.fill);
                // Its own record: a button glazed first by something else, such as alone(),
                // would otherwise never be watched, and a surface of actions rebuilt after the
                // first frame kept Sync's square corners and its opaque color.
                boolean first = watchedByTheBar.put(child, Boolean.TRUE) == null;
                glaze(child);
                if (first) {
                    child.getViewTreeObserver().addOnPreDrawListener(
                            new ViewTreeObserver.OnPreDrawListener() {
                                @Override
                                public boolean onPreDraw() {
                                    if (!child.isAttachedToWindow()) {
                                        child.getViewTreeObserver().removeOnPreDrawListener(this);
                                        return true;
                                    }
                                    glaze(child);
                                    return true;
                                }
                            });
                }
            }
        }
    }

    /** The buttons the bar keeps glazed on every frame. */
    private static final Map<View, Boolean> watchedByTheBar = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** Gives the surface of more actions over the button the same glass, and round ends. */
    private static void glazeTheActions(View button) {
        if (!(button.getParent() instanceof ViewGroup)) return;
        View actions = ((ViewGroup) button.getParent()).findViewWithTag(MORE_ACTIONS);
        if (actions == null) return;
        // The Expressive style's menu is a column of pills of its own, on nothing: rounding or
        // clipping the column cut the pills.
        if (actions.getBackground() == null
                && app.morphe.extension.syncforreddit.ui.expressive.FabMenu.on()) {
            if (actions.getClipToOutline()) actions.setClipToOutline(false);
            if (actions.getOutlineProvider() != null) actions.setOutlineProvider(null);
            return;
        }
        Drawable behind = actions.getBackground();
        int want = kept();
        if (behind != null && matched(button) && fillFor(button) != 0) {
            int fill = matchedFill(button);
            Integer set = surfaceColors.get(actions);
            if (set == null || set != fill) {
                // The surface is usually a copy of the button's own Material shape, carrying the
                // tint Sync gave the button when it was copied: in Stock, Sync's button color,
                // which left the actions a different color from the bar and the button beside it.
                if (behind instanceof GradientDrawable) {
                    ((GradientDrawable) behind).setColor(fill);
                } else {
                    behind.setTintList(ColorStateList.valueOf(fill));
                }
                surfaceColors.put(actions, fill);
            }
        }
        if (behind != null && behind.getAlpha() != want) {
            behind.setAlpha(want);
        }
        // As the button: the bar's height beside it, and above the bar with no shadow where
        // the two are joined, since the stack rises out of the bar's end.
        float over = !matched(button) ? (want < 0xFF ? 0f : actions.getElevation())
                : LIFT_DP * density(button) * (joined() ? 1.5f : 1f);
        if (actions.getElevation() != over) {
            actions.setElevation(over);
        }
        ViewOutlineProvider ends = matched(button) && joined() && want < 0xFF
                ? ROUND_ENDS_UNSHADED : ROUND_ENDS;
        if (actions.getOutlineProvider() != ends) {
            actions.setOutlineProvider(ends);
            actions.setClipToOutline(true);
        }
    }

    /** The same, casting no shadow. */
    private static final ViewOutlineProvider ROUND_ENDS_UNSHADED = new ViewOutlineProvider() {
        @Override
        public void getOutline(View view, Outline outline) {
            outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), cornerOf(view));
            outline.setAlpha(0f);
        }
    };

    /** Rounded at both ends, along whichever side is the longer. */
    private static final ViewOutlineProvider ROUND_ENDS = new ViewOutlineProvider() {
        @Override
        public void getOutline(View view, Outline outline) {
            outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), cornerOf(view));
        }
    };

    private static void glaze(View button) {
        glazeTheActions(button);
        try {
            // The drawing behind the icon, not the view, so the icon stays solid. Material paints
            // it from its own shape rather than from the view's tint, which is why the tint is
            // not the thing to change.
            Drawable behind = button.getBackground();
            int want = kept();
            if (behind != null && behind.getAlpha() != want) {
                behind.setAlpha(want);
                // The shadow follows how see-through the button is, so it is asked again.
                button.invalidateOutline();
            }
            // A shadow is drawn under the whole of a view, so through a see-through button it
            // shows as a darker shape inside it. The button gives its height up while it is
            // see-through, and has it back after.
            if (want < 0xFF) {
                if (!lifts.containsKey(button)) {
                    lifts.put(button, new Object[] {button.getElevation(),
                            button.getStateListAnimator()});
                    button.setStateListAnimator(null);
                }
                // Joined, it still has to be above the bar it sits in, or the see-through bar is
                // drawn over it; it is lifted with an outline drawn at no opacity, which keeps it
                // above and casts nothing.
                // Beside the bar it keeps the bar's own height and shadow, so the two see-through
                // shapes are the same material; the bar keeps its shadow too.
                boolean sibling = matched(button) && !joined();
                float over = !matched(button) ? 0f
                        : LIFT_DP * density(button) * (joined() ? 1.5f : 1f);
                if (button.getElevation() != over || button.getTranslationZ() != 0) {
                    button.setElevation(over);
                    button.setTranslationZ(0);
                }
                ViewOutlineProvider shape = over > 0 && !sibling ? ROUND_UNSHADED : ROUND;
                if (restingAt.containsKey(button) || roundedAlone.containsKey(button)) {
                    if (button.getOutlineProvider() != shape) button.setOutlineProvider(shape);
                }
            } else if (matched(button)) {
                if (button.getOutlineProvider() == ROUND_UNSHADED) {
                    button.setOutlineProvider(ROUND);
                }
                // As high as the bar, so the two cast the same shadow, and a little higher where
                // the button is a disc inside it: lower, the bar was drawn over it, and through a
                // see-through bar the disc and its icon came out faint.
                if (!lifts.containsKey(button)) {
                    lifts.put(button, new Object[] {button.getElevation(),
                            button.getStateListAnimator()});
                    button.setStateListAnimator(null);
                }
                float lift = LIFT_DP * density(button) * (joined() ? 1.5f : 1f);
                if (button.getElevation() != lift || button.getTranslationZ() != 0) {
                    button.setElevation(lift);
                    button.setTranslationZ(0);
                }
            } else {
                Object[] lift = lifts.remove(button);
                if (lift != null) {
                    button.setElevation((Float) lift[0]);
                    button.setStateListAnimator((StateListAnimator) lift[1]);
                }
            }
            if (matched(button) && fillFor(button) != 0) {
                int fill = matchedFill(button);
                ColorStateList now = button.getBackgroundTintList();
                if (!tints.containsKey(button)) tints.put(button, now);
                if (now == null || now.getDefaultColor() != fill) {
                    button.setBackgroundTintList(ColorStateList.valueOf(fill));
                }
                inkLikeTheBar(button);
            } else {
                giveBackTheTint(button);
            }
            boolean blur = blurs();
            Boolean was = buttons.get(button);
            if (was == null ? blur : was != blur) {
                Frost.behind(button, blur);
            }
            buttons.put(button, blur);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "floating bar: could not dress the floating button: " + ex);
        }
    }

    /** Floating buttons on screens with no bar, each with the listener that keeps it dressed. */
    /**
     * The buttons already being watched. Only a mark: the listener holds the button, and a weak
     * map whose value holds its own key never lets go of it, which kept every closed thread's
     * reply button, and with it the whole screen, in memory for good.
     */
    private static final Map<View, Boolean> alone = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * Every floating button as Sync paints it. Beside the bar, the bar dresses its button, but a
     * screen with no bar (the inbox, a subreddit's own window) left its button Sync's rounded
     * square, so a reader who chose a round one beside the bar saw it change shape. Such a button
     * is made round, with its glass and the round ends of its actions, while the floating bar and
     * the button beside it are chosen, and given back when they are not.
     */
    public static void alone(View button) {
        try {
            if (button == null || alone.containsKey(button)) return;
            ViewTreeObserver.OnPreDrawListener keep = () -> {
                try {
                    if (!RailButton.settle(button)) return false;
                    if (RailButton.holds(button)) return true;
                    dressAlone(button);
                } catch (Throwable ex) {
                    Logger.printInfo(() -> "floating bar: could not dress a button alone: " + ex);
                }
                return true;
            };
            alone.put(button, Boolean.TRUE);
            button.getViewTreeObserver().addOnPreDrawListener(keep);
            dressAlone(button);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "floating bar: could not watch a floating button: " + ex);
        }
    }

    /** Whether a button's screen has a bottom bar of Sync's showing, which dresses it itself. */
    private static boolean hasBar(View button) {
        View root = button.getRootView();
        return root != null && findBar(root) != null;
    }

    @Nullable
    private static View findBar(View view) {
        if (view.getClass().getName().endsWith("SyncBottomNavigationView")) {
            return view.isShown() ? view : null;
        }
        // A bar is never in a list, whose rows are most of the window's views.
        if (view.getClass().getName().endsWith("RecyclerView")) return null;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int at = 0; at < group.getChildCount(); at++) {
                View found = findBar(group.getChildAt(at));
                if (found != null) return found;
            }
        }
        return null;
    }

    /** Wanted state of the outlines a button alone has been given, to tell ours from Sync's. */
    private static final Map<View, Boolean> roundedAlone = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private static void dressAlone(View button) {
        // Nothing is decided before the button is on the screen and laid out: painted as it is
        // built, its bar is not there yet, and a button beside a bar was taken for one alone.
        if (restingAt.containsKey(button) || watchedByTheBar.containsKey(button)
                || !button.isAttachedToWindow() || button.getHeight() == 0) {
            return;
        }
        boolean wanted = floating() && SyncUpSettings.flag(BESIDE, true) && !hasBar(button);
        boolean was = Boolean.TRUE.equals(roundedAlone.get(button));
        if (wanted) {
            if (button.getOutlineProvider() != ROUND && button.getOutlineProvider() != ROUND_UNSHADED) {
                button.setOutlineProvider(ROUND);
                button.setClipToOutline(true);
            }
            roundedAlone.put(button, true);
            if (rowHeightSeen > 0) {
                int pad = joined() ? Math.round(JOIN_PAD_DP * density(button)) : 0;
                sizeTheButton(button, buttonSize(rowHeightSeen, pad, density(button)));
            }
            glaze(button);
        } else if (was) {
            roundedAlone.remove(button);
            button.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
            button.setClipToOutline(false);
            Drawable behind = button.getBackground();
            if (behind != null && behind.getAlpha() != 0xFF) behind.setAlpha(0xFF);
            Object[] lift = lifts.remove(button);
            if (lift != null) {
                button.setElevation((Float) lift[0]);
                button.setStateListAnimator((StateListAnimator) lift[1]);
            }
            if (button.getParent() instanceof ViewGroup) {
                View actions = ((ViewGroup) button.getParent()).findViewWithTag(MORE_ACTIONS);
                if (actions != null) {
                    actions.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
                    actions.setClipToOutline(false);
                    Drawable under = actions.getBackground();
                    if (under != null && under.getAlpha() != 0xFF) under.setAlpha(0xFF);
                }
            }
            Boolean blurred = buttons.remove(button);
            if (Boolean.TRUE.equals(blurred)) Frost.behind(button, false);
            giveBackTheTint(button);
            giveBackTheSize(button);
        }
    }

    /** A circle as wide as the view that clips it but casts no shadow. */
    private static final ViewOutlineProvider ROUND_UNSHADED = new ViewOutlineProvider() {
        @Override
        public void getOutline(View view, Outline outline) {
            outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), cornerOf(view));
            outline.setAlpha(0f);
        }
    };

    /**
     * A circle as wide as the view, whose shadow is as see-through as the button is.
     *
     * <p>An outline that says nothing of its opacity is taken for an opaque one, and Android
     * then leaves out the part of the shadow the button would cover. Through a see-through
     * button that left a lighter, cut-cornered shape inside the disc, where the shadow had been
     * left out. Saying how see-through the button is has the whole shadow drawn, evenly, as the
     * bar's own outline does: the bar's is a {@link GradientDrawable}'s, which reports the
     * opacity of its fill.
     */
    private static final ViewOutlineProvider ROUND = new ViewOutlineProvider() {
        @Override
        public void getOutline(View view, Outline outline) {
            outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), cornerOf(view));
            Drawable behind = view.getBackground();
            if (behind != null && behind.getAlpha() < 0xFF) {
                outline.setAlpha(behind.getAlpha() / 255f);
            }
        }
    };

    /** Where each floating button was put by its layout, to be given back. */
    private static final Map<View, float[]> restingAt = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * Sync's floating button, where the reader has it and it is beside this bar, which is when the
     * floating bar is shortened to leave it room at its end.
     *
     * <p>Asked of the setting rather than of whether the button is showing this moment, since
     * Sync hides and shows it as the feed scrolls, and the bar would change length with it.
     */
    @Nullable
    private static View buttonBeside(FrameLayout bar) {
        if (!SyncUpSettings.flag(BESIDE, true)) {
            return null;
        }
        try {
            com.laurencedawson.reddit_sync.singleton.SettingsSingleton.Settings settings =
                    com.laurencedawson.reddit_sync.singleton.SettingsSingleton.x();
            if (settings == null || !settings.mainFab) {
                return null;
            }
        } catch (Throwable ex) {
            return null;
        }
        if (!(bar.getParent() instanceof ViewGroup)) {
            return null;
        }
        ViewGroup around = (ViewGroup) bar.getParent();
        for (int at = 0; at < around.getChildCount(); at++) {
            View child = around.getChildAt(at);
            if (child != null && Ids.className(child).equals(THE_BUTTON)) {
                return child;
            }
        }
        return null;
    }

    /**
     * Puts the floating button at the end of the floating bar, its middle level with the bar's,
     * on every frame: the button is placed above the bar by its layout, and goes down with it as
     * the bar hides, so the same offset keeps the two together whatever the bar is doing.
     */
    private static void lineUpTheButton(FrameLayout bar, Its its) {
        View shell = its.shell;
        View button = buttonBeside(bar);
        // Beside the bar the button travels with it, off the screen and back, so Sync's own
        // hiding of it as the feed scrolls is not needed, and it made the button arrive after
        // the bar: on a slow scroll up the bar came back with an empty space at its end and the
        // button grew into it a moment later. It is kept shown at its full size instead, and
        // the two leave and arrive together.
        if (button != null && restingAt.containsKey(button) && matched(button)) {
            keepShown(button);
        }
        // The surface of actions is built after the bar first makes room, and again whenever
        // what it holds changes, and laid along the bar it needs room as wide as itself: the
        // room is made again when its width changes, or the bar's icons ran under it.
        if (button != null && bar.getParent() instanceof ViewGroup) {
            View actions = ((ViewGroup) bar.getParent()).findViewWithTag(MORE_ACTIONS);
            int wide = actions == null ? 0 : actions.getWidth();
            if (wide != its.actionsWidth) {
                its.actionsWidth = wide;
                ViewGroup row = rowOf(bar);
                if (row != null) {
                    place(bar, row, its);
                }
            }
        }
        if (button == null && !restingAt.isEmpty()) {
            putTheButtonBack(bar);
            if (its.room > 0) {
                ViewGroup row = rowOf(bar);
                its.room = -1f;
                its.roomWanted = -1f;
                if (row != null) {
                    place(bar, row, its);
                }
            }
        }
        if (shell == null || button == null || shell.getHeight() <= 0
                || button.getHeight() <= 0 || !(button.getParent() instanceof View)) {
            return;
        }
        float wanted = showing(button) ? 1f : 0f;
        // Material grows and shrinks the button by scaling it, so while it does, the room
        // follows its scale exactly and the bar and the button move as one. Following only
        // whether it was visible made the bar come back long and then shrink.
        float scale = button.getScaleX();
        // Only while it shows: hidden, it sits at full scale and then reappears small, which
        // would otherwise read as shrinking.
        Float was = showing(button) ? lastScale.put(button, scale) : lastScale.remove(button);
        if (its.room >= 0 && showing(button) && scale >= 0f && scale < 0.999f) {
            if (its.making != null) {
                its.making.cancel();
                its.making = null;
            }
            its.roomWanted = 1f;
            // Growing, the room is never taken back below what is already set aside: the bar
            // comes back with it set aside, and the button grows into it. Shrinking, the bar
            // grows with it.
            boolean growing = was == null || scale >= was;
            float room = growing ? Math.max(its.room, scale) : Math.min(its.room, scale);
            if (Math.abs(its.room - room) > 0.001f) {
                its.room = room;
                ViewGroup row = rowOf(bar);
                if (row != null) {
                    place(bar, row, its);
                }
            }
        } else if (its.room >= 0 && !showing(button) && gone(bar)) {
            // Sync shows the bar again before the button, so the room is set aside while
            // nothing of the bar can be seen, and the bar comes back the length it will keep.
            if (its.making != null) {
                its.making.cancel();
                its.making = null;
            }
            its.roomWanted = 0f;
            if (its.room != 1f) {
                its.room = 1f;
                ViewGroup row = rowOf(bar);
                if (row != null) {
                    place(bar, row, its);
                }
            }
        } else if (its.room >= 0 && wanted != its.roomWanted) {
            makeRoom(bar, its, wanted);
        }
        if (!restingAt.containsKey(button)) {
            restingAt.put(button, new float[] {button.getTranslationX(), button.getTranslationY()});
            // Round, as the ends of the floating bar are. Material draws the button as a rounded
            // square from its own shape, so it is cut to a circle rather than reshaped, which
            // also gives its shadow the same outline.
            button.setOutlineProvider(ROUND);
            button.setClipToOutline(true);
        }
        // With Autohide FAB off the button stays where it is while the bar slides away, so it is
        // lined up with where the bar rests rather than where it is drawn; with it on the two
        // leave and come back together.
        boolean staysPut = !autohides();
        float barY = staysPut ? bar.getY() - bar.getTranslationY() : bar.getY();
        float middle = barY + shell.getTop() + shell.getTranslationY() + shell.getHeight() / 2f;
        boolean high = above();
        if (high) {
            // Above the bar's end, the gap between them that a button beside it has.
            middle = barY + shell.getTop() + shell.getTranslationY() - GAP_DP * density(bar)
                    - button.getHeight() / 2f;
        }
        float down = middle - button.getHeight() / 2f - button.getTop();
        // As the bar slides away the button goes with it, which takes a button off the screen
        // but left a surface of actions standing above it cut off at the bottom edge. The
        // button goes further by as much of the surface's height above it as the bar has gone,
        // so the whole stack leaves with the bar and comes back with it.
        View actions = ((ViewGroup) button.getParent()).findViewWithTag(MORE_ACTIONS);
        if (!staysPut && actions != null && actions.getVisibility() == View.VISIBLE
                && bar.getHeight() > 0) {
            float gone = Math.max(0f, Math.min(1f, bar.getTranslationY() / bar.getHeight()));
            float above = Math.max(0f, actions.getHeight() - button.getHeight());
            down += gone * above;
        }
        // Above the bar, the row stands its own height and a gap higher, so it is taken that
        // much further as the bar slides away, and leaves the screen with it.
        if (high && !staysPut && bar.getHeight() > 0) {
            float gone = Math.max(0f, Math.min(1f, bar.getTranslationY() / bar.getHeight()));
            down += gone * (button.getHeight() + GAP_DP * density(bar));
        }
        // A change of shape or of where it sits is read by the outlines, which are only asked
        // again when told to.
        String shapeNow = high + "/" + SyncUpSettings.word(SHAPE, "pill");
        if (!shapeNow.equals(shapes.put(button, shapeNow))) {
            button.invalidateOutline();
            if (actions != null) actions.invalidateOutline();
        }
        int right = ((View) button.getParent()).getWidth() - its.side - its.pad;
        float across = right - button.getRight();
        if (button.getTranslationY() != down) {
            button.setTranslationY(down);
            // The surface of actions is placed from the button by a listener of its own, which
            // can run before this one in a frame and so place it where the button was; it is
            // placed again now, by its own rule. Shifting it by how far the button moved was
            // wrong on a refresh: Sync lays its button out lower on every other frame, this
            // only takes that back, and the shift dropped the actions by a whole button.
            if (actions != null) {
                app.morphe.extension.syncforreddit.ui.fab.ExtraFabActions.placeNow(button);
            }
        }
        if (button.getTranslationX() != across) {
            button.setTranslationX(across);
        }
    }

    /**
     * Whether the button is there to be seen. Sync hides it as the feed scrolls where the reader
     * has it hide, and Material takes it away by shrinking it and then making it invisible, so
     * the floating bar grows into its room once it has gone and gives the room back as it starts
     * to grow again.
     */
    private static boolean showing(View button) {
        return button.getVisibility() == View.VISIBLE;
    }

    /** A rounded rectangle of a given radius, which says what it is so it is set once. */
    private static final class Rounded extends ViewOutlineProvider {
        final float radius;

        Rounded(float radius) {
            this.radius = radius;
        }

        @Override
        public void getOutline(View view, Outline outline) {
            outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
            // It only cuts; the pill under it casts the shadow.
            outline.setAlpha(0f);
        }
    }

    /** What each button was last scaled to, to tell growing from shrinking. */
    private static final Map<View, Float> lastScale = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** @return Whether the bar has been moved wholly off the screen. */
    private static boolean gone(View bar) {
        return bar.getVisibility() != View.VISIBLE
                || (bar.getHeight() > 0 && bar.getTranslationY() >= bar.getHeight() - 1);
    }

    /** Lengthens or shortens the floating bar to leave the button its room, or take it back. */
    private static void makeRoom(FrameLayout bar, Its its, float wanted) {
        its.roomWanted = wanted;
        if (its.making != null) {
            its.making.cancel();
        }
        ValueAnimator making = ValueAnimator.ofFloat(its.room, wanted);
        making.setDuration(ROOM_MS);
        making.setInterpolator(new DecelerateInterpolator());
        making.addUpdateListener(animation -> {
            its.room = (float) animation.getAnimatedValue();
            ViewGroup row = rowOf(bar);
            if (row != null && its.shell != null) {
                place(bar, row, its);
            }
        });
        its.making = making;
        making.start();
    }

    /**
     * Gives a button back the tint Sync gave it, and its actions their color. The surface of
     * actions is built in the button's tint, so it is built again in it the next time Sync paints.
     */
    private static void giveBackTheTint(View button) {
        if (!tints.containsKey(button)) return;
        ColorStateList had = tints.remove(button);
        button.setBackgroundTintList(had);
        if (inks.containsKey(button) && button instanceof android.widget.ImageView) {
            ColorStateList ink = inks.remove(button);
            ((android.widget.ImageView) button).setImageTintList(ink);
            View actions = button.getParent() instanceof ViewGroup
                    ? ((ViewGroup) button.getParent()).findViewWithTag(MORE_ACTIONS) : null;
            if (actions instanceof ViewGroup) {
                ViewGroup parts = (ViewGroup) actions;
                for (int at = 0; at < parts.getChildCount(); at++) {
                    View part = parts.getChildAt(at);
                    if (part instanceof android.widget.ImageView) {
                        ((android.widget.ImageView) part).setImageTintList(ink);
                    }
                }
            }
        }
        if (button.getParent() instanceof ViewGroup) {
            View actions = ((ViewGroup) button.getParent()).findViewWithTag(MORE_ACTIONS);
            Drawable behind = actions == null ? null : actions.getBackground();
            if (surfaceColors.remove(actions) != null && had != null) {
                if (behind instanceof GradientDrawable) {
                    ((GradientDrawable) behind).setColor(had.getDefaultColor());
                } else if (behind != null) {
                    behind.setTintList(had);
                }
            }
        }
    }

    /** What each button's outline was last drawn for. */
    private static final Map<View, String> shapes = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** Gives the floating button back the place its layout gave it. */
    private static void putTheButtonBack(FrameLayout bar) {
        if (!(bar.getParent() instanceof ViewGroup)) {
            return;
        }
        ViewGroup around = (ViewGroup) bar.getParent();
        for (int at = 0; at < around.getChildCount(); at++) {
            View child = around.getChildAt(at);
            float[] was = child == null ? null : restingAt.remove(child);
            if (was != null) {
                child.setTranslationX(was[0]);
                child.setTranslationY(was[1]);
                child.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
                child.setClipToOutline(false);
                giveBackTheTint(child);
                giveBackTheSize(child);
                Object[] lift = lifts.remove(child);
                if (lift != null) {
                    child.setElevation((Float) lift[0]);
                    child.setStateListAnimator((StateListAnimator) lift[1]);
                }
            }
        }
    }

    /** @return Material's row of buttons, which is the bar's one child that holds them. */
    @Nullable
    private static ViewGroup rowOf(FrameLayout bar) {
        for (int at = 0; at < bar.getChildCount(); at++) {
            View child = bar.getChildAt(at);
            if (child instanceof ViewGroup && child.getClass().getName().contains("MenuView")) {
                return (ViewGroup) child;
            }
        }
        return null;
    }

    private static float density(View view) {
        return view.getResources().getDisplayMetrics().density;
    }

    private static void listen() {
        SharedPreferences store = SyncUpSettings.store();
        if (store == null || store == listeningTo) {
            return;
        }
        listeningTo = store;
        SyncUpSettings.whenChanged(PREFIX, () -> Utils.runOnMainThread(FloatingBar::again));
        // The Glass style's opacity, which a see-through bar follows, and the style itself.
        SyncUpSettings.whenChanged("sync_up_look_", () -> Utils.runOnMainThread(FloatingBar::again));
        SyncUpSettings.whenChanged("sync_up_style", () -> Utils.runOnMainThread(FloatingBar::again));
    }

    /** The rails seen, against the color Sync last painted each. */
    private static final Map<View, Integer> rails = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** What each rail and the pane beside it had, to be given back. */
    private static final Map<View, int[]> railHad = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** How far the floating rail is kept from the edges of the screen. */
    private static final int RAIL_INSET_DP = 10;

    /**
     * Whether this is a bottom bar drawn floating, which is drawn short of the full width of
     * its own view and so is not a band across the bottom of the screen to be kept clear of.
     */
    /**
     * Lines the button up with the floating bar beside it now, for the button's own listener to
     * ask before it reads where the button is. On a refresh Sync lays its button out at its
     * bar-away place on every other frame, and the bar's own every-frame listener was not run on
     * those frames, so the surface of actions followed the button down and back.
     */
    public static void lineUpNow(View button) {
        if (!(button.getParent() instanceof ViewGroup)) {
            return;
        }
        ViewGroup around = (ViewGroup) button.getParent();
        for (int at = 0; at < around.getChildCount(); at++) {
            View child = around.getChildAt(at);
            Its its = child instanceof FrameLayout ? bars.get(child) : null;
            if (its != null && its.shell != null && child.getVisibility() == View.VISIBLE) {
                lineUpTheButton((FrameLayout) child, its);
                return;
            }
        }
    }

    public static boolean floats(View view) {
        Its its = bars.get(view);
        return its != null && its.shell != null;
    }

    /** Called as the navigation rail of tablet mode finishes painting itself. */
    public static void dressRail(View view) {
        try {
            if (!(view instanceof FrameLayout)) {
                return;
            }
            Drawable painted = view.getBackground();
            if (painted instanceof ColorDrawable) {
                rails.put(view, ((ColorDrawable) painted).getColor());
            } else if (!rails.containsKey(view)) {
                return;
            }
            listen();
            railSettled.remove(view);
            settleRail((FrameLayout) view);
            // Sync paints the rail in its constructor, before it has been laid out beside
            // anything, so it is settled again on its first frames, and on any later one
            // where something it depends on has changed.
            if (!railWatched.containsKey(view)) {
                railWatched.put(view, Boolean.TRUE);
                view.getViewTreeObserver().addOnPreDrawListener(() -> {
                    settleRail((FrameLayout) view);
                    railUnderTheHandle((FrameLayout) view);
                    return fitRail((FrameLayout) view);
                });
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "floating bar: could not dress the rail: " + ex);
        }
    }

    /** The rails whose screen has been laid out under the gesture handle. */
    private static final Map<View, Boolean> railUnder = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * Lets both panes run on down behind the gesture handle while the side bar floats, as the
     * feed does beside a floating bottom bar, rather than stopping flat at a band above it.
     */
    private static void railUnderTheHandle(FrameLayout rail) {
        // The floating rail in every style, and the docked one in Expressive, whose panes are
        // to run to the foot of the screen like the rest of it.
        boolean seen = rail.isShown() && ((floating() && railHad.containsKey(rail))
                || app.morphe.extension.syncforreddit.ui.expressive.ExpressiveConfig.barOn());
        boolean was = railUnder.containsKey(rail);
        if (seen) {
            railUnder.put(rail, Boolean.TRUE);
            underTheHandle(rail, true);
        } else if (was) {
            railUnder.remove(rail);
            underTheHandle(rail, false);
        }
        int handle = 0;
        if (seen && rail.getRootWindowInsets() != null) {
            handle = rail.getRootWindowInsets().getStableInsetBottom();
        }
        // The rail and the open post's tabs kept clear of the handle the screen now runs under.
        int[] had = railHad.get(rail);
        if (had != null && rail.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams around = (ViewGroup.MarginLayoutParams) rail.getLayoutParams();
            int wanted = had[2] + Math.round(RAIL_INSET_DP * density(rail)) + handle;
            if (around.bottomMargin != wanted) {
                around.bottomMargin = wanted;
                rail.setLayoutParams(around);
            }
        }
        View root = rail.getRootView();
        int paneId = Ids.id("second_pane");
        int chipsId = Ids.id("chips");
        View pane = paneId == 0 ? null : root.findViewById(paneId);
        View tabs = pane == null || chipsId == 0 ? null : pane.findViewById(chipsId);
        if (tabs != null) {
            Integer before = tabsHad.get(tabs);
            if (handle > 0) {
                if (before == null) {
                    before = tabs.getPaddingBottom();
                    tabsHad.put(tabs, before);
                }
                if (tabs.getPaddingBottom() != before + handle) {
                    tabs.setPadding(tabs.getPaddingLeft(), tabs.getPaddingTop(),
                            tabs.getPaddingRight(), before + handle);
                }
            } else if (before != null) {
                tabsHad.remove(tabs);
                tabs.setPadding(tabs.getPaddingLeft(), tabs.getPaddingTop(),
                        tabs.getPaddingRight(), before);
            }
        }
    }

    /** The bottom padding Sync gave the open post's tabs, kept while they clear the handle. */
    private static final Map<View, Integer> tabsHad = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** Which rails are watched, and what each was last settled for, so it is settled once. */
    private static final Map<View, Boolean> railWatched = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    private static final Map<View, String> railSettled = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * The rail as a floating pill down the side, in from the edges, rounded at both ends, with
     * the panes beside it moved over by as much as the rail moved in. The rail is laid out in a
     * column of its own, so the panes are pushed rather than drawn over.
     */
    private static void settleRail(FrameLayout rail) {
        Integer painted = rails.get(rail);
        if (painted == null || !(rail.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) {
            return;
        }
        String now = floating() + "/" + painted + "/" + glass() + "/" + rail.getWidth();
        if (now.equals(railSettled.get(rail))) {
            return;
        }
        railSettled.put(rail, now);
        ViewGroup.MarginLayoutParams around = (ViewGroup.MarginLayoutParams) rail.getLayoutParams();
        View beside = besideTheRail(rail);
        ViewGroup.MarginLayoutParams pushed = beside != null
                && beside.getLayoutParams() instanceof ViewGroup.MarginLayoutParams
                ? (ViewGroup.MarginLayoutParams) beside.getLayoutParams() : null;
        float density = density(rail);
        int color = withKept(painted);
        if (floating()) {
            int inset = Math.round(RAIL_INSET_DP * density);
            if (!railHad.containsKey(rail)) {
                railHad.put(rail, new int[] {around.leftMargin, around.topMargin,
                        around.bottomMargin, pushed == null ? 0 : pushed.leftMargin,
                        around.height});
            }
            int[] had = railHad.get(rail);
            if (around.leftMargin != had[0] + inset) {
                around.leftMargin = had[0] + inset;
                around.topMargin = had[1] + inset;
                around.bottomMargin = had[2] + inset;
                rail.setLayoutParams(around);
                if (pushed != null) {
                    pushed.leftMargin = had[3] + 2 * inset;
                    beside.setLayoutParams(pushed);
                }
            }
            GradientDrawable pill = new GradientDrawable();
            pill.setColor(color);
            // Rounded as the narrow rail is, however wide it is dragged: half a wide rail's
            // width would curve its top and bottom away over what it holds.
            pill.setCornerRadius(rail.getWidth() > 0
                    ? Math.min(rail.getWidth() / 2f, 40 * density) : 40 * density);
            rail.setBackground(pill);
            rail.setElevation(LIFT_DP * density);
            rail.setClipToOutline(true);
            Frost.behind(rail, blurs());
        } else {
            int[] had = railHad.remove(rail);
            if (had != null) {
                around.leftMargin = had[0];
                around.topMargin = had[1];
                around.bottomMargin = had[2];
                around.height = had[4];
                rail.setLayoutParams(around);
                if (pushed != null) {
                    pushed.leftMargin = had[3];
                    beside.setLayoutParams(pushed);
                }
                rail.setElevation(0);
                rail.setClipToOutline(false);
                Frost.behind(rail, false);
            }
            giveBackThePlace(rail);
            rail.setBackgroundColor(color);
        }
    }

    /**
     * The floating rail only as tall as what it holds, from the top: drawn down the whole side, a
     * pill holding four buttons was mostly empty glass. Worked out from the buttons showing on
     * every frame, since the rail is measured before the buttons of ours are settled, and a rail
     * left to wrap its content kept the height of three and cut Settings off below them.
     *
     * @return Whether the frame may be drawn, which it may not while the height is being changed.
     */
    private static boolean fitRail(FrameLayout rail) {
        try {
            if (!floating() || !railHad.containsKey(rail)
                    || !(rail.getLayoutParams() instanceof FrameLayout.LayoutParams)) {
                return true;
            }
            ViewGroup menu = null;
            View header = null;
            for (int at = 0; at < rail.getChildCount(); at++) {
                View child = rail.getChildAt(at);
                if (child.getClass().getName().contains("NavigationRailMenuView")) {
                    menu = (ViewGroup) child;
                } else if (child.getVisibility() == View.VISIBLE && header == null) {
                    header = child;
                }
            }
            if (menu == null || !(menu.getLayoutParams() instanceof FrameLayout.LayoutParams)) {
                return true;
            }
            boolean changed = false;
            // Sync's Navigation rail item position moves the buttons to the middle or the foot of
            // a rail running the whole height. A floating rail is only as tall as what it holds,
            // so the buttons are kept under the avatar and the whole pill is moved instead.
            FrameLayout.LayoutParams buttons = (FrameLayout.LayoutParams) menu.getLayoutParams();
            if (!placeHad.containsKey(rail)) {
                placeHad.put(rail, new int[] {buttons.gravity,
                        ((FrameLayout.LayoutParams) rail.getLayoutParams()).gravity});
            }
            // Read from the setting rather than from the buttons, which this has moved to the top.
            String position = SyncUpSettings.word("rail_gravity", "0");
            int chosen = "1".equals(position) ? Gravity.CENTER_VERTICAL
                    : "2".equals(position) ? Gravity.BOTTOM : Gravity.TOP;
            int across = buttons.gravity == -1 ? Gravity.CENTER_HORIZONTAL
                    : buttons.gravity & Gravity.RELATIVE_HORIZONTAL_GRAVITY_MASK;
            int menuWanted = (across == 0 ? Gravity.CENTER_HORIZONTAL : across) | Gravity.TOP;
            if (buttons.gravity != menuWanted) {
                buttons.gravity = menuWanted;
                menu.setLayoutParams(buttons);
                changed = true;
            }
            FrameLayout.LayoutParams around = (FrameLayout.LayoutParams) rail.getLayoutParams();
            int had = placeHad.get(rail)[1];
            int side = had == -1 ? 0 : had & Gravity.RELATIVE_HORIZONTAL_GRAVITY_MASK;
            int railWanted = (side == 0 ? Gravity.START : side) | chosen;
            if (around.gravity != railWanted) {
                around.gravity = railWanted;
                rail.setLayoutParams(around);
                changed = true;
            }
            // The avatar as far from the pill's top as from its sides, the way a circle sits in
            // the end of a pill; it sat much nearer the top than the sides.
            if (header != null && header.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                View avatar = avatarIn(header);
                int avatarTop = header.getTop() + (avatar == header ? 0 : avatar.getTop());
                // Never into the rail's own top padding, which clips what is drawn in it.
                // Measured against the narrow side bar's width, Material's 80dp, so widening it
                // to show the buttons' names makes it wider and nothing else: measured against
                // its own width, every step of a drag moved the avatar, refitted the pill, and
                // dropped a frame, and a wide side bar grew taller by the width it gained.
                int narrow = Math.min(rail.getWidth(), Math.round(80 * density(rail)));
                int wantedTop = Math.max(rail.getPaddingTop(), (narrow - avatar.getWidth()) / 2);
                if (avatar.getWidth() > 0 && rail.getWidth() > 0 && avatarTop != wantedTop) {
                    ViewGroup.MarginLayoutParams margins =
                            (ViewGroup.MarginLayoutParams) header.getLayoutParams();
                    if (!headerHad.containsKey(header)) headerHad.put(header, margins.topMargin);
                    margins.topMargin += wantedTop - avatarTop;
                    header.setLayoutParams(margins);
                    return false;
                }
            }

            int count = 0;
            int each = 0;
            for (int at = 0; at < menu.getChildCount(); at++) {
                View item = menu.getChildAt(at);
                if (item.getVisibility() != View.VISIBLE) continue;
                count++;
                if (item.getHeight() > each) each = item.getHeight();
            }
            if (count == 0 || each == 0) return true;
            // The rail keeps room at its foot for the navigation bar as padding, and a view
            // clips what it holds to its padding, so a pill fitted to its buttons cut the last
            // one's icon in half. The pill's own foot is the room below its buttons here.
            if (rail.getClipToPadding()) {
                clipHad.add(rail);
                rail.setClipToPadding(false);
            }
            // As much room below the last button as above the first thing at the top, not
            // counting the room the rail leaves for the status bar, which a pill below it does
            // not need at its foot.
            // As much room below the last button's pill as there is between the things above
            // it, so the pill holds its contents evenly.
            // The last button's center as far from the pill's foot as the avatar's is from its top.
            int below = Math.max(0, Math.round(RAIL_GAP_DP * density(rail)) - pillPadIn(menu, true));
            if (header != null) {
                View avatar = avatarIn(header);
                int center = header.getTop() + (avatar == header ? header.getHeight() / 2
                        : avatar.getTop() + avatar.getHeight() / 2);
                if (avatar.getHeight() > 0) below = Math.max(0, center - each / 2);
            }
            int wanted = menu.getTop() + count * each + below;
            View frame = (View) rail.getParent();
            int room = frame == null ? wanted
                    : frame.getHeight() - around.topMargin - around.bottomMargin;
            if (room > 0) wanted = Math.min(wanted, room);
            if (around.height == wanted) return true;
            around.height = wanted;
            rail.setLayoutParams(around);
            return false;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "floating bar: could not fit the rail: " + ex);
            return true;
        }
    }

    /** Side bars whose clipping to their padding was turned off while they float. */
    private static final java.util.Set<View> clipHad = java.util.Collections.newSetFromMap(
            new app.morphe.extension.syncforreddit.ui.ScreenMap<View, Boolean>());

    /** The top margin each side bar's avatar had before it was spaced in the floating pill. */
    private static final Map<View, Integer> headerHad = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** The room between things in the floating side bar: its button's column's own inset. */
    static final int RAIL_GAP_DP = 12;

    /** @return The avatar's own picture in the side bar's header, or the header itself. */
    static View avatarIn(View header) {
        if (header instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) header;
            for (int at = 0; at < group.getChildCount(); at++) {
                View child = group.getChildAt(at);
                if (child.getVisibility() == View.VISIBLE && child.getWidth() > 0) return child;
            }
        }
        return header;
    }

    /**
     * @return How far inside a side bar's button its pill starts, above the first button or
     *         below the last, so spacing can be measured to the pill rather than the button.
     */
    static int pillPadIn(ViewGroup menu, boolean last) {
        View item = null;
        for (int at = 0; at < menu.getChildCount(); at++) {
            View child = menu.getChildAt(at);
            if (child.getVisibility() != View.VISIBLE) continue;
            if (item == null || last) item = child;
        }
        if (!(item instanceof ViewGroup)) return 0;
        int id = Ids.id("navigation_bar_item_icon_container");
        View box = id == 0 ? null : item.findViewById(id);
        if (box == null || box.getHeight() <= 0) return 0;
        return last ? item.getHeight() - box.getBottom() : box.getTop();
    }

    /** Where each rail and its buttons sat before the rail was floated, to be given back. */
    private static final Map<View, int[]> placeHad = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** Gives a rail back where Sync put it and its buttons. */
    private static void giveBackThePlace(FrameLayout rail) {
        if (clipHad.remove(rail)) rail.setClipToPadding(true);
        for (int at = 0; at < rail.getChildCount(); at++) {
            View child = rail.getChildAt(at);
            Integer margin = headerHad.remove(child);
            if (margin != null && child.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams margins =
                        (ViewGroup.MarginLayoutParams) child.getLayoutParams();
                margins.topMargin = margin;
                child.setLayoutParams(margins);
            }
        }
        int[] had = placeHad.remove(rail);
        if (had == null) return;
        for (int at = 0; at < rail.getChildCount(); at++) {
            View child = rail.getChildAt(at);
            if (child.getClass().getName().contains("NavigationRailMenuView")
                    && child.getLayoutParams() instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams buttons = (FrameLayout.LayoutParams) child.getLayoutParams();
                buttons.gravity = had[0];
                child.setLayoutParams(buttons);
            }
        }
        if (rail.getLayoutParams() instanceof FrameLayout.LayoutParams) {
            FrameLayout.LayoutParams around = (FrameLayout.LayoutParams) rail.getLayoutParams();
            around.gravity = had[1];
            rail.setLayoutParams(around);
        }
    }

    /** The floating side bar showing on a screen, if there is one. */
    @Nullable
    static View floatingRailIn(View view) {
        // No side bar has been floated, as on a phone: nothing to go through the window for.
        if (railHad.isEmpty()) return null;
        if (view.getClass().getName().endsWith("SyncNavigationRailView")) {
            return view.isShown() && railHad.containsKey(view) ? view : null;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int at = 0; at < group.getChildCount(); at++) {
                View found = floatingRailIn(group.getChildAt(at));
                if (found != null) return found;
            }
        }
        return null;
    }

    /** The pane laid out beside the rail, which Sync moves in from the left by the rail's width. */
    @Nullable
    private static View besideTheRail(View rail) {
        if (!(rail.getParent() instanceof ViewGroup)) {
            return null;
        }
        ViewGroup around = (ViewGroup) rail.getParent();
        for (int at = 0; at < around.getChildCount(); at++) {
            View child = around.getChildAt(at);
            if (child != rail && child.getLayoutParams() instanceof ViewGroup.MarginLayoutParams
                    && ((ViewGroup.MarginLayoutParams) child.getLayoutParams()).leftMargin > 0) {
                return child;
            }
        }
        return null;
    }

    /** Draws every bar still on the screen again. */
    private static void again() {
        for (View rail : new ArrayList<>(rails.keySet())) {
            if (rail instanceof FrameLayout) {
                railSettled.remove(rail);
                try {
                    settleRail((FrameLayout) rail);
                } catch (Throwable ex) {
                    Logger.printInfo(() -> "floating bar: could not draw the rail again: " + ex);
                }
            }
        }
        for (View view : new ArrayList<>(bars.keySet())) {
            Its its = bars.get(view);
            if (view instanceof FrameLayout && its != null) {
                try {
                    settle((FrameLayout) view, its);
                } catch (Throwable ex) {
                    Logger.printInfo(() -> "floating bar: could not draw the bar again: " + ex);
                }
            }
        }
    }
}
