package app.southstar21.extension.shared.settings;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Region;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.TouchDelegate;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The menu's building blocks: a large title with room above it, solid cards with big round
 * corners on a light grey page (black in the dark), rows with plain names and their value in the
 * accent under them, an On bar for a part's own switch, thin sliders with a round thumb,
 * segmented controls, a floating back button and a floating glass bar. Presses only dip a little
 * and ease back. With Material colors set ({@link #setMaterialControls}) it all turns flat and
 * tonal: a tile for each row, shapes behind the icons, and no blur at all.
 * <p>
 * It's built to cost no more than the app's own glass bar: cards and controls
 * are flat fills, and the only blur is in {@link Glass}, which re-records what's behind it when
 * that scrolls, at a quarter of its size, and blurs it once.
 */
public final class Fluid {
    private Fluid() {
    }

    public static final Typeface BOLD = Typeface.create("sans-serif", Typeface.BOLD);
    public static final Typeface MEDIUM = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    /** Between medium and bold: page titles, the On bar, chosen tabs. Medium before Android 9. */
    public static final Typeface SEMIBOLD = Build.VERSION.SDK_INT >= 28
            ? Typeface.create(Typeface.DEFAULT, 600, false) : MEDIUM;
    /** A row's name: plain, the size does the work. */
    public static final Typeface REGULAR = Typeface.create("sans-serif", Typeface.NORMAL);

    /** Corner radius of the cards that hold rows, in dp. */
    public static final float CARD_RADIUS = 26;

    // region Control style

    /**
     * Whether switches and sliders are glass: a white capsule thumb that turns to a clear lens of
     * glass while it's held, as on iOS 26. Otherwise they're solid, a round thumb on a plain track,
     * or Material 3 Expressive ({@link #setMaterialControls}).
     * Each app says which, once: Instagram follows its bar's style, YouTube Music's bar is always
     * glass. Read whenever a control draws, so a change shows on the next frame.
     */
    public static boolean glassControls() {
        java.util.function.BooleanSupplier s = controlStyle;
        try {
            return s != null && s.getAsBoolean();
        } catch (Throwable t) {
            return false;
        }
    }

    private static volatile java.util.function.BooleanSupplier controlStyle;

    /** Which way switches and sliders are drawn. */
    static final int SOLID = 0, GLASS = 1, MATERIAL = 2;

    private static volatile MaterialControls.Source materialControls;

    /** Sets what decides whether switches and sliders are Material 3 Expressive, and their colors. */
    public static void setMaterialControls(MaterialControls.Source source) {
        materialControls = source;
    }

    /** The Material colors to draw switches and sliders in, or null while they're glass or solid. */
    static MaterialControls.Colors materialColors(boolean dark) {
        MaterialControls.Source s = materialControls;
        try {
            return s != null ? s.colors(dark) : null;
        } catch (Throwable t) {
            return null;
        }
    }

    /** The Material colors of the palette made last (the menu's own, light or dark), or null. */
    static MaterialControls.Colors materialNow() {
        return latest;
    }

    private static MaterialControls.Colors latest;

    static int controls(boolean dark) {
        return materialColors(dark) != null ? MATERIAL : glassControls() ? GLASS : SOLID;
    }

    /**
     * The user's own color for the menu's accent (switches, sliders, values, the On bar), or 0 for
     * the menu's blue. Each app says where it comes from, once; read whenever a palette is made.
     */
    public static void setAccentSource(java.util.function.IntSupplier source) {
        accentSource = source;
    }

    private static volatile java.util.function.IntSupplier accentSource;

    static int userAccent() {
        java.util.function.IntSupplier s = accentSource;
        try {
            return s != null ? s.getAsInt() : 0;
        } catch (Throwable t) {
            return 0;
        }
    }

    /** Sets what decides {@link #glassControls()}; true from it means glass. */
    public static void setControlStyle(java.util.function.BooleanSupplier glass) {
        controlStyle = glass;
    }

    // endregion

    // region Palette

    /** The colors of one theme, light or dark. */
    public static final class Palette {
        public final boolean dark;
        public final int bg, card, text, sub, track, off, idle, seg, segSel, div, icon, tick,
                rim, glassFill, glassRim, scrim, warn;
        /** The accent: the user's color when the app has one ({@link #setAccentSource}), else blue. */
        public final int accent;
        /** Red for what can't be taken back: Delete, Discard, Reset all. */
        public final int danger;
        /** The accent as words: a darker tint on light cards and a lighter one on dark cards, so it reads as text. */
        public final int accentInk;
        /** A soft wash of the accent: the On bar behind a part's own switch while it's on. */
        public final int accentTint;
        /** The chosen choice of a segmented control, and the words on it. */
        public final int segPill, segPillText;
        /** A line icon's soft round backing in a row. */
        public final int iconWell;
        /** A category's name over its card. */
        public final int heading;
        /** Behind a button that isn't the main one of its page. */
        public final int second;
        /** The Material roles while the menu is Material 3 Expressive, else null. */
        final MaterialControls.Colors material;

        public Palette(boolean dark) {
            this.dark = dark;
            int user = userAccent();
            MaterialControls.Colors m = materialColors(dark);
            if (m != null) {
                // Flat tones instead of white cards with a bright edge.
                accent = fillShade((user != 0 ? user : m.primary) | 0xFF000000, dark);
                material = m = latest = m.with(accent);
                warn = 0xFFE8590C;
                danger = dark ? 0xFFFF6B6E : 0xFFC8373D;
                bg = m.page;
                card = m.card;
                text = icon = m.onSurface;
                sub = m.onSurfaceVariant;
                track = seg = m.surfaceHighest;
                off = m.outline;
                idle = m.onSurface & 0x00FFFFFF | 0x1F000000;
                segSel = segPill = m.primary;
                segPillText = m.onPrimary;
                div = m.onSurface & 0x00FFFFFF | 0x1A000000;
                tick = m.onSurface & 0x00FFFFFF | 0x59000000;
                rim = glassRim = 0;
                glassFill = second = iconWell = m.secondaryContainer;
                scrim = dark ? 0x99000000 : 0x52000000;
                accentInk = heading = inkShade(m.primary | 0xFF000000, card, dark);
                // Around the menu's accent the container is light in the dark too, where the words are light.
                accentTint = contrast(text, m.primaryContainer) >= 4.5 ? m.primaryContainer
                        : ColorMath.mix(card, accent, dark ? 0.24f : 0.13f);
                return;
            }
            material = latest = null;
            warn = 0xFFE8590C;
            danger = dark ? 0xFFFF6B6E : 0xFFE5484D;
            if (dark) {
                bg = Color.BLACK;
                card = 0xFF1C1C21;
                text = 0xFFF2F2F4;
                sub = 0xFF9C9CA3;
                track = 0xFF3A3A3F;
                off = 0xFF85858C;
                idle = 0x14FFFFFF;
                seg = 0xFF26262A;
                segSel = 0xFF34343C;
                div = 0x1AFFFFFF;
                icon = 0xFFF2F2F4;
                tick = 0x59FFFFFF;
                rim = 0x12FFFFFF;
                glassFill = 0x1FFFFFFF;
                glassRim = 0x29FFFFFF;
                scrim = 0x99000000;
                segPill = 0xFFF2F2F4;
                segPillText = Color.BLACK;
                iconWell = 0xFF26262A;
            } else {
                bg = 0xFFEDEEF2;
                card = 0xFFF9F9FB;
                text = 0xFF111114;
                sub = 0xFF6E6E74;
                track = 0xFFE4E4E8;
                off = 0xFFA9A9B0;
                idle = 0x14000000;
                // A step darker than the page and the cards, so the track shows on both.
                seg = 0xFFE1E2E7;
                segSel = Color.WHITE;
                div = 0xFFECECEF;
                icon = 0xFF111114;
                tick = 0x38000000;
                rim = 0xE6FFFFFF;
                glassFill = 0x8CFFFFFF;
                glassRim = 0xBFFFFFFF;
                scrim = 0x52000000;
                segPill = 0xFF111114;
                segPillText = Color.WHITE;
                iconWell = 0xFFF0F0F3;
            }
            heading = sub;
            second = card;
            if (user != 0) {
                // The user's own color, kept readable: strong enough behind a white thumb and white
                // words, and as words a shade that reads on the card.
                accent = fillShade(user | 0xFF000000, dark);
                accentInk = inkShade(user | 0xFF000000, card, dark);
                accentTint = ColorMath.mix(card, accent, dark ? 0.24f : 0.13f);
            } else {
                accent = dark ? 0xFF4C8DFF : 0xFF3E7BFA;
                accentInk = dark ? 0xFF7FAEFF : 0xFF2A64E0;
                accentTint = dark ? 0xFF15233D : 0xFFE6EEFF;
            }
        }

        /** {@code c} moved toward black (light) or white (dark) until white on it, or it on black, has contrast. */
        private static int fillShade(int c, boolean dark) {
            int out = c;
            for (int i = 1; i <= 20; i++) {
                if (dark ? contrast(out, Color.BLACK) >= 3.0 : contrast(Color.WHITE, out) >= 2.6) break;
                out = ColorMath.mix(c, dark ? Color.WHITE : Color.BLACK, i * 0.05f);
            }
            return out;
        }

        /** {@code c} moved toward black (light) or white (dark) until it reads as words on {@code card}. */
        private static int inkShade(int c, int card, boolean dark) {
            int out = c;
            for (int i = 1; i <= 20; i++) {
                if (contrast(out, card) >= 4.5) break;
                out = ColorMath.mix(c, dark ? Color.WHITE : Color.BLACK, i * 0.05f);
            }
            return out;
        }

        private static double luminance(int c) {
            double[] ch = {Color.red(c) / 255.0, Color.green(c) / 255.0, Color.blue(c) / 255.0};
            for (int i = 0; i < 3; i++) {
                ch[i] = ch[i] <= 0.03928 ? ch[i] / 12.92 : Math.pow((ch[i] + 0.055) / 1.055, 2.4);
            }
            return 0.2126 * ch[0] + 0.7152 * ch[1] + 0.0722 * ch[2];
        }

        private static double contrast(int a, int b) {
            double la = luminance(a), lb = luminance(b);
            return (Math.max(la, lb) + 0.05) / (Math.min(la, lb) + 0.05);
        }

        /** Words and icons on the accent. */
        public int onAccent() {
            return material != null ? material.onPrimary : Color.WHITE;
        }

        /** What {@link #onAccent} reads on. The accent itself is dimmed for white words in the dark. */
        public int accentFill() {
            return material != null ? material.primary : accent;
        }

        /** The accent for an icon on something white: {@link #accentFill} is pale in Expressive's dark. */
        public int accentOnWhite() {
            int fill = accentFill();
            return contrast(Color.WHITE, fill) >= 2.6 ? fill : onAccent();
        }

        /** Follows the system's dark theme, like the rest of the menu. */
        public static Palette of(Context context) {
            int mode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            return new Palette(mode == Configuration.UI_MODE_NIGHT_YES);
        }
    }

    // endregion

    // region Small helpers

    public static int dp(Context context, float value) {
        return Dims.dp(context, value);
    }

    /**
     * Right to left, English words in a mirrored menu: a line's start is still its left (it reads left
     * to right), so text set to start or end would sit on the wrong side. This sets them to the right and
     * the left, which is where start and end are. Does nothing laid out left to right. Words that are
     * centered are left. Meant for the root of a window: it also takes what's added to it later, before
     * it's drawn.
     */
    public static void mirrorText(View root) {
        boolean[] dirty = {true};
        ViewTreeObserver.OnGlobalLayoutListener laidOut = () -> dirty[0] = true;
        ViewTreeObserver.OnPreDrawListener walk = () -> {
            if (!dirty[0]) return true;
            dirty[0] = false;
            // Asked each time: another language can be picked while the window is open.
            if (!Dims.menuRtl(root.getContext())) return true;
            // A change asks for a layout: this frame is skipped, and the next one is drawn right.
            return !alignText(root);
        };
        View.OnAttachStateChangeListener attach = new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                dirty[0] = true;
                v.getViewTreeObserver().addOnGlobalLayoutListener(laidOut);
                v.getViewTreeObserver().addOnPreDrawListener(walk);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                v.getViewTreeObserver().removeOnGlobalLayoutListener(laidOut);
                v.getViewTreeObserver().removeOnPreDrawListener(walk);
            }
        };
        root.addOnAttachStateChangeListener(attach);
        if (root.isAttachedToWindow()) attach.onViewAttachedToWindow(root);
    }

    /** Turns the start and end aligned words under {@code view} to the right and left; whether any changed. */
    private static boolean alignText(View view) {
        boolean changed = false;
        if (view instanceof TextView && !(view instanceof android.widget.EditText)) {
            TextView t = (TextView) view;
            int gravity = t.getGravity();
            int side = gravity & Gravity.RELATIVE_HORIZONTAL_GRAVITY_MASK;
            if (side == Gravity.START || side == Gravity.END) {
                t.setGravity((gravity & ~Gravity.RELATIVE_HORIZONTAL_GRAVITY_MASK)
                        | (side == Gravity.START ? Gravity.RIGHT : Gravity.LEFT));
                changed = true;
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) changed |= alignText(group.getChildAt(i));
        }
        return changed;
    }

    public static TextView text(Context context, CharSequence s, float sp, int color, Typeface face) {
        TextView t = new TextView(context);
        t.setText(Tr.t(s));
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setTypeface(face);
        t.setIncludeFontPadding(false);
        return t;
    }

    /** How much room the big title gets above it, under the page's top buttons, in dp. */
    public static final int TITLE_ROOM = 44;

    /** The page's big title, aligned to the start: large and semibold, with room above it. */
    public static TextView title(Context context, CharSequence s, Palette p) {
        boolean material = p.material != null;
        TextView t = text(context, s, material ? 40 : 34, p.text, material ? BOLD : SEMIBOLD);
        t.setLetterSpacing(material ? -0.025f : -0.01f);
        t.setLineSpacing(0, 1.05f);
        return t;
    }

    /** A small category name over a card. */
    public static TextView heading(Context context, CharSequence s, Palette p) {
        TextView t = text(context, s, 14, p.heading, SEMIBOLD);
        t.setPadding(dp(context, 30), dp(context, 24), dp(context, 30), dp(context, 8));
        return t;
    }

    /**
     * A card: a soft, near-white fill (near black in the dark) with a thin bright edge that makes it
     * read as a pane of glass, and large round corners. A plain shape, no shadow or blur. Radii of
     * 20 dp and up all become {@link #CARD_RADIUS}, so every card in the menu has the same corners;
     * smaller ones (chips, tiles) keep theirs.
     */
    public static GradientDrawable card(Context context, Palette p, float radiusDp) {
        GradientDrawable d = p.material != null ? new Flat() : new GradientDrawable();
        d.setColor(p.card);
        d.setCornerRadius(dp(context, radiusDp >= 20 ? CARD_RADIUS : radiusDp));
        if (p.rim != 0) d.setStroke(Math.max(1, dp(context, 1)), p.rim);
        return d;
    }

    /** A card's fill in the Material look, by which a {@link RowCard} knows to split into tiles. */
    private static final class Flat extends GradientDrawable {
        /** Its color as it's drawn now. */
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        @Override
        public void setColor(int color) {
            super.setColor(color);
            // Called by nothing before the fields are there.
            if (paint != null) paint.setColor(color);
        }
    }

    /**
     * A button's fill in the Material look: round at rest, and held its corners tighten on a spring.
     */
    private static final class Morph extends GradientDrawable {
        private final float rest, held;
        private float at;
        private boolean down;
        private ValueAnimator anim;

        Morph(int color, float restPx, float heldPx) {
            rest = restPx;
            held = heldPx;
            at = restPx;
            setColor(color);
            setCornerRadius(restPx);
        }

        @Override
        public boolean isStateful() {
            return true;
        }

        @Override
        protected boolean onStateChange(int[] states) {
            super.onStateChange(states);
            boolean now = false;
            for (int s : states) now |= s == android.R.attr.state_pressed;
            if (now == down) return false;
            down = now;
            if (anim != null) anim.cancel();
            anim = ValueAnimator.ofFloat(at, now ? held : rest);
            anim.setDuration(MaterialControls.SPRING_MS);
            anim.setInterpolator(MaterialControls.SPRING);
            anim.addUpdateListener(a -> {
                at = Math.max(0f, (float) a.getAnimatedValue());
                setCornerRadius(at);
            });
            anim.start();
            return true;
        }
    }

    /** One of Material's shapes in one color, as big as what it's behind. */
    private static final class ShapeFill extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final int shape;

        ShapeFill(int color, int shape) {
            paint.setColor(color);
            this.shape = shape;
        }

        @Override
        protected void onBoundsChange(Rect b) {
            ExpressiveShapes.path(path, shape, shape, 0f, b.exactCenterX(), b.exactCenterY(),
                    Math.min(b.width(), b.height()) / 2f, 0f);
        }

        @Override
        public void draw(Canvas canvas) {
            canvas.drawPath(path, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }

    /**
     * A card of rows. In the Material look each row (or each group of rows without a line between
     * them) is a tile of its own, close to the next, and only the card's own corners are large.
     * Otherwise it clips to its rounded corners, and its room above the first row and below
     * the last goes inside those rows instead of around them, so a pressed row's highlight reaches
     * the card's edge and follows its corners rather than stopping short in a square box.
     */
    public static class RowCard extends LinearLayout {
        private final int extraTop, extraBottom;
        private View top, bottom;

        public RowCard(Context context, int extraTopPx, int extraBottomPx) {
            super(context);
            setOrientation(VERTICAL);
            extraTop = extraTopPx;
            extraBottom = extraBottomPx;
            setClipToOutline(true);
        }

        private static final int GAP_DP = 3, INNER_DP = 6, OUTER_DP = 24;
        /** The fill of the tiles, or null for one plain card. */
        private Flat tiles;
        private Path shape;
        private RectF tile;
        private float[] corners;

        @Override
        public void setBackground(Drawable background) {
            tiles = background instanceof Flat ? (Flat) background : null;
            // The tiles are drawn, and rows clipped to them, below.
            super.setBackground(tiles != null ? null : background);
            setClipToOutline(tiles == null);
        }

        /** The line between two rows, which becomes the room between two tiles. */
        private boolean isLine(View v) {
            ViewGroup.LayoutParams lp = v.getLayoutParams();
            return v.getClass() == View.class && lp != null && lp.height > 0 && lp.height <= dp(getContext(), GAP_DP);
        }

        /** The line that starts {@code v}, a group that shows and hides together with it; or null. */
        private View lineIn(View v) {
            if (!(v instanceof LinearLayout) || ((LinearLayout) v).getOrientation() != VERTICAL) return null;
            View first = ((LinearLayout) v).getChildAt(0);
            return first != null && isLine(first) && first.getVisibility() != GONE ? first : null;
        }

        private void makeRoom() {
            int gap = dp(getContext(), GAP_DP);
            for (int i = 0; i < getChildCount(); i++) {
                View v = getChildAt(i);
                if (!isLine(v)) v = lineIn(v);
                if (v == null) continue;
                if (v.getBackground() != null) v.setBackground(null);
                v.getLayoutParams().height = gap;
            }
        }

        @Override
        protected void dispatchDraw(Canvas canvas) {
            if (tiles == null) {
                super.dispatchDraw(canvas);
                return;
            }
            if (shape == null) {
                shape = new Path();
                tile = new RectF();
                corners = new float[8];
            }
            shape.rewind();
            float from = 0f;
            boolean first = true;
            for (int i = 0; i < getChildCount(); i++) {
                View v = getChildAt(i);
                if (v.getVisibility() == GONE) continue;
                View line = isLine(v) ? v : lineIn(v);
                if (line == null) continue;
                int top = line == v ? v.getTop() : v.getTop() + line.getTop();
                if (top > from) {
                    add(from, top, first, false);
                    first = false;
                }
                from = Math.min(getHeight(), top + line.getHeight());
            }
            if (getHeight() > from) add(from, getHeight(), first, true);
            int save = canvas.save();
            canvas.drawPath(shape, tiles.paint);
            canvas.clipPath(shape);
            super.dispatchDraw(canvas);
            canvas.restoreToCount(save);
        }

        private void add(float top, float bottom, boolean first, boolean last) {
            float outer = dp(getContext(), OUTER_DP), inner = dp(getContext(), INNER_DP);
            for (int i = 0; i < 8; i++) corners[i] = (i < 4 ? first : last) ? outer : inner;
            tile.set(0, top, getWidth(), bottom);
            shape.addRoundRect(tile, corners, Path.Direction.CW);
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            if (tiles != null) makeRoom();
            View first = null, last = null;
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                if (child.getVisibility() == GONE) continue;
                if (first == null) first = child;
                last = child;
            }
            if (first != top) {
                shift(top, -extraTop, 0);
                shift(first, extraTop, 0);
                top = first;
            }
            if (last != bottom) {
                shift(bottom, 0, -extraBottom);
                shift(last, 0, extraBottom);
                bottom = last;
            }
            super.onMeasure(widthSpec, heightSpec);
        }

        @Override
        public void onViewRemoved(View child) {
            super.onViewRemoved(child);
            if (child == top) {
                shift(top, -extraTop, 0);
                top = null;
            }
            if (child == bottom) {
                shift(bottom, 0, -extraBottom);
                bottom = null;
            }
        }

        private static void shift(View v, int dTop, int dBottom) {
            if (v == null || (dTop == 0 && dBottom == 0)) return;
            v.setPaddingRelative(v.getPaddingStart(), v.getPaddingTop() + dTop, v.getPaddingEnd(), v.getPaddingBottom() + dBottom);
        }
    }

    /** A setting's current value under its name: in the accent, as words. */
    public static TextView value(Context context, CharSequence s, Palette p) {
        TextView t = text(context, s, 14, p.accentInk, Typeface.DEFAULT);
        t.setLineSpacing(0, 1.15f);
        t.setPadding(0, dp(context, 3), 0, 0);
        return t;
    }

    /**
     * A thin line icon on a soft round backing, the way rows that open something show their icon.
     * {@code icon} is drawn at {@code iconDp} in the middle of a {@code sizeDp} disc.
     */
    public static FrameLayout iconWell(Context context, Palette p, Drawable icon, float sizeDp, float iconDp) {
        FrameLayout well = new FrameLayout(context);
        if (p.material != null) {
            well.setBackground(new ShapeFill(p.iconWell, ExpressiveShapes.COOKIE_9));
        } else {
            GradientDrawable disc = new GradientDrawable();
            disc.setShape(GradientDrawable.OVAL);
            disc.setColor(p.iconWell);
            well.setBackground(disc);
        }
        android.widget.ImageView i = new android.widget.ImageView(context);
        i.setImageDrawable(icon);
        i.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        well.addView(i, new FrameLayout.LayoutParams(dp(context, iconDp), dp(context, iconDp), Gravity.CENTER));
        well.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        well.setMinimumWidth(dp(context, sizeDp));
        well.setMinimumHeight(dp(context, sizeDp));
        return well;
    }

    /**
     * A part's own switch as a wide bar: "On" or "Off" in large words on a pill that takes a wash
     * of the accent while it's on, the switch at its end. A tap anywhere on the bar flips it, and the
     * bar follows the switch however it's flipped. Goes at the top of the part's page.
     */
    public static LinearLayout onBar(Context context, Palette p, SpringSwitch sw) {
        return onBar(context, p, sw, null, 0);
    }

    /**
     * The On bar with {@code lead} (a part's colored tile, {@code leadDp} across) before the words.
     * Words added after them with {@link #onBarExtra} (a "?") sit right after "On".
     */
    public static LinearLayout onBar(Context context, Palette p, SpringSwitch sw, View lead, float leadDp) {
        LinearLayout bar = new LinearLayout(context);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setMinimumHeight(dp(context, 62));
        bar.setPaddingRelative(dp(context, lead != null ? 16 : 26), dp(context, 8), dp(context, 22), dp(context, 8));
        GradientDrawable bg = pill(sw.isChecked() ? p.accentTint : p.card);
        if (p.rim != 0) bg.setStroke(Math.max(1, dp(context, 1)), p.rim);
        bar.setBackground(bg);
        if (lead != null) {
            LinearLayout.LayoutParams leadLp = new LinearLayout.LayoutParams(dp(context, leadDp), dp(context, leadDp));
            leadLp.setMarginEnd(dp(context, 14));
            bar.addView(lead, leadLp);
        }
        LinearLayout words = new LinearLayout(context);
        words.setGravity(Gravity.CENTER_VERTICAL);
        words.setTag("on_bar_words");
        TextView state = text(context, sw.isChecked() ? "On" : "Off", 18, p.text, SEMIBOLD);
        state.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        // A page can put its own word here after a flip (e.g. "Nothing picked"): see onBarState.
        state.setTag(ON_BAR_STATE);
        words.addView(state);
        bar.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        swLp.setMarginStart(dp(context, 12));
        bar.addView(sw, swLp);
        int[] shown = {sw.isChecked() ? 1 : 0};
        sw.setBackdrop(sw.isChecked() ? p.accentTint : p.card);
        sw.watch(on -> {
            sw.setBackdrop(on ? p.accentTint : p.card);
            state.setText(Tr.t(on ? "On" : "Off"));
            int from = shown[0] == 1 ? p.accentTint : p.card, to = on ? p.accentTint : p.card;
            shown[0] = on ? 1 : 0;
            if (from == to) return;
            ValueAnimator fade = ValueAnimator.ofFloat(0f, 1f);
            fade.setDuration(Motion.SHORT);
            fade.setInterpolator(Motion.EASE);
            fade.addUpdateListener(a -> bg.setColor(ColorMath.mix(from, to, (float) a.getAnimatedValue())));
            fade.start();
        });
        bar.setOnClickListener(v -> sw.toggle());
        return bar;
    }

    /** The tag of an {@link #onBar}'s "On" or "Off", for a page that words its state its own way. */
    public static final String ON_BAR_STATE = "on_bar_state";

    /** Adds {@code extra} (a small "?" button) right after an {@link #onBar}'s "On" or "Off". */
    public static void onBarExtra(LinearLayout bar, View extra) {
        View words = bar.findViewWithTag("on_bar_words");
        if (words instanceof LinearLayout) ((LinearLayout) words).addView(extra);
    }

    /** The color of the {@link #badge}. */
    public static final int BETA = 0xFFE8590C;

    /** The "Beta" badge, wherever a beta is named (menu rows, page titles, sheets). */
    public static TextView betaBadge(Context context, Palette p) {
        return badge(context, p, "Beta");
    }

    /**
     * The one badge for what isn't finished yet, "Beta" or "EXPERIMENTAL": orange words on a
     * faint orange pill, the words lighter in the dark.
     */
    public static TextView badge(Context context, Palette p, String words) {
        int ink = p.dark ? Color.rgb(Color.red(BETA) + (255 - Color.red(BETA)) * 35 / 100,
                Color.green(BETA) + (255 - Color.green(BETA)) * 35 / 100,
                Color.blue(BETA) + (255 - Color.blue(BETA)) * 35 / 100) : BETA;
        TextView badge = text(context, words, 12, ink, BOLD);
        badge.setLineSpacing(0, 1f);
        badge.setSingleLine(true);
        badge.setPadding(dp(context, 9), dp(context, 4), dp(context, 9), dp(context, 4));
        badge.setBackground(pill((BETA & 0x00FFFFFF) | (p.dark ? 0x33000000 : 0x1F000000)));
        return badge;
    }

    public static GradientDrawable pill(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(10000f);
        return d;
    }

    /**
     * Gives {@code view} an elastic press: it squeezes a little while
     * held and eases back to its size when let go, never past it (that would be clipped). Scale only, so nothing is laid out again.
     * Doesn't take the touch: clicks work as before.
     */
    @SuppressLint("ClickableViewAccessibility")
    public static void press(View view, float squeezeX, float squeezeY) {
        view.setOnTouchListener((v, e) -> {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate().scaleX(squeezeX).scaleY(squeezeY).setDuration(Motion.FAST).setInterpolator(Motion.EASE).start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate().scaleX(1f).scaleY(1f).setDuration(Motion.STANDARD).setInterpolator(Motion.EASE).start();
                    break;
                default:
                    break;
            }
            return false;
        });
    }

    public static void press(View view) {
        press(view, 0.94f, 0.92f);
    }

    /**
     * Gives {@code view} a touch area at least 48dp each way without changing its size or look:
     * a touch on its parent just around it goes to it. It follows the view into whatever parent
     * it's added to.
     */
    public static void reach(View view) {
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                Reach.add(v);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
            }
        });
        if (view.isAttachedToWindow()) Reach.add(view);
    }

    /** A parent's touch delegate for every view in it that {@link #reach} widens. */
    private static final class Reach extends TouchDelegate {
        private final ViewGroup parent;
        /** The delegate the parent had before, still asked about touches that aren't ours. */
        private final TouchDelegate before;
        private final List<View> views = new ArrayList<>();
        private final Rect area = new Rect();
        private View target;

        private Reach(ViewGroup parent, TouchDelegate before) {
            super(new Rect(), parent);
            this.parent = parent;
            this.before = before;
        }

        static void add(View view) {
            if (!(view.getParent() instanceof ViewGroup)) return;
            ViewGroup parent = (ViewGroup) view.getParent();
            TouchDelegate current = parent.getTouchDelegate();
            Reach reach = current instanceof Reach ? (Reach) current : new Reach(parent, current);
            if (!reach.views.contains(view)) reach.views.add(view);
            parent.setTouchDelegate(reach);
        }

        /** Where {@code v} takes touches, in the parent's content coordinates. */
        private Rect area(View v) {
            int min = dp(v.getContext(), 48);
            int left = v.getLeft() + Math.round(v.getTranslationX());
            int top = v.getTop() + Math.round(v.getTranslationY());
            int growX = Math.max(0, (min - v.getWidth()) / 2), growY = Math.max(0, (min - v.getHeight()) / 2);
            area.set(left - growX, top - growY, left + v.getWidth() + growX, top + v.getHeight() + growY);
            return area;
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            int action = e.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                target = null;
                int x = Math.round(e.getX()) + parent.getScrollX(), y = Math.round(e.getY()) + parent.getScrollY();
                for (int i = views.size() - 1; i >= 0; i--) {
                    View v = views.get(i);
                    if (v.getParent() != parent) {
                        views.remove(i);
                        continue;
                    }
                    if (v.isShown() && v.isEnabled() && area(v).contains(x, y)) {
                        target = v;
                        break;
                    }
                }
            }
            View v = target;
            if (v == null) return before != null && before.onTouchEvent(e);
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) target = null;
            float x = e.getX() + parent.getScrollX() - v.getLeft() - v.getTranslationX();
            float y = e.getY() + parent.getScrollY() - v.getTop() - v.getTranslationY();
            MotionEvent inside = MotionEvent.obtain(e);
            // A touch just outside the view lands on its edge.
            inside.setLocation(Math.max(0f, Math.min(v.getWidth() - 1f, x)), Math.max(0f, Math.min(v.getHeight() - 1f, y)));
            boolean handled = v.dispatchTouchEvent(inside);
            inside.recycle();
            return handled;
        }

        @Override
        public AccessibilityNodeInfo.TouchDelegateInfo getTouchDelegateInfo() {
            Map<Region, View> map = new HashMap<>();
            for (View v : views) {
                if (v.getParent() == parent && v.isShown()) map.put(new Region(area(v)), v);
            }
            return map.isEmpty() ? super.getTouchDelegateInfo() : new AccessibilityNodeInfo.TouchDelegateInfo(map);
        }
    }

    // endregion

    // region Icons

    public enum Icon { BACK, NEXT, PREV, RESET, EYE, BUILDS, PLUS, CHECK, DOTS }

    /** A line icon on a 24 unit grid, drawn at {@code sizeDp}. */
    public static Drawable icon(Context context, Icon kind, int color, float sizeDp) {
        return new IconDrawable(kind, color, dp(context, sizeDp), context.getResources().getDisplayMetrics().density);
    }

    private static final class IconDrawable extends Drawable {
        private final Icon kind;
        private final int size;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        IconDrawable(Icon kind, int color, int size, float density) {
            this.kind = kind;
            this.size = size;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            // On the 24 unit grid: draw() scales the canvas to the icon's size.
            paint.setStrokeWidth(2f);
        }

        @Override
        public int getIntrinsicWidth() {
            return size;
        }

        @Override
        public int getIntrinsicHeight() {
            return size;
        }

        @Override
        public void draw(Canvas canvas) {
            float s = getBounds().width() / 24f;
            int save = canvas.save();
            canvas.translate(getBounds().left, getBounds().top);
            canvas.scale(s, s);
            // Arrows that point along the reading direction turn around when it's right to left.
            if ((kind == Icon.BACK || kind == Icon.NEXT || kind == Icon.PREV)
                    && getLayoutDirection() == android.view.View.LAYOUT_DIRECTION_RTL) {
                canvas.translate(24f, 0f);
                canvas.scale(-1f, 1f);
            }
            path.reset();
            paint.setStyle(Paint.Style.STROKE);
            switch (kind) {
                case BACK:
                case PREV:
                    path.moveTo(15, 4);
                    path.lineTo(7, 12);
                    path.lineTo(15, 20);
                    canvas.drawPath(path, paint);
                    break;
                case NEXT:
                    path.moveTo(9, 5);
                    path.lineTo(16, 12);
                    path.lineTo(9, 19);
                    canvas.drawPath(path, paint);
                    break;
                case RESET:
                    canvas.drawArc(5, 5, 19, 19, -30, 290, false, paint);
                    path.moveTo(19.4f, 3.5f);
                    path.lineTo(19.2f, 8.2f);
                    path.lineTo(14.6f, 7.6f);
                    canvas.drawPath(path, paint);
                    break;
                case EYE:
                    path.moveTo(2.5f, 12);
                    path.cubicTo(5.5f, 6.5f, 18.5f, 6.5f, 21.5f, 12);
                    path.cubicTo(18.5f, 17.5f, 5.5f, 17.5f, 2.5f, 12);
                    canvas.drawPath(path, paint);
                    canvas.drawCircle(12, 12, 3, paint);
                    break;
                case BUILDS:
                    canvas.drawRoundRect(4, 9, 20, 20, 3, 3, paint);
                    path.moveTo(6.5f, 5.5f);
                    path.lineTo(17.5f, 5.5f);
                    canvas.drawPath(path, paint);
                    break;
                case PLUS:
                    path.moveTo(12, 5);
                    path.lineTo(12, 19);
                    path.moveTo(5, 12);
                    path.lineTo(19, 12);
                    canvas.drawPath(path, paint);
                    break;
                case CHECK:
                    path.moveTo(5, 12.5f);
                    path.lineTo(10, 17);
                    path.lineTo(19, 7.5f);
                    canvas.drawPath(path, paint);
                    break;
                case DOTS:
                    paint.setStyle(Paint.Style.FILL);
                    canvas.drawCircle(6, 12, 1.8f, paint);
                    canvas.drawCircle(12, 12, 1.8f, paint);
                    canvas.drawCircle(18, 12, 1.8f, paint);
                    break;
                default:
                    break;
            }
            canvas.restoreToCount(save);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }

    /**
     * A button for the top of a page. Back is a round piece of glass (see {@link #floatingDisc});
     * every other action is its plain icon, as page tools are.
     */
    public static View roundButton(Context context, Palette p, Icon kind, String description, Runnable action) {
        FrameLayout b = new FrameLayout(context);
        // Every round button at the top is the same piece of glass as Back.
        floatingDisc(context, p, b);
        android.widget.ImageView i = new android.widget.ImageView(context);
        i.setImageDrawable(icon(context, kind, p.icon, 22));
        b.addView(i, new FrameLayout.LayoutParams(dp(context, 22), dp(context, 22), Gravity.CENTER));
        b.setContentDescription(Tr.t(description));
        b.setClickable(true);
        b.setFocusable(true);
        b.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            action.run();
        });
        press(b, 0.9f, 0.84f);
        // 44dp across: touches just around it count too.
        reach(b);
        return b;
    }

    /**
     * Makes {@code b} the back (or close) button: a round piece of glass, a light see-through fill
     * with a bright edge, sitting on the page's {@link Glass} band, which does the blurring for it.
     */
    public static void floatingDisc(Context context, Palette p, View b) {
        if (p.material != null) {
            b.setBackground(new Morph(p.glassFill, dp(context, 22), dp(context, 12)));
            return;
        }
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(p.glassFill);
        bg.setStroke(Math.max(1, dp(context, 1)), p.glassRim);
        b.setBackground(bg);
    }

    /** A soft round wash while pressed, for a plain icon button; nothing at rest. */
    public static Drawable pressWash(Context context, Palette p, boolean round) {
        GradientDrawable on = new GradientDrawable();
        if (round) on.setShape(GradientDrawable.OVAL);
        on.setColor(p.idle);
        android.graphics.drawable.StateListDrawable wash = new android.graphics.drawable.StateListDrawable();
        wash.addState(new int[]{android.R.attr.state_pressed}, on);
        wash.addState(new int[]{}, new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        wash.setExitFadeDuration(200);
        return wash;
    }

    /**
     * A full width pill button. {@code primary} fills it with the accent; otherwise it's a card
     * colored pill.
     */
    public static TextView button(Context context, Palette p, CharSequence label, boolean primary, Runnable action) {
        boolean material = p.material != null;
        TextView b = text(context, label, 16, primary ? (material ? p.material.onPrimary : Color.WHITE) : p.text, BOLD);
        b.setGravity(Gravity.CENTER);
        // Clear of the pill's round ends; a label that still doesn't fit ends in an ellipsis.
        b.setPadding(dp(context, 18), 0, dp(context, 18), 0);
        b.setSingleLine(true);
        b.setEllipsize(android.text.TextUtils.TruncateAt.END);
        if (material) {
            // About half of any of the buttons' heights, so it's round at rest.
            b.setBackground(new Morph(primary ? p.material.primary : p.second, dp(context, 26), dp(context, 14)));
        } else {
            b.setBackground(pill(primary ? p.accent : p.second));
        }
        b.setClickable(true);
        b.setFocusable(true);
        b.setOnClickListener(v -> action.run());
        press(b);
        return b;
    }

    /** A button on a card or a sheet, where the usual quiet one, as white as the card, would have no shape. */
    public static TextView cardButton(Context context, Palette p, CharSequence label, boolean primary, Runnable action) {
        TextView b = button(context, p, label, primary, action);
        if (!primary && p.material == null) b.setBackground(pill(p.track));
        return b;
    }

    // endregion

    // region Pill slider

    /**
     * A slider: its name on a line at the start with its value in the accent at the end, and under
     * them a thin track, filled in the accent up to a round white thumb (right to left, it all
     * mirrors). A tap near the thumb and sideways drags set it; vertical drags are left to the page's
     * scrolling. An optional tick across the track marks the app's own (or the default) value.
     */
    public static final class PillSlider extends View {
        public interface Listener {
            void onChanged(int value, boolean fromUser);
        }

        public interface Format {
            String format(int value);
        }

        private final Palette p;
        private final float density;
        private final int min, max;
        private int value;
        private int stock = Integer.MIN_VALUE;
        private String label;
        private Format format;
        private Listener listener;
        private Runnable onRelease;
        /** A line icon before the label, or null; drawn in the label's color. */
        private Drawable icon;
        private android.graphics.ColorFilter iconOnTrack;
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint notchPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        /** The glass style's thumb, and what's under it. */
        private final GlassKnob glassKnob;
        private final GlassKnob.Track under = new GlassKnob.Track();
        private final MaterialControls material;
        private final int slop;
        private float downX, downY;
        private boolean dragging, decided;
        /** 0 at rest, 1 held (a little past 1 as it springs): glass clears to a lens, Material's handle thins. */
        private float lens;
        private ValueAnimator lensAnim;

        public PillSlider(Context context, Palette p, String label, int min, int max, int value) {
            super(context);
            this.p = p;
            this.density = context.getResources().getDisplayMetrics().density;
            this.label = Tr.t(label);
            this.min = min;
            this.max = max;
            this.value = clamp(value);
            trackPaint.setColor(p.track);
            fillPaint.setColor(p.accent);
            textPaint.setTypeface(REGULAR);
            valuePaint.setTypeface(SEMIBOLD);
            valuePaint.setColor(p.accentInk);
            thumbPaint.setColor(Color.WHITE);
            // A soft shadow under the thumb; drawn on the GPU from Android 9, before it needs a software layer.
            thumbPaint.setShadowLayer(SOLID_BLUR * density, 0, density, p.dark ? 0x66000000 : 0x40000000);
            if (Build.VERSION.SDK_INT < 28) setLayerType(LAYER_TYPE_SOFTWARE, null);
            notchPaint.setColor(p.tick);
            material = new MaterialControls(density);
            glassKnob = new GlassKnob(density);
            // Like iOS's, it draws the fill's end forward a little as it passes over it.
            glassKnob.setMagnify(1.18f);
            slop = ViewConfiguration.get(context).getScaledTouchSlop();
            setFocusable(true);
            setClickable(true);
        }

        /** Glass and Material: the thumb changes while held, and back after. The solid one doesn't. */
        private void setLens(boolean held) {
            float target = held ? 1f : 0f;
            if (lensAnim != null) lensAnim.cancel();
            int style = controls(p.dark);
            if (style == SOLID || lens == target) {
                lens = target;
                return;
            }
            lensAnim = ValueAnimator.ofFloat(lens, target);
            lensAnim.setDuration(style == MATERIAL ? MaterialControls.SPRING_MS
                    : held ? GlassKnob.SWELL_IN_MS : GlassKnob.SWELL_OUT_MS);
            lensAnim.setInterpolator(style == MATERIAL ? MaterialControls.SPRING : GlassKnob.SWELL);
            lensAnim.addUpdateListener(a -> {
                lens = (float) a.getAnimatedValue();
                invalidate();
            });
            lensAnim.start();
        }

        public void setListener(Listener listener) {
            this.listener = listener;
        }

        public void setOnRelease(Runnable onRelease) {
            this.onRelease = onRelease;
        }

        public void setFormat(Format format) {
            this.format = format;
            invalidate();
        }

        /** Marks {@code stock} with a line through the pill; {@link Integer#MIN_VALUE} for none. */
        public void setStock(int stock) {
            this.stock = stock;
            invalidate();
        }

        public void setLabel(String label) {
            this.label = Tr.t(label);
            invalidate();
        }

        /** Puts a line icon before the name, in the text color. Null for none. */
        public void setIcon(Drawable icon) {
            this.icon = icon;
            iconOnTrack = new android.graphics.PorterDuffColorFilter(p.text, PorterDuff.Mode.SRC_IN);
            invalidate();
        }

        /** {@code v} sp in pixels: the words follow the font size the user picked. */
        private float sp(float v) {
            return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, v, getResources().getDisplayMetrics());
        }

        /** Where the name starts: after the icon, when there is one. */
        private float labelStart() {
            return icon != null ? (19 + 10) * density : 0f;
        }

        /** The slider's height: its name and value on a line, then the track. */
        public static final int HEIGHT_DP = 64;

        /**
         * Its height as drawn now. The glass one is worked out from its knob ({@link GlassKnob}):
         * room under the track for the swelled lens and its shadow, and above it for the lens, which
         * may come a little over the bottom of the line of words.
         */
        private int heightDp() {
            int style = controls(p.dark);
            if (style == MATERIAL) return (int) (WORDS_DP + 4 + MaterialControls.HANDLE_H);
            if (style == SOLID) return HEIGHT_DP;
            return (int) Math.ceil(WORDS_DP - 8 + GlassKnob.reachUp(LENS_H) + GlassKnob.reachDown(LENS_H));
        }
        /** How tall the line of words at the top is: a tap there on the value types one. */
        public static final int WORDS_DP = 26;

        /**
         * How far in from either side the thumb's center stops: the track runs between those. The
         * glass thumb leaves room for its lens, which is wider than the thumb.
         */
        private float knob() {
            int style = controls(p.dark);
            // Material: only the handle's own half, its track runs edge to edge.
            if (style == MATERIAL) return MaterialControls.HANDLE_W / 2f * density;
            // Glass: the swelled lens and its shadow stay inside the slider at either end.
            // Solid: its thumb's shadow does too.
            return (style == GLASS ? GlassKnob.reachX(LENS_W) : SOLID_R + SOLID_BLUR) * density;
        }

        private float trackY() {
            int style = controls(p.dark);
            return getHeight() - (style == MATERIAL ? MaterialControls.HANDLE_H / 2f
                    : style == GLASS ? GlassKnob.reachDown(LENS_H) : 18) * density;
        }

        /** The solid style's thumb: its radius and how far its shadow blurs. */
        private static final float SOLID_R = 12, SOLID_BLUR = 3;
        private static final float THUMB_W = GlassKnob.THUMB_W, THUMB_H = GlassKnob.THUMB_H;
        private static final float LENS_W = GlassKnob.SLIDER_LENS_W, LENS_H = GlassKnob.SLIDER_LENS_H;

        public int value() {
            return value;
        }

        public void setValue(int v) {
            v = clamp(v);
            if (v == value) return;
            value = v;
            invalidate();
        }

        private int clamp(int v) {
            return Math.max(min, Math.min(max, v));
        }

        private String valueText() {
            return format != null ? format.format(value) : String.valueOf(value);
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            measured = controls(p.dark);
            setMeasuredDimension(MeasureSpec.getSize(widthSpec), Dims.dp(density, heightDp()));
        }

        private float fraction(int v) {
            return max == min ? 0f : (v - min) / (float) (max - min);
        }

        /** Where on the track {@code v} sits, measured from the start edge. */
        private float knobAt(float f) {
            float r = knob();
            return r + f * Math.max(1f, getWidth() - 2 * r);
        }

        /** The style it was last measured for: drawn in another, it would not fit its room. */
        private int measured;

        @Override
        protected void onDraw(Canvas canvas) {
            MaterialControls.Colors colors = materialColors(p.dark);
            boolean glass = colors == null && glassControls();
            if ((colors != null ? MATERIAL : glass ? GLASS : SOLID) != measured) {
                // The style changed since it was laid out: lay it out again at its new height.
                requestLayout();
                return;
            }
            float w = getWidth(), r = knob(), y = trackY();
            boolean rtl = Dims.isRtl(this);
            if (colors != null) {
                // As words, the menu's own accent has a shade of its own; Material's primary reads as it is.
                boolean ink = colors.followsAccent;
                colors = material.resolve(colors, p.accent);
                boolean marked = stock != Integer.MIN_VALUE && stock > min && stock < max;
                material.drawSlider(canvas, colors, w, knobAt(fraction(value)), y,
                        marked ? knobAt(fraction(stock)) : -1f, lens, rtl);
                valuePaint.setColor(ink ? p.accentInk : colors.primary);
                drawWords(canvas, w);
                return;
            }
            valuePaint.setColor(p.accentInk);
            // Glass: a thin track like iOS's.
            float half = (glass ? 2.25f : 3f) * density;
            // Glass: iOS's quiet grey track. Both fill with the accent, the user's color.
            trackPaint.setColor(glass ? GlassKnob.sliderGrey(p.dark) : p.track);
            fillPaint.setColor(p.accent);
            // The track, then its filled part up to the thumb.
            rect.set(r - half, y - half, w - r + half, y + half);
            canvas.drawRoundRect(rect, half, half, trackPaint);
            float at = knobAt(fraction(value));
            float x = rtl ? w - at : at;
            if (rtl) rect.set(x, y - half, w - r + half, y + half);
            else rect.set(r - half, y - half, x, y + half);
            canvas.drawRoundRect(rect, half, half, fillPaint);
            // The app's own (or the default) value: a short tick across the track.
            if (stock != Integer.MIN_VALUE && stock > min && stock < max) {
                float sx = knobAt(fraction(stock));
                if (rtl) sx = w - sx;
                boolean covered = rtl ? sx > x : sx < x;
                notchPaint.setColor(covered ? 0x99FFFFFF : p.tick);
                float tw = 0.9f * density, th = 6 * density;
                canvas.drawRect(sx - tw, y - th, sx + tw, y + th, notchPaint);
            }
            if (glass) drawGlassThumb(canvas, x, y, r, half, w, rtl);
            else canvas.drawCircle(x, y, SOLID_R * density, thumbPaint);
            drawWords(canvas, w);
        }

        /** The glass thumb ({@link GlassKnob}): a white capsule, swelling into a lens while dragged. */
        private void drawGlassThumb(Canvas canvas, float x, float y, float r, float half, float w, boolean rtl) {
            under.left = r - half;
            under.right = w - r + half;
            under.centerY = y;
            under.half = half;
            under.track = trackPaint.getColor();
            under.fill = fillPaint.getColor();
            // The lens works left to right: mirrored, it shows the track without its fill's edge.
            under.fillX = rtl ? -1e6f : x;
            if (rtl) under.track = fillPaint.getColor();
            under.bg = p.card;
            float halfW = (THUMB_W + (LENS_W - THUMB_W) * lens) * density / 2f;
            float halfH = (THUMB_H + (LENS_H - THUMB_H) * lens) * density / 2f;
            glassKnob.draw(canvas, x, y, halfW, halfH, lens, under, p.dark);
        }

        private void drawWords(Canvas canvas, float w) {
            boolean rtl = Dims.isRtl(this);
            float lineMid = WORDS_DP * density / 2f;
            if (icon != null) {
                int size = Dims.dp(density, 19);
                int left = rtl ? Math.round(w) - size : 0;
                int top = Math.round(lineMid - size / 2f);
                icon.setBounds(left, top, left + size, top + size);
                icon.setColorFilter(iconOnTrack);
                icon.draw(canvas);
            }
            textPaint.setTypeface(REGULAR);
            textPaint.setTextSize(sp(17));
            textPaint.setColor(p.text);
            float base = lineMid - (textPaint.descent() + textPaint.ascent()) / 2f;
            String vt = valueText();
            Paint vp = valuePaint;
            vp.setTextSize(sp(14));
            float vw = vp.measureText(vt);
            // The name gives way to the value: cut with an ellipsis if they'd meet.
            float room = w - labelStart() - vw - 12 * density;
            String shown = room > 0 ? Dims.drawn(TextUtils.ellipsize(label, new android.text.TextPaint(textPaint), room,
                    TextUtils.TruncateAt.END).toString()) : "";
            canvas.drawText(shown, rtl ? w - labelStart() - textPaint.measureText(shown) : labelStart(), base, textPaint);
            float vBase = lineMid - (vp.descent() + vp.ascent()) / 2f;
            canvas.drawText(vt, rtl ? 0 : w - vw, vBase, vp);
        }

        @SuppressLint("ClickableViewAccessibility")
        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (!isEnabled()) return false;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = e.getX();
                    downY = e.getY();
                    dragging = false;
                    decided = false;
                    if (nearKnob(downX)) setLens(true);
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (!decided) {
                        float dx = Math.abs(e.getX() - downX), dy = Math.abs(e.getY() - downY);
                        if (dx < slop && dy < slop) return true;
                        decided = true;
                        if (dy > dx) {
                            setLens(false);
                            return false;
                        }
                        dragging = true;
                        setLens(true);
                        ViewParent parent = getParent();
                        if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
                    }
                    if (dragging) setFromX(e.getX());
                    return true;
                case MotionEvent.ACTION_UP:
                    // A tap only counts near the knob (the fill's end): one anywhere else on the
                    // track would move the value by accident.
                    if (!decided && nearKnob(e.getX())) setFromX(e.getX());
                    // fall through
                case MotionEvent.ACTION_CANCEL:
                    dragging = false;
                    setLens(false);
                    if (onRelease != null) onRelease.run();
                    return true;
                default:
                    return true;
            }
        }

        /** {@code x} measured from the start edge, whichever way the slider is laid out. */
        private float fromStart(float x) {
            return Dims.isRtl(this) ? getWidth() - x : x;
        }

        /** Whether {@code x} is within the knob's width and a small margin of where the fill ends. */
        private boolean nearKnob(float x) {
            // At least a finger's width around it: Material's handle is thin.
            float reach = Math.max(24 * density, knob() + 14 * density);
            return Math.abs(fromStart(x) - knobAt(fraction(value))) <= reach;
        }

        private void setFromX(float x) {
            float r = knob();
            float f = (fromStart(x) - r) / Math.max(1f, getWidth() - 2 * r);
            int v = clamp(Math.round(min + Math.max(0f, Math.min(1f, f)) * (max - min)));
            if (v == value) return;
            value = v;
            performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            invalidate();
            if (listener != null) listener.onChanged(v, true);
        }

        @Override
        public CharSequence getAccessibilityClassName() {
            return android.widget.SeekBar.class.getName();
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            info.setContentDescription(label + ", " + valueText());
            info.setRangeInfo(AccessibilityNodeInfo.RangeInfo.obtain(
                    AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_INT, min, max, value));
            if (isEnabled() && value < max) info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);
            if (isEnabled() && value > min) info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);
        }

        @Override
        public boolean performAccessibilityAction(int action, Bundle arguments) {
            int step = action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD ? 1
                    : action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD ? -1 : 0;
            if (step == 0) return super.performAccessibilityAction(action, arguments);
            // Greyed out, it doesn't move for TalkBack either.
            if (!isEnabled()) return false;
            int v = clamp(value + step);
            if (v == value) return false;
            value = v;
            invalidate();
            if (listener != null) listener.onChanged(v, true);
            if (onRelease != null) onRelease.run();
            return true;
        }
    }

    // endregion

    // region Segmented control

    /**
     * A row of choices in a grey pill, the chosen one on a dark pill (light in the dark) with white
     * words, which glides.
     * Chosen -1 shows no pill until one is tapped; {@link #accent} puts the pill in the accent.
     */
    public static final class Segmented extends View {
        public interface Listener {
            void onPicked(int index);
        }

        private final Palette p;
        private final float density;
        private final String[] labels;
        private int chosen;
        /** Where the pill is, in tabs (0 is the first). */
        private float at;
        private ValueAnimator glide;
        private Listener listener;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final float heightDp, textSp;
        private final int slop;
        private float downX, downY, grabOffset;
        private boolean dragging;
        private int hovered;
        private boolean accent;

        public Segmented(Context context, Palette p, String[] labels, int chosen, float heightDp, float textSp) {
            super(context);
            this.p = p;
            this.density = context.getResources().getDisplayMetrics().density;
            this.labels = new String[labels.length];
            for (int i = 0; i < labels.length; i++) this.labels[i] = Tr.t(labels[i]);
            this.chosen = chosen;
            this.at = chosen;
            this.hovered = chosen;
            this.heightDp = heightDp;
            this.textSp = textSp;
            this.slop = ViewConfiguration.get(context).getScaledTouchSlop();
            // Shorter than a finger: touches just above and below it count too.
            reach(this);
            textPaint.setTextAlign(Paint.Align.CENTER);
            setClickable(true);
            setFocusable(true);
        }

        public void setListener(Listener listener) {
            this.listener = listener;
        }

        /** The chosen pill in the accent with white words, for a choice that changes something. */
        public void accent() {
            accent = true;
            invalidate();
        }

        public int chosen() {
            return chosen;
        }

        public void setChosen(int index, boolean animate) {
            if (index == chosen && at == index) return;
            chosen = index;
            hovered = index;
            if (glide != null) glide.cancel();
            if (!animate) {
                at = index;
                invalidate();
                return;
            }
            glideTo(index);
        }

        /** Slides the pill to a tab. It never goes past it, so it stays inside the track. */
        private void glideTo(int index) {
            if (glide != null) glide.cancel();
            if (index < 0) {
                invalidate();
                return;
            }
            if (at == index) {
                invalidate();
                return;
            }
            glide = ValueAnimator.ofFloat(at, index);
            glide.setDuration(300);
            glide.setInterpolator(Motion.EASE);
            glide.addUpdateListener(a -> {
                at = (float) a.getAnimatedValue();
                invalidate();
            });
            glide.start();
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            setMeasuredDimension(MeasureSpec.getSize(widthSpec), Dims.dp(density, heightDp));
        }

        private float pad() {
            return 3 * density;
        }

        private float cell() {
            return (getWidth() - 2 * pad()) / labels.length;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight(), pad = pad();
            if (p.material != null) {
                drawConnected(canvas, w, h);
                return;
            }
            paint.clearShadowLayer();
            // On a card the track takes the switch track color, so it reads against the card.
            paint.setColor(accent ? p.track : p.seg);
            rect.set(0, 0, w, h);
            canvas.drawRoundRect(rect, h / 2f, h / 2f, paint);
            float cell = cell();
            if (chosen >= 0 || dragging) {
                float left = pad + at * cell;
                // The first choice sits at the start: on the right when laid out right to left.
                if (Dims.isRtl(this)) left = w - left - cell;
                rect.set(left, pad, left + cell, h - pad);
                paint.setColor(accent ? p.accent : p.segPill);
                float r = rect.height() / 2f;
                canvas.drawRoundRect(rect, r, r, paint);
            }
            // The words follow the font size the user picked. One that would run past its tab
            // at a large size shrinks to fit it.
            float size = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, textSp, getResources().getDisplayMetrics());
            float room = cell - 6 * density;
            int lit = dragging ? hovered : chosen;
            for (int i = 0; i < labels.length; i++) {
                boolean sel = i == lit;
                textPaint.setTypeface(sel ? SEMIBOLD : REGULAR);
                textPaint.setColor(sel ? (accent ? Color.WHITE : p.segPillText) : p.text);
                textPaint.setTextSize(size);
                float wide = textPaint.measureText(labels[i]);
                if (wide > room && room > 0) textPaint.setTextSize(size * room / wide);
                float base = h / 2f - (textPaint.descent() + textPaint.ascent()) / 2f;
                float center = pad + (i + 0.5f) * cell;
                canvas.drawText(Dims.drawn(labels[i]), Dims.isRtl(this) ? w - center : center, base, textPaint);
            }
        }

        /** {@code x} measured from the start edge, whichever way the control is laid out. */
        private float fromStart(float x) {
            return Dims.isRtl(this) ? getWidth() - x : x;
        }

        /**
         * The Material look: a button for each choice, close together, the chosen one round and in
         * the accent. As the choice moves, one button's corners open and the other's close.
         */
        private void drawConnected(Canvas canvas, float w, float h) {
            float gap = 2 * density, cell = (w - gap * (labels.length - 1)) / labels.length, round = h / 2f,
                    inner = Math.min(round, 8 * density);
            boolean rtl = Dims.isRtl(this);
            float size = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, textSp, getResources().getDisplayMetrics());
            for (int i = 0; i < labels.length; i++) {
                float on = chosen < 0 && !dragging ? 0f : Math.max(0f, 1f - Math.abs(at - i));
                float left = i * (cell + gap);
                if (rtl) left = w - left - cell;
                rect.set(left, 0, left + cell, h);
                float side = ColorMath.lerp(inner, round, on);
                boolean first = i == 0, last = i == labels.length - 1;
                float l = (rtl ? last : first) ? round : side, r = (rtl ? first : last) ? round : side;
                for (int k = 0; k < 8; k++) corners[k] = k < 2 || k > 5 ? l : r;
                shape.rewind();
                shape.addRoundRect(rect, corners, Path.Direction.CW);
                paint.setColor(ColorMath.mix(p.seg, p.segPill, on));
                canvas.drawPath(shape, paint);
                textPaint.setTypeface(on > 0.5f ? SEMIBOLD : REGULAR);
                textPaint.setColor(on > 0.5f ? p.segPillText : p.text);
                textPaint.setTextSize(size);
                float room = cell - 12 * density, wide = textPaint.measureText(labels[i]);
                if (wide > room && room > 0) textPaint.setTextSize(size * room / wide);
                canvas.drawText(Dims.drawn(labels[i]), rect.centerX(), h / 2f - (textPaint.descent() + textPaint.ascent()) / 2f,
                        textPaint);
            }
        }

        private final Path shape = new Path();
        private final float[] corners = new float[8];

        private int indexAt(float x) {
            int i = (int) ((fromStart(x) - pad()) / cell());
            return Math.max(0, Math.min(labels.length - 1, i));
        }

        @SuppressLint("ClickableViewAccessibility")
        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (!isEnabled()) return false;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN: {
                    downX = e.getX();
                    downY = e.getY();
                    dragging = false;
                    // Held on the pill: it moves with the finger from where it was grabbed.
                    // Anywhere else: a drag brings it under the finger.
                    grabOffset = indexAt(downX) == chosen ? (fromStart(downX) - pad()) / cell() - 0.5f - at : 0f;
                    return true;
                }
                case MotionEvent.ACTION_MOVE: {
                    float dx = e.getX() - downX, dy = e.getY() - downY;
                    if (!dragging && Math.abs(dx) > slop && Math.abs(dx) > Math.abs(dy)) {
                        dragging = true;
                        ViewParent parent = getParent();
                        if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
                        if (glide != null) glide.cancel();
                    }
                    if (dragging) {
                        int last = labels.length - 1;
                        at = Math.max(0f, Math.min(last, (fromStart(e.getX()) - pad()) / cell() - 0.5f - grabOffset));
                        int near = Math.round(at);
                        if (near != hovered) {
                            hovered = near;
                            performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                        }
                        invalidate();
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    int pick = chosen;
                    if (dragging) pick = hovered;
                    else if (e.getActionMasked() == MotionEvent.ACTION_UP) pick = indexAt(e.getX());
                    // Nothing was chosen: the pill shows up where it's tapped, without a glide.
                    if (chosen < 0 && pick >= 0 && !dragging) at = pick;
                    boolean changed = pick != chosen;
                    dragging = false;
                    chosen = pick;
                    hovered = pick;
                    glideTo(pick);
                    if (changed) {
                        if (e.getActionMasked() == MotionEvent.ACTION_UP) performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                        if (listener != null) listener.onPicked(pick);
                    }
                    return true;
                }
                default:
                    return true;
            }
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            info.setContentDescription(TextUtils.join(", ", labels) + ". "
                    + (chosen >= 0 ? Tr.f("%s chosen", labels[chosen]) : Tr.t("Nothing chosen")));
        }
    }

    // endregion

    // region Glass

    /**
     * The menu's glass: what scrolls behind it, blurred, under a light wash and a bright edge.
     * As a {@link #BAR} it's a pill (a floating action bar); as a {@link #BAND} it's the strip
     * along the top of a page, fading out at its bottom, under the page's round buttons.
     * <p>
     * It costs about what the glass bar does: the content behind it is recorded at a
     * quarter of its size and blurred once, again only when the page scrolls or is laid out. No
     * compositing layers, nothing redrawn while the page sits still. Before Android 12, where
     * there's no blur, it's a near solid fill.
     */
    @SuppressLint({"NewApi", "ViewConstructor"})
    public static final class Glass extends FrameLayout {
        public static final int BAR = 0, BAND = 1;
        private static final float SCALE = 0.25f;

        private final Palette p;
        private final int kind;
        private final float density;
        private final float blurPx;
        private View source;
        private RenderNode node;
        private float nodeBlur = -1f;
        private final Paint washPaint = new Paint();
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fadePaint = new Paint();
        private final RectF rect = new RectF();
        private final int[] here = new int[2], there = new int[2];
        private int fadeHeight = -1;
        private final ViewTreeObserver.OnScrollChangedListener onScroll = this::invalidate;
        private final ViewTreeObserver.OnGlobalLayoutListener onLayout = this::invalidate;

        public Glass(Context context, Palette p, int kind) {
            super(context);
            this.p = p;
            this.kind = kind;
            this.density = context.getResources().getDisplayMetrics().density;
            this.blurPx = (kind == BAR ? 18 : 14) * density;
            setWillNotDraw(false);
            rimPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setStrokeWidth(Math.max(1f, density));
            rimPaint.setColor(p.dark ? 0x24FFFFFF : 0xCCFFFFFF);
            fadePaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
            if (kind == BAR) {
                setOutlineProvider(new ViewOutlineProvider() {
                    @Override
                    public void getOutline(View view, Outline outline) {
                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), view.getHeight() / 2f);
                    }
                });
                setClipToOutline(true);
                setElevation(8 * density);
                if (Build.VERSION.SDK_INT >= 28) {
                    setOutlineAmbientShadowColor(p.dark ? Color.BLACK : 0xFF141428);
                    setOutlineSpotShadowColor(p.dark ? Color.BLACK : 0xFF141428);
                }
            }
        }

        /** What's behind it, usually the page's ScrollView (its scrolling is followed). */
        public void setSource(View source) {
            this.source = source;
            invalidate();
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            getViewTreeObserver().addOnScrollChangedListener(onScroll);
            getViewTreeObserver().addOnGlobalLayoutListener(onLayout);
        }

        @Override
        protected void onDetachedFromWindow() {
            getViewTreeObserver().removeOnScrollChangedListener(onScroll);
            getViewTreeObserver().removeOnGlobalLayoutListener(onLayout);
            // The recorded page is of no use while it's off screen.
            if (node != null) node.discardDisplayList();
            super.onDetachedFromWindow();
        }

        private boolean blurs(Canvas canvas) {
            return p.material == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && canvas.isHardwareAccelerated()
                    && source != null && source.isAttachedToWindow();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth(), h = getHeight();
            if (w <= 0 || h <= 0) return;
            boolean blur = blurs(canvas);
            if (kind == BAND) {
                // Only once the page has scrolled under it: at the top there's nothing to blur,
                // and the page's own title stays sharp.
                float shown = source instanceof ScrollView
                        ? Math.min(1f, source.getScrollY() / (24f * density)) : 1f;
                if (shown <= 0f) return;
                int layer = canvas.saveLayerAlpha(0, 0, w, h, Math.round(255 * shown));
                if (blur) drawBlur(canvas, w, h);
                washPaint.setColor(blur ? (p.bg & 0x00FFFFFF) | 0xCC000000 : p.bg);
                canvas.drawRect(0, 0, w, h, washPaint);
                updateFade(h);
                canvas.drawRect(0, 0, w, h, fadePaint);
                canvas.restoreToCount(layer);
                return;
            }
            if (p.material != null) {
                canvas.drawColor(p.material.surfaceHighest);
                return;
            }
            if (blur) drawBlur(canvas, w, h);
            int wash = p.dark ? 0x8C28283A : 0x99F9F9FB;
            washPaint.setColor(blur ? wash : (p.card & 0x00FFFFFF) | 0xF2000000);
            canvas.drawRect(0, 0, w, h, washPaint);
            float inset = rimPaint.getStrokeWidth() / 2f;
            rect.set(inset, inset, w - inset, h - inset);
            canvas.drawRoundRect(rect, h / 2f, h / 2f, rimPaint);
        }

        private void updateFade(int h) {
            if (h == fadeHeight) return;
            fadeHeight = h;
            // Solid down past the buttons on it, then a short fade: content shows sharp only below them.
            fadePaint.setShader(new LinearGradient(0, 0, 0, h, new int[]{Color.BLACK, Color.BLACK, Color.TRANSPARENT},
                    new float[]{0f, 0.8f, 1f}, Shader.TileMode.CLAMP));
        }

        private void drawBlur(Canvas canvas, int w, int h) {
            if (node == null) node = new RenderNode("FluidGlass");
            float r = blurPx * SCALE;
            if (r != nodeBlur) {
                node.setRenderEffect(RenderEffect.createBlurEffect(r, r, Shader.TileMode.CLAMP));
                nodeBlur = r;
            }
            int sw = Math.max(1, Math.round(w * SCALE)), sh = Math.max(1, Math.round(h * SCALE));
            node.setPosition(0, 0, sw, sh);
            getLocationInWindow(here);
            source.getLocationInWindow(there);
            RecordingCanvas rc = node.beginRecording(sw, sh);
            try {
                rc.drawColor(p.bg);
                rc.scale(SCALE, SCALE);
                rc.translate(there[0] - here[0], there[1] - here[1]);
                // A ScrollView's own drawing leaves its scroll to the view drawing it: apply it here.
                if (source instanceof ScrollView || source instanceof android.widget.HorizontalScrollView) {
                    rc.translate(-source.getScrollX(), -source.getScrollY());
                }
                source.draw(rc);
            } finally {
                node.endRecording();
            }
            int save = canvas.save();
            canvas.scale(1f / SCALE, 1f / SCALE);
            canvas.drawRenderNode(node);
            canvas.restoreToCount(save);
        }
    }

    // endregion

    // region Rows

    /**
     * A row for a card: a name in plain words, an optional grey line under it, and a switch at the
     * end. Tapping the row flips the switch.
     */
    public static LinearLayout switchRow(Context context, Palette p, String name, String sub, SpringSwitch sw) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPaddingRelative(dp(context, 22), dp(context, 14), dp(context, 20), dp(context, 14));
        row.setMinimumHeight(dp(context, 60));
        LinearLayout words = new LinearLayout(context);
        words.setOrientation(LinearLayout.VERTICAL);
        TextView n = text(context, name, 17, p.text, REGULAR);
        n.setLineSpacing(0, 1.1f);
        words.addView(n);
        TextView s = text(context, sub == null ? "" : sub, 14, p.sub, Typeface.DEFAULT);
        s.setPadding(0, dp(context, 3), 0, 0);
        s.setVisibility(TextUtils.isEmpty(sub) ? GONE : VISIBLE);
        s.setLineSpacing(0, 1.15f);
        words.addView(s);
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        // Room between the words and the switch, so a long line never runs into it.
        swLp.setMarginStart(dp(context, 12));
        row.addView(sw, swLp);
        row.setOnClickListener(v -> sw.toggle());
        row.setTag(s);
        return row;
    }

    /**
     * A setting's "changed" dot, after its name. It always keeps its room, shown or not, so
     * changing the setting never changes the room the name has: the name doesn't rewrap, the row
     * keeps its height and its switch stays where it is. Show and hide it with {@link #showDot}.
     */
    public static View changedDot(Context context, int color, float density, boolean shown) {
        View dot = new View(context);
        dot.setBackground(pill(color));
        dot.setContentDescription(Tr.t("Changed"));
        dot.setVisibility(shown ? View.VISIBLE : View.INVISIBLE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Dims.dp(density, 7), Dims.dp(density, 7));
        lp.setMarginStart(Dims.dp(density, 7));
        dot.setLayoutParams(lp);
        return dot;
    }

    /** Fades a {@link #changedDot} in or out, without it ever giving up its room. */
    public static void showDot(View dot, boolean shown) {
        dot.animate().cancel();
        if (shown) {
            if (dot.getVisibility() == View.VISIBLE && dot.getAlpha() == 1f) return;
            dot.setVisibility(View.VISIBLE);
            dot.setAlpha(0f);
            dot.animate().alpha(1f).setDuration(200).setInterpolator(Motion.SPRING).start();
        } else if (dot.getVisibility() == View.VISIBLE) {
            dot.animate().alpha(0f).setDuration(160).setInterpolator(Motion.SPRING)
                    .withEndAction(() -> dot.setVisibility(View.INVISIBLE)).start();
        }
    }

    /** Sets the line under a {@link #switchRow}'s name. */
    public static void setRowSub(LinearLayout row, String sub) {
        if (!(row.getTag() instanceof TextView)) return;
        TextView s = (TextView) row.getTag();
        s.setText(Tr.t(sub));
        s.setVisibility(TextUtils.isEmpty(sub) ? View.GONE : View.VISIBLE);
    }

    private static final int GONE = View.GONE, VISIBLE = View.VISIBLE;

    // endregion
}
