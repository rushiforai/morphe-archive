package app.morphe.extension.syncforreddit.ui.glass;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * The wash the glass is laid over: the screen's own background, with three soft pools of the
 * accent and of its neighbours on the color wheel, one in each of three corners. Glass needs
 * something behind it to be seen as glass at all, and a wash of the theme's own color is what
 * keeps that something from fighting the posts.
 */
final class Aurora extends Drawable {
    private final int background;
    private final int[] pools;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    /** Where each pool sits, as a share of the width and the height, and how far it reaches. */
    private static final float[][] AT = {
            {0.10f, 0.05f, 0.95f},
            {1.00f, 0.50f, 0.85f},
            {0.05f, 1.00f, 0.95f},
    };

    Aurora(int background, int accent, boolean dark) {
        this.background = background;
        int strength = dark ? GlassConfig.washDark : GlassConfig.washLight;
        accent = vivid(accent, dark);
        GlassTilt.drawing(this);
        this.pools = new int[] {
                withAlpha(accent, strength),
                withAlpha(turn(accent, 50), Math.max(0, strength - 0x10)),
                withAlpha(turn(accent, -45), Math.max(0, strength - 0x08)),
        };
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        Rect bounds = getBounds();
        canvas.drawColor(background);
        if ((pools[0] >>> 24) == 0) {
            return;
        }
        float width = bounds.width();
        float height = bounds.height();
        // Against the tilt, by a little, and the far pools further than the near: the wash is
        // behind the glass, so it seems to move the other way as the phone turns.
        float shiftX = -GlassTilt.across * width * 0.22f;
        float shiftY = -GlassTilt.down * height * 0.12f;
        // And the wash turns a little about the middle of the screen, so its direction follows
        // the tilt: the pools sit near the corners, so a small turn carries them a long way.
        double turn = Math.toRadians(GlassTilt.across * 40f + GlassTilt.down * 15f);
        float cos = (float) Math.cos(turn);
        float sin = (float) Math.sin(turn);
        float middleX = bounds.left + width / 2f;
        float middleY = bounds.top + height / 2f;
        for (int at = 0; at < AT.length; at++) {
            float depth = 0.7f + 0.3f * at;
            float px = bounds.left + width * AT[at][0] - middleX;
            float py = bounds.top + height * AT[at][1] - middleY;
            float x = middleX + px * cos - py * sin + shiftX * depth;
            float y = middleY + px * sin + py * cos + shiftY * depth;
            float reach = Math.max(1f, width * AT[at][2]);
            paint.setShader(new RadialGradient(x, y, reach,
                    pools[at], pools[at] & 0x00FFFFFF, Shader.TileMode.CLAMP));
            canvas.drawRect(bounds, paint);
        }
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (Math.max(0, Math.min(255, alpha)) << 24);
    }

    /**
     * The accent, brought up to enough color to be seen as a wash. Sync's accent can be close
     * to gray, and a gray wash reads as a dirty screen rather than as glass.
     */
    private static int vivid(int color, boolean dark) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[1] = Math.max(hsv[1], 0.40f);
        hsv[2] = dark ? Math.max(hsv[2], 0.55f) : Math.max(hsv[2], 0.85f);
        return Color.HSVToColor(hsv);
    }

    /** The same color moved round the color wheel. */
    private static int turn(int color, float degrees) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[0] = (hsv[0] + degrees + 360f) % 360f;
        hsv[1] = Math.max(hsv[1], 0.40f);
        return Color.HSVToColor(hsv);
    }

    @Override
    public void setAlpha(int alpha) {}

    @Override
    public void setColorFilter(@Nullable ColorFilter filter) {}

    @Override
    public int getOpacity() {
        return PixelFormat.OPAQUE;
    }
}
