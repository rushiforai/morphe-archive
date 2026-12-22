package app.template.extension.phaseai.shared;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

/**
 * TEMPORARY DEBUG helper: shows long on-screen toasts even when logcat filtering
 * hides app logs. The host context is registered by each adapter activity on create.
 * Strip every use before the release candidate.
 */
public final class DebugToast {
    private static volatile Context lastContext;

    private DebugToast() {}

    public static void register(Context context) {
        lastContext = context;
    }

    public static Context lastContext() {
        return lastContext;
    }

    public static void show(Context context, String message) {
        try {
            new Handler(Looper.getMainLooper()).post(() -> {
                try {
                    Toast toast = Toast.makeText(context, message, Toast.LENGTH_LONG);
                    toast.show();
                } catch (Throwable ignored) {
                }
            });
        } catch (Throwable ignored) {
        }
    }
}
