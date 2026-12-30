package app.southstar21.extension.instagram.liquidglass;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RecordingCanvas;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.SeekBar;

import app.southstar21.extension.shared.liquidglass.JellyFeel;
import java.lang.ref.WeakReference;

/**
 * The seek bar under a reel, as iOS 26 glass: a thin strip of frosted glass with a white fill for
 * what has played. While it's dragged the strip thickens and the thumb swells into a small glass
 * lens that magnifies the video under it, then both spring back on release.
 *
 * <p>Instagram's own seek bar stays where it is and keeps handling the touches (and its own
 * progress); only its drawing is turned off (see {@link #hide}). This is drawn in the overlay of the
 * reel's page, where the seek bar shows, so it follows the seek bar wherever the reel's lift moves
 * it. On Android 12 and older, and on canvases that aren't hardware accelerated, the lens is a
 * plain white capsule.
 */
final class GlassSeekBar extends Drawable {
    /** The strip's thickness at rest and while dragged, and the lens's size. */
    private static final float TRACK_DP = 3f, TRACK_DRAGGED_DP = 7f;
    private static final float LENS_W_DP = 38f, LENS_H_DP = 24f;
    /** Room around the lens for its shadow, in its render node. */
    private static final float LENS_PAD_DP = 8f;

    private static final String LENS_SHADER =
            "uniform shader content;\n" +
            // SDR white in the shader's working space: Instagram's window goes HDR for videos,
            // and a constant 1.0 would light the rim up at the display's HDR peak.
            "layout(color) uniform half4 sdrWhite;\n" +
            "uniform float4 box;\n" +       // center x, y, half width, half height
            "uniform float3 line;\n" +      // Jelly mode's piece of the strip joined to it: half width, half height, flow
            "uniform float bezel;\n" +
            "uniform float strength;\n" +
            "uniform float zoom;\n" +
            "uniform float alpha;\n" +
            "uniform float dp;\n" +

            "float capsule(float2 q, float2 b) {\n" +
            "  float r = b.y;\n" +
            "  float2 d = abs(q) - b + r;\n" +
            "  return length(max(d, 0.0)) + min(max(d.x, d.y), 0.0) - r;\n" +
            "}\n" +
            "float sd(float2 q) {\n" +
            "  float d = capsule(q, box.zw);\n" +
            "  if (line.z <= 0.0) return d;\n" +
            "  float e = capsule(q, line.xy);\n" +
            "  float h = max(line.z - abs(d - e), 0.0) / line.z;\n" +
            "  return min(d, e) - h * h * line.z * 0.25;\n" +
            "}\n" +

            "half4 main(float2 p) {\n" +
            "  float2 q = p - box.xy;\n" +
            "  float d = sd(q);\n" +
            // A soft shadow just below, lifting the lens off the video.
            "  float ds = sd(q - float2(0.0, 2.0 * dp));\n" +
            "  float sf = 1.0 - smoothstep(-2.0 * dp, 6.0 * dp, ds);\n" +
            "  half4 shadow = half4(0.0, 0.0, 0.0, 0.22 * sf * sf * alpha);\n" +
            "  float coverage = clamp(0.5 - d, 0.0, 1.0);\n" +
            "  if (coverage <= 0.0) return shadow;\n" +
            "  float e = 0.75;\n" +
            "  float2 n = float2(sd(q + float2(e, 0.0)) - sd(q - float2(e, 0.0)),\n" +
            "                    sd(q + float2(0.0, e)) - sd(q - float2(0.0, e)));\n" +
            "  n = n / max(length(n), 1e-4);\n" +
            // Magnified inside, bent towards the middle near the edge, like a drop of water.
            "  float edge = clamp(1.0 + d / bezel, 0.0, 1.0);\n" +
            "  float2 src = box.xy + q / zoom - n * edge * edge * strength;\n" +
            "  half4 c = content.eval(src);\n" +
            "  half3 col = mix(c.rgb, sdrWhite.rgb, 0.10);\n" +
            // A rim of light, brightest towards the top left.
            "  float rim = 1.0 - smoothstep(0.0, 1.6 * dp, -d);\n" +
            "  float lit = clamp(dot(n, float2(-0.6, -0.8)), 0.0, 1.0);\n" +
            "  col += sdrWhite.rgb * rim * (0.22 + 0.55 * lit);\n" +
            "  half4 glass = half4(min(col, sdrWhite.rgb * 1.0), 1.0);\n" +
            "  return mix(shadow, glass * alpha, coverage);\n" +
            "}\n";

    private final float density;
    private final Paint base = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint plainLens = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF track = new RectF();
    private final RectF bar = new RectF();
    private final int[] location = new int[2];
    private final int[] other = new int[2];

