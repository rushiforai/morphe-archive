package app.southstar21.extension.instagram.mascot;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/**
 * Draws the five characters with Canvas paths: no bitmaps, sharp at any size, nothing
 * allocated per frame. CONTRACT (owned by the art work): keep these signatures.
 * <p>
 * The shapes come straight from the design sheets, which draw each character in a 100 unit
 * box with its feet near y 90. Everything here stays in those units: the paths are built once
 * per character (the first time it's drawn) and the canvas scales them, so a new size costs
 * nothing. A body {@code size} px wide is {@link #UNITS} design units (Mochi's width), so the
 * characters keep their sizes relative to each other: Bitsy is a bit wider, Bean and Boo a bit
 * narrower.
 * <p>
 * Colors: a hue choice or the secret form changes only the body colors (never the eyes, the
 * blush or what it wears). They're worked out once when the look changes, not per frame.
 * Pale bodies (Mochi, Boo, Loaf's fur) have almost no hue to turn, so they get a light tint
 * instead, starting from a warm cream: Rose comes out pink, Mint green and so on.
 * <p>
 * Only for the main thread: the paints and the scratch rect are shared.
 */
public final class MascotArt {
    private MascotArt() {
    }

    /** Design units across a body {@code size} px wide. */
    static final float UNITS = 72f;

    private static final float TAU = (float) (Math.PI * 2);

    private static final int HEART_RED = 0xFFFF3B5C;
    private static final int HEART_EYES = 0xFFFF4D6D;
    private static final int TONGUE = 0xFFFF7A8A;
    private static final int ZZZ = 0xFF6B7AA8;
    private static final int GOLD = 0xFFFFC83D;
    private static final int KNIT = 0x21000000;

    private static final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF rect = new RectF();
    private static final float[] hsv = new float[3];

    /** The sheets' heart shape around 0, 0 at size 1 (about 2 units across). */
    private static final Path HEART = new Path();
    /** A four-pointed sparkle of radius 1. */
    private static final Path SPARKLE = new Path();
    /** A "z" in a 1 by 1 box, top left at 0, 0. */
    private static final Path ZED = new Path();

    private static final Look[] LOOKS = new Look[Mascot.Character.values().length];

    static {
        fill.setStyle(Paint.Style.FILL);
        line.setStyle(Paint.Style.STROKE);
        heart(HEART, 0, 0, 1);
        SPARKLE.moveTo(0, -1);
        SPARKLE.cubicTo(0.07f, -0.38f, 0.38f, -0.07f, 1, 0);
        SPARKLE.cubicTo(0.38f, 0.07f, 0.07f, 0.38f, 0, 1);
        SPARKLE.cubicTo(-0.07f, 0.38f, -0.38f, 0.07f, -1, 0);
        SPARKLE.cubicTo(-0.38f, -0.07f, -0.07f, -0.38f, 0, -1);
        SPARKLE.close();
        ZED.moveTo(0, 0);
        ZED.lineTo(1, 0);
        ZED.lineTo(0, 1);
        ZED.lineTo(1, 1);
    }

