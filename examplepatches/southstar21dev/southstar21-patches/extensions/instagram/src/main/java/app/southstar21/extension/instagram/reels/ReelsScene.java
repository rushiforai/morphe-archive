package app.southstar21.extension.instagram.reels;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.View;

import app.southstar21.extension.instagram.preview.Scene;
import app.southstar21.extension.instagram.settings.Setting;

/**
 * Where Disable Reels acts, one place per option: the home feed losing its suggested reels, Explore
 * losing the sections with a reel, a reel that won't scroll on to the next, and a shared reel that
 * won't open.
 */
final class ReelsScene extends Scene {
    private ReelsScene(Activity activity, Setting focus, boolean demo) {
        super(activity, DisableReelsPatch.SETTINGS, focus, demo);
    }

    static View create(Activity activity, Setting focus, boolean demo) {
        return new ReelsScene(activity, focus, demo);
    }

    @Override
    protected boolean captionAtEnd() {
        return focus == DisableReelsPatch.NO_SCROLLING || focus == DisableReelsPatch.BLOCK_PLAYER;
    }

    @Override
    protected String word(app.southstar21.extension.instagram.settings.BooleanSetting s, boolean on) {
        if (s == DisableReelsPatch.HIDE_IN_FEED || s == DisableReelsPatch.HIDE_IN_EXPLORE) {
            return on ? "Reels removed" : "Reels shown";
        }
        return super.word(s, on);
    }

    @Override
    protected boolean captionAtBottom() {
        return focus == DisableReelsPatch.HIDE_IN_FEED || focus == DisableReelsPatch.HIDE_IN_EXPLORE;
    }

    @Override
    protected void paintScene(Canvas c) {
        if (focus == DisableReelsPatch.HIDE_IN_EXPLORE) explore(c);
        else if (focus == DisableReelsPatch.NO_SCROLLING) player(c);
        else if (focus == DisableReelsPatch.BLOCK_PLAYER) chat(c);
        else feed(c);
    }

    /** How strongly to outline what goes: always in a demo while it's there, briefly on a page. */
    private float outline(float gone) {
        if (demo) return 1f - gone;
        if (focus == null) return 0f;
        return clamp(1f - (clock() - 1600) / 1800f) * (1f - gone);
    }

    // region Home feed

