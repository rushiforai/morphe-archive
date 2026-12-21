package app.southstar21.extension.instagram.look;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Looper;
import android.os.PowerManager;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.ImageView;

import app.southstar21.extension.shared.settings.ColorMath;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.WeakHashMap;
import app.southstar21.extension.instagram.Health;

/**
 * Glow: a soft light in each feed post's own colors, next to the picture.
 *
 * When Instagram shows a feed picture, it is sampled at 16 points (a 4x4 grid, a few pixels per
 * cell, read straight from the bitmap, nothing is copied). The top and the bottom line of those
 * colors become two small strips that fade out away from the picture. The rows right above and
 * below the picture (the header and the buttons) draw them in their background, see
 * {@link PostShapes}. The rows scroll with the post, so nothing runs per frame.
 *
 * Text has to stay readable on the light, so each texel of a strip is held to a luminance bound
 * for what it ends up as over the page or the card, worked out when the strip is made: where the
 * light would break it, the texel's color moves toward the background, its alpha stays the smooth
 * fade, so the light never steps. The studio's preview builds its strips with the same
 * {@link #texels} call, so the two always match.
 */
public final class PostGlow {
    private PostGlow() {
    }

    private static final String TAG = "southstar21/Look";
    /** Where it records that it stopped working. */
    private static final Health.Feature FEATURE = Health.feature("Look", "Glow on posts");

    static final int GRID = 4;
    static final int PER_CELL = 3;
    /** A strip's size in texels, in the feed and in the preview. */
    static final int STRIP_W = 48;
    static final int STRIP_H = 48;

    /** Colors keep their hue and get this much more saturation. */
    private static final float SATURATION = 1.3f;
    /** Peak alpha, next to the picture: base + span * strength (0 to 1). */
    private static final float ALPHA_BASE = 0.4f;
    private static final float ALPHA_SPAN = 0.6f;
    /** Reach from the picture in dp: base + span * spread (0 to 1). */
    private static final float REACH_BASE_DP = 32;
    private static final float REACH_SPAN_DP = 64;
    /** The light stays full up to this part of the reach, then fades out with a smoothstep. */
    private static final float FADE_START = 0.2f;
    /** From this part of the strip on the light eases out once more, so it ends without an edge. */
    private static final float END_FADE_START = 0.4f;

    /** Dark mode: luminance caps over the page (black) and over a card, keeping #A8A8A8 text at 4.5:1. */
    private static final float DARK_CAP = 0.045f;
    private static final float DARK_CARD_CAP = 0.048f;
    /** Light mode: luminance floor under secondary text. */
    private static final float LIGHT_FLOOR = 0.945f;
    /**
     * Light cards are a shade under the page, so already below that floor. The light may take this
     * much of a card's luminance, about down to Instagram's own secondary background.
     */
    private static final float LIGHT_CARD_KEEP = 0.95f;
    /** Light mode: the floor next to the picture, where only icons and counts sit. */
    private static final float LIGHT_ICON_FLOOR = 0.55f;
    /** Below the picture the icon zone's bound blends into the text's over these distances. */
    private static final float ICON_ZONE_DP = 36;
    private static final float ICON_ZONE_END_DP = 52;
    /** The post buttons and the like heart keep this contrast on the light. */
    private static final float ICON_CONTRAST = 3f;
    /** Instagram's like red, when Look doesn't color the heart. */
    private static final int LIKE_RED = 0xFFFF3040;

    /** Steps of the way from the background to a color that the bound is looked up in. */
    private static final int STEPS = 32;
    /** Room for rounding, in 8-bit steps: the texel's color, then Android's premultiplying. */
    private static final float ROUNDING = 1f;

    /** Without cards the light fades out sideways over this much, so it ends soft at the media's sides. */
    private static final float SOFT_SIDE_DP = 32;

    /** Failed pictures (one recycled on another thread, say) before the glow turns off for good. */
    private static final int MAX_FAILURES = 5;
    /** Pictures that went fine after which earlier failures are forgotten. */
    private static final int FORGIVE_AFTER = 100;

