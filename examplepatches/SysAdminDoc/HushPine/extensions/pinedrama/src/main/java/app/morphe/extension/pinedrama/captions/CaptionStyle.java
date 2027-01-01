/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.extension.pinedrama.captions;

import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.TextView;
import app.morphe.extension.shared.ResourceIdCache;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.IntegerSetting;
import app.morphe.extension.pinedrama.settings.Settings;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class CaptionStyle {
    private static final Map<View, Drawable.ConstantState> BACKGROUNDS = new WeakHashMap<>();
    private static final Map<TextView, Float> SIZES = new WeakHashMap<>();
    private static final Map<TextView, android.content.res.ColorStateList> COLORS = new WeakHashMap<>();

    /**
     * The caption text view and the strip behind it, by their obfuscated names.
     *
     * <p>These used to be written here as the numbers they resolve to on 46.2.3, so a build that
     * reshuffled the resource table left both caption settings doing nothing and said nothing.
     * A name this build does not have is reported. So is a name it does have that names nothing
     * in the container, which is the likelier of the two: obfuscated entry names are assigned
     * by a counter, so a reshuffle moves a name onto a different view more often than it drops
     * one. That one cannot be reported on sight, though. The hook is installed on every way out
     * of PineDrama's render method, including the ones that rendered nothing, and it runs before
     * the check that this renderer is the video on screen, so an empty container is an ordinary
     * outcome rather than a broken build. See {@link #noteLookup}.
     *
     * <p>That is what happened between 46.2.3 and 47.0.3. The caption layout the renderer
     * inflates has the same shape on both, a ConstraintLayout strip holding the caption text (a
     * TuxTextView subclass) and the view that draws its layout, but the strip went from dfn to
     * dlk and the text from dfu to dlr. On 47.0.3 dfu names nothing at all and dfn an icon in
     * another layout, so both settings did nothing on the target. Read off the renderer's render
     * method, which loads dlr, and CLACaptionAssemV2, which loads dlk. 47.1.3 renamed them again,
     * the text dmb and the strip dm5, the names 47.1.4 keeps, so the names are written for the build.
     */
    private static final String[] TEXT_IDS = {"48.3.4:d9m"};
    private static final String[] BACKGROUND_IDS = {"48.3.4:d9j"};
    private static final String TEXT = String.join("|", TEXT_IDS);
    private static final String BACKGROUND = String.join("|", BACKGROUND_IDS);
    private static final ResourceIdCache RESOURCE_IDS = new ResourceIdCache();

    /**
     * The sizes a caption may be asked for, in points. The settings row says these numbers,
     * formatted in from here, and clamps a typed value the same way {@link #size()} does.
     */
    public static final int MIN_TEXT_SIZE = 12;
    public static final int MAX_TEXT_SIZE = 48;

    /** Zero is PineDrama's own size; anything else lands between the two bounds. */
    public static int clampSize(int value) {
        return value <= 0 ? 0 : Math.max(MIN_TEXT_SIZE, Math.min(MAX_TEXT_SIZE, value));
    }

    static int size() {
        return clampSize(Settings.CAPTION_TEXT_SIZE.get());
    }

    /**
     * The most a caption height may move a caption, in dp: up to this far up, and as far down with
     * a minus number (#19). The settings rows say this number.
     */
    public static final int MAX_HEIGHT_DP = 300;

    public static int clampHeight(int value) {
        return Math.max(-MAX_HEIGHT_DP, Math.min(MAX_HEIGHT_DP, value));
    }

    /** Caption color's choice as a color, or 0 for PineDrama's own (#19). */
    static int textColor() {
        String value = Settings.CAPTION_TEXT_COLOR.get();
        if (value == null) return 0;
        switch (value) {
            case "white": return 0xFFFFFFFF;
            case "yellow": return 0xFFFFE600;
            case "cyan": return 0xFF00E5FF;
            case "green": return 0xFF00E676;
            case "pink": return 0xFFFF80AB;
            case "orange": return 0xFFFFAB40;
            default: return 0;
        }
    }

    /** The thickest Caption outline step. The settings row says this number. */
    public static final int MAX_OUTLINE = 6;
    static final int OUTLINE_COLOR = Color.BLACK;
    /**
     * Each outline step's stroke width. Half a stroke lies over the letter and half outside it,
     * so a step shows as 0.75 dp of black edge.
     */
    private static final float OUTLINE_DP_PER_STEP = 1.5f;

    public static int clampOutline(int value) {
        return Math.max(0, Math.min(MAX_OUTLINE, value));
    }

    /** Caption outline's stroke width in pixels, or 0 for none. */
    static float outlinePx(android.util.DisplayMetrics metrics) {
        int step = clampOutline(Settings.CAPTION_OUTLINE.get());
        return step == 0 ? 0 : TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, step * OUTLINE_DP_PER_STEP, metrics);
    }

    /**
     * The weight Caption boldness asks for, or 0 for PineDrama's own. Anything the picker can't have
     * written, from a hand-edited backup say, is PineDrama's own too.
     */
    static int fontWeight() {
        String value = Settings.CAPTION_FONT_WEIGHT.get();
        if (value == null || "default".equals(value)) return 0;
        try {
            int weight = Integer.parseInt(value.trim());
            return weight >= 100 && weight <= 900 ? weight : 0;
        } catch (NumberFormatException notAWeight) {
            return 0;
        }
    }

    public static Layout layout(Layout original) {
        int size = size();
        int weight = fontWeight();
        int color = textColor();
        int outline = clampOutline(Settings.CAPTION_OUTLINE.get());
        if (original == null || size == 0 && weight == 0 && color == 0 && outline == 0) return original;
        // On the host's render path, so nothing here may throw. The context is set long before
        // a caption is drawn, but a null answer costs one line. The window's width caps it, so
        // a split view's half of the screen isn't given the whole display's.
        android.content.Context context = Utils.getWindowContext();
        if (context == null) return original;
        TextPaint paint = new TextPaint(original.getPaint());
        android.util.DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        if (size > 0) paint.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, size, metrics));
        if (weight > 0) {
            applyWeight(paint, paint.getTextSize() / TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 1, metrics), weight);
        }
        if (color != 0) paint.setColor(color);
        float stroke = outlinePx(metrics);
        int cap = metrics.widthPixels
                - Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, TIKTOK_MARGINS_DP, metrics));
        // An outline's edge reaches past the letters, so the layout keeps a stroke's width of room.
        int room = (int) Math.ceil(stroke);
        int width = width(original.getWidth(), original.getPaint().getTextSize(), paint.getTextSize(), cap) + room;
        CharSequence text = scaledLineHeights(original.getText(), original.getPaint().getTextSize(), paint);
        Layout built = build(original, text, paint, width, stroke);
        // PineDrama sizes the caption view to its layout and builds that layout as wide as its
        // longest line, so the strip behind it fits the text. A layout left wider than its text
        // left an empty band beside it (refutation review of ecf26b6c).
        int longest = longestLine(built) + room;
        if (longest > 0 && longest < width) {
            Layout fitted = build(original, text, paint, longest, stroke);
            if (fitted.getLineCount() == built.getLineCount()) return fitted;
        }
        return built;
    }

    /**
     * A caption with Caption outline on (#19): each line stroked in black first, then filled over
     * it. The caption view draws its layout with {@code draw(Canvas)} ({@code X.0cOd.onDraw} on
     * 48.3.4), so both passes happen there. The paint is this layout's own copy, put back after the
     * stroke pass.
     */
    static final class OutlinedLayout extends StaticLayout {
        private final float stroke;

        OutlinedLayout(CharSequence text, TextPaint paint, int width, Layout.Alignment alignment,
                       float spacingMultiplier, float spacingAdd, float stroke) {
            super(text, paint, width, alignment, spacingMultiplier, spacingAdd, true);
            this.stroke = stroke;
        }

        @Override public void draw(android.graphics.Canvas canvas) {
            TextPaint paint = getPaint();
            int color = paint.getColor();
            android.graphics.Paint.Style style = paint.getStyle();
            float width = paint.getStrokeWidth();
            android.graphics.Paint.Join join = paint.getStrokeJoin();
            paint.setStyle(android.graphics.Paint.Style.STROKE);
            paint.setStrokeWidth(stroke);
            // Round corners on the stroke, or thick edges grow spikes at sharp letters.
            paint.setStrokeJoin(android.graphics.Paint.Join.ROUND);
            paint.setColor(OUTLINE_COLOR);
            try {
                super.draw(canvas);
            } finally {
                paint.setStyle(style);
                paint.setStrokeWidth(width);
                paint.setStrokeJoin(join);
                paint.setColor(color);
            }
            super.draw(canvas);
        }
    }

    /**
     * PineDrama's own limit on a caption's width is the screen less these: 12 or 16 dp of margin,
     * 72 dp for the rail of buttons and 6 dp either side ({@code X.0B1g} on 47.0.3), so a caption
     * no wider than the screen less 100 dp stays clear of the rail on every layout.
     */
    private static final float TIKTOK_MARGINS_DP = 100;

    /**
     * TikTok Sans is a variable font. PineDrama builds each tux font from its weight axis, and sets
     * its optical size axis to the text's size in sp, so the caption keeps PineDrama's shapes and
     * only its weight changes ({@code X.05o5} and {@code X.03xz} on 47.1.4). The typeface is
     * asked for at the same weight, so a bold style it carried can't come back through it, and
     * fake bold stays off: on top of a real 700 it smeared the strokes. Below API 28 a typeface
     * has only bold or not, so 600 and up is bold there.
     */
    static void applyWeight(TextPaint paint, float sp, int weight) {
        paint.setFakeBoldText(false);
        android.graphics.Typeface typeface = paint.getTypeface();
        boolean italic = typeface != null && typeface.isItalic();
        boolean bold = weight >= 600;
        if (android.os.Build.VERSION.SDK_INT >= 28) {
            paint.setTypeface(android.graphics.Typeface.create(typeface, weight, italic));
        } else if (typeface != null && typeface.isBold() != bold) {
            paint.setTypeface(android.graphics.Typeface.create(typeface, bold
                    ? (italic ? android.graphics.Typeface.BOLD_ITALIC : android.graphics.Typeface.BOLD)
                    : (italic ? android.graphics.Typeface.ITALIC : android.graphics.Typeface.NORMAL)));
        }
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            paint.setFontVariationSettings(String.format(java.util.Locale.ROOT, "'wght' %d, 'opsz' %.1f", weight, sp));
        }
    }

    private static Layout build(Layout original, CharSequence text, TextPaint paint, int width, float stroke) {
        if (stroke > 0) {
            return new OutlinedLayout(text, paint, width,
                    original.getAlignment(), original.getSpacingMultiplier(), original.getSpacingAdd(), stroke);
        }
        return new StaticLayout(text, paint, width,
                original.getAlignment(), original.getSpacingMultiplier(), original.getSpacingAdd(), true);
    }

    /**
     * PineDrama's caption text carries a span that sets each line's height in pixels for its own
     * caption size ({@code X.0IWf}, a {@code LineHeightSpan.WithDensity}, on 48.3.4). Kept as it is,
     * a bigger caption got PineDrama's line height and its lines drew over each other. Each such
     * span is wrapped so it still decides at PineDrama's size, and its answer is scaled to the
     * chosen one. The words stay the same; at PineDrama's own size the text comes back as it was.
     */
    static CharSequence scaledLineHeights(CharSequence text, float originalSize, TextPaint paint) {
        float ratio = originalSize > 0 ? paint.getTextSize() / originalSize : 1;
        if (!(text instanceof android.text.Spanned) || Math.abs(ratio - 1) < 0.01f) return text;
        android.text.Spanned spanned = (android.text.Spanned) text;
        android.text.style.LineHeightSpan[] spans = spanned.getSpans(0, text.length(), android.text.style.LineHeightSpan.class);
        android.text.SpannableString copy = null;
        TextPaint basis = null;
        for (android.text.style.LineHeightSpan span : spans) {
            // A span with another job too (a style, a background, a margin) stays as it is, so
            // nothing else about the caption changes.
            if (span instanceof android.text.style.CharacterStyle || span instanceof android.text.style.LineBackgroundSpan
                    || span instanceof android.text.style.LeadingMarginSpan || span instanceof android.text.style.AlignmentSpan) {
                continue;
            }
            if (copy == null) {
                copy = new android.text.SpannableString(text);
                basis = new TextPaint(paint);
                basis.setTextSize(originalSize);
            }
            int start = spanned.getSpanStart(span);
            int end = spanned.getSpanEnd(span);
            int flags = spanned.getSpanFlags(span);
            copy.removeSpan(span);
            copy.setSpan(new ScaledLineHeight(span, ratio, basis), start, end, flags);
        }
        return copy == null ? text : copy;
    }

    /** One of PineDrama's line height spans, answering for a caption {@code ratio} times its size. */
    static final class ScaledLineHeight implements android.text.style.LineHeightSpan.WithDensity {
        private final android.text.style.LineHeightSpan inner;
        private final float ratio;
        private final TextPaint basis;

        ScaledLineHeight(android.text.style.LineHeightSpan inner, float ratio, TextPaint basis) {
            this.inner = inner;
            this.ratio = ratio;
            this.basis = basis;
        }

        @Override public void chooseHeight(CharSequence text, int start, int end, int spanstartv, int lineHeight,
                                           android.graphics.Paint.FontMetricsInt fm) {
            chooseHeight(text, start, end, spanstartv, lineHeight, fm, null);
        }

        @Override public void chooseHeight(CharSequence text, int start, int end, int spanstartv, int lineHeight,
                                           android.graphics.Paint.FontMetricsInt fm, TextPaint paint) {
            // The metrics arrive for the chosen size: bring them to PineDrama's, let its span
            // decide there with a paint at its size, and take the answer back up.
            fm.top = Math.round(fm.top / ratio);
            fm.ascent = Math.round(fm.ascent / ratio);
            fm.descent = Math.round(fm.descent / ratio);
            fm.bottom = Math.round(fm.bottom / ratio);
            int v = Math.round(spanstartv / ratio);
            int height = Math.round(lineHeight / ratio);
            if (inner instanceof android.text.style.LineHeightSpan.WithDensity) {
                ((android.text.style.LineHeightSpan.WithDensity) inner).chooseHeight(text, start, end, v, height, fm, basis);
            } else {
                inner.chooseHeight(text, start, end, v, height, fm);
            }
            fm.top = Math.round(fm.top * ratio);
            fm.ascent = Math.round(fm.ascent * ratio);
            fm.descent = Math.round(fm.descent * ratio);
            fm.bottom = Math.round(fm.bottom * ratio);
        }
    }

    /** The widest line's drawn width, trailing spaces left out. */
    static int longestLine(Layout layout) {
        float widest = 0;
        for (int line = 0; line < layout.getLineCount(); line++) widest = Math.max(widest, layout.getLineMax(line));
        return (int) Math.ceil(widest);
    }

    /**
     * The width a caption is laid out in at the chosen size. PineDrama hands over the width it
     * measured for its own text, and kept as it was, a bigger size wrapped into that narrow column
     * and split words ("conditio" over "ns." at 28 on the S22). It grows with the text, so the
     * lines break where PineDrama's did, up to PineDrama's own limit ({@code cap}); past that, lines wrap
     * between words, and only a single word wider than the limit still breaks. Never narrower
     * than PineDrama's own width.
     */
    static int width(int measured, float from, float to, int cap) {
        int base = Math.max(1, measured);
        if (from <= 0 || to <= from) return base;
        int grown = (int) Math.ceil(base * (double) to / from);
        return Math.min(grown, Math.max(base, cap));
    }

    /**
     * Caption heights (#206), which lower the caption below zero (#19). The caption's container
     * moves by a translation, which TikTok's layout never sees, so the room it leaves for the
     * caption stays as it was. What PineDrama set as
     * the container's translation is kept: each pass works out PineDrama's part from what this one
     * left there, and a value that changed since is PineDrama's own. A lifted caption also gets a
     * little Z, so it draws above the views it now overlaps rather than under them.
     *
     * <p>A group cuts its children off at its own edge when its parent clips children (a group's
     * own clipChildren only clips each child at the child's bounds, which move with the
     * translation). So while the lift is on, the parent of each group the lifted caption pokes out
     * of stops clipping, as does a padded group the caption pokes into the top padding of, and
     * each gets its own setting back when the height goes to 0. It stops at the first group with
     * room for the lifted caption, three at most: the feed's pager and its pages clip on purpose
     * and are full-screen, so they always have room.
     */
    private static final Map<View, Lift> LIFTS = new WeakHashMap<>();
    private static final int UNCLIP_DEPTH = 3;
    private static final float LIFT_Z_DP = 1;

    private static final class Lift {
        int px;
        /** The translation this left on the container, PineDrama's Z and the Z this put over it. */
        float y, z, liftedZ;
        /** The groups this stopped clipping, so they get it back even after the container moves. */
        final List<WeakReference<ViewGroup>> unclipped = new ArrayList<>();
        /** The groups this stopped clipping at their padding. */
        final List<WeakReference<ViewGroup>> unpadded = new ArrayList<>();
    }

    /** The lift on this caption container in pixels, or 0. */
    static int liftOf(View root) {
        Lift lift = root == null ? null : LIFTS.get(root);
        return lift == null ? 0 : lift.px;
    }

    /** PineDrama's caption's height in pixels for the way the phone is held: the landscape one while it's sideways. */
    static int heightPx(View view) {
        boolean sideways = view.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        return heightPx(view, sideways ? Settings.CAPTION_LANDSCAPE_OFFSET : Settings.CAPTION_BOTTOM_OFFSET);
    }

    /** One height row in pixels. */
    static int heightPx(View view, IntegerSetting height) {
        int dp = clampHeight(height.get());
        return dp == 0 ? 0 : Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp,
                view.getResources().getDisplayMetrics()));
    }

    static void lift(View root, int px) {
        Lift lift = LIFTS.get(root);
        float y = root.getTranslationY();
        // PineDrama's own part: what this left there less the lift, unless PineDrama has set it since.
        float tiktok = lift != null && y == lift.y ? y + lift.px : y;
        if (px == 0) {
            if (lift == null) return;
            LIFTS.remove(root);
            if (y != tiktok) root.setTranslationY(tiktok);
            if (root.getTranslationZ() == lift.liftedZ) root.setTranslationZ(lift.z);
            for (WeakReference<ViewGroup> parent : lift.unclipped) {
                ViewGroup group = parent.get();
                if (group != null) group.setClipChildren(true);
            }
            for (WeakReference<ViewGroup> parent : lift.unpadded) {
                ViewGroup group = parent.get();
                if (group != null) group.setClipToPadding(true);
            }
            return;
        }
        if (lift == null) {
            lift = new Lift();
            lift.z = root.getTranslationZ();
            LIFTS.put(root, lift);
        } else if (root.getTranslationZ() != lift.liftedZ) lift.z = root.getTranslationZ();
        lift.px = px;
        lift.y = tiktok - px;
        if (y != lift.y) root.setTranslationY(lift.y);
        lift.liftedZ = lift.z + TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, LIFT_Z_DP,
                root.getResources().getDisplayMetrics());
        if (root.getTranslationZ() != lift.liftedZ) root.setTranslationZ(lift.liftedZ);
        unclip(root, lift, px < 0);
    }

    /** {@code down}: a lowered caption, which pokes out of the bottom edges instead of the top ones. */
    private static void unclip(View root, Lift lift, boolean down) {
        // The moved caption's edge in its parent, PineDrama's own translation included.
        float top = root.getTop() + root.getTranslationY();
        float bottom = top + root.getHeight();
        ViewParent parent = root.getParent();
        for (int depth = 0; depth < UNCLIP_DEPTH && parent instanceof ViewGroup; depth++) {
            ViewGroup group = (ViewGroup) parent;
            top -= group.getScrollY();
            bottom -= group.getScrollY();
            int padding = down ? group.getPaddingBottom() : group.getPaddingTop();
            boolean inPadding = down ? bottom > group.getHeight() - padding : top < padding;
            if (!inPadding) return;
            if (group.getClipToPadding() && padding > 0) {
                group.setClipToPadding(false);
                lift.unpadded.add(new WeakReference<>(group));
            }
            boolean outside = down ? bottom > group.getHeight() : top < 0;
            if (!outside || !(group.getParent() instanceof ViewGroup)) return;
            ViewGroup outer = (ViewGroup) group.getParent();
            if (outer.getClipChildren()) {
                outer.setClipChildren(false);
                lift.unclipped.add(new WeakReference<>(outer));
            }
            float shift = group.getTop() + group.getTranslationY();
            top += shift;
            bottom += shift;
            parent = outer;
        }
    }

    static void apply(View root) {
        lift(root, heightPx(root));
        int textId = identifier(root, TEXT_IDS);
        View foundText = textId == 0 ? null : root.findViewById(textId);
        TextView text = foundText instanceof TextView ? (TextView) foundText : null;
        if (text != null) {
            if (size() > 0) {
                // Not putIfAbsent: that is an API 24 default method on the Map interface, and
                // this runs on every caption render on a build whose floor is API 23.
                if (!SIZES.containsKey(text)) SIZES.put(text, text.getTextSize());
                text.setTextSize(TypedValue.COMPLEX_UNIT_SP, size());
            } else if (SIZES.containsKey(text)) text.setTextSize(TypedValue.COMPLEX_UNIT_PX, SIZES.remove(text));
            int color = textColor();
            if (color != 0) {
                if (!COLORS.containsKey(text)) COLORS.put(text, text.getTextColors());
                if (text.getCurrentTextColor() != color) text.setTextColor(color);
            } else if (COLORS.containsKey(text)) text.setTextColor(COLORS.remove(text));
        }
        int backgroundId = identifier(root, BACKGROUND_IDS);
        View background = backgroundId == 0 ? null : root.findViewById(backgroundId);
        noteLookup(root, text != null, background != null, textId != 0, backgroundId != 0);
        if (background == null) return;
        String color = Settings.CAPTION_BACKGROUND.get();
        if (!"default".equals(color) && !BACKGROUNDS.containsKey(background)) {
            Drawable drawable = background.getBackground();
            BACKGROUNDS.put(background, drawable == null ? null : drawable.getConstantState());
        }
        if ("default".equals(color)) {
            PAINTED.remove(background);
            if (!BACKGROUNDS.containsKey(background)) return;
            Drawable.ConstantState nativeState = BACKGROUNDS.remove(background);
            background.setBackground(nativeState == null ? null : nativeState.newDrawable(background.getResources()));
        } else paint(background, BACKGROUNDS.get(background), backgroundColor());
    }

    /**
     * TikTok's caption strip is a rounded rectangle: both backgrounds its render sets on 47.1.4
     * are shapes with 4 dp corners ({@code res/a/vu.xml} and {@code res/a/a1n.xml}). A plain
     * color put in their place filled the strip edge to edge with square corners (#158), so the
     * chosen color goes into a copy of PineDrama's own shape, and into a 4 dp rounded rectangle
     * when the strip had no shape to copy. The copy is mutated on its own, because the shape's
     * state is shared with every other view drawn from that resource. On a reporter's phone the
     * copied shape came out far rounder than TikTok's own captions (#158 again), so the copy
     * gets the 4 dp corners too.
     */
    private static final Map<View, GradientDrawable> PAINTED = new WeakHashMap<>();
    private static final float TIKTOK_CORNER_DP = 4;

    private static void paint(View strip, Drawable.ConstantState nativeState, int color) {
        GradientDrawable painted = PAINTED.get(strip);
        if (painted == null) {
            painted = shapeOf(strip, nativeState);
            PAINTED.put(strip, painted);
        }
        painted.setColor(color);
        // PineDrama's render sets its own background again on most renders, so this puts ours back.
        if (strip.getBackground() != painted) strip.setBackground(painted);
    }

    private static GradientDrawable shapeOf(View strip, Drawable.ConstantState nativeState) {
        Drawable copy = nativeState == null ? null
                : nativeState.newDrawable(strip.getResources(), strip.getContext().getTheme()).mutate();
        GradientDrawable shape = copy instanceof GradientDrawable ? (GradientDrawable) copy : new GradientDrawable();
        shape.setCornerRadius(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, TIKTOK_CORNER_DP,
                strip.getResources().getDisplayMetrics()));
        return shape;
    }

    /**
     * How many renders of a container that has something in it have to miss before this says so.
     *
     * <p>One miss is not evidence of anything. The hook is injected at every return-void in the
     * host's render method, early bail-outs included, and HookStatus never forgets a miss, so a
     * single empty renderer would make the Hook status row read broken for the rest of the
     * process. Twenty consecutive renders of a container that is really a caption container is
     * not a bail-out; on a working build the first of them finds the view and the count is
     * dropped.
     */
    private static final int MISSES_BEFORE_REPORTING = 20;

    /**
     * Consecutive misses per name, and the names that have ever been found.
     *
     * <p>Only ever touched from apply, which runs on the thread that lays the caption out.
     */
    private static final Map<String, Integer> MISSES = new java.util.HashMap<>();
    private static final java.util.Set<String> FOUND = new java.util.HashSet<>();

    /**
     * Follows an id that resolved but found nothing under this container.
     *
     * <p>Silent while the container is empty, because that is what the early returns in PineDrama's
     * own render method look like from here, and silent forever once the name has been found
     * once: a build where it works has nothing to report, and every later miss on it is another
     * bail-out.
     */
    private static void noteLookup(View root, boolean foundText, boolean foundBackground,
                                   boolean textResolved, boolean backgroundResolved) {
        if (foundText) FOUND.add(TEXT);
        if (foundBackground) FOUND.add(BACKGROUND);
        // Either one being found says this container really is a caption container, which is
        // what makes the other one's absence worth counting rather than a bail-out. Counting
        // the pair as one thing instead made a build where exactly one id had moved
        // unreportable for the life of the process: the working name cleared the count on
        // every render and the broken one never reached the threshold.
        boolean aCaptionContainer = foundText || foundBackground;
        if (!aCaptionContainer && !hasChildren(root)) return;
        note(TEXT, textResolved, foundText, aCaptionContainer);
        note(BACKGROUND, backgroundResolved, foundBackground, aCaptionContainer);
    }

    private static void note(String name, boolean resolved, boolean found,
                             boolean aCaptionContainer) {
        if (found) {
            MISSES.remove(name);
            return;
        }
        if (!resolved || FOUND.contains(name)) return;
        int misses = (MISSES.containsKey(name) ? MISSES.get(name) : 0) + 1;
        MISSES.put(name, misses);
        // A container with children but neither caption view in it might be somebody else's
        // view, so those count towards the same total but only report once the count is long
        // past anything a handful of stray renders could reach.
        int needed = aCaptionContainer ? MISSES_BEFORE_REPORTING : MISSES_BEFORE_REPORTING * 2;
        if (misses >= needed) {
            HookStatus.missingMember("captions", "view", "caption container", name);
        }
    }

    private static boolean hasChildren(View root) {
        return root instanceof android.view.ViewGroup
                && ((android.view.ViewGroup) root).getChildCount() > 0;
    }

    /** Lets a test stand in for a PineDrama resource id, which only the real APK resolves. */
    static void resolveForTests(String name, int id) {
        RESOURCE_IDS.putForTests(Utils.getContext().getPackageName(), name, id);
    }

    /** Forgets what has been looked up, between tests. */
    static void resetLookupsForTests() {
        MISSES.clear();
        FOUND.clear();
    }

    /** PineDrama's caption strip in this container, or null when this build's name finds none. */
    static View strip(View root) {
        int id = identifier(root, BACKGROUND_IDS);
        return id == 0 ? null : root.findViewById(id);
    }

    /** Resolves a caption view id by this build's name, saying so once when this build has none. */
    private static int identifier(View view, String[] names) {
        if (view != null) {
            for (String name : names) {
                int id = RESOURCE_IDS.resolve(
                        view.getResources(), view.getContext().getPackageName(), name, false);
                if (id != 0) {
                    HookStatus.bound("captions", name);
                    return id;
                }
            }
        }
        HookStatus.missingViewId("captions", String.join("|", names));
        return 0;
    }

    static int backgroundColor() {
        switch (Settings.CAPTION_BACKGROUND.get()) {
            case "transparent": return Color.TRANSPARENT;
            case "black": return Color.BLACK;
            default: return 0xB3000000;
        }
    }
}
