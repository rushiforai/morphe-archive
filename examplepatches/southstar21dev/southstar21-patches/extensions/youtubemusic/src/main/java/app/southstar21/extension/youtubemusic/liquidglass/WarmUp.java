package app.southstar21.extension.youtubemusic.liquidglass;

import android.annotation.SuppressLint;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.RecordingCanvas;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * Has the GPU driver compile the player's and the pressed drop's shaders while Home rests. It does so where a shader is
 * first drawn with, and the first time after an install that takes long enough to stop the player
 * halfway up the screen. So each is drawn with once before: a few pixels with no shape in them, which
 * show nothing. One at a time, and only while nothing on the screen moves.
 */
@SuppressLint("NewApi")
final class WarmUp extends Drawable implements Runnable {
    /** After the app's own start, and between two shaders. */
    private static final long FIRST_MS = 1500, NEXT_MS = 350;
    private static final int SIZE = 4;
    private static final int SHADERS = 4;
    /** Once per launch: the compiled shaders are the process's. */
    private static boolean started;

    private final View root;
    private int done;
    private RenderNode node, held;

    private WarmUp(View root) {
        this.root = root;
        setBounds(0, 0, SIZE, SIZE);
    }

    static void start(View root) {
        // Only full glass has them; switched to later, they compile as they're first used.
        if (started || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || Settings.lightweightGlass()) return;
        started = true;
        root.postDelayed(new WarmUp(root), FIRST_MS);
    }

    @Override
    public void run() {
        try {
            root.getOverlay().remove(this);
            if (done == SHADERS || !root.isAttachedToWindow()) return;
            if (!Interaction.moving(SystemClock.uptimeMillis())) {
                // Only what this look draws with: the drop for the southstar21 style, two for Jelly mode.
                if (done == 1 && !NavbarStyle.get().southstar21) done++;
                if (done > 1 && !Settings.jellyMode()) return;
                prepare(done == 0 ? JellyGlass.empty() : done == 1 ? LensPainter.empty()
                        : done == 2 ? ButtonJelly.empty() : LiquidGlassDrawable.emptyJoined());
                done++;
                root.getOverlay().add(this);
            }
            root.postDelayed(this, NEXT_MS);
        } catch (Throwable t) {
            // The glass itself deals with a shader that doesn't work.
            Log.w(LiquidGlassNavBarPatch.TAG, "Shaders not prepared", t);
        }
    }

    private void prepare(RuntimeShader shader) {
        node = new RenderNode("WarmUp");
        node.setPosition(0, 0, SIZE, SIZE);
        RecordingCanvas canvas = node.beginRecording(SIZE, SIZE);
        try {
            canvas.drawColor(0xFF000000);
        } finally {
            node.endRecording();
        }
        node.setRenderEffect(RenderEffect.createRuntimeShaderEffect(shader, "content"));
        held = Layers.holder("WarmUpLayer");
    }

    @Override
    public void draw(Canvas canvas) {
        if (node != null && canvas.isHardwareAccelerated()) canvas.drawRenderNode(Layers.hold(held, node));
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
