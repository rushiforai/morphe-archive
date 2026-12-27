package dev.mozkey.bridge;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * 「液体ガラス」: a picture behind the keyboard, and glass over it that bends what lies under it.
 *
 * The keyboard itself stays Gboard's: its theme (PantaGlassThemePatch) has no colours of its own for
 * the background and the keys, so what GlassLayer draws under Gboard's view shows through, and the
 * letters, icons and reactions over it are Gboard's. This class holds the look chosen, the picture
 * as it lies behind this keyboard, and the shader that draws one piece of glass.
 */
final class Glass {
    private static final String TAG = "MozkeyGlass";
    /** Gboard's theme in use; ours are alike but for the letters' colour. */
    static final String THEME = "additional_keyboard_theme";
    private static final String SPEC = "assets:theme_package_metadata_glass_";
    /** The letters' colours, one theme each (PantaGlassThemePatch's GLASS_THEMES, in the same order). */
    static final String[] LETTERS = {"light", "dark", "navy", "brown", "green", "wine", "cream", "sky", "pink", "lime"};
    static final String[] LETTER_NAMES = {"黒", "白", "紺", "茶", "深緑", "えんじ", "クリーム", "水色", "桜色", "若葉"};
    static final int[] LETTER_INKS = {0xFF14130F, 0xFFFFFFFF, 0xFF12264F, 0xFF4A2A12, 0xFF0F3B2A, 0xFF5C1224,
        0xFFFFF1CF, 0xFFCDE9FF, 0xFFFFD9E4, 0xFFE3F7C0};
    /** Colours that stand out, to choose from; Gboard's own few things in one go by the nearest (GLASS_ACCENTS). */
    static final String[] ACCENTS = {"orange", "red", "pink", "purple", "blue", "sky", "teal", "green"};
    static final String[] ACCENT_NAMES = {"オレンジ", "赤", "ピンク", "紫", "青", "水色", "青緑", "緑"};
    static final int[] ACCENT_COLOURS = {0xFFFF7A1F, 0xFFF0443E, 0xFFEE4C93, 0xFF9A5CF5, 0xFF2F7BFF, 0xFF18A8E8, 0xFF12A594, 0xFF3DAA4B};

    static String theme(int letters, int accent) {
        return SPEC + LETTERS[letters] + (accent == 0 ? "" : "_" + ACCENTS[accent]) + ".binarypb";
    }

    /** Which of LETTERS [theme] has; -1: not ours. */
    static int lettersOf(String theme) {
        for (int i = 0; theme != null && i < LETTERS.length; i++) {
            if (theme.startsWith(SPEC + LETTERS[i] + ".") || theme.startsWith(SPEC + LETTERS[i] + "_")) return i;
        }
        return -1;
    }

    static final String PICTURE = "strip.glass_picture", KIND = "strip.glass_kind", INK = "strip.glass_ink";
    /** The user's own pictures: their names, in the order they were added, with commas between. */
    static final String OWNS = "strip.glass_owns";
    static final String OWN = "own";
    /** The look kept for a picture while another one is behind the keyboard: this and its name. */
    static final String KEPT = "strip.glass_kept_";
    /** The letters' colour chosen by itself, one of LETTERS. */
    static final String LETTER = "strip.glass_letters";
    /** The accent: a colour as #RRGGBB; none: the one proposed for the picture. */
    static final String ACCENT_KEY = "strip.glass_accent";
    static final String[] PICTURES = {"citrus", "waves", "night", "petals", "dusk"};
    static final String[] PICTURE_NAMES = {"柑橘", "青海波", "夜の街", "花", "夕焼け"};
    static final String[] KINDS = {"clear", "hybrid", "frosted"};
    static final String[] KIND_NAMES = {"クリア", "ハイブリッド", "すりガラス"};
    /** The first three choose the glass to go with the letters; with the last both are the user's. */
    static final String[] INKS = {"auto", "dark", "light", "own"};
    static final String[] INK_NAMES = {"自動", "黒", "白", "個別"};

    /** What can be changed by a slider: {key, name, lowest, highest, unit}; its start value is the kind's. */
    static final class Knob {
        final String key, name, unit;
        final int lo, hi;
        final int[] start;  // for each of KINDS

        Knob(String key, String name, int lo, int hi, String unit, int... start) {
            this.key = key;
            this.name = name;
            this.lo = lo;
            this.hi = hi;
            this.unit = unit;
            this.start = start;
        }
    }

    static final Knob ZOOM = new Knob("strip.glass_zoom", "大きさ", 100, 300, "%", 100, 100, 100);
    static final Knob ACROSS = new Knob("strip.glass_x", "左右の位置", 0, 100, "%", 50, 50, 50);
    static final Knob DOWN = new Knob("strip.glass_y", "上下の位置", 0, 100, "%", 50, 50, 50);
    static final Knob DIM = new Knob("strip.glass_dim", "絵の暗さ", 0, 80, "%", 0, 0, 0);
    static final Knob BEND = new Knob("strip.glass_bend", "屈折の強さ", 0, 200, "%", 100, 70, 45);
    static final Knob RIM = new Knob("strip.glass_rim", "曲がる縁の幅", 30, 200, "%", 100, 100, 80);
    static final Knob BLUR = new Knob("strip.glass_blur", "ぼかし", 0, 100, "%", 6, 30, 70);
    static final Knob FRINGE = new Knob("strip.glass_fringe", "色のにじみ", 0, 100, "%", 25, 12, 0);
    static final Knob MILK = new Knob("strip.glass_milk", "にごり", 0, 80, "%", 6, 24, 42);
    static final Knob LIGHT = new Knob("strip.glass_light", "縁の光", 0, 200, "%", 100, 100, 100);
    static final Knob GLOW = new Knob("strip.glass_glow", "押したときの光", 0, 200, "%", 100, 100, 100);
    static final Knob PULL = new Knob("strip.glass_pull", "動きの大きさ", 0, 200, "%", 100, 100, 100);
    /** Of the ground under what is no glass: how far it is blurred, and how far down that runs out (dp). */
    static final Knob MIST = new Knob("strip.glass_mist", "ぼかしの強さ", 0, 28, "", 14, 14, 14);
    static final Knob FADE = new Knob("strip.glass_fade", "フェードの長さ", 0, 90, "", 34, 34, 34);
    static final Knob[] GROUND = {MIST, FADE};
    /** The same at the lower end, coming in upwards from the strip under the keyboard. */
    static final Knob LOW_MIST = new Knob("strip.glass_low_mist", "ぼかしの強さ", 0, 28, "", 14, 14, 14);
    static final Knob LOW_FADE = new Knob("strip.glass_low_fade", "フェードの長さ", 0, 90, "", 34, 34, 34);
    static final Knob[] FOOT = {LOW_MIST, LOW_FADE};
    /** Popups: their blurred ground, and what is seen through the glass in them. All else is as for the keys. */
    static final Knob POP_MIST = new Knob("strip.glass_pop_mist", "土台のぼかし", 0, 28, "", 20, 20, 20);
    static final Knob POP_BLUR = new Knob("strip.glass_pop_blur", "レンズのぼかし", 0, 28, "", 8, 8, 8);
    static final Knob[] POPUP = {POP_MIST, POP_BLUR};
    /** "off": the handle between two segments does not magnify the letters beside it. */
    static final String LOUPE = "strip.glass_loupe";
    /** The glass itself, chosen by itself: from black over clear to white. */
    static final Knob TONE = new Knob("strip.glass_tone", "ガラスの明るさ", -100, 100, "", 0, 0, 0);
    /** Everything a slider sets. */
    static List<Knob> knobs() {
        List<Knob> all = new ArrayList<>();
        for (Knob[] k : new Knob[][] {PLACE, GROUND, FOOT, POPUP, LOOK, {TONE}}) all.addAll(java.util.Arrays.asList(k));
        return all;
    }

