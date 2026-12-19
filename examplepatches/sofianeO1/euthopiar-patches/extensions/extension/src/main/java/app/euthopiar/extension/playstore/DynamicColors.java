package app.euthopiar.extension.playstore;

import android.content.Context;
import android.os.Build;
import android.util.Log;

/**
 * Colori Material You per il Play Store.
 *
 * Il Play Store ha già il codice per i colori presi dallo sfondo (lo usa solo in alcune schermate).
 * La patch fa usare quei colori anche al tema principale, chiedendo qui il contesto dell'app.
 */
@SuppressWarnings("unused")
public final class DynamicColors {

    private static Context context;

    private DynamicColors() {
    }

    /**
     * Il contesto dell'app se i colori Material You sono disponibili (Android 12 o superiore),
     * altrimenti null: il Play Store usa allora i suoi colori di sempre.
     */
    public static Context context() {
        if (Build.VERSION.SDK_INT < 31) return null;
        if (context != null) return context;
        try {
            Object app = Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication")
                    .invoke(null);
            if (app instanceof Context) context = (Context) app;
        } catch (Throwable t) {
            Log.e("PlayStoreSF", "Contesto dell'app non trovato", t);
        }
        return context;
    }
}
