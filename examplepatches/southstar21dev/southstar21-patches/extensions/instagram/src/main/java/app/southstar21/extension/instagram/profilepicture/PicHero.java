package app.southstar21.extension.instagram.profilepicture;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;

import app.southstar21.extension.instagram.preview.Hero;
import app.southstar21.extension.instagram.settings.Setting;

/**
 * View profile picture's header: a profile picture in its ring with the patch's button on it.
 * Every few seconds the picture opens up to full size and settles back, as it does in the app.
 */
final class PicHero extends Hero {
    private final Spring open = spring(0f, 120f, 0.86f), button;
    private final Path clip = new Path();
    private final Runnable cycle = new Runnable() {
        @Override
        public void run() {
            open.to(open.target > 0.5f ? 0f : 1f);
            postDelayed(this, open.target > 0.5f ? 2200 : 3400);
        }
    };

    private PicHero(Activity activity) {
        super(activity, ViewProfilePicturePatch.SETTINGS);
        button = bouncy(patch.enabled.get() ? 1f : 0f);
    }

    static View create(Activity activity) {
        return new PicHero(activity);
    }

    @Override
    protected void update(Setting setting) {
        button.to(patch.enabled.get() ? 1f : 0f);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (animating()) postDelayed(cycle, 1600);
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(cycle);
        super.onDetachedFromWindow();
    }

    @Override
    protected void paintHero(Canvas c) {
        float cx = w / 2f, cy = 158f;
        glow(c, cx, cy, 160f, 0xFFBF5AF2, 1f);
        float o = open.x, oc = open.clamped();
        float side = lerp(110f, 210f, o), radius = lerp(side / 2f, 30f, oc);
        rect.set(cx - side / 2f, cy - side / 2f, cx + side / 2f, cy + side / 2f);
        // The story ring, fading as the picture opens.
        if (oc < 1f) {
            paint.setShader(new LinearGradient(rect.left, rect.bottom, rect.right, rect.top, new int[]{0xFFF9B040, 0xFFE0457B, 0xFFB23ACB},
                    null, Shader.TileMode.CLAMP));
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(3.5f);
            paint.setColor(0xFF000000);
            paint.setAlpha(Math.round(255 * (1f - oc)));
            c.drawCircle(cx, cy, side / 2f + 6f, paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(null);
        }
        paint.setColor(0xFF000000);
        paint.setShadowLayer(26f, 0f, 14f, 0x73000000);
        c.drawRoundRect(rect, radius, radius, paint);
        paint.clearShadowLayer();
        c.save();
        clip.reset();
        clip.addRoundRect(rect, radius, radius, Path.Direction.CW);
        c.clipPath(clip);
        paint.setShader(new LinearGradient(rect.left, rect.top, rect.right, rect.bottom, 0xFF6E7BFF, 0xFFE0A3FF, Shader.TileMode.CLAMP));
        c.drawRect(rect, paint);
        paint.setShader(new RadialGradient(rect.left + side * 0.75f, rect.top + side * 0.85f, side * 0.6f, 0xB3FF8FCF, 0x00FF8FCF, Shader.TileMode.CLAMP));
        c.drawRect(rect, paint);
        paint.setShader(null);
        // A face: a head and shoulders, soft.
        paint.setColor(0xFFFCE3B6);
        c.drawCircle(cx, cy - side * 0.1f, side * 0.18f, paint);
        rect.set(cx - side * 0.34f, cy + side * 0.14f, cx + side * 0.34f, cy + side * 0.72f);
        c.drawOval(rect, paint);
        c.restore();
        // The patch's button, on the picture's bottom left.
        float b = button.x;
        if (b > 0.01f) {
            float bx = cx - side / 2f * 0.73f - 2f, by = cy + side / 2f * 0.73f + 2f;
            if (oc > 0.5f) {
                bx = cx - side / 2f + 22f;
                by = cy + side / 2f - 22f;
            }
            c.save();
            c.scale(Math.max(0f, b), Math.max(0f, b), bx, by);
            paint.setColor(page);
            c.drawCircle(bx, by, 16f, paint);
            paint.setColor(dark ? 0xFF3A3A3C : 0xFFEFEFEF);
            c.drawCircle(bx, by, 13f, paint);
            icon(c, "expand", bx, by, 15f, ink, 2.2f, 1f);
            c.restore();
        }
    }
}
