package app.southstar21.extension.instagram.look;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;

/**
 * One drawn Instagram screen for the Look studio: Home, Profile or Chat, in the colors Look
 * would paint it with. It draws in a 300 by 554 unit space scaled to the view, and only when
 * {@link #setLook} is called: it never animates.
 */
final class LookPreview extends View {
    static final int HOME = 0, PROFILE = 1, CHAT = 2;
    static final String[] NAMES = {"Home", "Profile", "Chat"};
    /** The drawing's own size, in units. */
    static final float W = 300f, H = 554f;
    /** The screen's height in units as drawn now: at least {@link #H}, taller in a phone. */
    private float h = H;

    /** Instagram's own corner radii in units: buttons, chips, cards and chat bubbles. */
    private static final float BUTTON_RADIUS = 9f, CHIP_RADIUS = 7f, CARD_RADIUS = 12f, BUBBLE_RADIUS = 16f;

    private static final String[] USERS = {"maya.lens", "the.wanderer", "noor.cooks", "leo_rides"};
    /** The names under the stories, cut short as Instagram does. */
    private static final String[] STORY_NAMES = {"Your story", "maya.lens", "the.wand", "noor.coo", "leo_rides"};
    /** Instagram's tab bar as it ships: Home, Reels, Messages, Search, then the profile. */
    private static final String[] TABS = {"home", "reels", "send", "search"};
    private static final String[] COUNTS = {"248", "12.4K", "381"};
    private static final String[] COUNT_LABELS = {"Posts", "Followers", "Following"};
    private static final String[] HIGHLIGHTS = {"New", "Trips", "Food", "Friends"};
    /** Chat lines: "1" for yours, "0" for theirs. */
    private static final String[][] LINES = {{"0", "Are we still on for Saturday?"}, {"1", "Yes! I booked the lake"},
            {"1", "Bring the good camera"}, {"0", "Obviously. Sunrise or sunset?"},
            {"1", "Both, if you can stand it"}};
    /** The photos' skies, top and bottom. */
    private static final int[][] SKIES = {{0xFF2E3A6E, 0xFFF6BD60}, {0xFF3F95DA, 0xFFC4E8F8}, {0xFF5B3E7A, 0xFFE98A6B}};
    private static final Typeface BOLD = Typeface.create("sans-serif-medium", Typeface.BOLD);
    private static final int[][] TONES = {{0xFFF4D3B5, 0xFFC08560}, {0xFFC9DAF0, 0xFF5D80B8},
            {0xFFF6C9D4, 0xFFC25D80}, {0xFFCDE8CF, 0xFF4F9A66}, {0xFFE6DAF6, 0xFF8664C4}};

    private final int screen;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint words = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();
    private final float[] radii = new float[8];
    private final int[] ringColors = new int[3];
    private LinearGradient ringShader;
    /** Each sky as a gradient from 0 to 1 down, drawn scaled to the photo's height. */
    private final LinearGradient[] skies = new LinearGradient[SKIES.length];
    private Palette.Preview p;
    private LookSettings.Values values;
    private boolean dark;
    /** Posts in the Home preview: rounded media, a card behind them, a glow next to the picture. */
    private int postCorners, glowStrength, glowSpread;
    private boolean postCards, glowOn;
    /** The font (null is the default one), its bold, and the text size as a factor. */
    private Typeface face = Typeface.DEFAULT, faceBold = BOLD;
    private float textScale = 1f;
    /** Profile picture shape, what the top of Home says, and the text for Your text. */
    private int avatars, header;
    private String headerText = "";
    /** The preview is 300 units across for a phone about 390 dp wide. */
    private static final float UNIT_PER_DP = 0.77f;
    /** A rounded square picture's corner, as a share of its radius: the app's, a share of its side, doubled. */
    private static final float ROUNDED_AVATAR = 2 * AvatarShapes.CORNER;
    /** As PostShapes has them: the rows' side inset, the smallest card corner. */
    private static final float SIDE_INSET_DP = PostShapes.SIDE_INSET_DP;
    /** Instagram's room under a post; Spacing scales it. */
    private static final float POST_GAP_DP = 12f;
    /** The post's picture, short enough that the next post's top shows above the tab bar. */
    private static final float PHOTO_H = 190f;
    private static final int MIN_CARD_RADIUS_DP = 12;

