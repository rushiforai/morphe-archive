package app.israel.cinema;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.View;
import android.view.WindowInsets;
import java.util.Random;

/** The glass in front of Spotify that the light falls on. It never takes a touch. */
@SuppressLint("ViewConstructor")
final class FxView extends View {
    private static final int NOISE = 180;

    private final Palette palette;
    private final Settings settings;
    private final View player;
    private final boolean withStar;
    private final float density;
    private final Paint light = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private final Paint shade = new Paint();
    private final Paint grain = new Paint();
    private final Paint stripe = new Paint();
    private final Paint intro = Star.stroke(0, 1);
    private final Paint title = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix matrix = new Matrix();
    private final int[] here = new int[2];
    private final int[] there = new int[2];
    private final Random random = new Random();
    private Director director;
    private boolean playing;
    private int topInset;

    private Shader vignette;
    private Shader flash;
    private Shader glow;
    private Shader core;
    private Shader line;
    private Shader sweep;
    private Shader stripes;
    private final Shader noise;
    private Bitmap[] rings;
    private Bitmap star;
    private float starAngle;
    private float starOpacity;
    private float starScale = 1;

    /** {@code withStar}: the star floats here, in front of pages that nothing shows through. */
    FxView(Context context, Palette palette, Settings settings, View player, boolean withStar) {
        super(context);
        this.palette = palette;
        this.settings = settings;
        this.player = player;
        this.withStar = withStar;
        density = getResources().getDisplayMetrics().density;
        // Added light, like the desktop theme's screen blending.
        light.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
        noise = new BitmapShader(noise(), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
        grain.setShader(noise);
        title.setTypeface(Typeface.create("sans-serif-condensed", Typeface.BOLD));
        title.setTextAlign(Paint.Align.CENTER);
        title.setLetterSpacing(0.42f);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
    }

    void attach(Director director) {
        this.director = director;
    }

    boolean withStar() {
        return withStar;
    }

    void setStar(float angle, float opacity, float scale) {
        starAngle = angle;
        starOpacity = opacity;
        starScale = scale;
    }

    void setPlaying(boolean playing) {
        this.playing = playing;
    }

    private static Bitmap noise() {
        int[] pixels = new int[NOISE * NOISE];
        Random random = new Random(5);
        for (int i = 0; i < pixels.length; i++) {
            pixels[i] = random.nextInt(110) << 24 | (random.nextBoolean() ? 0xFFFFFF : 0);
        }
        return Bitmap.createBitmap(pixels, NOISE, NOISE, Bitmap.Config.ARGB_8888);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        if (w == 0 || h == 0) return;
        vignette = new RadialGradient(0, 0, 1, new int[] {0, 0, 0xD9000000}, new float[] {0, .45f, 1}, Shader.TileMode.CLAMP);
        place(vignette, w / 2f, h / 2f, w * .78f, h * .78f);
        int accent = palette.accent;
        int bright = palette.bright;
        flash = new RadialGradient(0, 0, 1, new int[] {Palette.alpha(palette.hi, .55f), Palette.alpha(accent, .22f),
                Palette.alpha(accent, 0)}, new float[] {0, .45f, .9f}, Shader.TileMode.CLAMP);
        place(flash, w / 2f, h / 2f, w * .85f, h * .5f);
        glow = new RadialGradient(0, 0, 1, new int[] {Palette.alpha(accent, .6f), Palette.alpha(accent, .2f),
                Palette.alpha(accent, 0)}, new float[] {0, .45f, 1}, Shader.TileMode.CLAMP);
        core = new RadialGradient(0, 0, 1, new int[] {0xD9FFFFFF, Palette.alpha(bright, .35f), Palette.alpha(bright, 0)},
                new float[] {0, .25f, .65f}, Shader.TileMode.CLAMP);
        line = new LinearGradient(-1, 0, 1, 0, new int[] {Palette.alpha(accent, 0), Palette.alpha(accent, .5f), bright,
                0xFFFFFFFF, bright, Palette.alpha(accent, .5f), Palette.alpha(accent, 0)},
                new float[] {0, .2f, .42f, .5f, .58f, .8f, 1}, Shader.TileMode.CLAMP);
        sweep = new LinearGradient(-1, 0, 1, 0, new int[] {Palette.alpha(bright, 0), Palette.alpha(bright, .18f), 0x52FFFFFF,
                Palette.alpha(bright, .18f), Palette.alpha(bright, 0)}, new float[] {0, .4f, .5f, .6f, 1}, Shader.TileMode.CLAMP);
        stripes = new LinearGradient(0, 0, w, 0, new int[] {Palette.alpha(accent, 0), accent, palette.hi, accent,
                Palette.alpha(accent, 0)}, new float[] {0, .2f, .5f, .8f, 1}, Shader.TileMode.CLAMP);
        int size = Math.max(64, Math.round(Math.min(w, h) * .66f));
        Star.paint(this, () -> new Bitmap[] {Star.ring(size, palette.bright, accent), Star.ring(size, palette.hi, accent)},
                painted -> rings = painted);
        if (withStar) {
            Star.paint(this, () -> Star.backdrop(Math.min(Star.backdropSize(w, h), 1200), palette), painted -> {
                star = painted;
                invalidate();
            });
        }
    }

    private void place(Shader shader, float x, float y, float rx, float ry) {
        matrix.setScale(rx, ry);
        matrix.postTranslate(x, y);
        shader.setLocalMatrix(matrix);
    }

    private static int byteOf(float alpha) {
        return Math.round(Math.max(0, Math.min(1, alpha)) * 255);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (director == null || vignette == null) return;
        long now = SystemClock.uptimeMillis();
        int w = getWidth();
        int h = getHeight();

        Track track = director.track("vignette");
        float rest = settings.hardHit ? 0.35f * settings.fxIntensity : 0;
        float dark = track == null ? rest : track.value(0, now, rest);
        if (dark > 0) {
            shade.setShader(vignette);
            shade.setAlpha(byteOf(dark));
            canvas.drawRect(0, 0, w, h, shade);
        }
        if (settings.hardHit && settings.grain) {
            if (playing) {
                matrix.setTranslate(random.nextInt(NOISE), random.nextInt(NOISE));
                noise.setLocalMatrix(matrix);
            }
            grain.setAlpha(byteOf(0.10f * settings.fxIntensity));
            canvas.drawRect(0, 0, w, h, grain);
        }

        if (star != null && settings.star) {
            // Added light at under half strength, so the text it passes over stays readable.
            light.setShader(null);
            light.setAlpha(byteOf(starOpacity * .45f));
            Star.draw(canvas, star, matrix, light, w, h, settings.starSize * starScale, starAngle);
        }
        drawStripes(canvas, now, w);

        track = director.track("flash");
        if (track != null) {
            light.setShader(flash);
            light.setAlpha(byteOf(track.value(0, now, 0)));
            canvas.drawRect(0, 0, w, h, light);
        }
        track = director.track("sweep");
        if (track != null) drawSweep(canvas, track, now, w, h);
        drawRing(canvas, director.track("ring0"), 0, now, w, h);
        drawRing(canvas, director.track("ring1"), 1, now, w, h);
        track = director.track("core");
        if (track != null) {
            float radius = Math.min(w, h) * .2f * track.value(1, now, 0);
            if (radius > 0) {
                place(core, w / 2f, h / 2f, radius, radius);
                light.setShader(core);
                light.setAlpha(byteOf(track.value(0, now, 0)));
                canvas.drawCircle(w / 2f, h / 2f, radius, light);
            }
        }
        track = director.track("flare");
        if (track != null) drawFlare(canvas, track, now, w, h);
        track = director.track("bars");
        if (track != null) drawBars(canvas, track.value(0, now, 0), w, h);
        track = director.track("intro");
        if (track != null) drawIntro(canvas, track.value(0, now, 1), w, h);
    }

    /** The flag's two stripes: one under the status bar, one along the top of the mini player. */
    private void drawStripes(Canvas canvas, long now, int w) {
        WindowInsets insets = getRootWindowInsets();
        if (insets != null) topInset = insets.getInsets(WindowInsets.Type.statusBars()).top;
        Track track = director.track("stripe");
        float alpha = track == null ? .85f : track.value(0, now, .85f);
        float thickness = 1.6f * density * (track == null ? 1 : track.value(1, now, 1));
        stripe.setShader(stripes);
        stripe.setAlpha(byteOf(alpha));
        canvas.drawRect(0, topInset, w, topInset + thickness, stripe);
        if (player == null || !player.isShown() || player.getHeight() == 0) return;
        getLocationInWindow(here);
        player.getLocationInWindow(there);
        float y = there[1] - here[1];
        canvas.drawRect(0, y - thickness, w, y, stripe);
    }

    private void drawSweep(Canvas canvas, Track track, long now, int w, int h) {
        float alpha = track.value(0, now, 0);
        if (alpha <= 0) return;
        light.setShader(sweep);
        light.setAlpha(byteOf(alpha));
        float half = w * .3f;
        canvas.save();
        canvas.translate(w / 2f + w * 1.4f * track.value(1, now, 0), h / 2f);
        canvas.skew(-.32f, 0);
        matrix.setScale(half, 1);
        sweep.setLocalMatrix(matrix);
        canvas.drawRect(-half, -h, half, h, light);
        canvas.restore();
    }

    private void drawRing(Canvas canvas, Track track, int index, long now, int w, int h) {
        if (track == null || rings == null) return;
        float alpha = track.value(0, now, 0);
        if (alpha <= 0) return;
        Bitmap ring = rings[index];
        float scale = track.value(1, now, 1);
        matrix.setTranslate(-ring.getWidth() / 2f, -ring.getHeight() / 2f);
        matrix.postRotate(track.value(2, now, 0));
        matrix.postScale(scale, scale);
        matrix.postTranslate(w / 2f, h / 2f);
        light.setShader(null);
        light.setAlpha(byteOf(alpha));
        canvas.drawBitmap(ring, matrix, light);
    }

    private void drawFlare(Canvas canvas, Track track, long now, int w, int h) {
        float alpha = track.value(0, now, 0);
        if (alpha <= 0) return;
        float half = w * .6f * track.value(1, now, 1);
        float tall = track.value(2, now, 1);
        float y = h / 2f;
        float bloom = 30 * density * Math.max(.4f, tall * .5f);
        place(glow, w / 2f, y, half, bloom);
        light.setShader(glow);
        light.setAlpha(byteOf(alpha));
        canvas.drawRect(0, y - bloom, w, y + bloom, light);
        place(line, w / 2f, y, half, 1);
        light.setShader(line);
        float thick = 1.5f * density * tall;
        canvas.drawRoundRect(w / 2f - half, y - thick, w / 2f + half, y + thick, thick, thick, light);
    }

    private void drawBars(Canvas canvas, float closed, int w, int h) {
        float height = h * .09f * closed;
        shade.setShader(null);
        shade.setColor(0xFF000000);
        canvas.drawRect(0, 0, w, height, shade);
        canvas.drawRect(0, h - height, w, h, shade);
        stripe.setAlpha(byteOf(.8f * closed));
        canvas.drawRect(w * .15f, height - density, w * .85f, height, stripe);
        canvas.drawRect(w * .15f, h - height, w * .85f, h - height + density, stripe);
    }

    private void drawIntro(Canvas canvas, float t, int w, int h) {
        float fade = t < .8f ? 1 : 1 - (t - .8f) / .2f;
        shade.setShader(null);
        shade.setColor(Palette.alpha(palette.ink, .96f * fade));
        canvas.drawRect(0, 0, w, h, shade);
        float s = Math.min(w, h) * .26f / 100;
        float drawn = Director.EASE_OUT.getInterpolation(Math.min(1, t / .5f));
        canvas.save();
        canvas.translate(w / 2f, h * .45f);
        Path shown = new Path();
        PathMeasure measure = new PathMeasure(Star.path(s), false);
        do {
            measure.getSegment(0, measure.getLength() * drawn, shown, true);
        } while (measure.nextContour());
        intro.setStrokeCap(Paint.Cap.ROUND);
        intro.setColor(Palette.alpha(palette.accent, .3f * fade));
        intro.setStrokeWidth(18 * s);
        canvas.drawPath(shown, intro);
        intro.setColor(Palette.alpha(palette.bright, fade));
        intro.setStrokeWidth(6 * s);
        canvas.drawPath(shown, intro);
        float word = Math.max(0, Math.min(1, (t - .28f) / .25f));
        float size = 34 * density;
        title.setTextSize(size);
        title.setColor(Palette.alpha(palette.hi, word * fade));
        // Letter spacing also trails the last letter, so nudge the word back to the middle.
        canvas.drawText("ISRAEL", size * .21f, 100 * s + 46 * density, title);
        canvas.restore();
    }
}