    /**
     * Draws {@code pose} with its feet centered on ({@code cx}, {@code baseY}), the body
     * {@code size} px wide. Hats, hearts and z's may reach up to about one {@code size}
     * above the head and half a {@code size} to each side.
     */
    public static void draw(Canvas canvas, Pose pose, float cx, float baseY, float size) {
        if (canvas == null || pose == null || size <= 0 || pose.alpha <= 0.004f) return;
        Look look = look(pose.character);
        look.colors(pose.hue, pose.secret);
        float k = size / UNITS;
        int restore = canvas.save();
        int alpha = Math.round(255 * Math.min(1f, pose.alpha));
        // One layer for the whole mascot, so parts that overlap don't show through each other
        // while it's dimmed or fading. Only while it isn't fully opaque.
        if (alpha < 255) {
            canvas.saveLayerAlpha(cx - size * 1.2f, baseY - size * 2.6f, cx + size * 1.2f, baseY + size * 0.4f, alpha);
        }

        // Running: legs, paws, arms or a wobble, from the phase and how fast it goes.
        float run = clamp01(pose.running);
        float wave = (float) Math.sin(pose.runPhase * TAU);
        float stride = Math.abs(wave);
        float sx = pose.scaleX, sy = pose.scaleY, bob = 0, skew = 0;
        if (run > 0.001f) {
            switch (look.character) {
                case MOCHI:
                    bob = -stride * 0.07f * size * run;
                    sx *= 1 + 0.05f * run * (1 - stride);
                    sy *= 1 - 0.06f * run * (1 - stride);
                    break;
                case BEAN:
                    bob = -stride * 0.045f * size * run;
                    break;
                case BOO:
                    bob = -wave * 0.04f * size * run;
                    skew = wave * 0.06f * run;
                    break;
                case LOAF:
                    bob = -stride * 0.02f * size * run;
                    break;
                default:
                    // Bitsy only moves its legs, in whole pixels.
                    break;
            }
        }
        int side = pose.facing < 0 ? -1 : 1;

        // The body, its face and what it wears: lifted, tilted, mirrored and squashed around the feet.
        canvas.save();
        canvas.translate(cx, baseY + pose.lift + bob);
        if (pose.rotation != 0) canvas.rotate(pose.rotation);
        canvas.scale(pose.facing * sx, sy);
        if (skew != 0) canvas.skew(skew, 0);
        canvas.scale(k, k);
        canvas.translate(-50, -look.feet);
        drawBody(canvas, look, run, pose.runPhase, wave);
        drawFace(canvas, look, pose, side);
        drawFront(canvas, look, run, wave);
        Mascot.Wear wear = pose.wear == null ? Mascot.Wear.NOTHING : pose.wear;
        // The secret crown takes the place of any other hat.
        if (pose.secret && (wear == Mascot.Wear.CROWN || wear == Mascot.Wear.BEANIE || wear == Mascot.Wear.PARTY_HAT)) {
            wear = Mascot.Wear.NOTHING;
        }
        drawWear(canvas, look, wear);
        if (pose.secret) {
            drawWear(canvas, look, Mascot.Wear.CROWN);
            drawSparkles(canvas, look);
        }
        if (pose.holding >= 0) drawHeld(canvas, look, pose.holding);
        canvas.restore();

        // Things around it float straight up, whichever way it leans or faces.
        boolean hearts = pose.hearts[0] >= 0 || pose.hearts[1] >= 0 || pose.hearts[2] >= 0;
        if (pose.zzz >= 0 || hearts) {
            canvas.save();
            canvas.translate(cx, baseY + pose.lift);
            canvas.scale(k, k);
            canvas.translate(-50, -look.feet);
            if (pose.zzz >= 0) drawZzz(canvas, look, pose.zzz, side);
            if (hearts) {
                for (int i = 0; i < 3; i++) if (pose.hearts[i] >= 0) drawRisingHeart(canvas, look, i, pose.hearts[i]);
            }
            canvas.restore();
        }
        canvas.restoreToCount(restore);
    }

    /** The main body color {@code character} is drawn in for color choice {@code hue} (an index into {@link Mascot#HUES}). */
    public static int bodyColor(Mascot.Character character, int hue) {
        float degrees = hue > 0 && hue < Mascot.HUE_DEGREES.length ? Mascot.HUE_DEGREES[hue] : 0;
        return shift(look(character).base[0], degrees, false);
    }

    /** How tall the character's body is for a body {@code size} px wide (without hats). */
    public static float bodyHeight(Mascot.Character character, float size) {
        Look look = look(character);
        return (look.feet - look.bodyTop) / UNITS * size;
    }

    // region Parts

    private static void drawBody(Canvas c, Look l, float run, float phase, float wave) {
        int[] col = l.colors;
        switch (l.character) {
            case BITSY: {
                fill(c, l.body, col[0]);
                fill(c, l.light, col[1]);
                fill(c, l.shade, col[2]);
                // Two-frame walk: one pair of legs down, the other tucked, in crisp steps.
                int frame = run < 0.05f ? -1 : ((int) Math.floor(phase * 2)) & 1;
                if (frame != 1) fill(c, l.legsA, col[0]);
                if (frame != 0) {
                    fill(c, l.legsB, col[0]);
                    fill(c, l.legsBShade, col[2]);
                }
                break;
            }
            case BEAN: {
                float swing = wave * 28 * run;
                c.save();
                if (swing != 0) c.rotate(swing, 22, 60);
                stroke(c, l.armLeft, col[1], 6, Paint.Cap.ROUND);
                c.restore();
                c.save();
                if (swing != 0) c.rotate(swing, 78, 60);
                stroke(c, l.armRight, col[1], 6, Paint.Cap.ROUND);
                c.restore();
                fill(c, l.body, col[0]);
                stroke(c, l.body, col[1], 2.5f, Paint.Cap.BUTT);
                fill(c, l.knit, KNIT);
                break;
            }
            case LOAF:
                fill(c, l.body, col[0]);
                stroke(c, l.body, col[1], 2.5f, Paint.Cap.BUTT);
                fill(c, l.ears, col[2]);
                stroke(c, l.stripes, col[3], 2.5f, Paint.Cap.ROUND);
                break;
            default:
                // Mochi and Boo: a soft body and a highlight.
                fill(c, l.body, col[0]);
                stroke(c, l.body, col[1], 2.5f, Paint.Cap.BUTT);
                fill(c, l.shine, col[2]);
                break;
        }
    }

    /** What sits in front of the face: Loaf's whiskers, and its paws while it shuffles. */
    private static void drawFront(Canvas c, Look l, float run, float wave) {
        if (l.character != Mascot.Character.LOAF) return;
        stroke(c, l.whiskers, l.colors[4], 1.5f, Paint.Cap.ROUND);
        if (run <= 0.02f) return;
        int a = Math.round(255 * Math.min(1f, run * 4));
        float left = Math.max(0, wave) * 3.5f, right = Math.max(0, -wave) * 3.5f;
        paw(c, l, 39, 88.5f - left, a);
        paw(c, l, 61, 88.5f - right, a);
    }