    /**
     * The glow as Look draws it in the app, made by the app's own code: the picture sampled at 16
     * points and turned into two strips by {@link PostGlow#texels}. Built when a value they depend
     * on changes, never in onDraw.
     */
    private static final int SAMPLE_W = 72, SAMPLE_H = 60;
    private Bitmap sample, glowAbove, glowBelow;
    private final int[] sampled = new int[PostGlow.GRID * PostGlow.GRID];
    private int[] texels;
    private final Paint glowPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    /** What the strips were built for; glowBuilt is false until they are. */
    private boolean glowBuilt, builtCards, builtDark, builtInset;
    private int builtStrength, builtSpread, builtBase, builtHeart, builtIcon;
    /** One screen pixel in units, for the light card's hairline edge. */
    private float pixel = 1f;

    LookPreview(Context context, int screen) {
        super(context);
        this.screen = screen;
        setWillNotDraw(false);
        for (int i = 0; i < SKIES.length; i++) {
            skies[i] = new LinearGradient(0, 0, 0, 1, SKIES[i][0], SKIES[i][1], Shader.TileMode.CLAMP);
        }
    }

    /** What the next draw uses; redraws once. */
    void setLook(LookSettings.Values values, Palette.Preview colors, boolean dark) {
        this.values = values;
        this.p = colors;
        this.dark = dark;
        buildGlow();
        invalidate();
    }

    /** The font and the text size (a percent) the next draw uses; redraws once. A null font is the default. */
    void setType(Typeface typeface, int textPercent) {
        face = typeface == null ? Typeface.DEFAULT : typeface;
        faceBold = typeface == null ? BOLD : Typeface.create(typeface, Typeface.BOLD);
        textScale = textPercent / 100f;
        invalidate();
    }

    /** The profile picture shape and the Home header the next draw uses; redraws once. */
    void setLayout(int avatarShape, int headerMode, String text) {
        avatars = avatarShape;
        header = headerMode;
        headerText = text == null ? "" : text;
        invalidate();
    }

    /** The post effects the next draw uses; redraws only when one changed. */
    void setPost(int corners, boolean cards, boolean glow, int strength, int spread) {
        if (screen != HOME) return;
        if (corners == postCorners && cards == postCards && glow == glowOn && strength == glowStrength
                && spread == glowSpread) {
            return;
        }
        postCorners = corners;
        postCards = cards;
        glowOn = glow;
        glowStrength = strength;
        glowSpread = spread;
        buildGlow();
        invalidate();
    }

    /** A card's color, as PostShapes picks it: the raised surface by night, a shade under the page by day. */
    private int cardColor() {
        return dark ? p.raised : PostShapes.lightCard(p.background);
    }

    /** The color the glow is drawn on: the card in card mode, else the screen. */
    private int glowBase() {
        return postCards ? cardColor() : p.background;
    }

    private void buildGlow() {
        if (screen != HOME || !glowOn || p == null || values == null) return;
        int base = glowBase();
        int heart = p.heart, icon = values.icons ? p.icon : 0;
        boolean inset = postCards || postCorners > 0;
        if (glowBuilt && builtStrength == glowStrength && builtSpread == glowSpread && builtCards == postCards
                && builtInset == inset
                && builtDark == dark && builtBase == base && builtHeart == heart && builtIcon == icon) {
            return;
        }
        glowBuilt = true;
        builtStrength = glowStrength;
        builtSpread = glowSpread;
        builtCards = postCards;
        builtInset = inset;
        builtDark = dark;
        builtBase = base;
        builtHeart = heart;
        builtIcon = icon;
        if (sample == null) {
            // The picture never changes, so it is drawn and sampled once.
            sample = Bitmap.createBitmap(SAMPLE_W, SAMPLE_H, Bitmap.Config.ARGB_8888);
            photo(new Canvas(sample), 0f, 0f, SAMPLE_W, SAMPLE_H, 0, 0f);
            PostGlow.sample(sample, sampled);
            glowAbove = Bitmap.createBitmap(PostGlow.STRIP_W, PostGlow.STRIP_H, Bitmap.Config.ARGB_8888);
            glowBelow = Bitmap.createBitmap(PostGlow.STRIP_W, PostGlow.STRIP_H, Bitmap.Config.ARGB_8888);
            texels = new int[PostGlow.STRIP_W * PostGlow.STRIP_H];
        }
        // The rows' width on a phone, in dp, for the light along a card's sides.
        float widthDp = (W - 2f * (inset ? units(SIDE_INSET_DP) : 0f)) / UNIT_PER_DP;
        float strength = glowStrength / 100f, spread = glowSpread / 100f;
        PostGlow.texels(sampled, true, base, dark, postCards, strength, spread, heart, icon, widthDp, texels);
        glowAbove.setPixels(texels, 0, PostGlow.STRIP_W, 0, 0, PostGlow.STRIP_W, PostGlow.STRIP_H);
        PostGlow.texels(sampled, false, base, dark, postCards, strength, spread, heart, icon, widthDp, texels);
        glowBelow.setPixels(texels, 0, PostGlow.STRIP_W, 0, 0, PostGlow.STRIP_W, PostGlow.STRIP_H);
    }

