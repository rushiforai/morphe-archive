package app.euthopiar.extension.mixplorer;

import android.content.Context;
import android.content.res.Resources;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

/**
 * Colori Material You per MiXplorer.
 *
 * Ogni colore del tema di MiXplorer (barre, sfondi, testi, icone...) passa da una sola funzione.
 * La patch fa passare qui il colore che sta per essere usato: i colori accesi diventano il colore
 * di accento del tuo sfondo, e (se l'opzione è attiva) anche bianco, nero e grigi prendono la tinta
 * del tema, con la stessa luminosità di prima. Rossi e arancioni (errori, avvisi) restano com'erano.
 */
@SuppressWarnings("unused")
public final class MiXplorerColors {

    private static final String TAG = "MiXplorerSF";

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
    private static final HashMap<Long, Integer> cache = new HashMap<>();

    private MiXplorerColors() {
    }

    /** Colora tutto: accenti, sfondi, testi, bianco e nero. */
    public static int colorAll(int color) {
        return convert(color, true);
    }

    /** Colora solo i colori accesi (il blu di MiXplorer, i link...). */
    public static int colorAccents(int color) {
        return convert(color, false);
    }

    /** Un colore del tema letto come testo ("#rrggbb" o "#aarrggbb"): colora tutto. */
    public static String textAll(String value) {
        return convertText(value, true);
    }

    /** Un colore del tema letto come testo: solo i colori accesi. */
    public static String textAccents(String value) {
        return convertText(value, false);
    }

    private static String convertText(String value, boolean withNeutrals) {
        if (value == null) return null;
        String hex = value.trim();
        if (hex.startsWith("#")) hex = hex.substring(1);
        if (hex.length() != 6 && hex.length() != 8) return value;
        for (int i = 0; i < hex.length(); i++) {
            if (Character.digit(hex.charAt(i), 16) < 0) return value;
        }
        try {
            long parsed = Long.parseLong(hex, 16);
            int color = hex.length() == 6 ? (int) (0xFF000000L | parsed) : (int) parsed;
            int result = convert(color, withNeutrals);
            if (result == color) return value;
            return String.format("#%08x", result);
        } catch (Throwable t) {
            return value;
        }
    }

    private static int convert(int color, boolean withNeutrals) {
        try {
            synchronized (MiXplorerColors.class) {
                if (!palettes()) return color;
                long key = ((long) color << 1) | (withNeutrals ? 1L : 0L);
                Integer cached = cache.get(key);
                if (cached != null) return cached;
                int result = recolor(color, withNeutrals);
                if (cache.size() > 4096) cache.clear();
                cache.put(key, result);
                return result;
            }
        } catch (Throwable t) {
            Log.e(TAG, "Colore non cambiato", t);
            return color;
        }
    }

    /** Carica i colori di sistema; li ricarica se nel frattempo hai cambiato sfondo. */
    private static boolean palettes() {
        if (unavailable) return false;
        if (Build.VERSION.SDK_INT < 31) {
            unavailable = true;
            return false;
        }
        Resources res = resources();
        if (res == null) return false;
        long now = SystemClock.uptimeMillis();
        if (accent != null && now - lastCheck < 1500) return true;
        lastCheck = now;

        int current = res.getColor(android.R.color.system_accent1_500, null);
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
        cache.clear();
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

    /**
     * Le risorse dell'app. MiXplorer prepara i colori del tema già mentre si avvia, quando l'app
     * non è ancora pronta: in quel caso le risorse vengono prese dal pacchetto dell'app già caricato.
     */
    private static Resources resources() {
        Context ctx = context();
        if (ctx != null) return ctx.getResources();
        try {
            Class<?> threadClass = Class.forName("android.app.ActivityThread");
            Object thread = threadClass.getMethod("currentActivityThread").invoke(null);
            if (thread == null) return null;
            java.lang.reflect.Field bound = threadClass.getDeclaredField("mBoundApplication");
            bound.setAccessible(true);
            Object data = bound.get(thread);
            if (data == null) return null;
            java.lang.reflect.Field info = data.getClass().getDeclaredField("info");
            info.setAccessible(true);
            Object loadedApk = info.get(data);
            if (loadedApk == null) return null;
            Object res = loadedApk.getClass().getMethod("getResources").invoke(loadedApk);
            return res instanceof Resources ? (Resources) res : null;
        } catch (Throwable t) {
            Log.e(TAG, "Risorse dell'app non trovate", t);
            return null;
        }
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

    private static int recolor(int argb, boolean withNeutrals) {
        int a = (argb >>> 24) & 0xFF;
        if (a == 0) return argb;
        int rgb = argb & 0xFFFFFF;
        // Già un colore Material You: resta com'è.
        if (systemColors.contains(rgb)) return argb;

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
            if (!withNeutrals) return argb;
            target = neutral;
            l = 10 + l * 0.85;
        } else {
            double hue = hue(r, g, b, max, chroma);
            // Rossi e arancioni (errori, avvisi) restano com'erano.
            if (hue < 30.0 || hue > 330.0) return argb;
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
        return (a << 24) | (target[best] & 0xFFFFFF);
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