    private static void paw(Canvas c, Look l, float x, float y, int alpha) {
        rect.set(x - 6.5f, y - 3.6f, x + 6.5f, y + 3.6f);
        fill.setColor(l.colors[0]);
        fill.setAlpha(alpha);
        c.drawOval(rect, fill);
        line.setColor(l.colors[1]);
        line.setAlpha(alpha);
        line.setStrokeWidth(1.8f);
        c.drawOval(rect, line);
    }

    private static void drawFace(Canvas c, Look l, Pose p, int side) {
        Mascot.Expression e = p.expression == null ? Mascot.Expression.IDLE : p.expression;
        // Eyes follow the look in screen terms, so undo the mirror for them.
        float ox = clamp(p.lookX, -1, 1) * 3 * side, oy = clamp(p.lookY, -1, 1) * 3;
        if (l.pixel) {
            ox = Math.round(ox);
            oy = Math.round(oy);
        }
        Paint.Cap cap = l.pixel ? Paint.Cap.SQUARE : Paint.Cap.ROUND;
        switch (e) {
            case SURPRISED:
                openEye(c, l, l.fx - l.eyeS, ox, oy, true, p.blink);
                openEye(c, l, l.fx + l.eyeS, ox, oy, true, p.blink);
                break;
            case HAPPY:
                stroke(c, l.arcsUp, l.ink, 2.6f, cap);
                break;
            case ASLEEP:
            case YAWN:
                stroke(c, l.arcsDown, l.ink, 2.6f, cap);
                break;
            case LOVE:
                fill(c, l.heartEyes, HEART_EYES);
                break;
            case WINK:
                stroke(c, l.arcUpLeft, l.ink, 2.6f, cap);
                openEye(c, l, l.fx + l.eyeS, ox, oy, false, p.blink);
                break;
            default:
                // Idle, and pondering (its eyes are up because Body looks up while it ponders).
                openEye(c, l, l.fx - l.eyeS, ox, oy, false, p.blink);
                openEye(c, l, l.fx + l.eyeS, ox, oy, false, p.blink);
                break;
        }

        if (l.blush != 0) {
            float by = l.fy + l.eyeRy + 2;
            oval(c, l.fx - l.eyeS - 3, by, 4.2f, 2.4f, l.blush);
            oval(c, l.fx + l.eyeS + 3, by, 4.2f, 2.4f, l.blush);
        }

        float my = l.mouthY;
        switch (e) {
            case HAPPY:
                fill(c, l.happyMouth, l.ink);
                oval(c, l.fx, my + 3, 2.4f, 1.4f, TONGUE);
                break;
            case ASLEEP:
                oval(c, l.fx, my + 1, 1.8f, 1.4f, l.ink);
                break;
            case SURPRISED:
                oval(c, l.fx, my + 1.5f, 2.6f, 3.4f, l.ink);
                break;
            case YAWN:
                oval(c, l.fx, my + 2.5f, 3.6f, 5, l.ink);
                oval(c, l.fx, my + 5.2f, 2.2f, 1.3f, TONGUE);
                break;
            case PONDER:
                stroke(c, l.ponderMouth, l.ink, 2, cap);
                break;
            default:
                // Idle, wink and love: the small smile.
                stroke(c, l.smile, l.ink, 2, cap);
                break;
        }
    }

    /** An open eye with its shine, squeezed shut by {@code blink}. */
    private static void openEye(Canvas c, Look l, float x, float ox, float oy, boolean big, float blink) {
        float open = 1 - 0.88f * clamp01(blink);
        x += ox;
        float cy = l.fy + oy;
        fill.setColor(l.ink);
        if (l.pixel) {
            float w = big ? 8 : 6;
            float h = Math.max(2, (w + 2) * open);
            c.drawRect(x - w / 2, cy - h / 2, x + w / 2, cy + h / 2, fill);
            if (open > 0.5f) {
                fill.setColor(Color.WHITE);
                c.drawRect(x, cy - h / 2, x + 2.5f, cy - h / 2 + 2.5f, fill);
            }
            return;
        }
        float rx = big ? l.eyeRx * 1.2f : l.eyeRx;
        float ry = big ? l.eyeRx * 1.2f : l.eyeRy;
        rect.set(x - rx, cy - ry * open, x + rx, cy + ry * open);
        c.drawOval(rect, fill);
        if (open > 0.5f) {
            fill.setColor(Color.WHITE);
            c.drawCircle(x + rx * 0.35f, cy - ry * 0.42f * open, rx * 0.4f, fill);
        }
    }

