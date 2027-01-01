package app.voidhack.extension.applemusic.smartplaylist;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BlendMode;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.StaticLayout;
import android.text.TextDirectionHeuristics;
import android.text.TextPaint;
import android.text.TextUtils;

import java.text.BreakIterator;
import java.util.List;

import static android.graphics.Shader.TileMode.CLAMP;
import static android.graphics.Shader.TileMode.REPEAT;

/** Software rendering for both the gallery thumbnails and full-size covers. */
final class SmartPlaylistCoverRenderer {
    private static final int SIZE = 540;
    private static final int BURST = 1890;
    private static final float[] BAR_HEIGHTS = {368.54688f, 338.84375f, 313.1953f, 338.84375f,
            368.54688f, 414.4453f, 465.75f, 414.4453f, 368.54688f};
    private static final float[][] BAR_STOPS = {
            {0, .5f, 1}, {0, .49f, .99f}, {0, .45f, 1}, {0, .49f, .98f}, {0, .59f, .98f},
            {0, .59f, .98f}, {0, .64f, .98f}, {0, .59f, .98f}, {0, .59f, .98f}};
    private static volatile Typeface semibold;

    private final Context context;
    private final Canvas canvas;
    private final int c0, c1, c2, c3;
    private final boolean portrait;
    private final int height;

    private SmartPlaylistCoverRenderer(Context context, Bitmap bitmap, int[] colors) {
        this.context = context;
        canvas = new Canvas(bitmap);
        portrait = bitmap.getHeight() > bitmap.getWidth();
        height = portrait ? 720 : SIZE;
        c0 = colors[0];
        c1 = colors[1];
        c2 = colors[2];
        c3 = colors[3];
    }

    static Bitmap render(Context context, int expression, List<String> hexColors, String title, int sizePx) {
        return renderBitmap(context, expression, hexColors, title, sizePx, sizePx);
    }

    static Bitmap renderPortrait(Context context, int expression, List<String> hexColors, String title,
                                 int widthPx, int heightPx) {
        if (widthPx * 4 != heightPx * 3) throw new IllegalArgumentException("Expected a 3:4 portrait");
        return renderBitmap(context, expression, hexColors, title, widthPx, heightPx);
    }

