/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.hushgram.extension.instagram.misc;

import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.hushgram.extension.instagram.settings.FamilyNames;
import app.hushgram.extension.shared.Logger;
import app.hushgram.extension.shared.diagnostics.HookStatus;

/**
 * What a fully clear sheet wears ({@link GlassScreens#sheetsClear}, Muthu build), so it still reads with the reel
 * right behind it. A sheet of comments is never one: its words are drawn by views whose color can't be set.
 *
 * <ul>
 *   <li>its text turns white with a soft dark shadow, but for text on a fill of its own, such as a badge, and text
 *       in a color;</li>
 *   <li>its search bar turns to clear glass;</li>
 *   <li>a panel pinned over its list, the share sheet's row of apps, turns to glass with what's behind it blurred
 *       ({@link ClearBackdrop}), and the list ends where the panel starts, since nothing solid hides it there any
 *       more. Its gray round buttons turn to clear glass, and those in a color, such as WhatsApp's, keep it.</li>
 * </ul>
 *
 * <p>The sheet's views are told apart by their shape and what they draw, not by names, so it's looked over before
 * each frame while it's up: a list hands its rows out again as it scrolls. What a drawable draws is read once.
 * Everything is given back once the sheet goes. Main thread.
 */
final class ClearSheet {
    static final String COUNT_TEXT = "clear sheet texts made white";
    static final String COUNT_BARS = "clear sheet search bars made glass";
    static final String COUNT_PANELS = "clear sheet button rows made glass";
    static final String COUNT_BUTTONS = "clear sheet round buttons made glass";

    static final int WHITE = 0xffffffff;
    static final int HINT = 0xe6ffffff;
    static final int SHADOW = 0xcc000000;
    private static final float SHADOW_DP = 3f;
    /** The glass: a light fill and a lit rim. */
    static final int FILL = 0x2effffff;
    /** The panel's, over a blur and, firmer, where nothing behind it could be blurred. */
    static final int PANEL_FILL = 0x70262a30;
    static final int PANEL_FILL_UNBLURRED = 0xe0262a30;
    private static final int RIM = 0x66ffffff;
    private static final float PANEL_RADIUS_DP = 28f;
    /** A search bar is at most this tall. */
    private static final float BAR_DP = 72f;
    /** The round buttons' sizes, and how many a panel holds before they're taken for its buttons, not a photo by a box. */
    private static final float BUTTON_MIN_DP = 40f;
    private static final float BUTTON_MAX_DP = 76f;
    private static final int BUTTONS_AT_LEAST = 3;
    private static final int DEPTH = 40;
    /** How far apart a gray's channels may be, and how solid a fill is before text on it is left alone. */
    private static final int GRAY_SPREAD = 40;
    private static final int SOLID = 0x90;
    private static final int LOOK = 16;

    private static final ColorFilter WHITE_GLYPH = new PorterDuffColorFilter(WHITE, PorterDuff.Mode.SRC_IN);
    /** For a gray disc and its dark glyph drawn as one picture: the darker a pixel, the more solid a white it turns. */
    private static final ColorFilter WHITE_FROM_DARK = new ColorMatrixColorFilter(new float[] {
            0, 0, 0, 0, 255,
            0, 0, 0, 0, 255,
            0, 0, 0, 0, 255,
            -0.45f, -0.88f, -0.17f, 1.2f, 0});

    private static final Map<TextView, Text> TEXTS = new WeakHashMap<>();
    private static final Map<View, Glazed> GLAZED = new WeakHashMap<>();
    private static final Map<ImageView, Glyph> GLYPHS = new WeakHashMap<>();
    private static final Map<View, Button> BUTTONS = new WeakHashMap<>();
    private static final Map<View, Rect> CLIPPED = new WeakHashMap<>();
    /** The views whose solid background was taken off: what sat under them shows now. */
    private static final Map<View, Boolean> UNCOVERED = new WeakHashMap<>();
    private static final Map<Drawable, Look> LOOKS = new WeakHashMap<>();
    private static boolean logged;
    /** The panel found in the sheet being dressed, or null. */
    @Nullable private static View lowest;

    private ClearSheet() {
    }

    /** Whether anything of a sheet is dressed now. */
    static boolean on() {
        return !TEXTS.isEmpty() || !GLAZED.isEmpty() || !GLYPHS.isEmpty() || !CLIPPED.isEmpty() || !UNCOVERED.isEmpty()
                || !BUTTONS.isEmpty() || ClearBackdrop.on();
    }

