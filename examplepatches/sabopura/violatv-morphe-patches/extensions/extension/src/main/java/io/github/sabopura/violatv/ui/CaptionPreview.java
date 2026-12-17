package io.github.sabopura.violatv.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;

import io.github.sabopura.violatv.playback.CaptionLayer;

/**
 * Live preview for the Live Captions feature inside ViolaTV's settings: draws a miniature video
 * frame (plus a slim dark chat strip underneath for the "Below video" portrait placement) and
 * delegates caption rendering directly to [CaptionLayer.drawPreview] so every change to style,
 * placement, size, opacity, colour, or 1/2-line rolling reflects immediately.
 */
final class CaptionPreview extends PreviewFrame {
    private final Paint video = new Paint();
    private final Paint below = new Paint();
    private final Paint divider = new Paint();
    private final RectF videoRect = new RectF();
    private final RectF belowRect = new RectF();

    CaptionPreview(Context context, Palette palette, TwitchStyle style, boolean japanese) {
        super(context, palette, style, japanese);
    }

    @Override
    int heightDp() {
        return 184;
    }

    @Override
    void draw(Canvas canvas, RectF box) {
        float split = box.top + box.height() * 0.57f;
        videoRect.set(box.left, box.top, box.right, split);
        belowRect.set(box.left, split, box.right, box.bottom);

        video.setShader(new LinearGradient(
                videoRect.left, videoRect.top, videoRect.right, videoRect.bottom,
                0xFF234D66, 0xFF332054, Shader.TileMode.CLAMP));
        canvas.drawRect(videoRect, video);

        below.setColor(0xFF0E0D14);
        canvas.drawRect(belowRect, below);

        divider.setColor(0x33FFFFFF);
        canvas.drawRect(box.left, split, box.right, split + Math.max(1f, dp(1)), divider);

        float density = getResources().getDisplayMetrics().density;
        if (density <= 0f) density = 1f;
        CaptionLayer.drawPreview(canvas, videoRect, belowRect, density, japanese);
    }
}
