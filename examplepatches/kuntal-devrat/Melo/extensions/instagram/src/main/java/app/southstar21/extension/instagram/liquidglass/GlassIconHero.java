package app.southstar21.extension.instagram.liquidglass;

import android.app.Activity;
import android.graphics.BlendMode;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.os.Build;
import android.view.View;

import app.southstar21.extension.instagram.preview.Hero;
import app.southstar21.extension.instagram.settings.Setting;

/**
 * Liquid Glass's header: the patch's drop as a glass icon. A dark glass tile with a thick clear
 * rim and a frosted drop inside; where the light catches the rim it splits into its colors,
 * and that light slowly goes round. A faint second shell of glass around it.
 */
final class GlassIconHero extends Hero {
    /** The header's height: the icon, its shell, shadow and glow, and no more. */
    static final int HEIGHT_DP = 250;
    private static final float SIZE = 148f, CORNER = 44f, CY = 120f;
    /** The light's round, in seconds. */
    private static final float ROUND_S = 9f;
    private static final int[] SPLIT = {0xFFFF5A36, 0xFFFF3DC8, 0xFF3D7BFF};
    private static final float[] SPLIT_OFFSET = {-11f, 0f, 11f};
    /** How far in from the tile's edge each color runs: red outside, blue inside. */
    private static final float[] SPLIT_INSET = {1.2f, 3.4f, 5.6f};

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path drop = new Path(), tile = new Path(), shown = new Path();
    private final Matrix spin = new Matrix();
    private final Spring bump = spring(0f, 170f, 0.5f);

    private GlassIconHero(Activity activity) {
        super(activity, LiquidGlassNavBarPatch.EFFECTS);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        glow.setStyle(Paint.Style.STROKE);
        // A drop, 1 tall, centered on 0.
        drop.moveTo(0f, -0.6f);
        drop.cubicTo(0.18f, -0.35f, 0.42f, -0.1f, 0.42f, 0.17f);
        drop.cubicTo(0.42f, 0.42f, 0.23f, 0.6f, 0f, 0.6f);
        drop.cubicTo(-0.23f, 0.6f, -0.42f, 0.42f, -0.42f, 0.17f);
        drop.cubicTo(-0.42f, -0.1f, -0.18f, -0.35f, 0f, -0.6f);
        drop.close();
    }

    static View create(Activity activity) {
        return new GlassIconHero(activity);
    }

    @Override
    protected void update(Setting setting) {
        bump.to(1f);
        postDelayed(() -> bump.to(0f), 160);
    }

    @Override
    protected boolean moves() {
        return animating();
    }

    private void additive(Paint p) {
        if (!dark) {
            p.setXfermode(null);
            if (Build.VERSION.SDK_INT >= 29) p.setBlendMode(null);
            return;
        }
        if (Build.VERSION.SDK_INT >= 29) p.setBlendMode(BlendMode.PLUS);
        else p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
    }

    private void plain(Paint p) {
        if (Build.VERSION.SDK_INT >= 29) p.setBlendMode(null);
        p.setXfermode(null);
        p.setMaskFilter(null);
        p.setShader(null);
    }

    /** A ring of light round the tile (around 0): bright at one angle and opposite it, clear elsewhere. */
    private static SweepGradient light(int color, float peak) {
        int on = withAlpha(color, peak), off = color & 0x00FFFFFF;
        return new SweepGradient(0f, 0f,
                new int[]{off, on, off, off, withAlpha(color, peak * 0.8f), off, off},
                new float[]{0f, 0.09f, 0.2f, 0.5f, 0.59f, 0.7f, 1f});
    }

    // Made once: each frame only turns the light (a matrix) and moves the canvas.
    private SweepGradient shellLight, whiteLight;
    private final SweepGradient[] splitLight = new SweepGradient[SPLIT.length];
    private RadialGradient body;
    private LinearGradient dropFill;
    private final BlurMaskFilter rimBlur = new BlurMaskFilter(2.8f, BlurMaskFilter.Blur.NORMAL);
    private final BlurMaskFilter dropGlowBlur = new BlurMaskFilter(12f, BlurMaskFilter.Blur.NORMAL);
    private final BlurMaskFilter dropSplitBlur = new BlurMaskFilter(1.4f, BlurMaskFilter.Blur.NORMAL);
    private final RectF tileBox = new RectF(), innerBox = new RectF(), shellBox = new RectF(), shine = new RectF();
    private final Matrix turn = new Matrix();

