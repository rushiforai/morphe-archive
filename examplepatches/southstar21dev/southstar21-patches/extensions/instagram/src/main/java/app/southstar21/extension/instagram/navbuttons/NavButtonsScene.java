package app.southstar21.extension.instagram.navbuttons;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

import app.southstar21.extension.instagram.liquidglass.LiquidGlassNavBarPatch;
import app.southstar21.extension.instagram.preview.Scene;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.Setting;

/**
 * Instagram's home with its tab bar, where the tabs the user hides slide out of the bar and the
 * heart leaves the top of the page. The bar floats when the Navigation bar patch is on, as it
 * would in the app.
 */
final class NavButtonsScene extends Scene {
    /** The bar's tabs left to right, with what hides each (null: always there) and its icon. */
    private static final String[] ICONS = {"home", "reels", "send", "create", "search", "sparkle", "person"};
    private final BooleanSetting[] hides = {null, HideNavigationButtonsPatch.HIDE_REELS,
            HideNavigationButtonsPatch.HIDE_MESSAGES, HideNavigationButtonsPatch.HIDE_CREATE,
            HideNavigationButtonsPatch.HIDE_SEARCH, HideNavigationButtonsPatch.HIDE_DYNAMIC, null};
    private final float[] shown = new float[ICONS.length];

    private NavButtonsScene(Activity activity, Setting focus, boolean demo) {
        super(activity, HideNavigationButtonsPatch.SETTINGS, focus, demo);
    }

    static View create(Activity activity, Setting focus, boolean demo) {
        return new NavButtonsScene(activity, focus, demo);
    }

    @Override
    protected String word(BooleanSetting s, boolean on) {
        return on ? "Hidden" : "Shown";
    }

    @Override
    protected boolean captionAtBottom() {
        return true;
    }

    @Override
    protected boolean captionAtEnd() {
        return true;
    }

    @Override
    protected float captionLift() {
        return 70f;
    }

    private boolean floating() {
        try {
            return LiquidGlassNavBarPatch.SETTINGS.isActive();
        } catch (Throwable t) {
            return false;
        }
    }

    /** How strongly to ring the spot that changes: always in a demo while it's there, briefly on a page. */
    private float markStrength(float f) {
        if (demo) return 1f - f;
        if (focus == null) return 0f;
        float fade = clamp(1f - (clock() - 1600) / 1800f);
        return fade * (1f - f * 0.6f);
    }

    @Override
    protected void paintScene(Canvas c) {
        // The top of Home: "For you", the heart, stories and a post.
        say(c, "For you", 14f, 30f, 18f, ink, true);
        float chevX = 14f + measure("For you", 18f, true) + 10f;
        c.save();
        c.rotate(90f, chevX, 24f);
        icon(c, "chev", chevX, 24f, 14f, ink, 2.4f, 255);
        c.restore();
        float heart = 1f - onF(HideNavigationButtonsPatch.HIDE_ACTIVITY);
        if (heart > 0f) {
            c.save();
            float s = 0.4f + 0.6f * heart;
            c.scale(s, s, w - 26f, 24f);
            icon(c, "heart", w - 26f, 24f, 24f, ink, 2f, Math.round(255 * heart));
            c.restore();
        }
        if (focus == HideNavigationButtonsPatch.HIDE_ACTIVITY) mark(c, w - 26f, 24f, 18f, markStrength(1f - heart));
        for (int i = 0; i < 6; i++) avatar(c, 32f + i * 50f, 66f, 19f, i, true);
        avatar(c, 26f, 112f, 11f, 2, false);
        words(c, 44f, 107f, 70f, 9f, ink);
        photo(c, 0f, 132f, w, Math.max(0f, h - 132f), 0, 0f);

        // The tab bar.
        boolean floats = floating();
        float barH = floats ? 52f : 50f;
        float left = floats ? 16f : 0f, right = floats ? w - 16f : w;
        float bottom = floats ? h - 12f : h;
        float top = bottom - barH;
        if (floats) {
            paint.setShadowLayer(10f, 0f, 3f, 0x33000000);
            box(c, left, top, right, bottom, barH / 2f, dark ? 0xF71C1C1E : 0xF5FFFFFF);
            paint.clearShadowLayer();
        } else {
            box(c, left, top, right, bottom, 0f, bg);
            paint.setColor(line);
            c.drawRect(left, top, right, top + 1f, paint);
        }
        float total = 0f;
        for (int i = 0; i < ICONS.length; i++) {
            shown[i] = hides[i] == null ? 1f : 1f - onF(hides[i]);
            total += shown[i];
        }
        float x = left + (floats ? 10f : 0f);
        float span = (right - left) - (floats ? 20f : 0f);
        float cy = (top + bottom) / 2f;
        for (int i = 0; i < ICONS.length; i++) {
            float tw = span * shown[i] / total;
            float cx = x + tw / 2f;
            x += tw;
            if (shown[i] > 0.01f) {
                c.save();
                float s = 0.35f + 0.65f * shown[i];
                c.scale(s, s, cx, cy);
                if ("person".equals(ICONS[i])) {
                    avatar(c, cx, cy, 11f, 0, false);
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(1.4f);
                    paint.setColor(ink);
                    c.drawCircle(cx, cy, 12.5f, paint);
                    paint.setStyle(Paint.Style.FILL);
                } else {
                    icon(c, ICONS[i], cx, cy, 25f, ink, 2f, Math.round(255 * shown[i]));
                }
                c.restore();
            }
            if (hides[i] != null && hides[i] == focus) mark(c, cx, cy, 20f, markStrength(1f - shown[i]));
        }
    }
}
