package io.github.jibrilfr.truequeue.extension.queue;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;

/** Draws a title between two rows of the queue, with a button if it has one. */
final class SectionTitle {

    /** The smallest size of what can be touched, as Android recommends. */
    private static final int MINIMUM_HEIGHT_DP = 48;
    private static final int VERTICAL_PADDING_DP = 12;
    private static final int SIDE_PADDING_DP = 16;
    private static final int BUTTON_GAP_DP = 16;
    private static final int TEXT_SIZE_SP = 16;
    private static final int BUTTON_TEXT_SIZE_SP = 14;
    /** The button stands out less than the title. */
    private static final int BUTTON_ALPHA = 0xB3;

    private final TextPaint title = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint button = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Resources resources;

    SectionTitle(Context context) {
        resources = context.getResources();
    }

    /** Follows the size of the text the user chose. */
    int height() {
        title.setTextSize(size(TypedValue.COMPLEX_UNIT_SP, TEXT_SIZE_SP));
        Paint.FontMetrics metrics = title.getFontMetrics();
        float text = metrics.descent - metrics.ascent;
        return Math.round(Math.max(
                size(TypedValue.COMPLEX_UNIT_DIP, MINIMUM_HEIGHT_DP),
                text + 2 * size(TypedValue.COMPLEX_UNIT_DIP, VERTICAL_PADDING_DP)));
    }

    /**
     * @param area   Where to draw.
     * @param sample A text of a row, whose color and font are used.
     * @return Where the button can be touched, or null if there is none.
     */
    @Nullable
    RectF draw(Canvas canvas, RectF area, String text, @Nullable String buttonText, @Nullable TextView sample,
               boolean rightToLeft) {
        final int color = sample == null ? 0xFFFFFFFF : sample.getCurrentTextColor();
        Typeface font = Typeface.create(sample == null ? null : sample.getTypeface(), Typeface.BOLD);
        title.setTypeface(font);
        title.setColor(color);
        title.setTextSize(size(TypedValue.COMPLEX_UNIT_SP, TEXT_SIZE_SP));
        button.setTypeface(font);
        button.setColor(color);
        button.setAlpha(BUTTON_ALPHA);
        button.setTextSize(size(TypedValue.COMPLEX_UNIT_SP, BUTTON_TEXT_SIZE_SP));

        final float side = size(TypedValue.COMPLEX_UNIT_DIP, SIDE_PADDING_DP);
        final float baseline = area.centerY() - (title.ascent() + title.descent()) / 2;
        final float buttonWidth = buttonText == null ? 0 : button.measureText(buttonText);
        final float gap = buttonText == null ? 0 : size(TypedValue.COMPLEX_UNIT_DIP, BUTTON_GAP_DP);
        final float available = area.width() - 2 * side - buttonWidth - gap;
        String shown = TextUtils.ellipsize(text, title, Math.max(0, available), TextUtils.TruncateAt.END).toString();

        final float titleX = rightToLeft ? area.right - side - title.measureText(shown) : area.left + side;
        canvas.drawText(shown, titleX, baseline, title);
        if (buttonText == null) return null;

        final float buttonX = rightToLeft ? area.left + side : area.right - side - buttonWidth;
        canvas.drawText(buttonText, buttonX, baseline, button);
        return new RectF(buttonX - side, area.top, buttonX + buttonWidth + side, area.bottom);
    }

    private float size(int unit, int value) {
        return TypedValue.applyDimension(unit, value, resources.getDisplayMetrics());
    }

    static boolean isRightToLeft(View view) {
        return view.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
    }
}
