package dev.jason.gboardpatches.extension.vietextras;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.View;
import android.widget.ImageView;

import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;

/** Icon buttons in the style of Gboard's toolbar. Glyphs are Material Icons (Apache 2.0). */
final class PanelIcons {
    static final String CLOSE = "M19,6.41L17.59,5L12,10.59L6.41,5L5,6.41L10.59,12L5,17.59L6.41,19"
            + "L12,13.41L17.59,19L19,17.59L13.41,12Z";
    static final String ADD = "M19,13H13V19H11V13H5V11H11V5H13V11H19V13Z";
    static final String DELETE = "M6,19C6,20.1 6.9,21 8,21H16C17.1,21 18,20.1 18,19V7H6V19Z"
            + "M19,4H15.5L14.5,3H9.5L8.5,4H5V6H19V4Z";
    static final String CHECK = "M9,16.17L4.83,12L3.41,13.41L9,19L21,7L19.59,5.59Z";
    static final String CHECK_ALL = "M18,7L16.59,5.59L10.25,11.93L11.66,13.34Z"
            + "M22.24,5.59L11.66,16.17L7.48,12L6.07,13.41L11.66,19L23.66,7Z"
            + "M0.41,13.41L6,19L7.41,17.59L1.83,12Z";
    static final String LABEL = "M21.41,11.58L12.41,2.58C12.05,2.22 11.55,2 11,2H4C2.9,2 2,2.9 2,4V11"
            + "C2,11.55 2.22,12.05 2.59,12.42L11.59,21.42C11.95,21.78 12.45,22 13,22"
            + "C13.55,22 14.05,21.78 14.41,21.41L21.41,14.41C21.78,14.05 22,13.55 22,13"
            + "C22,12.45 21.77,11.94 21.41,11.58Z"
            + "M5.5,7C4.67,7 4,6.33 4,5.5C4,4.67 4.67,4 5.5,4C6.33,4 7,4.67 7,5.5C7,6.33 6.33,7 5.5,7Z";
    static final String TEXT = "M5,4V7H10.5V19H13.5V7H19V4Z";
    static final String SHARE = "M12,2L7,7L8.41,8.41L11,5.83V15H13V5.83L15.59,8.41L17,7Z"
            + "M5,11V20C5,21.1 5.9,22 7,22H17C18.1,22 19,21.1 19,20V11H17V20H7V11Z";
    static final String TO_TOP = "M8,11H11V21H13V11H16L12,7ZM4,3V5H20V3Z";
    static final String SAVE = "M19,9H15V3H9V9H5L12,16ZM5,18V20H19V18Z";
    /** A picture in a frame. */
    static final String OUTLINE = "M6,2H18C20.21,2 22,3.79 22,6V18C22,20.21 20.21,22 18,22H6"
            + "C3.79,22 2,20.21 2,18V6C2,3.79 3.79,2 6,2Z"
            + "M6,4C4.9,4 4,4.9 4,6V18C4,19.1 4.9,20 6,20H18C19.1,20 20,19.1 20,18V6"
            + "C20,4.9 19.1,4 18,4Z"
            + "M8.5,7H15.5C16.33,7 17,7.67 17,8.5V15.5C17,16.33 16.33,17 15.5,17H8.5"
            + "C7.67,17 7,16.33 7,15.5V8.5C7,7.67 7.67,7 8.5,7Z";
    static final String UNDO = "M12.5,8C9.85,8 7.45,8.99 5.6,10.6L2,7V16H11L7.38,12.38"
            + "C8.77,11.22 10.54,10.5 12.5,10.5C16.04,10.5 19.05,12.81 20.1,16L22.47,15.22"
            + "C21.08,11.03 17.15,8 12.5,8Z";
    static final String REDO = "M18.4,10.6C16.55,8.99 14.15,8 11.5,8C6.85,8 2.92,11.03 1.54,15.22"
            + "L3.9,16C4.95,12.81 7.95,10.5 11.5,10.5C13.45,10.5 15.23,11.22 16.62,12.38L13,16H22V7"
            + "L18.4,10.6Z";
    static final String TUNE = "M3,17V19H9V17H3ZM3,5V7H13V5H3ZM13,21V19H21V17H13V15H11V21H13Z"
            + "M7,9V11H3V13H7V15H9V9H7ZM21,13V11H11V13H21ZM15,9H17V7H21V5H17V3H15V9Z";
    static final String GLOBE = "M11.99,2C6.47,2 2,6.48 2,12C2,17.52 6.47,22 11.99,22C17.52,22 22,17.52 22,12"
            + "C22,6.48 17.52,2 11.99,2ZM18.92,8H15.97C15.65,6.75 15.19,5.55 14.59,4.44"
            + "C16.43,5.07 17.96,6.35 18.92,8ZM12,4.04C12.83,5.24 13.48,6.57 13.91,8H10.09"
            + "C10.52,6.57 11.17,5.24 12,4.04ZM4.26,14C4.1,13.36 4,12.69 4,12"
            + "C4,11.31 4.1,10.64 4.26,10H7.64C7.56,10.66 7.5,11.32 7.5,12"
            + "C7.5,12.68 7.56,13.34 7.64,14H4.26ZM5.08,16H8.03"
            + "C8.35,17.25 8.81,18.45 9.41,19.56C7.57,18.93 6.04,17.66 5.08,16ZM8.03,8H5.08"
            + "C6.04,6.34 7.57,5.07 9.41,4.44C8.81,5.55 8.35,6.75 8.03,8ZM12,19.96"
            + "C11.17,18.76 10.52,17.43 10.09,16H13.91C13.48,17.43 12.83,18.76 12,19.96Z"
            + "M14.34,14H9.66C9.57,13.34 9.5,12.68 9.5,12C9.5,11.32 9.57,10.65 9.66,10H14.34"
            + "C14.43,10.65 14.5,11.32 14.5,12C14.5,12.68 14.43,13.34 14.34,14ZM14.59,19.56"
            + "C15.19,18.45 15.65,17.25 15.97,16H18.92C17.96,17.65 16.43,18.93 14.59,19.56Z"
            + "M16.36,14C16.44,13.34 16.5,12.68 16.5,12C16.5,11.32 16.44,10.66 16.36,10H19.74"
            + "C19.9,10.64 20,11.31 20,12C20,12.69 19.9,13.36 19.74,14H16.36Z";
    static final String STICKER = "M18.5,2H5.5C3.57,2 2,3.57 2,5.5V18.5C2,20.43 3.57,22 5.5,22H16"
            + "L22,16V5.5C22,3.57 20.43,2 18.5,2ZM15,20H5.5C4.67,20 4,19.33 4,18.5V5.5"
            + "C4,4.67 4.67,4 5.5,4H18.5C19.33,4 20,4.67 20,5.5V15H18.5C16.57,15 15,16.57 15,18.5"
            + "V20Z";

