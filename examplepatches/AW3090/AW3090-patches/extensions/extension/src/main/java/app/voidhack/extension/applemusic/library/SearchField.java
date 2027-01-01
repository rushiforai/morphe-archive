package app.voidhack.extension.applemusic.library;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;

/** Ô tìm kiếm dạng viên thuốc giống trang Search của Apple Music. */
final class SearchField {
    private SearchField() {}

    static EditText create(Context context, String hint, boolean dark, int textColor) {
        float d = context.getResources().getDisplayMetrics().density;
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(dark ? 0xFF1C1C1E : 0xFFF9F9F9);
        pill.setCornerRadius(100 * d);

        EditText field = new EditText(context);
        field.setBackground(pill);
        field.setHint(hint);
        field.setSingleLine(true);
        field.setInputType(InputType.TYPE_CLASS_TEXT);
        field.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        field.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP, 15.5f);
        field.setTextColor(textColor);
        field.setHintTextColor(0xFF8A8A8E);
        field.setGravity(Gravity.CENTER_VERTICAL);
        field.setPaddingRelative(Math.round(18 * d), 0, Math.round(18 * d), 0);
        Drawable glass = new Magnifier(textColor, d);
        glass.setBounds(0, 0, Math.round(17 * d), Math.round(17 * d));
        field.setCompoundDrawablesRelative(glass, null, null, null);
        field.setCompoundDrawablePadding(Math.round(15 * d));
        return field;
    }

    private static final class Magnifier extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        Magnifier(int color, float density) {
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2.2f * density);
        }

        @Override public void draw(Canvas canvas) {
            float s = getBounds().width();
            canvas.drawCircle(s * 0.38f, s * 0.38f, s * 0.31f, paint);
            canvas.drawLine(s * 0.60f, s * 0.60f, s * 0.95f, s * 0.95f, paint);
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
