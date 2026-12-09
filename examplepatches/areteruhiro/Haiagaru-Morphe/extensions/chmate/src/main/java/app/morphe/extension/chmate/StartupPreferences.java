package app.morphe.extension.chmate;

import android.app.Application;
import android.content.Context;
import android.os.Build;

public final class StartupPreferences {
    private StartupPreferences() {}

    public static void preload(Context context) {
        if (Build.VERSION.SDK_INT < 28 || !context.getPackageName().equals(Application.getProcessName())) return;
        // ContextImpl starts XML loading on a worker. Defer reads and migrations to the
        // usual startup hooks so they still see settings after any package-name rewrite.
        try {
            context.getSharedPreferences(Haiagaru.PREFS_NAME, Context.MODE_PRIVATE);
            SiteBoardGateway.preloadBoards(context.getSharedPreferences(
                    SiteBoardGateway.PREFS, Context.MODE_PRIVATE));
        } catch (RuntimeException ignored) {
            // The normal startup reads remain responsible for these files.
        }
    }
}