    /** 0 at rest, 1 while dragged: the strip's thickness and the lens's size. */
    private final GlassButtonDrawable.Spring grow = new GlassButtonDrawable.Spring(380f, 0.62f, 0.002f);
    /** The lens's stretch in Jelly mode, and whether this drag has it. */
    private final SeekStretch stretch;
    private boolean jelly;
    private long stepped;

    private WeakReference<SeekBar> seek;
    /** Whether the seek bar is another one than last frame's (Litho swapped it): the glide starts over. */
    private boolean swapped;
    private WeakReference<View> page;
    /** What the lens recorded, so it never draws itself (see {@link RenderLoop}). */
    private final RenderLoop.Recording loop = new RenderLoop.Recording("seek bar");
    private WeakReference<View> video;
    /** What is drawn: Instagram's progress, run on smoothly between its steps (see {@link #stepProgress}). */
    private float progress = -1f;
    /** Instagram's progress, when it last changed (uptime ms) and how fast it went then (per ms). */
    private float reported = -1f;
    private long reportedAt;
    private float rate;
    /** How long Instagram's last two steps were apart (ms). */
    private float interval = 250f;
    /** How shown the seek bar is (its own alpha and its parents'), 0 when it isn't. */
    private float shown;
    /** The video layout's place in the page. */
    private float videoX, videoY;

    private RenderNode lens;
    private RuntimeShader shader;

    GlassSeekBar(float density) {
        this.density = density;
        this.stretch = new SeekStretch(density);
        base.setColor(Color.argb(0x4D, 0xFF, 0xFF, 0xFF));
        edge.setStyle(Paint.Style.STROKE);
        edge.setStrokeWidth(Math.max(1f, 0.6f * density));
        edge.setColor(Color.argb(0x26, 0, 0, 0));
        fill.setColor(Color.argb(0xF2, 0xFF, 0xFF, 0xFF));
        plainLens.setColor(Color.argb(0xF2, 0xFF, 0xFF, 0xFF));
        plainLens.setShadowLayer(3f * density, 0f, density, Color.argb(0x40, 0, 0, 0));
        grow.snap(0f);
    }

    /**
     * Once a frame: where the seek bar is on {@code page}, how far it has played and whether it's
     * held. {@code video} is the reel's video layout, magnified by the lens (may be null).
     */
    void update(SeekBar seekBar, View page, View video) {
        SeekBar before = seekBar();
        swapped = before != null && before != seekBar;
        seek = new WeakReference<>(seekBar);
        this.page = new WeakReference<>(page);
        this.video = video != null ? new WeakReference<>(video) : null;
        boolean changed = false;
        if (getBounds().width() != page.getWidth() || getBounds().height() != page.getHeight()) {
            setBounds(0, 0, page.getWidth(), page.getHeight());
            changed = true;
        }

        float alpha = seekBar.isShown() && seekBar.getWidth() > 0 ? seekBar.getAlpha() : 0f;
        for (View v = seekBar; alpha > 0f && v != page && v.getParent() instanceof View; ) {
            v = (View) v.getParent();
            alpha *= v.getAlpha();
        }
        if (shown != alpha) {
            shown = alpha;
            changed = true;
        }

        page.getLocationInWindow(other);
        seekBar.getLocationInWindow(location);
        float left = location[0] - other[0] + seekBar.getPaddingLeft();
        float right = location[0] - other[0] + seekBar.getWidth() - seekBar.getPaddingRight();
        float cy = location[1] - other[1] + seekBar.getHeight() / 2f;
        if (track.left != left || track.right != right || track.centerY() != cy) {
            track.set(left, cy, right, cy);
            changed = true;
        }
        if (video != null) {
            video.getLocationInWindow(location);
            videoX = location[0] - other[0];
            videoY = location[1] - other[1];
        }

        long now = SystemClock.uptimeMillis();
        float dt = stepped == 0 ? 0f : Math.min(0.05f, (now - stepped) / 1000f);
        stepped = now;
        boolean dragged = seekBar.isPressed() && shown > 0f;
        int max = seekBar.getMax() - seekBar.getMin();
        float p = max > 0 ? (seekBar.getProgress() - seekBar.getMin()) / (float) max : 0f;
        if (dragged && !held) {
            jelly = LiquidGlassNavBarPatch.jelly(seekBar.getContext());
            stretch.stop();
        }
        feel(seekBar, dragged, Math.max(0f, Math.min(1f, p)));
        boolean moving = stepProgress(Math.max(0f, Math.min(1f, p)), now, dt, dragged);
        if (moving) changed = true;

        grow.target = dragged ? 1f : 0f;
        boolean springing = !grow.isAtRest() || grow.value != grow.target;
        if (springing) {
            grow.step(dt);
            changed = true;
        }
        if (jelly && (dragged || springing || !stretch.atRest())) {
            stretch.step(dt, track.left + track.width() * progress, grow.velocity, dragged);
            // Held still it's the plain lens, and asks for no frames.
            if (!stretch.atRest()) {
                changed = true;
                springing = true;
            }
        }
        // The lens shows the video, which moves on under it.
        if (grow.value > 0.01f && video != null && video.isDirty()) changed = true;
        if (changed) invalidateSelf();
        // The next frame for the springs and the glide, which nothing else may ask for: a paused
        // reel, or the moment the finger lifts, drew no frames, and the lens shrank in jumps.
        if (springing || moving) page.postInvalidateOnAnimation();
    }

