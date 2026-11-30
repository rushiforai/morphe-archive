package app.eviepatches.extension;

import android.app.Activity;
import android.util.Log;
import android.view.View;
import java.io.IOException;

public final class EvieOffline {
    private EvieOffline() {}

    public static IOException networkBlocked() {
        return new IOException("Evie offline mode: network requests are disabled.");
    }

    public static String externalSearchLabel(String query) {
        return "Open externally: " + query;
    }

    public static void dismissUpgrade(Object fragment, View root) {
        root.post(() -> {
            try {
                fragment.getClass().getMethod("runExitAnimation").invoke(fragment);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Could not close the retired Evie upgrade notice.", error);
            }
        });
    }

    public static void searchUi(Activity activity) {
        View root = activity.getWindow().getDecorView();
        root.post(() -> {
            int id = activity.getResources().getIdentifier("search_voice_btn", "id", activity.getPackageName());
            View voice = root.findViewById(id);
            if (voice != null) voice.setContentDescription("Voice search (external app)");
        });
    }

    public static void logException(Throwable error) {
        Log.e("EviePatches", "Evie error (crash uploads disabled).", error);
    }

    public static void log(String message) {
        Log.i("EviePatches", message);
    }

    public static void log(int priority, String tag, String message) {
        Log.println(priority, tag, message);
    }
}
