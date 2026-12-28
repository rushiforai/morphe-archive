package app.schweizerle.extension.beeper;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

import static app.schweizerle.extension.beeper.RowGlass.*;

/** Gradients in local row coordinates. All paints and matrices are built off the draw path. */
final class InboxSurface {
    private static final Shader.TileMode CLAMP = Shader.TileMode.CLAMP;
    /** Centre of the picture, and of the icon in the settings, from the start of the row in dp. */
    private static final float EYE = 46f, ICON = 28f;

    private final float width, height, dp, x, y, ring, level, a;
    private final int base, ink, hue, local, echo, soft, pearl;
    private final RectF rect;
    private RectF circle;
    private float radius;
    private Path fold, crest, undertow, thread;
    private Paint face, rim, pool, reflection, rule, caustic, shade, threadInk, glow, aura, glint, medallion;

    private static Paint brush(Shader shader) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        p.setShader(shader);
        return p;
    }

    private static Paint wash(float x, float y, float rx, float ry, int color, float level) {
        RadialGradient light = new RadialGradient(0, 0, 1, new int[]{
                alpha(color, level), alpha(color, level * .54f), alpha(color, level * .13f), alpha(color, 0)},
                new float[]{0, .34f, .71f, 1}, CLAMP);
        Matrix matrix = new Matrix();
        matrix.setScale(rx, ry);
        matrix.postTranslate(x, y);
        light.setLocalMatrix(matrix);
        return brush(light);
    }

    private static Paint gradient(float x1, float y1, float x2, float y2, int... stops) {
        return brush(new LinearGradient(x1, y1, x2, y2, stops, null, CLAMP));
    }

    InboxSurface(String style, int tone, int second, float strength, float mix, boolean unread,
                 float width, float height, float dp, int base, int accent) {
        this(style,tone,second,strength,mix,unread,width,height,dp,base,accent,false);
    }

    InboxSurface(String style, int tone, int second, float strength, float mix, boolean unread,
                 float width, float height, float dp, int base, int accent, boolean preference) {
        this.width = width;
        this.height = height;
        this.dp = dp;
        this.base = base;
        ink = Color.luminance(base) < .42f ? Color.WHITE : 0xff152335;
        hue = accent == 0 ? ink : accent;
        local = tone == 0 ? hue : blend(hue, tone, mix);
        echo = second == 0 ? hue : blend(hue, second, mix);
        soft = blend(local, ink, .38f);
        pearl = blend(echo, ink, .26f);
        level = .15f + .85f * strength;
        a = level * (unread ? 1f : .78f);
        x = Math.min((preference ? ICON : EYE) * dp, width * .25f);
        y = height * .5f;
        ring = Math.min((preference ? 17 : 28) * dp, y - 2 * dp);
        rect = new RectF(0, 0, width, height);
        switch (style) {
            case LIST_WAVE:
                wave();
                break;
            case LIST_TRACK:
                track(unread, preference);
                break;
            case LIST_LENS:
                lens();
                break;
            case LIST_SILK:
                silk();
                break;
            case LIST_FOCUS:
                focus(unread);
                break;
            case LIST_SHEET:
                sheet();
                break;
            case LIST_AMBIENT:
                pool = wash(x, y, width * .77f, y, local, .63f * a);
                reflection = wash(width * .84f, y, width * .56f, y, echo, .41f * a);
                break;
            case LIST_PLAIN:
                rule(.48f);
                break;
            default:
                break;
        }
    }

    // region Styles

    /** The two folds meet under the message. Their lift varies with the portrait. */
    private void wave() {
        float bend = .11f * (Color.red(local) - Color.blue(local)) / 255f, w = width, h = height;
        crest = new Path();
        crest.moveTo(0, (.76f + bend) * h);
        crest.cubicTo(.17f * w, 1.18f * h, .30f * w, .78f * h, .60f * w, .83f * h);
        crest.cubicTo(.81f * w, .86f * h, .90f * w, (1.02f - bend) * h, w, .57f * h);
        fold = new Path(crest);
        fold.lineTo(w, 0);
        fold.lineTo(0, 0);
        fold.close();
        face = gradient(0, 0, 0, h, alpha(local, 0), alpha(local, .035f * a), alpha(local, .11f * a),
                alpha(local, .27f * a), alpha(echo, .55f * a));
        rim = edge(gradient(0, 0, w, 0, alpha(local, .65f * a), alpha(soft, .58f * a),
                alpha(soft, .09f * a), alpha(echo, .18f * a), alpha(pearl, .70f * a)), .88f * dp);
        undertow = new Path();
        undertow.moveTo(0, (.48f - bend) * h);
        undertow.cubicTo(.18f * w, 1.17f * h, .26f * w, .89f * h, .55f * w, .81f * h);
        undertow.cubicTo(.85f * w, .71f * h, .88f * w, .28f * h, w, .25f * h);
        undertow.lineTo(w, 0);
        undertow.lineTo(0, 0);
        undertow.close();
        caustic = gradient(0, 0, 0, h, alpha(echo, 0), alpha(echo, .015f * a), alpha(echo, .10f * a), alpha(pearl, .29f * a));
        // Keep the text column quiet while letting colour gather at the two ends.
        shade = wash(w * .46f, h * .58f, w * .48f, h * .42f, base, .43f * a);
        pool = wash(x, y, w * .54f, y, local, .56f * a);
        reflection = wash(w * .91f, y, w * .42f, y, echo, .36f * a);
    }

    /** A thread of light runs from picture to picture. What is unread glows, the rest is only a glimmer. */
    private void track(boolean unread, boolean preference) {
        float bright = level * (unread ? 1 : .46f);
        circle = new RectF(x - ring, y - ring, x + ring, y + ring);
        thread = new Path();
        thread.moveTo(x, 0);
        thread.lineTo(x, y - ring);
        thread.moveTo(x, y + ring);
        thread.lineTo(x, height);
        // Every row ends in the colour of the theme, so the thread passes on without a step.
        int[] flow = {alpha(hue, .50f * level), alpha(soft, .95f * bright), alpha(soft, .95f * bright), alpha(hue, .50f * level)};
        threadInk = edge(gradient(0, 0, 0, height, flow), 1.5f * dp);
        glow = edge(gradient(0, 0, 0, height, alpha(hue, .10f * level), alpha(local, .30f * bright), alpha(hue, .10f * level)), 6 * dp);
        glint = edge(gradient(x - ring, y - ring, x + ring, y + ring, alpha(blend(local, ink, .55f), .98f * bright),
                alpha(local, .62f * bright), alpha(echo, .22f * bright), alpha(pearl, .85f * bright)), 1.7f * dp);
        aura = edge(gradient(0, y - ring, 0, y + ring, alpha(local, .20f * bright), alpha(local, .34f * bright)), 6 * dp);
        pool = wash(x, y, (unread ? 190 : 110) * dp, y, local, .50f * bright);
        if (!preference) return;
        medallion = new Paint(Paint.ANTI_ALIAS_FLAG);
        medallion.setColor(blend(base, local, .16f * level));
    }

    /** Inset lozenge with a convex front, a coloured meniscus and a recessed lower lip. */
    private void lens() {
        float gap = gap();
        circle = new RectF(x - ring, y - ring, x + ring, y + ring);
        rect.set(9 * dp, gap, width - 9 * dp, height - gap);
        radius = rect.height() * .5f;
        face = gradient(0, gap, 0, height - gap, alpha(ink, .195f * a), alpha(ink, .093f * a), alpha(hue, .045f * a), alpha(base, .36f * a));
        rim = edge(gradient(0, 0, width, height, alpha(soft, .57f * a), alpha(ink, .15f * a), alpha(pearl, .45f * a)), .78f * dp);
        pool = wash(x, y, width * .52f, height * .74f, local, .52f * a);
        reflection = wash(width * .82f, gap, width * .48f, height * .86f, echo, .42f * a);
        glint = edge(gradient(x - ring, 0, x + ring, height, alpha(ink, .97f * a), alpha(local, .38f * a),
                alpha(ink, .07f * a), alpha(pearl, .96f * a)), 2.35f * dp);
    }

    private void silk() {
        float gap = gap(), gutter = 9 * dp;
        rect.set(gutter, gap, width - gutter, height - gap);
        radius = Math.min(20 * dp, rect.height() * .34f);
        face = gradient(gutter, 0, width * .92f, height, alpha(local, .41f * a), alpha(soft, .16f * a), alpha(ink, .064f * a), alpha(echo, .32f * a));
        rim = edge(gradient(gutter, 0, width - gutter, height, alpha(soft, .53f * a), alpha(ink, .12f * a),
                alpha(ink, .026f * a), alpha(pearl, .44f * a)), .72f * dp);
        reflection = wash(width * .29f, gap, width * .48f, height * .42f, ink, .126f * a);
        pool = wash(x, y, width * .40f, height * .73f, local, .32f * a);
    }

    /** Whatever is unread is lifted onto a pane that its own picture lights up. Everything else rests. */
    private void focus(boolean unread) {
        if (!unread) return;
        float gap = gap(), gutter = 9 * dp;
        rect.set(gutter, gap, width - gutter, height - gap);
        radius = Math.min(20 * dp, rect.height() * .34f);
        face = gradient(0, gap, 0, height - gap, alpha(blend(local, ink, .30f), .23f * level), alpha(local, .13f * level), alpha(local, .20f * level));
        pool = wash(x, y, width * .62f, height * .95f, local, .62f * level);
        reflection = wash(width - gutter, height - gap, width * .40f, height * .9f, echo, .34f * level);
        rim = edge(gradient(gutter, 0, width - gutter, height, alpha(blend(local, ink, .55f), .90f * level), alpha(local, .16f * level),
                alpha(local, .10f * level), alpha(pearl, .60f * level)), 1.05f * dp);
        circle = new RectF(x - ring, y - ring, x + ring, y + ring);
        aura = edge(gradient(0, y - ring, 0, y + ring, alpha(local, .16f * level), alpha(local, .38f * level)), 5 * dp);
        glint = edge(gradient(x - ring, y - ring, x + ring, y + ring, alpha(blend(local, ink, .6f), level), alpha(local, .30f * level),
                alpha(pearl, .75f * level)), 1.4f * dp);
    }

    /** Both washes end at zero alpha. A uniform fill would cut across the first row. */
    private void sheet() {
        face = gradient(0, 0, 0, height, alpha(local, 0), alpha(ink, .062f * level), alpha(echo, 0));
        pool = wash(x, y, width * .64f, y, local, .39f * a);
        reflection = wash(width * .87f, y, width * .48f, y, echo, .27f * a);
        rule(.22f);
    }

    private void rule(float strength) {
        float opacity = strength * level;
        rule = gradient(67 * dp, 0, Math.max(68 * dp, width - 9 * dp), 0, alpha(soft, opacity), alpha(local, opacity * .85f),
                alpha(echo, opacity * .65f), alpha(echo, 0));
    }

    private float gap() {
        return Math.min(3 * dp, height * .08f);
    }

    // endregion

    private static Paint edge(Paint paint, float width) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(width,1f));
        return paint;
    }

    void draw(Canvas c, float left, float top) {
        c.save();
        c.translate(left, top);
        if (fold != null) c.drawPath(fold, face);
        else if (face != null) c.drawRoundRect(rect, radius, radius, face);
        if (pool != null) c.drawRoundRect(rect, radius, radius, pool);
        if (reflection != null) c.drawRoundRect(rect, radius, radius, reflection);
        if (undertow != null) c.drawPath(undertow, caustic);
        if (shade != null) c.drawRect(rect, shade);
        if (crest != null) c.drawPath(crest, rim);
        else if (rim != null) c.drawRoundRect(rect, radius, radius, rim);
        if (thread != null) {
            c.drawPath(thread, glow);
            c.drawPath(thread, threadInk);
        }
        if (medallion != null) c.drawOval(circle, medallion);
        if (aura != null) c.drawOval(circle, aura);
        if (glint != null) c.drawOval(circle, glint);
        if (rule != null) {
            c.drawRect(67 * dp, height - Math.max(1f, .65f * dp), width - 9 * dp, height, rule);
        }
        c.restore();
    }

    /** Header and composer use the same pigment as the rows, with a much longer falloff. */
    static void header(Canvas c, RectF b, float inset, float dp, int base, int accent, String mode) {
        float w = b.width(), h = b.height();
        if (w <= 0 || h <= 0) return;
        c.save();
        c.translate(b.left, b.top);
        int hue = accent == 0 ? base : accent;
        int soft = blend(hue, base, .35f);
        if (Surfaces.BARS_FLOATING.equals(mode)) {
            float margin = 10*dp;
            float y = inset + 2*dp;
            float r = Math.min(19*dp, (h-y)*.37f);
            c.drawRoundRect(margin,y,w-margin,h,r,r,gradient(0,y,w,h,
                    alpha(blend(base,hue,.15f),.94f),alpha(base,.84f),alpha(blend(base,hue,.08f),.9f)));
            Paint edge = gradient(margin,y,w-margin,h,alpha(hue,.32f),alpha(hue,.04f),alpha(hue,.13f));
            edge.setStyle(Paint.Style.STROKE);
            edge.setStrokeWidth(dp*.65f);
            c.drawRoundRect(margin,y,w-margin,h,r,r,edge);
        } else {
            boolean solid = Surfaces.BARS_SOLID.equals(mode);
            int top = blend(base,hue,solid ? .035f : .105f);
            c.drawRect(0,0,w,h,solid ? gradient(0,0,0,h,top,base)
                    : gradient(0,0,0,h,alpha(top,.97f), alpha(top,.85f),
                    alpha(top,.64f), alpha(top,.26f),alpha(top,0)));
            c.drawRect(0,0,w,h,wash(w*.16f,inset*.6f,w*.82f,h-inset*.6f,soft,solid ? .06f : .15f));
            if (solid) c.drawRect(0,h-Math.max(1,.55f*dp),w,h,gradient(0,0,w,0,
                    alpha(hue,0),alpha(hue,.13f),alpha(hue,0)));
        }
        c.restore();
    }

    static void dock(Canvas c, RectF b, float r, float dp, int base, int accent) {
        int hue = accent == 0 ? base : accent;
        Paint fill = gradient(b.left,b.top,b.right,b.bottom,
                alpha(blend(base,hue,.18f),.92f),alpha(base,.79f),alpha(blend(base,hue,.12f),.9f));
        c.drawRoundRect(b,r,r,fill);
        Paint edge = gradient(b.left,b.top,b.right,b.bottom,
                alpha(hue,.48f),alpha(hue,.06f),alpha(hue,.12f),alpha(hue,.35f));
        edge.setStyle(Paint.Style.STROKE);
        edge.setStrokeWidth(dp*.74f);
        c.drawRoundRect(b,r,r,edge);
    }
}
