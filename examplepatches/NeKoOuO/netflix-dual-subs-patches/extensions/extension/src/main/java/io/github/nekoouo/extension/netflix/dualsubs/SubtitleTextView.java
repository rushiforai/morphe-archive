/*
 * [INPUT]: 原廠 CaptionStyle、畫筆字型與使用者偏好
 * [OUTPUT]: 以原廠邊緣效果繪製的副字幕
 * [POS]: DualSubsOverlayViews 的文字繪製元件
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.extension.netflix.dualsubs;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.TextPaint;
import android.widget.TextView;

final class SubtitleTextView extends TextView {
    private final float edgeWidth;
    private int edgeType;
    private int edgeColor;

    SubtitleTextView(Context context) {
        super(context);
        edgeWidth = Math.round(getResources().getDisplayMetrics().densityDpi * 2f / 160f);
        setIncludeFontPadding(true);
        setLineSpacing(0, 1.25f);
        setLetterSpacing(0f);
    }

    void applyCaption(Object style, TextPaint primary, DualSubsPrefs.Font font) {
        TextPaint source = primary;
        if (source == null) {
            source = new TextPaint();
            source.setAntiAlias(true);
            source.setSubpixelText(true);
            source.setColor(Color.WHITE);
        }
        Typeface face = typeface(font, source.getTypeface());
        setTypeface(face);
        // TextView inherits theme metrics and locale. Use the finished StaticLayout paint instead.
        float size = getTextSize();
        getPaint().set(source);
        getPaint().setTypeface(face);
        getPaint().setTextSize(size);
        setTextColor(source.getColor());
        requestLayout();
        edgeType = captionInt(style, DualSubsConfig.edgeType(), 0);
        edgeColor = captionInt(style, DualSubsConfig.edgeColor(), Color.BLACK);
        if (edgeType == 2) {
            setShadowLayer(edgeWidth, edgeWidth, edgeWidth, edgeColor);
        } else if (edgeType == 3 || edgeType == 4) {
            setShadowLayer(edgeWidth, edgeWidth / 2, edgeWidth / 2, edgeType == 3 ? edgeColor : Color.WHITE);
        } else {
            setShadowLayer(0, 0, 0, 0);
        }
        invalidate();
    }

    private static int captionInt(Object style, String field, int fallback) {
        Object value = ReflectionHelper.readObjectField(style, field);
        return value instanceof Integer ? (int) value : fallback;
    }

    static Typeface typeface(DualSubsPrefs.Font font, Typeface primary) {
        switch (font) {
            case SANS: return Typeface.SANS_SERIF;
            case LIGHT: return Typeface.create("sans-serif-light", Typeface.NORMAL);
            case BOLD: return Typeface.DEFAULT_BOLD;
            case SERIF: return Typeface.SERIF;
            case MONO: return Typeface.MONOSPACE;
            default: return primary;
        }
    }

    @Override protected void onDraw(Canvas canvas) {
        Layout line = getLayout();
        if (line != null && (edgeType == 1 || edgeType == 3 || edgeType == 4)) {
            Paint original = new Paint(getPaint());
            int save = canvas.save();
            canvas.translate(getCompoundPaddingLeft(), getExtendedPaddingTop());
            if (edgeType == 1) {
                getPaint().setStrokeJoin(Paint.Join.ROUND);
                getPaint().setStrokeWidth(edgeWidth);
                getPaint().setStyle(Paint.Style.FILL_AND_STROKE);
                getPaint().setColor(edgeColor);
            } else {
                getPaint().setColor(getCurrentTextColor());
                getPaint().setShadowLayer(edgeWidth, -edgeWidth / 2, -edgeWidth / 2,
                        edgeType == 3 ? Color.WHITE : edgeColor);
            }
            line.draw(canvas);
            canvas.restoreToCount(save);
            getPaint().set(original);
        }
        super.onDraw(canvas);
    }
}
