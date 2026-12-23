/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.extension.pinedrama.captions;

import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.widget.TextView;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.shared.Logger;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * The caption settings on a drama's own captions. PineDrama draws those in a text view of their
 * own ({@code X.0FjH} on 48.3.3), in the feed and in the episode player, and never through the
 * renderer {@link CaptionTools#onCaption} hears from. So the size, boldness, background and height
 * settings all did nothing on a drama whose captions aren't part of the picture.
 *
 * <p>One method styles the view, one places it, and each line goes through its setText. Subtitle
 * tools calls in from all three. PineDrama leaves these captions up in clear display by itself, so
 * there's nothing to keep there, only a height to change.
 */
public final class DramaCaption {
    private static final float CORNER_DP = 4;

    /** What PineDrama gave a caption view, and what was put over it. */
    private static final class Look {
        final float textSize;
        final Typeface typeface;
        final int maxLines;
        final Drawable background;
        /** The translation PineDrama last placed the view at, once it has. */
        float y;
        boolean placed;
        int size, weight, lift;
        GradientDrawable box;

        Look(TextView view) {
            textSize = view.getTextSize();
            typeface = view.getTypeface();
            maxLines = view.getMaxLines();
            background = view.getBackground();
        }
    }

    private static final Map<TextView, Look> LOOKS = new WeakHashMap<>();

    /** PineDrama has just styled this view, which wrote over anything put there before. */
    public static void onStyle(TextView view) {
        try {
            Look before = LOOKS.get(view);
            Look look = new Look(view);
            if (before != null) {
                look.y = before.y;
                look.placed = before.placed;
                look.lift = before.lift;
                look.weight = before.weight;
                // The font is PineDrama's again, but its paint still carries the last weight.
                if (before.weight != 0) weigh(view, look, 0);
            }
            LOOKS.put(view, look);
            apply(view, look, view.getText());
        } catch (RuntimeException error) {
            Logger.printException(() -> "Could not style the drama caption", error);
        }
    }

    /**
     * The view is about to show this line. A text view's own constructor sets its text too, long
     * before PineDrama has styled it, so a view that isn't known yet is left alone.
     */
    public static void onText(TextView view, CharSequence text) {
        try {
            Look look = LOOKS.get(view);
            if (look != null) apply(view, look, text);
        } catch (RuntimeException error) {
            Logger.printException(() -> "Could not style the drama caption's line", error);
        }
    }

    /** PineDrama is about to place this view at {@code y}: where it goes instead. */
    public static float place(TextView view, float y) {
        try {
            Look look = LOOKS.get(view);
            if (look == null) return y;
            look.y = y;
            look.placed = true;
            look.lift = lift(view);
            return lifted(view, look);
        } catch (RuntimeException error) {
            Logger.printException(() -> "Could not place the drama caption", error);
            return y;
        }
    }

    /** Clear display started or ended, and it has a caption height of its own. */
    static void onClearChanged() {
        // A copy, since moving a view can lead PineDrama to place it again.
        for (TextView view : new ArrayList<>(LOOKS.keySet())) {
            Look look = view == null ? null : LOOKS.get(view);
            if (look != null) move(view, look);
        }
    }

    private static void apply(TextView view, Look look, CharSequence text) {
        int size = CaptionStyle.size();
        if (size != look.size) {
            if (size > 0) view.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
            else view.setTextSize(TypedValue.COMPLEX_UNIT_PX, look.textSize);
            // PineDrama stops at three lines, which bigger words fill sooner, and what's past them
            // isn't drawn at all.
            view.setMaxLines(view.getTextSize() > look.textSize ? Integer.MAX_VALUE : look.maxLines);
            look.size = size;
        }
        int weight = CaptionStyle.fontWeight();
        if (weight != look.weight) weigh(view, look, weight);
        paint(view, look, text);
        move(view, look);
    }

    private static void weigh(TextView view, Look look, int weight) {
        // The same variation twice is skipped by the text view even when the font changed between.
        if (Build.VERSION.SDK_INT >= 26) view.setFontVariationSettings(null);
        CaptionTools.weigh(view, look.typeface, weight);
        look.weight = weight;
    }

    /** The view keeps its padding with no words in it, so an empty line gets no box. */
    private static void paint(TextView view, Look look, CharSequence text) {
        boolean words = text != null && android.text.TextUtils.getTrimmedLength(text) > 0;
        if (!words || "default".equals(Settings.CAPTION_BACKGROUND.get())) {
            if (look.box != null && view.getBackground() == look.box) view.setBackground(look.background);
            return;
        }
        if (look.box == null) {
            look.box = new GradientDrawable();
            look.box.setCornerRadius(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, CORNER_DP,
                    view.getResources().getDisplayMetrics()));
        }
        look.box.setColor(CaptionStyle.backgroundColor());
        if (view.getBackground() != look.box) view.setBackground(look.box);
    }

    private static void move(TextView view, Look look) {
        int lift = lift(view);
        if (!look.placed || lift == look.lift) return;
        look.lift = lift;
        view.setTranslationY(lifted(view, look));
    }

    /** Caption height for the way the phone is held, or the clear display one for a kept caption. */
    private static int lift(TextView view) {
        return Settings.KEEP_CAPTIONS_CLEAR_DISPLAY.get() && CaptionTools.isClear()
                ? CaptionStyle.heightPx(view, Settings.CAPTION_CLEAR_DISPLAY_OFFSET)
                : CaptionStyle.heightPx(view);
    }

    /**
     * These captions start near the middle, so a big lift stops at the top of the frame they're in.
     * That frame is the whole player, so over a wide video the line can end up above the picture.
     */
    private static float lifted(TextView view, Look look) {
        if (look.lift <= 0) return look.y;
        return Math.min(look.y, Math.max(look.y - look.lift, -view.getTop()));
    }

    static void resetForTests() {
        LOOKS.clear();
    }
}
