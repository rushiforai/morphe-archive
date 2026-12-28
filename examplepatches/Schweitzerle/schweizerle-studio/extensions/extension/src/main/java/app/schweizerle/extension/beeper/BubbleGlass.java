package app.schweizerle.extension.beeper;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.SystemClock;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * A message bubble that knows where it is on the screen. Its rim bends the chat's scene like the
 * edge of a lens, and the light on it stays in the room while the bubble scrolls through.
 *
 * Compose records a bubble once and then only moves it. The glass therefore lives in a
 * {@link LiveNode}, which is recorded again whenever the bubble or the scene has moved.
 */
@SuppressWarnings("unused")
public final class BubbleGlass implements LiveNode.Art {

    /** Bends the scene, looked up through look(p), inside a rim of 17 dp. Colours split a little, as at the edge of a prism. */
    static final String RIM = """
            uniform float4 uBox;
            uniform float4 uPane;
            half4 main(float2 p) {
                float2 a = p - uBox.xy - .5 * uBox.zw;
                float r = min(uPane.x, .5 * min(uBox.z, uBox.w));
                float2 q = abs(a) - .5 * uBox.zw + r;
                float2 corner = max(q, 0.);
                float depth = (r - length(corner) - min(max(q.x, q.y), 0.)) / uIris.w;
                float bevel = 1. - clamp(depth / 17., 0., 1.);
                if (bevel <= 0.) return half4(0.);
                float2 axis = q.x > q.y ? float2(1., 0.) : float2(0., 1.);
                float2 outward = sign(a) * (corner + .001 * axis) / (length(corner) + .001);
                float frost = (fract(52.982 * fract(dot(p, float2(.06711, .00584)))) - .5) * uPane.w;
                float2 bend = outward * (bevel * bevel * (46. + 9. * frost)) * uIris.w * uPane.y;
                float2 at = p + uAt;
                float3 rgb = look(at - bend).rgb;
                if (uPane.z > 0. && bevel > .22) {
                    rgb.r = look(at - bend * (1. - .20 * uPane.z)).r;
                    rgb.b = look(at - bend * (1. + .24 * uPane.z)).b;
                }
                float shown = smoothstep(0., .16, bevel);
                return half4(rgb, 1.) * shown;
            }
            """;
    static final String PLACE = "uniform float2 uAt;\n";

    private static final long DRIFT_MS = 40L;
    private static final float ROOM = 1.5f;
    private static final List<WeakReference<BubbleGlass>> ALIVE = new ArrayList<>();
    private static final Paint FILL = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static WeakReference<BubbleGlass> next = new WeakReference<>(null);
    private static long driftedAt;
    private static boolean broken;

    private final LiveNode node = LiveNode.create(this, ROOM * Resources.getSystem().getDisplayMetrics().density);
    private final Path shape = new Path();
    private final RectF box = new RectF();
    private final ScenePainter.Pane pane = new ScenePainter.Pane();
    private float atX, atY, radius, left, top;
    private int color;
    private boolean placed, own, drawn;

    private BubbleGlass() {
    }

    static void resetSettings() {
        ALIVE.clear();
        next.clear();
        broken = false;
    }

    /** Hooked on the modifier that paints a bubble. Adds the position and the order of drawing. */
    public static Object follow(Object background) {
        if (broken || background == null || !LiveNode.SUPPORTED || !Optics.enabled()) return background;
        BubbleGlass glass = new BubbleGlass();
        Object modifier = ComposeBridge.follow(background, glass::moved, scope -> next = new WeakReference<>(glass));
        if (modifier != background) {
            synchronized (ALIVE) {
                ALIVE.add(new WeakReference<>(glass));
            }
        }
        return modifier;
    }

    /** The bubble whose background Compose is about to draw, or null for a shape without a position. */
    static BubbleGlass take() {
        BubbleGlass glass = next.get();
        next.clear();
        return glass;
    }

    private void moved(Object coordinates) {
        try {
            long place = ComposeBridge.inWindow(coordinates);
            float x = Float.intBitsToFloat((int) (place >> 32)), y = Float.intBitsToFloat((int) place);
            if (placed && x == atX && y == atY) return;
            atX = x;
            atY = y;
            placed = true;
            if (drawn) node.update();
        } catch (ReflectiveOperationException | RuntimeException e) {
            placed = false;
        }
    }

    /** Draws the whole bubble: bent scene, Beeper's colour, light. */
    void draw(Canvas canvas, Path outline, RectF bounds, float corner, int argb, boolean mine) {
        left = bounds.left;
        top = bounds.top;
        box.set(0, 0, bounds.width(), bounds.height());
        shape.set(outline);
        shape.offset(-left, -top);
        radius = corner;
        color = argb;
        own = mine;
        drawn = true;
        node.draw(canvas, bounds.left, bounds.top, bounds.right, bounds.bottom);
    }

    @Override
    public boolean draw(Canvas canvas, float width, float height, long now) {
        float dp = Resources.getSystem().getDisplayMetrics().density;
        if (placed) bend(canvas);
        FILL.setColor(color);
        canvas.drawPath(shape, FILL);
        Optics.light(canvas, shape, box, radius, dp, color, own, placed ? AvatarBackdrop.rise(atY + top + height / 2f) : Optics.MIDDLE);
        return false;
    }

    private void bend(Canvas canvas) {
        if (broken) return;
        try {
            pane.radius = radius;
            pane.depth = Optics.depth();
            pane.prism = Optics.isPrism();
            AvatarBackdrop.bend(canvas, shape, box, pane, atX + left, atY + top);
        } catch (RuntimeException e) {
            broken = true;
            Log.w("SchweizerlePatches", "Rim unavailable", e);
        }
    }

    /** Called with every frame of the chat's scene. Slow drift needs fewer recordings than a wave. */
    static void sceneMoved(boolean drifts, boolean lively) {
        long now = SystemClock.uptimeMillis();
        if (!lively && (!drifts || now - driftedAt < DRIFT_MS)) return;
        driftedAt = now;
        synchronized (ALIVE) {
            for (Iterator<WeakReference<BubbleGlass>> all = ALIVE.iterator(); all.hasNext(); ) {
                BubbleGlass glass = all.next().get();
                if (glass == null) all.remove();
                else if (glass.drawn && glass.placed && AvatarBackdrop.onScreen(glass.atY + glass.top, glass.box.height())) {
                    glass.node.update();
                }
            }
        }
    }
}
