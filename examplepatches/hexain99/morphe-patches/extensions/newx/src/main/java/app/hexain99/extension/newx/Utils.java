package app.hexain99.extension.newx;

import android.app.Application;
import android.content.Context;
import android.util.Log;

@SuppressWarnings("unused")
public final class Utils {
    private static final String TAG = "hexain99";

    private static Context context;

    private Utils() {
    }

    /**
     * Called by the extension patch at the start of {@code Application.onCreate()}.
     */
    public static void onCreate(Application application) {
        context = application;
        Log.i(TAG, "Extension loaded");
    }

    public static Context getContext() {
        return context;
    }
}