    private static boolean ready;
    private static boolean enabled;
    /** The glow follows a playing video, see {@link GlowVideo}. */
    private static boolean video;
    /** Reels or chats have a glow of their own, which take their pictures from the same hook. */
    private static boolean others;
    private static boolean cards;
    /** The rows' sides are inset as the media's: cards, or rounded media. */
    private static boolean inset;
    private static float strength;
    private static float spread;
    private static float stripDp;
    private static boolean failed;
    private static int failures;
    private static int successes;

    /** The like heart's and the post buttons' colors by day [0] and by night [1], once read. */
    private static final boolean[] COLORS_READ = new boolean[2];
    private static final int[] HEART = new int[2];
    private static final int[] ICON = new int[2];

    private static int idPhoto, idCarouselImage, idCarouselVideoImage;

    private static final WeakHashMap<Bitmap, Strips> STRIPS = new WeakHashMap<>();
    private static final WeakHashMap<View, Post> POSTS = new WeakHashMap<>();
    private static PowerManager power;

    /** sRGB byte to linear light. */
    static final float[] LINEAR = new float[256];
    // Scratch for texels(), which only runs on the main thread.
    private static final float[] HSV = new float[3];
    private static final int[] EDGE = new int[GRID];
    private static final float[] BOUNDS = new float[STRIP_H];
    private static final int[] TEXELS = new int[STRIP_W * STRIP_H];
    private static final int[] SAMPLED = new int[GRID * GRID];
    private static final float[] LUM = new float[STEPS + 1];
    /** The step {@link #reach} found last, where the next texel down the column starts looking. */
    private static int lastStep;

