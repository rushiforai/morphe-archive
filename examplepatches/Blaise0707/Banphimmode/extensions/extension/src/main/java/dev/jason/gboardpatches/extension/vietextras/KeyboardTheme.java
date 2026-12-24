package dev.jason.gboardpatches.extension.vietextras;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Rect;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Process;
import android.util.Log;
import android.view.PixelCopy;
import android.view.View;
import android.view.Window;

import java.util.HashMap;
import java.util.Map;

/**
 * Colors of the keyboard as it looks right now, read from its pixels. That covers every Gboard
 * theme without depending on how Gboard stores them.
 */
final class KeyboardTheme {
    private static final String KEY = "keyboard_colors";
    private static final int WIDTH = 135;
    private static final int HEIGHT = 90;
    private static KeyboardTheme sampled;
    private static boolean sampledDark;
    private static Handler worker;
    /** Pictures in a row that did not look like a plain keyboard, maybe only because it moved. */
    private static int unclear;

    final int background;
    final int key;
    final int text;
    final int accent;
    /** False if the background is a picture. */
    boolean plain = true;

    private KeyboardTheme(int background, int key, int text, int accent) {
        this.background = background;
        this.key = key;
        this.text = text;
        this.accent = accent;
    }

    @Override
    public String toString() {
        return String.format("%08x %08x %08x %08x%s", background, key, text, accent,
                this == sampled ? "" : " (fallback)");
    }

    static KeyboardTheme current(Context context) {
        boolean dark = KeyboardHost.isDark(context);
        if (sampled == null) sampled = load(context);
        return sampled != null && sampledDark == dark ? sampled : fallback(context, dark);
    }

    private static KeyboardTheme fallback(Context context, boolean dark) {
        if (Build.VERSION.SDK_INT >= 31) {
            return dark
                    ? new KeyboardTheme(
                            context.getColor(android.R.color.system_neutral1_900),
                            context.getColor(android.R.color.system_neutral2_800),
                            context.getColor(android.R.color.system_neutral1_100),
                            context.getColor(android.R.color.system_accent1_200))
                    : new KeyboardTheme(
                            context.getColor(android.R.color.system_neutral2_100),
                            context.getColor(android.R.color.system_neutral1_10),
                            context.getColor(android.R.color.system_neutral1_900),
                            context.getColor(android.R.color.system_accent1_600));
        }
        return dark
                ? new KeyboardTheme(0xFF202124, 0xFF3C4043, 0xFFE8EAED, 0xFF8AB4F8)
                : new KeyboardTheme(0xFFE8EAED, 0xFFFFFFFF, 0xFF202124, 0xFF1A73E8);
    }