    private static void drawWear(Canvas c, Look l, Mascot.Wear wear) {
        float t = l.top;
        switch (wear) {
            case CROWN:
                fill(c, l.crown, GOLD);
                stroke(c, l.crown, 0xFFDDA000, 1.5f, Paint.Cap.ROUND);
                break;
            case BEANIE:
                fill(c, l.beanie, 0xFFE8554E);
                rect.set(28, t + 2, 72, t + 10);
                fill.setColor(0xFFC63F39);
                c.drawRoundRect(rect, 4, 4, fill);
                fill.setColor(Color.WHITE);
                c.drawCircle(50, t - 15, 5, fill);
                line.setColor(0xFFEEEEEE);
                line.setStrokeWidth(1);
                c.drawCircle(50, t - 15, 5, line);
                break;
            case HEADPHONES:
                stroke(c, l.headband, 0xFF2E2E33, 4, Paint.Cap.BUTT);
                fill.setColor(0xFFFF6B8B);
                rect.set(50 - l.hw - 6, l.fy - 9, 50 - l.hw + 5, l.fy + 9);
                c.drawRoundRect(rect, 5, 5, fill);
                rect.set(50 + l.hw - 5, l.fy - 9, 50 + l.hw + 6, l.fy + 9);
                c.drawRoundRect(rect, 5, 5, fill);
                break;
            case BOW:
                fill(c, l.bow, 0xFFFF6FA0);
                stroke(c, l.bow, 0xFFE2487F, 1.2f, Paint.Cap.ROUND);
                fill.setColor(0xFFE2487F);
                c.drawCircle(68, t + 7, 3.2f, fill);
                break;
            case GLASSES: {
                float r = l.eyeRy + 3;
                fill.setColor(0x2EFFFFFF);
                c.drawCircle(l.fx - l.eyeS, l.fy, r, fill);
                c.drawCircle(l.fx + l.eyeS, l.fy, r, fill);
                line.setColor(0xFF2A2A2A);
                line.setStrokeWidth(2);
                c.drawCircle(l.fx - l.eyeS, l.fy, r, line);
                c.drawCircle(l.fx + l.eyeS, l.fy, r, line);
                stroke(c, l.bridge, 0xFF2A2A2A, 2, Paint.Cap.BUTT);
                break;
            }
            case PARTY_HAT:
                fill(c, l.party, 0xFF6C8CFF);
                stroke(c, l.party, 0xFF4E6FE6, 1.2f, Paint.Cap.ROUND);
                stroke(c, l.partyStripes, Color.WHITE, 2, Paint.Cap.BUTT);
                fill.setColor(0xFFFFD25E);
                c.drawCircle(50, t - 21, 3.5f, fill);
                break;
            default:
                break;
        }
    }

    /** The secret form's sparkles around it. */
    private static void drawSparkles(Canvas c, Look l) {
        sparkle(c, 50 - l.hw - 2, l.top + 8, 5);
        sparkle(c, 50 + l.hw + 4, l.top - 2, 6.5f);
        sparkle(c, 50 + l.hw + 2, l.top + 34, 4);
    }

    private static void sparkle(Canvas c, float x, float y, float r) {
        c.save();
        c.translate(x, y);
        c.scale(r, r);
        fill.setColor(GOLD);
        c.drawPath(SPARKLE, fill);
        c.restore();
    }

    /** A caught heart held low in front, popping in a little past its size. */
    private static void drawHeld(Canvas c, Look l, float shown) {
        float s = 6 * backOut(clamp01(shown));
        if (s <= 0.05f) return;
        c.save();
        // Low enough to keep the mouth in view.
        c.translate(50, l.feet - 6);
        c.scale(s, s);
        fill.setColor(HEART_RED);
        fill.setAlpha(Math.round(255 * Math.min(1f, shown * 2)));
        c.drawPath(HEART, fill);
        c.restore();
    }

    private static final float[] HEART_DX = {-12, 10, -1};

    /** One of the hearts that float up from its head when it's petted a lot. */
    private static void drawRisingHeart(Canvas c, Look l, int i, float progress) {
        float p = clamp01(progress);
        float rise = 1 - (1 - p) * (1 - p);
        float x = 50 + HEART_DX[i] + (float) Math.sin(p * TAU) * 4;
        float y = l.bodyTop - 4 - 46 * rise;
        float s = 6.5f * Math.min(1f, 0.5f + p * 4);
        int a = Math.round(255 * (p > 0.6f ? (1 - p) / 0.4f : 1));
        c.save();
        c.translate(x, y);
        c.scale(s, s);
        fill.setColor(HEART_RED);
        fill.setAlpha(a);
        c.drawPath(HEART, fill);
        c.restore();
    }

    /** Three z's drifting up and away from the head on its facing side, one after the other. */
    private static void drawZzz(Canvas c, Look l, float phase, int side) {
        float x0 = 50 + side * l.hw * 0.55f, y0 = l.bodyTop + 2;
        line.setStrokeCap(Paint.Cap.ROUND);
        line.setStrokeJoin(Paint.Join.ROUND);
        for (int i = 0; i < 3; i++) {
            float p = phase + i * 0.31f;
            p -= (float) Math.floor(p);
            float a = p < 0.3f ? p / 0.3f : 1 - (p - 0.3f) / 0.7f;
            if (a <= 0.01f) continue;
            float s = (9 + i * 2) * (0.7f + 0.4f * p);
            float x = x0 + side * (4 + 20 * p) - s / 2, y = y0 - 8 - 40 * p - s;
            c.save();
            c.translate(x, y);
            c.scale(s, s);
            line.setColor(ZZZ);
            line.setAlpha(Math.round(255 * a));
            line.setStrokeWidth(0.2f);
            c.drawPath(ZED, line);
            c.restore();
        }
    }