    /** Whether the seek bar was held last frame, and the tenth of the reel it was on then. */
    private boolean held;
    private int heldTenth = -1;

    /**
     * Haptics while the seek bar is dragged (Seek bar haptics): a soft tap as it's taken, a light
     * tick at each tenth of the reel passed, a firmer one at its start and its end, and a release
     * tap as it's let go.
     */
    private void feel(SeekBar seekBar, boolean dragged, float p) {
        int tenth = Math.round(p * 10f);
        boolean on = LiquidGlassNavBarPatch.REELS_SEEK_HAPTICS.get();
        if (dragged && !held) {
            if (on) seekBar.performHapticFeedback(Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                    ? HapticFeedbackConstants.GESTURE_START : HapticFeedbackConstants.VIRTUAL_KEY);
        } else if (dragged && tenth != heldTenth) {
            boolean end = tenth == 0 || tenth == 10;
            if (on) seekBar.performHapticFeedback(end
                    ? (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R ? HapticFeedbackConstants.CONFIRM : HapticFeedbackConstants.VIRTUAL_KEY)
                    : Build.VERSION.SDK_INT >= 34 ? HapticFeedbackConstants.SEGMENT_FREQUENT_TICK : HapticFeedbackConstants.CLOCK_TICK);
        } else if (!dragged && held) {
            if (on) seekBar.performHapticFeedback(Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                    ? HapticFeedbackConstants.GESTURE_END : HapticFeedbackConstants.VIRTUAL_KEY_RELEASE);
        }
        held = dragged;
        heldTenth = dragged ? tenth : -1;
    }

    /**
     * Moves the drawn progress on towards Instagram's. Instagram moves its seek bar in steps a few
     * frames apart, and drawn as is the fill jerked along: between steps it runs on at the speed
     * of the last ones, never past where the next step is due, and eases onto each new one.
     * A jump (a seek, the reel starting over) and a drag are followed at once.
     *
     * @return whether the drawn progress still moves
     */
    private boolean stepProgress(float p, long now, float dt, boolean dragged) {
        if (p != reported) {
            float gap = now - reportedAt;
            float step = p - reported;
            boolean jump = reported < 0f || step < 0f || step > 0.05f || gap <= 0f || gap > 1000f
                    || swapped;
            rate = jump ? 0f : step / gap;
            if (!jump) interval = gap;
            reported = p;
            reportedAt = now;
            if (jump || dragged) {
                boolean differs = progress != p;
                progress = p;
                return differs;
            }
        }
        if (dragged) {
            rate = 0f;
            boolean differs = progress != p;
            progress = p;
            return differs;
        }
        // Where it should be now, at most a step and a half past the last one reported, and never
        // back: a step a little behind where the glide got to waits for the reel to catch up.
        float ahead = Math.min(now - reportedAt, interval * 1.5f) * rate;
        float target = Math.max(progress, Math.min(1f, reported + ahead));
        float before = progress;
        float k = 1f - (float) Math.pow(0.6, Math.max(dt, 0f) * 60f);
        progress += (target - progress) * k;
        if (Math.abs(target - progress) < 0.0002f) progress = target;
        return progress != before || rate > 0f && now - reportedAt < interval * 1.5f;
    }

    /** Turns Instagram's own drawing of {@code seekBar} off (on with {@code on}), keeping its touches. */
    static void hide(SeekBar seekBar, boolean on) {
        int alpha = on ? 0xFF : 0;
        setAlpha(seekBar.getProgressDrawable(), alpha);
        setAlpha(seekBar.getThumb(), alpha);
    }

    private static void setAlpha(Drawable d, int alpha) {
        // Mutated first: the drawable's state may be shared with other seek bars (the feed's).
        if (d != null && d.getAlpha() != alpha) d.mutate().setAlpha(alpha);
    }