    static {
        for (int i = 0; i < 256; i++) {
            double c = i / 255.0;
            LINEAR[i] = (float) (c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4));
        }
    }

    /** Whether the glow is on. Read once. */
    static boolean enabled() {
        if (!ready) init();
        return enabled;
    }

    /** Whether the glow follows a playing video. */
    static boolean videoMode() {
        if (!ready) init();
        return enabled && video;
    }

    /** How far the strips reach from the picture, in dp. */
    static float stripDp() {
        if (!ready) init();
        return stripDp;
    }

    private static void init() {
        ready = true;
        try {
            boolean active = LookEngine.supported() && LookPatch.SETTINGS.isActive();
            int mode = active ? LookSettings.postGlow() : LookSettings.GLOW_OFF;
            enabled = mode == LookSettings.GLOW_PICTURE || mode == LookSettings.GLOW_VIDEO;
            video = mode == LookSettings.GLOW_VIDEO;
            others = active && (ReelGlow.enabled() || ChatMediaGlow.enabled());
            if (!enabled) return;
            spread = LookSettings.GLOW_SPREAD.get() / 100f;
            strength = LookSettings.GLOW_STRENGTH.get() / 100f;
            cards = LookSettings.postCards();
            inset = cards || LookSettings.postCorners() > 0;
            stripDp = stripDp(spread);
        } catch (Throwable t) {
            fail(t);
        }
    }

    private static void fail(Throwable t) {
        Health.report(FEATURE, t);
        failed = true;
        enabled = false;
    }

    /** One picture went wrong: it gets no glow. Only repeated failures turn the glow off. */
    private static void skip(Throwable t) {
        failures++;
        successes = 0;
        if (failures >= MAX_FAILURES) fail(t);
        else if (failures == 1) Log.w(TAG, "Glow skipped a picture: " + t);
    }

    /** A picture went fine: after enough of them, a few scattered failures are forgotten. */
    private static void succeeded() {
        if (failures == 0) return;
        if (++successes >= FORGIVE_AFTER) {
            failures = 0;
            successes = 0;
        }
    }

    /**
     * The picture an Instagram image view shows now, or null. The patch replaces this with
     * Instagram's own lookup, which also reads its image pipeline's drawable.
     */
    public static Bitmap bitmapOf(ImageView view) {
        Drawable d = view.getDrawable();
        return d instanceof BitmapDrawable ? ((BitmapDrawable) d).getBitmap() : null;
    }

    /** Hook: Instagram set a final picture on an image view. */
    public static void onImage(ImageView view) {
        if (view == null) return;
        try {
            if (!ready) init();
            if (!enabled && !others) return;
            if (Looper.myLooper() != Looper.getMainLooper()) return;
            if (enabled && !failed && isFeedMedia(view)) {
                feedImage(view);
                return;
            }
            // Reels and chats pause on Battery Saver like the feed.
            if (others && !powerSave(view.getContext())) {
                ReelGlow.onImage(view);
                ChatMediaGlow.onImage(view);
            }
        } catch (Throwable t) {
            skip(t);
        }
    }

    private static void feedImage(ImageView view) {
        try {
            Bitmap bitmap = bitmapOf(view);
            if (bitmap == null || bitmap.isRecycled()) return;
            if (powerSave(view.getContext())) return;
            Strips strips = strips(bitmap, view.getContext());
            if (strips == null) return;
            View row = findRow(view);
            Post post = POSTS.get(row);
            if (post == null) {
                post = new Post();
                POSTS.put(row, post);
            }
            post.set(view, bitmap, strips);
            if (video) {
                post.findVideo(view);
                GlowVideo.kick();
            }
            invalidateAround(row);
            succeeded();
        } catch (Throwable t) {
            skip(t);
        }
    }

    /**
     * Hook: a carousel's scroll state changed. When it comes to rest on a page, the rows next to
     * it draw again, so the light follows the page.
     */
    public static void onPagerState(View pager, Object state) {
        if (failed || pager == null || !(state instanceof Enum)) return;
        try {
            if (!ready) init();
            if (!enabled || !"IDLE".equals(((Enum<?>) state).name())) return;
            View row = findRow(pager);
            if (POSTS.containsKey(row)) invalidateAround(row);
        } catch (Throwable t) {
            skip(t);
        }
    }

    /** The rows next to the picture draw the light. */
    private static void invalidateAround(View row) {
        ViewParent p = row.getParent();
        if (!(p instanceof ViewGroup)) return;
        ViewGroup list = (ViewGroup) p;
        int at = list.indexOfChild(row);
        if (at > 0) list.getChildAt(at - 1).invalidate();
        if (at >= 0 && at + 1 < list.getChildCount()) list.getChildAt(at + 1).invalidate();
    }

    /**
     * The strip [row] draws next to the picture of [mediaRow]: [above] when [row] is above it.
     * Null unless the two are next to each other in the same list (a recycled media row may show
     * another post by now) and the media row shows a sampled picture. Runs in draw, so it only
     * looks things up.
     */
    static Bitmap strip(View row, View mediaRow, boolean above) {
        if (failed || row == null || mediaRow == null) return null;
        ViewParent parent = row.getParent();
        if (parent == null || mediaRow.getParent() != parent) return null;
        int apart = above ? row.getBottom() - mediaRow.getTop() : mediaRow.getBottom() - row.getTop();
        if (apart > 1 || apart < -1) return null;
        Post post = POSTS.get(mediaRow);
        if (post == null) return null;
        try {
            Entry e = post.current(mediaRow);
            if (e == null) return null;
            boolean night = night(row.getContext());
            if (e.live && e.liveNight == night) return above ? e.liveAbove : e.liveBelow;
            if (e.strips.night != night) return null;
            return above ? e.strips.above : e.strips.below;
        } catch (Throwable t) {
            skip(t);
            return null;
        }
    }

    private static boolean night(Context context) {
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    private static boolean powerSave(Context context) {
        if (power == null) {
            power = (PowerManager) context.getApplicationContext().getSystemService(Context.POWER_SERVICE);
        }
        return power != null && power.isPowerSaveMode();
    }

    private static int id(View v, String name) {
        return v.getResources().getIdentifier(name, "id", v.getContext().getPackageName());
    }

    private static boolean isFeedMedia(View v) {
        if (idPhoto == 0) {
            idPhoto = id(v, "row_feed_photo_imageview");
            idCarouselImage = id(v, "carousel_image");
            idCarouselVideoImage = id(v, "carousel_video_image");
        }
        // The picture sits in a progress wrapper that carries the id.
        for (int i = 0; i < 2 && v != null; i++) {
            int id = v.getId();
            if (id != View.NO_ID && (id == idPhoto || id == idCarouselImage || id == idCarouselVideoImage)) return true;
            ViewParent p = v.getParent();
            v = p instanceof View ? (View) p : null;
        }
        return false;
    }

    /** The list row that holds the view, or its top view while it is not in a list. */
    private static View findRow(View media) {
        View v = media;
        while (true) {
            ViewParent p = v.getParent();
            if (!(p instanceof View) || PostShapes.isList(p)) return v;
            v = (View) p;
        }
    }

    /**
     * 16 colors into [out]: the average of a few points in each cell of a 4x4 grid. False if the
     * bitmap can't be read.
     */
    static boolean sample(Bitmap bitmap, int[] out) {
        if (bitmap.getConfig() == Bitmap.Config.HARDWARE) return false;
        int w = bitmap.getWidth(), h = bitmap.getHeight();
        if (w <= 0 || h <= 0) return false;
        for (int cy = 0; cy < GRID; cy++) {
            for (int cx = 0; cx < GRID; cx++) {
                int r = 0, g = 0, b = 0;
                for (int ky = 0; ky < PER_CELL; ky++) {
                    for (int kx = 0; kx < PER_CELL; kx++) {
                        int x = Math.min(w - 1, (int) ((cx + (kx + 0.5f) / PER_CELL) / GRID * w));
                        int y = Math.min(h - 1, (int) ((cy + (ky + 0.5f) / PER_CELL) / GRID * h));
                        int c = bitmap.getPixel(x, y);
                        r += Color.red(c);
                        g += Color.green(c);
                        b += Color.blue(c);
                    }
                }
                int n = PER_CELL * PER_CELL;
                out[cy * GRID + cx] = Color.rgb(r / n, g / n, b / n);
            }
        }
        return true;
    }

    private static Strips strips(Bitmap bitmap, Context context) {
        boolean night = night(context);
        int generation = bitmap.getGenerationId();
        Strips cached = STRIPS.get(bitmap);
        if (cached != null && cached.night == night && cached.generation == generation) return cached;
        int[] colors = SAMPLED;
        if (!sample(bitmap, colors)) return null;
        environment(context, night);
        Strips out = new Strips(strip(colors, true, night, envBg, envHeart, envIcon, envWidthDp),
                strip(colors, false, night, envBg, envHeart, envIcon, envWidthDp), night, generation);
        STRIPS.put(bitmap, out);
        return out;
    }

    /** What strips are made over: set by {@link #environment}. */
    private static int envBg, envHeart, envIcon;
    private static float envWidthDp;

    private static void environment(Context context, boolean night) {
        int mode = night ? 1 : 0;
        if (!COLORS_READ[mode]) readColors(context, night);
        int page = PostShapes.pageColor(context, night);
        int bg = page;
        if (cards) {
            int card = PostShapes.cardColor(context);
            bg = over(card, page);
        }
        DisplayMetrics dm = context.getResources().getDisplayMetrics();
        envWidthDp = dm.widthPixels / dm.density - (inset ? 2 * PostShapes.SIDE_INSET_DP : 0);
        envBg = bg;
        envHeart = HEART[mode];
        envIcon = ICON[mode];
    }

    /** The heart and button colors Look paints in this mode, as the studio's preview has them too. */
    private static void readColors(Context context, boolean night) {
        int mode = night ? 1 : 0;
        COLORS_READ[mode] = true;
        try {
            LookSettings.Values v = LookSettings.read(context);
            Palette.Preview p = Palette.preview(v, night);
            HEART[mode] = p.heart;
            ICON[mode] = v.icons ? p.icon : 0;
        } catch (Throwable t) {
            HEART[mode] = LIKE_RED;
            ICON[mode] = 0;
        }
    }

    private static Bitmap strip(int[] colors, boolean above, boolean night, int bg, int heart, int icon,
                                float widthDp) {
        texels(colors, above, bg, night, cards, strength, spread, heart, icon, widthDp, TEXELS);
        Bitmap bm = Bitmap.createBitmap(STRIP_W, STRIP_H, Bitmap.Config.ARGB_8888);
        bm.setPixels(TEXELS, 0, STRIP_W, 0, 0, STRIP_W, STRIP_H);
        return bm;
    }

    /** [c] drawn over the opaque [bg]. */
    private static int over(int c, int bg) {
        float a = Color.alpha(c) / 255f;
        return Color.rgb(ColorMath.mixInt(Color.red(bg), Color.red(c), a), ColorMath.mixInt(Color.green(bg), Color.green(c), a),
                ColorMath.mixInt(Color.blue(bg), Color.blue(c), a));
    }

    private static float smoothstep(float e0, float e1, float x) {
        float t = Math.max(0, Math.min(1, (x - e0) / (e1 - e0)));
        return t * t * (3 - 2 * t);
    }

    private static float luminance(float r, float g, float b) {
        return 0.2126f * LINEAR[Math.round(r)] + 0.7152f * LINEAR[Math.round(g)] + 0.0722f * LINEAR[Math.round(b)];
    }

    static float luminance(int c) {
        return luminance(Color.red(c), Color.green(c), Color.blue(c));
    }

    /**
     * The bound an icon of [color] puts on the light's luminance for [ICON_CONTRAST]: an upper one
     * in dark mode, a lower one in light mode. Where the plain background itself falls short, the
     * light may take at most a tenth off what it has there.
     */
    private static float iconBound(int color, float lbg, boolean night) {
        float li = luminance(color);
        float onBg = (Math.max(li, lbg) + 0.05f) / (Math.min(li, lbg) + 0.05f);
        float ratio = onBg >= ICON_CONTRAST ? ICON_CONTRAST : onBg * 0.9f;
        if (night) return li > lbg ? (li + 0.05f) / ratio - 0.05f : 1;
        return li < lbg ? ratio * (li + 0.05f) - 0.05f : 0;
    }

    /** How far a strip reaches from the picture, in dp, for a spread of 0 to 1. */
    static float stripDp(float spread) {
        return REACH_BASE_DP + REACH_SPAN_DP * spread;
    }

    /**
     * One edge of a picture as strip texels, for the feed and for the studio's preview alike.
     *
     * [colors]: the 16 sampled colors, row by row. [above]: the strip sits above the picture and
     * takes its top line of colors, else the bottom one. [bg]: the opaque color the strip is drawn
     * on. [strength] and [spread]: 0 to 1. [heart]: the like heart's color. [icon]: the post
     * buttons' color, 0 when they keep Instagram's. [widthDp]: the strip's width on screen; without
     * [cards] the light fades out at its sides.
     *
     * The colors are stretched across and fade out away from the picture. Each row first takes as
     * much of the color as its luminance bound over [bg] allows at the peak alpha (see {@link #reach}),
     * never more than the row before it, then the smooth fade takes the alpha down. Where the bound
     * holds the light back, the color moves toward the background instead of the alpha stepping,
     * and the fade still shows all the way, so the light never steps and never ends in an edge.
     * Writes STRIP_W by STRIP_H straight ARGB texels to [out], row by row, the picture's side first
     * in the strip below it. Allocates nothing; main thread only.
     */
    static void texels(int[] colors, boolean above, int bg, boolean night, boolean cards, float strength,
                       float spread, int heart, int icon, float widthDp, int[] out) {
        int line = above ? 0 : GRID - 1;
        for (int i = 0; i < GRID; i++) EDGE[i] = saturate(colors[line * GRID + i]);
        float lengthDp = stripDp(spread);
        float peak = ALPHA_BASE + ALPHA_SPAN * strength;
        float lbg = luminance(bg);
        float icons;
        if (night) {
            icons = iconBound(heart, lbg, true);
            if (icon != 0) icons = Math.min(icons, iconBound(icon, lbg, true));
        } else {
            icons = iconBound(heart, lbg, false);
            if (icon != 0) icons = Math.max(icons, iconBound(icon, lbg, false));
        }
        float cap = cards ? DARK_CARD_CAP : DARK_CAP;
        float floor = cards ? Math.min(LIGHT_FLOOR, lbg * LIGHT_CARD_KEEP) : LIGHT_FLOOR;
        for (int j = 0; j < STRIP_H; j++) {
            float dist = (j + 0.5f) / STRIP_H * lengthDp;
            // Below the picture, the first 36 dp hold only icons and counts.
            float zone = above ? 0 : 1 - smoothstep(ICON_ZONE_DP, ICON_ZONE_END_DP, dist);
            BOUNDS[j] = night ? cap + (Math.min(cap, icons) - cap) * zone
                    : floor + (Math.max(LIGHT_ICON_FLOOR, icons) - floor) * zone;
        }

        int br = Color.red(bg), bgG = Color.green(bg), bb = Color.blue(bg);
        // Rounding (the color's and Android's premultiplying) may take a texel this far the wrong way.
        float m = night ? ROUNDING : -ROUNDING;
        for (int x = 0; x < STRIP_W; x++) {
            float u = (x + 0.5f) / STRIP_W;
            float fx = Math.max(0, Math.min(GRID - 1, u * GRID - 0.5f));
            int x0 = Math.min(GRID - 2, (int) fx);
            float t = smoothstep(0, 1, fx - x0);
            int a = EDGE[x0], b = EDGE[x0 + 1];
            int cr = ColorMath.mixInt(Color.red(a), Color.red(b), t);
            int cg = ColorMath.mixInt(Color.green(a), Color.green(b), t);
            int cb = ColorMath.mixInt(Color.blue(a), Color.blue(b), t);
            // What the texel ends up as over the background, at each step of the way from it to the
            // color. Each step keeps the farthest any step up to it went, so a part of the way that
            // meets the bound has the whole way before it meeting it too.
            for (int i = 0; i <= STEPS; i++) {
                float k = i / (float) STEPS;
                float l = luminanceOf(br + (cr - br) * k + m, bgG + (cg - bgG) * k + m, bb + (cb - bb) * k + m);
                LUM[i] = i == 0 ? l : night ? Math.max(l, LUM[i - 1]) : Math.min(l, LUM[i - 1]);
            }
            // Without cards the light fades out sideways, so it has no edge at the media's sides.
            float sides = cards ? 1 : smoothstep(0, SOFT_SIDE_DP, Math.min(u, 1 - u) * widthDp);
            lastStep = 0;
            int peakAlpha = (int) (peak * 255 + 0.5f);
            float most = peakAlpha / 255f, k = most;
            int rgb = (cr << 16) | (cg << 8) | cb;
            float lastBound = Float.NaN;
            for (int j = 0; j < STRIP_H; j++) {
                float dist = (j + 0.5f) / STRIP_H * lengthDp;
                // How far toward the color this row may go at the peak: its bound's answer, but never
                // more than the rows nearer the picture, so the light only ever fades away from it.
                // Rows next to the picture often repeat the one before.
                if (BOUNDS[j] != lastBound) {
                    lastBound = BOUNDS[j];
                    float row = Math.min(k, reach(LUM, most, BOUNDS[j], night));
                    if (row != k || j == 0) {
                        k = row;
                        rgb = (cr << 16) | (cg << 8) | cb;
                        if (k < most) {
                            // The rest of the way is the background: the color moves toward it.
                            float keep = k / most;
                            rgb = (toward(br, cr, keep) << 16) | (toward(bgG, cg, keep) << 8) | toward(bb, cb, keep);
                        }
                    }
                }
                // Then the fade, on the alpha alone: less alpha only moves the texel back along the
                // way it came, so it stays within its bound wherever the fade is.
                float fade = 1 - smoothstep(FADE_START, 1, dist / lengthDp);
                fade *= 1 - smoothstep(END_FADE_START, 1, dist / lengthDp);
                int alpha = (int) (peakAlpha * fade * sides + 0.5f);
                int y = above ? STRIP_H - 1 - j : j;
                // Straight ARGB: setPixels premultiplies it.
                out[y * STRIP_W + x] = (alpha << 24) | rgb;
            }
        }
    }

    /**
     * How far from the background toward the color a texel may go, at most [most] (its alpha), with
     * [lum] the results along that way (STEPS + 1 of them, never turning back toward the bound)
     * and [bound] the luminance it must stay within. Read between the steps, so the answer changes
     * smoothly with the color, the alpha and the bound.
     */
    private static float reach(float[] lum, float most, float bound, boolean night) {
        if (most <= 0) return 0;
        float pos = most * STEPS;
        int top = Math.min(STEPS - 1, (int) pos);
        // The steps never turn back, so if the next step passes, all before it do.
        if (passes(lum[top + 1], bound, night)) return most;
        float atMost = lum[top] + (lum[top + 1] - lum[top]) * (pos - top);
        if (passes(atMost, bound, night)) return most;
        if (!passes(lum[0], bound, night)) return 0;
        // The last step that passes, at or below [top]; the bound is crossed after it. The texel
        // before in the column crossed it nearby, so walk from there.
        int lo = Math.min(lastStep, top);
        while (lo > 0 && !passes(lum[lo], bound, night)) lo--;
        while (lo < top && passes(lum[lo + 1], bound, night)) lo++;
        lastStep = lo;
        float l0 = lum[lo];
        float end = lo == top ? pos : lo + 1;
        float l1 = lo == top ? atMost : lum[lo + 1];
        float part = l1 == l0 ? 0 : (bound - l0) / (l1 - l0);
        return (lo + Math.max(0, Math.min(1, part)) * (end - lo)) / STEPS;
    }

    /** [keep] of the way from [from] to [to], both 0 to 255, rounded. */
    private static int toward(int from, int to, float keep) {
        return (int) (from + (to - from) * keep + 0.5f);
    }

    private static boolean passes(float lum, float bound, boolean night) {
        return night ? lum <= bound : lum >= bound;
    }

    /** Luminance of sRGB values from 0 to 255, fractions too, read between the table's steps. */
    private static float luminanceOf(float r, float g, float b) {
        return 0.2126f * linear(r) + 0.7152f * linear(g) + 0.0722f * linear(b);
    }

    private static float linear(float v) {
        if (v <= 0) return 0;
        if (v >= 255) return 1;
        int i = (int) v;
        return LINEAR[i] + (LINEAR[i + 1] - LINEAR[i]) * (v - i);
    }

    /** The same hue and brightness, more saturated. */
    static int saturate(int c) {
        Color.colorToHSV(c, HSV);
        HSV[1] = Math.min(1f, HSV[1] * SATURATION);
        return Color.HSVToColor(HSV);
    }

    /** The two strips of one picture, and what they were made for. */
    private static final class Strips {
        final Bitmap above;
        final Bitmap below;
        final boolean night;
        final int generation;

        Strips(Bitmap above, Bitmap below, boolean night, int generation) {
            this.above = above;
            this.below = below;
            this.night = night;
            this.generation = generation;
        }
    }

    /**
     * The video views of the posts that are playing: a video's picture is hidden once it plays,
     * and its player is a TextureView next to the picture. For {@link GlowVideo}.
     */
    static ArrayList<TextureView> videoViews() {
        ArrayList<TextureView> out = new ArrayList<>(2);
        for (View row : POSTS.keySet()) {
            Post post = POSTS.get(row);
            if (post == null || !row.isAttachedToWindow()) continue;
            for (int i = 0; i < post.entries.size(); i++) {
                Entry e = post.entries.get(i);
                ImageView image = e.view.get();
                // The player may be made after the picture is.
                if (image != null && (e.tv == null || e.tv.get() == null)) post.findVideo(image);
                TextureView tv = e.tv == null ? null : e.tv.get();
                ImageView cover = e.view.get();
                if (tv != null && tv.isShown() && (cover == null || !cover.isShown())) out.add(tv);
            }
        }
        return out;
    }

    /** The 16 colors a video's strips show now, the live ones or else its picture's. False if unknown. */
    static boolean colorsOf(TextureView tv, int[] out) {
        Post post = POSTS.get(findRow(tv));
        Entry e = post == null ? null : post.of(tv);
        if (e == null) return false;
        if (e.live && e.liveColors != null) {
            System.arraycopy(e.liveColors, 0, out, 0, out.length);
            return true;
        }
        Bitmap b = e.bitmap.get();
        return b != null && !b.isRecycled() && sample(b, out);
    }

    /**
     * The strips of a video, made from [colors] (16 of them) instead of its picture's. They belong to
     * the video's own item, so a carousel swiped on to a photo shows the photo's again.
     */
    static void setLive(TextureView tv, int[] colors) {
        View row = findRow(tv);
        Post post = POSTS.get(row);
        Entry e = post == null ? null : post.of(tv);
        if (e == null || failed) return;
        Context context = tv.getContext();
        boolean night = night(context);
        environment(context, night);
        if (e.liveAbove == null) {
            e.liveAbove = Bitmap.createBitmap(STRIP_W, STRIP_H, Bitmap.Config.ARGB_8888);
            e.liveBelow = Bitmap.createBitmap(STRIP_W, STRIP_H, Bitmap.Config.ARGB_8888);
            e.liveColors = new int[GRID * GRID];
        }
        texels(colors, true, envBg, night, cards, strength, spread, envHeart, envIcon, envWidthDp, TEXELS);
        e.liveAbove.setPixels(TEXELS, 0, STRIP_W, 0, 0, STRIP_W, STRIP_H);
        texels(colors, false, envBg, night, cards, strength, spread, envHeart, envIcon, envWidthDp, TEXELS);
        e.liveBelow.setPixels(TEXELS, 0, STRIP_W, 0, 0, STRIP_W, STRIP_H);
        System.arraycopy(colors, 0, e.liveColors, 0, e.liveColors.length);
        e.liveNight = night;
        e.live = true;
        invalidateAround(row);
    }

    /** A live glow went wrong: counted like a picture that did. */
    static void liveFailed(Throwable t) {
        skip(t);
    }

    /** One sampled picture of a post, a carousel's item. */
    private static final class Entry {
        final WeakReference<ImageView> view;
        WeakReference<Bitmap> bitmap;
        WeakReference<TextureView> tv;
        Strips strips;
        /** The strips made from this item's playing video, drawn instead of the picture's while [live]. */
        Bitmap liveAbove;
        Bitmap liveBelow;
        int[] liveColors;
        boolean live;
        boolean liveNight;

        Entry(ImageView view) {
            this.view = new WeakReference<>(view);
        }
    }

    /** The sampled pictures of one media row (more than one for a carousel). */
    private static final class Post {
        final ArrayList<Entry> entries = new ArrayList<>(2);

        /** The item whose player [tv] is, or null. */
        Entry of(TextureView tv) {
            for (int i = 0; i < entries.size(); i++) {
                Entry e = entries.get(i);
                if (e.tv != null && e.tv.get() == tv) return e;
            }
            return null;
        }

        /** Looks for the player next to [view]'s picture (a few levels up, as a direct child). */
        void findVideo(ImageView view) {
            Entry e = null;
            for (int i = 0; i < entries.size(); i++) if (entries.get(i).view.get() == view) e = entries.get(i);
            if (e == null || (e.tv != null && e.tv.get() != null)) return;
            ViewParent p = view.getParent();
            for (int level = 0; level < 3 && p instanceof ViewGroup; level++, p = p.getParent()) {
                ViewGroup g = (ViewGroup) p;
                for (int i = 0; i < g.getChildCount(); i++) {
                    if (g.getChildAt(i) instanceof TextureView) {
                        e.tv = new WeakReference<>((TextureView) g.getChildAt(i));
                        return;
                    }
                }
            }
        }

        void set(ImageView view, Bitmap bitmap, Strips strips) {
            Entry found = null;
            for (int i = entries.size() - 1; i >= 0; i--) {
                ImageView v = entries.get(i).view.get();
                if (v == null) entries.remove(i);
                else if (v == view) found = entries.get(i);
            }
            if (found == null) {
                found = new Entry(view);
                entries.add(found);
            }
            // A new picture on the item: a video it showed before is gone.
            if (found.bitmap == null || found.bitmap.get() != bitmap) found.live = false;
            found.bitmap = new WeakReference<>(bitmap);
            found.strips = strips;
        }

        /** The picture still shown that sits closest to the row's left edge (the visible carousel page). */
        Entry current(View row) {
            Entry best = null;
            int bestX = Integer.MAX_VALUE;
            for (int i = 0; i < entries.size(); i++) {
                Entry e = entries.get(i);
                ImageView v = e.view.get();
                if (v == null || !v.isAttachedToWindow()) continue;
                Bitmap b = e.bitmap.get();
                // A recycled row shows another post now.
                if (b == null || b.isRecycled() || bitmapOf(v) != b) continue;
                int x = Math.abs(leftIn(v, row));
                if (x < bestX) {
                    bestX = x;
                    best = e;
                }
            }
            return best;
        }
    }

    private static int leftIn(View v, View ancestor) {
        int x = 0;
        while (v != null && v != ancestor) {
            x += v.getLeft() - v.getScrollX() + Math.round(v.getTranslationX());
            ViewParent p = v.getParent();
            v = p instanceof View ? (View) p : null;
        }
        return x;
    }
}