    // endregion

    // region Drawing helpers

    private static void fill(Canvas c, Path path, int color) {
        fill.setColor(color);
        c.drawPath(path, fill);
    }

    private static void stroke(Canvas c, Path path, int color, float width, Paint.Cap cap) {
        line.setColor(color);
        line.setStrokeWidth(width);
        line.setStrokeCap(cap);
        line.setStrokeJoin(Paint.Join.ROUND);
        c.drawPath(path, line);
    }

    private static void oval(Canvas c, float x, float y, float rx, float ry, int color) {
        rect.set(x - rx, y - ry, x + rx, y + ry);
        fill.setColor(color);
        c.drawOval(rect, fill);
    }

    private static float clamp01(float v) {
        return v < 0 ? 0 : Math.min(v, 1);
    }

    private static float clamp(float v, float min, float max) {
        return v < min ? min : Math.min(v, max);
    }

    /** Eases out past 1 and back, for things that pop in. */
    private static float backOut(float t) {
        float u = t - 1;
        return 1 + u * u * (2.7f * u + 1.7f);
    }

    // endregion

    // region Characters

    private static Look look(Mascot.Character character) {
        if (character == null) character = Mascot.Character.MOCHI;
        Look look = LOOKS[character.ordinal()];
        if (look == null) LOOKS[character.ordinal()] = look = build(character);
        return look;
    }

    private static Look build(Mascot.Character character) {
        Look l;
        switch (character) {
            case BITSY: {
                l = new Look(character, 50, 56, 13, 4, 4.5f, 0xFF1F1640, 0xB3FF82AA, 16, 40, 91.4f, 10,
                        new int[]{0xFF8C7CF0, 0xFFB5AAFF, 0xFF7565DA});
                l.pixel = true;
                // A body of squares: rows 0 to 7 here, the legs (row 8) apart so they can step.
                String[] rows = {"..X....X..", "..XX..XX..", ".XXXXXXXX.", "XXXXXXXXXX", "XXXXXXXXXX",
                        "XXXXXXXXXX", "XXXXXXXXXX", ".XXXXXXXX."};
                l.body = new Path();
                l.light = new Path();
                l.shade = new Path();
                for (int r = 0; r < rows.length; r++) {
                    for (int col = 0; col < 10; col++) {
                        if (rows[r].charAt(col) != 'X') continue;
                        Path into = r >= 2 && r <= 3 && col >= 1 && col <= 3 ? l.light
                                : r >= 6 && col >= 7 ? l.shade : l.body;
                        pixel(into, r, col);
                    }
                }
                // Row 8 is ".X.X..X.X.": legs 1 and 6 step together, then 3 and 8 (8 is in the shade).
                l.legsA = new Path();
                pixel(l.legsA, 8, 1);
                pixel(l.legsA, 8, 6);
                l.legsB = new Path();
                pixel(l.legsB, 8, 3);
                l.legsBShade = new Path();
                pixel(l.legsBShade, 8, 8);
                break;
            }
            case BEAN:
                l = new Look(character, 50, 50, 10, 4, 5.2f, 0xFF213A24, 0xB3FF9696, 17, 29, 90.5f, 15,
                        new int[]{0xFF86C28B, 0xFF5E9C64});
                l.armLeft = SvgPath.parse("M22 60 Q10 62 13 72");
                l.armRight = SvgPath.parse("M78 60 Q90 62 87 72");
                l.body = SvgPath.parse("M30 20 C46 10 72 16 76 40 C80 62 78 88 52 90 C28 92 20 74 22 54 C23 40 20 26 30 20Z");
                l.knit = knit(l.body);
                break;
            case BOO:
                l = new Look(character, 50, 50, 10, 4.2f, 6, 0xFF2D2550, 0xBFFFAACD, 17, 30, 92, 16,
                        new int[]{0xFFFFFFFF, 0xFFD3CDF0, 0xFFEEEAFF});
                l.body = SvgPath.parse("M20 88 L20 46 A30 30 0 0 1 80 46 L80 88 Q72 80 65 88 Q57 96 50 88 "
                        + "Q43 80 35 88 Q28 96 20 88Z");
                l.shine = oval(34, 33, 4.5f, 8, 30);
                break;
            case LOAF:
                l = new Look(character, 50, 58, 12, 4, 5.2f, 0xFF3B2B1E, 0x99FF9682, 33, 36, 90, 20,
                        new int[]{0xFFF3E3CB, 0xFFD5BE9C, 0xFFF2B9A8, 0xFFD8B88E, 0xFFC9AE88});
                l.body = SvgPath.parse("M18 46 L22 20 L38 34 L62 34 L78 20 L82 46 Q88 56 86 72 Q84 90 50 90 "
                        + "Q16 90 14 72 Q12 56 18 46Z");
                l.ears = SvgPath.parse("M25 28 L34 36 L26 40Z M75 28 L66 36 L74 40Z");
                l.stripes = SvgPath.parse("M44 37 L46 45 M50 36 L50 45 M56 37 L54 45");
                l.whiskers = SvgPath.parse("M26 66 L12 63 M26 70 L12 72 M74 66 L88 63 M74 70 L88 72");
                break;
            default:
                l = new Look(character, 50, 64, 11, 4.2f, 5.4f, 0xFF3A2A2A, 0xB3FFA0AA, 33, 34, 90, 32,
                        new int[]{0xFFFFF8F1, 0xFFE6D2C0, 0xFFFFFFFF});
                l.body = SvgPath.parse("M14 70 C14 44 30 32 50 32 C70 32 86 44 86 70 C86 84 72 90 50 90 "
                        + "C28 90 14 84 14 70Z");
                l.shine = oval(34, 45, 8, 3.5f, -20);
                break;
        }
        return l;
    }

