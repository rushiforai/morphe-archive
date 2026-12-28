package app.schweizerle.extension.beeper;

import static app.schweizerle.extension.beeper.RowGlass.alpha;
import static app.schweizerle.extension.beeper.RowGlass.blend;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/**
 * The line that ties a reply to the message it answers, and the small bubble with that message.
 * Beeper draws a thick grey line in pieces, one for each row. Here it is a thread of light.
 */
@SuppressWarnings("unused")
public final class ReplyLine {
    public static final String LIGHT = "light", FINE = "fine";

    private static final float BLEED_DP = 8f, CORE_DP = 2f, HALO_DP = 7f, FINE_DP = 1.4f, EDGE_DP = 1f;
    private static final Paint BRUSH = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF BOUNDS = new RectF();

    private ReplyLine() {
    }

    private static float density() {
        return Resources.getSystem().getDisplayMetrics().density;
    }

    private static boolean styled() {
        return !ChatDetails.ORIGINAL.equals(ChatDetails.line());
    }

    // region Hooks

    /** Called with the colour of every piece of the line. */
    public static long line(long color) {
        return styled() ? SchemeColors.fromArgb(ChatMoments.marker(ChatMoments.LINE, 0)) : color;
    }

    /** Called with the width of the frame around the quoted message. */
    public static float edge(float dp) {
        return styled() ? EDGE_DP : dp;
    }

    /** Called with the modifier of the quoted message and its shape. */
    public static Object quote(Object modifier, Object shape) {
        return styled() ? ComposeBridge.background(modifier, ChatMoments.marker(ChatMoments.QUOTE, 0), shape) : modifier;
    }

    // endregion

    static boolean isLine(Paint paint) {
        return paint.getStyle() == Paint.Style.STROKE && ChatMoments.isKind(paint.getColor(), ChatMoments.LINE);
    }

    static void drawLine(Canvas canvas, float startX, float startY, float stopX, float stopY) {
        Path path = new Path();
        path.moveTo(startX, startY);
        path.lineTo(stopX, stopY);
        drawPath(canvas, path);
    }

    static void drawPath(Canvas canvas, Path path) {
        path.computeBounds(BOUNDS, true);
        float x = BOUNDS.left, y = BOUNDS.top, dp = density();
        Path piece = new Path(path);
        piece.offset(-x, -y);
        ToneNodes.draw(canvas, x, y, x + Math.max(1, BOUNDS.width()), y + Math.max(1, BOUNDS.height()), BLEED_DP * dp,
                (c, width, height, now) -> {
                    paint(c, piece, SchemeColors.baseColor(), ChatTone.color(), ChatDetails.line(), dp);
                    return false;
                });
    }

    /** A piece of the line. The unit is given because Beeper's shapes come in pixels. */
    public static void paint(Canvas c, Path path, int base, int tone, String style, float dp) {
        boolean dark = SchemeColors.isDark(base);
        BRUSH.setStyle(Paint.Style.STROKE);
        // Pieces meet at the edge of a row. Round ends would show there as dots.
        BRUSH.setStrokeCap(Paint.Cap.BUTT);
        if (FINE.equals(style)) {
            BRUSH.setStrokeWidth(FINE_DP * dp);
            BRUSH.setColor(blend(base, tone, .62f) | 0xFF000000);
            c.drawPath(path, BRUSH);
            return;
        }
        BRUSH.setStrokeWidth(HALO_DP * dp);
        BRUSH.setColor(alpha(tone, dark ? .20f : .15f));
        c.drawPath(path, BRUSH);
        BRUSH.setStrokeWidth(CORE_DP * dp);
        BRUSH.setColor(blend(tone, dark ? Color.WHITE : base, dark ? .22f : .08f) | 0xFF000000);
        c.drawPath(path, BRUSH);
    }

    static void drawQuote(Canvas canvas, Path shape, RectF box, float radius) {
        Path outline = new Path(shape);
        outline.offset(-box.left, -box.top);
        float dp = density(), corner = radius;
        ToneNodes.draw(canvas, box.left, box.top, box.right, box.bottom, 0, (c, width, height, now) -> {
            BOUNDS.set(0, 0, width, height);
            quote(c, outline, BOUNDS, corner, SchemeColors.baseColor(), ChatTone.color(), dp);
            return false;
        });
    }

    /** Thin glass behind the quoted message. */
    public static void quote(Canvas c, Path shape, RectF box, float radius, int base, int tone, float dp) {
        boolean dark = SchemeColors.isDark(base);
        BRUSH.setStyle(Paint.Style.FILL);
        BRUSH.setColor(alpha(blend(blend(base, Color.WHITE, dark ? .04f : .5f), tone, .12f), .46f));
        c.drawPath(shape, BRUSH);
        Optics.illuminate(c, shape, box, radius, dp, tone, false);
    }
}