    /** With eyes and a smile cut out, like the filled icons of the emoji categories. */
    static final String STICKER_FILLED = "M18.5,2H5.5C3.57,2 2,3.57 2,5.5V18.5"
            + "C2,20.43 3.57,22 5.5,22H15.5L22,15.5V5.5C22,3.57 20.43,2 18.5,2Z"
            + "M8.5,7C9.33,7 10,7.67 10,8.5C10,9.33 9.33,10 8.5,10C7.67,10 7,9.33 7,8.5"
            + "C7,7.67 7.67,7 8.5,7Z"
            + "M15.5,7C16.33,7 17,7.67 17,8.5C17,9.33 16.33,10 15.5,10C14.67,10 14,9.33 14,8.5"
            + "C14,7.67 14.67,7 15.5,7Z"
            + "M7,12.5H17C17,15.26 14.76,17.5 12,17.5C9.24,17.5 7,15.26 7,12.5Z";

    private PanelIcons() {
    }

    static Drawable glyph(String path, int color, int sizePx) {
        return new Glyph(GboardPatchesIcons.parsePathData(path), color, sizePx);
    }

    /** A 24dp glyph in a 40dp circle; {@code circle} may be transparent. */
    static ImageView button(Context context, Drawable glyph, int circle, int pressed,
            String description, View.OnClickListener onClick) {
        ImageView view = new ImageView(context);
        view.setImageDrawable(glyph);
        view.setScaleType(ImageView.ScaleType.CENTER);
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(circle);
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.OVAL);
        mask.setColor(0xFFFFFFFF);
        view.setBackground(new RippleDrawable(ColorStateList.valueOf(pressed), shape, mask));
        view.setContentDescription(description);
        view.setOnClickListener(onClick);
        return view;
    }

    static Drawable ripple(int pressed, float radius) {
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xFFFFFFFF);
        mask.setCornerRadius(radius);
        return new RippleDrawable(ColorStateList.valueOf(pressed), null, mask);
    }

    private static final class Glyph extends Drawable {
        private final Path path;
        private final int size;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        Glyph(Path path, int color, int size) {
            this.path = path;
            this.size = size;
            paint.setColor(color);
        }

        @Override
        public void draw(Canvas canvas) {
            int saved = canvas.save();
            canvas.translate(getBounds().left, getBounds().top);
            canvas.scale(getBounds().width() / 24f, getBounds().height() / 24f);
            canvas.drawPath(path, paint);
            canvas.restoreToCount(saved);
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
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @SuppressWarnings("deprecation")
        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
