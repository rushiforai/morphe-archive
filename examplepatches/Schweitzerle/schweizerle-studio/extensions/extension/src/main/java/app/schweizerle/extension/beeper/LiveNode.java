package app.schweizerle.extension.beeper;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.RenderNode;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Choreographer;

/**
 * A picture inside one of Compose's display lists that can move on by itself. Compose records a
 * shape once and replays it; this node keeps its own recording, so an animation needs neither a
 * recomposition nor a redraw of the message list around it.
 */
final class LiveNode implements Choreographer.FrameCallback {

    interface Art {
        /** Draws in pixels, with the shape's corner at 0,0. Returns true while it is still moving. */
        boolean draw(Canvas canvas, float width, float height, long now);
    }

    static final boolean SUPPORTED = Build.VERSION.SDK_INT >= 33;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private final RenderNode node = new RenderNode("Schweizerle live");
    private final Art art;
    /** Room around the shape for shadow, glow and rings. */
    private final int bleed;
    private float width, height;
    private boolean scheduled;

    LiveNode(Art art, float bleed) {
        this.art = art;
        this.bleed = (int) Math.ceil(bleed);
    }

    /** Called where Compose draws the shape. */
    void draw(Canvas canvas, float left, float top, float right, float bottom) {
        width = right - left;
        height = bottom - top;
        canvas.save();
        canvas.translate(left, top);
        if (canvas.isHardwareAccelerated()) {
            node.setPosition(0, 0, (int) Math.ceil(width) + 2 * bleed, (int) Math.ceil(height) + 2 * bleed);
            record();
            canvas.translate(-bleed, -bleed);
            canvas.drawRenderNode(node);
        } else {
            art.draw(canvas, width, height, SystemClock.uptimeMillis());
        }
        canvas.restore();
    }

    /** Records again at once, for a frame that is already being prepared. */
    void update() {
        if (width > 0 && node.hasDisplayList()) record();
    }

    /** Something the picture depends on has changed. */
    void refresh() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(this::refresh);
            return;
        }
        if (scheduled || width <= 0) return;
        scheduled = true;
        Choreographer.getInstance().postFrameCallback(this);
    }

    @Override
    public void doFrame(long frameTimeNanos) {
        scheduled = false;
        Activity activity = Host.resumedActivity();
        if (activity == null) return;
        record();
        // The nodes in between keep their recordings. This only asks for a frame.
        activity.getWindow().getDecorView().invalidate();
    }

    static LiveNode create(Art art, float bleed) {
        return SUPPORTED ? new LiveNode(art, bleed) : null;
    }

    private void record() {
        Canvas canvas = node.beginRecording();
        boolean moving = false;
        try {
            canvas.translate(bleed, bleed);
            moving = art.draw(canvas, width, height, SystemClock.uptimeMillis());
        } catch (RuntimeException e) {
            // An incomplete decoration must not take the chat down.
        } finally {
            node.endRecording();
        }
        if (moving) refresh();
    }
}
