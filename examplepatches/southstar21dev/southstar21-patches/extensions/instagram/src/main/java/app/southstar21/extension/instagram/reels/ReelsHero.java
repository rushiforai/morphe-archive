package app.southstar21.extension.instagram.reels;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;

import app.southstar21.extension.instagram.preview.Hero;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.Setting;

/**
 * Disable Reels' header: a fan of reels, one for each place they can be taken from. Switch a place
 * on and its reel lifts out of the fan and fades, and the others close up around the gap.
 */
final class ReelsHero extends Hero {
    private static final BooleanSetting[] PLACES = {DisableReelsPatch.HIDE_IN_FEED, DisableReelsPatch.HIDE_IN_EXPLORE,
            DisableReelsPatch.NO_SCROLLING, DisableReelsPatch.BLOCK_PLAYER};
    private static final String[] ICONS = {"home", "compass", "scroll", "block"};
    private static final int[][] FILLS = {{0xFFFF9A8B, 0xFF7B5CFF}, {0xFF3FD0C9, 0xFF3A5BFF}, {0xFFFFC46B, 0xFFFF4F7B}, {0xFFE0A3FF, 0xFF6E7BFF}};

    private final Spring[] shown = new Spring[PLACES.length];
    private final Path play = new Path();

    private ReelsHero(Activity activity) {
        super(activity, DisableReelsPatch.SETTINGS);
        for (int i = 0; i < shown.length; i++) shown[i] = smooth(PLACES[i].get() ? 0f : 1f);
    }

    static View create(Activity activity) {
        return new ReelsHero(activity);
    }

    @Override
    protected String word(BooleanSetting s, boolean on) {
        if (s == DisableReelsPatch.HIDE_IN_FEED || s == DisableReelsPatch.HIDE_IN_EXPLORE) return on ? "Reels removed" : "Reels shown";
        return super.word(s, on);
    }

    @Override
    protected void update(Setting setting) {
        for (int i = 0; i < PLACES.length; i++) shown[i].to(PLACES[i].get() ? 0f : 1f);
    }

    @Override
    protected void paintHero(Canvas c) {
        float cx = w / 2f, cy = 158f;
        glow(c, cx, cy, 160f, 0xFFFF375F, 1f);
        float total = 0f;
        for (Spring s : shown) total += s.clamped();
        float slot = 0f;
        // Back to front: the fan's outer cards first, so the middle ones sit on top.
        int[] order = {0, 3, 1, 2};
        float[] slots = new float[shown.length];
        for (int i = 0; i < shown.length; i++) {
            slots[i] = slot;
            slot += shown[i].clamped();
        }
        for (int i : order) {
            float p = shown[i].x, pc = shown[i].clamped();
            float pos = slots[i] + pc / 2f - total / 2f;
            float angle = pos * 13f + (1f - pc) * (pos >= 0 ? 18f : -18f);
            float dx = pos * 46f, dy = -70f * (1f - p);
            float scale = 0.72f + 0.28f * pc;
            float alpha = pc;
            if (alpha <= 0.01f) continue;
            c.save();
            c.translate(cx + dx, cy + dy + Math.abs(pos) * 8f);
            c.rotate(angle);
            c.scale(scale, scale);
            card(c, i, alpha);
            c.restore();
        }
        if (total < 0.05f) say(c, "No reels here", cx, cy + 6f, 17f, sub, true);
    }

    /** One reel, centered on the origin. */
    private void card(Canvas c, int i, float alpha) {
        float cw = 96f, ch = 158f;
        rect.set(-cw / 2f, -ch / 2f, cw / 2f, ch / 2f);
        paint.setShader(null);
        paint.setStyle(android.graphics.Paint.Style.FILL);
        paint.setColor(withAlpha(0xFF000000, alpha));
        paint.setShadowLayer(18f, 0f, 10f, withAlpha(0x8C000000, alpha));
        c.drawRoundRect(rect, 20f, 20f, paint);
        paint.clearShadowLayer();
        paint.setShader(new LinearGradient(rect.left, rect.top, rect.right, rect.bottom, FILLS[i][0], FILLS[i][1], Shader.TileMode.CLAMP));
        paint.setAlpha(Math.round(255 * alpha));
        c.drawRoundRect(rect, 20f, 20f, paint);
        paint.setShader(new RadialGradient(rect.left + cw * 0.3f, rect.top + ch * 0.25f, cw * 0.8f, 0x59FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        c.drawRoundRect(rect, 20f, 20f, paint);
        paint.setShader(null);
        paint.setStyle(android.graphics.Paint.Style.STROKE);
        paint.setStrokeWidth(0.8f);
        paint.setColor(withAlpha(0x59FFFFFF, alpha));
        c.drawRoundRect(rect, 20f, 20f, paint);
        paint.setStyle(android.graphics.Paint.Style.FILL);
        play.reset();
        play.moveTo(-9f, -26f);
        play.lineTo(13f, -12f);
        play.lineTo(-9f, 2f);
        play.close();
        paint.setColor(withAlpha(0xFFFFFFFF, alpha));
        c.drawPath(play, paint);
        // Where this reel lives, on a small glass disc at its foot.
        paint.setColor(withAlpha(0x40FFFFFF, alpha));
        c.drawCircle(0f, ch / 2f - 28f, 15f, paint);
        icon(c, ICONS[i], 0f, ch / 2f - 28f, 17f, 0xFFFFFFFF, 2f, alpha);
    }
}
