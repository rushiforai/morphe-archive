package app.ra1nify.f4t.extension.keyboard;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;

/** Animated Bugdroid robot preview (rotating hue). */
final class AndroidBotView extends View {

    private static final long HUE_PERIOD_MS = 18_000L;
    private static final float BASE_HUE = 146.8f;
    private static final float SATURATION = 0.723f;
    private static final float VALUE = 0.863f;
    private static final float EYE_RADIUS_RATIO = 0.12f;
    private static final float EYE_OFFSET_RATIO = 0.44f;
    private static final float EYE_VERTICAL_RATIO = -0.42f;
    private static final int SIZE_DP = 160;

    private final Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint eyes = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final float[] hsv = {BASE_HUE, SATURATION, VALUE};
    private long startMs;

    AndroidBotView(Context context, int backgroundColor) {
        super(context);
        eyes.setColor(backgroundColor);
        int height = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP,
                SIZE_DP, getResources().getDisplayMetrics()));
        setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, height));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startMs = SystemClock.uptimeMillis();
        postInvalidateOnAnimation();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        long elapsed = SystemClock.uptimeMillis() - startMs;
        hsv[0] = (BASE_HUE + (elapsed % HUE_PERIOD_MS) * 360f / HUE_PERIOD_MS) % 360f;
        body.setColor(Color.HSVToColor(hsv));
        drawBugdroid(canvas);
        if (isAttachedToWindow()) postInvalidateOnAnimation();
    }

    private void drawBugdroid(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        if (w <= 0f || h <= 0f) return;

        float cx = w / 2f;
        float cy = h / 2f;
        float s = Math.min(w, h) * 0.72f;

        float headR = s * 0.28f;
        float gap = s * 0.04f;
        float bodyW = s * 0.56f;
        float bodyH = s * 0.44f;
        float armW = s * 0.11f;
        float armH = s * 0.36f;
        float legW = s * 0.11f;
        float legH = s * 0.20f;
        float antennaW = s * 0.026f;
        float headCenterY = cy - s * 0.15f;

        // 1. Antennae (two, round caps, slanted out from the head arc ends).
        body.setStrokeWidth(antennaW);
        body.setStrokeCap(Paint.Cap.ROUND);
        float antLen = s * 0.12f;
        float antDx = antLen * 0.5f;
        float antDy = antLen * 0.866f;
        float antBaseY = headCenterY - headR * 0.866f;
        canvas.drawLine(cx - headR * 0.5f, antBaseY,
                cx - headR * 0.5f - antDx, antBaseY - antDy, body);
        canvas.drawLine(cx + headR * 0.5f, antBaseY,
                cx + headR * 0.5f + antDx, antBaseY - antDy, body);
        body.setStrokeCap(Paint.Cap.BUTT);
        body.setStrokeWidth(0f);

        // 2. Head (upper half circle; useCenter makes the bottom edge straight).
        rect.set(cx - headR, headCenterY - headR, cx + headR, headCenterY + headR);
        canvas.drawArc(rect, 180f, 180f, true, body);

        // Eyes painted in the background color: a real cut-out on a solid page.
        float eyeR = headR * EYE_RADIUS_RATIO;
        float eyeOffset = headR * EYE_OFFSET_RATIO;
        float eyeY = headCenterY + headR * EYE_VERTICAL_RATIO;
        canvas.drawCircle(cx - eyeOffset, eyeY, eyeR, eyes);
        canvas.drawCircle(cx + eyeOffset, eyeY, eyeR, eyes);

        // 3. Body (rounded rect plus a square rect filling the top two corners).
        float bodyTop = headCenterY + gap;
        float corner = s * 0.08f;
        rect.set(cx - bodyW / 2f, bodyTop, cx + bodyW / 2f, bodyTop + bodyH);
        canvas.drawRoundRect(rect, corner, corner, body);
        rect.set(cx - bodyW / 2f, bodyTop, cx + bodyW / 2f, bodyTop + corner);
        canvas.drawRect(rect, body);

        // 4. Arms.
        float armOffset = bodyW / 2f + gap + armW / 2f;
        float armRadius = armW / 2f;
        rect.set(cx - armOffset - armW / 2f, bodyTop,
                cx - armOffset + armW / 2f, bodyTop + armH);
        canvas.drawRoundRect(rect, armRadius, armRadius, body);
        rect.set(cx + armOffset - armW / 2f, bodyTop,
                cx + armOffset + armW / 2f, bodyTop + armH);
        canvas.drawRoundRect(rect, armRadius, armRadius, body);

        // 5. Legs.
        float legTop = bodyTop + bodyH - corner;
        float legOffset = bodyW * 0.22f;
        float legRadius = legW / 2f;
        rect.set(cx - legOffset - legW / 2f, legTop,
                cx - legOffset + legW / 2f, legTop + legH + corner);
        canvas.drawRoundRect(rect, legRadius, legRadius, body);
        rect.set(cx + legOffset - legW / 2f, legTop,
                cx + legOffset + legW / 2f, legTop + legH + corner);
        canvas.drawRoundRect(rect, legRadius, legRadius, body);
    }
}