    // region Drawing

    @Override
    protected void onDraw(Canvas c) {
        if (p == null || values == null) return;
        float scale = getWidth() / W;
        pixel = scale > 0f ? 1f / scale : 1f;
        // As tall as the view: a phone-shaped screen is taller than the design's H.
        h = scale > 0f ? Math.max(H, getHeight() / scale) : H;
        c.save();
        c.scale(scale, scale);
        c.clipRect(0, 0, W, h);
        c.drawColor(p.background);
        if (screen == HOME) home(c);
        else if (screen == PROFILE) profile(c);
        else chat(c);
        c.restore();
    }

    private void fill(int color) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
    }

    /** A corner radius with the chosen corners applied. */
    private float corner(float units) {
        return Shapes.previewRadius(values, units);
    }

    /** The preview's units for a length in dp. */
    private static float units(float dp) {
        return dp * UNIT_PER_DP;
    }

    private void round(Canvas c, float l, float t, float r, float b, float radius, int color) {
        fill(color);
        rect.set(l, t, r, b);
        float cap = Math.min(radius, Math.min(r - l, b - t) / 2f);
        c.drawRoundRect(rect, cap, cap, paint);
    }

    private float say(Canvas c, String s, float x, float y, float size, int color, boolean bold) {
        return sayIn(c, s, x, y, size * textScale, color, bold ? faceBold : face);
    }

    private float sayIn(Canvas c, String s, float x, float y, float size, int color, Typeface typeface) {
        words.setTextSize(size);
        words.setColor(color);
        words.setTypeface(typeface);
        c.drawText(s, x, y, words);
        return x + words.measureText(s);
    }

    private void sayCentered(Canvas c, String s, float cx, float y, float size, int color, boolean bold) {
        words.setTextSize(size * textScale);
        words.setTypeface(bold ? faceBold : face);
        say(c, s, cx - words.measureText(s) / 2f, y, size, color, bold);
    }

    /** A text button's corner: Instagram's (with the corners applied), or the Buttons choice. */
    private float button(float units, float height) {
        switch (values.buttons) {
            case LookSettings.BUTTONS_ROUNDER:
                return Math.max(corner(units), units(Shapes.ROUNDER_DP));
            case LookSettings.BUTTONS_PILL:
                return height / 2f;
            case LookSettings.BUTTONS_SQUARE:
                return Math.min(units, units(Shapes.SQUARE_DP));
            default:
                return corner(units);
        }
    }

    /** A person's round picture: a soft background and a head and shoulders. */
    private void avatar(Canvas c, float cx, float cy, float r, int seed) {
        int[] tone = TONES[Math.floorMod(seed, TONES.length)];
        c.save();
        path.reset();
        if (avatars == LookSettings.AVATARS_ROUNDED) {
            rect.set(cx - r, cy - r, cx + r, cy + r);
            path.addRoundRect(rect, r * ROUNDED_AVATAR, r * ROUNDED_AVATAR, Path.Direction.CW);
        } else {
            path.addCircle(cx, cy, r, Path.Direction.CW);
        }
        c.clipPath(path);
        fill(tone[0]);
        c.drawRect(cx - r, cy - r, cx + r, cy + r, paint);
        fill(tone[1]);
        c.drawCircle(cx, cy - r * 0.16f, r * 0.38f, paint);
        rect.set(cx - r * 0.78f, cy + r * 0.34f, cx + r * 0.78f, cy + r * 1.5f);
        c.drawOval(rect, paint);
        c.restore();
    }

    /**
     * A story ring in the preview's ring stops: Instagram's gradient, or shades of the accent
     * with Story rings on. The gradient is built for a ring of radius 1 at 0, 0, so it is only
     * rebuilt when the colors change; the canvas scales it to each ring.
     */
    private void ring(Canvas c, float cx, float cy, float r, float width) {
        if (ringShader == null || ringColors[0] != p.ringPale || ringColors[1] != p.ringMiddle
                || ringColors[2] != p.ringDeep) {
            ringColors[0] = p.ringPale;
            ringColors[1] = p.ringMiddle;
            ringColors[2] = p.ringDeep;
            ringShader = new LinearGradient(-1f, 1f, 1f, -1f, ringColors, null, Shader.TileMode.CLAMP);
        }
        c.save();
        c.translate(cx, cy);
        c.scale(r, r);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width / r);
        paint.setShader(ringShader);
        if (avatars == LookSettings.AVATARS_ROUNDED) {
            rect.set(-1f, -1f, 1f, 1f);
            c.drawRoundRect(rect, ROUNDED_AVATAR, ROUNDED_AVATAR, paint);
        } else {
            c.drawCircle(0f, 0f, 1f, paint);
        }
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        c.restore();
    }

    /** A line icon on a 24 unit grid, {@code size} wide with its top left at x, y. */
    private void icon(Canvas c, String kind, float x, float y, float size, int color) {
        c.save();
        c.translate(x, y);
        float s = size / 24f;
        c.scale(s, s);
        paint.setShader(null);
        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.9f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        path.reset();
        switch (kind) {
            case "heart":
                path.moveTo(12f, 20.5f);
                path.cubicTo(1.5f, 13f, 3.5f, 3.5f, 12f, 8f);
                path.cubicTo(20.5f, 3.5f, 22.5f, 13f, 12f, 20.5f);
                c.drawPath(path, paint);
                break;
            case "heartFill":
                paint.setStyle(Paint.Style.FILL);
                path.moveTo(12f, 20.5f);
                path.cubicTo(1.5f, 13f, 3.5f, 3.5f, 12f, 8f);
                path.cubicTo(20.5f, 3.5f, 22.5f, 13f, 12f, 20.5f);
                c.drawPath(path, paint);
                break;
            case "comment":
                c.drawCircle(12f, 12f, 8.6f, paint);
                break;
            case "send":
                path.moveTo(21.5f, 2.5f);
                path.lineTo(2.5f, 9.5f);
                path.lineTo(10f, 13.5f);
                path.lineTo(13.8f, 21.2f);
                path.close();
                c.drawPath(path, paint);
                break;
            case "save":
                path.moveTo(5.5f, 3f);
                path.lineTo(18.5f, 3f);
                path.lineTo(18.5f, 21f);
                path.lineTo(12f, 15.5f);
                path.lineTo(5.5f, 21f);
                path.close();
                c.drawPath(path, paint);
                break;
            case "plus":
                c.drawLine(12f, 5f, 12f, 19f, paint);
                c.drawLine(5f, 12f, 19f, 12f, paint);
                break;
            case "add":
                rect.set(3f, 3f, 21f, 21f);
                c.drawRoundRect(rect, 5f, 5f, paint);
                c.drawLine(12f, 8f, 12f, 16f, paint);
                c.drawLine(8f, 12f, 16f, 12f, paint);
                break;
            case "home":
                path.moveTo(3.5f, 11f);
                path.lineTo(12f, 3.5f);
                path.lineTo(20.5f, 11f);
                path.lineTo(20.5f, 20.5f);
                path.lineTo(3.5f, 20.5f);
                path.close();
                paint.setStyle(Paint.Style.FILL);
                c.drawPath(path, paint);
                break;
            case "search":
                c.drawCircle(10.5f, 10.5f, 6.8f, paint);
                c.drawLine(15.6f, 15.6f, 20.5f, 20.5f, paint);
                break;
            case "reels":
                rect.set(3f, 3f, 21f, 21f);
                c.drawRoundRect(rect, 5f, 5f, paint);
                path.moveTo(10f, 8.2f);
                path.lineTo(16f, 12f);
                path.lineTo(10f, 15.8f);
                path.close();
                c.drawPath(path, paint);
                break;
            case "back":
                path.moveTo(15f, 4.5f);
                path.lineTo(7.5f, 12f);
                path.lineTo(15f, 19.5f);
                c.drawPath(path, paint);
                break;
            case "menu":
                c.drawLine(4f, 7f, 20f, 7f, paint);
                c.drawLine(4f, 12f, 20f, 12f, paint);
                c.drawLine(4f, 17f, 20f, 17f, paint);
                break;
            case "phone":
                path.moveTo(5f, 4f);
                path.lineTo(9f, 4f);
                path.lineTo(10.5f, 9f);
                path.lineTo(8.5f, 10.5f);
                path.cubicTo(9.6f, 13f, 11f, 14.4f, 13.5f, 15.5f);
                path.lineTo(15f, 13.5f);
                path.lineTo(20f, 15f);
                path.lineTo(20f, 19f);
                path.cubicTo(11f, 21f, 3f, 13f, 5f, 4f);
                c.drawPath(path, paint);
                break;
            default:
                rect.set(2.5f, 6.5f, 14.5f, 17.5f);
                c.drawRoundRect(rect, 3f, 3f, paint);
                path.moveTo(14.5f, 10.5f);
                path.lineTo(21.5f, 7f);
                path.lineTo(21.5f, 17f);
                path.lineTo(14.5f, 13.5f);
                c.drawPath(path, paint);
                break;
        }
        paint.setStyle(Paint.Style.FILL);
        c.restore();
    }

    /** A small unread dot on an icon, in the red dot color (the accent with the heart switch on). */
    private void dot(Canvas c, float cx, float cy, float r) {
        fill(p.background);
        c.drawCircle(cx, cy, r + 1.6f, paint);
        fill(p.dot);
        c.drawCircle(cx, cy, r, paint);
    }

    /** A carousel's dots under a post, the current one in the badge color. */
    private void carouselDots(Canvas c, float cx, float cy) {
        int rest = (p.subtext & 0x00FFFFFF) | 0x66000000;
        for (int i = 0; i < 4; i++) {
            fill(i == 0 ? p.badge : rest);
            c.drawCircle(cx + (i - 1.5f) * 7f, cy, i == 0 ? 2.6f : 2.2f, paint);
        }
    }

    /** A drawn photo: a sky, a sun and two hills. */
    private void photo(Canvas c, float l, float t, float w, float h, int variant) {
        photo(c, l, t, w, h, variant, 0f);
    }

    /** As {@link #photo(Canvas, float, float, float, float, int)}, its corners rounded by {@code radius}. */
    private void photo(Canvas c, float l, float t, float w, float h, int variant, float radius) {
        c.save();
        if (radius > 0f) {
            path.reset();
            float cap = Math.min(radius, Math.min(w, h) / 2f);
            rect.set(l, t, l + w, t + h);
            path.addRoundRect(rect, cap, cap, Path.Direction.CW);
            c.clipPath(path);
        } else {
            c.clipRect(l, t, l + w, t + h);
        }
        c.translate(l, t);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(skies[Math.floorMod(variant, skies.length)]);
        c.save();
        c.scale(1f, h);
        c.drawRect(0, 0, w, 1f, paint);
        c.restore();
        paint.setShader(null);
        paint.setColor(0xCCFFEBB8);
        c.drawCircle(w * 0.68f, h * 0.36f, h * 0.09f, paint);
        path.reset();
        path.moveTo(0, h * 0.78f);
        path.lineTo(w * 0.3f, h * 0.55f);
        path.lineTo(w * 0.6f, h * 0.76f);
        path.lineTo(w * 0.82f, h * 0.6f);
        path.lineTo(w, h * 0.74f);
        path.lineTo(w, h);
        path.lineTo(0, h);
        path.close();
        paint.setColor(0xFF3E2F4D);
        c.drawPath(path, paint);
        path.reset();
        path.moveTo(0, h * 0.9f);
        path.lineTo(w * 0.4f, h * 0.7f);
        path.lineTo(w * 0.8f, h * 0.92f);
        path.lineTo(w, h * 0.84f);
        path.lineTo(w, h);
        path.lineTo(0, h);
        path.close();
        paint.setColor(0xFF2A2440);
        c.drawPath(path, paint);
        c.restore();
    }

    /** The tab bar at the bottom, with the current tab filled. */
    private void tabBar(Canvas c, int current) {
        float top = h - 54f;
        fill(p.background);
        c.drawRect(0, top, W, h, paint);
        fill(p.line);
        c.drawRect(0, top, W, top + 0.8f, paint);
        for (int i = 0; i < TABS.length; i++) {
            float cx = 30f + i * 60f;
            icon(c, TABS[i], cx - 12f, top + 11f, 24f, p.icon);
        }
        float cx = 30f + 4 * 60f;
        avatar(c, cx, top + 23f, 11f, 3);
        if (current == 4) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.6f);
            paint.setColor(p.icon);
            if (avatars == LookSettings.AVATARS_ROUNDED) {
                rect.set(cx - 13.5f, top + 9.5f, cx + 13.5f, top + 36.5f);
                c.drawRoundRect(rect, 13.5f * ROUNDED_AVATAR, 13.5f * ROUNDED_AVATAR, paint);
            } else {
                c.drawCircle(cx, top + 23f, 13.5f, paint);
            }
            paint.setStyle(Paint.Style.FILL);
        }
    }

    // endregion

    // region Screens

    private void home(Canvas c) {
        // The top row: the name and two icons, with an unread dot on the heart.
        homeHeader(c);
        icon(c, "heart", W - 70f, 24f, 22f, p.icon);
        dot(c, W - 52f, 28f, 3.6f);
        icon(c, "send", W - 38f, 24f, 22f, p.icon);

        // Stories. Large stories: bigger pictures, so a little more room before the post.
        boolean large = values.largeStories;
        float shift = large ? 10f : 0f;
        float cy = 90f + (large ? 5f : 0f), r = large ? 22f * LayoutStories.FACTOR : 22f, step = large ? 62f : 56f;
        for (int i = 0; i < STORY_NAMES.length; i++) {
            float cx = (large ? 36f : 38f) + i * step;
            if (i > 0) ring(c, cx, cy, r + 4f, 2.2f);
            avatar(c, cx, cy, r, i + 4);
            if (i == 0) {
                fill(p.background);
                c.drawCircle(cx + r * 0.72f, cy + r * 0.72f, 8.6f, paint);
                fill(p.accent);
                c.drawCircle(cx + r * 0.72f, cy + r * 0.72f, 6.8f, paint);
                icon(c, "plus", cx + r * 0.72f - 5f, cy + r * 0.72f - 5f, 10f, p.onAccent);
            }
            sayCentered(c, STORY_NAMES[i], cx, cy + r + 18f, 9f, i == 0 ? p.subtext : p.text, false);
        }

        // A post. With cards its rows (header, media, buttons, caption) share one side inset
        // and sit on one card; without, only the media keeps that inset when it is rounded.
        float top = 148f + shift, photoTop = top + 44f, photoBottom = photoTop + PHOTO_H;
        float postTop = top - 6f, postBottom = photoBottom + 74f;
        float side = units(SIDE_INSET_DP);
        float rowL = postCards ? side : 0f, rowR = W - rowL;
        float margin = postCards || postCorners > 0 ? side : 0f;
        float cardRadius = units(Math.max(postCorners, MIN_CARD_RADIUS_DP));
        if (postCards) {
            round(c, rowL, postTop, rowR, postBottom, cardRadius, cardColor());
        }
        if (glowOn && glowBuilt) {
            // As the rows in the app: a row lower than the strip gets the whole strip pressed in.
            float length = units(PostGlow.stripDp(glowSpread / 100f));
            // Without cards the light keeps to the rounded media's inset, as in the app.
            float glowL = margin, glowR = W - margin;
            // The header row above the picture, rounded at the top as the card's first row.
            c.save();
            rect.set(glowL, postTop, glowR, photoTop);
            if (postCards) {
                path.reset();
                radii[0] = radii[1] = radii[2] = radii[3] = cardRadius;
                radii[4] = radii[5] = radii[6] = radii[7] = 0f;
                path.addRoundRect(rect, radii, Path.Direction.CW);
                c.clipPath(path);
            } else {
                c.clipRect(rect);
            }
            rect.set(glowL, photoTop - Math.min(length, photoTop - postTop), glowR, photoTop);
            c.drawBitmap(glowAbove, null, rect, glowPaint);
            c.restore();
            // The buttons and caption row below it.
            c.save();
            c.clipRect(glowL, photoBottom, glowR, postBottom);
            rect.set(glowL, photoBottom, glowR, photoBottom + Math.min(length, postBottom - photoBottom));
            c.drawBitmap(glowBelow, null, rect, glowPaint);
            c.restore();
        }
        if (postCards && !dark) {
            // Light cards get a hairline edge in the separator color.
            paint.setShader(null);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(pixel);
            paint.setColor(p.line);
            rect.set(rowL + pixel / 2f, postTop + pixel / 2f, rowR - pixel / 2f, postBottom);
            c.drawRoundRect(rect, cardRadius, cardRadius, paint);
            paint.setStyle(Paint.Style.FILL);
        }
        ring(c, rowL + 26f, top + 20f, 15f, 1.6f);
        avatar(c, rowL + 26f, top + 20f, 12.5f, 0);
        say(c, USERS[0], rowL + 48f, top + 18f, 11f, p.text, true);
        say(c, "Lake Bled", rowL + 48f, top + 31f, 9f, p.text, false);
        // A small chip.
        round(c, rowR - 100f, top + 10f, rowR - 46f, top + 30f, button(CHIP_RADIUS, 20f), p.surface);
        sayCentered(c, "Follow", rowR - 73f, top + 24f, 9f, p.text, true);
        icon(c, "menu", rowR - 36f, top + 10f, 18f, p.icon);
        // In a card the media lines up with the card's edges and only rounds where it starts the
        // card; here the header row comes first, so it stays square. As in the app, the inset
        // crops the picture's sides instead of squeezing it.
        c.save();
        float photoRadius = postCards ? 0f : units(postCorners);
        if (photoRadius > 0f) {
            path.reset();
            rect.set(margin, photoTop, W - margin, photoBottom);
            path.addRoundRect(rect, photoRadius, photoRadius, Path.Direction.CW);
            c.clipPath(path);
        } else {
            c.clipRect(margin, photoTop, W - margin, photoBottom);
        }
        photo(c, 0f, photoTop, W, PHOTO_H, 0, 0f);
        c.restore();
        float ay = photoBottom + 8f;
        icon(c, "heartFill", rowL + 12f, ay, 24f, p.heart);
        icon(c, "comment", rowL + 46f, ay, 24f, p.icon);
        icon(c, "send", rowL + 80f, ay, 24f, p.icon);
        icon(c, "save", rowR - 36f, ay, 24f, p.icon);
        // The post is a carousel: its dots sit between the buttons.
        carouselDots(c, W / 2f, ay + 12f);
        say(c, "1,204 likes", rowL + 14f, ay + 42f, 11.5f, p.text, true);
        float x = say(c, USERS[0], rowL + 14f, ay + 58f, 11f, p.text, true);
        say(c, " Golden hour never misses", x, ay + 58f, 11f, p.text, false);
        nextPost(c, postBottom + units(POST_GAP_DP * spacing(values.density)), rowL, rowR, cardRadius);
        tabBar(c, 0);
    }

    /** What Spacing does to the room under each post, as LayoutSpacing has it. */
    private static float spacing(int density) {
        return density == LookSettings.DENSITY_COMPACT ? 0.6f : density == LookSettings.DENSITY_ROOMY ? 1.5f : 1f;
    }

    /** The top of the next post from {@code top}, as far as it shows above the tab bar. */
    private void nextPost(Canvas c, float top, float rowL, float rowR, float cardRadius) {
        if (postCards) {
            round(c, rowL, top, rowR, h + cardRadius, cardRadius, cardColor());
            if (!dark) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(pixel);
                paint.setColor(p.line);
                rect.set(rowL + pixel / 2f, top + pixel / 2f, rowR - pixel / 2f, h + cardRadius);
                c.drawRoundRect(rect, cardRadius, cardRadius, paint);
                paint.setStyle(Paint.Style.FILL);
            }
        }
        float row = top + 6f;
        ring(c, rowL + 26f, row + 20f, 15f, 1.6f);
        avatar(c, rowL + 26f, row + 20f, 12.5f, 1);
        say(c, USERS[1], rowL + 48f, row + 24f, 11f, p.text, true);
    }

    /** The top left of Home: the logo, a greeting or the user's own text. */
    private void homeHeader(Canvas c) {
        if (header == LookSettings.HEADER_LOGO) {
            // Instagram's name is a picture in one color, which goes with the icons.
            sayIn(c, "Instagram", 16f, 42f, 21f, p.icon, BOLD);
            return;
        }
        String s = header == LookSettings.HEADER_GREETING ? HomeHeader.greetingText() : headerText.trim();
        if (s.isEmpty()) {
            // The app keeps the logo while there is no text.
            sayIn(c, "Instagram", 16f, 42f, 21f, p.icon, BOLD);
            return;
        }
        float size = 19f * textScale;
        words.setTextSize(size);
        words.setTypeface(faceBold);
        // Stays clear of the two icons.
        float room = W - 90f - 16f;
        float wide = words.measureText(s);
        if (wide > room) size *= room / wide;
        sayIn(c, s, 16f, 42f, size, p.text, faceBold);
    }

    private void profile(Canvas c) {
        icon(c, "back", 12f, 24f, 22f, p.icon);
        say(c, "maya.lens", 40f, 41f, 16f, p.text, true);
        icon(c, "add", W - 66f, 24f, 22f, p.icon);
        icon(c, "menu", W - 36f, 24f, 22f, p.icon);
        dot(c, W - 15f, 27f, 3.6f);

        // Picture and numbers.
        float cx = 48f, cy = 100f;
        ring(c, cx, cy, 36f, 2.6f);
        avatar(c, cx, cy, 32f, 0);
        for (int i = 0; i < COUNTS.length; i++) {
            float x = 144f + i * 68f;
            sayCentered(c, COUNTS[i], x, cy - 2f, 15f, p.text, true);
            sayCentered(c, COUNT_LABELS[i], x, cy + 14f, 9.5f, p.subtext, false);
        }
        say(c, "Maya Lens", 16f, 160f, 12f, p.text, true);
        say(c, "Photos, light and long walks", 16f, 176f, 10.5f, p.text, false);

        // The buttons: Edit profile and Share profile.
        float by = 192f, br = button(BUTTON_RADIUS, 32f);
        round(c, 16f, by, 150f, by + 32f, br, p.surface);
        sayCentered(c, "Edit profile", 83f, by + 20f, 11f, p.text, true);
        round(c, 156f, by, 284f, by + 32f, br, p.surface);
        sayCentered(c, "Share profile", 220f, by + 20f, 11f, p.text, true);

        // Highlights.
        for (int i = 0; i < 4; i++) {
            float hx = 40f + i * 66f, hy = 270f;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.4f);
            paint.setColor(p.line);
            c.drawCircle(hx, hy, 25f, paint);
            paint.setStyle(Paint.Style.FILL);
            if (i == 0) {
                icon(c, "plus", hx - 10f, hy - 10f, 20f, p.icon);
            } else {
                avatar(c, hx, hy, 21f, i + 1);
            }
            sayCentered(c, HIGHLIGHTS[i], hx, hy + 40f, 9f, p.text, false);
        }

        // The tabs of the grid.
        float ty = 336f;
        icon(c, "add", W / 4f - 11f, ty, 22f, p.icon);
        icon(c, "reels", W * 3f / 4f - 11f, ty, 22f, p.subtext);
        fill(p.icon);
        c.drawRect(0, ty + 30f, W / 2f, ty + 31.6f, paint);
        fill(p.line);
        c.drawRect(W / 2f, ty + 30.8f, W, ty + 31.6f, paint);

        // The grid.
        float cell = (W - 2f) / 3f, gy = ty + 33f;
        for (int i = 0; i < 6; i++) {
            float gx = (i % 3) * (cell + 1f), yy = gy + (i / 3) * (cell + 1f);
            if (yy > h - 54f) break;
            photo(c, gx, yy, cell, cell, i);
        }
        tabBar(c, 4);
    }

    private void chat(Canvas c) {
        // Top bar.
        icon(c, "back", 10f, 28f, 22f, p.icon);
        avatar(c, 52f, 40f, 15f, 1);
        say(c, USERS[1], 74f, 38f, 12.5f, p.text, true);
        say(c, "Active now", 74f, 51f, 9f, p.subtext, false);
        icon(c, "phone", W - 66f, 28f, 20f, p.icon);
        icon(c, "video", W - 36f, 28f, 22f, p.icon);
        fill(p.line);
        c.drawRect(0, 68f, W, 68.8f, paint);

        // Messages: theirs on the left, yours in the bubble color on the right.
        float y = 92f;
        for (String[] line : LINES) {
            boolean mine = line[0].equals("1");
            words.setTextSize(11f * textScale);
            words.setTypeface(face);
            float w = words.measureText(line[1]) + 24f;
            float left = mine ? W - 14f - w : 46f;
            if (!mine) avatar(c, 28f, y + 16f, 10f, 1);
            round(c, left, y, left + w, y + 32f, corner(BUBBLE_RADIUS), mine ? p.bubble : p.surface);
            say(c, line[1], left + 12f, y + 20f, 11f, mine ? p.onBubble : p.text, false);
            y += 42f;
        }
        say(c, "Seen", W - 40f, y + 4f, 9f, p.subtext, false);

        // A shared post, in a card.
        float cl = 46f, ct = y + 22f, cr = 190f, cb = ct + 118f;
        round(c, cl, ct, cr, cb, corner(CARD_RADIUS), p.surface);
        c.save();
        path.reset();
        rect.set(cl, ct, cr, ct + 82f);
        float cardR = Math.min(corner(CARD_RADIUS), 41f);
        radii[0] = radii[1] = radii[2] = radii[3] = cardR;
        radii[4] = radii[5] = radii[6] = radii[7] = 0f;
        path.addRoundRect(rect, radii, Path.Direction.CW);
        c.clipPath(path);
        photo(c, cl, ct, cr - cl, 82f, 1);
        c.restore();
        say(c, USERS[0], cl + 10f, ct + 99f, 9.5f, p.text, true);
        say(c, "Lake Bled", cl + 10f, ct + 110f, 8f, p.subtext, false);

        // The message field.
        float fy = h - 62f;
        round(c, 12f, fy, W - 12f, fy + 40f, 20f, p.surface);
        fill(p.accent);
        c.drawCircle(32f, fy + 20f, 12f, paint);
        icon(c, "plus", 26f, fy + 14f, 12f, p.onAccent);
        say(c, "Message...", 52f, fy + 24f, 11f, p.subtext, false);
        icon(c, "heart", W - 40f, fy + 9f, 22f, p.icon);
    }

    // endregion
}