    private static Bitmap renderBitmap(Context context, int expression, List<String> hexColors, String title,
                                       int widthPx, int heightPx) {
        if (!SmartPlaylistCoverPalette.isValidExpression(expression)) {
            throw new IllegalArgumentException("Invalid cover expression");
        }
        int[] colors = SmartPlaylistCoverPalette.parseArgb(hexColors);
        Bitmap result = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888);
        boolean complete = false;
        try {
            SmartPlaylistCoverRenderer renderer = new SmartPlaylistCoverRenderer(context, result, colors);
            renderer.draw(expression, title, widthPx);
            complete = true;
            return result;
        } finally {
            if (!complete) result.recycle();
        }
    }

    static List<String> extractTrackPalette(Object songMediaEntity) {
        if (songMediaEntity == null) return null;
        try {
            Class<?> type = songMediaEntity.getClass();
            Object background = type.getMethod("getArtworkBGColor").invoke(songMediaEntity);
            Object joe = type.getMethod("getArtworkJoeColors").invoke(songMediaEntity);
            int[] colors;
            if (joe instanceof String[]) {
                String[] swatches = (String[]) joe;
                if (swatches.length < 3) return null;
                colors = new int[]{swatch(swatches[0]), swatch(swatches[1]), swatch(swatches[2])};
            } else if (joe instanceof int[] && ((int[]) joe).length >= 3) {
                colors = (int[]) joe;
            } else {
                return null;
            }
            return SmartPlaylistCoverPalette.fromArtworkColors(swatch(background), colors);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            return null;
        }
    }

    private static int swatch(Object color) {
        if (color instanceof Integer) return (Integer) color;
        String hex = (String) color;
        return SmartPlaylistCoverPalette.parseArgb(hex.startsWith("#") ? hex : "#" + hex);
    }

    private void draw(int expression, String title, int sizePx) {
        float scale = sizePx / (float) SIZE;
        int saved = canvas.save();
        float designScale = expression == 9 ? sizePx / (float) BURST : scale;
        canvas.scale(designScale, designScale);
        switch (expression) {
            case 1: corners(); break;
            case 2: oval(); break;
            case 3: halves(); break;
            case 4: bars(); break;
            case 5: sweep(); break;
            case 6: sphere(); break;
            case 7: ribbons(); break;
            case 8: dots(); break;
            case 9: burst(); break;
        }
        canvas.restoreToCount(saved);
        if (portrait && SmartPlaylistCoverPalette.usesDarkText(expression)) {
            // The native floating controls use white glyphs even over a light cover.
            canvas.drawRect(0, 0, SIZE * scale, 150 * scale, paint(new LinearGradient(0, 0, 0, 150 * scale,
                    new int[]{0x69000000, 0x63000000, 0}, new float[]{0, .72f, 1}, CLAMP)));
        }
        if (!TextUtils.isEmpty(title)) drawTitle(expression, title, scale);
    }

    private static Paint paint(Shader shader) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        paint.setShader(shader);
        return paint;
    }

    private static Paint solid(int color) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(color);
        return paint;
    }

    private void fill(Shader shader) {
        canvas.drawRect(0, 0, SIZE, height, paint(shader));
    }

    private static RadialGradient radial(float x, float y, float radius, int[] colors, float... stops) {
        return new RadialGradient(x, y, radius, colors, stops.length == 0 ? null : stops, CLAMP);
    }

    private void corners() {
        canvas.drawColor(c0);
        float diagonal = (float) (SIZE / Math.sqrt(2));
        fill(new LinearGradient(SIZE, height, -diagonal, diagonal,
                new int[]{c3, c0}, new float[]{.1f, 1}, REPEAT));
        fill(radial(SIZE, height, SIZE, new int[]{c3, c3, 0}, 0, .1f, 1));
        fill(radial(0, height, SIZE, new int[]{c1, 0, 0}, 0, .9f, 1));
        fill(radial(SIZE, 0, height, new int[]{c1, 0, 0}, 0, .9f, 1));
        fill(radial(0, 0, height, new int[]{c0, 0}));
    }

    // The host packs the low byte of alpha * factor, without percentage conversion.
    private static int scaledAlpha(int color, int factor) {
        return (color & 0xffffff) | ((Color.alpha(color) * factor) << 24);
    }

    private void oval() {
        fill(new LinearGradient(0, 0, SIZE, height, new int[]{c3, c3, c0, c0},
                new float[]{0, .25f, .75f, 1}, CLAMP));
        // Keep the tilted disc circular in its own coordinate space, below the floating controls.
        int offset = portrait ? 136 : 0;
        canvas.translate(0, offset);
        int layer = canvas.saveLayer(0, -offset, SIZE, height - offset, null);
        canvas.save();
        canvas.rotate(-30, 270, 270);
        canvas.drawOval(-126.89845f, 81, 666.89845f, 459, solid(Color.BLACK));
        canvas.restore();
        int a = scaledAlpha(c3, 80), b = scaledAlpha(c3, 50);
        Paint sweep = paint(new SweepGradient(270, 270,
                new int[]{c2, c2, c3, c3, c0, c0, c3, c3, c2, c2, c3, a, b, b, a, c3, c2, c2},
                new float[]{0, .02f, .08f, .14f, .31f, .34f, .41f, .43f, .48f, .53f, .57f,
                        .62f, .81f, .84f, .91f, .93f, .98f, 1}));
        sweep.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        canvas.drawRect(0, -offset, SIZE, height - offset, sweep);
        canvas.restoreToCount(layer);

        canvas.save();
        canvas.rotate(-30, 270, 270);
        Paint shadow = solid(scaledAlpha(c3, 55));
        shadow.setMaskFilter(new BlurMaskFilter(170, BlurMaskFilter.Blur.NORMAL));
        canvas.drawOval(142.425f, 209.925f, 397.575f, 330.075f, shadow);
        canvas.drawOval(142.425f, 209.925f, 397.575f, 330.075f, solid(c0));
        canvas.drawRect(0, 0, SIZE, SIZE, paint(radial(270, 0, 270, new int[]{c3, 0})));
        canvas.restore();
    }

    private void topFade(int transparent) {
        canvas.drawRect(0, 0, SIZE, height / 2, paint(new LinearGradient(0, 0, 0, height / 2, c0, transparent, CLAMP)));
    }

    private void halves() {
        canvas.drawColor(c3);
        canvas.drawRect(0, 0, 270, height, paint(new LinearGradient(0, 0, 0, height,
                new int[]{c0, c0, c1, c2, c1, c1}, new float[]{0, .16f, .31f, .5f, .8f, 1}, REPEAT)));
        canvas.drawRect(270, 0, SIZE, height, paint(new LinearGradient(0, 0, 0, height,
                new int[]{c1, c1, c2, c1, c0, c0}, new float[]{0, .2f, .5f, .69f, .84f, 1}, REPEAT)));
        topFade(0);
    }

    private void bars() {
        canvas.drawColor(c3);
        int[] colors = {c0, c1, 0};
        for (int i = 0; i < BAR_HEIGHTS.length; i++) {
            float top = height - BAR_HEIGHTS[i] * height / SIZE;
            Paint bar = paint(new LinearGradient(0, height, 0, top, colors, BAR_STOPS[i], REPEAT));
            canvas.drawRect(i * 60, top, (i + 1) * 60, height, bar);
        }
    }

    private void sweep() {
        SweepGradient gradient = new SweepGradient(270, height / 2, new int[]{c0, c2, c3, c0, c2, c3},
                new float[]{0, .245f, .4987f, .4989f, .7499f, .99999f});
        Matrix rotation = new Matrix();
        rotation.setRotate(-44.44f, 270, height / 2);
        gradient.setLocalMatrix(rotation);
        fill(gradient);
        topFade(0);
    }

    private void sphere() {
        fill(new LinearGradient(0, 0, 0, height, new int[]{c3, c0, c1}, new float[]{0, .7f, 1}, REPEAT));
        canvas.translate(0, (height - SIZE) / 2f);
        int clear = c3 & 0xffffff;
        if (Build.VERSION.SDK_INT >= 31) {
            long dark = Color.pack(c3), light = Color.pack(c0), transparent = Color.pack(clear);
            canvas.drawCircle(270, 270, 270, paint(new RadialGradient(270, 490, 10, 270, 270, 255,
                    new long[]{dark, dark, transparent}, new float[]{0, .8f, 1}, CLAMP)));
            canvas.drawCircle(270, 270, 270, paint(new RadialGradient(270, 490, 10, 270, 270, 255,
                    new long[]{light, light, transparent, transparent}, new float[]{0, .45f, .8f, 1}, CLAMP)));
        } else {
            canvas.drawCircle(270, 270, 270, paint(radial(270, 270, 242, new int[]{c3, c3, clear}, 0, .75f, 1)));
            canvas.drawCircle(270, 318, 205, solid(c3));
            canvas.drawOval(0, 150, SIZE, 510, paint(radial(270, 330, 180,
                    new int[]{c0, c0, c0 & 0xffffff}, 0, .35f, 1)));
            canvas.drawCircle(270, 387.5f, 121.5f, solid(c0));
        }
    }

    private Drawable drawable(String name) {
        try {
            int id = context.getResources().getIdentifier(name, "drawable", context.getPackageName());
            return id == 0 ? null : context.getDrawable(id);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private void ribbons() {
        int[] colors = {c0, c0, c1, c3};
        fill(new LinearGradient(0, 0, SIZE, height, colors, new float[]{0, .19f, .69f, 1}, REPEAT));
        Drawable mask = drawable("expression8_mask");
        if (mask != null) {
            int layer = canvas.saveLayer(0, 0, SIZE, height, null);
            mask.setBounds(0, 0, SIZE, height);
            mask.draw(canvas);
            Paint gradient = paint(new LinearGradient(0, 0, SIZE, height, colors,
                    new float[]{0, .15f, .39f, 1}, REPEAT));
            gradient.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
            canvas.drawRect(0, 0, SIZE, height, gradient);
            canvas.restoreToCount(layer);
        }
        topFade(c0 & 0xffffff);
    }

    private void dots() {
        canvas.drawColor(c3);
        fill(new LinearGradient(SIZE, height, 0, 0, new int[]{c0, c0, c2, scaledAlpha(c3, 90), c3},
                new float[]{0, .2f, .5f, .75f, 1}, REPEAT));
        fill(new LinearGradient(0, 0, 0, height, new int[]{c3, 0}, new float[]{.04f, .5f}, REPEAT));
        int layer = canvas.saveLayer(0, 0, SIZE, height, null);
        canvas.drawColor(c3);
        Paint clear = solid(Color.WHITE);
        clear.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
        canvas.translate(0, (height - SIZE) / 2f);
        for (int x = 90; x < SIZE; x += 180) {
            for (int y = 90; y < SIZE; y += 180) canvas.drawCircle(x, y, 90, clear);
        }
        canvas.restoreToCount(layer);
    }

    private void burst() {
        float half = BURST / 2f;
        int bottom = portrait ? BURST * 4 / 3 : BURST;
        float centerY = bottom / 2f;
        float diagonal = (float) Math.hypot(BURST, bottom);
        canvas.drawRect(0, 0, BURST, bottom,
                paint(radial(0, 0, diagonal, new int[]{c3, c3, c0}, 0, .52f, 1)));
        Paint disk = paint(radial(BURST, bottom, BURST, new int[]{c0, c3, c3}, 0, .751f, 1));
        disk.setMaskFilter(new BlurMaskFilter(140, BlurMaskFilter.Blur.NORMAL));
        canvas.drawCircle(half, centerY, half, disk);
        canvas.drawRect(0, 0, BURST, bottom, paint(radial(BURST, centerY, half, new int[]{c2, 0})));

        boolean modern = !portrait && Build.VERSION.SDK_INT >= 31 && drawBurstVector();
        if (modern) {
            Paint halo = paint(radial(half, half, half, new int[]{Color.WHITE, 0}));
            halo.setAlpha(128);
            halo.setBlendMode(BlendMode.SOFT_LIGHT);
            canvas.drawCircle(half, half, half, halo);
            softRing(50, 128);
            Paint center = paint(radial(half, half, half, new int[]{Color.WHITE, 0, 0}));
            center.setAlpha(51);
            center.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.OVERLAY));
            canvas.drawCircle(half, half, half / 2, center);
        } else {
            drawBurstImage("expression9_burst_layer1", 94);
            drawBurstImage("expression9_burst_layer2", 255);
            drawBurstImage("expression9_burst_layer3", 255);
        }
        float radius = 393f * bottom / SIZE;
        Paint lowerLeft = paint(radial(0, radius, radius, new int[]{c1, 0}));
        lowerLeft.setMaskFilter(new BlurMaskFilter(87.5f, BlurMaskFilter.Blur.NORMAL));
        canvas.drawCircle(0, radius, radius, lowerLeft);
        if (modern || !drawBurstImage("expression9_top_ring", 255)) softRing(160, 26);
        // The bundled portrait PNGs supply the glow. The vector adds the fine rays.
        if (portrait) drawBurstVector();

        Paint top = paint(radial(half, 0, BURST, new int[]{c3, 0, 0}, 0, .551f, 1));
        if (Build.VERSION.SDK_INT >= 29) top.setBlendMode(BlendMode.MULTIPLY);
        canvas.drawRect(0, 0, BURST, bottom, top);
    }

    private void softRing(float width, int alpha) {
        Paint ring = solid(Color.WHITE);
        ring.setAlpha(alpha);
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(width);
        ring.setMaskFilter(new BlurMaskFilter(175, BlurMaskFilter.Blur.NORMAL));
        ring.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.OVERLAY));
        canvas.drawCircle(BURST / 2f, portrait ? BURST * 2 / 3f : BURST / 2f, (BURST - width) / 2, ring);
    }

    private boolean drawBurstVector() {
        Drawable vector = drawable("burst_layer_1");
        if (vector == null) return false;
        int size = canvas.getWidth();
        Bitmap mask = Bitmap.createBitmap(size, size, Bitmap.Config.ALPHA_8);
        try {
            vector.setBounds(0, 0, size, size);
            vector.draw(new Canvas(mask));
            Paint rays = solid(Color.WHITE);
            if (portrait) rays.setAlpha(115);
            else rays.setMaskFilter(new BlurMaskFilter(52.5f, BlurMaskFilter.Blur.NORMAL));
            rays.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.OVERLAY));
            int inset = portrait ? -BURST / 6 : 0;
            canvas.drawBitmap(mask, null, new Rect(inset, 0, BURST - inset, BURST - 2 * inset), rays);
            return true;
        } catch (RuntimeException ignored) {
            return false;
        } finally {
            mask.recycle();
        }
    }

    // The legacy PNGs are 2160px at default density. Never let Resources upscale them for the display.
    private boolean drawBurstImage(String name, int alpha) {
        Bitmap layer = null;
        try {
            Resources resources = context.getResources();
            int id = portrait ? resources.getIdentifier(name + "_3x4", "drawable", context.getPackageName()) : 0;
            if (id == 0) id = resources.getIdentifier(name + "_1x1", "drawable", context.getPackageName());
            if (id == 0) return false;
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inScaled = false;
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeResource(resources, id, options);
            options.inJustDecodeBounds = false;
            options.inSampleSize = Math.max(1, Integer.highestOneBit(options.outWidth / canvas.getWidth()));
            layer = BitmapFactory.decodeResource(resources, id, options);
            if (layer == null) return false;
            Paint image = new Paint(Paint.FILTER_BITMAP_FLAG);
            image.setAlpha(alpha);
            if (Build.VERSION.SDK_INT >= 29 && name.contains("layer1")) {
                image.setBlendMode(BlendMode.HARD_LIGHT);
            } else if (Build.VERSION.SDK_INT >= 29 && name.contains("layer2")) {
                image.setBlendMode(BlendMode.SOFT_LIGHT);
            } else {
                image.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.OVERLAY));
            }
            canvas.drawBitmap(layer, null, new Rect(0, 0, BURST, portrait ? BURST * 4 / 3 : BURST), image);
            return true;
        } catch (RuntimeException ignored) {
            return false;
        } finally {
            if (layer != null) layer.recycle();
        }
    }

    private Typeface titleFont() {
        Typeface font = semibold;
        if (font != null) return font;
        try {
            Resources resources = context.getResources();
            int id = resources.getIdentifier("semibold", "font", context.getPackageName());
            if (id != 0) font = resources.getFont(id);
        } catch (RuntimeException ignored) {
            // Resource names may differ across host versions.
        }
        if (font == null) font = Typeface.create("sans-serif-medium", Typeface.BOLD);
        semibold = font;
        return font;
    }

    private void drawTitle(int expression, String title, float scale) {
        int width = Math.max(1, Math.round((SIZE - 82) * scale));
        float top = portrait ? 142 : 34;
        float height = (portrait ? 300 : SIZE - 34 - 41) * scale;
        TextPaint text = new TextPaint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        text.setTypeface(titleFont());
        text.setColor(SmartPlaylistCoverPalette.usesDarkText(expression) ? Color.BLACK : Color.WHITE);
        text.setLetterSpacing(-.034f);
        text.setTextSize(66 * scale);

        // Measure unbreakable runs only, so a long sentence can still wrap at full size.
        BreakIterator breaks = BreakIterator.getLineInstance();
        breaks.setText(title);
        int start = breaks.first();
        for (int end = breaks.next(); end != BreakIterator.DONE; start = end, end = breaks.next()) {
            int stop = end;
            while (stop > start && Character.isWhitespace(title.charAt(stop - 1))) stop--;
            while (text.getTextSize() > 48 * scale && text.measureText(title, start, stop) > width) {
                text.setTextSize(Math.max(48 * scale, text.getTextSize() - 2 * scale));
            }
        }

        StaticLayout layout = titleLayout(title, text, width, portrait ? 4 : 8);
        int lines = layout.getLineCount();
        while (lines > 1 && layout.getLineBottom(lines - 1) > height) lines--;
        if (lines < layout.getLineCount()) layout = titleLayout(title, text, width, lines);
        canvas.translate(41 * scale, top * scale);
        canvas.clipRect(0, 0, width, height);
        layout.draw(canvas);
    }

    private static StaticLayout titleLayout(String title, TextPaint text, int width, int lines) {
        return StaticLayout.Builder.obtain(title, 0, title.length(), text, width)
                .setTextDirection(TextDirectionHeuristics.ANYRTL_LTR)
                .setLineSpacing(-10 * text.getTextSize() / 66, 1)
                .setMaxLines(lines)
                .setEllipsize(TextUtils.TruncateAt.END)
                .build();
    }
}