    private void build() {
        float half = SIZE / 2f;
        shellLight = light(dark ? 0xFFFFFFFF : 0xFF8E8E93, 0.35f);
        whiteLight = light(0xFFFFFFFF, 1f);
        for (int i = 0; i < SPLIT.length; i++) splitLight[i] = light(SPLIT[i], dark ? 1f : 0.8f);
        body = new RadialGradient(0f, -half * 0.2f, half * 1.4f,
                dark ? new int[]{0xFF1E2128, 0xFF0B0C10} : new int[]{0xFFF4F6FA, 0xFFD9DDE6}, null, Shader.TileMode.CLAMP);
        float ds = SIZE * 0.56f;
        dropFill = new LinearGradient(0f, 4f - 0.6f * ds, 0f, 4f + 0.6f * ds,
                dark ? new int[]{0xFFFFFFFF, 0xFFE3E8F2} : new int[]{0xFF5B8CFF, 0xFF2F5BD8}, null, Shader.TileMode.CLAMP);
        spin.setScale(ds, ds);
        spin.postTranslate(0f, 4f);
        drop.transform(spin, shown);
        tileBox.set(-half, -half, half, half);
        tile.reset();
        tile.addRoundRect(tileBox, CORNER, CORNER, Path.Direction.CW);
        innerBox.set(tileBox);
        innerBox.inset(5f, 5f);
        shellBox.set(tileBox);
        shellBox.inset(-14f, -14f);
        shine.set(-0.28f * ds, -0.05f * ds + 4f, -0.12f * ds, 0.32f * ds + 4f);
    }

    private void turned(SweepGradient g, float angle) {
        turn.setRotate(angle - 32f);
        g.setLocalMatrix(turn);
    }

    @Override
    protected void paintHero(Canvas c) {
        if (body == null) build();
        float t = animating() ? age() / 1000f : 0f;
        float cx = w / 2f, cy = CY + (float) Math.sin(t * 2 * Math.PI / 5.0) * 3f;
        float angle = -45f + t / ROUND_S * 360f;

        // As wide as the header lets it be without meeting its top.
        glow(c, cx, CY, 118f, 0xFF3D7BFF, dark ? 0.45f : 0.3f);

        c.save();
        c.translate(cx, cy);
        float s = 1f + 0.05f * bump.x;
        c.scale(s, s);

        // The faint outer shell.
        plain(stroke);
        stroke.setStrokeWidth(1.2f);
        turned(shellLight, angle + 10f);
        stroke.setShader(shellLight);
        c.drawRoundRect(shellBox, CORNER + 12f, CORNER + 12f, stroke);

        // The tile: dark glass, a little lighter in the middle; its shadow first.
        plain(fill);
        fill.setColor(0xFF000000);
        fill.setShadowLayer(26f, 0f, 14f, dark ? 0xB3000000 : 0x33000000);
        c.drawPath(tile, fill);
        fill.clearShadowLayer();
        fill.setShader(body);
        c.drawPath(tile, fill);

        // The rim's thickness: a soft inner edge.
        plain(stroke);
        stroke.setStrokeWidth(7f);
        stroke.setColor(dark ? 0x14FFFFFF : 0x0F000000);
        c.drawRoundRect(innerBox, CORNER - 5f, CORNER - 5f, stroke);

        // Where the light catches the rim it splits: red, magenta and blue, a little apart.
        for (int i = 0; i < SPLIT.length; i++) {
            plain(glow);
            additive(glow);
            glow.setStrokeWidth(4.8f);
            glow.setMaskFilter(rimBlur);
            turned(splitLight[i], angle + SPLIT_OFFSET[i]);
            glow.setShader(splitLight[i]);
            float in = SPLIT_INSET[i];
            tileBox.inset(in, in);
            c.drawRoundRect(tileBox, CORNER - in, CORNER - in, glow);
            tileBox.inset(-in, -in);
        }
        // And a crisp white edge, brightest where the light is.
        plain(stroke);
        stroke.setStrokeWidth(1.4f);
        turned(whiteLight, angle);
        stroke.setShader(whiteLight);
        c.drawRoundRect(tileBox, CORNER, CORNER, stroke);
        plain(stroke);
        stroke.setColor(dark ? 0x26FFFFFF : 0x1A000000);
        stroke.setStrokeWidth(1f);
        c.drawRoundRect(tileBox, CORNER, CORNER, stroke);

        // The drop: a soft glow behind, its edges split as the light goes round, then frosted white.
        plain(fill);
        fill.setColor(dark ? 0x40FFFFFF : 0x333D7BFF);
        fill.setMaskFilter(dropGlowBlur);
        c.drawPath(shown, fill);
        double a = Math.toRadians(angle);
        for (int i = 0; i < SPLIT.length; i++) {
            plain(fill);
            additive(fill);
            fill.setColor(withAlpha(SPLIT[i], dark ? 0.85f : 0.55f));
            fill.setMaskFilter(dropSplitBlur);
            float k = (i - 1) * 2.6f;
            c.save();
            c.translate((float) Math.cos(a) * k, (float) Math.sin(a) * k);
            c.drawPath(shown, fill);
            c.restore();
        }
        plain(fill);
        fill.setShader(dropFill);
        // Inset a touch, so the split colors show at its edges.
        c.save();
        c.scale(0.97f, 0.97f, 0f, 4f);
        c.drawPath(shown, fill);
        c.restore();
        // A highlight on the drop's upper left.
        plain(fill);
        fill.setColor(dark ? 0x66FFFFFF : 0x80FFFFFF);
        c.rotate(18f, shine.centerX(), shine.centerY());
        c.drawOval(shine, fill);
        c.restore();
        plain(fill);
    }
}
