package app.schweizerle.extension.beeper;

import static app.schweizerle.extension.beeper.RowGlass.alpha;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/** The preview of a link as one pane of glass. The picture lies in it, title and address below. */
@SuppressWarnings("unused")
public final class LinkCard {
    private static final float MIN_OPACITY = .5f;
    private static final Paint BRUSH = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static int fill;

    private LinkCard() {
    }

    /** Called with the plain colour behind the title. Pages with a colour of their own keep it. */
    public static long surface(long color) {
        if (!ChatDetails.hasGlassLinks()) return color;
        fill = (int) (color >>> 32);
        return 0L;
    }

    /** Called with the modifier that cuts out the card, and its shape. */
    public static Object card(Object modifier, Object shape) {
        return ChatDetails.hasGlassLinks()
                ? ComposeBridge.background(modifier, ChatMoments.marker(ChatMoments.LINK, 0), shape) : modifier;
    }

    static void draw(Canvas canvas, Path shape, RectF box, float radius) {
        Path outline = new Path(shape);
        outline.offset(-box.left, -box.top);
        float dp = Resources.getSystem().getDisplayMetrics().density, corner = radius;
        // A page with a colour of its own paints that over the glass.
        int color = fill != 0 ? fill : RowGlass.blend(SchemeColors.baseColor(), SchemeColors.primaryColor(), .1f);
        ToneNodes.draw(canvas, box.left, box.top, box.right, box.bottom, 0, (c, width, height, now) -> {
            RectF bounds = new RectF(0, 0, width, height);
            paint(c, outline, bounds, corner, SchemeColors.baseColor(), color, ChatTone.color(), dp);
            return false;
        });
    }

    public static void paint(Canvas c, Path shape, RectF box, float radius, int base, int fill, int tone, float dp) {
        BRUSH.setColor(alpha(fill, Math.max(MIN_OPACITY, (fill >>> 24) / 255f)));
        c.drawPath(shape, BRUSH);
        Optics.illuminate(c, shape, box, radius, dp, tone, SchemeColors.isDark(base));
    }
}
