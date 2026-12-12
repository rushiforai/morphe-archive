package dev.utaa.linimal.extension.features.unsend;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.text.Layout;
import android.widget.TextView;

import java.lang.ref.WeakReference;

/**
 * 送信取り消しされた相手のメッセージの時刻の下（bottom compound drawable）に置く「送信取消済」ラベル。
 *
 * <p>横並びの行では時刻の左端（吹き出し側）、スタンプなど縦並びの行（{@code alignEnd == true}）では
 * 時刻の右端（吹き出しの右端の下）へそろえて描きます。既読者表示は時刻の上側（top）を使うため、
 * 位置が重ならずそのまま共存します。</p>
 *
 * <p>文字色は時刻の現在の文字色の明るさから背景の明暗を推定して選び、ライトモード・ダークモード・
 * 着せかえのいずれでも視認性を保ちます。</p>
 */
final class UnsentBadgeDrawable extends Drawable {
    /** 暗い背景（ダークモード・暗い着せかえ）向けの明るい赤系。 */
    static final int COLOR_ON_DARK_BG = 0xFFFF7A7A;
    /** 明るい背景（ライトモード・明るい着せかえ）向けの落ち着いた赤系。 */
    static final int COLOR_ON_LIGHT_BG = 0xFFD32F2F;

    private final WeakReference<TextView> style;
    private final String label;
    private final Paint textPaint;
    private final int width;
    private final int height;
    private final int textTop;
    private final boolean alignEnd;
    private int lastTimestampColor;
    private int alpha = 255;

    UnsentBadgeDrawable(TextView style, String label, boolean alignEnd) {
        this.style = new WeakReference<>(style);
        this.label = label == null ? "" : label;
        this.alignEnd = alignEnd;
        this.lastTimestampColor = style.getCurrentTextColor();
        this.textPaint = new Paint(style.getPaint());
        this.textPaint.setTextAlign(Paint.Align.LEFT);
        this.width = this.label.isEmpty() ? 0 : (int) Math.ceil(textPaint.measureText(this.label)) + 2;
        Paint.FontMetricsInt metrics = textPaint.getFontMetricsInt();
        this.textTop = metrics.top;
        this.height = this.label.isEmpty() ? 0 : metrics.bottom - metrics.top;
        setBounds(0, 0, width, height);
    }

    boolean isEmpty() {
        return width == 0 || height == 0;
    }

    @Override
    public int getIntrinsicWidth() {
        return width;
    }

    @Override
    public int getIntrinsicHeight() {
        return height;
    }

    @Override
    public void draw(Canvas canvas) {
        if (isEmpty()) {
            return;
        }
        int save = canvas.saveLayerAlpha(
                getBounds().left, getBounds().top, getBounds().right, getBounds().bottom, alpha);
        try {
            TextView source = style.get();
            if (source != null) {
                lastTimestampColor = source.getCurrentTextColor();
            }
            textPaint.setColor(badgeColorForTimestampColor(lastTimestampColor));
            float left = rowLeft(width);
            float baseline = getBounds().exactCenterY() - height / 2f - textTop;
            canvas.drawText(label, left + 1f, baseline, textPaint);
        } catch (RuntimeException ignored) {
            // 描けなくても時刻の表示は続けます。
        } finally {
            canvas.restoreToCount(save);
        }
    }

    /**
     * 時刻の文字色が明るい（暗い背景上）なら明るい赤、暗い（明るい背景上）なら濃い赤を返します。
     */
    static int badgeColorForTimestampColor(int timestampColor) {
        int r = (timestampColor >>> 16) & 0xFF;
        int g = (timestampColor >>> 8) & 0xFF;
        int b = timestampColor & 0xFF;
        // sRGB の簡易輝度（0..255）。明るい文字＝暗い背景と判定します。
        double luma = 0.299 * r + 0.587 * g + 0.114 * b;
        return luma >= 160.0 ? COLOR_ON_DARK_BG : COLOR_ON_LIGHT_BG;
    }

    /**
     * ラベルの左端を時刻の文字の端にそろえた座標を求めます。
     * 利用可能な幅がラベル幅より狭い場合（長文訳など）は右見切れを防ぐため左端基準へ戻します。
     */
    static float computeRowLeft(
            int boundsLeft,
            int drawableWidth,
            int rowWidth,
            int hspace,
            int scrollX,
            float lineLeft,
            float lineRight,
            boolean alignEnd) {
        if (hspace <= 0 || hspace < rowWidth) {
            return boundsLeft;
        }
        int drawableLeft = scrollX + (hspace - drawableWidth) / 2;
        float start = alignEnd ? lineRight - rowWidth : lineLeft;
        start = Math.max(0f, Math.min(start, hspace - rowWidth));
        return boundsLeft + start - drawableLeft;
    }

    private float rowLeft(int rowWidth) {
        float centered = getBounds().left + (width - rowWidth) / 2f;
        TextView view = style.get();
        Layout layout = view == null ? null : view.getLayout();
        if (layout == null || layout.getLineCount() != 1 || layout.getEllipsisCount(0) > 0) {
            return centered;
        }
        int hspace = view.getWidth() - view.getCompoundPaddingLeft() - view.getCompoundPaddingRight();
        if (hspace <= 0) {
            return centered;
        }
        return computeRowLeft(
                getBounds().left,
                width,
                rowWidth,
                hspace,
                view.getScrollX(),
                layout.getLineLeft(0),
                layout.getLineRight(0),
                alignEnd);
    }

    @Override
    public void setAlpha(int alpha) {
        this.alpha = alpha;
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        // 背景に応じた独自色を使うため外からの着色は受けません。
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
