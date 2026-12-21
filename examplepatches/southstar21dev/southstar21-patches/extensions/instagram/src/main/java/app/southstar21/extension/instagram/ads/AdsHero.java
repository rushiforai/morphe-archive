package app.southstar21.extension.instagram.ads;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.View;

import app.southstar21.extension.instagram.preview.Hero;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.Setting;

/**
 * Hide ads' header: a little feed of cards, a friend's post on top and under it a sponsored post,
 * an ad carousel and the share sheet's group chat button. Each one the patch hides folds away
 * with a spring and the rest close up.
 */
final class AdsHero extends Hero {
    private final Spring sponsored, units, group;

    private AdsHero(Activity activity) {
        super(activity, HideAdsPatch.SETTINGS);
        sponsored = smooth(shown(HideAdsPatch.HIDE_SPONSORED));
        units = smooth(shown(HideAdsPatch.HIDE_FEED_UNITS));
        group = smooth(shown(HideAdsPatch.HIDE_GROUP_CHAT));
    }

    static View create(Activity activity) {
        return new AdsHero(activity);
    }

    private float shown(BooleanSetting s) {
        return patch.enabled.get() && s.get() ? 0f : 1f;
    }

    @Override
    protected String word(BooleanSetting s, boolean on) {
        return on ? "Hidden" : "Shown";
    }

    @Override
    protected void update(Setting setting) {
        sponsored.to(shown(HideAdsPatch.HIDE_SPONSORED));
        units.to(shown(HideAdsPatch.HIDE_FEED_UNITS));
        group.to(shown(HideAdsPatch.HIDE_GROUP_CHAT));
    }

    @Override
    protected void paintHero(Canvas c) {
        float cx = w / 2f, cw = Math.min(236f, w - 80f), left = cx - cw / 2f;
        glow(c, cx, 160f, 160f, 0xFFFF9F0A, 1f);
        float[] heights = {62f, 72f, 74f, 40f};
        float[] p = {1f, sponsored.clamped(), units.clamped(), group.clamped()};
        float total = 0f;
        for (int i = 0; i < 4; i++) total += heights[i] * p[i] + (i > 0 ? 10f * p[i] : 0f);
        float y = 160f - total / 2f + 8f;
        for (int i = 0; i < 4; i++) {
            if (p[i] < 0.01f) continue;
            if (i > 0) y += 10f * p[i];
            float hh = heights[i] * p[i];
            c.save();
            c.translate(left, y);
            // Clipped so a card folds away, with room for its whole shadow (14 blur, 6 down) once it's shown.
            float room = 24f * p[i] * p[i];
            c.clipRect(-24f, -room * 0.7f, cw + 24f, hh + room);
            float s = 0.92f + 0.08f * p[i];
            c.scale(s, s, cw / 2f, hh / 2f);
            item(c, i, cw, heights[i], p[i]);
            c.restore();
            y += hh;
        }
    }

    private void item(Canvas c, int i, float cw, float ch, float a) {
        int card = dark ? 0xFF2C2C2E : 0xFFFFFFFF;
        rect.set(0f, 0f, cw, ch);
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(withAlpha(card, a));
        paint.setShadowLayer(14f, 0f, 6f, withAlpha(dark ? 0x66000000 : 0x26000000, a));
        c.drawRoundRect(rect, 16f, 16f, paint);
        paint.clearShadowLayer();
        switch (i) {
            case 0: // a friend's post
                paint.setShader(new LinearGradient(0, 0, cw, ch, 0xFF3FD0C9, 0xFF5B8CFF, Shader.TileMode.CLAMP));
                paint.setColor(0xFF000000);
                paint.setAlpha(Math.round(255 * a));
                c.drawRoundRect(rect, 16f, 16f, paint);
                paint.setShader(null);
                paint.setColor(withAlpha(0xFFF8CBAD, a));
                c.drawCircle(22f, ch / 2f, 13f, paint);
                bar(c, 44f, ch / 2f - 9f, 70f, 0xE6FFFFFF, a);
                bar(c, 44f, ch / 2f + 4f, 46f, 0x99FFFFFF, a);
                break;
            case 1: // a sponsored post
                paint.setShader(new LinearGradient(12f, 12f, 48f, 48f, 0xFFFFB340, 0xFFFF6B3D, Shader.TileMode.CLAMP));
                paint.setColor(0xFF000000);
                paint.setAlpha(Math.round(255 * a));
                rect.set(12f, (ch - 40f) / 2f, 52f, (ch + 40f) / 2f);
                c.drawRoundRect(rect, 10f, 10f, paint);
                paint.setShader(null);
                words(c, "brightshoes", 64f, ch / 2f - 4f, 14f, ink, a, true);
                words(c, "Sponsored", 64f, ch / 2f + 14f, 12f, sub, a, false);
                rect.set(cw - 74f, ch / 2f - 14f, cw - 12f, ch / 2f + 14f);
                paint.setColor(withAlpha(0xFF0A84FF, a));
                c.drawRoundRect(rect, 14f, 14f, paint);
                text.setTextSize(12f);
                text.setTypeface(MEDIUM);
                text.setColor(withAlpha(0xFFFFFFFF, a));
                c.drawText("Shop", rect.centerX(), rect.centerY() + 4.3f, text);
                break;
            case 2: // an ad carousel
                words(c, "Sponsored for you", 14f, 22f, 12f, sub, a, true);
                for (int k = 0; k < 3; k++) {
                    float l = 14f + k * ((cw - 28f - 16f) / 3f + 8f), tw = (cw - 28f - 16f) / 3f;
                    rect.set(l, 32f, l + tw, ch - 10f);
                    paint.setShader(new LinearGradient(rect.left, rect.top, rect.right, rect.bottom,
                            new int[][]{{0xFFFFC46B, 0xFFFF6B6B}, {0xFFE0A3FF, 0xFF6E7BFF}, {0xFFA7F070, 0xFF2FB5A0}}[k][0],
                            new int[][]{{0xFFFFC46B, 0xFFFF6B6B}, {0xFFE0A3FF, 0xFF6E7BFF}, {0xFFA7F070, 0xFF2FB5A0}}[k][1], Shader.TileMode.CLAMP));
                    paint.setColor(0xFF000000);
                    paint.setAlpha(Math.round(255 * a));
                    c.drawRoundRect(rect, 8f, 8f, paint);
                }
                paint.setShader(null);
                break;
            default: // the share sheet's group chat button
                text.setTextSize(13.5f);
                text.setTypeface(MEDIUM);
                text.setColor(withAlpha(ink, a));
                c.drawText("Send to new group chat", cw / 2f, ch / 2f + 4.8f, text);
                break;
        }
    }

    private void bar(Canvas c, float l, float t, float bw, int color, float a) {
        paint.setColor(withAlpha(color, a));
        rect.set(l, t, l + bw, t + 6f);
        c.drawRoundRect(rect, 3f, 3f, paint);
    }

    private void words(Canvas c, String s, float x, float y, float sp, int color, float a, boolean bold) {
        text.setTextAlign(Paint.Align.LEFT);
        text.setTextSize(sp);
        text.setTypeface(bold ? MEDIUM : android.graphics.Typeface.DEFAULT);
        text.setColor(withAlpha(color, a));
        c.drawText(s, x, y, text);
        text.setTextAlign(Paint.Align.CENTER);
    }
}
