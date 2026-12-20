package app.template.extension;

import android.content.Context;

/** Stage 96: diagnostics go to the existing local journals, never to a screen overlay. */
public final class DebugLog {
    private DebugLog() {}
    public static void log(Context ctx, String msg) {
        if (ctx != null && msg != null) CrashLog.note(msg);
    }
}
