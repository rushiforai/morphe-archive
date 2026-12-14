package oto.online;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ReplacementSpan;
import android.view.View;
import oto.catalog.OnlineSource;

public final class OnlineBadge {
    private static final String LABEL = "YouTube Music";
    private static final int SOURCE_TAG = 0x7f7d0021;

    private OnlineBadge() {}

    public static void bind(View title, String path) {
        title.setTag(SOURCE_TAG, OnlineSource.videoId(path) != null ? Boolean.TRUE : null);
    }

    public static CharSequence subtitle(View title, CharSequence artist) {
        if (title.getTag(SOURCE_TAG) != Boolean.TRUE) return artist;
        SpannableString result = new SpannableString(artist == null || artist.length() == 0 ? LABEL : LABEL + "  " + artist);
        result.setSpan(new Chip(), 0, LABEL.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return result;
    }

    private static final class Chip extends ReplacementSpan {
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);

        @Override public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt metrics) {
            return (int) Math.ceil(paint.measureText(text, start, end) + paint.getTextSize() * .65f);
        }

        @Override public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top,
                                   int baseline, int bottom, Paint paint) {
            float radius = paint.getTextSize() * .32f;
            fill.setColor(paint.getColor() & 0x00ffffff | 0x38000000);
            canvas.drawRoundRect(x, baseline + paint.ascent(), x + getSize(paint, text, start, end, null),
                    baseline + paint.descent(), radius, radius, fill);
            canvas.drawText(text, start, end, x + radius, baseline, paint);
        }
    }
}
