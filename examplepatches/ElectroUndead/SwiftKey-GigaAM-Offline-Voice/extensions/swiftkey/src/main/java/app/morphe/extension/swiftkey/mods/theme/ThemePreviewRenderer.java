package app.morphe.extension.swiftkey.mods.theme;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextPaint;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.swiftkey.mods.layout.SwiftKeyLayoutCodec;

/**
 * Renders a miniature keyboard bitmap for theme catalogue cards.
 * When a parsed user layout is supplied, the preview follows its real keys,
 * order, widths and row heights (including Layout Studio overrides); otherwise
 * a classic QWERTY mock-up is used as a fallback.
 */
final class ThemePreviewRenderer {
    private ThemePreviewRenderer() {}

    private static final class KeySpec {
        final String label, hint, type;
        final float weight;
        KeySpec(String label, String hint, String type, float weight) {
            this.label = label; this.hint = hint; this.type = type; this.weight = weight;
        }
    }

    private static final class RowSpec {
        final float height;
        final List<KeySpec> keys;
        RowSpec(float height, List<KeySpec> keys) { this.height = height; this.keys = keys; }
    }

    static Bitmap render(Context ctx, StudioStyle style, StudioDrawable loader, boolean dark, int w, int h) {
        return render(ctx, style, loader, dark, w, h, null);
    }

    static Bitmap render(Context ctx, StudioStyle style, StudioDrawable loader, boolean dark, int w, int h,
                         SwiftKeyLayoutCodec.Layout userLayout) {
        // Scale theme dp metrics (layer insets, corner radii, strokes, resolution bucket)
        // to the miniature canvas width (~360dp logical keyboard width) so key layers do not
        // collapse or inflate on high-DPI phones.
        if (loader != null) {
            loader.setDensity(Math.max(0.75f, w / 360f));
        }
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);

        JSONObject pal = style.palette;
        int fallbackBg = dark ? 0xFF121316 : 0xFFE6E8EC;
        int fallbackKey = dark ? 0xFF2B2D34 : 0xFFFFFFFF;
        int fallbackFunc = dark ? 0xFF1E2026 : 0xFFD5D9E0;
        int fallbackText = dark ? 0xFFFFFFFF : 0xFF111111;
        int fallbackHint = dark ? 0xFFB0B6C2 : 0xFF5D6470;
        int accent = palColor(pal, dark, 0xFF1A73E8, "dark_accent_color", "accent_color");
        int bg = palColor(pal, dark, fallbackBg, "dark_background_color", "background_color", "light_background_color");
        int keyBg = palColor(pal, dark, fallbackKey, "dark_primary_key_background", "light_primary_key_background", "Key Background");
        int funcBg = palColor(pal, dark, fallbackFunc, "dark_secondary_key_background", "light_secondary_key_background", "Function Keypress Colour");
        int textColor = palColor(pal, dark, fallbackText, "dark_main_text", "main_text", "light_main_text");
        int hintColor = palColor(pal, dark, fallbackHint, "dark_secondary_characters", "light_secondary_characters", "Secondary Characters");
        int brandColor = palColor(pal, dark, (textColor & 0x00FFFFFF) | 0x99000000,
                "dark_spacebar_branding", "light_spacebar_branding", "Spacebar Branding");
        int enterColor = accent;
        Integer goBg = colorOf(style, style.background("go", false), dark);
        if (goBg != null) enterColor = goBg;

        Drawable bgDrawable = loader.render(style, style.surface("backgroundColor"), dark, new ColorDrawable(bg));
        bgDrawable.setBounds(0, 0, w, h);
        bgDrawable.draw(c);

        List<RowSpec> rows = buildRowsFromUserLayout(userLayout);
        if (rows == null || rows.isEmpty()) rows = buildDefaultRows();

