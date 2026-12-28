package app.schweizerle.extension.beeper;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;

import java.util.Random;

import static app.schweizerle.extension.beeper.RowGlass.alpha;
import static app.schweizerle.extension.beeper.RowGlass.blend;

/** What settings tiles and dropdowns are made of. The light always comes from the upper left. */
final class MenuMaterial {
    private static final Paint BRUSH = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private static final Shader.TileMode CLAMP = Shader.TileMode.CLAMP;
    /** Beeper centres the icon of a single-line tile this far from its start, in dp. */
    private static final float ICON = 28f, CHIP = 17f, CARD_INSET = 2f, CARD_CORNER = 18f;
    private static final int STARS = 26;

    private final Canvas c;
    private final float w, h, corner, amount;
    private final int base, accent, echo, stone;
    private final boolean dark;

    /** All measures in dp. */
    MenuMaterial(Canvas canvas, float width, float height, float radius, float tint, int background, int primary) {
        c = canvas;
        w = width;
        h = height;
        corner = radius;
        amount = tint;
        base = background;
        accent = primary;
        dark = SchemeColors.isDark(base);
        echo = blend(accent, dark ? 0xffb79cff : 0xff6a4fc4, .55f);
        stone = dark ? blend(base, Color.WHITE, .056f) : blend(base, Color.WHITE, .62f);
        BRUSH.setShader(null);
        BRUSH.setColor(Color.WHITE);
        BRUSH.setStyle(Paint.Style.FILL);
    }

    void original() {
        fill(stone, stone, 0);
    }

    // region Tiles

    /** A slab of glass lit by its own icon. */
    void glass() {
        fill(blend(stone, Color.WHITE, dark ? .022f : .4f), blend(stone, accent, (dark ? .05f : .07f) * amount), 0);
        pool(ICON, h / 2, 170, accent, (dark ? .30f : .22f) * amount);
        pool(w * .96f, h, 130, echo, (dark ? .13f : .10f) * amount);
        edges();
        chip(CHIP, (dark ? .26f : .20f) * amount);
    }

    /** Folds of satin: broad bands of light that run across the tile. */
    void silk() {
        int shine = blend(stone, accent, (dark ? .24f : .20f) * amount), cool = blend(stone, echo, (dark ? .15f : .12f) * amount);
        BRUSH.setShader(new LinearGradient(0, 0, w, h * 1.5f, new int[]{shine, blend(stone, accent, .05f * amount), cool, stone, blend(stone, shine, .7f)},
                new float[]{0, .30f, .52f, .74f, 1}, CLAMP));
        c.drawRoundRect(0, 0, w, h, corner, corner, BRUSH);
        edges();
        chip(CHIP, .15f * amount);
    }

    /** Separate cards with a bevel that catches the light. */
    void cards() {
        float r = Math.min(h * .38f, CARD_CORNER), in = CARD_INSET;
        BRUSH.setShader(new LinearGradient(0, 0, w * .8f, h, blend(stone, accent, (dark ? .22f : .17f) * amount), stone, CLAMP));
        c.drawRoundRect(in, in, w - in, h - in, r, r, BRUSH);
        rim(in + .5f, r, accent, echo);
        chip(11, .24f * amount);
    }

    private void fill(int top, int bottom, float inset) {
        BRUSH.setShader(new LinearGradient(0, 0, 0, h, top, bottom, CLAMP));
        c.drawRoundRect(inset, inset, w - inset, h - inset, corner, corner, BRUSH);
    }

    private void pool(float x, float y, float radius, int color, float level) {
        x = mirrored() ? w - x : x;
        BRUSH.setShader(new RadialGradient(x, y, radius, new int[]{alpha(color, level), alpha(color, level * .36f), alpha(color, 0)},
                new float[]{0, .42f, 1}, CLAMP));
        c.drawRoundRect(0, 0, w, h, corner, corner, BRUSH);
    }

    /** Light on the upper edge that fades towards the end, and a trace of shadow below. */
    private void edges() {
        BRUSH.setShader(new LinearGradient(0, 0, w, 0, new int[]{alpha(Color.WHITE, 0), alpha(Color.WHITE, dark ? .20f : .95f), alpha(Color.WHITE, 0)},
                new float[]{0, .22f, .9f}, CLAMP));
        c.drawRect(0, 0, w, .8f, BRUSH);
        BRUSH.setShader(new LinearGradient(0, 0, w, 0, alpha(Color.BLACK, dark ? .30f : .07f), alpha(Color.BLACK, 0), CLAMP));
        c.drawRect(0, h - .8f, w, h, BRUSH);
    }

