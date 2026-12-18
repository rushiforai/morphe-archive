package app.packpatches.extension.deliveries;

import android.content.Context;

import java.io.File;

@SuppressWarnings("unused")
public final class RestartPreferencesPatch {

    private static final String PREFERENCES_SUFFIX = ".xml";

    /**
     * Injected at the start of RestartActivity.c(Context), which kills the process right after.
     * SharedPreferences.apply() delays its disk write (about 100 ms), so a setting changed just
     * before the restart is lost. An empty commit() blocks until all pending writes are on disk.
     */
    public static void flushPreferences(Context context) {
        try {
            File[] files = new File(context.getApplicationInfo().dataDir, "shared_prefs").listFiles();
            if (files == null) return;

            for (File file : files) {
                String fileName = file.getName();
                if (!fileName.endsWith(PREFERENCES_SUFFIX)) continue;

                String name = fileName.substring(0, fileName.length() - PREFERENCES_SUFFIX.length());
                context.getSharedPreferences(name, Context.MODE_PRIVATE).edit().commit();
            }
        } catch (Exception ignored) {
            // Never block the restart.
        }
    }
}