    /** Clears and dresses [sheets]' shown sheets. Called before each frame while one is up. */
    static void dress(ViewGroup sheets) {
        Map<View, Integer> ends = new IdentityHashMap<>();
        lowest = null;
        for (int i = 0; i < sheets.getChildCount(); i++) {
            View sheet = sheets.getChildAt(i);
            if (sheet.getVisibility() == View.VISIBLE && sheet.getHeight() > 0) walk(sheet, sheet, 0, false, ends);
        }
        for (View had : new ArrayList<>(CLIPPED.keySet())) {
            if (!ends.containsKey(had)) had.setClipBounds(CLIPPED.remove(had));
        }
        for (Map.Entry<View, Integer> end : ends.entrySet()) clip(end.getKey(), end.getValue());
        if (lowest == null) {
            ClearBackdrop.takeOff();
        } else {
            ClearBackdrop.follow(sheets, lowest, PANEL_RADIUS_DP * density(lowest));
            ((Pane) lowest.getBackground()).fill(ClearBackdrop.blurs() ? PANEL_FILL : PANEL_FILL_UNBLURRED);
        }
        if (!logged && !GLAZED.isEmpty()) {
            logged = true;
            Logger.printDebug(() -> "Clear sheet: " + TEXTS.size() + " texts, " + GLAZED.size() + " glass pieces, "
                    + GLYPHS.size() + " icons, " + CLIPPED.size() + " lists ended early");
        }
    }