    /** The seat of the icon. Two-line tiles place theirs elsewhere and go without. */
    private void chip(float radius, float level) {
        if (h < 46 || h > 64 || w <= 210) return;
        float x = mirrored() ? w - ICON : ICON, y = h / 2;
        BRUSH.setShader(new LinearGradient(0, y - CHIP, 0, y + CHIP, alpha(accent, level * 1.3f), alpha(accent, level * .55f), CLAMP));
        c.drawRoundRect(x - CHIP, y - CHIP, x + CHIP, y + CHIP, radius, radius, BRUSH);
        BRUSH.setShader(new LinearGradient(0, y - CHIP, 0, y + CHIP, alpha(dark ? Color.WHITE : accent, dark ? .30f : .34f), alpha(accent, .05f), CLAMP));
        BRUSH.setStyle(Paint.Style.STROKE);
        BRUSH.setStrokeWidth(.8f);
        c.drawRoundRect(x - CHIP, y - CHIP, x + CHIP, y + CHIP, radius, radius, BRUSH);
        BRUSH.setStyle(Paint.Style.FILL);
    }

    private static boolean mirrored() {
        return Resources.getSystem().getConfiguration().getLayoutDirection() == 1;
    }

    // endregion
    // region Dropdowns. Opaque up to the native clip, even above a very bright chat.

    void opal() {
        int teal = dark ? 0xff6ce2dc : 0xff006982;
        fill(blend(stone, Color.WHITE, dark ? .03f : .3f), blend(stone, teal, .07f * amount), 0);
        pool(w * .08f, 0, Math.max(w, h) * .95f, accent, (dark ? .34f : .26f) * amount);
        pool(w, h, w * .8f, teal, (dark ? .16f : .13f) * amount);
        rim(.6f, corner, accent, teal);
    }

    void astral() {
        int violet = dark ? 0xff8277fc : 0xff766bd4, gold = dark ? 0xffffdca0 : 0xff93571f, rose = dark ? 0xffe886c8 : 0xffc25c9c;
        fill(blend(stone, violet, .14f * amount), blend(base, violet, .07f * amount), 0);
        pool(w * .92f, h * .10f, Math.max(w, h) * .75f, violet, (dark ? .42f : .28f) * amount);
        pool(w * .70f, h * .95f, w * .65f, rose, (dark ? .20f : .14f) * amount);
        Random random = new Random(41);
        BRUSH.setShader(null);
        for (int i = 0; i < STARS; i++) {
            float x = 6 + (w - 12) * random.nextFloat(), y = 5 + (h - 10) * random.nextFloat();
            // Dense at the far end, almost none behind the words.
            float level = (.12f + .88f * Math.max(0, x / w - .45f) / .55f) * (.45f + .55f * random.nextFloat()) * amount;
            star(mirrored() ? w - x : x, y, .4f + .6f * random.nextFloat(), level, gold, i % 7 == 3);
        }
        rim(.6f, corner, violet, gold);
    }

    private void star(float x, float y, float size, float level, int color, boolean bright) {
        BRUSH.setColor(alpha(color, level * .16f));
        c.drawCircle(x, y, size * 3.2f, BRUSH);
        BRUSH.setColor(alpha(blend(color, Color.WHITE, dark ? .45f : 0), level));
        c.drawCircle(x, y, size, BRUSH);
        if (!bright) return;
        c.drawOval(x - .35f, y - 4.2f, x + .35f, y + 4.2f, BRUSH);
        c.drawOval(x - 4.2f, y - .35f, x + 4.2f, y + .35f, BRUSH);
    }

    /** A bevel: bright where the light enters, a glimmer of the second colour where it leaves. */
    private void rim(float inset, float radius, int from, int to) {
        int light = blend(from, Color.WHITE, dark ? .45f : .1f);
        BRUSH.setShader(new LinearGradient(0, 0, w * .9f, h, new int[]{alpha(light, (.30f + .55f * amount) * (dark ? .8f : .6f)),
                alpha(from, .10f), alpha(from, .06f), alpha(to, .10f + .45f * amount)}, new float[]{0, .36f, .68f, 1}, CLAMP));
        BRUSH.setStyle(Paint.Style.STROKE);
        BRUSH.setStrokeWidth(1.1f);
        c.drawRoundRect(inset, inset, w - inset, h - inset, Math.max(0, radius - inset), Math.max(0, radius - inset), BRUSH);
        BRUSH.setStyle(Paint.Style.FILL);
    }

    // endregion
}
