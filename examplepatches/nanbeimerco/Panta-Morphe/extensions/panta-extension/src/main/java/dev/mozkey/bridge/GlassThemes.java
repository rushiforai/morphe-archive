package dev.mozkey.bridge;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.BitmapShader;
import android.graphics.Shader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The 「液体ガラス」 part of Gboard's theme list (GboardCustomThemeRuntime calls it by name): a card for
 * each picture, and one for the user's own.
 */
public final class GlassThemes {
    private static final String BEFORE = "strip.glass_before";

    private GlassThemes() {}

    /** What the section's cards are called; null: no such section on this phone. */
    public static String[] cards(Context ctx) {
        if (!Glass.supported()) return null;
        List<String> all = pictures(ctx);
        String[] out = new String[all.size() + 1];
        for (int i = 0; i < all.size(); i++) out[i] = "液体ガラス " + name(ctx, all.get(i));
        out[all.size()] = "液体ガラス 画像を追加";
        return out;
    }

    /** Every picture there is, the user's own last. */
    static List<String> pictures(Context ctx) {
        List<String> all = new ArrayList<>(Arrays.asList(Glass.PICTURES));
        all.addAll(Glass.owns(ctx));
        return all;
    }

    static String name(Context ctx, String picture) {
        for (int i = 0; i < Glass.PICTURES.length; i++) if (Glass.PICTURES[i].equals(picture)) return Glass.PICTURE_NAMES[i];
        return "自分の画像 " + (Glass.owns(ctx).indexOf(picture) + 1);
    }

    /** Changes when the cards look different. */
    public static String state(Context ctx) {
        return inUse(ctx) + "|" + Settings.string(ctx, Glass.PICTURE, "") + "|" + Glass.owns(ctx);
    }

    static boolean inUse(Context ctx) {
        Object v = StockEngine.gboard(ctx).getAll().get(Glass.THEME);
        return Glass.isGlass(v == null ? null : v.toString());
    }

    /** The look of the card [card]; null: the "+" Gboard draws there itself. */
    public static Drawable card(Context ctx, int card) {
        List<String> all = pictures(ctx);
        if (card >= all.size()) return null;
        String p = all.get(card);
        return new Card(ctx, p, name(ctx, p), inUse(ctx) && p.equals(Glass.look(ctx).picture));
    }

    public static void open(Context ctx, int card) {
        List<String> all = pictures(ctx);
        Intent i = new Intent(ctx, GlassActivity.class)
            .putExtra(GlassActivity.CARD, card < all.size() ? all.get(card) : GlassActivity.ADD);
        if (!(ctx instanceof android.app.Activity)) i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        ctx.startActivity(i);
    }

    // ------------------------------------------------------------------ in use or not

    /** Puts [picture] behind the keyboard, with its own look; true if Gboard has to change its theme for it. */
    static boolean use(Context ctx, String picture) {
        if (!inUse(ctx)) {
            Object v = StockEngine.gboard(ctx).getAll().get(Glass.THEME);
            Settings.prefs(ctx).edit().putString(BEFORE, v == null ? "" : v.toString()).commit();
        }
        Glass.change(ctx, picture);
        Glass.onSettingsChanged(ctx);
        return Glass.applyTheme(ctx);
    }

    /** Back to the theme there was before. */
    static void leave(Context ctx) {
        if (!inUse(ctx)) return;
        StockEngine.gboard(ctx).edit()
            .putString(Glass.THEME, Settings.string(ctx, BEFORE, "")).apply();
    }

    // ------------------------------------------------------------------ a card

    /** The picture with a few keys of glass on it. */
    static final class Card extends Drawable {
        private static final java.util.Map<String, Bitmap> SMALL = new java.util.concurrent.ConcurrentHashMap<>();
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Path path = new Path();
        private final Bitmap b;
        private final String name;
        private final boolean chosen;
        private final float dp;

        Card(Context ctx, String picture, String name, boolean chosen) {
            Bitmap small = SMALL.get(picture);
            if (small == null && (small = Glass.load(ctx, picture, 400)) != null) SMALL.put(picture, small);
            b = small;
            this.name = name;
            this.chosen = chosen;
            dp = ctx.getResources().getDisplayMetrics().density;
        }

        @Override
        public void draw(Canvas c) {
            RectF r = new RectF(getBounds());
            float round = 14 * dp;
            if (chosen) r.inset(3 * dp, 3 * dp);
            BitmapShader s = null;
            p.setStyle(Paint.Style.FILL);
            if (b != null) {
                s = new BitmapShader(b, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                float k = Math.max(r.width() / b.getWidth(), r.height() / b.getHeight());
                Matrix m = new Matrix();
                m.setScale(k, k);
                m.postTranslate(r.centerX() - b.getWidth() * k / 2, r.centerY() - b.getHeight() * k / 2);
                s.setLocalMatrix(m);
                p.setShader(s);
            } else {
                p.setColor(0xFF606880);
            }
            c.drawRoundRect(r, round, round, p);
            p.setShader(null);
            c.save();
            path.reset();
            path.addRoundRect(r, round, round, Path.Direction.CW);
            c.clipPath(path);
            // Three rows of keys, the middle ones wide, as on the 12-key keyboard.
            float gap = 3 * dp, foot = 21 * dp, w = r.width() - 2 * 6 * dp, x0 = r.left + 6 * dp, y0 = r.top + 6 * dp;
            float h = (r.height() - foot - 6 * dp - 3 * gap) / 3, u = (w - 4 * gap) / 5.4f;
            for (int row = 0; row < 3; row++) {
                float x = x0;
                for (int i = 0; i < 5; i++) {
                    float kw = i == 0 || i == 4 ? u * .9f : u * 1.2f;
                    RectF k = new RectF(x, y0 + row * (h + gap), x + kw, y0 + row * (h + gap) + h);
                    float kr = Math.min(h, kw) * .32f;
                    p.setStyle(Paint.Style.FILL);
                    p.setColor(0x47FFFFFF);
                    c.drawRoundRect(k, kr, kr, p);
                    p.setStyle(Paint.Style.STROKE);
                    p.setStrokeWidth(dp);
                    p.setColor(0xA6FFFFFF);
                    k.inset(dp / 2, dp / 2);
                    c.drawRoundRect(k, kr, kr, p);
                    x += kw + gap;
                }
            }
            p.setStyle(Paint.Style.FILL);
            p.setColor(0x99000000);
            c.drawRect(r.left, r.bottom - 18 * dp, r.right, r.bottom, p);
            c.restore();
            p.setColor(0xFFFFFFFF);
            p.setTextSize(11 * dp);
            p.setTextAlign(Paint.Align.CENTER);
            c.drawText(name, r.centerX(), r.bottom - 5.2f * dp, p);
            if (chosen) {
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(2.5f * dp);
                p.setColor(0xFF3D7BFF);
                RectF o = new RectF(getBounds());
                o.inset(1.25f * dp, 1.25f * dp);
                c.drawRoundRect(o, round + dp, round + dp, p);
                p.setStyle(Paint.Style.FILL);
            }
        }

        @Override
        public void setAlpha(int a) {}

        @Override
        public void setColorFilter(ColorFilter f) {}

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
