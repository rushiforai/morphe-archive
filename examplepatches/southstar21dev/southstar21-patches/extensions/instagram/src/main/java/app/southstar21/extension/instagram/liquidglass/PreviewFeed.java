package app.southstar21.extension.instagram.liquidglass;

import static app.southstar21.extension.instagram.liquidglass.NavbarPreview.paused;
import static app.southstar21.extension.instagram.liquidglass.NavbarPreview.backdrop;
import static app.southstar21.extension.instagram.liquidglass.NavbarPreview.BACKDROP_FADE_NS;

import android.annotation.SuppressLint;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;
import app.southstar21.extension.shared.settings.SystemColors;
import app.southstar21.extension.instagram.liquidglass.PreviewDemo.Demo;
import app.southstar21.extension.instagram.liquidglass.PreviewDemo.HeaderScene;

/** The feed behind the preview's bar: a drawn Instagram home, Reels and posters, scrolling under the glass. */
final class PreviewFeed {
    private final NavbarPreview stage;

    PreviewFeed(NavbarPreview stage) {
        this.stage = stage;
    }

    /**
     * Pieces of Instagram's own screens for the Glass studio's previews, so the glass shows over
     * what it covers in the app: photos (drawn landscapes), avatars, the icons and the words.
     * The people and their words are made up.
     */
    static final int IG_HEART = 0, IG_COMMENT = 1, IG_SEND = 2, IG_SAVE = 3, IG_MORE = 4, IG_PLUS = 5,
            IG_LINK = 6, IG_SHARE = 7, IG_DOWNLOAD = 8, IG_MUSIC = 9, IG_CAMERA = 10, IG_SEARCH = 11, IG_ADD = 12;
    static final String[] IG_USERS = {"maya.lens", "the.wanderer", "noor.cooks", "leo_rides", "sam.studio"};
    private static final String[] IG_PLACES = {"Lake Bled", "Algarve, Portugal", "Downtown", "The Dolomites"};
    private static final String[] IG_CAPTIONS = {"Golden hour never misses", "Salt water and slow mornings",
            "City lights after the rain", "Weekend somewhere green"};
    private static final int[][] IG_TONES = {{0xFFF4D3B5, 0xFFC08560}, {0xFFC9DAF0, 0xFF5D80B8},
            {0xFFF6C9D4, 0xFFC25D80}, {0xFFCDE8CF, 0xFF4F9A66}, {0xFFE6DAF6, 0xFF8664C4}};
    private final Paint igPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint igText = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path igPath = new Path();
    private final RectF igRect = new RectF();

    int igInk() {
        return stage.dark ? Color.WHITE : 0xFF000000;
    }

    int igSub() {
        return stage.dark ? 0xFFA8A8A8 : 0xFF737373;
    }

    /** Text at {@code x, y} (baseline), returning where it ends. */
    float igWords(Canvas c, String words, float x, float y, float sizeDp, int color, boolean bold) {
        igText.setTextSize(sizeDp * stage.density);
        igText.setColor(color);
        igText.setTypeface(bold ? Typeface.create("sans-serif-medium", Typeface.BOLD) : Typeface.DEFAULT);
        c.drawText(words, x, y, igText);
        return x + igText.measureText(words);
    }

    /** Someone's round picture: a soft background and a head and shoulders. */
    void igAvatar(Canvas c, float cx, float cy, float r, int seed) {
        int[] tone = IG_TONES[Math.floorMod(seed, IG_TONES.length)];
        int save = c.save();
        igPath.reset();
        igPath.addCircle(cx, cy, r, Path.Direction.CW);
        c.clipPath(igPath);
        igPaint.setShader(null);
        igPaint.setStyle(Paint.Style.FILL);
        igPaint.setColor(tone[0]);
        c.drawCircle(cx, cy, r, igPaint);
        igPaint.setColor(tone[1]);
        c.drawCircle(cx, cy - r * 0.16f, r * 0.38f, igPaint);
        igRect.set(cx - r * 0.78f, cy + r * 0.34f, cx + r * 0.78f, cy + r * 1.5f);
        c.drawOval(igRect, igPaint);
        c.restoreToCount(save);
    }

    /** The colorful ring of someone with a new story. */
    private void igStoryRing(Canvas c, float cx, float cy, float r, float width) {
        igPaint.setStyle(Paint.Style.STROKE);
        igPaint.setStrokeWidth(width);
        igPaint.setShader(new LinearGradient(cx - r, cy + r, cx + r, cy - r,
                new int[]{0xFFFEDA75, 0xFFFA7E1E, 0xFFD62976, 0xFF962FBF}, null, Shader.TileMode.CLAMP));
        c.drawCircle(cx, cy, r, igPaint);
        igPaint.setShader(null);
        igPaint.setStyle(Paint.Style.FILL);
    }

