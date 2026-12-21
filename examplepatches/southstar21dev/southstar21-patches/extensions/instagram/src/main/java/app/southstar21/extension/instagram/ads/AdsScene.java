package app.southstar21.extension.instagram.ads;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

import app.southstar21.extension.instagram.preview.Scene;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.Setting;

/**
 * The home feed with a sponsored post and an ad carousel that close up as they're hidden, and the
 * share sheet losing its group chat button.
 */
final class AdsScene extends Scene {
    private AdsScene(Activity activity, Setting focus, boolean demo) {
        super(activity, HideAdsPatch.SETTINGS, focus, demo);
    }

    static View create(Activity activity, Setting focus, boolean demo) {
        return new AdsScene(activity, focus, demo);
    }

    @Override
    protected String word(BooleanSetting s, boolean on) {
        return on ? "Hidden" : "Shown";
    }

    @Override
    protected boolean captionAtBottom() {
        return focus != HideAdsPatch.HIDE_GROUP_CHAT;
    }

    @Override
    protected void paintScene(Canvas c) {
        if (focus == HideAdsPatch.HIDE_GROUP_CHAT) share(c);
        else feed(c);
    }

    private float outline(float gone) {
        if (demo) return 1f - gone;
        if (focus == null) return 0f;
        return clamp(1f - (clock() - 1600) / 1800f) * (1f - gone);
    }

    private void ring(Canvas c, float top, float bottom, float a) {
        if (a <= 0f || bottom - top < 8f) return;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.4f);
        paint.setColor(withAlpha(ACCENT, a));
        rect.set(5f, top + 3f, w - 5f, bottom - 3f);
        c.drawRoundRect(rect, 14f, 14f, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    // region Feed

    private void feed(Canvas c) {
        boolean units = focus == HideAdsPatch.HIDE_FEED_UNITS;
        avatar(c, 24f, 22f, 11f, 0, false);
        words(c, 42f, 17f, 64f, 9f, ink);
        photo(c, 0f, 40f, w, units ? 36f : 24f, 1, 0f);
        float y = units ? 76f : 64f;

        if (!units) {
            // A sponsored post: the brand, "Sponsored", its picture and a Shop now bar.
            float gone = onF(HideAdsPatch.HIDE_SPONSORED);
            float block = 196f * (1f - gone);
            if (block > 0.5f) {
                c.save();
                c.clipRect(0f, y, w, y + block);
                box(c, 13f, y + 11f, 35f, y + 33f, 7f, 0xFF1F2A44);
                say(c, "brightshoes", 44f, y + 21f, 13f, ink, true);
                say(c, "Sponsored", 44f, y + 34f, 11f, sub, false);
                photo(c, 0f, y + 44f, w, 116f, 4, 0f);
                box(c, 0f, y + 160f, w, y + 192f, 0f, ACCENT);
                say(c, "Shop now", 14f, y + 181f, 13f, 0xFFFFFFFF, true);
                icon(c, "chev", w - 20f, y + 176f, 16f, 0xFFFFFFFF, 2.4f, 255);
                c.restore();
                ring(c, y, y + block, outline(gone));
            }
            y += block;
        } else {
            // The ad units: a "Why am I seeing ads" prompt and a carousel of sponsored products.
            float gone = onF(HideAdsPatch.HIDE_FEED_UNITS);
            float block = 210f * (1f - gone);
            if (block > 0.5f) {
                c.save();
                c.clipRect(0f, y, w, y + block);
                box(c, 12f, y + 10f, w - 12f, y + 48f, 12f, chip);
                icon(c, "help", 32f, y + 29f, 18f, ink, 2f, 255);
                say(c, "Why am I seeing ads?", 50f, y + 34f, 13.5f, ink, true);
                icon(c, "chev", w - 30f, y + 29f, 14f, sub, 2.2f, 255);
                say(c, "Sponsored for you", 14f, y + 72f, 13.5f, ink, true);
                for (int i = 0; i < 3; i++) {
                    float l = 12f + i * 120f;
                    box(c, l, y + 82f, l + 112f, y + 202f, 12f, chip);
                    photo(c, l + 6f, y + 88f, 100f, 72f, 2 + i, 8f);
                    words(c, l + 10f, y + 168f, 60f, 8f, ink);
                    box(c, l + 10f, y + 180f, l + 56f, y + 196f, 8f, ACCENT);
                }
                c.restore();
                ring(c, y, y + block, outline(gone));
            }
            y += block;
        }
        avatar(c, 24f, y + 22f, 11f, 3, false);
        words(c, 42f, y + 17f, 54f, 9f, ink);
        photo(c, 0f, y + 42f, w, Math.max(0f, h - y - 42f), 0, 0f);
    }

    // endregion

    // region Share sheet

    private void share(Canvas c) {
        float gone = onF(HideAdsPatch.HIDE_GROUP_CHAT);
        photo(c, 0f, 0f, w, h, 2, 0f);
        paint.setColor(0x66000000);
        c.drawRect(0, 0, w, h, paint);
        int sheet = dark ? 0xFF1C1C1E : 0xFFFFFFFF;
        // Low enough that the caption sits above the sheet.
        float top = 44f;
        box(c, 0f, top, w, h + 30f, 22f, sheet);
        box(c, w / 2f - 18f, top + 7f, w / 2f + 18f, top + 11f, 2f, line);
        // People, two of them picked.
        for (int i = 0; i < 4; i++) {
            float cx = w * (0.14f + i * 0.24f), cy = top + 32f;
            avatar(c, cx, cy, 15f, i + 1, false);
            if (i < 2) {
                paint.setColor(ACCENT);
                c.drawCircle(cx + 11f, cy + 11f, 7f, paint);
                icon(c, "tick", cx + 11f, cy + 11f, 10f, 0xFFFFFFFF, 3f, 255);
            }
            words(c, cx - 15f, cy + 21f, 30f, 6f, sub);
        }
        // Send separately, and under it the group chat button the option takes away.
        float by = top + 62f;
        box(c, 16f, by, w - 16f, by + 34f, 12f, ACCENT);
        sayCentered(c, "Send separately", w / 2f, by + 22f, 13.5f, 0xFFFFFFFF, true);
        float group = 42f * (1f - gone);
        if (group > 0.5f) {
            float gy = by + 42f;
            c.save();
            c.clipRect(0f, gy - 4f, w, gy + group);
            box(c, 16f, gy, w - 16f, gy + 34f, 12f, chip);
            sayCentered(c, "Send to new group chat", w / 2f, gy + 22f, 13.5f, withAlpha(ink, 1f - gone), true);
            c.restore();
            float o = outline(gone);
            if (o > 0f) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2.4f);
                paint.setColor(withAlpha(ACCENT, o));
                rect.set(11f, gy - 5f, w - 11f, gy + Math.max(10f, group - 3f));
                c.drawRoundRect(rect, 16f, 16f, paint);
                paint.setStyle(Paint.Style.FILL);
            }
        }
    }

    // endregion
}
