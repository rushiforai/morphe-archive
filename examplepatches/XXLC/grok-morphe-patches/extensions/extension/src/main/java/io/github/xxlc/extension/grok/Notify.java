package io.github.xxlc.extension.grok;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.util.Locale;

/** Short toast notifications for queued library downloads and automatic retries. */
public final class Notify {
    private Notify() {
    }

    public static void queued(Context suppliedContext, int count) {
        // Resource ID assigned during patching is not passed into this helper.
        show(suppliedContext, "Đã đưa %1$d tệp vào hàng đợi tải", "Queued %1$d files for download", count);
    }

    /** Tells the user that a generation hit the busy error and will be retried automatically. */
    public static void autoRetry(int attempt, int max, long seconds) {
        show(null,
                "Grok đang bận, sẽ tự thử lại sau %3$d giây (lần %1$d/%2$d)",
                "Grok is busy, retrying automatically in %3$d s (%1$d/%2$d)",
                attempt, max, seconds);
    }

    private static void show(Context suppliedContext, String formatVi, String formatEn, Object... args) {
        try {
            Context context = suppliedContext;
            if (context == null) {
                context = application("android.app.ActivityThread", "currentApplication");
            }
            if (context == null) {
                context = application("android.app.AppGlobals", "getInitialApplication");
            }
            if (context == null) {
                return;
            }
            Context toastContext = context;

            Locale locale = Locale.getDefault();
            String message = String.format(locale, "vi".equals(locale.getLanguage()) ? formatVi : formatEn, args);
            new Handler(Looper.getMainLooper()).post(() -> {
                try {
                    Toast.makeText(toastContext, message, Toast.LENGTH_SHORT).show();
                } catch (Exception ignored) {
                    // Do not let notification errors interrupt the app.
                }
            });
        } catch (Exception ignored) {
            // Skip notification if reflection or main looper is unavailable.
        }
    }

    private static Context application(String className, String methodName) {
        try {
            return (Context) Class.forName(className).getMethod(methodName).invoke(null);
        } catch (Exception ignored) {
            // If this step is unavailable, let caller try the next fallback.
            return null;
        }
    }
}
