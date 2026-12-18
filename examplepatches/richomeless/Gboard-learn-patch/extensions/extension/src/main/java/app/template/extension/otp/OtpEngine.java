package app.template.extension.otp;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.widget.Toast;

/**
 * Takes the text of a notification, finds the code with {@link OtpRules} and puts it in the
 * clipboard as plain text (shown normally in the clipboard preview, never cleared by us).
 *
 *  - The same code from the same app is copied once per two minutes (apps often post a
 *    notification again when something else changes).
 *  - The code itself is never written to the log.
 */
final class OtpEngine {
    private static final String TAG = "OtpAutoCopy";
    private static final long REPEAT_GUARD_MS = 120_000L;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static String lastCode;
    private static String lastPackage;
    private static long lastCopyAt;

    private OtpEngine() {
    }

    static void copyFrom(Context context, String pkg, CharSequence text) {
        String code = OtpRules.extract(text == null ? null : text.toString());
        if (code == null) {
            return;
        }
        long now = SystemClock.elapsedRealtime();
        synchronized (OtpEngine.class) {
            if (code.equals(lastCode) && pkg.equals(lastPackage) && now - lastCopyAt < REPEAT_GUARD_MS) {
                return;
            }
            lastCode = code;
            lastPackage = pkg;
            lastCopyAt = now;
        }
        final Context app = context.getApplicationContext() != null
                ? context.getApplicationContext() : context;
        final String copied = code;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                copy(app, copied);
            }
        });
    }

    private static void copy(Context context, String code) {
        try {
            ClipboardManager clipboard =
                    (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard == null) {
                return;
            }
            clipboard.setPrimaryClip(ClipData.newPlainText("OTP", code));
            Toast.makeText(context, "\u062A\u0645 \u0646\u0633\u062E \u0627\u0644\u0631\u0645\u0632 " + code,
                    Toast.LENGTH_SHORT).show();
        } catch (Throwable t) {
            Log.w(TAG, "copy failed", t);
        }
    }
}