    /** One of Instagram's line icons, {@code size} wide with its top left at {@code x, y}. */
    void igIcon(Canvas c, int kind, float x, float y, float size, int color) {
        int save = c.save();
        c.translate(x, y);
        float s = size / 24f;
        c.scale(s, s);
        Paint p = igPaint;
        p.setShader(null);
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.9f);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        Path path = igPath;
        path.reset();
        switch (kind) {
            case IG_HEART:
                TabGlyphs.heart(path);
                c.drawPath(path, p);
                break;
            case IG_COMMENT:
                path.moveTo(20.6f, 15.9f);
                path.arcTo(new RectF(2.8f, 2.8f, 21.2f, 21.2f), 25f, -295f, false);
                path.lineTo(3.2f, 21f);
                path.close();
                c.drawPath(path, p);
                break;
            case IG_SEND:
                path.moveTo(21.5f, 2.5f);
                path.lineTo(2.5f, 9.5f);
                path.lineTo(10f, 13.5f);
                path.lineTo(13.8f, 21.2f);
                path.close();
                c.drawPath(path, p);
                c.drawLine(10f, 13.5f, 21.5f, 2.5f, p);
                break;
            case IG_SAVE:
                path.moveTo(5.5f, 3f);
                path.lineTo(18.5f, 3f);
                path.lineTo(18.5f, 21f);
                path.lineTo(12f, 15.5f);
                path.lineTo(5.5f, 21f);
                path.close();
                c.drawPath(path, p);
                break;
            case IG_MORE:
                p.setStyle(Paint.Style.FILL);
                for (int i = 0; i < 3; i++) c.drawCircle(5f + i * 7f, 12f, 1.7f, p);
                break;
            case IG_PLUS:
                c.drawLine(12f, 5f, 12f, 19f, p);
                c.drawLine(5f, 12f, 19f, 12f, p);
                break;
            case IG_ADD:
                c.drawCircle(12f, 12f, 9f, p);
                c.drawLine(12f, 7.5f, 12f, 16.5f, p);
                c.drawLine(7.5f, 12f, 16.5f, 12f, p);
                break;
            case IG_LINK:
                c.rotate(-45f, 12f, 12f);
                RectF a = new RectF(2.5f, 8.5f, 13f, 15.5f), b = new RectF(11f, 8.5f, 21.5f, 15.5f);
                c.drawRoundRect(a, 3.5f, 3.5f, p);
                c.drawRoundRect(b, 3.5f, 3.5f, p);
                break;
            case IG_SHARE:
                c.drawLine(12f, 3f, 12f, 15f, p);
                path.moveTo(7.5f, 7.5f);
                path.lineTo(12f, 3f);
                path.lineTo(16.5f, 7.5f);
                c.drawPath(path, p);
                path.reset();
                path.moveTo(6f, 11f);
                path.lineTo(4.5f, 11f);
                path.lineTo(4.5f, 21f);
                path.lineTo(19.5f, 21f);
                path.lineTo(19.5f, 11f);
                path.lineTo(18f, 11f);
                c.drawPath(path, p);
                break;
            case IG_DOWNLOAD:
                c.drawLine(12f, 3f, 12f, 15.5f, p);
                path.moveTo(7f, 11f);
                path.lineTo(12f, 16f);
                path.lineTo(17f, 11f);
                c.drawPath(path, p);
                c.drawLine(4.5f, 20.5f, 19.5f, 20.5f, p);
                break;
            case IG_MUSIC:
                path.moveTo(9f, 17.5f);
                path.lineTo(9f, 5.5f);
                path.lineTo(19f, 3.5f);
                path.lineTo(19f, 15.5f);
                c.drawPath(path, p);
                p.setStyle(Paint.Style.FILL);
                c.drawCircle(6.8f, 17.5f, 2.4f, p);
                c.drawCircle(16.8f, 15.5f, 2.4f, p);
                break;
            case IG_CAMERA:
                c.drawRoundRect(new RectF(2.5f, 6f, 21.5f, 20f), 4f, 4f, p);
                c.drawCircle(12f, 13f, 3.8f, p);
                c.drawLine(8.5f, 3.8f, 15.5f, 3.8f, p);
                break;
            default:
                c.drawCircle(10.5f, 10.5f, 6.8f, p);
                c.drawLine(15.6f, 15.6f, 20.5f, 20.5f, p);
                break;
        }
        p.setStyle(Paint.Style.FILL);
        c.restoreToCount(save);
    }

    /** A photo: one of four drawn landscapes, filling {@code w x h} at {@code left, top}. */
    private void igPhoto(Canvas c, float left, float top, float w, float h, int variant) {
        int save = c.save();
        c.clipRect(left, top, left + w, top + h);
        c.translate(left, top);
        Paint p = igPaint;
        p.setStyle(Paint.Style.FILL);
        switch (Math.floorMod(variant, 4)) {
            case 0: { // A sunset over mountains and a lake.
                float horizon = h * 0.62f;
                p.setShader(new LinearGradient(0, 0, 0, horizon, new int[]{0xFF2E3A6E, 0xFFE07A5F, 0xFFF6BD60},
                        new float[]{0f, 0.68f, 1f}, Shader.TileMode.CLAMP));
                c.drawRect(0, 0, w, horizon, p);
                p.setShader(new RadialGradient(w * 0.56f, h * 0.36f, h * 0.3f, 0x88FFE7A8, 0x00FFE7A8,
                        Shader.TileMode.CLAMP));
                c.drawCircle(w * 0.56f, h * 0.36f, h * 0.3f, p);
                p.setShader(null);
                p.setColor(0xFFFFEBB8);
                c.drawCircle(w * 0.56f, h * 0.36f, h * 0.07f, p);
                ridge(c, w, horizon, new float[]{0, .44f, .12f, .36f, .25f, .48f, .4f, .3f, .55f, .42f, .7f, .34f, .85f, .46f, 1, .38f},
                        h, 0xFF7A5878);
                ridge(c, w, horizon, new float[]{0, .5f, .18f, .56f, .32f, .47f, .5f, .58f, .68f, .5f, .86f, .57f, 1, .52f},
                        h, 0xFF3E2F4D);
                p.setShader(new LinearGradient(0, horizon, 0, h, 0xFFB57461, 0xFF2A2440, Shader.TileMode.CLAMP));
                c.drawRect(0, horizon, w, h, p);
                p.setShader(null);
                p.setColor(0x55FFE3A0);
                for (int i = 0; i < 6; i++) {
                    float y = horizon + h * (0.03f + i * 0.05f), half = w * (0.12f - i * 0.016f);
                    c.drawRect(w * 0.56f - half, y, w * 0.56f + half, y + h * 0.012f, p);
                }
                break;
            }
            case 1: { // A beach on a clear day.
                p.setShader(new LinearGradient(0, 0, 0, h * 0.5f, 0xFF3F95DA, 0xFFC4E8F8, Shader.TileMode.CLAMP));
                c.drawRect(0, 0, w, h * 0.5f, p);
                p.setShader(null);
                p.setColor(0xCCFFFFFF);
                c.drawOval(new RectF(w * 0.08f, h * 0.12f, w * 0.38f, h * 0.2f), p);
                c.drawOval(new RectF(w * 0.2f, h * 0.08f, w * 0.44f, h * 0.17f), p);
                c.drawOval(new RectF(w * 0.62f, h * 0.22f, w * 0.9f, h * 0.29f), p);
                p.setShader(new LinearGradient(0, h * 0.5f, 0, h * 0.72f, 0xFF16679E, 0xFF35B2C2, Shader.TileMode.CLAMP));
                c.drawRect(0, h * 0.5f, w, h * 0.72f, p);
                p.setShader(new LinearGradient(0, h * 0.72f, 0, h, 0xFFF1DDB2, 0xFFD6B47E, Shader.TileMode.CLAMP));
                c.drawRect(0, h * 0.72f, w, h, p);
                p.setShader(null);
                p.setColor(0xE6FFFFFF);
                igPath.reset();
                igPath.moveTo(0, h * 0.72f);
                for (int i = 0; i <= 8; i++) {
                    igPath.quadTo(w * (i + 0.5f) / 8f, h * (i % 2 == 0 ? 0.75f : 0.735f), w * (i + 1) / 8f, h * 0.725f);
                }
                igPath.lineTo(w, h * 0.705f);
                igPath.lineTo(0, h * 0.705f);
                igPath.close();
                c.drawPath(igPath, p);
                break;
            }
            case 2: { // A city at dusk.
                p.setShader(new LinearGradient(0, 0, 0, h * 0.8f, new int[]{0xFF141A33, 0xFF5B3E7A, 0xFFE98A6B},
                        new float[]{0f, 0.6f, 1f}, Shader.TileMode.CLAMP));
                c.drawRect(0, 0, w, h, p);
                p.setShader(null);
                float[][] towers = {{0, .1f, .55f}, {.09f, .2f, .38f}, {.2f, .28f, .5f}, {.3f, .42f, .28f},
                        {.43f, .52f, .44f}, {.53f, .66f, .2f}, {.67f, .76f, .4f}, {.77f, .9f, .3f}, {.9f, 1f, .5f}};
                for (int i = 0; i < towers.length; i++) {
                    float l = towers[i][0] * w, r = towers[i][1] * w, t = towers[i][2] * h;
                    p.setColor(i % 2 == 0 ? 0xFF1B1828 : 0xFF241F35);
                    c.drawRect(l, t, r, h, p);
                    p.setColor(0xCCFFD27A);
                    for (float y = t + h * 0.03f; y < h * 0.9f; y += h * 0.045f) {
                        for (float x = l + w * 0.015f; x < r - w * 0.02f; x += w * 0.035f) {
                            if (((int) (x * 7 + y * 3 + i * 5)) % 3 != 0) c.drawRect(x, y, x + w * 0.014f, y + h * 0.018f, p);
                        }
                    }
                }
                p.setColor(0xFF0E0C16);
                c.drawRect(0, h * 0.9f, w, h, p);
                break;
            }
            default: { // Green hills and a road.
                p.setShader(new LinearGradient(0, 0, 0, h * 0.56f, 0xFF7FC0EC, 0xFFE6F3FB, Shader.TileMode.CLAMP));
                c.drawRect(0, 0, w, h, p);
                p.setShader(null);
                ridge(c, w, h, new float[]{0, .5f, .2f, .42f, .45f, .5f, .7f, .4f, 1, .47f}, h, 0xFF84C46F);
                ridge(c, w, h, new float[]{0, .66f, .3f, .58f, .6f, .66f, .85f, .6f, 1, .63f}, h, 0xFF4F9A4B);
                p.setColor(0xFFE2D2A6);
                igPath.reset();
                igPath.moveTo(w * 0.44f, h);
                igPath.cubicTo(w * 0.5f, h * 0.85f, w * 0.7f, h * 0.78f, w * 0.6f, h * 0.64f);
                igPath.lineTo(w * 0.63f, h * 0.64f);
                igPath.cubicTo(w * 0.76f, h * 0.78f, w * 0.62f, h * 0.88f, w * 0.66f, h);
                igPath.close();
                c.drawPath(igPath, p);
                break;
            }
        }
        p.setShader(null);
        c.restoreToCount(save);
    }

    /** A ridge through {@code points} (x, y as fractions of w and h), filled down to {@code bottom}. */
    private void ridge(Canvas c, float w, float bottom, float[] points, float h, int color) {
        igPath.reset();
        igPath.moveTo(0, bottom);
        for (int i = 0; i < points.length; i += 2) igPath.lineTo(points[i] * w, points[i + 1] * h);
        igPath.lineTo(w, bottom);
        igPath.close();
        igPaint.setShader(null);
        igPaint.setColor(color);
        c.drawPath(igPath, igPaint);
    }

    /** Instagram's home: the top row (unless a scene has its own), stories, then posts. */
    private void drawInstagramHome(Canvas c, float scroll) {
        float d = stage.density, w = stage.getWidth(), h = stage.getHeight();
        int ink = igInk(), sub = igSub();
        c.drawColor(stage.dark ? Color.BLACK : Color.WHITE);
        float y = 68 * d - scroll;
        float r = 27 * d, cy = y + 16 * d + r;
        String[] names = {"Your story", IG_USERS[0], IG_USERS[1], IG_USERS[2], IG_USERS[3]};
        for (int i = 0; i < names.length; i++) {
            float cx = 18 * d + r + i * 74 * d;
            if (i > 0) igStoryRing(c, cx, cy, r + 4.5f * d, 2.5f * d);
            igAvatar(c, cx, cy, r, i + 4);
            if (i == 0) {
                igPaint.setColor(stage.dark ? Color.BLACK : Color.WHITE);
                c.drawCircle(cx + r * 0.72f, cy + r * 0.72f, 10 * d, igPaint);
                igPaint.setColor(SystemColors.INSTAGRAM_BLUE);
                c.drawCircle(cx + r * 0.72f, cy + r * 0.72f, 8 * d, igPaint);
                igIcon(c, IG_PLUS, cx + r * 0.72f - 6 * d, cy + r * 0.72f - 6 * d, 12 * d, Color.WHITE);
            }
            igText.setTextAlign(Paint.Align.CENTER);
            igWords(c, names[i], cx, cy + r + 19 * d, 11, i == 0 ? sub : ink, false);
            igText.setTextAlign(Paint.Align.LEFT);
        }
        y = cy + r + 34 * d;
        for (int k = 0; y < h; k++) y = igPost(c, k, y, w, ink, sub);
        if (!(stage.scene instanceof HeaderScene)) {
            // Its own top row: the scene's sheet rises over the page, the header stays put.
            igPaint.setColor(stage.dark ? Color.BLACK : Color.WHITE);
            c.drawRect(0, 0, w, 68 * d, igPaint);
            if (!stage.framed) igWords(c, "9:41", 16 * d, 17 * d, 12, ink, true);
            igText.setTextAlign(Paint.Align.CENTER);
            igWords(c, "For you", w / 2f, 55 * d, 19, ink, true);
            igText.setTextAlign(Paint.Align.LEFT);
            igIcon(c, IG_PLUS, 18 * d, 36 * d, 24 * d, ink);
            igIcon(c, IG_HEART, w - 42 * d, 36 * d, 24 * d, ink);
        }
    }

    /** A post from its top: who posted it, the photo, the buttons and the words. Returns its end. */
    private float igPost(Canvas c, int k, float top, float w, int ink, int sub) {
        float d = stage.density;
        int who = Math.floorMod(k, IG_USERS.length);
        igStoryRing(c, 32 * d, top + 27 * d, 18.5f * d, 1.8f * d);
        igAvatar(c, 32 * d, top + 27 * d, 16 * d, who);
        igWords(c, IG_USERS[who], 58 * d, top + 24 * d, 13.5f, ink, true);
        igWords(c, IG_PLACES[Math.floorMod(k, 4)], 58 * d, top + 40 * d, 11.5f, ink, false);
        igIcon(c, IG_MORE, w - 38 * d, top + 15 * d, 24 * d, ink);
        float photoTop = top + 54 * d;
        igPhoto(c, 0, photoTop, w, w * 1.1f, k);
        float ay = photoTop + w * 1.1f + 10 * d;
        igIcon(c, IG_HEART, 12 * d, ay, 26 * d, ink);
        igIcon(c, IG_COMMENT, 50 * d, ay, 26 * d, ink);
        igIcon(c, IG_SEND, 88 * d, ay, 26 * d, ink);
        igIcon(c, IG_SAVE, w - 38 * d, ay, 26 * d, ink);
        float line = ay + 48 * d;
        igWords(c, String.format(java.util.Locale.US, "%,d likes", 1204 + k * 377), 14 * d, line, 13.5f, ink, true);
        line += 20 * d;
        float x = igWords(c, IG_USERS[who], 14 * d, line, 13.5f, ink, true);
        igWords(c, " " + IG_CAPTIONS[Math.floorMod(k, 4)], x, line, 13.5f, ink, false);
        line += 20 * d;
        igWords(c, "View all " + (24 + k * 7) + " comments", 14 * d, line, 13.5f, sub, false);
        line += 18 * d;
        igWords(c, (2 + k) + " hours ago", 14 * d, line, 11, sub, false);
        return line + 22 * d;
    }

    /** A reel's words and buttons over its photo, ending at {@code bottom}. */
    private void igReelChrome(Canvas c, int k, float w, float bottom) {
        float d = stage.density;
        int who = Math.floorMod(k + 1, IG_USERS.length);
        igText.setShadowLayer(3 * d, 0, 1 * d, 0x66000000);
        igWords(c, "Reels", 16 * d, 42 * d, 21, Color.WHITE, true);
        igIcon(c, IG_CAMERA, w - 42 * d, 22 * d, 26 * d, Color.WHITE);
        String[] counts = {"12.4K", "318", "1,205"};
        int[] icons = {IG_HEART, IG_COMMENT, IG_SEND};
        float x = w - 40 * d;
        float y = bottom - 264 * d;
        for (int i = 0; i < 3; i++) {
            igIcon(c, icons[i], x, y, 28 * d, Color.WHITE);
            igText.setTextAlign(Paint.Align.CENTER);
            igWords(c, counts[i], x + 14 * d, y + 46 * d, 12, Color.WHITE, true);
            igText.setTextAlign(Paint.Align.LEFT);
            y += 66 * d;
        }
        igIcon(c, IG_MORE, x, y, 28 * d, Color.WHITE);
        // The sound's cover, bottom right.
        igPaint.setColor(Color.WHITE);
        igRect.set(x + 1 * d, bottom - 36 * d, x + 27 * d, bottom - 10 * d);
        c.drawRoundRect(igRect, 6 * d, 6 * d, igPaint);
        igPhoto(c, x + 3 * d, bottom - 34 * d, 22 * d, 22 * d, k + 2);
        igAvatar(c, 30 * d, bottom - 84 * d, 15 * d, who);
        float end = igWords(c, IG_USERS[who], 54 * d, bottom - 79 * d, 13.5f, Color.WHITE, true);
        igPaint.setStyle(Paint.Style.STROKE);
        igPaint.setStrokeWidth(1 * d);
        igPaint.setColor(0xCCFFFFFF);
        igRect.set(end + 10 * d, bottom - 95 * d, end + 66 * d, bottom - 73 * d);
        c.drawRoundRect(igRect, 7 * d, 7 * d, igPaint);
        igPaint.setStyle(Paint.Style.FILL);
        igText.setTextAlign(Paint.Align.CENTER);
        igWords(c, "Follow", igRect.centerX(), bottom - 80 * d, 12, Color.WHITE, true);
        igText.setTextAlign(Paint.Align.LEFT);
        igWords(c, IG_CAPTIONS[Math.floorMod(k, 4)], 16 * d, bottom - 48 * d, 13.5f, Color.WHITE, false);
        igIcon(c, IG_MUSIC, 16 * d, bottom - 32 * d, 13 * d, Color.WHITE);
        igWords(c, IG_USERS[who] + "  Original audio", 34 * d, bottom - 21 * d, 12, Color.WHITE, false);
        igText.clearShadowLayer();
    }

    // endregion
    // region Feed

    /**
     * Sample posts scrolling up by themselves, so there's always something moving under the
     * glass: photos, text or bold colors. Dragging scrolls it by hand.
     */
    final class Feed extends View {
        /** One post, in dp. */
        private static final float POST = 560f;
        private static final float SPEED_DP = 34f;
        private final int[][] palettes = {
                {0xFFFF7E5F, 0xFFFEB47B}, {0xFF2193B0, 0xFF6DD5ED},
                {0xFF8E2DE2, 0xFF4A00E0}, {0xFF11998E, 0xFF38EF7D}};
        private final int[] colors = {SystemColors.PINK, SystemColors.YELLOW, SystemColors.GREEN, SystemColors.BLUE, SystemColors.PURPLE, SystemColors.ORANGE};
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final Path path = new Path();
        float scroll;
        private long lastFrame;
        private long pausedUntil;
        private float lastY;

        Feed() {
            super(stage.getContext());
            text.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        }

        /**
         * The feed as drawn this frame. The glass and the edge blur draw the feed again to record
         * what's behind them, three times a frame in all: they replay this instead of drawing it
         * all over again.
         */
        private android.graphics.RenderNode recorded;
        private long recordedAt = -1;
        private int recordedW, recordedH;
        private boolean recordStale = true;
        /** Whether the feed recorded last moves on by itself every frame ({@link #drawFeed}). */
        private boolean recordedMoving;

        @Override
        public void invalidate() {
            recordStale = true;
            super.invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            boolean moving;
            if (android.os.Build.VERSION.SDK_INT >= 29 && canvas.isHardwareAccelerated()) {
                // Drawn once a frame (frames have their own drawing time), then replayed.
                long frame = getDrawingTime();
                int w = getWidth(), h = getHeight();
                if (recorded == null) recorded = new android.graphics.RenderNode("PreviewFeed");
                if (recordStale || frame != recordedAt || w != recordedW || h != recordedH || !recorded.hasDisplayList()) {
                    recordStale = false;
                    recordedAt = frame;
                    recordedW = w;
                    recordedH = h;
                    recorded.setPosition(0, 0, w, h);
                    android.graphics.RecordingCanvas rc = recorded.beginRecording(w, h);
                    try {
                        recordedMoving = drawFeed(rc);
                    } finally {
                        recorded.endRecording();
                    }
                }
                canvas.drawRenderNode(recorded);
                moving = recordedMoving;
            } else {
                moving = drawFeed(canvas);
            }
            // As often as the feed is drawn, as before: a still's settling frames count these.
            if (moving) {
                if (stage.keepGoing()) postInvalidateOnAnimation();
            } else {
                settle();
            }
        }

        /** Draws the feed as it is now; true if it moves on by itself every frame (a video, reels). */
        private boolean drawFeed(Canvas canvas) {
            long now = System.nanoTime();
            if (stage.leader != null) {
                // Where the leader's feed is, so the two meet seamlessly at the line.
                scroll = stage.leader.feed.scroll;
            } else if (lastFrame != 0 && now > pausedUntil && !(paused && stage.demo == null)) {
                scroll += SPEED_DP * stage.feedSpeed * stage.density * Math.min((now - lastFrame) / 1e9f, 0.05f);
            }
            lastFrame = now;
            if (stage.picture != null) {
                drawPicture(canvas, stage.picture);
                return false;
            }

            int ink = stage.dark ? Color.WHITE : SystemColors.INK_ON_LIGHT;
            int faint = stage.dark ? 0xFF3A3A3C : 0xFFDADADF;
            canvas.drawColor(stage.dark ? SystemColors.PREVIEW_DARK : Color.WHITE);
            // Scene demos use bold colors, so there's always something to see under the glass.
            // The studio's previews show Instagram's own screens, as the glass sits on them there.
            int kind = stage.demo != null ? (stage.demo.video ? 3 : stage.studio != null ? 6 : stage.scene != null ? 2 : 0)
                    : stage.garageBackdrop >= 0 ? stage.garageBackdrop : backdrop;
            if (stage.demo != null && stage.demo.reels) {
                drawReels(canvas);
                return stage.studio == null;
            }
            if (kind == 3) {
                drawVideo(canvas);
                return true;
            }
            float fade = 1f;
            if (stage.fadeFrom >= 0) {
                fade = (now - stage.fadeStart) / (float) BACKDROP_FADE_NS;
                if (fade >= 1f || stage.demo != null || stage.fadeFrom == 3) {
                    stage.fadeFrom = -1;
                    fade = 1f;
                }
            }
            if (fade < 1f) {
                drawBackdrop(canvas, stage.fadeFrom, ink, faint);
                float e = fade * fade * (3f - 2f * fade);
                int save = canvas.saveLayerAlpha(0, 0, getWidth(), getHeight(), Math.round(255 * e));
                canvas.drawColor(stage.dark ? SystemColors.PREVIEW_DARK : Color.WHITE);
                drawBackdrop(canvas, kind, ink, faint);
                canvas.restoreToCount(save);
            } else {
                drawBackdrop(canvas, kind, ink, faint);
            }
            if (stage.demo != null && stage.demo.extend && stage.demo.lastValue == 0) {
                // Like stock Instagram: the page ends where the bar starts, plain background below.
                paint.setShader(null);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(stage.dark ? SystemColors.PREVIEW_DARK : Color.WHITE);
                canvas.drawRect(0, stage.bar.getTop(), getWidth(), getHeight(), paint);
            }
            return false;
        }

        /** The picture, filling the stage, its middle kept. */
        private void drawPicture(Canvas canvas, android.graphics.Bitmap picture) {
            float w = getWidth(), h = getHeight();
            float k = Math.max(w / picture.getWidth(), h / picture.getHeight());
            float pw = picture.getWidth() * k, ph = picture.getHeight() * k;
            pictureAt.set((w - pw) / 2f, (h - ph) / 2f, (w + pw) / 2f, (h + ph) / 2f);
            canvas.drawBitmap(picture, null, pictureAt, picturePaint);
        }

        private final RectF pictureAt = new RectF();
        private final Paint picturePaint = new Paint(Paint.FILTER_BITMAP_FLAG);

        /**
         * Keeps the frames coming, which also keeps the glass and the demo running; a still
         * stops once settled.
         */
        private void settle() {
            if (stage.stillFrames < 0) {
                if (stage.keepGoing()) postInvalidateOnAnimation();
            } else if (stage.stillFrames > 0) {
                if (!stage.stirring()) stage.stillFrames--;
                postInvalidateOnAnimation();
            } else {
                // Settled: the glass stops following the page's frames too.
                stage.controller.freeze(true);
            }
        }

        /** Photos (0), text (1), colors (2) or the grid (4), scrolled to where the feed is. */
        private void drawBackdrop(Canvas canvas, int kind, int ink, int faint) {
            if (kind == 4) {
                drawGrid(canvas, ink);
                return;
            }
            if (kind == 5) {
                drawPoster(canvas);
                return;
            }
            if (kind == 6) {
                drawInstagramHome(canvas, scroll);
                return;
            }
            float post = (kind == 1 ? 200f : POST) * stage.density;
            int first = (int) Math.floor(scroll / post);
            for (int k = first; k * post - scroll < getHeight(); k++) {
                float top = k * post - scroll;
                if (kind == 1) drawText(canvas, k, top, ink, faint);
                else if (kind == 2) drawColors(canvas, k, top, post);
                else drawPost(canvas, k, top, ink, faint);
            }
        }

        /**
         * Bold colored verticals and thin crossing lines, every 16dp: where glass bends what's
         * behind it, the straight lines visibly curve.
         */
        private void drawGrid(Canvas canvas, int ink) {
            float d = stage.density, cell = 16 * d;
            paint.setShader(null);
            paint.setStyle(Paint.Style.FILL);
            int columns = (int) Math.ceil(getWidth() / cell) + 1;
            for (int i = 0; i < columns; i++) {
                paint.setColor(colors[i % colors.length]);
                float x = i * cell;
                canvas.drawRect(x, 0, x + 3 * d, getHeight(), paint);
            }
            paint.setColor(ink);
            float offset = scroll % cell;
            for (float y = -offset; y < getHeight(); y += cell) {
                canvas.drawRect(0, y, getWidth(), y + 1.5f * d, paint);
            }
        }

        private final int[][] posters = {
                {0xFFFF7E5F, 0xFFFEB47B}, {0xFF2193B0, 0xFF6DD5ED}, {0xFF8E2DE2, 0xFF4A00E0},
                {0xFF11998E, 0xFF38EF7D}, {0xFFF7971E, 0xFFFFD200}, {0xFFFC466B, 0xFF3F5EFB},
                {0xFF00C6FF, 0xFF0072FF}, {0xFFDA4453, 0xFF89216B}};

        /** The poster's shaders, made again only for another size or palette. */
        private Shader posterShader, posterSun;
        private final int[] posterFor = {-1, -1, -1};

        /**
         * The posts' shaders, one per palette, made for the feed's width at the top of a post
         * (or its picture): drawn moved down to where the post is, not made again every frame.
         */
        private final Shader[] avatarShaders = new Shader[4], imageShaders = new Shader[4],
                reelShaders = new Shader[4], chromeShaders = new Shader[4];
        private Shader sunShader;
        private int postShadersFor = -1;
        private int reelShadersW = -1, reelShadersH = -1;

        private void postShaders() {
            if (postShadersFor == getWidth()) return;
            postShadersFor = getWidth();
            float d = stage.density, w = getWidth();
            for (int i = 0; i < palettes.length; i++) {
                int[] palette = palettes[i];
                avatarShaders[i] = new LinearGradient(16 * d, 12 * d, 48 * d, 44 * d,
                        palette[0], palette[1], Shader.TileMode.CLAMP);
                imageShaders[i] = new LinearGradient(0, 0, w, 360 * d, palette[0], palette[1], Shader.TileMode.CLAMP);
                chromeShaders[i] = new LinearGradient(16 * d, 0, 48 * d, 32 * d,
                        palette[0], palette[1], Shader.TileMode.CLAMP);
            }
            sunShader = new RadialGradient(w * 0.72f, 110 * d, 70 * d, 0xD9FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP);
        }

        private final String[] postWords = {"Glass", "Liquid", "Refract", "Bend"};
        private final String[] textTitles = {"Liquid Glass", "Refraction", "Frosted blur", "Rim and glare"};

        /** The post's picture without the post: a gradient, a sun and stripes, top to bottom. */
        private void drawPoster(Canvas canvas) {
            float d = stage.density, w = getWidth(), h = getHeight();
            int[] palette = posters[Math.floorMod(stage.posterPalette, posters.length)];
            float sunY = Math.min(h * 0.3f, 130 * d);
            if (posterShader == null || posterFor[0] != getWidth() || posterFor[1] != getHeight()
                    || posterFor[2] != Math.floorMod(stage.posterPalette, posters.length)) {
                posterFor[0] = getWidth();
                posterFor[1] = getHeight();
                posterFor[2] = Math.floorMod(stage.posterPalette, posters.length);
                posterShader = new LinearGradient(0, 0, w, h, palette[0], palette[1], Shader.TileMode.CLAMP);
                posterSun = new RadialGradient(w * 0.72f, sunY, 70 * d, 0xD9FFFFFF, 0x00FFFFFF,
                        Shader.TileMode.CLAMP);
            }
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(posterShader);
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(posterSun);
            canvas.drawCircle(w * 0.72f, sunY, 70 * d, paint);
            paint.setShader(null);
            paint.setColor(0x33FFFFFF);
            paint.setStrokeWidth(10 * d);
            float from = h * 0.42f;
            for (int i = -6; i * 46 * d < w + 46 * d; i++) {
                float x = i * 46 * d;
                canvas.drawLine(x, h, x + (h - from) * 1.1f, from, paint);
            }
        }

        private void drawPost(Canvas canvas, int index, float top, int ink, int faint) {
            float d = stage.density;
            float w = getWidth();
            int slot = Math.floorMod(index, palettes.length);
            postShaders();

            // Header: avatar, name and subtitle.
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(avatarShaders[slot]);
            int save = canvas.save();
            canvas.translate(0, top);
            canvas.drawCircle(32 * d, 28 * d, 16 * d, paint);
            canvas.restoreToCount(save);
            paint.setShader(null);
            paint.setColor(ink);
            rect.set(58 * d, top + 18 * d, 150 * d, top + 28 * d);
            canvas.drawRoundRect(rect, 5 * d, 5 * d, paint);
            paint.setColor(faint);
            rect.set(58 * d, top + 34 * d, 120 * d, top + 41 * d);
            canvas.drawRoundRect(rect, 4 * d, 4 * d, paint);

            // The picture: a gradient with a sun, stripes and big lettering for the glass to bend.
            float imageTop = top + 58 * d, imageBottom = imageTop + 360 * d;
            save = canvas.save();
            canvas.translate(0, imageTop);
            paint.setShader(imageShaders[slot]);
            canvas.drawRect(0, 0, w, 360 * d, paint);
            paint.setShader(sunShader);
            canvas.drawCircle(w * 0.72f, 110 * d, 70 * d, paint);
            canvas.restoreToCount(save);
            paint.setShader(null);
            paint.setColor(0x33FFFFFF);
            paint.setStrokeWidth(10 * d);
            for (int i = -4; i < 10; i++) {
                float x = i * 46 * d;
                canvas.drawLine(x, imageBottom, x + 200 * d, imageTop + 160 * d, paint);
            }
            text.setColor(Color.WHITE);
            text.setTextSize(44 * d);
            text.setShadowLayer(6 * d, 0, 2 * d, 0x55000000);
            canvas.drawText(postWords[Math.floorMod(index, 4)], 20 * d, imageBottom - 34 * d, text);
            text.clearShadowLayer();

            // Actions: heart, comment and send, then a count.
            float ay = imageBottom + 30 * d;
            paint.setColor(ink);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * d);
            path.reset();
            path.moveTo(28 * d, ay + 9 * d);
            path.cubicTo(14 * d, ay - 1 * d, 18 * d, ay - 13 * d, 28 * d, ay - 5 * d);
            path.cubicTo(38 * d, ay - 13 * d, 42 * d, ay - 1 * d, 28 * d, ay + 9 * d);
            canvas.drawPath(path, paint);
            canvas.drawCircle(66 * d, ay - 1 * d, 10 * d, paint);
            path.reset();
            path.moveTo(114 * d, ay - 11 * d);
            path.lineTo(94 * d, ay - 4 * d);
            path.lineTo(102 * d, ay);
            path.lineTo(106 * d, ay + 9 * d);
            path.close();
            canvas.drawPath(path, paint);
            paint.setStyle(Paint.Style.FILL);
            text.setColor(ink);
            text.setTextSize(15 * d);
            canvas.drawText((1204 + index * 377) + " likes", 16 * d, ay + 38 * d, text);
            paint.setColor(faint);
            rect.set(16 * d, ay + 52 * d, w - 40 * d, ay + 60 * d);
            canvas.drawRoundRect(rect, 4 * d, 4 * d, paint);
            rect.set(16 * d, ay + 68 * d, w * 0.55f, ay + 76 * d);
            canvas.drawRoundRect(rect, 4 * d, 4 * d, paint);
        }

        /** Another page: the feed jumps on, as if a different tab had opened. */
        void newPage() {
            scroll += 300 * stage.density;
        }

        /** A video playing full screen: bands of color and a ball, moving all the time. */
        private void drawVideo(Canvas canvas) {
            float d = stage.density;
            float w = getWidth(), h = getHeight();
            float t = (System.nanoTime() % 60_000_000_000L) / 1e9f;
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(null);
            float band = 70 * d;
            float offset = (t * 160 * d) % (band * colors.length);
            for (int i = -1; i * band - offset < w + h; i++) {
                paint.setColor(colors[Math.floorMod(i, colors.length)]);
                float x = i * band - offset;
                path.reset();
                path.moveTo(x, 0);
                path.lineTo(x + band, 0);
                path.lineTo(x + band - h * 0.6f, h);
                path.lineTo(x - h * 0.6f, h);
                path.close();
                canvas.drawPath(path, paint);
            }
            paint.setColor(Color.WHITE);
            float bx = w * (0.5f + 0.38f * (float) Math.sin(t * 2.1)), by = h * (0.55f + 0.3f * (float) Math.cos(t * 3.3));
            canvas.drawCircle(bx, by, 26 * d, paint);
            // A play badge and a running time, so it reads as a video.
            paint.setColor(0x99000000);
            rect.set(w - 92 * d, 12 * d, w - 12 * d, 38 * d);
            canvas.drawRoundRect(rect, 13 * d, 13 * d, paint);
            paint.setColor(Color.WHITE);
            path.reset();
            path.moveTo(w - 82 * d, 18 * d);
            path.lineTo(w - 70 * d, 25 * d);
            path.lineTo(w - 82 * d, 32 * d);
            path.close();
            canvas.drawPath(path, paint);
            text.setColor(Color.WHITE);
            text.setTextSize(13 * d);
            int sec = (int) t % 60;
            canvas.drawText("0:" + (sec < 10 ? "0" : "") + sec, w - 62 * d, 30 * d, text);
        }

        /** Recorded reels for the frosted strip, two since two reels show mid-scroll. */
        private final android.graphics.RenderNode[] reelNodes = new android.graphics.RenderNode[2];
        private final android.graphics.RenderNode[] blurNodes = new android.graphics.RenderNode[2];
        private final Paint stripMask = new Paint();
        private final Paint stripTint = new Paint();
        private int stripMaskFor = -1;
        private final float[] blurRadii = {-1f, -1f};
        private float stripMilk = -1f;

        /**
         * Reels paging up under the bar, one every act. With the strip on, each reel runs down
         * behind the bar and the strip under its caption is a frosted copy of it, which scrolls
         * away with it. Off, like stock Instagram: the reel stops above the bar, black below.
         */
        private void drawReels(Canvas canvas) {
            float d = stage.density;
            int w = getWidth();
            int h = getHeight();
            long ms = stage.demo.elapsedMs();
            boolean strip = stage.demo.reelsStrip(ms);
            int barTop = stage.bar.getTop() > 0 ? stage.bar.getTop() : h - dp(70);
            int pageH = strip ? h : barTop;
            // Where the strip starts, a little above the pill, as in Instagram.
            int stripTop = barTop - dp(10);
            if (stage.studio != null) stripTop = h - Math.round((h - stripTop) * GlassLook.reelsStrip());
            canvas.drawColor(Color.BLACK);

            // Hold, then swipe on to the next reel, settled before the setting flips.
            long act = ms / Demo.ACT_MS;
            float f = Math.max(0f, Math.min(1f, (ms % Demo.ACT_MS - 1500) / 650f));
            f = f * f * (3 - 2 * f);
            float position = act + f;
            int first = (int) Math.floor(position);
            for (int k = first; k <= first + 1; k++) {
                float top = (k - position) * pageH;
                if (top >= h) break;
                int save = canvas.save();
                canvas.translate(0, top);
                canvas.clipRect(0, 0, w, pageH);
                int slot = Math.floorMod(k, 2);
                boolean frosted = strip && stage.demo.frostedStrip(ms)
                        && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
                        && canvas.isHardwareAccelerated();
                if (frosted) {
                    android.graphics.RenderNode node = reelNode(slot, w, pageH);
                    android.graphics.RecordingCanvas rc = node.beginRecording(w, pageH);
                    try {
                        drawReelVideo(rc, k, w, pageH);
                    } finally {
                        node.endRecording();
                    }
                    canvas.drawRenderNode(node);
                    drawStrip(canvas, slot, node, w, pageH, pageH - (h - stripTop));
                } else {
                    drawReelVideo(canvas, k, w, pageH);
                }
                // The caption and buttons end above the strip (or the bar).
                drawReelChrome(canvas, k, w, strip ? pageH - (h - stripTop) : pageH - dp(8));
                canvas.restoreToCount(save);
            }
            if (stage.studio != null) {
                // The status bar: over the reel when it's full screen, else on black above it.
                int statusH = dp(24);
                if (!(strip && stage.studio.fullScreen())) {
                    paint.setShader(null);
                    paint.setColor(Color.BLACK);
                    canvas.drawRect(0, 0, w, statusH, paint);
                }
                if (!stage.framed) {
                    igText.setShadowLayer(3 * d, 0, 1 * d, 0x66000000);
                    igWords(canvas, "9:41", dp(16), statusH - dp(7), 12, Color.WHITE, true);
                    igText.clearShadowLayer();
                    paint.setColor(Color.WHITE);
                    rect.set(w - dp(40), statusH - dp(15), w - dp(16), statusH - dp(7));
                    canvas.drawRoundRect(rect, dp(3), dp(3), paint);
                }
            }
        }

        private android.graphics.RenderNode reelNode(int slot, int w, int h) {
            float r = 20 * stage.density * (stage.studio != null ? GlassLook.frost(GlassLook.REELS) : 1f);
            if (reelNodes[slot] == null) {
                reelNodes[slot] = new android.graphics.RenderNode("PreviewReel" + slot);
                blurNodes[slot] = new android.graphics.RenderNode("PreviewReelBlur" + slot);
            }
            if (blurRadii[slot] != r) {
                blurRadii[slot] = r;
                blurNodes[slot].setRenderEffect(android.graphics.RenderEffect.createBlurEffect(r, r,
                        Shader.TileMode.CLAMP));
            }
            reelNodes[slot].setPosition(0, 0, w, h);
            return reelNodes[slot];
        }

        /** The frosted strip from {@code top} to the reel's bottom, easing in over its top. */
        private void drawStrip(Canvas canvas, int slot, android.graphics.RenderNode reel, int w, int pageH, int top) {
            int sh = pageH - top;
            if (sh <= 0) return;
            float milk = stage.studio != null ? GlassLook.milk(GlassLook.REELS) : 1f;
            if (stripMaskFor != sh || stripMilk != milk) {
                stripMaskFor = sh;
                stripMilk = milk;
                float feather = Math.min(0.6f, 56 * stage.density / sh);
                stripMask.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN));
                stripMask.setShader(new LinearGradient(0, 0, 0, sh, new int[]{0, 0xFF000000, 0xFF000000},
                        new float[]{0f, feather, 1f}, Shader.TileMode.CLAMP));
                stripTint.setShader(new LinearGradient(0, 0, 0, sh, new int[]{0,
                        GlassLook.alpha(0x18 * milk) << 24, GlassLook.alpha(0x38 * milk) << 24},
                        new float[]{0f, feather, 1f}, Shader.TileMode.CLAMP));
            }
            android.graphics.RenderNode blur = blurNodes[slot];
            blur.setPosition(0, 0, w, pageH);
            android.graphics.RecordingCanvas rc = blur.beginRecording(w, pageH);
            try {
                rc.drawRenderNode(reel);
            } finally {
                blur.endRecording();
            }
            int save = canvas.save();
            canvas.translate(0, top);
            int layer = canvas.saveLayer(0, 0, w, sh, null);
            canvas.translate(0, -top);
            canvas.drawRenderNode(blur);
            canvas.translate(0, top);
            canvas.drawRect(0, 0, w, sh, stripMask);
            canvas.restoreToCount(layer);
            canvas.drawRect(0, 0, w, sh, stripTint);
            canvas.restoreToCount(save);
        }

        /** A reel's video: bold diagonal bands and a ball, in colors of its own. */
        private void drawReelVideo(Canvas canvas, int index, int w, int h) {
            float d = stage.density;
            if (stage.studio != null) {
                // A photo, darker towards the bottom where the words sit, as on Instagram.
                igPhoto(canvas, 0, 0, w, h, index + 1);
                paint.setShader(new LinearGradient(0, h * 0.55f, 0, h, 0, 0x73000000, Shader.TileMode.CLAMP));
                canvas.drawRect(0, h * 0.55f, w, h, paint);
                paint.setShader(null);
                return;
            }
            float t = (System.nanoTime() % 60_000_000_000L) / 1e9f;
            if (reelShadersW != w || reelShadersH != h) {
                reelShadersW = w;
                reelShadersH = h;
                for (int i = 0; i < palettes.length; i++) {
                    reelShaders[i] = new LinearGradient(0, 0, w, h, palettes[i][0], palettes[i][1], Shader.TileMode.CLAMP);
                }
            }
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(reelShaders[Math.floorMod(index, palettes.length)]);
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(null);
            float band = 64 * d;
            float offset = (t * 60 * d) % (band * 2);
            for (int i = -2; i * band - offset < w + h; i += 2) {
                paint.setColor(colors[Math.floorMod(i / 2 + index, colors.length)] & 0x99FFFFFF);
                float x = i * band - offset;
                path.reset();
                path.moveTo(x, 0);
                path.lineTo(x + band, 0);
                path.lineTo(x + band - h * 0.5f, h);
                path.lineTo(x - h * 0.5f, h);
                path.close();
                canvas.drawPath(path, paint);
            }
            paint.setColor(Color.WHITE);
            float bx = w * (0.5f + 0.35f * (float) Math.sin(t * 1.7 + index));
            float by = h * (0.7f + 0.2f * (float) Math.cos(t * 2.3 + index));
            canvas.drawCircle(bx, by, 30 * d, paint);
        }

        /** The name, caption and button column, ending at {@code bottom}. */
        private void drawReelChrome(Canvas canvas, int index, int w, int bottom) {
            float d = stage.density;
            if (stage.studio != null) {
                igReelChrome(canvas, index, w, bottom);
                return;
            }
            paint.setShader(null);
            paint.setStyle(Paint.Style.FILL);
            postShaders();
            paint.setShader(chromeShaders[Math.floorMod(index + 1, palettes.length)]);
            int save = canvas.save();
            canvas.translate(0, bottom - 64 * d);
            canvas.drawCircle(32 * d, 16 * d, 15 * d, paint);
            canvas.restoreToCount(save);
            paint.setShader(null);
            paint.setColor(Color.WHITE);
            rect.set(56 * d, bottom - 54 * d, 150 * d, bottom - 43 * d);
            canvas.drawRoundRect(rect, 5 * d, 5 * d, paint);
            paint.setColor(0xCCFFFFFF);
            rect.set(16 * d, bottom - 22 * d, w * 0.62f, bottom - 13 * d);
            canvas.drawRoundRect(rect, 4 * d, 4 * d, paint);
            // Like, comment, share and more, up the right edge.
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * d);
            paint.setColor(Color.WHITE);
            for (int i = 0; i < 4; i++) {
                canvas.drawCircle(w - 30 * d, bottom - 24 * d - i * 46 * d, 11 * d, paint);
            }
            paint.setStyle(Paint.Style.FILL);
        }

        /** Lines of crisp text, where blur and refraction are easiest to read. */
        private void drawText(Canvas canvas, int index, float top, int ink, int faint) {
            float d = stage.density;
            text.setColor(ink);
            text.setTextSize(22 * d);
            canvas.drawText(textTitles[Math.floorMod(index, 4)], 18 * d, top + 40 * d, text);
            text.setTextSize(14 * d);
            text.setColor(stage.dark ? 0xFFB0B0B5 : 0xFF48484A);
            String body = "The quick brown fox jumps over the lazy dog. 0123456789";
            for (int line = 0; line < 6; line++) {
                canvas.drawText(body, 18 * d - (line % 2) * 30 * d, top + (70 + line * 22) * d, text);
            }
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(faint);
            canvas.drawRect(0, top + 196 * d, getWidth(), top + 198 * d, paint);
        }

        /** Big bands of bold color, where tint and vibrancy show most. */
        private void drawColors(Canvas canvas, int index, float top, float height) {
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(null);
            int bands = 3;
            for (int b = 0; b < bands; b++) {
                paint.setColor(colors[Math.floorMod(index * bands + b, colors.length)]);
                canvas.drawRect(0, top + height * b / bands, getWidth(), top + height * (b + 1) / bands, paint);
            }
            paint.setColor(0x66FFFFFF);
            canvas.drawCircle(getWidth() * (0.2f + 0.6f * Math.floorMod(index, 3) / 2f), top + height / 2,
                    46 * stage.density, paint);
        }

        @SuppressLint("ClickableViewAccessibility")
        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (stage.picture != null) return false;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    lastY = event.getY();
                    pausedUntil = Long.MAX_VALUE;
                    getParent().requestDisallowInterceptTouchEvent(true);
                    return true;
                case MotionEvent.ACTION_MOVE:
                    scroll = Math.max(0f, scroll + lastY - event.getY());
                    lastY = event.getY();
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    // Carry on by itself a moment after letting go.
                    pausedUntil = System.nanoTime() + 1_200_000_000L;
                    return true;
                default:
                    return true;
            }
        }
    }

    private int dp(float value) {
        return stage.dp(value);
    }
}