    @Override
    public void draw(Canvas canvas) {
        if (shown <= 0f || track.width() <= 0f) return;
        float g = Math.max(0f, grow.value);
        float h = (TRACK_DP + (TRACK_DRAGGED_DP - TRACK_DP) * g) * density;
        bar.set(track.left, track.centerY() - h / 2f, track.right, track.centerY() + h / 2f);
        float thumbX = track.left + track.width() * progress;

        int layer = shown < 1f ? canvas.saveLayerAlpha(null, Math.round(shown * 255)) : canvas.save();
        drawTrack(canvas, thumbX, h);
        if (g > 0.01f) drawLens(canvas, thumbX, g);
        canvas.restoreToCount(layer);
    }

    private void drawTrack(Canvas canvas, float thumbX, float h) {
        float r = h / 2f;
        canvas.drawRoundRect(bar, r, r, base);
        canvas.drawRoundRect(bar, r, r, edge);
        int save = canvas.save();
        canvas.clipRect(bar.left, bar.top, thumbX, bar.bottom);
        canvas.drawRoundRect(bar, r, r, fill);
        canvas.restoreToCount(save);
    }

    private void drawLens(Canvas canvas, float x, float g) {
        float w = LENS_W_DP * density * (0.4f + 0.6f * g);
        float h = LENS_H_DP * density * (0.4f + 0.6f * g);
        float joined = jelly ? stretch.joined() : 0f;
        if (jelly) {
            w *= stretch.stretchX();
            h *= stretch.stretchY();
        }
        // Kept on the strip: at either end the lens would hang off the screen.
        x = Math.max(track.left + w / 2f - h / 2f, Math.min(track.right - w / 2f + h / 2f, x));
        float cy = track.centerY();
        View video = this.video != null ? this.video.get() : null;
        if (video == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || !canvas.isHardwareAccelerated()) {
            float r = h / 2f;
            plainLens.setAlpha(Math.round(0xF2 * g));
            canvas.drawRoundRect(x - w / 2f, cy - r, x + w / 2f, cy + r, r, r, plainLens);
            return;
        }
        float reach = JellyFeel.Seek.LINE * density * joined;
        float pad = LENS_PAD_DP * density + reach / 2f;
        int nw = Math.round(w + pad * 2f);
        int nh = Math.round(h + pad * 2f);
        float nodeLeft = x - nw / 2f;
        float nodeTop = cy - nh / 2f;
        if (lens == null) {
            lens = new RenderNode("GlassSeekLens");
            loop.nodes(lens);
            shader = new RuntimeShader(LENS_SHADER);
            shader.setColorUniform("sdrWhite", Color.WHITE);
            shader.setFloatUniform("dp", density);
        }
        shader.setFloatUniform("box", nw / 2f, nh / 2f, w / 2f, h / 2f);
        // The strip near the lens is part of it while it comes out, goes back in or moves fast.
        shader.setFloatUniform("line", (w + reach) / 2f, (bar.height() + density) / 2f, JellyFeel.Seek.FLOW * density * joined);
        shader.setFloatUniform("bezel", 6f * density);
        shader.setFloatUniform("strength", 4f * density * g);
        shader.setFloatUniform("zoom", 1f + 0.25f * g);
        shader.setFloatUniform("alpha", Math.min(1f, g * 1.4f));
        lens.setRenderEffect(RenderEffect.createRuntimeShaderEffect(shader, "content"));
        lens.setPosition(0, 0, nw, nh);
        RecordingCanvas rc = lens.beginRecording(nw, nh);
        loop.begin();
        try {
            rc.drawColor(Color.BLACK);
            int save = rc.save();
            rc.translate(videoX - nodeLeft, videoY - nodeTop);
            ReelsBlur.drawVideoLayers(rc, video);
            rc.restoreToCount(save);
            // The strip under the lens, magnified with the video.
            rc.translate(-nodeLeft, -nodeTop);
            drawTrack(rc, track.left + track.width() * progress, bar.height());
        } finally {
            loop.end();
            lens.endRecording();
        }
        // Inside the video it recorded, the lens would draw itself until the renderer crashes.
        if (getCallback() instanceof View && !loop.drawIn((View) getCallback())) return;
        int save = canvas.save();
        canvas.translate(nodeLeft, nodeTop);
        canvas.drawRenderNode(lens);
        canvas.restoreToCount(save);
    }

    private SeekBar seekBar() {
        return seek != null ? seek.get() : null;
    }

    /** Lets go of the lens's recording (the strip is taken off the screen). */
    void discard() {
        if (lens != null) lens.discardDisplayList();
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
