package app.template.extension;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RecordingCanvas;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;

/**
 * Compact, low-contrast Mini Player preview for the glass appearance settings.
 * It intentionally uses static artwork and controls: this is a settings preview,
 * not a second player or an animated decoration.
 */
public final class GlassPreviewView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF card = new RectF();
    private final RectF artwork = new RectF();
    private final Path clip = new Path();
    private final Path iconPath = new Path();
    private final RenderNode backdrop;
    private int blurRadiusDp = 18;
    private int opacityPercent = 32;
    private int cornerRadiusDp = 18;

    public GlassPreviewView(Context context) {
        super(context);
        setLayerType(View.LAYER_TYPE_HARDWARE, null);
        backdrop = Build.VERSION.SDK_INT >= 31 ? new RenderNode("HappyManGlassPreview") : null;
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(dp(12));
        textPaint.setAntiAlias(true);
    }

    public void setSettings(int blur, int opacity) {
        setSettings(blur, opacity, 18);
    }

    public void setSettings(int blur, int opacity, int cornerRadius) {
        blurRadiusDp = Math.max(0, Math.min(40, blur));
        opacityPercent = Math.max(0, Math.min(90, opacity));
        cornerRadiusDp = Math.max(0, Math.min(28, cornerRadius));
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float width = getWidth();
        float height = getHeight();
        if (width <= 0.0f || height <= 0.0f) return;

        if (backdrop != null && canvas.isHardwareAccelerated()) {
            int w = Math.max(1, getWidth());
            int h = Math.max(1, getHeight());
            backdrop.setPosition(0, 0, w, h);
            float radius = dp(blurRadiusDp);
            backdrop.setRenderEffect(radius <= 0.0f
                ? null
                : RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP));
            RecordingCanvas recording = backdrop.beginRecording(w, h);
            drawArtworkBackground(recording, width, height);
            backdrop.endRecording();
            canvas.drawRenderNode(backdrop);
        } else {
            drawArtworkBackground(canvas, width, height);
        }

        card.set(dp(16), height * 0.18f, width - dp(16), height * 0.84f);
        float corner = Math.min(dp(cornerRadiusDp), card.height() / 2.0f);
        clip.reset();
        clip.addRoundRect(card, corner, corner, Path.Direction.CW);
        int save = canvas.save();
        canvas.clipPath(clip);

        int tintAlpha = Math.round(255.0f * opacityPercent / 100.0f);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new android.graphics.LinearGradient(
            card.left, card.top, card.right, card.bottom,
            new int[] {
                Color.argb(tintAlpha, 48, 49, 56),
                Color.argb(tintAlpha, 34, 36, 43)
            },
            null,
            Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(card, corner, corner, paint);
        paint.setShader(null);

        float artSize = Math.min(dp(52), card.height() - dp(20));
        float artLeft = card.left + dp(11);
        float artTop = card.centerY() - artSize / 2.0f;
        artwork.set(artLeft, artTop, artLeft + artSize, artTop + artSize);
        paint.setShader(new android.graphics.LinearGradient(
            artwork.left, artwork.top, artwork.right, artwork.bottom,
            new int[] {Color.rgb(107, 86, 79), Color.rgb(53, 65, 72)},
            null,
            Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(artwork, dp(9), dp(9), paint);
        paint.setShader(null);
        paint.setColor(Color.argb(62, 226, 211, 190));
        canvas.drawCircle(artwork.left + artSize * 0.68f,
            artwork.top + artSize * 0.30f, artSize * 0.18f, paint);
        paint.setColor(Color.argb(48, 20, 24, 29));
        canvas.drawRoundRect(artwork.left + artSize * 0.14f,
            artwork.top + artSize * 0.58f, artwork.right - artSize * 0.12f,
            artwork.bottom - artSize * 0.12f, dp(4), dp(4), paint);

        float controlsLeft = card.right - dp(77);
        float textLeft = artwork.right + dp(10);
        float textRight = controlsLeft - dp(8);
        textPaint.setTextAlign(Paint.Align.LEFT);
        textPaint.setTextSize(dp(12));
        textPaint.setColor(Color.WHITE);
        drawEllipsized(canvas, "Midnight Drive", textLeft, card.centerY() - dp(2),
            Math.max(0.0f, textRight - textLeft));
        textPaint.setTextSize(dp(10));
        textPaint.setColor(Color.argb(190, 235, 235, 240));
        drawEllipsized(canvas, "Artist  •  Album", textLeft, card.centerY() + dp(15),
            Math.max(0.0f, textRight - textLeft));

        float buttonY = card.centerY();
        drawControlCircle(canvas, controlsLeft + dp(10), buttonY, dp(8), 0);
        drawControlCircle(canvas, controlsLeft + dp(38), buttonY, dp(12), 1);
        drawControlCircle(canvas, controlsLeft + dp(66), buttonY, dp(8), 2);

        float trackLeft = card.left + dp(12);
        float trackRight = card.right - dp(12);
        float trackY = card.bottom - dp(10);
        paint.setColor(Color.argb(76, 255, 255, 255));
        canvas.drawRoundRect(trackLeft, trackY, trackRight, trackY + dp(2),
            dp(1), dp(1), paint);
        paint.setColor(Color.argb(205, 230, 230, 236));
        canvas.drawRoundRect(trackLeft, trackY, trackLeft + (trackRight - trackLeft) * 0.38f,
            trackY + dp(2), dp(1), dp(1), paint);

        canvas.restoreToCount(save);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(1));
        paint.setColor(Color.argb(72, 255, 255, 255));
        canvas.drawRoundRect(card, corner, corner, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private void drawControlCircle(Canvas canvas, float centerX, float centerY,
        float radius, int control) {
        paint.setColor(Color.argb(control == 1 ? 66 : 30, 255, 255, 255));
        canvas.drawCircle(centerX, centerY, radius, paint);
        paint.setColor(Color.argb(225, 255, 255, 255));
        iconPath.reset();
        if (control == 1) {
            iconPath.moveTo(centerX - dp(3), centerY - dp(5));
            iconPath.lineTo(centerX + dp(5), centerY);
            iconPath.lineTo(centerX - dp(3), centerY + dp(5));
        } else if (control == 0) {
            iconPath.moveTo(centerX + dp(3), centerY - dp(4));
            iconPath.lineTo(centerX - dp(2), centerY);
            iconPath.lineTo(centerX + dp(3), centerY + dp(4));
        } else {
            iconPath.moveTo(centerX - dp(3), centerY - dp(4));
            iconPath.lineTo(centerX + dp(2), centerY);
            iconPath.lineTo(centerX - dp(3), centerY + dp(4));
        }
        iconPath.close();
        paint.setStyle(Paint.Style.FILL);
        canvas.drawPath(iconPath, paint);
    }

    private void drawEllipsized(Canvas canvas, String value, float x, float baseline,
        float availableWidth) {
        if (availableWidth <= 0.0f) return;
        String display = value;
        while (display.length() > 1 && textPaint.measureText(display) > availableWidth) {
            display = display.substring(0, display.length() - 2) + "…";
        }
        canvas.drawText(display, x, baseline, textPaint);
    }

    private void drawArtworkBackground(Canvas canvas, float width, float height) {
        paint.setShader(new android.graphics.LinearGradient(
            0, 0, width, height,
            new int[] {
                Color.rgb(27, 30, 36),
                Color.rgb(47, 42, 45),
                Color.rgb(29, 34, 39)
            },
            null,
            Shader.TileMode.CLAMP
        ));
        canvas.drawRect(0, 0, width, height, paint);
        paint.setShader(null);

        paint.setColor(Color.argb(105, 117, 91, 83));
        canvas.drawCircle(width * 0.18f, height * 0.18f, dp(35), paint);
        paint.setColor(Color.argb(90, 72, 91, 101));
        canvas.drawCircle(width * 0.86f, height * 0.80f, dp(44), paint);
        paint.setColor(Color.argb(66, 143, 111, 93));
        canvas.drawRoundRect(width * 0.56f, height * 0.08f,
            width * 0.94f, height * 0.40f, dp(14), dp(14), paint);
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }
}
