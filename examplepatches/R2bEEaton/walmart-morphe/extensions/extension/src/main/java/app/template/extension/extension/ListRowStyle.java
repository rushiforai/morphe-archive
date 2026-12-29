package app.template.extension.extension;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Small list-row versions of the Route My List cart card's look: the red/yellow shelf tag
 * (with a map pin so it reads as tappable), the orange FLASH chip, the blue FIND chip and the
 * light red wash on out-of-stock rows.
 */
final class ListRowStyle {
    static final int TAG_RED = 0xFFEC4A26;
    static final int TAG_YELLOW = 0xFFFFD200;
    static final int PIN_BLUE = 0xFF0071DC;
    static final int FLASH_BG = 0xFFFFE9CF;
    static final int FLASH_FG = 0xFFA05A00;
    static final int FIND_BG = 0xFFE8F0FB;
    static final int FIND_FG = 0xFF004F9A;
    static final int TEXT = 0xFF111111;

    static final int STOCK_OUT = 0xFFD93025;
    /** Light red wash laid over an out-of-stock row (about #FBE6E4 on white). */
    static final int STOCK_OUT_TINT = 0x1FD93025;

    static final String SHELF_TAG_TAG = "walmart_shelf_tag";
    static final String FIND_CHIP_TAG = "walmart_find_chip";

    private static final int CHIP_HEIGHT_DP = 30;

    private ListRowStyle() {}

