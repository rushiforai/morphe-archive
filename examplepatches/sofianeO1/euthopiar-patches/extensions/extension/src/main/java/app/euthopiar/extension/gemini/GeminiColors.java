package app.euthopiar.extension.gemini;

import android.content.Context;
import android.content.res.Resources;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Colori Material You per Gemini (e le altre schermate Compose dell'app Google).
 *
 * Ogni colore Compose, prima di essere disegnato, passa da due funzioni dell'app: la conversione
 * in sRGB (testi) e quella per il pennello di Android (sfondi, forme, sfumature). La patch fa passare
 * qui quei colori: il blu di Gemini diventa il colore di accento
 * del tuo sfondo, e (se l'opzione è attiva) anche grigi, bianco e nero prendono la tinta del tema.
 * Rossi e arancioni (errori, avvisi) restano com'erano.
 */
@SuppressWarnings("unused")
public final class GeminiColors {

    private static final String TAG = "GeminiSF";

    // Tono Material (luminosità L*) dei colori di sistema Android 12+, nello stesso ordine dei suffissi.
    private static final int[] TONES = {100, 99, 95, 90, 80, 70, 60, 50, 40, 30, 20, 10, 0};
    private static final String[] SUFFIXES = {
            "0", "10", "50", "100", "200", "300", "400", "500", "600", "700", "800", "900", "1000",
    };

    private static Context context;
    private static int[] accent;
    private static int[] neutral;
    private static Set<Integer> systemColors;
    private static int checkColor;
    private static long lastCheck;
    private static boolean unavailable;

    // Lo spazio colore sRGB di Compose (riconosciuto dal nome la prima volta che passa di qui).
    private static volatile Object srgb;

    // Piccola cache colore originale -> colore nuovo (i colori di un'app sono pochi e si ripetono).
    private static final int CACHE_SIZE = 2048;
    private static final long[] cacheKeys = new long[CACHE_SIZE];
    private static final long[] cacheValues = new long[CACHE_SIZE];
    private static final boolean[] cacheUsed = new boolean[CACHE_SIZE];
    private static int cacheCount;

    private GeminiColors() {
    }

    /** Colora tutto: accenti, sfondi, testi, bianco e nero. */
    public static long colorAll(long color, Object colorSpace) {
        return convert(color, colorSpace, true);
    }

    /** Colora solo i colori accesi (il blu di Gemini, i link...). */
    public static long colorAccents(long color, Object colorSpace) {
        return convert(color, colorSpace, false);
    }

    /** Colora tutto, per i colori passati direttamente al pennello (sfondi, forme, sfumature). */
    public static long paintAll(long color) {
        return recolorSrgb(color, true);
    }

    /** Solo i colori accesi, per i colori passati direttamente al pennello. */
    public static long paintAccents(long color) {
        return recolorSrgb(color, false);
    }

    /**
     * Colori del tema di Gemini ("Lumi": accento, superfici, ...), cambiati appena vengono creati.
     * Servono anche alle animazioni (la luce blu dietro la chat), che li leggono come numeri.
     */
    public static Map<?, ?> lumiAll(Map<?, ?> colors) {
        return recolorMap(colors, true);
    }

    public static Map<?, ?> lumiAccents(Map<?, ?> colors) {
        return recolorMap(colors, false);
    }

    private static Map<?, ?> recolorMap(Map<?, ?> colors, boolean withNeutrals) {
        if (colors == null || colors.isEmpty()) return colors;
        try {
            LinkedHashMap<Object, Object> result = new LinkedHashMap<>();
            boolean changed = false;
            for (Map.Entry<?, ?> entry : colors.entrySet()) {
                Object value = entry.getValue();
                Object recolored = recolorBox(value, withNeutrals);
                if (recolored != value) changed = true;
                result.put(entry.getKey(), recolored);
            }
            return changed ? result : colors;
        } catch (Throwable t) {
            Log.e(TAG, "Colori di Gemini non cambiati", t);
            return colors;
        }
    }

    /** Un colore Compose "in scatola" (un oggetto con dentro il colore come long). */
    private static Object recolorBox(Object box, boolean withNeutrals) throws Exception {
        if (box == null) return null;
        Class<?> c = box.getClass();
        Field field = null;
        for (Field f : c.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            if (f.getType() != long.class || field != null) return box;
            field = f;
        }
        if (field == null) return box;
        Constructor<?> constructor;
        try {
            constructor = c.getDeclaredConstructor(long.class);
        } catch (NoSuchMethodException e) {
            return box;
        }
        field.setAccessible(true);
        long color = field.getLong(box);
        long recolored = recolorSrgb(color, withNeutrals);
        if (recolored == color) return box;
        constructor.setAccessible(true);
        return constructor.newInstance(recolored);
    }

    private static long convert(long color, Object colorSpace, boolean withNeutrals) {
        // Solo colori convertiti verso sRGB, cioè quelli che stanno per essere disegnati.
        if (colorSpace == null || !isSrgb(colorSpace)) return color;
        return recolorSrgb(color, withNeutrals);
    }

    private static long recolorSrgb(long color, boolean withNeutrals) {
        // Solo colori sRGB (gli ultimi 6 bit sono l'id dello spazio colore, 0 = sRGB).
        if ((color & 63L) != 0) return color;
        try {
            synchronized (GeminiColors.class) {
                if (!palettes()) return color;
                long key = withNeutrals ? color : color | 1L;
                int slot = (int) ((key ^ (key >>> 29)) & (CACHE_SIZE - 1));
                for (int i = 0; i < 8; i++) {
                    int s = (slot + i) & (CACHE_SIZE - 1);
                    if (!cacheUsed[s]) break;
                    if (cacheKeys[s] == key) return cacheValues[s];
                }
                long result = recolor(color, withNeutrals);
                if (cacheCount > CACHE_SIZE / 2) clearCache();
                for (int i = 0; i < 8; i++) {
                    int s = (slot + i) & (CACHE_SIZE - 1);
                    if (!cacheUsed[s]) {
                        cacheUsed[s] = true;
                        cacheKeys[s] = key;
                        cacheValues[s] = result;
                        cacheCount++;
                        break;
                    }
                }
                return result;
            }
        } catch (Throwable t) {
            Log.e(TAG, "Colore non cambiato", t);
            return color;
        }
    }

    private static boolean isSrgb(Object colorSpace) {
        Object known = srgb;
        if (known != null) return colorSpace == known;
        // Lo spazio colore di Compose ha il nome in un campo di testo.
        for (Class<?> c = colorSpace.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (f.getType() != String.class || Modifier.isStatic(f.getModifiers())) continue;
                try {
                    f.setAccessible(true);
                    Object name = f.get(colorSpace);
                    if ("sRGB IEC61966-2.1".equals(name)) {
                        srgb = colorSpace;
                        return true;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return false;
    }

    private static void clearCache() {
        java.util.Arrays.fill(cacheUsed, false);
        cacheCount = 0;
    }

    /** Carica i colori di sistema; li ricarica se nel frattempo hai cambiato sfondo. */
    private static boolean palettes() {
        if (unavailable) return false;
        if (Build.VERSION.SDK_INT < 31) {
            unavailable = true;
            return false;
        }
        Context ctx = context();
        if (ctx == null) return false;
        long now = SystemClock.uptimeMillis();
        if (accent != null && now - lastCheck < 1500) return true;
        lastCheck = now;

        Resources res = ctx.getResources();
        int current = ctx.getColor(android.R.color.system_accent1_500);
        if (accent != null && current == checkColor) return true;

        int[] newAccent = palette(res, "accent1");
        int[] newNeutral = palette(res, "neutral2");
        if (newAccent == null || newNeutral == null) {
            unavailable = true;
            return false;
        }
        Set<Integer> all = new HashSet<>();
        for (String p : new String[]{"accent1", "accent2", "accent3", "neutral1", "neutral2"}) {
            int[] colors = palette(res, p);
            if (colors == null) continue;
            for (int c : colors) all.add(c & 0xFFFFFF);
        }
        accent = newAccent;
        neutral = newNeutral;
        systemColors = all;
        checkColor = current;
        clearCache();
        return true;
    }

    private static int[] palette(Resources res, String name) {
        int[] colors = new int[SUFFIXES.length];
        for (int i = 0; i < SUFFIXES.length; i++) {
            int id = res.getIdentifier("system_" + name + "_" + SUFFIXES[i], "color", "android");
            if (id == 0) return null;
            colors[i] = res.getColor(id, null);
        }
        return colors;
    }

    private static Context context() {
        if (context != null) return context;
        try {
            Object app = Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication")
                    .invoke(null);
            if (app instanceof Context) context = (Context) app;
        } catch (Throwable t) {
            Log.e(TAG, "Contesto dell'app non trovato", t);
        }
        return context;
    }

    private static long recolor(long color, boolean withNeutrals) {
        int argb = (int) (color >>> 32);
        int a = (argb >>> 24) & 0xFF;
        if (a == 0) return color;
        int rgb = argb & 0xFFFFFF;
        // Già un colore Material You: resta com'è.
        if (systemColors.contains(rgb)) return color;

        double r = ((rgb >> 16) & 0xFF) / 255.0;
        double g = ((rgb >> 8) & 0xFF) / 255.0;
        double b = (rgb & 0xFF) / 255.0;
        double max = Math.max(r, Math.max(g, b));
        double min = Math.min(r, Math.min(g, b));
        double chroma = max - min;
        double l = lStar(r, g, b);

        int[] target;
        if (chroma < 0.06) {
            // Grigi, bianco e nero: tinta neutra del tema, senza bianco e nero puri.
            if (!withNeutrals) return color;
            target = neutral;
            l = 10 + l * 0.85;
        } else {
            double hue = hue(r, g, b, max, chroma);
            // Rossi e arancioni (errori, avvisi) restano com'erano.
            if (hue < 30.0 || hue > 330.0) return color;
            target = accent;
        }

        int best = 0;
        double bestDiff = Double.MAX_VALUE;
        for (int i = 0; i < TONES.length; i++) {
            double diff = Math.abs(TONES[i] - l);
            if (diff < bestDiff) {
                bestDiff = diff;
                best = i;
            }
        }
        int newArgb = (a << 24) | (target[best] & 0xFFFFFF);
        return ((long) newArgb & 0xFFFFFFFFL) << 32;
    }

    private static double hue(double r, double g, double b, double max, double chroma) {
        double h;
        if (max == r) {
            h = ((g - b) / chroma) % 6.0;
            if (h < 0) h += 6.0;
        } else if (max == g) {
            h = (b - r) / chroma + 2;
        } else {
            h = (r - g) / chroma + 4;
        }
        return h * 60;
    }

    /** Luminosità percepita CIELAB L* (0-100), la stessa scala dei toni Material. */
    private static double lStar(double r, double g, double b) {
        double y = 0.2126 * lin(r) + 0.7152 * lin(g) + 0.0722 * lin(b);
        return y > 216.0 / 24389 ? 116 * Math.cbrt(y) - 16 : y * 24389 / 27;
    }

    private static double lin(double c) {
        return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }
}
