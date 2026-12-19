package app.euthopiar.extension.telegram;

import android.content.Context;
import android.content.res.Resources;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;

import java.util.HashSet;
import java.util.Set;

/**
 * Colori Material You per Telegram.
 *
 * Ogni colore del tema di Telegram (barre, sfondi, bolle, testi, icone...) passa da una sola funzione.
 * La patch fa passare qui il colore che sta per essere usato: i colori accesi (il blu di Telegram, il
 * verde delle bolle...) diventano il colore di accento del tuo sfondo e, se l'opzione è attiva, anche
 * bianco, nero e grigi prendono la tinta del tema, con la stessa luminosità di prima.
 * Rossi e arancioni (errori, elimina, chiamate perse) restano com'erano.
 *
 * Telegram chiede i colori moltissime volte mentre disegna: i risultati restano in una piccola
 * tabella senza oggetti, così non si crea lavoro in più per la memoria.
 */
@SuppressWarnings("unused")
public final class TelegramColors {

    private static final String TAG = "TelegramSF";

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
    // Tabelle dei colori già calcolati: colore originale (32 bit alti) e risultato (32 bit bassi).
    private static final int CACHE_SIZE = 4096;
    private static final long[] cacheAll = new long[CACHE_SIZE];
    private static final long[] cacheAccents = new long[CACHE_SIZE];

    private TelegramColors() {
    }

    /** Colora tutto: accenti, sfondi, testi, bianco e nero. */
    public static int colorAll(int color) {
        return convert(color, true);
    }

    /** Colora solo i colori accesi (il blu di Telegram, il verde delle bolle...). */
    public static int colorAccents(int color) {
        return convert(color, false);
    }

    private static int convert(int color, boolean withNeutrals) {
        // Trasparente: resta com'è (e non serve calcolare nulla).
        if ((color >>> 24) == 0) return color;
        try {
            if (!palettes()) return color;
            long[] cache = withNeutrals ? cacheAll : cacheAccents;
            int slot = (color ^ (color >>> 12) ^ (color >>> 20)) & (CACHE_SIZE - 1);
            long entry = cache[slot];
            if (entry != 0 && (int) (entry >>> 32) == color) return (int) entry;
            int result;
            synchronized (TelegramColors.class) {
                result = recolor(color, withNeutrals);
            }
            cache[slot] = ((long) color << 32) | (result & 0xFFFFFFFFL);
            return result;
        } catch (Throwable t) {
            Log.e(TAG, "Colore non cambiato", t);
            return color;
        }
    }

    /** Carica i colori di sistema; li ricarica se nel frattempo hai cambiato sfondo. */
    private static synchronized boolean palettes() {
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
        java.util.Arrays.fill(cacheAll, 0L);
        java.util.Arrays.fill(cacheAccents, 0L);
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
     * Le risorse dell'app. Telegram prepara i colori del tema già mentre si avvia, quando l'app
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