    static int dp(Context c, float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics());
    }

    static int chipHeight(Context c) {
        return dp(c, CHIP_HEIGHT_DP);
    }

    private static GradientDrawable rounded(int color, float[] radii) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadii(radii);
        return g;
    }

    private static Drawable pressable(Drawable content, float radiusPx) {
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xFFFFFFFF);
        mask.setCornerRadius(radiusPx);
        return new RippleDrawable(ColorStateList.valueOf(0x40000000), content, mask);
    }

    // ------------------------------------------------------------------ shelf tag

    /** [pin | AISLE | SECTION] with a blue outline; children 1 and 2 are the text cells. */
    static LinearLayout buildShelfTag(Context ctx) {
        float r = dp(ctx, 8);
        LinearLayout tag = new LinearLayout(ctx);
        tag.setTag(SHELF_TAG_TAG);
        tag.setOrientation(LinearLayout.HORIZONTAL);
        tag.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFFFFFFF);
        bg.setCornerRadius(r);
        bg.setStroke(dp(ctx, 2), PIN_BLUE);
        tag.setBackground(pressable(bg, r));
        int p = dp(ctx, 2);
        tag.setPadding(p, p, p, p);
        tag.setClickable(true);
        tag.setFocusable(true);
        tag.setContentDescription("Show on map");

        ImageView pin = new ImageView(ctx);
        pin.setImageDrawable(new PinDrawable(PIN_BLUE));
        LinearLayout.LayoutParams pinLp = new LinearLayout.LayoutParams(dp(ctx, 12), dp(ctx, 16));
        pinLp.leftMargin = dp(ctx, 5);
        pinLp.rightMargin = dp(ctx, 5);
        tag.addView(pin, pinLp);

        tag.addView(tagCell(ctx), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        tag.addView(tagCell(ctx), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return tag;
    }

    private static TextView tagCell(Context ctx) {
        TextView t = new TextView(ctx);
        t.setTextColor(TEXT);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        t.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
        t.setGravity(Gravity.CENTER);
        t.setMaxLines(1);
        t.setIncludeFontPadding(false);
        int h = dp(ctx, 8);
        t.setPadding(h, 0, h, 0);
        t.setDuplicateParentStateEnabled(true);
        return t;
    }

    static void bindShelfTag(LinearLayout tag, String aisle, String section) {
        Context ctx = tag.getContext();
        float r = dp(ctx, 6);
        TextView a = (TextView) tag.getChildAt(1);
        TextView s = (TextView) tag.getChildAt(2);
        boolean hasSection = section != null && !section.isEmpty();
        a.setText(aisle);
        a.setBackground(rounded(TAG_RED, hasSection
                ? new float[]{0, 0, 0, 0, 0, 0, 0, 0}
                : new float[]{0, 0, r, r, r, r, 0, 0}));
        s.setText(hasSection ? section : "");
        s.setBackground(rounded(TAG_YELLOW, new float[]{0, 0, r, r, r, r, 0, 0}));
        s.setVisibility(hasSection ? View.VISIBLE : View.GONE);
        tag.setContentDescription("Aisle " + aisle + (hasSection ? ", section " + section : "") + ". Show on map");
    }

    // ------------------------------------------------------------------ chips

    static TextView buildChip(Context ctx, String text, int bg, int fg, Drawable icon, Object tag) {
        float r = dp(ctx, 8);
        TextView chip = new TextView(ctx);
        chip.setTag(tag);
        chip.setText(text);
        chip.setTextColor(fg);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        chip.setTypeface(Typeface.DEFAULT_BOLD);
        chip.setLetterSpacing(0.04f);
        chip.setGravity(Gravity.CENTER);
        chip.setMaxLines(1);
        chip.setIncludeFontPadding(false);
        int h = dp(ctx, 10);
        chip.setPadding(h, 0, h, 0);
        GradientDrawable g = new GradientDrawable();
        g.setColor(bg);
        g.setCornerRadius(r);
        chip.setBackground(pressable(g, r));
        if (icon != null) {
            int s = dp(ctx, 15);
            icon.setBounds(0, 0, s, s);
            chip.setCompoundDrawablesRelative(icon, null, null, null);
            chip.setCompoundDrawablePadding(dp(ctx, 5));
        }
        chip.setClickable(true);
        chip.setFocusable(true);
        return chip;
    }

    /** Drops a chip's label and keeps only its icon (for rows that would not fit). */
    static void compactChip(TextView chip, boolean compact, String label) {
        CharSequence want = compact ? "" : label;
        if (!want.toString().equals(String.valueOf(chip.getText()))) chip.setText(want);
        int h = dp(chip.getContext(), compact ? 8 : 10);
        chip.setPadding(h, 0, h, 0);
        chip.setCompoundDrawablePadding(compact ? 0 : dp(chip.getContext(), 5));
        chip.setContentDescription(label);
    }

    // ------------------------------------------------------------------ drawables

    /** Map pin: round head with a hole, tapering to a point. */
    static final class PinDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint hole = new Paint(Paint.ANTI_ALIAS_FLAG);

        PinDrawable(int color) {
            paint.setColor(color);
            hole.setColor(0xFFFFFFFF);
        }

        @Override
        public void draw(Canvas c) {
            Rect b = getBounds();
            float w = b.width(), h = b.height();
            float r = Math.min(w / 2f, h * 0.38f);
            float cx = b.left + w / 2f, cy = b.top + r;
            Path p = new Path();
            p.addCircle(cx, cy, r, Path.Direction.CW);
            Path tip = new Path();
            tip.moveTo(cx - r * 0.86f, cy + r * 0.5f);
            tip.lineTo(cx, b.bottom);
            tip.lineTo(cx + r * 0.86f, cy + r * 0.5f);
            tip.close();
            p.op(tip, Path.Op.UNION);
            c.drawPath(p, paint);
            c.drawCircle(cx, cy, r * 0.42f, hole);
        }

        @Override public void setAlpha(int a) { paint.setAlpha(a); }
        @Override public void setColorFilter(ColorFilter f) { paint.setColorFilter(f); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** Magnifying glass for the FIND chip. */
    static final class SearchDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        SearchDrawable(int color, float strokePx) {
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(strokePx);
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override
        public void draw(Canvas c) {
            Rect b = getBounds();
            float s = Math.min(b.width(), b.height());
            float sw = paint.getStrokeWidth();
            float r = s * 0.32f;
            float cx = b.left + sw / 2f + r, cy = b.top + sw / 2f + r;
            c.drawCircle(cx, cy, r, paint);
            float d = r * 0.7071f;
            c.drawLine(cx + d, cy + d, b.left + s - sw / 2f, b.top + s - sw / 2f, paint);
        }

        @Override public void setAlpha(int a) { paint.setAlpha(a); }
        @Override public void setColorFilter(ColorFilter f) { paint.setColorFilter(f); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** Overlay drawable that washes a whole row in one (translucent) colour. */
    static final class RowTintDrawable extends Drawable {
        private final Paint paint = new Paint();
        int color;

        RowTintDrawable(int color) {
            this.color = color;
            paint.setColor(color);
        }

        void setWash(int c) {
            if (c == color) return;
            color = c;
            paint.setColor(c);
            invalidateSelf();
        }

        @Override
        public void draw(Canvas c) {
            Rect b = getBounds();
            if (color != 0) c.drawRect(b, paint);
        }

        @Override public void setAlpha(int a) { paint.setAlpha(a); }
        @Override public void setColorFilter(ColorFilter f) { paint.setColorFilter(f); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