    static final Knob[] PLACE = {ZOOM, ACROSS, DOWN, DIM};
    static final Knob[] LOOK = {BEND, RIM, BLUR, FRINGE, MILK, LIGHT, GLOW, PULL};

    /** The settings as they are now. */
    static final class Look {
        String picture = PICTURES[0], ink = INKS[0];
        int kind;
        float zoom, x, y, dim, bend, rim, blur, fringe, milk, light, pull, tone, glow;
        int mist, fade, lowMist, lowFade, popMist, popBlur;
        boolean loupe;          // the handle between segments magnifies
        int accent;             // as chosen; 0: the one proposed for the picture
        boolean own;            // the glass is as light as [tone] says, whatever the letters
    }

    private static final Handler main = new Handler(Looper.getMainLooper());
    private static Look look;
    private static Boolean on;            // null: not looked up since the theme or the view changed
    private static int ink = LETTER_INKS[0];  // of the letters Gboard shows
    private static SharedPreferences.OnSharedPreferenceChangeListener listener;

    private Glass() {}

    /** The shader needs Android 13. */
    static boolean supported() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU;
    }

    // ------------------------------------------------------------------ settings

    static boolean isGlass(String theme) {
        return theme != null && theme.startsWith(SPEC);
    }

    /** Gboard's keyboard has our theme. Main thread. */
    static boolean on(Context ctx) {
        if (!supported()) return false;
        if (on == null) {
            Object v = StockEngine.gboard(ctx).getAll().get(THEME);
            String t = v == null ? null : v.toString();
            on = isGlass(t);
            if (fresh && lettersOf(t) >= 0) letters(LETTER_INKS[lettersOf(t)]);
            fresh = false;
            if (listener == null) {
                listener = (p, key) -> {
                    if (THEME.equals(key)) main.post(Glass::themeChanged);
                };
                StockEngine.gboard(ctx).registerOnSharedPreferenceChangeListener(listener);
            }
        }
        return on;
    }

    /** Another theme, with or without a new keyboard view: the strip's colours follow too. */
    private static void themeChanged() {
        on = null;
        GlassLayer.changed();
        SegmentStrip.onGlassReady();
    }

    private static boolean fresh = true;  // the letters' colour is still to be taken from the setting

    /** A new keyboard view: maybe a new theme. */
    static void forget() {
        on = null;
        fresh = true;
    }

    /**
     * Gboard's keys have letters of [colour]. While its keyboard is open Gboard takes up another
     * theme only with the next text field: the glass goes by what is there, not by the setting.
     */
    static void seen(int colour) {
        int best = ink;
        long least = Long.MAX_VALUE;
        for (int c : LETTER_INKS) {
            long r = Color.red(c) - Color.red(colour), g = Color.green(c) - Color.green(colour), b = Color.blue(c) - Color.blue(colour);
            long d = r * r + g * g + b * b;
            if (d < least) {
                least = d;
                best = c;
            }
        }
        if (best == ink || least > 3 * 40 * 40) return;
        MozkeyBridge.trace("glass letters " + Integer.toHexString(ink) + " > " + Integer.toHexString(best));
        letters(best);
        main.post(() -> {
            GlassLayer.changed();
            SegmentStrip.onGlassReady();
        });
    }

    private static void letters(int colour) {
        if (ink == colour) return;
        ink = colour;
        version++;  // what the ground needs for them is another
    }

    static int ink() {
        return ink;
    }

    /** What stands out: Enter, the check button, the segment picked. The letters on it stay in [ink]. */
    static int accent() {
        int c = base();
        if (c != fitOf || ink != fitFor) {
            fit = fitted(c, ink);
            fitOf = c;
            fitFor = ink;
        }
        return fit;
    }

    private static int fit, fitOf, fitFor;  // the accent as last worked out

    /** The accent as chosen or proposed, whatever the letters. */
    private static int base() {
        Look l = look;
        if (l == null) return ACCENT_COLOURS[0];
        if (l.accent != 0) return l.accent;
        int[] p = PROPOSED.get(l.picture);
        return p == null ? ACCENT_COLOURS[0] : p[0];
    }

    /** [colour] as light or dark as letters in [ink] need to read on it. */
    static int fitted(int colour, int ink) {
        float[] hsl = new float[3];
        SegmentStrip.toHsl(colour, hsl);
        boolean down = light(ink);
        int c = colour | 0xFF000000;
        for (float l = hsl[2]; l > .05f && l < .97f && contrast(ink, c) < 5.2; l += down ? -.01f : .01f) {
            // Darker orange is brown: nearer red it stays a warm colour.
            c = SegmentStrip.fromHsl(down && hsl[0] > 15 && hsl[0] < 50 ? hsl[0] - 8 : hsl[0], hsl[1], l);
        }
        return c;
    }

    /** What is proposed for each picture, once worked out. */
    private static final java.util.Map<String, int[]> PROPOSED = new java.util.concurrent.ConcurrentHashMap<>();

    /** Three accents taken from [picture], the best first. */
    static int[] proposals(Context ctx, String picture) {
        int[] p = PROPOSED.get(picture);
        if (p != null) return p;
        Bitmap b = load(ctx, picture, 200);
        if (b == null) return propose(new int[] {0xFF808080});
        int[] px = new int[48 * 40];
        Bitmap.createScaledBitmap(b, 48, 40, true).getPixels(px, 0, 48, 0, 0, 48, 40);
        PROPOSED.put(picture, p = propose(px));
        return p;
    }

    /**
     * The colours that catch the eye in [px]: much of the picture, vivid, and unlike the rest of it.
     * Hues at least 36 degrees apart; what is missing of three comes from across the colour wheel.
     */
    static int[] propose(int[] px) {
        int mean = mean(px), bins = 36;
        float[] n = new float[bins], vivid = new float[bins], sat = new float[bins], hsl = new float[3];
        for (int p : px) {
            int r = p >> 16 & 255, g = p >> 8 & 255, b = p & 255;
            float c = (Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b))) / 255f;
            if (c < .14f) continue;
            SegmentStrip.toHsl(p, hsl);
            int k = Math.min(bins - 1, (int) (hsl[0] / 10));
            n[k]++;
            vivid[k] += c;
            sat[k] += hsl[1];
        }
        float[] score = new float[bins], hue = new float[bins];
        int[] colour = new int[bins];
        for (int k = 0; k < bins; k++) {
            int a = (k + bins - 1) % bins, z = (k + 1) % bins;
            float m = n[a] + n[k] + n[z];
            if (m < px.length * .015f) continue;
            hue[k] = ((k + .5f + (n[z] - n[a]) / m) * 10 + 360) % 360;
            // Yellow is for segments that are unsure.
            if (hue[k] > 34 && hue[k] < 72) hue[k] = 28;
            colour[k] = SegmentStrip.fromHsl(hue[k], Math.max(.72f, Math.min(.92f, (sat[a] + sat[k] + sat[z]) / m)), .55f);
            int r = Color.red(colour[k]) - Color.red(mean), g = Color.green(colour[k]) - Color.green(mean),
                b = Color.blue(colour[k]) - Color.blue(mean);
            float far = (float) Math.sqrt(r * r + g * g + b * b) / 255;
            score[k] = (float) Math.sqrt(m / px.length) * (vivid[a] + vivid[k] + vivid[z]) / m * (.3f + far);
        }
        int[] out = new int[3];
        float[] taken = new float[3];
        int found = 0;
        while (found < 3) {
            int best = -1;
            for (int k = 0; k < bins; k++) {
                boolean apart = score[k] > 0;
                for (int i = 0; i < found; i++) apart &= apart(hue[k], taken[i]) >= 36;
                if (apart && (best < 0 || score[k] > score[best])) best = k;
            }
            if (best < 0) break;
            taken[found] = hue[best];
            out[found++] = colour[best];
        }
        if (found == 0) return new int[] {ACCENT_COLOURS[0], ACCENT_COLOURS[4], ACCENT_COLOURS[6]};
        for (int turn = 180; found < 3; turn -= 60) {
            float h = (taken[0] + turn) % 360;
            if (h > 34 && h < 72) h = 28;
            boolean apart = true;
            for (int i = 0; i < found; i++) apart &= apart(h, taken[i]) >= 20;
            if (!apart && turn > 0) continue;
            taken[found] = h;
            out[found++] = SegmentStrip.fromHsl(h, .75f, .55f);
        }
        return out;
    }

    private static float apart(float a, float b) {
        float d = Math.abs(a - b) % 360;
        return Math.min(d, 360 - d);
    }

    /** Which of ACCENTS is nearest to the accent there is, by its hue. */
    static int nearestAccent(int colour) {
        float[] a = new float[3], b = new float[3];
        SegmentStrip.toHsl(colour, a);
        int best = 0;
        float least = 999;
        for (int i = 0; i < ACCENTS.length; i++) {
            SegmentStrip.toHsl(ACCENT_COLOURS[i], b);
            float d = apart(a[0], b[0]);
            if (d < least) {
                least = d;
                best = i;
            }
        }
        return best;
    }

    static boolean lightInk() {
        return light(ink);
    }

    static boolean light(int colour) {
        return luminance(colour) > .35;
    }

    static int kindOf(Context ctx) {
        String k = Settings.prefs(ctx).getString(KIND, KINDS[0]);
        for (int i = 0; i < KINDS.length; i++) if (KINDS[i].equals(k)) return i;
        return 0;
    }

    static int value(Context ctx, Knob k) {
        int v = Settings.prefs(ctx).getInt(k.key, k.start[kindOf(ctx)]);
        return Math.max(k.lo, Math.min(k.hi, v));
    }

    static Look look(Context ctx) {
        if (look == null) look = read(ctx);
        return look;
    }

    private static Look read(Context ctx) {
        SharedPreferences p = Settings.prefs(ctx);
        Look l = new Look();
        l.picture = p.getString(PICTURE, PICTURES[0]);
        l.ink = p.getString(INK, INKS[0]);
        l.kind = kindOf(ctx);
        l.zoom = value(ctx, ZOOM) / 100f;
        l.x = value(ctx, ACROSS) / 100f;
        l.y = value(ctx, DOWN) / 100f;
        l.dim = value(ctx, DIM) / 100f;
        l.bend = value(ctx, BEND) / 100f;
        l.rim = value(ctx, RIM) / 100f;
        l.blur = value(ctx, BLUR) / 100f;
        l.fringe = value(ctx, FRINGE) / 100f;
        l.milk = value(ctx, MILK) / 100f;
        l.light = value(ctx, LIGHT) / 100f;
        l.glow = value(ctx, GLOW) / 100f;
        l.pull = value(ctx, PULL) / 100f;
        l.mist = value(ctx, MIST);
        l.fade = value(ctx, FADE);
        l.lowMist = value(ctx, LOW_MIST);
        l.lowFade = value(ctx, LOW_FADE);
        l.popMist = value(ctx, POP_MIST);
        l.popBlur = value(ctx, POP_BLUR);
        l.loupe = !"off".equals(p.getString(LOUPE, ""));
        try {
            l.accent = Color.parseColor(p.getString(ACCENT_KEY, "")) | 0xFF000000;
        } catch (RuntimeException e) {  // none: by the picture
            l.accent = 0;
        }
        l.own = l.ink.equals("own");
        l.tone = value(ctx, TONE) / 100f;
        return l;
    }

    /** A setting changed: the keyboard on the screen follows at once. Main thread. */
    static void onSettingsChanged(Context ctx) {
        Look was = look;
        look = read(ctx);
        proposals(ctx, look.picture);
        if (was == null || !was.picture.equals(look.picture) || was.zoom != look.zoom
                || was.x != look.x || was.y != look.y || was.dim != look.dim || was.blur != look.blur
                || was.mist != look.mist || was.lowMist != look.lowMist
                || was.popMist != look.popMist || was.popBlur != look.popBlur) {
            version++;
            if (sharp != null) make(ctx, width, height, scale);
        }
        GlassLayer.changed();
        if (was != null && was.fade != look.fade) SegmentStrip.reglass();
        SegmentStrip.onSettingsChanged();
    }

    // ------------------------------------------------------------------ the user's own pictures

    static boolean isOwn(String picture) {
        return picture.startsWith(OWN);
    }

    static File ownFile(Context ctx, String picture) {
        return new File(ctx.getFilesDir(), "glass_" + picture + ".jpg");
    }

    /** The user's own pictures, the oldest first. */
    static List<String> owns(Context ctx) {
        String v = Settings.prefs(ctx).getString(OWNS, null);
        List<String> out = new ArrayList<>();
        if (v == null) {  // before there could be more than one
            if (ownFile(ctx, OWN).isFile()) out.add(OWN);
        } else {
            for (String s : v.split(",")) if (!s.isEmpty() && ownFile(ctx, s).isFile()) out.add(s);
        }
        return out;
    }

    static void setOwns(Context ctx, List<String> names) {
        Settings.prefs(ctx).edit().putString(OWNS, String.join(",", names)).commit();
    }

    /** What belongs to a picture's look besides the sliders. */
    private static final String[] CHOICES = {KIND, INK, LETTER, ACCENT_KEY, LOUPE};

    /**
     * Another picture: the look as it is now stays with the one before, and [picture] gets back its
     * own. One that has none yet starts with the look there is, but at its own place.
     */
    static void change(Context ctx, String picture) {
        SharedPreferences p = Settings.prefs(ctx);
        String was = p.getString(PICTURE, PICTURES[0]);
        if (was.equals(picture)) {
            p.edit().putString(PICTURE, picture).commit();
            return;
        }
        SharedPreferences.Editor e = p.edit().putString(KEPT + was, keep(p)).putString(PICTURE, picture);
        String kept = p.getString(KEPT + picture, null);
        if (kept == null) {
            for (Knob k : PLACE) e.remove(k.key);
        } else {
            for (String c : CHOICES) e.remove(c);
            for (Knob k : knobs()) e.remove(k.key);
            for (String line : kept.split("\n")) {
                int at = line.indexOf('=');
                if (at < 0) continue;
                String key = line.substring(0, at), v = line.substring(at + 1);
                for (String c : CHOICES) if (c.equals(key)) e.putString(key, v);
                for (Knob k : knobs()) {
                    if (!k.key.equals(key)) continue;
                    try {
                        e.putInt(key, Integer.parseInt(v));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
        e.commit();
    }

    /** The look there is, a line for each thing the user has set. */
    private static String keep(SharedPreferences p) {
        StringBuilder b = new StringBuilder();
        for (String c : CHOICES) if (p.contains(c)) b.append(c).append('=').append(p.getString(c, "")).append('\n');
        for (Knob k : knobs()) if (p.contains(k.key)) b.append(k.key).append('=').append(p.getInt(k.key, 0)).append('\n');
        return b.toString();
    }

    /** Takes [picture], one of the user's own, away with its look. */
    static void forget(Context ctx, String picture) {
        List<String> names = owns(ctx);
        names.remove(picture);
        setOwns(ctx, names);
        Settings.prefs(ctx).edit().remove(KEPT + picture).commit();
        if (!ownFile(ctx, picture).delete()) Log.w(TAG, "own picture not deleted");
    }

    /** The picture [name], no larger than about [most] px on its longer side; null: it cannot be read. */
    static Bitmap load(Context ctx, String name, int most) {
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            decode(ctx, name, o);
            int s = 1;
            while (Math.max(o.outWidth, o.outHeight) / (s * 2) >= most) s *= 2;
            o = new BitmapFactory.Options();
            o.inSampleSize = s;
            Bitmap b = decode(ctx, name, o);
            if (b == null && isOwn(name)) return load(ctx, PICTURES[0], most);
            return b;
        } catch (Throwable t) {
            Log.w(TAG, "picture " + name, t);
            return isOwn(name) ? load(ctx, PICTURES[0], most) : null;
        }
    }

    private static Bitmap decode(Context ctx, String name, BitmapFactory.Options o) throws java.io.IOException {
        if (isOwn(name)) return BitmapFactory.decodeFile(ownFile(ctx, name).getPath(), o);
        try (InputStream in = ctx.getAssets().open("mozkey/glass/" + name + ".webp")) {
            return BitmapFactory.decodeStream(in, null, o);
        }
    }

    // ------------------------------------------------------------------ the picture behind this keyboard

    private static int width, height;     // of the area the picture covers, px
    private static float scale = 1;       // px for one dp
    private static Bitmap sharp, soft;    // as it is, and as seen through the glass (smaller)
    private static Bitmap calm;           // blurred, under what lies on the ground itself
    private static Bitmap low;            // the same for the lower end
    private static Bitmap[] tints;        // what {calm, low, pop} need added for the letters, GRID dp a step
    private static Bitmap pop, popSoft;   // blurred under popups, and as seen through the glass in them
    private static int[] popTiny;         // the latter as [tiny]
    private static final int GRID = 10;
    private static int[] tiny;            // the glass's picture at TINY px a step, for the contrast
    private static int tinyW, tinyH;
    private static final int TINY = 8;
    private static int version, made = -1;
    private static boolean making;
    private static String cachedName;
    private static Bitmap cached;         // the picture as loaded (worker thread)
    private static int average = 0xFF808080;

    /** The picture has to cover [w] x [h] px. Main thread. */
    static void size(Context ctx, int w, int h, float density) {
        if (w <= 0 || h <= 0 || w == width && h == height && made == version) return;
        if (w != width || h != height) version++;
        make(ctx, w, h, density);
    }

    private static void make(Context ctx, int w, int h, float density) {
        width = w;
        height = h;
        scale = density;
        if (making) return;  // taken up when the one under way is done
        making = true;
        final int v = version;
        final Look l = look(ctx);
        final int letters = ink;
        final Context app = ctx;
        SegmentStrip.runOffMain(() -> {
            Bitmap[] b = null;
            int[] t = null, pt = null;
            Bitmap[] g = null;
            String want = null;
            try {
                proposals(app, l.picture);
                want = theme(letters(app), nearestAccent(base()));
                b = draw(app, l, w, h, density);
                t = small(b[1], w, h);
                pt = small(b[5], w, h);
                g = new Bitmap[] {tints(b[2], w, h, density, letters), null, tints(b[4], w, h, density, letters)};
                g[1] = b[3] == b[2] ? g[0] : tints(b[3], w, h, density, letters);
            } catch (Throwable e) {
                Log.e(TAG, "make", e);
                MozkeyBridge.trace("glass picture failed " + e);
            }
            final Bitmap[] done = b;
            final int[] step = t, popStep = pt;
            final Bitmap[] tinted = g;
            final String theme = want;
            main.post(() -> {
                making = false;
                if (done != null && tinted != null) {
                    sharp = done[0];
                    soft = done[1];
                    calm = done[2];
                    low = done[3];
                    tints = tinted;
                    pop = done[4];
                    popSoft = done[5];
                    popTiny = popStep;
                    tiny = step;
                    tinyW = (w + TINY - 1) / TINY;
                    tinyH = (h + TINY - 1) / TINY;
                    average = mean(step);
                    shadersFor = null;
                    made = v;
                    GlassLayer.changed();
                    SegmentStrip.onGlassReady();
                    // The accent may be another than Gboard's theme has (it takes it up with the next field).
                    if (theme != null && l == look && v == version && on(app)) setTheme(app, theme);
                }
                if (v != version) make(app, width, height, scale);
            });
        });
    }

    /** Another number whenever the picture drawn is another one. */
    static int drawn() {
        return made;
    }

    static boolean ready() {
        return sharp != null;
    }

    /**
     * {the picture over the area, as the glass shows it, blurred for the ground, blurred for its lower end,
     * blurred for popups, as the glass in popups shows it}.
     */
    private static Bitmap[] draw(Context ctx, Look l, int w, int h, float density) {
        String name = l.picture;
        if (cached == null || !name.equals(cachedName)) {
            cached = load(ctx, l.picture, 2000);
            cachedName = name;
        }
        Bitmap src = cached;
        Bitmap a = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(a);
        c.drawColor(0xFF20242C);
        Paint p = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        if (src != null) {
            float s = Math.max(w / (float) src.getWidth(), h / (float) src.getHeight()) * l.zoom;
            Matrix m = new Matrix();
            m.setScale(s, s);
            m.postTranslate((w - src.getWidth() * s) * l.x, (h - src.getHeight() * s) * l.y);
            c.drawBitmap(src, m, p);
        }
        if (l.dim > 0) c.drawColor(Math.round(l.dim * 255) << 24);
        // Seen through the glass: blurred by up to 18dp, on a grid as coarse as that blur allows.
        Bitmap calm = blurred(a, l.mist * density * 1.7f);
        return new Bitmap[] {a, blurred(a, l.blur * l.blur * 18 * density), calm,
            l.lowMist == l.mist ? calm : blurred(a, l.lowMist * density * 1.7f),
            blurred(a, l.popMist * density * 1.7f), blurred(a, l.popBlur * density * 1.7f)};
    }

    /** [a] blurred by about [r] px, smaller where that loses nothing; [a] itself for no blur. */
    private static Bitmap blurred(Bitmap a, float r) {
        if (r < 0.7f) return a;
        int w = a.getWidth(), h = a.getHeight(), k = Math.max(1, Math.min(8, Math.round(r / 5)));
        int bw = Math.max(1, (w + k - 1) / k), bh = Math.max(1, (h + k - 1) / k);
        Bitmap b = Bitmap.createScaledBitmap(a, bw, bh, true);
        int[] px = new int[bw * bh];
        b.getPixels(px, 0, bw, 0, 0, bw, bh);
        blur(px, bw, bh, Math.max(1, Math.round(r / k / 1.7f)));
        return Bitmap.createBitmap(px, bw, bh, Bitmap.Config.ARGB_8888);
    }

    private static Bitmap tints(Bitmap calm, int w, int h, float density, int ink) {
        int step = Math.max(1, Math.round(GRID * density)), tw = Math.max(2, w / step), th = Math.max(2, h / step);
        int[] px = new int[tw * th];
        Bitmap.createScaledBitmap(calm, tw, th, true).getPixels(px, 0, tw, 0, 0, tw, th);
        return Bitmap.createBitmap(tint(px, tw, th, ink), tw, th, Bitmap.Config.ARGB_8888);
    }

    /** What to lay over each place of [px] so that letters read there: as much as it and its neighbours need. */
    static int[] tint(int[] px, int w, int h, int ink) {
        int milk = milk(light(ink));
        float[] need = new float[px.length];
        for (int i = 0; i < px.length; i++) {
            float a = 0;
            while (a < .92f && contrast(ink, SegmentStrip.mixColor(px[i], milk, a)) < READS) a += .04f;
            need[i] = a;
        }
        int[] to = new int[px.length];
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            float a = 0;
            for (int v = -1; v <= 1; v++) for (int u = -1; u <= 1; u++) a = Math.max(a, need[clamp(y + v, h) * w + clamp(x + u, w)]);
            to[y * w + x] = milk & 0x00FFFFFF | Math.round(a * 255) << 24;
        }
        return to;
    }

    /** Three box blurs of radius [r], close to a Gaussian one. The colours are opaque. */
    static void blur(int[] px, int w, int h, int r) {
        int[] to = new int[px.length];
        for (int i = 0; i < 3; i++) {
            line(px, to, w, h, r);
            line(to, px, h, w, r);
        }
    }

    /** Blurs along the rows of [a] into [b], turned by a quarter. */
    private static void line(int[] a, int[] b, int w, int h, int r) {
        int n = 2 * r + 1;
        for (int y = 0; y < h; y++) {
            int o = y * w, sr = 0, sg = 0, sb = 0;
            for (int i = -r; i <= r; i++) {
                int p = a[o + Math.max(0, Math.min(w - 1, i))];
                sr += p >> 16 & 255;
                sg += p >> 8 & 255;
                sb += p & 255;
            }
            for (int x = 0; x < w; x++) {
                b[x * h + y] = 0xFF000000 | sr / n << 16 | sg / n << 8 | sb / n;
                int in = a[o + Math.min(w - 1, x + r + 1)], out = a[o + Math.max(0, x - r)];
                sr += (in >> 16 & 255) - (out >> 16 & 255);
                sg += (in >> 8 & 255) - (out >> 8 & 255);
                sb += (in & 255) - (out & 255);
            }
        }
    }

    private static int[] small(Bitmap b, int w, int h) {
        int tw = (w + TINY - 1) / TINY, th = (h + TINY - 1) / TINY;
        Bitmap s = Bitmap.createScaledBitmap(b, tw, th, true);
        int[] px = new int[tw * th];
        s.getPixels(px, 0, tw, 0, 0, tw, th);
        return px;
    }

    private static int mean(int[] px) {
        long r = 0, g = 0, b = 0;
        for (int p : px) {
            r += p >> 16 & 255;
            g += p >> 8 & 255;
            b += p & 255;
        }
        int n = Math.max(1, px.length);
        return 0xFF000000 | (int) (r / n) << 16 | (int) (g / n) << 8 | (int) (b / n);
    }

    /** The colours the strip and the popups take: {background, chip, corner is read off Gboard}. */
    static int[] palette() {
        int to = lightInk() ? 0xFF000000 : 0xFFFFFFFF;
        int bg = average;
        // The letters' colour must read on it, whatever the picture.
        for (int i = 0; i < 12 && contrast(ink(), bg) < 6.5; i++) bg = SegmentStrip.mixColor(bg, to, .15f);
        return new int[] {bg, SegmentStrip.mixColor(bg, 0xFFFFFFFF, lightInk() ? .14f : .5f)};
    }

    // ------------------------------------------------------------------ contrast

    static double luminance(int c) {
        return .2126 * linear(c >> 16 & 255) + .7152 * linear(c >> 8 & 255) + .0722 * linear(c & 255);
    }

    private static double linear(int v) {
        double x = v / 255.0;
        return x <= .04045 ? x / 12.92 : Math.pow((x + .055) / 1.055, 2.4);
    }

    static double contrast(int a, int b) {
        double x = luminance(a), y = luminance(b);
        return (Math.max(x, y) + .05) / (Math.min(x, y) + .05);
    }

    /** What is mixed into the glass so that letters in [ink] read well: towards white, or black. */
    static int milk(boolean lightInk) {
        return lightInk ? 0xFF0C0D12 : 0xFFFFFFFF;
    }

    private static final double READS = 4.8;

    /**
     * What is mixed into [g], a piece of plain glass: the user's own lightness of it, or what the
     * letters on it need, at least [least] of it. [wide]: a long piece.
     */
    static void dress(Context ctx, Piece g, float ox, float oy, float least, boolean wide) {
        Look l = look(ctx);
        g.milk = milk(ctx);
        RectF r = new RectF(g.box);
        r.offset(ox, oy);
        g.dense = dense(ctx, r, least, wide, g.lens);
    }

    /** What is mixed into plain glass, in the settings' way. */
    static int milk(Context ctx) {
        Look l = look(ctx);
        return milk(l.own ? l.tone < 0 : lightInk());
    }

    /** How much of it: [r] lies on the picture; [lens]: the glass is one in a popup. */
    static float dense(Context ctx, RectF r, float least, boolean wide, boolean lens) {
        Look l = look(ctx);
        if (l.own) return Math.max(least, Math.abs(l.tone) * .92f);
        int[] px = lens ? popTiny : tiny;
        return wide ? milkForLong(px, r, ink, Math.max(least, l.milk)) : milkFor(px, r, ink, Math.max(least, l.milk));
    }

    /**
     * How much milk the glass over [r] (on the picture) needs, at least [least]: letters of the ink
     * must read on all but the worst few places in its middle, where the letters are.
     */
    private static float milkFor(int[] px, RectF r, int ink, float least) {
        if (px == null) return Math.max(least, .3f);
        return milkFor(px, tinyW, tinyH, r.left / TINY, r.top / TINY, r.right / TINY, r.bottom / TINY, ink, least);
    }

    static float milkFor(int[] px, int w, int h, float l, float t, float r, float b, int ink, float least) {
        int worst = worst(px, w, h, l, t, r, b, ink), milk = milk(light(ink));
        float a = least;
        while (a < .92f && contrast(ink, SegmentStrip.mixColor(worst, milk, a)) < READS) a += .04f;
        return a;
    }

    /** The colour in the middle of a place that letters in [ink] read worst on, but for the few worst. */
    private static int worst(int[] px, int w, int h, float l, float t, float r, float b, int ink) {
        int x0 = (int) Math.floor(l + (r - l) * .16f), x1 = (int) Math.ceil(l + (r - l) * .84f);
        int y0 = (int) Math.floor(t + (b - t) * .16f), y1 = (int) Math.ceil(t + (b - t) * .84f);
        int n = (x1 - x0 + 1) * (y1 - y0 + 1), at = 0;
        double[] lum = new double[n];
        int[] col = new int[n];
        for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) {
            col[at] = px[mirror(y, h) * w + mirror(x, w)];
            lum[at] = luminance(col[at]);
            at++;
        }
        double[] sorted = lum.clone();
        java.util.Arrays.sort(sorted);
        double edge = sorted[light(ink) ? Math.min(n - 1, (int) (n * .95)) : (int) (n * .05)];
        for (int i = 0; i < n; i++) if (lum[i] == edge) return col[i];
        return col[0];
    }

    /** Beyond its border the picture goes on mirrored, as the shaders draw it. */
    static int mirror(int v, int n) {
        int m = Math.floorMod(v, 2 * n);
        return m < n ? m : 2 * n - 1 - m;
    }

    /** The accent for letters on glass in a popup over [r] (on the picture) with [dense] of milk in it. */
    static int accentInk(Context ctx, RectF r, float dense) {
        int[] px = popTiny;
        if (px == null) return accentInk(average, ink, base());
        int behind = worst(px, tinyW, tinyH, r.left / TINY, r.top / TINY, r.right / TINY, r.bottom / TINY, ink);
        return accentInk(SegmentStrip.mixColor(behind, milk(ctx), dense), ink, base());
    }

    /** The accent's hue, as much darker (or lighter, by [ink]'s side) as reading on [behind] takes. */
    static int accentInk(int behind, int ink, int accent) {
        int to = light(ink) ? 0xFFFFFFFF : 0xFF000000, c = accent;
        for (float a = .05f; a <= .9f && contrast(c, behind) < 4.5; a += .05f) c = SegmentStrip.mixColor(accent, to, a);
        return c;
    }

    private static int clamp(int v, int n) {
        return Math.max(0, Math.min(n - 1, v));
    }

    /** The same for a long piece: as much as its worst part needs. */
    private static float milkForLong(int[] px, RectF r, int ink, float least) {
        int n = Math.max(1, Math.round(r.width() / Math.max(1, r.height()) / 1.5f));
        float most = least;
        for (int i = 0; i < n; i++) {
            most = Math.max(most, milkFor(px, new RectF(r.left + r.width() * i / n, r.top,
                r.left + r.width() * (i + 1) / n, r.bottom), ink, least));
        }
        return most;
    }

    /** The ink that needs less milk on this picture: true for light letters. */
    static boolean bestInk(Context ctx) {
        Look l = look(ctx);
        if (l.ink.equals("light")) return true;
        if (l.ink.equals("dark")) return false;
        Bitmap b = load(ctx, l.picture, 200);
        if (b == null) return false;
        Bitmap s = Bitmap.createScaledBitmap(b, 48, 40, true);
        int[] px = new int[48 * 40];
        s.getPixels(px, 0, 48, 0, 0, 48, 40);
        if (l.dim > 0) for (int i = 0; i < px.length; i++) px[i] = SegmentStrip.mixColor(px[i], 0xFF000000, l.dim);
        float dark = 0, light = 0;
        for (int y = 0; y < 5; y++) for (int x = 0; x < 6; x++) {
            dark += milkFor(px, 48, 40, x * 8, y * 8, x * 8 + 7, y * 8 + 7, LETTER_INKS[0], 0);
            light += milkFor(px, 48, 40, x * 8, y * 8, x * 8 + 7, y * 8 + 7, LETTER_INKS[1], 0);
        }
        return light < dark;
    }

    /** Which of LETTERS the settings ask for. */
    static int letters(Context ctx) {
        if (look(ctx).own) {
            String v = Settings.prefs(ctx).getString(LETTER, "");
            for (int i = 0; i < LETTERS.length; i++) if (LETTERS[i].equals(v)) return i;
        }
        return bestInk(ctx) ? 1 : 0;
    }

    /** Gboard's theme that goes with the picture, set if it is another one: true then. */
    static boolean applyTheme(Context ctx) {
        return setTheme(ctx, theme(letters(ctx), nearestAccent(base())));
    }

    private static boolean setTheme(Context ctx, String want) {
        SharedPreferences p = StockEngine.gboard(ctx);
        Object now = p.getAll().get(THEME);
        if (now != null && want.equals(now.toString())) return false;
        p.edit().putString(THEME, want).apply();
        return true;
    }

    // ------------------------------------------------------------------ one piece of glass

    private static final String MIST_SHADER =
        "uniform shader calm, tint, low, lowTint;\n"
        + "uniform float2 org, line;\n"  // line: where it begins to run out, and over how much
        + "uniform float3 foot;\n"  // the lower end's: where it is whole, how far it runs out above, and whether
        + "uniform float open;\n"
        + "half4 main(float2 p) {\n"
        + "  float2 q = p + org;\n"
        + "  half4 t = tint.eval(q);\n"
        + "  half3 c = t.rgb + calm.eval(q).rgb * (1. - t.a);\n"
        + "  float a = max(open, 1. - smoothstep(line.x, line.x + line.y, q.y));\n"
        + "  float b = foot.z * smoothstep(foot.x - foot.y, foot.x, q.y) * (1. - a);\n"
        + "  if (b <= 0.) return half4(c * a, a);\n"
        + "  half4 u = lowTint.eval(q);\n"
        + "  half3 e = u.rgb + low.eval(q).rgb * (1. - u.a);\n"
        + "  return half4(c * a + e * b, a + b);\n"
        + "}\n";

    private static final String HEAD =
        "uniform shader pic;\n"
        + "uniform float2 org;\n"      // from a drawn point to the picture's
        + "uniform float px, bezel, bend, fringe, shine, glow, touchTint;\n"
        + "uniform float4 milk, touch;\n";  // touch: x, y, how much, how wide

    /**
     * From d (outside > 0), n (the way out), q (from the middle) to the colour c. The bend at the rim
     * is Glisse's (github.com/0kzh/glisse, MIT) as github.com/bilalgursen/liquid-glass (MIT) has it;
     * the light under a press follows Glass HQ's. Notices: THIRD_PARTY_NOTICES.md, 8.
     */
    private static final String BODY =
        "  float t = clamp(1. + d / bezel, 0., 1.);\n"
        + "  float2 at = p + org - q * .05;\n"
        + "  float2 go = n * bend * (1. - sqrt(1. - t * t * .985));\n"
        + "  half3 c;\n"
        + "  c.g = pic.eval(at - go).g;\n"
        + "  c.r = pic.eval(at - go * (1. + fringe)).r;\n"
        + "  c.b = pic.eval(at - go * (1. - fringe)).b;\n"
        + "  half l = dot(c, half3(.299, .587, .114));\n"
        + "  c = clamp(mix(half3(l), c, 1.12), 0., 1.);\n"
        + "  c = mix(c, milk.rgb, milk.a);\n"
        + "  UNDER\n"
        // Light from the upper left: a thin bright line there and, weaker, where it leaves the glass.
        + "  float lit = dot(n, float2(-.51, -.86));\n"
        + "  float line = smoothstep(-2. * px, -.5 * px, d);\n"
        + "  float rim = lit > 0. ? .18 + .62 * lit * lit : .10 + .34 * lit * lit;\n"
        + "  c += shine * line * rim + shine * .10 * t * t * t * lit;\n"
        + "  float near = touch.z * exp(-dot(p - touch.xy, p - touch.xy) / (touch.w * touch.w));\n"
        // Under light letters a little less, and it takes some of the key's colour. The finger hides
        // the key while it is down, so the light has to reach its border, and to stay a while after.
        + "  c += near * (glow + (.92 - glow) * t * t * t) * mix(half3(1.), c + .25, touchTint);\n";

    /** The most coloured shapes a lens can have under it. */
    static final int UNDER = 4;
    /**
     * Flat coloured shapes between the picture and a lens: bent by it too, but not blurred. The other
     * way round than the picture: so a band is drawn in where it goes through the lens, while bent
     * like the picture its borders would be pushed out of the lens, and all of it be one colour.
     */
    private static final String DYES =
        "uniform float4 dyed[" + UNDER + "], dye[" + UNDER + "];\n"
        + "uniform float dyeRound;\n"
        + "uniform int dyes;\n"
        + "float dyedAt(float4 b, float2 p) {\n"
        + "  float2 h = (b.zw - b.xy) * .5;\n"
        + "  float r = min(dyeRound, min(h.x, h.y));\n"
        + "  float2 w = abs(p - (b.xy + b.zw) * .5) - h + r;\n"
        + "  return clamp(.5 - min(max(w.x, w.y), 0.) - length(max(w, 0.)) + r, 0., 1.);\n"
        + "}\n";
    private static final String DYEING =
        "for (int i = 0; i < " + UNDER + "; i++) {\n"
        + "    if (i >= dyes) break;\n"
        + "    float2 o = at - org;\n"
        + "    float3 k = float3(dyedAt(dyed[i], o + go * (1. + fringe)), dyedAt(dyed[i], o + go),\n"
        + "      dyedAt(dyed[i], o + go * (1. - fringe)));\n"
        + "    c = mix(c, half3(dye[i].rgb), half3(k * dye[i].a));\n"
        + "  }";

    private static final String SHADER = HEAD
        + "uniform float room;\n"  // how far out its shadow may go
        + "uniform float4 box, rad;\n" // the piece; its corners: top left, top right, bottom right, bottom left
        + "half4 main(float2 p) {\n"
        + "  float2 h = (box.zw - box.xy) * .5, q = p - (box.xy + box.zw) * .5;\n"
        + "  float r = q.x < 0. ? (q.y < 0. ? rad.x : rad.w) : (q.y < 0. ? rad.y : rad.z);\n"
        + "  float2 s = float2(q.x < 0. ? -1. : 1., q.y < 0. ? -1. : 1.), w = abs(q) - h + r;\n"
        + "  float d = min(max(w.x, w.y), 0.) + length(max(w, 0.)) - r;\n"
        + "  if (d > room) return half4(0.);\n"
        // Which way out: straight at the sides, turning over the corner, without a step between.
        + "  float2 v = max(abs(q) - h + min(max(r, bezel), min(h.x, h.y)), 0.);\n"
        + "  float2 n = v * s / max(length(v), .001);\n"
        + BODY
        + "  float in_ = clamp(.5 - d, 0., 1.);\n"
        + "  float shade = .20 * exp(-max(d, 0.) / (2.2 * px)) * clamp(.55 - .45 * lit, 0., 1.);\n"
        + "  return half4(half3(clamp(c, 0., 1.)) * in_, in_ + (1. - in_) * shade * smoothstep(room, .57 * room, d));\n"
        + "}\n";

    /** For any shape, which the canvas cuts out: its depth is in a GlassField. */
    private static final String FREE = HEAD
        + "uniform shader field;\n"
        + "uniform float2 mid;\n"
        + "uniform float step_, range;\n"
        + "half4 main(float2 p) {\n"
        + "  float2 q = p - mid;\n"
        + "  float3 f = field.eval(p / step_ + .5).rgb;\n"
        + "  float d = -f.x * range;\n"
        + "  float2 n = (f.yz - .5) * 2.;\n"
        + BODY
        + "  return half4(half3(clamp(c, 0., 1.)), 1.);\n"
        + "}\n";

    /** Held apart: the class is not there before Android 13. */
    @TargetApi(33)
    private static final class Tools {
        final RuntimeShader glass = new RuntimeShader(SHADER.replace("UNDER", "")),
            lens = new RuntimeShader(DYES + SHADER.replace("UNDER", DYEING));
        final Paint paint = new Paint(), ground = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        final RuntimeShader free = new RuntimeShader(FREE.replace("UNDER", ""));
        BitmapShader floor;
        private final RuntimeShader mist = new RuntimeShader(MIST_SHADER);
        private Bitmap mistOf;
        private Bitmap mistTint;
        private Bitmap lowOf;
        private final Paint veil = new Paint(Paint.ANTI_ALIAS_FLAG);

        private BitmapShader over(Bitmap b) {
            BitmapShader s = new BitmapShader(b, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            s.setFilterMode(BitmapShader.FILTER_MODE_LINEAR);
            Matrix m = new Matrix();
            m.setScale(width / (float) b.getWidth(), height / (float) b.getHeight());
            s.setLocalMatrix(m);
            return s;
        }

        /** The blurred ground, down to [line] (on the picture) and running out below, or [open] of it everywhere. */
        Paint mist(float line, Look l, float ox, float oy, float open) {
            if (mistOf != calm || mistTint != tints[0] || lowOf != low) {
                mistOf = calm;
                mistTint = tints[0];
                lowOf = low;
                mist.setInputShader("calm", over(calm));
                mist.setInputShader("tint", over(tints[0]));
                mist.setInputShader("low", over(low));
                mist.setInputShader("lowTint", over(tints[1]));
            }
            // The place is moved in the shader: a matrix set on composed shaders does not reach their pictures.
            mist.setFloatUniform("org", ox, oy);
            mist.setFloatUniform("line", line, Math.max(1, l.fade * scale));
            mist.setFloatUniform("foot", foot, Math.max(1, l.lowFade * scale), foot > 0 && l.lowMist > 0 ? 1 : 0);
            mist.setFloatUniform("open", open);
            veil.setShader(mist);
            return veil;
        }
        Bitmap field;
        private BitmapShader popFloor, popTint;
        private final Paint popPaint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        private final Paint popVeil = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        private final Paint popTone = new Paint(Paint.ANTI_ALIAS_FLAG);

        /** [b] over the picture's area, and mirrored beyond it. */
        private BitmapShader spread(Bitmap b, float ox, float oy, BitmapShader s) {
            if (s == null) {
                s = new BitmapShader(b, Shader.TileMode.MIRROR, Shader.TileMode.MIRROR);
                s.setFilterMode(BitmapShader.FILTER_MODE_LINEAR);
            }
            Matrix m = new Matrix();
            m.setScale(width / (float) b.getWidth(), height / (float) b.getHeight());
            m.postTranslate(-ox, -oy);
            s.setLocalMatrix(m);
            return s;
        }

        void take() {
            BitmapShader s = spread(soft, 0, 0, null);
            glass.setInputShader("pic", s);
            free.setInputShader("pic", s);
            lens.setInputShader("pic", spread(popSoft, 0, 0, null));
            floor = new BitmapShader(sharp, Shader.TileMode.MIRROR, Shader.TileMode.MIRROR);
            popFloor = popTint = null;
        }

        void pop(Canvas c, android.graphics.Path p, float ox, float oy, Look l, int milk) {
            popPaint.setShader(popFloor = spread(pop, ox, oy, popFloor));
            c.drawPath(p, popPaint);
            if (!l.own) {
                popVeil.setShader(popTint = spread(tints[2], ox, oy, popTint));
                c.drawPath(p, popVeil);
            } else if (l.tone != 0) {
                popTone.setColor(milk & 0x00FFFFFF | Math.round(Math.abs(l.tone) * .92f * 255) << 24);
                c.drawPath(p, popTone);
            }
        }

        void piece(Canvas c, Piece g, float ox, float oy, Look l) {
            RuntimeShader s = g.lens ? lens : glass;
            float r = Math.min(g.box.width(), g.box.height()) / 2;
            s.setFloatUniform("box", g.box.left, g.box.top, g.box.right, g.box.bottom);
            s.setFloatUniform("rad", Math.min(r, g.tl), Math.min(r, g.tr), Math.min(r, g.br), Math.min(r, g.bl));
            common(s, g, ox, oy, l, r);
            if (g.lens) {
                s.setIntUniform("dyes", g.dyes);
                s.setFloatUniform("dyed", g.dyed);
                s.setFloatUniform("dye", g.dye);
                s.setFloatUniform("dyeRound", g.dyeRound);
            }
            paint.setShader(s);
            float out = g.room * scale;
            s.setFloatUniform("room", out);
            c.drawRect(g.box.left - out, g.box.top - out, g.box.right + out, g.box.bottom + out, paint);
        }

        /** What both shaders take; [r]: how far it is from the border to the middle. */
        private void common(RuntimeShader s, Piece g, float ox, float oy, Look l, float r) {
            s.setFloatUniform("org", ox, oy);
            s.setFloatUniform("px", scale);
            float bezel = Math.min(r, 15 * scale * l.rim);
            s.setFloatUniform("bezel", Math.max(1, bezel));
            s.setFloatUniform("bend", bezel * 2.1f * l.bend);
            s.setFloatUniform("fringe", l.fringe * .45f);
            s.setFloatUniform("shine", l.light * (lightInk() ? .8f : 1f));
            s.setFloatUniform("glow", lightInk() ? .42f : .46f);
            s.setFloatUniform("touchTint", lightInk() ? .45f : 0f);
            s.setFloatUniform("milk", Color.red(g.milk) / 255f, Color.green(g.milk) / 255f, Color.blue(g.milk) / 255f, g.dense);
            s.setFloatUniform("touch", g.tx, g.ty, g.press * l.glow, Math.max(34 * scale, g.box.height() * .95f));
        }

        private final Paint shadow = new Paint(Paint.ANTI_ALIAS_FLAG), cut = new Paint(Paint.ANTI_ALIAS_FLAG);

        void shape(Canvas c, android.graphics.Path path, Bitmap f, Piece g, float ox, float oy, Look l) {
            if (field != f) {
                BitmapShader b = new BitmapShader(f, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                b.setFilterMode(BitmapShader.FILTER_MODE_LINEAR);
                free.setInputBuffer("field", b);
                field = f;
            }
            free.setFloatUniform("mid", g.box.centerX(), g.box.centerY());
            free.setFloatUniform("step_", GlassField.STEP);
            free.setFloatUniform("range", GlassField.RANGE * scale);
            common(free, g, ox, oy, l, Math.min(g.box.width(), g.box.height()) / 2);
            c.save();
            c.translate(0, 1.6f * scale);
            shadow.setColor(0x24000000);
            c.drawPath(path, shadow);
            c.restore();
            cut.setShader(free);
            c.drawPath(path, cut);
        }
    }

    /** One piece as it is drawn now. */
    static final class Piece {
        final RectF box = new RectF();
        float tl, tr, br, bl;       // corners
        int milk;                   // what is mixed in,
        float dense;                // and how much
        float tx, ty, press;        // where it is touched, and how much (0..1)
        boolean lens;               // in a popup: blurred as set for those
        float room = 7;             // how far its shadow may go, dp: gone before something cuts it off
        // Coloured shapes under a lens, on the canvas: their borders, their colours, their corners.
        final float[] dyed = new float[4 * UNDER], dye = new float[4 * UNDER];
        float dyeRound;
        int dyes;

        /** One more of them, if it comes near the glass as it is now. */
        void under(float l, float t, float r, float b, float round, int colour) {
            float far = 64 * scale;  // the lens shows a little of what lies beside it
            if (dyes == UNDER || r <= box.left - far || l >= box.right + far || b <= box.top - far || t >= box.bottom + far) return;
            int at = 4 * dyes++;
            dyed[at] = l;
            dyed[at + 1] = t;
            dyed[at + 2] = r;
            dyed[at + 3] = b;
            dye[at] = Color.red(colour) / 255f;
            dye[at + 1] = Color.green(colour) / 255f;
            dye[at + 2] = Color.blue(colour) / 255f;
            dye[at + 3] = Color.alpha(colour) / 255f;
            dyeRound = round;
        }

        Piece round(float r) {
            tl = tr = br = bl = r;
            return this;
        }
    }

    private static Object tools, shadersFor;

    @TargetApi(33)
    private static Tools tools() {
        if (tools == null) tools = new Tools();
        Tools t = (Tools) tools;
        if (shadersFor != sharp) {
            t.take();
            shadersFor = sharp;
        }
        return t;
    }

    /** Draws [g] where the canvas' point (0, 0) lies at ([ox], [oy]) on the picture. */
    static void piece(Context ctx, Canvas c, Piece g, float ox, float oy) {
        if (g.box.width() < 2 || g.box.height() < 2) return;
        if (sharp == null || !c.isHardwareAccelerated()) {  // into a bitmap, or before the picture is there
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(SegmentStrip.mixColor(average, g.milk, Math.max(.3f, g.dense)));
            c.drawRoundRect(g.box, g.tl, g.tl, p);
            return;
        }
        tools().piece(c, g, ox, oy, look(ctx));
    }

    /** Draws [g] in the shape [path], whose depth is in [field] (from the canvas' point (0, 0) on). */
    static void shape(Context ctx, Canvas c, android.graphics.Path path, Bitmap field, Piece g, float ox, float oy) {
        if (sharp == null || field == null || !c.isHardwareAccelerated()) {
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(SegmentStrip.mixColor(average, g.milk, Math.max(.3f, g.dense)));
            c.drawPath(path, p);
            return;
        }
        tools().shape(c, path, field, g, ox, oy, look(ctx));
    }

    private static float line = -1;  // the lower end of the icons' and candidates' row, on the picture

    private static float foot;       // where the strip under the keyboard begins, on the picture

    static void foot(float y) {
        foot = y;
    }

    /** True if it is another line than before. */
    static boolean line(float y) {
        if (line == y) return false;
        line = y;
        return true;
    }

    /**
     * The keyboard's ground in [p]: the picture, blurred where icons and candidates lie and, by as
     * much as [open] (0 to 1), everywhere.
     */
    static void ground(Context ctx, Canvas c, android.graphics.Path p, float ox, float oy, float open) {
        c.drawPath(p, ground(ox, oy));
        if (sharp == null || calm == null || tints == null) return;
        c.drawPath(p, tools().mist(line, look(ctx), ox, oy, open));
    }

    /** The ground of a popup in [p]: the picture, blurred as set for those, and what letters on it need. */
    static void pop(Context ctx, Canvas c, android.graphics.Path p, float ox, float oy) {
        if (sharp == null) c.drawPath(p, ground(ox, oy));
        else tools().pop(c, p, ox, oy, look(ctx), milk(ctx));
    }

    /** [colour], nearer the glass's own colour where letters would not read on it. */
    static int legible(int colour) {
        int c = colour | 0xFF000000;
        for (float a = 0; a < 1 && contrast(ink(), c) < READS; a += .05f) c = SegmentStrip.mixColor(colour | 0xFF000000, milk(lightInk()), a);
        return c;
    }

    /** How much of its colour a coloured piece (the segment picked, the check button) takes. */
    static final float TINTED = .92f;

    /** The picture itself, as a paint to fill a shape with. */
    static Paint ground(float ox, float oy) {
        if (sharp == null) {
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(average);
            return p;
        }
        Tools t = tools();
        Matrix m = new Matrix();
        m.setScale(width / (float) sharp.getWidth(), height / (float) sharp.getHeight());
        m.postTranslate(-ox, -oy);
        t.floor.setLocalMatrix(m);
        t.ground.setShader(t.floor);
        return t.ground;
    }
}
