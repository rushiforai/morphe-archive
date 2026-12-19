package app.euthopiar.extension.diaro;

import android.content.Context;
import android.os.Build;
import android.util.Log;

/**
 * Colori Material You per Diaro: il colore dell'interfaccia e il colore di accento
 * vengono presi dallo sfondo (Android 12 o superiore) invece che dalle impostazioni di Diaro.
 */
@SuppressWarnings("unused")
public final class DiaroColors {

    private static Context context;

    private DiaroColors() {
    }

    private static Context context() {
        if (Build.VERSION.SDK_INT < 31) return null;
        if (context != null) return context;
        try {
            Object app = Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication")
                    .invoke(null);
            if (app instanceof Context) context = (Context) app;
        } catch (Throwable t) {
            Log.e("DiaroSF", "Contesto dell'app non trovato", t);
        }
        return context;
    }

    private static String hex(int colorRes) {
        Context ctx = context();
        if (ctx == null) return null;
        try {
            return String.format("#%06X", ctx.getColor(colorRes) & 0xFFFFFF);
        } catch (Throwable t) {
            Log.e("DiaroSF", "Colore Material You non disponibile", t);
            return null;
        }
    }

    /** Colore dell'interfaccia (barra in alto, intestazioni). Null = quello scelto in Diaro. */
    public static String uiColor() {
        return hex(android.R.color.system_accent1_600);
    }

    /** Colore di accento (pulsanti, evidenziazioni). Null = quello scelto in Diaro. */
    public static String accentColor() {
        return hex(android.R.color.system_accent1_300);
    }
}