    /**
     * Clears and dresses [view] and what's in it. [filled] is whether something above it in the sheet still draws a
     * solid fill under it. Answers whether a solid background as wide as the sheet was taken off here or below.
     */
    private static boolean walk(View view, View sheet, int depth, boolean filled, Map<View, Integer> ends) {
        if (view.getVisibility() != View.VISIBLE) return false;
        boolean wide = depth == 0 || view.getWidth() * 10 >= sheet.getWidth() * 9;
        boolean uncovered = false;
        Drawable background = view.getBackground();
        if (background instanceof Pane) {
            uncovered = UNCOVERED.containsKey(view);
        } else if (background != null) {
            boolean solid = solid(background);
            if (solid && !filled && isBar(view, sheet)) {
                glaze(view, new Pane(FILL, -1f, false, density(view)));
                HookStatus.counted(FamilyNames.GLASS_TAB_BAR, COUNT_BARS);
            } else if (wide && depth <= GlassScreens.CLEAR_DEPTH && !(solid && isColoredButton(view, background))) {
                if (solid) UNCOVERED.put(view, true);
                GlassScreens.thin(view, 0);
                LOOKS.remove(background);
                uncovered = UNCOVERED.containsKey(view);
            } else {
                filled |= solid;
            }
        }
        if (view instanceof TextView) {
            if (!filled) whiten((TextView) view);
        } else if (view instanceof ImageView && view.getParent() instanceof View && inBar((View) view.getParent(), sheet)) {
            whitenGlyph((ImageView) view);
        }
        if (!(view instanceof ViewGroup) || depth >= DEPTH) return uncovered;
        ViewGroup group = (ViewGroup) view;
        List<View> panels = null;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (!walk(child, sheet, depth + 1, filled, ends)) continue;
            uncovered = true;
            if (panels == null) panels = new ArrayList<>();
            panels.add(child);
        }
        if (panels != null) for (View panel : panels) panel(group, panel, ends);
        return uncovered;
    }

    /** Whether [view]'s solid [background] is a wide button's own color, such as a blue Send, not the sheet's. */
    private static boolean isColoredButton(View view, Drawable background) {
        if (view.getHeight() > BAR_DP * density(view)) return false;
        if (background instanceof ColorDrawable) return !gray(((ColorDrawable) background).getColor());
        Look look = look(background);
        return look != null && !gray(look.center);
    }

    // ---- the search bar ----------------------------------------------------------------------------

    /** Whether [view], which draws a solid background, is the box a text field is typed in: the innermost such one. */
    private static boolean isBar(View view, View sheet) {
        return view.getHeight() > 0 && view.getHeight() <= BAR_DP * density(view)
                && view.getWidth() * 2 >= sheet.getWidth() && reachesField(view, 0);
    }

    /** Whether a text field is [view] or under it with no other solid background on the way down. */
    private static boolean reachesField(View view, int depth) {
        if (view.getVisibility() != View.VISIBLE) return false;
        if (depth > 0 && view.getBackground() != null && solid(view.getBackground())) return false;
        if (view instanceof EditText) return true;
        if (!(view instanceof ViewGroup) || depth >= GlassScreens.CLEAR_DEPTH) return false;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) if (reachesField(group.getChildAt(i), depth + 1)) return true;
        return false;
    }

    /** Whether [view] is a search bar turned to glass, or sits in one. */
    private static boolean inBar(View view, View sheet) {
        View at = view;
        for (int up = 0; up < GlassScreens.CLEAR_DEPTH && at != sheet; up++) {
            if (at.getBackground() instanceof Pane) return !((Pane) at.getBackground()).panel;
            if (!(at.getParent() instanceof View)) return false;
            at = (View) at.getParent();
        }
        return false;
    }

    // ---- the row of apps ---------------------------------------------------------------------------

    /**
     * [panel] of [group] lost the solid background that hid what's under it. Where it sits over the bottom of a
     * taller neighbor drawn before it, that neighbor ends at its top and the panel turns to glass.
     */
    private static void panel(ViewGroup group, View panel, Map<View, Integer> ends) {
        if (panel.getHeight() <= 0) return;
        int at = group.indexOfChild(panel);
        boolean over = false;
        for (int i = 0; i < group.getChildCount(); i++) {
            View under = group.getChildAt(i);
            if (under == panel || under.getVisibility() != View.VISIBLE || under.getHeight() < panel.getHeight() * 3 / 2) continue;
            if (i > at ? under.getZ() >= panel.getZ() : under.getZ() > panel.getZ()) continue;
            int end = Math.round(panel.getY() - under.getY());
            if (end <= under.getHeight() / 8 || end >= under.getHeight()) continue;
            Integer had = ends.get(under);
            ends.put(under, had == null ? end : Math.min(had, end));
            over = true;
        }
        if (!over) return;
        if (!(panel.getBackground() instanceof Pane)) {
            glaze(panel, new Pane(PANEL_FILL_UNBLURRED, PANEL_RADIUS_DP, true, density(panel)));
            HookStatus.counted(FamilyNames.GLASS_TAB_BAR, COUNT_PANELS);
        }
        lowest = panel;
        List<View> buttons = new ArrayList<>();
        collectButtons(panel, 0, buttons);
        if (buttons.size() < BUTTONS_AT_LEAST) return;
        for (View button : buttons) button(button);
    }

    private static void clip(View under, int end) {
        Rect now = under.getClipBounds();
        Rect wanted = new Rect(0, 0, under.getWidth(), end);
        if (wanted.equals(now)) return;
        if (!CLIPPED.containsKey(under)) CLIPPED.put(under, now);
        under.setClipBounds(wanted);
    }

    /** The round buttons under [view]: square, a button's size, drawing a fill or a picture. Not looked inside. */
    private static void collectButtons(View view, int depth, List<View> into) {
        if (view.getVisibility() != View.VISIBLE) return;
        float density = density(view);
        int width = view.getWidth();
        int height = view.getHeight();
        if (depth > 0 && width >= BUTTON_MIN_DP * density && width <= BUTTON_MAX_DP * density
                && Math.abs(width - height) * 10 <= width) {
            Drawable background = view.getBackground();
            if (background instanceof Pane || BUTTONS.containsKey(view) || (background != null && solid(background))
                    || (view instanceof ImageView && ((ImageView) view).getDrawable() != null)) {
                into.add(view);
                return;
            }
        }
        if (!(view instanceof ViewGroup) || depth >= DEPTH) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) collectButtons(group.getChildAt(i), depth + 1, into);
    }

    /**
     * Turns [button] to glass where its disc is gray, and its icon white. One in a color stays as it is. The row
     * hands its buttons out again as it loads and scrolls, and colors a disc it already has instead of setting a
     * new one, so what a disc draws is read again each frame. Its background stays on it, drawn at no alpha with
     * the glass laid over it, for Instagram to go on coloring.
     */
    private static void button(View button) {
        Drawable background = button.getBackground();
        Button had = BUTTONS.get(button);
        if (had != null && had.own != background) {
            giveBack(button, had);
            had = null;
        }
        if (background != null && !(background instanceof Pane)) {
            int color = discColor(background, had);
            if (Color.alpha(color) >= SOLID) {
                if (!gray(color)) {
                    if (had != null) giveBack(button, had);
                    return;
                }
                if (had == null) {
                    Drawable own = background.mutate();
                    had = new Button(own, own.getAlpha(), new Pane(FILL, -1f, false, density(button)));
                    BUTTONS.put(button, had);
                    button.getOverlay().add(had.glass);
                    HookStatus.counted(FamilyNames.GLASS_TAB_BAR, COUNT_BUTTONS);
                }
                if (had.own.getAlpha() != 0) had.own.setAlpha(0);
                Rect at = had.glass.getBounds();
                if (at.width() != button.getWidth() || at.height() != button.getHeight()) {
                    had.glass.setBounds(0, 0, button.getWidth(), button.getHeight());
                }
                whitenGlyphs(button, 0);
                return;
            }
        }
        if (!(button instanceof ImageView)) return;
        ImageView picture = (ImageView) button;
        Glyph glyph = GLYPHS.get(picture);
        if (glyph != null && glyph.whole) {
            if (glyph.drawable == picture.getDrawable() && picture.getColorFilter() == glyph.filter) return;
            // A row handed out again with another app's picture, such as one in a color, starts over.
            giveBack(picture);
            unglaze(button);
        }
        Look look = look(picture.getDrawable());
        if (look == null || !look.gray || look.clearShare >= 0.45f || !look.lightAndDark) return;
        tint(picture, WHITE_FROM_DARK, true);
        glaze(button, new Pane(FILL, -1f, false, density(button)));
        HookStatus.counted(FamilyNames.GLASS_TAB_BAR, COUNT_BUTTONS);
    }

    /** The color [disc] draws in its middle now, as if [had] hadn't turned it clear. 0 when it can't be read. */
    private static int discColor(Drawable disc, @Nullable Button had) {
        // Reading it changes its size and alpha for a moment, which would ask for another frame each time.
        Drawable.Callback callback = disc.getCallback();
        disc.setCallback(null);
        int alpha = disc.getAlpha();
        try {
            if (had != null && alpha == 0) disc.setAlpha(had.alpha);
            Look look = new Look(disc, 0);
            return look.read ? look.center : 0;
        } finally {
            if (disc.getAlpha() != alpha) disc.setAlpha(alpha);
            disc.setCallback(callback);
        }
    }

    /** Takes the glass off [button] and shows its own disc and icon again. */
    private static void giveBack(View button, Button had) {
        BUTTONS.remove(button);
        button.getOverlay().remove(had.glass);
        if (had.own.getAlpha() == 0) had.own.setAlpha(had.alpha);
        giveBackGlyphs(button, 0);
    }

    private static void giveBackGlyphs(View view, int depth) {
        if (view instanceof ImageView) giveBack((ImageView) view);
        if (!(view instanceof ViewGroup) || depth >= GlassScreens.CLEAR_DEPTH) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) giveBackGlyphs(group.getChildAt(i), depth + 1);
    }

    private static void whitenGlyphs(View view, int depth) {
        if (view instanceof ImageView) whitenGlyph((ImageView) view);
        if (!(view instanceof ViewGroup) || depth >= GlassScreens.CLEAR_DEPTH) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) whitenGlyphs(group.getChildAt(i), depth + 1);
    }

    /** Draws [view]'s picture white if it's an icon in one gray, not a photo. */
    private static void whitenGlyph(ImageView view) {
        Drawable drawable = view.getDrawable();
        Glyph had = GLYPHS.get(view);
        if (had != null) {
            if (had.drawable == drawable && view.getColorFilter() == had.filter) return;
            giveBack(view);
        }
        if (drawable == null) return;
        Look look = look(drawable);
        if (look != null && look.gray && look.clearShare >= 0.45f && look.clearShare < 1f) tint(view, WHITE_GLYPH, false);
    }

    private static void tint(ImageView view, ColorFilter filter, boolean whole) {
        GLYPHS.put(view, new Glyph(view.getDrawable(), view.getColorFilter(), filter, whole));
        view.setColorFilter(filter);
    }

    private static void giveBack(ImageView view) {
        Glyph had = GLYPHS.remove(view);
        if (had != null && view.getColorFilter() == had.filter) view.setColorFilter(had.own);
    }

    private static void glaze(View view, Pane pane) {
        GLAZED.put(view, new Glazed(view.getBackground()));
        view.setBackground(pane);
    }

    private static void unglaze(View view) {
        Glazed had = GLAZED.remove(view);
        if (had != null && view.getBackground() instanceof Pane) view.setBackground(had.own);
    }

    // ---- text --------------------------------------------------------------------------------------

    /** Turns [view]'s text white with a shadow, unless it's in a color. */
    private static void whiten(TextView view) {
        Text had = TEXTS.get(view);
        int color = view.getCurrentTextColor();
        if (had == null) {
            if (!gray(color)) return;
            TEXTS.put(view, had = new Text(view));
            view.setShadowLayer(SHADOW_DP * density(view), 0f, density(view) / 2f, SHADOW);
            view.setHintTextColor(HINT);
            if (hasIcons(view)) view.setCompoundDrawableTintList(ColorStateList.valueOf(WHITE));
            HookStatus.counted(FamilyNames.GLASS_TAB_BAR, COUNT_TEXT);
        } else if (color != WHITE) {
            // Instagram colored it again, for another row or another state.
            had.colors = view.getTextColors();
            if (!gray(color)) return;
        }
        if (color != WHITE) view.setTextColor(WHITE);
    }

    private static boolean hasIcons(TextView view) {
        for (Drawable icon : view.getCompoundDrawablesRelative()) {
            if (icon == null) continue;
            Look look = look(icon);
            return look != null && look.gray;
        }
        return false;
    }

    /** Gives everything back as the sheet had it. */
    static void takeOff() {
        if (!on()) return;
        ClearBackdrop.takeOff();
        for (Map.Entry<View, Button> entry : new ArrayList<>(BUTTONS.entrySet())) giveBack(entry.getKey(), entry.getValue());
        for (Map.Entry<TextView, Text> entry : TEXTS.entrySet()) entry.getValue().giveBack(entry.getKey());
        TEXTS.clear();
        for (ImageView view : new ArrayList<>(GLYPHS.keySet())) giveBack(view);
        for (View view : new ArrayList<>(GLAZED.keySet())) unglaze(view);
        for (Map.Entry<View, Rect> entry : CLIPPED.entrySet()) entry.getKey().setClipBounds(entry.getValue());
        CLIPPED.clear();
        UNCOVERED.clear();
        LOOKS.clear();
    }

    // ---- what a drawable draws ---------------------------------------------------------------------

    static boolean gray(int color) {
        int red = Color.red(color);
        int green = Color.green(color);
        int blue = Color.blue(color);
        return Math.max(red, Math.max(green, blue)) - Math.min(red, Math.min(green, blue)) <= GRAY_SPREAD;
    }

    private static boolean solid(Drawable drawable) {
        if (drawable instanceof ColorDrawable) return Color.alpha(((ColorDrawable) drawable).getColor()) >= SOLID;
        Look look = look(drawable);
        return look != null && Color.alpha(look.center) >= SOLID;
    }

    /** What [drawable] draws in its state now, or null when it can't be read, such as a picture kept on the GPU. */
    @Nullable
    private static Look look(@Nullable Drawable drawable) {
        if (drawable == null) return null;
        int state = Arrays.hashCode(drawable.getState()) * 31 + drawable.getLevel();
        Look had = LOOKS.get(drawable);
        if (had == null || had.state != state) LOOKS.put(drawable, had = new Look(drawable, state));
        return had.read ? had : null;
    }

    /** A drawable's picture, drawn small. */
    private static final class Look {
        final int state;
        boolean read;
        int center;
        /** Whether what it draws is all gray, black or white, and whether that holds both light and dark. */
        boolean gray;
        boolean lightAndDark;
        /** How much of it draws nothing. */
        float clearShare;

        Look(Drawable drawable, int state) {
            this.state = state;
            Rect bounds = drawable.copyBounds();
            Bitmap small = Bitmap.createBitmap(LOOK, LOOK, Bitmap.Config.ARGB_8888);
            try {
                drawable.setBounds(0, 0, LOOK, LOOK);
                drawable.draw(new Canvas(small));
                read = true;
            } catch (RuntimeException unreadable) {
                Logger.printDebug(() -> "Clear sheet: can't read a " + drawable.getClass().getName());
            } finally {
                drawable.setBounds(bounds);
            }
            if (read) measure(small);
            small.recycle();
        }

        private void measure(Bitmap small) {
            center = small.getPixel(LOOK / 2, LOOK / 2);
            int clear = 0;
            int colored = 0;
            int light = 0;
            int dark = 0;
            for (int y = 0; y < LOOK; y++) {
                for (int x = 0; x < LOOK; x++) {
                    int pixel = small.getPixel(x, y);
                    if (Color.alpha(pixel) < 0x40) {
                        clear++;
                        continue;
                    }
                    if (!gray(pixel)) colored++;
                    if (Color.green(pixel) >= 0xb0) light++;
                    if (Color.green(pixel) <= 0x70) dark++;
                }
            }
            int drawn = LOOK * LOOK - clear;
            clearShare = clear / (float) (LOOK * LOOK);
            gray = colored * 20 <= drawn;
            lightAndDark = light * 4 >= drawn && dark > 0;
        }
    }

    // ---- what was there ----------------------------------------------------------------------------

    private static final class Text {
        ColorStateList colors;
        final ColorStateList hints;
        final ColorStateList icons;
        final float radius;
        final float dx;
        final float dy;
        final int shadow;

        Text(TextView view) {
            colors = view.getTextColors();
            hints = view.getHintTextColors();
            icons = view.getCompoundDrawableTintList();
            radius = view.getShadowRadius();
            dx = view.getShadowDx();
            dy = view.getShadowDy();
            shadow = view.getShadowColor();
        }

        void giveBack(TextView view) {
            view.setTextColor(colors);
            view.setHintTextColor(hints);
            if (view.getCompoundDrawableTintList() != icons) view.setCompoundDrawableTintList(icons);
            view.setShadowLayer(radius, dx, dy, shadow);
        }
    }

    /** A round button turned to glass: its own disc, the alpha that had, and the glass over it. */
    private static final class Button {
        final Drawable own;
        final int alpha;
        final Pane glass;

        Button(Drawable own, int alpha, Pane glass) {
            this.own = own;
            this.alpha = alpha;
            this.glass = glass;
        }
    }

    private static final class Glazed {
        @Nullable final Drawable own;

        Glazed(@Nullable Drawable own) {
            this.own = own;
        }
    }

    private static final class Glyph {
        final Drawable drawable;
        @Nullable final ColorFilter own;
        final ColorFilter filter;
        /** Whether the picture holds the disc too. */
        final boolean whole;

        Glyph(Drawable drawable, @Nullable ColorFilter own, ColorFilter filter, boolean whole) {
            this.drawable = drawable;
            this.own = own;
            this.filter = filter;
            this.whole = whole;
        }
    }

    private static float density(View view) {
        return view.getResources().getDisplayMetrics().density;
    }

    /** A piece of clear glass: a light fill and a thin lit rim, round-ended, or a panel rounded at its top alone. */
    static final class Pane extends Drawable {
        final boolean panel;
        private final float radius;
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF box = new RectF();

        /** [radiusDp] below 0 rounds the ends fully. */
        Pane(int color, float radiusDp, boolean panel, float density) {
            this.panel = panel;
            radius = radiusDp < 0 ? -1f : radiusDp * density;
            fill.setColor(color);
            rim.setColor(RIM);
            rim.setStyle(Paint.Style.STROKE);
            rim.setStrokeWidth(Math.max(1f, density * 0.8f));
        }

        void fill(int color) {
            if (fill.getColor() == color) return;
            fill.setColor(color);
            invalidateSelf();
        }

        int color() {
            return fill.getColor();
        }

        @Override
        public void draw(Canvas canvas) {
            box.set(getBounds());
            if (box.isEmpty()) return;
            float in = rim.getStrokeWidth() / 2f;
            box.inset(in, in);
            float round = radius < 0 ? Math.min(box.width(), box.height()) / 2f : radius;
            canvas.save();
            canvas.clipRect(getBounds());
            // The panel runs off the bottom of the screen, so its lower corners are drawn past its end.
            if (panel) box.bottom += round * 2f;
            canvas.drawRoundRect(box, round, round, fill);
            canvas.drawRoundRect(box, round, round, rim);
            canvas.restore();
        }

        @Override public void setAlpha(int alpha) { }
        @Override public void setColorFilter(@Nullable ColorFilter colorFilter) { }
        @Override public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