    /** Takes a small picture of the keys and looks at it on another thread. */
    static void sample(View keys, InputMethodService service, KeyboardHost.Frame frame) {
        Window window = service.getWindow() == null ? null : service.getWindow().getWindow();
        if (window == null || !KeyboardHost.isKeyArea(keys)) return;
        Context context = keys.getContext();
        Bitmap bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888);
        Rect area = new Rect(frame.x, frame.keysTop, frame.x + frame.width, frame.bottom);
        try {
            if (worker == null) {
                HandlerThread thread =
                        new HandlerThread("viet-colors", Process.THREAD_PRIORITY_BACKGROUND);
                thread.start();
                worker = new Handler(thread.getLooper());
            }
            boolean dark = KeyboardHost.isDark(context);
            KeyboardTheme fallback = fallback(context, dark);
            PixelCopy.request(window, area, bitmap, result -> KeyboardHost.attempt("colors", () -> {
                if (result != PixelCopy.SUCCESS) return;
                int[] pixels = new int[WIDTH * HEIGHT];
                bitmap.getPixels(pixels, 0, WIDTH, 0, 0, WIDTH, HEIGHT);
                KeyboardTheme theme = analyze(pixels, WIDTH, HEIGHT, fallback.accent);
                KeyboardHost.MAIN.post(() -> KeyboardHost.attempt("colors",
                        () -> use(context, theme, fallback, dark)));
            }), worker);
        } catch (RuntimeException e) {
            Log.w(KeyboardHost.TAG, "Keyboard colors unavailable", e);
        }
    }

    private static void use(Context context, KeyboardTheme theme, KeyboardTheme fallback,
            boolean dark) {
        if (theme != null && theme.plain) {
            unclear = 0;
        } else if (++unclear < 3 && sampled != null && sampledDark == dark) {
            return; // Known colors are better than those of one odd picture.
        }
        KeyboardTheme next = theme == null ? fallback : theme;
        if (next.sameAs(sampled) && sampledDark == dark) return;
        sampled = next;
        sampledDark = dark;
        if (theme != null) save(context, theme, dark);
    }

    private static void save(Context context, KeyboardTheme theme, boolean dark) {
        try {
            ExtrasSettings.prefs(context).edit().putString(KEY, theme.background + "," + theme.key
                    + "," + theme.text + "," + theme.accent + "," + dark).apply();
        } catch (RuntimeException e) {
            Log.w(KeyboardHost.TAG, "Colors not saved", e);
        }
    }

    private static KeyboardTheme load(Context context) {
        try {
            String[] saved = ExtrasSettings.prefs(context).getString(KEY, "").split(",");
            if (saved.length != 5) return null;
            sampledDark = Boolean.parseBoolean(saved[4]);
            return new KeyboardTheme(Integer.parseInt(saved[0]), Integer.parseInt(saved[1]),
                    Integer.parseInt(saved[2]), Integer.parseInt(saved[3]));
        } catch (RuntimeException e) {
            return null;
        }
    }

    private boolean sameAs(KeyboardTheme other) {
        return other != null && background == other.background && key == other.key
                && text == other.text && accent == other.accent;
    }

    /** Null if the keyboard is see-through. */
    static KeyboardTheme analyze(int[] pixels, int width, int height, int fallbackAccent) {
        Map<Integer, Integer> edge = new HashMap<>();
        Map<Integer, Integer> all = new HashMap<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int color = pixels[y * width + x];
                if ((color >>> 24) < 250) return null;
                all.merge(color, 1, Integer::sum);
                // The outermost columns lie beside the keys.
                if (x == 0 || x == width - 1) edge.merge(color, 1, Integer::sum);
            }
        }
        int background = mostFrequent(edge, 0);
        if (edge.get(background) < height / 3) {
            // A picture as theme: its average, and keys that stand out a little.
            background = average(edge);
            int text = luminance(background) < 0.5f ? 0xFFECE6E2 : 0xFF1F1B18;
            KeyboardTheme picture = new KeyboardTheme(background,
                    blend(background, text, 0.12f), text, fallbackAccent);
            picture.plain = false;
            return picture;
        }

        Map<Integer, Integer> keys = new HashMap<>();
        Map<Integer, Integer> colorful = new HashMap<>();
        for (Map.Entry<Integer, Integer> entry : all.entrySet()) {
            int color = entry.getKey();
            if (distance(color, background) > 6) keys.put(color, entry.getValue());
            if (saturation(color) > 0.22f && distance(color, background) > 60) {
                colorful.put(color, entry.getValue());
            }
        }
        boolean dark = luminance(background) < 0.5f;
        int text = dark ? 0xFFECE6E2 : 0xFF1F1B18;
        int key = keys.isEmpty() ? 0 : mostFrequent(keys, 0);
        if (keys.isEmpty() || keys.get(key) < pixels.length / 20) {
            key = blend(background, text, 0.1f); // Theme without key borders.
        }
        int accent = colorful.isEmpty() ? 0 : mostFrequent(colorful, 0);
        if (colorful.isEmpty() || colorful.get(accent) < 12) accent = fallbackAccent;
        return new KeyboardTheme(background, key, text, accent);
    }

    private static int average(Map<Integer, Integer> counts) {
        long r = 0;
        long g = 0;
        long b = 0;
        long total = 0;
        for (Map.Entry<Integer, Integer> entry : counts.entrySet()) {
            int color = entry.getKey();
            int count = entry.getValue();
            r += (long) (color >> 16 & 255) * count;
            g += (long) (color >> 8 & 255) * count;
            b += (long) (color & 255) * count;
            total += count;
        }
        return 0xFF000000 | (int) (r / total) << 16 | (int) (g / total) << 8 | (int) (b / total);
    }

    private static int mostFrequent(Map<Integer, Integer> counts, int fallback) {
        int best = 0;
        int result = fallback;
        for (Map.Entry<Integer, Integer> entry : counts.entrySet()) {
            if (entry.getValue() > best) {
                best = entry.getValue();
                result = entry.getKey();
            }
        }
        return result;
    }

    private static int distance(int a, int b) {
        return Math.abs((a >> 16 & 255) - (b >> 16 & 255))
                + Math.abs((a >> 8 & 255) - (b >> 8 & 255))
                + Math.abs((a & 255) - (b & 255));
    }

    private static float saturation(int color) {
        int r = color >> 16 & 255;
        int g = color >> 8 & 255;
        int b = color & 255;
        int max = Math.max(r, Math.max(g, b));
        return max == 0 ? 0 : (max - Math.min(r, Math.min(g, b))) / (float) max;
    }

    static float luminance(int color) {
        return ((color >> 16 & 255) * 0.299f + (color >> 8 & 255) * 0.587f
                + (color & 255) * 0.114f) / 255f;
    }

    static int blend(int from, int to, float amount) {
        int result = 0xFF;
        for (int shift = 16; shift >= 0; shift -= 8) {
            int a = from >> shift & 255;
            int b = to >> shift & 255;
            result = result << 8 | Math.round(a + (b - a) * amount);
        }
        return result;
    }

    static int withAlpha(int color, int alpha) {
        return color & 0xFFFFFF | alpha << 24;
    }
}