    private void feed(Canvas c) {
        float gone = onF(DisableReelsPatch.HIDE_IN_FEED);
        avatar(c, 24f, 22f, 11f, 0, false);
        words(c, 42f, 17f, 64f, 9f, ink);
        photo(c, 0f, 40f, w, 46f, 1, 0f);
        float y = 86f;
        float block = 176f * (1f - gone);
        if (block > 0.5f) {
            c.save();
            c.clipRect(0f, y, w, y + block);
            int a = Math.round(255 * (1f - gone));
            icon(c, "reels", 24f, y + 22f, 18f, ink, 2f, a);
            say(c, "Suggested reels", 40f, y + 27f, 14f, withAlpha(ink, 1f - gone), true);
            for (int i = 0; i < 4; i++) {
                float l = 12f + i * 96f;
                photo(c, l, y + 42f, 88f, 124f, 2 + i, 10f);
                icon(c, "play", l + 16f, y + 42f + 110f, 14f, 0xFFFFFFFF, 2.2f, a);
                words(c, l + 26f, y + 42f + 106f, 26f, 7f, withAlpha(0xFFFFFFFF, 0.9f));
            }
            c.restore();
            float o = outline(gone);
            if (o > 0f) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2.4f);
                paint.setColor(withAlpha(ACCENT, o));
                rect.set(5f, y + 4f, w - 5f, y + block - 4f);
                c.drawRoundRect(rect, 14f, 14f, paint);
                paint.setStyle(Paint.Style.FILL);
            }
        }
        y += block;
        avatar(c, 24f, y + 22f, 11f, 3, false);
        words(c, 42f, y + 17f, 54f, 9f, ink);
        photo(c, 0f, y + 42f, w, Math.max(0f, h - y - 42f), 3, 0f);
    }

    // endregion

    // region Explore

    private void explore(Canvas c) {
        float gone = onF(DisableReelsPatch.HIDE_IN_EXPLORE);
        box(c, 12f, 10f, w - 12f, 42f, 11f, chip);
        icon(c, "search", 30f, 26f, 16f, sub, 2f, 255);
        say(c, "Search", 44f, 31f, 14f, sub, false);
        float cell = (w - 4f) / 3f, row = 64f, gap = 2f;
        float y = 50f;
        // A section of plain posts.
        for (int i = 0; i < 3; i++) photo(c, i * (cell + gap), y, cell, row, i, 0f);
        y += row + gap;
        // The section with a reel: a tall reel and four posts beside it. It goes as a whole.
        float sec = (2 * row + gap) * (1f - gone);
        if (sec > 0.5f) {
            c.save();
            c.clipRect(0f, y, w, y + sec);
            photo(c, 0f, y, cell, 2 * row + gap, 4, 0f);
            icon(c, "reels", cell - 14f, y + 14f, 16f, 0xFFFFFFFF, 2.2f, 255);
            for (int i = 0; i < 4; i++) {
                photo(c, (1 + i % 2) * (cell + gap), y + (i / 2) * (row + gap), cell, row, 1 + i, 0f);
            }
            c.restore();
            float o = outline(gone);
            if (o > 0f) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(2.6f);
                paint.setColor(withAlpha(ACCENT, o));
                rect.set(2f, y + 2f, w - 2f, y + sec - 2f);
                c.drawRoundRect(rect, 6f, 6f, paint);
                paint.setStyle(Paint.Style.FILL);
            }
            y += sec + gap * (1f - gone);
        }
        for (int i = 0; i < 3; i++) photo(c, i * (cell + gap), y, cell, row, 2 + i, 0f);
        y += row + gap;
        for (int i = 0; i < 3; i++) photo(c, i * (cell + gap), y, cell, row, i + 3, 0f);
    }

    // endregion

    // region Player

    private static final long SWIPE_MS = 3600;

    private void player(Canvas c) {
        boolean alone = on(DisableReelsPatch.NO_SCROLLING);
        paint.setColor(0xFF000000);
        c.drawRect(0, 0, w, h, paint);
        long t = resting() ? 0 : beat(SWIPE_MS);
        float lift;
        if (alone) {
            // Pulled up a little, then it springs back: there's nothing after it.
            float up = span(t, 800, 1150), back = span(t, 1150, 1650);
            lift = h * 0.16f * up * (1f - back) - h * 0.02f * back * (1f - span(t, 1650, 1900));
        } else {
            lift = h * span(t, 850, 1350) * (1f - span(t, 3100, 3500));
        }
        reel(c, -lift, 1, "mira");
        if (!alone) reel(c, h - lift, 4, "noah");
        float f = t < 650 ? 0f : t < 1250 ? 1f : 1f - span(t, 1250, 1500);
        finger(c, w / 2f, h - 40f - 90f * span(t, 650, 1200), resting() ? 0f : f);
        if (alone) {
            float pill = resting() ? (demo ? 0f : 1f) : span(t, 1300, 1550) * (1f - span(t, 3000, 3300));
            if (pill > 0f) {
                String s = "Plays alone";
                float pw = measure(s, 13f, true) + 46f;
                float top = h * 0.42f;
                box(c, (w - pw) / 2f, top, (w + pw) / 2f, top + 34f, 17f, withAlpha(0xF2FFFFFF, pill));
                icon(c, "lock", (w - pw) / 2f + 20f, top + 17f, 15f, 0xFF111114, 2.2f, Math.round(255 * pill));
                say(c, s, (w - pw) / 2f + 33f, top + 22f, 13f, withAlpha(0xFF111114, pill), true);
            }
        }
    }

    /** One reel filling the scene, moved down by {@code top}. */
    private void reel(Canvas c, float top, int picture, String name) {
        if (top >= h || top + h <= 0) return;
        c.save();
        c.clipRect(0f, Math.max(0f, top), w, Math.min(h, top + h));
        photo(c, 0f, top, w, h, picture, 0f);
        paint.setColor(0xFF000000);
        paint.setShader(new LinearGradient(0, top + h * 0.45f, 0, top + h, 0x00000000, 0x8C000000, Shader.TileMode.CLAMP));
        c.drawRect(0, top + h * 0.45f, w, top + h, paint);
        paint.setShader(null);
        say(c, "Reels", 14f, top + 28f, 18f, 0xFFFFFFFF, true);
        icon(c, "heart", w - 22f, top + h - 104f, 22f, 0xFFFFFFFF);
        icon(c, "comment", w - 22f, top + h - 70f, 22f, 0xFFFFFFFF);
        icon(c, "send", w - 22f, top + h - 36f, 22f, 0xFFFFFFFF);
        avatar(c, 26f, top + h - 46f, 11f, picture, false);
        say(c, name, 44f, top + h - 41f, 13f, 0xFFFFFFFF, true);
        words(c, 16f, top + h - 24f, w * 0.5f, 7f, 0xB3FFFFFF);
        c.restore();
    }

    // endregion

    // region Chat

    private static final long TAP_MS = 3400;

    private void chat(Canvas c) {
        boolean blocked = on(DisableReelsPatch.BLOCK_PLAYER);
        avatar(c, 26f, 24f, 13f, 0, false);
        say(c, "mira", 46f, 29f, 15f, ink, true);
        paint.setColor(line);
        c.drawRect(0, 46f, w, 47f, paint);
        String msg = "you have to see this";
        float mw = measure(msg, 13.5f, false) + 26f;
        box(c, 14f, 60f, 14f + mw, 92f, 16f, chip);
        say(c, msg, 27f, 81f, 13.5f, ink, false);

        long t = resting() ? 0 : beat(TAP_MS);
        float cardL = 14f, cardT = 100f, cardW = 76f, cardH = Math.min(118f, h - 108f);
        float open = blocked ? 0f : span(t, 900, 1400) * (1f - span(t, 2700, 3150));
        float shake = blocked && t > 900 && t < 1300 ? (float) Math.sin((t - 900) / 30.0) * 4f * (1f - (t - 900) / 400f) : 0f;
        float l = lerp(cardL, 0f, open) + shake, tp = lerp(cardT, 0f, open);
        float r = lerp(cardL + cardW, w, open) + shake, b = lerp(cardT + cardH, h, open);
        c.save();
        path.reset();
        rect.set(l, tp, r, b);
        float radius = lerp(12f, 0f, open);
        path.addRoundRect(rect, radius, radius, android.graphics.Path.Direction.CW);
        c.clipPath(path);
        photo(c, l, tp, r - l, b - tp, 1, 0f);
        icon(c, "reels", r - 14f, tp + 14f, 15f, 0xFFFFFFFF, 2.2f, 255);
        float veil = blocked ? (resting() ? (demo ? 0f : 1f) : span(t, 950, 1200) * (1f - span(t, 2900, 3200))) : 0f;
        if (veil > 0f) {
            paint.setColor(withAlpha(0xA6111114, veil));
            c.drawRect(rect, paint);
            icon(c, "lock", (l + r) / 2f, (tp + b) / 2f - 10f, 22f, 0xFFFFFFFF, 2.2f, Math.round(255 * veil));
            sayCentered(c, "Won't open", (l + r) / 2f, (tp + b) / 2f + 18f, 11.5f, withAlpha(0xFFFFFFFF, veil), true);
        }
        c.restore();
        float press = t < 600 ? 0f : t < 1000 ? 1f : 1f - span(t, 1000, 1200);
        finger(c, cardL + cardW / 2f, cardT + cardH / 2f, resting() ? 0f : press * (1f - open));
        if (open < 0.2f) {
            String note = blocked ? "Tapping a shared reel does nothing." : "Tapping a shared reel opens it.";
            float nl = cardL + cardW + 18f;
            text.setTextSize(12.5f);
            // Two short lines beside the reel.
            int split = note.indexOf(' ', note.length() / 2);
            say(c, note.substring(0, split), nl, cardT + cardH / 2f - 4f, 12.5f, withAlpha(sub, 1f - open * 5f), false);
            say(c, note.substring(split + 1), nl, cardT + cardH / 2f + 13f, 12.5f, withAlpha(sub, 1f - open * 5f), false);
        }
    }

    // endregion
}