    private static void pixel(Path path, int row, int col) {
        float x = 5 + col * 9, y = 10 + row * 9;
        path.addRect(x, y, x + 9.4f, y + 9.4f, Path.Direction.CW);
    }

    /** An ellipse turned by {@code degrees} around its center, as the sheets' highlights are. */
    private static Path oval(float cx, float cy, float rx, float ry, float degrees) {
        Path path = new Path();
        path.addOval(new RectF(cx - rx, cy - ry, cx + rx, cy + ry), Path.Direction.CW);
        Matrix m = new Matrix();
        m.setRotate(degrees, cx, cy);
        path.transform(m);
        return path;
    }

    /** Bean's knitted rows: the sheets' 8 by 6 wave pattern, cut to the body once. */
    private static Path knit(Path body) {
        Path waves = new Path();
        for (int y = 6; y <= 90; y += 6) {
            for (int x = 16; x <= 80; x += 8) {
                waves.moveTo(x, y + 3);
                waves.quadTo(x + 2, y, x + 4, y + 3);
                waves.quadTo(x + 6, y + 6, x + 8, y + 3);
            }
        }
        Paint p = new Paint();
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.3f);
        Path out = new Path();
        p.getFillPath(waves, out);
        out.op(body, Path.Op.INTERSECT);
        return out;
    }

    /** The sheets' heart: around ({@code x}, {@code y}), {@code s} sets its size. */
    private static void heart(Path p, float x, float y, float s) {
        p.moveTo(x, y + s * 0.9f);
        p.cubicTo(x - s * 1.6f, y - s * 0.1f, x - s * 0.9f, y - s * 1.3f, x, y - s * 0.55f);
        p.cubicTo(x + s * 0.9f, y - s * 1.3f, x + s * 1.6f, y - s * 0.1f, x, y + s * 0.9f);
        p.close();
    }

    /** One character: its shapes in design units, its face placement and its colors. */
    private static final class Look {
        final Mascot.Character character;
        /** Face center, eye spacing and eye radii (the sheets' face and eye). */
        final float fx, fy, eyeS, eyeRx, eyeRy;
        final int ink, blush;
        /** Where hats sit (the sheets' top), headphone half width, the feet line and the top of the body. */
        final float top, hw, feet, bodyTop;
        final float mouthY;
        boolean pixel;

        /** Body colors as designed, and as shown (hue and secret form applied). */
        final int[] base, colors;
        private int shownHue;
        private boolean shownSecret;

        Path body, shine, light, shade, legsA, legsB, legsBShade, armLeft, armRight, knit, ears, stripes, whiskers;
        final Path arcsUp = new Path(), arcsDown = new Path(), arcUpLeft = new Path(), heartEyes = new Path();
        final Path smile = new Path(), happyMouth = new Path(), ponderMouth = new Path();
        final Path crown = new Path(), beanie = new Path(), headband = new Path(), bow = new Path();
        final Path bridge = new Path(), party = new Path(), partyStripes = new Path();

        Look(Mascot.Character character, float fx, float fy, float eyeS, float eyeRx, float eyeRy, int ink,
             int blush, float top, float hw, float feet, float bodyTop, int[] base) {
            this.character = character;
            this.fx = fx;
            this.fy = fy;
            this.eyeS = eyeS;
            this.eyeRx = eyeRx;
            this.eyeRy = eyeRy;
            this.ink = ink;
            this.blush = blush;
            this.top = top;
            this.hw = hw;
            this.feet = feet;
            this.bodyTop = bodyTop;
            this.base = base;
            this.colors = base.clone();
            this.mouthY = fy + eyeRy + 3;
            buildFace();
            buildWear();
        }

        private void buildFace() {
            float left = fx - eyeS, right = fx + eyeS, w = eyeRx + 0.5f;
            for (float x : new float[]{left, right}) {
                arcsUp.moveTo(x - w, fy + 1.5f);
                arcsUp.quadTo(x, fy - 5, x + w, fy + 1.5f);
                arcsDown.moveTo(x - w, fy - 0.5f);
                arcsDown.quadTo(x, fy + 4, x + w, fy - 0.5f);
                heart(heartEyes, x, fy, eyeRx * 1.05f);
            }
            arcUpLeft.moveTo(left - w, fy + 1.5f);
            arcUpLeft.quadTo(left, fy - 5, left + w, fy + 1.5f);
            float my = mouthY;
            smile.moveTo(fx - 3.5f, my);
            smile.quadTo(fx, my + 3.5f, fx + 3.5f, my);
            happyMouth.moveTo(fx - 5, my - 1);
            happyMouth.quadTo(fx, my + 7, fx + 5, my - 1);
            happyMouth.close();
            ponderMouth.moveTo(fx - 3, my + 1.4f);
            ponderMouth.lineTo(fx + 3, my + 0.2f);
        }

        private void buildWear() {
            float t = top;
            crown.moveTo(38, t + 3);
            crown.lineTo(37, t - 9);
            crown.lineTo(44, t - 3);
            crown.lineTo(50, t - 12);
            crown.lineTo(56, t - 3);
            crown.lineTo(63, t - 9);
            crown.lineTo(62, t + 3);
            crown.close();
            beanie.moveTo(30, t + 8);
            beanie.quadTo(30, t - 13, 50, t - 13);
            beanie.quadTo(70, t - 13, 70, t + 8);
            beanie.close();
            headband.moveTo(50 - hw, fy);
            headband.quadTo(50 - hw, t - 9, 50, t - 9);
            headband.quadTo(50 + hw, t - 9, 50 + hw, fy);
            float bx = 68, by = t + 7;
            bow.moveTo(bx, by);
            bow.lineTo(bx - 10, by - 7);
            bow.lineTo(bx - 10, by + 7);
            bow.close();
            bow.moveTo(bx, by);
            bow.lineTo(bx + 10, by - 7);
            bow.lineTo(bx + 10, by + 7);
            bow.close();
            float r = eyeRy + 3;
            bridge.moveTo(fx - eyeS + r, fy);
            bridge.quadTo(fx, fy - 3, fx + eyeS - r, fy);
            party.moveTo(41, t + 4);
            party.lineTo(50, t - 20);
            party.lineTo(59, t + 4);
            party.close();
            partyStripes.moveTo(44, t - 4);
            partyStripes.lineTo(56, t - 4);
            partyStripes.moveTo(46, t - 11);
            partyStripes.lineTo(54, t - 11);
        }

        /** Works the body colors out again, only when the hue or the secret form changed. */
        void colors(int hue, boolean secret) {
            if (hue == shownHue && secret == shownSecret) return;
            shownHue = hue;
            shownSecret = secret;
            float degrees = hue > 0 && hue < Mascot.HUE_DEGREES.length ? Mascot.HUE_DEGREES[hue] : 0;
            for (int i = 0; i < base.length; i++) colors[i] = shift(base[i], degrees, secret);
        }
    }

    /**
     * Turns {@code color}'s hue by {@code degrees}. Pale colors get a light tint instead (see the
     * class doc); the secret form turns everything gold.
     */
    private static int shift(int color, float degrees, boolean secret) {
        if (degrees == 0 && !secret) return color;
        Color.colorToHSV(color, hsv);
        if (secret) {
            hsv[0] = 44;
            hsv[1] = Math.min(1f, hsv[1] * 0.6f + 0.3f);
        } else if (hsv[1] < 0.25f) {
            hsv[0] = wrap(30 + degrees);
            hsv[1] = Math.min(1f, hsv[1] + 0.12f);
        } else {
            hsv[0] = wrap(hsv[0] + degrees);
        }
        return Color.HSVToColor(Color.alpha(color), hsv);
    }

    private static float wrap(float degrees) {
        degrees %= 360;
        return degrees < 0 ? degrees + 360 : degrees;
    }

    // endregion

    // region SVG path data

    /** Reads the sheets' path data (M L H V C Q A Z, absolute or relative) into a {@link Path}. */
    private static final class SvgPath {
        private final String d;
        private int i;

        private SvgPath(String d) {
            this.d = d;
        }

        static Path parse(String d) {
            Path path = new Path();
            new SvgPath(d).run(path);
            return path;
        }

        private void skip() {
            while (i < d.length()) {
                char c = d.charAt(i);
                if (c == ' ' || c == ',' || c == '\n' || c == '\t') i++;
                else break;
            }
        }

        private float num() {
            skip();
            int start = i;
            if (i < d.length() && (d.charAt(i) == '-' || d.charAt(i) == '+')) i++;
            boolean dot = false;
            while (i < d.length()) {
                char c = d.charAt(i);
                if (c >= '0' && c <= '9') {
                    i++;
                } else if (c == '.' && !dot) {
                    dot = true;
                    i++;
                } else {
                    break;
                }
            }
            return Float.parseFloat(d.substring(start, i));
        }

        private boolean flag() {
            skip();
            return d.charAt(i++) == '1';
        }

        private void run(Path p) {
            float x = 0, y = 0, sx = 0, sy = 0;
            char cmd = 0;
            while (true) {
                skip();
                if (i >= d.length()) break;
                char c = d.charAt(i);
                if (Character.isLetter(c)) {
                    cmd = c;
                    i++;
                } else if (cmd == 'M') {
                    cmd = 'L';
                } else if (cmd == 'm') {
                    cmd = 'l';
                }
                boolean rel = Character.isLowerCase(cmd);
                float ox = rel ? x : 0, oy = rel ? y : 0;
                switch (Character.toUpperCase(cmd)) {
                    case 'M':
                        x = ox + num();
                        y = oy + num();
                        p.moveTo(x, y);
                        sx = x;
                        sy = y;
                        break;
                    case 'L':
                        x = ox + num();
                        y = oy + num();
                        p.lineTo(x, y);
                        break;
                    case 'H':
                        x = ox + num();
                        p.lineTo(x, y);
                        break;
                    case 'V':
                        y = oy + num();
                        p.lineTo(x, y);
                        break;
                    case 'C': {
                        float x1 = ox + num(), y1 = oy + num(), x2 = ox + num(), y2 = oy + num();
                        x = ox + num();
                        y = oy + num();
                        p.cubicTo(x1, y1, x2, y2, x, y);
                        break;
                    }
                    case 'Q': {
                        float x1 = ox + num(), y1 = oy + num();
                        x = ox + num();
                        y = oy + num();
                        p.quadTo(x1, y1, x, y);
                        break;
                    }
                    case 'A': {
                        float rx = num(), ry = num(), rot = num();
                        boolean large = flag(), sweep = flag();
                        float nx = ox + num(), ny = oy + num();
                        arc(p, x, y, nx, ny, rx, ry, rot, large, sweep);
                        x = nx;
                        y = ny;
                        break;
                    }
                    case 'Z':
                        p.close();
                        x = sx;
                        y = sy;
                        break;
                    default:
                        return;
                }
            }
        }

        /** An SVG elliptical arc as cubic curves (SVG spec, appendix F.6). */
        private static void arc(Path p, float x0, float y0, float x, float y, float rx, float ry, float angle,
                                boolean large, boolean sweep) {
            // Same start and end: the spec draws nothing (and the center would come out NaN).
            if (x0 == x && y0 == y) return;
            if (rx == 0 || ry == 0) {
                p.lineTo(x, y);
                return;
            }
            rx = Math.abs(rx);
            ry = Math.abs(ry);
            double phi = Math.toRadians(angle);
            double cos = Math.cos(phi), sin = Math.sin(phi);
            double dx = (x0 - x) / 2.0, dy = (y0 - y) / 2.0;
            double x1 = cos * dx + sin * dy, y1 = -sin * dx + cos * dy;
            double l = (x1 * x1) / (rx * rx) + (y1 * y1) / (ry * ry);
            if (l > 1) {
                rx *= (float) Math.sqrt(l);
                ry *= (float) Math.sqrt(l);
            }
            double num = rx * rx * ry * ry - rx * rx * y1 * y1 - ry * ry * x1 * x1;
            double den = rx * rx * y1 * y1 + ry * ry * x1 * x1;
            double k = Math.sqrt(Math.max(0, num / den)) * (large == sweep ? -1 : 1);
            double cxp = k * rx * y1 / ry, cyp = -k * ry * x1 / rx;
            double cx = cos * cxp - sin * cyp + (x0 + x) / 2.0, cy = sin * cxp + cos * cyp + (y0 + y) / 2.0;
            double t1 = Math.atan2((y1 - cyp) / ry, (x1 - cxp) / rx);
            double t2 = Math.atan2((-y1 - cyp) / ry, (-x1 - cxp) / rx);
            double dt = t2 - t1;
            if (sweep && dt < 0) dt += 2 * Math.PI;
            else if (!sweep && dt > 0) dt -= 2 * Math.PI;
            int segments = (int) Math.ceil(Math.abs(dt) / (Math.PI / 2) - 1e-6);
            if (segments < 1) segments = 1;
            double step = dt / segments;
            double alpha = 4.0 / 3.0 * Math.tan(step / 4);
            double t = t1;
            for (int s = 0; s < segments; s++) {
                double c1 = Math.cos(t), s1 = Math.sin(t), c2 = Math.cos(t + step), s2 = Math.sin(t + step);
                double ex1 = c1 - alpha * s1, ey1 = s1 + alpha * c1;
                double ex2 = c2 + alpha * s2, ey2 = s2 - alpha * c2;
                p.cubicTo((float) (cx + rx * (cos * ex1) - ry * (sin * ey1)), (float) (cy + rx * (sin * ex1) + ry * (cos * ey1)),
                        (float) (cx + rx * (cos * ex2) - ry * (sin * ey2)), (float) (cy + rx * (sin * ex2) + ry * (cos * ey2)),
                        (float) (cx + rx * (cos * c2) - ry * (sin * s2)), (float) (cy + rx * (sin * c2) + ry * (cos * s2)));
                t += step;
            }
        }
    }

    // endregion
}