        float pad = w * 0.010f;
        float gap = Math.max(1f, w * 0.004f);
        float totalHeight = 0f;
        for (RowSpec row : rows) totalHeight += row.height;
        float availH = h - pad * 2f - gap * (rows.size() - 1);
        float y = pad;
        for (RowSpec row : rows) {
            float rowH = availH * (row.height / totalHeight);
            drawRow(c, style, loader, dark, row.keys, w, y, rowH, pad, gap, Math.max(1f, rowH * 0.18f),
                    keyBg, funcBg, enterColor, textColor, hintColor, brandColor);
            y += rowH + gap;
        }
        return bmp;
    }

    private static List<RowSpec> buildDefaultRows() {
        List<RowSpec> rows = new ArrayList<>();
        String letters0 = "qwertyuiop", hints0 = "1234567890";
        List<KeySpec> r0 = new ArrayList<>();
        for (int i = 0; i < 10; i++) r0.add(new KeySpec(String.valueOf(letters0.charAt(i)), String.valueOf(hints0.charAt(i)), "base", 1f));
        rows.add(new RowSpec(1f, r0));

        String letters1 = "asdfghjkl", hints1 = "!@#$%^&*(";
        List<KeySpec> r1 = new ArrayList<>();
        for (int i = 0; i < 9; i++) r1.add(new KeySpec(String.valueOf(letters1.charAt(i)), String.valueOf(hints1.charAt(i)), "base", 1f));
        rows.add(new RowSpec(1f, r1));

        List<KeySpec> r2 = new ArrayList<>();
        r2.add(new KeySpec("⇧", null, "shift", 1.25f));
        String letters2 = "zxcvbnm";
        for (int i = 0; i < 7; i++) r2.add(new KeySpec(String.valueOf(letters2.charAt(i)), null, "base", 1f));
        r2.add(new KeySpec("⌫", null, "backspace", 1.25f));
        rows.add(new RowSpec(1f, r2));

        List<KeySpec> r3 = new ArrayList<>();
        r3.add(new KeySpec("123", null, "123", 1.25f));
        r3.add(new KeySpec("SwiftKey", null, "spacebar", 4.4f));
        r3.add(new KeySpec(".", null, "base", 0.8f));
        r3.add(new KeySpec("↵", null, "go", 1.25f));
        rows.add(new RowSpec(1f, r3));
        return rows;
    }

    private static List<RowSpec> buildRowsFromUserLayout(SwiftKeyLayoutCodec.Layout layout) {
        if (layout == null || layout.rows == null || layout.rows.isEmpty()) return null;
        List<RowSpec> rows = new ArrayList<>();
        int count = 0;
        for (SwiftKeyLayoutCodec.Row row : layout.rows) {
            if (row == null || row.keys == null || row.keys.isEmpty()) continue;
            // Skip rows whose keys are all empty system placeholders.
            List<KeySpec> keys = new ArrayList<>();
            for (SwiftKeyLayoutCodec.Key key : row.keys) {
                String display = SwiftKeyLayoutCodec.keyDisplayText(key);
                display = display == null ? "" : display.trim();
                String hint = SwiftKeyLayoutCodec.hintPreviewText(key);
                hint = hint == null ? "" : hint.trim();
                String type = keyType(key, display);
                String label = key.isSpacebar() ? "SwiftKey" : display;
                if (label.length() > 7) label = label.substring(0, 7);
                if (hint.length() > 4) hint = hint.substring(0, 4);
                keys.add(new KeySpec(label, hint.isEmpty() || hint.equals(display) ? null : hint, type,
                        (float) Math.max(0.01, key.width)));
            }
            if (keys.isEmpty()) continue;
            rows.add(new RowSpec((float) Math.max(0.1, row.height), keys));
            if (++count >= 5) break;
        }
        return rows.isEmpty() ? null : rows;
    }

    private static String keyType(SwiftKeyLayoutCodec.Key key, String display) {
        if (key.isSpacebar()) return "spacebar";
        String lbl = key.label == null ? "" : key.label.toLowerCase(java.util.Locale.ROOT);
        if ("↵".equals(display) || lbl.contains("enter") || lbl.contains("return") || lbl.contains("action_go")) return "go";
        if ("⇧".equals(display) || lbl.contains("shift")) return "shift";
        if ("⌫".equals(display) || lbl.contains("backspace") || lbl.contains("delete")) return "backspace";
        if ("123".equals(display) || "абв".equalsIgnoreCase(display) || lbl.contains("numbers") || lbl.contains("symbols")) return "123";
        if (key.isIconKey() || lbl.startsWith("icon_") || lbl.startsWith("label_") || display.isEmpty()) return "function";
        if (display.length() > 3) return "function";
        for (int i = 0; i < display.length(); i++) {
            char ch = display.charAt(i);
            if (!Character.isLetterOrDigit(ch)) return "function";
        }
        return "base";
    }

    private static void drawRow(Canvas c, StudioStyle style, StudioDrawable loader, boolean dark,
                                List<KeySpec> keys, int w, float y, float rowH, float pad, float gap, float radius,
                                int keyBg, int funcBg, int enterColor, int textColor, int hintColor, int brandColor) {
        float totalWeight = 0f;
        for (KeySpec k : keys) totalWeight += k.weight;
        float avail = w - pad * 2f - gap * (keys.size() - 1);
        float x = pad;
        for (KeySpec k : keys) {
            float kw = avail * (k.weight / totalWeight);
            if (kw < 2f) { x += kw + gap; continue; }
            RectF rect = new RectF(x, y, x + kw, y + rowH);
            int fallbackFill = k.type.equals("spacebar") || k.type.equals("base")
                    ? keyBg : k.type.equals("go") ? enterColor : funcBg;
            GradientDrawable fallback = new GradientDrawable();
            fallback.setColor(fallbackFill);
            fallback.setCornerRadius(radius);
            Drawable keyDrawable = loader.render(style, style.background(k.type, false), dark, fallback);
            keyDrawable.setBounds(Math.round(rect.left), Math.round(rect.top), Math.round(rect.right), Math.round(rect.bottom));
            keyDrawable.draw(c);

            Integer themeText = colorOf(style, style.text(k.type, "text_style"), dark);
            int ink = themeText != null ? themeText : (k.type.equals("go") ? contrastOn(enterColor) : textColor);
            if (k.type.equals("spacebar")) ink = brandColor;
            Integer themeHint = colorOf(style, style.text(k.type, "top_text_style"), dark);
            int hintInk = themeHint != null ? themeHint : hintColor;

            String text = k.label == null ? "" : k.label;
            if (!text.isEmpty()) {
                float desired = k.type.equals("spacebar") ? rowH * 0.24f
                        : (text.length() > 1 && !"123".equals(text)) ? rowH * 0.34f : rowH * 0.46f;
                float fit = (kw * 0.82f) / Math.max(1, text.length()) * 1.55f;
                TextPaint p = paint(ink, Math.max(5f, Math.min(desired, fit)), k.type.equals("spacebar"));
                c.drawText(text, rect.centerX() - p.measureText(text) / 2f, rect.centerY() + p.getTextSize() * 0.36f, p);
            }
            if (k.hint != null && kw > rowH * 0.65f) {
                TextPaint hp = paint(hintInk, Math.max(4f, rowH * 0.24f), false);
                c.drawText(k.hint, rect.right - hp.measureText(k.hint) - rowH * 0.12f,
                        rect.top + hp.getTextSize() + rowH * 0.08f, hp);
            }
            x += kw + gap;
        }
    }

    private static TextPaint paint(int color, float size, boolean bold) {
        TextPaint p = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setTextSize(Math.max(5f, size));
        p.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        p.setTextAlign(Paint.Align.LEFT);
        return p;
    }

    private static int contrastOn(int fill) {
        int r = (fill >> 16) & 0xFF, g = (fill >> 8) & 0xFF, b = fill & 0xFF;
        double lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0;
        return lum > 0.6 ? 0xFF111111 : 0xFFFFFFFF;
    }

    private static Integer colorOf(StudioStyle style, JSONObject ref, boolean dark) {
        if (ref == null || ref.length() == 0) return null;
        Integer value = style.color(ref, dark);
        if (value == null || (value >>> 24) == 0) return null;
        return value;
    }

    private static int palColor(JSONObject pal, boolean dark, int fallback, String... names) {
        if (pal == null) return fallback;
        if (dark) {
            for (String name : names) {
                if (!name.startsWith("dark_")) continue;
                Integer value = ThemeStudioRuntime.firstPaletteColor(pal, name);
                if (value != null) return value;
            }
        }
        Integer value = ThemeStudioRuntime.firstPaletteColor(pal, names);
        return value != null ? value : fallback;
    }
}
